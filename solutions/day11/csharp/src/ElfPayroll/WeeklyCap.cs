namespace ChristmasTown.Payroll;

internal static class WeeklyCap
{
    public const double Hours = 48;

    public static void Check(Elf elf)
    {
        if (elf.LoggedHours > Hours)
        {
            throw new InvalidOperationException("Timesheet above weekly cap for " + elf.Id);
        }
    }
}
