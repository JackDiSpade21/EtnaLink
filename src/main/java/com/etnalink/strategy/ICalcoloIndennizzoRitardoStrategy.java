package com.etnalink.strategy;

import com.etnalink.dominio.Prenotazione;

/**
 * Interfaccia Strategy per la determinazione dell'importo del voucher di indennizzo
 * a seguito di ritardo registrato a fine corsa (UC5, RD5).
 */
public interface ICalcoloIndennizzoRitardoStrategy {

    double calcolaIndennizzo(Prenotazione prenotazione, int minutiRitardo);
}
