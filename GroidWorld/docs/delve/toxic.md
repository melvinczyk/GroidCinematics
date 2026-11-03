# The Toxic Caves (delve set `toxic`): hand-off

Maker: `tools/make_toxic_rooms.py` (run from `GroidWorld/`), writing `src/main/resources/data/groidcinematics/structures/toxic/delve/<room>.nbt`.
Theme entry: `toxic` in `src/main/resources/data/groidcinematics/memory/delve/themes.json`.

## Language and palette

- Dark radrock caves shaped like caves (a drawn map of floor heights per room, head room carved over it, stepped by `step_check`), with ruined
  pre-war buildings standing in them. The Seep is the model the user liked: build more like it.
- **No lanterns, no radon lamps.** Light only from acid, uranium (`radrock_uranium_ore` set in walls, `uranium_rod`), unrefined waste. The main
  loop does not call `vault_lights`.
- **Toxic waste spilled in every room**: `WASTE` (variant 0) and `WASTE_V` (variants) list each room's spills `(x, z, radius)`, laid by `spill()`.
- Ruins: stone bricks / cracked (`WALLS` mix), smooth-stone corner piers, oxidised copper windows, rusted scrap-metal plate roofs with holes,
  rusty rebar from broken wall tops, rusty scaffolding frames and gantries; cinder block (`CINDER` mix with tuff, andesite) for concrete works.
  Props: waste drums, metal and rusty barrels, sulfur buds and clusters, geothermal vents, lightning-rod pipes. No hazmat stripes.

## References studied (render kit, `$SP/refs/...`)

| file | what it taught |
|---|---|
| alexscaves `toxic_ruins_0..11.nbt` | 8x8 to 16x16 ruins, 3-9 high, 0.3-0.7 decor/floor, 12-27 kinds. 9/10: a house with 2-wide smooth-stone piers, full-height oxidised copper window panels, a scaffold frame arching over the front, a roof of rusty scrap with grey scrap patches. 11: a block of broken stone-brick towers (3 wide, 5-12 high) with cinder walls, L-shaped scaffold gantries bridging tower tops at 8-9, acid in its basements. 7: a quonset hut of rusty scrap ribs half buried. 2: a radrock chimney with vents. |
| alexscaves `underground_cabin_0..3.nbt` | 3: a cabin on a rock outcrop with a plank stair-walkway wrapping the rock on fence posts down to the floor: timber decks on posts for the mine shaft. |
| wda `scorched_mines/*` | 9 wide x 6 high corridors with corbel arches every 4-5; 9x9 crossings; a 24x26 domed hub round a central climbing column; a stairway under a deck on basalt posts. |
| cataclysm `ancient_factory*.nbt` | 35x32 factory: gantry lattices of walls/pillars at 4-5 up on posts every 4, machine columns, an overhead crane with a chain hook, sunken channels along the edges, catwalks at a second level. |

## Rooms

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

## Rebuild and view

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

## themes.json additions so far

All four are wired into the `toxic` theme:

```json
{"id": "cooling_tower", "template": "groidcinematics:toxic/delve/cooling_tower", "weight": 8, "max": 1, "kinds": ["combat", "elite"]},
{"id": "subway_platform", "template": "groidcinematics:toxic/delve/subway_platform", "weight": 8, "max": 1, "kinds": ["combat", "elite"]},
{"id": "sump", "template": "groidcinematics:toxic/delve/sump", "weight": 9, "max": 1, "kinds": ["combat", "ambush"]},
{"id": "rotten_floor", "template": "groidcinematics:toxic/delve/rotten_floor", "weight": 9, "max": 1, "kinds": ["combat"]}
```

## Open items

- `flame_gallery`, `sinkhole`, `mine_shaft` and `tunnel_fork` are still to build.
