package com.etnalink.dominio;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Rappresenta un itinerario di trasporto aziendale composto da una sequenza di tratte.
 */
public class Linea {

    private String codice;
    private String nome;
    private String tipologia; // URBANA, EXTRAURBANA
    private String stato; // ATTIVA, BOZZA
    private List<Tratta> tratte = new ArrayList<>();
    private List<Corsa> corse = new ArrayList<>();

    public Linea(String codice, String nome, String tipologia, String stato) {
        this.codice = codice;
        this.nome = nome;
        this.tipologia = tipologia;
        this.stato = stato;
    }

    public void aggiungiTratta(Tratta t) {
        if (t != null && !tratte.contains(t)) {
            tratte.add(t);
        }
    }

    public void aggiungiCorsa(Corsa c) {
        if (c != null && !corse.contains(c)) {
            corse.add(c);
        }
    }

    public Tratta trovaTratta(String partenza, String destinazione) {
        if (partenza == null || destinazione == null) return null;
        for (Tratta t : tratte) {
            if (t.getPartenza().equalsIgnoreCase(partenza.trim()) &&
                t.getDestinazione().equalsIgnoreCase(destinazione.trim())) {
                return t;
            }
        }
        return null;
    }

    public String getCodice() {
        return codice;
    }

    public void setCodice(String codice) {
        this.codice = codice;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getTipologia() {
        return tipologia;
    }

    public void setTipologia(String tipologia) {
        this.tipologia = tipologia;
    }

    public String getStato() {
        return stato;
    }

    public void setStato(String stato) {
        this.stato = stato;
    }

    public List<Tratta> getTratte() {
        return tratte;
    }

    public void setTratte(List<Tratta> tratte) {
        this.tratte = tratte;
    }

    public List<Corsa> getCorse() {
        return corse;
    }

    public void setCorse(List<Corsa> corse) {
        this.corse = corse;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Linea)) return false;
        Linea linea = (Linea) o;
        return Objects.equals(codice, linea.codice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codice);
    }
}
