package com.etnalink.controller;

import com.etnalink.dominio.Autobus;
import com.etnalink.dominio.Posto;
import com.etnalink.generator.ClockProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GestioneFlottaControllerTest {

    private EtnaLink etnaLink;
    private GestioneFlottaController flottaController;

    @BeforeEach
    void setUp() {
        EtnaLink.resetInstance();
        ClockProvider.getInstance().setFixedClock(LocalDateTime.of(2026, 8, 10, 8, 0));
        etnaLink = EtnaLink.getInstance();
        etnaLink.inizializzaDatiDiBase();
        flottaController = etnaLink.getGestioneFlottaController();
    }

    @AfterEach
    void tearDown() {
        EtnaLink.resetInstance();
    }

    @Test
    void testAggiungiModificaERimuoviAutobusLibero() {
        List<Posto> mappa = Arrays.asList(
                new Posto(1, "PREMIUM", "FINESTRINO"),
                new Posto(2, "PREMIUM", "TAVOLINO"),
                new Posto(3, "SEMPLICE", "STANDARD")
        );

        Autobus nuovo = flottaController.aggiungiAutobus("ETN555XY", "VIP", 3, mappa);
        assertNotNull(etnaLink.trovaAutobus("ETN555XY"));
        assertEquals("VIP", nuovo.getTipologia());

        // Targa duplicata -> eccezione
        assertThrows(IllegalArgumentException.class,
                () -> flottaController.aggiungiAutobus("ETN555XY", "VIP", 3, mappa));

        // Modifica in STANDARD con 2 posti
        List<Posto> nuovaMappa = Arrays.asList(
                new Posto(1, "SEMPLICE", "FINESTRINO"),
                new Posto(2, "SEMPLICE", "STANDARD")
        );
        Autobus modificato = flottaController.modificaAutobus("ETN555XY", "STANDARD", 2, nuovaMappa);
        assertEquals("STANDARD", modificato.getTipologia());
        assertEquals(2, modificato.getCapienza());

        // Rimozione mezzo non impegnato
        assertTrue(flottaController.rimuoviAutobus("ETN555XY"));
        assertNull(etnaLink.trovaAutobus("ETN555XY"));
    }

    @Test
    void testRimuoviAutobusImpegnatoInCorsaLanciaEccezione() {
        etnaLink.getGestioneCorseController().creaCorsa(
                "LIN-01", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(2026, 8, 11, 9, 0),
                LocalDateTime.of(2026, 8, 11, 10, 30),
                LocalDateTime.of(2026, 8, 11, 8, 30),
                "AA123BB", "VRDGPP75C12C351Y"
        );

        assertThrows(IllegalStateException.class,
                () -> flottaController.rimuoviAutobus("AA123BB"));
    }
}
