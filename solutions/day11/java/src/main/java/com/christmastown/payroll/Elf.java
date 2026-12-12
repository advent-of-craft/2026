package com.christmastown.payroll;

public record Elf(
        String id,
        String name,
        double baseRate,
        double loggedHours,
        double restHours,
        boolean worksNights,
        boolean onCall) {
}
