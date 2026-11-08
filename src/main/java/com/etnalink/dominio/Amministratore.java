package com.etnalink.dominio;

/**
 * Specializzazione di Utente che modella l'amministratore aziendale
 * responsabile della pianificazione e gestione operativa delle corse.
 */
public class Amministratore extends Utente {

    public Amministratore(String nome, String cognome, String email, String password, String codiceFiscale) {
        super(nome, cognome, email, password, codiceFiscale);
    }
}
