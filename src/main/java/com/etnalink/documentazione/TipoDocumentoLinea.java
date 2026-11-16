package com.etnalink.documentazione;

/**
 * Enumerazione delle tipologie di documenti informativi associabili a una linea.
 */
public enum TipoDocumentoLinea {
    TABELLA_ORARI_PDF("Tabella Orari PDF", "application/pdf"),
    MAPPA_PERCORSO("Mappa del Percorso", "image/png"),
    REGOLAMENTO_BORDO("Regolamento di Bordo", "application/pdf"),
    AVVISO_TESTUALE("Avviso Informativo Testuale", "text/plain"),
    LINK_INFORMATIVO("Link Informativo Esterno", "text/uri-list");

    private final String descrizione;
    private final String defaultMimeType;

    TipoDocumentoLinea(String descrizione, String defaultMimeType) {
        this.descrizione = descrizione;
        this.defaultMimeType = defaultMimeType;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public String getDefaultMimeType() {
        return defaultMimeType;
    }
}
