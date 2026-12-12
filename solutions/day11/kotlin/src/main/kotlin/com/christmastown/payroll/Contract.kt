package com.christmastown.payroll

object Contract {

    fun check(elf: Elf) {
        if (elf.baseRate <= 0) {
            throw IllegalArgumentException("No valid contract for ${elf.id}")
        }
    }
}
