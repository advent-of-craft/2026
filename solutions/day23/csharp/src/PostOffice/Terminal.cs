namespace ChristmasTown.LetterRoute;

public interface ITerminal
{
    /// <summary>Asks a person at a real keyboard. Null when nobody is sitting at a terminal.</summary>
    string? Ask(string question);
}

internal sealed class SystemTerminal : ITerminal
{
    public string? Ask(string question)
    {
        if (Console.IsInputRedirected || Console.IsOutputRedirected)
        {
            return null;
        }
        Console.Write(question);
        return Console.ReadLine();
    }
}
