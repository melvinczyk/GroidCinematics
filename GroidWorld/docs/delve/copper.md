# The Copper Works (delve room set `copper`): hand-off

State: in progress (building rooms). Maker: `tools/make_copper_rooms.py`; rooms go to
`src/main/resources/data/groidcinematics/structures/copper/delve/`. Not yet in `themes.json` (the lead wires it in).

## Idea and palette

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

## References studied (all under `$SP/refs/`, renders in `$SP/copper/study/`)

| Reference | File(s) | What it taught |
|---|---|---|
| Trials (Jusey1, MIT) | `trials/.../chambers/chamber_pillar.nbt`, `chamber_lavapit`, `central_chamber` | 15x15 chambers, 8 or 14 high; tuff-brick walls with a copper band at floor level and another at the ledge line; ledges 1-3 deep built into the walls at +6; grate catwalks crossing the room in an X at ledge height; floors of oxidised copper with fresh-copper squares round each spawner; sunken 3x3 copper pits; chiseled-tuff bulbs in the walls at mid height; 11-21 block kinds, one centrepiece |
| EEEAB coreforge (LGPL-3.0) | `eeeab/.../coreforge_ruins2.nbt`, `coreforge_ruins3.nbt` | Forge room: a sunken floor with a dais in the middle (lava core under a copper cross, lightning rods sticking up, copper pillars at its corners), a ring catwalk of iron grate 6 up on dungeon-brick posts round it; wall bays of copper blocks and polished boundary stone with lightning-rod pipes; dungeon brick + polished boundary bricks + rough boundary bricks; ochre froglight bands; sliding doors 3x3 (parts left/center/right x y_offset 0-2, a block entity each) |
| WDA foundry (ARR, reference only) | `wda/.../foundry/foundry_corridor_crossing_4.nbt`, `foundry_passage_5_straight_debris`, `foundry_passage_6_stairway` | Terracotta floors bordered in nether brick, stone-brick posts, hanging crucibles, lava channels under a stair; passages 13x13 with debris heaps and a lowered side trough |
| WDA mechanical nest (ARR) | `wda/.../mechanical_nest/mechanical_nest_crossing_8.nbt` | An octagonal hall of copper: fresh copper low, oxidised copper high (the roof), copper machines as cover; 57 block kinds, 1.46 decor per floor block |
| Cataclysm ancient factory (L_Ender's Cataclysm) | `cataclysm/.../ancient_factory3.nbt`, `ancient_factory4.nbt` | Deepslate bricks; tall stone-pillar machine posts with iron-bar shafts between them; copper machinery clusters (exposed/weathered copper with lightning rods); copper beams spanning post tops; sunken square floor insets bordered in polished deepslate; a trench walk |
| Ancient Forgemastery | `forgemastery/.../ironbound_gauntlet.nbt`, `remnant_temple/reliquary/naves/center.nbt` | A stepped square plinth (terraces of polished andesite on basalt rubble), a ring of basalt posts with iron-bar rails, a slab crown; cluster pillars (four basalt shafts, a stone-brick cap) over a floor of inlaid geometric bands |

## Rooms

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

## Rebuild and view

```
cd GroidWorld && python3 tools/make_copper_rooms.py [room ...]
SP=<scratchpad>; source $SP/kit/env.sh
$PY -I $SP/kit/look.py OUT.png src/main/resources/data/groidcinematics/structures/copper/delve/<room>.nbt --views se,nw --doll 2 --cut 4,8
$PY -I $SP/kit/metrics.py tools <room>.nbt
python3 tools/room_check.py <room>.nbt --plan
```
In game: `./gradlew runClient -Pautoshot=keeprooms -Pkeeprooms=<id,...> -Pdelvetheme=copper` once the set is in `themes.json`.

## themes.json fragment

Wired into `themes.json` as theme `copper` (19 rooms): start `gatehouse`, guardian `crucible`, boss room `heart_engine`, boss `eeeabsmobs:immortal`. Mobs: `eeeabsmobs:immortal_skeleton` (melee), `eeeabsmobs:immortal_warrior` (melee), `eeeabsmobs:immortal_archer` (ranged), `ancient_forgemastery:wardling` (skirmisher), `eeeabsmobs:immortal_shaman` (support), `cataclysm:the_watcher` (flyer), `eeeabsmobs:immortal_knight` (brute), `eeeabsmobs:immortal_golem` (brute), `cataclysm:the_prowler` (brute).

## Open items

- Play a floor in game (`-Pautoshot=delve -Pdelvetheme=copper`) and review the shots in the rooms' own light.
- `_b` variants for the guardian and boss rooms.
- EEEAB's sliding door renders only through its block entity: it is used shut, set into walls as decoration (as the coreforge does).

## Ports

None so far (all rooms hand-built).

## More rooms (0.161.0), `tools/make_copper_more.py`

Foundry Hall (31x14x27, a big fight: a lava channel with grated bridges, a casting platform, side galleries), Crane Shaft (19x34x19, vertical: a lava
ladle on chains), Foreman's Office (13x10x17, small and dense), Steam Gallery (trap: a grate deck over lava, crumbling patches, fire-charge dispensers)
and Gear Hall (25x14x25: a great flat gear in a sunken pit, corner towers). Each has a `_b` variant.

## Built round the Trials Chambers (4 Nov 2026, 0.167.0)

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
