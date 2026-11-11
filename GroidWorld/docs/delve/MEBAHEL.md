# The Dwemer Ruin and the Draugr Barrow (Mebahel's dungeons), the Automaton and the Dead Horn

Two delve sets built from Mebahel's dungeons, kept as Mebahel built them, and the mobs that live in them, all ported into Groid World (2026-11-11,
branch `claude/delve-mebahel-expansion`). Groid World needs none of the source mods. Credits: `docs/THIRD_PARTY.md`.

## Tools

| tool | does |
|---|---|
| `tools/intermediary_to_moj.py` | Fabric intermediary names (`class_1297`, `method_5643`) in decompiled Fabric code to Mojang's, from Fabric's `intermediary-1.20.1.jar` and ForgeGradle's `client_mappings.txt` |
| `tools/port_mebahel.py` | copies the decompiled Mebahel mods into `added/mebahel` (`--assets`: geo, animations, textures, sounds, particles, blockstates) |
| `tools/port_dodo.py` | the Dead Horn into `added/dodo` |
| `tools/jigsaw_layout.py` | where each piece of a jigsaw structure sits, from the pieces' own jigsaws (how Raldbthar, Blackreach, the Fort and the Bastion are assembled) |
| `tools/make_mebahel_rooms.py` | every Mebahel room as a delve room (`--dry` checks only) |
| `tools/make_flow_arenas.py dwemer draugr` | each set's entrance, guardian, boss and miniboss arenas in its stone |

Source pieces: `tools/refs/mebahel_dw/`, `tools/refs/mebahel_dr/` (the jars' `data/<modid>/structures/`, CC0).

## Mobs

Registered as `groidcinematics:mb_<original id>` (Mebahel), `groidcinematics:myth_automaton`, `groidcinematics:dodo_dead_horn`. Their models, animations and
textures ship in the original namespaces (`assets/mebahelcreaturesdwarven`, `.../mebahelcreaturesdraugr`, `.../mobs_of_mythology`, `.../dodosmobs`); sound events
are `groidcinematics:mb/<mod>/<name>`, `dodo/<name>`, `myth/robotic_voice`.

| mod | entity | ported | delve |
|---|---|---|---|
| Dwarven | Dwarven Sphere | yes (melee and bow modes, transform, rolling sound) | Dwemer: skirmisher |
| Dwarven | Dwarven Spider | yes | Dwemer: melee |
| Dwarven | Dwarven Spider Guardian | yes (jump attack) | Dwemer: skirmisher, elite |
| Dwarven | Dwarven Centurion | yes (steam, area and dual blows) | Dwemer: brute, elite, **boss** |
| Dwarven | Pressured Steam (projectile) | yes | the Centurion's |
| Dwarven | Dwarven Arrow (projectile) | yes | the Sphere's |
| Draugr | Draugr | yes (biome variants, potions, block) | Barrow: melee; Frozen Prison: melee |
| Draugr | Draugr Archer | yes | Barrow: ranged; Frozen Prison |
| Draugr | Draugr Wight | yes | Barrow: melee, elite; Frozen Prison |
| Draugr | Draugr Scourge | yes (ice spike, frost spells) | Barrow: disruptor |
| Draugr | Draugr Overlord | yes (spin, block, special, rubble) | Barrow: elite |
| Draugr | Skeleton Warrior | yes | Barrow: melee |
| Draugr | Skeleton Warrior Head | yes (what a felled warrior leaves) | its warrior's |
| Draugr | Infernal Draugr | yes (summons atronachs, dodges) | Barrow: summoner, elite |
| Draugr | Flame Atronach | yes | Barrow: ranged; the Infernal Draugr's summons |
| Draugr | Firebolt, Frost Spike, Frostbite, Ebony Arrow (projectiles) | yes | the casters' and archers' |
| Draugr | Falling Rubble (`block_scan_entity`) | yes | the Overlord's slam |
| Mobs of Mythology | Automaton (the Bronze Golem) | yes, GeckoLib, always hostile (no taming) | Dwemer: brute, elite; Copper Works: brute |
| Dodo's Mobs | Dead Horn (the huge dinosaur) | yes, with its falling blocks, screen shake, breath, ring | Barrow: **boss** (needs a 36-clear arena: only the boss room) |

Not ported (not mobs, or not asked): the mods' items, weapons, armour, staffs, bows, soul gems and food; the Draugr raid; world spawning; config screens; the
player-built, soul-gem spellcaster traps; chests and the Draugr altar (the user: "just mobs and structure"); Elder Scrolls Core's alchemy
and lockpicking, and its standing stones' blessing (the stones are ported, "Caves"); Dodo's other bosses (Bone Chimera, Lizardman Guardian, Mecha Dino) and its boss music.

### Bugs fixed on the way (marked `GROID FIX`)

- (Found, not shipped: the original built its firebolt traps' block entity type from the frost-spike trap, so they shot ice. The traps are not ported.)
- The gear block's start sound called a class the mod does not have (dead reflective code): removed; the block entity starts the loop.
- The sphere's walk sound `stop()` called itself forever: `halt()` stops the sound.
- The Automaton smoked at fixed 50/25 health whatever its max: half and a quarter of max.
- Dodo's bosses refused every potion effect (they read a tag the mod never shipped): they take effects like any mob.
- Decompiler artifacts (reused names, raw goal types) fixed where they did not compile.

## Structures

### Inventory, Dwarven Automatons (57 pieces)

| pieces | what | ported as |
|---|---|---|
| `dwemer_ruin_room_start`, `room_1`..`room_6` | the ruin's halls | `dwemer_start`, `dwemer_hall`, `dwemer_works`, `dwemer_cross`, `dwemer_gallery`, `dwemer_forge`, `dwemer_cistern` |
| `dwemer_ruin_corridor_1`..`5`, `corridor_up`, `corridor_down` | corridors, two with a change of level | `dwemer_passage_1`..`5`, `dwemer_stair_up`, `dwemer_stair_down` |
| `dwemer_ruin_tower_up` | a shaft up out of the ruin | `dwemer_lift_shaft` (dead end) |
| `dwemer_ruin_raldbthar_1`..`4` | Raldbthar, one building in 4 tiles | `raldbthar` (85x41x64, a hall) |
| `dwemer_ruin_blackreach_left/middle/right_1`..`10` (30) | Blackreach, one cavern in 30 tiles | `blackreach` (143x89x234, a hall; walked with jumps, as the game's floor walk does) |
| `end_dwarven_observatory_1`..`3` | the End observatory, 3 tiles | `dwemer_observatory` (a cave, 72x52x103) |
| `dwemer_tower` (both copies), `blackreach_tower`, `blackreach_elevator` | surface towers, the lift down to Blackreach | `dwemer_spires` (a cave, 69x43x69, all four standing in it) |
| `dwemer_ruin_void_up` | an empty jigsaw cap | not a room: it holds nothing |

### Inventory, Draugr Invasion (90 pieces)

| pieces | what | ported as |
|---|---|---|
| `draugr_crypt_big_room_1_a/_b`, `2`, `3`, `3_secret_1/2`, `4`, `5`, `6` | the crypt's great rooms | `barrow_hall`, `barrow_hall_wide`, `barrow_shaft`, `barrow_court`, `barrow_court_hidden`, `barrow_court_deep`, `barrow_tombs`, `barrow_nave`, `barrow_deep` |
| `..._2_secret_1` | Barrow Shaft with its hidden way | `barrow_shaft_b` (variant) |
| `draugr_crypt_small_room_1`, `_secret_1`, `small_room_2` | cells | `barrow_cell` (+ `_b`), `barrow_cell_small` |
| `draugr_crypt_ice_lodge_1`, `2` | ice lodges | `barrow_lodge`, `barrow_lodge_low` |
| `draugr_crypt_skeletal_dragon` | the Skeletal Dragon hall (the Overlord's) | `barrow_dragon` (a hall) |
| `draugr_crypt_corridor_1`, `_up`, `2` (+2 secret), `3` (+2 secret), `3_secret_3/4`, `4` (+secret), `down_1` | corridors, landings, a 7-way stairwell | `barrow_passage_1`, `barrow_passage_up`, `barrow_crossing` (+`_b`,`_c`), `barrow_landing` (+`_b`,`_c`), `barrow_landing_long` (+`_b`), `barrow_corner` (+`_b`), `barrow_stairwell` |
| `draugr_crypt_up_1` | the 47-high stair to the surface | `barrow_spire` |
| `draugr_fort_1`..`6` | the Draugr Fort, 6 tiles | `draugr_fort` (in a cave, 124x54x101) |
| `draugr_bastion_1`..`30`, `under_1`..`15` | the Draugr Bastion, a castle cut into a snowy mountain, 45 tiles | `draugr_bastion` (in a cave, 236x111x153) |
| `draugr_crypt_boss` | a 1x5x1 marker holding the Overlord | **not a room**: its mob is the barrow's elite |
| `ruined_church_1`, `ruin_1`, `simple_grave_1`..`3` | the ruined church, a ruin, graves | `barrow_churchyard` (a cave, 75x39x60: the church, the ruin, six graves) |
| `draugr_tower_bottom` + `_top`, `draugr_crypt_surface_1` | the Draugr watchtower (61 high), the crypt's way down from the surface | `barrow_watchtower` (a cave, 75x72x51) |
| Elder Scrolls Core's six `standing_stones` | the Warrior, Thief, Lover, Ranger, Strider and Traveler stones on their ground | `barrow_stone_circle` (a cave, 76x34x79, a ring) |

### What a port changes (and nothing else)

- Blocks stay Mebahel's: vanilla as built; `mebahel*:` building blocks become Groid World's `mb_*` copies (Dwemer metal, pipes, gears, nirnroot, crimson
  nirnroot, deathbell, hanging moss, glowing wall mushrooms). Stand-ins for what is not ported: chests a barrel, the altar and spellcaster traps chiseled stone
  brick, the dormant spider block Dwemer metal, `antiquebeasts:` strays their nearest.
- **Mechanisms stay.** Unlike other ports, the piston doors on pressure plates, button iron doors and their redstone are kept and work as built (TNT goes).
  Floor behind a closed puzzle door counts as unreached (`secrets`: rooms may reach 45%).
- Spawners and the baked-in mobs go: the delve spawns (their placements chose each set's foes).
- Jigsaws on a face become delve doorways; the four mega-structures are assembled from their own jigsaws first (`tools/jigsaw_layout.py`).
- Floor reached only by a jump gets a ladder (`lofts`: `dwemer_forge`, `dwemer_passage_4/5`, `dwemer_lift_shaft`, the courts, `barrow_landing_long`).
- Then the delve's fix-ups: `level_doors`, `join_doors`, `fix_fluids`, `light_rooms`.

### MCP checks (minecraft-structure)

Looked at with the structure MCP (`open_structure`, `render`, `layer_text`, `structure_info`): the source pieces (`dwemer_ruin_room_start`,
`draugr_crypt_big_room_3`, `dwemer_ruin_corridor_5` with its piston door), and the assembled `raldbthar` (its central dais straddles all four tile seams and
lines up), `blackreach` (all 30 tiles, mushroom groves, towers and bridges continuous), `draugr_fort` and `draugr_bastion`.

## Caves: every piece, surface or not (2026-11-11)

Mebahel's surface and open-air pieces have no doorway on a face, so they stood out at first. Now every one is in (`CAVE_ROOMS` in `make_mebahel_rooms.py`):
`tools/cave_wrap.py` sets a structure, or a group of them, on the floor of a great cave: its own ground is the cave floor (what lies under it goes into the
rock), rock walls 2-5 thick with doorways at floor level on every face (two on a face over 70), a ceiling that rises from head height at the walls to well
over the tallest roof and never comes within 4 of anything built, dripstone, ground patches, lamps in the rock and lanterns hung over the open floor. The
structure itself is untouched. So the delve reads as one huge cave system any structure can stand in, and the same tool gives every other set its huge
rooms (`tools/make_cave_ports.py`, below). Checked like every room: every doorway joined on foot, at least half the floor reached (a tower's top storeys are
decoration), jumps of one allowed as on Blackreach.

The **standing stones** are blocks now (`mb_<stone>_standing_stone`, `StandingStoneBlock`: a 1x2 stone, unbreakable as in the original). Their blessing
(Elder Scrolls Core's screen choosing a power, kept on the player by a mixin) is that mod's own game and is not ported.

### Huge rooms for the other sets (`tools/make_cave_ports.py`)

Whole structures from the Test modpack's mods, each in a cave in the set's rock; their own blocks become vanilla (`FOREIGN`), and a set with a port table has
the vanilla blocks in its stone as every reference port of it. Concrete in the spawn-marker colours becomes a look-alike (it would be read as spawns).

| set | rooms (source) |
|---|---|
| Archaion | `prison_cavern` (Call From The Depth's ancient prison), `fallen_castle` (Antarchy's fallen kingdom castle) |
| Asterion | `toreterror_arena`, `basilisk_lair` (Antarchy) |
| Toxic | `ancient_lab`, `radiation_lab` (Travel Optics' ancient laboratory; its lava pit is the lab's lower storey, not a room of its own) |
| Copper | `copper_workshop` (More Bosses' workshop), `thunder_court` (Thunder Relics) |
| Frozen | `ice_sentinel_hold` (Ember and Icicle's ice sentinel dungeon), `glacier_halls` (three of Epic Structures' large ice rooms in one cavern, 128x56x128) |
| Tomb | `catacomb_maze`, `sunken_library` (Call From The Depth) |
| Stone Labyrinth | `ruined_prison` (Antarchy), `tower_ruins` (Call From The Depth) |
| Magnetic | `artificer_works` (Lost Architects), `marble_forge` (Call From The Depth) |
| Sanctum | `void_cathedral` (Travel Optics), `darkest_altar` (Call From The Depth); `sacrificial_bastion` is in the table but not built: 39% of its floor is reachable on foot (the check wants 50) |

`python tools/make_cave_ports.py --wire` enters them in `themes.json`; then `room_meta.py`, `wire_flow.py`, `room_meta.py`. Wired 2026-11-11: every set has
2-4 rooms `Flow.grand` accepts, and `DelveFloorsTest` lays out 40 floors a set with two of them on every floor (it fails a set with none).

## The sets (`themes.json`)

| | Dwemer Ruin (`dwemer`) | Draugr Barrow (`draugr`) |
|---|---|---|
| entrance, guardian, boss room | `flow_entrance`, `flow_guardian`, `flow_boss` (arenas in the set's stone, `make_flow_arenas`) | the same |
| miniboss arenas | `flow_court`, `_b`, `_c` | the same |
| halls (landmarks) | Raldbthar, Blackreach, the Dwemer halls | the Skeletal Dragon hall, the Fort, the Bastion, the great rooms |
| boss | Dwarven Centurion | Dead Horn |
| elites | Centurion, Automaton, Spider Guardian | Overlord, Infernal Draugr, Wight (Dead Horn is the boss only: no other room holds it) |

Mebahel's rooms are intricate (largest clear square 6-15), so no Mebahel room is an arena (FLOW.md: a miniboss needs 17, a boss 36); the arenas are the
sets' own, like every set's, on the model of Archaion's room.
