# Elf Payroll (Python)

**Requirements:** Python 3.11+ (`python --version`).

```
python -m venv .venv
source .venv/bin/activate       # Windows: .venv\Scripts\activate
pip install -e ".[dev]"
pytest
```

Run from this folder. The golden master test is `tests/test_payroll_golden_master.py`. Its approved output is
`tests/payroll.approved.txt`. If a test fails, the actual output is written next to it as `payroll.received.txt`:
compare the two files.

`CHRISTMAS_WEEK` (in `tests/roster.py`) is a week that includes Christmas Eve.

---

**Prérequis :** Python 3.11+ (`python --version`).

```
python -m venv .venv
source .venv/bin/activate       # Windows: .venv\Scripts\activate
pip install -e ".[dev]"
pytest
```

À lancer depuis ce dossier. Le test de golden master est `tests/test_payroll_golden_master.py`. Sa sortie approuvée est
`tests/payroll.approved.txt`. Si un test échoue, la sortie obtenue est écrite à côté dans `payroll.received.txt` :
comparez les deux fichiers.

`CHRISTMAS_WEEK` (dans `tests/roster.py`) est une semaine qui contient la veille de Noël.
