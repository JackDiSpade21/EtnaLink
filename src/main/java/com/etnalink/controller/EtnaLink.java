package com.etnalink.controller;

import com.etnalink.dominio.*;
import com.etnalink.generator.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Questo è il controller principale del sistema (Pattern utilizzati: Facade e Singleton).
 * Offre un punto unico di accesso alla logica di business, coordina i controller
 * di caso d'uso dedicati e mantiene il catalogo dei dati in memoria.
 */
public class EtnaLink {

    private static EtnaLink instance;

    private final RegistrazioneController registrazioneController;
    private final AbbonamentoController abbonamentoController;
    private final GestioneCorseController gestioneCorseController;
    private final PrenotazioneController prenotazioneController;
    private final ControlloBordoController controlloBordoController;
    private final GestioneFlottaController gestioneFlottaController;
    private final GestioneReteController gestioneReteController;
    private final ComunicazioniController comunicazioniController;
    private final GestioneAutistiController gestioneAutistiController;
    private final RichiestaOnDemandController richiestaOnDemandController;
    private final DocumentazioneLineaController documentazioneLineaController;

    private final List<Utente> utenti = new ArrayList<>();
    private final List<Linea> linee = new ArrayList<>();
    private final List<PoliticaAbbonamento> politicheAbbonamento = new ArrayList<>();
    private final List<Autobus> flottaAutobus = new ArrayList<>();
    private final List<Autista> autisti = new ArrayList<>();
    private final List<Corsa> corse = new ArrayList<>();
    private final List<Abbonamento> abbonamenti = new ArrayList<>();
    private final List<Prenotazione> prenotazioni = new ArrayList<>();
    private final List<RichiestaOnDemand> richiesteOnDemand = new ArrayList<>();

    private Utente currentUser;

    private EtnaLink() {
        this.registrazioneController = new RegistrazioneController(this);
        this.abbonamentoController = new AbbonamentoController(this);
        this.gestioneCorseController = new GestioneCorseController(this);
        this.prenotazioneController = new PrenotazioneController(this);
        this.controlloBordoController = new ControlloBordoController(this);
        this.gestioneFlottaController = new GestioneFlottaController(this);
        this.gestioneReteController = new GestioneReteController(this);
        this.comunicazioniController = new ComunicazioniController(this);
        this.gestioneAutistiController = new GestioneAutistiController(this);
        this.richiestaOnDemandController = new RichiestaOnDemandController(this);
        this.documentazioneLineaController = new DocumentazioneLineaController(this);
    }

    public static synchronized EtnaLink getInstance() {
        if (instance == null) {
            instance = new EtnaLink();
        }
        return instance;
    }

    public static synchronized void resetInstance() {
        instance = null;
        CodiceAbbonamentoGenerator.getInstance().reset();
        CodiceCorsaGenerator.getInstance().reset();
        CodicePrenotazioneGenerator.getInstance().reset();
        CodiceLineaGenerator.getInstance().reset();
        CodicePoliticaGenerator.getInstance().reset();
        CodiceVoucherGenerator.getInstance().reset();
        CodiceRichiestaOnDemandGenerator.getInstance().reset();
        ClockProvider.getInstance().reset();
    }

    /**
     * Inizializza i dati di base del catalogo: linee, tratte, fattori territoriali,
     * autobus, autisti con fasce di disponibilità, formule di abbonamento e un amministratore.
     */
    public void inizializzaDatiDiBase() {
        utenti.clear();
        linee.clear();
        politicheAbbonamento.clear();
        flottaAutobus.clear();
        autisti.clear();
        corse.clear();
        abbonamenti.clear();
        prenotazioni.clear();
        richiesteOnDemand.clear();

        // Amministratore e Ispettore di sistema predefiniti
        Amministratore admin = new Amministratore("Mario", "Rossi", "admin@etnalink.it", "Admin2026!", "RSSMRA80A01C351X");
        Ispettore ispettore = new Ispettore("Luigi", "Neri", "ispettore@etnalink.it", "Isp2026!", "NRELGU78B10C351W", "ISP-01");
        utenti.add(admin);
        utenti.add(ispettore);

        // Linea Extraurbana L1 (Catania - Nicolosi - Rifugio Sapienza)
        Linea l1 = new Linea("LIN-01", "Catania - Etna Sud", "EXTRAURBANA", "ATTIVA");
        Tratta t1 = new Tratta("Catania", "Nicolosi", 18.0, 0.15);
        t1.aggiungiFattoreTerritoriale(new FattoreTerritoriale("AREA_URBANA_DENSA", 0.10));

        Tratta t2 = new Tratta("Nicolosi", "Rifugio Sapienza", 19.5, 0.18);
        t2.aggiungiFattoreTerritoriale(new FattoreTerritoriale("DISLIVELLO_MONTANO_ETNA", 0.25));

        Tratta t12 = new Tratta("Catania", "Rifugio Sapienza", 37.5, 0.16);
        t12.aggiungiFattoreTerritoriale(new FattoreTerritoriale("DISLIVELLO_MONTANO_ETNA", 0.25));

        l1.aggiungiTratta(t1);
        l1.aggiungiTratta(t2);
        l1.aggiungiTratta(t12);
        linee.add(l1);

        // Linea Urbana L2 (Catania Centro - Acicastello)
        Linea l2 = new Linea("LIN-02", "Catania - Riviera dei Ciclopi", "URBANA", "ATTIVA");
        Tratta tu1 = new Tratta("Catania Centro", "Acicastello", 9.0, 0.14);
        l2.aggiungiTratta(tu1);
        linee.add(l2);

        // Linea in bozza L3
        Linea l3 = new Linea("LIN-03", "Circumetnea Rapida", "EXTRAURBANA", "BOZZA");
        linee.add(l3);

        // Flotta Autobus
        Autobus b1 = new Autobus("AA123BB", "STANDARD", 4);
        b1.aggiungiPosto(new Posto(1, "SEMPLICE", "FINESTRINO"));
        b1.aggiungiPosto(new Posto(2, "SEMPLICE", "STANDARD"));
        b1.aggiungiPosto(new Posto(3, "SEMPLICE", "USCITA"));
        b1.aggiungiPosto(new Posto(4, "SEMPLICE", "STANDARD"));
        flottaAutobus.add(b1);

        Autobus b2 = new Autobus("VIP999ZZ", "VIP", 3);
        b2.aggiungiPosto(new Posto(1, "PREMIUM", "FINESTRINO"));
        b2.aggiungiPosto(new Posto(2, "PREMIUM", "TAVOLINO"));
        b2.aggiungiPosto(new Posto(3, "SEMPLICE", "STANDARD"));
        flottaAutobus.add(b2);

        // Autisti con turni (copertura per 30 giorni a partire da today())
        Autista aut1 = new Autista("Giuseppe", "Verdi", "VRDGPP75C12C351Y", 1850.0);
        Autista aut2 = new Autista("Carmelo", "Bianchi", "BNCCRM82D15C351Z", 1750.0);
        LocalDate today = ClockProvider.getInstance().today();
        for (int i = 0; i <= 30; i++) {
            aut1.aggiungiFasciaDisponibilita(new FasciaDisponibilita(today.plusDays(i), LocalTime.of(6, 0), LocalTime.of(14, 0), "TURNO_ORDINARIO"));
            aut2.aggiungiFasciaDisponibilita(new FasciaDisponibilita(today.plusDays(i), LocalTime.of(14, 0), LocalTime.of(22, 0), "TURNO_ORDINARIO"));
        }
        autisti.add(aut1);
        autisti.add(aut2);

        // Politiche Abbonamento
        PoliticaAbbonamento polMese = new PoliticaAbbonamento("POL-MENS-L1", "LIN-01", "MENSILE", 65.0, true, 4, 0);
        PoliticaAbbonamento polSett = new PoliticaAbbonamento("POL-SETT-L1", "LIN-01", "SETTIMANALE", 22.0, false, 2, 0);
        PoliticaAbbonamento polUrbana = new PoliticaAbbonamento("POL-MENS-URB", "LIN-02", "MENSILE", 35.0, false, 0, 60);
        politicheAbbonamento.add(polMese);
        politicheAbbonamento.add(polSett);
        politicheAbbonamento.add(polUrbana);
    }

    public Utente effettuaLogin(String email, String password) {
        if (email == null || password == null) return null;
        for (Utente u : utenti) {
            if (u.getEmail().equalsIgnoreCase(email.trim()) && u.getPassword().equals(password)) {
                this.currentUser = u;
                return u;
            }
        }
        return null;
    }

    public Utente getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(Utente currentUser) {
        this.currentUser = currentUser;
    }

    public boolean esisteCodiceFiscale(String codiceFiscale) {
        if (codiceFiscale == null) return false;
        return utenti.stream().anyMatch(u -> u.getCodiceFiscale().equalsIgnoreCase(codiceFiscale.trim()));
    }

    public boolean esisteEmail(String email) {
        if (email == null) return false;
        return utenti.stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(email.trim()));
    }

    public void addViaggiatore(Viaggiatore v) {
        if (v != null && !utenti.contains(v)) {
            utenti.add(v);
        }
    }

    public Viaggiatore trovaViaggiatore(String email) {
        if (email == null) return null;
        return utenti.stream()
                .filter(u -> u instanceof Viaggiatore && u.getEmail().equalsIgnoreCase(email.trim()))
                .map(u -> (Viaggiatore) u)
                .findFirst()
                .orElse(null);
    }

    public List<Viaggiatore> getViaggiatori() {
        List<Viaggiatore> res = new ArrayList<>();
        for (Utente u : utenti) {
            if (u instanceof Viaggiatore) {
                res.add((Viaggiatore) u);
            }
        }
        return res;
    }

    public List<PoliticaAbbonamento> getPoliticheAbbonamento() {
        return politicheAbbonamento;
    }

    public PoliticaAbbonamento trovaPoliticaAbbonamento(String codice) {
        if (codice == null) return null;
        return politicheAbbonamento.stream()
                .filter(p -> p.getCodice().equalsIgnoreCase(codice.trim()))
                .findFirst()
                .orElse(null);
    }

    public List<Linea> getLinee() {
        return linee;
    }

    public Linea trovaLinea(String codice) {
        if (codice == null) return null;
        return linee.stream()
                .filter(l -> l.getCodice().equalsIgnoreCase(codice.trim()))
                .findFirst()
                .orElse(null);
    }

    public List<Autobus> getAutobus() {
        return flottaAutobus;
    }

    public Autobus trovaAutobus(String targa) {
        if (targa == null) return null;
        return flottaAutobus.stream()
                .filter(a -> a.getTarga().equalsIgnoreCase(targa.trim()))
                .findFirst()
                .orElse(null);
    }

    public List<Autista> getAutisti() {
        return autisti;
    }

    public Autista trovaAutista(String codiceFiscale) {
        if (codiceFiscale == null) return null;
        return autisti.stream()
                .filter(a -> a.getCodiceFiscale().equalsIgnoreCase(codiceFiscale.trim()))
                .findFirst()
                .orElse(null);
    }

    public void addAutista(Autista a) {
        if (a != null && !autisti.contains(a)) {
            autisti.add(a);
        }
    }

    public boolean rimuoviAutista(Autista a) {
        return autisti.remove(a);
    }

    public List<Corsa> getCorse() {
        return corse;
    }

    public void addCorsa(Corsa c) {
        if (c != null && !corse.contains(c)) {
            corse.add(c);
        }
    }

    public Corsa trovaCorsa(String codiceCorsa) {
        if (codiceCorsa == null) return null;
        return corse.stream()
                .filter(c -> c.getCodice().equalsIgnoreCase(codiceCorsa.trim()))
                .findFirst()
                .orElse(null);
    }

    public List<Abbonamento> getAbbonamenti() {
        return abbonamenti;
    }

    public void addAbbonamento(Abbonamento a) {
        if (a != null && !abbonamenti.contains(a)) {
            abbonamenti.add(a);
        }
    }

    public Abbonamento trovaAbbonamento(String codiceAbbonamento) {
        if (codiceAbbonamento == null) return null;
        return abbonamenti.stream()
                .filter(a -> a.getCodice().equalsIgnoreCase(codiceAbbonamento.trim()))
                .findFirst()
                .orElse(null);
    }

    public List<Prenotazione> getPrenotazioni() {
        return prenotazioni;
    }

    public void addPrenotazione(Prenotazione p) {
        if (p != null && !prenotazioni.contains(p)) {
            prenotazioni.add(p);
        }
    }

    public List<RichiestaOnDemand> getRichiesteOnDemand() {
        return richiesteOnDemand;
    }

    public void addRichiestaOnDemand(RichiestaOnDemand r) {
        if (r != null && !richiesteOnDemand.contains(r)) {
            richiesteOnDemand.add(r);
        }
    }

    public RichiestaOnDemand trovaRichiestaOnDemand(String codice) {
        if (codice == null) return null;
        return richiesteOnDemand.stream()
                .filter(r -> r.getCodice().equalsIgnoreCase(codice.trim()))
                .findFirst()
                .orElse(null);
    }

    public RegistrazioneController getRegistrazioneController() {
        return registrazioneController;
    }

    public AbbonamentoController getAbbonamentoController() {
        return abbonamentoController;
    }

    public GestioneCorseController getGestioneCorseController() {
        return gestioneCorseController;
    }

    public PrenotazioneController getPrenotazioneController() {
        return prenotazioneController;
    }

    public ControlloBordoController getControlloBordoController() {
        return controlloBordoController;
    }

    public GestioneFlottaController getGestioneFlottaController() {
        return gestioneFlottaController;
    }

    public GestioneReteController getGestioneReteController() {
        return gestioneReteController;
    }

    public ComunicazioniController getComunicazioniController() {
        return comunicazioniController;
    }

    public GestioneAutistiController getGestioneAutistiController() {
        return gestioneAutistiController;
    }

    public RichiestaOnDemandController getRichiestaOnDemandController() {
        return richiestaOnDemandController;
    }

    public DocumentazioneLineaController getDocumentazioneLineaController() {
        return documentazioneLineaController;
    }

    public void addAutobus(Autobus a) {
        if (a != null && !flottaAutobus.contains(a)) {
            flottaAutobus.add(a);
        }
    }

    public boolean rimuoviAutobus(Autobus a) {
        return flottaAutobus.remove(a);
    }

    public void addLinea(Linea l) {
        if (l != null && !linee.contains(l)) {
            linee.add(l);
        }
    }

    public void addPoliticaAbbonamento(PoliticaAbbonamento p) {
        if (p != null && !politicheAbbonamento.contains(p)) {
            politicheAbbonamento.add(p);
        }
    }

    public boolean rimuoviPoliticaAbbonamento(PoliticaAbbonamento p) {
        return politicheAbbonamento.remove(p);
    }
}
