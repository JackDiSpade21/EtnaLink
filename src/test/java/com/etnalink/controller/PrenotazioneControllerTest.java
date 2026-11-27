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

class PrenotazioneControllerTest {

    private EtnaLink etnaLink;
    private PrenotazioneController controller;
    private Corsa corsa;
    private Viaggiatore viaggiatore;

    @BeforeEach
    void setUp() {
        EtnaLink.resetInstance();
        ClockProvider.getInstance().setFixedClock(LocalDateTime.of(2026, 6, 1, 7, 0));
        etnaLink = EtnaLink.getInstance();
        etnaLink.inizializzaDatiDiBase();
        controller = etnaLink.getPrenotazioneController();

        LocalDate giorno = ClockProvider.getInstance().today();
        corsa = etnaLink.getGestioneCorseController().creaCorsa(
                "LIN-01", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(giorno, LocalTime.of(10, 0)),
                LocalDateTime.of(giorno, LocalTime.of(11, 30)),
                LocalDateTime.of(giorno, LocalTime.of(9, 0)),
                "AA123BB", "VRDGPP75C12C351Y"
        );

        viaggiatore = etnaLink.getRegistrazioneController().registraViaggiatore(
                "Dario", "Lupo", "dario.lupo@test.it", "Pass1234!",
                "LPUDRA92A01C351Z", LocalDate.of(1992, 6, 15), List.of()
        );
    }

    @AfterEach
    void tearDown() {
        EtnaLink.resetInstance();
    }

    @Test
    void confermaPrenotazione_bigliettoSingolo_creaPrenotazioneEOccupaPosto() {
        Prenotazione p = controller.confermaPrenotazione(
                viaggiatore, corsa.getCodice(), "Catania", "Nicolosi", 1, "BIGLIETTO_SINGOLO", null
        );

        assertNotNull(p);
        assertTrue(p.getCodice().startsWith("PRN-"));
        assertEquals("VALIDA", p.getStato());
        assertEquals(1, p.getPosto().getNumero());
        assertTrue(p.getImportoPagato() > 0);
        assertFalse(corsa.isPostoLibero(1));
        assertEquals(3, corsa.getPostiDisponibili().size());
        assertTrue(corsa.getOsservatori().contains(viaggiatore));
    }

    @Test
    void confermaPrenotazione_conAbbonamentoAttivo_importoZeroECreaPrenotazione() {
        Abbonamento abb = etnaLink.getAbbonamentoController().sottoscriviAbbonamento(
                viaggiatore, "POL-MENS-L1", "LIN-01"
        );

        Prenotazione p = controller.confermaPrenotazione(
                viaggiatore, corsa.getCodice(), "Catania", "Nicolosi", 2, "ABBONAMENTO", abb.getCodice()
        );

        assertNotNull(p);
        assertEquals(0.0, p.getImportoPagato());
        assertEquals("VALIDA", p.getStato());
        assertEquals(abb, p.getAbbonamentoUtilizzato());
        assertFalse(corsa.isPostoLibero(2));
    }

    @Test
    void confermaPrenotazione_termineScaduto_lanciaIllegalStateException() {
        // Spostiamo il tempo di sistema dopo il termine delle 09:00
        ClockProvider.getInstance().setFixedClock(LocalDateTime.of(2026, 6, 1, 9, 30));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                controller.confermaPrenotazione(
                        viaggiatore, corsa.getCodice(), "Catania", "Nicolosi", 1, "BIGLIETTO_SINGOLO", null
                )
        );
        assertTrue(ex.getMessage().contains("Termine limite"));
    }

    @Test
    void confermaPrenotazione_postoGiaOccupato_lanciaIllegalStateException() {
        controller.confermaPrenotazione(
                viaggiatore, corsa.getCodice(), "Catania", "Nicolosi", 1, "BIGLIETTO_SINGOLO", null
        );

        Viaggiatore altro = etnaLink.getRegistrazioneController().registraViaggiatore(
                "Sara", "Meli", "sara.meli@test.it", "Pass1234!",
                "MLISRA96B41C351W", LocalDate.of(1996, 2, 20), List.of()
        );

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                controller.confermaPrenotazione(
                        altro, corsa.getCodice(), "Catania", "Nicolosi", 1, "BIGLIETTO_SINGOLO", null
                )
        );
        assertTrue(ex.getMessage().contains("non disponibile o già occupato"));
    }

    @Test
    void confermaPrenotazione_stessoViaggiatoreGiaPrenotato_lanciaIllegalStateException() {
        controller.confermaPrenotazione(
                viaggiatore, corsa.getCodice(), "Catania", "Nicolosi", 1, "BIGLIETTO_SINGOLO", null
        );

        // Tentativo di prenotare un secondo posto per lo stesso viaggiatore sulla medesima corsa (R8)
        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                controller.confermaPrenotazione(
                        viaggiatore, corsa.getCodice(), "Catania", "Nicolosi", 2, "BIGLIETTO_SINGOLO", null
                )
        );
        assertTrue(ex.getMessage().contains("possiede già una prenotazione attiva"));
    }

    @Test
    void confermaPrenotazione_postoPremiumConAbbonamentoNonAbilitato_addebitaSupplementoPremium() {
        LocalDate giorno = ClockProvider.getInstance().today();
        // Corsa con autobus VIP che ha posto 1 PREMIUM
        Corsa corsaVip = etnaLink.getGestioneCorseController().creaCorsa(
                "LIN-01", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(giorno, LocalTime.of(15, 0)),
                LocalDateTime.of(giorno, LocalTime.of(16, 30)),
                LocalDateTime.of(giorno, LocalTime.of(14, 0)),
                "VIP999ZZ", "BNCCRM82D15C351Z"
        );

        // Abbonamento settimanale POL-SETT-L1 con includePostiPremium = false
        Abbonamento abb = etnaLink.getAbbonamentoController().sottoscriviAbbonamento(
                viaggiatore, "POL-SETT-L1", "LIN-01"
        );

        Prenotazione p = controller.confermaPrenotazione(
                viaggiatore, corsaVip.getCodice(), "Catania", "Nicolosi", 1, "ABBONAMENTO", abb.getCodice()
        );

        // Tratta Catania-Nicolosi: base = 18 * 0.15 * 1.10 = 2.97; supplemento Premium 25% = 0.7425 -> 0.74
        assertNotNull(p);
        assertEquals("VALIDA", p.getStato());
        assertEquals(0.74, p.getImportoPagato(), 0.001);
        assertFalse(corsaVip.isPostoLibero(1));
    }

    @Test
    void confermaPrenotazione_postoPremiumConAbbonamentoNonAbilitatoESconto_applicaScontoSuSupplemento() {
        LocalDate giorno = ClockProvider.getInstance().today();
        Corsa corsaVip = etnaLink.getGestioneCorseController().creaCorsa(
                "LIN-01", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(giorno, LocalTime.of(15, 0)),
                LocalDateTime.of(giorno, LocalTime.of(16, 30)),
                LocalDateTime.of(giorno, LocalTime.of(14, 0)),
                "VIP999ZZ", "BNCCRM82D15C351Z"
        );

        Viaggiatore under12 = etnaLink.getRegistrazioneController().registraViaggiatore(
                "Luca", "Neri", "luca.neri@test.it", "Pass1234!",
                "NRELCU18A01C351K", LocalDate.of(2018, 1, 1), List.of()
        );
        Abbonamento abb = etnaLink.getAbbonamentoController().sottoscriviAbbonamento(
                under12, "POL-SETT-L1", "LIN-01"
        );

        Prenotazione p = controller.confermaPrenotazione(
                under12, corsaVip.getCodice(), "Catania", "Nicolosi", 1, "ABBONAMENTO", abb.getCodice()
        );

        // Supplemento lordo 2.97 * 0.25 = 0.7425 con sconto Under 12 (50%) = 0.37125 -> 0.37
        assertEquals(0.37, p.getImportoPagato(), 0.001);
    }

    @Test
    void confermaPrenotazione_postoPremiumConAbbonamentoAbilitato_importoZero() {
        LocalDate giorno = ClockProvider.getInstance().today();
        Corsa corsaVip = etnaLink.getGestioneCorseController().creaCorsa(
                "LIN-01", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(giorno, LocalTime.of(15, 0)),
                LocalDateTime.of(giorno, LocalTime.of(16, 30)),
                LocalDateTime.of(giorno, LocalTime.of(14, 0)),
                "VIP999ZZ", "BNCCRM82D15C351Z"
        );

        // Abbonamento mensile POL-MENS-L1 con includePostiPremium = true
        Abbonamento abb = etnaLink.getAbbonamentoController().sottoscriviAbbonamento(
                viaggiatore, "POL-MENS-L1", "LIN-01"
        );

        Prenotazione p = controller.confermaPrenotazione(
                viaggiatore, corsaVip.getCodice(), "Catania", "Nicolosi", 1, "ABBONAMENTO", abb.getCodice()
        );

        assertEquals(0.0, p.getImportoPagato(), 0.001);
    }

    @Test
    void annullaPrenotazione_primaDelTermine_liberaPostoECambiaStato() {
        Prenotazione p = controller.confermaPrenotazione(
                viaggiatore, corsa.getCodice(), "Catania", "Nicolosi", 3, "BIGLIETTO_SINGOLO", null
        );
        assertFalse(corsa.isPostoLibero(3));

        boolean ok = controller.annullaPrenotazione(p.getCodice());

        assertTrue(ok);
        assertEquals("ANNULLATA", p.getStato());
        assertTrue(corsa.isPostoLibero(3));
    }

    @Test
    void annullaPrenotazione_dopoIlTermine_lanciaIllegalStateException() {
        Prenotazione p = controller.confermaPrenotazione(
                viaggiatore, corsa.getCodice(), "Catania", "Nicolosi", 4, "BIGLIETTO_SINGOLO", null
        );

        // Termine prenotazione corsa è alle 09:00
        ClockProvider.getInstance().setFixedClock(LocalDateTime.of(2026, 6, 1, 9, 15));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                controller.annullaPrenotazione(p.getCodice())
        );
        assertTrue(ex.getMessage().contains("termine di cancellazione scaduto"));
    }

    @Test
    void corsaGetPosto_restituiscePostoSeDisponibileAltrimentiNull() {
        Posto p1 = corsa.getPosto(1);
        assertNotNull(p1);
        assertEquals(1, p1.getNumero());
        assertNull(corsa.getPosto(999));

        corsa.occupaPosto(1);
        assertNull(corsa.getPosto(1));
    }
}
