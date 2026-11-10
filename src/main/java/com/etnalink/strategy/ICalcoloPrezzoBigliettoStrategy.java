package com.etnalink.strategy;

import com.etnalink.dominio.Corsa;
import com.etnalink.dominio.Posto;
import com.etnalink.dominio.Tratta;
import com.etnalink.dominio.Viaggiatore;

import java.time.LocalDate;

/**
 * Interfaccia per la strategia di calcolo del prezzo del biglietto singolo (Strategy Pattern).
 */
public interface ICalcoloPrezzoBigliettoStrategy {
    double calcolaPrezzo(Tratta tratta, Corsa corsa, Posto posto, Viaggiatore viaggiatore, LocalDate dataRiferimento);

    double calcolaSupplementoPostoPremium(Tratta tratta, Viaggiatore viaggiatore, LocalDate dataRiferimento);
}
