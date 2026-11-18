package com.etnalink.controller;

import com.etnalink.documentazione.*;
import com.etnalink.documentazione.repository.FileSystemDocumentazioneLineaRepository;
import com.etnalink.generator.ClockProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class DocumentazioneLineaControllerTest {

    @TempDir
    Path tempDir;

    private EtnaLink etnaLink;
    private DocumentazioneLineaController controller;

    @BeforeEach
    void setUp() {
        EtnaLink.resetInstance();
        ClockProvider.getInstance().setFixedClock(LocalDateTime.of(2026, 6, 1, 9, 0));
        etnaLink = EtnaLink.getInstance();
        etnaLink.inizializzaDatiDiBase();
        controller = etnaLink.getDocumentazioneLineaController();
        controller.setRepository(new FileSystemDocumentazioneLineaRepository(tempDir));
    }

    @AfterEach
    void tearDown() {
        EtnaLink.resetInstance();
    }

    @Test
    void testCaricaConsultaEScaricaDocumentoSuLinea() {
        CartellaDocumentazione cartellaOrari = controller.creaCartella(
                "LIN-01", null, "Orari_2026", "Cartella quadri orari"
        );
        assertNotNull(cartellaOrari);

        byte[] contenutoPdf = "%PDF-1.4 Orario Catania-Rifugio Sapienza".getBytes(StandardCharsets.UTF_8);
        DocumentoLinea doc = controller.caricaDocumento(
                "LIN-01", cartellaOrari.getId(), "Quadro_Estivo.pdf",
                "Orario ufficiale estivo", TipoDocumentoLinea.TABELLA_ORARI_PDF, contenutoPdf
        );

        AnteprimaDocumento anteprima = controller.consultaDocumento(doc.getId());
        assertEquals("application/pdf", anteprima.getMimeType());
        assertEquals(contenutoPdf.length, anteprima.getDimensioneBytes());

        DocumentazioneLineaController.DownloadDocumentoResponse download = controller.scaricaDocumento(doc.getId());
        assertEquals("Quadro_Estivo.pdf", download.getNomeFile());
        assertArrayEquals(contenutoPdf, download.getBytes());
    }

    @Test
    void testScaricaCartellaComeFileSingoloLanciaEccezione() {
        CartellaDocumentazione cartella = controller.creaCartella(
                "LIN-01", null, "Regolamenti", "Cartella regolamenti"
        );
        assertThrows(IllegalArgumentException.class, () ->
                controller.scaricaDocumento(cartella.getId())
        );
    }

    @Test
    void testEliminaElementoEProtezioneCartellaRadice() {
        CartellaDocumentazione radice = controller.getAlberoDocumentazioneLinea("LIN-01");
        assertThrows(IllegalStateException.class, () ->
                controller.eliminaElemento("LIN-01", radice.getId())
        );

        DocumentoLinea doc = controller.caricaDocumento(
                "LIN-01", null, "Nota.txt", "Avviso",
                TipoDocumentoLinea.AVVISO_TESTUALE, "Testo".getBytes(StandardCharsets.UTF_8)
        );
        assertTrue(controller.eliminaElemento("LIN-01", doc.getId()));
        assertNull(controller.trovaElementoById(doc.getId()));
    }
}
