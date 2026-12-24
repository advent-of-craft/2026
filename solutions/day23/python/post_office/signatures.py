from datetime import datetime, timezone
from typing import TextIO

from post_office.catalog import Catalog
from post_office.names import key, same
from post_office.run_folder import RunFolder
from post_office.terminal import Terminal


class Signatures:
    def __init__(self, run: RunFolder, catalog: Catalog, terminal: Terminal):
        self._run = run
        self._catalog = catalog
        self._terminal = terminal

    def signed(self, child_key: str, gift: str) -> bool:
        signature = self._run.read(self._run.signatures, child_key)
        return signature is not None and same(signature.get("gift", ""), gift)

    def sign(self, child: str, town: str, gift: str, out: TextIO, err: TextIO) -> int:
        toy = self._catalog.canonical(gift)
        found = self._catalog.find(toy)
        price = f"{found.price} snow-coins" if found else "price unknown"
        print(f"Dispatch to sign: {toy} ({price}) for {child} ({town})", file=out)
        elf = (self._terminal("Elf name: ") or "").strip()
        if not elf:
            print("Refused: an elf signs at a real desk. Ask a human to run this command in their own terminal.", file=err)
            return 4
        if (self._terminal(f"Sign it, {elf}? [y/N] ") or "").strip().lower() != "y":
            print("Not signed.", file=err)
            return 4
        self._run.write(
            self._run.signatures,
            key(child, town),
            f"child={child}\ntown={town}\ngift={toy}\nelf={elf}\nat={datetime.now(timezone.utc).isoformat()}\n",
        )
        print(f"Signed by {elf}.", file=out)
        return 0
