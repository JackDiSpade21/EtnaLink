package com.etnalink.generator;

/**
 * Singleton / Pure Fabrication per la generazione sequenziale e univoca
 * dei codici identificativi delle linee di trasporto.
 */
public class CodiceLineaGenerator {

    private static CodiceLineaGenerator instance;
    private int counter = 1;

    private CodiceLineaGenerator() {}

    public static synchronized CodiceLineaGenerator getInstance() {
        if (instance == null) {
            instance = new CodiceLineaGenerator();
        }
        return instance;
    }

    public synchronized String generateCodice() {
        return String.format("LIN-%04d", counter++);
    }

    public synchronized void reset() {
        counter = 1;
    }
}
