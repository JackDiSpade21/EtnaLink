package com.etnalink.validation;

import com.etnalink.dominio.*;
import com.etnalink.generator.ClockProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ValidationChainTest {

    private Corsa corsa;
    private Tratta tratta;
    private Viaggiatore viaggiatore;
    private LocalDateTime dataOraCorrente;

    @BeforeEach
    void setUp() {
        ClockProvider.getInstance().setFixedClock(LocalDateTime.of(2026, 6, 1, 8, 0));
        dataOraCorrente = ClockProvider.getInstance().now();

        Linea linea = new Linea("LIN-01", "Catania - Etna Sud", "EXTRAURBANA", "ATTIVA");
        tratta = new Tratta("Catania", "Nicolosi", 18.0, 0.15);
        linea.aggiungiTratta(tratta);

        Autobus bus = new Autobus("AA123BB", "STANDARD", 2);
        bus.aggiungiPosto(new Posto(1, "SEMPLICE", "FINESTRINO"));
        bus.aggiungiPosto(new Posto(2, "SEMPLICE", "STANDARD"));

        Autista autista = new Autista("Giuseppe", "Verdi", "autista@etnalink.it", "Aut2026!", "VRDGPP75C12C351Y", 1800.0);

        corsa = new Corsa("CRS-0001", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(2026, 6, 1, 10, 0),
                LocalDateTime.of(2026, 6, 1, 11, 30),
                LocalDateTime.of(2026, 6, 1, 9, 0),
                "PROGRAMMATA", linea, bus, autista);
        corsa.clonaMappaPosti(bus);

        viaggiatore = new Viaggiatore("Mario", "Rossi", "mario@test.it", "Pass1234!",
                "RSSMRA90A01C351X", LocalDate.of(1990, 1, 1));
    }

    @AfterEach
    void tearDown() {
        ClockProvider.getInstance().reset();
    }

    @Test
    void chain_tuttiIParametriValidi_ritornaTrue() {
        PrenotazioneContext ctx = new PrenotazioneContext(viaggiatore, corsa, tratta, 1, "BIGLIETTO_SINGOLO", null, dataOraCorrente);
        PrenotazioneValidator chain = ValidationChainBuilder.buildDefaultChain();

        assertTrue(chain.validate(ctx));
    }

    @Test
    void terminePrenotazioneValidator_dataOltreScadenza_lanciaIllegalStateException() {
        LocalDateTime oltreScadenza = LocalDateTime.of(2026, 6, 1, 9, 30);
        PrenotazioneContext ctx = new PrenotazioneContext(viaggiatore, corsa, tratta, 1, "BIGLIETTO_SINGOLO", null, oltreScadenza);

        TerminePrenotazioneValidator validator = new TerminePrenotazioneValidator();
        assertThrows(IllegalStateException.class, () -> validator.validate(ctx));
    }

    @Test
    void terminePrenotazioneValidator_corsaAnnullata_lanciaIllegalStateException() {
        corsa.setStato("ANNULLATA");
        PrenotazioneContext ctx = new PrenotazioneContext(viaggiatore, corsa, tratta, 1, "BIGLIETTO_SINGOLO", null, dataOraCorrente);

        TerminePrenotazioneValidator validator = new TerminePrenotazioneValidator();
        assertThrows(IllegalStateException.class, () -> validator.validate(ctx));
    }

    @Test
    void capienzaEPostoValidator_postoOccupato_lanciaIllegalStateException() {
        corsa.occupaPosto(1);
        PrenotazioneContext ctx = new PrenotazioneContext(viaggiatore, corsa, tratta, 1, "BIGLIETTO_SINGOLO", null, dataOraCorrente);

        CapienzaEPostoValidator validator = new CapienzaEPostoValidator();
        assertThrows(IllegalStateException.class, () -> validator.validate(ctx));
    }

    @Test
    void prenotazioneDuplicataValidator_viaggiatoreGiaPrenotato_lanciaIllegalStateException() {
        Prenotazione p = new Prenotazione("PRN-0001", "BIGLIETTO_SINGOLO", 5.0, dataOraCorrente, "VALIDA",
                viaggiatore, corsa, tratta, new Posto(2, "SEMPLICE", "STANDARD"), null);
        corsa.getPrenotazioni().add(p);

        PrenotazioneContext ctx = new PrenotazioneContext(viaggiatore, corsa, tratta, 1, "BIGLIETTO_SINGOLO", null, dataOraCorrente);
        PrenotazioneDuplicataValidator validator = new PrenotazioneDuplicataValidator();

        assertThrows(IllegalStateException.class, () -> validator.validate(ctx));
    }

    @Test
    void validitaAbbonamentoValidator_abbonamentoLineaDiverso_lanciaIllegalStateException() {
        Linea altraLinea = new Linea("LIN-99", "Altra Linea", "URBANA", "ATTIVA");
        PoliticaAbbonamento pol = new PoliticaAbbonamento("POL-01", "MENSILE", 30.0, true, 2, 0);
        Abbonamento abb = new Abbonamento("ABB-0001", LocalDate.of(2026, 6, 1), LocalDate.of(2026, 7, 1), 30.0, pol, altraLinea);

        PrenotazioneContext ctx = new PrenotazioneContext(viaggiatore, corsa, tratta, 1, "ABBONAMENTO", abb, dataOraCorrente);
        ValiditaAbbonamentoValidator validator = new ValiditaAbbonamentoValidator();

        assertThrows(IllegalStateException.class, () -> validator.validate(ctx));
    }
}
