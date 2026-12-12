"""Pay regime of the elves on call during Christmas Eve week, whichever run would normally pay them."""

from elf_payroll.elf import Elf
from elf_payroll.week import Week

MINIMUM_REST_HOURS = 11


def can_apply_to(elf: Elf, week: Week) -> bool:
    if not (elf.on_call and week.has_christmas_eve()):
        return False
    if elf.rest_hours < MINIMUM_REST_HOURS:
        raise RuntimeError(f"Not enough rest for {elf.id}")
    return True
