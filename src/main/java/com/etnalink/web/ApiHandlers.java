package com.etnalink.web;

import com.etnalink.controller.DocumentazioneLineaController;
import com.etnalink.controller.EtnaLink;
import com.etnalink.documentazione.CartellaDocumentazione;
import com.etnalink.documentazione.DocumentoLinea;
import com.etnalink.documentazione.TipoDocumentoLinea;
import com.etnalink.dominio.Abbonamento;
import com.etnalink.dominio.Amministratore;
import com.etnalink.dominio.Autista;
import com.etnalink.dominio.Autobus;
import com.etnalink.dominio.Corsa;
import com.etnalink.dominio.FasciaDisponibilita;
import com.etnalink.dominio.FattoreTerritoriale;
import com.etnalink.dominio.Ispettore;
import com.etnalink.dominio.Linea;
import com.etnalink.dominio.PoliticaAbbonamento;
import com.etnalink.dominio.Posto;
import com.etnalink.dominio.Prenotazione;
import com.etnalink.dominio.RichiestaOnDemand;
import com.etnalink.dominio.Tratta;
import com.etnalink.dominio.Utente;
import com.etnalink.dominio.Viaggiatore;
import com.etnalink.dominio.VoucherIndennizzo;
import com.etnalink.generator.ClockProvider;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Mappa gli endpoint HTTP sui controller esistenti di EtnaLink.
 * Riceve parametri standard via post e get e risponde in json.
 */
final class ApiHandlers {

    private ApiHandlers() {
    }

    @FunctionalInterface
    private interface ApiAction {
        Map<String, Object> run(HttpExchange ex, Map<String, List<String>> params) throws Exception;
    }

    static void inizializzaDatiDemo(EtnaLink etnaLink) {
        LocalDate today = ClockProvider.getInstance().today();
        LocalDate domani = today.plusDays(1);
        LocalDate dopodomani = today.plusDays(2);

        Viaggiatore marco = etnaLink.getRegistrazioneController().registraViaggiatore(
                "Marco", "Polo", "viaggiatore@etnalink.it", "Viag2026!",
                "PLOMRC95E10C351K", LocalDate.of(1995, 5, 10), List.of()
        );
        Viaggiatore anna = etnaLink.getRegistrazioneController().registraViaggiatore(
                "Anna", "Marino", "anna@etnalink.it", "Anna2026!",
                "MRNNNA55L45C351Q", LocalDate.of(1955, 7, 5), List.of("OVER_65")
        );
        etnaLink.getAbbonamentoController().sottoscriviAbbonamento(marco, "POL-MENS-L1", "LIN-01");

        etnaLink.getGestioneFlottaController().aggiungiAutobus("ET456LK", "STANDARD", 6, List.of(
                new Posto(1, "SEMPLICE", "FINESTRINO"),
                new Posto(2, "SEMPLICE", "STANDARD"),
                new Posto(3, "SEMPLICE", "FINESTRINO"),
                new Posto(4, "SEMPLICE", "STANDARD"),
                new Posto(5, "SEMPLICE", "USCITA"),
                new Posto(6, "SEMPLICE", "USCITA")
        ));
        etnaLink.getGestioneAutistiController().inserisciAutista(
                "Salvo", "Russo", "salvo.russo@etnalink.it", "Aut2026!", "RSSSLV85M10C351T", 1800.0
        );
        for (int i = 0; i <= 30; i++) {
            etnaLink.getGestioneAutistiController().assegnaTurnoOrdinario(
                    "RSSSLV85M10C351T", today.plusDays(i), LocalTime.of(7, 0), LocalTime.of(15, 0)
            );
        }

        etnaLink.getGestioneAutistiController().aggiungiFasciaDisponibilita(
                "VRDGPP75C12C351Y", domani, LocalTime.of(15, 0), LocalTime.of(18, 0)
        );
        etnaLink.getGestioneAutistiController().aggiungiFasciaDisponibilita(
                "VRDGPP75C12C351Y", dopodomani, LocalTime.of(15, 0), LocalTime.of(18, 0)
        );
        etnaLink.getGestioneAutistiController().aggiungiFasciaDisponibilita(
                "BNCCRM82D15C351Z", domani, LocalTime.of(8, 0), LocalTime.of(12, 0)
        );

        Corsa c1 = etnaLink.getGestioneCorseController().creaCorsa(
                "LIN-01", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(domani, LocalTime.of(9, 0)),
                LocalDateTime.of(domani, LocalTime.of(10, 30)),
                LocalDateTime.of(domani, LocalTime.of(8, 30)),
                "AA123BB", "VRDGPP75C12C351Y"
        );
        Corsa c2 = etnaLink.getGestioneCorseController().creaCorsa(
                "LIN-01", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(domani, LocalTime.of(16, 0)),
                LocalDateTime.of(domani, LocalTime.of(17, 30)),
                LocalDateTime.of(domani, LocalTime.of(15, 30)),
                "VIP999ZZ", "BNCCRM82D15C351Z"
        );
        etnaLink.getGestioneCorseController().creaCorsa(
                "LIN-02", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(domani, LocalTime.of(11, 0)),
                LocalDateTime.of(domani, LocalTime.of(11, 30)),
                LocalDateTime.of(domani, LocalTime.of(10, 30)),
                "AA123BB", "VRDGPP75C12C351Y"
        );
        etnaLink.getGestioneCorseController().creaCorsa(
                "LIN-04", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(domani, LocalTime.of(8, 30)),
                LocalDateTime.of(domani, LocalTime.of(9, 20)),
                LocalDateTime.of(domani, LocalTime.of(8, 0)),
                "ET456LK", "RSSSLV85M10C351T"
        );
        etnaLink.getGestioneCorseController().creaCorsa(
                "LIN-05", "DI_LINEA", "GIORNALIERA",
                LocalDateTime.of(domani, LocalTime.of(10, 0)),
                LocalDateTime.of(domani, LocalTime.of(10, 35)),
                LocalDateTime.of(domani, LocalTime.of(9, 30)),
                "ET456LK", "RSSSLV85M10C351T"
        );

        etnaLink.getPrenotazioneController().confermaPrenotazione(
                marco, c1.getCodice(), "Catania", "Rifugio Sapienza",
                1, "ABBONAMENTO", marco.getAbbonamentoAttivo().getCodice()
        );
        etnaLink.getPrenotazioneController().confermaPrenotazione(
                anna, c2.getCodice(), "Catania", "Rifugio Sapienza",
                1, "BIGLIETTO_SINGOLO", null
        );

        Linea lin1 = etnaLink.trovaLinea("LIN-01");
        if (lin1 != null) {
            etnaLink.getRichiestaOnDemandController().creaRichiestaOnDemand(
                    anna, "LIN-01", lin1.getTratte(), "VIP", 15,
                    LocalDateTime.of(dopodomani, LocalTime.of(15, 0)),
                    LocalDateTime.of(dopodomani, LocalTime.of(17, 0))
            );
        }

        CartellaDocumentazione cartellaOrari = etnaLink.getDocumentazioneLineaController().creaCartella(
                "LIN-01", null, "Orari e Mappe", "Documenti informativi ufficiali Catania - Etna Sud"
        );
        etnaLink.getDocumentazioneLineaController().caricaDocumento(
                "LIN-01", cartellaOrari.getId(), "avviso_meteo.txt",
                "Bollettino viabilita Etna", TipoDocumentoLinea.AVVISO_TESTUALE,
                "Possibile neve oltre 1800m: catene a bordo obbligatorie.".getBytes(StandardCharsets.UTF_8)
        );
        etnaLink.getDocumentazioneLineaController().caricaDocumento(
                "LIN-01", cartellaOrari.getId(), "orari_stagionali.pdf",
                "Quadro orario ufficiale", TipoDocumentoLinea.TABELLA_ORARI_PDF,
                "%PDF-1.4 Demo Orari LIN-01".getBytes(StandardCharsets.UTF_8)
        );
        etnaLink.getDocumentazioneLineaController().caricaDocumento(
                "LIN-01", null, "bollettino_esterno",
                "Portale infomobilita regionale", TipoDocumentoLinea.LINK_INFORMATIVO,
                "https://etnalink.it/infomobilita".getBytes(StandardCharsets.UTF_8)
        );

        CartellaDocumentazione cartellaUrbana = etnaLink.getDocumentazioneLineaController().creaCartella(
                "LIN-02", null, "Orari e Fermate", "Percorso urbano Catania - Gravina / Canalicchio"
        );
        etnaLink.getDocumentazioneLineaController().caricaDocumento(
                "LIN-02", cartellaUrbana.getId(), "orari_urbana_lin02.pdf",
                "Orario feriale e festivo LIN-02", TipoDocumentoLinea.TABELLA_ORARI_PDF,
                "%PDF-1.4 Demo Orari LIN-02".getBytes(StandardCharsets.UTF_8)
        );

        CartellaDocumentazione cartellaPaesi = etnaLink.getDocumentazioneLineaController().creaCartella(
                "LIN-04", null, "Orari Paesi Etnei", "Fermate Tremestieri, San Giovanni la Punta, Trecastagni, Pedara"
        );
        etnaLink.getDocumentazioneLineaController().caricaDocumento(
                "LIN-04", cartellaPaesi.getId(), "fermate_paesi_etnei.txt",
                "Elenco fermate principali LIN-04", TipoDocumentoLinea.AVVISO_TESTUALE,
                "Fermate: Catania Stazione, Tremestieri Etneo, San Giovanni la Punta, Trecastagni, Pedara.".getBytes(StandardCharsets.UTF_8)
        );
    }

    static void register(HttpServer server, EtnaLink etnaLink) {
        // Stato e Autenticazione (UC1)
        handle(server, "GET", "/api/state", (ex, p) -> WebMapper.mapOf("state", WebMapper.buildState(etnaLink)));

        handle(server, "POST", "/api/auth/login", (ex, p) -> {
            Utente u = etnaLink.effettuaLogin(param(p, "email"), param(p, "password"));
            if (u == null) {
                throw new IllegalArgumentException("Credenziali non valide.");
            }
            return WebMapper.mapOf(
                    "message", "Accesso effettuato come " + u.getNome() + " " + u.getCognome(),
                    "state", WebMapper.buildState(etnaLink)
            );
        });

        handle(server, "POST", "/api/auth/logout", (ex, p) -> {
            etnaLink.setCurrentUser(null);
            return WebMapper.mapOf("message", "Disconnessione completata.", "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "POST", "/api/auth/register", (ex, p) -> {
            Viaggiatore v = etnaLink.getRegistrazioneController().registraViaggiatore(
                    param(p, "nome"),
                    param(p, "cognome"),
                    param(p, "email"),
                    param(p, "password"),
                    param(p, "codiceFiscale"),
                    parseDate(param(p, "dataNascita"), "Data di nascita"),
                    paramList(p, "agevolazioni")
            );
            etnaLink.setCurrentUser(v);
            return WebMapper.mapOf("message", "Account creato per " + v.getEmail(), "state", WebMapper.buildState(etnaLink));
        });

        // Abbonamenti (UC2)
        handle(server, "GET", "/api/abbonamenti/stima", (ex, p) -> {
            String codicePolitica = emptyToNull(param(p, "codicePolitica"));
            PoliticaAbbonamento pol = etnaLink.trovaPoliticaAbbonamento(codicePolitica);
            if (pol == null) {
                throw new IllegalArgumentException("Politica non trovata: " + codicePolitica);
            }
            Viaggiatore v = etnaLink.getCurrentUser() instanceof Viaggiatore ? (Viaggiatore) etnaLink.getCurrentUser() : null;
            double prezzoFinale = etnaLink.getAbbonamentoController().calcolaCostoAbbonamento(pol, v);
            long scontoPct = v != null ? Math.round(v.getScontoMassimoAgevolazioni(ClockProvider.getInstance().today()) * 100.0) : 0;
            return WebMapper.mapOf("prezzoListino", pol.getPrezzoListino(), "prezzoFinale", prezzoFinale, "scontoPercentuale", scontoPct);
        });

        handle(server, "POST", "/api/abbonamenti/sottoscrivi", (ex, p) -> {
            Viaggiatore v = requireViaggiatore(etnaLink);
            Abbonamento abb = etnaLink.getAbbonamentoController().sottoscriviAbbonamento(
                    v, param(p, "codicePolitica"), param(p, "codiceLinea")
            );
            return WebMapper.mapOf(
                    "message", "Abbonamento " + abb.getCodice() + " attivato (importo: "
                            + String.format(Locale.US, "%.2f", abb.getPrezzoPagato()) + " EUR).",
                    "state", WebMapper.buildState(etnaLink)
            );
        });

        handle(server, "POST", "/api/abbonamenti/rinnova", (ex, p) -> {
            requireViaggiatore(etnaLink);
            Abbonamento abb = etnaLink.getAbbonamentoController().rinnovaAbbonamento(param(p, "codiceAbbonamento"));
            return WebMapper.mapOf(
                    "message", "Abbonamento " + abb.getCodice() + " rinnovato fino al " + abb.getDataScadenza() + ".",
                    "state", WebMapper.buildState(etnaLink)
            );
        });

        // Corse e Prenotazioni (UC3)
        handle(server, "GET", "/api/corse/ricerca", (ex, p) -> {
            String codiceLinea = emptyToNull(param(p, "codiceLinea"));
            String partenza = emptyToNull(param(p, "partenza"));
            String destinazione = emptyToNull(param(p, "destinazione"));
            String dataStr = emptyToNull(param(p, "data"));
            List<Corsa> corse = new ArrayList<>();
            if (dataStr != null) {
                corse.addAll(etnaLink.getGestioneCorseController().trovaCorsePrenotabili(
                        codiceLinea, partenza, destinazione, parseDate(dataStr, "Data")
                ));
            } else {
                Set<LocalDate> date = new TreeSet<>();
                for (Corsa c : etnaLink.getCorse()) {
                    if (c.getDataOraPartenza() != null) {
                        date.add(c.getDataOraPartenza().toLocalDate());
                    }
                }
                for (LocalDate d : date) {
                    corse.addAll(etnaLink.getGestioneCorseController().trovaCorsePrenotabili(codiceLinea, partenza, destinazione, d));
                }
            }
            List<Map<String, Object>> dto = new ArrayList<>();
            for (Corsa c : corse) {
                dto.add(WebMapper.serializeCorsa(c));
            }
            return WebMapper.mapOf("corse", dto);
        });

        handle(server, "GET", "/api/prenotazioni/stima", (ex, p) -> {
            Corsa corsa = etnaLink.trovaCorsa(emptyToNull(param(p, "codiceCorsa")));
            if (corsa == null) {
                throw new IllegalArgumentException("Corsa non trovata.");
            }
            Tratta tratta = corsa.getLinea() != null
                    ? corsa.getLinea().trovaTratta(emptyToNull(param(p, "partenza")), emptyToNull(param(p, "destinazione")))
                    : null;
            if (tratta == null) {
                throw new IllegalArgumentException("Tratta non trovata.");
            }
            int numPosto = paramInt(p, "numeroPosto", 0);
            Posto posto = findPostoCorsa(corsa, numPosto);
            boolean guest = paramBool(p, "guest", false);
            Viaggiatore v = (!guest && etnaLink.getCurrentUser() instanceof Viaggiatore)
                    ? (Viaggiatore) etnaLink.getCurrentUser() : null;
            String modalita = emptyToNull(param(p, "modalita"));
            if (modalita == null) modalita = "BIGLIETTO_SINGOLO";
            LocalDate today = ClockProvider.getInstance().today();
            double importo = 0.0;
            if ("ABBONAMENTO".equalsIgnoreCase(modalita)) {
                String codAbb = emptyToNull(param(p, "codiceAbbonamento"));
                Abbonamento abb = codAbb != null ? etnaLink.trovaAbbonamento(codAbb) : (v != null ? v.getAbbonamentoAttivo() : null);
                if (posto != null && "PREMIUM".equalsIgnoreCase(posto.getTipologia())
                        && abb != null && !abb.includePostiPremium()) {
                    importo = etnaLink.getPrenotazioneController().calcolaSupplementoPostoPremium(tratta, v, today);
                }
            } else {
                importo = etnaLink.getPrenotazioneController().calcolaPrezzoBiglietto(tratta, corsa, posto, v, today);
            }
            long scontoPct = v != null ? Math.round(v.getScontoMassimoAgevolazioni(today) * 100.0) : 0;
            return WebMapper.mapOf("importo", importo, "prezzoBase", tratta.calcolaPrezzoBase(), "scontoPercentuale", scontoPct);
        });

        handle(server, "POST", "/api/prenotazioni", (ex, p) -> {
            boolean guest = paramBool(p, "guest", false);
            Viaggiatore v = null;
            if (!guest && etnaLink.getCurrentUser() instanceof Viaggiatore) {
                v = (Viaggiatore) etnaLink.getCurrentUser();
            } else if (!guest) {
                throw new IllegalStateException("Effettua il login come Viaggiatore oppure usa la pagina Ospite.");
            }
            String modalita = param(p, "modalita");
            String codAbb = param(p, "codiceAbbonamento");
            if (v != null && "ABBONAMENTO".equalsIgnoreCase(modalita)
                    && (codAbb == null || codAbb.trim().isEmpty()) && v.getAbbonamentoAttivo() != null) {
                codAbb = v.getAbbonamentoAttivo().getCodice();
            }
            Prenotazione pren = etnaLink.getPrenotazioneController().confermaPrenotazione(
                    v,
                    param(p, "codiceCorsa"),
                    param(p, "partenza"),
                    param(p, "destinazione"),
                    paramInt(p, "numeroPosto", 0),
                    modalita,
                    codAbb
            );
            return WebMapper.mapOf(
                    "message", "Prenotazione " + pren.getCodice() + " confermata (Posto " + pren.getPosto().getNumero()
                            + ", " + String.format(Locale.US, "%.2f", pren.getImportoPagato()) + " EUR).",
                    "prenotazione", WebMapper.serializePrenotazione(pren),
                    "state", WebMapper.buildState(etnaLink)
            );
        });

        handle(server, "POST", "/api/prenotazioni/annulla", (ex, p) -> {
            String codice = param(p, "codicePrenotazione");
            etnaLink.getPrenotazioneController().annullaPrenotazione(codice);
            return WebMapper.mapOf("message", "Prenotazione " + codice + " annullata.", "state", WebMapper.buildState(etnaLink));
        });

        // On-Demand Viaggiatore (UC13)
        handle(server, "POST", "/api/ondemand", (ex, p) -> {
            Viaggiatore v = requireViaggiatore(etnaLink);
            String codiceLinea = param(p, "codiceLinea");
            boolean usaOrdinarie = paramBool(p, "tratteOrdinarie", true);
            List<Tratta> tratte = new ArrayList<>();
            if (usaOrdinarie) {
                Linea l = etnaLink.trovaLinea(codiceLinea);
                if (l == null || l.getTratte().isEmpty()) {
                    throw new IllegalStateException("La linea selezionata non ha tratte ordinarie.");
                }
                List<String> selezionate = paramList(p, "tratteSelezionate");
                if (selezionate.isEmpty()) {
                    tratte.addAll(l.getTratte());
                } else {
                    for (String key : selezionate) {
                        for (Tratta t : l.getTratte()) {
                            if ((t.getPartenza() + "->" + t.getDestinazione()).equalsIgnoreCase(key)) {
                                tratte.add(t);
                            }
                        }
                    }
                }
            } else {
                String part = emptyToNull(param(p, "partenzaSpeciale"));
                String dest = emptyToNull(param(p, "destinazioneSpeciale"));
                double km = paramDouble(p, "chilometriSpeciali", 20.0);
                if (part == null || dest == null) {
                    throw new IllegalArgumentException("Specificare partenza e destinazione del percorso speciale.");
                }
                tratte.add(new Tratta(part, dest, km, 0.20));
            }
            RichiestaOnDemand r = etnaLink.getRichiestaOnDemandController().creaRichiestaOnDemand(
                    v, codiceLinea, tratte, param(p, "tipologiaMezzo"),
                    paramInt(p, "numeroPartecipanti", 0),
                    parseDateTime(param(p, "dataOraPartenza"), "Data/Ora partenza"),
                    parseDateTime(param(p, "dataOraArrivo"), "Data/Ora arrivo")
            );
            return WebMapper.mapOf("message", "Richiesta " + r.getCodice() + " inviata (" + r.getStato() + ").", "state", WebMapper.buildState(etnaLink));
        });

        // Dinamiche a Bordo & Autista (UC4, UC5, UC12, UC17)
        handle(server, "GET", "/api/bordo/prenotazioni", (ex, p) -> {
            requireIspettore(etnaLink);
            String codiceCorsa = param(p, "codiceCorsa");
            List<Prenotazione> lista = etnaLink.getControlloBordoController().getPrenotazioniCorsa(codiceCorsa);
            List<Map<String, Object>> dto = new ArrayList<>();
            for (Prenotazione pren : lista) {
                dto.add(WebMapper.serializePrenotazione(pren));
            }
            Corsa c = etnaLink.trovaCorsa(codiceCorsa);
            return WebMapper.mapOf("prenotazioni", dto, "mappaPostiStato", c != null ? WebMapper.serializeMappaPostiCorsa(c) : List.of());
        });

        handle(server, "POST", "/api/bordo/convalida", (ex, p) -> {
            requireIspettore(etnaLink);
            Prenotazione pren = etnaLink.getControlloBordoController().convalidaTitoloABordo(
                    param(p, "codiceCorsa"),
                    param(p, "codicePrenotazione"),
                    paramInt(p, "postoOccupato", 0),
                    paramBool(p, "requisitiVerificati", true)
            );
            return WebMapper.mapOf("message", "Titolo " + pren.getCodice() + " convalidato (Posto " + pren.getPosto().getNumero() + ").", "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "POST", "/api/bordo/fine-corsa", (ex, p) -> {
            List<VoucherIndennizzo> vouchers = etnaLink.getControlloBordoController().registraFineCorsa(
                    param(p, "codiceCorsa"),
                    param(p, "cfAutista"),
                    parseDateTime(param(p, "orarioArrivoEffettivo"), "Orario arrivo effettivo")
            );
            return WebMapper.mapOf("message", "Fine corsa registrata. Voucher emessi: " + vouchers.size(), "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "POST", "/api/bordo/variazione", (ex, p) -> {
            int n = etnaLink.getControlloBordoController().comunicaVariazioneCorsa(
                    param(p, "codiceCorsa"),
                    param(p, "cfAutista"),
                    param(p, "tipoVariazione"),
                    param(p, "descrizione")
            );
            return WebMapper.mapOf("message", "Variazione inviata a " + n + " passeggeri.", "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "POST", "/api/autista/straordinario", (ex, p) -> {
            FasciaDisponibilita f = etnaLink.getGestioneAutistiController().aggiungiFasciaDisponibilita(
                    param(p, "cfAutista"),
                    parseDate(param(p, "data"), "Data"),
                    parseTime(param(p, "oraInizio"), "Ora inizio"),
                    parseTime(param(p, "oraFine"), "Ora fine")
            );
            return WebMapper.mapOf("message", "Straordinario aggiunto per il " + f.getData() + ".", "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "POST", "/api/autista/straordinario/rimuovi", (ex, p) -> {
            boolean ok = etnaLink.getGestioneAutistiController().rimuoviFasciaDisponibilita(
                    param(p, "cfAutista"),
                    parseDate(param(p, "data"), "Data"),
                    parseTime(param(p, "oraInizio"), "Ora inizio"),
                    parseTime(param(p, "oraFine"), "Ora fine")
            );
            if (!ok) {
                throw new IllegalArgumentException("Fascia straordinaria non trovata.");
            }
            return WebMapper.mapOf("message", "Fascia straordinaria rimossa.", "state", WebMapper.buildState(etnaLink));
        });

        // Documentazione di Linea (UC15)
        handle(server, "GET", "/api/documentazione/albero", (ex, p) -> {
            CartellaDocumentazione radice = etnaLink.getDocumentazioneLineaController().getAlberoDocumentazioneLinea(param(p, "codiceLinea"));
            return WebMapper.mapOf("albero", WebMapper.serializeElementoDoc(radice));
        });

        handle(server, "GET", "/api/documentazione/anteprima", (ex, p) ->
                WebMapper.mapOf("anteprima", WebMapper.serializeAnteprima(
                        etnaLink.getDocumentazioneLineaController().consultaDocumento(param(p, "id"))
                )));

        server.createContext("/api/documentazione/download", ex -> {
            if (!"/api/documentazione/download".equals(ex.getRequestURI().getPath())) {
                sendJson(ex, 404, WebMapper.mapOf("error", "Risorsa non trovata."));
                return;
            }
            if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
                sendJson(ex, 405, WebMapper.mapOf("error", "Metodo non consentito."));
                return;
            }
            try {
                Map<String, List<String>> q = parseForm(ex.getRequestURI().getRawQuery());
                DocumentazioneLineaController.DownloadDocumentoResponse res =
                        etnaLink.getDocumentazioneLineaController().scaricaDocumento(param(q, "id"));
                ex.getResponseHeaders().set("Content-Type", res.getMimeType());
                ex.getResponseHeaders().set("Content-Disposition",
                        "attachment; filename=\"" + res.getNomeFile().replace("\"", "_") + "\"");
                byte[] bytes = res.getBytes();
                ex.sendResponseHeaders(200, bytes.length);
                try (OutputStream os = ex.getResponseBody()) {
                    os.write(bytes);
                }
            } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
                sendJson(ex, 400, WebMapper.mapOf("error", e.getMessage()));
            } catch (Exception e) {
                sendJson(ex, 500, WebMapper.mapOf("error", "Errore download: " + e.getMessage()));
            }
        });

        // Admin: Rete & Avvisi (UC9, UC10)
        handle(server, "POST", "/api/admin/linee", (ex, p) -> {
            requireAdmin(etnaLink);
            Linea l = etnaLink.getGestioneReteController().creaLineaInBozza(param(p, "nome"), param(p, "tipologia"));
            return WebMapper.mapOf("message", "Linea " + l.getCodice() + " creata in bozza.", "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "POST", "/api/admin/linee/tratte", (ex, p) -> {
            requireAdmin(etnaLink);
            List<FattoreTerritoriale> fattori = new ArrayList<>();
            String fn = emptyToNull(param(p, "fattoreNome"));
            double fc = paramDouble(p, "fattoreCoeff", 0.0);
            if (fn != null) {
                fattori.add(new FattoreTerritoriale(fn, fc));
            }
            Tratta t = etnaLink.getGestioneReteController().aggiungiTrattaALinea(
                    param(p, "codiceLinea"), param(p, "partenza"), param(p, "destinazione"),
                    paramDouble(p, "chilometri", 0.0), paramDouble(p, "prezzoEuroKm", 0.0), fattori
            );
            return WebMapper.mapOf("message", "Tratta " + t.getPartenza() + " -> " + t.getDestinazione() + " aggiunta.", "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "POST", "/api/admin/linee/attiva", (ex, p) -> {
            requireAdmin(etnaLink);
            Linea l = etnaLink.getGestioneReteController().attivaLinea(param(p, "codiceLinea"));
            return WebMapper.mapOf("message", "Linea " + l.getCodice() + " attivata.", "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "POST", "/api/admin/avvisi", (ex, p) -> {
            requireAdmin(etnaLink);
            int n = etnaLink.getComunicazioniController().inviaAvvisoAmministrativo(
                    param(p, "codiceLinea"), param(p, "titolo"), param(p, "messaggio")
            );
            return WebMapper.mapOf("message", "Avviso inviato a " + n + " viaggiatori.", "state", WebMapper.buildState(etnaLink));
        });

        // Admin: Flotta (UC7)
        handle(server, "POST", "/api/admin/flotta", (ex, p) -> {
            requireAdmin(etnaLink);
            List<Posto> posti = parsePosti(p);
            Autobus a = etnaLink.getGestioneFlottaController().aggiungiAutobus(
                    param(p, "targa"), param(p, "tipologia"), paramInt(p, "capienza", posti.size()), posti
            );
            return WebMapper.mapOf("message", "Autobus " + a.getTarga() + " aggiunto.", "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "POST", "/api/admin/flotta/modifica", (ex, p) -> {
            requireAdmin(etnaLink);
            List<Posto> posti = parsePosti(p);
            Autobus a = etnaLink.getGestioneFlottaController().modificaAutobus(
                    param(p, "targa"), param(p, "tipologia"), paramInt(p, "capienza", posti.size()), posti
            );
            return WebMapper.mapOf("message", "Autobus " + a.getTarga() + " aggiornato.", "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "POST", "/api/admin/flotta/rimuovi", (ex, p) -> {
            requireAdmin(etnaLink);
            String targa = param(p, "targa");
            etnaLink.getGestioneFlottaController().rimuoviAutobus(targa);
            return WebMapper.mapOf("message", "Autobus " + targa + " rimosso.", "state", WebMapper.buildState(etnaLink));
        });

        // Admin: Politiche & Corse (UC8, UC6)
        handle(server, "POST", "/api/admin/politiche", (ex, p) -> {
            requireAdmin(etnaLink);
            PoliticaAbbonamento pol = etnaLink.getAbbonamentoController().creaPoliticaAbbonamento(
                    param(p, "codiceLinea"), param(p, "durata"), paramDouble(p, "prezzoListino", 0.0),
                    paramBool(p, "includePostiPremium", false), paramInt(p, "maxCorseGiornaliere", 0), paramInt(p, "minutiAttesa", 0)
            );
            return WebMapper.mapOf("message", "Politica " + pol.getCodice() + " creata.", "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "POST", "/api/admin/politiche/modifica", (ex, p) -> {
            requireAdmin(etnaLink);
            PoliticaAbbonamento pol = etnaLink.getAbbonamentoController().modificaPoliticaAbbonamento(
                    param(p, "codicePolitica"), param(p, "durata"), paramDouble(p, "prezzoListino", 0.0),
                    paramBool(p, "includePostiPremium", false), paramInt(p, "maxCorseGiornaliere", 0), paramInt(p, "minutiAttesa", 0)
            );
            return WebMapper.mapOf("message", "Politica " + pol.getCodice() + " aggiornata.", "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "POST", "/api/admin/politiche/elimina", (ex, p) -> {
            requireAdmin(etnaLink);
            String codice = param(p, "codicePolitica");
            etnaLink.getAbbonamentoController().eliminaPoliticaAbbonamento(codice);
            return WebMapper.mapOf("message", "Politica " + codice + " eliminata.", "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "POST", "/api/admin/corse", (ex, p) -> {
            requireAdmin(etnaLink);
            Corsa c = etnaLink.getGestioneCorseController().creaCorsa(
                    param(p, "codiceLinea"), param(p, "tipologia"), param(p, "cadenza"),
                    parseDateTime(param(p, "dataOraPartenza"), "Partenza"),
                    parseDateTime(param(p, "dataOraArrivoPrevisto"), "Arrivo previsto"),
                    parseDateTime(param(p, "terminePrenotazione"), "Termine prenotazioni"),
                    param(p, "targaAutobus"), param(p, "cfAutista")
            );
            return WebMapper.mapOf("message", "Corsa " + c.getCodice() + " programmata.", "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "POST", "/api/admin/corse/modifica", (ex, p) -> {
            requireAdmin(etnaLink);
            String codice = param(p, "codiceCorsa");
            etnaLink.getGestioneCorseController().modificaCorsa(
                    codice,
                    parseDateTime(param(p, "dataOraPartenza"), "Nuova partenza"),
                    parseDateTime(param(p, "dataOraArrivoPrevisto"), "Nuovo arrivo"),
                    param(p, "targaAutobus"), param(p, "cfAutista")
            );
            return WebMapper.mapOf("message", "Corsa " + codice + " modificata.", "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "POST", "/api/admin/corse/sopprimi", (ex, p) -> {
            requireAdmin(etnaLink);
            String codice = param(p, "codiceCorsa");
            String mot = emptyToNull(param(p, "motivazione"));
            etnaLink.getGestioneCorseController().sopprimiCorsa(codice, mot != null ? mot : "Corsa soppressa dall'amministrazione");
            return WebMapper.mapOf("message", "Corsa " + codice + " soppressa.", "state", WebMapper.buildState(etnaLink));
        });

        // Admin: Autisti & Stipendi (UC11, UC16)
        handle(server, "POST", "/api/admin/autisti", (ex, p) -> {
            requireAdmin(etnaLink);
            Autista a = etnaLink.getGestioneAutistiController().inserisciAutista(
                    param(p, "nome"), param(p, "cognome"),
                    param(p, "codiceFiscale"), paramDouble(p, "stipendioFisso", 0.0)
            );
            return WebMapper.mapOf("message", "Autista " + a.getCodiceFiscale() + " inserito.", "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "POST", "/api/admin/autisti/modifica", (ex, p) -> {
            requireAdmin(etnaLink);
            Autista a = etnaLink.getGestioneAutistiController().modificaAutista(
                    param(p, "codiceFiscale"), param(p, "nome"),
                    param(p, "cognome"), paramDouble(p, "stipendioFisso", 0.0)
            );
            return WebMapper.mapOf("message", "Autista " + a.getCodiceFiscale() + " aggiornato.", "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "POST", "/api/admin/autisti/rimuovi", (ex, p) -> {
            requireAdmin(etnaLink);
            String cf = param(p, "codiceFiscale");
            etnaLink.getGestioneAutistiController().rimuoviAutista(cf);
            return WebMapper.mapOf("message", "Autista " + cf + " rimosso.", "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "POST", "/api/admin/autisti/turno-ordinario", (ex, p) -> {
            requireAdmin(etnaLink);
            FasciaDisponibilita f = etnaLink.getGestioneAutistiController().assegnaTurnoOrdinario(
                    param(p, "cfAutista"),
                    parseDate(param(p, "data"), "Data turno"),
                    parseTime(param(p, "oraInizio"), "Ora inizio"),
                    parseTime(param(p, "oraFine"), "Ora fine")
            );
            return WebMapper.mapOf("message", "Turno assegnato per il " + f.getData() + ".", "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "GET", "/api/admin/autisti/stipendio", (ex, p) -> {
            requireAdmin(etnaLink);
            String cf = param(p, "cfAutista");
            int mese = paramInt(p, "mese", ClockProvider.getInstance().today().getMonthValue());
            int anno = paramInt(p, "anno", ClockProvider.getInstance().today().getYear());
            Autista aut = etnaLink.trovaAutista(cf);
            if (aut == null) {
                throw new IllegalArgumentException("Autista non trovato: " + cf);
            }
            return WebMapper.mapOf(
                    "codiceFiscale", aut.getCodiceFiscale(),
                    "nominativo", aut.getNome() + " " + aut.getCognome(),
                    "stipendioFisso", aut.getStipendioFisso(),
                    "oreStraordinario", etnaLink.getGestioneAutistiController().calcolaOreStraordinarioMensili(cf, mese, anno),
                    "stipendioTotale", etnaLink.getGestioneAutistiController().calcolaStipendioMensile(cf, mese, anno),
                    "mese", mese,
                    "anno", anno
            );
        });

        // Admin: On-Demand & Documentazione (UC13, UC14)
        handle(server, "POST", "/api/admin/ondemand/approva", (ex, p) -> {
            requireAdmin(etnaLink);
            RichiestaOnDemand r = etnaLink.getRichiestaOnDemandController().approvaRichiestaOnDemand(param(p, "codiceRichiesta"));
            return WebMapper.mapOf("message", "Richiesta " + r.getCodice() + " approvata.", "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "POST", "/api/admin/ondemand/rifiuta", (ex, p) -> {
            requireAdmin(etnaLink);
            RichiestaOnDemand r = etnaLink.getRichiestaOnDemandController().rifiutaRichiestaOnDemand(
                    param(p, "codiceRichiesta"), param(p, "motivazione")
            );
            return WebMapper.mapOf("message", "Richiesta " + r.getCodice() + " rifiutata.", "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "POST", "/api/admin/documentazione/cartella", (ex, p) -> {
            requireAdmin(etnaLink);
            CartellaDocumentazione c = etnaLink.getDocumentazioneLineaController().creaCartella(
                    param(p, "codiceLinea"), param(p, "idCartellaGenitore"),
                    param(p, "nomeCartella"), param(p, "descrizione")
            );
            return WebMapper.mapOf("message", "Cartella '" + c.getNome() + "' creata.", "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "POST", "/api/admin/documentazione/documento", (ex, p) -> {
            requireAdmin(etnaLink);
            String tipoStr = param(p, "tipo");
            if (tipoStr == null || tipoStr.trim().isEmpty()) {
                throw new IllegalArgumentException("Tipo documento obbligatorio.");
            }
            TipoDocumentoLinea tipo = TipoDocumentoLinea.valueOf(tipoStr.trim().toUpperCase());
            String base64 = param(p, "contenutoBase64");
            String testo = param(p, "contenutoTesto");
            byte[] contenuto = (base64 != null && !base64.isEmpty())
                    ? Base64.getDecoder().decode(base64)
                    : (testo != null ? testo.getBytes(StandardCharsets.UTF_8) : new byte[0]);
            DocumentoLinea doc = etnaLink.getDocumentazioneLineaController().caricaDocumento(
                    param(p, "codiceLinea"), param(p, "idCartellaGenitore"),
                    param(p, "nomeFile"), param(p, "descrizione"), tipo, contenuto
            );
            return WebMapper.mapOf("message", "Documento '" + doc.getNome() + "' caricato.", "state", WebMapper.buildState(etnaLink));
        });

        handle(server, "POST", "/api/admin/documentazione/elimina", (ex, p) -> {
            requireAdmin(etnaLink);
            etnaLink.getDocumentazioneLineaController().eliminaElemento(
                    param(p, "codiceLinea"), param(p, "idElemento")
            );
            return WebMapper.mapOf("message", "Elemento rimosso.", "state", WebMapper.buildState(etnaLink));
        });
    }

    private static void handle(HttpServer server, String method, String path, ApiAction action) {
        server.createContext(path, exchange -> {
            if (!path.equals(exchange.getRequestURI().getPath())) {
                sendJson(exchange, 404, WebMapper.mapOf("error", "Risorsa non trovata."));
                return;
            }
            if (!method.equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJson(exchange, 405, WebMapper.mapOf("error", "Metodo HTTP non consentito."));
                return;
            }
            try {
                Map<String, List<String>> params = parseForm(exchange.getRequestURI().getRawQuery());
                if ("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method)) {
                    String rawBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                    parseForm(rawBody).forEach((k, vals) ->
                            params.computeIfAbsent(k, x -> new ArrayList<>()).addAll(vals));
                }
                sendJson(exchange, 200, action.run(exchange, params));
            } catch (SecurityException e) {
                sendJson(exchange, 403, WebMapper.mapOf("error", e.getMessage()));
            } catch (IllegalArgumentException | IllegalStateException | DateTimeParseException e) {
                sendJson(exchange, 400, WebMapper.mapOf("error", e.getMessage()));
            } catch (Exception e) {
                sendJson(exchange, 500, WebMapper.mapOf("error", "Errore interno: " + e.getMessage()));
            }
        });
    }

    static void sendJson(HttpExchange exchange, int status, Map<String, Object> payload) throws IOException {
        byte[] bytes = JsonUtil.toJson(payload).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static Map<String, List<String>> parseForm(String raw) {
        Map<String, List<String>> map = new LinkedHashMap<>();
        if (raw == null || raw.trim().isEmpty()) {
            return map;
        }
        for (String pair : raw.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String k = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                String v = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                map.computeIfAbsent(k, x -> new ArrayList<>()).add(v);
            }
        }
        return map;
    }

    private static String param(Map<String, List<String>> params, String key) {
        List<String> list = params.get(key);
        return (list == null || list.isEmpty()) ? null : list.get(0);
    }

    private static List<String> paramList(Map<String, List<String>> params, String key) {
        List<String> list = params.get(key);
        return list == null ? Collections.emptyList() : list;
    }

    private static int paramInt(Map<String, List<String>> params, String key, int defaultValue) {
        String s = emptyToNull(param(params, key));
        if (s == null) return defaultValue;
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valore intero non valido per '" + key + "': " + s);
        }
    }

    private static double paramDouble(Map<String, List<String>> params, String key, double defaultValue) {
        String s = emptyToNull(param(params, key));
        if (s == null) return defaultValue;
        try {
            return Double.parseDouble(s.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valore numerico non valido per '" + key + "': " + s);
        }
    }

    private static boolean paramBool(Map<String, List<String>> params, String key, boolean defaultValue) {
        String s = emptyToNull(param(params, key));
        return s == null ? defaultValue : Boolean.parseBoolean(s);
    }

    private static List<Posto> parsePosti(Map<String, List<String>> params) {
        List<Posto> posti = new ArrayList<>();
        for (String raw : paramList(params, "posto")) {
            String[] parti = raw.split(":", 3);
            if (parti.length < 3) {
                throw new IllegalArgumentException("Formato posto non valido: " + raw);
            }
            try {
                posti.add(new Posto(Integer.parseInt(parti[0].trim()), parti[1].trim(), parti[2].trim()));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Numero posto non valido: " + parti[0]);
            }
        }
        return posti;
    }

    private static Viaggiatore requireViaggiatore(EtnaLink etnaLink) {
        if (!(etnaLink.getCurrentUser() instanceof Viaggiatore)) {
            throw new SecurityException("Operazione riservata ai viaggiatori autenticati.");
        }
        return (Viaggiatore) etnaLink.getCurrentUser();
    }

    private static Amministratore requireAdmin(EtnaLink etnaLink) {
        if (!(etnaLink.getCurrentUser() instanceof Amministratore)) {
            throw new SecurityException("Operazione riservata all'Amministratore.");
        }
        return (Amministratore) etnaLink.getCurrentUser();
    }

    private static Ispettore requireIspettore(EtnaLink etnaLink) {
        if (!(etnaLink.getCurrentUser() instanceof Ispettore)) {
            throw new SecurityException("Operazione riservata all'Ispettore di bordo.");
        }
        return (Ispettore) etnaLink.getCurrentUser();
    }

    private static Posto findPostoCorsa(Corsa corsa, int numeroPosto) {
        if (numeroPosto <= 0) return null;
        Posto p = corsa.getPosto(numeroPosto);
        if (p != null) return p;
        if (corsa.getAutobus() != null) {
            for (Posto c : corsa.getAutobus().getMappaPosti()) {
                if (c.getNumero() == numeroPosto) return c;
            }
        }
        return null;
    }

    private static LocalDate parseDate(String s, String label) {
        if (s == null || s.trim().isEmpty()) throw new IllegalArgumentException(label + " obbligatoria.");
        try { return LocalDate.parse(s.trim()); } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(label + " non valida (YYYY-MM-DD).");
        }
    }

    private static LocalTime parseTime(String s, String label) {
        if (s == null || s.trim().isEmpty()) throw new IllegalArgumentException(label + " obbligatoria.");
        try { return LocalTime.parse(s.trim()); } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(label + " non valida (HH:MM).");
        }
    }

    private static LocalDateTime parseDateTime(String s, String label) {
        if (s == null || s.trim().isEmpty()) throw new IllegalArgumentException(label + " obbligatoria.");
        try { return LocalDateTime.parse(s.trim()); } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(label + " non valida (YYYY-MM-DDTHH:MM).");
        }
    }

    private static String emptyToNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }
}
