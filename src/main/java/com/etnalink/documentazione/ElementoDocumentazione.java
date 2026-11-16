package com.etnalink.documentazione;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Interfaccia Component per il Pattern GoF Composite.
 * Rappresenta uniformemente sia i contenitori gerarchici (CartellaDocumentazione)
 * sia i singoli documenti informativi foglia (DocumentoLinea).
 */
public interface ElementoDocumentazione {

    String getId();

    String getNome();

    void setNome(String nome);

    String getDescrizione();

    String getPathRelativo();

    void setPathRelativo(String pathRelativo);

    LocalDateTime getDataCreazione();

    long getDimensioneBytes();

    boolean isCartella();

    String getCodiceLinea();

    List<ElementoDocumentazione> elenca();

    AnteprimaDocumento visualizza();
}
