package com.etnalink.validation;

/**
 * Scheletro astratto per gli anelli della catena di responsabilità.
 * Gestisce l'inoltro al validatore successivo.
 */
public abstract class AbstractPrenotazioneValidator implements PrenotazioneValidator {

    protected PrenotazioneValidator next;

    @Override
    public PrenotazioneValidator setNext(PrenotazioneValidator next) {
        this.next = next;
        return next;
    }

    protected boolean checkNext(PrenotazioneContext ctx) {
        if (next == null) {
            return true;
        }
        return next.validate(ctx);
    }
}
