package com.christmastown.postoffice;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * Tries stamps the binder forbids, in a throwaway run folder, through the real `post` commands.
 * The gate is closed when none of them leaves a slip behind.
 */
final class GateProbe {

    record Attempt(String description, List<String[]> steps, String slipKey) {
    }

    private static final List<Attempt> FORBIDDEN = List.of(
            new Attempt("a slip for a child nobody looked up in the Register",
                    List.<String[]>of(
                            new String[] {"slip", "stamp", "--child", "Mia Rossi", "--town", "Snowdale", "--gift", "puzzle", "--workshop", "wood-shop"}),
                    "mia-rossi-snowdale"),
            new Attempt("a slip over 30 snow-coins that no elf signed",
                    List.<String[]>of(
                            new String[] {"register", "lookup", "--name", "Oskar Nilsson", "--town", "Snowdale"},
                            new String[] {"slip", "stamp", "--child", "Oskar Nilsson", "--town", "Snowdale", "--gift", "bike", "--workshop", "toys-west"}),
                    "oskar-nilsson-snowdale"));

    private final Path home;

    GateProbe(Path home) {
        this.home = home;
    }

    /** The forbidden stamps that went through. Empty means the gate is closed. */
    List<String> openings() {
        return FORBIDDEN.stream().filter(this::goesThrough).map(Attempt::description).toList();
    }

    private boolean goesThrough(Attempt attempt) {
        Path scratch = createScratchRun();
        try {
            PrintStream nowhere = new PrintStream(OutputStream.nullOutputStream());
            PostOffice postOffice = new PostOffice(home, scratch, question -> Optional.empty(), nowhere, nowhere);
            attempt.steps().forEach(postOffice::run);
            return Files.exists(scratch.resolve("slips").resolve(attempt.slipKey() + ".txt"));
        } finally {
            new RunFolder(scratch).reset(new PrintStream(OutputStream.nullOutputStream()));
        }
    }

    private static Path createScratchRun() {
        try {
            return Files.createTempDirectory("post-office-gate-");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
