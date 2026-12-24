import sys
from pathlib import Path

from post_office.post_office import PostOffice
from post_office.terminal import system_terminal


def main() -> int:
    sys.stdout.reconfigure(encoding="utf-8", line_buffering=True)
    sys.stderr.reconfigure(encoding="utf-8")
    home = Path.cwd()
    return PostOffice(home, home / "run", system_terminal, sys.stdout, sys.stderr).run(*sys.argv[1:])


if __name__ == "__main__":
    sys.exit(main())
