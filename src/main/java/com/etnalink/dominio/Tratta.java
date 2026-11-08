package com.etnalink.dominio;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Collegamento elementare tra una località di partenza e una di destinazione.
 */
public class Tratta {

    private String partenza;
    private String destinazione;
    private double chilometri;
    private double prezzoEuroKm;
    private List<FattoreTerritoriale> fattoriTerritoriali = new ArrayList<>();

    public Tratta(String partenza, String destinazione, double chilometri, double prezzoEuroKm) {
        this.partenza = partenza;
        this.destinazione = destinazione;
        this.chilometri = chilometri;
        this.prezzoEuroKm = prezzoEuroKm;
    }

    public void aggiungiFattoreTerritoriale(FattoreTerritoriale fattore) {
        if (fattore != null && !fattoriTerritoriali.contains(fattore)) {
            fattoriTerritoriali.add(fattore);
        }
    }

    /**
     * Calcola il prezzo base della tratta moltiplicando chilometri, prezzo al km
     * e la somma dei coefficienti dei fattori territoriali applicabili (RD1).
     */
    public double calcolaPrezzoBase() {
        double sommaCoefficienti = fattoriTerritoriali.stream()
                .mapToDouble(FattoreTerritoriale::getCoefficienteMaggiorazione)
                .sum();
        double base = chilometri * prezzoEuroKm * (1.0 + sommaCoefficienti);
        return Math.round(base * 100.0) / 100.0;
    }

    public String getPartenza() {
        return partenza;
    }

    public void setPartenza(String partenza) {
        this.partenza = partenza;
    }

    public String getDestinazione() {
        return destinazione;
    }

    public void setDestinazione(String destinazione) {
        this.destinazione = destinazione;
    }

    public double getChilometri() {
        return chilometri;
    }

    public void setChilometri(double chilometri) {
        this.chilometri = chilometri;
    }

    public double getPrezzoEuroKm() {
        return prezzoEuroKm;
    }

    public void setPrezzoEuroKm(double prezzoEuroKm) {
        this.prezzoEuroKm = prezzoEuroKm;
    }

    public List<FattoreTerritoriale> getFattoriTerritoriali() {
        return fattoriTerritoriali;
    }

    public void setFattoriTerritoriali(List<FattoreTerritoriale> fattoriTerritoriali) {
        this.fattoriTerritoriali = fattoriTerritoriali;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tratta)) return false;
        Tratta tratta = (Tratta) o;
        return Objects.equals(partenza, tratta.partenza) &&
               Objects.equals(destinazione, tratta.destinazione);
    }

    @Override
    public int hashCode() {
        return Objects.hash(partenza, destinazione);
    }
}
