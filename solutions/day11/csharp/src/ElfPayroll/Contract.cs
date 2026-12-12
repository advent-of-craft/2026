namespace ChristmasTown.Payroll;

internal static class Contract
{
    public static void Check(Elf elf)
    {
        if (elf.BaseRate <= 0)
        {
            throw new ArgumentException("No valid contract for " + elf.Id);
        }
    }
}
