package christmastown.payroll

object Contract:

  def check(elf: Elf): Unit =
    if elf.baseRate <= 0 then throw IllegalArgumentException(s"No valid contract for ${elf.id}")
