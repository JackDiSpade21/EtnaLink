package com.etnalink.controller;

import com.etnalink.dominio.CatalogoAziendale;
import com.etnalink.dominio.FattoreTerritoriale;
import com.etnalink.dominio.Linea;
import com.etnalink.dominio.Tratta;
import com.etnalink.generator.CodiceLineaGenerator;

import java.util.List;

/**
 * Controller dedicato alla gestione del caso d'uso UC9
 * (Gestione Tratte, Linee in Bozza e Parametri Tariffari Territoriali).
 * Applica GRASP Creator per l'istanziazione controllata di nuove linee in stato BOZZA (RD6).
 */
public class GestioneReteController {

    private final CatalogoAziendale catalogo;

    public GestioneReteController(CatalogoAziendale catalogo) {
        this.catalogo = catalogo;
    }

    public Linea creaLineaInBozza(String nome, String tipologia) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome della linea non può essere vuoto.");
        }
        if (tipologia == null) {
            throw new IllegalArgumentException("La tipologia della linea non può essere nulla.");
        }
        String tipoNorm = tipologia.trim().toUpperCase();
        if (!"URBANA".equals(tipoNorm) && !"EXTRAURBANA".equals(tipoNorm)) {
            throw new IllegalArgumentException("Tipologia linea non valida: " + tipologia + ". Valori ammessi: URBANA, EXTRAURBANA.");
        }

        String codice = CodiceLineaGenerator.getInstance().generateCodice();
        Linea linea = new Linea(codice, nome.trim(), tipoNorm, "BOZZA");
        catalogo.addLinea(linea);
        return linea;
    }

    public Tratta aggiungiTrattaALinea(String codiceLinea, String partenza, String destinazione,
                                       double chilometri, double prezzoEuroKm,
                                       List<FattoreTerritoriale> fattoriTerritoriali) {
        Linea linea = catalogo.trovaLinea(codiceLinea);
        if (linea == null) {
            throw new IllegalArgumentException("Linea non trovata: " + codiceLinea);
        }

        if (!linea.isInBozza()) {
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

        Tratta tratta = catalogo.trovaTratta(partenza.trim(), destinazione.trim());
        if (tratta == null) {
            tratta = new Tratta(partenza.trim(), destinazione.trim(), chilometri, prezzoEuroKm);
            if (fattoriTerritoriali != null) {
                for (FattoreTerritoriale f : fattoriTerritoriali) {
                    if (f == null || f.getNome() == null || f.getNome().trim().isEmpty() || f.getCoefficienteMaggiorazione() < 0.0) {
                        throw new IllegalArgumentException("Fattore territoriale non valido.");
                    }
                    tratta.aggiungiFattoreTerritoriale(f);
                }
            }
            catalogo.addTratta(tratta);
        }

        linea.aggiungiTratta(tratta);
        return tratta;
    }

    /**
     * Associa a una linea in stato BOZZA una tratta già presente nel catalogo aziendale
     */
    public Tratta associaTrattaEsistenteALinea(String codiceLinea, String partenza, String destinazione) {
        Linea linea = catalogo.trovaLinea(codiceLinea);
        if (linea == null) {
            throw new IllegalArgumentException("Linea non trovata: " + codiceLinea);
        }
        if (!linea.isInBozza()) {
            throw new IllegalStateException("Modifica rifiutata: una volta resa ATTIVA, la composizione delle tratte della linea non può più essere modificata (RD6).");
        }
        Tratta tratta = catalogo.trovaTratta(partenza, destinazione);
        if (tratta == null) {
            throw new IllegalArgumentException("Tratta non trovata nel catalogo: " + partenza + " - " + destinazione);
        }
        linea.aggiungiTratta(tratta);
        return tratta;
    }

    public Linea attivaLinea(String codiceLinea) {
        Linea linea = catalogo.trovaLinea(codiceLinea);
        if (linea == null) {
            throw new IllegalArgumentException("Linea non trovata: " + codiceLinea);
        }

        if (!linea.isInBozza()) {
            throw new IllegalStateException("La linea " + codiceLinea + " non si trova in stato di BOZZA.");
        }

        if (!linea.hasTratte()) {
            throw new IllegalStateException("Impossibile attivare la linea " + codiceLinea + ": deve comprendere almeno una tratta.");
        }

        linea.setStato("ATTIVA");
        return linea;
    }
}
