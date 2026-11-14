# Delve room sets

One section per set: its look, its rooms, its rules. How rooms are built and checked: `docs/delve/ROOMS.md`.

## The Ancient Keep (theme `archaion`): hand-off

Extending the existing Keep set: 3 miniboss arenas, 3 trap rooms, 2 vertical rooms, 2 passages, `_b` variants of existing hand-built rooms.
Script: `tools/make_keep_rooms.py` (writes `src/main/resources/data/groidcinematics/structures/archaion/delve/`). Archaion's own ported rooms:
`structures/archaion/ancient_keep` (untouched).

### Language and palette

- Shell: `deepslate_bricks` (10) + `cracked_deepslate_bricks` (2). Floors: `deepslate_tiles` (8) + cracked tiles (1), runners of `polished_deepslate`
  with `chiseled_deepslate` corners.
- Pillars: `groidcinematics:reinforced_deepslate_pillar` every 2-4 blocks, `chiseled_deepslate` caps, `groidcinematics:soul_lamp` set in them at head height.
- Trim: `groidcinematics:reinforced_polished_deepslate`; parapets alternate `reinforced_polished_deepslate_wall` and `deepslate_tile_wall`.
- Dark oak joinery: `dark_oak_log` posts with upside-down `dark_oak_stairs` brackets under decks; decks of `dark_oak_slab` (top) and planks; fence rails.
- Metal: `groidcinematics:reinforced_grate`, `reinforced_bars`, `reinforced_chain`; light: soul lamps, `soul_lantern` on chains.
- Archaion props: `groidcinematics:deepslate_hologram`, `deepslate_teleporter`; stored goods (ore blocks, crates, barrels); sculk creep (sculk, veins,
  catalysts, sensors).
- Spawn concrete: white Slated, light grey Wight, grey Brave, black Sentinel, yellow Grimoray, cyan Haunter.
- Trap blocks used: `groidcinematics:asterion_fire_burst_trap` (pulse behind it), `legendary_monsters:small_spike_trap_block` (power_on_step, or a pulse
  cell under it), `eeeabsmobs:redstone_poison_dart_trap` (facing, pulse behind), `eeeabsmobs:stepping_flame_trap`, vanilla dispensers in murder holes.

### References studied (renders in the scratchpad `work/archaion/ref/`)

| Reference | File | What it taught |
|---|---|---|
| Archaion library | `refs/archaion/data/archaion/structure/ancient_keep/ancient_library.nbt` | doubled dark-oak posts with stair brackets; shelves between; decks with fence rails; runner border of reinforced polished deepslate |
| Archaion barracks | `.../sentinel_barracks.nbt` | bunks behind reinforced-grate partitions; stepped sunken floor; paired pillars flanking soul lamps |
| Archaion tram station | `.../tram_station.nbt` | dense broken masonry, carpets, rubble; many small levels (9 floor heights in 13 high) |
| Archaion storage / map room | `.../storage_room.nbt`, `map_room.nbt` | dense pillar grid, ladders up racks, sculk spilled over walls, doors on 3 heights |
| WDA monastery rooms | `refs/wda/.../monastery/monastery_room_0.nbt`, `_3_stairs` | 15x15x15 rooms; timber frame with broken stepped wall tops; gallery round a void; stair as the feature |
| WDA plague asylum | `.../plague_asylum_room_1_double`, `_3_cells`, `_4_pit` | two storeys in 17x18x17, mezzanine on posts, beams overhead as rhythm; pit room with collapsed floor between two decks |
| WDA illager fort rooms | `.../illager_fort_room_0..8` | 9x9x14 small rooms; heavy log beams overhead, shelves and furniture fill every wall |
| Legendary Monsters collapsed kingdom | `refs/lm/.../collapsed_kingdom_dungeon9,14,15,16.nbt` | spike traps set in the floor with redstone blocks under the powered ones; spike corridors between pillars; stacked dungeon rooms with stairs in the walls |
| LM ancient stronghold | `.../ancient_stronghold.nbt` | log posts round a court, broken crenellations, rubble |
| Ancient Forgemastery | `refs/forgemastery/.../ironbound_gauntlet.nbt`, `wing_left_1.nbt` | trim frames (light stone outline over dark brick), pillars in clusters |
| Lost Architects brawlers guild | `refs/lostarch/.../brawlers_guild_main_0.nbt` | density: sunken pit ringed by a walk, rooms off it, props everywhere |

### Roster

Every room below is built and wired into `themes.json` (2026-11-02); the hand-built ones pass the walk check.

| id | size (x*y*z) | role | kinds | variants |
|---|---|---|---|---|
| arena_hall | 33x21x44 | entrance | - | - |
| arena | 61x32x61 | boss | - | - |
| sentinel_crossroad | 45x23x45 | combat | combat, elite, ambush | sentinel_crossroad_x |
| sentinel_barracks | 37x13x37 | combat | combat, elite | sentinel_barracks_x |
| tram_station | 32x13x39 | combat | combat, ambush | tram_station_x |
| tram_station_2 | 32x13x39 | combat | combat, ambush | tram_station_2_x |
| map_room | 31x17x25 | combat | combat, boon, curse, rest | - |
| map_room_x | 31x17x25 | combat | combat, boon, curse, rest | - |
| water_room | 25x32x41 | combat | combat | water_room_x |
| ancient_library | 35x47x35 | combat | combat, elite, boon | - |
| room_up | 30x27x23 | combat | combat | - |
| room_down | 31x12x31 | combat | combat, ambush | - |
| room_down_2 | 31x12x31 | combat | combat | - |
| storage_room | 47x17x34 | treasure/rest | treasure, rest, boon, curse | storage_room_x |
| sentinel_forge | 25x12x25 | guardian | - | - |
| scriptorium | 19x10x15 | combat | combat, elite, boon | - |
| cell_row | 21x9x13 | combat | combat, ambush | - |
| ore_store | 19x9x17 | combat | combat, treasure | - |
| sentinel_hall | 21x11x19 | combat | combat, elite | - |
| armory | 19x9x17 | combat | combat, elite | - |
| pump_room | 19x10x17 | combat | combat | - |
| smithy | 17x9x15 | combat | combat, ambush | - |
| sculk_vault | 15x9x15 | treasure/rest | treasure, rest, boon, curse | - |
| keep_corridor | 7x8x13 | passage | passage | - |
| keep_stair | 7x12x13 | passage | passage | - |
| drill_yard | 23x10x19 | miniboss | elite, combat | - |
| chain_bridge | 19x15x23 | miniboss | elite, combat | - |
| chapter_house | 21x14x21 | miniboss | elite, combat | - |
| murder_gate | 13x12x25 | trap | combat, ambush | - |
| spike_hall | 17x10x19 | trap | combat | - |
| stair_tower | 13x23x13 | vertical | combat | - |
| archive_stack | 17x18x17 | vertical | combat, treasure | - |

### How to rebuild and view

```
cd GroidWorld && python3 tools/make_keep_rooms.py [room ...]      # writes the room(s) and their _b variants, walk check on each
SP=<scratchpad>; source $SP/kit/env.sh
$PY -I $SP/kit/look.py out.png <room.nbt> --views se,nw --doll 2 --cut <y>     # real-texture cutaway
$PY -I $SP/kit/metrics.py tools <room.nbt>                                     # head room, decor/floor, kinds, levels
python3 tools/room_check.py <room.nbt> --plan                                  # walk map
```
Existing rooms' v0 output must stay byte-identical (compare with a copy taken before editing).

### themes.json additions (not yet applied)

None yet.

### Open items / next steps

- Build and check every new room, then the `_b` variants, then render all to the scratchpad `final/archaion/`.

### More rooms (0.161.0), `tools/make_keep_more.py`

Reliquary Hall (35x16x31, a big fight), Well Shaft (15x36x15, vertical, a pool at its foot), Pendulum Hall (trap: spike plates, fire bursts, dart slits)
and Sculk Garden (29x14x27: terraced mounds with catalysts and shriekers). Each has a `_b` variant.

### Round 5 (0.162.0), `tools/make_keep_rooms_3.py`

Built in the Archaion library's timber language: dark-oak decks on posts with stair brackets (`deck`), shelving between pillars, stairs as the
feature. Every climb is a flight whose top step is flush with the floor it reaches (the walk check now fails any full-block hop).

| id | size (x*y*z) | role | kinds | variants |
|---|---|---|---|---|
| library_wing | 23x24x23 | vertical (3 storeys round a well) | combat, ambush | library_wing_b |
| bell_tower | 15x32x15 | vertical (switchback landings, bell loft) | combat | bell_tower_b |
| cistern_undercroft | 33x14x29 | miniboss (causeways over water, dais) | elite, combat | cistern_undercroft_b |
| throne_hall | 27x16x37 | miniboss (nave, raised aisles, dais, gallery) | elite, combat | throne_hall_b |
| siege_gallery | 39x13x25 | miniboss, big (firing steps, two bridges) | elite, combat | siege_gallery_b |
| reliquary_crypt | 21x13x21 | miniboss (gallery ring over a sunken crypt) | elite, combat | reliquary_crypt_b |
| crusher_hall | 15x12x29 | trap (pistons on pulses, spikes, axes, darts) | combat, ambush | crusher_hall_b |
| collapsed_floor | 21x15x21 | trap (the upper floor crumbles into the undercroft) | combat, ambush | collapsed_floor_b |
| gate_ramparts | 21x24x17 | vertical (gate passage, winch room, wall-walk) | combat | gate_ramparts_b |
| buttery | 15x9x13 | small (kitchen, pantry loft) | combat, treasure | buttery_b |
| chart_room | 13x10x15 | small (map table, reading loft) | combat, boon, rest | chart_room_b |
| keep_gallery | 9x8x17 | passage | passage | - |
| keep_spiral | 9x12x9 | passage (four flights round a newel) | passage | - |

Older rooms fixed for the stair rule: the pendulum hall's ledges and the sculk garden's mounds get flush stairs, the sentinel forge's dais gets a
step on each arm; the ore store's bays hold one store each, stacked (it had random ore scattered through it). Cell row, ore store and sculk vault
are single-level by design.

Decor used (optional): Supplementaries globe, book piles, hourglass, cannon; Farmer's Delight cooking pot, cabinets, cutting board, crates and
rice bag; Legendary Monsters swinging axes. Studied: Archaion's library and tram station (cut by storey), WDA plague asylum and monastery.

## The Labyrinth of Asterion (theme `asterion`)

Asterion's own rooms (ported with permission by `tools/make_asterion_rooms.py` from the mod's jar) and rooms built by hand in its language:
red ancient-brick partitions framed in dark mazesteel, tall bar gates, lofts and walks at several heights, dead-wood bridges, the dead stacked in
niches, Greek fire low on the walls, labyrinth vines and moss. Makers: `make_asterion_rooms.py` (ports and the first hand-built rooms),
`make_labyrinth_more.py` (0.161.0), `make_labyrinth_rooms_3.py` (round 5). Rooms: `structures/asterion/delve`.

Entrance: Gate Hall. Guardian: Threshing Floor. Boss room: Bull Gate (Asterion's Minotaur, `memory/delve/MinotaurBout`).

### Round 5 (0.162.0), `tools/make_labyrinth_rooms_3.py`

| id | size (x*y*z) | role | kinds | variants |
|---|---|---|---|---|
| maze_court | 35x14x35 | miniboss, big (two rings of maze walls round a dais, lofts) | elite, combat | maze_court_b |
| arena_stands | 31x15x23 | miniboss (sand court, stands that are a stair, pens, master's box) | elite, combat | arena_stands_b |
| ossuary_gallery | 25x12x19 | miniboss (nave between raised aisles, bone column, bridge) | elite, combat | ossuary_gallery_b |
| stepwell | 29x26x29 | vertical (four terraces round a basin, 16 of climb) | combat | stepwell_b |
| catacomb_tower | 17x30x17 | vertical (three catacomb storeys round a light well, gallery) | combat, ambush | catacomb_tower_b |
| catwalk_maze | 17x28x21 | vertical (walks crossing at four heights) | combat | catwalk_maze_b |
| spike_bridges | 23x16x25 | trap (crumbling bridges over a spike pit, Greek fire) | combat, ambush | spike_bridges_b |
| spewer_halls | 21x10x21 | trap (spewers in the dead ends, the shrine is clean air) | combat | spewer_halls_b |
| gold_vault | 15x10x13 | small (raised strong-room behind bars) | treasure, combat | gold_vault_b |
| priest_cell | 11x9x13 | small (altar under a rune, sleeping loft) | rest, boon, curse, combat | priest_cell_b |
| maze_split | 11x8x15 | passage (the way divides round a niche block) | passage | - |
| maze_ramp | 7x12x15 | passage (a broad stair) | passage | - |

Older rooms fixed for the stair rule (no full-block hops): the flame gauntlet's ledges get flush steps; the vine cistern was rebuilt round its
doors (landings inside each door, bridges at the water line, a stair up every terrace); the shared spiral stair (`delve_parts.spiral`) no longer
lays its gallery over the last flight's top step (the maze spire, the keep's well shaft and stair rooms in other sets that use it).

Studied: Asterion's catacomb fork, gold reserves and stair tower (cut by storey), WDA plague asylum (decks over a pit), Lost Architects' sunken
atrium.

## The Copper Works (delve room set `copper`): hand-off

State: in progress (building rooms). Maker: `tools/make_copper_rooms.py`; rooms go to
`src/main/resources/data/groidcinematics/structures/copper/delve/`. Not yet in `themes.json` (the lead wires it in).

### Idea and palette

A buried pre-Groid workshop-vault: compact chambers with thick walls and ledges built into them (Trial Chambers), forge halls under copper
pipe runs with iron-grate catwalks over sunken forge floors (EEEAB coreforge), tall machine posts and pipe-topped walls (Cataclysm's ancient
factory), stepped railed plinths (Ancient Forgemastery's gauntlet). Sealed sliding vault doors, crucibles, blast furnaces, ingot piles.

- Mass: tuff. Wall faces: tuff + EEEAB dungeon brick + deepslate bricks, posts of polished deepslate (or EEEAB polished boundary stone pillar)
  every 3-4 blocks, copper bands (`frame()`), deepslate cornice; ceilings of deepslate tile (`skin()`).
- Floors: polished andesite + smooth stone + andesite; deepslate-tile walks and borders; cut-copper inlays.
- Copper in every stage, always waxed (`cu(kind, age)`): fresh by forges and furnaces, weathered/oxidised where it is damp.
- Pipes: lightning rods with cut-copper elbows (`pipe()`); catwalks: `eeeabsmobs:iron_grate` on deepslate-wall posts, iron-bar rails (`deck()`, `rail()`).
- Light: redstone lamps (lit) in posts, lanterns on chains, lit blast furnaces, magma/lava under grates. No ceiling light grids.
- Traps: EEEAB stepping flame/poison/shock traps, EEEAB redstone poison dart traps on `R.pulse`, Dungeon Now Loading spikes in trenches,
  dispensers, pistons, `rise` lava under grates, `crumble` grate decks.
- 1.20.1 only: no tuff bricks, copper grates or bulbs.

### References studied (all under `$SP/refs/`, renders in `$SP/copper/study/`)

| Reference | File(s) | What it taught |
|---|---|---|
| Trials (Jusey1, MIT) | `trials/.../chambers/chamber_pillar.nbt`, `chamber_lavapit`, `central_chamber` | 15x15 chambers, 8 or 14 high; tuff-brick walls with a copper band at floor level and another at the ledge line; ledges 1-3 deep built into the walls at +6; grate catwalks crossing the room in an X at ledge height; floors of oxidised copper with fresh-copper squares round each spawner; sunken 3x3 copper pits; chiseled-tuff bulbs in the walls at mid height; 11-21 block kinds, one centrepiece |
| EEEAB coreforge (LGPL-3.0) | `eeeab/.../coreforge_ruins2.nbt`, `coreforge_ruins3.nbt` | Forge room: a sunken floor with a dais in the middle (lava core under a copper cross, lightning rods sticking up, copper pillars at its corners), a ring catwalk of iron grate 6 up on dungeon-brick posts round it; wall bays of copper blocks and polished boundary stone with lightning-rod pipes; dungeon brick + polished boundary bricks + rough boundary bricks; ochre froglight bands; sliding doors 3x3 (parts left/center/right x y_offset 0-2, a block entity each) |
| WDA foundry (ARR, reference only) | `wda/.../foundry/foundry_corridor_crossing_4.nbt`, `foundry_passage_5_straight_debris`, `foundry_passage_6_stairway` | Terracotta floors bordered in nether brick, stone-brick posts, hanging crucibles, lava channels under a stair; passages 13x13 with debris heaps and a lowered side trough |
| WDA mechanical nest (ARR) | `wda/.../mechanical_nest/mechanical_nest_crossing_8.nbt` | An octagonal hall of copper: fresh copper low, oxidised copper high (the roof), copper machines as cover; 57 block kinds, 1.46 decor per floor block |
| Cataclysm ancient factory (L_Ender's Cataclysm) | `cataclysm/.../ancient_factory3.nbt`, `ancient_factory4.nbt` | Deepslate bricks; tall stone-pillar machine posts with iron-bar shafts between them; copper machinery clusters (exposed/weathered copper with lightning rods); copper beams spanning post tops; sunken square floor insets bordered in polished deepslate; a trench walk |
| Ancient Forgemastery | `forgemastery/.../ironbound_gauntlet.nbt`, `remnant_temple/reliquary/naves/center.nbt` | A stepped square plinth (terraces of polished andesite on basalt rubble), a ring of basalt posts with iron-bar rails, a slab crown; cluster pillars (four basalt shafts, a stone-brick cap) over a floor of inlaid geometric bands |

### Rooms

Every room below is built, passes the walk check and was looked at in sectioned renders (2026-11-02).

| id | size (x*y*z) | role | kinds | variants |
|---|---|---|---|---|
| gatehouse | 17x11x15 | entrance | - | - |
| crucible | 25x14x25 | guardian | - | - |
| heart_engine | 31x18x31 | boss | - | - |
| hammer_floor | 19x12x19 | miniboss | elite, combat | hammer_floor_b |
| slag_run | 21x11x17 | miniboss | elite, combat | slag_run_b |
| winding_pit | 19x16x19 | miniboss | elite, combat | winding_pit_b |
| assay_line | 11x9x23 | trap | combat, ambush | assay_line_b |
| press_floor | 15x10x17 | trap | combat | press_floor_b |
| quench_floor | 17x10x17 | trap | combat, ambush | quench_floor_b |
| boiler_stack | 13x20x13 | vertical | combat | boiler_stack_b |
| lift_shaft | 15x18x15 | vertical | combat, ambush | lift_shaft_b |
| pattern_store | 15x9x13 | combat | combat, ambush, treasure | pattern_store_b |
| pipe_gallery | 21x10x15 | combat | combat | pipe_gallery_b |
| smelter_row | 23x10x19 | combat | combat, elite | smelter_row_b |
| cistern | 17x11x17 | combat | combat, rest | cistern_b |
| strongroom | 11x8x11 | treasure/rest | treasure, rest, boon, curse | - |
| duct | 7x8x13 | passage | passage | - |
| ramp | 7x11x13 | passage | passage | - |
| junction | 9x8x9 | passage | passage | - |

### Rebuild and view

```
cd GroidWorld && python3 tools/make_copper_rooms.py [room ...]
SP=<scratchpad>; source $SP/kit/env.sh
$PY -I $SP/kit/look.py OUT.png src/main/resources/data/groidcinematics/structures/copper/delve/<room>.nbt --views se,nw --doll 2 --cut 4,8
$PY -I $SP/kit/metrics.py tools <room>.nbt
python3 tools/room_check.py <room>.nbt --plan
```
In game: `./gradlew runClient -Pautoshot=keeprooms -Pkeeprooms=<id,...> -Pdelvetheme=copper` once the set is in `themes.json`.

### themes.json fragment

Wired into `themes.json` as theme `copper` (19 rooms): start `gatehouse`, guardian `crucible`, boss room `heart_engine`, boss `eeeabsmobs:immortal`. Mobs: `eeeabsmobs:immortal_skeleton` (melee), `eeeabsmobs:immortal_warrior` (melee), `eeeabsmobs:immortal_archer` (ranged), `ancient_forgemastery:wardling` (skirmisher), `eeeabsmobs:immortal_shaman` (support), `cataclysm:the_watcher` (flyer), `eeeabsmobs:immortal_knight` (brute), `eeeabsmobs:immortal_golem` (brute), `cataclysm:the_prowler` (brute).

### Open items

- Play a floor in game (`-Pautoshot=delve -Pdelvetheme=copper`) and review the shots in the rooms' own light.
- `_b` variants for the guardian and boss rooms.
- EEEAB's sliding door renders only through its block entity: it is used shut, set into walls as decoration (as the coreforge does).

### Ports

None so far (all rooms hand-built).

### More rooms (0.161.0), `tools/make_copper_more.py`

Foundry Hall (31x14x27, a big fight: a lava channel with grated bridges, a casting platform, side galleries), Crane Shaft (19x34x19, vertical: a lava
ladle on chains), Foreman's Office (13x10x17, small and dense), Steam Gallery (trap: a grate deck over lava, crumbling patches, fire-charge dispensers)
and Gear Hall (25x14x25: a great flat gear in a sunken pit, corner towers). Each has a `_b` variant.

### Built round the Trials Chambers (4 Nov 2026, 0.167.0)

The Works is now built round Jusey1's Trials Chambers (MIT): 25 of its pieces ported **block for block** by `tools/make_ported_rooms.py`
(`TRIALS`), in Groid World's own copies of the mod's blocks (`memory/delve/TrialsBlocks`: `groidcinematics:trials_tuff_bricks`, polished and
chiseled tuff, the tuff bulb, copper grates, door and trapdoor, with tuff-brick and polished-tuff stairs, slabs and walls; the mod's textures),
so they need no Trials mod (the per-piece `requires: ["trials"]` is gone). What a port changes and nothing else: the mod's spawners, vaults
and redstone come out; a doorway is opened on the far face of a chamber the mod left with one (same floor height); a stair is set where it
made you jump up a block, a ladder where a ledge had no way up.

- **Start:** Trials Entrance (`hallway_entrance`, 11x13x17), its north way the main path. **Guardian:** Trials Heart (`central_chamber`,
  21x14x21), one way in (south), the mod's other three openings walled up in tuff brick.
- **Big fights:** Trial Hall Chamber and Snow Hall (the mod's 21x14x33 hall chambers), Geode Chamber (`central_geode`).
- **Chambers (15 square, 8-38 high):** pillar, lava, smith, corner, treasure, threeway, bed, frost (chillager), evoker, fountain, illusion,
  shaft (kevinator, 32 high), knight, pen (pig), snow, tower (38 high), tree, water.
- **Passages:** Trial Hall, Trial Hall Long (the mod's hallways).
- Left out: `chamber_end` and `hallway_caved` (caps, not rooms), the reward and spawner pieces.

## The Frozen Prison (delve theme `frozen`): hand-off

Status: research done, building rooms. Maker: `tools/make_frozen_rooms.py` (from `GroidWorld/`), writing
`src/main/resources/data/groidcinematics/structures/frozen/delve/<room>.nbt`. Not yet in `themes.json` (fragment below).

### The idea

An ice-locked prison-fortress under a glacier: cell blocks stacked two high behind black-steel fronts, a warden's hall, interrogation
rooms, a flooded and frozen cistern, collapsed galleries where the glacier broke in (packed and blue ice and drifted snow pushing
through the masonry), chains and shackles everywhere. Light is low and cold: soul lanterns on chains, soul campfires caged in black
steel, soul candles; no warm light.

### Palette

- Masonry: `cataclysm:frosted_stone_bricks` mixed with `stone_bricks` / `cracked_stone_bricks` (walls), `cataclysm:stone_tiles` and
  `polished_andesite` (floors, checkered and bordered), `cataclysm:stone_pillar` posts, `cataclysm:chiseled_stone_brick_pillar` laid
  sideways as beams and caps, frosted brick slabs/stairs/walls for trim; deepslate bricks/tiles for the lowest, oldest parts.
- Iron: `cataclysm:black_steel_fence` (cell fronts, cage braziers), `cataclysm:black_steel_wall`, `iron_bars`, `chain`.
- Ice and snow: `packed_ice`, `blue_ice`, `ice`, `snow_block`, `snow` layers, `powder_snow` (traps only), `cataclysm:pointed_icicle`
  (up and down, tip/frustum/base), `deep_aether:frosted_holystone_tiles` as a rare glazed accent.
- Wood: spruce and dark oak joinery (bunks, tables, racks, decks, posts with stair brackets).
- Light: `soul_lantern` (hung on chains), `soul_campfire` in black-steel cages, `legendary_monsters:soul_candle`, `candle`.
- Traps: `powder_snow` pits (rimmed and readable, never hidden), `legendary_monsters:small_spike_trap_block` / `big_spike_trap_block`
  on pulses, `dungeonnowloading:spikes`, dispensers of arrows in cell walls on pulses, `legendary_monsters:swinging_axe`, crumbling ice
  floors over water (`crumble`), rising water in the cistern (`rise`), `lights` going out.
- Spawn markers (coloured concrete, taken out when placed): white melee, light grey ranged, grey skirmisher, black brute, yellow flyer,
  cyan support.

### References studied (render kit: `$SP/kit/look.py`, sections and plans)

| Reference | Path (under `$SP/refs`) | What it taught |
|---|---|---|
| Cataclysm Frosted Prison | `cataclysm/data/cataclysm/structures/frosted_prison_{bottom,mid,upper,top}_*.nbt` (48^3 pieces) | Main reference. Stone mass with stone-brick faces, frosted bricks patched in (about 1 in 7). Cells about 4x4 inside, 4 high, stacked two storeys with a slab floor between, fronted by stone-pillar posts with black-steel fence infill. Stone-tile floors with polished-andesite checker and borders. Clustered stone pillars rising through storeys with chiseled pillar beams laid sideways every 5-6 blocks. Soul campfires in black-steel fence cages as braziers; soul lanterns hung on chains under a black-steel fence cradle. Snow drifts stepped up against walls, snow layers on ledges, icicles both ways at eaves and ceilings. Open courts under an iron-bar pergola. Draugr heads and Aptrgangr: its mobs. |
| Legendary Monsters Frostbitten Temple | `lm/data/legendary_monsters/structures/frostbitten_temple.nbt` (45x39x45) | An arena of snow floor with blue/packed ice dappled into it at ragged edges; ruined calcite/diorite/tuff walls broken in steps; a central dais; an ice spire as the centrepiece. |
| BFB Yeti arena | `bfb/data/block_factorys_bosses/structures/yeti_arena.nbt` (15x8x15) | Only ice: a ring of ice/packed/blue ice with a raised ice boss block: mixing the three ices by weight reads as a glacier. |
| Aquamirae pirate shelter | `aquamirae/data/aquamirae/structures/pirate_shelter/main.nbt` (48^3) | A cavity carved in blue ice; snow piled in stepped drifts on its floor; a spruce deck on log posts built into the cavity: timber against ice reads well. |
| Archaion keep (joinery) | `archaion/data/archaion/structure/ancient_keep/sentinel_barracks.nbt` | Bunk alcoves in a two-level gallery along one wall; runner lines in the floor; pillars in a close rhythm. |

### Room roster

Every room below is built, passes the walk check and was looked at in sectioned renders (2026-11-02).

| id | size (x*y*z) | role | kinds | variants |
|---|---|---|---|---|
| glacier_gate | 19x11x17 | entrance | - | glacier_gate_b |
| warden_hall | 25x14x25 | guardian | - | warden_hall_b |
| frozen_chapel | 31x18x31 | boss | - | frozen_chapel_b |
| interrogation | 17x10x17 | miniboss | elite, combat | interrogation_b |
| ice_cistern | 21x12x19 | miniboss | elite, combat | ice_cistern_b |
| crevasse | 21x16x17 | vertical | elite, combat | crevasse_b |
| powder_walk | 13x9x21 | trap | combat, ambush | powder_walk_b |
| axe_hall | 15x11x19 | trap | combat | axe_hall_b |
| icicle_gallery | 19x10x15 | trap | combat, ambush | icicle_gallery_b |
| cell_tower | 13x22x13 | vertical | combat | cell_tower_b |
| ice_chimney | 15x20x15 | vertical | combat, ambush | ice_chimney_b |
| cell_block | 23x12x17 | combat | combat, elite, ambush | cell_block_b |
| mess_hall | 19x9x15 | combat | combat, rest | mess_hall_b |
| stocks_yard | 21x11x19 | combat | combat, elite | stocks_yard_b |
| frost_armory | 15x9x13 | combat | combat, treasure | frost_armory_b |
| evidence_vault | 11x8x11 | treasure/rest | treasure, rest, boon, curse | - |
| frozen_corridor | 7x8x13 | passage | passage | - |
| ice_stair | 7x11x13 | passage | passage | - |
| cell_bend | 11x8x11 | passage | passage | - |

### Rebuild and view

```
cd GroidWorld
python3 tools/make_frozen_rooms.py [room ...] [--draft DIR]      # builds, walk-checks and writes every room (and its variants)
source $SP/kit/env.sh
$PY -I $SP/kit/look.py OUT.png ROOM.nbt --views se,nw --doll 2 --cut Y1,Y2
$PY -I $SP/kit/metrics.py tools ROOM.nbt
python3 tools/room_check.py ROOM.nbt --plan
```
(`$SP` = the session scratchpad; the render kit is `look.py`/`metrics.py`/`sect.py` on the minecraft-structure MCP library.)

Kit work-rounds (in the maker, not the kit): `room_check` treats any block named `*snow*` as passable, so `snow_block` floors read as
air; the maker's walk check sees `snow_block` as stone. The maker writes rooms with its own `make()` (the kit's `build()` without
`vault_lights`, which would set a lamp in every ceiling: this theme is lit by hand).

### themes.json fragment

Wired into `themes.json` as theme `frozen` (19 rooms): start `glacier_gate`, guardian `warden_hall`, boss room `frozen_chapel`, boss `cataclysm:maledictus`. Mobs: `cataclysm:draugr` (melee), `minecraft:stray` (ranged), `cataclysm:elite_draugr` (ranged), `cataclysm:royal_draugr` (melee), `minecraft:vex` (flyer), `cataclysm:aptrgangr` (brute), `legendary_monsters:frostbitten_golem` (brute).

### Open items

- Play a floor in game (`-Pautoshot=delve -Pdelvetheme=frozen`).
- Legendary Monsters' swinging axe (Axe Hall) is placed as a block under a beam: check in game that it hangs and swings as expected.
- In game: check powder snow pits read as traps in the room's own light; check `crumble` over the cistern ice.

### Ports

None so far (all rooms hand-built in the Frosted Prison's manner; Cataclysm is All Rights Reserved-style licensing, used as a
reference only).

### More rooms (0.161.0), `tools/make_frozen_more.py`

Guard Barracks (27x10x19: bunk bays, a table aisle, an officers' loft), Frozen Kitchen (17x11x23: hearth wall, butchers' block, a sunk cold store),
Torture Chamber (trap: a spiked trench round a dais, four bridges), Gallows Court (25x13x25: a gallows platform, a colonnade gallery, a pen),
Frozen Lake (33x15x29, a big fight: a lake of slick ice, three islands, a half-sunk longship, a watchers' hut) and Watch Stair (13x32x13, vertical:
a spiral stair round a bell). Each has a `_b` variant.

### Expansion (0.169.0), `tools/make_frozen_expanse.py`

Large rooms, landmarks, ports from the reference mods and a second boss arena (`boss_arena_b`, a variant of the boss room): the audit, the roster and the
ports are in [EXPANSION.md](EXPANSION.md).

## The Magnetic Caves (delve room set, theme id `magnetic`)

Hand-off doc: kept up to date while the set is built, so anyone can pick it up.

### Idea and palette

Galena caverns warped by magnetism (Alex's Caves' Magnetic Caves), shaped like caves (a drawn map of floor heights, as
`tools/make_toxic_rooms.py` draws the Toxic Caves), with the ruins of a pre-war magnet works built into them in the manner of Alex's Caves'
own magnetic ruins. Unlike the Toxic Caves: brighter and metallic, every room colour-coded scarlet on one side and azure on the other (veins
of energized galena, concrete bands, pylons, door lintels), vertical caverns, rock the field holds off the floor (islands), levitation-rail
bridges.

- Rock: `alexscaves:galena` (shell mix galena 60 / packed_galena 3 / galena_iron_ore 1), galena slab/stairs at the foot of walls,
  galena spires hanging and standing (spire shape 0 = thick foot ... 3 = tip; `down=true` hangs).
- Works: galena_bricks (+slab/stairs/wall), galena_pillar posts (shape 1 foot, 3 middle, 2 head, 0 single), scrap_metal(_plate) and rusty
  variants, metal_scaffolding (legs and ladders: it is climbable), metal_rebar, iron bars, red/blue concrete bands (never white, grey,
  black, yellow or cyan concrete: those are spawn markers to `Floor`), neodymium pillars/nodes/blocks, scarlet/azure magnets,
  magnetic_activator, tesla_bulb, magnetic_light, magnetic_levitation_rail, metal_swarf drifts, metal/rusty barrels.
- Every id was checked against `alexscaves-2.0.2.jar` (blockstates). Traps: `legendary_monsters:small_spike_trap_block` / `big_spike_trap_block`
  (powered), `dungeonnowloading:spikes`, `eeeabsmobs:stepping_shock_trap`, dispensers, tesla bulbs on pulses.

### References studied (renders in the scratch kit; `$SP/refs/alexscaves/data/alexscaves/structures/`)

- `magnetic_ruins_0..2` (8x7x8; there is no `_4` in the jar): a gantry of metal scaffolding round a galena/scrap plinth, an ore or scarlet/azure
  neodymium-node cluster inside, caged in iron bars.
- `magnetic_ruins_3` (8x8x8): a magnet on an activator inside a bar cage over a sunken slab of blue concrete.
- `magnetic_ruins_5` (11x17x11): a tower of scrap plate raised on metal-scaffolding legs, 2-4 high galena-pillar posts at the corners standing
  off it, a red concrete band, iron-bar balconies, smooth basalt and packed galena, a cap overhanging.
- `magnetic_ruins_6` (11x15x11): a galena workshop, blue concrete band, scrap-plate floor, bar railings round a roof terrace, barrels, anvil.
- `magnetic_ruins_7` (15x9x15): the horseshoe-magnet house: one arm red concrete, one blue, neodymium pillars laid sideways in the walls,
  white/pink/light-blue stripes at the seam, a glass skylight, potted flowers.
- `magnetic_ruins_8` (16x11x11): a long blue-banded shed on scaffold legs, glass-pane windows, two magnets wired with levers and repeaters.
- `magnetic_ruins_9` (19x16x19): a foundry: a lava crucible inside four 2x2 galena-pillar columns 14 high, an X of scaffolding over it with a
  scarlet magnet hanging over the lava, a red-concrete-and-galena ring beam on top.
- `toxic_ruins_10`, `underground_cabin_0`: how AC builds ruins small: 2x2 corner piers taller than the walls, patchy roofs, small plank
  cabins dense with shelves.
- Our own `structures/toxic/delve/seep.nbt` (+ `make_toxic_rooms.py`): the cave method (drawn height map, head room from the rock round a
  cell, slabs where floors rise, outcrops and ledges on the walls, everything else at chosen coordinates).

### Roster

Every room below is built, passes the walk check and was looked at in sectioned renders (2026-11-02).

| id | size (x*y*z) | role | kinds | variants |
|---|---|---|---|---|
| works_gate | 23x12x21 | entrance | - | - |
| field_ring | 25x15x25 | guardian | - | field_ring_b |
| magnet_foundry | 31x18x31 | boss | - | magnet_foundry_b |
| polarity_span | 21x14x19 | miniboss | elite, combat | - |
| lodestone_pit | 19x16x19 | miniboss | elite, combat | - |
| coil_dais | 17x13x17 | miniboss | elite, combat | - |
| tesla_gallery | 13x9x23 | trap | combat, ambush | tesla_gallery_b |
| sorting_floor | 19x12x17 | trap | combat | sorting_floor_b |
| shock_terraces | 19x14x21 | trap | combat, ambush | shock_terraces_b |
| spire_shaft | 15x24x15 | vertical | combat | spire_shaft_b |
| lift_works | 17x20x17 | vertical | combat, ambush | lift_works_b |
| drift_isles | 21x16x19 | vertical | combat | - |
| swarf_drifts | 23x11x19 | combat | combat, ambush | swarf_drifts_b |
| magnet_house | 23x13x21 | combat | combat, elite | magnet_house_b |
| iron_seam | 19x11x15 | combat | combat, treasure | iron_seam_b |
| pylon_yard | 25x12x21 | combat | combat, elite | pylon_yard_b |
| keepers_hut | 13x9x13 | treasure/rest | treasure, rest, boon, curse | - |
| gallery_drift | 7x8x11 | passage | passage | - |
| rail_stair | 7x11x13 | passage | passage | - |
| tunnel_junction | 11x8x11 | passage | passage | - |

### Rebuild and view

```
cd GroidWorld
python3 tools/make_magnetic_rooms.py [room ...] [--draft DIR]     # writes structures/magnetic/delve/<room>.nbt (+ _b), checks each
SP=<scratchpad>; source $SP/kit/env.sh
$PY -I $SP/kit/look.py out.png FILE.nbt --views se,nw --doll 1 --cut <floor+4>   # caves are solid blocks: cut low to see the floor
$PY -I $SP/kit/metrics.py tools FILE.nbt
python3 tools/room_check.py FILE.nbt --plan
```

Kit notes: `delve_kit.check()` counts every `_concrete` as a spawn marker and `auto_markers` skips a room that has 4; this set's red/blue
concrete would fool both, so markers are placed by hand and `make()` counts only Floor's six marker colours. `build()` is not used (its
`vault_lights` would stud the galena ceilings); `make()` does the same variant check.

### themes.json fragment

Wired into `themes.json` as theme `magnetic` (20 rooms): start `works_gate`, guardian `field_ring`, boss room `magnet_foundry` (no fixed boss: the orb tier's memory boss). Mobs: `alexscaves:teletor` (ranged), `alexscaves:ferrouslime` (melee), `alexscaves:notor` (flyer), `alexscaves:boundroid` (skirmisher), `alexscaves:magnetron` (brute).

### Open items

- Build the planned rooms, render each, fix.
- Ports: none so far.

### Expansion (0.169.0), `tools/make_magnetic_expanse.py`

Large rooms, landmarks, ports from the reference mods and a second boss arena (`boss_arena_b`, a variant of the boss room): the audit, the roster and the
ports are in [EXPANSION.md](EXPANSION.md).

## The Soul Sanctum

The soul slate city of Jaden's Nether Expansion (`netherexp`, the pack's 2.3.5-groid7) as a delve set: `tools/make_sanctum_rooms.py`, rooms in
`structures/sanctum/delve`, set `sanctum` in `memory/delve/themes.json` (`requires: netherexp`). 74 rooms (78 templates with variants).

Its identity is the mod's: soul slate bricks for the mass, soul slate tiles for floors, chiseled tiles for trim, brick pillars, soul glass lancets, soul
magma under netherite grate, ectoplasm, stacked bones, the mod's gargoyles, roof braziers and skull candles. Rooms ported from other libraries are put
into it block for block by `soulify` (masonry to soul slate, timber to plain slate, white and ice to pale slate, sand and soil to soul soil, lava to
ectoplasm, copper to rusted grate, glass to soul glass; plants, ore scatter, beds, pumpkins and chests out). The set holds no block from any mod but
Nether Expansion and vanilla.

Build: `python tools/make_sanctum_rooms.py [room ...] [--draft DIR] [--keep-going]` from `GroidWorld/`, with `DELVE_REFS` pointing at an extract of the
reference jars (`jne/` Nether Expansion, `wda/` When Dungeons Arise, `epic/` Epic Structures: Dungeons, `de/` Dungeons Enhanced, `d2/` dungeons2). Every
room passes `delve_kit.check` (the strict walk: no hops). The walk check knows ectoplasm as a fluid one swims out of, like water and acid.

### Roles

| Role | Room |
|---|---|
| Start | Sanctum Gate (the mod's starting crossroads, a flight up each of its four roof blocks) |
| Guardian | Sanctum Arena (the mod's own arena, 45x14x42, its plain floor; the pyramid floor is a combat room, not the guardian's variant) |
| Boss room | The Treacherous Ring (`boss_arena`, 105x44x105) and its variant the Nave (`boss_arena_b`, same box and doorway) |
| Miniboss arenas (`elite`) | Ossified Colosseum 63 round, Ectoplasm Cistern 57 square, Gargoyle Court 59x51, and the mod's flat arenas: Bland Court (and `_b`), Burning Bland, Wart Cloister |
| Passages | Crypt Tunnel, Crypt Turn, Crypt Cross, Crypt Stair (the mod's crypt tunnels) |
| Quiet | Reliquary (a hidden strongroom), Relic Store, Brazier Vault, Brazier Hideout, Breaker Room (treasure/rest); Anchor Shrine, Chapel, Cipher Archive (boon); Soul Brewery (curse) |

### Arenas: Archaion's room is the model

The owner's rule (2026-11-04): no boss or miniboss arena has a second level or stairs up to one. They follow Archaion's final room
(`archaion/ancient_keep/arena`): one wide floor with nothing standing on it; the floor inlaid (a cross of chiseled tile, nested frames of pale slate, lit soul
glass set flush where they cross); the grandeur in the walls (`relief_square`/`relief_round`: a brick pillar buttress every 8 blocks with a corbel, a dado of
tile wall at their foot, a soul lantern in a niche and a soul glass lancet in each bay); chains and lanterns from a high vault; a great gate with a
portcullis of rusted grate where you come in (`gate`), the throne at the far end (`throne`, set in the floor's line, no step).

- **The Treacherous Ring** (boss): round, 100 across inside, vault 37 up. Rings and spokes inlaid; a ring of soul magma burning with soul fire round the
  middle, flush, crossed four ways; sixteen pillars off the wall; two great gargoyles east and west, the throne north; the mod's burning ceiling (soul magma
  through grate) over the middle.
- **The Nave** (boss variant): a cross 97 long each way and 33 wide, one floor, under a vault 34 up and a dome over the crossing; colonnades down each arm,
  buttressed bays along every wall, the throne under a rose window at the north, gargoyles at the transept ends, soul campfires round the crossing,
  burning patches of soul magma in the transepts.
- **The Ossified Colosseum**: a soul soil pit in a flush ring of soul magma; the cavea is the wall itself, an ossuary of stacked bone and skull candles between
  the buttresses. Four gates.
- **The Ectoplasm Cistern**: one floor cut by flush channels of ectoplasm (a square round the middle, a cross to the walls), grate bridges over them.
- **The Gargoyle Court**: the mod's fountain gazebo in a ring of ectoplasm, two great gargoyles facing each other across the court, a roof brazier in each corner.

### The rest of the library

- **The mod's own pieces, ported as they are**: the arena family (bland, pyramid and sinkhole floors; their "apocalypse" floors as variants; the burning
  "treacherous" ones under their fire ceiling; the arena basement; the sinkhole stacked on its basement as the Sunken Undercroft), the streets (cross,
  straight, turn; their roofs reached by flights up the street walls), the church centre (47x41x47), the chapel, the crypt's wart room, breaker room and
  tunnels, the brazier rooms (stair, window, cellar, vault, hideout).
- **Spliced from the mod's pieces**: Wart Cloister (four wart rooms), Long Street (three straights, 49 long), Sanctum Quarter (four crossroads joined by
  roof bridges), Ossuary Cross, Well of Souls (vertical), Gargoyle Gallery, Cipher Archive, Soul Forge, Brazier Bastion, Anchor Shrine, Reliquary.
- **From the other libraries, in soul slate** (271 room-scale pieces tried, 86 passed the walk; these were picked as each being something new):
  Soul Citadel 45x47x45 and its Ossuary Spire 17x48x17 and Broken Spire (Dungeons Enhanced black citadel); Drowned Temple 31x48x31, Furnace Hall and Triple
  Crossing 31 cubed, Fungal Mine, Rampart, Hanging Cell, Cell Block, Infirmary, Dormitory, Refectory (When Dungeons Arise); Hollow Basilica and Slate
  Cavern 48 cubed, Ring of Ash 46x34x46, Tiered Hall, Shaft of Echoes 25x48x25, Soul Tower 21x48x21, Echo Well 25x43x25, Terrace Court, Crossroads Hall
  (eight ways out), Stepped Gallery, Long Gallery, Ectoplasm Court, Colonnade, Long Crypt (Epic Structures); Pillared Crypt, Tomb Hall, Relic Store,
  Soul Brewery, Warren (Dungeons Enhanced); Bone Throne (dungeons2). Lost Architects' buildings and Easy Dungeons' rooms gave nothing that passes
  (the buildings are 70-85 wide houses with no floor plan for a fight; Easy Dungeons is three vanilla spawner rooms).

Sizes: 21 rooms under 20 wide, 22 of 20-34, 27 of 35-49, 4 of 50 and over; 25 rooms 25 or more tall (the spires, wells, towers and shafts).

### Not done

- No floor of the set has been played in game, and none of its rooms has been shot in game.
- The last floor's boss is left to the orb tier's memory boss (`boss` unset): Nether Expansion has no boss of its own.
- The mob table is Nether Expansion's mobs and vanilla skeletons; roles and costs are first guesses.

## The Stone Labyrinth (delve room set, hand-off)

Theme id `stone_labyrinth`, rooms in `src/main/resources/data/groidcinematics/structures/stone_labyrinth/delve/`, made by
`tools/make_stone_labyrinth_rooms.py` (run from `GroidWorld/`). After Dungeon Now Loading's (DNL) labyrinth and Temple of Duality; DNL is CC0,
so its rooms are ported freely.

### Idea and palette

A buried stone maze: cramped stone-brick halls with vaulted slab ribs, cobblestone footings and smooth-stone courses, gone green with moss and
grass; wooden wall racks and wall platforms as shelves and catwalks; dungeon wall torches; ore and ingot piles, book piles, cobblestone
pebbles, cobwebs and candles in the corners; spike pits and explosive barrels as the hazards. The deeper rooms (miniboss, guardian, boss) take
the Temple of Duality's finer stone: stone tiles, bordered stone friezes, coiling stone pillars with capitals, polished stone, stone notches.

- Walls: `stone_bricks` / `mossy_stone_bricks` / `cracked_stone_bricks` over a `cobblestone`/`mossy_cobblestone` footing, `smooth_stone` course.
- Floors: cobble + mossy cobble + stone patches, `polished_andesite` runners, `moss_block`/`grass_block` patches, `dungeonnowloading:stone_tiles`.
- Frame: 2x2 stone-brick piers with `chiseled_stone_bricks`; temple rooms `dungeonnowloading:coiling_stone_pillar` + `_capital`, `bordered_stone`.
- Props: `dungeonnowloading:wooden_wall_rack`, `wooden_wall_platform`, `dungeon_wall_torch`, `book_pile`, `iron_ingot_pile`, `gold_ingot_pile`,
  `cobblestone_pebbles`, `mossy_cobblestone_pebbles`, `explosive_barrel`, `spikes`, `rotator_pressure_plate`, stone notches; vanilla chains,
  lanterns, cobwebs, candles, decorated pots, barrels, anvils.

### References studied (render kit: `$SP/kit/look.py`, sections `$SP/kit/sect.py`)

Extracted under `$SP/refs/dnl/data/dungeonnowloading/structures/`:
- `labyrinth/rooms/*.nbt` (35; `garhold_cage` will not load: unknown NBT tag 28). Rooms are 19-53 wide, mostly one walking level, walls
  stone brick on cobble, ceiling 6 over the floor with slab ribs and a higher vault; red wool = mass (processor -> stone), grey/white/light
  grey glass and red carpet = random props (cobweb, candles, pots, explosive barrel), black glass = ore. Doorways are 5 wide, 4 high, jigsaw
  in the floor (`labyrinth/segments`). Spawns: a `dungeon_director` block entity holds spawn-node offsets (`StoredNodes` dx/dy/dz + pool).
  Decor slots are jigsaws into `decors/wall_piles` (ore piles), `functionals` (anvils), `chained_features` (chains, lanterns, hanging spawners).
  Good fight rooms: checker (spike checkerboard), explosive_barrel, hollow_chamber, tutorial_spawner_carrier (sunken court), prison_cell,
  ore_deposit (three levels), skeleton_bridge (bridge over a spike pit), vertical_garhold_spiral (stair tower), carrier_chamber, six_pillars.
  Filler: cross, cross_pillar, grand_hall, hollow_tutorial (flat pillar halls), maze/preserver_maze (wall mazes), vertical_u (stacked corridors).
- `labyrinth/decors/` (ore_piles 3x3x2 heaps against a wall, chained lanterns/chains 2-5 long, anvils, barrels), `rewards/`, `spawners/`.
- `temple_of_duality/chamber/{easy,normal,hard,end}` (arrow_lane, pillar_parkour, signal_tracker do not load): stone tiles, coiling pillars
  every 2-3 on the walls with capitals, bordered-stone friezes, jungle-fence lattices, water channels with lily pads, raised terraces on
  stone-tile stairs; ballista golem / scuttle statues; dispensers and pressure plates as the puzzles.
- `$SP/refs/illager/.../labyrinth/{rooms,halls}`: 11x9 cells off a 15x7 hall, one prop each (bookshelves, stair heap, chained cauldron).
- `$SP/refs/dungeons2/.../rooms/classic`: 17x21 bridge room (walkways over a sunken floor), 13x13 sewer.

### Rebuild and view

```
cd GroidWorld && python3 tools/make_stone_labyrinth_rooms.py [room ...] [--draft DIR]
source $SP/kit/env.sh
$PY -I $SP/kit/look.py OUT.png ROOM.nbt --views se,nw --doll 2 --cut Y
python3 tools/room_check.py ROOM.nbt --plan
```
($SP = the session scratchpad; the kit is described in the theme agents' brief.) Final renders: `$SP/final/stone_labyrinth/`.

### Ports (DNL, CC0)

Port = load the DNL template, crop a box, apply DNL's own `generic_degradation` processor deterministically (seeded), drop the red-wool mass to
stone, turn its connector jigsaws into ours (3 wide in the floor, frame filled), its `dungeon_director` spawn nodes and spawners into spawn
markers, its decor-slot jigsaws into their final state or a decor piece placed by hand, then re-dress and check.

### Roster (status: planned / built / checked / rendered)

Every room below is built, passes the walk check and was looked at in sectioned renders (2026-11-02).

| id | size (x*y*z) | role | kinds | variants |
|---|---|---|---|---|
| gate_hall | 19x9x17 | entrance | - | - |
| pillar_sanctum | 23x13x23 | guardian | - | pillar_sanctum_b |
| duality_throne | 29x16x29 | boss | - | duality_throne_b |
| hollow_chamber | 19x15x19 | miniboss | elite, combat | hollow_chamber_b |
| skeleton_bridge | 21x10x15 | miniboss | elite, combat | skeleton_bridge_b |
| sunken_court | 19x12x19 | miniboss | elite, combat | sunken_court_b |
| spike_checker | 17x9x17 | trap | combat, ambush | spike_checker_b |
| barrel_store | 15x9x17 | trap | combat, ambush | - |
| spiral_tower | 13x22x13 | vertical | combat | spiral_tower_b |
| ore_deposit | 19x12x19 | vertical | combat, treasure | ore_deposit_b |
| six_pillars | 21x11x19 | combat | combat, elite | six_pillars_b |
| prison_cell | 17x9x21 | combat | combat, ambush | prison_cell_b |
| vault | 13x10x15 | treasure/rest | treasure, rest | - |
| moss_shrine | 11x9x11 | treasure/rest | boon, curse, rest | - |
| rack_corridor | 7x8x11 | passage | passage | rack_corridor_b |
| stone_stair | 7x12x13 | passage | passage | stone_stair_b |
| stone_bend | 9x8x9 | passage | passage | stone_bend_b |

### themes.json fragment

Wired into `themes.json` as theme `stone_labyrinth` (17 rooms): start `gate_hall`, guardian `pillar_sanctum`, boss room `duality_throne`, boss `dungeonnowloading:fairkeeper_ouros`. Mobs: `minecraft:zombie` (melee), `minecraft:skeleton` (ranged), `dungeonnowloading:hollow` (melee), `dungeonnowloading:scuttle` (skirmisher), `dungeonnowloading:whimper` (flyer), `dungeonnowloading:ballista_golem` (ranged), `dungeonnowloading:spawner_carrier` (brute), `dungeonnowloading:garhold` (brute).

### Open items

- Build the roster; render every room; write the fragment.

### More rooms (0.161.0), `tools/make_stone_more.py`

Great Nave (35x16x31, a big fight), Labyrinth Well (15x36x15, vertical, coiled core), Spike Trenches (trap: three spiked trenches, bridges, arrow
dispensers) and Catacomb Maze (27x9x27: two rings of winding walls round a dais). Each has a `_b` variant.

### Expansion (0.169.0), `tools/make_stone_expanse.py`

Large rooms, landmarks, ports from the reference mods and a second boss arena (`boss_arena_b`, a variant of the boss room): the audit, the roster and the
ports are in [EXPANSION.md](EXPANSION.md).

## The Cursed Tomb (delve theme `tomb`)

Hand-off notes for the Cursed Tomb room set. Maker: `tools/make_tomb_rooms.py`; rooms: `src/main/resources/data/groidcinematics/structures/tomb/delve/`.
Wired into `themes.json` as theme `tomb` (21 rooms, 41 templates with variants).

### Idea and palette

A sand-buried royal necropolis, the trap-heavy set: embalming rooms, sarcophagus halls, a flooded gallery, a treasury behind a gauntlet, a shaft
tomb going down, a hypostyle hall, a scarab pit. More trap rooms than other sets, each trap a readable puzzle with a safe line.

- Mass: smooth sandstone (with sandstone, cut sandstone). Floors: Cataclysm `polished_sandstone` glyph tiles mixed with smooth/cut sandstone, sand drifts.
- Walls: red-sandstone plinth course, a glyph band (`cataclysm:polished_sandstone`), cut-sandstone pilasters with chiseled capitals every 3-4,
  upside-down stair cornice. Stepped piers ringed with string courses (cursed pyramid). Lotus columns: chiseled base, cut shaft, blue band, flared capital.
- Colour: glazed terracotta murals (orange/blue/yellow), lapis and gold inlays (sparingly), cut red sandstone bands and lintels, mud brick and packed mud
  for the embalmers' rooms, dark oak beams/decks, decorated pots and Graveyard urns, skull piles and skeletons.
- Light: soul campfires on chiseled posts (braziers), soul lanterns on chains, candles. Curse light is soul fire.
- Doors: chiseled sandstone posts, cut red sandstone lintel, smooth sandstone threshold; pool `tomb/delve`.

### References studied (renders under the session scratchpad `work/tomb/`)

| Reference | Path (under the refs extract) | What it taught |
|---|---|---|
| Cataclysm cursed pyramid, lower 1-4 | `cataclysm/data/cataclysm/structures/cursed_pyramid_lower*.nbt` (47x48x47 quarters) | Bottom: the remnant hall, head 7: 3x3 stepped piers of smooth sandstone ringed by stair string courses every 3; a colonnade of cut sandstone posts carrying a slab entablature with a walkway on top; a central chiseled shaft pierced with cross-shaped holes; campfires on cut-sandstone posts; terracotta graffiti splashed on walls; broad shallow stairs and terraces. Top (y38-46): a maze of 3-wide corridors, head 3-4, glyph band at mid-wall, archive rooms of chiseled bookshelves, decorated pots, trap tiles in the floor |
| Cataclysm cursed pyramid, upper 1-4 | `cursed_pyramid_upper*.nbt` | Tight maze, corridors 3 wide, head 4; trap tiles in patches (falling + ignite mixed), dart traps at corridor ends; koboleton spawns at data markers |
| Cataclysm cursed pyramid obelisk | `cursed_pyramid_obelisk*.nbt` | Tall chiseled obelisk, head 3 inside |
| Cataclysm desert temple | `desert_temple.nbt` | Hypostyle of 2x2 piers with lanterns on chains, faience-green accents (oxidised copper, prismarine), courtyard checker floors, pilastered facades with recessed panels |
| Cataclysm desert site | `desert_site.nbt` | An excavation: a stepped pit dug into sand with a cross-shaped crypt under it, ladders, spruce scaffold decks, mine rails, tents: the entrance idea |
| Legendary Monsters ruined pyramid | `lm/data/legendary_monsters/structures/ruined_pyramid.nbt` (37x18x37) | Boss arena (Dune Sentinel): red-sandstone stair causeways converging on an inlaid (purple/blue terracotta) central dais, sand quarters with rubble, crenellated walls, candles on post tops, broken red stubs |
| When Dungeons Arise shiraz palace | `wda/.../shiraz_palace/shiraz_palace_part_*.nbt` | Sandstone base with teal and orange terracotta accent bands, dark plank floors, libraries; colour in bands not fields (design reference only, ARR) |
| Philips' Ruins tomb | `philips/.../ruin_tomb_room1.nbt` | Not desert (stone brick); not used |

### How the traps fire (read from the Cataclysm 3.31 jar, javap)

- `cataclysm:sandstone_falling_trap` (no properties): `stepOn` -> if the block under it is free (air, fire, liquid, replaceable) it becomes a falling
  block. One shot. Put it over air (a pit). Not set off by `cataclysm:sandstone_trap_not_detected` mobs: ancient_remnant, koboleton, kobolediator, wadjet, husk.
- `cataclysm:sandstone_ignite_trap[lit]`: `stepOn` -> lit=true; its block entity, while lit, burns living things in the 1x6x1 column above it
  (5 damage, set on fire) except the remnant's team (koboleton, kobolediator, wadjet, ancient remnant); a random tick puts it out. Not redstone-driven.
  Its ring glyph shows (orange when lit): readable.
- `cataclysm:sandstone_poison_dart_trap[facing,lit]`: redstone. On a neighbour change while powered it shoots a poison dart along its facing and
  re-ticks every 20 ticks while powered. The pyramid wires them to tripwire hooks; here a `pulse` cell behind it (len 24 = one or two darts).
- `cataclysm:sandstone_spear_trap`: only a blockstate in the jar; the block is not registered in 3.31. Do not use.
- Legendary Monsters `small_spike_trap_block[powered]`: spikes up while powered (pulse under it).
- Dungeon Now Loading `spikes`: always hurt.

### Mobs (verified in the pack jars)

`cataclysm:koboleton` (melee), `cataclysm:kobolediator` (brute/elite), `cataclysm:wadjet` (elite, ranged spear snake), `cataclysm:ancient_remnant`
(boss), `minecraft:husk`, `legendary_monsters:dune_sentinel` (boss/elite), `legendary_monsters:skeloraptor`, `graveyard:ghoul`, `graveyard:wraith`.
The Cataclysm sandstone traps ignore the remnant's team and husks: the tomb's own dead walk its traps freely.

### Room roster

| id | size x*y*z | role | kinds | levels | doors | idea | traps/events | variants | status |
|---|---|---|---|---|---|---|---|---|---|
| dig_site | 19x13x17 | entrance | start | 5 | 2 | excavators' camp at the sealed facade | - | b | built |
| hall_of_judgement | 25x14x25 | guardian | guardian | 4 | 2 | the scales dais in a ring of jackal posts | ignite ring, lights | b | built |
| royal_burial | 33x18x33 | boss | boss | 6 | 2 | stepped dais, cross causeways, sand quarters, galleries | - | b | built |
| scarab_pit | 19x12x19 | miniboss | elite | 4 | 3 | scarab mosaic pit ringed by terrace and balconies | spike traps in the scarab | b | built |
| obelisk_court | 21x14x21 | miniboss | elite | 6 | 3 | pierced obelisk on a stepped plinth in a cloister | - | b | built |
| sunken_barque | 23x12x17 | miniboss | elite | 5 | 3 | solar boat in a flooded basin, quays, shrine dais | water basin | b | built |
| dart_gallery | 11x9x23 | trap | combat | 3 | 3 | processional gallery, dart eyes in pilasters, coffin spine | darts on pulses | b | built |
| false_floor | 15x10x17 | trap | combat, treasure | 2 | 3 | glyph tile field over an undercroft; the path is painted on the wall | falling + ignite tiles, lights | b | built |
| embalming_house | 17x9x15 | trap | combat | 3 | 3 | mud-brick embalmers' floor | ignite drains, fire-charge dispensers | b | built |
| sinking_gallery | 19x11x15 | trap | combat, ambush | 3 | 3 | gallery whose nave floods | rise water, crumbling bridge | b | built |
| treasury | 15x10x21 | trap/treasure | treasure, combat | 5 | 3 | spike gauntlet then a gold vault | spikes | b | built |
| shaft_tomb | 13x22x13 | vertical/trap | combat, ambush | 6 | 3 | spiral stair up a square shaft from a burial | falling tiles, darts | b | built |
| well_of_souls | 15x18x15 | vertical | combat, elite | 5 | 3 | stacked colonnaded galleries round a light well | - | b | built |
| hypostyle | 21x11x19 | combat | combat | 4 | 3 | lotus-column forest, raised nave, dais | - | b | built |
| sarcophagus_hall | 17x10x21 | combat | combat | 6 | 3 | burial bays on platforms, loft of niches | - | b | built |
| canopic_store | 13x9x13 | combat | combat, treasure | 4 | 2 | low jar store with a dark oak mezzanine | - | b | built |
| sand_court | 23x13x19 | combat | combat, ambush | 9 | 3 | half-buried court, dune through a fallen roof | - | b | built |
| jackal_shrine | 11x8x11 | shrine | boon, curse, rest | 2 | 2 | jackal statue in an apse, offerings | - | - | built |
| tomb_corridor | 7x8x11 | passage | passage | 1 | 2 | relief corridor | - | b | built |
| tomb_stair | 7x11x11 | passage | passage | 2-3 | 2 | stair down 4 | - | b | built |
| tomb_bend | 9x8x9 | passage | passage | 1 | 2 | corner with a statue niche | - | b | built |

All 41 templates pass `python3 tools/room_check.py ... --brief`; the lowest reach is 90% (`sand_court_b`), every room 0% open.

### Rebuild and view

```
cd GroidWorld && python3 tools/make_tomb_rooms.py [room ...]          # writes structures/tomb/delve, runs delve_kit.check on each
python3 tools/room_check.py src/main/resources/data/groidcinematics/structures/tomb/delve/*.nbt --brief
python3 tools/room_check.py src/main/resources/data/groidcinematics/structures/tomb/delve/<room>.nbt --plan
# MCP renderer (does not need the game): see tools/mcp_room.py
~/Developer/tools/minecraft-structure-mcp/.venv/bin/python tools/mcp_room.py render \
    src/main/resources/data/groidcinematics/structures/tomb/delve/<room>.nbt --out /tmp/tomb-renders --view se,nw --cut <y>
```
In game: `./gradlew runClient -Pautoshot=keeprooms -Pkeeprooms=<id,...> -Pdelvetheme=tomb`.

### themes.json

Wired as theme `tomb`: start `dig_site`, guardian `hall_of_judgement`, boss room `royal_burial`, boss `cataclysm:ancient_remnant`,
size 9, seal `cataclysm:polished_sandstone`, bars `minecraft:iron_bars`. The 21 rooms carry 41 templates (every room but `jackal_shrine` has a
`_b` variant). Passages are `tomb_corridor`/`tomb_stair`/`tomb_bend`; the elite pool is `scarab_pit`, `obelisk_court`, `sunken_barque`,
`well_of_souls`; `jackal_shrine` is the boon/curse/rest room.
Families: `cataclysm:koboleton` (melee), `minecraft:husk` (melee), `legendary_monsters:skeloraptor` (skirmisher), `cataclysm:kobolediator`
(brute), `cataclysm:wadjet` (ranged), `graveyard:ghoul` (melee), `graveyard:wraith` (flyer), `legendary_monsters:dune_sentinel` (brute).
Elites: `cataclysm:kobolediator`, `cataclysm:wadjet`, `legendary_monsters:dune_sentinel`.

### Open items

- The structure renderer draws decorated pots, Graveyard candle holders and gravestones as grey boxes and the sarcophagus as a black box (no
  block-entity models); judge those in game with `-Pkeeprooms=<id,...> -Pdelvetheme=tomb`.
- Check the Cataclysm trap blocks (`sandstone_ignite_trap`, `sandstone_falling_trap`, `sandstone_poison_dart_trap`) and the Legendary Monsters
  spikes in game: their block-entity behaviour is what makes the trap rooms readable.

### Ports

None: every room is hand-built. Ideas taken (not blocks copied) from Cataclysm (LGPL-3.0), Legendary Monsters, WDA (ARR, reference only).

### More rooms (0.161.0), `tools/make_tomb_more.py`

Great Hypogeum (35x16x31, a big fight: four rows of piers, a stepped pit with a gilded sarcophagus, galleries), Embalmers' Stair (15x36x15, vertical),
Scribes' Archive (19x11x25: reading hall, stacks, loft, scriptorium dais), Spear Gauntlet (trap: pulsed spike plates and dart eyes, ledges as the way round)
and Offering Hall (21x11x19, a rest: a lotus pool, side chapels). Each has a `_b` variant.

### Expansion (0.169.0), `tools/make_tomb_expanse.py`

Large rooms, landmarks, ports from the reference mods and a second boss arena (`boss_arena_b`, a variant of the boss room): the audit, the roster and the
ports are in [EXPANSION.md](EXPANSION.md).

## The Toxic Caves (delve set `toxic`): hand-off

Maker: `tools/make_toxic_rooms.py` (run from `GroidWorld/`), writing `src/main/resources/data/groidcinematics/structures/toxic/delve/<room>.nbt`.
Theme entry: `toxic` in `src/main/resources/data/groidcinematics/memory/delve/themes.json`.

### Language and palette

- Dark radrock caves shaped like caves (a drawn map of floor heights per room, head room carved over it, stepped by `step_check`), with ruined
  pre-war buildings standing in them. The Seep is the model the user liked: build more like it.
- **No lanterns, no radon lamps.** Light only from acid, uranium (`radrock_uranium_ore` set in walls, `uranium_rod`), unrefined waste. The main
  loop does not call `vault_lights`.
- **Toxic waste spilled in every room**: `WASTE` (variant 0) and `WASTE_V` (variants) list each room's spills `(x, z, radius)`, laid by `spill()`.
- Ruins: stone bricks / cracked (`WALLS` mix), smooth-stone corner piers, oxidised copper windows, rusted scrap-metal plate roofs with holes,
  rusty rebar from broken wall tops, rusty scaffolding frames and gantries; cinder block (`CINDER` mix with tuff, andesite) for concrete works.
  Props: waste drums, metal and rusty barrels, sulfur buds and clusters, geothermal vents, lightning-rod pipes. No hazmat stripes.

### References studied (render kit, `$SP/refs/...`)

| file | what it taught |
|---|---|
| alexscaves `toxic_ruins_0..11.nbt` | 8x8 to 16x16 ruins, 3-9 high, 0.3-0.7 decor/floor, 12-27 kinds. 9/10: a house with 2-wide smooth-stone piers, full-height oxidised copper window panels, a scaffold frame arching over the front, a roof of rusty scrap with grey scrap patches. 11: a block of broken stone-brick towers (3 wide, 5-12 high) with cinder walls, L-shaped scaffold gantries bridging tower tops at 8-9, acid in its basements. 7: a quonset hut of rusty scrap ribs half buried. 2: a radrock chimney with vents. |
| alexscaves `underground_cabin_0..3.nbt` | 3: a cabin on a rock outcrop with a plank stair-walkway wrapping the rock on fence posts down to the floor: timber decks on posts for the mine shaft. |
| wda `scorched_mines/*` | 9 wide x 6 high corridors with corbel arches every 4-5; 9x9 crossings; a 24x26 domed hub round a central climbing column; a stairway under a deck on basalt posts. |
| cataclysm `ancient_factory*.nbt` | 35x32 factory: gantry lattices of walls/pillars at 4-5 up on posts every 4, machine columns, an overhead crane with a chain hook, sunken channels along the edges, catwalks at a second level. |

### Rooms

Every room below is built and wired into `themes.json` (2026-11-02); the hand-built ones pass the walk check.

| id | size (x*y*z) | role | kinds | variants |
|---|---|---|---|---|
| cave_mouth | 23x12x21 | entrance | - | - |
| containment | 29x15x29 | guardian | - | - |
| meltdown | 37x18x37 | boss | - | - |
| seep | 23x13x21 | combat | combat, ambush | - |
| drum_cache | 21x12x19 | combat | combat, ambush, treasure | - |
| sulfur_grotto | 19x16x23 | combat | combat, elite | - |
| collapsed_street | 27x13x21 | combat | combat, elite | - |
| acid_crossing | 25x13x19 | combat | combat | - |
| reactor_pit | 25x14x25 | miniboss | elite, combat | - |
| bunker | 17x9x14 | treasure/rest | rest, treasure, boon, curse | - |
| tunnel | 10x8x13 | passage | passage | - |
| tunnel_bend | 13x8x10 | passage | passage | - |
| tunnel_rise | 9x11x11 | passage | passage | - |
| cooling_tower | 23x15x23 | combat | combat, elite | - |
| subway_platform | 23x13x17 | combat | combat, elite | - |
| sump | 19x12x17 | trap | combat, ambush | - |
| rotten_floor | 19x13x17 | trap | combat | - |
| sinkhole | 19x22x19 | vertical | combat | sinkhole_b |
| mine_shaft | 15x20x17 | vertical | combat, ambush | mine_shaft_b |
| flame_gallery | 23x10x13 | trap | combat, ambush | flame_gallery_b |

### Rebuild and view

```
cd GroidWorld
python3 tools/make_toxic_rooms.py                       # every room and variant, into the resources folder
python3 tools/make_toxic_rooms.py cooling_tower --draft /some/dir   # one room (and its variants) to a draft folder
python3 tools/room_check.py <room.nbt> --plan            # levels, walk, map
```
Render kit (scratch, see the brief): `source $SP/kit/env.sh; $PY -I $SP/kit/look.py out.png room.nbt --views se,nw --cut 7 --doll 11 --plan 3`.
The cave shell is solid, so use `--cut` (above the floor) or `--doll` (half the room's width) to see inside.

Variants: `VARIANTS[name] = n` makes the main loop write `name`, `name_b`, `name_c`; each room function takes `v` and keeps the cave (drawn
map, carve, soften) and the doorways the same for every `v`, dressing in `if v == 0:` / `else` blocks; variant 0 must stay byte-identical to
the rooms already shipped (check with `cmp` against a regenerated copy).

### themes.json additions so far

All four are wired into the `toxic` theme:

```json
{"id": "cooling_tower", "template": "groidcinematics:toxic/delve/cooling_tower", "weight": 8, "max": 1, "kinds": ["combat", "elite"]},
{"id": "subway_platform", "template": "groidcinematics:toxic/delve/subway_platform", "weight": 8, "max": 1, "kinds": ["combat", "elite"]},
{"id": "sump", "template": "groidcinematics:toxic/delve/sump", "weight": 9, "max": 1, "kinds": ["combat", "ambush"]},
{"id": "rotten_floor", "template": "groidcinematics:toxic/delve/rotten_floor", "weight": 9, "max": 1, "kinds": ["combat"]}
```

### Open items

- `flame_gallery`, `sinkhole`, `mine_shaft` and `tunnel_fork` are still to build.

### Round 5 (0.162.0), `tools/make_toxic_rooms_2.py`

Caves painted from hand-laid shapes (ellipses of shore, rectangles of terrace at chosen coordinates, `paint`), carved, and their rises
softened: a slab where the floor rises once, a radrock stair along a run of rises (a slab under a slab is still a block's climb). No lanterns;
light from acid, uranium, waste and the nuclear furnace.

| id | size (x*y*z) | role | kinds | variants |
|---|---|---|---|---|
| acid_lake | 35x16x31 | miniboss, big (lake round a pump-station island, three catwalks) | elite, combat | acid_lake_b |
| waste_dump | 27x14x25 | miniboss (three terraces of drum lots, a crane tower) | elite, combat | waste_dump_b |
| bomb_crater | 29x15x29 | miniboss (rings down to a glowing pool, a twisted frame) | elite, combat | bomb_crater_b |
| rising_sump | 23x13x21 | trap (acid rises three layers; ledges and a valve stage are dry) | combat, ambush | rising_sump_b |
| crumble_gallery | 23x12x17 | trap (plate decks over a pit give way; flame steps) | combat, ambush | crumble_gallery_b |
| vent_field | 21x10x21 | trap (flame vents in the floor on pulses, rock columns) | combat | vent_field_b |
| apartment_chasm | 19x30x19 | vertical (a fallen block of flats, three storeys, 18 of climb) | combat | apartment_chasm_b |
| reactor_well | 17x28x17 | vertical (decks round a reactor core, a flight to each) | combat | reactor_well_b |
| lab_office | 15x8x13 | small (desks, lab bench, observation booth) | combat, treasure | lab_office_b |
| locker_room | 13x9x15 | small (lockers, showers, foreman's mezzanine) | combat, rest | locker_room_b |
| tunnel_fork | 11x8x13 | passage (splits round a rock pillar) | passage | - |

Older rooms fixed for the stair rule: every cave rise is now softened (it was a chance), the containment cavern's way in from its door cuts
through the rim (it was a 1.5-block wall), the subway car's roof is reached by a step and its buckled edge (it was a barrel to hop), the
seep's pump-house roof by a fallen coping block, drum racks stocked in order instead of at random. Acid counts as a fluid in the walk model.

Studied: Alex's Caves' toxic ruins 0-11 (cut and from above), WDA scorched mines and mining system.

### Expansion (0.169.0), `tools/make_toxic_expanse.py`

Large rooms, landmarks, ports from the reference mods and a second boss arena (`boss_arena_b`, a variant of the boss room): the audit, the roster and the
ports are in [EXPANSION.md](EXPANSION.md).

## The Dwemer Ruin and the Draugr Barrow (Mebahel's dungeons), the Automaton and the Dead Horn

Two delve sets built from Mebahel's dungeons, kept as Mebahel built them, and the mobs that live in them, all ported into Groid World (2026-11-11,
branch `claude/delve-mebahel-expansion`). Groid World needs none of the source mods. Credits: `docs/THIRD_PARTY.md`.

### Tools

| tool | does |
|---|---|
| `tools/intermediary_to_moj.py` | Fabric intermediary names (`class_1297`, `method_5643`) in decompiled Fabric code to Mojang's, from Fabric's `intermediary-1.20.1.jar` and ForgeGradle's `client_mappings.txt` |
| `tools/port_mebahel.py` | copies the decompiled Mebahel mods into `added/mebahel` (`--assets`: geo, animations, textures, sounds, particles, blockstates) |
| `tools/port_dodo.py` | the Dead Horn into `added/dodo` |
| `tools/jigsaw_layout.py` | where each piece of a jigsaw structure sits, from the pieces' own jigsaws (how Raldbthar, Blackreach, the Fort and the Bastion are assembled) |
| `tools/make_mebahel_rooms.py` | every Mebahel room as a delve room (`--dry` checks only) |
| `tools/make_flow_arenas.py dwemer draugr` | each set's entrance, guardian, boss and miniboss arenas in its stone |

Source pieces: `tools/refs/mebahel_dw/`, `tools/refs/mebahel_dr/` (the jars' `data/<modid>/structures/`, CC0).

### Mobs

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

#### Bugs fixed on the way (marked `GROID FIX`)

- (Found, not shipped: the original built its firebolt traps' block entity type from the frost-spike trap, so they shot ice. The traps are not ported.)
- The gear block's start sound called a class the mod does not have (dead reflective code): removed; the block entity starts the loop.
- The sphere's walk sound `stop()` called itself forever: `halt()` stops the sound.
- The Automaton smoked at fixed 50/25 health whatever its max: half and a quarter of max.
- Dodo's bosses refused every potion effect (they read a tag the mod never shipped): they take effects like any mob.
- Decompiler artifacts (reused names, raw goal types) fixed where they did not compile.

### Structures

#### Inventory, Dwarven Automatons (57 pieces)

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

#### Inventory, Draugr Invasion (90 pieces)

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

#### What a port changes (and nothing else)

- Blocks stay Mebahel's: vanilla as built; `mebahel*:` building blocks become Groid World's `mb_*` copies (Dwemer metal, pipes, gears, nirnroot, crimson
  nirnroot, deathbell, hanging moss, glowing wall mushrooms). Stand-ins for what is not ported: chests a barrel, the altar and spellcaster traps chiseled stone
  brick, the dormant spider block Dwemer metal, `antiquebeasts:` strays their nearest.
- **Mechanisms stay.** Unlike other ports, the piston doors on pressure plates, button iron doors and their redstone are kept and work as built (TNT goes).
  Floor behind a closed puzzle door counts as unreached (`secrets`: rooms may reach 45%).
- Spawners and the baked-in mobs go: the delve spawns (their placements chose each set's foes).
- Jigsaws on a face become delve doorways; the four mega-structures are assembled from their own jigsaws first (`tools/jigsaw_layout.py`).
- Floor reached only by a jump gets a ladder (`lofts`: `dwemer_forge`, `dwemer_passage_4/5`, `dwemer_lift_shaft`, the courts, `barrow_landing_long`).
- Then the delve's fix-ups: `level_doors`, `join_doors`, `fix_fluids`, `light_rooms`.

#### MCP checks (minecraft-structure)

Looked at with the structure MCP (`open_structure`, `render`, `layer_text`, `structure_info`): the source pieces (`dwemer_ruin_room_start`,
`draugr_crypt_big_room_3`, `dwemer_ruin_corridor_5` with its piston door), and the assembled `raldbthar` (its central dais straddles all four tile seams and
lines up), `blackreach` (all 30 tiles, mushroom groves, towers and bridges continuous), `draugr_fort` and `draugr_bastion`.

### Caves: every piece, surface or not (2026-11-11)

Mebahel's surface and open-air pieces have no doorway on a face, so they stood out at first. Now every one is in (`CAVE_ROOMS` in `make_mebahel_rooms.py`):
`tools/cave_wrap.py` sets a structure, or a group of them, on the floor of a great cave: its own ground is the cave floor (what lies under it goes into the
rock), rock walls 2-5 thick with doorways at floor level on every face (two on a face over 70), a ceiling that rises from head height at the walls to well
over the tallest roof and never comes within 4 of anything built, dripstone, ground patches, lamps in the rock and lanterns hung over the open floor. The
structure itself is untouched. So the delve reads as one huge cave system any structure can stand in, and the same tool gives every other set its huge
rooms (`tools/make_cave_ports.py`, below). Checked like every room: every doorway joined on foot, at least half the floor reached (a tower's top storeys are
decoration), jumps of one allowed as on Blackreach.

The **standing stones** are blocks now (`mb_<stone>_standing_stone`, `StandingStoneBlock`: a 1x2 stone, unbreakable as in the original). Their blessing
(Elder Scrolls Core's screen choosing a power, kept on the player by a mixin) is that mod's own game and is not ported.

#### Huge rooms for the other sets (`tools/make_cave_ports.py`)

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

### The sets (`themes.json`)

| | Dwemer Ruin (`dwemer`) | Draugr Barrow (`draugr`) |
|---|---|---|
| entrance, guardian, boss room | `flow_entrance`, `flow_guardian`, `flow_boss` (arenas in the set's stone, `make_flow_arenas`) | the same |
| miniboss arenas | `flow_court`, `_b`, `_c` | the same |
| halls (landmarks) | Raldbthar, Blackreach, the Dwemer halls | the Skeletal Dragon hall, the Fort, the Bastion, the great rooms |
| boss | Dwarven Centurion | Dead Horn |
| elites | Centurion, Automaton, Spider Guardian | Overlord, Infernal Draugr, Wight (Dead Horn is the boss only: no other room holds it) |

Mebahel's rooms are intricate (largest clear square 6-15), so no Mebahel room is an arena (FLOW.md: a miniboss needs 17, a boss 36); the arenas are the
sets' own, like every set's, on the model of Archaion's room.

## The Dwemer Ruin's constructs

Our own mobs for the Dwemer Ruin, built on the Mebahel automatons (their models with parts added, their textures' painted faces, their
animations plus ours). Code: `memory/delve/dwemer/` (`Construct` is the shared brain; one class per mob; `DwemerConstructs` registers them,
`client/ConstructRenderer` draws them). Art: `assets/groidcinematics/{geo,animations,textures/entity}/delve/<id>`, made with
`tools/dwemer_models.py`, `tools/dwemer_paint.py`, `tools/dwemer_anims.py` and `tools/bb_dwemer.py` by the rules in `docs/MOB_ART.md`.

### How a construct fights

`Construct` keeps a table of moves (`move(name, anim, length, cooldown, min, max, weight, roots, when, work, next)`). Every 4-11 ticks the
brain first calls `react()` (answers to what the player is doing: drawing a bow, a projectile in flight), then picks a ready move by weight
whose range and condition fit, else walks (`approach`). A move runs its work each tick, can chain into another (`next`), and plays its
animation through the synced `ACTION`/`SERIAL` pair so the client restarts it even when the same move repeats. Attacks aim where the target
will be (`lead`), turn at a limited rate (`turnTowards`), and land on the tick the animation strikes. Constructs alert each other when hit.

### The mobs

| Id | Role | Health | Moves |
|---|---|---|---|
| `sphere_prime` | miniboss | 220, armor 10 | slash, double slash, shield bash, volley (leads its arrows), ram (rolls as a ball; a wall staggers it), blade whirl, vent, overdrive; **guards** when you draw a bow or shoot: frontal damage cut; a heavy blow (9+) breaks the guard into a stagger (1.4x damage taken) |
| `spider_queen` | miniboss | 240 | bite, double bite, pounce (leads the landing), birth (Dwarven Spiders, at most 5), weld (mends a worker or herself), crown pulse (buffs workers), forge drop (fire), rear slam, skitter back |
| `steam_ballista` | miniboss | 190 | anchors to fire; aim (the sight drifts onto you, turning at most 5° a tick) then fire (a pinning bolt: slowness, pierce) and reload; scatter, sweep, kick; 3 hits in 2 s while anchored make it vent; keeps 8-18 blocks away |
| `arbiter` | miniboss | 260 | lance thrusts left and right (re-aim, often chain), lance charge (locked direction; a wall stuns it), steam breath (weakness), smash, whirl, vent fog (invisible, blinds you), overpressure (deal 16 in the window to stun it, else it bursts); stunned takes 1.5x |
| `brass_roller` | enemy (defender) | 16 / 56 / 124 by size | ram, bounce, spin (size 2+); with a Ballista or Sphere Prime near it rolls between you and the shooter and **becomes a wall**: plants its feet, swings its wheels forward, frontal projectiles do 5%, melee half; shoves; a big one splits into two smaller ones |

Render scale: Ballista 1.3, Arbiter 0.68, Roller 0.35 + 0.3 x size (the geo is never scaled: docs/MOB_ART.md).

### In the Delve

- Minibosses (`tools/make_encounters.py`): `dwemer_sphere_prime`, `dwemer_spider_queen`, `dwemer_steam_ballista`, `dwemer_arbiter`, with a light
  kit on top (`every=160`) so their own fights lead. With the Automaton and the Spider Guardian the Ruin has six.
- The Brass Roller is a Ruin family (`themes.json`, role defender, cost 2).

### Animations

Each mob has its base Mebahel animations plus ours (`tools/dwemer_anims.py`): Roller 14, Sphere Prime 22, Spider Queen 16, Ballista 18,
Arbiter 20. The Spider Guardian's own `attack` names bones its model lacks (Mebahel's file); harmless.

### Not done

The cut regular enemies (gyro copter with a laser, hound, sentry, bellows, arc walker) were rejected as too plain. Redo them one at a time,
kit-bashed from the Mebahel parts, by docs/MOB_ART.md. Done in wave 3 (docs/delve/MOBS.md): the bellows (Dwarven Bellows) and the arc walker
(Arc Spider, two to a line), with the Coffer Mimic, Crucible Guardian and Pressure Junction; the gyro copter, hound and sentry remain.
