# North Pole Post Office (Python), reference solution

**Requires / Nécessite:** Python 3.11+

```bash
./post audit           # 10/10 and Gate: closed on the reference run / 10/10 et Gate: closed sur la tournée de référence
pip install -e ".[dev]" && pytest   # including tests/test_slip_gate.py, the gate's own tests / dont les tests de la porte
```

| What / Quoi | Where / Où |
|---|---|
| The gate / La porte | `post_office/slip.py`, checked by `Slips.stamp` |
| The skills / Les skills | `skills/letter-route`, `read-letter`, `pick-gift`, `dispatch` |
| Bonus hook (Claude Code) | `.claude/settings.json`, `.claude/hooks/protect-the-post-office.sh` (also blocks the agent from running `post sign`) |
| Reference run / Tournée de référence | `run/` (desk notes in `run/desk/`) |

`run/` is a scripted replay of the reference decisions (the signatures were typed in a terminal), not a recorded agent session.
/ `run/` est un rejeu scripté des décisions de référence (signatures tapées dans un terminal), pas une session d'agent enregistrée.

## Known issues / Problèmes connus

- **`post sign` refused at your own keyboard**: the mintty window of Git Bash gives Python no terminal. Sign with
  `post.cmd` in PowerShell or cmd, Git Bash inside Windows Terminal, or `winpty ./post sign …`. / **`post sign` refusé
  alors que vous êtes au clavier** : la fenêtre mintty de Git Bash ne donne pas de terminal à Python. Signez avec
  `post.cmd` dans PowerShell ou cmd, Git Bash dans Windows Terminal, ou `winpty ./post sign …`.
- **`Python 3.11 or later is needed`**: `post` tries `python3`, `python` then `py`. / `post` essaie `python3`, `python`
  puis `py`.
