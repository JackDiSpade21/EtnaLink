package com.etnalink.state;

import com.etnalink.dominio.Prenotazione;

/**
 * Interfaccia State Pattern per la gestione del ciclo di vita di una Prenotazione (UC4, UC5).
 */
public interface IStatoPrenotazione {

    void convalida(Prenotazione prenotazione, int postoOccupato);

    void erogaIndennizzo(Prenotazione prenotazione, double importoVoucher);

    void annulla(Prenotazione prenotazione);

    String getNomeStato();
}
