package com.christmastown.payroll

/** Weekly run during the peak season (November and December). */
class PeakSeasonPayrun : Payrun {

    override fun pay(elf: Elf, week: Week): Pay {
        Contract.check(elf)

        if (OnCallPay.canApplyTo(elf, week)) {
            val multiplier = if (elf.worksNights) NIGHT_ON_CALL_MULTIPLIER else DAY_ON_CALL_MULTIPLIER
            val amount = elf.loggedHours * elf.baseRate * multiplier
            return Pay(elf.id, week, Math.round(amount * 100.0) / 100.0, "ON-CALL")
        }

        WeeklyCap.check(elf)

        val hours = minOf(elf.loggedHours, HOURS_PER_WEEK)
        var rate = elf.baseRate * SEASONAL_BONUS
        if (elf.worksNights) {
            rate += NIGHT_DIFFERENTIAL
        }
        val amount = hours * rate
        return Pay(elf.id, week, Math.round(amount * 100.0) / 100.0, "REG")
    }

    private companion object {
        const val HOURS_PER_WEEK = 48.0
        const val DAY_ON_CALL_MULTIPLIER = 2.0
        const val NIGHT_ON_CALL_MULTIPLIER = 3.0
        const val SEASONAL_BONUS = 1.1
        const val NIGHT_DIFFERENTIAL = 0.8
    }
}
