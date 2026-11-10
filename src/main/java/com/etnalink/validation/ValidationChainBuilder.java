package com.etnalink.validation;

/**
 * Builder per la composizione modulare della catena di validazione (Chain of Responsibility).
 */
public class ValidationChainBuilder {

    private PrenotazioneValidator head;
    private PrenotazioneValidator tail;

    public ValidationChainBuilder addValidator(PrenotazioneValidator validator) {
        if (head == null) {
            head = validator;
            tail = validator;
        } else {
            tail.setNext(validator);
            tail = validator;
        }
        return this;
    }

    public PrenotazioneValidator build() {
        return head;
    }

    /**
     * Costruisce la catena di validazione standard dell'Iterazione 1:
     * 1. TerminePrenotazioneValidator (R7)
     * 2. CapienzaEPostoValidator (R7)
     * 3. PrenotazioneDuplicataValidator (R8)
     * 4. ValiditaAbbonamentoValidator (R4, R9)
     */
    public static PrenotazioneValidator buildDefaultChain() {
        return new ValidationChainBuilder()
                .addValidator(new TerminePrenotazioneValidator())
                .addValidator(new CapienzaEPostoValidator())
                .addValidator(new PrenotazioneDuplicataValidator())
                .addValidator(new ValiditaAbbonamentoValidator())
                .build();
    }
}
