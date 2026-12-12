package com.christmastown.payroll;

/** Pay regime of the elves on call during Christmas Eve week, whichever run would normally pay them. */
final class OnCallPay {

    private static final double MINIMUM_REST_HOURS = 11;

    static boolean canApplyTo(Elf elf, Week week) {
        if (!(elf.onCall() && week.hasChristmasEve())) {
            return false;
        }
        if (elf.restHours() < MINIMUM_REST_HOURS) {
            throw new IllegalStateException("Not enough rest for " + elf.id());
        }
        return true;
    }

    private OnCallPay() {
    }
}
