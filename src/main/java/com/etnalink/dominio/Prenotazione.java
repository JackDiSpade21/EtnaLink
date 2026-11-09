package com.etnalink.dominio;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Titolo di viaggio emesso a fronte di una prenotazione di posto valida su una corsa.
 */
public class Prenotazione {

    private String codice;
    private String modalita; // BIGLIETTO_SINGOLO, ABBONAMENTO
    private double importoPagato;
    private LocalDateTime dataOraEmissione;
    private String stato; // VALIDA, ANNULLATA
    private Viaggiatore viaggiatore;
    private Corsa corsa;
    private Tratta tratta;
    private Posto posto;
    private Abbonamento abbonamentoUtilizzato;

    public Prenotazione(String codice, String modalita, double importoPagato,
                        LocalDateTime dataOraEmissione, String stato,
                        Viaggiatore viaggiatore, Corsa corsa, Tratta tratta,
                        Posto posto, Abbonamento abbonamentoUtilizzato) {
        this.codice = codice;
        this.modalita = modalita;
        this.importoPagato = importoPagato;
        this.dataOraEmissione = dataOraEmissione;
        this.stato = stato;
        this.viaggiatore = viaggiatore;
        this.corsa = corsa;
        this.tratta = tratta;
        this.posto = posto;
        this.abbonamentoUtilizzato = abbonamentoUtilizzato;
    }

    public String getCodice() {
        return codice;
    }

    public void setCodice(String codice) {
        this.codice = codice;
    }

    public String getModalita() {
        return modalita;
    }

    public void setModalita(String modalita) {
        this.modalita = modalita;
    }

    public double getImportoPagato() {
        return importoPagato;
    }

    public void setImportoPagato(double importoPagato) {
        this.importoPagato = importoPagato;
    }

    public LocalDateTime getDataOraEmissione() {
        return dataOraEmissione;
    }

    public void setDataOraEmissione(LocalDateTime dataOraEmissione) {
        this.dataOraEmissione = dataOraEmissione;
    }

    public String getStato() {
        return stato;
    }

    public void setStato(String stato) {
        this.stato = stato;
    }

    public Viaggiatore getViaggiatore() {
        return viaggiatore;
    }

    public void setViaggiatore(Viaggiatore viaggiatore) {
        this.viaggiatore = viaggiatore;
    }

    public Corsa getCorsa() {
        return corsa;
    }

    public void setCorsa(Corsa corsa) {
        this.corsa = corsa;
    }

    public Tratta getTratta() {
        return tratta;
    }

    public void setTratta(Tratta tratta) {
        this.tratta = tratta;
    }

    public Posto getPosto() {
        return posto;
    }

    public void setPosto(Posto posto) {
        this.posto = posto;
    }

    public Abbonamento getAbbonamentoUtilizzato() {
        return abbonamentoUtilizzato;
    }

    public void setAbbonamentoUtilizzato(Abbonamento abbonamentoUtilizzato) {
        this.abbonamentoUtilizzato = abbonamentoUtilizzato;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Prenotazione)) return false;
        Prenotazione that = (Prenotazione) o;
        return Objects.equals(codice, that.codice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codice);
    }
}
