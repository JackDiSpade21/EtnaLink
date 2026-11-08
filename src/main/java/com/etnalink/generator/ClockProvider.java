package com.etnalink.generator;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Singleton che incapsula la gestione del tempo di sistema
 */
public class ClockProvider {

    private static ClockProvider instance;
    private Clock clock;

    private ClockProvider() {
        this.clock = Clock.systemDefaultZone();
    }

    public static synchronized ClockProvider getInstance() {
        if (instance == null) {
            instance = new ClockProvider();
        }
        return instance;
    }

    public LocalDateTime now() {
        return LocalDateTime.now(clock);
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    public synchronized void setFixedClock(LocalDateTime fixedDateTime) {
        this.clock = Clock.fixed(fixedDateTime.atZone(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
    }

    public synchronized void reset() {
        this.clock = Clock.systemDefaultZone();
    }
}
