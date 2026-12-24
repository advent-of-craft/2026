import sys
from typing import Callable

Terminal = Callable[[str], str | None]
"""Asks a person at a real keyboard. None when nobody is sitting at a terminal."""


def system_terminal(question: str) -> str | None:
    if not (sys.stdin.isatty() and sys.stdout.isatty()):
        return None
    try:
        return input(question)
    except EOFError:
        return None
