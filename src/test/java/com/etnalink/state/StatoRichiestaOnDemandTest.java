package com.etnalink.state;

import com.etnalink.dominio.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StatoRichiestaOnDemandTest {

    private RichiestaOnDemand richiesta;

    @BeforeEach
    void setUp() {
        Viaggiatore v = new Viaggiatore("Luca", "Bianchi", "luca@test.it", "Pass1234!",
                "BNCLCU95A01C351K", LocalDate.of(1995, 5, 10));
        Linea l = new Linea("LIN-01", "Catania - Etna Sud", "EXTRAURBANA", "ATTIVA");
        Tratta t = new Tratta("Catania", "Nicolosi", 18.0, 0.15);
        Autista aut = new Autista("Giuseppe", "Verdi", "autista@etnalink.it", "Aut2026!", "VRDGPP75C12C351Y", 1850.0);

        richiesta = new RichiestaOnDemand(
                "OND-0001", v, l, List.of(t), "VIP", 15,
                LocalDateTime.of(2026, 6, 10, 9, 0),
                LocalDateTime.of(2026, 6, 10, 11, 0),
                aut
        );
    }

    @Test
    void testStatoInizialeInAttesaETransizioneAdApprovata() {
        assertEquals("IN_ATTESA", richiesta.getStato());
        assertInstanceOf(RichiestaInAttesaState.class, richiesta.getStatoObj());

        richiesta.approva();
        assertEquals("APPROVATA", richiesta.getStato());
        assertInstanceOf(RichiestaApprovataState.class, richiesta.getStatoObj());
    }

    @Test
    void testBloccoOperazioniSuRichiestaGiaApprovata() {
        richiesta.approva();
        assertThrows(IllegalStateException.class, () -> richiesta.approva());
        assertThrows(IllegalStateException.class, () -> richiesta.rifiuta("Ripensamento"));
    }

    @Test
    void testTransizioneInAttesaARifiutataConMotivazioneValida() {
        richiesta.rifiuta("Indisponibilità scorta tecnica per il mezzo VIP");
        assertEquals("RIFIUTATA", richiesta.getStato());
        assertInstanceOf(RichiestaRifiutataState.class, richiesta.getStatoObj());
        assertEquals("Indisponibilità scorta tecnica per il mezzo VIP", richiesta.getMotivazioneRifiuto());
    }

    @Test
    void testRifiutoConMotivazioneVuotaEBloccoSuRichiestaGiaRifiutata() {
        assertThrows(IllegalArgumentException.class, () -> richiesta.rifiuta("   "));

        richiesta.rifiuta("Percorso non autorizzato");
        assertThrows(IllegalStateException.class, () -> richiesta.approva());
        assertThrows(IllegalStateException.class, () -> richiesta.rifiuta("Secondo rifiuto"));
    }
}
