package com.etnalink.documentazione.repository;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Pure Fabrication, Indirection e Protected Variations (GRASP):
 * Interfaccia di disaccoppiamento tra il modello Composite della documentazione di linea
 * e il sottosistema di persistenza fisica su FileSystem.
 */
public interface IDocumentazioneLineaRepository {

    void salvaFile(String pathRelativo, byte[] contenuto) throws IOException;

    byte[] leggiFile(String pathRelativo) throws IOException;

    boolean eliminaFile(String pathRelativo);

    void creaDirectory(String pathRelativo);

    boolean eliminaDirectory(String pathRelativo);

    boolean esiste(String pathRelativo);

    long getDimensioneFile(String pathRelativo);

    Path getRootPath();
}
