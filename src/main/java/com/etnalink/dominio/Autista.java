package com.etnalink.dominio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Conducente dipendente dell'azienda abilitato alla guida dei mezzi.
 */
public class Autista {

    private String nome;
    private String cognome;
    private String codiceFiscale;
    private double stipendioFisso;
    private List<FasciaDisponibilita> fasceDisponibilita = new ArrayList<>();

    public Autista(String nome, String cognome, String codiceFiscale, double stipendioFisso) {
        this.nome = nome;
        this.cognome = cognome;
        this.codiceFiscale = codiceFiscale;
        this.stipendioFisso = stipendioFisso;
    }

    public void aggiungiFasciaDisponibilita(FasciaDisponibilita f) {
        if (f != null && !fasceDisponibilita.contains(f)) {
            fasceDisponibilita.add(f);
        }
    }

    /**
     * Verifica se l'autista possiede una fascia di disponibilità che copre interamente
     * l'intervallo temporale della corsa richiesta.
     */
    public boolean isDisponibileInFascia(LocalDateTime inizio, LocalDateTime fine) {
        return isDisponibileInFascia(inizio, fine, null);
    }

    /**
     * Verifica se l'autista possiede una fascia di disponibilità del tipo richiesto
     * (TURNO_ORDINARIO o STRAORDINARIO; null per qualsiasi tipo) che copre l'intervallo della corsa.
     */
    public boolean isDisponibileInFascia(LocalDateTime inizio, LocalDateTime fine, String tipoRichiesto) {
        if (inizio == null || fine == null) return false;
        for (FasciaDisponibilita f : fasceDisponibilita) {
            if (tipoRichiesto != null && (f.getTipo() == null || !tipoRichiesto.equalsIgnoreCase(f.getTipo()))) {
                continue;
            }
            if (f.getData().equals(inizio.toLocalDate())) {
                boolean iniziaDopo = !inizio.toLocalTime().isBefore(f.getOraInizio());
                boolean finiscePrima = !fine.toLocalTime().isAfter(f.getOraFine());
                if (iniziaDopo && finiscePrima) {
                    return true;
                }
            }
        }
        return false;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCognome() {
        return cognome;
    }

    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    public String getCodiceFiscale() {
        return codiceFiscale;
    }

    public void setCodiceFiscale(String codiceFiscale) {
        this.codiceFiscale = codiceFiscale;
    }

    public double getStipendioFisso() {
        return stipendioFisso;
    }

    public void setStipendioFisso(double stipendioFisso) {
        this.stipendioFisso = stipendioFisso;
    }

    public List<FasciaDisponibilita> getFasceDisponibilita() {
        return fasceDisponibilita;
    }

    public void setFasceDisponibilita(List<FasciaDisponibilita> fasceDisponibilita) {
        this.fasceDisponibilita = fasceDisponibilita;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Autista)) return false;
        Autista autista = (Autista) o;
        return Objects.equals(codiceFiscale, autista.codiceFiscale);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codiceFiscale);
    }
}
