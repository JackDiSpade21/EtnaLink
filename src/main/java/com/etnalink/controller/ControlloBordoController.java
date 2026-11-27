package com.etnalink.controller;

import com.etnalink.dominio.CatalogoAziendale;
import com.etnalink.dominio.Corsa;
import com.etnalink.dominio.Prenotazione;
import com.etnalink.dominio.VoucherIndennizzo;
import com.etnalink.generator.ClockProvider;
import com.etnalink.generator.CodiceVoucherGenerator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller dedicato alla gestione dei casi d'uso operativi di corsa:
 * - UC4: Convalida titolo a bordo (Ispettore)
 * - UC5: Gestione fine corsa ed erogazione voucher di indennizzo (Autista, RD5)
 * - UC12: Comunicazione variazioni operative di corsa (Autista)
 */
public class ControlloBordoController {

    public static final int SOGLIA_MINUTI_TOLLERANZA = 30;
    public static final double TARIFFA_EURO_MINUTO = 0.05;
    public static final double TETTO_MASSIMO_PERCENTUALE = 0.30;

    private final CatalogoAziendale catalogo;

    public ControlloBordoController(CatalogoAziendale catalogo) {
        this.catalogo = catalogo;
    }

    public List<Prenotazione> getPrenotazioniCorsa(String codiceCorsa) {
        Corsa corsa = catalogo.trovaCorsa(codiceCorsa);
        if (corsa == null) {
            throw new IllegalArgumentException("Corsa non trovata: " + codiceCorsa);
        }
        return corsa.getPrenotazioni();
    }

    /**
     * Calcola l'indennizzo proporzionale ai minuti di ritardo (RD5):
     * soglia > 30 minuti, 0.05 euro/minuto, tetto massimo 30% del valore del titolo.
     */
    public double calcolaIndennizzoRitardo(Prenotazione prenotazione, int minutiRitardo) {
        if (prenotazione == null || minutiRitardo <= SOGLIA_MINUTI_TOLLERANZA) {
            return 0.0;
        }

        double baseValore = prenotazione.getImportoPagato();
        if (baseValore <= 0.0) {
            baseValore = prenotazione.getPrezzoBaseTratta();
        }
        if (baseValore <= 0.0) {
            return 0.0;
        }

        double importoProporzionale = minutiRitardo * TARIFFA_EURO_MINUTO;
        double tettoMassimo = baseValore * TETTO_MASSIMO_PERCENTUALE;
        double indennizzo = Math.min(importoProporzionale, tettoMassimo);
        return Math.round(indennizzo * 100.0) / 100.0;
    }

    public Prenotazione convalidaTitoloABordo(String codiceCorsa, String codicePrenotazione,
                                              int postoOccupato, boolean requisitiRiduzioneVerificati) {
        Corsa corsa = catalogo.trovaCorsa(codiceCorsa);
        if (corsa == null || !corsa.isAttiva()) {
            throw new IllegalStateException("Impossibile convalidare: la corsa non esiste o non è attiva.");
        }

        if (codicePrenotazione == null) {
            throw new IllegalArgumentException("Codice prenotazione non specificato.");
        }

        Prenotazione prenotazione = corsa.getPrenotazioneByCodice(codicePrenotazione);
        if (prenotazione == null) {
            throw new IllegalArgumentException("Titolo di viaggio non trovato sulla corsa " + codiceCorsa + ".");
        }

        if (!requisitiRiduzioneVerificati) {
            throw new IllegalStateException("Convalida rifiutata: assenza dei requisiti per la riduzione tariffaria dichiarata.");
        }

        prenotazione.convalida(postoOccupato);
        return prenotazione;
    }

    public List<VoucherIndennizzo> registraFineCorsa(String codiceCorsa, String cfAutista,
                                                     LocalDateTime orarioArrivoEffettivo) {
        Corsa corsa = catalogo.trovaCorsa(codiceCorsa);
        if (corsa == null || !corsa.isAttiva()) {
            throw new IllegalStateException("Impossibile chiudere la corsa: corsa non trovata o non attiva.");
        }

        if (!corsa.isCondottaDa(cfAutista)) {
            throw new IllegalStateException("Operazione non autorizzata: l'autista non è il conducente assegnato alla corsa.");
        }

        int minutiRitardo = corsa.registraArrivoEffettivo(orarioArrivoEffettivo);
        List<VoucherIndennizzo> vouchersEmessi = new ArrayList<>();

        if (minutiRitardo > SOGLIA_MINUTI_TOLLERANZA) {
            LocalDateTime now = ClockProvider.getInstance().now();
            for (Prenotazione p : corsa.getPrenotazioni()) {
                if (p.isAttiva()) {
                    double importo = calcolaIndennizzoRitardo(p, minutiRitardo);
                    if (importo > 0.0) {
                        String codiceVoucher = CodiceVoucherGenerator.getInstance().generateCodice();
                        VoucherIndennizzo voucher = new VoucherIndennizzo(codiceVoucher, importo, minutiRitardo, now, p);
                        p.erogaIndennizzo(importo);
                        p.accreditaVoucherAlViaggiatore(voucher);
                        vouchersEmessi.add(voucher);
                    }
                }
            }

            if (!vouchersEmessi.isEmpty()) {
                corsa.notificaOsservatori("INDENNIZZO_RITARDO",
                        "La corsa " + codiceCorsa + " ha registrato " + minutiRitardo +
                        " minuti di ritardo: accreditato automaticamente voucher di indennizzo.");
            }
        }

        return vouchersEmessi;
    }

    public int comunicaVariazioneCorsa(String codiceCorsa, String cfAutista,
                                       String tipoVariazione, String descrizione) {
        Corsa corsa = catalogo.trovaCorsa(codiceCorsa);
        if (corsa == null || !corsa.isAttiva()) {
            throw new IllegalStateException("Impossibile inviare variazioni: la corsa non è in attività.");
        }

        if (!corsa.isCondottaDa(cfAutista)) {
            throw new IllegalStateException("Operazione non autorizzata: l'autista non è assegnato alla corsa.");
        }

        if (tipoVariazione == null || tipoVariazione.trim().isEmpty() ||
            descrizione == null || descrizione.trim().isEmpty()) {
            throw new IllegalArgumentException("Tipo di variazione e descrizione non possono essere vuoti.");
        }

        corsa.notificaOsservatori("VARIAZIONE_CORSA: " + tipoVariazione.trim(), descrizione.trim());
        return corsa.getNumeroOsservatori();
    }
}
