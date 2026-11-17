package com.etnalink.strategy;

import com.etnalink.dominio.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CalcoloStipendioStrategyTest {

    private ICalcoloStipendioAutistaStrategy strategy;
    private Autista autista;
    private Linea linea;
    private Autobus autobus;

    @BeforeEach
    void setUp() {
        strategy = new CalcoloStipendioConStraordinariStrategy();
        autista = new Autista("Giuseppe", "Verdi", "VRDGPP75C12C351Y", 1850.0);
        linea = new Linea("LIN-01", "Catania - Etna Sud", "EXTRAURBANA", "ATTIVA");
        autobus = new Autobus("AA123BB", "STANDARD", 4);
    }

    @Test
    void testStipendioSenzaStraordinariRestituisceStipendioFissoBase() {
        Corsa corsaOrdinaria = new Corsa(
                "CRS-0001", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(2026, 6, 5, 8, 0),
                LocalDateTime.of(2026, 6, 5, 10, 0),
                LocalDateTime.of(2026, 6, 5, 7, 0),
                "COMPLETATA", linea, autobus, autista
        );

        double oreExtra = strategy.calcolaOreStraordinario(autista, List.of(corsaOrdinaria), 6, 2026);
        double stipendio = strategy.calcolaStipendioMensile(autista, List.of(corsaOrdinaria), 6, 2026);

        assertEquals(0.0, oreExtra);
        assertEquals(1850.0, stipendio);
    }

    @Test
    void testStipendioConCorseOnDemandSommaMaggiorazioneOrariaEIgnoraAnnullate() {
        // Corsa ON_DEMAND di 2 ore (14:00 - 16:00) -> 2 * 25.0 = 50.0 EUR
        Corsa extraValida = new Corsa(
                "CRS-0002", "ON_DEMAND", "UNICA",
                LocalDateTime.of(2026, 6, 10, 14, 0),
                LocalDateTime.of(2026, 6, 10, 16, 0),
                LocalDateTime.of(2026, 6, 10, 12, 0),
                "COMPLETATA", linea, autobus, autista
        );
        // Corsa ON_DEMAND di 1.5 ore (17:00 - 18:30) -> 1.5 * 25.0 = 37.50 EUR
        Corsa extraSeconda = new Corsa(
                "CRS-0003", "ON_DEMAND", "UNICA",
                LocalDateTime.of(2026, 6, 12, 17, 0),
                LocalDateTime.of(2026, 6, 12, 18, 30),
                LocalDateTime.of(2026, 6, 12, 15, 0),
                "PROGRAMMATA", linea, autobus, autista
        );
        // Corsa ON_DEMAND annullata -> non deve essere conteggiata
        Corsa extraAnnullata = new Corsa(
                "CRS-0004", "ON_DEMAND", "UNICA",
                LocalDateTime.of(2026, 6, 15, 14, 0),
                LocalDateTime.of(2026, 6, 15, 18, 0),
                LocalDateTime.of(2026, 6, 15, 12, 0),
                "ANNULLATA", linea, autobus, autista
        );

        List<Corsa> corse = List.of(extraValida, extraSeconda, extraAnnullata);
        double oreExtra = strategy.calcolaOreStraordinario(autista, corse, 6, 2026);
        double stipendio = strategy.calcolaStipendioMensile(autista, corse, 6, 2026);

        assertEquals(3.5, oreExtra);
        assertEquals(1850.0 + 87.50, stipendio);
    }

    @Test
    void testCalcoloConMeseOAutistaNonValidiLanciaEccezione() {
        assertThrows(IllegalArgumentException.class, () ->
                strategy.calcolaStipendioMensile(null, List.of(), 6, 2026)
        );
        assertThrows(IllegalArgumentException.class, () ->
                strategy.calcolaStipendioMensile(autista, List.of(), 0, 2026)
        );
        assertThrows(IllegalArgumentException.class, () ->
                strategy.calcolaStipendioMensile(autista, List.of(), 13, 2026)
        );
    }
}
