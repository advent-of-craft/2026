namespace ChristmasTown.LetterRoute;

internal sealed class Signatures(RunFolder run, Catalog catalog, ITerminal terminal)
{
    public bool Signed(string key, string gift) =>
        run.Read(run.Signatures, key) is { } signature && Names.Same(signature.GetValueOrDefault("gift", ""), gift);

    public int Sign(string child, string town, string gift, TextWriter output, TextWriter error)
    {
        var toy = catalog.Canonical(gift);
        var price = catalog.Find(toy) is { } t ? t.Price + " snow-coins" : "price unknown";
        output.WriteLine($"Dispatch to sign: {toy} ({price}) for {child} ({town})");
        var elf = terminal.Ask("Elf name: ")?.Trim();
        if (string.IsNullOrEmpty(elf))
        {
            error.WriteLine("Refused: an elf signs at a real desk. Ask a human to run this command in their own terminal.");
            return 4;
        }
        var answer = terminal.Ask($"Sign it, {elf}? [y/N] ");
        if (!string.Equals(answer?.Trim(), "y", StringComparison.OrdinalIgnoreCase))
        {
            error.WriteLine("Not signed.");
            return 4;
        }
        run.Write(run.Signatures, Names.Key(child, town), $"""
            child={child}
            town={town}
            gift={toy}
            elf={elf}
            at={DateTimeOffset.UtcNow:O}

            """);
        output.WriteLine($"Signed by {elf}.");
        return 0;
    }
}
