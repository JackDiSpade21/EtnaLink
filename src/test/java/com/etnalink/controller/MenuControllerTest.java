package com.etnalink.controller;

import com.etnalink.view.ConsoleView;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class MenuControllerTest {

    private EtnaLink etnaLink;

    @BeforeEach
    void setUp() {
        EtnaLink.resetInstance();
        etnaLink = EtnaLink.getInstance();
        etnaLink.inizializzaDatiDiBase();
    }

    @AfterEach
    void tearDown() {
        EtnaLink.resetInstance();
    }

    @Test
    void testFlussoMenuPrincipaleLoginAmministratoreEUscita() {
        // Sequenza: 4 (visualizza linee/corse) -> 1 (login admin) -> 1 (elenco) -> 0 (logout) -> 0 (esci)
        String inputSimulato = String.join("\n",
                "4",
                "1",
                "admin@etnalink.it",
                "Admin2026!",
                "1",
                "0",
                "0"
        ) + "\n";

        ByteArrayInputStream in = new ByteArrayInputStream(inputSimulato.getBytes(StandardCharsets.UTF_8));
        MenuController menu = new MenuController(etnaLink, new ConsoleView(), in);
        assertDoesNotThrow(menu::avvia);
        assertNull(etnaLink.getCurrentUser());
    }

    @Test
    void testRegistrazioneViaggiatoreLoginEConsultazioneDaConsole() {
        // Sequenza: 2 (registrazione) -> dati -> 1 (login viaggiatore) -> 1 (linee) -> 0 (logout) -> 0 (esci)
        String inputSimulato = String.join("\n",
                "2",
                "Elena",
                "Bellini",
                "elena@test.it",
                "Pass1234!",
                "BLLLNE99A41C351Z",
                "1999-01-01",
                "1",
                "elena@test.it",
                "Pass1234!",
                "1",
                "0",
                "0"
        ) + "\n";

        ByteArrayInputStream in = new ByteArrayInputStream(inputSimulato.getBytes(StandardCharsets.UTF_8));
        MenuController menu = new MenuController(etnaLink, new ConsoleView(), in);
        assertDoesNotThrow(menu::avvia);
        assertEquals(1, etnaLink.getViaggiatori().size());
    }

    @Test
    void testMenuCompletoAdminFlottaCorseEPrenotazioneViaggiatore() {
        String domani = java.time.LocalDate.now().plusDays(1).toString();
        // Admin: aggiungi bus UC7 (10->1) -> programma corsa UC6 (12->1) -> logout (0)
        // Viaggiatore reg con agevolazione (6) -> login -> prenota biglietto UC3 (6) -> on-demand standard auto UC13 (2) -> logout (0) -> esci (0)
        etnaLink.getGestioneAutistiController().aggiungiFasciaDisponibilita(
                "VRDGPP75C12C351Y", java.time.LocalDate.now().plusDays(1),
                java.time.LocalTime.of(15, 0), java.time.LocalTime.of(18, 0)
        );
        String inputSimulato = String.join("\n",
                "1", "admin@etnalink.it", "Admin2026!",
                "10", "1", "BUS777XX", "STANDARD", "12", "0",
                "12", "1", "LIN-01", "DI_LINEA", "GIORNALIERA",
                domani + "T09:00", domani + "T10:30", domani + "T08:30",
                "BUS777XX", "VRDGPP75C12C351Y",
                "0",
                "6", "Luca", "Verdi", "luca@test.it", "Pass123!", "VRDLCU90A01C351K", "1990-01-01", "DISABILITA",
                "1", "luca@test.it", "Pass123!",
                "6", "CRS-0001", "Catania", "Nicolosi", "1", "BIGLIETTO_SINGOLO",
                "2", "LIN-01", "STANDARD", "12", "S", "", "",
                "0",
                "0"
        ) + "\n";

        ByteArrayInputStream in = new ByteArrayInputStream(inputSimulato.getBytes(StandardCharsets.UTF_8));
        MenuController menu = new MenuController(etnaLink, new ConsoleView(), in);
        assertDoesNotThrow(menu::avvia);
        assertNotNull(etnaLink.trovaAutobus("BUS777XX"));
        assertEquals(1, etnaLink.getPrenotazioni().size());
        assertEquals(1, etnaLink.getRichiesteOnDemand().size());
        assertEquals("APPROVATA", etnaLink.getRichiesteOnDemand().get(0).getStato());
    }
}
