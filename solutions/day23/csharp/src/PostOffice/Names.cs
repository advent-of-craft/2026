using System.Globalization;
using System.Text;
using System.Text.RegularExpressions;

namespace ChristmasTown.LetterRoute;

internal static partial class Names
{
    public static string Normalize(string text)
    {
        var withoutAccents = Marks().Replace(text.Normalize(NormalizationForm.FormD), "");
        var dashed = NotAlphanumeric().Replace(withoutAccents.ToLower(CultureInfo.InvariantCulture), "-");
        return dashed.Trim('-');
    }

    public static bool Same(string a, string b) => Normalize(a) == Normalize(b);

    public static string Key(string child, string town) => Normalize(child + " " + town);

    [GeneratedRegex(@"\p{M}")]
    private static partial Regex Marks();

    [GeneratedRegex("[^a-z0-9]+")]
    private static partial Regex NotAlphanumeric();
}
