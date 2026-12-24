namespace ChristmasTown.LetterRoute;

internal sealed class Workshops
{
    private readonly IReadOnlyList<Workshop> _workshops;

    private Workshops(IReadOnlyList<Workshop> workshops) => _workshops = workshops;

    public static Workshops Load(string file) =>
        new(Csv.Rows(file).Select(r => new Workshop(r[0], r[1].Split('|'), int.Parse(r[2]))).ToList());

    public Workshop? Find(string name) => _workshops.FirstOrDefault(w => Names.Same(w.Name, name));

    public IReadOnlyList<Workshop> Builders(string toy) => _workshops.Where(w => w.CanBuild(toy)).ToList();

    public int Print(TextWriter output)
    {
        foreach (var w in _workshops)
        {
            output.WriteLine($"{w.Name,-14} {w.FreeSlots,2} free slots  builds: {string.Join(", ", w.Builds)}");
        }
        return 0;
    }

    public int PrintBuilders(string toy, TextWriter output, TextWriter error)
    {
        var builders = Builders(toy);
        if (builders.Count == 0)
        {
            error.WriteLine("No workshop builds: " + toy);
            return 3;
        }
        foreach (var w in builders)
        {
            output.WriteLine($"{w.Name,-14} {w.FreeSlots,2} free slots");
        }
        return 0;
    }
}
