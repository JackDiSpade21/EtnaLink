package com.etnalink.dominio;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Voucher di rimborso parziale erogato automaticamente al viaggiatore
 * quando una corsa accumula a fine viaggio un ritardo oltre la soglia tollerata (RD5).
 */
public class VoucherIndennizzo {

    private String codice;
    private double importo;
    private int minutiRitardo;
    private LocalDateTime dataEmissione;
    private Prenotazione prenotazioneOrigine;

    public VoucherIndennizzo(String codice, double importo, int minutiRitardo,
                             LocalDateTime dataEmissione, Prenotazione prenotazioneOrigine) {
        this.codice = codice;
        this.importo = importo;
        this.minutiRitardo = minutiRitardo;
        this.dataEmissione = dataEmissione;
        this.prenotazioneOrigine = prenotazioneOrigine;
    }

    public String getCodice() {
        return codice;
    }

    public void setCodice(String codice) {
        this.codice = codice;
    }

    public double getImporto() {
        return importo;
    }

    public void setImporto(double importo) {
        this.importo = importo;
    }

    public int getMinutiRitardo() {
        return minutiRitardo;
    }

    public void setMinutiRitardo(int minutiRitardo) {
        this.minutiRitardo = minutiRitardo;
    }

    public LocalDateTime getDataEmissione() {
        return dataEmissione;
    }

    public void setDataEmissione(LocalDateTime dataEmissione) {
        this.dataEmissione = dataEmissione;
    }

    public Prenotazione getPrenotazioneOrigine() {
        return prenotazioneOrigine;
    }

    public void setPrenotazioneOrigine(Prenotazione prenotazioneOrigine) {
        this.prenotazioneOrigine = prenotazioneOrigine;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof VoucherIndennizzo)) return false;
        VoucherIndennizzo that = (VoucherIndennizzo) o;
        return Objects.equals(codice, that.codice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codice);
    }
}
