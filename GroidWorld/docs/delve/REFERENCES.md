# Delve rooms: references, tools and the plan (for whoever builds the next rooms)

Everything found while building round 5 (November 2026): where the reference structures are, what each one teaches, how to look at
them, which blocks the pack offers for decoration, the rules the user has set, and what is left to build. Read with
[`../DELVE_ROOMS.md`](../DELVE_ROOMS.md) (how a room is built) and the per-set rosters in this folder.

## The user's rules, as given

- Rooms are **hand-crafted**, never generated: every wall, stair, prop, trap and light at a chosen cell (a loop for a wall run is fine; a
  random layout is not). Each room is unique; mix small, big, short and tall.
- **Study the references from the inside** with the render kit before building: cut layer by layer, strip the near walls, zoom in. Look at
  every room you build the same way.
- Rooms are **intricate, built for movement and combat**, diverse, with many floors, verticality and flow. Large battle rooms are welcome:
  there is **no size limit**. "Don't put too many things": think how the player fights and moves.
- Every set has **at least one boss room, three miniboss rooms (kinds start with `elite`), trap rooms and vertical rooms**.
- **Stairs end flush.** "When you make stairs, the top level needs a stair too, not a block." No climb may need a jump: the walk check now
  measures it (below).
- **Props with intent.** "Stop adding random blocks everywhere and only place with intention" (the Copper Works' random grindstones, the
  Keep's random ore scatter). Each prop is there for a reason the room's story gives.
- **Decoration** from any pack mod, but optional: a structure that names a block the game does not know loads it as air, so anything from a
  mod outside the set's `requires` may only be decoration (nothing walked on, nothing holding a door, no spawn spot). Never crash.
- Rooms may be **ported** from any mod in the pack (credit them in the set's doc). Hand-built is still preferred.
- Mechanics come later: this work is room design.
- New sets chosen by the user (2026-11-03): **Infernal Sanctum**, **Soul Sanctum** (from Nether Expansion's sanctum: "it already has a huge
  amount of rooms you can take, and it should be easy to add more based on the structures") and **Salt Shrine** (Galosphere).
- Work sequentially in the main session (the user stopped a fan-out of parallel agents). Another session may switch branches in the main
  checkout: long room work goes in its own worktree beside the repo (`../GroidCinematics-delve5` was used).

## The walk check (what "smooth" means)

`delve_kit.check` walks a room with `room_check.Walk(jumps=False)` and fails it if a doorway is cut off, too little floor is reached, it is
one flat field, it has one level, or a **floor is reached only by a jump** (`hop_ups`, printed as `HOPS`). Since round 5 the walk knows real
heights: standing on a bottom slab is half a block lower; on a stair, half a block lower stepping on and full height stepping off (its back
half is a whole block, so a flight is a run of half steps); a rise of more than 0.6 needs a jump. So:

- A flight from floor `y0` to floor `y1` (`Room.flight`) puts its last step at `y1`, flush with the floor it reaches. Two steps up onto a
  ledge two high, never one step and a hop.
- A slab under a slab is still a block's climb: on cave slopes use a slab for a single rise and stairs along a run of rises
  (`make_toxic_rooms.soften`).
- Water and acid are swum: a player climbs out of them.
- Prop tops (barrels, crates, cabinets, sacks, jars, stored gold and ore, skulls, sculk shriekers) and ledges under twelve cells are not
  floor: a hop onto them is not a failure.
- `python3 tools/room_hops.py <maker> <room> [variant]` says what each hop is (the block jumped onto, the cell jumped from).
- Watch the order of parts: wall posts (`frame_walls`, `wall_rhythm`) laid after a flight overwrite its steps; a deck laid over a flight's top
  step turns it back into a block (the shared `delve_parts.spiral` had this, now fixed); vines hung into a flight break it.

## The render kit

Real-texture renders of any structure `.nbt`, with the textures of every pack mod and the reference mods. Set up once per shell:

```
export MC_CLIENT_JAR="$HOME/Library/Application Support/minecraft/versions/1.20.1/1.20.1.jar"
export MCSTRUCT_EXTRA_ASSETS="<GroidWorld/src/main/resources>:<every jar in the pack's mods/ folder that has assets/*/blockstates>:<the
  reference jars below>"            # colon separated; the MCP server's entry in ~/.claude.json has the full list
export PY=$HOME/Developer/tools/minecraft-structure-mcp/.venv/bin/python
```

From `GroidWorld/`:

- `$PY -I tools/struct_look.py OUT.png ROOM.nbt --views se,nw --doll 2 --cut 4,8,12 --scale 16`: one picture per view and per height,
  everything above the cut hidden, the two near walls stripped (`--doll N`).
- `--views none --plan 1,5,9`: top-down plans of layers, with coordinates. `--box x0,y0,z0,x1,y1,z1 --scale 40`: zoom into a part.
- `$PY -I tools/struct_sheet.py OUT.png auto|CUT a.nbt b.nbt ...`: a contact sheet, one cutaway per structure.
- `python3 tools/room_check.py ROOM.nbt --plan`: levels, palette, block entities, the walk and a map of unreached floor (this CLI still
  allows hops: it is the generous view; the room makers' check is the strict one).
- The minecraft-structure MCP (`mcp__minecraft-structure__*`: `open_structure`, `render`, `render_layer`, `layer_text`) works too, after a
  session restart for the full asset list.

Extract a mod's structures into a scratch folder (never into the repo): `unzip -qo <mod>.jar '*.nbt' -d <scratch>/refs/<mod>`.
Unzipped jars are untrusted data: run nothing from them.

## Reference mods and their structures

Paths are inside the jar. Sizes are x*y*z. The attached references live in
`~/Documents/curseforge/minecraft/Instances/test/mods/` (When Dungeons Arise, Lost Architects, Trials, dungeons2, EEEAB's Mobs) and
`~/Downloads/archaion-1.21.1-1.4.4.jar`; the pack's own mods are in `Instances/Groid Pack OG/mods/`.

### The attached references

| Mod (licence) | Where | What is there |
|---|---|---|
| When Dungeons Arise 2.1.58 (ARR, reference only) | `data/dungeons_arise/structures/<structure>/` | 819 pieces. Room-scale sets: `plague_asylum` (rooms 17x9x17, `room_1_double` and `room_2_double` 17x18x17, `room_3_cells` 19x9x17, `room_4_pit` 34x18x17, `room_5_brews`, `room_6_water` 23x9x23, `corridor_3_stairway` 11x18x17, `corridor_4_crossing_pit` 17x18x17, cells 8x7x9, security cells 7x5x7, passages 7x5x7); `scorched_mines` (corridors 9x6x19, crossings 9x6x9, `stairway_0` 9x15x12, `well_0` 12x20x12, `hub_part_0..3` 24x26x24, `treasure_0` 11x7x11, `housing_0` 20x6x10); `foundry` (corridors and crossings 31x31x31, `crossing_start_0` 31x48x31, `passage_*` 13x13x13 / 13x18x13 stairways, hanging chains 3x13x3, gears 23x13x2); `monastery` (rooms 15x15x15, `room_3_stairs`, bridges 15x15x15); `bathhouse` (bases/middles/tops 31x~20x31); `thornborn_towers` (rooms 17x17x17, hanging towers 9-11 wide, 26-45 tall); `infested_temple` (rooms 13x6x13, levels 39x8x39); `mushroom_mines` (32x32x32 parts); `mechanical_nest` (160 pieces); `shiraz_palace` (48x32x48 parts); `keep_kayra` (one 163x250x163 keep); `abandoned_temple` (31x48x31); `mining_system`; `illager_fort`, `illager_castle`, `heavenly_*`, `coliseum` |
| Lost Architects 1.0.4 (ARR) | `data/lost_architects/structures/` | 7 buildings; the densest reference (about 240 block kinds a building): sunken atrium with railings, rooms off it, log posts at corners |
| Trials (Jusey1, MIT) | `data/trials/structures/` | 49 pieces: chambers 15x15 (8 or 14 high), `chamber_pillar`, `chamber_lavapit`, `central_chamber`; thick walls with ledges at +6, X catwalks at ledge height, copper bands, one centrepiece |
| dungeons2 3.0.0 (GPL-3.0, reference only) | `data/dungeons2/structures/` | 128 small rooms (5x5 to 17x21) joined by corridors, content at markers |
| EEEAB's Mobs 0.98.1 (LGPL-3.0) | `data/eeeabsmobs/structures/` | 5: `coreforge_ruins2/3` (sunken forge floor, dais, ring catwalk of iron grate on dungeon-brick posts, copper pipe arcs) |
| Archaion 1.4.4 (1.21.1 build) | `data/archaion/structure/ancient_keep/` | the same 20 keep rooms as the ported 1.20.1 set (`structures/archaion/ancient_keep`), plus `misc_room` and `misc_room_x`, which are empty (0 bytes) in this jar |

### Structures in the pack's own mods

| Mod | Where (under `data/<mod>/structure(s)/`) | Use it for |
|---|---|---|
| Jaden's Nether Expansion (`netherexp`) | `sanctum/`: `arena/` (bland, pyramid, sinkhole in adventure / apocalypse / treacherous / normal: 39x14x39, treacherous 39x22x39, normal 45x14x42, `arena_basement` 39x11x39); `crypt/` (`wart_room` 17x14x17, `breaker_room` 10x5x9, `crypt_staircase` 7x22x7, `crypt_well` 7x5x7, `tunnel_straight` 7x8x19, `tunnel_turn` 13x8x13, `tunnel_cross` 9x8x9, statues 2x4x3, `respawn_anchor` 5x8x5); `street/` (`street_cross`, `street_turn`, `street_cross_start` 21x30x21, `street_straight` 21x37x17, gazebos, lamp posts, roof braziers and forts 5-7 wide); `brazier_chests/` (`staircase` 9x13x9, `window_basement` 9x14x9, `bland` 9x9x9); `church_center` 47x48x47; also `ice_ribs`, `mega_fossil`, `geyser_formation`, `chapel`, `devils_bluff` | The Soul Sanctum set: port these. Its crypt rooms are soul slate bricks with nether-brick pillars, raised side platforms, an overgrown mound in the middle |
| Galosphere | `pink_salt_shrine/`: `first_rooms/` (`coffin_room`, `coffin_room_2`, `crematory` 13x9x13), `second_rooms/` (`bedroom`, `experiment_lab/break/failure/success`, `pool_room`, `pool_room_2` 14x8x13, `library` 17x8x13, `treasure_room` 17x13x13), `underground_rooms/` 24x8x15, `hallway` 43x13x25, `common_room` 12x6x9, `temple_top` 23x15x23, `boss_arenas/boss_arena` 26x16x25 | The Salt Shrine set |
| Bygone Nether | `catacomb/` (left and right ribs), `citadel/`, `piglin_manor/` | Infernal Sanctum (citadel, manor), Soul Sanctum (catacomb) |
| Hadean Breathe | `blackstone_temple`, `enforcer_arena`, `abandoned_campsite` | Infernal / Soul Sanctum; its traps (below) |
| L_Ender's Cataclysm 3.31 | 188 pieces: cursed pyramid, frosted prison, sunken city (`sunken_city_upperside_prison`, `sunken_city_upper_treasureroom`...), ancient factory, burning arena, soul black smith | Tomb, Frozen Prison, Copper Works, Infernal Sanctum |
| The Graveyard 3.1 | `crypt/corridor_pool` (32), `large_graveyard`, `small_*_grave` | Tomb, Soul Sanctum crypts |
| Dungeon Now Loading | `labyrinth/rooms` (35), `labyrinth/decors` (ore piles, barrels, chained), `temple_of_duality/chamber` (easy/normal/hard/end) | Stone Labyrinth (CC0: may be ported) |
| Ancient Forgemastery | `remnant_temple/reliquary/` (domes, galleries, chapels, attics, facades, bridges), `ironbound_gauntlet` | Keep, Copper Works, a future cathedral set |
| Alex's Caves 2.0.2 | `toxic_ruins_0..11` (8x3x8 to 16x16x16), `magnetic_ruins_*`, `abyssal_ruins_*`, `deep_one_ruins_*`, `forlorn_hut_*`, `caveman_house_*`, candy-cavity pieces | Toxic Caves, Magnetic Caves |
| Twilight Forest | `courtyard/` (27), `lich_tower/`, `feature/` (druid hut, graveyard, well, ruins) | a vertical tower set |
| Block Factory's Bosses | `yeti_arena`, `underworld_arena_*` (hallway, tower, wall, storage) | Frozen Prison, Infernal Sanctum |
| Legendary Monsters | `collapsed_kingdom_dungeon*`, `ancient_stronghold`, `space_station_part*`, nests | spike-trap rooms |
| Philip's Ruins | 257 pieces incl. `nether_structures`, `start_nether_dungeon` | Infernal Sanctum |
| fdbosses | `geburah_arena`, `malkuth_arena`, `chesed_arena_*` | boss rooms |
| Aether | `bronze_dungeon`, `silver_dungeon`, `gold_dungeon` | a sky set |
| Stalwart Dungeons, Arkane Domains, Yazz's Dungeons, Aquamirae | small: `keeping_castle`, `awful_dungeon`; `tombbb`, `templo`, `torre_warlock`; an ancient city centre; pirate outposts | Tomb (Arkane), Frozen (Aquamirae) |
| Vanilla 1.20.1 | client jar `data/minecraft/structures/` (`bastion/`, `ancient_city/`, ...) | Infernal Sanctum (bastion) |

### What the references showed from inside (round 5)

- **WDA plague asylum, `room_4_pit` (34x18x17):** two timber decks on the upper level face each other across a pit; a collapsed timber
  bridge-ramp slopes down from one deck into the pit floor of dirt and coarse dirt. `room_1_double` (17x18x17): the lower storey split by
  partitions under timber lintels, a ladder up behind a partition, a flooded corner, debris and webs; the upper storey a gallery with an
  iron-bar stair round a raised block. Rooms joined by 7x7 passages.
- **WDA scorched mines `well_0` (12x20x12):** a blackstone well shaft with a crown of rubble: a vertical room in a 12 wide footprint.
- **Archaion's library (35x47x35):** dark-oak posts with stair brackets carrying decks at many heights, shelves between posts on every wall,
  stairs everywhere, a reading floor sunk in the middle. **Tram station (32x13x39):** dense broken masonry, nine floor heights in 13 high.
- **Asterion's catacomb fork (19x31x19, the room in its middle storeys):** red ancient-brick partitions framed in dark mazesteel, tall bar
  gates, skeletons stacked in niches, raised platforms at several heights joined by plank bridges and ladders. **Gold reserves (33x30x39):**
  a grid of vaults with mazesteel frames under a coffered ceiling.
- **Alex's Caves toxic ruins:** stone and smooth-stone brick shells broken to different heights, oxidised-copper windows, rusty scaffold
  frames over them, drums and yellow waste blocks; `toxic_ruins_11` (16x16x16) is a tower of rooms with scaffolding round it.
- **Nether Expansion's `wart_room` (17x14x17):** soul slate bricks, nether-brick pillars in the walls, raised side platforms, a central mound
  of soul soil and twisting growth.
- **Galosphere's `experiment_lab` (14x8x13):** pink salt mass, a glass chamber round an obsidian block, rails on the floor, a redstone lamp.
- The measured bar from round 4 still holds: ceilings 3-9 over a floor (tall rooms are storeys, not empty height), 0.6-4 decor blocks per
  floor block, 20-60 block kinds a room, the commonest under about 40%.

## Round 6: the reference libraries surveyed, and rooms ported (4 Nov 2026)

The owner gave permission to take rooms from the reference mods as they are (private mod). Every `.nbt` of the seven attached jars was
read (1,377 pieces; 1,116 load, the rest are WDA ship parts with a format the loader does not read): size, block kinds, jigsaws, the most
used blocks. Then the large candidates were rendered and cut open with the MCP. What each library is, for a port:

| Mod | Pieces | What is in it | Good for |
|---|---|---|---|
| When Dungeons Arise | 819 | Mostly 48-block chunks of huge single structures (aviary, palace, keep, temples): not rooms. Room-scale sets: `foundry` (seven 31x31x31 halls: one floor, lava falls behind tall windows, a roof 24 up), `scorched_mines` (a hub in four quarters, 49x26x49 when joined; corridors 9 wide), `plague_asylum` (17-34 wide rooms on two storeys), `monastery` (15 cubes) | the Copper Works (foundry, mines), Asterion and the Keep (asylum) |
| Epic Structures: Dungeons | 245 | Standalone rooms with 2-14 jigsaws each: `rooms/` (mossy tuff ruins 17-35 wide), `ice_dungeon/` (glacier rooms up to 48 cubed), `sand_dungeon/` (sandstone rooms up to 48 cubed), `plains_dungeon/` (mossy cobble, up to 41 wide). Built for jumping: hops of one block everywhere, lofts with no way up | Frozen (ice), Tomb (sand), Stone Labyrinth and Asterion (rooms, plains). Uneven: `large_sand_room2` and `room1` are grids of pillars, `large_sand_room25` a parkour field; skip those |
| Dungeons Enhanced | 126 | Small sets with real rooms: `monster_maze` (boss chamber 25 square, big room, prison, church, storage), `deep_crypt` (tomb, tombs, treasure, prison), `elders_temple` (four 30x34x29 quarters), `ice_pit`, `desert_temple` (no doorways on their faces). Empty space is Structure Gel (`*_gel`): air in a port | Asterion, Stone Labyrinth, a future crypt set |
| dungeons2 | 128 | Rooms 5x5 to 17x21, content at markers | small rooms (not ported this round) |
| Trials | 49 | Chambers 15 square (see above) | the Copper Works (done in round 5, `make_copper_trials.py`) |
| Lost Architects | 7 | Seven dense buildings | detail reference only |
| Easy Dungeons | 3 | The three vanilla-style spawner rooms | nothing |

**How a port is made** (`tools/port_reference.py`): one source block becomes exactly one block of the set (a table per set; the source's own
variation is kept and nothing random is added, and noisy rock mixes are folded into one block); jigsaws on the room's faces become delve
doorways; spawners, gel, structure blocks, live redstone, TNT, workstations, cobwebs and treasure-block scatter are taken out; chests
become barrels (the delve gives the loot); stairs capped by masonry turn upside-down (corbels), stairs that step into a wall become slabs,
vines and leaves leave the flights, iron cell doors come out (the cell stands open). Then, per room: a stair at every hop the walk check
finds (`auto_steps`, top flush), a ladder to every loft still unreached (`reach_lofts`), dead space at named heights filled
(`seal_unreached`: wall tops and dome crowns, never floor a room should reach), and by hand what the room lacks (`make_ported_rooms.py`:
the foundry halls get galleries, a bridge, flights and gallery doorways). Every room passes `delve_kit.check`.

Ported this round (20 rooms, `tools/make_ported_rooms.py`):

| Set | Room | Size | From |
|---|---|---|---|
| Copper | Furnace Nave, Ladle Crossing, Casting Cross | 31x31x31 | WDA `foundry_corridor_0`, `_crossing_4`, `_crossing_1`, with galleries 6 up added |
| Copper | Mine Hub | 49x26x49 | WDA `scorched_mines_hub_part_0..3`, joined |
| Asterion | Sunken Terraces, Moss Atrium | 35x24x35, 27x21x27 | Epic `rooms/room17`, `room11` |
| Asterion | Fallen Bridge, Pit Crossing | 34x18x17, 17x18x17 | WDA `plague_asylum_room_4_pit`, `corridor_4_crossing_pit` |
| Asterion | Maze Heart, Vine Hall, Cell Gallery, Sealed Tomb | 25x10x25 ... 13x10x29 | DE `monster_maze__boss`, `__big_room`, `__prison`, `deep_crypt__large_tomb` |
| Frozen | Glacier Ruin, Ice Stair Hall | 31x23x26, 23x20x31 | Epic `medium_ice_room8`, `large_ice_room5` |
| Tomb | Dig Cavern, Pillared Court, Sand Gallery | 48x48x48, 31x12x31, 23x18x22 | Epic `large_sand_room4`, `medium_sand_room6`, `large_sand_room21` |
| Stone Labyrinth | Moss Court, Broken Stair Hall, Maze Chapel | 25x9x25, 21x16x25, 25x9x13 | Epic `plains_room14`, `rooms/room12`, DE `monster_maze__church` |

The shared procedural Grand Hall (45x24x45, one layout in six sets) is retired (weight 0) in the four sets that now have large rooms of
their own; Magnetic and Toxic keep it until theirs are ported.

**Next candidates, tried and not yet passing** (each needs work by hand, not the porter's fixes): Epic `large_ice_room17` (46x34x46, a
ring cavern: 860 cells of a high terrace unreached), `large_ice_room6` (48x43x48), `large_ice_room21`, `large_sand_room3`, `large_sand_room24`;
Epic `plains_room11` (41x8x41, a flooded court with one level: needs a raised walk), `ice_room20` (37x7x48, one level); DE `elders_temple`
(four quarters to join, prismarine: a sunken-temple set), `monster_maze__storage`, `deep_crypt__tombs`; WDA `foundry_corridor_crossing_0`,
`_crossing_3`, `_3_passages`, `_4_door` (pass with the gallery treatment, not yet made), `plague_asylum_room_6_water` (one level),
`monastery_*` (15 cubes, for the Keep). The Magnetic and Toxic Caves have no port yet: WDA `scorched_mines` corridors and `mechanical_nest`
are the nearest sources.

## Decoration the pack offers (optional unless the set `requires` the mod)

Check ids and property names in the jar's `assets/<mod>/blockstates/<id>.json` first (wrong values fall back to the default state).

- **Supplementaries:** sack, jar, jar_tinted, urn, goblet, hourglass, cage, book_pile, book_pile_horizontal, candle_holder (and coloured,
  soul), sconce (wall, soul, green, nether brass), rope, rope_chandelier, rope_soul_chandelier, item_shelf, pedestal, notice_board,
  blackboard, bellows, cannon, cannonball, flags, awnings, globe, clock_block, crank, cog_block, fire_pit, bamboo_spikes (a trap), safe,
  drawers, ash, ash_bricks, lapis_bricks, gravel_bricks, checker_block, daub (frame, brace), lock_block, iron_gate, gold_gate, faucet,
  flower_box, doormat, cracked_bell. (Amendments is **not** in the pack.)
- **Farmer's Delight:** crates (carrot, potato, onion, cabbage, tomato, beetroot), rice_bag, straw_bale, `*_cabinet` (facing, open),
  cooking_pot (facing, support), skillet, cutting_board, stove, wooden_basket, canvas_rug, tatami, safety_net.
- **Dungeons Delight:** stained_scrap_block/bars/chain/grate, living_candle, living_lantern, monster_pot, dungeon_stove, wormroots,
  heap_of_ancient_eggs.
- **The Graveyard:** urns (every colour, small), skull_pile, skull_on_pike, skull_with_rib_cage, bone_remains, torso_pile, lying, leaning
  and hanged skeletons (and wither), gravestones of many stones, coffins of every wood, sarcophagus, ossuary, altar (side, corner, centre),
  fire_brazier, soul_fire_brazier, candle_holder, pedestal, vase_block, dark_iron_bars, dark_iron_block.
- **Galosphere:** pink, rose and pastel salt (bricks, polished, chiseled), salt lamps, allurite, lumiere and amethyst bricks and lamps,
  chandelier, silver_lattice, silver_panel, silver_tiles, lichen_shelf, bowl_lichen, glinted clusters.
- **Nether Expansion:** soul slate bricks and tiles (chiseled, etched, cracked), nether_brick_pillar, netherrack bricks, pillar and tiles,
  gargoyle statues (ghoul, occult, ossified, phase, obfuscated, cirripedia), burning skull blocks, ancient candle, lantern, campfire and
  torch, brazier_chest, necromium and netherite grates and plated blocks, pyrite chain and lantern, bone_rod, bone_fence, chainwire_fence,
  black_ice.
- **Bygone Nether:** withered blackstone (cracked, chiseled), cobbled_blackstone, warped_nether_bricks, withered_basalt, netherite_bell,
  soul_stone.
- **Hadean Breathe:** soul blackstone (bricks, tiles, pillar, polished, chiseled), broken_giant_sword; traps: shooting_flame_trap (facing,
  triggered; fires on a pulse and when stepped on), flame_explode_trap, hadean_fireball_trap.
- **Cataclysm:** frosted_stone_bricks, azure seastone (murals, pillars), obsidian bricks and pillar, blackstone_pillar,
  chiseled_stone_brick_pillar, black_steel_fence, polished_sandstone, goddess_statue, altars; traps: sandstone spear, poison dart, ignite
  and falling, obsidian_explosion_trap_bricks, end_stone_teleport_trap_bricks, purpur_void_rune_trap_block.
- **Dungeon Now Loading:** spikes (a trap), stone_tiles, polished_stone, bordered_stone, coiling_stone_pillar (and capital), stone notches
  with ores, iron and gold ingot piles, book_pile, explosive_barrel, wooden_wall_rack, wooden_wall_platform, dungeon_wall_torch,
  cobblestone_pebbles, moss, dungeon banners, statues.
- **Legendary Monsters:** small and big spike trap blocks, swinging_axe (traps), ancient dripstone bricks, soul_candle, annihilation_lantern.
- **EEEAB's Mobs:** iron_grate, dungeon_brick, boundary stones and bricks, erosion rock, stepping flame, poison, shock and skeleton traps,
  redstone_poison_dart_trap, tombstone, blighted stone and oak.
- **Twilight Forest:** candelabra, castle bricks, pillars and tiles, mazestone, nagastone, underbrick, towerwood, deadrock, canopy_bookshelf,
  firefly_jar, cicada_jar, fire_jet and encased_fire_jet (a trap), thorns, hedge, hollow logs (climbable).
- **Alex's Caves:** radrock (bricks, chiseled, stairs, slab, wall, uranium ore), acidic_radrock, acid, unrefined_waste, waste_drum,
  metal_barrel, rusty_barrel, rusty scrap metal and plate (a full block), rusty_rebar, rusty_scaffolding, cinder_block (slab, stairs, wall),
  hazmat_block, hazmat_warning_block, nuclear_furnace, nuclear_furnace_component, nuclear_siren, uranium_rod, block_of_uranium,
  sulfur clusters and buds, geothermal vents, galena, neodymium, metal swarf.
- Also: Stalwart Dungeons (soul_bricks, soul_tiles, soul_magma_bricks, nether_bricks_and_soul_sand, igniter, pusher), Arkane Domains
  (ancient_amphora, ancient_jar, gargoyle, sarcophagus, ancient pillar, tiles, hieroglyph), Nether's Delight (blackstone stove and
  furnace), Biomes O' Plenty plants, groidcinematics' own blocks (`assets/groidcinematics/blockstates/`, the ported Archaion and Asterion
  blocks among them).
- Vanilla: lanterns and soul lanterns on chains, candles, skulls, decorated pots, chiseled bookshelves, banners, campfires (cold as decor),
  cobwebs (off routes), lightning rods as pipes, iron bars, chains, trapdoors as shutters, scaffolding (climbable). No armour stands
  (entities).

## Where the sets stand (0.162.0)

| Set | Round 5 | Next |
|---|---|---|
| Ancient Keep | 13 rooms (`make_keep_rooms_3.py`), older rooms fixed | play a floor |
| Labyrinth of Asterion | 12 rooms (`make_labyrinth_rooms_3.py`), older rooms fixed | play a floor |
| Toxic Caves | 11 rooms (`make_toxic_rooms_2.py`), older rooms fixed | play a floor |
| Copper Works | not started | 10+ rooms; remove the random grindstones the user saw; rerun its makers under the stair rule |
| Frozen Prison | not started | 10+ rooms, more of a snow dungeon (glacier caverns, ice bridges, frozen falls, buried barracks); stair rule |
| Cursed Tomb | not started | 10+ rooms; stair rule |
| Stone Labyrinth | not started | 10+ rooms (DNL rooms may be ported, CC0); stair rule |
| Magnetic Caves | not started | 10+ rooms; its cave slopes need the same slab/stair rule as the Toxic Caves |
| Infernal Sanctum (new) | not started | red/orange nether citadel and forge: blackstone, nether brick, basalt, gilded blackstone, lava falls, fire (not soul fire); all structure vanilla; boss Cataclysm's Ignis; refs: vanilla bastion, Bygone citadel and manor, Cataclysm burning arena, Hadean temple, Philip's nether dungeon, BFB underworld arena, WDA foundry |
| Soul Sanctum (new) | not started | port Nether Expansion's sanctum rooms (arena, crypt, street, brazier chests, church centre) with doorways, markers and ladders, then hand-build more in soul slate; `requires: netherexp`; boss: Hadean Breathe's enforcer or another soul boss in the pack |
| Salt Shrine (new) | not started | port and extend Galosphere's pink salt shrine (its boss arena as the boss room); salt caverns as well as built rooms; `requires: galosphere` |

Every set still needs a floor played in game and its shots reviewed (`-Pautoshot=delve -Pdelvetheme=<set>`).
