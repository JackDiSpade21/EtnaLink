package com.etnalink.dominio;

import java.util.Objects;

/**
 * Rappresenta una concessione tariffaria speciale applicabile al profilo del viaggiatore
 * o a una prenotazione (es. Under 12, Over 65, Disabilità, Compleanno).
 */
public class Agevolazione {

    private String tipo;
    private String descrizione;
    private double percentualeSconto;

    public Agevolazione(String tipo, String descrizione, double percentualeSconto) {
        this.tipo = tipo;
        this.descrizione = descrizione;
        this.percentualeSconto = percentualeSconto;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }

    public double getPercentualeSconto() {
        return percentualeSconto;
    }

    public void setPercentualeSconto(double percentualeSconto) {
        this.percentualeSconto = percentualeSconto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Agevolazione)) return false;
        Agevolazione that = (Agevolazione) o;
        return Objects.equals(tipo, that.tipo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tipo);
    }

    @Override
    public String toString() {
        return "Agevolazione{" +
                "tipo='" + tipo + '\'' +
                ", sconto=" + (percentualeSconto * 100) + "%" +
                '}';
    }
}
