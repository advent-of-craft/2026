from elf_payroll.elf import Elf

HOURS = 48


def check(elf: Elf) -> None:
    if elf.logged_hours > HOURS:
        raise RuntimeError(f"Timesheet above weekly cap for {elf.id}")
