package com.etnalink.documentazione;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Foglia concreta del Pattern Composite: rappresenta una nota informativa o avviso testuale
 * caricato nella documentazione della linea.
 */
public class AvvisoTestuale extends DocumentoLinea {

    public AvvisoTestuale(String nome, String descrizione, String pathRelativo,
                          byte[] contenuto, String codiceLinea) {
        super(nome, descrizione, pathRelativo, contenuto, codiceLinea, TipoDocumentoLinea.AVVISO_TESTUALE);
    }

    @Override
    public AnteprimaDocumento anteprima() {
        String estratto = descrizione;
        if (contenuto != null && contenuto.length > 0) {
            String fullText = new String(contenuto, StandardCharsets.UTF_8);
            estratto = fullText.length() > 160 ? fullText.substring(0, 160) + "..." : fullText;
        }
        Map<String, Object> extra = new HashMap<>();
        extra.put("codifica", "UTF-8");
        return new AnteprimaDocumento(id, nome, descrizione, tipo, getMimeType(), estratto, dimensioneBytes, extra);
    }

    @Override
    public String getMimeType() {
        return "text/plain";
    }
}
