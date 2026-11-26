package com.etnalink.documentazione;

import java.util.HashMap;
import java.util.Map;

/**
 * Foglia concreta del Pattern Composite: rappresenta il regolamento contrattuale e comportamentale
 * di bordo per i passeggeri della linea.
 */
public class RegolamentoBordo extends DocumentoLinea {

    private final String versioneRegolamento;

    public RegolamentoBordo(String nome, String descrizione, String pathRelativo,
                            byte[] contenuto, String codiceLinea,
                            String versioneRegolamento) {
        super(nome, descrizione, pathRelativo, contenuto, codiceLinea, TipoDocumentoLinea.REGOLAMENTO_BORDO);
        this.versioneRegolamento = versioneRegolamento != null ? versioneRegolamento : "v1.0";
    }

    public String getVersioneRegolamento() {
        return versioneRegolamento;
    }

    @Override
    public AnteprimaDocumento anteprima() {
        Map<String, Object> extra = new HashMap<>();
        extra.put("versioneRegolamento", versioneRegolamento);
        String testo = "Regolamento di Bordo (" + versioneRegolamento + ") - Linea " + codiceLinea;
        return new AnteprimaDocumento(id, nome, descrizione, tipo, getMimeType(), testo, dimensioneBytes, extra);
    }

    @Override
    public String getMimeType() {
        return "application/pdf";
    }
}
