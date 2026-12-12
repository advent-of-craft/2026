package christmastown.payroll

import java.time.LocalDate

final case class Week(start: LocalDate):

  def includes(day: LocalDate): Boolean =
    !day.isBefore(start) && day.isBefore(start.plusDays(7))

  def hasChristmasEve: Boolean =
    includes(LocalDate.of(start.getYear, 12, 24))

  override def toString: String = s"week of $start"
