namespace ChristmasTown.Payroll;

public interface IPayrun
{
    Pay Run(Elf elf, Week week);
}
