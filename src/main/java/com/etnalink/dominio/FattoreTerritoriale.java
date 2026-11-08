package com.etnalink.dominio;

import java.util.Objects;

/**
 * Condizione territoriale associata a una tratta che concorre
 * alla maggiorazione del prezzo base chilometrico (es. dislivello montano, pedaggio).
 */
public class FattoreTerritoriale {

    private String nome;
    private double coefficienteMaggiorazione;

    public FattoreTerritoriale(String nome, double coefficienteMaggiorazione) {
        this.nome = nome;
        this.coefficienteMaggiorazione = coefficienteMaggiorazione;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public double getCoefficienteMaggiorazione() {
        return coefficienteMaggiorazione;
    }

    public void setCoefficienteMaggiorazione(double coefficienteMaggiorazione) {
        this.coefficienteMaggiorazione = coefficienteMaggiorazione;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FattoreTerritoriale)) return false;
        FattoreTerritoriale that = (FattoreTerritoriale) o;
        return Objects.equals(nome, that.nome);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nome);
    }
}
