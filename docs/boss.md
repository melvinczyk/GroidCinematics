# Boss status

One block per boss worked on in this branch. Keep it short; the lore itself is `lore/GROID_LORE_BIBLE.md`.

## The Divine Chariot (Azazel's mind, Cult of Azazel `netherman`)

Branch `claude/azazel-chariot`. Package `com.groid.cinematics.azazel`. Config `netherman.azazel`.
Only the Nether Chariot is done. The True Azazel (`azazel_human`, Overworld Maze) is not touched.

### State

| Scene | Key | Status |
|---|---|---|
| The Descent (every summon) | `azazel_descent` | in progress |
| The Mind Broken (death) | `azazel_fall` | in progress |
| Phase scenes (50% / 25%) | none | not started |
| Mercy offer (weapon handed over) | none | the mod's own, untouched |

### How he comes and goes (read from the mod, `libs/cultofazazelforge-1.1.4.12.jar`)

- **Summon, the rite:** place any block next to a *Blackstone Socle* (`netherman:nether_spawner`) ringed by 4 gold blocks (N/E/S/W)
  and 4 ancient debris (diagonals). The mod removes the 3x3 and spawns him in ATTACK_STATE 10 (its spawn state, 40 ticks).
- **Re-form:** Entity Respawner (`Boss Respawns.zip`, 36000 ticks) makes a bare entity (state 0). Eggs and commands the same.
  All of these make him *join the world*; that is the one hook (`AzazelDirector.onJoin`).
- **He prays** (not aggro) until hit or a player with a certain effect is near; the mod then shows "THAT WAS A MISTAKE".
- **Mercy:** after 5 attacks he offers to spare a player who hands over a weapon (states 6-8) and leaves, no kill, no loot.
- **Death:** at 5% health the mod puts him in state 9 (10 s death animation, last line, then gold, a loot barrel and `discard()`).
  There is no `LivingDeathEvent` on that path. We take state 9, film our scene, and put him back at tick 199 so the mod's end runs.

### Held through a scene

State pinned to 10 with the mod's clock held (it does nothing there and takes no damage), invisible, unhurt, no target. A client-only
copy (`Ghost.actor`) is what is filmed. `AzazelCineRenderer` draws nothing for an invisible Chariot.

### Speech

He has no voice. Lines are typed in a box with a blip per letter (`AzazelTalk`, `tools/gen_azazel_blip.py`), many voices stacked.
Lines are lang keys `cine.groidcinematics.azazel.*`. The mod's own last line is kept ("I'm sorry I failed to meet your expectations, my lord...").

### Fallen Gems and Affixes (what his death unlocks)

On the Chariot's death `AzazelLedger` (saved with the overworld) gets `chariot_dead`, posts `AzazelLedger.ChariotFallen`, and mirrors it
as score `chariot_dead` on objective `groid_ledger`. Gating the mod's content behind it is pack data, not done here (see `AzazelConditions`).
Icons used in the scenes are copied from Apotheosis 7.4.8 and Fallen Gems 2.1.5 by `tools/gen_azazel_assets.py`.

### Lore added (from the pack owner, 2026-10-08; fits the bible)

Azazel was a Builder who grew curious about the power the Grown keep hidden in the root of the world. He took to the occult and learned to
close his hand on it: apotheosis, rarities and gems are that power condensed. He split mind and body so no single world could hold or
end him: mind in the Nether's fire (the Chariot), body in the Overworld's stone (the Maze). Helvar is his pawn, given the Nether to keep it
and Ignis shut away; Azazel thinks him a fool, easy to move. When the Chariot's mind breaks, what it condensed is loose in the world.

### Testing (`./gradlew runClient -Pautoshot=<mode>`)

Always in the real Lair (`netherman:mansion_boss` placed in the Nether), every other boss/structure mob cleared first.
Modes: see `AzazelShots`. Verified in game: (fill in)
