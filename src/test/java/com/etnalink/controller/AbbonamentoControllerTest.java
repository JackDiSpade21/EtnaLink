package com.etnalink.controller;

import com.etnalink.dominio.Abbonamento;
import com.etnalink.dominio.PoliticaAbbonamento;
import com.etnalink.dominio.Viaggiatore;
import com.etnalink.generator.ClockProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AbbonamentoControllerTest {

    private EtnaLink etnaLink;
    private AbbonamentoController controller;
    private Viaggiatore viaggiatore;

    @BeforeEach
    void setUp() {
        EtnaLink.resetInstance();
        etnaLink = EtnaLink.getInstance();
        etnaLink.inizializzaDatiDiBase();
        controller = etnaLink.getAbbonamentoController();
        ClockProvider.getInstance().setFixedClock(LocalDateTime.of(2026, 6, 1, 10, 0));

        viaggiatore = etnaLink.getRegistrazioneController().registraViaggiatore(
                "Simone", "Grasso", "simone@test.it", "Pass1234!",
                "GRSSMN95H12C351W", LocalDate.of(1995, 8, 12), List.of()
        );
    }

    @AfterEach
    void tearDown() {
        EtnaLink.resetInstance();
    }

    @Test
    void sottoscriviAbbonamento_conDatiValidi_emetteAbbonamentoCorretto() {
        Abbonamento abb = controller.sottoscriviAbbonamento(viaggiatore, "POL-MENS-L1", "LIN-01");

        assertNotNull(abb);
        assertNotNull(abb.getCodice());
        assertTrue(abb.getCodice().startsWith("ABB-"));
        assertEquals(LocalDate.of(2026, 6, 1), abb.getDataInizio());
        assertEquals(LocalDate.of(2026, 7, 1), abb.getDataScadenza());
        assertEquals(65.0, abb.getPrezzoPagato());
        assertTrue(abb.isAttivo(LocalDate.of(2026, 6, 15)));
        assertEquals(abb, viaggiatore.getAbbonamentoAttivo());
    }

    @Test
    void sottoscriviAbbonamento_lineaInBozza_lanciaIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                controller.sottoscriviAbbonamento(viaggiatore, "POL-MENS-L1", "LIN-03") // LIN-03 è in bozza
        );
        assertTrue(ex.getMessage().contains("linea non attiva"));
    }

    @Test
    void sottoscriviAbbonamento_giaAttivoSullaStessaLinea_lanciaIllegalStateException() {
        controller.sottoscriviAbbonamento(viaggiatore, "POL-MENS-L1", "LIN-01");

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                controller.sottoscriviAbbonamento(viaggiatore, "POL-SETT-L1", "LIN-01")
        );
        assertTrue(ex.getMessage().contains("abbonamento già attivo"));
    }

    @Test
    void sottoscriviAbbonamento_viaggiatoreUnder12_applicaSconto() {
        Viaggiatore bimbo = etnaLink.getRegistrazioneController().registraViaggiatore(
                "Bimbo", "Test", "bimbo@test.it", "Pass1234!",
                "BMBBMB18A01C351K", LocalDate.of(2018, 1, 1), List.of()
        );

        Abbonamento abb = controller.sottoscriviAbbonamento(bimbo, "POL-MENS-L1", "LIN-01");
        assertEquals(32.50, abb.getPrezzoPagato());
    }

    @Test
    void rinnovaAbbonamento_esistenteEAttivo_prolungaScadenza() {
        Abbonamento abb = controller.sottoscriviAbbonamento(viaggiatore, "POL-MENS-L1", "LIN-01");
        LocalDate vecchiaScadenza = abb.getDataScadenza();

        Abbonamento rinnovato = controller.rinnovaAbbonamento(abb.getCodice());

        assertEquals(abb.getCodice(), rinnovato.getCodice());
        assertEquals(vecchiaScadenza.plusMonths(1), rinnovato.getDataScadenza());
    }

    @Test
    void rinnovaAbbonamento_viaggiatoreConAgevolazione_mantieneScontoAlRinnovo() {
        Viaggiatore bimbo = etnaLink.getRegistrazioneController().registraViaggiatore(
                "Bimbo", "Test", "bimbo.rinnovo@test.it", "Pass1234!",
                "BMBBMB18A01C351Z", LocalDate.of(2018, 1, 1), List.of()
        );
        Abbonamento abb = controller.sottoscriviAbbonamento(bimbo, "POL-MENS-L1", "LIN-01");
        assertEquals(32.50, abb.getPrezzoPagato(), 0.001);

        Abbonamento rinnovato = controller.rinnovaAbbonamento(abb.getCodice());
        assertEquals(32.50, rinnovato.getPrezzoPagato(), 0.001);
    }

    @Test
    void calcolaScadenza_perTutteLeDurate_restituisceDataCorretta() {
        LocalDate base = LocalDate.of(2026, 6, 1);

        assertEquals(LocalDate.of(2026, 6, 2),
                new PoliticaAbbonamento("P1", "GIORNALIERO", 5.0, false, 0, 0).calcolaScadenza(base));
        assertEquals(LocalDate.of(2026, 6, 8),
                new PoliticaAbbonamento("P2", "SETTIMANALE", 20.0, false, 0, 0).calcolaScadenza(base));
        assertEquals(LocalDate.of(2026, 7, 1),
                new PoliticaAbbonamento("P3", "MENSILE", 60.0, true, 0, 0).calcolaScadenza(base));
        assertThrows(IllegalArgumentException.class, () ->
                new PoliticaAbbonamento("P4", "ANNUALE", 500.0, true, 0, 0).calcolaScadenza(base));
        assertThrows(IllegalArgumentException.class, () ->
                new PoliticaAbbonamento("P5", "MENSILE", 60.0, true, 0, 0).calcolaScadenza(null));
    }
}
