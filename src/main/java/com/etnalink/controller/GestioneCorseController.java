package com.etnalink.controller;

import com.etnalink.dominio.*;
import com.etnalink.generator.ClockProvider;
import com.etnalink.generator.CodiceCorsaGenerator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller dedicato alla gestione del caso d'uso UC6 (Programmazione e Gestione Corse).
 */
public class GestioneCorseController {

    private final CatalogoAziendale catalogo;

    public GestioneCorseController(CatalogoAziendale catalogo) {
        this.catalogo = catalogo;
    }

    public Corsa creaCorsa(String codiceLinea, String tipologia, String cadenza,
                           LocalDateTime dataOraPartenza, LocalDateTime dataOraArrivoPrevisto,
                           LocalDateTime terminePrenotazione, String targaAutobus, String cfAutista) {
        Linea linea = catalogo.trovaLinea(codiceLinea);
        if (linea == null || !linea.isAttiva()) {
            throw new IllegalStateException("Impossibile programmare la corsa: la linea non è attiva o è in bozza (RD6).");
        }
        if (!linea.hasTratte()) {
            throw new IllegalStateException("Impossibile programmare la corsa: la linea non contiene tratte.");
        }

        LocalDateTime now = ClockProvider.getInstance().now();
        if (dataOraPartenza == null || !dataOraPartenza.isAfter(now)) {
            throw new IllegalArgumentException("La data e ora di partenza deve essere nel futuro.");
        }
        if (dataOraArrivoPrevisto == null || !dataOraArrivoPrevisto.isAfter(dataOraPartenza)) {
            throw new IllegalArgumentException("L'arrivo previsto deve essere successivo alla partenza.");
        }
        if (terminePrenotazione == null || !terminePrenotazione.isBefore(dataOraPartenza) || !terminePrenotazione.isAfter(now)) {
            throw new IllegalArgumentException("Il termine di prenotazione deve precedere la partenza ed essere nel futuro.");
        }

        Autobus autobus = catalogo.trovaAutobus(targaAutobus);
        if (autobus == null) {
            throw new IllegalArgumentException("Autobus con targa " + targaAutobus + " non trovato.");
        }

        Autista autista = catalogo.trovaAutista(cfAutista);
        if (autista == null) {
            throw new IllegalArgumentException("Autista con codice fiscale " + cfAutista + " non trovato.");
        }

        if (!verificaDisponibilitaAutobus(autobus, dataOraPartenza, dataOraArrivoPrevisto, null)) {
            throw new IllegalStateException("Autobus " + targaAutobus + " già impegnato in un'altra corsa programmata in tale fascia.");
        }

        if (!verificaDisponibilitaAutista(autista, dataOraPartenza, dataOraArrivoPrevisto, null)) {
            throw new IllegalStateException("Autista " + cfAutista + " già impegnato in un'altra corsa programmata in tale fascia.");
        }

        String tipoTurnoRichiesto = "ON_DEMAND".equalsIgnoreCase(tipologia) ? "STRAORDINARIO" : "TURNO_ORDINARIO";
        if (!autista.isDisponibileInFascia(dataOraPartenza, dataOraArrivoPrevisto, tipoTurnoRichiesto)) {
            throw new IllegalStateException("L'autista " + cfAutista + " non ha un turno di lavoro (" + tipoTurnoRichiesto + ") che copre l'intervallo della corsa.");
        }

        String codiceCorsa = CodiceCorsaGenerator.getInstance().generateCodice();
        Corsa corsa = new Corsa(codiceCorsa, tipologia, cadenza, dataOraPartenza, dataOraArrivoPrevisto,
                terminePrenotazione, "PROGRAMMATA", linea, autobus, autista);
        corsa.clonaMappaPosti(autobus);

        linea.aggiungiCorsa(corsa);
        catalogo.addCorsa(corsa);
        return corsa;
    }

    public boolean modificaCorsa(String codiceCorsa, LocalDateTime nuovaPartenza, LocalDateTime nuovoArrivo,
                                 String nuovaTargaAutobus, String nuovoCfAutista) {
        Corsa corsa = trovaCorsa(codiceCorsa);
        if (corsa == null || !"PROGRAMMATA".equalsIgnoreCase(corsa.getStato())) {
            throw new IllegalStateException("Impossibile modificare: corsa non trovata o non programmata.");
        }

        Autobus autobus = catalogo.trovaAutobus(nuovaTargaAutobus);
        if (autobus == null) {
            throw new IllegalArgumentException("Autobus con targa " + nuovaTargaAutobus + " non trovato.");
        }

        Autista autista = catalogo.trovaAutista(nuovoCfAutista);
        if (autista == null) {
            throw new IllegalArgumentException("Autista con codice fiscale " + nuovoCfAutista + " non trovato.");
        }

        if (!verificaDisponibilitaAutobus(autobus, nuovaPartenza, nuovoArrivo, codiceCorsa)) {
            throw new IllegalStateException("Autobus già impegnato.");
        }
        if (!verificaDisponibilitaAutista(autista, nuovaPartenza, nuovoArrivo, codiceCorsa)) {
            throw new IllegalStateException("Autista già impegnato.");
        }
        String tipoTurnoRichiesto = "ON_DEMAND".equalsIgnoreCase(corsa.getTipologia()) ? "STRAORDINARIO" : "TURNO_ORDINARIO";
        if (!autista.isDisponibileInFascia(nuovaPartenza, nuovoArrivo, tipoTurnoRichiesto)) {
            throw new IllegalStateException("Turno autista (" + tipoTurnoRichiesto + ") non coperto.");
        }

        long prenotazioniAttive = corsa.getPrenotazioni().stream()
                .filter(p -> !p.isAnnullata())
                .count();
        if (autobus.getCapienza() < prenotazioniAttive) {
            throw new IllegalStateException("Impossibile sostituire l'autobus: capienza inferiore alle prenotazioni già attive.");
        }
        if (!autobus.getMappaPosti().isEmpty()) {
            long prenSemplici = corsa.getPrenotazioni().stream()
                    .filter(p -> !p.isAnnullata() && p.haTipologiaPosto("SEMPLICE"))
                    .count();
            long prenPremium = corsa.getPrenotazioni().stream()
                    .filter(p -> !p.isAnnullata() && p.haTipologiaPosto("PREMIUM"))
                    .count();
            long busSemplici = autobus.contaPostiPerTipologia("SEMPLICE");
            long busPremium = autobus.contaPostiPerTipologia("PREMIUM");
            if (busSemplici < prenSemplici || busPremium < prenPremium) {
                throw new IllegalStateException("Impossibile sostituire l'autobus: posti Semplici o Premium insufficienti rispetto alle prenotazioni già effettuate.");
            }
        }

        corsa.setDataOraPartenza(nuovaPartenza);
        corsa.setDataOraArrivoPrevisto(nuovoArrivo);
        corsa.setAutobus(autobus);
        corsa.setAutista(autista);
        corsa.setStato("MODIFICATA");

        // Notifica a tutti gli osservatori (UC6)
        corsa.notificaOsservatori("MODIFICA_CORSA", "La corsa " + codiceCorsa + " è stata modificata: nuova partenza " + nuovaPartenza);
        return true;
    }

    public boolean sopprimiCorsa(String codiceCorsa, String motivazione) {
        Corsa corsa = trovaCorsa(codiceCorsa);
        if (corsa == null) {
            throw new IllegalArgumentException("Corsa " + codiceCorsa + " non trovata.");
        }
        if (!corsa.isAttiva()) {
            throw new IllegalStateException("La corsa non è in stato modificabile o programmata.");
        }

        corsa.setStato("ANNULLATA");

        // Annullamento tramite State Pattern di tutte le prenotazioni valide collegate
        for (Prenotazione p : corsa.getPrenotazioni()) {
            if (p.isValida()) {
                p.annulla();
            }
        }

        // Notifica automatica a tutti gli iscritti (UC6)
        corsa.notificaOsservatori("SOPPRESSIONE_CORSA", motivazione);
        return true;
    }

    public Corsa trovaCorsa(String codiceCorsa) {
        return catalogo.trovaCorsa(codiceCorsa);
    }

    public List<Corsa> trovaCorsePrenotabili(String codiceLinea, String partenza, String destinazione, LocalDate data) {
        List<Corsa> res = new ArrayList<>();
        LocalDateTime now = ClockProvider.getInstance().now();

        for (Corsa c : catalogo.getCorse()) {
            if (!"PROGRAMMATA".equalsIgnoreCase(c.getStato())) {
                continue;
            }
            if (c.getDataOraPartenza() == null || !c.getDataOraPartenza().toLocalDate().equals(data)) {
                continue;
            }
            if (c.getTerminePrenotazione() != null && now.isAfter(c.getTerminePrenotazione())) {
                continue;
            }
            if (codiceLinea != null && !c.haCodiceLinea(codiceLinea)) {
                continue;
            }
            if (partenza != null && destinazione != null) {
                if (c.trovaTratta(partenza, destinazione) == null) {
                    continue;
                }
            }
            res.add(c);
        }
        return res;
    }

    public boolean verificaDisponibilitaAutobus(Autobus autobus, LocalDateTime partenza, LocalDateTime arrivo, String codiceCorsaEsclusa) {
        return catalogo.isAutobusDisponibileSuCorse(autobus, partenza, arrivo, codiceCorsaEsclusa);
    }

    public boolean verificaDisponibilitaAutista(Autista autista, LocalDateTime partenza, LocalDateTime arrivo, String codiceCorsaEsclusa) {
        return catalogo.isAutistaDisponibileSuCorse(autista, partenza, arrivo, codiceCorsaEsclusa);
    }
}
