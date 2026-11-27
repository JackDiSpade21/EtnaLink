package com.etnalink.observer;

import com.etnalink.dominio.Corsa;
import com.etnalink.dominio.Notifica;
import com.etnalink.dominio.Viaggiatore;
import com.etnalink.generator.ClockProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ObserverPatternTest {

    private Corsa corsa;
    private Viaggiatore v1;
    private Viaggiatore v2;

    @BeforeEach
    void setUp() {
        ClockProvider.getInstance().setFixedClock(LocalDateTime.of(2026, 6, 1, 10, 0));

        corsa = new Corsa("CRS-100", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(2026, 6, 1, 12, 0),
                LocalDateTime.of(2026, 6, 1, 13, 0),
                LocalDateTime.of(2026, 6, 1, 11, 0),
                "PROGRAMMATA", null, null, null);

        v1 = new Viaggiatore("Mario", "Rossi", "mario@test.it", "Pass1234!",
                "RSSMRA90A01C351X", LocalDate.of(1990, 1, 1));
        v2 = new Viaggiatore("Anna", "Bianchi", "anna@test.it", "Pass1234!",
                "BNCNNA92B41C351Y", LocalDate.of(1992, 2, 2));
    }

    @AfterEach
    void tearDown() {
        ClockProvider.getInstance().reset();
    }

    @Test
    void notificaOsservatori_creaNotificaERecapitaATuttiGliIscritti() {
        corsa.registraOsservatore(v1);
        corsa.registraOsservatore(v2);

        corsa.notificaOsservatori("RITARDO_CORSA", "La partenza della corsa è posticipata di 15 minuti.");

        assertEquals(1, corsa.getNotificheGenerate().size());
        Notifica n = corsa.getNotificheGenerate().get(0);
        assertEquals("RITARDO_CORSA", n.getOggetto());
        assertEquals("La partenza della corsa è posticipata di 15 minuti.", n.getMessaggio());
        assertEquals(LocalDateTime.of(2026, 6, 1, 10, 0), n.getDataOra());

        assertEquals(1, v1.getNotifiche().size());
        assertEquals(n, v1.getNotifiche().get(0));

        assertEquals(1, v2.getNotifiche().size());
        assertEquals(n, v2.getNotifiche().get(0));
    }

    @Test
    void rimuoviOsservatore_nonInviaNotificheAllUtenteRimosso() {
        corsa.registraOsservatore(v1);
        corsa.registraOsservatore(v2);
        corsa.rimuoviOsservatore(v2);

        corsa.notificaOsservatori("AVVISO", "Test avviso");

        assertEquals(1, v1.getNotifiche().size());
        assertEquals(0, v2.getNotifiche().size());
    }
}
