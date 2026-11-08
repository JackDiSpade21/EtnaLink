package com.etnalink.generator;

/**
 * Singleton / Pure Fabrication per la generazione sequenziale e univoca
 * dei codici identificativi delle corse programmate.
 */
public class CodiceCorsaGenerator {

    private static CodiceCorsaGenerator instance;
    private int counter = 1;

    private CodiceCorsaGenerator() {}

    public static synchronized CodiceCorsaGenerator getInstance() {
        if (instance == null) {
            instance = new CodiceCorsaGenerator();
        }
        return instance;
    }

    public synchronized String generateCodice() {
        return String.format("CRS-%04d", counter++);
    }

    public synchronized void reset() {
        counter = 1;
    }
}
