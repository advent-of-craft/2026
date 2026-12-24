using System.Text;

namespace ChristmasTown.LetterRoute;

internal sealed class RunFolder(string root)
{
    public string Receipts => Path.Combine(root, "receipts");

    public string Slips => Path.Combine(root, "slips");

    public string Signatures => Path.Combine(root, "signatures");

    public string ElfPile => Path.Combine(root, "for-an-elf");

    public string WriteReceipt(Child child) =>
        Write(Receipts, Names.Key(child.Name, child.Town), $"""
            name={child.Name}
            town={child.Town}
            age={child.Age}
            status={child.Status}

            """);

    public string Write(string folder, string key, string content)
    {
        Directory.CreateDirectory(folder);
        var file = Path.Combine(folder, key + ".txt");
        File.WriteAllText(file, content.ReplaceLineEndings("\n"), new UTF8Encoding(false));
        return file;
    }

    public IReadOnlyDictionary<string, string>? Read(string folder, string key)
    {
        var file = Path.Combine(folder, key + ".txt");
        if (!File.Exists(file))
        {
            return null;
        }
        var fields = new Dictionary<string, string>();
        foreach (var line in File.ReadAllLines(file, Encoding.UTF8))
        {
            var separator = line.IndexOf('=');
            if (separator > 0 && !line.StartsWith('#'))
            {
                fields[line[..separator].Trim()] = line[(separator + 1)..].TrimStart();
            }
        }
        return fields;
    }

    public IReadOnlyList<string> Keys(string folder)
    {
        if (!Directory.Exists(folder))
        {
            return [];
        }
        return Directory.EnumerateFiles(folder, "*.txt")
            .Select(Path.GetFileNameWithoutExtension)
            .OfType<string>()
            .Order(StringComparer.Ordinal)
            .ToList();
    }

    public string Relative(string file) =>
        Path.GetFileName(Path.TrimEndingDirectorySeparator(root)) + "/" + Path.GetRelativePath(root, file).Replace('\\', '/');

    public int Reset(TextWriter output)
    {
        if (Directory.Exists(root))
        {
            Directory.Delete(root, recursive: true);
        }
        output.WriteLine("Run folder emptied. Fresh morning at the Post Office.");
        return 0;
    }
}
