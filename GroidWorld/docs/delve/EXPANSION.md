# Delve theme expansion (November 2026): Frozen, Stone Labyrinth, Tomb, Magnetic, Toxic

Five sets audited and expanded together: 65 new rooms, about half of them 40 to 55 across, a second boss arena for each set, and ports from the
reference mods. Every room passes the walk check (`delve_kit.check`: every doorway reached, 85% of the floor or more, no climb by a jump, two or
more levels); none was played in game yet. Read with [`../DELVE_ROOMS.md`](../DELVE_ROOMS.md) (how a room is built) and each set's own doc.

## The audit (before)

`python tools/room_audit.py <set>/delve` (strict: no jumps) and `room_check.py` over every file, then a look at the reference mods.

| set | files | biggest rooms (not the shared grand hall and boss arena) | what was wrong |
|---|---|---|---|
| Frozen Prison | 46 | Frozen Lake 33x29, Glacier Gate 19, Warden's Hall 25 | almost all rooms were the prison (cells, halls, a kitchen); none of the glacier itself, no settlement, no temple, no crystal; one big room |
| Stone Labyrinth | 38 | Great Nave 35x31, Catacomb Maze 27 | rooms were halls in a row: no real maze, no two-level circulation, no monument; Spiral Tower reached only 35% of its floor without a jump (its landings were solid platforms, the top one walled off the first flight) |
| Cursed Tomb | 51 | Great Hypogeum 35x31, Royal Burial 33 | trap rooms and halls, but no necropolis (streets of tombs, a king's crypt, a mortuary temple, catacombs); Shaft Tomb reached 32% (the same platform fault as the Spiral Tower) |
| Magnetic Caves | 31 | Pylon Yard 25x21, Field Ring 25 | the smallest set; rooms mostly ordinary caves recoloured; nothing the field itself made (floating rock, field-line arches, a geode) |
| Toxic Caves | 45 | Acid Lake 35x31, Bomb Crater 29 | ruined pre-war town in caves, but no facility: no labs, no containment, no plant, almost no scaffolding as architecture |

Small faults the strict audit lists (one-wide gaps between props, a cell or two of unreached ledge) remain in older rooms: they pass the
builders' check and are leads for the in-game pass, not breaks.

## What each set became

The identity rule: each set has its own architecture, not the same rooms in other blocks.

- **Frozen:** the glacier and what it swallowed: a crystal cavern round an ice spire, the prison's rampart and towers, a temple older than the
  prison with a crypt and a hidden reliquary, a frozen waterfall climbed in five terraces, a crevasse crossed three ways, a buried hamlet.
- **Stone Labyrinth:** the labyrinth as architecture: a real maze whose wall tops are a second maze, a hall of colossal pillars and a seated
  colossus, a pillared cistern, a fortified killing corridor, a monumental stair, a rotunda complex circled two ways.
- **Tomb:** a necropolis and its people's history: a street of mausoleums under a terrace of rock-cut tombs, the king's domed crypt, the
  mortuary temple (pylon, colossi, hypostyle, sanctuary and barque), the treasury, a columbarium shaft, two-level catacombs.
- **Magnetic:** what only a field could make: islands of rock held in the air, a hollow geode with a hanging core, arches along the field
  lines, and the works that used it (a coil hall, an ore lift).
- **Toxic:** a wasteland and the research facility that made it (the user's brief, 2026-11-04): labs, containment, a reservoir, a chemical
  plant, a dig, a quarantine ward, a bunker; scaffolding is the facility's language and how a player crosses its rooms.

## New rooms

Makers: `tools/make_frozen_expanse.py`, `make_stone_expanse.py`, `make_tomb_expanse.py`, `make_magnetic_expanse.py`, `make_toxic_expanse.py`
(from `GroidWorld/`; ports and stamped ruins need `DELVE_REFS` set to a scratch extract of the reference jars). Shared parts:
`tools/delve_big.py` (painted cave floors, domes, vaults, decks, scaffolds, ladders, ring galleries) and `tools/delve_port.py` (ports: crop,
remap, seal, doorways from the mod's connectors, stairs where a ledge was a jump, ladders to lofts, a second doorway for one-door rooms; and
`stamp`, a reference set piece placed whole in a room). Wired by `tools/wire_expansion.py` (also adds each `boss_arena_b` as its boss room's
variant).

### Frozen Prison (`frozen/delve`)

| id | size | kinds | what |
|---|---|---|---|
| glacier_heart | 45x32x45 | elite | domed crystal cavern, an ice spire floor to vault, a terrace climbing the wall round to a bridge and the spire's ring ledge, a surveyors' hut |
| ice_rampart | 49x22x37 | elite | the curtain wall from inside: a court, a wall-walk 11 up between two towers with spiral stairs, the gatehouse and its winch room, the glacier poured over the east end |
| frozen_temple | 41x22x31 | combat, treasure | nave under a vault, ice-cased colonnades with galleries, an apse and dais, a crypt under the whole nave, a reliquary behind a fallen screen |
| frozen_falls | 27x44x27 | combat (vertical) | a frozen fall down the north wall, five ledged terraces climbed by flights round the shaft |
| crevasse_bridges | 51x30x25 | elite (vertical) | ledges 15 up either side of a crack: an arch bridge, a trestle, a fallen bridge; a ramp to the floor and a stair back up |
| hunters_lodge | 15x11x15 | rest, treasure | the cabin of the glacier's hunters, buried whole: bunks, hearth, a store loft |
| oubliette | 11x15x11 | treasure, curse, boon | a bottle pit under a grate, a ladder down to what was taken from the prisoners |
| boss_arena_b | 81x34x81 | boss (variant) | the Glacier Throne: snow terraces round a frozen lake, an island throne under a crown of icicles, eight ice spires as cover |
| buried_hamlet | 48x33x48 | combat, elite | port: Epic Structures `large_ice_room7` (a ruined village in a glacier cavity), the glacier's top cut off |
| frost_colonnade | 48x48x48 | combat, ambush | port: `large_ice_room10` (a forest of tall pillars) |
| glacial_gorge | 48x43x48 | combat | port: `large_ice_room6` (a gorge spanned by a frozen aqueduct) |
| ice_vaults | 30x23x30 | combat, ambush | port: `medium_ice_room2` (eight ways in) |
| long_ice_hall | 23x23x45 | combat | port: `large_ice_room14` |

Ports' remap: stone brick takes frosted brick through it, lights go soul, water freezes, powder snow (an unmarked fall) becomes packed snow.

### Stone Labyrinth (`stone_labyrinth/delve`)

| id | size | kinds | what |
|---|---|---|---|
| great_maze | 43x14x43 | elite | a true maze (drawn as a node map in the maker), ways three wide, walls three thick whose tops are a second maze; a court with a coiled monument |
| colossus_hall | 49x30x41 | elite | four pillars five square, a causeway to a seated colossus, aisles, a gallery all round 13 up |
| cistern | 41x18x41 | combat, ambush | piers every seven in a pool, a grid of walkways with gaps (wade or go round), a well |
| barbican | 39x18x21 | combat, elite (trap) | a killing corridor between gatehouses, firing galleries, arrow dispensers on pulses, a drawbridge over a spike pit |
| grand_stair | 21x36x45 | combat (vertical) | two monumental pitches five wide, a landing across the well, an upper hall, an undercroft |
| four_ways | 45x16x45 | combat, ambush | four halls meeting at a domed rotunda, corner rooms joined by back passages |
| sealed_archive | 13x11x13 | treasure, boon | a walled-up reading room with a gallery of shelves |
| warders_post | 15x10x13 | rest, curse | a guardroom with a watch step |
| boss_arena_b | 73x30x73 | boss (variant) | the Labyrinth's Heart: three rings of broken maze wall round a dais, gaps never aligned, corner towers |
| overgrown_court, deep_well, long_gallery, drowned_cloister | 33x31x33, 48x48x48, 25x10x33, 41x8x41 | combat (some ambush) | ports: Epic Structures' mossy dungeon `rooms/room1, 19`, `medium_plains_room1, 11`; tuff to stone, copper to chiseled brick |

### Cursed Tomb (`tomb/delve`)

| id | size | kinds | what |
|---|---|---|---|
| street_of_tombs | 55x24x35 | elite | a buried street, obelisks, four mausoleums whose roofs are a terrace joined by bridges, a cliff terrace of three rock-cut tombs |
| kings_crypt | 41x22x41 | elite | a cross of burial arms under a dome, the gilded king on a three-step dais, an ambulatory 8 up with a flight in each arm, murals |
| mortuary_temple | 45x22x33 | combat, elite | pylon gate, two seated colossi, a hypostyle with galleries, a sanctuary with the soul's barque and side chapels |
| treasure_vault | 31x16x31 | treasure, combat (trap) | a walk round a sunken treasury, a bridge of falling tiles to its island, dart eyes |
| deep_shaft | 19x44x19 | combat (vertical) | a columbarium: a spiral stair round a well, niches on every wall, a second climb to the top |
| catacombs | 39x15x39 | combat, ambush | galleries on two levels, niches two rows high, burial chambers, an ossuary behind a gap a body wide |
| priests_quarters | 15x10x15 | rest, boon | mats, a scroll loft, a mud-brick hearth |
| serdab | 11x10x13 | treasure, curse | the statue chamber: the king seated on a dais, offerings |
| boss_arena_b | 75x30x75 | boss (variant) | the Sun Court: the solar barque on a cradle over a dry channel, obelisks, galleries, a starred vault |
| sunken_courts, buried_halls | 48x48x48 | combat (elite) | ports: Epic Structures' sand dungeon `large_sand_room1, 25` |
| sand_ziggurat, desert_well, pillared_gallery, narrow_stair | 31x30x31, 21x48x21, 17x11x35, 12x15x30 | combat | ports: `large_sand_room20, 5`, `medium_sand_room1`, `large_sand_room14`; trees and grass gone, logs to cut sandstone, soul light |

### Magnetic Caves (`magnetic/delve`)

| id | size | kinds | what |
|---|---|---|---|
| field_hollow | 51x40x45 | elite (vertical) | four rock islands at 10, 16, 22, 28 joined by plate bridges that rise as floating flights; scaffolds from the floor; Alex's Caves' `magnetic_ruins_5` and `_7` stood in it |
| lodestone_geode | 41x36x41 | elite | a hollow ellipsoid, neodymium crystal scarlet west and azure east, an equator ledge, a hanging core, a scaffold tower and bridges |
| iron_arches | 49x24x33 | combat, elite | three walkable field-line arches between a scarlet and an azure monolith, a levitation-rail bridge across their crests |
| coil_works | 45x22x35 | combat, elite | two rows of giant coils, a crane catwalk 11 up, offices on mezzanines 7 up |
| ore_lift | 23x42x23 | combat (vertical) | a scaffold lift cage and four decks joined by flights turning about the shaft |
| compass_chamber | 15x10x15 | rest, boon | a compass rose in the floor, a lodestone on a dais |
| ore_pocket | 13x10x13 | treasure, curse | a cavity of iron ore and a miners' ledge |
| boss_arena_b | 77x32x77 | boss (variant) | the Polar Rift: an azure floor and a scarlet plateau split by a rift crossed by four flying stairs; galena outcrops as cover |
| gear_crossing, winding_crossing, nest_heart, spindle_tower, engine_bridge, foundry_crossing | 31x24x31 to 31x42x31, 19x29x13 | combat | ports: WDA `mechanical_nest_crossing_6, 9, 10`, `mechanical_nest_start_0`, `mechanical_nest_bridge_11_special`, `foundry_corridor_crossing_2`: mud brick to galena brick, copper to scrap and plate |

### Toxic Caves: the research facility (`toxic/delve`)

| id | size | kinds | what |
|---|---|---|---|
| research_atrium | 55x34x45 | elite (vertical) | the lab block, three storeys and a roof, its front fallen away: a scaffold frame of posts and a catwalk at each storey, climbs at both ends, a lift to the roof; labs (chemistry, samples, offices, stores) behind glass partitions; collapsed middles; acid and an Alex's Caves ruin (`toxic_ruins_9`) in the cavern |
| containment_vault | 41x24x41 | elite | a burst containment cylinder, its waste spread over the floor, cleanup scaffold rigs up it, an observation ring 11 up behind armoured glass, sealed bulkheads |
| toxic_reservoir | 51x26x41 | elite | an acid lake, a pump station on stilts, three scaffold catwalks to it (the east one rusted through), an observation station on the north ledge |
| processing_plant | 49x26x37 | combat, elite | six acid vats, drum tanks, a rail conveyor, two levels of scaffold catwalk, a control room hung over the floor |
| contaminated_dig | 31x44x31 | combat (vertical) | a uranium seam up a shaft, the miners' scaffold frame round it at four decks, its north-east corner fallen |
| quarantine_ward | 37x13x29 | combat, ambush | sealed cells, decontamination drains, a nurses' station, the cave broken in at the west, a barricade |
| deep_bunker | 33x14x33 | combat, treasure | dormitory, mess, armoury, generator (a nuclear furnace), the command room sealed from inside: its way in is a vent |
| observation_post | 17x14x15 | combat, treasure | a glass-fronted booth on scaffold stilts over a waste pit |
| sample_store | 11x9x11 | treasure, curse | racks of barrels and rods, a leaking drum |
| boss_arena_b | 77x34x77 | boss (variant) | the Reactor Hall: the torn reactor in an acid trench, eight scaffold towers and a catwalk ring 12 up, cooling pipes, cinder barricades |
| split_ward, infirmary, cell_wing | 17-19 across | combat | ports: WDA `plague_asylum_room_1_double`, `_2_double`, `_3_cells`; stone to radrock and cinder, timber to rusted plate and scaffold, lamps dark, water acid, every room fouled |
| shaft_junction, shaft_bend | 31x32x31 | combat | ports: WDA `mining_system_triple_0`, `_turn_0` (a second doorway added) |

The set's rules hold: no lanterns, no radon lamps, no hazmat stripes. The one light added is Alex's Caves' siren light, a few to a room, as
the dead facility's emergency lights.

## Reference mods (this round)

Used with the user's permission (2026-11-04); the jars are in `Instances/Test modpack/mods/` and the pack's own `mods/`:

- **Epic Structures: Dungeons 1.2.5**: `epic_dungeon/ice_dungeon` (29 large and 13 medium rooms) and `sand_dungeon` (27 and 9) port well (most
  reach 90-100% once given stairs and ladders); `rooms/` (mossy) suits the Labyrinth.
- **When Dungeons Arise 2.1.58**: `mechanical_nest` crossings and start (Magnetic), `plague_asylum` and `mining_system` (Toxic), `foundry`.
- **Alex's Caves 2.0.2**: `magnetic_ruins_*`, `toxic_ruins_*` stamped whole into the big caverns.
- Looked at and not used: Dungeons Enhanced (its rooms have no connectors and read as solid to the walk), Easy Dungeons (3 pieces),
  Trials (used by the Copper Works already), dungeons2 and Lost Architects (rooms too small or too dense for these sets).

## Overlap with 0.166.0's ported rooms

The same week another branch (0.166.0, `tools/make_ported_rooms.py`) ported 20 rooms from the same libraries. Ports here that used the same
source piece were dropped so no layout is in two rooms: Epic `medium_ice_room8` and `large_ice_room5` (Frozen's Glacier Ruin and Ice Stair Hall),
`large_sand_room4` and `21` (Tomb's Dig Cavern and Sand Gallery), mossy `room12` (Labyrinth's Broken Stair Hall), mossy `room17` and `room11`,
WDA `plague_asylum_room_4_pit` and `corridor_4_crossing_pit` (all four in Asterion). The magnetic Foundry Crossing is WDA's
`foundry_corridor_crossing_2`, a piece the Copper Works did not take.

## Fixed in older rooms

- `stone_labyrinth/delve/spiral_tower` (+ `_b`) and `tomb/delve/shaft_tomb` (+ `_b`): their upper landings were solid platforms filled to the
  floor, and the top one walled off the way onto the first flight; now balconies. Strict reach 35% to 95%, 32% to 99%.

## Open items

- Play each set's floor in game (`-Pautoshot=delve -Pdelvetheme=<set>`) and every new room alone (`-Pautoshot=keeprooms -Pkeeprooms=<id,...>`).
- Ported rooms keep their builders' decoration; walk them in game for leftovers that read wrong in the new palette.
- New rooms have no `_b` variants yet.
