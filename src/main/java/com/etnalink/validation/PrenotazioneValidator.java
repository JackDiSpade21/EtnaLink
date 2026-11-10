package com.etnalink.validation;

/**
 * Interfaccia comune per ciascun anello della catena di validazione delle prenotazioni
 * (Chain of Responsibility Pattern).
 */
public interface PrenotazioneValidator {
    boolean validate(PrenotazioneContext ctx);
    PrenotazioneValidator setNext(PrenotazioneValidator next);
}
