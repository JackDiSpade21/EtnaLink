package com.etnalink.controller;

import com.etnalink.dominio.*;
import com.etnalink.generator.ClockProvider;
import com.etnalink.generator.CodicePrenotazioneGenerator;
import com.etnalink.validation.PrenotazioneContext;
import com.etnalink.validation.ValidationChainBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller dedicato alla gestione del caso d'uso UC3 (Prenotazione Posto).
 */
public class PrenotazioneController {

    private final CatalogoAziendale catalogo;

    public PrenotazioneController(CatalogoAziendale catalogo) {
        this.catalogo = catalogo;
    }

    /**
     * Calcola il prezzo del biglietto singolo (RD1, RD2, RD3):
     * prezzo base tratta + supplementi (bus VIP +20%, fascia serale +15%, posto Premium +25%)
     * e applicazione della massima riduzione del viaggiatore.
     */
    public double calcolaPrezzoBiglietto(Tratta tratta, Corsa corsa, Posto posto,
                                         Viaggiatore viaggiatore, LocalDate dataRiferimento) {
        if (tratta == null) {
            throw new IllegalArgumentException("La tratta non può essere null.");
        }

        double prezzoBase = tratta.calcolaPrezzoBase();
        double sommaMaggiorazioni = 0.0;

        if (corsa != null) {
            if (corsa.isAutobusVip()) {
                sommaMaggiorazioni += 0.20;
            }
            if (corsa.getDataOraPartenza() != null) {
                LocalTime oraPartenza = corsa.getDataOraPartenza().toLocalTime();
                if (oraPartenza.isAfter(LocalTime.of(20, 0)) || oraPartenza.isBefore(LocalTime.of(6, 0))) {
                    sommaMaggiorazioni += 0.15;
                }
            }
        }

        if (posto != null && "PREMIUM".equalsIgnoreCase(posto.getTipologia())) {
            sommaMaggiorazioni += 0.25;
        }

        double prezzoMaggiorato = prezzoBase * (1.0 + sommaMaggiorazioni);
        double sconto = viaggiatore != null ? viaggiatore.getScontoMassimoAgevolazioni(dataRiferimento) : 0.0;
        double totale = Math.max(0.0, prezzoMaggiorato * (1.0 - sconto));
        return Math.round(totale * 100.0) / 100.0;
    }

    /**
     * Calcola il solo supplemento per posto Premium (+25% sul prezzo base della tratta)
     * applicato agli abbonati il cui piano non include posti Premium (UC3, RD2, RD3).
     */
    public double calcolaSupplementoPostoPremium(Tratta tratta, Viaggiatore viaggiatore, LocalDate dataRiferimento) {
        if (tratta == null) {
            throw new IllegalArgumentException("La tratta non può essere null.");
        }
        double supplementoLordo = tratta.calcolaPrezzoBase() * 0.25;
        double sconto = viaggiatore != null ? viaggiatore.getScontoMassimoAgevolazioni(dataRiferimento) : 0.0;
        double totale = Math.max(0.0, supplementoLordo * (1.0 - sconto));
        return Math.round(totale * 100.0) / 100.0;
    }

    public Prenotazione confermaPrenotazione(Viaggiatore viaggiatore, String codiceCorsa,
                                            String partenza, String destinazione,
                                            int numeroPosto, String modalita, String codiceAbbonamento) {
        Corsa corsa = catalogo.trovaCorsa(codiceCorsa);
        if (corsa == null) {
            throw new IllegalArgumentException("Corsa non trovata: " + codiceCorsa);
        }

        Tratta tratta = corsa.trovaTratta(partenza, destinazione);
        if (tratta == null) {
            throw new IllegalArgumentException("Tratta " + partenza + " - " + destinazione +
                    " non servita dalla linea " + corsa.getCodiceLinea());
        }

        Abbonamento abbonamento = null;
        if ("ABBONAMENTO".equalsIgnoreCase(modalita)) {
            abbonamento = catalogo.trovaAbbonamento(codiceAbbonamento);
        }

        LocalDateTime now = ClockProvider.getInstance().now();
        PrenotazioneContext context = new PrenotazioneContext(viaggiatore, corsa, tratta,
                numeroPosto, modalita, abbonamento, now);

        // Attivazione sequenziale della Catena di Validazione (Chain of Responsibility - variante validazione)
        ValidationChainBuilder.buildDefaultChain().validate(context);

        Posto posto = corsa.getPosto(numeroPosto);
        if (posto == null) {
            throw new IllegalStateException("Posto " + numeroPosto + " non disponibile.");
        }

        double importo = 0.0;
        if ("BIGLIETTO_SINGOLO".equalsIgnoreCase(modalita) || "BIGLIETTO".equalsIgnoreCase(modalita)) {
            importo = calcolaPrezzoBiglietto(tratta, corsa, posto, viaggiatore, now.toLocalDate());
        } else if ("ABBONAMENTO".equalsIgnoreCase(modalita)
                && "PREMIUM".equalsIgnoreCase(posto.getTipologia())
                && abbonamento != null
                && !abbonamento.includePostiPremium()) {
            importo = calcolaSupplementoPostoPremium(tratta, viaggiatore, now.toLocalDate());
        }

        corsa.occupaPosto(numeroPosto);

        String codicePrenotazione = CodicePrenotazioneGenerator.getInstance().generateCodice();
        Prenotazione prenotazione = new Prenotazione(codicePrenotazione, modalita.toUpperCase(),
                importo, now, "VALIDA", viaggiatore, corsa, tratta, posto, abbonamento);

        corsa.aggiungiPrenotazione(prenotazione);
        if (viaggiatore != null) {
            viaggiatore.aggiungiPrenotazione(prenotazione);
            corsa.registraOsservatore(viaggiatore);
        }
        catalogo.addPrenotazione(prenotazione);

        return prenotazione;
    }

    public boolean annullaPrenotazione(String codicePrenotazione) {
        if (codicePrenotazione == null) return false;
        Prenotazione prenotazione = catalogo.getPrenotazioni().stream()
                .filter(p -> p.getCodice().equalsIgnoreCase(codicePrenotazione.trim()))
                .findFirst()
                .orElse(null);

        if (prenotazione == null || !prenotazione.isValida()) {
            throw new IllegalStateException("Prenotazione non trovata o non annullabile.");
        }

        Corsa corsa = prenotazione.getCorsa();
        LocalDateTime now = ClockProvider.getInstance().now();
        if (corsa != null && corsa.getTerminePrenotazione() != null && now.isAfter(corsa.getTerminePrenotazione())) {
            throw new IllegalStateException("Impossibile annullare la prenotazione: termine di cancellazione scaduto.");
        }

        prenotazione.annulla();
        int numPosto = prenotazione.getNumeroPosto();
        if (corsa != null && numPosto > 0) {
            corsa.liberaPosto(numPosto);
        }

        return true;
    }

    public List<Prenotazione> trovaPrenotazioniViaggiatore(Viaggiatore viaggiatore) {
        if (viaggiatore == null) return new ArrayList<>();
        return viaggiatore.getPrenotazioni();
    }
}
