package com.etnalink.state;

import com.etnalink.dominio.RichiestaOnDemand;

/**
 * Stato concreto (State Pattern) per una RichiestaOnDemand in attesa di valutazione
 * (o appena creata prima dell'applicazione della strategia di approvazione).
 */
public class RichiestaInAttesaState implements IStatoRichiestaOnDemand {

    @Override
    public void approva(RichiestaOnDemand richiesta) {
        richiesta.setStatoObj(new RichiestaApprovataState());
    }

    @Override
    public void rifiuta(RichiestaOnDemand richiesta, String motivazione) {
        if (motivazione == null || motivazione.trim().isEmpty()) {
            throw new IllegalArgumentException("La motivazione del rifiuto non può essere vuota.");
        }
        richiesta.setMotivazioneRifiuto(motivazione.trim());
        richiesta.setStatoObj(new RichiestaRifiutataState());
    }

    @Override
    public String getNomeStato() {
        return "IN_ATTESA";
    }
}
