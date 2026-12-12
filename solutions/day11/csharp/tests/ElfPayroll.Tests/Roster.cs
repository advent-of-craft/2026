namespace ChristmasTown.Payroll;

internal static class Roster
{
    public static readonly Week PeakWeek = new(new DateOnly(2026, 12, 7));
    public static readonly Week ChristmasWeek = new(new DateOnly(2026, 12, 21));

    public static readonly Elf Pip = new("e01", "Pip", 12.00, 38, 14, false, false);
    public static readonly Elf Tinsel = new("e02", "Tinsel", 14.50, 40, 12, false, true);
    public static readonly Elf Jingle = new("e03", "Jingle", 11.00, 46, 11, false, false);
    public static readonly Elf Holly = new("e04", "Holly", 13.00, 36, 15, true, false);
    public static readonly Elf Sprout = new("e05", "Sprout", 12.50, 44, 10, true, true);
    public static readonly Elf Bramble = new("e06", "Bramble", 15.00, 52, 9, false, false);
    public static readonly Elf Nutmeg = new("e07", "Nutmeg", 12.00, 50, 12, true, true);

    public static readonly IReadOnlyList<Elf> DayElves = [Pip, Tinsel, Jingle, Bramble];
    public static readonly IReadOnlyList<Elf> NightElves = [Holly, Sprout, Nutmeg];
    public static readonly IReadOnlyList<Elf> HeavyTimesheets = [Bramble, Nutmeg];
    public static readonly IReadOnlyList<Elf> OnCallElves = [Tinsel, Sprout, Nutmeg];
}
