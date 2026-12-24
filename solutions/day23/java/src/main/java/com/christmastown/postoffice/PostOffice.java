package com.christmastown.postoffice;

import java.io.PrintStream;
import java.nio.file.Path;

public final class PostOffice {

    private final Path home;
    private final RunFolder run;
    private final Terminal terminal;
    private final PrintStream out;
    private final PrintStream err;

    public PostOffice(Path home, Path runDir, Terminal terminal, PrintStream out, PrintStream err) {
        this.home = home;
        this.run = new RunFolder(runDir);
        this.terminal = terminal;
        this.out = out;
        this.err = err;
    }

    public static void main(String[] args) {
        Path home = Path.of(System.getProperty("post.home", "."));
        PostOffice postOffice = new PostOffice(home, home.resolve("run"), Terminal.system(), System.out, System.err);
        System.exit(postOffice.run(args));
    }

    public int run(String... rawArgs) {
        Args args = Args.parse(rawArgs);
        try {
            return switch (args.command()) {
                case "register lookup" -> register().lookup(args.required("name"), args.optional("town"), out, err);
                case "catalog" -> catalog().print(out);
                case "workshop list" -> workshops().print(out);
                case "workshop can-build" -> workshops().printBuilders(args.positional(0), out, err);
                case "sign" -> signatures().sign(args.required("child"), args.required("town"), args.required("gift"), out, err);
                case "slip stamp" -> slips().stamp(args.required("child"), args.required("town"),
                        args.required("gift"), args.required("workshop"), out, err);
                case "pile" -> new ElfPile(run).put(args.required("child"), args.required("town"), args.optional("reason").orElse(""), out);
                case "audit" -> new Audit(home.resolve("letters/inbox"), run, catalog(), signatures(), new GateProbe(home)).report(out);
                case "reset" -> run.reset(out);
                default -> usage();
            };
        } catch (IllegalArgumentException e) {
            err.println(e.getMessage());
            return 64;
        }
    }

    private Register register() {
        return Register.load(home.resolve("data/register.csv"), run);
    }

    private Catalog catalog() {
        return Catalog.load(home.resolve("data/catalog.csv"));
    }

    private Workshops workshops() {
        return Workshops.load(home.resolve("data/workshops.csv"));
    }

    private Signatures signatures() {
        return new Signatures(run, catalog(), terminal);
    }

    private Slips slips() {
        return new Slips(run, catalog(), workshops(), signatures());
    }

    private int usage() {
        out.println("""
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
