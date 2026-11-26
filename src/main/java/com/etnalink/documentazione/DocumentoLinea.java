package com.etnalink.documentazione;

import com.etnalink.generator.ClockProvider;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Superclasse astratta per tutti i documenti informativi di linea (Pattern GoF Composite - Foglia).
 * Fornisce il contratto polimorfico (GRASP Polymorphism) per l'anteprima e il recupero del contenuto.
 */
public abstract class DocumentoLinea implements ElementoDocumentazione {

    protected String id;
    protected String nome;
    protected String descrizione;
    protected String pathRelativo;
    protected LocalDateTime dataCreazione;
    protected long dimensioneBytes;
    protected String codiceLinea;
    protected TipoDocumentoLinea tipo;
    protected byte[] contenuto;

    public DocumentoLinea(String nome, String descrizione, String pathRelativo,
                          byte[] contenuto, String codiceLinea, TipoDocumentoLinea tipo) {
        this.id = UUID.randomUUID().toString();
        this.nome = nome;
        this.descrizione = descrizione != null ? descrizione : "";
        this.pathRelativo = pathRelativo;
        this.contenuto = contenuto != null ? Arrays.copyOf(contenuto, contenuto.length) : new byte[0];
        this.dimensioneBytes = this.contenuto.length;
        this.codiceLinea = codiceLinea;
        this.tipo = tipo;
        this.dataCreazione = ClockProvider.getInstance().now();
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getNome() {
        return nome;
    }

    @Override
    public void setNome(String nome) {
        this.nome = nome;
    }

    @Override
    public String getDescrizione() {
        return descrizione;
    }

    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }

    @Override
    public String getPathRelativo() {
        return pathRelativo;
    }

    @Override
    public void setPathRelativo(String pathRelativo) {
        this.pathRelativo = pathRelativo;
    }

    @Override
    public LocalDateTime getDataCreazione() {
        return dataCreazione;
    }

    @Override
    public long getDimensioneBytes() {
        return dimensioneBytes;
    }

    public void setDimensioneBytes(long dimensioneBytes) {
        this.dimensioneBytes = dimensioneBytes;
    }

    @Override
    public boolean isCartella() {
        return false;
    }

    @Override
    public String getCodiceLinea() {
        return codiceLinea;
    }

    public TipoDocumentoLinea getTipo() {
        return tipo;
    }

    @Override
    public List<ElementoDocumentazione> elenca() {
        return Collections.emptyList();
    }

    @Override
    public AnteprimaDocumento visualizza() {
        return anteprima();
    }

    public abstract AnteprimaDocumento anteprima();

    public byte[] scarica() {
        return Arrays.copyOf(contenuto, contenuto.length);
    }

    public abstract String getMimeType();
}
