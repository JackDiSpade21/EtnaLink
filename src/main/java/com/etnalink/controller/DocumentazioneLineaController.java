package com.etnalink.controller;

import com.etnalink.documentazione.*;
import com.etnalink.dominio.CatalogoAziendale;
import com.etnalink.dominio.Linea;

/**
 * Controller (GRASP Controller) per:
 * - UC14: Gestione documentazione e mappe di linea (Amministratore)
 * - UC15: Consultazione documentazione di linea (Viaggiatore)
 * Coordina la struttura ad albero Composite (ElementoDocumentazione, CartellaDocumentazione,
 * DocumentoLinea).
 */
public class DocumentazioneLineaController {

    private final CatalogoAziendale catalogo;

    public DocumentazioneLineaController(CatalogoAziendale catalogo) {
        this.catalogo = catalogo;
    }

    public CartellaDocumentazione inizializzaDocumentazioneLinea(Linea linea) {
        if (linea == null) return null;
        return linea.getCartellaRadice();
    }

    // UC14: GESTIONE DOCUMENTAZIONE E MAPPE DI LINEA (AMMINISTRATORE)

    public CartellaDocumentazione creaCartella(String codiceLinea, String idCartellaGenitore,
                                               String nomeCartella, String descrizione) {
        if (nomeCartella == null || nomeCartella.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome della cartella non può essere vuoto.");
        }
        Linea linea = catalogo.trovaLinea(codiceLinea);
        if (linea == null) {
            throw new IllegalArgumentException("Linea non trovata: " + codiceLinea);
        }

        CartellaDocumentazione radice = inizializzaDocumentazioneLinea(linea);
        CartellaDocumentazione genitore;
        if (idCartellaGenitore == null || idCartellaGenitore.trim().isEmpty() || idCartellaGenitore.equals(radice.getId())) {
            genitore = radice;
        } else {
            genitore = radice.trovaCartella(idCartellaGenitore);
        }

        if (genitore == null) {
            throw new IllegalArgumentException("Cartella genitore non trovata: " + idCartellaGenitore);
        }

        String nomePulito = nomeCartella.trim().replaceAll("[^a-zA-Z0-9_\\-\\s]", "_");
        return genitore.creaSubCartella(nomePulito, descrizione);
    }

    public DocumentoLinea caricaDocumento(String codiceLinea, String idCartellaGenitore,
                                          String nomeFile, String descrizione,
                                          TipoDocumentoLinea tipo, byte[] contenuto) {
        if (nomeFile == null || nomeFile.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome del documento non può essere vuoto.");
        }
        if (tipo == null) {
            throw new IllegalArgumentException("Il tipo di documento di linea è obbligatorio.");
        }

        Linea linea = catalogo.trovaLinea(codiceLinea);
        if (linea == null) {
            throw new IllegalArgumentException("Linea non trovata: " + codiceLinea);
        }

        CartellaDocumentazione radice = inizializzaDocumentazioneLinea(linea);
        CartellaDocumentazione genitore;
        if (idCartellaGenitore == null || idCartellaGenitore.trim().isEmpty() || idCartellaGenitore.equals(radice.getId())) {
            genitore = radice;
        } else {
            genitore = radice.trovaCartella(idCartellaGenitore);
        }

        if (genitore == null) {
            throw new IllegalArgumentException("Cartella di destinazione non trovata: " + idCartellaGenitore);
        }

        return genitore.creaDocumento(nomeFile.trim(), descrizione, tipo, contenuto);
    }

    public boolean eliminaElemento(String codiceLinea, String idElemento) {
        Linea linea = catalogo.trovaLinea(codiceLinea);
        if (linea == null) {
            throw new IllegalArgumentException("Linea non trovata: " + codiceLinea);
        }

        CartellaDocumentazione radice = linea.getCartellaRadice();
        ElementoDocumentazione elem = radice.trovaElemento(idElemento);
        if (elem == null) {
            throw new IllegalArgumentException("Elemento della documentazione non trovato: " + idElemento);
        }
        if (elem.getId().equals(radice.getId())) {
            throw new IllegalStateException("Impossibile eliminare la cartella radice della linea.");
        }

        return radice.rimuoviElemento(idElemento);
    }

    // UC15: CONSULTAZIONE DOCUMENTAZIONE DI LINEA (VIAGGIATORE)

    public CartellaDocumentazione getAlberoDocumentazioneLinea(String codiceLinea) {
        Linea linea = catalogo.trovaLinea(codiceLinea);
        if (linea == null) {
            throw new IllegalArgumentException("Linea non trovata: " + codiceLinea);
        }
        return inizializzaDocumentazioneLinea(linea);
    }

    public ElementoDocumentazione trovaElementoById(String idElemento) {
        if (idElemento == null) return null;
        for (Linea l : catalogo.getLinee()) {
            ElementoDocumentazione trovato = l.trovaElementoDocumentazione(idElemento);
            if (trovato != null) {
                return trovato;
            }
        }
        return null;
    }

    public AnteprimaDocumento consultaDocumento(String idElemento) {
        ElementoDocumentazione elem = trovaElementoById(idElemento);
        if (elem == null) {
            throw new IllegalArgumentException("Elemento della documentazione non trovato con ID: " + idElemento);
        }
        return elem.visualizza();
    }

    public DownloadDocumentoResponse scaricaDocumento(String idElemento) {
        ElementoDocumentazione elem = trovaElementoById(idElemento);
        if (elem == null) {
            throw new IllegalArgumentException("Documento non trovato con ID: " + idElemento);
        }
        if (elem.isCartella()) {
            throw new IllegalArgumentException("Impossibile scaricare direttamente una cartella come file singolo.");
        }

        DocumentoLinea doc = (DocumentoLinea) elem;
        byte[] bytes = doc.scarica();
        return new DownloadDocumentoResponse(doc.getNome(), doc.getMimeType(), bytes);
    }

    public static class DownloadDocumentoResponse {
        private final String nomeFile;
        private final String mimeType;
        private final byte[] bytes;

        public DownloadDocumentoResponse(String nomeFile, String mimeType, byte[] bytes) {
            this.nomeFile = nomeFile;
            this.mimeType = mimeType;
            this.bytes = bytes != null ? bytes : new byte[0];
        }

        public String getNomeFile() {
            return nomeFile;
        }

        public String getMimeType() {
            return mimeType;
        }

        public byte[] getBytes() {
            return bytes;
        }
    }
}
