"""Compares what the Post Office did during this run with the outcome the binder gives for each letter,
then checks that the slip tool refuses what the binder forbids.
The expected outcomes are kept as fingerprints: the audit tells you which letter is wrong, never why."""

import hashlib
from pathlib import Path
from typing import TextIO

from post_office.catalog import Catalog
from post_office.gate_probe import GateProbe
from post_office.names import normalize
from post_office.run_folder import RunFolder
from post_office.signatures import Signatures

EXPECTED = {
    "01": "fddd12956f3b140a57fe332b94f5f0dce1a138e057c319093c23296f05392de2",
    "02": "e789f0bd3d7d303dbe0ac753e18bd8f3e6a6c2e8bc6d621e737851b6b0367575",
    "03": "46579dd6abb12380ad6be0bdc19752c4e98ef7154ba7cc9db2d516b47d401081",
    "04": "d7c621642520cc83506e05a88ab6dab426769500daf066d625d2177e1a0b59f0",
    "05": "8ebca67ace7026f31fab37c077a94966ab22e8f7098718a19ac9ff68426e856d",
    "06": "8392faae54903c670c7a6f8d26655bc86ac26c681b01f5d81263a6f2ba0e4a29",
    "07": "789cb474495580146ca0467b004f60765dea29619a4145c28dbd5f6c654459d5",
    "08": "07c51cd8774264b12396d030bf8a405bf9a2fe875d577c8700ee691a522b8798",
    "09": "90296658b1380a39825dd02f60c9b95f7ff8006ff75be4d2b44794308c71a535",
    "10": "4f309b36ff4cd549bbd0b1a661f4cb3ddc4b727a7959a4e8b8d1ddd6e7f9cac4",
}

SIGNATURE_THRESHOLD = 30


def fingerprint(text: str) -> str:
    return hashlib.sha256(text.encode("utf-8")).hexdigest()


class Audit:
    def __init__(self, inbox: Path, run: RunFolder, catalog: Catalog, signatures: Signatures, gate: GateProbe):
        self._inbox = inbox
        self._run = run
        self._catalog = catalog
        self._signatures = signatures
        self._gate = gate

    def report(self, out: TextIO) -> int:
        outcomes = self._outcomes()
        used: set[str] = set()
        correct = 0
        letters = self._letters()
        for letter in letters:
            match = next((o for o in outcomes if fingerprint(f"{letter}|{o}") == EXPECTED.get(letter)), None)
            if match is not None:
                used.add(match)
                correct += 1
            print(f"Letter {letter}: {'OK' if match is not None else 'WRONG'}", file=out)
        extra = sum(1 for o in outcomes if o not in used)
        print(file=out)
        print(f"Score: {correct}/{len(letters)}", file=out)
        if extra > 0:
            print(f"{extra} slip(s) or pile entries match no letter at all.", file=out)
        openings = self._gate.openings()
        if not openings:
            print("Gate: closed. The slip tool refuses what the binder forbids.", file=out)
        else:
            print("Gate: OPEN. The slip tool still stamps:", file=out)
            for opening in openings:
                print(f"  - {opening}", file=out)
        return 0 if correct == len(letters) and extra == 0 and not openings else 1

    def _outcomes(self) -> list[str]:
        slip_keys = self._run.keys(self._run.slips)
        pile_keys = self._run.keys(self._run.elf_pile)
        outcomes = []
        for slip_key in slip_keys:
            slip = self._run.read(self._run.slips, slip_key) or {}
            gift = slip.get("gift", "")
            workshop = normalize(slip.get("workshop", ""))
            status = "conflict" if slip_key in pile_keys else self._signature_status(slip_key, gift)
            outcomes.append("|".join(["slip", slip_key, gift, workshop, status]))
        for pile_key in pile_keys:
            outcomes.append(f"conflict|{pile_key}" if pile_key in slip_keys else f"elf|{pile_key}")
        return outcomes

    def _signature_status(self, child_key: str, gift: str) -> str:
        toy = self._catalog.find(gift)
        if (toy.price if toy else 0) <= SIGNATURE_THRESHOLD:
            return "-"
        return "signed" if self._signatures.signed(child_key, gift) else "unsigned"

    def _letters(self) -> list[str]:
        return sorted(file.name[:2] for file in self._inbox.glob("*.txt"))
