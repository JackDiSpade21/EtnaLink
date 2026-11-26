package com.etnalink.documentazione;

import java.util.HashMap;
import java.util.Map;

/**
 * Foglia concreta del Pattern Composite: rappresenta la mappa grafica del tracciato e delle fermate
 * di una linea di trasporto.
 */
public class MappaPercorso extends DocumentoLinea {

    private final String risoluzione;
    private final String scalaMappa;

    public MappaPercorso(String nome, String descrizione, String pathRelativo,
                         byte[] contenuto, String codiceLinea,
                         String risoluzione, String scalaMappa) {
        super(nome, descrizione, pathRelativo, contenuto, codiceLinea, TipoDocumentoLinea.MAPPA_PERCORSO);
        this.risoluzione = risoluzione != null ? risoluzione : "1920x1080";
        this.scalaMappa = scalaMappa != null ? scalaMappa : "1:25000";
    }

    public String getRisoluzione() {
        return risoluzione;
    }

    public String getScalaMappa() {
        return scalaMappa;
    }

    @Override
    public AnteprimaDocumento anteprima() {
        Map<String, Object> extra = new HashMap<>();
        extra.put("risoluzione", risoluzione);
        extra.put("scalaMappa", scalaMappa);
        String testo = "Mappa Percorso Linea " + codiceLinea + " [Risoluzione: " + risoluzione + ", Scala: " + scalaMappa + "]";
        return new AnteprimaDocumento(id, nome, descrizione, tipo, getMimeType(), testo, dimensioneBytes, extra);
    }

    @Override
    public String getMimeType() {
        return "image/png";
    }
}
