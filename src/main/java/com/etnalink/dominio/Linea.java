package com.etnalink.dominio;

import com.etnalink.documentazione.CartellaDocumentazione;
import com.etnalink.documentazione.ElementoDocumentazione;
import com.etnalink.generator.ClockProvider;
import com.etnalink.observer.SoggettoNotifiche;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Rappresenta un itinerario di trasporto aziendale composto da una sequenza di tratte.
 * Specializza SoggettoNotifiche (GoF Observer con modello Push) per gli avvisi amministrativi (UC10),
 * verifica la copertura delle tratte per le richieste on-demand (UC13, RD7) e mantiene
 * in memoria la radice dell'albero Composite della documentazione di linea (UC14, UC15).
 */
public class Linea extends SoggettoNotifiche {

    private String codice;
    private String nome;
    private String tipologia; // URBANA, EXTRAURBANA
    private String stato; // ATTIVA, BOZZA
    private List<Tratta> tratte = new ArrayList<>();
    private List<Corsa> corse = new ArrayList<>();
    private List<Notifica> avvisiAmministrativi = new ArrayList<>();
    private CartellaDocumentazione cartellaRadice;

    public Linea(String codice, String nome, String tipologia, String stato) {
        this.codice = codice;
        this.nome = nome;
        this.tipologia = tipologia;
        this.stato = stato;
    }

    public void aggiungiTratta(Tratta t) {
        if (t != null && !tratte.contains(t)) {
            tratte.add(t);
        }
    }

    public void aggiungiCorsa(Corsa c) {
        if (c != null && !corse.contains(c)) {
            corse.add(c);
        }
    }

    public Tratta trovaTratta(String partenza, String destinazione) {
        if (partenza == null || destinazione == null) return null;
        for (Tratta t : tratte) {
            if (t.getPartenza().equalsIgnoreCase(partenza.trim()) &&
                t.getDestinazione().equalsIgnoreCase(destinazione.trim())) {
                return t;
            }
        }
        return null;
    }

    /**
     * Verifica se tutte le tratte richieste appartengono al tracciato ordinario della linea (RD7).
     */
    public boolean comprendeTutteLeTratte(List<Tratta> tratteRichieste) {
        if (tratteRichieste == null || tratteRichieste.isEmpty()) {
            return false;
        }
        for (Tratta tr : tratteRichieste) {
            if (tr == null || trovaTratta(tr.getPartenza(), tr.getDestinazione()) == null) {
                return false;
            }
        }
        return true;
    }

    /**
     * Crea un avviso amministrativo di linea, lo memorizza nella bacheca della linea
     * e lo recapita a tutti i viaggiatori iscritti come osservatori (UC10).
     */
    public Notifica pubblicaAvviso(String oggetto, String messaggio) {
        Notifica notifica = new Notifica(oggetto, messaggio, ClockProvider.getInstance().now());
        avvisiAmministrativi.add(notifica);
        super.notificaOsservatori(notifica);
        return notifica;
    }

    public boolean isAttiva() {
        return "ATTIVA".equalsIgnoreCase(stato);
    }

    public boolean isInBozza() {
        return "BOZZA".equalsIgnoreCase(stato);
    }

    public ElementoDocumentazione trovaElementoDocumentazione(String idElemento) {
        return getCartellaRadice().trovaElemento(idElemento);
    }

    public boolean hasTratte() {
        return !tratte.isEmpty();
    }

    public int getNumeroTratte() {
        return tratte.size();
    }

    public List<Notifica> getAvvisiAmministrativi() {
        return avvisiAmministrativi;
    }

    public CartellaDocumentazione getCartellaRadice() {
        if (cartellaRadice == null) {
            cartellaRadice = new CartellaDocumentazione("ROOT_" + codice, codice,
                    "Documentazione ufficiale della linea " + nome, codice, codice);
        }
        return cartellaRadice;
    }

    public void setCartellaRadice(CartellaDocumentazione cartellaRadice) {
        this.cartellaRadice = cartellaRadice;
    }

    public String getCodice() {
        return codice;
    }

    public void setCodice(String codice) {
        this.codice = codice;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getTipologia() {
        return tipologia;
    }

    public void setTipologia(String tipologia) {
        this.tipologia = tipologia;
    }

    public String getStato() {
        return stato;
    }

    public void setStato(String stato) {
        this.stato = stato;
    }

    public List<Tratta> getTratte() {
        return tratte;
    }

    public void setTratte(List<Tratta> tratte) {
        this.tratte = tratte;
    }

    public List<Corsa> getCorse() {
        return corse;
    }

    public void setCorse(List<Corsa> corse) {
        this.corse = corse;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Linea)) return false;
        Linea linea = (Linea) o;
        return Objects.equals(codice, linea.codice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codice);
    }
}
