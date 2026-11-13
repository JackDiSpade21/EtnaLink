package com.etnalink.dominio;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Formula contrattuale e tariffaria per gli abbonamenti di linea.
 */
public class PoliticaAbbonamento {

    private String codice;
    private String codiceLinea;
    private String durata; // GIORNALIERO, SETTIMANALE, MENSILE
    private double prezzoListino;
    private boolean includePostiPremium;
    private int maxCorseGiornaliere; // 0 se illimitate
    private int minutiAttesa; // Intervallo minimo di attesa tra due corse (per linee urbane)

    public PoliticaAbbonamento(String codice, String durata, double prezzoListino,
                               boolean includePostiPremium, int maxCorseGiornaliere, int minutiAttesa) {
        this(codice, null, durata, prezzoListino, includePostiPremium, maxCorseGiornaliere, minutiAttesa);
    }

    public PoliticaAbbonamento(String codice, String codiceLinea, String durata, double prezzoListino,
                               boolean includePostiPremium, int maxCorseGiornaliere, int minutiAttesa) {
        this.codice = codice;
        this.codiceLinea = codiceLinea;
        this.durata = durata;
        this.prezzoListino = prezzoListino;
        this.includePostiPremium = includePostiPremium;
        this.maxCorseGiornaliere = maxCorseGiornaliere;
        this.minutiAttesa = minutiAttesa;
    }

    public String getCodiceLinea() {
        return codiceLinea;
    }

    public void setCodiceLinea(String codiceLinea) {
        this.codiceLinea = codiceLinea;
    }

    /**
     * Calcola la data di scadenza aggiungendo la durata prevista dalla politica alla data base.
     */
    public LocalDate calcolaScadenza(LocalDate dataBase) {
        if (dataBase == null) {
            throw new IllegalArgumentException("Data base non valida per il calcolo della scadenza.");
        }
        String d = durata != null ? durata.toUpperCase() : "MENSILE";
        switch (d) {
            case "GIORNALIERO":
                return dataBase.plusDays(1);
            case "SETTIMANALE":
                return dataBase.plusWeeks(1);
            case "MENSILE":
                return dataBase.plusMonths(1);
            default:
                throw new IllegalArgumentException("Durata abbonamento non valida: " + durata);
        }
    }

    public String getCodice() {
        return codice;
    }

    public void setCodice(String codice) {
        this.codice = codice;
    }

    public String getDurata() {
        return durata;
    }

    public void setDurata(String durata) {
        this.durata = durata;
    }

    public double getPrezzoListino() {
        return prezzoListino;
    }

    public void setPrezzoListino(double prezzoListino) {
        this.prezzoListino = prezzoListino;
    }

    public boolean isIncludePostiPremium() {
        return includePostiPremium;
    }

    public void setIncludePostiPremium(boolean includePostiPremium) {
        this.includePostiPremium = includePostiPremium;
    }

    public int getMaxCorseGiornaliere() {
        return maxCorseGiornaliere;
    }

    public void setMaxCorseGiornaliere(int maxCorseGiornaliere) {
        this.maxCorseGiornaliere = maxCorseGiornaliere;
    }

    public int getMinutiAttesa() {
        return minutiAttesa;
    }

    public void setMinutiAttesa(int minutiAttesa) {
        this.minutiAttesa = minutiAttesa;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PoliticaAbbonamento)) return false;
        PoliticaAbbonamento that = (PoliticaAbbonamento) o;
        return Objects.equals(codice, that.codice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codice);
    }
}
