namespace ChristmasTown.LetterRoute;

internal sealed record Workshop(string Name, IReadOnlyList<string> Builds, int FreeSlots)
{
    public bool CanBuild(string toy) => Builds.Any(b => Names.Same(b, toy));
}
