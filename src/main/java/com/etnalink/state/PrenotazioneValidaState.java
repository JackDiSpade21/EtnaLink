package com.etnalink.state;

import com.etnalink.dominio.Prenotazione;

/**
 * Stato iniziale di una prenotazione regolarmente emessa ("VALIDA").
 * Consente la convalida a bordo, l'indennizzo a fine corsa o l'annullamento nei termini.
 */
public class PrenotazioneValidaState implements IStatoPrenotazione {

    @Override
    public void convalida(Prenotazione prenotazione, int postoOccupato) {
        if (prenotazione.getPosto() == null || prenotazione.getPosto().getNumero() != postoOccupato) {
            throw new IllegalArgumentException("Convalida rifiutata: il posto occupato (" + postoOccupato +
                    ") non corrisponde al posto prenotato.");
        }
        prenotazione.setStatoObj(new PrenotazioneConvalidataState());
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
        prenotazione.setStatoObj(new PrenotazioneAnnullataState());
    }

    @Override
    public String getNomeStato() {
        return "VALIDA";
    }
}
