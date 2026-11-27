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

class GestioneCorseControllerTest {

    private EtnaLink etnaLink;
    private GestioneCorseController controller;

    @BeforeEach
    void setUp() {
        EtnaLink.resetInstance();
        ClockProvider.getInstance().setFixedClock(LocalDateTime.of(2026, 6, 1, 7, 0));
        etnaLink = EtnaLink.getInstance();
        etnaLink.inizializzaDatiDiBase();
        controller = etnaLink.getGestioneCorseController();
    }

    @AfterEach
    void tearDown() {
        EtnaLink.resetInstance();
    }

    @Test
    void creaCorsa_conParametriValidi_creaCorsaProgrammataEClonaMappaPosti() {
        LocalDate giorno = ClockProvider.getInstance().today();
        LocalDateTime partenza = LocalDateTime.of(giorno, LocalTime.of(8, 0));
        LocalDateTime arrivo = LocalDateTime.of(giorno, LocalTime.of(9, 30));
        LocalDateTime termine = LocalDateTime.of(giorno, LocalTime.of(7, 30));

        Corsa c = controller.creaCorsa("LIN-01", "DI_LINEA", "GIORNALIERA",
                partenza, arrivo, termine, "AA123BB", "VRDGPP75C12C351Y");

        assertNotNull(c);
        assertTrue(c.getCodice().startsWith("CRS-"));
        assertEquals("PROGRAMMATA", c.getStato());
        assertEquals(4, c.getPostiDisponibili().size());
        assertEquals("LIN-01", c.getLinea().getCodice());
        assertEquals("AA123BB", c.getAutobus().getTarga());
        assertEquals("VRDGPP75C12C351Y", c.getAutista().getCodiceFiscale());
    }

    @Test
    void creaCorsa_lineaInBozza_lanciaIllegalStateException() {
        LocalDate giorno = ClockProvider.getInstance().today();
        LocalDateTime partenza = LocalDateTime.of(giorno, LocalTime.of(8, 0));
        LocalDateTime arrivo = LocalDateTime.of(giorno, LocalTime.of(9, 30));
        LocalDateTime termine = LocalDateTime.of(giorno, LocalTime.of(7, 30));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                controller.creaCorsa("LIN-03", "DI_LINEA", "GIORNALIERA", // LIN-03 è in BOZZA
                        partenza, arrivo, termine, "AA123BB", "VRDGPP75C12C351Y")
        );
        assertTrue(ex.getMessage().contains("linea non è attiva o è in bozza"));
    }

    @Test
    void creaCorsa_sovrapposizioneAutobus_lanciaIllegalStateException() {
        LocalDate giorno = ClockProvider.getInstance().today();
        LocalDateTime partenza1 = LocalDateTime.of(giorno, LocalTime.of(8, 0));
        LocalDateTime arrivo1 = LocalDateTime.of(giorno, LocalTime.of(10, 0));
        LocalDateTime termine1 = LocalDateTime.of(giorno, LocalTime.of(7, 30));

        controller.creaCorsa("LIN-01", "DI_LINEA", "GIORNALIERA",
                partenza1, arrivo1, termine1, "AA123BB", "VRDGPP75C12C351Y");

        // Stesso autobus "AA123BB" in fascia oraria sovrapposta (9:00 - 11:00) con altro autista
        LocalDateTime partenza2 = LocalDateTime.of(giorno, LocalTime.of(9, 0));
        LocalDateTime arrivo2 = LocalDateTime.of(giorno, LocalTime.of(11, 0));
        LocalDateTime termine2 = LocalDateTime.of(giorno, LocalTime.of(7, 30));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                controller.creaCorsa("LIN-02", "DI_LINEA", "GIORNALIERA",
                        partenza2, arrivo2, termine2, "AA123BB", "VRDGPP75C12C351Y")
        );
        assertTrue(ex.getMessage().contains("Autobus AA123BB già impegnato"));
    }

    @Test
    void creaCorsa_autistaSenzaTurnoNellaFascia_lanciaIllegalStateException() {
        LocalDate giorno = ClockProvider.getInstance().today();
        // Turno di Giuseppe Verdi è 06:00 - 14:00. Chiediamo corsa notturna 22:00 - 23:30
        LocalDateTime partenza = LocalDateTime.of(giorno, LocalTime.of(22, 0));
        LocalDateTime arrivo = LocalDateTime.of(giorno, LocalTime.of(23, 30));
        LocalDateTime termine = LocalDateTime.of(giorno, LocalTime.of(20, 0));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                controller.creaCorsa("LIN-01", "DI_LINEA", "GIORNALIERA",
                        partenza, arrivo, termine, "AA123BB", "VRDGPP75C12C351Y")
        );
        assertTrue(ex.getMessage().contains("non ha un turno di lavoro"));
    }

    @Test
    void modificaCorsa_conDatiValidi_aggiornaCampiEInviaNotifica() {
        LocalDate giorno = ClockProvider.getInstance().today();
        Corsa corsa = controller.creaCorsa("LIN-01", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(giorno, LocalTime.of(8, 0)),
                LocalDateTime.of(giorno, LocalTime.of(9, 30)),
                LocalDateTime.of(giorno, LocalTime.of(7, 30)),
                "AA123BB", "VRDGPP75C12C351Y");

        Viaggiatore v = etnaLink.getRegistrazioneController().registraViaggiatore(
                "Elena", "Motta", "elena@test.it", "Pass1234!",
                "MTTLNE94D41C351X", LocalDate.of(1994, 4, 1), List.of()
        );
        corsa.registraOsservatore(v);

        LocalDateTime nuovaPartenza = LocalDateTime.of(giorno, LocalTime.of(8, 30));
        LocalDateTime nuovoArrivo = LocalDateTime.of(giorno, LocalTime.of(10, 0));

        boolean ok = controller.modificaCorsa(corsa.getCodice(), nuovaPartenza, nuovoArrivo,
                "AA123BB", "VRDGPP75C12C351Y");

        assertTrue(ok);
        assertEquals("MODIFICATA", corsa.getStato());
        assertEquals(nuovaPartenza, corsa.getDataOraPartenza());
        assertEquals(1, v.getNotifiche().size());
        assertEquals("MODIFICA_CORSA", v.getNotifiche().get(0).getOggetto());
    }

    @Test
    void sopprimiCorsa_conPrenotazioniAttive_annullaPrenotazioniENotificaViaggiatori() {
        LocalDate giorno = ClockProvider.getInstance().today();
        Corsa corsa = controller.creaCorsa("LIN-01", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(giorno, LocalTime.of(10, 0)),
                LocalDateTime.of(giorno, LocalTime.of(11, 30)),
                LocalDateTime.of(giorno, LocalTime.of(9, 0)),
                "AA123BB", "VRDGPP75C12C351Y");

        Viaggiatore v = etnaLink.getRegistrazioneController().registraViaggiatore(
                "Enzo", "Salemi", "enzo@test.it", "Pass1234!",
                "SLMNZE90A01C351Y", LocalDate.of(1990, 1, 1), List.of()
        );

        Prenotazione pr = etnaLink.getPrenotazioneController().confermaPrenotazione(
                v, corsa.getCodice(), "Catania", "Nicolosi", 1, "BIGLIETTO_SINGOLO", null
        );
        assertEquals("VALIDA", pr.getStato());

        boolean res = controller.sopprimiCorsa(corsa.getCodice(), "Allerta meteo Etna con chiusura viabilità");

        assertTrue(res);
        assertEquals("ANNULLATA", corsa.getStato());
        assertEquals("ANNULLATA", pr.getStato());
        assertEquals(1, v.getNotifiche().size());
        assertEquals("SOPPRESSIONE_CORSA", v.getNotifiche().get(0).getOggetto());
        assertTrue(v.getNotifiche().get(0).getMessaggio().contains("Allerta meteo"));
        assertEquals(1, corsa.getNotificheGenerate().size());
    }

    @Test
    void creaCorsa_onDemandRichiedeStraordinario_rifiutaSeSoloTurnoOrdinario() {
        LocalDate giorno = ClockProvider.getInstance().today();
        // VRDGPP75C12C351Y ha solo TURNO_ORDINARIO 06:00-14:00
        assertThrows(IllegalStateException.class, () ->
                controller.creaCorsa("LIN-01", "ON_DEMAND", "UNICA",
                        LocalDateTime.of(giorno, LocalTime.of(8, 0)),
                        LocalDateTime.of(giorno, LocalTime.of(9, 30)),
                        LocalDateTime.of(giorno, LocalTime.of(7, 30)),
                        "AA123BB", "VRDGPP75C12C351Y")
        );

        Autista aut = etnaLink.trovaAutista("VRDGPP75C12C351Y");
        aut.aggiungiFasciaDisponibilita(new FasciaDisponibilita(giorno, LocalTime.of(14, 0), LocalTime.of(18, 0), "STRAORDINARIO"));
        Corsa extra = controller.creaCorsa("LIN-01", "ON_DEMAND", "UNICA",
                LocalDateTime.of(giorno, LocalTime.of(14, 30)),
                LocalDateTime.of(giorno, LocalTime.of(16, 0)),
                LocalDateTime.of(giorno, LocalTime.of(13, 0)),
                "AA123BB", "VRDGPP75C12C351Y");
        assertEquals("PROGRAMMATA", extra.getStato());
    }

    @Test
    void modificaCorsa_sostituzioneAutobusCapienzaOPostiInsufficienti_lanciaIllegalStateException() {
        LocalDate giorno = ClockProvider.getInstance().today();
        // Bus VIP999ZZ ha 2 PREMIUM e 1 SEMPLICE (capienza 3)
        Corsa corsa = controller.creaCorsa("LIN-01", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(giorno, LocalTime.of(8, 0)),
                LocalDateTime.of(giorno, LocalTime.of(9, 30)),
                LocalDateTime.of(giorno, LocalTime.of(7, 30)),
                "VIP999ZZ", "VRDGPP75C12C351Y");

        Viaggiatore v = etnaLink.getRegistrazioneController().registraViaggiatore(
                "Marco", "Neri", "marco.corsa@test.it", "Pass1234!",
                "NREMRC91A01C351L", LocalDate.of(1991, 1, 1), List.of()
        );
        // Prenota posto 1 PREMIUM
        etnaLink.getPrenotazioneController().confermaPrenotazione(
                v, corsa.getCodice(), "Catania", "Nicolosi", 1, "BIGLIETTO_SINGOLO", null
        );

        // Tentativo di sostituire con AA123BB (4 posti tutti SEMPLICE, 0 PREMIUM) -> deve bloccare (est. 6b)
        assertThrows(IllegalStateException.class, () ->
                controller.modificaCorsa(corsa.getCodice(),
                        LocalDateTime.of(giorno, LocalTime.of(8, 30)),
                        LocalDateTime.of(giorno, LocalTime.of(10, 0)),
                        "AA123BB", "VRDGPP75C12C351Y")
        );
    }
}
