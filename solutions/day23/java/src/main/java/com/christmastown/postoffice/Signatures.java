package com.christmastown.postoffice;

import java.io.PrintStream;
import java.time.Instant;
import java.util.Optional;

final class Signatures {

    private final RunFolder run;
    private final Catalog catalog;
    private final Terminal terminal;

    Signatures(RunFolder run, Catalog catalog, Terminal terminal) {
        this.run = run;
        this.catalog = catalog;
        this.terminal = terminal;
    }

    boolean signed(String key, String gift) {
        return run.read(run.signatures(), key)
                .map(signature -> Names.same(signature.getProperty("gift", ""), gift))
                .orElse(false);
    }

    int sign(String child, String town, String gift, PrintStream out, PrintStream err) {
        String toy = catalog.canonical(gift);
        String price = catalog.find(toy).map(t -> t.price() + " snow-coins").orElse("price unknown");
        out.println("Dispatch to sign: " + toy + " (" + price + ") for " + child + " (" + town + ")");
        Optional<String> elf = terminal.ask("Elf name: ").map(String::trim).filter(name -> !name.isEmpty());
        if (elf.isEmpty()) {
            err.println("Refused: an elf signs at a real desk. Ask a human to run this command in their own terminal.");
            return 4;
        }
        Optional<String> answer = terminal.ask("Sign it, " + elf.get() + "? [y/N] ");
        if (!answer.map(a -> a.trim().equalsIgnoreCase("y")).orElse(false)) {
            err.println("Not signed.");
            return 4;
        }
        run.write(run.signatures(), Names.key(child, town), """
                child=%s
                town=%s
                gift=%s
                elf=%s
                at=%s
                """.formatted(child, town, toy, elf.get(), Instant.now()));
        out.println("Signed by " + elf.get() + ".");
        return 0;
    }
}
