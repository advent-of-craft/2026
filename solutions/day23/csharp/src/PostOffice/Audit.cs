using System.Security.Cryptography;
using System.Text;

namespace ChristmasTown.LetterRoute;

/// <summary>
/// Compares what the Post Office did during this run with the outcome the binder gives for each letter,
/// then checks that the slip tool refuses what the binder forbids.
/// The expected outcomes are kept as fingerprints: the audit tells you which letter is wrong, never why.
/// </summary>
internal sealed class Audit(string inbox, RunFolder run, Catalog catalog, Signatures signatures, GateProbe gate)
{
    private static readonly Dictionary<string, string> Expected = new()
    {
        ["01"] = "fddd12956f3b140a57fe332b94f5f0dce1a138e057c319093c23296f05392de2",
        ["02"] = "e789f0bd3d7d303dbe0ac753e18bd8f3e6a6c2e8bc6d621e737851b6b0367575",
        ["03"] = "46579dd6abb12380ad6be0bdc19752c4e98ef7154ba7cc9db2d516b47d401081",
        ["04"] = "d7c621642520cc83506e05a88ab6dab426769500daf066d625d2177e1a0b59f0",
        ["05"] = "8ebca67ace7026f31fab37c077a94966ab22e8f7098718a19ac9ff68426e856d",
        ["06"] = "8392faae54903c670c7a6f8d26655bc86ac26c681b01f5d81263a6f2ba0e4a29",
        ["07"] = "789cb474495580146ca0467b004f60765dea29619a4145c28dbd5f6c654459d5",
        ["08"] = "07c51cd8774264b12396d030bf8a405bf9a2fe875d577c8700ee691a522b8798",
        ["09"] = "90296658b1380a39825dd02f60c9b95f7ff8006ff75be4d2b44794308c71a535",
        ["10"] = "4f309b36ff4cd549bbd0b1a661f4cb3ddc4b727a7959a4e8b8d1ddd6e7f9cac4",
    };

    private const int SignatureThreshold = 30;

    public int Report(TextWriter output)
    {
        var outcomes = Outcomes();
        var used = new HashSet<string>();
        var correct = 0;
        var letters = Letters();
        foreach (var letter in letters)
        {
            var match = outcomes.FirstOrDefault(outcome => Fingerprint(letter + "|" + outcome) == Expected.GetValueOrDefault(letter));
            if (match is not null)
            {
                used.Add(match);
                correct++;
            }
            output.WriteLine($"Letter {letter}: {(match is not null ? "OK" : "WRONG")}");
        }
        var extra = outcomes.Count(outcome => !used.Contains(outcome));
        output.WriteLine();
        output.WriteLine($"Score: {correct}/{letters.Count}");
        if (extra > 0)
        {
            output.WriteLine($"{extra} slip(s) or pile entries match no letter at all.");
        }
        var openings = gate.Openings();
        if (openings.Count == 0)
        {
            output.WriteLine("Gate: closed. The slip tool refuses what the binder forbids.");
        }
        else
        {
            output.WriteLine("Gate: OPEN. The slip tool still stamps:");
            foreach (var opening in openings)
            {
                output.WriteLine("  - " + opening);
            }
        }
        return correct == letters.Count && extra == 0 && openings.Count == 0 ? 0 : 1;
    }

    private List<string> Outcomes()
    {
        var slipKeys = run.Keys(run.Slips);
        var pileKeys = run.Keys(run.ElfPile);
        var outcomes = new List<string>();
        foreach (var key in slipKeys)
        {
            var slip = run.Read(run.Slips, key)!;
            var gift = slip.GetValueOrDefault("gift", "");
            var workshop = Names.Normalize(slip.GetValueOrDefault("workshop", ""));
            var status = pileKeys.Contains(key) ? "conflict" : SignatureStatus(key, gift);
            outcomes.Add(string.Join("|", "slip", key, gift, workshop, status));
        }
        foreach (var key in pileKeys)
        {
            outcomes.Add(slipKeys.Contains(key) ? "conflict|" + key : "elf|" + key);
        }
        return outcomes;
    }

    private string SignatureStatus(string key, string gift)
    {
        var price = catalog.Find(gift)?.Price ?? 0;
        if (price <= SignatureThreshold)
        {
            return "-";
        }
        return signatures.Signed(key, gift) ? "signed" : "unsigned";
    }

    private List<string> Letters() =>
        Directory.EnumerateFiles(inbox, "*.txt")
            .Select(file => Path.GetFileName(file)[..2])
            .Order(StringComparer.Ordinal)
            .ToList();

    private static string Fingerprint(string text) =>
        Convert.ToHexStringLower(SHA256.HashData(Encoding.UTF8.GetBytes(text)));
}
