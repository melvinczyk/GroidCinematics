# The Ancient Keep (theme `archaion`): hand-off

Extending the existing Keep set: 3 miniboss arenas, 3 trap rooms, 2 vertical rooms, 2 passages, `_b` variants of existing hand-built rooms.
Script: `tools/make_keep_rooms.py` (writes `src/main/resources/data/groidcinematics/structures/archaion/delve/`). Archaion's own ported rooms:
`structures/archaion/ancient_keep` (untouched).

## Language and palette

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

## References studied (renders in the scratchpad `work/archaion/ref/`)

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

## Roster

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

## How to rebuild and view

```
cd GroidWorld && python3 tools/make_keep_rooms.py [room ...]      # writes the room(s) and their _b variants, walk check on each
SP=<scratchpad>; source $SP/kit/env.sh
$PY -I $SP/kit/look.py out.png <room.nbt> --views se,nw --doll 2 --cut <y>     # real-texture cutaway
$PY -I $SP/kit/metrics.py tools <room.nbt>                                     # head room, decor/floor, kinds, levels
python3 tools/room_check.py <room.nbt> --plan                                  # walk map
```
Existing rooms' v0 output must stay byte-identical (compare with a copy taken before editing).

## themes.json additions (not yet applied)

None yet.

## Open items / next steps

- Build and check every new room, then the `_b` variants, then render all to the scratchpad `final/archaion/`.

## More rooms (0.161.0), `tools/make_keep_more.py`

Reliquary Hall (35x16x31, a big fight), Well Shaft (15x36x15, vertical, a pool at its foot), Pendulum Hall (trap: spike plates, fire bursts, dart slits)
and Sculk Garden (29x14x27: terraced mounds with catalysts and shriekers). Each has a `_b` variant.
