# How a delve floor is put together: spine, branches, loops, pacing, arenas

The generation overhaul of 2026-11-04 (0.178.0). Code: `memory/delve/` `Flow` (the script), `Layout` (fits rooms to it), `Plan` (what each room is for), `Arena` (what a room can hold),
`Floor` (places it, the corridors, `flowReport`). Data: `themes.json` (`flow`, `corridor`, each room's `kinds`), `room_meta.json` (measured). Tools: `tools/room_meta.py`,
`tools/wire_flow.py`, `tools/port_flow.py`, `tools/make_flow_arenas.py`. The owner's brief: "expansive places that players explore, not a sequence of cramped rooms that exist solely to spawn enemies".

## What was wrong (the audit)

Measured by `python tools/room_meta.py --report`: **clear** is the side of a room's largest square of level floor a walk from its doorways reaches, with nothing on it and four of air over it (a roof does not count).

- **The floor was a tree of fights.** `Layout.grow` hung random rooms off open doors, with the guardian's room bolted to the *entrance*. There was no way on: you went out, cleared a quota, and came back. 80% of rooms were fights.
- **Rooms sat door to door.** A connector was at most one piece, `passage` rooms were a small part of the pool. A walk between fights was a few blocks.
- **Combat rooms were cramped.** Median clear was 5 in every set.
- **Bosses went by box and name, never by floor.** `wire_encounters.py` made a room a miniboss arena if it was 17 across and named right. Frozen's guardian stood in `warden_hall`: 25x14x25 and clear **4**. Its "arenas" included `interrogation` (clear 3), `glacier_heart` (45x45, clear 5). Frozen's boss room (`frozen_chapel`) was 81 across and clear 14: a ring of pillars and an island. Only Archaion's (42) and the Sanctum's (46) boss rooms were real arenas.

## The reference mods: what they do

Read from the jars (`Instances/Test modpack/mods`), the classes as well as the structures.

| | Wesley's Roguelike Dungeons 2.3.6 | Epic Dungeons 0.1.04 |
|---|---|---|
| Size | 4,527 pieces, ~190 a dungeon family, each in four facings | 2,468 pieces, 256 template pools |
| Assembly | Every piece is a tile on a **31-block grid**. A placer block at the end of a tile runs a procedure (`DungeonCrossGlacierProcedure`: pick one of 5 at random by `Math.random() < 0.25` cascades, place 31 on) | Vanilla jigsaw: `start_pool` `ovdb_core`, `size` 5-7, `max_distance_from_center` 100-116 |
| Grammar | `straight`, `cornerleft/right`, `split`, `cross`, `deadend`, `endroom`, `treasureroom`, `locked`, `secret`, `sideroom`, `puzzle`, `miniboss`, `boss` | `core` hub -> `path` -> `room`, rooms built of `room_part_*` (library, dining hall, armoury, garden, prayer hall...), `feature_boss/miniboss/treasure` hung off them |
| Why it feels long | One step is 31 blocks. A `straight` is a 5-wide corridor, often opening into a chamber halfway: **corridor, chamber, corridor** in one tile. Most tiles hold no fight of their own | Long `ovds_path` tunnels (11x11x48), shafts (11x37x11), `ovdp_hallway` (30x14x9) between 35x14x35 halls |
| Pacing | Spawners are in some tiles and not others; side rooms pocket off (`side_rooms_placer`: 11x7x17) | `ovdb_room_part_paths`: 30 variants of nothing but walking |
| Bosses | **A separate piece kind, always the same box:** 31x16x31 of clear floor (clear 19-23), hull of indestructible brick | `feature_boss` hung at the far end, never mixed into `room` |

What we took: **travel is built in** (connectors are real, long pieces), **a boss room is its own kind of room**, **side pockets off the way on**, **most tiles have no fight**. What we did not: WRD's fixed grid (our rooms are every size) and jigsaw's blind growth (it cannot promise an end room).

The other references (`REFERENCES.md`) were re-measured for arenas and connectors: Epic Structures' rooms and WDA's room sets are good halls but have nothing with 18+ of clear under 6+ of air (one `medium_plains_dungeon`, 19). WDA's `scorched_mines_corridor` (9x6x19) and `plague_asylum_corridor` (11x9x17) would serve as more connectors.

## How a floor is made

1. **`Flow.script`** draws the floor's stops from the set's `Style`: landmark halls every `hall_every` stops, a mix of fight rooms and quiet rooms (never two fight rooms running in the script), a miniboss's arena two-thirds along, a quiet room last. `link_min`-`link_max` connectors between stops.
1b. **Grand rooms** (2026-11-11): `Flow.withGrand` makes one or two of the script's halls `GRAND` beats (one in the first third, one past the middle), as many
   as the set has rooms of Raldbthar's footprint (`Flow.GRAND_AREA`, 4400: 85x64 and up, two or more doorways, not a passage). Only such a room fills a grand
   beat, so a huge room stands on every floor, not one in a few (before, Raldbthar's weight 6 against the plain halls' 10 kept it off most floors). A floor that
   cannot be fitted gives up its plain beats first; after three tries a grand beat becomes a plain hall. Every set has two or more: the Mebahel sets their
   ruins and caves, the others whole structures of other mods set in a cave (`tools/make_cave_ports.py`, docs/delve/MEBAHEL.md "Caves").
2. **`Layout.flow`** finds rooms for it. The **spine** is searched depth first with backtracking from the entrance (the exit with the most open ground first) and must end in the end room, so an 80-across arena always fits. A script that cannot be fitted loses a beat, never the end room.
3. **Branches** grow from the spine's spare doors: sometimes a connector, then a side room (quiet, treasure, or a fight worth its reward); some go on. If the floor may have an optional boss, one branch ends in an arena.
4. **Loops**: `Layout.route` looks for pairs of spare doors a corridor can join (straight, with a jog, round one corner, level or with a flight). It is cut from the set's `corridor` stone in `Floor.stitch`, five wide and four high. Never to the end room, and never between rooms more than `LOOP_REACH` (6) apart along the way, so a loop cannot shortcut most of the floor.
5. **What is left** is sealed as before. The end room is moved to index 1 for the run.

The way to the end room is barred **at the door before it**, not at the entrance, until the quota of fights is cleared. A floor's plot grew to 768 (`Plots.SPACING`), `REACH` 360, because a floor is a long walk now. The hunter's clock went from 10 to 15 minutes a floor, and the run's limit from 45 to 75.

## What may never reach a player

Checked at three levels, because each caught something the others missed.

- **Every floor is walked before it is used.** `Floor.build` places a floor, walks it from the entrance through the real blocks (`Floor.walk`), and throws it away and builds another if any room is not reached (up to four tries, then the last with an error logged).
- **No hole shows the outside.** `Floor.sealLeaks` follows air and anything see-through from every doorway and corridor; wherever it passes the floor's own boxes, that cell is walled with the set's seal. This also closes what two different doorways leave where they join.
- **Rooms are clean before they ship.** `tools/join_doors.py`: a room's doorways must meet on foot both ways, with no hop. Where a block or two of height is all that parts them it lays a step of the set's stone; a door it still cannot join is walled up (Epic's shafts failed this in game and are not ported). Variants are checked too: a variant's props can bar a way its main room leaves open, which is what cut Frozen floors. `tools/fix_fluids.py`: plain `ice` becomes packed ice (it melts at light over 11 and floods); a body of water, lava, acid or ectoplasm with air beside or under it freezes in the Frozen set and is filled elsewhere; waterlogged blocks with an open side are dried; holes in a shell are walled; props in a doorway's way go; lone snow and ice bumps on Frozen floors go.
- **Doorways lie in the floor.** `tools/level_doors.py` moves each doorway to the height of the floor just inside it, so no join is a jump (66 stood one too high, mostly WRD's Tomb of Ice and Tomb tiles). `flowReport` counts any step left at a joined door. It also holds ported rooms to their set's palette (no warped planks, no nether wart, no other dungeon's sandstone).
- **Rooms are lit.** `tools/light_rooms.py`: invisible light over walked floor far from any lamp, and lanterns of the set's own hung from the ceiling; one room in four is lit lower for variety, never dark. Frozen stays at light 11, under what melts its snow.
- **A player is never set down in a prop.** A room's `center` is the nearest cell with empty air on it and the eight round it (`Floor.openGround`).

## Entrances and arenas

`tools/make_flow_arenas.py` draws, per set: `flow_entrance` (29 across, four ways out, flat, no climb), `flow_court` (39 across, two doors), `flow_guardian` (45), `flow_boss` (67-75; Archaion and the Sanctum keep their own). The old entrances stand on as ordinary rooms.

## The room audit (2026-11-04, `tools/room_audit.json`)

Every room with weight was scanned and about 150 looked at. `wire_flow.py` applies it: `remove` stand at weight 0, `quiet` lose their fights. `tools/resize_rooms.py` grows the rooms it named by repeating the plainest slice along an axis (68 grown; a room whose reach falls is left alone). **Not done:** its crops (towers mostly rock), and ladders turned into stairs: the rooms with ladder-only levels are listed in its notes, worst in the Sanctum, Asterion and the Magnetic Caves. Entrances, connectors and arenas have no ladders.

## Room categories (`kinds`)

Set by `tools/wire_flow.py` from what a room **measures**, not its name. `RoomMetaTest` holds every set to it.

| kind | needs | used for |
|---|---|---|
| `passage` | a connector with clear < 7 | walked through, never fought in |
| `hall` | 2+ doors and 700 cells of floor, or 40 across, or tall with some floor | a landmark on the way on; nothing waits in it |
| `explore` | any room | left empty. One in three holds a small find ("Left behind") |
| `combat`, `elite`, `ambush` | clear 5+ and 140+ cells | fights. A SMALL room's budget is cut by a third |
| `boon`, `rest`, `treasure`, `curse` | as authored | side rooms first |
| `miniboss` | clear **17**+, head **7**+, 2+ doors | on the way on, past its middle |
| `nemesis` | clear **24**+, head **8**+ | an optional boss, only in a dead end |
| guardian's room | clear 24+, head 8+ | `flow_guardian`, each set's own |
| boss's room | clear **36**+, head **12**+ | `flow_boss`, or Archaion's and the Sanctum's own |

Asterion's boss room is only the gate to the Minotaur's built arena (`MinotaurBout`, radius 30): it is exempt.

## Pacing (`Plan.assign`)

On the way on: about 45% of the stops are fights, **never two running**, the first and the last stop are quiet. A little under half the side rooms are optional fights. Services go to side rooms first; what is left stands empty. Door signs name only what is worth naming: a hall or a quiet room has none.

## Which foe in which room (`Arena`, `Encounters.pick`)

A foe's need is worked out from its real hitbox and its moves: clear >= width x 5 + 6 (3 more for `charge`/`storm`, 2 for `field`/`barrage`, 17 at least for a miniboss, 24 for a boss), head >= height + 3. `Delve.assignFoe` only draws foes the room can hold. A miniboss arena with no foe that fits becomes an elite fight and logs a warning; it never squeezes one in. The foe comes in at the middle of the measured square (`Floor.arenaSpot`), or the nearest cell its body fits at.

## Each set's way

`themes.json` `flow`:

| set | connectors | side rooms | loops | a hall every | reads as |
|---|---|---|---|---|---|
| Frozen | 1-2 | 35% | 1 | 2 stops | long cold walks between great halls, a round glacier-breached arena |
| Stone Labyrinth | 1-2 | 50% | 3 | 3 | branches and doubles back; an octagon arena of old masonry |
| Tomb | 1-2 | 45% | 1 | 3 | burial side rooms off long passages; a square gilded hall |
| Magnetic | 1-2 | 35% | 1 | 2 | shafts and open caverns; a round hall under a coil |
| Toxic | 1-2 | 40% | 1 | 3 | plant corridors; a chamfered works floor, hazard plates in its bays |
| Sanctum | 1-2 | 40% | 2 | 2 | keeps its crypt tunnels and streets; its own arenas stay |

## Adding rooms

Build or port the room, add it to `themes.json` (or to `port_flow.py`'s lists), then `python tools/room_meta.py && python tools/wire_flow.py && python tools/room_meta.py` and `./gradlew test`.

## Looking at it

`./gradlew runClient -Pautoshot=delveflow -Pdelvetheme=<set>`: three floors placed and walked through their real blocks. `GroidWorld/run/delve_flow_<set>_<floor>.txt` has each room, how many blocks from the entrance it is on foot, fights running, unreached rooms and a plan; `screenshots/flow_<floor>_<room>.png` a frame of each room, `flow_boss_<n>.png` the boss in its arena.

## Between the fights, traps and tools (0.179.0)

- **Empty rooms are not empty.** Entering a passage, hall or explore room for the first time (`Delve.quietRoom`): 30-55% hold a **wandering pack** (`roam`: foes of the set, no doors bar, each pays Fragments when it falls, `Wander`), else up to half a **cache** (`cache`: stand on it; Fragments, one in six a gear pick, one in three trapped and wakes a pack). Door signs are gone: what lies beyond a door is a surprise.
- **Fragment pickup** has its own sound (`fragmentSound`: amethyst chime, orb ping; a cluster adds a crystal break, a hoard a level-up chord).
- **Foes never spawn in a wall.** `Spawner.fit` moves a foe to the nearest cell its whole body fits (ground under it) before it joins.
- **Traps.** `tools/door_audit.py` TRAP (floor a player can drop to and never climb back from) was 84 templates. `tools/fix_traps.py` hangs a ladder from each pit to floor that leads back (mended 65); `tools/drop_traps.py` takes the rest out of play (weight 0 / variant dropped). 0.179.1 added rim ladders (up a pit wall, past the rim) and mended 8 more: 9 rooms stay out (powder-snow and water chambers, Glacier Heart, Sanctum spires and terrace court, Sand Ziggurat). Re-run both after adding rooms.
- **More miniboss arenas.** `flow_court_b` (35, round, 2 doors) and `flow_court_c` (45, square, 3 doors) beside `flow_court`, every set; miniboss only.
- **Tools are fast now** (cached walker, one reverse walk for traps, a process per template): `door_audit.py` 2 min per set -> 16 s for all sets; `room_meta.py` 60 s -> 22 s.
