package com.etnalink.strategy;

import com.etnalink.dominio.Linea;
import com.etnalink.dominio.PoliticaAbbonamento;
import com.etnalink.dominio.Viaggiatore;
import com.etnalink.generator.ClockProvider;

/**
 * Strategia standard di calcolo costo abbonamento: applica lo sconto massimo
 * associato al viaggiatore sul prezzo di listino della formula.
 */
public class CalcoloCostoAbbonamentoStandardStrategy implements ICalcoloCostoAbbonamentoStrategy {

    @Override
    public double calcolaCosto(PoliticaAbbonamento politica, Viaggiatore viaggiatore, Linea linea) {
        if (politica == null) {
            throw new IllegalArgumentException("La politica di abbonamento non può essere null.");
        }
        double prezzoBase = politica.getPrezzoListino();
        double sconto = 0.0;
        if (viaggiatore != null) {
            sconto = viaggiatore.getScontoMassimoAgevolazioni(ClockProvider.getInstance().today());
        }
        double costoFinale = prezzoBase * (1.0 - sconto);
        return Math.round(costoFinale * 100.0) / 100.0;
    }
}
