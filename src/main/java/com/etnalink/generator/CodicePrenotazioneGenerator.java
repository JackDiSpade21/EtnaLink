package com.etnalink.generator;

/**
 * Singleton / Pure Fabrication per la generazione sequenziale e univoca
 * dei codici identificativi delle prenotazioni di viaggio.
 */
public class CodicePrenotazioneGenerator {

    private static CodicePrenotazioneGenerator instance;
    private int counter = 1;

    private CodicePrenotazioneGenerator() {}

    public static synchronized CodicePrenotazioneGenerator getInstance() {
        if (instance == null) {
            instance = new CodicePrenotazioneGenerator();
        }
        return instance;
    }

    public synchronized String generateCodice() {
        return String.format("PRN-%04d", counter++);
    }

    public synchronized void reset() {
        counter = 1;
    }
}
