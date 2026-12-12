package christmastown.payroll

object WeeklyCap:

  val Hours: Double = 48

  def check(elf: Elf): Unit =
    if elf.loggedHours > Hours then throw IllegalStateException(s"Timesheet above weekly cap for ${elf.id}")
