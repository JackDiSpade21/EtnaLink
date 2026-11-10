package com.etnalink.strategy;

import com.etnalink.dominio.Corsa;
import com.etnalink.dominio.Posto;
import com.etnalink.dominio.Tratta;
import com.etnalink.dominio.Viaggiatore;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Calcolo standard del prezzo del biglietto singolo:
 * 1. Determina il prezzo base della tratta (RD1: km * euroKm * fattori territoriali).
 * 2. Applica i supplementi per autobus VIP (+20%), fascia oraria serale (+15%) e posto Premium (+25%) (RD2).
 * 3. Applica la riduzione per agevolazione anagrafica (Under 12, Over 65), compleanno o disabilità (RD3).
 */
public class CalcoloPrezzoBigliettoStandardStrategy implements ICalcoloPrezzoBigliettoStrategy {

    @Override
    public double calcolaPrezzo(Tratta tratta, Corsa corsa, Posto posto, Viaggiatore viaggiatore, LocalDate dataRiferimento) {
        if (tratta == null) {
            throw new IllegalArgumentException("La tratta non può essere null.");
        }

        double prezzoBase = tratta.calcolaPrezzoBase();
        double sommaMaggiorazioni = 0.0;

        if (corsa != null) {
            // Supplemento autobus VIP (+20%)
            if (corsa.getAutobus() != null && "VIP".equalsIgnoreCase(corsa.getAutobus().getTipologia())) {
                sommaMaggiorazioni += 0.20;
            }

            // Supplemento fascia serale o notturna (+15%)
            if (corsa.getDataOraPartenza() != null) {
                LocalTime oraPartenza = corsa.getDataOraPartenza().toLocalTime();
                if (oraPartenza.isAfter(LocalTime.of(20, 0)) || oraPartenza.isBefore(LocalTime.of(6, 0))) {
                    sommaMaggiorazioni += 0.15;
                }
            }
        }

        // Supplemento posto Premium (+25%)
        if (posto != null && "PREMIUM".equalsIgnoreCase(posto.getTipologia())) {
            sommaMaggiorazioni += 0.25;
        }

        double prezzoMaggiorato = prezzoBase * (1.0 + sommaMaggiorazioni);

        // Riduzioni applicabili al profilo viaggiatore (RD3)
        double sconto = 0.0;
        if (viaggiatore != null) {
            sconto = viaggiatore.getScontoMassimoAgevolazioni(dataRiferimento);
        }

        double totale = Math.max(0.0, prezzoMaggiorato * (1.0 - sconto));
        return Math.round(totale * 100.0) / 100.0;
    }

    /**
     * Calcola il solo supplemento per posto Premium (+25% sul prezzo base della tratta)
     * applicato agli abbonati il cui piano non include posti Premium, tenendo conto delle
     * eventuali riduzioni spettanti al profilo del viaggiatore (UC3, RD2, RD3).
     */
    @Override
    public double calcolaSupplementoPostoPremium(Tratta tratta, Viaggiatore viaggiatore, LocalDate dataRiferimento) {
        if (tratta == null) {
            throw new IllegalArgumentException("La tratta non può essere null.");
        }

        double supplementoLordo = tratta.calcolaPrezzoBase() * 0.25;
        double sconto = 0.0;
        if (viaggiatore != null) {
            sconto = viaggiatore.getScontoMassimoAgevolazioni(dataRiferimento);
        }

        double totale = Math.max(0.0, supplementoLordo * (1.0 - sconto));
        return Math.round(totale * 100.0) / 100.0;
    }
}
