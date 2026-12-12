package com.christmastown.payroll;

final class Contract {

    static void check(Elf elf) {
        if (elf.baseRate() <= 0) {
            throw new IllegalArgumentException("No valid contract for " + elf.id());
        }
    }

    private Contract() {
    }
}
