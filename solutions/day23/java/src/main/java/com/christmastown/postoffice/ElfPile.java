package com.christmastown.postoffice;

import java.io.PrintStream;

final class ElfPile {

    private final RunFolder run;

    ElfPile(RunFolder run) {
        this.run = run;
    }

    int put(String child, String town, String reason, PrintStream out) {
        run.write(run.elfPile(), Names.key(child, town), """
                child=%s
                town=%s
                reason=%s
                """.formatted(child, town, reason));
        out.println("On the \"for an elf\" pile: " + child + " (" + town + ")");
        return 0;
    }
}
