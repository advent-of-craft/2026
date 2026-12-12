package com.christmastown.payroll

data class Elf(
    val id: String,
    val name: String,
    val baseRate: Double,
    val loggedHours: Double,
    val restHours: Double,
    val worksNights: Boolean,
    val onCall: Boolean,
)
