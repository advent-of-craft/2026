package com.christmastown.payroll;

/** Regular weekly run for the day-shift elves. */
public class StandardPayrun implements Payrun {

    private static final double HOURS_PER_WEEK = 40;
    private static final double ON_CALL_MULTIPLIER = 2.0;

    @Override
    public Pay pay(Elf elf, Week week) {
        Contract.check(elf);

        if (OnCallPay.canApplyTo(elf, week)) {
            double amount = elf.loggedHours() * elf.baseRate() * ON_CALL_MULTIPLIER;
            return new Pay(elf.id(), week, Math.round(amount * 100.0) / 100.0, "ON-CALL");
        }

        WeeklyCap.check(elf);

        double hours = Math.min(elf.loggedHours(), HOURS_PER_WEEK);
        double amount = hours * elf.baseRate();
        return new Pay(elf.id(), week, Math.round(amount * 100.0) / 100.0, "REG");
    }
}
