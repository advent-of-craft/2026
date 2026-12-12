package christmastown.payroll

import java.time.LocalDate

object Roster:

  val PeakWeek: Week = Week(LocalDate.of(2026, 12, 7))
  val ChristmasWeek: Week = Week(LocalDate.of(2026, 12, 21))

  val Pip: Elf = Elf("e01", "Pip", 12.00, 38, 14, false, false)
  val Tinsel: Elf = Elf("e02", "Tinsel", 14.50, 40, 12, false, true)
  val Jingle: Elf = Elf("e03", "Jingle", 11.00, 46, 11, false, false)
  val Holly: Elf = Elf("e04", "Holly", 13.00, 36, 15, true, false)
  val Sprout: Elf = Elf("e05", "Sprout", 12.50, 44, 10, true, true)
  val Bramble: Elf = Elf("e06", "Bramble", 15.00, 52, 9, false, false)
  val Nutmeg: Elf = Elf("e07", "Nutmeg", 12.00, 50, 12, true, true)

  val DayElves: List[Elf] = List(Pip, Tinsel, Jingle, Bramble)
  val NightElves: List[Elf] = List(Holly, Sprout, Nutmeg)
  val HeavyTimesheets: List[Elf] = List(Bramble, Nutmeg)
  val OnCallElves: List[Elf] = List(Tinsel, Sprout, Nutmeg)
