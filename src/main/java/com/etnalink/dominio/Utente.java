package com.etnalink.dominio;

import java.util.Objects;

/**
 * Classe base astratta per gli attori del sistema con credenziali di accesso
 * e dati anagrafici.
 */
public abstract class Utente {

    protected String nome;
    protected String cognome;
    protected String email;
    protected String password;
    protected String codiceFiscale;

    public Utente(String nome, String cognome, String email, String password, String codiceFiscale) {
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.password = password;
        this.codiceFiscale = codiceFiscale;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCognome() {
        return cognome;
    }

    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getCodiceFiscale() {
        return codiceFiscale;
    }

    public void setCodiceFiscale(String codiceFiscale) {
        this.codiceFiscale = codiceFiscale;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Utente)) return false;
        Utente utente = (Utente) o;
        return Objects.equals(codiceFiscale, utente.codiceFiscale) ||
               Objects.equals(email, utente.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email, codiceFiscale);
    }
}
