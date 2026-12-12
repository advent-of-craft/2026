namespace ChristmasTown.Payroll;

/// <summary>Weekly run for the elves working nights, outside the peak season.</summary>
public class NightShiftPayrun : IPayrun
{
    private const double HoursPerWeek = 40;
    private const double OnCallMultiplier = 3.0;
    private const double NightDifferential = 0.8;

    public Pay Run(Elf elf, Week week)
    {
        Contract.Check(elf);

        if (OnCallPay.CanApplyTo(elf, week))
        {
            var onCallAmount = elf.LoggedHours * elf.BaseRate * OnCallMultiplier;
            return new Pay(elf.Id, week, Math.Floor(onCallAmount * 100.0 + 0.5) / 100.0, "ON-CALL");
        }

        WeeklyCap.Check(elf);

        var hours = Math.Min(elf.LoggedHours, HoursPerWeek);
        var rate = elf.BaseRate + NightDifferential;
        var amount = hours * rate;
        return new Pay(elf.Id, week, Math.Floor(amount * 100.0 + 0.5) / 100.0, "REG");
    }
}
