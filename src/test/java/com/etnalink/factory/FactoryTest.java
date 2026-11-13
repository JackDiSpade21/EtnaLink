package com.etnalink.factory;

import com.etnalink.dominio.Autobus;
import com.etnalink.dominio.Linea;
import com.etnalink.dominio.Posto;
import com.etnalink.generator.CodiceLineaGenerator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FactoryTest {

    @AfterEach
    void tearDown() {
        CodiceLineaGenerator.getInstance().reset();
    }

    @Test
    void testAutobusFactoryCreaStandardEVipValidi() {
        List<Posto> postiStd = Arrays.asList(
                new Posto(1, "SEMPLICE", "FINESTRINO"),
                new Posto(2, "SEMPLICE", "STANDARD")
        );
        Autobus std = AutobusFactory.creaAutobus("ct100aa", "standard", 2, postiStd);
        assertEquals("CT100AA", std.getTarga());
        assertEquals("STANDARD", std.getTipologia());
        assertEquals(2, std.getMappaPosti().size());

        List<Posto> postiVip = Arrays.asList(
                new Posto(1, "PREMIUM", "TAVOLINO"),
                new Posto(2, "SEMPLICE", "STANDARD")
        );
        Autobus vip = AutobusFactory.creaAutobus("VIP200BB", "VIP", 2, postiVip);
        assertEquals("VIP200BB", vip.getTarga());
        assertEquals("VIP", vip.getTipologia());
    }

    @Test
    void testAutobusFactoryRifiutaVipSenzaPostiPremiumOTargaNonValida() {
        List<Posto> soliSemplici = Collections.singletonList(new Posto(1, "SEMPLICE", "STANDARD"));

        assertThrows(IllegalArgumentException.class,
                () -> AutobusFactory.creaAutobus("VIP300CC", "VIP", 1, soliSemplici));

        assertThrows(IllegalArgumentException.class,
                () -> AutobusFactory.creaAutobus("X", "STANDARD", 1, soliSemplici));

        assertThrows(IllegalArgumentException.class,
                () -> AutobusFactory.creaAutobus("CT100AA", "MINIBUS", 1, soliSemplici));

        assertThrows(IllegalArgumentException.class,
                () -> AutobusFactory.creaAutobus("CT100AA", "STANDARD", 3, soliSemplici));
    }

    @Test
    void testLineaFactoryCreaLineaInBozzaERifiutaParametriErrati() {
        Linea l1 = LineaFactory.creaLineaInBozza("Catania - Taormina", "extraurbana");
        assertEquals("LIN-0001", l1.getCodice());
        assertEquals("EXTRAURBANA", l1.getTipologia());
        assertEquals("BOZZA", l1.getStato());

        assertThrows(IllegalArgumentException.class,
                () -> LineaFactory.creaLineaInBozza("  ", "URBANA"));
        assertThrows(IllegalArgumentException.class,
                () -> LineaFactory.creaLineaInBozza("Linea Test", "AUTOSTRADALE"));
    }
}
