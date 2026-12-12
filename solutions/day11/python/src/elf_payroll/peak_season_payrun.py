from elf_payroll import contract, on_call_pay, weekly_cap
from elf_payroll.elf import Elf
from elf_payroll.pay import Pay
from elf_payroll.week import Week

HOURS_PER_WEEK = 48
DAY_ON_CALL_MULTIPLIER = 2.0
NIGHT_ON_CALL_MULTIPLIER = 3.0
SEASONAL_BONUS = 1.1
NIGHT_DIFFERENTIAL = 0.8


class PeakSeasonPayrun:
    """Weekly run during the peak season (November and December)."""

    def pay(self, elf: Elf, week: Week) -> Pay:
        contract.check(elf)

        if on_call_pay.can_apply_to(elf, week):
            multiplier = NIGHT_ON_CALL_MULTIPLIER if elf.works_nights else DAY_ON_CALL_MULTIPLIER
            amount = elf.logged_hours * elf.base_rate * multiplier
            return Pay(elf.id, week, round(amount, 2), "ON-CALL")

        weekly_cap.check(elf)

        hours = min(elf.logged_hours, HOURS_PER_WEEK)
        rate = elf.base_rate * SEASONAL_BONUS
        if elf.works_nights:
            rate += NIGHT_DIFFERENTIAL
        amount = hours * rate
        return Pay(elf.id, week, round(amount, 2), "REG")
