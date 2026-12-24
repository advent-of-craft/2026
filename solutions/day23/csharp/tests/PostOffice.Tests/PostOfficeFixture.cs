namespace ChristmasTown.LetterRoute.Tests;

internal sealed class PostOfficeFixture : IDisposable
{
    private static readonly string Home = FindHome();

    private readonly Queue<string> _answers = new();
    private bool _atADesk;
    private readonly StringWriter _out = new();
    private readonly StringWriter _err = new();

    public string RunDir { get; } = Directory.CreateTempSubdirectory("post-office-test-").FullName;

    public PostOfficeFixture ElfAtTheDesk(params string[] answers)
    {
        _atADesk = true;
        foreach (var answer in answers)
        {
            _answers.Enqueue(answer);
        }
        return this;
    }

    public int Post(params string[] args)
    {
        _out.GetStringBuilder().Clear();
        _err.GetStringBuilder().Clear();
        return new PostOffice(Home, RunDir, new Desk(this), _out, _err).Run(args);
    }

    public string Out => _out.ToString();

    public string Err => _err.ToString();

    public string InRun(string relative) => Path.Combine(RunDir, relative);

    public void Dispose()
    {
        if (Directory.Exists(RunDir))
        {
            Directory.Delete(RunDir, recursive: true);
        }
    }

    private static string FindHome()
    {
        var folder = new DirectoryInfo(AppContext.BaseDirectory);
        while (folder is not null && !File.Exists(Path.Combine(folder.FullName, "BINDER.md")))
        {
            folder = folder.Parent;
        }
        return folder?.FullName ?? throw new InvalidOperationException("BINDER.md not found above " + AppContext.BaseDirectory);
    }

    private sealed class Desk(PostOfficeFixture fixture) : ITerminal
    {
        public string? Ask(string question) =>
            fixture._atADesk && fixture._answers.TryDequeue(out var answer) ? answer : null;
    }
}
