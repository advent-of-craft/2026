from typing import TextIO

from post_office.catalog import Catalog
from post_office.model import Child
from post_office.names import key
from post_office.run_folder import RunFolder
from post_office.signatures import Signatures
from post_office.slip import Slip
from post_office.workshops import Workshops


class Slips:
    def __init__(self, run: RunFolder, catalog: Catalog, workshops: Workshops, signatures: Signatures):
        self._run = run
        self._catalog = catalog
        self._workshops = workshops
        self._signatures = signatures

    def stamp(self, child: str, town: str, gift: str, workshop: str, out: TextIO, err: TextIO) -> int:
        receipt = self._run.read(self._run.receipts, key(child, town))
        if receipt is None:
            return self._refuse(
                f'no Register receipt for {child} ({town}). Run: post register lookup --name "{child}" --town "{town}"', err
            )
        toy = self._catalog.find(gift)
        if toy is None:
            return self._refuse(f"{gift} is not in the catalog.", err)
        builder = self._workshops.find(workshop)
        if builder is None:
            return self._refuse(f"there is no workshop called {workshop}.", err)

        recipient = Child(receipt["name"], receipt["town"], int(receipt["age"]), receipt["status"])
        slip = Slip(recipient, toy, builder)
        refusal = slip.refusal() or self._unsigned(slip)
        return self._refuse(refusal, err) if refusal else self._write(slip, out)

    def _unsigned(self, slip: Slip) -> str | None:
        if not slip.needs_a_signature or self._signatures.signed(slip.key, slip.toy.name):
            return None
        return (
            f"{slip.toy.name} costs {slip.toy.price} snow-coins: an elf signs first. "
            f'Ask a human to run: post sign --child "{slip.child.name}" --town "{slip.child.town}" --gift "{slip.toy.name}"'
        )

    @staticmethod
    def _refuse(reason: str, err: TextIO) -> int:
        print(f"Refused: {reason}", file=err)
        return 5

    def _write(self, slip: Slip, out: TextIO) -> int:
        child, toy, workshop = slip.child, slip.toy, slip.workshop
        self._run.write(
            self._run.slips, slip.key, f"child={child.name}\ntown={child.town}\ngift={toy.name}\nworkshop={workshop.name}\n"
        )
        print(f"Stamped: {toy.name} for {child.name} ({child.town}), built by {workshop.name}. {toy.price} snow-coins.", file=out)
        return 0
