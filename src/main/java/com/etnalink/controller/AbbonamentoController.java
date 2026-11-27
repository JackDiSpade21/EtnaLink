package com.etnalink.controller;

import com.etnalink.dominio.Abbonamento;
import com.etnalink.dominio.CatalogoAziendale;
import com.etnalink.dominio.Linea;
import com.etnalink.dominio.PoliticaAbbonamento;
import com.etnalink.dominio.Viaggiatore;
import com.etnalink.generator.ClockProvider;
import com.etnalink.generator.CodiceAbbonamentoGenerator;
import com.etnalink.generator.CodicePoliticaGenerator;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * Controller dedicato alla gestione dei casi d'uso UC2 (Sottoscrizione e Rinnovo Abbonamento)
 * e UC8 (Gestione delle Politiche di Abbonamento da parte dell'Amministratore).
 */
public class AbbonamentoController {

    private static final List<String> DURATE_AMMESSE = Arrays.asList("GIORNALIERO", "SETTIMANALE", "MENSILE");

    private final CatalogoAziendale catalogo;

    public AbbonamentoController(CatalogoAziendale catalogo) {
        this.catalogo = catalogo;
    }

    public List<PoliticaAbbonamento> getPoliticheAttive() {
        return catalogo.getPoliticheAbbonamento();
    }

    public double calcolaCostoAbbonamento(PoliticaAbbonamento politicaAbbonamento, Viaggiatore viaggiatore) {
        return calcolaCostoAbbonamento(politicaAbbonamento, viaggiatore, ClockProvider.getInstance().today());
    }

    public double calcolaCostoAbbonamento(PoliticaAbbonamento politicaAbbonamento, Viaggiatore viaggiatore, LocalDate dataRiferimento) {
        if (politicaAbbonamento == null) {
            throw new IllegalArgumentException("La politica di abbonamento non può essere null.");
        }
        double prezzoBase = politicaAbbonamento.getPrezzoListino();
        double sconto = 0.0;
        if (viaggiatore != null) {
            LocalDate data = dataRiferimento != null ? dataRiferimento : ClockProvider.getInstance().today();
            sconto = viaggiatore.getScontoMassimoAgevolazioni(data);
        }
        double costoFinale = prezzoBase * (1.0 - sconto);
        return Math.round(costoFinale * 100.0) / 100.0;
    }

    public Abbonamento sottoscriviAbbonamento(Viaggiatore viaggiatore, String codicePolitica, String codiceLinea) {
        if (viaggiatore == null) {
            throw new IllegalArgumentException("Viaggiatore non valido o non autenticato.");
        }

        Linea linea = catalogo.trovaLinea(codiceLinea);
        if (linea == null || !linea.isAttiva()) {
            throw new IllegalStateException("Sottoscrizione rifiutata: linea non attiva o inesistente (RD6).");
        }

        LocalDate oggi = ClockProvider.getInstance().today();
        if (viaggiatore.haAbbonamentoAttivoSuLinea(codiceLinea, oggi)) {
            throw new IllegalStateException("Sottoscrizione rifiutata: abbonamento già attivo per la linea selezionata.");
        }

        PoliticaAbbonamento politicaAbbonamento = catalogo.trovaPoliticaAbbonamento(codicePolitica);
        if (politicaAbbonamento == null) {
            throw new IllegalArgumentException("Politica di abbonamento non trovata: " + codicePolitica);
        }
        if (politicaAbbonamento.getCodiceLinea() != null
                && !politicaAbbonamento.getCodiceLinea().equalsIgnoreCase(linea.getCodice())) {
            throw new IllegalArgumentException("La politica " + codicePolitica + " non è associata alla linea " + codiceLinea + ".");
        }

        double prezzoFinale = calcolaCostoAbbonamento(politicaAbbonamento, viaggiatore, oggi);
        String codice = CodiceAbbonamentoGenerator.getInstance().generateCodice();

        LocalDate dataInizio = oggi;
        LocalDate dataScadenza = politicaAbbonamento.calcolaScadenza(dataInizio);

        Abbonamento abbonamento = new Abbonamento(codice, dataInizio, dataScadenza, prezzoFinale, politicaAbbonamento, linea);
        viaggiatore.setAbbonamentoAttivo(abbonamento);
        catalogo.addAbbonamento(abbonamento);
        return abbonamento;
    }

    public Abbonamento rinnovaAbbonamento(String codiceAbbonamento) {
        Abbonamento abbonamento = trovaAbbonamento(codiceAbbonamento);
        if (abbonamento == null) {
            throw new IllegalArgumentException("Abbonamento non trovato: " + codiceAbbonamento);
        }

        if (!abbonamento.isLineaAttiva()) {
            throw new IllegalStateException("Rinnovo rifiutato: la linea associata non è più attiva (RD6).");
        }

        LocalDate oggi = ClockProvider.getInstance().today();
        Viaggiatore titolare = trovaTitolareAbbonamento(abbonamento);
        double quotaRinnovo = calcolaCostoAbbonamento(abbonamento.getPolitica(), titolare, oggi);
        abbonamento.rinnova(oggi);
        abbonamento.setPrezzoPagato(quotaRinnovo);
        return abbonamento;
    }

    private Viaggiatore trovaTitolareAbbonamento(Abbonamento abbonamento) {
        for (Viaggiatore v : catalogo.getViaggiatori()) {
            if (abbonamento.equals(v.getAbbonamentoAttivo())) {
                return v;
            }
        }
        return null;
    }

    public Abbonamento trovaAbbonamento(String codiceAbbonamento) {
        return catalogo.trovaAbbonamento(codiceAbbonamento);
    }

    public PoliticaAbbonamento creaPoliticaAbbonamento(String codiceLinea, String durata,
                                                       double prezzoListino, boolean includePostiPremium,
                                                       int maxCorseGiornaliere, int minutiAttesa) {
        Linea linea = catalogo.trovaLinea(codiceLinea);
        if (linea == null) {
            throw new IllegalArgumentException("Linea non trovata: " + codiceLinea);
        }
        validaParametriPolitica(durata, prezzoListino, maxCorseGiornaliere, minutiAttesa);

        String codicePolitica = CodicePoliticaGenerator.getInstance().generateCodice();
        PoliticaAbbonamento politicaAbbonamento = new PoliticaAbbonamento(codicePolitica, linea.getCodice(),
                durata.trim().toUpperCase(), prezzoListino, includePostiPremium,
                maxCorseGiornaliere, minutiAttesa);
        catalogo.addPoliticaAbbonamento(politicaAbbonamento);
        return politicaAbbonamento;
    }

    public PoliticaAbbonamento modificaPoliticaAbbonamento(String codicePolitica, String nuovaDurata,
                                                           double nuovoPrezzoListino, boolean includePostiPremium,
                                                           int maxCorseGiornaliere, int minutiAttesa) {
        PoliticaAbbonamento politicaAbbonamento = catalogo.trovaPoliticaAbbonamento(codicePolitica);
        if (politicaAbbonamento == null) {
            throw new IllegalArgumentException("Politica di abbonamento non trovata: " + codicePolitica);
        }
        validaParametriPolitica(nuovaDurata, nuovoPrezzoListino, maxCorseGiornaliere, minutiAttesa);

        politicaAbbonamento.setDurata(nuovaDurata.trim().toUpperCase());
        politicaAbbonamento.setPrezzoListino(nuovoPrezzoListino);
        politicaAbbonamento.setIncludePostiPremium(includePostiPremium);
        politicaAbbonamento.setMaxCorseGiornaliere(maxCorseGiornaliere);
        politicaAbbonamento.setMinutiAttesa(minutiAttesa);
        return politicaAbbonamento;
    }

    public boolean eliminaPoliticaAbbonamento(String codicePolitica) {
        PoliticaAbbonamento politicaAbbonamento = catalogo.trovaPoliticaAbbonamento(codicePolitica);
        if (politicaAbbonamento == null) {
            throw new IllegalArgumentException("Politica di abbonamento non trovata: " + codicePolitica);
        }

        LocalDate oggi = ClockProvider.getInstance().today();
        boolean haAbbonamentiAttivi = catalogo.getAbbonamenti().stream()
                .anyMatch(a -> politicaAbbonamento.equals(a.getPolitica()) && a.isAttivo(oggi));
        if (haAbbonamentiAttivi) {
            throw new IllegalStateException("Impossibile eliminare la politica " + codicePolitica +
                    ": esistono abbonamenti attualmente attivi sottoscritti con tale formula.");
        }

        return catalogo.rimuoviPoliticaAbbonamento(politicaAbbonamento);
    }

    private void validaParametriPolitica(String durata, double prezzoListino,
                                         int maxCorseGiornaliere, int minutiAttesa) {
        if (durata == null || !DURATE_AMMESSE.contains(durata.trim().toUpperCase())) {
            throw new IllegalArgumentException("Durata abbonamento non valida: " + durata);
        }
        if (prezzoListino <= 0.0) {
            throw new IllegalArgumentException("Il prezzo di listino deve essere maggiore di zero.");
        }
        if (maxCorseGiornaliere < 0 || minutiAttesa < 0) {
            throw new IllegalArgumentException("I limiti di utilizzo non possono essere negativi.");
        }
    }
}
