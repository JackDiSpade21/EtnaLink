package com.etnalink.strategy;

import com.etnalink.dominio.RichiestaOnDemand;

/**
 * Strategia di approvazione automatica (RD7): applicata quando la richiesta on-demand
 * riguarda esclusivamente tratte ordinarie della linea e impiega un autobus di classe STANDARD.
 */
public class ApprovazioneOnDemandAutomaticaStrategy implements IPoliticaApprovazioneOnDemand {

    @Override
    public void applicaPolitica(RichiestaOnDemand richiesta) {
        if (richiesta != null) {
            richiesta.approva();
        }
    }
}
