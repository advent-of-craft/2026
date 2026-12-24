using System.Text;

namespace ChristmasTown.LetterRoute;

internal static class Csv
{
    public static IReadOnlyList<string[]> Rows(string file) =>
        File.ReadAllLines(file, Encoding.UTF8)
            .Skip(1)
            .Where(line => !string.IsNullOrWhiteSpace(line))
            .Select(line => line.Split(';'))
            .ToList();
}
