package com.etnalink.dominio;

import com.etnalink.observer.IOsservatoreNotifiche;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

/**
 * Specializzazione di Utente che modella il cliente del servizio di trasporto,
 * destinatario di riduzioni tariffarie, titoli di abbonamento e notifiche di corsa/linea.
 */
public class Viaggiatore extends Utente implements IOsservatoreNotifiche {

    private LocalDate dataNascita;
    private List<Agevolazione> agevolazioni = new ArrayList<>();
    private Abbonamento abbonamentoAttivo;
    private List<Prenotazione> prenotazioni = new ArrayList<>();
    private List<Notifica> notifiche = new ArrayList<>();
    private List<VoucherIndennizzo> vouchers = new ArrayList<>();

    public Viaggiatore(String nome, String cognome, String email, String password,
                       String codiceFiscale, LocalDate dataNascita) {
        super(nome, cognome, email, password, codiceFiscale);
        this.dataNascita = dataNascita;
    }

    public void aggiungiVoucher(VoucherIndennizzo voucher) {
        if (voucher != null && !vouchers.contains(voucher)) {
            vouchers.add(voucher);
        }
    }

    public double getCreditoTotaleVoucher() {
        double tot = vouchers.stream().mapToDouble(VoucherIndennizzo::getImporto).sum();
        return Math.round(tot * 100.0) / 100.0;
    }

    public List<VoucherIndennizzo> getVouchers() {
        return vouchers;
    }

    public void setVouchers(List<VoucherIndennizzo> vouchers) {
        this.vouchers = vouchers;
    }

    @Override
    public void riceviNotifica(Notifica notifica) {
        if (notifica != null) {
            notifiche.add(notifica);
        }
    }

    public void aggiungiAgevolazione(Agevolazione a) {
        if (a != null && !agevolazioni.contains(a)) {
            agevolazioni.add(a);
        }
    }

    /**
     * Determina dinamicamente la massima percentuale di sconto applicabile al viaggiatore
     * alla data di riferimento specificata, considerando le agevolazioni per età (Under 12: 50%,
     * Over 65: 30%), lo sconto compleanno (20%) e le eventuali agevolazioni permanenti registrate (RD3).
     */
    public double getScontoMassimoAgevolazioni(LocalDate dataRiferimento) {
        double maxSconto = 0.0;

        if (dataNascita != null && dataRiferimento != null) {
            int eta = Period.between(dataNascita, dataRiferimento).getYears();
            if (eta < 12) {
                maxSconto = Math.max(maxSconto, 0.50);
            } else if (eta >= 65) {
                maxSconto = Math.max(maxSconto, 0.30);
            }

            // Regola sconto giorno del compleanno
            if (dataNascita.getMonth() == dataRiferimento.getMonth() &&
                dataNascita.getDayOfMonth() == dataRiferimento.getDayOfMonth()) {
                maxSconto = Math.max(maxSconto, 0.20);
            }
        }

        for (Agevolazione a : agevolazioni) {
            if (a.getPercentualeSconto() > maxSconto) {
                maxSconto = a.getPercentualeSconto();
            }
        }

        return maxSconto;
    }

    public LocalDate getDataNascita() {
        return dataNascita;
    }

    public void setDataNascita(LocalDate dataNascita) {
        this.dataNascita = dataNascita;
    }

    public List<Agevolazione> getAgevolazioni() {
        return agevolazioni;
    }

    public void setAgevolazioni(List<Agevolazione> agevolazioni) {
        this.agevolazioni = agevolazioni;
    }

    public Abbonamento getAbbonamentoAttivo() {
        return abbonamentoAttivo;
    }

    public void setAbbonamentoAttivo(Abbonamento abbonamentoAttivo) {
        this.abbonamentoAttivo = abbonamentoAttivo;
    }

    public List<Prenotazione> getPrenotazioni() {
        return prenotazioni;
    }

    public void setPrenotazioni(List<Prenotazione> prenotazioni) {
        this.prenotazioni = prenotazioni;
    }

    public void aggiungiPrenotazione(Prenotazione prenotazione) {
        if (prenotazione != null && !prenotazioni.contains(prenotazione)) {
            prenotazioni.add(prenotazione);
        }
    }

    public boolean haAbbonamentoAttivoSuLinea(String codiceLinea, LocalDate dataRiferimento) {
        if (abbonamentoAttivo == null || codiceLinea == null) {
            return false;
        }
        return abbonamentoAttivo.isAttivo(dataRiferimento) && abbonamentoAttivo.haCodiceLinea(codiceLinea);
    }

    public boolean haPrenotazioneAttivaSuLinea(String codiceLinea) {
        if (codiceLinea == null) {
            return false;
        }
        return prenotazioni.stream()
                .anyMatch(p -> p.haCodiceLinea(codiceLinea) && p.isAttiva());
    }

    public String getCodiceAbbonamentoAttivo() {
        return abbonamentoAttivo != null ? abbonamentoAttivo.getCodice() : null;
    }

    public int getNumeroAgevolazioni() {
        return agevolazioni.size();
    }

    public int getNumeroNotifiche() {
        return notifiche.size();
    }

    public boolean haNotifiche() {
        return !notifiche.isEmpty();
    }

    public List<Notifica> getNotifiche() {
        return notifiche;
    }

    public void setNotifiche(List<Notifica> notifiche) {
        this.notifiche = notifiche;
    }
}
