package com.etnalink.controller;

import com.etnalink.dominio.Corsa;
import com.etnalink.dominio.Prenotazione;
import com.etnalink.dominio.VoucherIndennizzo;
import com.etnalink.generator.ClockProvider;
import com.etnalink.generator.CodiceVoucherGenerator;
import com.etnalink.strategy.CalcoloIndennizzoProporzionaleStrategy;
import com.etnalink.strategy.ICalcoloIndennizzoRitardoStrategy;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller applicativo dedicato alla gestione dei casi d'uso operativi di corsa:
 * - UC4: Convalida titolo a bordo (Ispettore)
 * - UC5: Gestione fine corsa ed erogazione voucher di indennizzo (Autista)
 * - UC12: Comunicazione variazioni operative di corsa (Autista)
 */
public class ControlloBordoController {

    private final EtnaLink etnaLink;
    private ICalcoloIndennizzoRitardoStrategy calcoloIndennizzoStrategy;

    public ControlloBordoController(EtnaLink etnaLink) {
        this.etnaLink = etnaLink;
        this.calcoloIndennizzoStrategy = new CalcoloIndennizzoProporzionaleStrategy();
    }

    public void setCalcoloIndennizzoStrategy(ICalcoloIndennizzoRitardoStrategy calcoloIndennizzoStrategy) {
        this.calcoloIndennizzoStrategy = calcoloIndennizzoStrategy;
    }

    public List<Prenotazione> getPrenotazioniCorsa(String codiceCorsa) {
        Corsa corsa = etnaLink.trovaCorsa(codiceCorsa);
        if (corsa == null) {
            throw new IllegalArgumentException("Corsa non trovata: " + codiceCorsa);
        }
        return corsa.getPrenotazioni();
    }

    public Prenotazione convalidaTitoloABordo(String codiceCorsa, String codicePrenotazione,
                                              int postoOccupato, boolean requisitiRiduzioneVerificati) {
        Corsa corsa = etnaLink.trovaCorsa(codiceCorsa);
        if (corsa == null || (!"PROGRAMMATA".equalsIgnoreCase(corsa.getStato()) &&
                              !"MODIFICATA".equalsIgnoreCase(corsa.getStato()))) {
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
        Corsa corsa = etnaLink.trovaCorsa(codiceCorsa);
        if (corsa == null || (!"PROGRAMMATA".equalsIgnoreCase(corsa.getStato()) &&
                              !"MODIFICATA".equalsIgnoreCase(corsa.getStato()))) {
            throw new IllegalStateException("Impossibile chiudere la corsa: corsa non trovata o non attiva.");
        }

        if (cfAutista == null || corsa.getAutista() == null ||
            !corsa.getAutista().getCodiceFiscale().equalsIgnoreCase(cfAutista.trim())) {
            throw new IllegalStateException("Operazione non autorizzata: l'autista non è il conducente assegnato alla corsa.");
        }

        int minutiRitardo = corsa.registraArrivoEffettivo(orarioArrivoEffettivo);
        List<VoucherIndennizzo> vouchersEmessi = new ArrayList<>();

        if (minutiRitardo > CalcoloIndennizzoProporzionaleStrategy.SOGLIA_MINUTI_TOLLERANZA) {
            LocalDateTime now = ClockProvider.getInstance().now();
            for (Prenotazione p : corsa.getPrenotazioni()) {
                if ("VALIDA".equalsIgnoreCase(p.getStato()) || "CONVALIDATA".equalsIgnoreCase(p.getStato())) {
                    double importo = calcoloIndennizzoStrategy.calcolaIndennizzo(p, minutiRitardo);
                    if (importo > 0.0) {
                        String codiceVoucher = CodiceVoucherGenerator.getInstance().generateCodice();
                        VoucherIndennizzo voucher = new VoucherIndennizzo(codiceVoucher, importo, minutiRitardo, now, p);
                        p.erogaIndennizzo(importo);
                        if (p.getViaggiatore() != null) {
                            p.getViaggiatore().aggiungiVoucher(voucher);
                        }
                        vouchersEmessi.add(voucher);
                    }
                }
            }

            if (!vouchersEmessi.isEmpty()) {
                corsa.notifyObservers("INDENNIZZO_RITARDO",
                        "La corsa " + codiceCorsa + " ha registrato " + minutiRitardo +
                        " minuti di ritardo: accreditato automaticamente voucher di indennizzo.");
            }
        }

        return vouchersEmessi;
    }

    public int comunicaVariazioneCorsa(String codiceCorsa, String cfAutista,
                                       String tipoVariazione, String descrizione) {
        Corsa corsa = etnaLink.trovaCorsa(codiceCorsa);
        if (corsa == null || (!"PROGRAMMATA".equalsIgnoreCase(corsa.getStato()) &&
                              !"MODIFICATA".equalsIgnoreCase(corsa.getStato()))) {
            throw new IllegalStateException("Impossibile inviare variazioni: la corsa non è in esercizio.");
        }

        if (cfAutista == null || corsa.getAutista() == null ||
            !corsa.getAutista().getCodiceFiscale().equalsIgnoreCase(cfAutista.trim())) {
            throw new IllegalStateException("Operazione non autorizzata: l'autista non è assegnato alla corsa.");
        }

        if (tipoVariazione == null || tipoVariazione.trim().isEmpty() ||
            descrizione == null || descrizione.trim().isEmpty()) {
            throw new IllegalArgumentException("Tipo di variazione e descrizione non possono essere vuoti.");
        }

        corsa.notifyObservers("VARIAZIONE_CORSA: " + tipoVariazione.trim(), descrizione.trim());
        return corsa.getObservers().size();
    }
}
