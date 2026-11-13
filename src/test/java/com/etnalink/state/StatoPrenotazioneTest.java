package com.etnalink.state;

import com.etnalink.dominio.Posto;
import com.etnalink.dominio.Prenotazione;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class StatoPrenotazioneTest {

    private Prenotazione prenotazione;

    @BeforeEach
    void setUp() {
        Posto posto = new Posto(1, "PREMIUM", "FINESTRINO");
        prenotazione = new Prenotazione("PRN-0001", "BIGLIETTO_SINGOLO", 10.0,
                LocalDateTime.of(2026, 8, 10, 10, 0), "VALIDA",
                null, null, null, posto, null);
    }

    @Test
    void testTransizioneValidaAConvalidata() {
        assertEquals("VALIDA", prenotazione.getStato());
        assertInstanceOf(PrenotazioneValidaState.class, prenotazione.getStatoObj());

        prenotazione.convalida(1);

        assertEquals("CONVALIDATA", prenotazione.getStato());
        assertInstanceOf(PrenotazioneConvalidataState.class, prenotazione.getStatoObj());
    }

    @Test
    void testConvalidaConPostoErratoLanciaEccezione() {
        assertThrows(IllegalArgumentException.class, () -> prenotazione.convalida(2));
        assertEquals("VALIDA", prenotazione.getStato());
    }

    @Test
    void testDoppiaConvalidaLanciaEccezione() {
        prenotazione.convalida(1);
        assertThrows(IllegalStateException.class, () -> prenotazione.convalida(1));
    }

    @Test
    void testAnnullamentoDopoConvalidaLanciaEccezione() {
        prenotazione.convalida(1);
        assertThrows(IllegalStateException.class, () -> prenotazione.annulla());
        assertEquals("CONVALIDATA", prenotazione.getStato());
    }

    @Test
    void testTransizioneConvalidataAIndennizzataEDoppioIndennizzoBloccato() {
        prenotazione.convalida(1);
        prenotazione.erogaIndennizzo(2.50);

        assertEquals("INDENNIZZATA", prenotazione.getStato());
        assertInstanceOf(PrenotazioneIndennizzataState.class, prenotazione.getStatoObj());

        assertThrows(IllegalStateException.class, () -> prenotazione.erogaIndennizzo(2.50));
        assertThrows(IllegalStateException.class, () -> prenotazione.annulla());
        assertThrows(IllegalStateException.class, () -> prenotazione.convalida(1));
    }

    @Test
    void testOperazioniSuPrenotazioneAnnullataLancianoEccezione() {
        prenotazione.annulla();
        assertEquals("ANNULLATA", prenotazione.getStato());
        assertInstanceOf(PrenotazioneAnnullataState.class, prenotazione.getStatoObj());

        assertThrows(IllegalStateException.class, () -> prenotazione.convalida(1));
        assertThrows(IllegalStateException.class, () -> prenotazione.erogaIndennizzo(1.50));
        assertThrows(IllegalStateException.class, () -> prenotazione.annulla());
    }
}
