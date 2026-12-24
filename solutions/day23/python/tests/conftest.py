import io
from pathlib import Path

import pytest

from post_office.post_office import PostOffice

HOME = Path(__file__).resolve().parent.parent


class PostOfficeFixture:
    def __init__(self, run: Path):
        self.run = run
        self.out = ""
        self.err = ""
        self._answers: list[str] = []
        self._at_a_desk = False

    def elf_at_the_desk(self, *answers: str) -> "PostOfficeFixture":
        self._at_a_desk = True
        self._answers.extend(answers)
        return self

    def post(self, *args: str) -> int:
        out, err = io.StringIO(), io.StringIO()

        def terminal(question: str) -> str | None:
            if not self._at_a_desk or not self._answers:
                return None
            return self._answers.pop(0)

        code = PostOffice(HOME, self.run, terminal, out, err).run(*args)
        self.out, self.err = out.getvalue(), err.getvalue()
        return code

    def in_run(self, path: str) -> Path:
        return self.run / path


@pytest.fixture
def post_office(tmp_path: Path) -> PostOfficeFixture:
    return PostOfficeFixture(tmp_path / "run")
