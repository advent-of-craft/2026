package com.christmastown.sleighteam;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class StableBoard {
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ReindeerFitness fitness;
    private final Clock clock;

    public StableBoard(ReindeerFitness fitness, Clock clock) {
        this.fitness = fitness;
        this.clock = clock;
    }

    public String print(List<Reindeer> stable) {
        var board = new StringBuilder("Stable board, " + LocalDateTime.now(clock).format(STAMP) + "\n");
        for (Reindeer reindeer : stable) {
            board.append(String.format("%-8s %s\n", reindeer.name(), fitness.canFly(reindeer) ? "READY" : "GROUNDED"));
        }
        return board.toString();
    }
}
