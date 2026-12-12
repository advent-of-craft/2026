# Elf Payroll (C#)

**Requirements:** .NET SDK 10 (`dotnet --version`).

```
dotnet test
```

Run from this folder. The golden master test is `PayrollGoldenMasterTests`. Its approved output is
`tests/ElfPayroll.Tests/payroll.approved.txt`. If a test fails, the actual output is written next to it as
`payroll.received.txt`: compare the two files.

`Roster.ChristmasWeek` (in the tests) is a week that includes Christmas Eve.

---

**Prérequis :** SDK .NET 10 (`dotnet --version`).

```
dotnet test
```

À lancer depuis ce dossier. Le test de golden master est `PayrollGoldenMasterTests`. Sa sortie approuvée est
`tests/ElfPayroll.Tests/payroll.approved.txt`. Si un test échoue, la sortie obtenue est écrite à côté dans
`payroll.received.txt` : compare les deux fichiers.

`Roster.ChristmasWeek` (dans les tests) est une semaine qui contient la veille de Noël.
