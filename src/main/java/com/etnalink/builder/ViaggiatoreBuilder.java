package com.etnalink.builder;

import com.etnalink.dominio.Agevolazione;
import com.etnalink.dominio.Viaggiatore;
import com.etnalink.generator.ClockProvider;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Builder per la validazione dei dati e la costruzione controllata dell'istanza di Viaggiatore.
 * Applica automaticamente le agevolazioni anagrafiche (Under 12, Over 65) in base al ClockProvider.
 */
public class ViaggiatoreBuilder {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$");
    private static final Pattern CF_PATTERN = Pattern.compile("^[A-Z0-9]{16}$", Pattern.CASE_INSENSITIVE);

    private String nome;
    private String cognome;
    private String email;
    private String password;
    private String codiceFiscale;
    private LocalDate dataNascita;
    private List<String> agevolazioniRichieste = new ArrayList<>();

    public ViaggiatoreBuilder setNome(String nome) {
        this.nome = nome;
        return this;
    }

    public ViaggiatoreBuilder setCognome(String cognome) {
        this.cognome = cognome;
        return this;
    }

    public ViaggiatoreBuilder setEmail(String email) {
        this.email = email;
        return this;
    }

    public ViaggiatoreBuilder setPassword(String password) {
        this.password = password;
        return this;
    }

    public ViaggiatoreBuilder setCodiceFiscale(String codiceFiscale) {
        this.codiceFiscale = codiceFiscale;
        return this;
    }

    public ViaggiatoreBuilder setDataNascita(LocalDate dataNascita) {
        this.dataNascita = dataNascita;
        return this;
    }

    public ViaggiatoreBuilder setAgevolazioniRichieste(List<String> agevolazioniRichieste) {
        if (agevolazioniRichieste != null) {
            this.agevolazioniRichieste = new ArrayList<>(agevolazioniRichieste);
        }
        return this;
    }

    public ViaggiatoreBuilder addAgevolazioneRichiesta(String agevolazione) {
        if (agevolazione != null && !agevolazione.trim().isEmpty()) {
            this.agevolazioniRichieste.add(agevolazione.trim());
        }
        return this;
    }

    public Viaggiatore build() {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome non può essere vuoto.");
        }
        if (cognome == null || cognome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il cognome non può essere vuoto.");
        }
        if (email == null || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Formato email non valido: " + email);
        }
        if (password == null || password.trim().length() < 4) {
            throw new IllegalArgumentException("La password deve contenere almeno 4 caratteri.");
        }
        if (codiceFiscale == null || !CF_PATTERN.matcher(codiceFiscale.trim()).matches()) {
            throw new IllegalArgumentException("Codice fiscale non valido (deve essere di 16 caratteri alfanumerici).");
        }
        LocalDate today = ClockProvider.getInstance().today();
        if (dataNascita == null || dataNascita.isAfter(today)) {
            throw new IllegalArgumentException("Data di nascita non valida o nel futuro.");
        }

        String normNome = nome.trim();
        String normCognome = cognome.trim();
        String normEmail = email.trim().toLowerCase();
        String normCf = codiceFiscale.trim().toUpperCase();

        Viaggiatore viaggiatore = new Viaggiatore(normNome, normCognome, normEmail, password, normCf, dataNascita);

        // Calcolo automatico agevolazioni anagrafiche (RD3)
        int eta = Period.between(dataNascita, today).getYears();
        if (eta < 12) {
            viaggiatore.aggiungiAgevolazione(new Agevolazione("UNDER_12", "Sconto passeggeri Under 12", 0.50));
        } else if (eta >= 65) {
            viaggiatore.aggiungiAgevolazione(new Agevolazione("OVER_65", "Sconto passeggeri Over 65", 0.30));
        }

        // Applicazione agevolazioni permanenti richieste
        for (String req : agevolazioniRichieste) {
            if ("DISABILITA".equalsIgnoreCase(req) || "INVALIDITA".equalsIgnoreCase(req)) {
                viaggiatore.aggiungiAgevolazione(new Agevolazione("DISABILITA", "Agevolazione disabilità certificata", 0.40));
            } else if ("STUDENTE".equalsIgnoreCase(req)) {
                viaggiatore.aggiungiAgevolazione(new Agevolazione("STUDENTE", "Agevolazione studenti universitari", 0.25));
            } else {
                viaggiatore.aggiungiAgevolazione(new Agevolazione(req.toUpperCase(), "Agevolazione " + req, 0.15));
            }
        }

        return viaggiatore;
    }
}
