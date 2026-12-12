package com.christmastown.payroll

/** Weekly run for the elves working nights, outside the peak season. */
class NightShiftPayrun : Payrun {

    override fun pay(elf: Elf, week: Week): Pay {
        Contract.check(elf)

        if (OnCallPay.canApplyTo(elf, week)) {
            val amount = elf.loggedHours * elf.baseRate * ON_CALL_MULTIPLIER
            return Pay(elf.id, week, Math.round(amount * 100.0) / 100.0, "ON-CALL")
        }

        WeeklyCap.check(elf)

        val hours = minOf(elf.loggedHours, HOURS_PER_WEEK)
        val rate = elf.baseRate + NIGHT_DIFFERENTIAL
        val amount = hours * rate
        return Pay(elf.id, week, Math.round(amount * 100.0) / 100.0, "REG")
    }

    private companion object {
        const val HOURS_PER_WEEK = 40.0
        const val ON_CALL_MULTIPLIER = 3.0
        const val NIGHT_DIFFERENTIAL = 0.8
    }
}
