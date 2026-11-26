package com.etnalink.controller;

import com.etnalink.dominio.Autobus;
import com.etnalink.dominio.CatalogoAziendale;
import com.etnalink.dominio.Corsa;
import com.etnalink.dominio.Posto;

import java.util.List;

/**
 * Controller dedicato alla gestione del caso d'uso UC7 (Gestione della Flotta).
 * Applica GRASP Creator per la validazione e istanziazione controllata dei veicoli.
 */
public class GestioneFlottaController {

    private final CatalogoAziendale catalogo;

    public GestioneFlottaController(CatalogoAziendale catalogo) {
        this.catalogo = catalogo;
    }

    public List<Autobus> getFlotta() {
        return catalogo.getAutobus();
    }

    public Autobus aggiungiAutobus(String targa, String tipologia, int capienza, List<Posto> mappaPosti) {
        if (catalogo.trovaAutobus(targa) != null) {
            throw new IllegalArgumentException("Autobus con targa " + targa + " già presente nella flotta aziendale.");
        }

        Autobus autobus = creaAutobusValidato(targa, tipologia, capienza, mappaPosti);
        catalogo.addAutobus(autobus);
        return autobus;
    }

    public Autobus modificaAutobus(String targa, String nuovaTipologia, int nuovaCapienza, List<Posto> nuovaMappaPosti) {
        Autobus esistente = catalogo.trovaAutobus(targa);
        if (esistente == null) {
            throw new IllegalArgumentException("Autobus con targa " + targa + " non trovato nella flotta.");
        }

        Autobus validato = creaAutobusValidato(targa, nuovaTipologia, nuovaCapienza, nuovaMappaPosti);

        for (Corsa c : catalogo.getCorse()) {
            if (c.isAttiva() && c.impiegaAutobus(esistente)) {
                long prenotazioniAttive = c.getPrenotazioni().stream()
                        .filter(p -> !p.isAnnullata())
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
        Autobus esistente = catalogo.trovaAutobus(targa);
        if (esistente == null) {
            throw new IllegalArgumentException("Autobus con targa " + targa + " non trovato nella flotta.");
        }

        for (Corsa c : catalogo.getCorse()) {
            if (c.isAttiva() && c.impiegaAutobus(esistente)) {
                throw new IllegalStateException("Impossibile rimuovere il veicolo " + targa +
                        ": risulta assegnato a corse programmate attive.");
            }
        }

        return catalogo.rimuoviAutobus(esistente);
    }

    /**
     * GRASP Creator: valida i vincoli di dominio (UC7, RD2) e istanzia l'Autobus con la sua mappa posti.
     */
    private Autobus creaAutobusValidato(String targa, String tipologia, int capienza, List<Posto> mappaPosti) {
        if (targa == null || !targa.trim().toUpperCase().matches("^[A-Z0-9]{5,10}$")) {
            throw new IllegalArgumentException("Targa autobus non valida.");
        }
        if (tipologia == null) {
            throw new IllegalArgumentException("Tipologia autobus non specificata.");
        }
        String tipoNorm = tipologia.trim().toUpperCase();
        if (!"STANDARD".equals(tipoNorm) && !"VIP".equals(tipoNorm)) {
            throw new IllegalArgumentException("Tipologia autobus non riconosciuta: " + tipologia + ". Valori ammessi: STANDARD, VIP.");
        }
        if (capienza <= 0) {
            throw new IllegalArgumentException("La capienza dell'autobus deve essere maggiore di zero.");
        }
        if (mappaPosti == null || mappaPosti.size() != capienza) {
            throw new IllegalArgumentException("La mappa dei posti deve contenere esattamente " + capienza + " sedili.");
        }

        if ("VIP".equals(tipoNorm)) {
            boolean haPostiPremium = mappaPosti.stream()
                    .anyMatch(p -> p != null && "PREMIUM".equalsIgnoreCase(p.getTipologia()));
            if (!haPostiPremium) {
                throw new IllegalArgumentException("Un autobus di tipologia VIP deve includere almeno un posto PREMIUM nella mappa dei posti.");
            }
        }

        Autobus autobus = new Autobus(targa.trim().toUpperCase(), tipoNorm, capienza);
        for (Posto p : mappaPosti) {
            if (p == null || p.getNumero() <= 0) {
                throw new IllegalArgumentException("Posto non valido nella mappa del veicolo.");
            }
            autobus.aggiungiPosto(new Posto(p));
        }
        return autobus;
    }
}
