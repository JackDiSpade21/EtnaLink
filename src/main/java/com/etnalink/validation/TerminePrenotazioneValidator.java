package com.etnalink.validation;

import com.etnalink.dominio.Corsa;

/**
 * Valida che la corsa si trovi nello stato PROGRAMMATA e che la data/ora corrente
 * non superi il termine limite stabilito per le prenotazioni (R7).
 */
public class TerminePrenotazioneValidator extends AbstractPrenotazioneValidator {

    @Override
    public boolean validate(PrenotazioneContext ctx) {
        if (ctx == null || ctx.getCorsa() == null) {
            throw new IllegalArgumentException("Contesto o corsa non validi.");
        }

        Corsa corsa = ctx.getCorsa();
        if (!"PROGRAMMATA".equalsIgnoreCase(corsa.getStato())) {
            throw new IllegalStateException("Prenotazione non consentita: la corsa " + corsa.getCodice() +
                    " è nello stato " + corsa.getStato() + " (richiesto PROGRAMMATA).");
        }

        if (corsa.getTerminePrenotazione() != null && ctx.getDataOraCorrente() != null) {
            if (ctx.getDataOraCorrente().isAfter(corsa.getTerminePrenotazione())) {
                throw new IllegalStateException("Termine limite per le prenotazioni scaduto il " +
                        corsa.getTerminePrenotazione());
            }
        }

        return checkNext(ctx);
    }
}
