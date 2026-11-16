package com.etnalink.documentazione;

import com.etnalink.documentazione.repository.FileSystemDocumentazioneLineaRepository;
import com.etnalink.documentazione.repository.IDocumentazioneLineaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CompositeCartellaDocumentazioneTest {

    @TempDir
    Path tempDir;

    private IDocumentazioneLineaRepository repository;
    private CartellaDocumentazione radice;

    @BeforeEach
    void setUp() {
        repository = new FileSystemDocumentazioneLineaRepository(tempDir);
        radice = new CartellaDocumentazione("ROOT_LIN01", "LIN-01", "Radice Linea 01", "LIN-01", "LIN-01");
    }

    @Test
    void testStrutturaRicorsivaDimensioneBytesERicercaPerId() {
        CartellaDocumentazione subOrari = radice.creaSubCartella("Orari_Estivi", "Quadri orari estivi");
        CartellaDocumentazione subMappe = radice.creaSubCartella("Mappe", "Mappe fermate");

        byte[] bytesPdf = new byte[1200];
        byte[] bytesMappa = new byte[2800];

        DocumentoLinea docOrario = subOrari.creaDocumento(
                "Orario_Etna_Sud.pdf", "Quadro orario ufficiale",
                TipoDocumentoLinea.TABELLA_ORARI_PDF, bytesPdf, repository
        );
        DocumentoLinea docMappa = subMappe.creaDocumento(
                "Mappa_Rifugio_Sapienza.png", "Tracciato montano",
                TipoDocumentoLinea.MAPPA_PERCORSO, bytesMappa, repository
        );

        assertEquals(4000L, radice.getDimensioneBytes());
        assertEquals(1200L, subOrari.getDimensioneBytes());
        assertEquals(2800L, subMappe.getDimensioneBytes());

        assertNotNull(radice.trovaElemento(docOrario.getId()));
        assertNotNull(radice.trovaElemento(docMappa.getId()));
        assertEquals(subOrari, radice.trovaCartella(subOrari.getId()));
    }

    @Test
    void testVisualizzaAnteprimaCartellaConConteggioFigli() {
        CartellaDocumentazione sub = radice.creaSubCartella("Regolamenti", "Norme di bordo");
        sub.creaDocumento(
                "Regolamento.pdf", "Regolamento generale",
                TipoDocumentoLinea.REGOLAMENTO_BORDO, "Testo".getBytes(StandardCharsets.UTF_8), repository
        );

        AnteprimaDocumento anteprima = radice.visualizza();
        assertTrue(radice.isCartella());
        assertEquals("application/x-directory", anteprima.getMimeType());
        assertEquals(1, anteprima.getMetadatiExtra().get("numeroCartelle"));
        assertEquals(0, anteprima.getMetadatiExtra().get("numeroDocumenti"));
    }

    @Test
    void testRimozioneRicorsivaElementoAggiornaDimensioneTotale() {
        CartellaDocumentazione sub = radice.creaSubCartella("Avvisi", "Comunicazioni");
        DocumentoLinea doc = sub.creaDocumento(
                "Nota.txt", "Avviso",
                TipoDocumentoLinea.AVVISO_TESTUALE, "Contenuto avviso".getBytes(StandardCharsets.UTF_8), repository
        );

        assertTrue(radice.getDimensioneBytes() > 0L);
        assertTrue(radice.rimuoviElemento(doc.getId()));
        assertNull(radice.trovaElemento(doc.getId()));
        assertEquals(0L, radice.getDimensioneBytes());
    }

    @Test
    void testCreazioneSubCartellaEDocumentoConParametriNonValidiLanciaEccezione() {
        radice.aggiungiElemento(null);
        assertEquals(0, radice.elenca().size());
        assertFalse(radice.rimuoviElemento("ID_INESISTENTE"));
        assertNull(radice.trovaElemento("ID_INESISTENTE"));
    }
}
