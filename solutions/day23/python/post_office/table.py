from pathlib import Path


def rows(file: Path) -> list[list[str]]:
    lines = file.read_text(encoding="utf-8").splitlines()[1:]
    return [line.split(";") for line in lines if line.strip()]
