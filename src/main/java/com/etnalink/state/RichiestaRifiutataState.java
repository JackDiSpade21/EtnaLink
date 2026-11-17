package com.etnalink.state;

import com.etnalink.dominio.RichiestaOnDemand;

/**
 * Stato finale concreto (State Pattern) per una RichiestaOnDemand rifiutata dall'amministratore.
 */
public class RichiestaRifiutataState implements IStatoRichiestaOnDemand {

    @Override
    public void approva(RichiestaOnDemand richiesta) {
        throw new IllegalStateException("Impossibile approvare una richiesta on-demand già RIFIUTATA.");
    }

    @Override
    public void rifiuta(RichiestaOnDemand richiesta, String motivazione) {
        throw new IllegalStateException("La richiesta on-demand " + richiesta.getCodice() + " è già nello stato RIFIUTATA.");
    }

    @Override
    public String getNomeStato() {
        return "RIFIUTATA";
    }
}
