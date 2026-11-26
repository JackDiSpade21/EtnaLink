package com.etnalink.dominio;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Veicolo della flotta aziendale.
 */
public class Autobus {

    private String targa;
    private String tipologia; // STANDARD, VIP
    private int capienza;
    private List<Posto> mappaPosti = new ArrayList<>();

    public Autobus(String targa, String tipologia, int capienza) {
        this.targa = targa;
        this.tipologia = tipologia;
        this.capienza = capienza;
    }

    public void aggiungiPosto(Posto posto) {
        if (posto != null && !mappaPosti.contains(posto)) {
            mappaPosti.add(posto);
        }
    }

    /**
     * Information Expert: Conta i posti configurati sull'autobus per la tipologia indicata (SEMPLICE o PREMIUM).
     */
    public long contaPostiPerTipologia(String tipologiaPosto) {
        if (tipologiaPosto == null) return 0;
        return mappaPosti.stream()
                .filter(p -> p != null && tipologiaPosto.equalsIgnoreCase(p.getTipologia()))
                .count();
    }

    public String getTarga() {
        return targa;
    }

    public void setTarga(String targa) {
        this.targa = targa;
    }

    public String getTipologia() {
        return tipologia;
    }

    public void setTipologia(String tipologia) {
        this.tipologia = tipologia;
    }

    public int getCapienza() {
        return capienza;
    }

    public void setCapienza(int capienza) {
        this.capienza = capienza;
    }

    public List<Posto> getMappaPosti() {
        return mappaPosti;
    }

    public void setMappaPosti(List<Posto> mappaPosti) {
        this.mappaPosti = mappaPosti;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Autobus)) return false;
        Autobus autobus = (Autobus) o;
        return Objects.equals(targa, autobus.targa);
    }

    @Override
    public int hashCode() {
        return Objects.hash(targa);
    }
}
