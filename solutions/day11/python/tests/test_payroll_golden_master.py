from pathlib import Path

from elf_payroll.night_shift_payrun import NightShiftPayrun
from elf_payroll.overtime_payrun import OvertimePayrun
from elf_payroll.peak_season_payrun import PeakSeasonPayrun
from elf_payroll.standard_payrun import StandardPayrun
from roster import CHRISTMAS_WEEK, DAY_ELVES, HEAVY_TIMESHEETS, NIGHT_ELVES, PEAK_WEEK

HERE = Path(__file__).parent


def test_payruns_keep_paying_the_same_way():
    verify("payroll", all_runs(PEAK_WEEK))


def test_christmas_eve_week():
    verify("christmas-week", all_runs(CHRISTMAS_WEEK))


def all_runs(week):
    return (
        section("standard", StandardPayrun(), DAY_ELVES, week)
        + section("night shift", NightShiftPayrun(), NIGHT_ELVES, week)
        + section("peak season", PeakSeasonPayrun(), DAY_ELVES, week)
        + section("peak season, night elves", PeakSeasonPayrun(), NIGHT_ELVES, week)
        + section("overtime", OvertimePayrun(), HEAVY_TIMESHEETS, week)
    )


def section(title, payrun, elves, week):
    return f"# {title}\n" + "".join(f"{elf.id} {render(payrun, elf, week)}\n" for elf in elves)


def render(payrun, elf, week):
    try:
        pay = payrun.pay(elf, week)
        return f"{pay.kind} {pay.amount:.2f}"
    except Exception as refused:
        return f"REFUSED {refused}"


def verify(name, actual):
    approved_file = HERE / f"{name}.approved.txt"
    received_file = HERE / f"{name}.received.txt"
    if not approved_file.exists():
        received_file.write_text(actual, encoding="utf-8", newline="\n")
        raise AssertionError(f"No approved file yet. Review {received_file} and rename it to {approved_file}")
    approved = approved_file.read_text(encoding="utf-8").replace("\r\n", "\n")
    if approved != actual:
        received_file.write_text(actual, encoding="utf-8", newline="\n")
    else:
        received_file.unlink(missing_ok=True)
    assert actual == approved
