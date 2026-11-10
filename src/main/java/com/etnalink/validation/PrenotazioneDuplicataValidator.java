package com.etnalink.validation;

import com.etnalink.dominio.Corsa;
import com.etnalink.dominio.Prenotazione;
import com.etnalink.dominio.Viaggiatore;

/**
 * Valida che lo stesso viaggiatore non possieda già una prenotazione valida
 * per la medesima corsa (R8).
 */
public class PrenotazioneDuplicataValidator extends AbstractPrenotazioneValidator {

    @Override
    public boolean validate(PrenotazioneContext ctx) {
        if (ctx == null || ctx.getCorsa() == null) {
            throw new IllegalArgumentException("Contesto o corsa non validi.");
        }

        Viaggiatore viaggiatore = ctx.getViaggiatore();
        Corsa corsa = ctx.getCorsa();

        if (viaggiatore != null && corsa.getPrenotazioni() != null) {
            for (Prenotazione p : corsa.getPrenotazioni()) {
                if ("VALIDA".equalsIgnoreCase(p.getStato()) &&
                    p.getViaggiatore() != null &&
                    p.getViaggiatore().equals(viaggiatore)) {
                    throw new IllegalStateException("Il viaggiatore " + viaggiatore.getCodiceFiscale() +
                            " possiede già una prenotazione attiva per la corsa " + corsa.getCodice() + ".");
                }
            }
        }

        return checkNext(ctx);
    }
}
