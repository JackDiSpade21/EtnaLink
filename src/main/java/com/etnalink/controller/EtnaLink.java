package com.etnalink.controller;

import com.etnalink.dominio.*;
import com.etnalink.generator.*;

import java.util.List;

/**
 * Facade principale del sistema (GoF Facade + Singleton).
 * Offre un punto unico di accesso per i client (CLI / Web)
 * e coordina i controller di caso d'uso dedicati con comunicazione
 * unidirezionale: nessuno dei controller conosce EtnaLink,
 * poiché condividono esclusivamente CatalogoAziendale.
 */
public class EtnaLink {

    private static EtnaLink instance;

    private final CatalogoAziendale catalogo;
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

    private Utente currentUser;

    private EtnaLink() {
        this.catalogo = new CatalogoAziendale();
        this.registrazioneController = new RegistrazioneController(catalogo);
        this.abbonamentoController = new AbbonamentoController(catalogo);
        this.gestioneCorseController = new GestioneCorseController(catalogo);
        this.prenotazioneController = new PrenotazioneController(catalogo);
        this.controlloBordoController = new ControlloBordoController(catalogo);
        this.gestioneFlottaController = new GestioneFlottaController(catalogo);
        this.gestioneReteController = new GestioneReteController(catalogo);
        this.comunicazioniController = new ComunicazioniController(catalogo);
        this.gestioneAutistiController = new GestioneAutistiController(catalogo);
        this.richiestaOnDemandController = new RichiestaOnDemandController(catalogo);
        this.documentazioneLineaController = new DocumentazioneLineaController(catalogo);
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

    public void inizializzaDatiDiBase() {
        catalogo.inizializzaDatiDiBase();
        this.currentUser = null;
    }

    public Utente effettuaLogin(String email, String password) {
        Utente u = catalogo.autenticaUtente(email, password);
        if (u != null) {
            this.currentUser = u;
        }
        return u;
    }

    public Utente getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(Utente currentUser) {
        this.currentUser = currentUser;
    }

    public CatalogoAziendale getCatalogo() {
        return catalogo;
    }

    // Metodi Facade di consultazione/accesso al catalogo per i client

    public boolean esisteCodiceFiscale(String codiceFiscale) {
        return catalogo.esisteCodiceFiscale(codiceFiscale);
    }

    public boolean esisteEmail(String email) {
        return catalogo.esisteEmail(email);
    }

    public void addViaggiatore(Viaggiatore v) {
        catalogo.addViaggiatore(v);
    }

    public Viaggiatore trovaViaggiatore(String email) {
        return catalogo.trovaViaggiatore(email);
    }

    public List<Viaggiatore> getViaggiatori() {
        return catalogo.getViaggiatori();
    }

    public List<PoliticaAbbonamento> getPoliticheAbbonamento() {
        return catalogo.getPoliticheAbbonamento();
    }

    public PoliticaAbbonamento trovaPoliticaAbbonamento(String codice) {
        return catalogo.trovaPoliticaAbbonamento(codice);
    }

    public List<Linea> getLinee() {
        return catalogo.getLinee();
    }

    public Linea trovaLinea(String codice) {
        return catalogo.trovaLinea(codice);
    }

    public List<Autobus> getAutobus() {
        return catalogo.getAutobus();
    }

    public Autobus trovaAutobus(String targa) {
        return catalogo.trovaAutobus(targa);
    }

    public List<Autista> getAutisti() {
        return catalogo.getAutisti();
    }

    public Autista trovaAutista(String codiceFiscale) {
        return catalogo.trovaAutista(codiceFiscale);
    }

    public void addAutista(Autista a) {
        catalogo.addAutista(a);
    }

    public boolean rimuoviAutista(Autista a) {
        return catalogo.rimuoviAutista(a);
    }

    public List<Corsa> getCorse() {
        return catalogo.getCorse();
    }

    public void addCorsa(Corsa c) {
        catalogo.addCorsa(c);
    }

    public Corsa trovaCorsa(String codiceCorsa) {
        return catalogo.trovaCorsa(codiceCorsa);
    }

    public List<Abbonamento> getAbbonamenti() {
        return catalogo.getAbbonamenti();
    }

    public void addAbbonamento(Abbonamento a) {
        catalogo.addAbbonamento(a);
    }

    public Abbonamento trovaAbbonamento(String codiceAbbonamento) {
        return catalogo.trovaAbbonamento(codiceAbbonamento);
    }

    public List<Prenotazione> getPrenotazioni() {
        return catalogo.getPrenotazioni();
    }

    public void addPrenotazione(Prenotazione p) {
        catalogo.addPrenotazione(p);
    }

    public List<RichiestaOnDemand> getRichiesteOnDemand() {
        return catalogo.getRichiesteOnDemand();
    }

    public void addRichiestaOnDemand(RichiestaOnDemand r) {
        catalogo.addRichiestaOnDemand(r);
    }

    public RichiestaOnDemand trovaRichiestaOnDemand(String codice) {
        return catalogo.trovaRichiestaOnDemand(codice);
    }

    public void addAutobus(Autobus a) {
        catalogo.addAutobus(a);
    }

    public boolean rimuoviAutobus(Autobus a) {
        return catalogo.rimuoviAutobus(a);
    }

    public void addLinea(Linea l) {
        catalogo.addLinea(l);
    }

    public void addPoliticaAbbonamento(PoliticaAbbonamento p) {
        catalogo.addPoliticaAbbonamento(p);
    }

    public boolean rimuoviPoliticaAbbonamento(PoliticaAbbonamento p) {
        return catalogo.rimuoviPoliticaAbbonamento(p);
    }

    // Accesso ai controller di caso d'uso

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
}
