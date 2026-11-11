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

    private final EtnaLink etnaLink;

    public GestioneCorseController(EtnaLink etnaLink) {
        this.etnaLink = etnaLink;
    }

    public Corsa creaCorsa(String codiceLinea, String tipologia, String cadenza,
                           LocalDateTime dataOraPartenza, LocalDateTime dataOraArrivoPrevisto,
                           LocalDateTime terminePrenotazione, String targaAutobus, String cfAutista) {
        Linea linea = etnaLink.trovaLinea(codiceLinea);
        if (linea == null || !"ATTIVA".equalsIgnoreCase(linea.getStato())) {
            throw new IllegalStateException("Impossibile programmare la corsa: la linea non è attiva o è in bozza (RD6).");
        }
        if (linea.getTratte().isEmpty()) {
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

        Autobus autobus = etnaLink.trovaAutobus(targaAutobus);
        if (autobus == null) {
            throw new IllegalArgumentException("Autobus con targa " + targaAutobus + " non trovato.");
        }

        Autista autista = etnaLink.trovaAutista(cfAutista);
        if (autista == null) {
            throw new IllegalArgumentException("Autista con codice fiscale " + cfAutista + " non trovato.");
        }

        // Verifica sovrapposizioni orarie mezzo
        if (!verificaDisponibilitaAutobus(autobus, dataOraPartenza, dataOraArrivoPrevisto, null)) {
            throw new IllegalStateException("Autobus " + targaAutobus + " già impegnato in un'altra corsa programmata in tale fascia.");
        }

        // Verifica sovrapposizioni orarie autista
        if (!verificaDisponibilitaAutista(autista, dataOraPartenza, dataOraArrivoPrevisto, null)) {
            throw new IllegalStateException("Autista " + cfAutista + " già impegnato in un'altra corsa programmata in tale fascia.");
        }

        // Verifica copertura turno di servizio (turno ordinario per corse DI_LINEA, straordinario per ON_DEMAND - UC6)
        String tipoTurnoRichiesto = "ON_DEMAND".equalsIgnoreCase(tipologia) ? "STRAORDINARIO" : "TURNO_ORDINARIO";
        if (!autista.isDisponibileInFascia(dataOraPartenza, dataOraArrivoPrevisto, tipoTurnoRichiesto)) {
            throw new IllegalStateException("L'autista " + cfAutista + " non ha un turno di lavoro (" + tipoTurnoRichiesto + ") che copre l'intervallo della corsa.");
        }

        String codiceCorsa = CodiceCorsaGenerator.getInstance().generateCodice();
        Corsa corsa = new Corsa(codiceCorsa, tipologia, cadenza, dataOraPartenza, dataOraArrivoPrevisto,
                terminePrenotazione, "PROGRAMMATA", linea, autobus, autista);
        corsa.clonaMappaPosti(autobus);

        linea.aggiungiCorsa(corsa);
        etnaLink.addCorsa(corsa);
        return corsa;
    }

    public boolean modificaCorsa(String codiceCorsa, LocalDateTime nuovaPartenza, LocalDateTime nuovoArrivo,
                                 String nuovaTargaAutobus, String nuovoCfAutista) {
        Corsa corsa = trovaCorsa(codiceCorsa);
        if (corsa == null || !"PROGRAMMATA".equalsIgnoreCase(corsa.getStato())) {
            throw new IllegalStateException("Impossibile modificare: corsa non trovata o non programmata.");
        }

        Autobus autobus = etnaLink.trovaAutobus(nuovaTargaAutobus);
        if (autobus == null) {
            throw new IllegalArgumentException("Autobus con targa " + nuovaTargaAutobus + " non trovato.");
        }

        Autista autista = etnaLink.trovaAutista(nuovoCfAutista);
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

        // Controllo capienza e posti Semplici/Premium in caso di sostituzione veicolo (UC6 est. 6b)
        long prenotazioniAttive = corsa.getPrenotazioni().stream()
                .filter(p -> !"ANNULLATA".equalsIgnoreCase(p.getStato()))
                .count();
        if (autobus.getCapienza() < prenotazioniAttive) {
            throw new IllegalStateException("Impossibile sostituire l'autobus: capienza inferiore alle prenotazioni già attive.");
        }
        if (!autobus.getMappaPosti().isEmpty()) {
            long prenSemplici = corsa.getPrenotazioni().stream()
                    .filter(p -> !"ANNULLATA".equalsIgnoreCase(p.getStato()) && p.getPosto() != null
                            && "SEMPLICE".equalsIgnoreCase(p.getPosto().getTipologia()))
                    .count();
            long prenPremium = corsa.getPrenotazioni().stream()
                    .filter(p -> !"ANNULLATA".equalsIgnoreCase(p.getStato()) && p.getPosto() != null
                            && "PREMIUM".equalsIgnoreCase(p.getPosto().getTipologia()))
                    .count();
            long busSemplici = autobus.getMappaPosti().stream()
                    .filter(p -> "SEMPLICE".equalsIgnoreCase(p.getTipologia()))
                    .count();
            long busPremium = autobus.getMappaPosti().stream()
                    .filter(p -> "PREMIUM".equalsIgnoreCase(p.getTipologia()))
                    .count();
            if (busSemplici < prenSemplici || busPremium < prenPremium) {
                throw new IllegalStateException("Impossibile sostituire l'autobus: posti Semplici o Premium insufficienti rispetto alle prenotazioni già effettuate.");
            }
        }

        corsa.setDataOraPartenza(nuovaPartenza);
        corsa.setDataOraArrivoPrevisto(nuovoArrivo);
        corsa.setAutobus(autobus);
        corsa.setAutista(autista);
        corsa.setStato("MODIFICATA");

        // Notifica a tutti gli osservatori (RD8)
        corsa.notifyObservers("MODIFICA_CORSA", "La corsa " + codiceCorsa + " è stata modificata: nuova partenza " + nuovaPartenza);
        return true;
    }

    public boolean sopprimiCorsa(String codiceCorsa, String motivazione) {
        Corsa corsa = trovaCorsa(codiceCorsa);
        if (corsa == null) {
            throw new IllegalArgumentException("Corsa " + codiceCorsa + " non trovata.");
        }
        if (!"PROGRAMMATA".equalsIgnoreCase(corsa.getStato()) && !"MODIFICATA".equalsIgnoreCase(corsa.getStato())) {
            throw new IllegalStateException("La corsa non è in stato modificabile o programmata.");
        }

        corsa.setStato("ANNULLATA");

        // Annullamento di tutte le prenotazioni collegate
        for (Prenotazione p : corsa.getPrenotazioni()) {
            p.setStato("ANNULLATA");
        }

        // Notifica automatica a tutti gli iscritti (RD8)
        corsa.notifyObservers("SOPPRESSIONE_CORSA", motivazione);
        return true;
    }

    public Corsa trovaCorsa(String codiceCorsa) {
        if (codiceCorsa == null) return null;
        return etnaLink.getCorse().stream()
                .filter(c -> c.getCodice().equalsIgnoreCase(codiceCorsa.trim()))
                .findFirst()
                .orElse(null);
    }

    public List<Corsa> trovaCorsePrenotabili(String codiceLinea, String partenza, String destinazione, LocalDate data) {
        List<Corsa> res = new ArrayList<>();
        LocalDateTime now = ClockProvider.getInstance().now();

        for (Corsa c : etnaLink.getCorse()) {
            if (!"PROGRAMMATA".equalsIgnoreCase(c.getStato())) {
                continue;
            }
            if (c.getDataOraPartenza() == null || !c.getDataOraPartenza().toLocalDate().equals(data)) {
                continue;
            }
            if (c.getTerminePrenotazione() != null && now.isAfter(c.getTerminePrenotazione())) {
                continue;
            }
            if (codiceLinea != null && !c.getLinea().getCodice().equalsIgnoreCase(codiceLinea.trim())) {
                continue;
            }
            if (partenza != null && destinazione != null) {
                if (c.getLinea().trovaTratta(partenza, destinazione) == null) {
                    continue;
                }
            }
            res.add(c);
        }
        return res;
    }

    public boolean verificaDisponibilitaAutobus(Autobus autobus, LocalDateTime partenza, LocalDateTime arrivo, String codiceCorsaEsclusa) {
        if (autobus == null) return false;
        for (Corsa c : etnaLink.getCorse()) {
            if (codiceCorsaEsclusa != null && c.getCodice().equalsIgnoreCase(codiceCorsaEsclusa)) {
                continue;
            }
            if ("ANNULLATA".equalsIgnoreCase(c.getStato())) {
                continue;
            }
            if (c.getAutobus().equals(autobus)) {
                boolean sovrapposizione = !(arrivo.isBefore(c.getDataOraPartenza()) || arrivo.isEqual(c.getDataOraPartenza()) ||
                                            partenza.isAfter(c.getDataOraArrivoPrevisto()) || partenza.isEqual(c.getDataOraArrivoPrevisto()));
                if (sovrapposizione) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean verificaDisponibilitaAutista(Autista autista, LocalDateTime partenza, LocalDateTime arrivo, String codiceCorsaEsclusa) {
        if (autista == null) return false;
        for (Corsa c : etnaLink.getCorse()) {
            if (codiceCorsaEsclusa != null && c.getCodice().equalsIgnoreCase(codiceCorsaEsclusa)) {
                continue;
            }
            if ("ANNULLATA".equalsIgnoreCase(c.getStato())) {
                continue;
            }
            if (c.getAutista().equals(autista)) {
                boolean sovrapposizione = !(arrivo.isBefore(c.getDataOraPartenza()) || arrivo.isEqual(c.getDataOraPartenza()) ||
                                            partenza.isAfter(c.getDataOraArrivoPrevisto()) || partenza.isEqual(c.getDataOraArrivoPrevisto()));
                if (sovrapposizione) {
                    return false;
                }
            }
        }
        return true;
    }
}
