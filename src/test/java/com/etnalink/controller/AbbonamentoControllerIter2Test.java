package com.etnalink.controller;

import com.etnalink.dominio.PoliticaAbbonamento;
import com.etnalink.dominio.Viaggiatore;
import com.etnalink.generator.ClockProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class AbbonamentoControllerIter2Test {

    private EtnaLink etnaLink;
    private AbbonamentoController abbonamentoController;

    @BeforeEach
    void setUp() {
        EtnaLink.resetInstance();
        ClockProvider.getInstance().setFixedClock(LocalDateTime.of(2026, 8, 10, 8, 0));
        etnaLink = EtnaLink.getInstance();
        etnaLink.inizializzaDatiDiBase();
        abbonamentoController = etnaLink.getAbbonamentoController();
    }

    @AfterEach
    void tearDown() {
        EtnaLink.resetInstance();
    }

    @Test
    void testCreaEModificaPoliticaAbbonamento() {
        PoliticaAbbonamento creata = abbonamentoController.creaPoliticaAbbonamento(
                "LIN-01", "GIORNALIERO", 8.50, false, 2, 0
        );
        assertEquals("POL-0001", creata.getCodice());
        assertEquals("LIN-01", creata.getCodiceLinea());
        assertEquals("GIORNALIERO", creata.getDurata());
        assertEquals(8.50, creata.getPrezzoListino(), 0.001);

        PoliticaAbbonamento aggiornata = abbonamentoController.modificaPoliticaAbbonamento(
                "POL-0001", "SETTIMANALE", 24.00, true, 4, 0
        );
        assertEquals("SETTIMANALE", aggiornata.getDurata());
        assertEquals(24.00, aggiornata.getPrezzoListino(), 0.001);
        assertTrue(aggiornata.isIncludePostiPremium());
    }

    @Test
    void testEliminaPoliticaSenzaAbbonamentiAttivi() {
        PoliticaAbbonamento creata = abbonamentoController.creaPoliticaAbbonamento(
                "LIN-01", "GIORNALIERO", 8.50, false, 2, 0
        );
        assertTrue(abbonamentoController.eliminaPoliticaAbbonamento(creata.getCodice()));
        assertNull(etnaLink.trovaPoliticaAbbonamento(creata.getCodice()));
    }

    @Test
    void testEliminaPoliticaConAbbonamentoAttivoLanciaEccezione() {
        Viaggiatore v = etnaLink.getRegistrazioneController().registraViaggiatore(
                "Marco", "Gialli", "marco@email.it", "Pass1234!",
                "GLLMRC90A01C351P", LocalDate.of(1990, 1, 1), Collections.emptyList()
        );
        abbonamentoController.sottoscriviAbbonamento(v, "POL-MENS-L1", "LIN-01");

        assertThrows(IllegalStateException.class,
                () -> abbonamentoController.eliminaPoliticaAbbonamento("POL-MENS-L1"));
    }
}
