package com.christmastown.payroll;

import java.time.LocalDate;

public record Week(LocalDate start) {

    public boolean includes(LocalDate day) {
        return !day.isBefore(start) && day.isBefore(start.plusDays(7));
    }

    public boolean hasChristmasEve() {
        return includes(LocalDate.of(start.getYear(), 12, 24));
    }

    @Override
    public String toString() {
        return "week of " + start;
    }
}
