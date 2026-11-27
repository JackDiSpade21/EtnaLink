package com.etnalink.observer;

import com.etnalink.dominio.Notifica;

/**
 * Interfaccia Observer (GoF Observer con modello Push) per la ricezione
 * di notifiche operative e amministrative da Corsa e Linea.
 */
public interface IOsservatoreNotifiche {

    void riceviNotifica(Notifica notifica);
}
