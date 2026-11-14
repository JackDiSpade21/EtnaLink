package com.etnalink.strategy;

import com.etnalink.dominio.Prenotazione;

/**
 * Strategia standard per il calcolo proporzionale del voucher di indennizzo (RD5):
 * - Soglia di tolleranza: 30 minuti (nessun indennizzo fino a 30 minuti inclusi).
 * - Oltre 30 minuti: indennizzo proporzionale ai minuti di ritardo (0.05 euro/minuto),
 *   con tetto massimo invalicabile pari al 30% del valore del titolo.
 */
public class CalcoloIndennizzoProporzionaleStrategy implements ICalcoloIndennizzoRitardoStrategy {

    public static final int SOGLIA_MINUTI_TOLLERANZA = 30;
    public static final double TARIFFA_EURO_MINUTO = 0.05;
    public static final double TETTO_MASSIMO_PERCENTUALE = 0.30;

    @Override
    public double calcolaIndennizzo(Prenotazione prenotazione, int minutiRitardo) {
        if (prenotazione == null || minutiRitardo <= SOGLIA_MINUTI_TOLLERANZA) {
            return 0.0;
        }

        double baseValore = prenotazione.getImportoPagato();
        if (baseValore <= 0.0 && prenotazione.getTratta() != null) {
            baseValore = prenotazione.getTratta().calcolaPrezzoBase();
        }
        if (baseValore <= 0.0) {
            return 0.0;
        }

        double importoProporzionale = minutiRitardo * TARIFFA_EURO_PER_MINUTO();
        double tettoMassimo = baseValore * TETTO_MASSIMO_PERCENTUALE;
        double indennizzo = Math.min(importoProporzionale, tettoMassimo);
        return Math.round(indennizzo * 100.0) / 100.0;
    }

    private double TARIFFA_EURO_PER_MINUTO() {
        return TARIFFA_EURO_MINUTO;
    }
}
