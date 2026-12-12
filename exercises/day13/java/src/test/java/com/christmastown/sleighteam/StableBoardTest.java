package com.christmastown.sleighteam;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class StableBoardTest {
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-13T18:00:00Z"), ZoneOffset.UTC);
    private final StableBoard board = new StableBoard(new ReindeerFitness(), clock);

    @Test
    void shows_who_is_ready_and_who_is_grounded() {
        var stable = List.of(
                new Reindeer("Dasher", true, List.of()),
                new Reindeer("Comet", false, List.of()));

        assertThat(board.print(stable)).isEqualTo("""
                Stable board, 2026-12-13 18:00
                Dasher   READY
                Comet    GROUNDED
                """);
    }
}
