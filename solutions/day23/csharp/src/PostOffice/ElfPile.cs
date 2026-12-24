namespace ChristmasTown.LetterRoute;

internal sealed class ElfPile(RunFolder run)
{
    public int Put(string child, string town, string reason, TextWriter output)
    {
        run.Write(run.ElfPile, Names.Key(child, town), $"""
            child={child}
            town={town}
            reason={reason}

            """);
        output.WriteLine($"On the \"for an elf\" pile: {child} ({town})");
        return 0;
    }
}
