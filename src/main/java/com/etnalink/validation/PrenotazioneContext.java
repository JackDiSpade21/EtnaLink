package com.etnalink.validation;

import com.etnalink.dominio.Abbonamento;
import com.etnalink.dominio.Corsa;
import com.etnalink.dominio.Tratta;
import com.etnalink.dominio.Viaggiatore;

import java.time.LocalDateTime;

/**
 * Contesto applicativo incapsulante tutti i parametri necessari per validare
 * la richiesta di prenotazione lungo la catena di responsabilità.
 */
public class PrenotazioneContext {

    private final Viaggiatore viaggiatore;
    private final Corsa corsa;
    private final Tratta tratta;
    private final int numeroPosto;
    private final String modalita; // BIGLIETTO_SINGOLO, ABBONAMENTO
    private final Abbonamento abbonamento;
    private final LocalDateTime dataOraCorrente;

    public PrenotazioneContext(Viaggiatore viaggiatore, Corsa corsa, Tratta tratta,
                               int numeroPosto, String modalita, Abbonamento abbonamento,
                               LocalDateTime dataOraCorrente) {
        this.viaggiatore = viaggiatore;
        this.corsa = corsa;
        this.tratta = tratta;
        this.numeroPosto = numeroPosto;
        this.modalita = modalita;
        this.abbonamento = abbonamento;
        this.dataOraCorrente = dataOraCorrente;
    }

    public Viaggiatore getViaggiatore() {
        return viaggiatore;
    }

    public Corsa getCorsa() {
        return corsa;
    }

    public Tratta getTratta() {
        return tratta;
    }

    public int getNumeroPosto() {
        return numeroPosto;
    }

    public String getModalita() {
        return modalita;
    }

    public Abbonamento getAbbonamento() {
        return abbonamento;
    }

    public LocalDateTime getDataOraCorrente() {
        return dataOraCorrente;
    }
}
