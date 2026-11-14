package com.etnalink.controller;

import com.etnalink.dominio.Corsa;
import com.etnalink.dominio.Prenotazione;
import com.etnalink.dominio.Viaggiatore;
import com.etnalink.dominio.VoucherIndennizzo;
import com.etnalink.generator.ClockProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControlloBordoControllerTest {

    private EtnaLink etnaLink;
    private ControlloBordoController controlloBordoController;
    private Corsa corsaProgrammata;
    private Viaggiatore viaggiatore;
    private Prenotazione prenotazione;

    @BeforeEach
    void setUp() {
        EtnaLink.resetInstance();
        ClockProvider.getInstance().setFixedClock(LocalDateTime.of(2026, 8, 10, 8, 0));

        etnaLink = EtnaLink.getInstance();
        etnaLink.inizializzaDatiDiBase();
        controlloBordoController = etnaLink.getControlloBordoController();

        viaggiatore = etnaLink.getRegistrazioneController().registraViaggiatore(
                "Luca", "Bianchi", "luca@email.it", "Pass1234!",
                "BNCLCU95A01C351K", LocalDate.of(1995, 1, 1), Collections.emptyList()
        );

        corsaProgrammata = etnaLink.getGestioneCorseController().creaCorsa(
                "LIN-01", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(2026, 8, 11, 9, 0),
                LocalDateTime.of(2026, 8, 11, 10, 30),
                LocalDateTime.of(2026, 8, 11, 8, 30),
                "AA123BB", "VRDGPP75C12C351Y"
        );

        prenotazione = etnaLink.getPrenotazioneController().confermaPrenotazione(
                viaggiatore, corsaProgrammata.getCodice(),
                "Catania", "Rifugio Sapienza", 1, "BIGLIETTO_SINGOLO", null
        );
    }

    @AfterEach
    void tearDown() {
        EtnaLink.resetInstance();
    }

    @Test
    void testConvalidaTitoloABordoFlussoNominaleEDifformita() {
        List<Prenotazione> lista = controlloBordoController.getPrenotazioniCorsa(corsaProgrammata.getCodice());
        assertEquals(1, lista.size());

        // Posto errato -> eccezione
        assertThrows(IllegalArgumentException.class,
                () -> controlloBordoController.convalidaTitoloABordo(
                        corsaProgrammata.getCodice(), prenotazione.getCodice(), 2, true));

        // Requisiti riduzione non verificati -> eccezione
        assertThrows(IllegalStateException.class,
                () -> controlloBordoController.convalidaTitoloABordo(
                        corsaProgrammata.getCodice(), prenotazione.getCodice(), 1, false));

        // Convalida regolare sul posto 1
        Prenotazione convalidata = controlloBordoController.convalidaTitoloABordo(
                corsaProgrammata.getCodice(), prenotazione.getCodice(), 1, true);
        assertEquals("CONVALIDATA", convalidata.getStato());

        // Tentativo di seconda convalida -> eccezione
        assertThrows(IllegalStateException.class,
                () -> controlloBordoController.convalidaTitoloABordo(
                        corsaProgrammata.getCodice(), prenotazione.getCodice(), 1, true));
    }

    @Test
    void testRegistraFineCorsaEntroSogliaNonErogaVoucher() {
        // Arrivo con 30 minuti esatti di ritardo (11:00 vs 10:30 previsto) -> nessun voucher (BVA)
        List<VoucherIndennizzo> vouchers = controlloBordoController.registraFineCorsa(
                corsaProgrammata.getCodice(), "VRDGPP75C12C351Y",
                LocalDateTime.of(2026, 8, 11, 11, 0)
        );

        assertTrue(vouchers.isEmpty());
        assertEquals("COMPLETATA", corsaProgrammata.getStato());
        assertEquals(30, corsaProgrammata.getMinutiRitardo());
        assertEquals(0.0, viaggiatore.getCreditoTotaleVoucher(), 0.001);
        assertEquals("VALIDA", prenotazione.getStato());
    }

    @Test
    void testRegistraFineCorsaConRitardoErogaVoucherENotificaPasseggeri() {
        controlloBordoController.convalidaTitoloABordo(
                corsaProgrammata.getCodice(), prenotazione.getCodice(), 1, true);

        // Arrivo con 40 minuti di ritardo (11:10 vs 10:30 previsto) -> oltre soglia 30 min (RD5)
        List<VoucherIndennizzo> vouchers = controlloBordoController.registraFineCorsa(
                corsaProgrammata.getCodice(), "VRDGPP75C12C351Y",
                LocalDateTime.of(2026, 8, 11, 11, 10)
        );

        assertEquals(1, vouchers.size());
        assertEquals("VCH-0001", vouchers.get(0).getCodice());
        assertEquals("INDENNIZZATA", prenotazione.getStato());
        assertEquals(1, viaggiatore.getVouchers().size());
        assertTrue(viaggiatore.getCreditoTotaleVoucher() > 0.0);
        assertFalse(viaggiatore.getNotifiche().isEmpty());
    }

    @Test
    void testComunicaVariazioneCorsaInviaNotificaAiPrenotatiEBloccaAutistaNonAssegnato() {
        // Autista non assegnato -> eccezione
        assertThrows(IllegalStateException.class,
                () -> controlloBordoController.comunicaVariazioneCorsa(
                        corsaProgrammata.getCodice(), "BNCCRM82D15C351Z",
                        "DEVIAZIONE_PERCORSO", "Deviazione su SP92 per lavori"));

        // Autista titolare -> notifica inviata al viaggiatore prenotato
        int notificati = controlloBordoController.comunicaVariazioneCorsa(
                corsaProgrammata.getCodice(), "VRDGPP75C12C351Y",
                "DEVIAZIONE_PERCORSO", "Deviazione su SP92 per lavori");

        assertEquals(1, notificati);
        assertEquals(1, viaggiatore.getNotifiche().size());
        assertTrue(viaggiatore.getNotifiche().get(0).getOggetto().contains("VARIAZIONE_CORSA"));
    }
}
