namespace ChristmasTown.Payroll;

public record Week(DateOnly Start)
{
    public bool Includes(DateOnly day) => day >= Start && day < Start.AddDays(7);

    public bool HasChristmasEve() => Includes(new DateOnly(Start.Year, 12, 24));

    public override string ToString() => $"week of {Start:yyyy-MM-dd}";
}
