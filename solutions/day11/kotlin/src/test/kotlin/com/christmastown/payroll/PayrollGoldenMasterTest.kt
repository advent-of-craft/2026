package com.christmastown.payroll

import com.christmastown.payroll.Roster.CHRISTMAS_WEEK
import com.christmastown.payroll.Roster.DAY_ELVES
import com.christmastown.payroll.Roster.HEAVY_TIMESHEETS
import com.christmastown.payroll.Roster.NIGHT_ELVES
import com.christmastown.payroll.Roster.PEAK_WEEK
import java.nio.file.Files
import java.nio.file.Path
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.fail

class PayrollGoldenMasterTest {

    @Test
    fun payrunsKeepPayingTheSameWay() {
        verify("payroll", allRuns(PEAK_WEEK))
    }

    @Test
    fun christmasEveWeek() {
        verify("christmas-week", allRuns(CHRISTMAS_WEEK))
    }

    private fun allRuns(week: Week): String {
        val out = StringBuilder()
        section(out, "standard", StandardPayrun(), DAY_ELVES, week)
        section(out, "night shift", NightShiftPayrun(), NIGHT_ELVES, week)
        section(out, "peak season", PeakSeasonPayrun(), DAY_ELVES, week)
        section(out, "peak season, night elves", PeakSeasonPayrun(), NIGHT_ELVES, week)
        section(out, "overtime", OvertimePayrun(), HEAVY_TIMESHEETS, week)
        return out.toString()
    }

    private fun section(out: StringBuilder, title: String, payrun: Payrun, elves: List<Elf>, week: Week) {
        out.append("# ").append(title).append('\n')
        for (elf in elves) {
            out.append(elf.id).append(' ').append(render(payrun, elf, week)).append('\n')
        }
    }

    private fun render(payrun: Payrun, elf: Elf, week: Week): String =
        try {
            val pay = payrun.pay(elf, week)
            "%s %.2f".format(Locale.ROOT, pay.kind, pay.amount)
        } catch (refused: RuntimeException) {
            "REFUSED ${refused.message}"
        }

    private fun verify(name: String, actual: String) {
        val approvedFile = Path.of("src/test/resources/$name.approved.txt")
        val receivedFile = Path.of("src/test/resources/$name.received.txt")
        if (!Files.exists(approvedFile)) {
            Files.writeString(receivedFile, actual)
            fail("No approved file yet. Review $receivedFile and rename it to $approvedFile")
        }
        val approved = Files.readString(approvedFile).replace("\r\n", "\n")
        if (approved != actual) {
            Files.writeString(receivedFile, actual)
        } else {
            Files.deleteIfExists(receivedFile)
        }
        assertEquals(approved, actual)
    }
}
