namespace ChristmasTown.LetterRoute;

internal sealed record Child(string Name, string Town, int Age, string Status)
{
    public bool Naughty => Status == "naughty";
}
