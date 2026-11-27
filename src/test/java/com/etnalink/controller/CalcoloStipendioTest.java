package com.etnalink.controller;

import com.etnalink.dominio.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CalcoloStipendioTest {

    private CatalogoAziendale catalogo;
    private GestioneAutistiController controller;
    private Autista autista;
    private Linea linea;
    private Autobus autobus;

    @BeforeEach
    void setUp() {
        catalogo = new CatalogoAziendale();
        controller = new GestioneAutistiController(catalogo);
        autista = new Autista("Giuseppe", "Verdi", "autista@etnalink.it", "Aut2026!", "VRDGPP75C12C351Y", 1850.0);
        catalogo.addAutista(autista);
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
        catalogo.addCorsa(corsaOrdinaria);

        double oreExtra = controller.calcolaOreStraordinarioMensili(autista.getCodiceFiscale(), 6, 2026);
        double stipendio = controller.calcolaStipendioMensile(autista.getCodiceFiscale(), 6, 2026);

        assertEquals(0.0, oreExtra);
        assertEquals(1850.0, stipendio);
    }

    @Test
    void testStipendioConCorseOnDemandSommaMaggiorazioneOrariaEIgnoraAnnullate() {
        Corsa extraValida = new Corsa(
                "CRS-0002", "ON_DEMAND", "UNICA",
                LocalDateTime.of(2026, 6, 10, 14, 0),
                LocalDateTime.of(2026, 6, 10, 16, 0),
                LocalDateTime.of(2026, 6, 10, 12, 0),
                "COMPLETATA", linea, autobus, autista
        );
        Corsa extraSeconda = new Corsa(
                "CRS-0003", "ON_DEMAND", "UNICA",
                LocalDateTime.of(2026, 6, 12, 17, 0),
                LocalDateTime.of(2026, 6, 12, 18, 30),
                LocalDateTime.of(2026, 6, 12, 15, 0),
                "PROGRAMMATA", linea, autobus, autista
        );
        Corsa extraAnnullata = new Corsa(
                "CRS-0004", "ON_DEMAND", "UNICA",
                LocalDateTime.of(2026, 6, 15, 14, 0),
                LocalDateTime.of(2026, 6, 15, 18, 0),
                LocalDateTime.of(2026, 6, 15, 12, 0),
                "ANNULLATA", linea, autobus, autista
        );

        catalogo.addCorsa(extraValida);
        catalogo.addCorsa(extraSeconda);
        catalogo.addCorsa(extraAnnullata);

        double oreExtra = controller.calcolaOreStraordinarioMensili(autista.getCodiceFiscale(), 6, 2026);
        double stipendio = controller.calcolaStipendioMensile(autista.getCodiceFiscale(), 6, 2026);

        assertEquals(3.5, oreExtra);
        assertEquals(1850.0 + 87.50, stipendio);
    }

    @Test
    void testCalcoloConMeseOAutistaNonValidiLanciaEccezione() {
        assertThrows(IllegalArgumentException.class, () ->
                controller.calcolaStipendioMensile(null, 6, 2026)
        );
        assertThrows(IllegalArgumentException.class, () ->
                controller.calcolaStipendioMensile(autista.getCodiceFiscale(), 0, 2026)
        );
        assertThrows(IllegalArgumentException.class, () ->
                controller.calcolaStipendioMensile(autista.getCodiceFiscale(), 13, 2026)
        );
    }
}
