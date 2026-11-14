package com.etnalink.strategy;

import com.etnalink.dominio.Posto;
import com.etnalink.dominio.Prenotazione;
import com.etnalink.dominio.Tratta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IndennizzoStrategyTest {

    private ICalcoloIndennizzoRitardoStrategy strategy;
    private Prenotazione prenotazioneDieciEuro;

    @BeforeEach
    void setUp() {
        strategy = new CalcoloIndennizzoProporzionaleStrategy();
        Tratta tratta = new Tratta("Catania", "Rifugio Sapienza", 37.5, 0.20);
        Posto posto = new Posto(1, "SEMPLICE", "STANDARD");
        prenotazioneDieciEuro = new Prenotazione("PRN-0001", "BIGLIETTO_SINGOLO", 10.0,
                LocalDateTime.of(2026, 8, 10, 8, 0), "VALIDA",
                null, null, tratta, posto, null);
    }

    @Test
    void testRitardoEntroSoglia29E30MinutiRestituisceZero() {
        // BVA: sotto soglia (29 min) ed esattamente sulla soglia (30 min) -> 0.0 euro
        assertEquals(0.0, strategy.calcolaIndennizzo(prenotazioneDieciEuro, 0), 0.001);
        assertEquals(0.0, strategy.calcolaIndennizzo(prenotazioneDieciEuro, 29), 0.001);
        assertEquals(0.0, strategy.calcolaIndennizzo(prenotazioneDieciEuro, 30), 0.001);
    }

    @Test
    void testRitardo31MinutiAttivaIndennizzoProporzionale() {
        // BVA: appena oltre soglia (31 min) -> 31 * 0.05 = 1.55 euro (< 30% di 10.0 = 3.00 euro)
        assertEquals(1.55, strategy.calcolaIndennizzo(prenotazioneDieciEuro, 31), 0.001);
        assertEquals(2.00, strategy.calcolaIndennizzo(prenotazioneDieciEuro, 40), 0.001);
    }

    @Test
    void testTettoMassimo30PercentoCostoBiglietto() {
        // BVA: a 60 min (3.00 euro) e 120 min (6.00 euro -> bloccato al cap del 30% = 3.00 euro)
        assertEquals(3.00, strategy.calcolaIndennizzo(prenotazioneDieciEuro, 60), 0.001);
        assertEquals(3.00, strategy.calcolaIndennizzo(prenotazioneDieciEuro, 120), 0.001);
    }
}
