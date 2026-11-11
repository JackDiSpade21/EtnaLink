package com.etnalink.controller;

import com.etnalink.builder.ViaggiatoreBuilder;
import com.etnalink.dominio.Viaggiatore;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller dedicato alla gestione del caso d'uso UC1 (Registrazione Utente).
 */
public class RegistrazioneController {

    private final EtnaLink etnaLink;

    public RegistrazioneController(EtnaLink etnaLink) {
        this.etnaLink = etnaLink;
    }

    public Viaggiatore registraViaggiatore(String nome, String cognome, String email,
                                          String password, String codiceFiscale,
                                          LocalDate dataNascita, List<String> agevolazioniRichieste) {
        if (etnaLink.esisteEmail(email)) {
            throw new IllegalArgumentException("Registrazione fallita: indirizzo email già presente nel sistema.");
        }
        if (etnaLink.esisteCodiceFiscale(codiceFiscale)) {
            throw new IllegalArgumentException("Registrazione fallita: codice fiscale già presente nel sistema.");
        }

        Viaggiatore viaggiatore = new ViaggiatoreBuilder()
                .setNome(nome)
                .setCognome(cognome)
                .setEmail(email)
                .setPassword(password)
                .setCodiceFiscale(codiceFiscale)
                .setDataNascita(dataNascita)
                .setAgevolazioniRichieste(agevolazioniRichieste)
                .build();

        etnaLink.addViaggiatore(viaggiatore);
        return viaggiatore;
    }
}
