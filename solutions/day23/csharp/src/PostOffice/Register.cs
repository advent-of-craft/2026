namespace ChristmasTown.LetterRoute;

internal sealed class Register
{
    private readonly IReadOnlyList<Child> _children;
    private readonly RunFolder _run;

    private Register(IReadOnlyList<Child> children, RunFolder run)
    {
        _children = children;
        _run = run;
    }

    public static Register Load(string file, RunFolder run) =>
        new(Csv.Rows(file).Select(r => new Child(r[0], r[1], int.Parse(r[2]), r[3])).ToList(), run);

    public int Lookup(string name, string? town, TextWriter output, TextWriter error)
    {
        var matches = FindAll(name, town);
        if (matches.Count == 0)
        {
            error.WriteLine("Not in the Register: " + name + (town is null ? "" : " (" + town + ")"));
            return 3;
        }
        if (matches.Count > 1)
        {
            error.WriteLine($"Several children are called {name}: {string.Join(", ", matches.Select(match => match.Town))}. Look up again with --town.");
            return 4;
        }
        var child = matches[0];
        var receipt = _run.WriteReceipt(child);
        output.WriteLine($"{child.Name} ({child.Town}, {child.Age}): {child.Status}");
        output.WriteLine("receipt: " + _run.Relative(receipt));
        return 0;
    }

    private IReadOnlyList<Child> FindAll(string name, string? town) =>
        _children
            .Where(child => Names.Same(child.Name, name))
            .Where(child => town is null || Names.Same(child.Town, town))
            .ToList();
}
