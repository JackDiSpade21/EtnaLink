package com.etnalink.dominio;

import java.util.Objects;

/**
 * Singolo sedile numerato a bordo di un autobus.
 */
public class Posto {

    private int numero;
    private String tipologia; // SEMPLICE, PREMIUM
    private String caratteristica; // STANDARD, FINESTRINO, USCITA, TAVOLINO

    public Posto(int numero, String tipologia, String caratteristica) {
        this.numero = numero;
        this.tipologia = tipologia;
        this.caratteristica = caratteristica;
    }

    public Posto(Posto other) {
        this.numero = other.numero;
        this.tipologia = other.tipologia;
        this.caratteristica = other.caratteristica;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public String getTipologia() {
        return tipologia;
    }

    public void setTipologia(String tipologia) {
        this.tipologia = tipologia;
    }

    public String getCaratteristica() {
        return caratteristica;
    }

    public void setCaratteristica(String caratteristica) {
        this.caratteristica = caratteristica;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Posto)) return false;
        Posto posto = (Posto) o;
        return numero == posto.numero;
    }

    @Override
    public int hashCode() {
        return Objects.hash(numero);
    }

    @Override
    public String toString() {
        return "Posto{" +
                "numero=" + numero +
                ", tipologia='" + tipologia + '\'' +
                ", caratteristica='" + caratteristica + '\'' +
                '}';
    }
}
