package com.etnalink.controller;

import com.etnalink.dominio.*;
import com.etnalink.generator.ClockProvider;
import com.etnalink.generator.CodicePrenotazioneGenerator;
import com.etnalink.strategy.CalcoloPrezzoBigliettoStandardStrategy;
import com.etnalink.strategy.ICalcoloPrezzoBigliettoStrategy;
import com.etnalink.validation.PrenotazioneContext;
import com.etnalink.validation.ValidationChainBuilder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller dedicato alla gestione del caso d'uso UC3 (Prenotazione Posto).
 */
public class PrenotazioneController {

    private final EtnaLink etnaLink;
    private ICalcoloPrezzoBigliettoStrategy calcoloPrezzoStrategy;

    public PrenotazioneController(EtnaLink etnaLink) {
        this.etnaLink = etnaLink;
        this.calcoloPrezzoStrategy = new CalcoloPrezzoBigliettoStandardStrategy();
    }

    public void setCalcoloPrezzoStrategy(ICalcoloPrezzoBigliettoStrategy calcoloPrezzoStrategy) {
        this.calcoloPrezzoStrategy = calcoloPrezzoStrategy;
    }

    public Prenotazione confermaPrenotazione(Viaggiatore viaggiatore, String codiceCorsa,
                                            String partenza, String destinazione,
                                            int numeroPosto, String modalita, String codiceAbbonamento) {
        Corsa corsa = etnaLink.trovaCorsa(codiceCorsa);
        if (corsa == null) {
            throw new IllegalArgumentException("Corsa non trovata: " + codiceCorsa);
        }

        Tratta tratta = corsa.getLinea().trovaTratta(partenza, destinazione);
        if (tratta == null) {
            throw new IllegalArgumentException("Tratta " + partenza + " - " + destinazione +
                    " non servita dalla linea " + corsa.getLinea().getCodice());
        }

        Abbonamento abbonamento = null;
        if ("ABBONAMENTO".equalsIgnoreCase(modalita)) {
            abbonamento = etnaLink.trovaAbbonamento(codiceAbbonamento);
        }

        LocalDateTime now = ClockProvider.getInstance().now();
        PrenotazioneContext context = new PrenotazioneContext(viaggiatore, corsa, tratta,
                numeroPosto, modalita, abbonamento, now);

        // Attivazione sequenziale della Catena di Validazione (Chain of Responsibility)
        ValidationChainBuilder.buildDefaultChain().validate(context);

        // Recupero del posto scelto
        Posto posto = corsa.getPosto(numeroPosto);
        if (posto == null) {
            throw new IllegalStateException("Posto " + numeroPosto + " non disponibile.");
        }

        // Calcolo dell'importo dovuto
        double importo = 0.0;
        if ("BIGLIETTO_SINGOLO".equalsIgnoreCase(modalita) || "BIGLIETTO".equalsIgnoreCase(modalita)) {
            importo = calcoloPrezzoStrategy.calcolaPrezzo(tratta, corsa, posto, viaggiatore, now.toLocalDate());
        } else if ("ABBONAMENTO".equalsIgnoreCase(modalita)
                && "PREMIUM".equalsIgnoreCase(posto.getTipologia())
                && abbonamento != null
                && abbonamento.getPolitica() != null
                && !abbonamento.getPolitica().isIncludePostiPremium()) {
            importo = calcoloPrezzoStrategy.calcolaSupplementoPostoPremium(tratta, viaggiatore, now.toLocalDate());
        }

        // Riserva del posto
        corsa.occupaPosto(numeroPosto);

        // Creazione dell'istanza di Prenotazione
        String codicePrenotazione = CodicePrenotazioneGenerator.getInstance().generateCodice();
        Prenotazione prenotazione = new Prenotazione(codicePrenotazione, modalita.toUpperCase(),
                importo, now, "VALIDA", viaggiatore, corsa, tratta, posto, abbonamento);

        corsa.aggiungiPrenotazione(prenotazione);
        if (viaggiatore != null) {
            viaggiatore.aggiungiPrenotazione(prenotazione);
            corsa.addObserver(viaggiatore); // Il viaggiatore osserva gli aggiornamenti della corsa (RD8)
        }
        etnaLink.addPrenotazione(prenotazione);

        return prenotazione;
    }

    public boolean annullaPrenotazione(String codicePrenotazione) {
        if (codicePrenotazione == null) return false;
        Prenotazione prenotazione = etnaLink.getPrenotazioni().stream()
                .filter(p -> p.getCodice().equalsIgnoreCase(codicePrenotazione.trim()))
                .findFirst()
                .orElse(null);

        if (prenotazione == null || !"VALIDA".equalsIgnoreCase(prenotazione.getStato())) {
            throw new IllegalStateException("Prenotazione non trovata o non annullabile.");
        }

        Corsa corsa = prenotazione.getCorsa();
        LocalDateTime now = ClockProvider.getInstance().now();
        if (corsa != null && corsa.getTerminePrenotazione() != null && now.isAfter(corsa.getTerminePrenotazione())) {
            throw new IllegalStateException("Impossibile annullare la prenotazione: termine di cancellazione scaduto.");
        }

        prenotazione.setStato("ANNULLATA");
        if (corsa != null && prenotazione.getPosto() != null) {
            corsa.liberaPosto(prenotazione.getPosto().getNumero());
        }

        return true;
    }

    public List<Prenotazione> trovaPrenotazioniViaggiatore(Viaggiatore viaggiatore) {
        if (viaggiatore == null) return new ArrayList<>();
        return viaggiatore.getPrenotazioni();
    }
}
