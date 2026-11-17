package com.etnalink.state;

import com.etnalink.dominio.RichiestaOnDemand;

/**
 * Stato finale concreto (State Pattern) per una RichiestaOnDemand approvata.
 */
public class RichiestaApprovataState implements IStatoRichiestaOnDemand {

    @Override
    public void approva(RichiestaOnDemand richiesta) {
        throw new IllegalStateException("La richiesta on-demand " + richiesta.getCodice() + " è già nello stato APPROVATA.");
    }

    @Override
    public void rifiuta(RichiestaOnDemand richiesta, String motivazione) {
        throw new IllegalStateException("Impossibile rifiutare una richiesta on-demand già APPROVATA.");
    }

    @Override
    public String getNomeStato() {
        return "APPROVATA";
    }
}
