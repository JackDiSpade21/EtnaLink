package com.etnalink.view;

import com.etnalink.documentazione.CartellaDocumentazione;
import com.etnalink.documentazione.ElementoDocumentazione;
import com.etnalink.dominio.*;

import java.util.List;

/**
 * Vista testuale essenziale a riga di comando (CLI) per la presentazione dei dati di EtnaLink.
 */
public class ConsoleView {

    public void mostraMessaggio(String messaggio) {
        System.out.println(messaggio);
    }

    public void mostraErrore(String errore) {
        System.err.println("[ERRORE] " + errore);
    }

    public void stampaLinee(List<Linea> linee) {
        if (linee == null || linee.isEmpty()) {
            mostraMessaggio("Nessuna linea registrata.");
            return;
        }
        for (Linea l : linee) {
            mostraMessaggio("- " + l.getCodice() + " | " + l.getNome()
                    + " [" + l.getTipologia() + ", Stato: " + l.getStato()
                    + ", Tratte: " + l.getTratte().size() + "]");
        }
    }

    public void stampaCorse(List<Corsa> corse) {
        if (corse == null || corse.isEmpty()) {
            mostraMessaggio("Nessuna corsa disponibile.");
            return;
        }
        for (Corsa c : corse) {
            mostraMessaggio("- " + c.getCodice()
                    + " | Linea: " + (c.getLinea() != null ? c.getLinea().getCodice() : "-")
                    + " | Tipo: " + c.getTipologia()
                    + " | Partenza: " + c.getDataOraPartenza()
                    + " | Arrivo: " + c.getDataOraArrivoPrevisto()
                    + " | Stato: " + c.getStato());
        }
    }

    public void stampaAutisti(List<Autista> autisti) {
        if (autisti == null || autisti.isEmpty()) {
            mostraMessaggio("Nessun autista in organico.");
            return;
        }
        for (Autista a : autisti) {
            mostraMessaggio("- " + a.getCodiceFiscale() + " | " + a.getNome() + " " + a.getCognome()
                    + " | Stipendio fisso: " + a.getStipendioFisso() + " EUR"
                    + " | Fasce: " + a.getFasceDisponibilita().size());
        }
    }

    public void stampaRichiesteOnDemand(List<RichiestaOnDemand> richieste) {
        if (richieste == null || richieste.isEmpty()) {
            mostraMessaggio("Nessuna richiesta on-demand presente.");
            return;
        }
        for (RichiestaOnDemand r : richieste) {
            mostraMessaggio("- " + r.getCodice()
                    + " | Linea: " + (r.getLineaRiferimento() != null ? r.getLineaRiferimento().getCodice() : "-")
                    + " | Mezzo: " + r.getTipologiaMezzo()
                    + " | Partecipanti: " + r.getNumeroPartecipanti()
                    + " | Stato: " + r.getStato());
        }
    }

    public void stampaAlberoDocumentazione(CartellaDocumentazione radice) {
        if (radice == null) {
            mostraMessaggio("Nessuna documentazione disponibile.");
            return;
        }
        stampaNodoRicorsivo(radice, 0);
    }

    private void stampaNodoRicorsivo(ElementoDocumentazione elem, int livello) {
        String indent = "  ".repeat(livello);
        String prefisso = elem.isCartella() ? "[DIR] " : "[DOC] ";
        mostraMessaggio(indent + prefisso + elem.getNome() + " (ID: " + elem.getId()
                + ", " + elem.getDimensioneBytes() + " byte)");
        if (elem.isCartella()) {
            for (ElementoDocumentazione figlio : elem.elenca()) {
                stampaNodoRicorsivo(figlio, livello + 1);
            }
        }
    }
}
