package com.etnalink.factory;

import com.etnalink.dominio.Autobus;
import com.etnalink.dominio.Posto;

import java.util.List;

/**
 * Simple Factory / Pure Fabrication per la validazione e istanziazione controllata
 * dei veicoli della flotta aziendale (UC7, RD2).
 */
public class AutobusFactory {

    private AutobusFactory() {}

    public static Autobus creaAutobus(String targa, String tipologia, int capienza, List<Posto> mappaPosti) {
        if (targa == null || !targa.trim().toUpperCase().matches("^[A-Z0-9]{5,10}$")) {
            throw new IllegalArgumentException("Targa autobus non valida.");
        }
        if (tipologia == null) {
            throw new IllegalArgumentException("Tipologia autobus non specificata.");
        }
        String tipoNorm = tipologia.trim().toUpperCase();
        if (!"STANDARD".equals(tipoNorm) && !"VIP".equals(tipoNorm)) {
            throw new IllegalArgumentException("Tipologia autobus non riconosciuta: " + tipologia + ". Valori ammessi: STANDARD, VIP.");
        }
        if (capienza <= 0) {
            throw new IllegalArgumentException("La capienza dell'autobus deve essere maggiore di zero.");
        }
        if (mappaPosti == null || mappaPosti.size() != capienza) {
            throw new IllegalArgumentException("La mappa dei posti deve contenere esattamente " + capienza + " sedili.");
        }

        if ("VIP".equals(tipoNorm)) {
            boolean haPostiPremium = mappaPosti.stream()
                    .anyMatch(p -> p != null && "PREMIUM".equalsIgnoreCase(p.getTipologia()));
            if (!haPostiPremium) {
                throw new IllegalArgumentException("Un autobus di tipologia VIP deve includere almeno un posto PREMIUM nella mappa dei posti.");
            }
        }

        Autobus autobus = new Autobus(targa.trim().toUpperCase(), tipoNorm, capienza);
        for (Posto p : mappaPosti) {
            if (p == null || p.getNumero() <= 0) {
                throw new IllegalArgumentException("Posto non valido nella mappa del veicolo.");
            }
            autobus.aggiungiPosto(new Posto(p));
        }
        return autobus;
    }
}
