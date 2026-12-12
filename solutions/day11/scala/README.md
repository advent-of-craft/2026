# Elf Payroll (Scala)

**Requirements:** JDK 21+ and sbt (the project pins sbt 2.1.1).

```
sbt test
```

Run from this folder. The golden master test is `PayrollGoldenMasterSuite`. Its approved output is
`src/test/resources/payroll.approved.txt`. If a test fails, the actual output is written next to it as `payroll.received.txt`:
compare the two files.

`Roster.ChristmasWeek` (in `src/test/scala/christmastown/payroll/Roster.scala`) is a week that includes Christmas Eve.

---

**Prérequis :** JDK 21+ et sbt (le projet fixe sbt 2.1.1).

```
sbt test
```

À lancer depuis ce dossier. Le test de golden master est `PayrollGoldenMasterSuite`. Sa sortie approuvée est
`src/test/resources/payroll.approved.txt`. Si un test échoue, la sortie obtenue est écrite à côté dans `payroll.received.txt` :
comparez les deux fichiers.

`Roster.ChristmasWeek` (dans `src/test/scala/christmastown/payroll/Roster.scala`) est une semaine qui contient la veille de Noël.
