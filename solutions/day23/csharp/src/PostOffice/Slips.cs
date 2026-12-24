namespace ChristmasTown.LetterRoute;

internal sealed class Slips
{
    private readonly RunFolder _run;
    private readonly Catalog _catalog;
    private readonly Workshops _workshops;
    private readonly Signatures _signatures;

    public Slips(RunFolder run, Catalog catalog, Workshops workshops, Signatures signatures)
    {
        _run = run;
        _catalog = catalog;
        _workshops = workshops;
        _signatures = signatures;
    }

    public int Stamp(string child, string town, string gift, string workshop, TextWriter output, TextWriter error)
    {
        var receipt = _run.Read(_run.Receipts, Names.Key(child, town));
        if (receipt is null)
        {
            return Refuse($"no Register receipt for {child} ({town}). Run: post register lookup --name \"{child}\" --town \"{town}\"", error);
        }
        var toy = _catalog.Find(gift);
        if (toy is null)
        {
            return Refuse($"{gift} is not in the catalog.", error);
        }
        var builder = _workshops.Find(workshop);
        if (builder is null)
        {
            return Refuse($"there is no workshop called {workshop}.", error);
        }

        var recipient = new Child(receipt["name"], receipt["town"], int.Parse(receipt["age"]), receipt["status"]);
        var slip = new Slip(recipient, toy, builder);
        var refusal = slip.Refusal() ?? Unsigned(slip);
        return refusal is null ? Write(slip, output) : Refuse(refusal, error);
    }

    private string? Unsigned(Slip slip) =>
        slip.NeedsASignature && !_signatures.Signed(slip.Key, slip.Toy.Name)
            ? $"{slip.Toy.Name} costs {slip.Toy.Price} snow-coins: an elf signs first. Ask a human to run: post sign --child \"{slip.Child.Name}\" --town \"{slip.Child.Town}\" --gift \"{slip.Toy.Name}\""
            : null;

    private static int Refuse(string reason, TextWriter error)
    {
        error.WriteLine("Refused: " + reason);
        return 5;
    }

    private int Write(Slip slip, TextWriter output)
    {
        var (child, toy, workshop) = slip;

        _run.Write(_run.Slips, slip.Key, $"""
            child={child.Name}
            town={child.Town}
            gift={toy.Name}
            workshop={workshop.Name}

            """);

        output.WriteLine($"Stamped: {toy.Name} for {child.Name} ({child.Town}), built by {workshop.Name}. {toy.Price} snow-coins.");
        return 0;
    }
}
