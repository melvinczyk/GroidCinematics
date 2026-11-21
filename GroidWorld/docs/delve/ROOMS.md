# Delve rooms

The memory delve (`memory/delve/`) builds each floor from one room set in `data/groidcinematics/memory/delve/themes.json`. A run draws one set:

- **The Ancient Keep** (Archaion): Archaion's own keep rooms (`structures/archaion/ancient_keep`, ported as they are; their `_x` copies are their
  variants), and hand-built keep rooms from `tools/make_keep_rooms.py` (`structures/archaion/delve`: scriptorium, cell row, ore store, sentinel
  hall, armoury, pump room, smithy, sculk vault; keep corridor and keep stair as passages). Guardian: the Sentinel Forge. Boss room: Archaion's
  arena, where the Last of Deepslate fights.
- **The Labyrinth of Asterion**: Asterion's own rooms, ported (its catacomb cells, crossings, parkour and puzzle rooms, the cursed brazier room,
  the forge, the gold reserves and the staircase; lofts its builders reached by a vine get a ladder), and hand-built rooms in its style, all
  from `tools/make_asterion_rooms.py` (and, from 0.161.0, `tools/make_labyrinth_more.py`: Bull Ring (a 37-wide sand bowl in three terraces), Maze Spire (vertical),
  Flame Gauntlet (trap) and Vine Cistern) (`structures/asterion/delve`: bone store, counting house, bull stalls, lamenters' crypt, fire works;
  maze corridor and maze stair as passages). Entrance: the Gate Hall. Guardian: the Threshing Floor. Boss room: the Bull Gate; the last
  floor's boss is Asterion's own Minotaur in its own arena (`memory/delve/MinotaurBout`, built round the Memory dimension's origin, one bout at
  a time; `-Pautoshot=delveboss -Pdelvetheme=asterion` goes straight to it).
- **The Toxic Caves** (Alex's Caves): dark radrock caverns with ruined pre-war buildings in them, hand-drawn in `tools/make_toxic_rooms.py`
  (`structures/toxic/delve`): no lanterns (the light is the acid's and the uranium's), toxic waste spilled through every room. Mobs:
  Gammaroach, Nucleeper, Brainiac (without Alex's Caves the set has no mobs and is skipped). Entrance: the Cave Mouth. Guardian: the
  Containment Cavern. Boss room: the Meltdown Cavern, where the orb tier's memory boss is fought. Tunnels as passages.

- **The Cursed Tomb** (Cataclysm's cursed pyramid): the trap-heavy set, `tools/make_tomb_rooms.py` (`structures/tomb/delve`), docs/delve/SETS.md.
- **The Copper Works** (Trial Chambers, EEEAB's coreforge): a buried workshop-vault of tuff, dungeon brick and copper in every stage of weathering,
  `tools/make_copper_rooms.py` (`structures/copper/delve`), docs/delve/SETS.md. Mobs: EEEAB's Immortals. Guardian: the Crucible. Boss room:
  the Heart Engine (EEEAB's Immortal).
- **The Frozen Prison** (Cataclysm's frosted prison): an ice-locked prison under a glacier, `tools/make_frozen_rooms.py` (`structures/frozen/delve`),
  docs/delve/SETS.md. Mobs: draugr, strays, Aptrgangr. Guardian: the Warden's Hall. Boss room: the Frozen Chapel (Maledictus).
- **The Stone Labyrinth** (Dungeon Now Loading, CC0): `tools/make_stone_labyrinth_rooms.py` (`structures/stone_labyrinth/delve`),
  docs/delve/SETS.md. Guardian: the Pillar Sanctum. Boss room: the Throne of Duality (Fairkeeper Ouros).
- **The Magnetic Caves** (Alex's Caves): galena caverns with the ruins of a magnet works, `tools/make_magnetic_rooms.py` (`structures/magnetic/delve`),
  docs/delve/SETS.md. Guardian: the Field Ring. Boss room: the Magnet Foundry (the orb tier's memory boss).
- **The Soul Sanctum** (Jaden's Nether Expansion): the mod's sanctum ported and grown to 74 rooms with rooms from five other libraries put into soul slate,
  `tools/make_sanctum_rooms.py` (`structures/sanctum/delve`), docs/delve/SETS.md. Guardian: the Sanctum Arena (the mod's own). Boss room: the
  Treacherous Ring or the Nave, 105 across (the orb tier's memory boss).

**Arenas** (boss rooms, guardians drawn for a set, kind `elite`): one floor, no second level and no stairs up to one. Archaion's final room
(`archaion/ancient_keep/arena`) is the model: an open inlaid floor, the walls in buttressed bays, a great gate and a throne (docs/delve/SETS.md).

**How big a floor may be**: a floor spreads at most `Floor.REACH` (172) from its plot's centre and from 60 under to 180 over it; plots are 384 apart
(`memory/Plots`). There is no room size limit besides that: a boss arena 105 across fits with a start room and a dozen others.

Every set has an entrance, a guardian, a boss room, at least three miniboss arenas (kind `elite` first), trap rooms (traps on pulses, crumbling
floors, rising fluids) and vertical rooms (three or more floors, ten or more blocks of climb). docs/delve/<set>.md has each set's roster.

**Passages** (`"kinds": ["passage"]`) are corridors, stairs and tunnels the floor builder puts between rooms: never fought in, not counted in a
floor's size, and a passage's far end always gets a room (`Layout`).

A set names its `start` room, its `guardian` (the room every floor ends in) and its `boss_room` (the last floor ends there instead).
`requires` lists the mods whose blocks its rooms are built of: without any of them the set is skipped (a template's unknown blocks load as
air, so their walls and floors would be holes). Decoration from any other mod is optional: it just disappears. A room's
`variants` are other templates of it, one drawn each time it is placed (`Floor.variants`): they must match it (size and doorways), or they are
left out with a warning.

## Designing a room

The 2026-11-19 hand audit rebuilds the generated rooms one by one: docs/delve/ROOM_AUDIT.md has the method, the tools and the rules it
added (no filled-and-carved boxes, walls composed bay by bay, terrain drawn by hand, a story per room). It overrides anything below that conflicts.

Archaion's keep and Asterion's catacombs were read room by room before these were built (`tools/room_check.py --plan` on their templates); what
makes theirs good, and what every room here keeps to:

- **A place, not a hall.** Each room is something: a barracks, a cell block, an archive, an ossuary, a pump room. Its props say so, and they are
  the cover: bunks, racks, shelves, consoles, drums, sarcophagi.
- **No size limit.** A room is as big as its fight needs: a pillared hall 35 wide, a bowl 37 across, a shaft 36 tall are all in. Small rooms
  stay (a foreman's office is 13 by 17), and a set mixes them on purpose. Big rooms get `max_open` raised in their `check` (a fight needs floor); every
  other rule below still holds. Passages stay narrow.
- **Zones.** Two to four parts split by partitions, colonnades or furniture, with more than one way between them. No big flat field: the share
  of floor whose 7x7 neighbourhood is all floor at one height stays under 12% (`open` in the walk check).
- **Levels.** Two or more floor heights joined by stairs: a loft, a gallery or catwalk over a lower floor, a sunken pit, terraces. Doorways sit on
  different levels, so a room joins levels of the floor.
- **Walkable.** A player walks, climbs stairs and slabs, drops down, climbs ladders or scaffolding, or jumps a one-block gap, and nothing
  more. Never a hop up onto a full block: every flight's top step is a stair flush with the floor it reaches (the walk check fails a room
  where floor is reached only by hopping, and prints where). Every doorway reaches every other; nearly all floor is reached (what is not is the top of something, or a sealed cell).
- **Hazards in the room's own terms:** lava under grates, acid in sumps, fire traps in the walls on a pulse (below), never a gap to jump.
- **Props with intent.** Every prop is there for a reason the room's story gives (the pot over the fire, the ink barrels by the desks), never
  a scatter of random blocks.
- **Built by hand.** Each room is placed block by block (a cave as a drawn map of floor heights and head room), looked at from inside in
  sectioned real-texture renders and in game from its doorways, and fixed until it reads has the research.

The generators share `tools/delve_kit.py`: the `Room` builder and its parts (`platform`, `balcony`, `flight`, `partition`, `pit`, `ladder`,
`pillar`, `railing`), the walk check every room must pass before it is written (`check`, from `room_check.Walk`), `reach_lofts` (a ported room's
lofts its builders reached by a vine or a jump get a ladder) and `auto_markers` (spawn spots for a room with too few). A room that fails prints its
plan (heights, unreached floor as symbols) and why. Run the generators from `GroidWorld/`; they write gzip without a timestamp, so rooms that did not
change stay byte-identical.

**Ported rooms.** `tools/port_reference.py` turns a reference mod's piece (copied into `tools/refs/<mod>/`) into a room of a set: one block for one
block, its jigsaws as doorways, the source's gameplay taken out, flush steps for its hops; `tools/make_ported_rooms.py` finishes each by hand
and checks it. docs/delve/REFERENCES.md ("Round 6") has the libraries surveyed, the rules and the rooms made.

## The 2026-11 expansion

of them 40-55 across; `tools/delve_big.py` (parts for big rooms) and `tools/delve_port.py` (porting a reference mod's room, stamping its set pieces).

## Decoration and shared parts

`tools/delve_decor.py` dresses rooms with small props: sacks, urns, jars, goblets, hourglasses, skull piles, candles, candle holders, wall sconces,
webs, chiseled shelves, banners and stacked crates. The Supplementaries and Amendments ones are optional: a template that names a block the game does
not know loads it as air, so a pack without the mod loses the prop and nothing else, which is why decor carries nothing a room needs (nothing walked
on, no spawn spot, nothing that holds a door). Each prop is placed by hand at a chosen cell, a handful to a room, never on the route.
`tools/delve_parts.py` has `spiral`, a square stair of three flights round an open well with a gallery ring at the top (the tall rooms' stair).
`tools/wire_rooms.py <set> <folder> room:weight:max:kinds ...` lists written rooms in `themes.json` (idempotent; every `_b`, `_c` template on disk becomes a variant).

## A room's parts

- **Doorways**: a jigsaw in the floor on the room's face under a 3 wide, 3 or 4 high opening (`Room.door`, or `Room.doorway` for the jigsaw alone). The start
  room's way to the guardian has a pool ending in `main_path`. Doorways may sit at any height; a room with doors on two levels joins two levels.
- **Spawn spots**: Archaion's coloured concrete at foot height (any colour; the colour is only a note of who was meant to stand there). Without them the floor
  walks the room from its doorways for places to stand.
- **Events**: data markers, structure blocks in DATA mode whose metadata names an event (`Room.event`). `Floor` takes them out when the room is placed and
  puts `base=<block state>` in their place; `RoomEvents` runs them from the moment the doors bar until the room is cleared, then restores everything.

| event | arguments | what it does |
|---|---|---|
| `pulse` | `every phase len from base` | a redstone block for `len` ticks every `every` ticks (from wave `from`): fires what it touches |
| `crumble` | `r depth at` | on wave `at` the floor within `r` cracks for 2.5 s, then falls away, lowest layer first |
| `rise` | `fluid h r every from` | lava or water fills the basin within `r`, one layer every `every` ticks, `h` layers at most; drained when cleared |
| `lights` | `at flicker` | on wave `at` every light in the room goes out (`flicker=true`: they stutter back now and then) |

## Traps a pulse can fire

Put the pulse cell next to the trap (behind a wall face, under a floor trap): a redstone block powers only the six blocks touching it.

- Asterion's **fire burst trap** and **spewer** (`asterion_fire_burst_trap`, `asterion_spewer`, ported here): a burst of Greek fire 7 blocks down its facing
  (14 damage, Greek fire), or a poison cloud. They fire on a rising redstone edge; their own timer runs only if the template gives a `PeriodSeconds`.
- Legendary Monsters' **small and big spike traps**: spikes up while powered (the pulse's `len` is how long).
- Hadean Breathe's **shooting flame trap** (set in the floor): a pillar of fire on a pulse, and whenever something steps on it.
- Vanilla **dispensers** (`Room.dispenser`, loaded with arrows or fire charges) and pistons.

Traps that need no pulse: Supplementaries' bamboo spikes and Dungeon Now Loading's spikes (hurt whatever stands in them), Eeeab's stepping traps.
Archaion's teleporter pads (`Room.teleporter`) carry a player to the nearest pad of the same colour: give each pair in a room its own colour.

## Looking at rooms

docs/delve/REFERENCES.md has the reference structures (which mod, which file, what it teaches), the decoration the pack offers, the user's
rules and what is left to build. Render any structure with the pack's textures: `tools/struct_look.py` (cutaways per height, near walls
stripped, plans, zoom) and `tools/struct_sheet.py` (a contact sheet); `tools/room_hops.py <maker> <room>` explains a stair-rule failure.


- Without the game: `python tools/room_check.py <room.nbt> ... [--plan] [--top N]` (levels, openness, palette, spawns, events, the walk, a map);
  `python tools/room_preview.py out.png <room.nbt> ...` draws them from above with the roof cut away.
- In game: `./gradlew runClient -Pautoshot=keeprooms -Pkeeprooms=<id,id#1,...> [-Pdelvetheme=asterion|toxic]` (`id#n`: its variant n) places each room alone and shoots it from its
  doorway, from above, and from above after its events have run two waves (`keep_<id>_c.png`).

## Editing rooms in game (`/groid delve ...`, also `/groid memory rooms ...`)

Operators only. Every room file of a set placed raw (jigsaws, markers and events as authored) in a labelled grid, edited by hand, saved back.

| command | does |
|---|---|
| `rooms place <set> [force]` | every piece, variant and unwired file of `<set>/delve` in a grid from your feet (rows 240 wide, 8 apart), a sign at each (name, size, role), a smooth-stone floor under each. Refuses if earlier placed rooms have unsaved edits (`force` discards them) |
| `rooms status <set>` | each room placed (untouched), modified (with the first three changed cells) or saved |
| `rooms save <set> [room] [force]` | every modified room (or the one named) written to its own file; unchanged rooms are not touched |
| `rooms restore <set> <room> [orig]` | the file put back to its latest backup (or the first one ever, `orig`), and the room placed again |
| `rooms goto <set> <room>` | stand at the room's corner |
| `rooms clear <set> [force]` | remove the showcase |

How it keeps rooms and files together: rooms are read from the source tree (`<gameDir>/../src/main/resources/...`, or `-Dgroid.rooms.root`), not the jar,
so a saved edit shows on the next `place` with no rebuild. `<gameDir>/delve_rooms/<set>.json` records each placed room's file, box and a hash of
what was placed; a save writes exactly that box to exactly that file, and never a room that has not changed. Before a write the file is copied to
`delve_rooms/backups/<set>/<room>.orig.nbt` (once) and `<room>.<timestamp>.nbt`; the write goes to a temp file, is read back and compared, then moved into place.
A save refuses an empty room, a missing source file, and a room whose jigsaw count changed (`force` if meant). Edit inside the box: a room cannot be resized here.
Rooms are placed as the game places them (neighbour and shape updates on, so stairs turn their corners and bars connect) with their scheduled ticks dropped, so they hold still until you touch them (a hopper's cooldown is ignored). Spawn markers (the coloured concrete) are not shown: they are hidden on placement and written back on save.
Saved files spell out default block properties (`waterlogged:false`), so a saved room's file differs in bytes, not in blocks.

Test it: `./gradlew runClient -Pautoshot=roomtool -Proomset=<set> [-Proomname=a,b,c]`: places the set, edits three rooms (blocks on three layers, a stair state, a chest holding diamonds, a solid corner carved to air), saves, places the set again from the files, checks every edit with `execute if block|data` (`Test passed` in the log), restores the originals and clears. Verified 3 Nov 2026 on Copper (42 rooms) and Asterion (52): 18 of 18 checks each, no file left changed.

## Boss arenas and grand halls

Each set's boss room is drawn on its own in `tools/make_boss_arenas.py` (`<set>/delve/boss_arena.nbt`, the `boss_room` piece), 73 to 81 across, one block for the mass and one for
the floor, every flight flush (`tools/stair_check.py` finds nothing): Copper's Heart Engine (round foundry, a crucible island in a lava moat under grate, a gallery 13 up with a
bank of furnaces), Frozen's chapel (a cross-shaped nave, galleries down every arm), Stone Labyrinth's Throne of Duality (round, light west and dark east, two thrones), Magnetic's
foundry (eight-sided, field-line rings, four coil towers), Tomb's Royal Burial (a three-tier ziggurat in a square colonnade), Toxic's Meltdown (a web of catwalks over a sump of acid).
Archaion keeps its own arena and Asterion fights in the Minotaur's (MinotaurBout). Frozen, Stone Labyrinth, Tomb, Magnetic and Toxic each have a second arena,
`boss_arena_b` (same box and doorway, a variant of the boss room). Elite fights get a `grand_hall` (45 across, `tools/make_grand_rooms.py`). Not yet played through
in a real floor-3 run.
