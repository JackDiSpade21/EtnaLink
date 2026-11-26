package com.etnalink.dominio;

import com.etnalink.state.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Rappresenta una richiesta di attivazione di un autobus on-demand per un gruppo di viaggiatori (UC13, RD7).
 * Governa il proprio ciclo di vita tramite lo State Pattern (IStatoRichiestaOnDemand).
 */
public class RichiestaOnDemand {

    private String codice;
    private Viaggiatore viaggiatoreRichiedente;
    private Linea lineaRiferimento;
    private List<Tratta> tratteRichieste = new ArrayList<>();
    private String tipologiaMezzo; // STANDARD, VIP
    private int numeroPartecipanti;
    private LocalDateTime dataOraPartenza;
    private LocalDateTime dataOraArrivo;
    private Autista autistaAssegnato;
    private String stato; // IN_ATTESA, APPROVATA, RIFIUTATA
    private IStatoRichiestaOnDemand statoObj;
    private String motivazioneRifiuto;

    public RichiestaOnDemand(String codice, Viaggiatore viaggiatoreRichiedente, Linea lineaRiferimento,
                             List<Tratta> tratteRichieste, String tipologiaMezzo, int numeroPartecipanti,
                             LocalDateTime dataOraPartenza, LocalDateTime dataOraArrivo, Autista autistaAssegnato) {
        this.codice = codice;
        this.viaggiatoreRichiedente = viaggiatoreRichiedente;
        this.lineaRiferimento = lineaRiferimento;
        if (tratteRichieste != null) {
            this.tratteRichieste.addAll(tratteRichieste);
        }
        this.tipologiaMezzo = tipologiaMezzo;
        this.numeroPartecipanti = numeroPartecipanti;
        this.dataOraPartenza = dataOraPartenza;
        this.dataOraArrivo = dataOraArrivo;
        this.autistaAssegnato = autistaAssegnato;
        setStatoObj(new RichiestaInAttesaState());
    }

    public void approva() {
        statoObj.approva(this);
    }

    public void rifiuta(String motivazione) {
        statoObj.rifiuta(this, motivazione);
    }

    public void setStatoObj(IStatoRichiestaOnDemand nuovoStato) {
        if (nuovoStato != null) {
            this.statoObj = nuovoStato;
            this.stato = nuovoStato.getNomeStato();
        }
    }

    public IStatoRichiestaOnDemand getStatoObj() {
        return statoObj;
    }

    public String getStato() {
        return stato;
    }

    public void setStato(String stato) {
        if ("APPROVATA".equalsIgnoreCase(stato)) {
            setStatoObj(new RichiestaApprovataState());
        } else if ("RIFIUTATA".equalsIgnoreCase(stato)) {
            setStatoObj(new RichiestaRifiutataState());
        } else {
            setStatoObj(new RichiestaInAttesaState());
        }
    }

    public String getCodice() {
        return codice;
    }

    public void setCodice(String codice) {
        this.codice = codice;
    }

    public Viaggiatore getViaggiatoreRichiedente() {
        return viaggiatoreRichiedente;
    }

    public void notificaRichiedente(Notifica notifica) {
        if (viaggiatoreRichiedente != null && notifica != null) {
            viaggiatoreRichiedente.riceviNotifica(notifica);
        }
    }

    public void setViaggiatoreRichiedente(Viaggiatore viaggiatoreRichiedente) {
        this.viaggiatoreRichiedente = viaggiatoreRichiedente;
    }

    public Linea getLineaRiferimento() {
        return lineaRiferimento;
    }

    public void setLineaRiferimento(Linea lineaRiferimento) {
        this.lineaRiferimento = lineaRiferimento;
    }

    public List<Tratta> getTratteRichieste() {
        return tratteRichieste;
    }

    public void setTratteRichieste(List<Tratta> tratteRichieste) {
        this.tratteRichieste = tratteRichieste;
    }

    public String getTipologiaMezzo() {
        return tipologiaMezzo;
    }

    public void setTipologiaMezzo(String tipologiaMezzo) {
        this.tipologiaMezzo = tipologiaMezzo;
    }

    public int getNumeroPartecipanti() {
        return numeroPartecipanti;
    }

    public void setNumeroPartecipanti(int numeroPartecipanti) {
        this.numeroPartecipanti = numeroPartecipanti;
    }

    public LocalDateTime getDataOraPartenza() {
        return dataOraPartenza;
    }

    public void setDataOraPartenza(LocalDateTime dataOraPartenza) {
        this.dataOraPartenza = dataOraPartenza;
    }

    public LocalDateTime getDataOraArrivo() {
        return dataOraArrivo;
    }

    public void setDataOraArrivo(LocalDateTime dataOraArrivo) {
        this.dataOraArrivo = dataOraArrivo;
    }

    public Autista getAutistaAssegnato() {
        return autistaAssegnato;
    }

    public void setAutistaAssegnato(Autista autistaAssegnato) {
        this.autistaAssegnato = autistaAssegnato;
    }

    public String getMotivazioneRifiuto() {
        return motivazioneRifiuto;
    }

    public void setMotivazioneRifiuto(String motivazioneRifiuto) {
        this.motivazioneRifiuto = motivazioneRifiuto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RichiestaOnDemand)) return false;
        RichiestaOnDemand that = (RichiestaOnDemand) o;
        return Objects.equals(codice, that.codice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codice);
    }
}
