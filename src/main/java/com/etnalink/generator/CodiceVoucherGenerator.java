package com.etnalink.generator;

/**
 * Singleton / Pure Fabrication per la generazione sequenziale e univoca
 * dei codici identificativi dei voucher di indennizzo.
 */
public class CodiceVoucherGenerator {

    private static CodiceVoucherGenerator instance;
    private int counter = 1;

    private CodiceVoucherGenerator() {}

    public static synchronized CodiceVoucherGenerator getInstance() {
        if (instance == null) {
            instance = new CodiceVoucherGenerator();
        }
        return instance;
    }

    public synchronized String generateCodice() {
        return String.format("VCH-%04d", counter++);
    }

    public synchronized void reset() {
        counter = 1;
    }
}
