package com.christmastown.payroll

/** Pays the timesheets that the regular runs refuse because they are above the weekly cap. */
class OvertimePayrun : Payrun {

    override fun pay(elf: Elf, week: Week): Pay {
        Contract.check(elf)

        if (OnCallPay.canApplyTo(elf, week)) {
            val multiplier = if (elf.worksNights) NIGHT_ON_CALL_MULTIPLIER else DAY_ON_CALL_MULTIPLIER
            val amount = elf.loggedHours * elf.baseRate * multiplier
            return Pay(elf.id, week, Math.round(amount * 100.0) / 100.0, "ON-CALL")
        }

        val rate = elf.baseRate * (if (elf.worksNights) NIGHT_MULTIPLIER else DAY_MULTIPLIER)
        val amount = elf.loggedHours * rate
        return Pay(elf.id, week, Math.round(amount * 100.0) / 100.0, "OT")
    }

    private companion object {
        const val DAY_ON_CALL_MULTIPLIER = 2.0
        const val NIGHT_ON_CALL_MULTIPLIER = 3.0
        const val DAY_MULTIPLIER = 1.5
        const val NIGHT_MULTIPLIER = 2.0
    }
}
