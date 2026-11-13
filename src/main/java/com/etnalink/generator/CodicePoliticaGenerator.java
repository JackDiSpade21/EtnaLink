package com.etnalink.generator;

/**
 * Singleton / Pure Fabrication per la generazione sequenziale e univoca
 * dei codici identificativi delle politiche di abbonamento.
 */
public class CodicePoliticaGenerator {

    private static CodicePoliticaGenerator instance;
    private int counter = 1;

    private CodicePoliticaGenerator() {}

    public static synchronized CodicePoliticaGenerator getInstance() {
        if (instance == null) {
            instance = new CodicePoliticaGenerator();
        }
        return instance;
    }

    public synchronized String generateCodice() {
        return String.format("POL-%04d", counter++);
    }

    public synchronized void reset() {
        counter = 1;
    }
}
