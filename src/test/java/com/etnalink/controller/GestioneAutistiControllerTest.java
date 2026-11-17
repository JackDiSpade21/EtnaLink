package com.etnalink.controller;

import com.etnalink.dominio.*;
import com.etnalink.generator.ClockProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class GestioneAutistiControllerTest {

    private EtnaLink etnaLink;
    private GestioneAutistiController controller;

    @BeforeEach
    void setUp() {
        EtnaLink.resetInstance();
        ClockProvider.getInstance().setFixedClock(LocalDateTime.of(2026, 6, 1, 7, 0));
        etnaLink = EtnaLink.getInstance();
        etnaLink.inizializzaDatiDiBase();
        controller = etnaLink.getGestioneAutistiController();
    }

    @AfterEach
    void tearDown() {
        EtnaLink.resetInstance();
    }

    @Test
    void testInserisciModificaERimuoviAutistaLibero() {
        Autista a = controller.inserisciAutista("Roberto", "Russo", "RSSRBT85E10C351P", 1900.0);
        assertNotNull(a);
        assertEquals("RSSRBT85E10C351P", a.getCodiceFiscale());

        controller.modificaAutista("RSSRBT85E10C351P", "Roberto", "Russo", 2050.0);
        assertEquals(2050.0, etnaLink.trovaAutista("RSSRBT85E10C351P").getStipendioFisso());

        LocalDate oggi = ClockProvider.getInstance().today();
        FasciaDisponibilita turnoOrd = controller.assegnaTurnoOrdinario(
                "RSSRBT85E10C351P", oggi, LocalTime.of(8, 0), LocalTime.of(13, 0)
        );
        assertEquals("TURNO_ORDINARIO", turnoOrd.getTipo());

        assertTrue(controller.rimuoviAutista("RSSRBT85E10C351P"));
        assertNull(etnaLink.trovaAutista("RSSRBT85E10C351P"));
    }

    @Test
    void testInserisciAutistaConCodiceFiscaleDuplicatoOStipendioNonValidoLanciaEccezione() {
        assertThrows(IllegalArgumentException.class, () ->
                controller.inserisciAutista("Giuseppe", "Verdi", "VRDGPP75C12C351Y", 1850.0)
        );
        assertThrows(IllegalArgumentException.class, () ->
                controller.inserisciAutista("Roberto", "Russo", "CF_CORTO", 1900.0)
        );
        assertThrows(IllegalArgumentException.class, () ->
                controller.inserisciAutista("Roberto", "Russo", "RSSRBT85E10C351P", -100.0)
        );
    }

    @Test
    void testRimuoviAutistaImpegnatoInCorsaAttivaLanciaEccezione() {
        LocalDate oggi = ClockProvider.getInstance().today();
        etnaLink.getGestioneCorseController().creaCorsa(
                "LIN-01", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(oggi, LocalTime.of(8, 0)),
                LocalDateTime.of(oggi, LocalTime.of(9, 30)),
                LocalDateTime.of(oggi, LocalTime.of(7, 30)),
                "AA123BB", "VRDGPP75C12C351Y"
        );

        assertThrows(IllegalStateException.class, () ->
                controller.rimuoviAutista("VRDGPP75C12C351Y")
        );
    }

    @Test
    void testAggiungiFasciaDisponibilitaStraordinarioECalcoloStipendioMensile() {
        LocalDate oggi = ClockProvider.getInstance().today();
        // Giuseppe Verdi ha già turno ordinario 06:00 - 14:00 (assegnato contrattualmente, non modificabile dall'autista)
        assertThrows(IllegalStateException.class, () ->
                controller.rimuoviFasciaDisponibilita(
                        "VRDGPP75C12C351Y", oggi, LocalTime.of(6, 0), LocalTime.of(14, 0)
                )
        );
        assertThrows(IllegalStateException.class, () ->
                controller.aggiungiFasciaDisponibilita(
                        "VRDGPP75C12C351Y", oggi,
                        LocalTime.of(12, 0), LocalTime.of(16, 0)
                )
        );

        // Aggiunta fascia straordinario non sovrapposta 15:00 - 19:00
        FasciaDisponibilita fExtra = controller.aggiungiFasciaDisponibilita(
                "VRDGPP75C12C351Y", oggi,
                LocalTime.of(15, 0), LocalTime.of(19, 0)
        );
        assertNotNull(fExtra);
        assertEquals("STRAORDINARIO", fExtra.getTipo());

        // Programmazione corsa ON_DEMAND di 2 ore (16:00 - 18:00)
        etnaLink.getGestioneCorseController().creaCorsa(
                "LIN-01", "ON_DEMAND", "UNICA",
                LocalDateTime.of(oggi, LocalTime.of(16, 0)),
                LocalDateTime.of(oggi, LocalTime.of(18, 0)),
                LocalDateTime.of(oggi, LocalTime.of(14, 0)),
                "AA123BB", "VRDGPP75C12C351Y"
        );

        double ore = controller.calcolaOreStraordinarioMensili("VRDGPP75C12C351Y", oggi.getMonthValue(), oggi.getYear());
        double stipendio = controller.calcolaStipendioMensile("VRDGPP75C12C351Y", oggi.getMonthValue(), oggi.getYear());

        assertEquals(2.0, ore);
        assertEquals(1850.0 + 50.0, stipendio);
    }
}
