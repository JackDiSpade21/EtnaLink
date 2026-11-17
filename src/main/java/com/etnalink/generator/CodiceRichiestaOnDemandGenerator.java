package com.etnalink.generator;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Generatore progressivo e thread-safe di codici univoci per le richieste di autobus on-demand (Pattern Singleton & Pure Fabrication).
 */
public class CodiceRichiestaOnDemandGenerator {

    private static CodiceRichiestaOnDemandGenerator instance;
    private final AtomicInteger counter = new AtomicInteger(0);

    private CodiceRichiestaOnDemandGenerator() {
    }

    public static synchronized CodiceRichiestaOnDemandGenerator getInstance() {
        if (instance == null) {
            instance = new CodiceRichiestaOnDemandGenerator();
        }
        return instance;
    }

    public String generateCodice() {
        int next = counter.incrementAndGet();
        return String.format("OND-%04d", next);
    }

    public void reset() {
        counter.set(0);
    }
}
