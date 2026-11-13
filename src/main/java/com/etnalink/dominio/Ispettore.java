package com.etnalink.dominio;

/**
 * Specializzazione di Utente che modella l'ispettore aziendale
 * addetto al controllo e alla convalida a bordo dei titoli di viaggio.
 */
public class Ispettore extends Utente {

    private String matricolaServizio;

    public Ispettore(String nome, String cognome, String email, String password,
                     String codiceFiscale, String matricolaServizio) {
        super(nome, cognome, email, password, codiceFiscale);
        this.matricolaServizio = matricolaServizio;
    }

    public String getMatricolaServizio() {
        return matricolaServizio;
    }

    public void setMatricolaServizio(String matricolaServizio) {
        this.matricolaServizio = matricolaServizio;
    }
}
