package com.etnalink.controller;

import com.etnalink.dominio.*;
import com.etnalink.generator.ClockProvider;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Controller dedicato al caso d'uso UC10 (Invio avvisi amministrativi ai passeggeri).
 * Coordina la sincronizzazione dei viaggiatori interessati a una linea (titolari di abbonamento attivo
 * o di prenotazioni valide sulla linea) e la pubblicazione broadcast degli avvisi tramite Observer Pattern.
 */
public class ComunicazioniController {

    private final EtnaLink etnaLink;

    public ComunicazioniController(EtnaLink etnaLink) {
        this.etnaLink = etnaLink;
    }

    /**
     * Pubblica un avviso amministrativo su una linea attiva e lo notifica a tutti i viaggiatori iscritti (UC10).
     *
     */
    public int inviaAvvisoAmministrativo(String codiceLinea, String titolo, String messaggio) {
        if (codiceLinea == null || codiceLinea.trim().isEmpty()) {
            throw new IllegalArgumentException("Il codice della linea è obbligatorio.");
        }
        if (titolo == null || titolo.trim().isEmpty()) {
            throw new IllegalArgumentException("Il titolo dell'avviso amministrativo non può essere vuoto.");
        }
        if (messaggio == null || messaggio.trim().isEmpty()) {
            throw new IllegalArgumentException("Il messaggio dell'avviso amministrativo non può essere vuoto.");
        }

        Linea linea = etnaLink.trovaLinea(codiceLinea);
        if (linea == null) {
            throw new IllegalArgumentException("Linea non trovata: " + codiceLinea);
        }
        if (!"ATTIVA".equalsIgnoreCase(linea.getStato())) {
            throw new IllegalStateException("Impossibile inviare avvisi amministrativi su una linea in stato BOZZA.");
        }

        sincronizzaOsservatoriLinea(linea);

        String oggettoFormattato = "AVVISO_LINEA [" + linea.getCodice() + "]: " + titolo.trim();
        linea.pubblicaAvviso(oggettoFormattato, messaggio.trim());

        return linea.getOsservatori().size();
    }

    /**
     * Sincronizza gli osservatori della linea iscrivendo i viaggiatori che possiedono un abbonamento attivo
     * per la linea oppure almeno una prenotazione attiva (VALIDA o CONVALIDATA) su una corsa della linea.
     */
    public void sincronizzaOsservatoriLinea(Linea linea) {
        if (linea == null) return;
        LocalDate oggi = ClockProvider.getInstance().today();

        for (Viaggiatore v : etnaLink.getViaggiatori()) {
            boolean haAbbonamentoLinea = v.getAbbonamentoAttivo() != null
                    && v.getAbbonamentoAttivo().isAttivo(oggi)
                    && linea.equals(v.getAbbonamentoAttivo().getLinea());

            boolean haPrenotazioneAttivaLinea = v.getPrenotazioni().stream()
                    .anyMatch(p -> p.getCorsa() != null
                            && linea.equals(p.getCorsa().getLinea())
                            && ("VALIDA".equalsIgnoreCase(p.getStato()) || "CONVALIDATA".equalsIgnoreCase(p.getStato())));

            if (haAbbonamentoLinea || haPrenotazioneAttivaLinea) {
                linea.iscriviOsservatore(v);
            } else {
                linea.disiscriviOsservatore(v);
            }
        }
    }

    public List<Notifica> getAvvisiLinea(String codiceLinea) {
        Linea linea = etnaLink.trovaLinea(codiceLinea);
        if (linea == null) {
            return Collections.emptyList();
        }
        return linea.getAvvisiAmministrativi();
    }
}
