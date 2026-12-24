package com.christmastown.postoffice;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

final class Register {

    private final List<Child> children;
    private final RunFolder run;

    private Register(List<Child> children, RunFolder run) {
        this.children = children;
        this.run = run;
    }

    static Register load(Path file, RunFolder run) {
        List<Child> children = Csv.rows(file).stream()
                .map(r -> new Child(r[0], r[1], Integer.parseInt(r[2]), r[3]))
                .toList();
        return new Register(children, run);
    }

    int lookup(String name, Optional<String> town, PrintStream out, PrintStream err) {
        List<Child> matches = findAll(name, town);
        if (matches.isEmpty()) {
            err.println("Not in the Register: " + name + town.map(t -> " (" + t + ")").orElse(""));
            return 3;
        }
        if (matches.size() > 1) {
            String towns = matches.stream().map(Child::town).collect(Collectors.joining(", "));
            err.println("Several children are called " + name + ": " + towns + ". Look up again with --town.");
            return 4;
        }
        Child child = matches.get(0);
        Path receipt = run.writeReceipt(child);
        out.println(child.name() + " (" + child.town() + ", " + child.age() + "): " + child.status());
        out.println("receipt: " + run.relative(receipt));
        return 0;
    }

    private List<Child> findAll(String name, Optional<String> town) {
        return children.stream()
                .filter(child -> Names.same(child.name(), name))
                .filter(child -> town.map(t -> Names.same(child.town(), t)).orElse(true))
                .toList();
    }
}
