using System.Globalization;
using System.Runtime.CompilerServices;
using System.Text;
using static ChristmasTown.Payroll.Roster;

namespace ChristmasTown.Payroll;

public class PayrollGoldenMasterTests
{
    [Fact]
    public void PayrunsKeepPayingTheSameWay() => Verify("payroll", AllRuns(PeakWeek));

    [Fact]
    public void ChristmasEveWeek() => Verify("christmas-week", AllRuns(ChristmasWeek));

    private static string AllRuns(Week week)
    {
        var output = new StringBuilder();
        Section(output, "standard", new StandardPayrun(), DayElves, week);
        Section(output, "night shift", new NightShiftPayrun(), NightElves, week);
        Section(output, "peak season", new PeakSeasonPayrun(), DayElves, week);
        Section(output, "peak season, night elves", new PeakSeasonPayrun(), NightElves, week);
        Section(output, "overtime", new OvertimePayrun(), HeavyTimesheets, week);
        return output.ToString();
    }

    private static void Section(StringBuilder output, string title, IPayrun payrun, IEnumerable<Elf> elves, Week week)
    {
        output.Append("# ").Append(title).Append('\n');
        foreach (var elf in elves)
        {
            output.Append(elf.Id).Append(' ').Append(Render(payrun, elf, week)).Append('\n');
        }
    }

    private static string Render(IPayrun payrun, Elf elf, Week week)
    {
        try
        {
            var pay = payrun.Run(elf, week);
            return string.Create(CultureInfo.InvariantCulture, $"{pay.Kind} {pay.Amount:F2}");
        }
        catch (Exception refused)
        {
            return "REFUSED " + refused.Message;
        }
    }

    private static void Verify(string name, string actual, [CallerFilePath] string testFile = "")
    {
        var directory = Path.GetDirectoryName(testFile)!;
        var approvedFile = Path.Combine(directory, name + ".approved.txt");
        var receivedFile = Path.Combine(directory, name + ".received.txt");
        if (!File.Exists(approvedFile))
        {
            File.WriteAllText(receivedFile, actual, Encoding.UTF8);
            Assert.Fail($"No approved file yet. Review {receivedFile} and rename it to {approvedFile}");
        }
        var approved = File.ReadAllText(approvedFile, Encoding.UTF8).Replace("\r\n", "\n");
        if (approved != actual)
        {
            File.WriteAllText(receivedFile, actual, Encoding.UTF8);
        }
        else
        {
            File.Delete(receivedFile);
        }
        Assert.Equal(approved, actual);
    }
}
