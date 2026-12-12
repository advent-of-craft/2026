# Elf Payroll (TypeScript)

**Requirements:** Node.js 20 or later (`node -v`).

```
npm install
npm test
```

Run from this folder. The golden master test is `test/payrollGoldenMaster.test.ts`. Its approved output is
`test/payroll.approved.txt`. If a test fails, the actual output is written next to it as `payroll.received.txt`:
compare the two files.

`CHRISTMAS_WEEK` (in `test/roster.ts`) is a week that includes Christmas Eve.

---

**Prérequis :** Node.js 20 ou plus récent (`node -v`).

```
npm install
npm test
```

À lancer depuis ce dossier. Le test de golden master est `test/payrollGoldenMaster.test.ts`. Sa sortie approuvée est
`test/payroll.approved.txt`. Si un test échoue, la sortie obtenue est écrite à côté dans `payroll.received.txt` :
compare les deux fichiers.

`CHRISTMAS_WEEK` (dans `test/roster.ts`) est une semaine qui contient la veille de Noël.
