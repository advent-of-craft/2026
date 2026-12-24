package com.christmastown.postoffice;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

final class Catalog {

    private final List<Toy> toys;

    private Catalog(List<Toy> toys) {
        this.toys = toys;
    }

    static Catalog load(Path file) {
        return new Catalog(Csv.rows(file).stream()
                .map(r -> new Toy(r[0], Integer.parseInt(r[1]), Integer.parseInt(r[2])))
                .toList());
    }

    Optional<Toy> find(String name) {
        return toys.stream().filter(toy -> Names.same(toy.name(), name)).findFirst();
    }

    String canonical(String name) {
        return find(name).map(Toy::name).orElse(name.trim().toLowerCase(Locale.ROOT));
    }

    int print(PrintStream out) {
        out.printf("%-16s %6s  %s%n", "toy", "price", "from age");
        toys.forEach(toy -> out.printf("%-16s %6d  %d%n", toy.name(), toy.price(), toy.fromAge()));
        return 0;
    }
}
