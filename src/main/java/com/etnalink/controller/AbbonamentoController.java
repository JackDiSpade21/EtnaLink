package com.etnalink.controller;

import com.etnalink.dominio.Abbonamento;
import com.etnalink.dominio.Linea;
import com.etnalink.dominio.PoliticaAbbonamento;
import com.etnalink.dominio.Viaggiatore;
import com.etnalink.generator.ClockProvider;
import com.etnalink.generator.CodiceAbbonamentoGenerator;
import com.etnalink.strategy.CalcoloCostoAbbonamentoStandardStrategy;
import com.etnalink.strategy.ICalcoloCostoAbbonamentoStrategy;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller dedicato alla gestione del caso d'uso UC2 (Sottoscrizione e Rinnovo Abbonamento).
 */
public class AbbonamentoController {

    private final EtnaLink etnaLink;
    private ICalcoloCostoAbbonamentoStrategy calcoloCostoStrategy;

    public AbbonamentoController(EtnaLink etnaLink) {
        this.etnaLink = etnaLink;
        this.calcoloCostoStrategy = new CalcoloCostoAbbonamentoStandardStrategy();
    }

    public void setCalcoloCostoStrategy(ICalcoloCostoAbbonamentoStrategy calcoloCostoStrategy) {
        this.calcoloCostoStrategy = calcoloCostoStrategy;
    }

    public List<PoliticaAbbonamento> getPoliticheAttive() {
        return etnaLink.getPoliticheAbbonamento();
    }

    public Abbonamento sottoscriviAbbonamento(Viaggiatore viaggiatore, String codicePolitica, String codiceLinea) {
        if (viaggiatore == null) {
            throw new IllegalArgumentException("Viaggiatore non valido o non autenticato.");
        }

        Linea linea = etnaLink.trovaLinea(codiceLinea);
        if (linea == null || !"ATTIVA".equalsIgnoreCase(linea.getStato())) {
            throw new IllegalStateException("Sottoscrizione rifiutata: linea non attiva o inesistente (RD6).");
        }

        LocalDate oggi = ClockProvider.getInstance().today();
        if (viaggiatore.getAbbonamentoAttivo() != null &&
            viaggiatore.getAbbonamentoAttivo().getLinea() != null &&
            viaggiatore.getAbbonamentoAttivo().getLinea().getCodice().equals(codiceLinea) &&
            viaggiatore.getAbbonamentoAttivo().isAttivo(oggi)) {
            throw new IllegalStateException("Sottoscrizione rifiutata: abbonamento già attivo per la linea selezionata.");
        }

        PoliticaAbbonamento politica = etnaLink.trovaPoliticaAbbonamento(codicePolitica);
        if (politica == null) {
            throw new IllegalArgumentException("Politica di abbonamento non trovata: " + codicePolitica);
        }

        double prezzoFinale = calcoloCostoStrategy.calcolaCosto(politica, viaggiatore, linea);
        String codice = CodiceAbbonamentoGenerator.getInstance().generateCodice();

        LocalDate dataInizio = oggi;
        LocalDate dataScadenza = politica.calcolaScadenza(dataInizio);

        Abbonamento abbonamento = new Abbonamento(codice, dataInizio, dataScadenza, prezzoFinale, politica, linea);
        viaggiatore.setAbbonamentoAttivo(abbonamento);
        etnaLink.addAbbonamento(abbonamento);
        return abbonamento;
    }

    public Abbonamento rinnovaAbbonamento(String codiceAbbonamento) {
        Abbonamento abbonamento = trovaAbbonamento(codiceAbbonamento);
        if (abbonamento == null) {
            throw new IllegalArgumentException("Abbonamento non trovato: " + codiceAbbonamento);
        }

        if (abbonamento.getLinea() == null || !"ATTIVA".equalsIgnoreCase(abbonamento.getLinea().getStato())) {
            throw new IllegalStateException("Rinnovo rifiutato: la linea associata non è più attiva (RD6).");
        }

        LocalDate oggi = ClockProvider.getInstance().today();
        Viaggiatore titolare = trovaTitolareAbbonamento(abbonamento);
        double quotaRinnovo = calcoloCostoStrategy.calcolaCosto(abbonamento.getPolitica(), titolare, abbonamento.getLinea());
        abbonamento.rinnova(oggi);
        abbonamento.setPrezzoPagato(quotaRinnovo);
        return abbonamento;
    }

    private Viaggiatore trovaTitolareAbbonamento(Abbonamento abbonamento) {
        for (Viaggiatore v : etnaLink.getViaggiatori()) {
            if (abbonamento.equals(v.getAbbonamentoAttivo())) {
                return v;
            }
        }
        return null;
    }

    public Abbonamento trovaAbbonamento(String codiceAbbonamento) {
        if (codiceAbbonamento == null) return null;
        return etnaLink.getAbbonamenti().stream()
                .filter(a -> a.getCodice().equalsIgnoreCase(codiceAbbonamento.trim()))
                .findFirst()
                .orElse(null);
    }
}
