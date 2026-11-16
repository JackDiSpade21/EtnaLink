package com.etnalink.documentazione;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * DTO (Data Transfer Object) che serve a impacchettare e trasportare dati tra uno strato e l'altro dell'applicazione,
 * qui incapsula il risultato dell'anteprima polimorfica
 * di un elemento della documentazione di linea (Cartella o Documento foglia).
 */
public class AnteprimaDocumento {

    private final String id;
    private final String nome;
    private final String descrizione;
    private final TipoDocumentoLinea tipo;
    private final String mimeType;
    private final String testoAnteprima;
    private final long dimensioneBytes;
    private final Map<String, Object> metadatiExtra;

    public AnteprimaDocumento(String id, String nome, String descrizione,
                              TipoDocumentoLinea tipo, String mimeType,
                              String testoAnteprima, long dimensioneBytes,
                              Map<String, Object> metadatiExtra) {
        this.id = id;
        this.nome = nome;
        this.descrizione = descrizione;
        this.tipo = tipo;
        this.mimeType = mimeType;
        this.testoAnteprima = testoAnteprima;
        this.dimensioneBytes = dimensioneBytes;
        this.metadatiExtra = metadatiExtra != null
                ? new HashMap<>(metadatiExtra)
                : new HashMap<>();
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public TipoDocumentoLinea getTipo() {
        return tipo;
    }

    public String getMimeType() {
        return mimeType;
    }

    public String getTestoAnteprima() {
        return testoAnteprima;
    }

    public long getDimensioneBytes() {
        return dimensioneBytes;
    }

    public Map<String, Object> getMetadatiExtra() {
        return Collections.unmodifiableMap(metadatiExtra);
    }
}
