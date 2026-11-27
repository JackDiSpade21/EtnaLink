package com.etnalink.controller;

import com.etnalink.dominio.*;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Controller dedicato ai casi d'uso:
 * - UC11 (Gestione autisti e turni ordinari - Amministratore)
 * - UC17 (Gestione disponibilità straordinari - Autista)
 * - UC16 (Calcolo stipendio mensile autisti - Amministratore, RD8)
 */
public class GestioneAutistiController {

    public static final double TARIFFA_ORARIA_STRAORDINARIO = 25.0;

    private final CatalogoAziendale catalogo;

    public GestioneAutistiController(CatalogoAziendale catalogo) {
        this.catalogo = catalogo;
    }

    public Autista inserisciAutista(String nome, String cognome, String email, String password,
                                    String codiceFiscale, double stipendioFisso) {
        if (nome == null || nome.trim().isEmpty() || cognome == null || cognome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome e cognome dell'autista sono obbligatori.");
        }
        if (email == null || !email.trim().contains("@")) {
            throw new IllegalArgumentException("Indirizzo email dell'autista non valido.");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password dell'autista non valida (minimo 6 caratteri).");
        }
        if (codiceFiscale == null || !codiceFiscale.trim().matches("^[A-Za-z0-9]{16}$")) {
            throw new IllegalArgumentException("Codice fiscale dell'autista non valido (richiesti 16 caratteri alfanumerici).");
        }
        if (stipendioFisso <= 0) {
            throw new IllegalArgumentException("Lo stipendio fisso contrattuale deve essere maggiore di zero.");
        }

        String cfClean = codiceFiscale.trim().toUpperCase();
        String emailClean = email.trim().toLowerCase();
        if (catalogo.esisteCodiceFiscale(cfClean)) {
            throw new IllegalArgumentException("Esiste già un utente con codice fiscale " + cfClean + ".");
        }
        if (catalogo.esisteEmail(emailClean)) {
            throw new IllegalArgumentException("Esiste già un utente con email " + emailClean + ".");
        }

        Autista nuovo = new Autista(nome.trim(), cognome.trim(), emailClean, password, cfClean, stipendioFisso);
        catalogo.addAutista(nuovo);
        return nuovo;
    }

    public Autista inserisciAutista(String nome, String cognome, String codiceFiscale, double stipendioFisso) {
        String baseEmail = (nome != null && cognome != null)
                ? (nome.trim().toLowerCase().replaceAll("\\s+", ".") + "."
                   + cognome.trim().toLowerCase().replaceAll("\\s+", ".") + "@etnalink.it")
                : "autista@etnalink.it";
        return inserisciAutista(nome, cognome, baseEmail, "Aut2026!", codiceFiscale, stipendioFisso);
    }

    public Autista modificaAutista(String codiceFiscale, String nuovoNome, String nuovoCognome, double nuovoStipendioFisso) {
        Autista autista = catalogo.trovaAutista(codiceFiscale);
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
        Autista autista = catalogo.trovaAutista(codiceFiscale);
        if (autista == null) {
            throw new IllegalArgumentException("Autista con codice fiscale " + codiceFiscale + " non trovato.");
        }

        boolean impegnatoInCorse = catalogo.getCorse().stream()
                .anyMatch(c -> autista.equals(c.getAutista()) && c.isAttiva());
        if (impegnatoInCorse) {
            throw new IllegalStateException("Impossibile rimuovere l'autista: risulta assegnato a corse attive.");
        }

        boolean impegnatoInOnDemand = catalogo.getRichiesteOnDemand().stream()
                .anyMatch(r -> autista.equals(r.getAutistaAssegnato())
                        && ("IN_ATTESA".equalsIgnoreCase(r.getStato()) || "APPROVATA".equalsIgnoreCase(r.getStato())));
        if (impegnatoInOnDemand) {
            throw new IllegalStateException("Impossibile rimuovere l'autista: risulta assegnato a richieste on-demand attive.");
        }

        return catalogo.rimuoviAutista(autista);
    }

    public FasciaDisponibilita assegnaTurnoOrdinario(String cfAutista, LocalDate data,
                                                     LocalTime oraInizio, LocalTime oraFine) {
        return registraFascia(cfAutista, data, oraInizio, oraFine, "TURNO_ORDINARIO");
    }

    public FasciaDisponibilita aggiungiFasciaDisponibilita(String cfAutista, LocalDate data,
                                                           LocalTime oraInizio, LocalTime oraFine) {
        return registraFascia(cfAutista, data, oraInizio, oraFine, "STRAORDINARIO");
    }

    private FasciaDisponibilita registraFascia(String cfAutista, LocalDate data,
                                               LocalTime oraInizio, LocalTime oraFine, String tipo) {
        Autista autista = catalogo.trovaAutista(cfAutista);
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

    public boolean rimuoviFasciaDisponibilita(String cfAutista, LocalDate data,
                                              LocalTime oraInizio, LocalTime oraFine) {
        Autista autista = catalogo.trovaAutista(cfAutista);
        if (autista == null) {
            throw new IllegalArgumentException("Autista con codice fiscale " + cfAutista + " non trovato.");
        }

        if (autista.haTurnoOrdinario(data, oraInizio, oraFine)) {
            throw new IllegalStateException("Impossibile rimuovere un turno ordinario: l'autista può gestire solo fasce di straordinario.");
        }

        boolean corsaAttivaInFascia = catalogo.getCorse().stream()
                .anyMatch(c -> autista.equals(c.getAutista())
                        && c.isAttiva()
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
        Autista autista = catalogo.trovaAutista(cfAutista);
        if (autista == null) {
            throw new IllegalArgumentException("Autista con codice fiscale " + cfAutista + " non trovato.");
        }
        if (mese < 1 || mese > 12 || anno < 2000) {
            throw new IllegalArgumentException("Mese o anno di riferimento non validi.");
        }
        double oreExtra = calcolaOreStraordinarioMensili(cfAutista, mese, anno);
        double totale = autista.getStipendioFisso() + (oreExtra * TARIFFA_ORARIA_STRAORDINARIO);
        return Math.round(totale * 100.0) / 100.0;
    }

    public double calcolaOreStraordinarioMensili(String cfAutista, int mese, int anno) {
        Autista autista = catalogo.trovaAutista(cfAutista);
        if (autista == null) {
            throw new IllegalArgumentException("Autista con codice fiscale " + cfAutista + " non trovato.");
        }
        double minutiTotali = 0.0;
        for (Corsa c : catalogo.getCorse()) {
            if (!autista.equals(c.getAutista())) {
                continue;
            }
            if ("ANNULLATA".equalsIgnoreCase(c.getStato())) {
                continue;
            }
            if (!"ON_DEMAND".equalsIgnoreCase(c.getTipologia())) {
                continue;
            }
            if (c.appartieneAMeseAnno(mese, anno)) {
                var fine = c.getDataOraArrivoEffettivo() != null
                        ? c.getDataOraArrivoEffettivo()
                        : c.getDataOraArrivoPrevisto();
                if (fine != null && fine.isAfter(c.getDataOraPartenza())) {
                    minutiTotali += Duration.between(c.getDataOraPartenza(), fine).toMinutes();
                }
            }
        }
        return Math.round((minutiTotali / 60.0) * 100.0) / 100.0;
    }
}
