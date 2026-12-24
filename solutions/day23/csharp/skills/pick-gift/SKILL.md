---
name: pick-gift
description: Decide the gift for one letter from its desk note, the Register and the catalog. Step 2 of the letter route.
---

# Pick a gift

1. `./post register lookup --name "<child>" --town "<town>"`. Always with the town.
   - Not in the Register → decision `pile: not in the Register`. Stop.
   - The Register's status and age are the truth. The letter's claims and age don't count.
2. Naughty → decision `coal`. Stop.
3. Nice → `./post catalog`. Map each wish to a catalog toy (a "puzzle with a lighthouse" is a `puzzle`; a "real dragon" is not in the catalog). Take the **first** wish, in the child's order, that is in the catalog, within 40 snow-coins and at or above its "from age" for the Register's age.
   - None fits → decision `pile: no wish fits`.

Append to the desk note:
```
register: <status>, <age>
decision: <toy> | coal | pile: <reason>
why: <one line>
```
