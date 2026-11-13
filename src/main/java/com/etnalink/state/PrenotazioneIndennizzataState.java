package com.etnalink.state;

import com.etnalink.dominio.Prenotazione;

/**
 * Stato terminale di una prenotazione su cui è già stato erogato il voucher di indennizzo ("INDENNIZZATA").
 * Previene doppi rimborsi, ulteriori convalide o annullamenti.
 */
public class PrenotazioneIndennizzataState implements IStatoPrenotazione {

    @Override
    public void convalida(Prenotazione prenotazione, int postoOccupato) {
        throw new IllegalStateException("Operazione non consentita: il titolo appartiene a una corsa già conclusa e indennizzata.");
    }

    @Override
    public void erogaIndennizzo(Prenotazione prenotazione, double importoVoucher) {
        throw new IllegalStateException("Operazione non consentita: indennizzo già erogato per questa prenotazione.");
    }

    @Override
    public void annulla(Prenotazione prenotazione) {
        throw new IllegalStateException("Operazione non consentita: impossibile annullare una prenotazione già indennizzata.");
    }

    @Override
    public String getNomeStato() {
        return "INDENNIZZATA";
    }
}
