package com.christmastown.sleighteam;

import java.time.Duration;
import java.time.LocalDateTime;

public class ReindeerFitness {

    // Maximum number of flight hours allowed
    private static final int MAX_FLIGHT_HOURS = 8;

    public boolean canFly(Reindeer reindeer) {
        // Calculate the total flight hours in the last 24 hours
        // IMPROVE: StableBoard already takes a Clock. What if this rule used it too, instead of LocalDateTime.now()? It could then be tested at a fixed time.
        long hours = 0;
        for (Flight flight : reindeer.flights()) {
            // TOFIX: flight time is lost twice: toHours() drops the minutes (7h50 + 0h50 counts 7), and a flight that started before the window counts zero, even its hours inside the last 24.
            if (flight.start().isAfter(LocalDateTime.now().minusHours(24))) {
                hours += Duration.between(flight.start(), flight.end()).toHours();
            }
        }
        // Check if the reindeer is healthy and has not exceeded the max flight hours
        // TOFIX: the ticket says "more than 8 hours". With <, a reindeer that flew exactly 8 hours is grounded.
        return reindeer.healthy() && hours < MAX_FLIGHT_HOURS;
    }
}
