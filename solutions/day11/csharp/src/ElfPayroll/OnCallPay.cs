namespace ChristmasTown.Payroll;

/// <summary>Pay regime of the elves on call during Christmas Eve week, whichever run would normally pay them.</summary>
internal static class OnCallPay
{
    private const double MinimumRestHours = 11;

    public static bool CanApplyTo(Elf elf, Week week)
    {
        if (!(elf.OnCall && week.HasChristmasEve())) return false;
        
        return elf.RestHours < MinimumRestHours 
            ? throw new InvalidOperationException("Not enough rest for " + elf.Id) 
            : true;
    }
}
