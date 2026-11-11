package com.etnalink.controller;

import com.etnalink.dominio.Viaggiatore;
import com.etnalink.generator.ClockProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RegistrazioneControllerTest {

    private EtnaLink etnaLink;
    private RegistrazioneController controller;

    @BeforeEach
    void setUp() {
        EtnaLink.resetInstance();
        etnaLink = EtnaLink.getInstance();
        controller = etnaLink.getRegistrazioneController();
        ClockProvider.getInstance().setFixedClock(LocalDateTime.of(2026, 4, 1, 9, 0));
    }

    @AfterEach
    void tearDown() {
        EtnaLink.resetInstance();
    }

    @Test
    void registraViaggiatore_conDatiValidi_registraEInserisceNelSistema() {
        Viaggiatore v = controller.registraViaggiatore(
                "Chiara", "Gallo", "chiara.gallo@example.com", "PasswordSecure!",
                "GLLCHR98B41C351K", LocalDate.of(1998, 2, 14), List.of()
        );

        assertNotNull(v);
        assertEquals("chiara.gallo@example.com", v.getEmail());
        assertTrue(etnaLink.esisteEmail("chiara.gallo@example.com"));
        assertTrue(etnaLink.esisteCodiceFiscale("GLLCHR98B41C351K"));
        assertEquals(v, etnaLink.trovaViaggiatore("chiara.gallo@example.com"));
    }

    @Test
    void registraViaggiatore_emailGiaRegistrata_lanciaIllegalArgumentException() {
        controller.registraViaggiatore(
                "Mario", "Verdi", "mario.verdi@example.com", "Password123!",
                "VRDMRA90A01C351Y", LocalDate.of(1990, 1, 1), List.of()
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                controller.registraViaggiatore(
                        "Altro", "Nome", "mario.verdi@example.com", "Password456!",
                        "ALTNMR91B02C351Z", LocalDate.of(1991, 2, 2), List.of()
                )
        );
        assertTrue(ex.getMessage().contains("email già presente"));
    }

    @Test
    void registraViaggiatore_codiceFiscaleGiaRegistrato_lanciaIllegalArgumentException() {
        controller.registraViaggiatore(
                "Mario", "Verdi", "mario1@example.com", "Password123!",
                "VRDMRA90A01C351Y", LocalDate.of(1990, 1, 1), List.of()
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                controller.registraViaggiatore(
                        "Mario", "Altro", "mario2@example.com", "Password456!",
                        "VRDMRA90A01C351Y", LocalDate.of(1990, 1, 1), List.of()
                )
        );
        assertTrue(ex.getMessage().contains("codice fiscale già presente"));
    }
}
