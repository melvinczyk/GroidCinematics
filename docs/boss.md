# Boss status

One block per boss worked on in a branch. Short on purpose; the lore is `lore/GROID_LORE_BIBLE.md`.

## The Divine Chariot (Azazel's mind, Cult of Azazel `netherman`)

Branch `claude/azazel-chariot`, package `com.groid.cinematics.azazel`, config `netherman.azazel`.
Only the Nether Chariot. The True Azazel (`azazel_human`, Overworld Maze) is untouched.

### Scenes

| Scene | Key | When | Status |
|---|---|---|---|
| The Descent | `azazel_descent` | every time a Chariot comes into the world | done, verified |
| The Mask Cracks / Only a Hand | `azazel_phase1` / `azazel_phase2` | the mod's phase marks, 50% / 25% health | done, verified |
| The Mind Broken | `azazel_fall` | its death (state 9), or any instant kill | done, verified |
| Mercy offer (hand over a weapon, it leaves) | none | the mod's own, left as is | untouched |

### How he comes and goes (read from the mod's code, `libs/cultofazazelforge-1.1.4.12.jar`)

- **Rite:** place any block beside a Blackstone Socle (`netherman:nether_spawner`) ringed by 4 gold blocks (N/E/S/W) and 4 ancient debris
  (corners). The mod clears the 3x3 and spawns him in its spawn state (ATTACK_STATE 10).
- **Re-form:** Entity Respawner (`Boss Respawns.zip`, 36000 ticks) makes a bare one; eggs and `/summon` the same.
  Every way in is *an entity joining the world*, so there is one hook: `AzazelDirector.onJoin`.
- **Mercy** (after 5 attacks) and **death** are states of the mod's own `tick()`. Death (5% health) is state 9: a 10 s animation, his
  last line, then gold, the loot barrel and `discard()` (what Entity Respawner sees). No `LivingDeathEvent` on that path.

### How a scene holds him

New Chariot: pinned in state 10 (does nothing, cannot be hurt), unseen, and **waits** until a player is within 56 blocks, so a re-form
nobody was near for still plays when someone arrives. Then the scene plays and he is let go praying, as the mod makes him.
Phases: held the same way mid-fight, then back to state 0. Death: at the very end of the tick we catch state 9, show our scene, then put
him back at state 9 / tick 199 so the mod's own ending runs unchanged (gold, barrel, removal). `/kill` and the void are turned into the
same death. A client-only copy (`Ghost.actor`) is what is filmed; `AzazelCineRenderer` draws nothing for an invisible Chariot.

### Speech

No voice. Lines are typed in a box, a blip per letter (`AzazelTalk`; blips by `tools/gen_azazel_blip.py`; stacked low voices, many at once).
Lang keys `cine.groidcinematics.azazel.*`. The mod's last line is kept verbatim ("I'm sorry I failed to meet your expectations, my lord...").
Descent: *Hold out your hands. Wider. ...You carry my work.* Phase 1: *You have learned to hold. Then I will show you what holding is.*
Phase 2: *I am only his hand. His hand is enough.* Death: the root, the split, the fool, what he condensed (see Lore).

### What his death unlocks (Fallen Gems and Affixes 2.1.5, Apotheosis 7.4.8)

`AzazelLedger` (saved with the overworld) gets `chariot_dead` when the light goes through the floor; it posts `AzazelLedger.ChariotFallen`
and mirrors it as score `chariot_dead` on objective `groid_ledger`. Data reads it through `AzazelConditions`:
loot condition `{"condition":"groidcinematics:ledger","flag":"chariot_dead"}` (live) and data/recipe condition
`{"type":"groidcinematics:ledger","flag":"chariot_dead"}` (checked at load: `/reload` after the flag). **Gating the mod's content with
these is pack data and is not done here** (needs the pack's datapacks; ask first). The scene's ladder shows the Apotheosis rarities
(common to ancient, as the mod colours them), Fabled (Fallen Gems' own) and two sealed tiers; the icons come from the two jars
(`tools/gen_azazel_assets.py`). The installed Fallen Gems has one extra rarity (Fabled), 8 boss gems, 7 augments and 7 sigils, not the
planned 3 tiers / 30+ gems: the scene says "new rarities" and "new gems" without counting.

### Lore (the pack owner, 2026-10-08; fits the bible)

Azazel was a Builder, curious about the power the Grown keep hidden in the root of the world. He took to the occult and learned to close his
hand on it: apotheosis, the rarities and the gems are that power, condensed. One world could not hold all of him, so he split: mind to the
Nether's fire (the Chariot), body to the Overworld's stone (the Maze). Helvar is his pawn, given the Nether to keep it and keep Ignis shut
away; Azazel thinks him a fool, easy to move. When the Chariot's mind breaks, what it condensed is loose in the world. His theme is hands:
*hold*, *take*, *wider*. He is "the Teacher". (The bible's Chariot "never reasons"; only a dying mind does.)

### Testing

`./gradlew runClient -Pautoshot=<mode>`; always in the real Lair (`netherman:mansion_boss` placed in the Nether, the rite built on its
nave floor and its last block placed by a player, the mod's own trigger). Every earlier Chariot is purged first (`/groidcine azazel purge`).
`azazel` (all of it, below), `azazeldescent`, `azazelphase`, `azazelfall`, `azazeldeath`, `azazelledger`, `azazelscout`.
Frames land in `run/screenshots/cine_azazel_*`; `python tools/sheet.py "cine_azazel_fall_*" out.png 3 640` makes a contact sheet.

Verified in game (Forge 47.4.10, Cult of Azazel 1.1.4.12): the rite (player-placed) -> Descent -> hurt to 49% -> phase 1 -> 24% -> phase 2 ->
last blow -> Mind Broken -> the mod's own ending (gold, barrel, removal) -> ledger flag set. Re-form (a bare `/summon`, what Entity
Respawner makes) -> Descent; spawn command -> Descent; second death. (see the run log in the PR / commit message for the final result.)
