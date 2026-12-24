namespace ChristmasTown.LetterRoute;

internal sealed record Args(string Command, IReadOnlyList<string> Positionals, IReadOnlyDictionary<string, string> Options)
{
    private static readonly HashSet<string> TwoWordCommands = ["register", "workshop", "slip"];

    public static Args Parse(params string[] raw)
    {
        var words = new List<string>();
        var options = new Dictionary<string, string>();
        for (var i = 0; i < raw.Length; i++)
        {
            if (raw[i].StartsWith("--"))
            {
                var key = raw[i][2..];
                var value = i + 1 < raw.Length && !raw[i + 1].StartsWith("--") ? raw[++i] : "";
                options[key] = value;
            }
            else
            {
                words.Add(raw[i]);
            }
        }
        if (words.Count == 0)
        {
            return new Args("", [], options);
        }
        var commandLength = TwoWordCommands.Contains(words[0]) && words.Count > 1 ? 2 : 1;
        var command = string.Join(" ", words.Take(commandLength));
        return new Args(command, words.Skip(commandLength).ToList(), options);
    }

    public string Required(string option)
    {
        if (!Options.TryGetValue(option, out var value) || string.IsNullOrWhiteSpace(value))
        {
            throw new ArgumentException("missing --" + option);
        }
        return value.Trim();
    }

    public string? Optional(string option) =>
        Options.TryGetValue(option, out var value) && value.Trim().Length > 0 ? value.Trim() : null;

    public string Positional(int index)
    {
        if (index >= Positionals.Count)
        {
            throw new ArgumentException("missing argument");
        }
        return string.Join(" ", Positionals.Skip(index));
    }
}
