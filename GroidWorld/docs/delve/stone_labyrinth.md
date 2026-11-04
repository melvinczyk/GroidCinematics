# The Stone Labyrinth (delve room set, hand-off)

Theme id `stone_labyrinth`, rooms in `src/main/resources/data/groidcinematics/structures/stone_labyrinth/delve/`, made by
`tools/make_stone_labyrinth_rooms.py` (run from `GroidWorld/`). After Dungeon Now Loading's (DNL) labyrinth and Temple of Duality; DNL is CC0,
so its rooms are ported freely.

## Idea and palette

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

## References studied (render kit: `$SP/kit/look.py`, sections `$SP/kit/sect.py`)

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

## Rebuild and view

```
cd GroidWorld && python3 tools/make_stone_labyrinth_rooms.py [room ...] [--draft DIR]
source $SP/kit/env.sh
$PY -I $SP/kit/look.py OUT.png ROOM.nbt --views se,nw --doll 2 --cut Y
python3 tools/room_check.py ROOM.nbt --plan
```
($SP = the session scratchpad; the kit is described in the theme agents' brief.) Final renders: `$SP/final/stone_labyrinth/`.

## Ports (DNL, CC0)

Port = load the DNL template, crop a box, apply DNL's own `generic_degradation` processor deterministically (seeded), drop the red-wool mass to
stone, turn its connector jigsaws into ours (3 wide in the floor, frame filled), its `dungeon_director` spawn nodes and spawners into spawn
markers, its decor-slot jigsaws into their final state or a decor piece placed by hand, then re-dress and check.

## Roster (status: planned / built / checked / rendered)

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

## themes.json fragment

Wired into `themes.json` as theme `stone_labyrinth` (17 rooms): start `gate_hall`, guardian `pillar_sanctum`, boss room `duality_throne`, boss `dungeonnowloading:fairkeeper_ouros`. Mobs: `minecraft:zombie` (melee), `minecraft:skeleton` (ranged), `dungeonnowloading:hollow` (melee), `dungeonnowloading:scuttle` (skirmisher), `dungeonnowloading:whimper` (flyer), `dungeonnowloading:ballista_golem` (ranged), `dungeonnowloading:spawner_carrier` (brute), `dungeonnowloading:garhold` (brute).

## Open items

- Build the roster; render every room; write the fragment.

## More rooms (0.161.0), `tools/make_stone_more.py`

Great Nave (35x16x31, a big fight), Labyrinth Well (15x36x15, vertical, coiled core), Spike Trenches (trap: three spiked trenches, bridges, arrow
dispensers) and Catacomb Maze (27x9x27: two rings of winding walls round a dais). Each has a `_b` variant.

## Expansion (0.166.0), `tools/make_stone_expanse.py`

Large rooms, landmarks, ports from the reference mods and a second boss arena (`boss_arena_b`, a variant of the boss room): the audit, the roster and the
ports are in [EXPANSION.md](EXPANSION.md).
