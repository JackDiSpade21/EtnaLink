package com.etnalink.dominio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

/**
 * Finestra temporale di servizio dell'autista (turno ordinario o straordinario).
 */
public class FasciaDisponibilita {

    private LocalDate data;
    private LocalTime oraInizio;
    private LocalTime oraFine;
    private String tipo; // TURNO_ORDINARIO, STRAORDINARIO

    public FasciaDisponibilita(LocalDate data, LocalTime oraInizio, LocalTime oraFine, String tipo) {
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.tipo = tipo;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public LocalTime getOraInizio() {
        return oraInizio;
    }

    public void setOraInizio(LocalTime oraInizio) {
        this.oraInizio = oraInizio;
    }

    public LocalTime getOraFine() {
        return oraFine;
    }

    public void setOraFine(LocalTime oraFine) {
        this.oraFine = oraFine;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FasciaDisponibilita)) return false;
        FasciaDisponibilita that = (FasciaDisponibilita) o;
        return Objects.equals(data, that.data) &&
               Objects.equals(oraInizio, that.oraInizio) &&
               Objects.equals(oraFine, that.oraFine) &&
               Objects.equals(tipo, that.tipo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data, oraInizio, oraFine, tipo);
    }
}
