# North Pole Post Office (C#), reference solution

**Requires / Nécessite:** .NET SDK 10 (`dotnet --version`)

```bash
./post audit           # 10/10 and Gate: closed on the reference run / 10/10 et Gate: closed sur la tournée de référence
dotnet test            # including SlipGateTests, the gate's own tests / dont SlipGateTests, les tests de la porte
```

| What / Quoi | Where / Où |
|---|---|
| The gate / La porte | `src/PostOffice/Slip.cs`, checked by `Slips.Stamp` |
| The skills / Les skills | `skills/letter-route`, `read-letter`, `pick-gift`, `dispatch` |
| Bonus hook (Claude Code) | `.claude/settings.json`, `.claude/hooks/protect-the-post-office.sh` (also blocks the agent from running `post sign`) |
| Reference run / Tournée de référence | `run/` (desk notes in `run/desk/`) |

`run/` is a scripted replay of the reference decisions (the signatures were typed in a terminal), not a recorded agent session.
/ `run/` est un rejeu scripté des décisions de référence (signatures tapées dans un terminal), pas une session d'agent enregistrée.

## Known issues / Problèmes connus

- **`post sign` refused at your own keyboard**: the mintty window of Git Bash gives .NET no console. Sign with `post.cmd`
  in PowerShell or cmd, Git Bash inside Windows Terminal, or `winpty ./post sign …`. / **`post sign` refusé alors que
  vous êtes au clavier** : la fenêtre mintty de Git Bash ne donne pas de console à .NET. Signez avec `post.cmd` dans
  PowerShell ou cmd, Git Bash dans Windows Terminal, ou `winpty ./post sign …`.
