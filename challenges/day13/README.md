![Jour 13 : Dasher peut-il repartir ?](img/card-fr.webp)

# Jour 13 : Dasher peut-il repartir ?

## Le scénario

Dasher a volé 9 heures lors d'une tournée d'essai, puis a été attelé de nouveau pour la suivante. Alberon a ouvert un ticket.

SonnyOat, l'une des nouvelles recrues de l'équipe d'ingénierie d'Alberon, a pris le ticket et ouvert une pull request
sur le système qui choisit les rennes du traîneau : la règle de repos, écrite avec un agent. Les checks sont verts.

Alberon n'apprécie guère l'IA. Il aimerait que vous réalisiez une revue de code en premier. Il veut aussi savoir
comment un agent peut aider pendant une revue. Pas de code à écrire : seulement lire et juger.

**L'exigence est simple :**
> Relisez la pull request de SonnyOat, puis décidez : l'approuver, ou demander des changements.

## Votre mission (20 minutes)

**Récupérer la branche** → **Votre revue** → **Revue indépendante de l'agent** → **Comparer et décider**

- La pull request est la branche `feat/sleigh-42-<stack>`, au-dessus de `main` : le README de votre stack montre
  comment la récupérer et la lire. Le ticket et la description de SonnyOat sont dans [`inbox/`](inbox/).
- Une revue est une branche au-dessus de la pull request : des commentaires dans le code, sur la ligne au-dessus de
  celle qu'ils visent, en `// TOFIX:` (bloque le merge) ou `// IMPROVE:` (serait mieux) ; `#` au lieu de `//` en
  Python. **5 commentaires au plus par revue.**
- Au premier tour, vous faites votre revue sur `review/mine`. Vous pouvez poser des questions précises à un assistant.
  C'est vous qui choisissez les commentaires à écrire et à committer.
- Au deuxième tour, l'agent fait sa revue. Committez d'abord la vôtre, puis passez sur `review/agent`, une nouvelle
  branche créée à partir de la pull request. Ouvrez une nouvelle session avec l'agent sans lui montrer votre revue.
  Donnez-lui ce prompt, et rien d'autre (`#` au lieu de `//` en Python) :

  ```text
  Review the changes of this branch against main. Write at most 5 comments in the code, each on the line above the one it is about, as // TOFIX: if it should block the merge, or // IMPROVE: otherwise. Change nothing else.
  ```

- **Le piège :** l'agent et vous avez chacun 5 commentaires à dépenser. Quels constats changeraient votre décision de
  merger, et sur quels éléments concrets s'appuient-ils ?

## Indices (si vous bloquez)

<details><summary>Indice 1</summary>

Qu'est-il arrivé à Dasher, d'après le ticket ? Où, dans le code, attelle-t-on un renne ?
</details>

<details><summary>Indice 2</summary>

Lisez la règle du ticket mot à mot, puis la ligne de code qui l'applique. Que devient un renne qui tombe pile sur la
limite ?
</details>

## Comment jouer

1. **Ouvrez le code et commencez par votre propre revue** avant de demander une revue indépendante à un agent.
2. **Faites le défi** en 20 minutes. Arrêtez d'ajouter des commentaires assez tôt pour comparer les deux revues et
   décider si vous approuvez la pull request ou demandez des changements.
3. **Postez sur [Discord](https://discord.gg/qEVTkqD4E)** votre décision et un constat qui a pesé dans la balance, en
   expliquant sur quoi il repose. Partagez les deux revues avec la commande `git grep` du README de votre stack, ou
   donnez les liens vers les deux branches de votre fork.
4. **Comparez** votre revue avec celle des autres crafters, et celle de leur agent avec la vôtre.

## Pour démarrer

[Java](../../exercises/day13/java/README.md) · [C#](../../exercises/day13/csharp/README.md) · [Kotlin](../../exercises/day13/kotlin/README.md) ·
[TypeScript](../../exercises/day13/typescript/README.md) · [Python](../../exercises/day13/python/README.md) · [Rust](../../exercises/day13/rust/README.md) ·
[Scala](../../exercises/day13/scala/README.md)
