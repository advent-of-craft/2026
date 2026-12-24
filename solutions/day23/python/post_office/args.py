from dataclasses import dataclass, field

TWO_WORD_COMMANDS = {"register", "workshop", "slip"}


class UsageError(ValueError):
    pass


@dataclass(frozen=True)
class Args:
    command: str
    positionals: list[str] = field(default_factory=list)
    options: dict[str, str] = field(default_factory=dict)

    @staticmethod
    def parse(raw: list[str]) -> "Args":
        words: list[str] = []
        options: dict[str, str] = {}
        i = 0
        while i < len(raw):
            if raw[i].startswith("--"):
                name = raw[i][2:]
                value = ""
                if i + 1 < len(raw) and not raw[i + 1].startswith("--"):
                    i += 1
                    value = raw[i]
                options[name] = value
            else:
                words.append(raw[i])
            i += 1
        if not words:
            return Args("", [], options)
        length = 2 if words[0] in TWO_WORD_COMMANDS and len(words) > 1 else 1
        return Args(" ".join(words[:length]), words[length:], options)

    def required(self, option: str) -> str:
        value = self.options.get(option)
        if value is None or not value.strip():
            raise UsageError(f"missing --{option}")
        return value.strip()

    def optional(self, option: str) -> str | None:
        value = (self.options.get(option) or "").strip()
        return value or None

    def positional(self, index: int) -> str:
        if index >= len(self.positionals):
            raise UsageError("missing argument")
        return " ".join(self.positionals[index:])
