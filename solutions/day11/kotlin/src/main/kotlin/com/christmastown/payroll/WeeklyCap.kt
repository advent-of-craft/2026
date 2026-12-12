package com.christmastown.payroll

object WeeklyCap {

    const val HOURS = 48.0

    fun check(elf: Elf) {
        if (elf.loggedHours > HOURS) {
            throw IllegalStateException("Timesheet above weekly cap for ${elf.id}")
        }
    }
}
