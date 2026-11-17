package com.etnalink.documentazione;

import com.etnalink.documentazione.repository.FileSystemDocumentazioneLineaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileSystemDocumentazioneRepositoryTest {

    @TempDir
    Path tempDir;

    private FileSystemDocumentazioneLineaRepository repository;

    @BeforeEach
    void setUp() {
        repository = new FileSystemDocumentazioneLineaRepository(tempDir);
    }

    @Test
    void testSalvaLeggiEdEliminaFileSuFileSystem() throws IOException {
        byte[] content = "Contenuto di prova EtnaLink".getBytes(StandardCharsets.UTF_8);
        repository.salvaFile("LIN-01/orari/test.txt", content);

        assertTrue(repository.esiste("LIN-01/orari/test.txt"));
        assertEquals(content.length, repository.getDimensioneFile("LIN-01/orari/test.txt"));
        assertArrayEquals(content, repository.leggiFile("LIN-01/orari/test.txt"));

        assertTrue(repository.eliminaFile("LIN-01/orari/test.txt"));
        assertFalse(repository.esiste("LIN-01/orari/test.txt"));
    }

    @Test
    void testCreazioneEdEliminazioneRicorsivaDirectory() throws IOException {
        repository.creaDirectory("LIN-02/mappe/dettaglio");
        repository.salvaFile("LIN-02/mappe/dettaglio/mappa.png", "PNG".getBytes(StandardCharsets.UTF_8));
        assertTrue(repository.esiste("LIN-02/mappe/dettaglio/mappa.png"));

        repository.eliminaDirectory("LIN-02/mappe");
        assertFalse(repository.esiste("LIN-02/mappe/dettaglio/mappa.png"));
    }

    @Test
    void testProtezionePathTraversalInScritturaLanciaSecurityException() {
        byte[] malicious = "exploit".getBytes(StandardCharsets.UTF_8);
        assertThrows(SecurityException.class, () ->
                repository.salvaFile("../../outside_secret.txt", malicious)
        );
    }

    @Test
    void testProtezionePathTraversalInLetturaLanciaSecurityException() {
        assertThrows(SecurityException.class, () ->
                repository.leggiFile("../../../Windows/win.ini")
        );
    }
}
