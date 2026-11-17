package com.etnalink.controller;

import com.etnalink.dominio.*;
import com.etnalink.strategy.CalcoloStipendioConStraordinariStrategy;
import com.etnalink.strategy.ICalcoloStipendioAutistaStrategy;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Controller dedicato ai casi d'uso:
 * - UC11 (Gestione autisti e turni ordinari - Amministratore)
 * - UC17 (Gestione disponibilità straordinari - Autista)
 * - UC16 (Calcolo stipendio mensile autisti - Amministratore, RD8)
 */
public class GestioneAutistiController {

    private final EtnaLink etnaLink;
    private ICalcoloStipendioAutistaStrategy calcoloStipendioStrategy;

    public GestioneAutistiController(EtnaLink etnaLink) {
        this.etnaLink = etnaLink;
        this.calcoloStipendioStrategy = new CalcoloStipendioConStraordinariStrategy();
    }

    public Autista inserisciAutista(String nome, String cognome, String codiceFiscale, double stipendioFisso) {
        if (nome == null || nome.trim().isEmpty() || cognome == null || cognome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome e cognome dell'autista sono obbligatori.");
        }
        if (codiceFiscale == null || !codiceFiscale.trim().matches("^[A-Za-z0-9]{16}$")) {
            throw new IllegalArgumentException("Codice fiscale dell'autista non valido (richiesti 16 caratteri alfanumerici).");
        }
        if (stipendioFisso <= 0) {
            throw new IllegalArgumentException("Lo stipendio fisso contrattuale deve essere maggiore di zero.");
        }

        String cfClean = codiceFiscale.trim().toUpperCase();
        if (etnaLink.trovaAutista(cfClean) != null) {
            throw new IllegalArgumentException("Esiste già in organico un autista con codice fiscale " + cfClean + ".");
        }

        Autista nuovo = new Autista(nome.trim(), cognome.trim(), cfClean, stipendioFisso);
        etnaLink.addAutista(nuovo);
        return nuovo;
    }

    public Autista modificaAutista(String codiceFiscale, String nuovoNome, String nuovoCognome, double nuovoStipendioFisso) {
        Autista autista = etnaLink.trovaAutista(codiceFiscale);
        if (autista == null) {
            throw new IllegalArgumentException("Autista con codice fiscale " + codiceFiscale + " non trovato.");
        }
        if (nuovoNome == null || nuovoNome.trim().isEmpty() || nuovoCognome == null || nuovoCognome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome e cognome dell'autista non possono essere vuoti.");
        }
        if (nuovoStipendioFisso <= 0) {
            throw new IllegalArgumentException("Lo stipendio fisso deve essere maggiore di zero.");
        }

        autista.setNome(nuovoNome.trim());
        autista.setCognome(nuovoCognome.trim());
        autista.setStipendioFisso(nuovoStipendioFisso);
        return autista;
    }

    public boolean rimuoviAutista(String codiceFiscale) {
        Autista autista = etnaLink.trovaAutista(codiceFiscale);
        if (autista == null) {
            throw new IllegalArgumentException("Autista con codice fiscale " + codiceFiscale + " non trovato.");
        }

        boolean impegnatoInCorse = etnaLink.getCorse().stream()
                .anyMatch(c -> autista.equals(c.getAutista())
                        && ("PROGRAMMATA".equalsIgnoreCase(c.getStato()) || "MODIFICATA".equalsIgnoreCase(c.getStato())));
        if (impegnatoInCorse) {
            throw new IllegalStateException("Impossibile rimuovere l'autista: risulta assegnato a corse attive.");
        }

        boolean impegnatoInOnDemand = etnaLink.getRichiesteOnDemand().stream()
                .anyMatch(r -> autista.equals(r.getAutistaAssegnato())
                        && ("IN_ATTESA".equalsIgnoreCase(r.getStato()) || "APPROVATA".equalsIgnoreCase(r.getStato())));
        if (impegnatoInOnDemand) {
            throw new IllegalStateException("Impossibile rimuovere l'autista: risulta assegnato a richieste on-demand attive.");
        }

        return etnaLink.rimuoviAutista(autista);
    }

    /**
     * Assegna una fascia di turno ordinario contrattuale a un autista (UC11 - Amministratore).
     */
    public FasciaDisponibilita assegnaTurnoOrdinario(String cfAutista, LocalDate data,
                                                     LocalTime oraInizio, LocalTime oraFine) {
        return registraFascia(cfAutista, data, oraInizio, oraFine, "TURNO_ORDINARIO");
    }

    /**
     * Registra una nuova fascia di disponibilità per lavoro straordinario sul profilo dell'autista (UC17 - Autista).
     * L'autista può dichiarare esclusivamente fasce di tipo STRAORDINARIO; i turni ordinari spettano all'Amministratore.
     */
    public FasciaDisponibilita aggiungiFasciaDisponibilita(String cfAutista, LocalDate data,
                                                           LocalTime oraInizio, LocalTime oraFine) {
        return registraFascia(cfAutista, data, oraInizio, oraFine, "STRAORDINARIO");
    }

    private FasciaDisponibilita registraFascia(String cfAutista, LocalDate data,
                                               LocalTime oraInizio, LocalTime oraFine, String tipo) {
        Autista autista = etnaLink.trovaAutista(cfAutista);
        if (autista == null) {
            throw new IllegalArgumentException("Autista con codice fiscale " + cfAutista + " non trovato.");
        }
        if (data == null || oraInizio == null || oraFine == null || !oraInizio.isBefore(oraFine)) {
            throw new IllegalArgumentException("Intervallo temporale della fascia di disponibilità non valido.");
        }
        if (autista.haFasciaSovrapposta(data, oraInizio, oraFine)) {
            throw new IllegalStateException("L'autista possiede già una fascia di disponibilità sovrapposta nella data " + data + ".");
        }

        FasciaDisponibilita fascia = new FasciaDisponibilita(data, oraInizio, oraFine, tipo);
        autista.aggiungiFasciaDisponibilita(fascia);
        return fascia;
    }

    /**
     * Rimuove una fascia di disponibilità straordinaria precedentemente dichiarata dall'autista (UC17 - Autista).
     * Impedisce la cancellazione di turni ordinari aziendali o di fasce che coprono corse attive.
     */
    public boolean rimuoviFasciaDisponibilita(String cfAutista, LocalDate data,
                                              LocalTime oraInizio, LocalTime oraFine) {
        Autista autista = etnaLink.trovaAutista(cfAutista);
        if (autista == null) {
            throw new IllegalArgumentException("Autista con codice fiscale " + cfAutista + " non trovato.");
        }

        FasciaDisponibilita turnoOrdinarioCorrispondente = new FasciaDisponibilita(data, oraInizio, oraFine, "TURNO_ORDINARIO");
        if (autista.getFasceDisponibilita().contains(turnoOrdinarioCorrispondente)) {
            throw new IllegalStateException("Impossibile rimuovere un turno ordinario: l'autista può gestire solo fasce di straordinario.");
        }

        boolean corsaAttivaInFascia = etnaLink.getCorse().stream()
                .anyMatch(c -> autista.equals(c.getAutista())
                        && ("PROGRAMMATA".equalsIgnoreCase(c.getStato()) || "MODIFICATA".equalsIgnoreCase(c.getStato()))
                        && c.getDataOraPartenza() != null
                        && c.getDataOraPartenza().toLocalDate().equals(data)
                        && !c.getDataOraPartenza().toLocalTime().isBefore(oraInizio)
                        && !c.getDataOraArrivoPrevisto().toLocalTime().isAfter(oraFine));
        if (corsaAttivaInFascia) {
            throw new IllegalStateException("Impossibile rimuovere la fascia di disponibilità: copre una corsa attiva già programmata.");
        }

        FasciaDisponibilita target = new FasciaDisponibilita(data, oraInizio, oraFine, "STRAORDINARIO");
        return autista.rimuoviFasciaDisponibilita(target);
    }

    /**
     * Calcola la retribuzione mensile complessiva dell'autista sommando allo stipendio fisso
     * i compensi per le ore di straordinario svolte sulle corse ON_DEMAND (UC16, RD8).
     */
    public double calcolaStipendioMensile(String cfAutista, int mese, int anno) {
        Autista autista = etnaLink.trovaAutista(cfAutista);
        if (autista == null) {
            throw new IllegalArgumentException("Autista con codice fiscale " + cfAutista + " non trovato.");
        }
        return calcoloStipendioStrategy.calcolaStipendioMensile(autista, etnaLink.getCorse(), mese, anno);
    }

    public double calcolaOreStraordinarioMensili(String cfAutista, int mese, int anno) {
        Autista autista = etnaLink.trovaAutista(cfAutista);
        if (autista == null) {
            throw new IllegalArgumentException("Autista con codice fiscale " + cfAutista + " non trovato.");
        }
        return calcoloStipendioStrategy.calcolaOreStraordinario(autista, etnaLink.getCorse(), mese, anno);
    }

    public ICalcoloStipendioAutistaStrategy getCalcoloStipendioStrategy() {
        return calcoloStipendioStrategy;
    }

    public void setCalcoloStipendioStrategy(ICalcoloStipendioAutistaStrategy calcoloStipendioStrategy) {
        if (calcoloStipendioStrategy != null) {
            this.calcoloStipendioStrategy = calcoloStipendioStrategy;
        }
    }
}
