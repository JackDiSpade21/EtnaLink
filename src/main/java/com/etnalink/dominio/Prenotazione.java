package com.etnalink.dominio;

import com.etnalink.state.IStatoPrenotazione;
import com.etnalink.state.PrenotazioneAnnullataState;
import com.etnalink.state.PrenotazioneConvalidataState;
import com.etnalink.state.PrenotazioneIndennizzataState;
import com.etnalink.state.PrenotazioneValidaState;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Titolo di viaggio emesso a fronte di una prenotazione di posto valida su una corsa.
 * Governa il proprio ciclo di vita tramite lo State Pattern (IStatoPrenotazione).
 */
public class Prenotazione {

    private String codice;
    private String modalita; // BIGLIETTO_SINGOLO, ABBONAMENTO
    private double importoPagato;
    private LocalDateTime dataOraEmissione;
    private String stato; // VALIDA, CONVALIDATA, INDENNIZZATA, ANNULLATA
    private IStatoPrenotazione statoObj;
    private Viaggiatore viaggiatore;
    private Corsa corsa;
    private Tratta tratta;
    private Posto posto;
    private Abbonamento abbonamentoUtilizzato;

    public Prenotazione(String codice, String modalita, double importoPagato,
                        LocalDateTime dataOraEmissione, String stato,
                        Viaggiatore viaggiatore, Corsa corsa, Tratta tratta,
                        Posto posto, Abbonamento abbonamentoUtilizzato) {
        this.codice = codice;
        this.modalita = modalita;
        this.importoPagato = importoPagato;
        this.dataOraEmissione = dataOraEmissione;
        this.statoObj = resolveState(stato);
        this.stato = this.statoObj.getNomeStato();
        this.viaggiatore = viaggiatore;
        this.corsa = corsa;
        this.tratta = tratta;
        this.posto = posto;
        this.abbonamentoUtilizzato = abbonamentoUtilizzato;
    }

    private IStatoPrenotazione resolveState(String nomeStato) {
        if (nomeStato == null) {
            return new PrenotazioneValidaState();
        }
        switch (nomeStato.trim().toUpperCase()) {
            case "CONVALIDATA":
                return new PrenotazioneConvalidataState();
            case "INDENNIZZATA":
                return new PrenotazioneIndennizzataState();
            case "ANNULLATA":
                return new PrenotazioneAnnullataState();
            case "VALIDA":
            default:
                return new PrenotazioneValidaState();
        }
    }

    public void convalida(int postoOccupato) {
        this.statoObj.convalida(this, postoOccupato);
    }

    public void erogaIndennizzo(double importoVoucher) {
        this.statoObj.erogaIndennizzo(this, importoVoucher);
    }

    public void annulla() {
        this.statoObj.annulla(this);
    }

    public IStatoPrenotazione getStatoObj() {
        return statoObj;
    }

    public void setStatoObj(IStatoPrenotazione statoObj) {
        this.statoObj = statoObj != null ? statoObj : new PrenotazioneValidaState();
        this.stato = this.statoObj.getNomeStato();
    }

    public void setStato(IStatoPrenotazione nuovoStato) {
        setStatoObj(nuovoStato);
    }

    public String getCodice() {
        return codice;
    }

    public void setCodice(String codice) {
        this.codice = codice;
    }

    public String getModalita() {
        return modalita;
    }

    public void setModalita(String modalita) {
        this.modalita = modalita;
    }

    public double getImportoPagato() {
        return importoPagato;
    }

    public void setImportoPagato(double importoPagato) {
        this.importoPagato = importoPagato;
    }

    public LocalDateTime getDataOraEmissione() {
        return dataOraEmissione;
    }

    public void setDataOraEmissione(LocalDateTime dataOraEmissione) {
        this.dataOraEmissione = dataOraEmissione;
    }

    public String getStato() {
        return stato;
    }

    public boolean isValida() {
        return "VALIDA".equalsIgnoreCase(stato);
    }

    public boolean isAttiva() {
        return "VALIDA".equalsIgnoreCase(stato) || "CONVALIDATA".equalsIgnoreCase(stato);
    }

    public boolean isAnnullata() {
        return "ANNULLATA".equalsIgnoreCase(stato);
    }

    public double getPrezzoBaseTratta() {
        return tratta != null ? tratta.calcolaPrezzoBase() : 0.0;
    }

    public boolean haPosto(int numeroPosto) {
        return posto != null && posto.getNumero() == numeroPosto;
    }

    public int getNumeroPosto() {
        return posto != null ? posto.getNumero() : -1;
    }

    public boolean haTipologiaPosto(String tipologia) {
        return posto != null && tipologia != null && tipologia.equalsIgnoreCase(posto.getTipologia());
    }

    public String getCodiceCorsa() {
        return corsa != null ? corsa.getCodice() : null;
    }

    public LocalDateTime getDataOraPartenzaCorsa() {
        return corsa != null ? corsa.getDataOraPartenza() : null;
    }

    public boolean haCodiceLinea(String codiceLinea) {
        return corsa != null && corsa.haCodiceLinea(codiceLinea);
    }

    public void accreditaVoucherAlViaggiatore(VoucherIndennizzo voucher) {
        if (viaggiatore != null && voucher != null) {
            viaggiatore.aggiungiVoucher(voucher);
        }
    }

    public Viaggiatore getViaggiatore() {
        return viaggiatore;
    }

    public void setViaggiatore(Viaggiatore viaggiatore) {
        this.viaggiatore = viaggiatore;
    }

    public Corsa getCorsa() {
        return corsa;
    }

    public void setCorsa(Corsa corsa) {
        this.corsa = corsa;
    }

    public Tratta getTratta() {
        return tratta;
    }

    public void setTratta(Tratta tratta) {
        this.tratta = tratta;
    }

    public Posto getPosto() {
        return posto;
    }

    public void setPosto(Posto posto) {
        this.posto = posto;
    }

    public Abbonamento getAbbonamentoUtilizzato() {
        return abbonamentoUtilizzato;
    }

    public void setAbbonamentoUtilizzato(Abbonamento abbonamentoUtilizzato) {
        this.abbonamentoUtilizzato = abbonamentoUtilizzato;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Prenotazione)) return false;
        Prenotazione that = (Prenotazione) o;
        return Objects.equals(codice, that.codice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codice);
    }
}
