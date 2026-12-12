package christmastown.payroll

/** Regular weekly run for the day-shift elves. */
class StandardPayrun extends Payrun:

  private val HoursPerWeek = 40.0
  private val OnCallMultiplier = 2.0

  override def pay(elf: Elf, week: Week): Pay =
    Contract.check(elf)

    if OnCallPay.canApplyTo(elf, week) then
      val amount = elf.loggedHours * elf.baseRate * OnCallMultiplier
      return Pay(elf.id, week, math.round(amount * 100.0) / 100.0, "ON-CALL")

    WeeklyCap.check(elf)

    val hours = math.min(elf.loggedHours, HoursPerWeek)
    val amount = hours * elf.baseRate
    Pay(elf.id, week, math.round(amount * 100.0) / 100.0, "REG")
