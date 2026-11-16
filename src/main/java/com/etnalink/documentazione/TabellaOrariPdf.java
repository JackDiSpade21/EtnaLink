package com.etnalink.documentazione;

import com.etnalink.documentazione.repository.IDocumentazioneLineaRepository;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Foglia concreta del Pattern Composite: rappresenta il quadro orario ufficiale in formato PDF
 * associato a una linea di trasporto.
 */
public class TabellaOrariPdf extends DocumentoLinea {

    private final int numeroPagine;
    private final String validitaStagionale;

    public TabellaOrariPdf(String nome, String descrizione, String pathRelativo,
                           long dimensioneBytes, String codiceLinea,
                           IDocumentazioneLineaRepository repository,
                           int numeroPagine, String validitaStagionale) {
        super(nome, descrizione, pathRelativo, dimensioneBytes, codiceLinea,
                TipoDocumentoLinea.TABELLA_ORARI_PDF, repository);
        this.numeroPagine = Math.max(1, numeroPagine);
        this.validitaStagionale = validitaStagionale != null ? validitaStagionale : "ANNUALE";
    }

    public int getNumeroPagine() {
        return numeroPagine;
    }

    public String getValiditaStagionale() {
        return validitaStagionale;
    }

    @Override
    public AnteprimaDocumento anteprima() {
        Map<String, Object> extra = new HashMap<>();
        extra.put("numeroPagine", numeroPagine);
        extra.put("validitaStagionale", validitaStagionale);
        String testo = "Quadro Orario PDF (" + numeroPagine + " pag., validità: " + validitaStagionale + ") - " + nome;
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
            throw new RuntimeException("Impossibile scaricare la tabella orari PDF: " + e.getMessage(), e);
        }
    }

    @Override
    public String getMimeType() {
        return "application/pdf";
    }
}
