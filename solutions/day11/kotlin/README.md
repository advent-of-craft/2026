# Elf Payroll (Kotlin)

**Requirements:** JDK 21 or later (`java -version`). The Gradle wrapper downloads Gradle on first use.

```
./gradlew test
```

Run from this folder (`gradlew.bat test` on Windows). The golden master test is `PayrollGoldenMasterTest`. Its approved
output is `src/test/resources/payroll.approved.txt`. If a test fails, the actual output is written next to it as
`payroll.received.txt`: compare the two files.

`Roster.CHRISTMAS_WEEK` (in the tests) is a week that includes Christmas Eve.

---

**Prérequis :** JDK 21 ou plus récent (`java -version`). Le wrapper Gradle télécharge Gradle au premier lancement.

```
./gradlew test
```

À lancer depuis ce dossier (`gradlew.bat test` sous Windows). Le test de golden master est `PayrollGoldenMasterTest`. Sa
sortie approuvée est `src/test/resources/payroll.approved.txt`. Si un test échoue, la sortie obtenue est écrite à côté
dans `payroll.received.txt` : compare les deux fichiers.

`Roster.CHRISTMAS_WEEK` (dans les tests) est une semaine qui contient la veille de Noël.
