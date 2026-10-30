# The Memory Realm (Azazel's memories)

Proposal, not built. Decisions made with the owner on 2026-10-30. Companion to `POST_AZAZEL.md` (the wider ladder) and `docs/APOTHEOSIS_UPDATE.md`
(what the new Apotheosis jars do). Anything about lore waits for the owner: the bosses here are **non-canon**, they exist only inside memories.

## Decisions

- **Memories are the main source of new materials.** Orbs are found in the world; using one sends the player into a run in the Memory dimension.
- **Solo only.** One run per player. No party, no shared plots.
- **Failure pays nothing.** Death or leaving ends the run with no rewards, but **nothing is lost**: gear, curios and backpacks stay with the player.
- **Journaled inventory swap is built first**, before any 0-gear memory ships.
- **First prototype: one boss room** (plot allocation, orb entry, reset when empty, death-safe ejection, one empowered boss).
- **Fabled Relics are not a memory reward.** They come only from killing Mythic bosses (tier 5 in `BOSS_FIGHTS.md`), once per player, so they cannot be farmed.
- **Sockets** always start Common; only a Sigil of Elevation built from that tier's material raises them.
- **Sigils of Enhancement** (augmenting) stay craftable with an expensive recipe, and some memory challenges also drop them.
- Memory bosses (about 20): about 8 empowered versions of existing world bosses, about 12 from pack mods.

## Orbs (decided 2026-10-30)

- **Orbs come only from exploring the outer regions, never from clearing a memory.** Overworld far-out gives Artifact-tier orbs, the Nether Heirloom, the End Esoteric.
  Far out in the Nether and End is deadly for an under-geared player, so players are forced to grow in order: Overworld, then Nether, then End.
- Using an orb consumes it. A server crash or disconnect refunds it; dying or quitting does not.
- Difficulty is a hidden roll (layout, boss, modifiers) with an **optional Heat** the player adds for better rewards.
- Orb art: reuse Gateways to Eternity's gate pearls (MIT, Shadows_of_Fire; keep the license notice) from `Apotheosis-Groid/libs/GatewaysToEternity-1.19.2-3.2.0-dev.jar`:
  `gate_pearl_small` (16x16), `gate_pearl_med` (12 frames), `gate_pearl_large` (16 frames), `entity/gateway.png` for the portal, `particle/glow.png`.
- Run types wanted after the boss room: Gauntlet, Descent, Labyrinth, plus many more. "The Self" already exists in the Azazel fight.
- Do not implement yet: the owner has mods in mind that will help.

## Shape of a run

Each run is rolled from four slots, seeded: **layout** (boss room, wave gauntlet, infinite dungeon, maze), **rule** (own gear, 0-gear loadout with drafts between floors,
no healing, one life, fixed speed), **boss** (from the pool), **modifier** (mob affixes). The orb shows only its rarity and a vague hint. Orb rarity sets the difficulty band
and the best reward tier. First clear of each memory type is guaranteed; repeats are rolled.

## Tech

- One void dimension, one **plot** per run, spaced far apart. Layouts come from structure files plus the seed. A reset clears and regenerates only that plot.
  Rejected: a runtime-created dimension per player (fragile to unload and delete in Forge 1.20.1).
- A plot resets as soon as its player leaves, dies or disconnects.
- Death inside a memory never drops anything: cancel the drops and send the player to the entrance as a failed run.
- 0-gear start: a server-side journal of the full inventory (main, armor, offhand, curios, backpacks), written before the swap and restored on exit, death, login and server crash.
  Items gained in the run are stripped on exit; rewards are granted separately. `kubejs/server_scripts/player_snapshot.js` is the nearest precedent.
- Gateways (the wave mod) could drive the gauntlet layout. Not confirmed to work in a non-overworld dimension with plots.
- **Auto Leveling** raises mob level by distance from spawn. Plots at huge coordinates would give absurd levels, so the dimension must be excluded or levels set from the orb rarity. Unverified: check its config first.
- **Boss ledger:** memory kills are non-canon. Add a flag so they do not count toward the ledger, trophies, records or first blood.

## Open

- Where orbs are found (the far-out method), orb rarities, and how many per area.
- Which mob affixes can be applied outside the End (Fallen's universal boss only lists dimensions Overworld, Nether, End).
- The boss pool: list the pack's boss mods and the roster's candidates.
- Reward table per orb rarity and memory type.
