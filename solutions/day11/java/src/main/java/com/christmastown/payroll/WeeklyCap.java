package com.christmastown.payroll;

final class WeeklyCap {

    static final double HOURS = 48;

    static void check(Elf elf) {
        if (elf.loggedHours() > HOURS) {
            throw new IllegalStateException("Timesheet above weekly cap for " + elf.id());
        }
    }

    private WeeklyCap() {
    }
}
