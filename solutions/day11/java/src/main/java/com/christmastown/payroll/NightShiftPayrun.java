package com.christmastown.payroll;

/** Weekly run for the elves working nights, outside the peak season. */
public class NightShiftPayrun implements Payrun {

    private static final double HOURS_PER_WEEK = 40;
    private static final double ON_CALL_MULTIPLIER = 3.0;
    private static final double NIGHT_DIFFERENTIAL = 0.8;

    @Override
    public Pay pay(Elf elf, Week week) {
        Contract.check(elf);

        if (OnCallPay.canApplyTo(elf, week)) {
            double amount = elf.loggedHours() * elf.baseRate() * ON_CALL_MULTIPLIER;
            return new Pay(elf.id(), week, Math.round(amount * 100.0) / 100.0, "ON-CALL");
        }

        WeeklyCap.check(elf);

        double hours = Math.min(elf.loggedHours(), HOURS_PER_WEEK);
        double rate = elf.baseRate() + NIGHT_DIFFERENTIAL;
        double amount = hours * rate;
        return new Pay(elf.id(), week, Math.round(amount * 100.0) / 100.0, "REG");
    }
}
