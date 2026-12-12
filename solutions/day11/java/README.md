# Elf Payroll (Java)

**Requirements:** JDK 21+ and Maven 3.9+ (`java -version`, `mvn -v`).

```
mvn test
```

Run from this folder. The golden master test is `PayrollGoldenMasterTest`. Its approved output is
`src/test/resources/payroll.approved.txt`. If a test fails, the actual output is written next to it as `payroll.received.txt`:
compare the two files.

`Roster.CHRISTMAS_WEEK` (in `src/test/java/com/christmastown/payroll/Roster.java`) is a week that includes Christmas Eve.

---

**Prérequis :** JDK 21+ et Maven 3.9+ (`java -version`, `mvn -v`).

```
mvn test
```

À lancer depuis ce dossier. Le test de golden master est `PayrollGoldenMasterTest`. Sa sortie approuvée est
`src/test/resources/payroll.approved.txt`. Si un test échoue, la sortie obtenue est écrite à côté dans `payroll.received.txt` :
comparez les deux fichiers.

`Roster.CHRISTMAS_WEEK` (dans `src/test/java/com/christmastown/payroll/Roster.java`) est une semaine qui contient la veille de Noël.
