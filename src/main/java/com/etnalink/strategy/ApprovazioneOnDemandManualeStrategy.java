package com.etnalink.strategy;

import com.etnalink.dominio.RichiestaOnDemand;
import com.etnalink.state.RichiestaInAttesaState;

/**
 * Strategia di approvazione manuale (RD7): applicata quando la richiesta on-demand
 * comprende tratte fuori standard (percorsi speciali) oppure richiede un autobus di classe VIP,
 * mantenendo la richiesta nello stato IN_ATTESA per la valutazione dell'Amministratore.
 */
public class ApprovazioneOnDemandManualeStrategy implements IPoliticaApprovazioneOnDemand {

    @Override
    public void applicaPolitica(RichiestaOnDemand richiesta) {
        if (richiesta != null) {
            richiesta.setStatoObj(new RichiestaInAttesaState());
        }
    }
}
