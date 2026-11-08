package com.etnalink.generator;

/**
 * Singleton / Pure Fabrication per la generazione sequenziale e univoca
 * dei codici identificativi di abbonamento.
 */
public class CodiceAbbonamentoGenerator {

    private static CodiceAbbonamentoGenerator instance;
    private int counter = 1;

    private CodiceAbbonamentoGenerator() {}

    public static synchronized CodiceAbbonamentoGenerator getInstance() {
        if (instance == null) {
            instance = new CodiceAbbonamentoGenerator();
        }
        return instance;
    }

    public synchronized String generateCodice() {
        return String.format("ABB-%04d", counter++);
    }

    public synchronized void reset() {
        counter = 1;
    }
}
