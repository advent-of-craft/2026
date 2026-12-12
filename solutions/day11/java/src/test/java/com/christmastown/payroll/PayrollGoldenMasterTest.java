package com.christmastown.payroll;

import static com.christmastown.payroll.Roster.CHRISTMAS_WEEK;
import static com.christmastown.payroll.Roster.DAY_ELVES;
import static com.christmastown.payroll.Roster.HEAVY_TIMESHEETS;
import static com.christmastown.payroll.Roster.NIGHT_ELVES;
import static com.christmastown.payroll.Roster.PEAK_WEEK;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;

class PayrollGoldenMasterTest {

    @Test
    void payrunsKeepPayingTheSameWay() throws IOException {
        verify("payroll", allRuns(PEAK_WEEK));
    }

    @Test
    void christmasEveWeek() throws IOException {
        verify("christmas-week", allRuns(CHRISTMAS_WEEK));
    }

    private static String allRuns(Week week) {
        StringBuilder out = new StringBuilder();
        section(out, "standard", new StandardPayrun(), DAY_ELVES, week);
        section(out, "night shift", new NightShiftPayrun(), NIGHT_ELVES, week);
        section(out, "peak season", new PeakSeasonPayrun(), DAY_ELVES, week);
        section(out, "peak season, night elves", new PeakSeasonPayrun(), NIGHT_ELVES, week);
        section(out, "overtime", new OvertimePayrun(), HEAVY_TIMESHEETS, week);
        return out.toString();
    }

    private static void section(StringBuilder out, String title, Payrun payrun, List<Elf> elves, Week week) {
        out.append("# ").append(title).append('\n');
        for (Elf elf : elves) {
            out.append(elf.id()).append(' ').append(render(payrun, elf, week)).append('\n');
        }
    }

    private static String render(Payrun payrun, Elf elf, Week week) {
        try {
            Pay pay = payrun.pay(elf, week);
            return String.format(Locale.ROOT, "%s %.2f", pay.kind(), pay.amount());
        } catch (RuntimeException refused) {
            return "REFUSED " + refused.getMessage();
        }
    }

    private static void verify(String name, String actual) throws IOException {
        Path approvedFile = Path.of("src/test/resources/" + name + ".approved.txt");
        Path receivedFile = Path.of("src/test/resources/" + name + ".received.txt");
        if (!Files.exists(approvedFile)) {
            Files.writeString(receivedFile, actual, StandardCharsets.UTF_8);
            fail("No approved file yet. Review " + receivedFile + " and rename it to " + approvedFile);
        }
        String approved = Files.readString(approvedFile, StandardCharsets.UTF_8).replace("\r\n", "\n");
        if (!approved.equals(actual)) {
            Files.writeString(receivedFile, actual, StandardCharsets.UTF_8);
        } else {
            Files.deleteIfExists(receivedFile);
        }
        assertEquals(approved, actual);
    }
}
