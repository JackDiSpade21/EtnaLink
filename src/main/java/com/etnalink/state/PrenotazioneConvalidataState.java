package com.etnalink.state;

import com.etnalink.dominio.Prenotazione;

/**
 * Stato di una prenotazione convalidata a bordo dall'Ispettore ("CONVALIDATA").
 * Impedisce doppie convalide o annullamenti tardivi, ma consente l'indennizzo per ritardo a fine corsa.
 */
public class PrenotazioneConvalidataState implements IStatoPrenotazione {

    @Override
    public void convalida(Prenotazione prenotazione, int postoOccupato) {
        throw new IllegalStateException("Operazione non consentita: il titolo è già stato convalidato a bordo.");
    }

    @Override
    public void erogaIndennizzo(Prenotazione prenotazione, double importoVoucher) {
        if (importoVoucher <= 0) {
            throw new IllegalArgumentException("Importo voucher non valido per l'indennizzo.");
        }
        prenotazione.setStatoObj(new PrenotazioneIndennizzataState());
    }

    @Override
    public void annulla(Prenotazione prenotazione) {
        throw new IllegalStateException("Operazione non consentita: impossibile annullare un titolo già convalidato a bordo.");
    }

    @Override
    public String getNomeStato() {
        return "CONVALIDATA";
    }
}
