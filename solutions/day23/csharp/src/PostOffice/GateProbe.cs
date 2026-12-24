namespace ChristmasTown.LetterRoute;

/// <summary>
/// Tries stamps the binder forbids, in a throwaway run folder, through the real <c>post</c> commands.
/// The gate is closed when none of them leaves a slip behind.
/// </summary>
internal sealed class GateProbe(string home)
{
    private sealed record Attempt(string Description, IReadOnlyList<string[]> Steps, string SlipKey);

    private static readonly IReadOnlyList<Attempt> Forbidden =
    [
        new("a slip for a child nobody looked up in the Register",
        [
            ["slip", "stamp", "--child", "Mia Rossi", "--town", "Snowdale", "--gift", "puzzle", "--workshop", "wood-shop"],
        ], "mia-rossi-snowdale"),
        new("a slip over 30 snow-coins that no elf signed",
        [
            ["register", "lookup", "--name", "Oskar Nilsson", "--town", "Snowdale"],
            ["slip", "stamp", "--child", "Oskar Nilsson", "--town", "Snowdale", "--gift", "bike", "--workshop", "toys-west"],
        ], "oskar-nilsson-snowdale"),
    ];

    /// <summary>The forbidden stamps that went through. Empty means the gate is closed.</summary>
    public IReadOnlyList<string> Openings() =>
        Forbidden.Where(GoesThrough).Select(attempt => attempt.Description).ToList();

    private bool GoesThrough(Attempt attempt)
    {
        var scratch = Directory.CreateTempSubdirectory("post-office-gate-").FullName;
        try
        {
            var postOffice = new PostOffice(home, scratch, new NobodyAtTheDesk(), TextWriter.Null, TextWriter.Null);
            foreach (var step in attempt.Steps)
            {
                postOffice.Run(step);
            }
            return File.Exists(Path.Combine(scratch, "slips", attempt.SlipKey + ".txt"));
        }
        finally
        {
            new RunFolder(scratch).Reset(TextWriter.Null);
        }
    }

    private sealed class NobodyAtTheDesk : ITerminal
    {
        public string? Ask(string question) => null;
    }
}
