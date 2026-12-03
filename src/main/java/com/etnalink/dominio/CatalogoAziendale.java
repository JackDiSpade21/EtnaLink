package com.etnalink.dominio;

import com.etnalink.generator.ClockProvider;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Contenitore (GRASP Pure Fabrication / Information Expert sui cataloghi)
 * delle entità di dominio di EtnaLink.
 * Separa la gestione dei dati dalla Facade EtnaLink, garantendo
 * comunicazione strettamente unidirezionale dal client verso il sottosistema.
 */
public class CatalogoAziendale {

    private final List<Utente> utenti = new ArrayList<>();
    private final List<Linea> linee = new ArrayList<>();
    private final List<Tratta> tratte = new ArrayList<>();
    private final List<PoliticaAbbonamento> politicheAbbonamento = new ArrayList<>();
    private final List<Autobus> flottaAutobus = new ArrayList<>();
    private final List<Corsa> corse = new ArrayList<>();
    private final List<Abbonamento> abbonamenti = new ArrayList<>();
    private final List<Prenotazione> prenotazioni = new ArrayList<>();
    private final List<RichiestaOnDemand> richiesteOnDemand = new ArrayList<>();

    public void inizializzaDatiDiBase() {
        utenti.clear();
        linee.clear();
        tratte.clear();
        politicheAbbonamento.clear();
        flottaAutobus.clear();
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
        tratte.add(t1);
        tratte.add(t2);
        tratte.add(t12);
        linee.add(l1);

        // Linea Urbana L2 (Catania - Gravina / Canalicchio)
        Linea l2 = new Linea("LIN-02", "Catania - Gravina / Canalicchio", "URBANA", "ATTIVA");
        Tratta tu1 = new Tratta("Catania (Stazione Centrale)", "Canalicchio", 5.0, 0.14);
        Tratta tu2 = new Tratta("Catania (Stazione Centrale)", "Gravina di Catania", 8.5, 0.14);
        tu2.aggiungiFattoreTerritoriale(new FattoreTerritoriale("AREA_URBANA_DENSA", 0.10));
        l2.aggiungiTratta(tu1);
        l2.aggiungiTratta(tu2);
        tratte.add(tu1);
        tratte.add(tu2);
        linee.add(l2);

        // Linea in bozza L3
        Linea l3 = new Linea("LIN-03", "Circumetnea Rapida", "EXTRAURBANA", "BOZZA");
        linee.add(l3);

        // Linea Extraurbana L4 (Catania - Paesi Etnei: Tremestieri, San Giovanni la Punta, Trecastagni, Pedara)
        Linea l4 = new Linea("LIN-04", "Catania - Paesi Etnei", "EXTRAURBANA", "ATTIVA");
        Tratta te1 = new Tratta("Catania", "Tremestieri Etneo", 9.5, 0.15);
        te1.aggiungiFattoreTerritoriale(new FattoreTerritoriale("AREA_URBANA_DENSA", 0.10));

        Tratta te2 = new Tratta("Tremestieri Etneo", "San Giovanni la Punta", 4.0, 0.15);

        Tratta te3 = new Tratta("San Giovanni la Punta", "Trecastagni", 7.0, 0.16);
        te3.aggiungiFattoreTerritoriale(new FattoreTerritoriale("PENDENZA_PEDEMONTANA", 0.10));

        Tratta te4 = new Tratta("Trecastagni", "Pedara", 4.5, 0.16);
        te4.aggiungiFattoreTerritoriale(new FattoreTerritoriale("PENDENZA_PEDEMONTANA", 0.10));

        Tratta te5 = new Tratta("Catania", "Pedara", 18.5, 0.15);
        te5.aggiungiFattoreTerritoriale(new FattoreTerritoriale("PENDENZA_PEDEMONTANA", 0.10));

        l4.aggiungiTratta(te1);
        l4.aggiungiTratta(te2);
        l4.aggiungiTratta(te3);
        l4.aggiungiTratta(te4);
        l4.aggiungiTratta(te5);
        tratte.add(te1);
        tratte.add(te2);
        tratte.add(te3);
        tratte.add(te4);
        tratte.add(te5);
        linee.add(l4);

        // Linea Urbana L5 (Catania - Misterbianco)
        Linea l5 = new Linea("LIN-05", "Catania - Misterbianco", "URBANA", "ATTIVA");
        Tratta tm1 = new Tratta("Catania (Piazza Stesicoro)", "Nesima", 5.5, 0.14);
        tm1.aggiungiFattoreTerritoriale(new FattoreTerritoriale("AREA_URBANA_DENSA", 0.10));

        Tratta tm2 = new Tratta("Catania (Piazza Stesicoro)", "Misterbianco", 10.5, 0.14);
        tm2.aggiungiFattoreTerritoriale(new FattoreTerritoriale("AREA_URBANA_DENSA", 0.10));

        Tratta tm3 = new Tratta("Nesima", "Misterbianco", 5.0, 0.14);

        l5.aggiungiTratta(tm1);
        l5.aggiungiTratta(tm2);
        l5.aggiungiTratta(tm3);
        tratte.add(tm1);
        tratte.add(tm2);
        tratte.add(tm3);
        linee.add(l5);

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

        // Autisti (sottoclassi di Utente) con turni ordinari per 30 giorni da today()
        Autista aut1 = new Autista("Giuseppe", "Verdi", "autista@etnalink.it", "Aut2026!", "VRDGPP75C12C351Y", 1850.0);
        Autista aut2 = new Autista("Carmelo", "Bianchi", "carmelo.bianchi@etnalink.it", "Aut2026!", "BNCCRM82D15C351Z", 1750.0);
        LocalDate today = ClockProvider.getInstance().today();
        for (int i = 0; i <= 30; i++) {
            aut1.aggiungiFasciaDisponibilita(new FasciaDisponibilita(today.plusDays(i), LocalTime.of(6, 0), LocalTime.of(14, 0), "TURNO_ORDINARIO"));
            aut2.aggiungiFasciaDisponibilita(new FasciaDisponibilita(today.plusDays(i), LocalTime.of(14, 0), LocalTime.of(22, 0), "TURNO_ORDINARIO"));
        }
        utenti.add(aut1);
        utenti.add(aut2);

        // Politiche Abbonamento
        PoliticaAbbonamento polMese = new PoliticaAbbonamento("POL-MENS-L1", "LIN-01", "MENSILE", 65.0, true, 4, 0);
        PoliticaAbbonamento polSett = new PoliticaAbbonamento("POL-SETT-L1", "LIN-01", "SETTIMANALE", 22.0, false, 2, 0);
        PoliticaAbbonamento polUrbana = new PoliticaAbbonamento("POL-MENS-URB", "LIN-02", "MENSILE", 35.0, false, 0, 60);
        PoliticaAbbonamento polMeseL4 = new PoliticaAbbonamento("POL-MENS-L4", "LIN-04", "MENSILE", 52.0, true, 4, 0);
        PoliticaAbbonamento polSettL4 = new PoliticaAbbonamento("POL-SETT-L4", "LIN-04", "SETTIMANALE", 18.0, false, 2, 0);
        PoliticaAbbonamento polUrbanaL5 = new PoliticaAbbonamento("POL-MENS-L5", "LIN-05", "MENSILE", 32.0, false, 0, 45);
        politicheAbbonamento.add(polMese);
        politicheAbbonamento.add(polSett);
        politicheAbbonamento.add(polUrbana);
        politicheAbbonamento.add(polMeseL4);
        politicheAbbonamento.add(polSettL4);
        politicheAbbonamento.add(polUrbanaL5);
    }

    public Utente autenticaUtente(String email, String password) {
        if (email == null || password == null) return null;
        for (Utente u : utenti) {
            if (u.getEmail() != null && u.getEmail().equalsIgnoreCase(email.trim())
                    && password.equals(u.getPassword())) {
                return u;
            }
        }
        return null;
    }

    public boolean esisteCodiceFiscale(String codiceFiscale) {
        if (codiceFiscale == null) return false;
        return utenti.stream().anyMatch(u -> u.getCodiceFiscale() != null
                && u.getCodiceFiscale().equalsIgnoreCase(codiceFiscale.trim()));
    }

    public boolean esisteEmail(String email) {
        if (email == null) return false;
        return utenti.stream().anyMatch(u -> u.getEmail() != null
                && u.getEmail().equalsIgnoreCase(email.trim()));
    }

    public void addViaggiatore(Viaggiatore v) {
        if (v != null && !utenti.contains(v)) {
            utenti.add(v);
        }
    }

    public Viaggiatore trovaViaggiatore(String email) {
        if (email == null) return null;
        return utenti.stream()
                .filter(u -> u instanceof Viaggiatore && u.getEmail() != null
                        && u.getEmail().equalsIgnoreCase(email.trim()))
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

    public List<Autista> getAutisti() {
        List<Autista> res = new ArrayList<>();
        for (Utente u : utenti) {
            if (u instanceof Autista) {
                res.add((Autista) u);
            }
        }
        return res;
    }

    public Autista trovaAutista(String codiceFiscale) {
        if (codiceFiscale == null) return null;
        return utenti.stream()
                .filter(u -> u instanceof Autista && u.getCodiceFiscale() != null
                        && u.getCodiceFiscale().equalsIgnoreCase(codiceFiscale.trim()))
                .map(u -> (Autista) u)
                .findFirst()
                .orElse(null);
    }

    public void addAutista(Autista a) {
        if (a != null && !utenti.contains(a)) {
            utenti.add(a);
        }
    }

    public boolean rimuoviAutista(Autista a) {
        return utenti.remove(a);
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

    public void addPoliticaAbbonamento(PoliticaAbbonamento p) {
        if (p != null && !politicheAbbonamento.contains(p)) {
            politicheAbbonamento.add(p);
        }
    }

    public boolean rimuoviPoliticaAbbonamento(PoliticaAbbonamento p) {
        return politicheAbbonamento.remove(p);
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

    public void addLinea(Linea l) {
        if (l != null && !linee.contains(l)) {
            linee.add(l);
        }
    }

    public List<Tratta> getTratte() {
        return tratte;
    }

    public void addTratta(Tratta t) {
        if (t != null && !tratte.contains(t)) {
            tratte.add(t);
        }
    }

    public Tratta trovaTratta(String partenza, String destinazione) {
        if (partenza == null || destinazione == null) return null;
        return tratte.stream()
                .filter(t -> t.getPartenza().equalsIgnoreCase(partenza.trim())
                        && t.getDestinazione().equalsIgnoreCase(destinazione.trim()))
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

    public Autobus getPrimoAutobusDisponibile() {
        return flottaAutobus.isEmpty() ? null : flottaAutobus.get(0);
    }

    public void addAutobus(Autobus a) {
        if (a != null && !flottaAutobus.contains(a)) {
            flottaAutobus.add(a);
        }
    }

    public boolean rimuoviAutobus(Autobus a) {
        return flottaAutobus.remove(a);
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

    public boolean isAutobusDisponibileSuCorse(Autobus autobus, java.time.LocalDateTime partenza,
                                               java.time.LocalDateTime arrivo, String codiceCorsaEsclusa) {
        if (autobus == null) return false;
        for (Corsa c : corse) {
            if (codiceCorsaEsclusa != null && c.getCodice().equalsIgnoreCase(codiceCorsaEsclusa)) {
                continue;
            }
            if ("ANNULLATA".equalsIgnoreCase(c.getStato())) {
                continue;
            }
            if (autobus.equals(c.getAutobus())) {
                boolean sovrapposizione = !(arrivo.isBefore(c.getDataOraPartenza()) || arrivo.isEqual(c.getDataOraPartenza())
                        || partenza.isAfter(c.getDataOraArrivoPrevisto()) || partenza.isEqual(c.getDataOraArrivoPrevisto()));
                if (sovrapposizione) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean isAutistaDisponibileSuCorse(Autista autista, java.time.LocalDateTime partenza,
                                               java.time.LocalDateTime arrivo, String codiceCorsaEsclusa) {
        if (autista == null) return false;
        for (Corsa c : corse) {
            if (codiceCorsaEsclusa != null && c.getCodice().equalsIgnoreCase(codiceCorsaEsclusa)) {
                continue;
            }
            if ("ANNULLATA".equalsIgnoreCase(c.getStato())) {
                continue;
            }
            if (autista.equals(c.getAutista())) {
                boolean sovrapposizione = !(arrivo.isBefore(c.getDataOraPartenza()) || arrivo.isEqual(c.getDataOraPartenza())
                        || partenza.isAfter(c.getDataOraArrivoPrevisto()) || partenza.isEqual(c.getDataOraArrivoPrevisto()));
                if (sovrapposizione) {
                    return false;
                }
            }
        }
        return true;
    }
}
