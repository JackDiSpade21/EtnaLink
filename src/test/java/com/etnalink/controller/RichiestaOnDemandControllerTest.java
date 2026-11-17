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

class RichiestaOnDemandControllerTest {

    private EtnaLink etnaLink;
    private RichiestaOnDemandController controller;
    private Viaggiatore viaggiatore;
    private LocalDate domani;

    @BeforeEach
    void setUp() {
        EtnaLink.resetInstance();
        ClockProvider.getInstance().setFixedClock(LocalDateTime.of(2026, 6, 1, 8, 0));
        etnaLink = EtnaLink.getInstance();
        etnaLink.inizializzaDatiDiBase();
        controller = etnaLink.getRichiestaOnDemandController();

        viaggiatore = etnaLink.getRegistrazioneController().registraViaggiatore(
                "Andrea", "Faro", "andrea@test.it", "Pass1234!",
                "FRANDR93A01C351M", LocalDate.of(1993, 1, 1), List.of()
        );
        domani = ClockProvider.getInstance().today().plusDays(1);
    }

    @AfterEach
    void tearDown() {
        EtnaLink.resetInstance();
    }

    @Test
    void testApprovazioneAutomaticaConTratteOrdinarieEMezzoStandard() {
        etnaLink.getGestioneAutistiController().aggiungiFasciaDisponibilita(
                "VRDGPP75C12C351Y", domani, LocalTime.of(15, 0), LocalTime.of(19, 0)
        );

        Linea l1 = etnaLink.trovaLinea("LIN-01");
        List<Tratta> tratteOrdinarie = List.of(l1.getTratte().get(0));

        RichiestaOnDemand r = controller.creaRichiestaOnDemand(
                viaggiatore, "LIN-01", tratteOrdinarie, "STANDARD", 12,
                LocalDateTime.of(domani, LocalTime.of(15, 30)),
                LocalDateTime.of(domani, LocalTime.of(17, 30))
        );

        assertEquals("APPROVATA", r.getStato());
        assertEquals(0, controller.getRichiesteInAttesa().size());
        assertEquals(1, etnaLink.getCorse().size());
        assertEquals("ON_DEMAND", etnaLink.getCorse().get(0).getTipologia());
        assertEquals(1, viaggiatore.getNotifiche().size());
    }

    @Test
    void testApprovazioneManualePerMezzoVipOPercorsoSpeciale() {
        etnaLink.getGestioneAutistiController().aggiungiFasciaDisponibilita(
                "VRDGPP75C12C351Y", domani, LocalTime.of(15, 0), LocalTime.of(19, 0)
        );

        Tratta trattaSpeciale = new Tratta("Nicolosi", "Piano Provenzana", 28.0, 0.22);

        RichiestaOnDemand r = controller.creaRichiestaOnDemand(
                viaggiatore, "LIN-01", List.of(trattaSpeciale), "VIP", 15,
                LocalDateTime.of(domani, LocalTime.of(15, 30)),
                LocalDateTime.of(domani, LocalTime.of(18, 0))
        );

        assertEquals("IN_ATTESA", r.getStato());
        assertEquals(1, controller.getRichiesteInAttesa().size());

        controller.approvaRichiestaOnDemand(r.getCodice());
        assertEquals("APPROVATA", r.getStato());
        assertEquals(0, controller.getRichiesteInAttesa().size());
        assertEquals(1, etnaLink.getCorse().size());
    }

    @Test
    void testRifiutoManualeRichiestaInAttesaNotificaViaggiatoreELiberaAutista() {
        etnaLink.getGestioneAutistiController().aggiungiFasciaDisponibilita(
                "VRDGPP75C12C351Y", domani, LocalTime.of(15, 0), LocalTime.of(19, 0)
        );

        Linea l1 = etnaLink.trovaLinea("LIN-01");
        RichiestaOnDemand r = controller.creaRichiestaOnDemand(
                viaggiatore, "LIN-01", l1.getTratte(), "VIP", 14,
                LocalDateTime.of(domani, LocalTime.of(15, 30)),
                LocalDateTime.of(domani, LocalTime.of(17, 30))
        );

        assertEquals("IN_ATTESA", r.getStato());
        controller.rifiutaRichiestaOnDemand(r.getCodice(), "Autobus VIP in manutenzione straordinaria");

        assertEquals("RIFIUTATA", r.getStato());
        assertEquals("Autobus VIP in manutenzione straordinaria", r.getMotivazioneRifiuto());
        assertEquals(1, viaggiatore.getNotifiche().size());
        // L'autista è nuovamente disponibile nello stesso slot orario per una nuova richiesta
        RichiestaOnDemand r2 = controller.creaRichiestaOnDemand(
                viaggiatore, "LIN-01", List.of(l1.getTratte().get(0)), "STANDARD", 10,
                LocalDateTime.of(domani, LocalTime.of(15, 30)),
                LocalDateTime.of(domani, LocalTime.of(17, 30))
        );
        assertEquals("APPROVATA", r2.getStato());
    }

    @Test
    void testSogliaMinimaPartecipantiBvaRifiutaSottoDieci() {
        Linea l1 = etnaLink.trovaLinea("LIN-01");
        etnaLink.getGestioneAutistiController().aggiungiFasciaDisponibilita(
                "VRDGPP75C12C351Y", domani, LocalTime.of(15, 0), LocalTime.of(19, 0)
        );

        // BVA: 9 partecipanti (< 10) -> deve rifiutare anche con autista disponibile (RD7)
        assertThrows(IllegalArgumentException.class, () ->
                controller.creaRichiestaOnDemand(
                        viaggiatore, "LIN-01", l1.getTratte(), "STANDARD", 9,
                        LocalDateTime.of(domani, LocalTime.of(15, 30)),
                        LocalDateTime.of(domani, LocalTime.of(17, 0))
                )
        );
    }

    @Test
    void testAssenzaAutistaDisponibileInStraordinarioLanciaEccezione() {
        Linea l1 = etnaLink.trovaLinea("LIN-01");
        // Nessun autista in straordinario nella fascia 22:30 - 23:30 (RD7)
        assertThrows(IllegalStateException.class, () ->
                controller.creaRichiestaOnDemand(
                        viaggiatore, "LIN-01", l1.getTratte(), "STANDARD", 10,
                        LocalDateTime.of(domani, LocalTime.of(22, 30)),
                        LocalDateTime.of(domani, LocalTime.of(23, 30))
                )
        );
    }
}
