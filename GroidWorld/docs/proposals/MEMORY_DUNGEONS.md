# Memory Dungeons: the Delve engine

Proposal (design only, nothing built). Replaces the "Spire / Gauntlet / Crossing" event sketches in `POST_AZAZEL.md` §5.4 with one engine that all of them are configurations of.
Lives in `com.groid.cinematics.memory.delve`, reusing the Journal, Plots, Kit, OrbTier and the reward hook.

## 1. What the two reference mods do (and why neither is enough)

**LR's Dynamic Dungeon** (1.19.2, ~160 rooms, custom licence). Stages 1-5, two themes each; a room is an `.nbt` plus a `.meta` listing its doors (facing + three shifts), so rooms
snap together like jigsaw pieces. Spawn blocks (ground / flying / submerged / miniboss / boss) pull from a per-stage `enemy_pool` JSON; loot is per stage; a boss lock gates the portal
to the next stage. *Good:* data-driven rooms, spawn markers, category pools. *Bland:* a linear corridor of "crossing / corridor / blind end" rooms, vanilla mobs only, no choices, no
modifiers, no reasons to take one door over another, nothing is ever different the second time.

**Wesley's Roguelike Dungeons** (1.20.1, ~4,500 structures, ~1,500 blocks, ~490 entities). Huge themed sets (catacombs, arctic cenotaph, great temple, aquatic shrine, city of gold,
pharaoh tomb, forge, end palace...), each piece in 5 variants x 4 orientations: corner, cross, split, dead end, end room, side room, secret, locked, miniboss, boss (active and not),
spawner rooms, treasure rooms. Coloured keys and keyholes, pressure plates, timed traps, lamp and bookshelf puzzles, a dark shopkeeper, spellbooks, cauldrons. *Good:* the **variety of
room jobs** and the secret / locked / key-hunt loop. *Overly complex:* every theme re-implements its own door, chest, trap, plate and timer block (hundreds of near-duplicates), the key
logistics are a chore, and the variety is in the art, not in what you do.

**The Delve takes:** Wesley's room jobs, LR's data-driven markers, and adds what both lack: **choice, rewards that change the build, and a director that never serves the same fight twice.**

## 2. Principles

1. **Few generic blocks, many skins.** One marker block set (spawn, door, plate, pedestal, hazard, prop, reward). Themes are palettes + prop lists + mob families, not new blocks.
2. **A room is a template plus a script.** Template = geometry (`.nbt` or a code builder) with markers. Script = Java `RoomRule` (what the room *does*). Any script runs in any template of its size.
3. **Choice before every room.** You never walk a corridor: you pick a door and the door tells you the reward type (Hades) or the node type (Spire). Always a decision.
4. **The build is the point.** Boons, curses, relics and weapon aspects stack into something different each run.
5. **Everything is data** (JSON in `data/groidcinematics/memory/delve/`): themes, families, room pools, boons, curses, relics, aspects, events, mutators. A new theme is a folder.
6. **Short and varied beats long and deep.** A delve is 3 floors x 6-8 rooms + a boss, 20-30 min. Endless mode is the same engine looping with Heat.

## 3. Architecture

```
Delve (a run) -> Floor[] -> RoomNode graph -> Room (template + RoomRule + modifiers + encounter)
                   |             |                                    |
              Theme (skin)   Door preview                       Director (budget)
Build: Class -> Weapon Aspect -> Boons / Curses / Relics / Consumables -> Fragments (run currency)
```

- **Delve:** seed, orb tier, theme sequence, Heat, build, Fragments, timer. Persists nothing outside the run (Journal restores the player). Seed makes weekly/daily runs and replays possible.
- **Floor / graph:** 6-8 nodes in 3-4 columns, branching and merging (Spire shape), so each floor offers a route choice. Node types are weighted with **anti-repeat and pacing rules**
  (never 3 of a kind in a row, a breather after an elite, a guaranteed shop/rest before the floor boss, at most one secret per floor).
- **Room:** only the current room is built in the plot (cheap, no lag, plot-safe); the next two door previews are rolled before you leave. Rooms come in S / M / L / tall footprints.
- **Theme:** block palette swap at paste time (stone_bricks -> theme's brick, etc.), prop lists, ambient fog/light/particles, sound set, mob families, trap set, boss pool.
  Same template reads as a different place in each theme.
- **Director:** each combat room gets a threat budget = f(depth, Heat, class power). It buys from the theme's families by role (tank, brute, skirmisher, ranged, support, flyer, ambusher),
  keeps a **recent-composition memory** (won't repeat a mix or a lead mob within 4 rooms), and may attach an **affix** (Fallen's phase, undying, shadow_step, fear_aura, colossus...).
  Elites are a normal mob + 2 affixes + a name + a drop. Waves, ambushes (chest or door springs it), and reinforcements are director calls, not hand-placed.
- **Room modifiers (mutators)**, 0-2 per room, shown on the door: Darkness, Low gravity, Rising water, Cursed floor (random tiles hurt), Mirror (controls swap sides), Fog of war,
  Frenzy (mobs faster, rewards x2), Silence (no spells), Hot (burning ground), Glass (everyone dies in few hits).

## 4. Room jobs (the catalogue the engine ships with)

Each is one `RoomRule`; most take any template of the right size.

| Group | Rooms |
|---|---|
| Fight | Combat (waves), Ambush (loot springs it), Elite, Horde (survive N s), Hunt (find the marked one in the dark), Arena (locked doors, a mutator), Mimic hall (chests lie) |
| Skill | Platform gauntlet (lava, magnet polarity, crumbling), Trap corridor (dart, saw, flame, boulder), Parry duel (one knight, no healing), Bullet hell, Sandstorm / Frozen crossing (noise draws the worm, warmth runs out), Rhythm plates |
| Puzzle | Lamp order, Plate order, Echo (repeat the sequence), Mirror (symmetry), Weighted scales, Rune lock (clue found in an earlier room), Pipe/flow |
| Stealth | Warden's vault (sound sensors), Patrol (guards with sight cones), Heist (steal and run) |
| Choice | Boon shrine (3 offers), Curse altar (bargain), Merchant (Fragments), Forge (upgrade/reroll weapon aspect), Rest (heal or reroll), Gambler, Event (a short scene with 2-3 options and consequences), Secret (found by a clue), Vault (key from a miniboss) |
| Boss | Miniboss (mid-floor, drops a key or relic), Floor boss (a memory boss from `trials.json`, empowered, one rule) |

Wesley's keys become **one** mechanic: a miniboss or puzzle drops a *Sigil*, a Vault door takes it. No coloured keys.

## 5. Mobs and variants

- **Families per theme** in JSON: `{entity, cost, role, min_depth, tags, nbt, weight}`. Each theme owns 8-14 entries across roles so two fights in a theme still differ.
- **Variants** of a family: *Hollow* (fast, fragile), *Bulwark* (shielded, slow), *Bloom* (dies into hazards), *Veiled* (invisible until close), *Hexed* (casts), *Pack* (spawns as 4), *Echo*
  (spawns again once at 30% health). One variant per mob type per room, never the same twice running.
- **Pack-mod sources**: Twilight, Aether, Cataclysm, Illagers, Alex's Caves, Graveyard (the Spire's strata list) via `compat/<mod>` gates; the base set uses vanilla + our own mobs.
- **Elites/bosses** reuse the memory-boss work; their per-boss rule (weak points only, resists your damage, bullet hell) is a Floor-boss modifier, not a new room.

## 6. The build: classes, weapons, boons, curses, relics

- **Class** (7 wanted: Warrior, Ranger, Summoner, Duelist, Berserker, Engineer, Pyromancer): a starting kit, a primary verb, a dash/ability, 1 passive. Unlocks widen options, not power.
- **Weapon aspects** (Hades): each class weapon has 3-4 *aspects* that change its moveset or rule, e.g. Sword -> *Echo* (every third swing repeats), *Tide* (sweeps, pushes), *Hunger*
  (heals on kill, hurts you over time), *Gale* (long dash strikes). Found weapons in a run roll a base + 1-2 affixes + one signature trait; the Forge room rerolls or upgrades.
- **Boons** (3 offered, pick 1; rarity Common / Rare / Epic / Legendary): sources are *Currents* (themed families, named by effect, no new lore): **Edge** (damage), **Guard** (defence),
  **Step** (mobility), **Spark** (elemental on-hit), **Mind** (cooldowns, pickups), **Tide** (sustain). **Duo boons** unlock when you hold two families; **Legendary** needs a prerequisite set.
  Each boon is data: trigger (on_hit, on_dash, on_kill, on_damage_taken, timer, room_start), effect, stack rule, tags.
- **Curses** as bargains: take a curse for a reward (curse of weight: -speed for +damage; of hunger: no healing for a Legendary boon offer). Some are **cleansable** at altars for Fragments,
  some mark an upcoming room as harder. Curses read as a trade, never random punishment.
- **Relics:** passive items from elites and shops, a few slots, with downsides on the strong ones (Glass heart: +60% damage, 1 life bar).
- **Consumables:** flasks, throwables, a grapple, a revive token; one per slot, found not crafted.
- **Fragments:** run currency only (merchant, forge, curse cleanse). Nothing carries over.
- **Passive Skill Tree and Heat:** the tree applies; Heat is stackable opt-in modifiers (per `POST_AZAZEL.md`) that raise budget and affixes and pay more.

## 7. Why it will not feel repetitive

Seed + graph route choice; door previews; 0-2 mutators per room; recent-composition memory in the director; affix and variant rolls; 5+ templates per room job and a palette swap per theme;
a 20-30 min length so a theme is never overstayed; boons that change what the weapon does, not just numbers; events with consequences; weekly seed rotation; unlockable classes and aspects.
**Budget rule:** content is counted in *rooms and rolls*, not bosses. Target for v1 per theme: 12 templates, 10 mob entries, 3 mutators, 1 trap set, 2 minibosses.

## 8. Authoring: how rooms get built

Hand-building ~100 NBT rooms is the cost trap. Plan: **procedural room builders in code** (like `Maze` / Asterion's `ArenaBuilder`) for the shells (box, hall, cross, ring, pit, bridge, tower)
with markers and props placed by the theme; **hand-built NBT only for set-pieces** (boss rooms, vaults, a theme's signature room). Third-party `.nbt` from the two mods needs the authors'
permission first (LR is a custom licence, Wesley's is MCreator/unknown): treated as inspiration only until the owner confirms.

## 9. Build order

1. **Core:** Delve run state, floor graph + door preview, one room at a time, Director, 4 room jobs (Combat, Elite, Rest, Boon shrine), one theme, Warrior, 12 boons, 3 curses, floor boss from `trials.json`, rewards hook.
2. **Build depth:** Fragments, Merchant, Forge, aspects, relics, duo boons, curse altar, 7 classes (one at a time).
3. **Room breadth:** Skill / Puzzle / Stealth rooms, mutators, events, secrets, miniboss keys.
4. **Themes:** a second and third theme (each = a folder), pack-mod families behind `compat`.
5. **Meta:** unlock tree, weekly seed, Heat tiers, leaderboard, Endless loop.

Dev frames: `-Pautoshot=delve`; every room job gets a `/groid memory delve room <job> <theme>` test command.

## 10. Open choices (asked 2026-11-02, answers recorded below)

**Decided:** layout = door choice, one room at a time. Rooms = code builders plus hand-built set-pieces, with *different themes* to keep it fresh. Length = 20-30 min, 3 floors + boss.
First themes: Catacomb / crypt, Frozen vault, Sunken temple, Nether fortress / Forge, and an Alex's Caves **Toxic** theme (behind `compat`, needs Alex's Caves loaded).
Open: which theme ships first for the core build; the exact boon Currents list; whether Toxic's mobs come only from Alex's Caves or need stand-ins when it is absent.

## 11. Built (0.155.0): the core

`com.groid.cinematics.memory.delve`: `Delve` (the run), `Plan` (door offers, pacing rules, `PlanTest`), `Room` (code-built rooms: hall, pillars, cross, ring, pit), `Director` + `Spawner` (threat budget, variants, affixes, mutators),
`Build` + `DelveEvents` (boons and curses), data in `data/groidcinematics/memory/delve/` (`themes.json`: Catacombs, Frozen Vaults, Sunken Temple, Ashen Forge; `boons.json`: 17 boons, 4 curses).
Three floors of six rooms, three themes (one per floor), door choice, boss from `trials.json`. Rooms: fight, ambush, elite, shrine, bargain altar, rest, guardian, boss. Fragments pay boon rerolls and the Rest room's Meditate.
Try it: `/groid memory enter artifact delve`; dev: `/groid memory delve next|skip|state|grant <id>`; `-Pautoshot=delve [-Pdelvesteps=N]` plays it and writes `delve_NN.png`.
The Labyrinth's dread music and fog are Labyrinth-only (`DreadMusic`), so a delve is bright and readable. Not built: orbs rolling a delve, merchant, forge, relics, classes, duo boons, Toxic theme, real rewards.

## 12. Rooms (0.156.0): layouts and live hazards

Rooms are no longer an open box. `Blueprint` is a heightmap (floor height or chasm per cell, obstacle, material), generated by layout, checked for connectivity by `BlueprintTest`, then drawn by `Room`:
**Colonnade** (2x2 pillars, broken sight lines), **Colosseum** (sunken pit, ringed wall, four ramps, raised corner perches for shooters), **Chasm** (ring, island, four bridges over lava, water or void),
**Nave** (cross with three-step galleries and cover), **Yard** (low walls and pillars: a series of corners), **Ziggurat** (terraces up to a plateau), **Gauntlet** (a narrow hall: slalom, traps, sweepers),
**Archipelago** (floating islands at different heights joined by one-block bridges), **Rink** (ice with bumpers). Every room keeps a flat entry pad and door band. Shooters and casters spawn on high ground, brutes below.
Hazards (`Hazard`, all telegraphed, all hurting mobs too): floor **traps** that light then strike, a **sweeper** beam to jump, **lanes** of fire across the room, a quadrant that **pulses**, **crumbling** planks.
A theme (`themes.json`) lists its layouts, what fills its chasms, its trap kind and its hazards. Falling out of a room costs a quarter of your health and puts you back at the entry; mobs knocked in die.
Next: NBT set-pieces from the ported Archaion, Asterion and Melkor structures as hand-built rooms (the loader needs spawn cells read from the template), more layouts, enemy-side room events.

## 13. Floors of authored rooms (0.157.0): roam, clear, choose

Decided 2026-11-02 (the code-built rooms of §11-12 were bland boxes; they and their hazards are gone): a floor is many **authored rooms joined door to door** and roamed freely,
after Wesley's Roguelike Dungeons, lrdynamicdungeon and the Ancient Keep itself.
- **Layout** (`Layout`, `LayoutTest`): a room set's start room goes down, its guardian room on the start's `main_path` doorway, then rooms grow from open doorways (jigsaw to jigsaw, any
  rotation, up and down doorways join levels) until the floor has its size, never overlapping, inside the plot. Spare doorways are walled up with the set's `seal`.
- **Floor** (`Floor`): places the templates, turns jigsaws into their final blocks, reads Archaion's coloured-concrete markers as authored spawn spots, and walks every room from its
  doorways (steps, drops, ladders) for ground and high ground to spawn on.
- **The run** (`Delve`): walk into a fight room and its doorways are barred (`reinforced_bars`) until its waves are dead; quiet rooms (shrine, altar, rest, treasure) wait for you. Signs over
  every doorway show what is beyond (kind, reward, mutator). When every fight room is cleared, the start room's gate to the guardian opens; beat it, take a boon, then choose the way down
  on pedestals: **the stair** (plain), **the perilous way** (a mutator on every fight, a treasure room, double Fragments), sometimes **the long way round** (+3 rooms). Floor 3 ends with
  the set's boss (the Archaion keep: the Last of Deepslate) or the orb tier's memory boss.
- **Plan** (`Plan`, `PlanTest`): per floor a shrine and a rest (dead ends first), sometimes an altar and a treasure room, elites away from the entrance from floor 2 on, now and then an ambush.
- **The Archaion keep set** (`themes.json`): the ported keep rooms plus six new ones in its style, made by `tools/make_keep_rooms.py` into `structures/archaion/delve/`: the **Crucible**
  (a lava pool under a grated cross and a hanging cage, raised hearths for shooters), the **Cell Block** (barred cells, some torn open, a grated gallery above), the **Cistern** (a water
  shaft with a ramp spiralling up to a second level), the **Sentinel Gallery** (alcoves of dormant figures, a dais), the **Echo Vault** (treasure, a stepped dais in sculk), the
  **Broken Bridge** (a chasm crossed by a bridge with gaps to jump). Mobs: Slated, Wight, Haunter, Grimoray, Brave, Deepslate Sentinel; elites Brave and Sentinel.
Dev: `-Pautoshot=delve` plays a whole run; `-Pautoshot=keeprooms` photographs each new room alone (`keep_<room>_a|b.png`).
Next: more room sets in the same way (Asterion's catacombs and forge), Archaion's teleporters as shortcuts between cleared rooms, a floor map.
