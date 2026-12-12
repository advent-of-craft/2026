# Elf Payroll (Rust)

**Requirements:** Rust stable, edition 2024 (`cargo --version`).

```
cargo test
```

Run from this folder. The golden master test is `tests/payroll_golden_master.rs`. Its approved output is
`tests/payroll.approved.txt`. If a test fails, the actual output is written next to it as `payroll.received.txt`:
compare the two files.

`roster::christmas_week()` (in `tests/roster/mod.rs`) is a week that includes Christmas Eve.

---

**Prérequis :** Rust stable, édition 2024 (`cargo --version`).

```
cargo test
```

À lancer depuis ce dossier. Le test de golden master est `tests/payroll_golden_master.rs`. Sa sortie approuvée est
`tests/payroll.approved.txt`. Si un test échoue, la sortie obtenue est écrite à côté dans `payroll.received.txt` :
comparez les deux fichiers.

`roster::christmas_week()` (dans `tests/roster/mod.rs`) est une semaine qui contient la veille de Noël.
