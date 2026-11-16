package com.etnalink.documentazione;

import com.etnalink.documentazione.repository.IDocumentazioneLineaRepository;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Foglia concreta del Pattern Composite: rappresenta un collegamento ipertestuale esterno
 * (es. portale infomobilità regionale o bollettino meteo Etna).
 */
public class LinkInformativo extends DocumentoLinea {

    private final String urlDestinazione;

    public LinkInformativo(String nome, String descrizione, String urlDestinazione,
                           String codiceLinea, IDocumentazioneLineaRepository repository) {
        super(nome, descrizione, urlDestinazione,
                urlDestinazione != null ? urlDestinazione.getBytes(StandardCharsets.UTF_8).length : 0,
                codiceLinea, TipoDocumentoLinea.LINK_INFORMATIVO, repository);
        this.urlDestinazione = urlDestinazione != null ? urlDestinazione : "";
    }

    public String getUrlDestinazione() {
        return urlDestinazione;
    }

    @Override
    public AnteprimaDocumento anteprima() {
        Map<String, Object> extra = new HashMap<>();
        extra.put("urlDestinazione", urlDestinazione);
        String testo = "Collegamento esterno: " + urlDestinazione;
        return new AnteprimaDocumento(id, nome, descrizione, tipo, getMimeType(), testo, dimensioneBytes, extra);
    }

    @Override
    public byte[] scarica() {
        return urlDestinazione.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public String getMimeType() {
        return "text/uri-list";
    }
}
