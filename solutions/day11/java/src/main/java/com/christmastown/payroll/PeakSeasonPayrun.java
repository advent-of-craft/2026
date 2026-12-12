package com.christmastown.payroll;

/** Weekly run during the peak season (November and December). */
public class PeakSeasonPayrun implements Payrun {

    private static final double HOURS_PER_WEEK = 48;
    private static final double DAY_ON_CALL_MULTIPLIER = 2.0;
    private static final double NIGHT_ON_CALL_MULTIPLIER = 3.0;
    private static final double SEASONAL_BONUS = 1.1;
    private static final double NIGHT_DIFFERENTIAL = 0.8;

    @Override
    public Pay pay(Elf elf, Week week) {
        Contract.check(elf);

        if (OnCallPay.canApplyTo(elf, week)) {
            double multiplier = elf.worksNights() ? NIGHT_ON_CALL_MULTIPLIER : DAY_ON_CALL_MULTIPLIER;
            double amount = elf.loggedHours() * elf.baseRate() * multiplier;
            return new Pay(elf.id(), week, Math.round(amount * 100.0) / 100.0, "ON-CALL");
        }

        WeeklyCap.check(elf);

        double hours = Math.min(elf.loggedHours(), HOURS_PER_WEEK);
        double rate = elf.baseRate() * SEASONAL_BONUS;
        if (elf.worksNights()) {
            rate += NIGHT_DIFFERENTIAL;
        }
        double amount = hours * rate;
        return new Pay(elf.id(), week, Math.round(amount * 100.0) / 100.0, "REG");
    }
}
