package com.etnalink.strategy;

import com.etnalink.dominio.Linea;
import com.etnalink.dominio.PoliticaAbbonamento;
import com.etnalink.dominio.Viaggiatore;

/**
 * Interfaccia per la strategia di calcolo del costo dell'abbonamento (Strategy Pattern).
 */
public interface ICalcoloCostoAbbonamentoStrategy {
    double calcolaCosto(PoliticaAbbonamento politica, Viaggiatore viaggiatore, Linea linea);
}
