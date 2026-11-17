package com.etnalink.state;

import com.etnalink.dominio.RichiestaOnDemand;

/**
 * Interfaccia State (GoF State Pattern) per la gestione del ciclo di vita di una RichiestaOnDemand.
 */
public interface IStatoRichiestaOnDemand {

    void approva(RichiestaOnDemand richiesta);

    void rifiuta(RichiestaOnDemand richiesta, String motivazione);

    String getNomeStato();
}
