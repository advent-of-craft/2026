package christmastown.payroll

/** Pays the timesheets that the regular runs refuse because they are above the weekly cap. */
class OvertimePayrun extends Payrun:

  private val DayOnCallMultiplier = 2.0
  private val NightOnCallMultiplier = 3.0
  private val DayMultiplier = 1.5
  private val NightMultiplier = 2.0

  override def pay(elf: Elf, week: Week): Pay =
    Contract.check(elf)

    if OnCallPay.canApplyTo(elf, week) then
      val multiplier = if elf.worksNights then NightOnCallMultiplier else DayOnCallMultiplier
      val amount = elf.loggedHours * elf.baseRate * multiplier
      return Pay(elf.id, week, math.round(amount * 100.0) / 100.0, "ON-CALL")

    val rate = elf.baseRate * (if elf.worksNights then NightMultiplier else DayMultiplier)
    val amount = elf.loggedHours * rate
    Pay(elf.id, week, math.round(amount * 100.0) / 100.0, "OT")
