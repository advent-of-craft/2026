from elf_payroll.elf import Elf


def check(elf: Elf) -> None:
    if elf.base_rate <= 0:
        raise ValueError(f"No valid contract for {elf.id}")
