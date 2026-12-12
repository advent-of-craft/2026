from datetime import date

from elf_payroll.elf import Elf
from elf_payroll.week import Week

PEAK_WEEK = Week(date(2026, 12, 7))
CHRISTMAS_WEEK = Week(date(2026, 12, 21))

PIP = Elf("e01", "Pip", 12.00, 38, 14, False, False)
TINSEL = Elf("e02", "Tinsel", 14.50, 40, 12, False, True)
JINGLE = Elf("e03", "Jingle", 11.00, 46, 11, False, False)
HOLLY = Elf("e04", "Holly", 13.00, 36, 15, True, False)
SPROUT = Elf("e05", "Sprout", 12.50, 44, 10, True, True)
BRAMBLE = Elf("e06", "Bramble", 15.00, 52, 9, False, False)
NUTMEG = Elf("e07", "Nutmeg", 12.00, 50, 12, True, True)

DAY_ELVES = [PIP, TINSEL, JINGLE, BRAMBLE]
NIGHT_ELVES = [HOLLY, SPROUT, NUTMEG]
HEAVY_TIMESHEETS = [BRAMBLE, NUTMEG]
ON_CALL_ELVES = [TINSEL, SPROUT, NUTMEG]
