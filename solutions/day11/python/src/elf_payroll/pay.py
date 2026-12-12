from dataclasses import dataclass

from elf_payroll.week import Week


@dataclass(frozen=True)
class Pay:
    elf_id: str
    week: Week
    amount: float
    kind: str
