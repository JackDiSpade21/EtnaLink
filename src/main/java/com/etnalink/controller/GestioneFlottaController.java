package com.etnalink.controller;

import com.etnalink.dominio.Autobus;
import com.etnalink.dominio.Corsa;
import com.etnalink.dominio.Posto;
import com.etnalink.factory.AutobusFactory;

import java.util.List;

/**
 * Controller applicativo dedicato alla gestione del caso d'uso UC7 (Gestione della Flotta).
 */
public class GestioneFlottaController {

    private final EtnaLink etnaLink;

    public GestioneFlottaController(EtnaLink etnaLink) {
        this.etnaLink = etnaLink;
    }

    public List<Autobus> getFlotta() {
        return etnaLink.getAutobus();
    }

    public Autobus aggiungiAutobus(String targa, String tipologia, int capienza, List<Posto> mappaPosti) {
        if (etnaLink.trovaAutobus(targa) != null) {
            throw new IllegalArgumentException("Autobus con targa " + targa + " già presente nella flotta aziendale.");
        }

        Autobus autobus = AutobusFactory.creaAutobus(targa, tipologia, capienza, mappaPosti);
        etnaLink.addAutobus(autobus);
        return autobus;
    }

    public Autobus modificaAutobus(String targa, String nuovaTipologia, int nuovaCapienza, List<Posto> nuovaMappaPosti) {
        Autobus esistente = etnaLink.trovaAutobus(targa);
        if (esistente == null) {
            throw new IllegalArgumentException("Autobus con targa " + targa + " non trovato nella flotta.");
        }

        Autobus validato = AutobusFactory.creaAutobus(targa, nuovaTipologia, nuovaCapienza, nuovaMappaPosti);

        for (Corsa c : etnaLink.getCorse()) {
            if (("PROGRAMMATA".equalsIgnoreCase(c.getStato()) || "MODIFICATA".equalsIgnoreCase(c.getStato())) &&
                esistente.equals(c.getAutobus())) {
                long prenotazioniAttive = c.getPrenotazioni().stream()
                        .filter(p -> !"ANNULLATA".equalsIgnoreCase(p.getStato()))
                        .count();
                if (nuovaCapienza < prenotazioniAttive) {
                    throw new IllegalStateException("Impossibile ridurre la capienza dell'autobus sotto il numero di prenotazioni già attive.");
                }
            }
        }

        esistente.setTipologia(validato.getTipologia());
        esistente.setCapienza(validato.getCapienza());
        esistente.setMappaPosti(validato.getMappaPosti());
        return esistente;
    }

    public boolean rimuoviAutobus(String targa) {
        Autobus esistente = etnaLink.trovaAutobus(targa);
        if (esistente == null) {
            throw new IllegalArgumentException("Autobus con targa " + targa + " non trovato nella flotta.");
        }

        for (Corsa c : etnaLink.getCorse()) {
            if (("PROGRAMMATA".equalsIgnoreCase(c.getStato()) || "MODIFICATA".equalsIgnoreCase(c.getStato())) &&
                esistente.equals(c.getAutobus())) {
                throw new IllegalStateException("Impossibile rimuovere il veicolo " + targa +
                        ": risulta assegnato a corse programmate attive.");
            }
        }

        return etnaLink.rimuoviAutobus(esistente);
    }
}
