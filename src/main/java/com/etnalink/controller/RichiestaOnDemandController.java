package com.etnalink.controller;

import com.etnalink.dominio.*;
import com.etnalink.generator.ClockProvider;
import com.etnalink.generator.CodiceCorsaGenerator;
import com.etnalink.generator.CodiceRichiestaOnDemandGenerator;
import com.etnalink.strategy.ApprovazioneOnDemandAutomaticaStrategy;
import com.etnalink.strategy.ApprovazioneOnDemandManualeStrategy;
import com.etnalink.strategy.IPoliticaApprovazioneOnDemand;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller dedicato al caso d'uso UC13 (Richiesta autobus on-demand, RD7).
 * Verifica il raggiungimento della soglia minima di partecipanti, l'esistenza di almeno un autista
 * disponibile in fascia di straordinario e applica il pattern Strategy (IPoliticaApprovazioneOnDemand)
 * insieme allo State Pattern (IStatoRichiestaOnDemand) per distinguere tra approvazione
 * automatica (tratte ordinarie + mezzo STANDARD) e approvazione manuale (percorsi speciali o mezzo VIP).
 */
public class RichiestaOnDemandController {

    public static final int SOGLIA_MINIMA_PARTECIPANTI = 10;

    private final EtnaLink etnaLink;

    public RichiestaOnDemandController(EtnaLink etnaLink) {
        this.etnaLink = etnaLink;
    }

    public RichiestaOnDemand creaRichiestaOnDemand(Viaggiatore viaggiatore, String codiceLinea,
                                                   List<Tratta> tratteScelte, String tipologiaMezzo,
                                                   int numeroPartecipanti, LocalDateTime dataOraPartenza,
                                                   LocalDateTime dataOraArrivo) {
        if (viaggiatore == null) {
            throw new IllegalArgumentException("Il viaggiatore richiedente è obbligatorio.");
        }
        Linea linea = etnaLink.trovaLinea(codiceLinea);
        if (linea == null || !"ATTIVA".equalsIgnoreCase(linea.getStato())) {
            throw new IllegalStateException("La linea di riferimento non esiste o non è in stato ATTIVA.");
        }
        if (tratteScelte == null || tratteScelte.isEmpty()) {
            throw new IllegalArgumentException("È necessario specificare almeno una tratta per il viaggio on-demand.");
        }
        if (tipologiaMezzo == null || (!"STANDARD".equalsIgnoreCase(tipologiaMezzo.trim()) && !"VIP".equalsIgnoreCase(tipologiaMezzo.trim()))) {
            throw new IllegalArgumentException("Tipologia mezzo non valida: specificare STANDARD oppure VIP.");
        }
        if (numeroPartecipanti <= SOGLIA_MINIMA_PARTECIPANTI) {
            throw new IllegalArgumentException("Numero di partecipanti (" + numeroPartecipanti
                    + ") inferiore alla soglia minima fissata (" + SOGLIA_MINIMA_PARTECIPANTI + ") (RD7).");
        }

        LocalDateTime now = ClockProvider.getInstance().now();
        if (dataOraPartenza == null || !dataOraPartenza.isAfter(now)) {
            throw new IllegalArgumentException("La data/ora di partenza deve risiedere nel futuro.");
        }
        if (dataOraArrivo == null || !dataOraArrivo.isAfter(dataOraPartenza)) {
            throw new IllegalArgumentException("La data/ora di arrivo deve essere successiva alla partenza.");
        }

        // Ricerca di almeno un autista disponibile in straordinario e libero da sovrapposizioni (RD7)
        Autista autistaIdoneo = trovaAutistaDisponibileInStraordinario(dataOraPartenza, dataOraArrivo);
        if (autistaIdoneo == null) {
            throw new IllegalStateException("Nessun autista disponibile in fascia di straordinario per l'intervallo richiesto (RD7).");
        }

        String codice = CodiceRichiestaOnDemandGenerator.getInstance().generateCodice();
        RichiestaOnDemand richiesta = new RichiestaOnDemand(
                codice, viaggiatore, linea, tratteScelte, tipologiaMezzo.trim().toUpperCase(),
                numeroPartecipanti, dataOraPartenza, dataOraArrivo, autistaIdoneo
        );

        // Selezione dinamica della politica di approvazione tramite Strategy Pattern (RD7)
        boolean tratteOrdinarie = linea.comprendeTutteLeTratte(tratteScelte);
        boolean mezzoStandard = "STANDARD".equalsIgnoreCase(tipologiaMezzo.trim());

        IPoliticaApprovazioneOnDemand politica;
        if (tratteOrdinarie && mezzoStandard) {
            politica = new ApprovazioneOnDemandAutomaticaStrategy();
        } else {
            politica = new ApprovazioneOnDemandManualeStrategy();
        }
        politica.applicaPolitica(richiesta);

        etnaLink.addRichiestaOnDemand(richiesta);

        if ("APPROVATA".equalsIgnoreCase(richiesta.getStato())) {
            generaCorsaOnDemandDaRichiesta(richiesta);
            viaggiatore.riceviNotifica(new Notifica(
                    "ON_DEMAND_APPROVATA",
                    "La richiesta on-demand " + richiesta.getCodice() + " è stata approvata automaticamente.",
                    now
            ));
        }

        return richiesta;
    }

    public RichiestaOnDemand approvaRichiestaOnDemand(String codiceRichiesta) {
        RichiestaOnDemand richiesta = etnaLink.trovaRichiestaOnDemand(codiceRichiesta);
        if (richiesta == null) {
            throw new IllegalArgumentException("Richiesta on-demand " + codiceRichiesta + " non trovata.");
        }

        richiesta.approva();
        generaCorsaOnDemandDaRichiesta(richiesta);

        if (richiesta.getViaggiatoreRichiedente() != null) {
            richiesta.getViaggiatoreRichiedente().riceviNotifica(new Notifica(
                    "ON_DEMAND_APPROVATA",
                    "La richiesta on-demand " + richiesta.getCodice() + " è stata approvata dall'amministratore.",
                    ClockProvider.getInstance().now()
            ));
        }
        return richiesta;
    }

    public RichiestaOnDemand rifiutaRichiestaOnDemand(String codiceRichiesta, String motivazione) {
        RichiestaOnDemand richiesta = etnaLink.trovaRichiestaOnDemand(codiceRichiesta);
        if (richiesta == null) {
            throw new IllegalArgumentException("Richiesta on-demand " + codiceRichiesta + " non trovata.");
        }

        richiesta.rifiuta(motivazione);

        if (richiesta.getViaggiatoreRichiedente() != null) {
            richiesta.getViaggiatoreRichiedente().riceviNotifica(new Notifica(
                    "ON_DEMAND_RIFIUTATA",
                    "La richiesta on-demand " + richiesta.getCodice() + " è stata rifiutata: " + richiesta.getMotivazioneRifiuto(),
                    ClockProvider.getInstance().now()
            ));
        }
        return richiesta;
    }

    public List<RichiestaOnDemand> getRichiesteInAttesa() {
        List<RichiestaOnDemand> res = new ArrayList<>();
        for (RichiestaOnDemand r : etnaLink.getRichiesteOnDemand()) {
            if ("IN_ATTESA".equalsIgnoreCase(r.getStato())) {
                res.add(r);
            }
        }
        return res;
    }

    public List<RichiestaOnDemand> getRichiestePerViaggiatore(Viaggiatore viaggiatore) {
        List<RichiestaOnDemand> res = new ArrayList<>();
        if (viaggiatore == null) return res;
        for (RichiestaOnDemand r : etnaLink.getRichiesteOnDemand()) {
            if (viaggiatore.equals(r.getViaggiatoreRichiedente())) {
                res.add(r);
            }
        }
        return res;
    }

    private Autista trovaAutistaDisponibileInStraordinario(LocalDateTime partenza, LocalDateTime arrivo) {
        GestioneCorseController corseCtrl = etnaLink.getGestioneCorseController();
        for (Autista aut : etnaLink.getAutisti()) {
            if (!aut.isDisponibileInFascia(partenza, arrivo, "STRAORDINARIO")) {
                continue;
            }
            if (!corseCtrl.verificaDisponibilitaAutista(aut, partenza, arrivo, null)) {
                continue;
            }
            boolean giaImpegnatoOnDemand = false;
            for (RichiestaOnDemand r : etnaLink.getRichiesteOnDemand()) {
                if ("RIFIUTATA".equalsIgnoreCase(r.getStato())) {
                    continue;
                }
                if (aut.equals(r.getAutistaAssegnato())) {
                    boolean overlap = !(arrivo.isBefore(r.getDataOraPartenza()) || arrivo.isEqual(r.getDataOraPartenza())
                            || partenza.isAfter(r.getDataOraArrivo()) || partenza.isEqual(r.getDataOraArrivo()));
                    if (overlap) {
                        giaImpegnatoOnDemand = true;
                        break;
                    }
                }
            }
            if (!giaImpegnatoOnDemand) {
                return aut;
            }
        }
        return null;
    }

    private void generaCorsaOnDemandDaRichiesta(RichiestaOnDemand richiesta) {
        Autobus busScelto = null;
        for (Autobus b : etnaLink.getAutobus()) {
            if (b.getTipologia().equalsIgnoreCase(richiesta.getTipologiaMezzo())
                    && etnaLink.getGestioneCorseController().verificaDisponibilitaAutobus(
                    b, richiesta.getDataOraPartenza(), richiesta.getDataOraArrivo(), null)) {
                busScelto = b;
                break;
            }
        }
        if (busScelto == null && !etnaLink.getAutobus().isEmpty()) {
            busScelto = etnaLink.getAutobus().get(0);
        }

        String codiceCorsa = CodiceCorsaGenerator.getInstance().generateCodice();
        LocalDateTime terminePren = richiesta.getDataOraPartenza().minusMinutes(30);
        Corsa corsaExtra = new Corsa(
                codiceCorsa, "ON_DEMAND", "UNICA",
                richiesta.getDataOraPartenza(), richiesta.getDataOraArrivo(),
                terminePren, "PROGRAMMATA",
                richiesta.getLineaRiferimento(), busScelto, richiesta.getAutistaAssegnato()
        );
        if (busScelto != null) {
            corsaExtra.clonaMappaPosti(busScelto);
        }
        if (richiesta.getLineaRiferimento() != null) {
            richiesta.getLineaRiferimento().aggiungiCorsa(corsaExtra);
        }
        etnaLink.addCorsa(corsaExtra);
    }
}
