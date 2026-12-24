namespace ChristmasTown.LetterRoute;

internal sealed record Toy(string Name, int Price, int FromAge)
{
    public bool Coal => Name == "coal";
}
