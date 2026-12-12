package christmastown.payroll

import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path}
import java.util.Locale
import scala.util.control.NonFatal

import christmastown.payroll.Roster.*

class PayrollGoldenMasterSuite extends munit.FunSuite:

  test("payruns keep paying the same way") {
    verify("payroll", allRuns(PeakWeek))
  }

  test("Christmas Eve week") {
    verify("christmas-week", allRuns(ChristmasWeek))
  }

  private def allRuns(week: Week): String =
    section("standard", StandardPayrun(), DayElves, week) +
      section("night shift", NightShiftPayrun(), NightElves, week) +
      section("peak season", PeakSeasonPayrun(), DayElves, week) +
      section("peak season, night elves", PeakSeasonPayrun(), NightElves, week) +
      section("overtime", OvertimePayrun(), HeavyTimesheets, week)

  private def section(title: String, payrun: Payrun, elves: List[Elf], week: Week): String =
    s"# $title\n" + elves.map(elf => s"${elf.id} ${render(payrun, elf, week)}\n").mkString

  private def render(payrun: Payrun, elf: Elf, week: Week): String =
    try
      val pay = payrun.pay(elf, week)
      "%s %.2f".formatLocal(Locale.ROOT, pay.kind, pay.amount)
    catch case NonFatal(refused) => s"REFUSED ${refused.getMessage}"

  private def verify(name: String, actual: String): Unit =
    val approvedFile = Path.of(s"src/test/resources/$name.approved.txt")
    val receivedFile = Path.of(s"src/test/resources/$name.received.txt")
    if !Files.exists(approvedFile) then
      Files.writeString(receivedFile, actual, StandardCharsets.UTF_8)
      fail(s"No approved file yet. Review $receivedFile and rename it to $approvedFile")
    val approved = Files.readString(approvedFile, StandardCharsets.UTF_8).replace("\r\n", "\n")
    if approved != actual then Files.writeString(receivedFile, actual, StandardCharsets.UTF_8)
    else Files.deleteIfExists(receivedFile)
    assertEquals(actual, approved)
