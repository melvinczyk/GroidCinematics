# Groid Delve Rooms: Rebuild Log

Nov 2, 2026 · @leaf

## Summary

The memory delve's rooms are being rebuilt by hand after the first generated set was rejected as too big, too empty and badly textured. Eight room sets are now wired into `themes.json`: the **Toxic Caves**, the **Ancient Keep** (Archaion), the **Labyrinth** (Asterion), the **Cursed Tomb**, and, new on 2 Nov, the **Copper Works**, the **Frozen Prison**, the **Stone Labyrinth** and the **Magnetic Caves**. Every set has a boss room, at least three miniboss arenas, trap rooms and vertical rooms, and every hand-built room passes the walk check. Only the Toxic Caves has been played in game.

Round 5 (3 Nov, 0.162.0): 36 more hand-built rooms in the Keep, the Labyrinth and the Toxic Caves, a stricter walk check (no climb may need a
jump; the top step is flush), themes gated on the mods they are built of, and every finding written up for the next builder in
`docs/delve/REFERENCES.md`. Next: the Copper Works, Frozen Prison, Tomb, Stone Labyrinth and Magnetic Caves (10+ rooms each, and their older
rooms rechecked), then three new sets: Infernal Sanctum, Soul Sanctum, Salt Shrine.

## Timeline

Newest first (2 Nov unless marked).

| Step | What happened |
| --- | --- |
| 3 Nov: 0.162.0 merged | Keep (13), Labyrinth (12), Toxic (11) rooms; docs/delve/REFERENCES.md; render tools in tools/ |
| 3 Nov: walk model counts half blocks | Slabs stand half a block lower, a stair is a run of half steps, acid is swum; cave slopes: slab for one rise, stairs for a run |
| 3 Nov: stair rule | Your rule: the top step is a stair flush with the floor; the check fails hops and prints where (`HOPS`, `tools/room_hops.py`) |
| 3 Nov: props with intent | Your rule: no random blocks; the Keep's ore scatter and the Toxic drum racks made orderly |
| 3 Nov: themes `requires` | A set built of a mod's blocks is skipped without that mod (`DelveData`) |
| 3 Nov: new sets chosen | Infernal Sanctum, Soul Sanctum (Nether Expansion's sanctum), Salt Shrine (Galosphere) |
| 3 Nov: references re-studied | WDA asylum, mines, foundry; Archaion library and tram; Asterion catacombs; Alex's Caves ruins; Nether Expansion sanctum; Galosphere shrine |
| Four new sets wired in | Copper Works (19 rooms) and Frozen Prison (19) built by hand; Stone Labyrinth (17) and Magnetic Caves (20, 11 new) finished and wired |
| Keep and Toxic filled out | Keep: 3 miniboss arenas, 2 trap rooms, 2 vertical rooms; Toxic: Sinkhole, Mine Shaft (vertical), Flame Gallery (trap) |
| Labyrinth rebuilt by hand | 8 new rooms and 2 passages in Asterion's own style; Asterion's 12 ported rooms kept |
| Ancient Keep rebuilt by hand | 9 rooms and 2 passages in Archaion's language |
| Toxic Caves darkened | All lanterns removed; toxic waste spills added to every room (your request) |
| Passages added | Corridors and tunnels between rooms, not counted as rooms |
| Toxic Caves built by hand | 10 rooms (incl. entrance, guardian, boss) and 3 tunnels; whole floors played in the dev client |
| Structure tool installed | WebitroHQ minecraft-structure MCP, real-texture renders |
| Reference research | 8 mods studied, measured, rendered and sectioned |
| First-pass rooms rejected | Generated rooms: too big, empty, square, high ceilings, poor texturing |
| First-pass rooms generated | Keep, Labyrinth and a first Toxic set from code generators |
| Stellaria removed | Zregos, Einfarbig and all their code, assets and sounds |
| Room variants and boss rooms | `variants` and `boss_room` added to the dungeon config |
| 0.159.3 released | The world-tick crash fixed for real (DogTrackingMixin reads its field by reflection) |
| 0.159.2 released | Mixin audit; missing armour textures fixed; mixin config clean-up |
| 0.159.1 released | First (wrong) fix for the world-tick crash |

## Mods studied

Eight mods were opened, rendered and sectioned from inside. Only Asterion (permission) and Archaion are ported; the rest are references, and new rooms are made in their manner.

| Mod | Licence | What it taught |
| --- | --- | --- |
| Archaion (keep) | ported, NOTICE | Pillars every 2 to 3 blocks with chiseled caps and soul lamps; galleries round sunken floors behind alternating parapets; dark oak joinery (posts with stair brackets); stored goods; sculk creep |
| Asterion | ported with permission | Dark mazesteel frames with red ancient-brick infill; two storeys with lofts behind bars; bones, barrels, gold; Greek fire; vines and moss |
| When Dungeons Arise | All Rights Reserved | Rooms 15 to 17 wide joined by 7x7 passages; timber frames with stone infill; worn floors with dirt patches; broken stepped wall tops; dense clutter. Its mining system is the cave reference: plank decks on pillars over a raw stone hollow |
| dungeons2 | GPL-3.0 | Small rooms (5x5 to 17x21) joined by corridors; random content placed at markers |
| Lost Architects | All Rights Reserved | Densest reference: sunken atrium with railings, carpet runner, rooms off it, log posts at corners, about 240 block kinds |
| Trials (Jusey1) | MIT | Compact 15x15 chambers, thick walls with built-in ledges, copper bands, one centrepiece per room |
| EEEAB's Mobs (coreforge) | LGPL-3.0 | Forge hall under copper pipe arcs, grate catwalks above, dungeon-brick corridors with copper strips |
| Alex's Caves (toxic ruins) | LGPL | Small ruined pre-war buildings in radrock: stone and smooth-stone bricks, oxidised copper windows, rusted roofs, rusty scaffolding and rebar, waste drums. No hazmat stripes |

WDA and Lost Architects stay design references only (All Rights Reserved), and dungeons2's GPL does not fit an All Rights Reserved mod.

## What the measurements showed

The first-pass rooms had ceilings about twice as high, a tenth of the decoration and one block for half of every room, against every reference.

| Set | Ceiling over floor (blocks) | Decor per floor block | Block kinds a room | Commonest block |
| --- | --- | --- | --- | --- |
| Archaion keep | 6 to 9 | 0.6 to 3.9 | 22 to 59 | 35 to 60% |
| When Dungeons Arise rooms | 3 to 8 | 1 to 4 | 20 to 66 | 13 to 43% |
| Lost Architects | 6 | 1.6 to 1.9 | about 240 per building | 15 to 26% |
| Trials chambers | 5 (11 in tall ones) | low, one centrepiece | 13 to 21 | 50 to 60% |
| Alex's Caves toxic ruins | 3 to 7 | 0.7 to 1.0 | 18 to 27 | 26 to 31% |
| First-pass rooms (rejected) | 11 to 15 | 0.06 to 0.5 | 22 to 29 | 52 to 64% |

Room sizes in the references: mostly 7 to 23 wide; anything bigger is a set piece (Archaion's library tower, an arena).

## Tools

Two viewers did most of the work: real-texture renders for the inside of a room, and in-game shots for how it actually looks lit.

| Tool | Where | What it does |
| --- | --- | --- |
| minecraft-structure MCP (WebitroHQ) | `~/Developer/tools/minecraft-structure-mcp`, registered in `~/.claude.json` | Renders structure files with the game's own textures (plus our mod, Alex's Caves and the reference mods). Its tools load after a session restart; used meanwhile as a Python library |
| Sectioned renders (`look.py`) | scratch script on the MCP library | Crops a box, strips the two near walls (dollhouse view), cuts above a height, draws floor plans, zooms in |
| `tools/room_check.py` | repo | Reports a room's levels, openness, palette, spawns and events, walks it from its doorways, prints a map of what is unreached |
| Walk check (`delve_kit.check`) | repo | Every room must pass before it is written: all doorways reached, nearly all floor reached, no big flat field, two levels or more |
| `-Pautoshot=refrooms` | dev client (`RefShots`) | Places any structure file in a flat world and shoots it from its doorways; `-Preflit` for its own light |
| `-Pautoshot=delve -Pdelvetheme=<set>` | dev client | Builds whole delve floors of a set and logs their layout |
| Metrics script | scratch | Ceiling height, decor density, block kinds and openness for any structure, to compare against references |

## Methods

&#91;embedded content: how each room is made · 7 steps, 1 loop\]

- **Study inside, not outside:** every reference is cropped, its near walls stripped and its ceiling cut away, then read layer by layer and zoomed into its joinery.
- **Draw by hand:** a cave is a drawn map of floor heights and head room; every ruin, prop, trap and light is placed at chosen coordinates. No generators.
- **Walk check:** walk, step up one block or a stair, drop, climb ladders or scaffolding, jump one gap and nothing more; doorways must all connect.
- **Look twice:** real-texture cutaways first, then in-game shots from the doorways in the room's own light.

## Code changes

The dungeon code gained passages, room variants and per-set boss rooms; the room tools were rewritten around hand-built rooms.

| Area | Files | Change |
| --- | --- | --- |
| Passages | `Layout`, `Plan`, `RoomKind`, `Floor`, `Delve` | New room kind PASSAGE: placed between rooms, never fought in, not counted in a floor's size; a passage's far end always gets a room |
| Room variants | `Theme`, `DelveData`, `Floor` | A room may list other templates of itself (same size and doorways), one drawn each time it is placed; mismatches are skipped with a warning. Archaion's own `_x` rooms are now variants |
| Boss rooms | `Theme`, `DelveData`, `Floor`, `Delve` | `boss_room` in `themes.json`: the last floor ends there instead of in the guardian room |
| Stellaria | `added/stellaria` (removed) | Zregos and Einfarbig gone with their assets, sounds and lang |
| Dev tools | `RefShots`, `AutoShot`, `build.gradle` | `-Pautoshot=refrooms`, `-Prefrooms`, `-Preflit`; `keeprooms` takes `id#n` for variants |
| Room kit | `tools/delve_kit.py` | Room builder, walk check, spawn spots, ladders for ported lofts, variant check |
| Room makers | `tools/make_toxic_rooms.py`, `make_keep_rooms.py`, `make_asterion_rooms.py` | Rewritten: each room hand-placed, then checked |
| Room viewer | `tools/room_check.py` | Walk modelling (stairs, slabs, half-block headroom, acid), floor maps |

## Room sets as built

Four sets, each with its own entrance, guardian (end of every floor), boss room (end of the last floor) and passages.

| Set | Entrance | Rooms | Guardian | Boss room | Passages | State |
| --- | --- | --- | --- | --- | --- | --- |
| Toxic Caves | Cave Mouth | Seep, Drum Cache, Sulfur Grotto, Collapsed Street, Acid Crossing, Reactor Pit, Bunker | Containment Cavern | Meltdown Cavern (orb tier's memory boss) | Tunnel, Tunnel Bend, Tunnel Rise | Wired in, played in game; no lanterns, waste spills in every room |
| Ancient Keep | Archaion's arena hall | Scriptorium, Cell Row, Ore Store, Sentinel Hall, Armoury, Pump Room, Smithy, Sculk Vault, plus Archaion's own 12 | Sentinel Forge | Archaion's arena (Last of Deepslate) | Keep Corridor, Keep Stair | Wired in; built and checked |
| Labyrinth | Gate Hall | Bone Store, Counting House, Bull Stalls, Lamenters' Crypt, Fire Works, plus Asterion's 12 ported rooms | Threshing Floor | Bull Gate (Asterion's Minotaur in its own arena) | Maze Corridor, Maze Stair | Wired in; built and checked |
| Copper Works | Gatehouse | Hammer Floor, Slag Run, Winding Pit (minibosses); Assay Line, Press Floor, Quench Floor (traps); Boiler Stack, Lift Shaft (vertical); Pattern Store, Pipe Gallery, Smelter Row, Cistern, Strongroom | Crucible | Heart Engine (EEEAB's Immortal) | Duct, Ramp, Junction | Wired in; built and checked, not yet played |
| Frozen Prison | Glacier Gate | Question Room, Frozen Cistern, Crevasse (minibosses); Powder Walk, Axe Hall, Icicle Gallery (traps); Cell Tower, Ice Chimney (vertical); Cell Block, Mess Hall, Stocks Yard, Frost Armoury, Evidence Vault | Warden's Hall | Frozen Chapel (Maledictus) | Frozen Corridor, Ice Stair, Cell Bend | Wired in; built and checked, not yet played |
| Stone Labyrinth | Gate Hall | Hollow Chamber, Skeleton Bridge, Sunken Court (minibosses); Spike Checker, Barrel Store (traps); Spiral Tower, Ore Deposit (vertical); Six Pillars, Prison Cell, Vault, Moss Shrine | Pillar Sanctum | Throne of Duality (Fairkeeper Ouros) | Rack Corridor, Stone Stair, Stone Bend | Wired in; not yet played |
| Magnetic Caves | Works Gate | Polarity Span, Lodestone Pit, Coil Dais (minibosses); Tesla Gallery, Sorting Floor, Shock Terraces (traps); Spire Shaft, Lift Works, Drift Isles (vertical); Swarf Drifts, Magnet House, Iron Seam, Pylon Yard, Keeper's Hut | Field Ring | Magnet Foundry (memory boss) | Gallery Drift, Rail Stair, Tunnel Junction | Wired in; not yet played |
| Cursed Tomb | Dig Site | Hypostyle, Sarcophagus Hall, Canopic Store, Sand Court, Shaft Tomb, Well of Souls, Dart Gallery, False Floor, Embalming House, Sinking Gallery, Treasury, Scarab Pit, Obelisk Court, Sunken Barque, Jackal Shrine | Hall of Judgement | Royal Burial (Cataclysm's Ancient Remnant) | Tomb Corridor, Tomb Stair, Tomb Bend | Wired in; built and checked, not yet played |

Rooms run from 11 wide to 37 across (and up to 36 tall); there is no size limit (docs/DELVE_ROOMS.md), and every one passes the walk check.

## Your feedback and decisions

The direction is set by these, in the order you gave them.

1. Remove Stellaria and its two bosses: done.
2. The first rooms were too big, empty, square, high-ceilinged and badly textured; the barracks was tasteless; nothing was researched. Stop and study every reference first.
3. Look inside structures, not at their outsides: section them, zoom, strip layers.
4. Rooms are hand-authored, not generated.
5. Make new rooms in the manner of Trials, EEEAB's coreforge and Alex's Caves' ruins rather than porting them.
6. Add passages between rooms.
7. The Toxic dungeon is toxic caves with ruins inside, shaped like caves. No boss fixed for it yet: the orb tier's memory boss.
8. Labyrinth rooms are modelled in Asterion's own style.
9. The Seep was the right direction: build more.
10. The toxic caves must feel dark: no lanterns, more toxic waste.
11. Give the Keep and Labyrinth rooms the same treatment: research, then hand-craft each in its own style.
12. (3 Nov) 10+ more rooms for every set, more variety, more verticality and flow, rooms built for movement and combat; no size limit
    (bigger battle rooms too); every set keeps a boss room, three miniboss rooms, traps and verticals.
13. (3 Nov) More decoration from any pack mod, as optional dependencies that never crash; new sets of your choosing: Infernal Sanctum, Soul
    Sanctum (port Nether Expansion's sanctum and build more like it), Salt Shrine.
14. (3 Nov) Do the sets one after another in this session, not with parallel agents.
15. (3 Nov) Place every block with intent: no random grindstones, ores or other scatter.
16. (3 Nov) Stairs: the top level needs a stair too, so players get onto the next level smoothly.
17. (3 Nov) Write everything found (reference structures, details) into the docs for other agents, and merge and push.

## Open items

- [x] Wire the Keep and Labyrinth rooms and passages into `themes.json`
- [x] Build the Cursed Tomb and wire it into `themes.json`
- [ ] Play a floor of the Tomb, Copper Works, Frozen Prison, Stone Labyrinth and Magnetic Caves in game and review the shots
- [ ] Hand-dress second and third variants of the remaining rooms (the Tomb is the first set where nearly every room has a `_b`)
- [x] Re-record the literals test snapshot, build, bump `mod_version`, merge into master and tag (0.162.0)
- [ ] Round 5 for the Copper Works, Frozen Prison, Tomb, Stone Labyrinth, Magnetic Caves (docs/delve/REFERENCES.md has the plan)
- [ ] Build the Infernal Sanctum, Soul Sanctum and Salt Shrine sets
- [ ] Restart a session so the structure tool's own commands load
- [ ] Decide a fixed boss for the Toxic Caves, or keep the memory boss
- [x] Rooms after Trials and EEEAB's coreforge, in a set of their own (the Copper Works)
- [x] Every set: a boss room, three miniboss arenas, trap rooms and vertical rooms
- [ ] `_b` variants for the Keep's and Toxic Caves' older rooms
