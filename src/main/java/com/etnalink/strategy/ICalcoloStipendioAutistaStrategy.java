package com.etnalink.strategy;

import com.etnalink.dominio.Autista;
import com.etnalink.dominio.Corsa;

import java.util.List;

/**
 * Interfaccia Strategy (GoF Strategy Pattern) per il calcolo della retribuzione mensile
 * spettante a ciascun autista (UC16, RD8).
 */
public interface ICalcoloStipendioAutistaStrategy {

    double calcolaStipendioMensile(Autista autista, List<Corsa> corse, int mese, int anno);

    double calcolaOreStraordinario(Autista autista, List<Corsa> corse, int mese, int anno);
}
