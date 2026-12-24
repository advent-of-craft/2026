namespace ChristmasTown.LetterRoute;

internal sealed record Slip(Child Child, Toy Toy, Workshop Workshop)
{
    private const int Budget = 40;
    private const int SignatureThreshold = 30;

    public string Key => Names.Key(Child.Name, Child.Town);

    public bool NeedsASignature => Toy.Price > SignatureThreshold;

    public string? Refusal() =>
        NaughtyGetsOnlyCoal()
        ?? NiceNeverGetsCoal()
        ?? WithinBudget()
        ?? OldEnough()
        ?? WorkshopBuildsIt()
        ?? WorkshopHasAFreeSlot();

    private string? NaughtyGetsOnlyCoal() =>
        Child.Naughty && !Toy.Coal
            ? $"the Register says {Child.Name} is naughty: coal, no discussion."
            : null;

    private string? NiceNeverGetsCoal() =>
        !Child.Naughty && Toy.Coal
            ? $"the Register says {Child.Name} is nice: coal is for naughty children only."
            : null;

    private string? WithinBudget() =>
        Toy.Price > Budget
            ? $"{Toy.Name} costs {Toy.Price} snow-coins, over the {Budget} snow-coin budget."
            : null;

    private string? OldEnough() =>
        Child.Age < Toy.FromAge
            ? $"{Toy.Name} is from age {Toy.FromAge}, the Register says {Child.Name} is {Child.Age}."
            : null;

    private string? WorkshopBuildsIt() =>
        !Workshop.CanBuild(Toy.Name)
            ? $"{Workshop.Name} does not build {Toy.Name}."
            : null;

    private string? WorkshopHasAFreeSlot() =>
        Workshop.FreeSlots == 0
            ? $"{Workshop.Name} has no free slot."
            : null;
}
