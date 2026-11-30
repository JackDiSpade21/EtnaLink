package com.etnalink.web;

import com.etnalink.controller.EtnaLink;
import com.etnalink.documentazione.AnteprimaDocumento;
import com.etnalink.documentazione.DocumentoLinea;
import com.etnalink.documentazione.ElementoDocumentazione;
import com.etnalink.dominio.Abbonamento;
import com.etnalink.dominio.Agevolazione;
import com.etnalink.dominio.Amministratore;
import com.etnalink.dominio.Autista;
import com.etnalink.dominio.Autobus;
import com.etnalink.dominio.Corsa;
import com.etnalink.dominio.FasciaDisponibilita;
import com.etnalink.dominio.FattoreTerritoriale;
import com.etnalink.dominio.Ispettore;
import com.etnalink.dominio.Linea;
import com.etnalink.dominio.Notifica;
import com.etnalink.dominio.PoliticaAbbonamento;
import com.etnalink.dominio.Posto;
import com.etnalink.dominio.Prenotazione;
import com.etnalink.dominio.RichiestaOnDemand;
import com.etnalink.dominio.Tratta;
import com.etnalink.dominio.Utente;
import com.etnalink.dominio.Viaggiatore;
import com.etnalink.dominio.VoucherIndennizzo;
import com.etnalink.generator.ClockProvider;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Converte gli oggetti del dominio EtnaLink in Map/List pronte per il serializzatore json.
 */
final class WebMapper {

    private WebMapper() {
    }

    static Map<String, Object> mapOf(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            m.put(String.valueOf(kv[i]), kv[i + 1]);
        }
        return m;
    }

    static Map<String, Object> buildState(EtnaLink etnaLink) {
        Map<String, Object> state = new LinkedHashMap<>();
        state.put("today", ClockProvider.getInstance().today().toString());
        state.put("now", ClockProvider.getInstance().now().toString());
        state.put("currentUser", serializeCurrentUser(etnaLink.getCurrentUser()));

        List<Map<String, Object>> linee = new ArrayList<>();
        for (Linea l : etnaLink.getLinee()) {
            linee.add(serializeLinea(l));
        }
        state.put("linee", linee);

        List<Map<String, Object>> politiche = new ArrayList<>();
        for (PoliticaAbbonamento p : etnaLink.getPoliticheAbbonamento()) {
            politiche.add(serializePolitica(p));
        }
        state.put("politiche", politiche);

        List<Map<String, Object>> bus = new ArrayList<>();
        for (Autobus b : etnaLink.getAutobus()) {
            bus.add(serializeAutobus(b));
        }
        state.put("autobus", bus);

        List<Map<String, Object>> autisti = new ArrayList<>();
        for (Autista a : etnaLink.getAutisti()) {
            autisti.add(serializeAutista(a));
        }
        state.put("autisti", autisti);

        List<Map<String, Object>> corse = new ArrayList<>();
        for (Corsa c : etnaLink.getCorse()) {
            corse.add(serializeCorsa(c));
        }
        state.put("corse", corse);

        List<Map<String, Object>> onDemand = new ArrayList<>();
        for (RichiestaOnDemand r : etnaLink.getRichiesteOnDemand()) {
            onDemand.add(serializeRichiestaOnDemand(r));
        }
        state.put("richiesteOnDemand", onDemand);

        return state;
    }

    static Map<String, Object> serializeCurrentUser(Utente u) {
        if (u == null) {
            return null;
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("nome", u.getNome());
        m.put("cognome", u.getCognome());
        m.put("email", u.getEmail());
        m.put("codiceFiscale", u.getCodiceFiscale());

        if (u instanceof Amministratore) {
            m.put("ruolo", "AMMINISTRATORE");
        } else if (u instanceof Ispettore) {
            m.put("ruolo", "ISPETTORE");
            m.put("matricola", ((Ispettore) u).getMatricolaServizio());
        } else if (u instanceof Autista) {
            m.put("ruolo", "AUTISTA");
            m.put("stipendioFisso", ((Autista) u).getStipendioFisso());
        } else if (u instanceof Viaggiatore) {
            Viaggiatore v = (Viaggiatore) u;
            m.put("ruolo", "VIAGGIATORE");
            m.put("dataNascita", v.getDataNascita() != null ? v.getDataNascita().toString() : null);

            List<Map<String, Object>> agev = new ArrayList<>();
            for (Agevolazione ag : v.getAgevolazioni()) {
                agev.add(mapOf(
                        "nome", ag.getTipo(),
                        "descrizione", ag.getDescrizione(),
                        "percentualeSconto", ag.getPercentualeSconto()
                ));
            }
            m.put("agevolazioni", agev);
            m.put("scontoMassimoOggi", v.getScontoMassimoAgevolazioni(ClockProvider.getInstance().today()));

            if (v.getAbbonamentoAttivo() != null) {
                Abbonamento a = v.getAbbonamentoAttivo();
                Map<String, Object> abb = new LinkedHashMap<>();
                abb.put("codice", a.getCodice());
                abb.put("codiceLinea", a.getLinea() != null ? a.getLinea().getCodice() : null);
                abb.put("nomeLinea", a.getLinea() != null ? a.getLinea().getNome() : null);
                abb.put("durata", a.getPolitica() != null ? a.getPolitica().getDurata() : null);
                abb.put("includePostiPremium", a.getPolitica() != null && a.getPolitica().isIncludePostiPremium());
                abb.put("dataInizio", a.getDataInizio() != null ? a.getDataInizio().toString() : null);
                abb.put("dataScadenza", a.getDataScadenza() != null ? a.getDataScadenza().toString() : null);
                abb.put("prezzoPagato", a.getPrezzoPagato());
                abb.put("attivo", a.isAttivo(ClockProvider.getInstance().today()));
                m.put("abbonamentoAttivo", abb);
            } else {
                m.put("abbonamentoAttivo", null);
            }

            List<Map<String, Object>> pren = new ArrayList<>();
            for (Prenotazione p : v.getPrenotazioni()) {
                pren.add(serializePrenotazione(p));
            }
            m.put("prenotazioni", pren);

            List<Map<String, Object>> notif = new ArrayList<>();
            for (Notifica n : v.getNotifiche()) {
                notif.add(mapOf(
                        "oggetto", n.getOggetto(),
                        "messaggio", n.getMessaggio(),
                        "dataOra", n.getDataOra() != null ? n.getDataOra().toString() : null
                ));
            }
            m.put("notifiche", notif);

            List<Map<String, Object>> vch = new ArrayList<>();
            for (VoucherIndennizzo vo : v.getVouchers()) {
                vch.add(mapOf(
                        "codice", vo.getCodice(),
                        "importo", vo.getImporto(),
                        "minutiRitardo", vo.getMinutiRitardo(),
                        "dataEmissione", vo.getDataEmissione() != null ? vo.getDataEmissione().toString() : null,
                        "codicePrenotazione", vo.getPrenotazioneOrigine() != null ? vo.getPrenotazioneOrigine().getCodice() : null
                ));
            }
            m.put("vouchers", vch);
            m.put("creditoTotaleVoucher", v.getCreditoTotaleVoucher());
        }
        return m;
    }

    static Map<String, Object> serializeLinea(Linea l) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("codice", l.getCodice());
        m.put("nome", l.getNome());
        m.put("tipologia", l.getTipologia());
        m.put("stato", l.getStato());

        List<Map<String, Object>> tratte = new ArrayList<>();
        for (Tratta t : l.getTratte()) {
            List<Map<String, Object>> fattori = new ArrayList<>();
            for (FattoreTerritoriale f : t.getFattoriTerritoriali()) {
                fattori.add(mapOf("nome", f.getNome(), "coefficienteMaggiorazione", f.getCoefficienteMaggiorazione()));
            }
            tratte.add(mapOf(
                    "partenza", t.getPartenza(),
                    "destinazione", t.getDestinazione(),
                    "chilometri", t.getChilometri(),
                    "prezzoEuroKm", t.getPrezzoEuroKm(),
                    "prezzoBase", t.calcolaPrezzoBase(),
                    "fattoriTerritoriali", fattori
            ));
        }
        m.put("tratte", tratte);

        List<Map<String, Object>> avvisi = new ArrayList<>();
        for (Notifica n : l.getAvvisiAmministrativi()) {
            avvisi.add(mapOf(
                    "oggetto", n.getOggetto(),
                    "messaggio", n.getMessaggio(),
                    "dataOra", n.getDataOra() != null ? n.getDataOra().toString() : null
            ));
        }
        m.put("avvisiAmministrativi", avvisi);
        return m;
    }

    static Map<String, Object> serializePolitica(PoliticaAbbonamento p) {
        return mapOf(
                "codice", p.getCodice(),
                "codiceLinea", p.getCodiceLinea(),
                "durata", p.getDurata(),
                "prezzoListino", p.getPrezzoListino(),
                "includePostiPremium", p.isIncludePostiPremium(),
                "maxCorseGiornaliere", p.getMaxCorseGiornaliere(),
                "minutiAttesa", p.getMinutiAttesa()
        );
    }

    static Map<String, Object> serializeAutobus(Autobus b) {
        List<Map<String, Object>> posti = new ArrayList<>();
        for (Posto p : b.getMappaPosti()) {
            posti.add(mapOf(
                    "numero", p.getNumero(),
                    "tipologia", p.getTipologia(),
                    "caratteristica", p.getCaratteristica()
            ));
        }
        return mapOf(
                "targa", b.getTarga(),
                "tipologia", b.getTipologia(),
                "capienza", b.getCapienza(),
                "mappaPosti", posti
        );
    }

    static Map<String, Object> serializeAutista(Autista a) {
        List<Map<String, Object>> fasce = new ArrayList<>();
        for (FasciaDisponibilita f : a.getFasceDisponibilita()) {
            fasce.add(mapOf(
                    "data", f.getData() != null ? f.getData().toString() : null,
                    "oraInizio", f.getOraInizio() != null ? f.getOraInizio().toString() : null,
                    "oraFine", f.getOraFine() != null ? f.getOraFine().toString() : null,
                    "tipo", f.getTipo()
            ));
        }
        return mapOf(
                "nome", a.getNome(),
                "cognome", a.getCognome(),
                "codiceFiscale", a.getCodiceFiscale(),
                "stipendioFisso", a.getStipendioFisso(),
                "fasceDisponibilita", fasce
        );
    }

    static Map<String, Object> serializeCorsa(Corsa c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("codice", c.getCodice());
        m.put("tipologia", c.getTipologia());
        m.put("cadenza", c.getCadenza());
        m.put("dataOraPartenza", c.getDataOraPartenza() != null ? c.getDataOraPartenza().toString() : null);
        m.put("dataOraArrivoPrevisto", c.getDataOraArrivoPrevisto() != null ? c.getDataOraArrivoPrevisto().toString() : null);
        m.put("dataOraArrivoEffettivo", c.getDataOraArrivoEffettivo() != null ? c.getDataOraArrivoEffettivo().toString() : null);
        m.put("minutiRitardo", c.getMinutiRitardo());
        m.put("terminePrenotazione", c.getTerminePrenotazione() != null ? c.getTerminePrenotazione().toString() : null);
        m.put("stato", c.getStato());
        m.put("codiceLinea", c.getLinea() != null ? c.getLinea().getCodice() : null);
        m.put("nomeLinea", c.getLinea() != null ? c.getLinea().getNome() : null);
        m.put("tipologiaLinea", c.getLinea() != null ? c.getLinea().getTipologia() : null);
        m.put("targaAutobus", c.getAutobus() != null ? c.getAutobus().getTarga() : null);
        m.put("tipologiaAutobus", c.getAutobus() != null ? c.getAutobus().getTipologia() : null);
        m.put("capienzaAutobus", c.getAutobus() != null ? c.getAutobus().getCapienza() : 0);
        m.put("cfAutista", c.getAutista() != null ? c.getAutista().getCodiceFiscale() : null);
        m.put("nomeAutista", c.getAutista() != null ? (c.getAutista().getNome() + " " + c.getAutista().getCognome()) : null);
        m.put("postiLiberiCount", c.getPostiDisponibili().size());
        m.put("mappaPostiStato", serializeMappaPostiCorsa(c));

        List<Map<String, Object>> pren = new ArrayList<>();
        for (Prenotazione p : c.getPrenotazioni()) {
            pren.add(serializePrenotazione(p));
        }
        m.put("prenotazioni", pren);
        return m;
    }

    static List<Map<String, Object>> serializeMappaPostiCorsa(Corsa c) {
        List<Posto> tuttiPosti = new ArrayList<>();
        if (c.getAutobus() != null && !c.getAutobus().getMappaPosti().isEmpty()) {
            tuttiPosti.addAll(c.getAutobus().getMappaPosti());
        } else {
            tuttiPosti.addAll(c.getPostiDisponibili());
        }
        tuttiPosti.sort(Comparator.comparingInt(Posto::getNumero));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Posto posto : tuttiPosti) {
            boolean libero = c.isPostoLibero(posto.getNumero());
            Prenotazione attiva = null;
            Prenotazione annullata = null;
            for (Prenotazione p : c.getPrenotazioni()) {
                if (p.getPosto() != null && p.getPosto().getNumero() == posto.getNumero()) {
                    if (!"ANNULLATA".equalsIgnoreCase(p.getStato())) {
                        attiva = p;
                    } else {
                        annullata = p;
                    }
                }
            }

            Map<String, Object> dto = new LinkedHashMap<>();
            dto.put("numero", posto.getNumero());
            dto.put("tipologia", posto.getTipologia());
            dto.put("caratteristica", posto.getCaratteristica());
            dto.put("libero", libero);

            Prenotazione ref = attiva != null ? attiva : annullata;
            if (attiva != null) {
                dto.put("statoPosto", attiva.getStato());
            } else if (annullata != null) {
                dto.put("statoPosto", "ANNULLATA");
            } else {
                dto.put("statoPosto", libero ? "LIBERO" : "OCCUPATO");
            }

            if (ref != null) {
                dto.put("codicePrenotazione", ref.getCodice());
                dto.put("modalita", ref.getModalita());
                dto.put("importoPagato", ref.getImportoPagato());
                if (ref.getViaggiatore() != null) {
                    Viaggiatore v = ref.getViaggiatore();
                    dto.put("viaggiatoreNome", v.getNome() + " " + v.getCognome());
                    List<String> agev = new ArrayList<>();
                    for (Agevolazione ag : v.getAgevolazioni()) {
                        agev.add(ag.getTipo());
                    }
                    dto.put("agevolazioni", agev);
                } else {
                    dto.put("viaggiatoreNome", "Ospite");
                    dto.put("agevolazioni", List.of());
                }
            } else {
                dto.put("codicePrenotazione", null);
                dto.put("viaggiatoreNome", null);
                dto.put("modalita", null);
                dto.put("agevolazioni", List.of());
            }
            result.add(dto);
        }
        return result;
    }

    static Map<String, Object> serializePrenotazione(Prenotazione p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("codice", p.getCodice());
        m.put("modalita", p.getModalita());
        m.put("importoPagato", p.getImportoPagato());
        m.put("dataOraEmissione", p.getDataOraEmissione() != null ? p.getDataOraEmissione().toString() : null);
        m.put("stato", p.getStato());
        m.put("codiceCorsa", p.getCorsa() != null ? p.getCorsa().getCodice() : null);
        m.put("statoCorsa", p.getCorsa() != null ? p.getCorsa().getStato() : null);
        m.put("codiceLinea", (p.getCorsa() != null && p.getCorsa().getLinea() != null)
                ? p.getCorsa().getLinea().getCodice() : null);
        m.put("dataOraPartenza", (p.getCorsa() != null && p.getCorsa().getDataOraPartenza() != null)
                ? p.getCorsa().getDataOraPartenza().toString() : null);
        m.put("partenza", p.getTratta() != null ? p.getTratta().getPartenza() : null);
        m.put("destinazione", p.getTratta() != null ? p.getTratta().getDestinazione() : null);
        m.put("numeroPosto", p.getPosto() != null ? p.getPosto().getNumero() : 0);
        m.put("tipologiaPosto", p.getPosto() != null ? p.getPosto().getTipologia() : null);
        m.put("viaggiatore", p.getViaggiatore() != null
                ? (p.getViaggiatore().getNome() + " " + p.getViaggiatore().getCognome())
                : "Ospite");
        if (p.getViaggiatore() != null) {
            List<String> agev = new ArrayList<>();
            for (Agevolazione ag : p.getViaggiatore().getAgevolazioni()) {
                agev.add(ag.getTipo());
            }
            m.put("agevolazioni", agev);
        } else {
            m.put("agevolazioni", List.of());
        }
        return m;
    }

    static Map<String, Object> serializeRichiestaOnDemand(RichiestaOnDemand r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("codice", r.getCodice());
        m.put("stato", r.getStato());
        m.put("tipologiaMezzo", r.getTipologiaMezzo());
        m.put("numeroPartecipanti", r.getNumeroPartecipanti());
        m.put("dataOraPartenza", r.getDataOraPartenza() != null ? r.getDataOraPartenza().toString() : null);
        m.put("dataOraArrivo", r.getDataOraArrivo() != null ? r.getDataOraArrivo().toString() : null);
        m.put("codiceLinea", r.getLineaRiferimento() != null ? r.getLineaRiferimento().getCodice() : null);
        m.put("viaggiatoreEmail", r.getViaggiatoreRichiedente() != null ? r.getViaggiatoreRichiedente().getEmail() : null);
        m.put("viaggiatoreNome", r.getViaggiatoreRichiedente() != null
                ? (r.getViaggiatoreRichiedente().getNome() + " " + r.getViaggiatoreRichiedente().getCognome())
                : null);
        m.put("cfAutistaAssegnato", r.getAutistaAssegnato() != null ? r.getAutistaAssegnato().getCodiceFiscale() : null);
        m.put("nomeAutistaAssegnato", r.getAutistaAssegnato() != null
                ? (r.getAutistaAssegnato().getNome() + " " + r.getAutistaAssegnato().getCognome())
                : null);
        m.put("motivazioneRifiuto", r.getMotivazioneRifiuto());
        List<String> trDesc = new ArrayList<>();
        for (Tratta t : r.getTratteRichieste()) {
            trDesc.add(t.getPartenza() + " -> " + t.getDestinazione());
        }
        m.put("tratte", trDesc);
        return m;
    }

    static Map<String, Object> serializeElementoDoc(ElementoDocumentazione elem) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", elem.getId());
        m.put("nome", elem.getNome());
        m.put("descrizione", elem.getDescrizione());
        m.put("pathRelativo", elem.getPathRelativo());
        m.put("isCartella", elem.isCartella());
        m.put("dimensioneBytes", elem.getDimensioneBytes());
        m.put("codiceLinea", elem.getCodiceLinea());
        if (elem instanceof DocumentoLinea) {
            DocumentoLinea doc = (DocumentoLinea) elem;
            m.put("tipo", doc.getTipo() != null ? doc.getTipo().name() : null);
            m.put("mimeType", doc.getMimeType());
        } else {
            m.put("tipo", "CARTELLA");
            List<Map<String, Object>> figli = new ArrayList<>();
            for (ElementoDocumentazione child : elem.elenca()) {
                figli.add(serializeElementoDoc(child));
            }
            m.put("elementi", figli);
        }
        return m;
    }

    static Map<String, Object> serializeAnteprima(AnteprimaDocumento a) {
        return mapOf(
                "id", a.getId(),
                "nome", a.getNome(),
                "descrizione", a.getDescrizione(),
                "tipo", a.getTipo() != null ? a.getTipo().name() : "CARTELLA",
                "mimeType", a.getMimeType(),
                "testoAnteprima", a.getTestoAnteprima(),
                "dimensioneBytes", a.getDimensioneBytes(),
                "metadatiExtra", a.getMetadatiExtra()
        );
    }
}
