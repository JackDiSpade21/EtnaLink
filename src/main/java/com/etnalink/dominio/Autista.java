package com.etnalink.dominio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Conducente dipendente dell'azienda abilitato alla guida dei mezzi.
 * Specializza Utente ereditando credenziali di accesso
 * e dati anagrafici comuni a tutti gli attori autenticati del sistema.
 */
public class Autista extends Utente {

    private double stipendioFisso;
    private List<FasciaDisponibilita> fasceDisponibilita = new ArrayList<>();

    public Autista(String nome, String cognome, String email, String password,
                   String codiceFiscale, double stipendioFisso) {
        super(nome, cognome, email, password, codiceFiscale);
        this.stipendioFisso = stipendioFisso;
    }

    public void aggiungiFasciaDisponibilita(FasciaDisponibilita f) {
        if (f != null && !fasceDisponibilita.contains(f)) {
            fasceDisponibilita.add(f);
        }
    }

    public boolean rimuoviFasciaDisponibilita(FasciaDisponibilita f) {
        return fasceDisponibilita.remove(f);
    }

    /**
     * Verifica se nella data indicata esiste già una fascia di disponibilità che si sovrappone
     * all'intervallo orario [oraInizio, oraFine].
     */
    public boolean haFasciaSovrapposta(LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        if (data == null || oraInizio == null || oraFine == null) {
            return false;
        }
        for (FasciaDisponibilita f : fasceDisponibilita) {
            if (data.equals(f.getData())) {
                boolean nonSovrapposta = !oraFine.isAfter(f.getOraInizio()) || !oraInizio.isBefore(f.getOraFine());
                if (!nonSovrapposta) {
                    return true;
                }
            }
        }
        return false;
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

    public boolean haTurnoOrdinario(LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        if (data == null || oraInizio == null || oraFine == null) {
            return false;
        }
        return fasceDisponibilita.contains(new FasciaDisponibilita(data, oraInizio, oraFine, "TURNO_ORDINARIO"));
    }

    public int getNumeroFasceDisponibilita() {
        return fasceDisponibilita.size();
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
}
