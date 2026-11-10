package com.etnalink.strategy;

import com.etnalink.dominio.*;
import com.etnalink.generator.ClockProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StrategyTest {

    private Linea linea;
    private Tratta tratta;
    private Autobus busStandard;
    private Autobus busVip;
    private Posto postoSemplice;
    private Posto postoPremium;

    @BeforeEach
    void setUp() {
        ClockProvider.getInstance().setFixedClock(LocalDateTime.of(2026, 6, 1, 10, 0));

        linea = new Linea("LIN-01", "Catania - Rifugio Sapienza", "EXTRAURBANA", "ATTIVA");
        // 20 km*0.10 euro/km = 2.00. Fattore montano +25% lo porta a 2.50
        tratta = new Tratta("Catania", "Etna Sud", 20.0, 0.10);
        tratta.aggiungiFattoreTerritoriale(new FattoreTerritoriale("DISLIVELLO_MONTANO", 0.25));

        busStandard = new Autobus("AA123BB", "STANDARD", 50);
        busVip = new Autobus("VIP001AA", "VIP", 20);

        postoSemplice = new Posto(1, "SEMPLICE", "STANDARD");
        postoPremium = new Posto(2, "PREMIUM", "FINESTRINO");
    }

    @AfterEach
    void tearDown() {
        ClockProvider.getInstance().reset();
    }

    @Test
    void calcoloCostoAbbonamento_conScontoUnder12_applica50Percento() {
        PoliticaAbbonamento pol = new PoliticaAbbonamento("POL-01", "MENSILE", 60.0, true, 4, 0);
        Viaggiatore bimbo = new Viaggiatore("Luca", "Bambino", "luca@test.it", "Pass1234!",
                "BMBLLC18A01C351Y", LocalDate.of(2018, 1, 1));

        CalcoloCostoAbbonamentoStandardStrategy strategy = new CalcoloCostoAbbonamentoStandardStrategy();
        double costo = strategy.calcolaCosto(pol, bimbo, linea);

        assertEquals(30.0, costo);
    }

    @Test
    void calcoloPrezzoBiglietto_standardDiurno_calcolaPrezzoBaseTratta() {
        Corsa corsa = new Corsa("CRS-1", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(2026, 6, 1, 10, 0),
                LocalDateTime.of(2026, 6, 1, 11, 0),
                LocalDateTime.of(2026, 6, 1, 9, 0),
                "PROGRAMMATA", linea, busStandard, null);

        CalcoloPrezzoBigliettoStandardStrategy strategy = new CalcoloPrezzoBigliettoStandardStrategy();
        double prezzo = strategy.calcolaPrezzo(tratta, corsa, postoSemplice, null, LocalDate.of(2026, 6, 1));

        // Base tratta = 20*0.10*(1+0.25)=2.50
        assertEquals(2.50, prezzo);
    }

    @Test
    void calcoloPrezzoBiglietto_busVipPostoPremiumFasciaSerale_sommaMaggiorazioni() {
        // Partenza alle 21:00 (serale:+15%) con autobus VIP (+20%) e posto Premium (+25%)
        // Somma maggiorazioni +60%
        // Prezzo = 2.50 * 1.60 = 4.00
        Corsa corsaSeraleVip = new Corsa("CRS-2", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(2026, 6, 1, 21, 0),
                LocalDateTime.of(2026, 6, 1, 22, 0),
                LocalDateTime.of(2026, 6, 1, 20, 0),
                "PROGRAMMATA", linea, busVip, null);

        CalcoloPrezzoBigliettoStandardStrategy strategy = new CalcoloPrezzoBigliettoStandardStrategy();
        double prezzo = strategy.calcolaPrezzo(tratta, corsaSeraleVip, postoPremium, null, LocalDate.of(2026, 6, 1));

        assertEquals(4.00, prezzo);
    }

    @Test
    void calcoloPrezzoBiglietto_giornoCompleanno_applicaScontoCompleanno() {
        Corsa corsa = new Corsa("CRS-3", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(2026, 6, 1, 10, 0),
                LocalDateTime.of(2026, 6, 1, 11, 0),
                LocalDateTime.of(2026, 6, 1, 9, 0),
                "PROGRAMMATA", linea, busStandard, null);

        // Viaggiatore nato il 1° giugno (giorno della corsa), ottiene lo sconto compleanno del 20%
        Viaggiatore festeggiato = new Viaggiatore("Gigi", "Festa", "gigi@test.it", "Pass1234!",
                "FSTGGI90H01C351K", LocalDate.of(1990, 6, 1));

        CalcoloPrezzoBigliettoStandardStrategy strategy = new CalcoloPrezzoBigliettoStandardStrategy();
        double prezzo = strategy.calcolaPrezzo(tratta, corsa, postoSemplice, festeggiato, LocalDate.of(2026, 6, 1));

        assertEquals(2.00, prezzo);
    }

    @Test
    void calcolaSupplementoPostoPremium_conESenzaSconto_calcolaCorrettamente() {
        CalcoloPrezzoBigliettoStandardStrategy strategy = new CalcoloPrezzoBigliettoStandardStrategy();
        // Base tratta = 2.50; supplemento Premium (+25%) = 0.625 -> 0.63
        assertEquals(0.63, strategy.calcolaSupplementoPostoPremium(tratta, null, LocalDate.of(2026, 6, 1)), 0.001);

        // Compleanno (-20%): 0.625 * 0.80 = 0.50
        Viaggiatore festeggiato = new Viaggiatore("Gigi", "Festa", "gigi@test.it", "Pass1234!",
                "FSTGGI90H01C351K", LocalDate.of(1990, 6, 1));
        assertEquals(0.50, strategy.calcolaSupplementoPostoPremium(tratta, festeggiato, LocalDate.of(2026, 6, 1)), 0.001);
    }
}
