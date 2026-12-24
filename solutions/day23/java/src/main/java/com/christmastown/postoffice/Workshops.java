package com.christmastown.postoffice;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

final class Workshops {

    private final List<Workshop> workshops;

    private Workshops(List<Workshop> workshops) {
        this.workshops = workshops;
    }

    static Workshops load(Path file) {
        return new Workshops(Csv.rows(file).stream()
                .map(r -> new Workshop(r[0], Arrays.asList(r[1].split("\\|")), Integer.parseInt(r[2])))
                .toList());
    }

    Optional<Workshop> find(String name) {
        return workshops.stream().filter(w -> Names.same(w.name(), name)).findFirst();
    }

    List<Workshop> builders(String toy) {
        return workshops.stream().filter(w -> w.canBuild(toy)).toList();
    }

    int print(PrintStream out) {
        workshops.forEach(w -> out.printf("%-14s %2d free slots  builds: %s%n", w.name(), w.freeSlots(), String.join(", ", w.builds())));
        return 0;
    }

    int printBuilders(String toy, PrintStream out, PrintStream err) {
        List<Workshop> builders = builders(toy);
        if (builders.isEmpty()) {
            err.println("No workshop builds: " + toy);
            return 3;
        }
        builders.forEach(w -> out.printf("%-14s %2d free slots%n", w.name(), w.freeSlots()));
        return 0;
    }
}
