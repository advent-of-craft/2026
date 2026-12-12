package com.christmastown.payroll

interface Payrun {
    fun pay(elf: Elf, week: Week): Pay
}
