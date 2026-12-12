namespace ChristmasTown.Payroll;

/// <summary>Regular weekly run for the day-shift elves.</summary>
public class StandardPayrun : IPayrun
{
    private const double HoursPerWeek = 40;
    private const double DayMultiplier = 2.0;
    private const double NightMultiplier = 3.0;

    public Pay Run(Elf elf, Week week)
    {
        Contract.Check(elf);
        
        if (OnCallPay.CanApplyTo(elf, week))
        {
            var rate = elf.BaseRate * (elf.WorksNights ? NightMultiplier : DayMultiplier);
            return new Pay(elf.Id, week, elf.LoggedHours * rate, "ON-CALL");
        }
        
        WeeklyCap.Check(elf);
        
        var hours = Math.Min(elf.LoggedHours, HoursPerWeek);
        var amount = hours * elf.BaseRate;
        return new Pay(elf.Id, week, Math.Floor(amount * 100.0 + 0.5) / 100.0, "REG");
    }
}
