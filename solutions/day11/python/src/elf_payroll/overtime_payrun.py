from elf_payroll import contract, on_call_pay
from elf_payroll.elf import Elf
from elf_payroll.pay import Pay
from elf_payroll.week import Week

DAY_ON_CALL_MULTIPLIER = 2.0
NIGHT_ON_CALL_MULTIPLIER = 3.0
DAY_MULTIPLIER = 1.5
NIGHT_MULTIPLIER = 2.0


class OvertimePayrun:
    """Pays the timesheets that the regular runs refuse because they are above the weekly cap."""

    def pay(self, elf: Elf, week: Week) -> Pay:
        contract.check(elf)

        if on_call_pay.can_apply_to(elf, week):
            multiplier = NIGHT_ON_CALL_MULTIPLIER if elf.works_nights else DAY_ON_CALL_MULTIPLIER
            amount = elf.logged_hours * elf.base_rate * multiplier
            return Pay(elf.id, week, round(amount, 2), "ON-CALL")

        rate = elf.base_rate * (NIGHT_MULTIPLIER if elf.works_nights else DAY_MULTIPLIER)
        amount = elf.logged_hours * rate
        return Pay(elf.id, week, round(amount, 2), "OT")
