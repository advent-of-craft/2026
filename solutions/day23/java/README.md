# North Pole Post Office (Java), reference solution

**Requires / Nécessite:** JDK 21+ (Maven only to run the tests / Maven seulement pour les tests)

```bash
./post audit           # 10/10 and Gate: closed on the reference run / 10/10 et Gate: closed sur la tournée de référence
mvn test               # including SlipGateTest, the gate's own tests / dont SlipGateTest, les tests de la porte
```

| What / Quoi | Where / Où |
|---|---|
| The gate / La porte | `src/main/java/com/christmastown/postoffice/Slip.java`, checked by `Slips.stamp` |
| The skills / Les skills | `skills/letter-route`, `read-letter`, `pick-gift`, `dispatch` |
| Bonus hook (Claude Code) | `.claude/settings.json`, `.claude/hooks/protect-the-post-office.sh` (also blocks the agent from running `post sign`) |
| Reference run / Tournée de référence | `run/` (desk notes in `run/desk/`) |

`run/` is a scripted replay of the reference decisions (the signatures were typed in a terminal), not a recorded agent session.
/ `run/` est un rejeu scripté des décisions de référence (signatures tapées dans un terminal), pas une session d'agent enregistrée.

## Known issues / Problèmes connus

- **`javac: command not found`**: `post` compiles itself, so it needs the JDK's `bin` on your `PATH`, not only
  `JAVA_HOME` (Maven is fine with `JAVA_HOME` alone). Add `$JAVA_HOME/bin` (Windows: `%JAVA_HOME%\bin`) and open a new
  terminal. / `post` se compile lui-même : il faut le `bin` du JDK dans le `PATH`, pas seulement `JAVA_HOME` (Maven se
  contente de `JAVA_HOME`). Ajoutez `$JAVA_HOME/bin` (Windows : `%JAVA_HOME%\bin`) et ouvrez un nouveau terminal.
- **`post sign` refused at your own keyboard**: the mintty window of Git Bash gives Java no console. Sign with `post.cmd`
  in PowerShell or cmd, Git Bash inside Windows Terminal, or `winpty ./post sign …`. / **`post sign` refusé alors que
  vous êtes au clavier** : la fenêtre mintty de Git Bash ne donne pas de console à Java. Signez avec `post.cmd` dans
  PowerShell ou cmd, Git Bash dans Windows Terminal, ou `winpty ./post sign …`.
- **`WARNING: sun.misc.Unsafe …` / `Final field … mutated reflectively`** on JDK 25+: printed by Maven itself, harmless.
  / Affichés par Maven lui-même sur JDK 25+, sans conséquence.
