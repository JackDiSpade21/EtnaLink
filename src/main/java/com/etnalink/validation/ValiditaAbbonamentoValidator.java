package com.etnalink.validation;

import com.etnalink.dominio.Abbonamento;
import com.etnalink.dominio.Corsa;
import com.etnalink.dominio.PoliticaAbbonamento;
import com.etnalink.dominio.Prenotazione;
import com.etnalink.dominio.Viaggiatore;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Valida i vincoli specifici associati all'utilizzo dell'abbonamento (RD4):
 * 1. Validità temporale del titolo alla data di viaggio.
 * 2. Corrispondenza tra la linea dell'abbonamento e la linea della corsa.
 * 3. Rispetto del tetto massimo di corse giornaliere (maxCorseGiornaliere).
 * 4. Rispetto dell'intervallo minimo di attesa (minutiAttesa) tra due corse.
 * (L'eventuale selezione di un posto Premium con politica non abilitata è consentita
 * previo addebito del relativo supplemento in fase di prenotazione.)
 */
public class ValiditaAbbonamentoValidator extends AbstractPrenotazioneValidator {

    @Override
    public boolean validate(PrenotazioneContext ctx) {
        if (ctx == null) {
            throw new IllegalArgumentException("Contesto prenotazione non valido.");
        }

        if ("ABBONAMENTO".equalsIgnoreCase(ctx.getModalita())) {
            Abbonamento abbonamento = ctx.getAbbonamento();
            if (abbonamento == null) {
                throw new IllegalStateException("Nessun abbonamento specificato per la prenotazione con formula abbonamento.");
            }

            LocalDate dataViaggio = ctx.getDataOraCorrente().toLocalDate();
            if (!abbonamento.isAttivo(dataViaggio)) {
                throw new IllegalStateException("L'abbonamento " + abbonamento.getCodice() +
                        " non è attivo per la data " + dataViaggio + ".");
            }

            Corsa corsa = ctx.getCorsa();
            if (corsa == null || corsa.getLinea() == null ||
                !corsa.getLinea().getCodice().equals(abbonamento.getLinea().getCodice())) {
                throw new IllegalStateException("L'abbonamento non copre la linea associata alla corsa selezionata.");
            }

            PoliticaAbbonamento pol = abbonamento.getPolitica();

            // Verifica tetto massimo di corse giornaliere (RD4)
            Viaggiatore viaggiatore = ctx.getViaggiatore();
            if (pol != null && pol.getMaxCorseGiornaliere() > 0 && viaggiatore != null) {
                long conteggioGiorno = viaggiatore.getPrenotazioni().stream()
                        .filter(p -> "VALIDA".equalsIgnoreCase(p.getStato()) &&
                                     p.getCorsa() != null &&
                                     p.getCorsa().getDataOraPartenza().toLocalDate().equals(corsa.getDataOraPartenza().toLocalDate()))
                        .count();
                if (conteggioGiorno >= pol.getMaxCorseGiornaliere()) {
                    throw new IllegalStateException("Raggiunto il limite massimo di corse giornaliere (" +
                            pol.getMaxCorseGiornaliere() + ") previsto dall'abbonamento.");
                }
            }

            // Verifica intervallo minimo di attesa (cooldown) tra corse successive (R4)
            if (pol != null && pol.getMinutiAttesa() > 0 && viaggiatore != null) {
                LocalDateTime partenzaRichiesta = corsa.getDataOraPartenza();
                for (Prenotazione p : viaggiatore.getPrenotazioni()) {
                    if ("VALIDA".equalsIgnoreCase(p.getStato()) && p.getCorsa() != null) {
                        LocalDateTime altraPartenza = p.getCorsa().getDataOraPartenza();
                        long diffMinuti = Math.abs(Duration.between(altraPartenza, partenzaRichiesta).toMinutes());
                        if (diffMinuti < pol.getMinutiAttesa()) {
                            throw new IllegalStateException("Intervallo minimo di attesa (" + pol.getMinutiAttesa() +
                                    " minuti) non rispettato rispetto alla corsa precedentemente prenotata.");
                        }
                    }
                }
            }
        }

        return checkNext(ctx);
    }
}
