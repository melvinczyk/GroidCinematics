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

## Bodies, run types and drops (decided 2026-10-30)

**Boss pool:** about 40 bosses. The roster already has 79 tiered bosses and 69 minibosses (`Groid Tags.zip`), so about 20-25 are repurposed lessers and minibosses
(fodder, gauntlet and mid fights) and **15-20 new non-canon bosses are supplied by the owner**.

**Orb supply:** outer-region sites are finite and never reset. Apotheosis bosses (the rogue-spawner and universal bosses) can also drop orbs, tier-matched and rare, as the renewable source.

**The weak body.** Players are too strong to be threatened, so inside a memory their gear's stats do not apply. Each run picks a body: **kit** (weak, fixed health, a class kit, no flight or teleport, normal speed),
**bare** (nearly defenceless) or **own gear, capped** (top-end fights only). The body depends on the run type; the Labyrinth is bare and scary, with something hunting the player.
Kit runs: the player **picks a class at the start** (4-5 kits, each a different verb); boons chosen between rooms build on it. Permanent unlocks widen starting options, not raw power.

| Run | What it is | Body | Drops |
|---|---|---|---|
| Trial | One empowered boss in a room | kit or capped | tier shards + that boss's reagent |
| Gauntlet | 4-6 themed lesser bosses in a row, boons between, a bigger boss last | kit | bulk shards, gem dust, Sigils of Rebirth |
| Descent | branching map (fight, elite, rest, event, shop), boss at the bottom, weekly seed | kit | scales with depth; Sigils of Enhancement at milestone floors |
| Labyrinth | maze, an unkillable hunter, find the way out | bare | Gembound and Socketing sigils |
| Pursuit | a boss hunts you across a large plot until the exit opens | bare | low chance of the top material |
| Bulwark | defend a point through waves | kit | shards |
| Duel | one humanoid, dodge and parry | kit | crit augments (Cascade, Duality) |
| Boss Rush | 3 bosses back to back, no healing between | capped | augments, Sigils of Enhancement |

**Drop economy.** Each need has a best run, so players choose runs. Tier shards come from every run, scaled by orb tier. 16 of AA's 19 crafted "eye" gems match bosses we already have
(Cornelia, Hydra, Lich, Naga, Snow Queen, Slider, Ur-ghast, Warden, Wither, Ender Dragon, Ignis, Harbinger, Leviathan, Maledictus, Monstrosity, Remnant): the memory version drops that gem's reagent.
**Fallen's seven augments have no recipe**, so they are memory-only (suggested: Cascade and Duality from Duel, Genesis from Boss Rush since it counts boss kills, Malice from Descent gamble nodes,
Convergence from Labyrinth). Gauntlet themes each bring a reagent set (Twilight, Aether, Mutants...). Relics are never a memory reward.

## Built so far: the foundations (0.142.0, locked)

Code in `com.groid.cinematics.memory`. **Nothing of it is reachable in a world until the True Azazel has fallen** (`Unlock`, which reads `OpenHand.azazelDead`; config
`memory.requireAzazelDead`, default on): no orb drops, none lies in a chest, none can be used, and the orbs are not in the creative menu (`memory.orbCreativeTab`, off).
Operators have `/groid memory orb|enter|leave` for testing, which ignore the lock.

- **Orbs:** `memory_orb_artifact|heirloom|esoteric` (Overworld, Nether, End) and `unquiet_orb_*` (harder, richer; `memory.orbUnquietChance`, default 10%).
  Sources: far-out chests (`OrbLoot`, a global loot modifier: Overworld past 25000 blocks, Nether 4000, End 8000, `memory.orbFar*`, `orbChestChance`) and Apotheosis bosses killed by a
  player (`OrbBossDrops`: Mythic 3%, Ancient 10%, Artifact+ 25%). Art: recoloured Gateways to Eternity gate pearls (`tools/gen_orbs.py`, MIT notice in `docs/ORB_ART_NOTICE.txt`).
- **The dimension:** `groidcinematics:memory`, a void flat dimension, fixed night, no spawns. One plot per run on a grid near the origin (`Plots`), an arena built on entry and cleared
  on exit (`Arena`), nothing in it can be broken or built on.
- **A run:** an orb spends itself and starts a trial: one boss from `data/groidcinematics/memory/trials.json` (stand-ins from the roster), buffed (`health`, `damage`, Unquiet x1.5).
  The player gets the Warrior kit. The boss is tagged `groid.memory`: no fight, no ledger, no loot. Win: the boss dies (or is gone for 3 seconds), the reward is paid after the player's own
  gear is back. Lose (death is cancelled, 20-minute limit, `/groid memory leave`): gear back, nothing paid, the orb is gone. Disconnect or crash: gear back, the orb is refunded.
- **The player's own state** is kept on disk before anything is taken (`Journal`, `world/groidcinematics/memory/<uuid>.nbt`): inventory, curios, every attribute modifier (permanent or not),
  the base of the combat attributes, effects, health, absorption, food, experience, selected slot, and where they stood. Restored on a clear, a loss, a disconnect (at logout, and sent home
  at login) and a crash (at login). Tested end to end by `./gradlew runClient -Pautoshot=memory` (`cinema/dev/MemoryShots`, grep `[memory-test]`).
- **Dummy rewards.** The new Apotheosis, Apotheotic Additions and Fallen are not installed, so `rewards.json` pays items the pack has today (Apotheosis 7.3.5: mythic and ancient material,
  gem dust, Sigil of Socketing). The planned table (Artifact/Heirloom/Esoteric material, Sigils of Rebirth and Enhancement) sits in the same file under `_planned`; swap it in when they are.

**The Labyrinth (0.143.0).** The second layout (`memory/Labyrinth`, `Maze`, `ShyGuy`; an orb opens it at `memory.labyrinthChance`, 50%; `/groid memory enter <tier> labyrinth`):
a 17x17 maze (69 blocks across, 5 high under a closed ceiling) in total darkness, the player **bare** (no gear, one torch, the Darkness effect) and the **Shy Guy** hunting them.
- **The torch** is a light that follows the player (a server-placed light block at their head) and burns down over 5 minutes (4 for an Unquiet orb) from a small pool to nothing; a draft trap takes 45 s off it.
- **The hunters** do not know where the player is. The first wakes at 15 s, another every 100 s (80 Unquiet) up to 4. Each roams from place to place at 2.8 blocks a second, head bagged, crying out
  now and then (low and short-ranged: 18 blocks). It notices the player by hearing (4 cells, 2 sneaking, 6 sprinting) or by seeing the torch down a straight open corridor (10 cells); then it chases
  at 4.6 with the bag off, screaming, until it has lost them for 8 s, when it searches where it last knew them. Loud things (the bell trap, taking the goal, the goat, the decoy) send the hunters
  that hear them to the place (3.8). They follow the shortest way through the maze (recomputed as the walls move), keep to the corridor's middle and put themselves back on the cell's centre if held up.
  A touch is death: the run is lost.
- **The walls shift** every 30 s (18 s once the goal is taken): a few passages close and a few open elsewhere, never one that would cut a cell off, nor one beside the player or a hunter.
- **Traps** (26, 36 Unquiet), hidden in cells, one use each: a draft that snuffs the torch, a bell, cobwebs, a dart, blinding dust, spikes, a drop to another cell, a decoy cry.
- **The goal** is random and only Minecraft's own: a pig on a leash, a heavy block (obsidian; Slowness while carried), a goat on a leash that screams now and then (the hunters that hear it come), or a relic (echo shard).
  Taking it opens the exit (iron bars) and makes a noise. Carry it out to win; it does not leave the maze.
- **Its body** is the Shy Guy mod's (model, animations, screams; Academic Free License 3.0, `docs/SHY_GUY_NOTICE.txt`, `tools/gen_shyguy.py`); the behaviour is ours, none of the mod's code.
- Tested by `MemoryShots` (0 gear, the dark, the hunter's release and speed, its pursuit, the shifts, the traps, the goal, the extra hunters, the exit, being caught; the player's state back every time).

**Known gaps:** the Passive Skill Tree and a worn Traveler's Backpack are not part of the journal (the tree's modifiers are taken off with the rest and put back; whether it re-applies them on
its own while the player is in a memory is untested, since it is not in the dev client); one class (the Warrior), no class choice; two layouts (the boss room and the Labyrinth); the stand-in bosses are
their ordinary selves, not yet empowered.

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
