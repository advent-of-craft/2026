# Sleigh Team (Python)

**Requires:** Python 3.11+, git

SonnyOat's pull request is the branch `feat/sleigh-42-python`, on top of `main`.

## Get the branch

From a clone of `advent-of-craft/2026`, `git pull` brings Day 13 and the branch.

From your fork, sync `main` as usual, then get the branch from the original repository (GitHub copies only `main`
into a fork):

```bash
git remote add upstream https://github.com/advent-of-craft/2026.git   # once
git fetch upstream
```

Then switch to it (git creates your local branch from the remote one):

```bash
git switch feat/sleigh-42-python
```

If git answers that the branch matches more than one remote (a fork that copied every branch), name the one to use:
`git switch -c feat/sleigh-42-python upstream/feat/sleigh-42-python`.

## Read the pull request

Three dots compare from where the branch started, so your own commits on `main` stay out of the diff:

```bash
git log main..feat/sleigh-42-python      # SonnyOat's commits
git diff main...feat/sleigh-42-python    # what they change
```

### Whole files, side by side

Check which diff tool git would open. Without one, `git difftool` falls back to vimdiff.

```bash
git config diff.tool             # the one you set, if any
git difftool --tool-help         # the ones git finds on this machine
```

Switch to a light one for this command only (your git config does not change). Each changed file opens in turn:

```bash
git difftool -y --tool=meld main...feat/sleigh-42-python     # or winmerge, kdiff3, opendiff... from the list above
```

VS Code is not in git's list, but works the same way:

```bash
git -c difftool.vscode.cmd='code --wait --diff "$LOCAL" "$REMOTE"' difftool -y --tool=vscode main...feat/sleigh-42-python
```

In PyCharm, on the branch: *Git → Compare with Branch… → main*, then double-click a file.

## Write the reviews

Both reviews are branches on top of the pull request, with at most 5 `# TOFIX:` or `# IMPROVE:` comments each.

Your review, committed before you switch branches:

```bash
git switch -c review/mine feat/sleigh-42-python
git commit -am "review: mine"
```

The agent's, on its own branch from the pull request: commit your review first, so the agent sees the pull
request and not your comments.

```bash
git switch -c review/agent feat/sleigh-42-python
```

Start a fresh agent session here, give it the prompt from the brief without sharing your review, then commit:
`git commit -am "review: agent"`.

Compare, and share:

```bash
git diff review/mine review/agent
git grep -n -E "TOFIX|IMPROVE" review/mine review/agent -- src tests
git push origin review/mine review/agent       # optional, to your fork
```

## Run the tests

Create a virtual environment and install the project with pytest:

```bash
python -m venv .venv
source .venv/bin/activate        # Windows: .venv\Scripts\activate
pip install -e ".[dev]"
pytest
```

The code lives in `src/sleigh_team/`, its tests in `tests/` (pytest).
