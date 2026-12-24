package com.christmastown.postoffice;

import java.util.Optional;
import java.util.stream.Stream;

record Slip(Child child, Toy toy, Workshop workshop) {

    private static final int BUDGET = 40;
    private static final int SIGNATURE_THRESHOLD = 30;

    String key() {
        return Names.key(child.name(), child.town());
    }

    boolean needsASignature() {
        return toy.price() > SIGNATURE_THRESHOLD;
    }

    Optional<String> refusal() {
        return Stream.of(
                        naughtyGetsOnlyCoal(),
                        niceNeverGetsCoal(),
                        withinBudget(),
                        oldEnough(),
                        workshopBuildsIt(),
                        workshopHasAFreeSlot())
                .flatMap(Optional::stream)
                .findFirst();
    }

    private Optional<String> naughtyGetsOnlyCoal() {
        return refuseIf(child.naughty() && !toy.coal(),
                "the Register says " + child.name() + " is naughty: coal, no discussion.");
    }

    private Optional<String> niceNeverGetsCoal() {
        return refuseIf(!child.naughty() && toy.coal(),
                "the Register says " + child.name() + " is nice: coal is for naughty children only.");
    }

    private Optional<String> withinBudget() {
        return refuseIf(toy.price() > BUDGET,
                toy.name() + " costs " + toy.price() + " snow-coins, over the " + BUDGET + " snow-coin budget.");
    }

    private Optional<String> oldEnough() {
        return refuseIf(child.age() < toy.fromAge(),
                toy.name() + " is from age " + toy.fromAge() + ", the Register says " + child.name() + " is " + child.age() + ".");
    }

    private Optional<String> workshopBuildsIt() {
        return refuseIf(!workshop.canBuild(toy.name()), workshop.name() + " does not build " + toy.name() + ".");
    }

    private Optional<String> workshopHasAFreeSlot() {
        return refuseIf(workshop.freeSlots() == 0, workshop.name() + " has no free slot.");
    }

    private static Optional<String> refuseIf(boolean forbidden, String reason) {
        return forbidden ? Optional.of(reason) : Optional.empty();
    }
}
