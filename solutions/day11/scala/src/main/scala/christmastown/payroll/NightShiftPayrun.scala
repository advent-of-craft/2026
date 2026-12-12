package christmastown.payroll

/** Weekly run for the elves working nights, outside the peak season. */
class NightShiftPayrun extends Payrun:

  private val HoursPerWeek = 40.0
  private val OnCallMultiplier = 3.0
  private val NightDifferential = 0.8

  override def pay(elf: Elf, week: Week): Pay =
    Contract.check(elf)

    if OnCallPay.canApplyTo(elf, week) then
      val amount = elf.loggedHours * elf.baseRate * OnCallMultiplier
      return Pay(elf.id, week, math.round(amount * 100.0) / 100.0, "ON-CALL")

    WeeklyCap.check(elf)

    val hours = math.min(elf.loggedHours, HoursPerWeek)
    val rate = elf.baseRate + NightDifferential
    val amount = hours * rate
    Pay(elf.id, week, math.round(amount * 100.0) / 100.0, "REG")
