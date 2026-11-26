package com.etnalink.documentazione;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class PolymorphismDocumentoLineaTest {

    @Test
    void testTabellaOrariPdfMimeTypeAnteprimaEScarica() {
        byte[] pdfBytes = "%PDF-1.4 Orario".getBytes(StandardCharsets.UTF_8);
        DocumentoLinea tabella = new TabellaOrariPdf(
                "orari.pdf", "Orari invernali", "LIN-01/orari.pdf",
                pdfBytes, "LIN-01", 4, "INVERNALE"
        );

        assertEquals("application/pdf", tabella.getMimeType());
        assertEquals(4, tabella.visualizza().getMetadatiExtra().get("numeroPagine"));
        assertEquals("INVERNALE", tabella.visualizza().getMetadatiExtra().get("validitaStagionale"));
        assertArrayEquals(pdfBytes, tabella.scarica());
    }

    @Test
    void testMappaPercorsoMimeTypeAnteprimaEScarica() {
        byte[] pngBytes = "PNG_DATA".getBytes(StandardCharsets.UTF_8);
        DocumentoLinea mappa = new MappaPercorso(
                "mappa.png", "Mappa fermate", "LIN-01/mappa.png",
                pngBytes, "LIN-01", "3840x2160", "1:10000"
        );

        assertEquals("image/png", mappa.getMimeType());
        assertEquals("3840x2160", mappa.visualizza().getMetadatiExtra().get("risoluzione"));
        assertEquals("1:10000", mappa.visualizza().getMetadatiExtra().get("scalaMappa"));
        assertArrayEquals(pngBytes, mappa.scarica());
    }

    @Test
    void testRegolamentoBordoMimeTypeAnteprimaEScarica() {
        byte[] regBytes = "%PDF-1.4 Regolamento".getBytes(StandardCharsets.UTF_8);
        DocumentoLinea regolamento = new RegolamentoBordo(
                "regolamento.pdf", "Condizioni di trasporto", "LIN-01/regolamento.pdf",
                regBytes, "LIN-01", "v3.1"
        );

        assertEquals("application/pdf", regolamento.getMimeType());
        assertEquals("v3.1", regolamento.visualizza().getMetadatiExtra().get("versioneRegolamento"));
        assertArrayEquals(regBytes, regolamento.scarica());
    }

    @Test
    void testAvvisoTestualeMimeTypeAnteprimaEScarica() {
        byte[] txtBytes = "Avviso importante: obbligo catene a bordo".getBytes(StandardCharsets.UTF_8);
        DocumentoLinea avviso = new AvvisoTestuale(
                "avviso.txt", "Nota invernale", "LIN-01/avviso.txt",
                txtBytes, "LIN-01"
        );

        assertEquals("text/plain", avviso.getMimeType());
        assertTrue(avviso.visualizza().getTestoAnteprima().contains("obbligo catene"));
        assertArrayEquals(txtBytes, avviso.scarica());
    }

    @Test
    void testLinkInformativoMimeTypeAnteprimaEScarica() {
        DocumentoLinea link = new LinkInformativo(
                "Meteo Etna", "Bollettino vulcanologico",
                "https://www.etnalink.it/meteo-etna", "LIN-01"
        );

        assertEquals("text/uri-list", link.getMimeType());
        assertEquals("https://www.etnalink.it/meteo-etna", link.visualizza().getMetadatiExtra().get("urlDestinazione"));
        assertTrue(new String(link.scarica(), StandardCharsets.UTF_8).contains("https://www.etnalink.it/meteo-etna"));
    }
}
