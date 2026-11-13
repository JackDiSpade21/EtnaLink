package com.etnalink.state;

import com.etnalink.dominio.Prenotazione;

/**
 * Stato terminale di una prenotazione annullata ("ANNULLATA").
 * Inibisce qualsiasi operazione di convalida, indennizzo o nuovo annullamento.
 */
public class PrenotazioneAnnullataState implements IStatoPrenotazione {

    @Override
    public void convalida(Prenotazione prenotazione, int postoOccupato) {
        throw new IllegalStateException("Operazione non consentita: impossibile convalidare un titolo annullato.");
    }

    @Override
    public void erogaIndennizzo(Prenotazione prenotazione, double importoVoucher) {
        throw new IllegalStateException("Operazione non consentita: impossibile indennizzare una prenotazione annullata.");
    }

    @Override
    public void annulla(Prenotazione prenotazione) {
        throw new IllegalStateException("Operazione non consentita: la prenotazione risulta già annullata.");
    }

    @Override
    public String getNomeStato() {
        return "ANNULLATA";
    }
}
