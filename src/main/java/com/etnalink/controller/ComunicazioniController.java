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

    private final CatalogoAziendale catalogo;

    public ComunicazioniController(CatalogoAziendale catalogo) {
        this.catalogo = catalogo;
    }

    /**
     * Pubblica un avviso amministrativo su una linea attiva e lo notifica a tutti i viaggiatori iscritti (UC10).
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

        Linea linea = catalogo.trovaLinea(codiceLinea);
        if (linea == null) {
            throw new IllegalArgumentException("Linea non trovata: " + codiceLinea);
        }
        if (!linea.isAttiva()) {
            throw new IllegalStateException("Impossibile inviare avvisi amministrativi su una linea in stato BOZZA.");
        }

        sincronizzaOsservatoriLinea(linea);

        String oggettoFormattato = "AVVISO_LINEA [" + linea.getCodice() + "]: " + titolo.trim();
        linea.pubblicaAvviso(oggettoFormattato, messaggio.trim());

        return linea.getNumeroOsservatori();
    }

    /**
     * Sincronizza gli osservatori della linea iscrivendo i viaggiatori che possiedono un abbonamento attivo
     * per la linea oppure almeno una prenotazione attiva (VALIDA o CONVALIDATA) su una corsa della linea.
     */
    public void sincronizzaOsservatoriLinea(Linea linea) {
        if (linea == null) return;
        LocalDate oggi = ClockProvider.getInstance().today();
        String codiceLinea = linea.getCodice();

        for (Viaggiatore v : catalogo.getViaggiatori()) {
            boolean haAbbonamentoLinea = v.haAbbonamentoAttivoSuLinea(codiceLinea, oggi);
            boolean haPrenotazioneAttivaLinea = v.haPrenotazioneAttivaSuLinea(codiceLinea);

            if (haAbbonamentoLinea || haPrenotazioneAttivaLinea) {
                linea.registraOsservatore(v);
            } else {
                linea.rimuoviOsservatore(v);
            }
        }
    }

    public List<Notifica> getAvvisiLinea(String codiceLinea) {
        Linea linea = catalogo.trovaLinea(codiceLinea);
        if (linea == null) {
            return Collections.emptyList();
        }
        return linea.getAvvisiAmministrativi();
    }
}
