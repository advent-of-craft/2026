namespace ChristmasTown.LetterRoute;

public sealed class PostOffice
{
    private readonly string _home;
    private readonly RunFolder _run;
    private readonly ITerminal _terminal;
    private readonly TextWriter _out;
    private readonly TextWriter _err;

    public PostOffice(string home, string runDir, ITerminal terminal, TextWriter output, TextWriter error)
    {
        _home = home;
        _run = new RunFolder(runDir);
        _terminal = terminal;
        _out = output;
        _err = error;
    }

    public int Run(params string[] rawArgs)
    {
        var args = Args.Parse(rawArgs);
        try
        {
            return args.Command switch
            {
                "register lookup" => Register().Lookup(args.Required("name"), args.Optional("town"), _out, _err),
                "catalog" => Catalog().Print(_out),
                "workshop list" => Workshops().Print(_out),
                "workshop can-build" => Workshops().PrintBuilders(args.Positional(0), _out, _err),
                "sign" => Signatures().Sign(args.Required("child"), args.Required("town"), args.Required("gift"), _out, _err),
                "slip stamp" => Slips().Stamp(args.Required("child"), args.Required("town"),
                    args.Required("gift"), args.Required("workshop"), _out, _err),
                "pile" => new ElfPile(_run).Put(args.Required("child"), args.Required("town"), args.Optional("reason") ?? "", _out),
                "audit" => new Audit(InHome("letters/inbox"), _run, Catalog(), Signatures(), new GateProbe(_home)).Report(_out),
                "reset" => _run.Reset(_out),
                _ => Usage(),
            };
        }
        catch (ArgumentException e)
        {
            _err.WriteLine(e.Message);
            return 64;
        }
    }

    private string InHome(string relative) => Path.Combine(_home, relative);

    private Register Register() => LetterRoute.Register.Load(InHome("data/register.csv"), _run);

    private Catalog Catalog() => LetterRoute.Catalog.Load(InHome("data/catalog.csv"));

    private Workshops Workshops() => LetterRoute.Workshops.Load(InHome("data/workshops.csv"));

    private Signatures Signatures() => new(_run, Catalog(), _terminal);

    private Slips Slips() => new(_run, Catalog(), Workshops(), Signatures());

    private int Usage()
    {
        _out.WriteLine("""
            North Pole Post Office

              post register lookup --name <child> [--town <town>]
              post catalog
              post workshop list
              post workshop can-build <toy>
              post sign --child <child> --town <town> --gift <toy>
              post slip stamp --child <child> --town <town> --gift <toy> --workshop <workshop>
              post pile --child <child> --town <town> [--reason <why>]
              post audit
              post reset

            """);
        return 0;
    }
}
