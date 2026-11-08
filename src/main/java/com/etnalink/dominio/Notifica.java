package com.etnalink.dominio;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entità concettuale che rappresenta una comunicazione inviata
 * ai viaggiatori a seguito di variazioni operative o soppressioni di corsa.
 */
public class Notifica {

    private final String oggetto;
    private final String messaggio;
    private final LocalDateTime dataOra;

    public Notifica(String oggetto, String messaggio, LocalDateTime dataOra) {
        this.oggetto = oggetto;
        this.messaggio = messaggio;
        this.dataOra = dataOra;
    }

    public String getOggetto() {
        return oggetto;
    }

    public String getMessaggio() {
        return messaggio;
    }

    public LocalDateTime getDataOra() {
        return dataOra;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Notifica)) return false;
        Notifica notifica = (Notifica) o;
        return Objects.equals(oggetto, notifica.oggetto) &&
               Objects.equals(messaggio, notifica.messaggio) &&
               Objects.equals(dataOra, notifica.dataOra);
    }

    @Override
    public int hashCode() {
        return Objects.hash(oggetto, messaggio, dataOra);
    }

    @Override
    public String toString() {
        return "Notifica{" +
                "oggetto='" + oggetto + '\'' +
                ", messaggio='" + messaggio + '\'' +
                ", dataOra=" + dataOra +
                '}';
    }
}
