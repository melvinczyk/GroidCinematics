# Weapon paths, the armory and class trials: the long tail

Built 2026-11-04 on `claude/delve-branches-armory-trials` (0.174.0), on the owner's picks after the orb-rating talk (`RATING.md`): branching evolutions, an armory codex and class trials. Weekly rule sets were declined ("not yet"). Builds on `KITS.md`.
Principle (OVERHAUL.md): a long career should open **options**, not add numbers. Nothing here raises raw power except trial II's rarity step.

## Weapon paths (`classes.json` `branches`, `Delve.evolve`)

- Each base class has its own evolve line (path 0) and **two alternative paths** (a different weapon family, same kind as its signature: a bow class gets bows, a melee class melee). Variants share their class's alternatives and have their own path 0.
- At the **first guardian** the player chooses a path on the pick screen (card = first form, "then" the second); the second guardian steps along it. A class begins with **two** paths; the **third opens with the class's trial I**.
- Tier curve is the same as the kits': start 1-2, forms 2-3, checked by `KitTest`. Examples: Warrior Longsword / Katana / Warhammer; Ranger Triple Bow / Frost bow / Echo bow; Pyromancer Emberblade line / Sunfire / Immolator.

## The armory (`Remembrance.Record.armory`, `sig`)

Every weapon taken in a run (a gear pick, a shop, an evolution) is remembered per player. At the entrance, after choosing the class, a **Signature weapon** screen appears when the armory holds low-tier (1-2) weapons of the class's kind: pick any of them
to start with instead of the kit's own, or keep the kit's. The choice is stored per class. Evolving replaces whatever signature you carry, so the 440-weapon pool becomes a long collection game: a Ranger can start with any bow it has found. The kit's own weapon is always offered; strong (tier 3-4)
finds are not, so the armory widens the start without raising its ceiling. (The Remembrance screen has no armory tab yet: it is the pick screen only.)

## Class trials (`deeds.json`, `Delve.tally`)

Three goals per base class, counted per class (a variant counts toward its class), shown with the other goals:
| Trial | Condition (a clear) | Reward |
|---|---|---|
| I | no gear picks or gear bought | the **third weapon path** |
| II | difficulty 3 or higher with 2 or more curses | evolved weapons gain a **rarity step** (rare/epic become epic/mythic) |
| III | difficulty 6 or higher | 400 Points and the mark of a master; **no gameplay effect yet** (the slot for a later capstone) |

## Persistence and multiplayer

All of it is in the player's own `Remembrance.Record`; the run holds only the chosen path and signature. A run is solo, so one player's armory or trials never touch another's.

## Not verified

Unit tests (`KitTest`: paths, tiers, kinds, trials granted) only. Not tried in the game client: the Weapon path and Signature weapon pick screens (they reuse `pagedPick` and `plain` cards with an item-id icon, like the class screen), the weapon swap on the guardian,
and the trial counts. Trial I counts gear picks and shop weapons; a curio taken from a gear pick also counts as a gear pick.
