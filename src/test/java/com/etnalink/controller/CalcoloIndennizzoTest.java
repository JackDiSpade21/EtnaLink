package com.etnalink.controller;

import com.etnalink.dominio.CatalogoAziendale;
import com.etnalink.dominio.Posto;
import com.etnalink.dominio.Prenotazione;
import com.etnalink.dominio.Tratta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalcoloIndennizzoTest {

    private ControlloBordoController controller;
    private Prenotazione prenotazioneDieciEuro;

    @BeforeEach
    void setUp() {
        controller = new ControlloBordoController(new CatalogoAziendale());
        Tratta tratta = new Tratta("Catania", "Rifugio Sapienza", 37.5, 0.20);
        Posto posto = new Posto(1, "SEMPLICE", "STANDARD");
        prenotazioneDieciEuro = new Prenotazione("PRN-0001", "BIGLIETTO_SINGOLO", 10.0,
                LocalDateTime.of(2026, 8, 10, 8, 0), "VALIDA",
                null, null, tratta, posto, null);
    }

    @Test
    void testRitardoEntroSoglia29E30MinutiRestituisceZero() {
        assertEquals(0.0, controller.calcolaIndennizzoRitardo(prenotazioneDieciEuro, 0), 0.001);
        assertEquals(0.0, controller.calcolaIndennizzoRitardo(prenotazioneDieciEuro, 29), 0.001);
        assertEquals(0.0, controller.calcolaIndennizzoRitardo(prenotazioneDieciEuro, 30), 0.001);
    }

    @Test
    void testRitardo31MinutiAttivaIndennizzoProporzionale() {
        assertEquals(1.55, controller.calcolaIndennizzoRitardo(prenotazioneDieciEuro, 31), 0.001);
        assertEquals(2.00, controller.calcolaIndennizzoRitardo(prenotazioneDieciEuro, 40), 0.001);
    }

    @Test
    void testTettoMassimo30PercentoCostoBiglietto() {
        assertEquals(3.00, controller.calcolaIndennizzoRitardo(prenotazioneDieciEuro, 60), 0.001);
        assertEquals(3.00, controller.calcolaIndennizzoRitardo(prenotazioneDieciEuro, 120), 0.001);
    }
}
