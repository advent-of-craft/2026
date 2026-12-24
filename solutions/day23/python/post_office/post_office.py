from pathlib import Path
from typing import TextIO

from post_office.args import Args, UsageError
from post_office.audit import Audit
from post_office.catalog import Catalog
from post_office.elf_pile import ElfPile
from post_office.gate_probe import GateProbe
from post_office.register import Register
from post_office.run_folder import RunFolder
from post_office.signatures import Signatures
from post_office.slips import Slips
from post_office.terminal import Terminal
from post_office.workshops import Workshops

USAGE = """North Pole Post Office

  post register lookup --name <child> [--town <town>]
  post catalog
  post workshop list
  post workshop can-build <toy>
  post sign --child <child> --town <town> --gift <toy>
  post slip stamp --child <child> --town <town> --gift <toy> --workshop <workshop>
  post pile --child <child> --town <town> [--reason <why>]
  post audit
  post reset
"""


class PostOffice:
    def __init__(self, home: Path, run_dir: Path, terminal: Terminal, out: TextIO, err: TextIO):
        self._home = home
        self._run = RunFolder(run_dir)
        self._terminal = terminal
        self._out = out
        self._err = err

    def run(self, *raw_args: str) -> int:
        args = Args.parse(list(raw_args))
        out, err = self._out, self._err
        try:
            match args.command:
                case "register lookup":
                    return self._register().lookup(args.required("name"), args.optional("town"), out, err)
                case "catalog":
                    return self._catalog().print(out)
                case "workshop list":
                    return self._workshops().print(out)
                case "workshop can-build":
                    return self._workshops().print_builders(args.positional(0), out, err)
                case "sign":
                    return self._signatures().sign(
                        args.required("child"), args.required("town"), args.required("gift"), out, err
                    )
                case "slip stamp":
                    return self._slips().stamp(
                        args.required("child"), args.required("town"), args.required("gift"),
                        args.required("workshop"), out, err,
                    )
                case "pile":
                    return ElfPile(self._run).put(
                        args.required("child"), args.required("town"), args.optional("reason") or "", out
                    )
                case "audit":
                    return Audit(
                        self._home / "letters" / "inbox", self._run, self._catalog(), self._signatures(),
                        GateProbe(self._home),
                    ).report(out)
                case "reset":
                    return self._run.reset(out)
                case _:
                    print(USAGE, file=out)
                    return 0
        except UsageError as error:
            print(error, file=err)
            return 64

    def _register(self) -> Register:
        return Register.load(self._home / "data" / "register.csv", self._run)

    def _catalog(self) -> Catalog:
        return Catalog.load(self._home / "data" / "catalog.csv")

    def _workshops(self) -> Workshops:
        return Workshops.load(self._home / "data" / "workshops.csv")

    def _signatures(self) -> Signatures:
        return Signatures(self._run, self._catalog(), self._terminal)

    def _slips(self) -> Slips:
        return Slips(self._run, self._catalog(), self._workshops(), self._signatures())
