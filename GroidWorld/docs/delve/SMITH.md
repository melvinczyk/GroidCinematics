# The blacksmith: Apotheosis reforging in the Delve 

The blacksmith lives in **a shop of his own** (`smith_shop`, one per set in the set's stone, `tools/make_smithies.py`: a vestibule, a counter, behind it his
forge, anvil, smithing table, grindstone and quench cauldron). It is a dead-end room hung off a **side path** (`Layout.branches` places it first, after a
connector or two at times), `kinds: ["smith"]`, so every floor has exactly one (`DelveFloorsTest`: 40 of 40 floors of every set) and the player has to find it.
Entering sets up `Delve.smith`: a villager armourer (no AI, invulnerable, **no name over his head**) where the room's `smith` data marker is. **Right-click
him** for the pick screen: up to six pieces you carry, each with its price.

- A piece below the ceiling is **brought up a rarity**: new Apotheosis loot of the next rarity from the same base item, affixes drawn anew (`GearPool.affix`).
- A piece **at the ceiling** is **reforged**: same rarity, affixes drawn anew, two fifths of that rarity's price.
- Prices (`Smith.UP`): uncommon 45, rare 110, epic 260, mythic 600 Fragments; helmet and boots x0.6, leggings x0.8; times the Difficulty price rise
  (Pact 4+). A full kit to epic is a run's savings; mythic is an investment.
- **Ceiling** (`Smith.cap`): the orb's (Artifact rare, Heirloom epic, Esoteric mythic, one more at Difficulty 6) and the floor's (uncommon on the first,
  a step each floor, one more in a hard run). So an Artifact run ends at rare gear whatever it saves, and mythic needs the top orb on the last floor.
- Run gear only (the Journal returns your own). Tests: `SmithTest`, `PlanTest`.

Dev: `-Pautoshot=delvesmith` (his room, his screen). The dev client has no Apotheosis, so there the pieces stay plain and an upgrade cannot be tried: check it in the pack.
Not built: rating bands raising the ceiling (DELVE_DEPTH.md), paging past six pieces.
