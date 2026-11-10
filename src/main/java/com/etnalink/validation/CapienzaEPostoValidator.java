package com.etnalink.validation;

import com.etnalink.dominio.Corsa;

/**
 * Valida che il posto selezionato dal viaggiatore esista sull'autobus della corsa
 * e risulti attualmente libero (R7).
 */
public class CapienzaEPostoValidator extends AbstractPrenotazioneValidator {

    @Override
    public boolean validate(PrenotazioneContext ctx) {
        if (ctx == null || ctx.getCorsa() == null) {
            throw new IllegalArgumentException("Contesto o corsa non validi.");
        }

        Corsa corsa = ctx.getCorsa();
        int numeroPosto = ctx.getNumeroPosto();

        if (!corsa.isPostoLibero(numeroPosto)) {
            throw new IllegalStateException("Posto " + numeroPosto + " non disponibile o già occupato per la corsa " +
                    corsa.getCodice() + ".");
        }

        return checkNext(ctx);
    }
}
