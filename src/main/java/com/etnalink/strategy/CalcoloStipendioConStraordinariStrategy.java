package com.etnalink.strategy;

import com.etnalink.dominio.Autista;
import com.etnalink.dominio.Corsa;

import java.time.Duration;
import java.util.List;

/**
 * Implementazione concreta della strategia di calcolo dello stipendio mensile degli autisti (UC16, RD8).
 * Somma allo stipendio fisso contrattuale la maggiorazione economica maturata sulle ore di lavoro
 * straordinario effettuate sulle corse extra (ON_DEMAND) nel mese di riferimento.
 */
public class CalcoloStipendioConStraordinariStrategy implements ICalcoloStipendioAutistaStrategy {

    public static final double TARIFFA_ORARIA_STRAORDINARIO = 25.0;

    @Override
    public double calcolaStipendioMensile(Autista autista, List<Corsa> corse, int mese, int anno) {
        if (autista == null) {
            throw new IllegalArgumentException("Autista non può essere nullo.");
        }
        if (mese < 1 || mese > 12 || anno < 2000) {
            throw new IllegalArgumentException("Mese o anno di riferimento non validi.");
        }
        double oreExtra = calcolaOreStraordinario(autista, corse, mese, anno);
        double maggiorazione = oreExtra * TARIFFA_ORARIA_STRAORDINARIO;
        double totale = autista.getStipendioFisso() + maggiorazione;
        return Math.round(totale * 100.0) / 100.0;
    }

    @Override
    public double calcolaOreStraordinario(Autista autista, List<Corsa> corse, int mese, int anno) {
        if (autista == null || corse == null) {
            return 0.0;
        }
        double minutiTotali = 0.0;
        for (Corsa c : corse) {
            if (c.getAutista() == null || !c.getAutista().equals(autista)) {
                continue;
            }
            if ("ANNULLATA".equalsIgnoreCase(c.getStato())) {
                continue;
            }
            if (!"ON_DEMAND".equalsIgnoreCase(c.getTipologia())) {
                continue;
            }
            if (c.getDataOraPartenza() != null
                    && c.getDataOraPartenza().getMonthValue() == mese
                    && c.getDataOraPartenza().getYear() == anno) {
                var fine = c.getDataOraArrivoEffettivo() != null
                        ? c.getDataOraArrivoEffettivo()
                        : c.getDataOraArrivoPrevisto();
                if (fine != null && fine.isAfter(c.getDataOraPartenza())) {
                    minutiTotali += Duration.between(c.getDataOraPartenza(), fine).toMinutes();
                }
            }
        }
        return Math.round((minutiTotali / 60.0) * 100.0) / 100.0;
    }
}
