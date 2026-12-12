package com.christmastown.payroll

import java.time.LocalDate

object Roster {
    val PEAK_WEEK = Week(LocalDate.of(2026, 12, 7))
    val CHRISTMAS_WEEK = Week(LocalDate.of(2026, 12, 21))

    val PIP = Elf("e01", "Pip", 12.00, 38.0, 14.0, worksNights = false, onCall = false)
    val TINSEL = Elf("e02", "Tinsel", 14.50, 40.0, 12.0, worksNights = false, onCall = true)
    val JINGLE = Elf("e03", "Jingle", 11.00, 46.0, 11.0, worksNights = false, onCall = false)
    val HOLLY = Elf("e04", "Holly", 13.00, 36.0, 15.0, worksNights = true, onCall = false)
    val SPROUT = Elf("e05", "Sprout", 12.50, 44.0, 10.0, worksNights = true, onCall = true)
    val BRAMBLE = Elf("e06", "Bramble", 15.00, 52.0, 9.0, worksNights = false, onCall = false)
    val NUTMEG = Elf("e07", "Nutmeg", 12.00, 50.0, 12.0, worksNights = true, onCall = true)

    val DAY_ELVES = listOf(PIP, TINSEL, JINGLE, BRAMBLE)
    val NIGHT_ELVES = listOf(HOLLY, SPROUT, NUTMEG)
    val HEAVY_TIMESHEETS = listOf(BRAMBLE, NUTMEG)
    val ON_CALL_ELVES = listOf(TINSEL, SPROUT, NUTMEG)
}
