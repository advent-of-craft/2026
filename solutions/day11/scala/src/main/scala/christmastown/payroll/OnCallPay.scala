package christmastown.payroll

/** Pay regime of the elves on call during Christmas Eve week, whichever run would normally pay them. */
object OnCallPay:

  private val MinimumRestHours = 11.0

  def canApplyTo(elf: Elf, week: Week): Boolean =
    if !(elf.onCall && week.hasChristmasEve) then return false
    if elf.restHours < MinimumRestHours then throw IllegalStateException(s"Not enough rest for ${elf.id}")
    true
