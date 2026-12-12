package com.christmastown.payroll

import java.time.LocalDate

data class Week(val start: LocalDate) {

    fun includes(day: LocalDate): Boolean = !day.isBefore(start) && day.isBefore(start.plusDays(7))

    fun hasChristmasEve(): Boolean = includes(LocalDate.of(start.year, 12, 24))

    override fun toString(): String = "week of $start"
}
