package com.etnalink.documentazione;

import com.etnalink.documentazione.repository.IDocumentazioneLineaRepository;
import com.etnalink.generator.ClockProvider;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Composite (GoF Structural Pattern) & Creator (GRASP):
 * Rappresenta una cartella capace di contenere ricorsivamente altri ElementoDocumentazione
 * (sottocartelle o istanze di DocumentoLinea).
 */
public class CartellaDocumentazione implements ElementoDocumentazione {

    private final String id;
    private String nome;
    private String descrizione;
    private String pathRelativo;
    private final LocalDateTime dataCreazione;
    private final String codiceLinea;
    private final List<ElementoDocumentazione> elementi = new ArrayList<>();

    public CartellaDocumentazione(String nome, String descrizione, String pathRelativo, String codiceLinea) {
        this(UUID.randomUUID().toString(), nome, descrizione, pathRelativo, codiceLinea);
    }

    public CartellaDocumentazione(String id, String nome, String descrizione, String pathRelativo, String codiceLinea) {
        this.id = id != null ? id : UUID.randomUUID().toString();
        this.nome = nome;
        this.descrizione = descrizione != null ? descrizione : "";
        this.pathRelativo = pathRelativo != null ? pathRelativo : "";
        this.codiceLinea = codiceLinea;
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
    public boolean isCartella() {
        return true;
    }

    @Override
    public String getCodiceLinea() {
        return codiceLinea;
    }

    @Override
    public List<ElementoDocumentazione> elenca() {
        return Collections.unmodifiableList(elementi);
    }

    @Override
    public long getDimensioneBytes() {
        long totale = 0;
        for (ElementoDocumentazione e : elementi) {
            totale += e.getDimensioneBytes();
        }
        return totale;
    }

    public void aggiungiElemento(ElementoDocumentazione elemento) {
        if (elemento != null && !elementi.contains(elemento)) {
            elementi.add(elemento);
        }
    }

    public boolean rimuoviElemento(String idElemento) {
        if (idElemento == null) return false;
        Iterator<ElementoDocumentazione> it = elementi.iterator();
        while (it.hasNext()) {
            ElementoDocumentazione e = it.next();
            if (e.getId().equals(idElemento)) {
                it.remove();
                return true;
            }
        }
        for (ElementoDocumentazione e : elementi) {
            if (e instanceof CartellaDocumentazione) {
                if (((CartellaDocumentazione) e).rimuoviElemento(idElemento)) {
                    return true;
                }
            }
        }
        return false;
    }

    public ElementoDocumentazione trovaElemento(String idElemento) {
        if (idElemento == null) return null;
        if (this.id.equals(idElemento)) return this;
        for (ElementoDocumentazione e : elementi) {
            if (e.getId().equals(idElemento)) {
                return e;
            }
            if (e instanceof CartellaDocumentazione) {
                ElementoDocumentazione trovato = ((CartellaDocumentazione) e).trovaElemento(idElemento);
                if (trovato != null) return trovato;
            }
        }
        return null;
    }

    public CartellaDocumentazione trovaCartella(String idCartella) {
        ElementoDocumentazione elem = trovaElemento(idCartella);
        if (elem instanceof CartellaDocumentazione) {
            return (CartellaDocumentazione) elem;
        }
        return null;
    }

    /**
     * Creator Pattern (GRASP): crea e aggiunge una sottocartella figlia.
     */
    public CartellaDocumentazione creaSubCartella(String nomeCartella, String descrizione) {
        String subPath = (pathRelativo == null || pathRelativo.isEmpty())
                ? nomeCartella
                : pathRelativo + "/" + nomeCartella;
        CartellaDocumentazione sub = new CartellaDocumentazione(nomeCartella, descrizione, subPath, this.codiceLinea);
        this.aggiungiElemento(sub);
        return sub;
    }

    /**
     * Creator Pattern (GRASP): istanzia polimorficamente la sottoclasse di DocumentoLinea appropriata
     * e la registra tra i figli della cartella.
     */
    public DocumentoLinea creaDocumento(String nomeFile, String descrizione, TipoDocumentoLinea tipo,
                                        byte[] contenuto, IDocumentazioneLineaRepository repo) {
        String subPath = (pathRelativo == null || pathRelativo.isEmpty())
                ? nomeFile
                : pathRelativo + "/" + nomeFile;
        long dimensione = contenuto != null ? contenuto.length : 0;

        DocumentoLinea doc;
        switch (tipo) {
            case TABELLA_ORARI_PDF:
                doc = new TabellaOrariPdf(nomeFile, descrizione, subPath, dimensione, this.codiceLinea, repo, 2, "ANNUALE");
                break;
            case MAPPA_PERCORSO:
                doc = new MappaPercorso(nomeFile, descrizione, subPath, dimensione, this.codiceLinea, repo, "1920x1080", "1:25000");
                break;
            case REGOLAMENTO_BORDO:
                doc = new RegolamentoBordo(nomeFile, descrizione, subPath, dimensione, this.codiceLinea, repo, "v2.0");
                break;
            case LINK_INFORMATIVO:
                String url = (contenuto != null && contenuto.length > 0)
                        ? new String(contenuto, StandardCharsets.UTF_8)
                        : subPath;
                doc = new LinkInformativo(nomeFile, descrizione, url, this.codiceLinea, repo);
                break;
            case AVVISO_TESTUALE:
            default:
                doc = new AvvisoTestuale(nomeFile, descrizione, subPath, dimensione, this.codiceLinea, repo);
                break;
        }
        this.aggiungiElemento(doc);
        return doc;
    }

    @Override
    public AnteprimaDocumento visualizza() {
        int numCartelle = 0;
        int numDocumenti = 0;
        for (ElementoDocumentazione e : elementi) {
            if (e.isCartella()) numCartelle++;
            else numDocumenti++;
        }
        Map<String, Object> extra = new HashMap<>();
        extra.put("totaleElementi", elementi.size());
        extra.put("numeroCartelle", numCartelle);
        extra.put("numeroDocumenti", numDocumenti);
        extra.put("dimensioneTotaleBytes", getDimensioneBytes());

        String sintesi = "Cartella '" + nome + "' contenente " + numCartelle + " sottocartelle e "
                + numDocumenti + " documenti (" + getDimensioneBytes() + " byte).";
        return new AnteprimaDocumento(id, nome, descrizione, null, "application/x-directory", sintesi, getDimensioneBytes(), extra);
    }
}
