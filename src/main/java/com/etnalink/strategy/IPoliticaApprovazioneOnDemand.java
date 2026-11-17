package com.etnalink.strategy;

import com.etnalink.dominio.RichiestaOnDemand;

/**
 * Interfaccia Strategy (GoF Strategy Pattern) per la politica di approvazione
 * delle richieste di autobus on-demand (UC13, RD7).
 */
public interface IPoliticaApprovazioneOnDemand {

    void applicaPolitica(RichiestaOnDemand richiesta);
}
