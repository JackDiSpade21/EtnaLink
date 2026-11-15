package com.etnalink.controller;

import com.etnalink.dominio.FattoreTerritoriale;
import com.etnalink.dominio.Linea;
import com.etnalink.dominio.Tratta;
import com.etnalink.factory.LineaFactory;

import java.util.List;

/**
 * Controller applicativo dedicato alla gestione del caso d'uso UC9
 * (Gestione Tratte, Linee in Bozza e Parametri Tariffari Territoriali).
 */
public class GestioneReteController {

    private final EtnaLink etnaLink;

    public GestioneReteController(EtnaLink etnaLink) {
        this.etnaLink = etnaLink;
    }

    public Linea creaLineaInBozza(String nome, String tipologia) {
        Linea linea = LineaFactory.creaLineaInBozza(nome, tipologia);
        etnaLink.addLinea(linea);
        return linea;
    }

    public Tratta aggiungiTrattaALinea(String codiceLinea, String partenza, String destinazione,
                                       double chilometri, double prezzoEuroKm,
                                       List<FattoreTerritoriale> fattoriTerritoriali) {
        Linea linea = etnaLink.trovaLinea(codiceLinea);
        if (linea == null) {
            throw new IllegalArgumentException("Linea non trovata: " + codiceLinea);
        }

        if (!"BOZZA".equalsIgnoreCase(linea.getStato())) {
            throw new IllegalStateException("Modifica rifiutata: una volta resa ATTIVA, la composizione delle tratte della linea non può più essere modificata (RD6).");
        }

        if (partenza == null || partenza.trim().isEmpty() ||
            destinazione == null || destinazione.trim().isEmpty() ||
            partenza.trim().equalsIgnoreCase(destinazione.trim())) {
            throw new IllegalArgumentException("Località di partenza e destinazione non valide o coincidenti.");
        }

        if (chilometri <= 0.0 || prezzoEuroKm <= 0.0) {
            throw new IllegalArgumentException("Chilometri e prezzo euro/km devono essere strettamente positivi.");
        }

        Tratta tratta = new Tratta(partenza.trim(), destinazione.trim(), chilometri, prezzoEuroKm);
        if (fattoriTerritoriali != null) {
            for (FattoreTerritoriale f : fattoriTerritoriali) {
                if (f == null || f.getNome() == null || f.getNome().trim().isEmpty() || f.getCoefficienteMaggiorazione() < 0.0) {
                    throw new IllegalArgumentException("Fattore territoriale non valido.");
                }
                tratta.aggiungiFattoreTerritoriale(f);
            }
        }

        linea.aggiungiTratta(tratta);
        return tratta;
    }

    public Linea attivaLinea(String codiceLinea) {
        Linea linea = etnaLink.trovaLinea(codiceLinea);
        if (linea == null) {
            throw new IllegalArgumentException("Linea non trovata: " + codiceLinea);
        }

        if (!"BOZZA".equalsIgnoreCase(linea.getStato())) {
            throw new IllegalStateException("La linea " + codiceLinea + " non si trova in stato di BOZZA.");
        }

        if (linea.getTratte().isEmpty()) {
            throw new IllegalStateException("Impossibile attivare la linea " + codiceLinea + ": deve comprendere almeno una tratta.");
        }

        linea.setStato("ATTIVA");
        return linea;
    }
}
