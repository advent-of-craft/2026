from elf_payroll import contract, on_call_pay, weekly_cap
from elf_payroll.elf import Elf
from elf_payroll.pay import Pay
from elf_payroll.week import Week

HOURS_PER_WEEK = 40
ON_CALL_MULTIPLIER = 3.0
NIGHT_DIFFERENTIAL = 0.8


class NightShiftPayrun:
    """Weekly run for the elves working nights, outside the peak season."""

    def pay(self, elf: Elf, week: Week) -> Pay:
        contract.check(elf)

        if on_call_pay.can_apply_to(elf, week):
            amount = elf.logged_hours * elf.base_rate * ON_CALL_MULTIPLIER
            return Pay(elf.id, week, round(amount, 2), "ON-CALL")

        weekly_cap.check(elf)

        hours = min(elf.logged_hours, HOURS_PER_WEEK)
        rate = elf.base_rate + NIGHT_DIFFERENTIAL
        amount = hours * rate
        return Pay(elf.id, week, round(amount, 2), "REG")
