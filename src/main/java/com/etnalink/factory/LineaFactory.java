package com.etnalink.factory;

import com.etnalink.dominio.Linea;
import com.etnalink.generator.CodiceLineaGenerator;

/**
 * Simple Factory / Pure Fabrication per la creazione controllata di nuove linee
 * di trasporto nello stato iniziale di BOZZA (UC9, RD6).
 */
public class LineaFactory {

    private LineaFactory() {}

    public static Linea creaLineaInBozza(String nome, String tipologia) {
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
        return new Linea(codice, nome.trim(), tipoNorm, "BOZZA");
    }
}
