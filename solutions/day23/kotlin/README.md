# North Pole Post Office (Kotlin), reference solution

**Requires / Nécessite:** JDK 21+

```bash
./post audit           # 10/10 and Gate: closed on the reference run / 10/10 et Gate: closed sur la tournée de référence
./gradlew test         # including SlipGateTest, the gate's own tests / dont SlipGateTest, les tests de la porte
```

| What / Quoi | Where / Où |
|---|---|
| The gate / La porte | `src/main/kotlin/com/christmastown/postoffice/Slip.kt`, checked by `Slips.stamp` |
| The skills / Les skills | `skills/letter-route`, `read-letter`, `pick-gift`, `dispatch` |
| Bonus hook (Claude Code) | `.claude/settings.json`, `.claude/hooks/protect-the-post-office.sh` (also blocks the agent from running `post sign`) |
| Reference run / Tournée de référence | `run/` (desk notes in `run/desk/`) |

`run/` is a scripted replay of the reference decisions (the signatures were typed in a terminal), not a recorded agent session.
/ `run/` est un rejeu scripté des décisions de référence (signatures tapées dans un terminal), pas une session d'agent enregistrée.

## Known issues / Problèmes connus

- **The first `./post` is slow** (Gradle downloads itself and builds the tool, up to a minute). / **Le premier `./post`
  est lent** (Gradle se télécharge et construit l'outil, jusqu'à une minute).
- **`java: not found`**: put the JDK's `bin` on your `PATH`, or set `JAVA_HOME`. / mettez le `bin` du JDK dans le
  `PATH`, ou définissez `JAVA_HOME`.
- **`post sign` refused at your own keyboard**: the mintty window of Git Bash gives Java no console. Sign with `post.cmd`
  in PowerShell or cmd, Git Bash inside Windows Terminal, or `winpty ./post sign …`. / **`post sign` refusé alors que
  vous êtes au clavier** : la fenêtre mintty de Git Bash ne donne pas de console à Java. Signez avec `post.cmd` dans
  PowerShell ou cmd, Git Bash dans Windows Terminal, ou `winpty ./post sign …`.
