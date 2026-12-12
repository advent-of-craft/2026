from typing import Protocol

from elf_payroll.elf import Elf
from elf_payroll.pay import Pay
from elf_payroll.week import Week


class Payrun(Protocol):
    def pay(self, elf: Elf, week: Week) -> Pay: ...
