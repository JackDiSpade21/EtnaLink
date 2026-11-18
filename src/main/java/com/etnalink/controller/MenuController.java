package com.etnalink.controller;

import com.etnalink.documentazione.AnteprimaDocumento;
import com.etnalink.documentazione.CartellaDocumentazione;
import com.etnalink.documentazione.DocumentoLinea;
import com.etnalink.documentazione.TipoDocumentoLinea;
import com.etnalink.dominio.*;
import com.etnalink.generator.ClockProvider;
import com.etnalink.view.ConsoleView;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Controller di presentazione per l'interfaccia testuale (CLI) di EtnaLink.
 * Espone tutti i casi d'uso (UC1-UC17) per la dimostrazione interattiva da terminale.
 */
public class MenuController {

    private final EtnaLink etnaLink;
    private final ConsoleView view;
    private final Scanner scanner;

    public MenuController(EtnaLink etnaLink) {
        this(etnaLink, new ConsoleView(), System.in);
    }

    public MenuController(EtnaLink etnaLink, ConsoleView view, InputStream inputStream) {
        this.etnaLink = etnaLink;
        this.view = view != null ? view : new ConsoleView();
        this.scanner = new Scanner(inputStream != null ? inputStream : System.in, StandardCharsets.UTF_8);
    }

    public void avvia() {
        boolean esci = false;
        while (!esci) {
            view.mostraMessaggio("\n=== ETNALINK - MENU PRINCIPALE ===");
            view.mostraMessaggio("1. Login Utente (Amministratore / Viaggiatore / Ispettore)");
            view.mostraMessaggio("2. Registrazione Nuovo Viaggiatore (UC1)");
            view.mostraMessaggio("3. Area Operativa Autista (UC5, UC12, UC17)");
            view.mostraMessaggio("4. Visualizza Linee e Corse Attive");
            view.mostraMessaggio("5. Prenota Biglietto come Ospite senza Account (UC3)");
            view.mostraMessaggio("6. Registrazione Viaggiatore con Agevolazioni (UC1 / RD3)");
            view.mostraMessaggio("0. Esci");

            int scelta = leggiIntero("Seleziona opzione: ");
            try {
                switch (scelta) {
                    case 1:
                        gestisciLogin();
                        break;
                    case 2:
                        gestisciRegistrazione();
                        break;
                    case 3:
                        menuAutista();
                        break;
                    case 4:
                        view.stampaLinee(etnaLink.getLinee());
                        view.stampaCorse(etnaLink.getCorse());
                        break;
                    case 5:
                        gestisciPrenotazione(null);
                        break;
                    case 6:
                        gestisciRegistrazioneConAgevolazioni();
                        break;
                    case 0:
                        esci = true;
                        view.mostraMessaggio("Chiusura di EtnaLink completata.");
                        break;
                    default:
                        view.mostraErrore("Opzione non valida.");
                        break;
                }
            } catch (Exception e) {
                view.mostraErrore(e.getMessage());
            }
        }
    }

    private void gestisciLogin() {
        String email = leggiStringa("Email: ");
        String password = leggiStringa("Password: ");
        Utente u = etnaLink.effettuaLogin(email, password);
        if (u == null) {
            view.mostraErrore("Credenziali non valide.");
            return;
        }
        view.mostraMessaggio("Benvenuto, " + u.getNome() + " " + u.getCognome());
        if (u instanceof Amministratore) {
            menuAmministratore();
        } else if (u instanceof Viaggiatore) {
            menuViaggiatore((Viaggiatore) u);
        } else if (u instanceof Ispettore) {
            menuIspettore();
        }
    }

    private void gestisciRegistrazione() {
        registraDaInput(false);
    }

    private void gestisciRegistrazioneConAgevolazioni() {
        registraDaInput(true);
    }

    private void registraDaInput(boolean chiediAgevolazioni) {
        String nome = leggiStringa("Nome: ");
        String cognome = leggiStringa("Cognome: ");
        String email = leggiStringa("Email: ");
        String password = leggiStringa("Password: ");
        String cf = leggiStringa("Codice Fiscale (16 caratteri): ");
        LocalDate dataNascita = leggiData("Data di nascita (YYYY-MM-DD): ");
        List<String> agevolazioni = List.of();
        if (chiediAgevolazioni) {
            String raw = leggiStringa("Agevolazioni separate da virgola (es. UNDER_12, OVER_65, DISABILITA oppure INVIO): ");
            if (!raw.isEmpty()) {
                List<String> parsed = new ArrayList<>();
                for (String token : raw.split(",")) {
                    if (!token.trim().isEmpty()) {
                        parsed.add(token.trim().toUpperCase());
                    }
                }
                agevolazioni = parsed;
            }
        }
        Viaggiatore v = etnaLink.getRegistrazioneController().registraViaggiatore(
                nome, cognome, email, password, cf, dataNascita, agevolazioni
        );
        view.mostraMessaggio("Registrazione completata per: " + v.getEmail()
                + " (Agevolazioni attive: " + v.getAgevolazioni().size() + ")");
    }

    // =========================================================================
    // AREA AMMINISTRATORE (UC6, UC7, UC8, UC9, UC10, UC11, UC13, UC14, UC16)
    // =========================================================================

    private void menuAmministratore() {
        boolean indietro = false;
        while (!indietro) {
            view.mostraMessaggio("\n--- AREA AMMINISTRATORE ---");
            view.mostraMessaggio("1. Elenco Linee, Flotta e Autisti");
            view.mostraMessaggio("2. Invia Avviso Amministrativo su Linea (UC10)");
            view.mostraMessaggio("3. Inserisci Nuovo Autista (UC11)");
            view.mostraMessaggio("4. Gestisci Richieste On-Demand in Attesa (UC13)");
            view.mostraMessaggio("5. Gestisci Documentazione e Mappe di Linea (UC14)");
            view.mostraMessaggio("6. Calcola Stipendio Mensile Autista (UC16)");
            view.mostraMessaggio("7. Assegna Turno Ordinario ad Autista (UC11)");
            view.mostraMessaggio("8. Modifica / Rimuovi Autista (UC11)");
            view.mostraMessaggio("9. Gestione Linee, Tratte e Attivazione (UC9)");
            view.mostraMessaggio("10. Gestione Flotta Autobus (UC7)");
            view.mostraMessaggio("11. Gestione Politiche Abbonamento (UC8)");
            view.mostraMessaggio("12. Programmazione e Gestione Corse (UC6)");
            view.mostraMessaggio("0. Logout");

            int scelta = leggiIntero("Scelta: ");
            try {
                switch (scelta) {
                    case 1:
                        view.stampaLinee(etnaLink.getLinee());
                        stampaFlotta();
                        view.stampaAutisti(etnaLink.getAutisti());
                        break;
                    case 2:
                        String codLinea = leggiStringa("Codice Linea: ");
                        String titolo = leggiStringa("Titolo avviso: ");
                        String msg = leggiStringa("Messaggio: ");
                        int notificati = etnaLink.getComunicazioniController()
                                .inviaAvvisoAmministrativo(codLinea, titolo, msg);
                        view.mostraMessaggio("Avviso pubblicato. Viaggiatori notificati: " + notificati);
                        break;
                    case 3:
                        String nome = leggiStringa("Nome autista: ");
                        String cognome = leggiStringa("Cognome autista: ");
                        String cf = leggiStringa("Codice Fiscale: ");
                        double stip = leggiDouble("Stipendio fisso EUR: ");
                        Autista aut = etnaLink.getGestioneAutistiController()
                                .inserisciAutista(nome, cognome, cf, stip);
                        view.mostraMessaggio("Autista inserito: " + aut.getCodiceFiscale());
                        break;
                    case 4:
                        gestisciRichiesteOnDemandAdmin();
                        break;
                    case 5:
                        gestisciDocumentazioneAdmin();
                        break;
                    case 6:
                        String cfStip = leggiStringa("Codice Fiscale Autista: ");
                        int mese = leggiIntero("Mese (1-12): ");
                        int anno = leggiIntero("Anno: ");
                        double totale = etnaLink.getGestioneAutistiController().calcolaStipendioMensile(cfStip, mese, anno);
                        double ore = etnaLink.getGestioneAutistiController().calcolaOreStraordinarioMensili(cfStip, mese, anno);
                        view.mostraMessaggio("Stipendio mensile: " + totale + " EUR (Ore straordinario: " + ore + ")");
                        break;
                    case 7:
                        String cfTurno = leggiStringa("Codice Fiscale Autista: ");
                        LocalDate dataTurno = leggiData("Data (YYYY-MM-DD): ");
                        LocalTime inTurno = leggiOra("Ora inizio (HH:MM): ");
                        LocalTime finTurno = leggiOra("Ora fine (HH:MM): ");
                        etnaLink.getGestioneAutistiController().assegnaTurnoOrdinario(cfTurno, dataTurno, inTurno, finTurno);
                        view.mostraMessaggio("Turno ordinario assegnato.");
                        break;
                    case 8:
                        gestisciModificaRimozioneAutista();
                        break;
                    case 9:
                        gestisciLineeAdmin();
                        break;
                    case 10:
                        gestisciFlottaAdmin();
                        break;
                    case 11:
                        gestisciPoliticheAdmin();
                        break;
                    case 12:
                        gestisciCorseAdmin();
                        break;
                    case 0:
                        indietro = true;
                        etnaLink.setCurrentUser(null);
                        break;
                    default:
                        view.mostraErrore("Scelta non valida.");
                        break;
                }
            } catch (Exception e) {
                view.mostraErrore(e.getMessage());
            }
        }
    }

    private void gestisciRichiesteOnDemandAdmin() {
        List<RichiestaOnDemand> inAttesa = etnaLink.getRichiestaOnDemandController().getRichiesteInAttesa();
        view.stampaRichiesteOnDemand(inAttesa);
        if (inAttesa.isEmpty()) {
            return;
        }
        String codRich = leggiStringa("Codice richiesta da gestire (o INVIO per annullare): ");
        if (codRich.isEmpty()) {
            return;
        }
        String azione = leggiStringa("Approva (A) o Rifiuta (R): ");
        if ("A".equalsIgnoreCase(azione)) {
            etnaLink.getRichiestaOnDemandController().approvaRichiestaOnDemand(codRich);
            view.mostraMessaggio("Richiesta " + codRich + " approvata.");
        } else if ("R".equalsIgnoreCase(azione)) {
            String mot = leggiStringa("Motivazione rifiuto: ");
            etnaLink.getRichiestaOnDemandController().rifiutaRichiestaOnDemand(codRich, mot);
            view.mostraMessaggio("Richiesta " + codRich + " rifiutata.");
        } else {
            view.mostraMessaggio("Operazione annullata.");
        }
    }

    private void gestisciDocumentazioneAdmin() {
        view.mostraMessaggio("1. Crea Cartella | 2. Carica Documento | 3. Elimina Elemento | 4. Mostra Albero");
        int op = leggiIntero("Operazione (UC14): ");
        String linDoc = leggiStringa("Codice Linea (es. LIN-01): ");
        switch (op) {
            case 1:
                CartellaDocumentazione rad = etnaLink.getDocumentazioneLineaController().getAlberoDocumentazioneLinea(linDoc);
                view.stampaAlberoDocumentazione(rad);
                String idGenCart = leggiStringa("ID Cartella genitore (INVIO per radice): ");
                String nomeCart = leggiStringa("Nome nuova cartella: ");
                String descCart = leggiStringa("Descrizione: ");
                CartellaDocumentazione c = etnaLink.getDocumentazioneLineaController()
                        .creaCartella(linDoc, idGenCart.isEmpty() ? null : idGenCart, nomeCart, descCart);
                view.mostraMessaggio("Cartella creata con ID: " + c.getId());
                break;
            case 2:
                CartellaDocumentazione radCar = etnaLink.getDocumentazioneLineaController().getAlberoDocumentazioneLinea(linDoc);
                view.stampaAlberoDocumentazione(radCar);
                String idDest = leggiStringa("ID Cartella destinazione (INVIO per radice): ");
                String nomeFile = leggiStringa("Nome file: ");
                String descr = leggiStringa("Descrizione: ");
                TipoDocumentoLinea tipo = selezionaTipoDocumento();
                String contenuto = leggiStringa(tipo == TipoDocumentoLinea.LINK_INFORMATIVO
                        ? "URL destinazione (es. https://...): " : "Contenuto testuale / simulato: ");
                DocumentoLinea doc = etnaLink.getDocumentazioneLineaController().caricaDocumento(
                        linDoc, idDest.isEmpty() ? null : idDest, nomeFile, descr, tipo,
                        contenuto.getBytes(StandardCharsets.UTF_8)
                );
                view.mostraMessaggio("Documento caricato con ID: " + doc.getId());
                break;
            case 3:
                CartellaDocumentazione radDel = etnaLink.getDocumentazioneLineaController().getAlberoDocumentazioneLinea(linDoc);
                view.stampaAlberoDocumentazione(radDel);
                String idEl = leggiStringa("ID Elemento da eliminare: ");
                boolean ok = etnaLink.getDocumentazioneLineaController().eliminaElemento(linDoc, idEl);
                view.mostraMessaggio(ok ? "Elemento eliminato." : "Elemento non trovato.");
                break;
            case 4:
                view.stampaAlberoDocumentazione(
                        etnaLink.getDocumentazioneLineaController().getAlberoDocumentazioneLinea(linDoc)
                );
                break;
            default:
                view.mostraErrore("Operazione non valida.");
                break;
        }
    }

    private TipoDocumentoLinea selezionaTipoDocumento() {
        view.mostraMessaggio("Tipo: 1=TABELLA_ORARI_PDF, 2=MAPPA_PERCORSO, 3=REGOLAMENTO_BORDO, 4=AVVISO_TESTUALE, 5=LINK_INFORMATIVO");
        int t = leggiIntero("Scelta tipo: ");
        switch (t) {
            case 1: return TipoDocumentoLinea.TABELLA_ORARI_PDF;
            case 2: return TipoDocumentoLinea.MAPPA_PERCORSO;
            case 3: return TipoDocumentoLinea.REGOLAMENTO_BORDO;
            case 5: return TipoDocumentoLinea.LINK_INFORMATIVO;
            case 4:
            default:
                return TipoDocumentoLinea.AVVISO_TESTUALE;
        }
    }

    private void gestisciModificaRimozioneAutista() {
        view.stampaAutisti(etnaLink.getAutisti());
        view.mostraMessaggio("1. Modifica Autista | 2. Rimuovi Autista");
        int op = leggiIntero("Operazione: ");
        String cf = leggiStringa("Codice Fiscale Autista: ");
        if (op == 1) {
            String n = leggiStringa("Nuovo nome: ");
            String c = leggiStringa("Nuovo cognome: ");
            double s = leggiDouble("Nuovo stipendio fisso EUR: ");
            Autista agg = etnaLink.getGestioneAutistiController().modificaAutista(cf, n, c, s);
            view.mostraMessaggio("Autista aggiornato: " + agg.getNome() + " " + agg.getCognome());
        } else if (op == 2) {
            boolean rim = etnaLink.getGestioneAutistiController().rimuoviAutista(cf);
            view.mostraMessaggio(rim ? "Autista rimosso dall'organico." : "Impossibile rimuovere autista.");
        } else {
            view.mostraErrore("Operazione non valida.");
        }
    }

    private void gestisciLineeAdmin() {
        view.stampaLinee(etnaLink.getLinee());
        view.mostraMessaggio("1. Crea Linea in Bozza | 2. Aggiungi Tratta a Linea | 3. Attiva Linea");
        int op = leggiIntero("Operazione (UC9): ");
        switch (op) {
            case 1:
                String nome = leggiStringa("Nome linea: ");
                String tipo = leggiStringa("Tipologia (URBANA / EXTRAURBANA): ");
                Linea nuova = etnaLink.getGestioneReteController().creaLineaInBozza(nome, tipo);
                view.mostraMessaggio("Linea creata in BOZZA con codice: " + nuova.getCodice());
                break;
            case 2:
                String codL = leggiStringa("Codice Linea (in BOZZA): ");
                String part = leggiStringa("Partenza: ");
                String dest = leggiStringa("Destinazione: ");
                double km = leggiDouble("Chilometri: ");
                double euroKm = leggiDouble("Prezzo EUR/km: ");
                String nomeFat = leggiStringa("Fattore territoriale (INVIO per nessuno): ");
                List<FattoreTerritoriale> fattori = new ArrayList<>();
                if (!nomeFat.isEmpty()) {
                    double coeff = leggiDouble("Coefficiente maggiorazione (es. 0.25): ");
                    fattori.add(new FattoreTerritoriale(nomeFat, coeff));
                }
                Tratta tr = etnaLink.getGestioneReteController()
                        .aggiungiTrattaALinea(codL, part, dest, km, euroKm, fattori);
                view.mostraMessaggio("Tratta aggiunta (prezzo base: " + tr.calcolaPrezzoBase() + " EUR).");
                break;
            case 3:
                String codAtt = leggiStringa("Codice Linea da attivare: ");
                Linea att = etnaLink.getGestioneReteController().attivaLinea(codAtt);
                view.mostraMessaggio("Linea " + att.getCodice() + " ora in stato: " + att.getStato());
                break;
            default:
                view.mostraErrore("Operazione non valida.");
                break;
        }
    }

    private void gestisciFlottaAdmin() {
        stampaFlotta();
        view.mostraMessaggio("1. Aggiungi Autobus | 2. Modifica Autobus | 3. Rimuovi Autobus");
        int op = leggiIntero("Operazione (UC7): ");
        if (op == 1 || op == 2) {
            String targa = leggiStringa("Targa veicolo: ");
            String tip = leggiStringa("Tipologia (STANDARD / VIP): ");
            int cap = leggiIntero("Capienza totale posti: ");
            int prem = leggiIntero("Numero posti PREMIUM: ");
            List<Posto> posti = generaMappaPosti(cap, prem);
            if (op == 1) {
                Autobus b = etnaLink.getGestioneFlottaController().aggiungiAutobus(targa, tip, cap, posti);
                view.mostraMessaggio("Autobus aggiunto: " + b.getTarga());
            } else {
                Autobus b = etnaLink.getGestioneFlottaController().modificaAutobus(targa, tip, cap, posti);
                view.mostraMessaggio("Autobus aggiornato: " + b.getTarga());
            }
        } else if (op == 3) {
            String targa = leggiStringa("Targa veicolo da rimuovere: ");
            boolean ok = etnaLink.getGestioneFlottaController().rimuoviAutobus(targa);
            view.mostraMessaggio(ok ? "Autobus rimosso dalla flotta." : "Autobus non rimosso.");
        } else {
            view.mostraErrore("Operazione non valida.");
        }
    }

    private List<Posto> generaMappaPosti(int capienza, int numPremium) {
        List<Posto> posti = new ArrayList<>();
        for (int i = 1; i <= capienza; i++) {
            boolean isPrem = i <= numPremium;
            posti.add(new Posto(i, isPrem ? "PREMIUM" : "SEMPLICE", isPrem ? "FINESTRINO" : "STANDARD"));
        }
        return posti;
    }

    private void gestisciPoliticheAdmin() {
        stampaPolitiche();
        view.mostraMessaggio("1. Crea Politica | 2. Modifica Politica | 3. Elimina Politica");
        int op = leggiIntero("Operazione (UC8): ");
        if (op == 1) {
            String codL = leggiStringa("Codice Linea: ");
            String dur = leggiStringa("Durata (GIORNALIERO / SETTIMANALE / MENSILE): ");
            double prezzo = leggiDouble("Prezzo listino EUR: ");
            boolean prem = leggiBoolean("Include posti PREMIUM (S/N)? ");
            int maxC = leggiIntero("Max corse giornaliere (0 = illimitate): ");
            int att = leggiIntero("Minuti attesa tra prenotazioni (0 = nessuna): ");
            PoliticaAbbonamento p = etnaLink.getAbbonamentoController()
                    .creaPoliticaAbbonamento(codL, dur, prezzo, prem, maxC, att);
            view.mostraMessaggio("Politica creata: " + p.getCodice());
        } else if (op == 2) {
            String codP = leggiStringa("Codice Politica da modificare: ");
            String dur = leggiStringa("Nuova durata (GIORNALIERO / SETTIMANALE / MENSILE): ");
            double prezzo = leggiDouble("Nuovo prezzo EUR: ");
            boolean prem = leggiBoolean("Include posti PREMIUM (S/N)? ");
            int maxC = leggiIntero("Max corse giornaliere: ");
            int att = leggiIntero("Minuti attesa: ");
            PoliticaAbbonamento p = etnaLink.getAbbonamentoController()
                    .modificaPoliticaAbbonamento(codP, dur, prezzo, prem, maxC, att);
            view.mostraMessaggio("Politica aggiornata: " + p.getCodice());
        } else if (op == 3) {
            String codP = leggiStringa("Codice Politica da eliminare: ");
            boolean ok = etnaLink.getAbbonamentoController().eliminaPoliticaAbbonamento(codP);
            view.mostraMessaggio(ok ? "Politica eliminata." : "Politica non eliminata.");
        } else {
            view.mostraErrore("Operazione non valida.");
        }
    }

    private void gestisciCorseAdmin() {
        view.stampaCorse(etnaLink.getCorse());
        view.mostraMessaggio("1. Programma Nuova Corsa | 2. Modifica Corsa | 3. Sopprimi Corsa");
        int op = leggiIntero("Operazione (UC6): ");
        switch (op) {
            case 1:
                String codL = leggiStringa("Codice Linea attiva: ");
                String tip = leggiStringa("Tipologia (DI_LINEA / ON_DEMAND): ");
                String cad = leggiStringa("Cadenza (GIORNALIERA / FERIALE / SINGOLA): ");
                LocalDateTime part = leggiDataOra("Partenza (YYYY-MM-DDTHH:MM): ", null);
                LocalDateTime arr = leggiDataOra("Arrivo previsto (YYYY-MM-DDTHH:MM): ", null);
                LocalDateTime term = leggiDataOra("Termine prenotazione (YYYY-MM-DDTHH:MM): ", null);
                String targa = leggiStringa("Targa autobus: ");
                String cfAut = leggiStringa("CF autista: ");
                Corsa c = etnaLink.getGestioneCorseController()
                        .creaCorsa(codL, tip, cad, part, arr, term, targa, cfAut);
                view.mostraMessaggio("Corsa programmata: " + c.getCodice());
                break;
            case 2:
                String codC = leggiStringa("Codice Corsa da modificare: ");
                LocalDateTime nPart = leggiDataOra("Nuova partenza (YYYY-MM-DDTHH:MM): ", null);
                LocalDateTime nArr = leggiDataOra("Nuovo arrivo previsto (YYYY-MM-DDTHH:MM): ", null);
                String nTarga = leggiStringa("Targa autobus: ");
                String nCf = leggiStringa("CF autista: ");
                etnaLink.getGestioneCorseController().modificaCorsa(codC, nPart, nArr, nTarga, nCf);
                view.mostraMessaggio("Corsa " + codC + " modificata e passeggeri notificati.");
                break;
            case 3:
                String codS = leggiStringa("Codice Corsa da sopprimere: ");
                String mot = leggiStringa("Motivazione soppressione: ");
                etnaLink.getGestioneCorseController().sopprimiCorsa(codS, mot);
                view.mostraMessaggio("Corsa " + codS + " soppressa e passeggeri notificati.");
                break;
            default:
                view.mostraErrore("Operazione non valida.");
                break;
        }
    }

    // =========================================================================
    // AREA VIAGGIATORE (UC2, UC3, UC10 notifiche, UC13, UC15)
    // =========================================================================

    private void menuViaggiatore(Viaggiatore v) {
        boolean indietro = false;
        while (!indietro) {
            view.mostraMessaggio("\n--- AREA VIAGGIATORE (" + v.getEmail() + ") ---");
            view.mostraMessaggio("1. Sottoscrivi Abbonamento (UC2)");
            view.mostraMessaggio("2. Richiedi Autobus On-Demand (UC13)");
            view.mostraMessaggio("3. Consulta e Scarica Documentazione di Linea (UC15)");
            view.mostraMessaggio("4. Visualizza Notifiche (" + v.getNotifiche().size() + ") e Voucher (" + v.getCreditoTotaleVoucher() + " EUR)");
            view.mostraMessaggio("5. Rinnova Abbonamento (UC2)");
            view.mostraMessaggio("6. Cerca Corse e Prenota Posto (UC3)");
            view.mostraMessaggio("7. Le Mie Prenotazioni e Annullamento (UC3)");
            view.mostraMessaggio("0. Logout");

            int scelta = leggiIntero("Scelta: ");
            try {
                switch (scelta) {
                    case 1:
                        stampaPolitiche();
                        String codPol = leggiStringa("Codice Politica (es. POL-MENS-L1): ");
                        String codLin = leggiStringa("Codice Linea (es. LIN-01): ");
                        Abbonamento abb = etnaLink.getAbbonamentoController().sottoscriviAbbonamento(v, codPol, codLin);
                        view.mostraMessaggio("Abbonamento emesso: " + abb.getCodice()
                                + " (Prezzo: " + abb.getPrezzoPagato() + " EUR, Scadenza: " + abb.getDataScadenza() + ")");
                        break;
                    case 2:
                        gestisciRichiestaOnDemandViaggiatore(v);
                        break;
                    case 3:
                        gestisciDocumentazioneViaggiatore();
                        break;
                    case 4:
                        stampaNotificheEVoucher(v);
                        break;
                    case 5:
                        String codAbb = v.getAbbonamentoAttivo() != null ? v.getAbbonamentoAttivo().getCodice() : "";
                        String inAbb = leggiStringa("Codice Abbonamento" + (codAbb.isEmpty() ? "" : " (INVIO per " + codAbb + ")") + ": ");
                        String targetAbb = inAbb.isEmpty() ? codAbb : inAbb;
                        Abbonamento rin = etnaLink.getAbbonamentoController().rinnovaAbbonamento(targetAbb);
                        view.mostraMessaggio("Abbonamento rinnovato: " + rin.getCodice()
                                + " (Nuova scadenza: " + rin.getDataScadenza() + ", Importo: " + rin.getPrezzoPagato() + " EUR)");
                        break;
                    case 6:
                        gestisciPrenotazione(v);
                        break;
                    case 7:
                        gestisciPrenotazioniPersonali(v);
                        break;
                    case 0:
                        indietro = true;
                        etnaLink.setCurrentUser(null);
                        break;
                    default:
                        view.mostraErrore("Scelta non valida.");
                        break;
                }
            } catch (Exception e) {
                view.mostraErrore(e.getMessage());
            }
        }
    }

    private void gestisciRichiestaOnDemandViaggiatore(Viaggiatore v) {
        view.stampaLinee(etnaLink.getLinee());
        String linOd = leggiStringa("Codice Linea (es. LIN-01): ");
        String mezzo = leggiStringa("Tipologia mezzo (STANDARD / VIP): ");
        int numPart = leggiIntero("Numero partecipanti: ");
        Linea linea = etnaLink.trovaLinea(linOd);
        List<Tratta> tratte;
        if (linea != null && !leggiBoolean("Usare tratte ordinarie della linea (S) o percorso speciale (N)? [S/N]: ")) {
            String pSpec = leggiStringa("Partenza speciale: ");
            String dSpec = leggiStringa("Destinazione speciale: ");
            double kmSpec = leggiDouble("Chilometri stimati: ");
            tratte = List.of(new Tratta(pSpec, dSpec, kmSpec, 0.20));
        } else {
            tratte = linea != null ? linea.getTratte() : List.of();
        }
        LocalDateTime defPart = ClockProvider.getInstance().now().plusDays(1)
                .withHour(15).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime part = leggiDataOra("Data/Ora partenza (YYYY-MM-DDTHH:MM, INVIO per " + defPart + "): ", defPart);
        LocalDateTime arr = leggiDataOra("Data/Ora arrivo (YYYY-MM-DDTHH:MM, INVIO per " + part.plusHours(2) + "): ", part.plusHours(2));
        RichiestaOnDemand rich = etnaLink.getRichiestaOnDemandController().creaRichiestaOnDemand(
                v, linOd, tratte, mezzo, numPart, part, arr
        );
        view.mostraMessaggio("Richiesta " + rich.getCodice() + " registrata in stato: " + rich.getStato());
    }

    private void gestisciDocumentazioneViaggiatore() {
        String linCons = leggiStringa("Codice Linea (es. LIN-01): ");
        CartellaDocumentazione radice = etnaLink.getDocumentazioneLineaController()
                .getAlberoDocumentazioneLinea(linCons);
        view.stampaAlberoDocumentazione(radice);
        while (true) {
            view.mostraMessaggio("1. Anteprima Elemento (UC15) | 2. Scarica Documento (UC15) | 0. Indietro");
            int op = leggiIntero("Scelta: ");
            if (op == 0) {
                return;
            }
            String idEl = leggiStringa("ID Elemento: ");
            if (op == 1) {
                AnteprimaDocumento ant = etnaLink.getDocumentazioneLineaController().consultaDocumento(idEl);
                view.mostraMessaggio("Anteprima -> " + ant.getNome() + " [" + ant.getMimeType()
                        + ", " + ant.getDimensioneBytes() + " byte]: " + ant.getTestoAnteprima());
            } else if (op == 2) {
                DocumentazioneLineaController.DownloadDocumentoResponse dl =
                        etnaLink.getDocumentazioneLineaController().scaricaDocumento(idEl);
                view.mostraMessaggio("Download riuscito -> File: " + dl.getNomeFile()
                        + " (" + dl.getMimeType() + "), " + dl.getBytes().length + " byte");
            } else {
                view.mostraErrore("Opzione non valida.");
            }
        }
    }

    private void stampaNotificheEVoucher(Viaggiatore v) {
        if (v.getNotifiche().isEmpty()) {
            view.mostraMessaggio("Nessuna notifica ricevuta.");
        } else {
            for (Notifica n : v.getNotifiche()) {
                view.mostraMessaggio("* [" + n.getOggetto() + "] " + n.getMessaggio());
            }
        }
        for (VoucherIndennizzo voucher : v.getVouchers()) {
            view.mostraMessaggio("Voucher " + voucher.getCodice() + ": " + voucher.getImporto()
                    + " EUR (ritardo " + voucher.getMinutiRitardo() + " min)");
        }
    }

    private void gestisciPrenotazione(Viaggiatore v) {
        List<Corsa> corseDisponibili = etnaLink.getCorse();
        if (corseDisponibili.isEmpty()) {
            view.mostraMessaggio("Nessuna corsa programmata disponibile.");
            return;
        }
        view.stampaCorse(corseDisponibili);
        String codCorsa = leggiStringa("Codice Corsa da prenotare: ");
        Corsa corsa = etnaLink.trovaCorsa(codCorsa);
        if (corsa == null) {
            throw new IllegalArgumentException("Corsa non trovata: " + codCorsa);
        }
        stampaDettaglioTratteEPosti(corsa);
        String part = leggiStringa("Localita partenza: ");
        String dest = leggiStringa("Localita destinazione: ");
        int posto = leggiIntero("Numero posto: ");
        String modalita = v == null
                ? "BIGLIETTO_SINGOLO"
                : leggiStringa("Modalita (BIGLIETTO_SINGOLO / ABBONAMENTO): ");
        String codAbb = null;
        if ("ABBONAMENTO".equalsIgnoreCase(modalita)) {
            String defAbb = (v != null && v.getAbbonamentoAttivo() != null) ? v.getAbbonamentoAttivo().getCodice() : "";
            String inAbb = leggiStringa("Codice Abbonamento" + (defAbb.isEmpty() ? "" : " (INVIO per " + defAbb + ")") + ": ");
            codAbb = inAbb.isEmpty() ? defAbb : inAbb;
        }
        Prenotazione p = etnaLink.getPrenotazioneController().confermaPrenotazione(
                v, codCorsa, part, dest, posto, modalita, codAbb
        );
        view.mostraMessaggio("Prenotazione confermata: " + p.getCodice()
                + " | Stato: " + p.getStato() + " | Importo: " + p.getImportoPagato() + " EUR");
    }

    private void stampaDettaglioTratteEPosti(Corsa corsa) {
        if (corsa.getLinea() != null) {
            for (Tratta t : corsa.getLinea().getTratte()) {
                view.mostraMessaggio("  Tratta: " + t.getPartenza() + " -> " + t.getDestinazione()
                        + " (" + t.getChilometri() + " km)");
            }
        }
        StringBuilder sb = new StringBuilder("  Posti liberi: ");
        for (Posto p : corsa.getPostiDisponibili()) {
            sb.append(p.getNumero()).append("[").append(p.getTipologia()).append("] ");
        }
        view.mostraMessaggio(sb.toString().trim());
    }

    private void gestisciPrenotazioniPersonali(Viaggiatore v) {
        List<Prenotazione> mie = etnaLink.getPrenotazioneController().trovaPrenotazioniViaggiatore(v);
        stampaPrenotazioni(mie);
        if (mie.isEmpty()) {
            return;
        }
        String cod = leggiStringa("Codice Prenotazione da annullare (o INVIO per tornare): ");
        if (!cod.isEmpty()) {
            boolean ok = etnaLink.getPrenotazioneController().annullaPrenotazione(cod);
            view.mostraMessaggio(ok ? "Prenotazione " + cod + " annullata." : "Annullamento non riuscito.");
        }
    }

    // =========================================================================
    // AREA AUTISTA (UC5, UC12, UC17) & ISPETTORE (UC4)
    // =========================================================================

    private void menuAutista() {
        boolean indietro = false;
        while (!indietro) {
            view.mostraMessaggio("\n--- AREA AUTISTA ---");
            view.mostraMessaggio("1. Aggiungi Disponibilità Straordinario (UC17)");
            view.mostraMessaggio("2. Registra Fine Corsa (UC5)");
            view.mostraMessaggio("3. Comunica Variazione Operativa di Corsa (UC12)");
            view.mostraMessaggio("4. Rimuovi Disponibilità Straordinaria (UC17)");
            view.mostraMessaggio("5. Visualizza Turni e Corse Assegnate");
            view.mostraMessaggio("0. Indietro");

            int scelta = leggiIntero("Scelta: ");
            try {
                switch (scelta) {
                    case 1:
                        String cf = leggiStringa("Codice Fiscale Autista: ");
                        LocalDate data = leggiData("Data (YYYY-MM-DD): ");
                        LocalTime inizio = leggiOra("Ora inizio (HH:MM): ");
                        LocalTime fine = leggiOra("Ora fine (HH:MM): ");
                        etnaLink.getGestioneAutistiController().aggiungiFasciaDisponibilita(cf, data, inizio, fine);
                        view.mostraMessaggio("Fascia straordinario registrata.");
                        break;
                    case 2:
                        String codCorsa = leggiStringa("Codice Corsa: ");
                        String cfAut = leggiStringa("Codice Fiscale Autista: ");
                        LocalDateTime arrEff = leggiDataOra("Data/Ora arrivo effettivo (YYYY-MM-DDTHH:MM): ", null);
                        List<VoucherIndennizzo> vouchers = etnaLink.getControlloBordoController()
                                .registraFineCorsa(codCorsa, cfAut, arrEff);
                        view.mostraMessaggio("Fine corsa registrata. Voucher emessi: " + vouchers.size());
                        break;
                    case 3:
                        String codC = leggiStringa("Codice Corsa: ");
                        String cfA = leggiStringa("Codice Fiscale Autista: ");
                        String tipoVar = leggiStringa("Tipo variazione: ");
                        String descVar = leggiStringa("Descrizione: ");
                        int notif = etnaLink.getControlloBordoController()
                                .comunicaVariazioneCorsa(codC, cfA, tipoVar, descVar);
                        view.mostraMessaggio("Variazione inviata a " + notif + " passeggeri.");
                        break;
                    case 4:
                        String cfRim = leggiStringa("Codice Fiscale Autista: ");
                        LocalDate dataRim = leggiData("Data (YYYY-MM-DD): ");
                        LocalTime inRim = leggiOra("Ora inizio (HH:MM): ");
                        LocalTime finRim = leggiOra("Ora fine (HH:MM): ");
                        boolean rim = etnaLink.getGestioneAutistiController()
                                .rimuoviFasciaDisponibilita(cfRim, dataRim, inRim, finRim);
                        view.mostraMessaggio(rim ? "Fascia straordinaria rimossa." : "Fascia non trovata.");
                        break;
                    case 5:
                        String cfInfo = leggiStringa("Codice Fiscale Autista: ");
                        Autista aut = etnaLink.trovaAutista(cfInfo);
                        if (aut == null) {
                            throw new IllegalArgumentException("Autista non trovato: " + cfInfo);
                        }
                        stampaTurniECorseAutista(aut);
                        break;
                    case 0:
                        indietro = true;
                        break;
                    default:
                        view.mostraErrore("Scelta non valida.");
                        break;
                }
            } catch (Exception e) {
                view.mostraErrore(e.getMessage());
            }
        }
    }

    private void menuIspettore() {
        boolean indietro = false;
        while (!indietro) {
            view.mostraMessaggio("\n--- AREA ISPETTORE (UC4) ---");
            view.mostraMessaggio("1. Elenco Corse e Prenotazioni | 2. Convalida Titolo a Bordo | 0. Logout");
            int scelta = leggiIntero("Scelta: ");
            try {
                if (scelta == 1) {
                    view.stampaCorse(etnaLink.getCorse());
                    String codC = leggiStringa("Codice Corsa per vedere prenotazioni (o INVIO): ");
                    if (!codC.isEmpty()) {
                        stampaPrenotazioni(etnaLink.getControlloBordoController().getPrenotazioniCorsa(codC));
                    }
                } else if (scelta == 2) {
                    String codCorsa = leggiStringa("Codice Corsa: ");
                    String codPren = leggiStringa("Codice Prenotazione: ");
                    int posto = leggiIntero("Posto occupato: ");
                    boolean reqOk = leggiBoolean("Requisiti riduzione verificati (S/N)? ");
                    Prenotazione p = etnaLink.getControlloBordoController()
                            .convalidaTitoloABordo(codCorsa, codPren, posto, reqOk);
                    view.mostraMessaggio("Titolo " + p.getCodice() + " convalidato (" + p.getStato() + ").");
                } else if (scelta == 0) {
                    indietro = true;
                } else {
                    view.mostraErrore("Scelta non valida.");
                }
            } catch (Exception e) {
                view.mostraErrore(e.getMessage());
            }
        }
        etnaLink.setCurrentUser(null);
    }

    // =========================================================================
    // HELPER DI STAMPA E PARSING SICURO INPUT
    // =========================================================================

    private void stampaFlotta() {
        List<Autobus> bus = etnaLink.getAutobus();
        if (bus.isEmpty()) {
            view.mostraMessaggio("Nessun autobus in flotta.");
            return;
        }
        for (Autobus b : bus) {
            view.mostraMessaggio("- Bus " + b.getTarga() + " [" + b.getTipologia()
                    + ", Capienza: " + b.getCapienza() + ", Posti mappati: " + b.getMappaPosti().size() + "]");
        }
    }

    private void stampaPolitiche() {
        List<PoliticaAbbonamento> pols = etnaLink.getAbbonamentoController().getPoliticheAttive();
        if (pols.isEmpty()) {
            view.mostraMessaggio("Nessuna politica di abbonamento configurata.");
            return;
        }
        for (PoliticaAbbonamento p : pols) {
            view.mostraMessaggio("- " + p.getCodice() + " | Linea: " + p.getCodiceLinea()
                    + " | Durata: " + p.getDurata() + " | Prezzo: " + p.getPrezzoListino()
                    + " EUR | Premium inclusi: " + p.isIncludePostiPremium());
        }
    }

    private void stampaPrenotazioni(List<Prenotazione> lista) {
        if (lista == null || lista.isEmpty()) {
            view.mostraMessaggio("Nessuna prenotazione trovata.");
            return;
        }
        for (Prenotazione p : lista) {
            view.mostraMessaggio("- " + p.getCodice()
                    + " | Corsa: " + (p.getCorsa() != null ? p.getCorsa().getCodice() : "-")
                    + " | Posto: " + (p.getPosto() != null ? p.getPosto().getNumero() : 0)
                    + " | Modalita: " + p.getModalita()
                    + " | Importo: " + p.getImportoPagato() + " EUR"
                    + " | Stato: " + p.getStato());
        }
    }

    private void stampaTurniECorseAutista(Autista aut) {
        view.mostraMessaggio("Autista: " + aut.getNome() + " " + aut.getCognome() + " (" + aut.getCodiceFiscale() + ")");
        int mostrati = 0;
        for (FasciaDisponibilita f : aut.getFasceDisponibilita()) {
            if ("STRAORDINARIO".equalsIgnoreCase(f.getTipo()) || mostrati < 6) {
                view.mostraMessaggio("  [" + f.getTipo() + "] " + f.getData() + " " + f.getOraInizio() + "-" + f.getOraFine());
                mostrati++;
            }
        }
        for (Corsa c : etnaLink.getCorse()) {
            if (aut.equals(c.getAutista())) {
                view.mostraMessaggio("  Corsa " + c.getCodice() + " [" + c.getTipologia() + ", " + c.getStato()
                        + "] " + c.getDataOraPartenza() + " -> " + c.getDataOraArrivoPrevisto());
            }
        }
    }

    private LocalDate leggiData(String prompt) {
        String s = leggiStringa(prompt);
        try {
            return LocalDate.parse(s);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Formato data non valido (atteso YYYY-MM-DD): " + s);
        }
    }

    private LocalTime leggiOra(String prompt) {
        String s = leggiStringa(prompt);
        try {
            return LocalTime.parse(s);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Formato orario non valido (atteso HH:MM): " + s);
        }
    }

    private LocalDateTime leggiDataOra(String prompt, LocalDateTime defaultVal) {
        String s = leggiStringa(prompt);
        if (s.isEmpty() && defaultVal != null) {
            return defaultVal;
        }
        try {
            return LocalDateTime.parse(s).withSecond(0).withNano(0);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Formato data/ora non valido (atteso YYYY-MM-DDTHH:MM): " + s);
        }
    }

    private double leggiDouble(String prompt) {
        String s = leggiStringa(prompt);
        try {
            return Double.parseDouble(s.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valore numerico non valido: " + s);
        }
    }

    private boolean leggiBoolean(String prompt) {
        String s = leggiStringa(prompt);
        return "S".equalsIgnoreCase(s) || "SI".equalsIgnoreCase(s)
                || "Y".equalsIgnoreCase(s) || "TRUE".equalsIgnoreCase(s);
    }

    public String leggiStringa(String prompt) {
        System.out.print(prompt);
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "";
    }

    public int leggiIntero(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return 0;
        }
        String line = scanner.nextLine().trim();
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
