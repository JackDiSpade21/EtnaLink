package com.etnalink.documentazione;

import com.etnalink.documentazione.repository.IDocumentazioneLineaRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Foglia concreta del Pattern Composite: rappresenta una nota informativa o avviso testuale
 * caricato nella documentazione della linea.
 */
public class AvvisoTestuale extends DocumentoLinea {

    public AvvisoTestuale(String nome, String descrizione, String pathRelativo,
                          long dimensioneBytes, String codiceLinea,
                          IDocumentazioneLineaRepository repository) {
        super(nome, descrizione, pathRelativo, dimensioneBytes, codiceLinea,
                TipoDocumentoLinea.AVVISO_TESTUALE, repository);
    }

    @Override
    public AnteprimaDocumento anteprima() {
        String estratto = descrizione;
        if (repository != null && repository.esiste(pathRelativo)) {
            try {
                byte[] bytes = repository.leggiFile(pathRelativo);
                String fullText = new String(bytes, StandardCharsets.UTF_8);
                estratto = fullText.length() > 160 ? fullText.substring(0, 160) + "..." : fullText;
            } catch (IOException ignored) {
            }
        }
        Map<String, Object> extra = new HashMap<>();
        extra.put("codifica", "UTF-8");
        return new AnteprimaDocumento(id, nome, descrizione, tipo, getMimeType(), estratto, dimensioneBytes, extra);
    }

    @Override
    public byte[] scarica() {
        if (repository == null) {
            return new byte[0];
        }
        try {
            return repository.leggiFile(pathRelativo);
        } catch (IOException e) {
            throw new RuntimeException("Impossibile scaricare l'avviso testuale: " + e.getMessage(), e);
        }
    }

    @Override
    public String getMimeType() {
        return "text/plain";
    }
}
