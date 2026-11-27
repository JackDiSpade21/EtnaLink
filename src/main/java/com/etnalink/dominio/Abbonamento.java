package com.etnalink.dominio;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Titolo di viaggio nominativo conforme a una politica di abbonamento per una specifica linea.
 */
public class Abbonamento {

    private String codice;
    private LocalDate dataInizio;
    private LocalDate dataScadenza;
    private double prezzoPagato;
    private PoliticaAbbonamento politica;
    private Linea linea;

    public Abbonamento(String codice, LocalDate dataInizio, LocalDate dataScadenza,
                       double prezzoPagato, PoliticaAbbonamento politica, Linea linea) {
        this.codice = codice;
        this.dataInizio = dataInizio;
        this.dataScadenza = dataScadenza;
        this.prezzoPagato = prezzoPagato;
        this.politica = politica;
        this.linea = linea;
    }

    /**
     * Verifica se l'abbonamento è attivo alla data specificata.
     */
    public boolean isAttivo(LocalDate data) {
        if (data == null || dataInizio == null || dataScadenza == null) return false;
        return !data.isBefore(dataInizio) && !data.isAfter(dataScadenza);
    }

    /**
     * Rinnova l'abbonamento estendendone la data di scadenza in base alla durata della politica.
     * Se l'abbonamento è attualmente attivo, la nuova scadenza si calcola a partire dalla data di scadenza corrente;
     * se invece è già scaduto, si rinnova a partire dalla data di riferimento.
     */
    public void rinnova(LocalDate dataRiferimento) {
        if (dataRiferimento == null) {
            throw new IllegalArgumentException("Data di riferimento non valida per il rinnovo.");
        }
        LocalDate base = isAttivo(dataRiferimento) ? dataScadenza : dataRiferimento;
        this.dataScadenza = politica != null ? politica.calcolaScadenza(base) : base.plusMonths(1);
    }

    public boolean haCodiceLinea(String codiceLinea) {
        return linea != null && codiceLinea != null
                && linea.getCodice() != null
                && linea.getCodice().equalsIgnoreCase(codiceLinea.trim());
    }

    public String getCodiceLinea() {
        return linea != null ? linea.getCodice() : null;
    }

    public boolean isLineaAttiva() {
        return linea != null && linea.isAttiva();
    }

    public boolean includePostiPremium() {
        return politica != null && politica.isIncludePostiPremium();
    }

    public String getCodice() {
        return codice;
    }

    public void setCodice(String codice) {
        this.codice = codice;
    }

    public LocalDate getDataInizio() {
        return dataInizio;
    }

    public void setDataInizio(LocalDate dataInizio) {
        this.dataInizio = dataInizio;
    }

    public LocalDate getDataScadenza() {
        return dataScadenza;
    }

    public void setDataScadenza(LocalDate dataScadenza) {
        this.dataScadenza = dataScadenza;
    }

    public double getPrezzoPagato() {
        return prezzoPagato;
    }

    public void setPrezzoPagato(double prezzoPagato) {
        this.prezzoPagato = prezzoPagato;
    }

    public PoliticaAbbonamento getPolitica() {
        return politica;
    }

    public void setPolitica(PoliticaAbbonamento politica) {
        this.politica = politica;
    }

    public Linea getLinea() {
        return linea;
    }

    public void setLinea(Linea linea) {
        this.linea = linea;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Abbonamento)) return false;
        Abbonamento that = (Abbonamento) o;
        return Objects.equals(codice, that.codice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codice);
    }
}
