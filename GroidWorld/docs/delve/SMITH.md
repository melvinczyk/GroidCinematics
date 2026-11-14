# The blacksmith: Apotheosis reforging in the Delve (0.229.0)

A smithy on **every floor** (`RoomKind.SMITH`, `Plan.assign` places it with the rest, any quiet room's shape will do, like the shop). Entering the room sets up
`Delve.smith`: a villager armourer (no AI, invulnerable, no name over his head) at an anvil, smithing table, grindstone and a lit blast furnace, a lantern
overhead. **Right-click him** (`Delve.interact`) for the pick screen: up to six pieces you carry (armour, hands, pack), each card with its price.

- A piece below the ceiling is **brought up a rarity**: new Apotheosis loot of the next rarity from the same base item, affixes drawn anew (`GearPool.affix`).
- A piece **at the ceiling** is **reforged**: same rarity, affixes drawn anew, two fifths of that rarity's price.
- Prices (`Smith.UP`): uncommon 45, rare 110, epic 260, mythic 600 Fragments; helmet and boots x0.6, leggings x0.8; times the Difficulty price rise
  (Pact 4+). A full kit to epic is a run's savings; mythic is an investment.
- **Ceiling** (`Smith.cap`): the orb's (Artifact rare, Heirloom epic, Esoteric mythic, one more at Difficulty 6) and the floor's (uncommon on the first,
  a step each floor, one more in a hard run). So an Artifact run ends at rare gear whatever it saves, and mythic needs the top orb on the last floor.
- Run gear only (the Journal returns your own). Tests: `SmithTest`, `PlanTest`.

Not built: an authored shop room per set (the smithy dresses whatever quiet room it gets), rating bands raising the ceiling (DELVE_DEPTH.md), paging past six pieces.
