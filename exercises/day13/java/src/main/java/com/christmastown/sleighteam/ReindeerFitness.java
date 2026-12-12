package com.christmastown.sleighteam;

import java.time.Duration;
import java.time.LocalDateTime;

public class ReindeerFitness {

    private static final int MAX_FLIGHT_HOURS = 8;

    public boolean canFly(Reindeer reindeer) {
        long hours = 0;
        for (Flight flight : reindeer.flights()) {
            if (flight.start().isAfter(LocalDateTime.now().minusHours(24))) {
                hours += Duration.between(flight.start(), flight.end()).toHours();
            }
        }
        return reindeer.healthy() && hours < MAX_FLIGHT_HOURS;
    }
}
