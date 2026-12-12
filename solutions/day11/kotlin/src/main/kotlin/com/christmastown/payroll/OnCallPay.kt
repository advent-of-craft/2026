package com.christmastown.payroll

/** Pay regime of the elves on call during Christmas Eve week, whichever run would normally pay them. */
object OnCallPay {

    private const val MINIMUM_REST_HOURS = 11.0

    fun canApplyTo(elf: Elf, week: Week): Boolean {
        if (!(elf.onCall && week.hasChristmasEve())) {
            return false
        }
        if (elf.restHours < MINIMUM_REST_HOURS) {
            throw IllegalStateException("Not enough rest for ${elf.id}")
        }
        return true
    }
}
