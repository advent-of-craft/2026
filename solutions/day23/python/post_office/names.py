import re
import unicodedata


def normalize(text: str) -> str:
    without_accents = "".join(
        c for c in unicodedata.normalize("NFD", text) if not unicodedata.category(c).startswith("M")
    )
    return re.sub(r"[^a-z0-9]+", "-", without_accents.lower()).strip("-")


def same(a: str, b: str) -> bool:
    return normalize(a) == normalize(b)


def key(child: str, town: str) -> str:
    return normalize(f"{child} {town}")
