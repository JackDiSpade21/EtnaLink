package com.etnalink.observer;

import com.etnalink.dominio.Notifica;

/**
 * Interfaccia per gli osservatori degli eventi associati a una corsa (Observer Pattern).
 */
public interface ObserverCorsa {
    void riceviNotifica(Notifica notifica);
}
