package com.etnalink.observer;

import com.etnalink.dominio.Notifica;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe base astratta Subject (GoF Observer con modello Push).
 * Centralizza la gestione degli osservatori iscritti e l'invio delle notifiche,
 * eliminando duplicazioni tra Corsa e Linea.
 */
public abstract class SoggettoNotifiche {

    protected final List<IOsservatoreNotifiche> osservatori = new ArrayList<>();

    public void registraOsservatore(IOsservatoreNotifiche osservatore) {
        if (osservatore != null && !osservatori.contains(osservatore)) {
            osservatori.add(osservatore);
        }
    }

    public void rimuoviOsservatore(IOsservatoreNotifiche osservatore) {
        osservatori.remove(osservatore);
    }

    protected void notificaOsservatori(Notifica notifica) {
        if (notifica == null) return;
        for (IOsservatoreNotifiche osservatore : osservatori) {
            osservatore.riceviNotifica(notifica);
        }
    }

    public List<IOsservatoreNotifiche> getOsservatori() {
        return osservatori;
    }

    public int getNumeroOsservatori() {
        return osservatori.size();
    }
}
