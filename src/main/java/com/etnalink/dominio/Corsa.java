package com.etnalink.dominio;

import com.etnalink.generator.ClockProvider;
import com.etnalink.observer.SoggettoNotifiche;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Viaggio programmato su una linea, con uno specifico autobus e autista assegnati.
 * Specializza SoggettoNotifiche (GoF Observer con modello Push) e agisce da Creator delle Notifiche.
 */
public class Corsa extends SoggettoNotifiche {

    private String codice;
    private String tipologia; // DI_LINEA, ON_DEMAND
    private String cadenza; // GIORNALIERA, SETTIMANALE, MENSILE, UNICA
    private LocalDateTime dataOraPartenza;
    private LocalDateTime dataOraArrivoPrevisto;
    private LocalDateTime dataOraArrivoEffettivo;
    private int minutiRitardo;
    private LocalDateTime terminePrenotazione;
    private String stato; // PROGRAMMATA, MODIFICATA, ANNULLATA, COMPLETATA
    private Linea linea;
    private Autobus autobus;
    private Autista autista;

    private List<Posto> postiDisponibili = new ArrayList<>();
    private List<Prenotazione> prenotazioni = new ArrayList<>();
    private List<Notifica> notificheGenerate = new ArrayList<>();

    public Corsa(String codice, String tipologia, String cadenza,
                 LocalDateTime dataOraPartenza, LocalDateTime dataOraArrivoPrevisto,
                 LocalDateTime terminePrenotazione, String stato,
                 Linea linea, Autobus autobus, Autista autista) {
        this.codice = codice;
        this.tipologia = tipologia;
        this.cadenza = cadenza;
        this.dataOraPartenza = dataOraPartenza;
        this.dataOraArrivoPrevisto = dataOraArrivoPrevisto;
        this.terminePrenotazione = terminePrenotazione;
        this.stato = stato;
        this.linea = linea;
        this.autobus = autobus;
        this.autista = autista;
    }

    /**
     * Clona la configurazione fisica dei posti dell'autobus assegnato,
     * popolando i posti disponibili per la corsa (RD2).
     */
    public void clonaMappaPosti(Autobus autobus) {
        this.postiDisponibili.clear();
        if (autobus != null && autobus.getMappaPosti() != null) {
            for (Posto p : autobus.getMappaPosti()) {
                this.postiDisponibili.add(new Posto(p));
            }
        }
    }

    /**
     * Verifica se uno specifico numero di posto risulta libero e prenotabile sulla corsa.
     */
    public boolean isPostoLibero(int numeroPosto) {
        boolean presenteNeiDisponibili = postiDisponibili.stream()
                .anyMatch(p -> p.getNumero() == numeroPosto);
        if (!presenteNeiDisponibili) {
            return false;
        }

        boolean giaPrenotato = prenotazioni.stream()
                .anyMatch(pr -> !"ANNULLATA".equalsIgnoreCase(pr.getStato()) &&
                                pr.haPosto(numeroPosto));
        return !giaPrenotato;
    }

    // Verifica se la corsa è attualmente attiva (PROGRAMMATA o MODIFICATA).
    public boolean isAttiva() {
        return "PROGRAMMATA".equalsIgnoreCase(stato) || "MODIFICATA".equalsIgnoreCase(stato);
    }


    // Verifica se la corsa impiega l'autobus specificato.
    public boolean impiegaAutobus(Autobus target) {
        return autobus != null && autobus.equals(target);
    }

    // Ricerca una tratta sulla linea associata alla corsa.
    public Tratta trovaTratta(String partenza, String destinazione) {
        return linea != null ? linea.trovaTratta(partenza, destinazione) : null;
    }

    /**
     * Registra l'orario di arrivo effettivo a fine corsa, commuta lo stato in COMPLETATA
     * e restituisce i minuti di ritardo rispetto all'orario di arrivo previsto (UC5, RD5).
     */
    public int registraArrivoEffettivo(LocalDateTime orarioArrivoEffettivo) {
        if (orarioArrivoEffettivo == null || (dataOraPartenza != null && !orarioArrivoEffettivo.isAfter(dataOraPartenza))) {
            throw new IllegalArgumentException("Orario di arrivo effettivo non valido: deve essere successivo alla partenza.");
        }
        this.dataOraArrivoEffettivo = orarioArrivoEffettivo;
        if (dataOraArrivoPrevisto != null && orarioArrivoEffettivo.isAfter(dataOraArrivoPrevisto)) {
            this.minutiRitardo = (int) Duration.between(dataOraArrivoPrevisto, orarioArrivoEffettivo).toMinutes();
        } else {
            this.minutiRitardo = 0;
        }
        this.stato = "COMPLETATA";
        return this.minutiRitardo;
    }

    public LocalDateTime getDataOraArrivoEffettivo() {
        return dataOraArrivoEffettivo;
    }

    public void setDataOraArrivoEffettivo(LocalDateTime dataOraArrivoEffettivo) {
        this.dataOraArrivoEffettivo = dataOraArrivoEffettivo;
    }

    public int getMinutiRitardo() {
        return minutiRitardo;
    }

    public void setMinutiRitardo(int minutiRitardo) {
        this.minutiRitardo = minutiRitardo;
    }

    /**
     * Restituisce il posto disponibile corrispondente al numero specificato,
     * oppure null se il posto non risulta tra quelli attualmente disponibili.
     */
    public Posto getPosto(int numeroPosto) {
        return postiDisponibili.stream()
                .filter(p -> p.getNumero() == numeroPosto)
                .findFirst()
                .orElse(null);
    }

    /**
     * Riserva il posto rimuovendolo dalla collezione dei posti disponibili.
     */
    public Posto occupaPosto(int numeroPosto) {
        for (int i = 0; i < postiDisponibili.size(); i++) {
            Posto p = postiDisponibili.get(i);
            if (p.getNumero() == numeroPosto) {
                return postiDisponibili.remove(i);
            }
        }
        throw new IllegalStateException("Posto " + numeroPosto + " non disponibile.");
    }

    /**
     * Libera il posto reinserendolo nella collezione dei posti disponibili.
     */
    public void liberaPosto(int numeroPosto) {
        boolean giaPresente = postiDisponibili.stream().anyMatch(p -> p.getNumero() == numeroPosto);
        if (!giaPresente && autobus != null) {
            autobus.getMappaPosti().stream()
                    .filter(p -> p.getNumero() == numeroPosto)
                    .findFirst()
                    .ifPresent(p -> postiDisponibili.add(new Posto(p)));
        }
    }

    /**
     * Crea l'istanza di Notifica, la memorizza nello storico delle notifiche generate
     * e la recapita a ciascun osservatore registrato (GoF Observer Push).
     */
    public void notificaOsservatori(String oggetto, String messaggio) {
        Notifica notifica = new Notifica(oggetto, messaggio, ClockProvider.getInstance().now());
        notificheGenerate.add(notifica);
        super.notificaOsservatori(notifica);
    }

    public boolean isCondottaDa(String cfAutista) {
        return autista != null && cfAutista != null
                && autista.getCodiceFiscale() != null
                && autista.getCodiceFiscale().equalsIgnoreCase(cfAutista.trim());
    }

    public boolean haCodiceLinea(String codiceLinea) {
        return linea != null && codiceLinea != null
                && linea.getCodice() != null
                && linea.getCodice().equalsIgnoreCase(codiceLinea.trim());
    }

    public String getCodiceLinea() {
        return linea != null ? linea.getCodice() : null;
    }

    public boolean isAutobusVip() {
        return autobus != null && "VIP".equalsIgnoreCase(autobus.getTipologia());
    }

    public boolean appartieneAMeseAnno(int mese, int anno) {
        return dataOraPartenza != null
                && dataOraPartenza.getMonthValue() == mese
                && dataOraPartenza.getYear() == anno;
    }

    public List<Tratta> getTratteLinea() {
        return linea != null ? linea.getTratte() : new ArrayList<>();
    }

    public String getCodice() {
        return codice;
    }

    public void setCodice(String codice) {
        this.codice = codice;
    }

    public String getTipologia() {
        return tipologia;
    }

    public void setTipologia(String tipologia) {
        this.tipologia = tipologia;
    }

    public String getCadenza() {
        return cadenza;
    }

    public void setCadenza(String cadenza) {
        this.cadenza = cadenza;
    }

    public LocalDateTime getDataOraPartenza() {
        return dataOraPartenza;
    }

    public void setDataOraPartenza(LocalDateTime dataOraPartenza) {
        this.dataOraPartenza = dataOraPartenza;
    }

    public LocalDateTime getDataOraArrivoPrevisto() {
        return dataOraArrivoPrevisto;
    }

    public void setDataOraArrivoPrevisto(LocalDateTime dataOraArrivoPrevisto) {
        this.dataOraArrivoPrevisto = dataOraArrivoPrevisto;
    }

    public LocalDateTime getTerminePrenotazione() {
        return terminePrenotazione;
    }

    public void setTerminePrenotazione(LocalDateTime terminePrenotazione) {
        this.terminePrenotazione = terminePrenotazione;
    }

    public String getStato() {
        return stato;
    }

    public void setStato(String stato) {
        this.stato = stato;
    }

    public Linea getLinea() {
        return linea;
    }

    public void setLinea(Linea linea) {
        this.linea = linea;
    }

    public Autobus getAutobus() {
        return autobus;
    }

    public void setAutobus(Autobus autobus) {
        this.autobus = autobus;
    }

    public Autista getAutista() {
        return autista;
    }

    public void setAutista(Autista autista) {
        this.autista = autista;
    }

    public List<Posto> getPostiDisponibili() {
        return postiDisponibili;
    }

    public void setPostiDisponibili(List<Posto> postiDisponibili) {
        this.postiDisponibili = postiDisponibili;
    }

    public List<Prenotazione> getPrenotazioni() {
        return prenotazioni;
    }

    public void setPrenotazioni(List<Prenotazione> prenotazioni) {
        this.prenotazioni = prenotazioni;
    }

    public void aggiungiPrenotazione(Prenotazione prenotazione) {
        if (prenotazione != null && !prenotazioni.contains(prenotazione)) {
            prenotazioni.add(prenotazione);
        }
    }

    public Prenotazione getPrenotazioneByCodice(String codicePrenotazione) {
        if (codicePrenotazione == null) return null;
        return prenotazioni.stream()
                .filter(p -> p.getCodice().equalsIgnoreCase(codicePrenotazione.trim()))
                .findFirst()
                .orElse(null);
    }

    public Prenotazione trovaPrenotazione(String codicePrenotazione) {
        return getPrenotazioneByCodice(codicePrenotazione);
    }

    public List<Notifica> getNotificheGenerate() {
        return notificheGenerate;
    }

    public void setNotificheGenerate(List<Notifica> notificheGenerate) {
        this.notificheGenerate = notificheGenerate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Corsa)) return false;
        Corsa corsa = (Corsa) o;
        return Objects.equals(codice, corsa.codice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codice);
    }
}
