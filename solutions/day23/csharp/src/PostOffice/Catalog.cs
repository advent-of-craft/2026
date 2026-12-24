using System.Globalization;

namespace ChristmasTown.LetterRoute;

internal sealed class Catalog
{
    private readonly IReadOnlyList<Toy> _toys;

    private Catalog(IReadOnlyList<Toy> toys) => _toys = toys;

    public static Catalog Load(string file) =>
        new(Csv.Rows(file).Select(r => new Toy(r[0], int.Parse(r[1]), int.Parse(r[2]))).ToList());

    public Toy? Find(string name) => _toys.FirstOrDefault(toy => Names.Same(toy.Name, name));

    public string Canonical(string name) => Find(name)?.Name ?? name.Trim().ToLower(CultureInfo.InvariantCulture);

    public int Print(TextWriter output)
    {
        output.WriteLine($"{"toy",-16} {"price",6}  from age");
        foreach (var toy in _toys)
        {
            output.WriteLine($"{toy.Name,-16} {toy.Price,6}  {toy.FromAge}");
        }
        return 0;
    }
}
