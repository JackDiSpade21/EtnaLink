package com.etnalink.builder;

import com.etnalink.dominio.Viaggiatore;
import com.etnalink.generator.ClockProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ViaggiatoreBuilderTest {

    @BeforeEach
    void setUp() {
        ClockProvider.getInstance().setFixedClock(LocalDateTime.of(2026, 5, 10, 10, 0));
    }

    @AfterEach
    void tearDown() {
        ClockProvider.getInstance().reset();
    }

    @Test
    void build_conTuttiICampiValidi_creaViaggiatoreCorretto() {
        Viaggiatore v = new ViaggiatoreBuilder()
                .setNome("  Giulia  ")
                .setCognome("  Verdi ")
                .setEmail("Giulia.Verdi@Example.com ")
                .setPassword("Segreta123")
                .setCodiceFiscale("vrdgli95e41c351x")
                .setDataNascita(LocalDate.of(1995, 5, 20))
                .build();

        assertNotNull(v);
        assertEquals("Giulia", v.getNome());
        assertEquals("Verdi", v.getCognome());
        assertEquals("giulia.verdi@example.com", v.getEmail());
        assertEquals("VRDGLI95E41C351X", v.getCodiceFiscale());
        assertEquals(LocalDate.of(1995, 5, 20), v.getDataNascita());
    }

    @Test
    void setEmail_formatoNonValido_lanciaIllegalArgumentException() {
        ViaggiatoreBuilder builder = new ViaggiatoreBuilder()
                .setNome("Marco")
                .setCognome("Neri")
                .setEmail("marconeri_senza_chiocciola.it")
                .setPassword("Password123")
                .setCodiceFiscale("NRIMRC90A01C351Y")
                .setDataNascita(LocalDate.of(1990, 1, 1));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, builder::build);
        assertTrue(ex.getMessage().contains("Formato email non valido"));
    }

    @Test
    void setPassword_menoDiQuattroCaratteri_lanciaIllegalArgumentException() {
        ViaggiatoreBuilder builder = new ViaggiatoreBuilder()
                .setNome("Marco")
                .setCognome("Neri")
                .setEmail("marco@test.com")
                .setPassword("123")
                .setCodiceFiscale("NRIMRC90A01C351Y")
                .setDataNascita(LocalDate.of(1990, 1, 1));

        assertThrows(IllegalArgumentException.class, builder::build);
    }

    @Test
    void setCodiceFiscale_lunghezzaErrata_lanciaIllegalArgumentException() {
        ViaggiatoreBuilder builder = new ViaggiatoreBuilder()
                .setNome("Marco")
                .setCognome("Neri")
                .setEmail("marco@test.com")
                .setPassword("Pass1234")
                .setCodiceFiscale("CORTO123")
                .setDataNascita(LocalDate.of(1990, 1, 1));

        assertThrows(IllegalArgumentException.class, builder::build);
    }

    @Test
    void setDataNascita_dataFutura_lanciaIllegalArgumentException() {
        ViaggiatoreBuilder builder = new ViaggiatoreBuilder()
                .setNome("Marco")
                .setCognome("Neri")
                .setEmail("marco@test.com")
                .setPassword("Pass1234")
                .setCodiceFiscale("NRIMRC90A01C351Y")
                .setDataNascita(LocalDate.of(2128, 1, 1));

        assertThrows(IllegalArgumentException.class, builder::build);
    }

    @Test
    void build_under12_assegnaAutomaticamenteAgevolazione() {
        Viaggiatore v = new ViaggiatoreBuilder()
                .setNome("Luca")
                .setCognome("Piccolo")
                .setEmail("luca@test.com")
                .setPassword("Pass1234")
                .setCodiceFiscale("PCCLCU18E10C351Z")
                .setDataNascita(LocalDate.of(2018, 5, 1))
                .build();

        assertEquals(0.50, v.getScontoMassimoAgevolazioni(LocalDate.of(2026, 5, 10)));
        assertTrue(v.getAgevolazioni().stream().anyMatch(a -> "UNDER_12".equals(a.getTipo())));
    }

    @Test
    void build_over65_assegnaAutomaticamenteAgevolazione() {
        Viaggiatore v = new ViaggiatoreBuilder()
                .setNome("Nonno")
                .setCognome("Anziano")
                .setEmail("nonno@test.com")
                .setPassword("Pass1234")
                .setCodiceFiscale("NZNNNN50A01C351X")
                .setDataNascita(LocalDate.of(1950, 1, 1))
                .build();

        assertEquals(0.30, v.getScontoMassimoAgevolazioni(LocalDate.of(2026, 5, 10)));
        assertTrue(v.getAgevolazioni().stream().anyMatch(a -> "OVER_65".equals(a.getTipo())));
    }

    @Test
    void build_conAgevolazioneDisabilita_applicaScontoPermanente() {
        Viaggiatore v = new ViaggiatoreBuilder()
                .setNome("Paolo")
                .setCognome("Rossi")
                .setEmail("paolo@test.com")
                .setPassword("Pass1234")
                .setCodiceFiscale("RSSPLA92A01C351W")
                .setDataNascita(LocalDate.of(1992, 3, 15))
                .setAgevolazioniRichieste(List.of("DISABILITA"))
                .build();

        assertEquals(0.40, v.getScontoMassimoAgevolazioni(LocalDate.of(2026, 5, 10)));
        assertTrue(v.getAgevolazioni().stream().anyMatch(a -> "DISABILITA".equals(a.getTipo())));
    }
}
