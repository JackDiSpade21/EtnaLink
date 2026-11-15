package com.etnalink.controller;

import com.etnalink.dominio.FattoreTerritoriale;
import com.etnalink.dominio.Linea;
import com.etnalink.dominio.Tratta;
import com.etnalink.generator.ClockProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class GestioneReteControllerTest {

    private EtnaLink etnaLink;
    private GestioneReteController reteController;

    @BeforeEach
    void setUp() {
        EtnaLink.resetInstance();
        ClockProvider.getInstance().setFixedClock(LocalDateTime.of(2026, 8, 10, 8, 0));
        etnaLink = EtnaLink.getInstance();
        etnaLink.inizializzaDatiDiBase();
        reteController = etnaLink.getGestioneReteController();
    }

    @AfterEach
    void tearDown() {
        EtnaLink.resetInstance();
    }

    @Test
    void testCreaLineaInBozzaAggiungiTratteEAttiva() {
        Linea bozza = reteController.creaLineaInBozza("Catania - Zafferana Etnea", "EXTRAURBANA");
        assertEquals("LIN-0001", bozza.getCodice());
        assertEquals("BOZZA", bozza.getStato());

        Tratta tratta = reteController.aggiungiTrattaALinea(
                bozza.getCodice(), "Catania", "Zafferana Etnea", 26.0, 0.16,
                Collections.singletonList(new FattoreTerritoriale("COLLINARE_ETNEO", 0.15))
        );
        assertNotNull(tratta);
        assertEquals(1, bozza.getTratte().size());

        Linea attivata = reteController.attivaLinea(bozza.getCodice());
        assertEquals("ATTIVA", attivata.getStato());
    }

    @Test
    void testAggiungiTrattaALineaGiaAttivaLanciaEccezione() {
        // LIN-01 è già in stato ATTIVA -> RD6 vieta modifiche alla composizione delle tratte
        assertThrows(IllegalStateException.class,
                () -> reteController.aggiungiTrattaALinea(
                        "LIN-01", "Nicolosi", "Belpasso", 6.5, 0.15, Collections.emptyList()
                ));
    }

    @Test
    void testAttivaLineaSenzaTratteLanciaEccezione() {
        // LIN-03 è in stato BOZZA ma priva di tratte
        assertThrows(IllegalStateException.class,
                () -> reteController.attivaLinea("LIN-03"));
    }
}
