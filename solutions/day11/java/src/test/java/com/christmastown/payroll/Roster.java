package com.christmastown.payroll;

import java.time.LocalDate;
import java.util.List;

final class Roster {

    static final Week PEAK_WEEK = new Week(LocalDate.of(2026, 12, 7));
    static final Week CHRISTMAS_WEEK = new Week(LocalDate.of(2026, 12, 21));

    static final Elf PIP = new Elf("e01", "Pip", 12.00, 38, 14, false, false);
    static final Elf TINSEL = new Elf("e02", "Tinsel", 14.50, 40, 12, false, true);
    static final Elf JINGLE = new Elf("e03", "Jingle", 11.00, 46, 11, false, false);
    static final Elf HOLLY = new Elf("e04", "Holly", 13.00, 36, 15, true, false);
    static final Elf SPROUT = new Elf("e05", "Sprout", 12.50, 44, 10, true, true);
    static final Elf BRAMBLE = new Elf("e06", "Bramble", 15.00, 52, 9, false, false);
    static final Elf NUTMEG = new Elf("e07", "Nutmeg", 12.00, 50, 12, true, true);

    static final List<Elf> DAY_ELVES = List.of(PIP, TINSEL, JINGLE, BRAMBLE);
    static final List<Elf> NIGHT_ELVES = List.of(HOLLY, SPROUT, NUTMEG);
    static final List<Elf> HEAVY_TIMESHEETS = List.of(BRAMBLE, NUTMEG);
    static final List<Elf> ON_CALL_ELVES = List.of(TINSEL, SPROUT, NUTMEG);

    private Roster() {
    }
}
