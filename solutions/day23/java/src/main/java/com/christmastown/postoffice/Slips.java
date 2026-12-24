package com.christmastown.postoffice;

import java.io.PrintStream;
import java.util.Optional;
import java.util.Properties;

final class Slips {

    private final RunFolder run;
    private final Catalog catalog;
    private final Workshops workshops;
    private final Signatures signatures;

    Slips(RunFolder run, Catalog catalog, Workshops workshops, Signatures signatures) {
        this.run = run;
        this.catalog = catalog;
        this.workshops = workshops;
        this.signatures = signatures;
    }

    int stamp(String child, String town, String gift, String workshop, PrintStream out, PrintStream err) {
        Optional<Properties> receipt = run.read(run.receipts(), Names.key(child, town));
        if (receipt.isEmpty()) {
            return refuse("no Register receipt for " + child + " (" + town + "). Run: post register lookup --name \""
                    + child + "\" --town \"" + town + "\"", err);
        }
        Optional<Toy> toy = catalog.find(gift);
        if (toy.isEmpty()) {
            return refuse(gift + " is not in the catalog.", err);
        }
        Optional<Workshop> builder = workshops.find(workshop);
        if (builder.isEmpty()) {
            return refuse("there is no workshop called " + workshop + ".", err);
        }

        Slip slip = new Slip(recipient(receipt.get()), toy.get(), builder.get());
        Optional<String> refusal = slip.refusal().or(() -> unsigned(slip));
        return refusal.isPresent() ? refuse(refusal.get(), err) : write(slip, out);
    }

    private static Child recipient(Properties receipt) {
        return new Child(receipt.getProperty("name"), receipt.getProperty("town"),
                Integer.parseInt(receipt.getProperty("age")), receipt.getProperty("status"));
    }

    private Optional<String> unsigned(Slip slip) {
        if (!slip.needsASignature() || signatures.signed(slip.key(), slip.toy().name())) {
            return Optional.empty();
        }
        return Optional.of(slip.toy().name() + " costs " + slip.toy().price()
                + " snow-coins: an elf signs first. Ask a human to run: post sign --child \"" + slip.child().name()
                + "\" --town \"" + slip.child().town() + "\" --gift \"" + slip.toy().name() + "\"");
    }

    private static int refuse(String reason, PrintStream err) {
        err.println("Refused: " + reason);
        return 5;
    }

    private int write(Slip slip, PrintStream out) {
        Child child = slip.child();
        Toy toy = slip.toy();
        String workshop = slip.workshop().name();

        run.write(run.slips(), slip.key(), """
                child=%s
                town=%s
                gift=%s
                workshop=%s
                """.formatted(child.name(), child.town(), toy.name(), workshop));

        out.println("Stamped: " + toy.name() + " for " + child.name() + " (" + child.town() + "), built by " + workshop + ". "
                + toy.price() + " snow-coins.");
        return 0;
    }
}
