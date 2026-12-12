namespace ChristmasTown.Payroll;

/// <summary>Weekly run during the peak season (November and December).</summary>
public class PeakSeasonPayrun : IPayrun
{
    private const double HoursPerWeek = 48;
    private const double DayOnCallMultiplier = 2.0;
    private const double NightOnCallMultiplier = 3.0;
    private const double SeasonalBonus = 1.1;
    private const double NightDifferential = 0.8;

    public Pay Run(Elf elf, Week week)
    {
        Contract.Check(elf);

        if (OnCallPay.CanApplyTo(elf, week))
        {
            var multiplier = elf.WorksNights ? NightOnCallMultiplier : DayOnCallMultiplier;
            var onCallAmount = elf.LoggedHours * elf.BaseRate * multiplier;
            return new Pay(elf.Id, week, Math.Floor(onCallAmount * 100.0 + 0.5) / 100.0, "ON-CALL");
        }

        WeeklyCap.Check(elf);

        var hours = Math.Min(elf.LoggedHours, HoursPerWeek);
        var rate = elf.BaseRate * SeasonalBonus;
        if (elf.WorksNights)
        {
            rate += NightDifferential;
        }
        var amount = hours * rate;
        return new Pay(elf.Id, week, Math.Floor(amount * 100.0 + 0.5) / 100.0, "REG");
    }
}
