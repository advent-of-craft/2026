package com.christmastown.payroll;

/** Pays the timesheets that the regular runs refuse because they are above the weekly cap. */
public class OvertimePayrun implements Payrun {

    private static final double DAY_ON_CALL_MULTIPLIER = 2.0;
    private static final double NIGHT_ON_CALL_MULTIPLIER = 3.0;
    private static final double DAY_MULTIPLIER = 1.5;
    private static final double NIGHT_MULTIPLIER = 2.0;

    @Override
    public Pay pay(Elf elf, Week week) {
        Contract.check(elf);

        if (OnCallPay.canApplyTo(elf, week)) {
            double multiplier = elf.worksNights() ? NIGHT_ON_CALL_MULTIPLIER : DAY_ON_CALL_MULTIPLIER;
            double amount = elf.loggedHours() * elf.baseRate() * multiplier;
            return new Pay(elf.id(), week, Math.round(amount * 100.0) / 100.0, "ON-CALL");
        }

        double rate = elf.baseRate() * (elf.worksNights() ? NIGHT_MULTIPLIER : DAY_MULTIPLIER);
        double amount = elf.loggedHours() * rate;
        return new Pay(elf.id(), week, Math.round(amount * 100.0) / 100.0, "OT");
    }
}
