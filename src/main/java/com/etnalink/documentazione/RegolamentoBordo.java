package com.etnalink.documentazione;

import com.etnalink.documentazione.repository.IDocumentazioneLineaRepository;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Foglia concreta del Pattern Composite: rappresenta il regolamento contrattuale e comportamentale
 * di bordo per i passeggeri della linea.
 */
public class RegolamentoBordo extends DocumentoLinea {

    private final String versioneRegolamento;

    public RegolamentoBordo(String nome, String descrizione, String pathRelativo,
                            long dimensioneBytes, String codiceLinea,
                            IDocumentazioneLineaRepository repository,
                            String versioneRegolamento) {
        super(nome, descrizione, pathRelativo, dimensioneBytes, codiceLinea,
                TipoDocumentoLinea.REGOLAMENTO_BORDO, repository);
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
    public byte[] scarica() {
        if (repository == null) {
            return new byte[0];
        }
        try {
            return repository.leggiFile(pathRelativo);
        } catch (IOException e) {
            throw new RuntimeException("Impossibile scaricare il regolamento di bordo: " + e.getMessage(), e);
        }
    }

    @Override
    public String getMimeType() {
        return "application/pdf";
    }
}
