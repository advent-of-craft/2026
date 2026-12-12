namespace ChristmasTown.Payroll;

/// <summary>Pays the timesheets that the regular runs refuse because they are above the weekly cap.</summary>
public class OvertimePayrun : IPayrun
{
    private const double DayOnCallMultiplier = 2.0;
    private const double NightOnCallMultiplier = 3.0;
    private const double DayMultiplier = 1.5;
    private const double NightMultiplier = 2.0;

    public Pay Run(Elf elf, Week week)
    {
        Contract.Check(elf);

        if (OnCallPay.CanApplyTo(elf, week))
        {
            var multiplier = elf.WorksNights ? NightOnCallMultiplier : DayOnCallMultiplier;
            var onCallAmount = elf.LoggedHours * elf.BaseRate * multiplier;
            return new Pay(elf.Id, week, Math.Floor(onCallAmount * 100.0 + 0.5) / 100.0, "ON-CALL");
        }

        var rate = elf.BaseRate * (elf.WorksNights ? NightMultiplier : DayMultiplier);
        var amount = elf.LoggedHours * rate;
        return new Pay(elf.Id, week, Math.Floor(amount * 100.0 + 0.5) / 100.0, "OT");
    }
}
