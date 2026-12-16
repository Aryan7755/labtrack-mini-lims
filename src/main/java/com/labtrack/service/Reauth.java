package com.labtrack.service;

import java.time.*;

public final class Reauth {
    public static final Duration WINDOW = Duration.ofMinutes(2);

    public static boolean isValid(Instant at, Instant now) {
        return at != null && !at.isAfter(now.plusSeconds(5)) && !at.plus(WINDOW).isBefore(now);
    }
    private Reauth() {}
}
