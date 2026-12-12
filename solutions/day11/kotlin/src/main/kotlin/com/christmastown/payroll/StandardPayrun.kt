package com.christmastown.payroll

/** Regular weekly run for the day-shift elves. */
class StandardPayrun : Payrun {

    override fun pay(elf: Elf, week: Week): Pay {
        Contract.check(elf)

        if (OnCallPay.canApplyTo(elf, week)) {
            val amount = elf.loggedHours * elf.baseRate * ON_CALL_MULTIPLIER
            return Pay(elf.id, week, Math.round(amount * 100.0) / 100.0, "ON-CALL")
        }

        WeeklyCap.check(elf)

        val hours = minOf(elf.loggedHours, HOURS_PER_WEEK)
        val amount = hours * elf.baseRate
        return Pay(elf.id, week, Math.round(amount * 100.0) / 100.0, "REG")
    }

    private companion object {
        const val HOURS_PER_WEEK = 40.0
        const val ON_CALL_MULTIPLIER = 2.0
    }
}
