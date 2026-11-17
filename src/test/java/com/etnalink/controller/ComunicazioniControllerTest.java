package com.etnalink.controller;

import com.etnalink.dominio.*;
import com.etnalink.generator.ClockProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ComunicazioniControllerTest {

    private EtnaLink etnaLink;
    private ComunicazioniController controller;

    @BeforeEach
    void setUp() {
        EtnaLink.resetInstance();
        ClockProvider.getInstance().setFixedClock(LocalDateTime.of(2026, 6, 1, 8, 0));
        etnaLink = EtnaLink.getInstance();
        etnaLink.inizializzaDatiDiBase();
        controller = etnaLink.getComunicazioniController();
    }

    @AfterEach
    void tearDown() {
        EtnaLink.resetInstance();
    }

    @Test
    void testInviaAvvisoAmministrativoNotificaAbbonatiEPrenotatiDellaLinea() {
        Viaggiatore abbonatoL1 = etnaLink.getRegistrazioneController().registraViaggiatore(
                "Paolo", "Conti", "paolo@test.it", "Pass1234!",
                "CNTPLA90A01C351A", LocalDate.of(1990, 1, 1), List.of()
        );
        etnaLink.getAbbonamentoController().sottoscriviAbbonamento(abbonatoL1, "POL-MENS-L1", "LIN-01");

        Viaggiatore prenotatoL1 = etnaLink.getRegistrazioneController().registraViaggiatore(
                "Sara", "Greco", "sara@test.it", "Pass1234!",
                "GRCSRA92B41C351B", LocalDate.of(1992, 2, 1), List.of()
        );
        LocalDate oggi = ClockProvider.getInstance().today();
        Corsa c = etnaLink.getGestioneCorseController().creaCorsa(
                "LIN-01", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(oggi, LocalTime.of(10, 0)),
                LocalDateTime.of(oggi, LocalTime.of(11, 30)),
                LocalDateTime.of(oggi, LocalTime.of(9, 0)),
                "AA123BB", "VRDGPP75C12C351Y"
        );
        etnaLink.getPrenotazioneController().confermaPrenotazione(
                prenotatoL1, c.getCodice(), "Catania", "Nicolosi", 1, "BIGLIETTO_SINGOLO", null
        );

        Viaggiatore utenteAltraLinea = etnaLink.getRegistrazioneController().registraViaggiatore(
                "Marco", "Lombardo", "marco.l2@test.it", "Pass1234!",
                "LMBMRC88C01C351C", LocalDate.of(1988, 3, 1), List.of()
        );
        etnaLink.getAbbonamentoController().sottoscriviAbbonamento(utenteAltraLinea, "POL-MENS-URB", "LIN-02");

        int notificati = controller.inviaAvvisoAmministrativo(
                "LIN-01", "Sciopero regionale programmato",
                "Possibili riduzioni delle corse montane nella giornata di venerdi."
        );

        assertEquals(2, notificati);
        assertEquals(1, abbonatoL1.getNotifiche().size());
        assertEquals(1, prenotatoL1.getNotifiche().size());
        assertEquals(0, utenteAltraLinea.getNotifiche().size());
        assertEquals(1, controller.getAvvisiLinea("LIN-01").size());
    }

    @Test
    void testInviaAvvisoSuLineaInBozzaOInesistenteLanciaEccezione() {
        assertThrows(IllegalStateException.class, () ->
                controller.inviaAvvisoAmministrativo("LIN-03", "Avviso", "Testo avviso")
        );
        assertThrows(IllegalArgumentException.class, () ->
                controller.inviaAvvisoAmministrativo("LIN-999", "Avviso", "Testo avviso")
        );
    }

    @Test
    void testInviaAvvisoConTitoloOMessaggioVuotoLanciaEccezione() {
        assertThrows(IllegalArgumentException.class, () ->
                controller.inviaAvvisoAmministrativo("LIN-01", "   ", "Testo valido")
        );
        assertThrows(IllegalArgumentException.class, () ->
                controller.inviaAvvisoAmministrativo("LIN-01", "Titolo valido", "   ")
        );
    }
}
