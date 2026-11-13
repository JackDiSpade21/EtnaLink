package com.etnalink.generator;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GeneratorTest {

    @AfterEach
    void tearDown() {
        ClockProvider.getInstance().reset();
        CodiceAbbonamentoGenerator.getInstance().reset();
        CodiceCorsaGenerator.getInstance().reset();
        CodicePrenotazioneGenerator.getInstance().reset();
        CodiceLineaGenerator.getInstance().reset();
        CodicePoliticaGenerator.getInstance().reset();
        CodiceVoucherGenerator.getInstance().reset();
    }

    @Test
    void clockProvider_fixedClock_restituisceDataOraFissata() {
        LocalDateTime fissata = LocalDateTime.of(2026, 8, 15, 14, 30);
        ClockProvider.getInstance().setFixedClock(fissata);

        assertEquals(fissata, ClockProvider.getInstance().now());
        assertEquals(LocalDate.of(2026, 8, 15), ClockProvider.getInstance().today());

        ClockProvider.getInstance().reset();
        assertNotNull(ClockProvider.getInstance().now());
    }

    @Test
    void codiceGenerators_generanoCodiciProgressiviEUnivoci() {
        CodiceAbbonamentoGenerator abbGen = CodiceAbbonamentoGenerator.getInstance();
        assertEquals("ABB-0001", abbGen.generateCodice());
        assertEquals("ABB-0002", abbGen.generateCodice());

        CodiceCorsaGenerator crsGen = CodiceCorsaGenerator.getInstance();
        assertEquals("CRS-0001", crsGen.generateCodice());
        assertEquals("CRS-0002", crsGen.generateCodice());

        CodicePrenotazioneGenerator prnGen = CodicePrenotazioneGenerator.getInstance();
        assertEquals("PRN-0001", prnGen.generateCodice());
        assertEquals("PRN-0002", prnGen.generateCodice());

        CodiceLineaGenerator linGen = CodiceLineaGenerator.getInstance();
        assertEquals("LIN-0001", linGen.generateCodice());
        assertEquals("LIN-0002", linGen.generateCodice());

        CodicePoliticaGenerator polGen = CodicePoliticaGenerator.getInstance();
        assertEquals("POL-0001", polGen.generateCodice());
        assertEquals("POL-0002", polGen.generateCodice());

        CodiceVoucherGenerator vchGen = CodiceVoucherGenerator.getInstance();
        assertEquals("VCH-0001", vchGen.generateCodice());
        assertEquals("VCH-0002", vchGen.generateCodice());
    }
}
