# Reference pieces

**Not kept in the repo since 0.241.0** (62 MB of other mods' structure files; this folder is in `.gitignore`). The tools that read them
(`port_reference.py`, `make_cave_ports.py`, `make_mebahel_rooms.py`, `port_flow.py`, `frozen_models.py`) need the pieces copied back here first,
from the jars named below, under the paths the table gives. The rooms they made are shipped and are edited with the room tools; the pieces are
only needed to port a new one.

Structure pieces copied from the reference dungeon mods, read by `tools/port_reference.py` and `tools/make_ported_rooms.py` (and, for
`trials/`, `tools/make_copper_trials.py`). Used with the owner's permission in a private mod (2026-11-04). Only the pieces a port reads are
here, under their names inside the jar; never run anything from a jar.

| folder | mod | jar | inside the jar |
|---|---|---|---|
| `wda/` | When Dungeons Arise 2.1.58 | `DungeonsArise-1.20.x-2.1.58-release.jar` | `data/dungeons_arise/structures/foundry/`, `scorched_mines/`, `plague_asylum/` |
| `de/` | Dungeons Enhanced 5.4.3 | `dungeons_enhanced-1.20.1-5.4.3.jar` | `data/dungeons_enhanced/structures/<folder>/<name>.nbt` as `<folder>__<name>.nbt` |
| `epic/` | Epic Structures: Dungeons 1.2.5 | `epic-structures-dungeons-1.2.5.jar` | `data/epic/structure/epic_dungeon/rooms/room<N>` as `room<N>`; `ice_dungeon/large_ice_rooms/large_ice_room<N>` as `ice_room<N>`; `.../medium_ice_rooms/` as `medium_ice_room<N>`; `sand_dungeon/large_sand_rooms/large_sand_room<N>` as `sand_room<N>`; `.../medium_sand_rooms/` as `medium_sand_room<N>`; `plains_dungeon/medium_plains_rooms/medium_plains_room<N>` as `plains_room<N>` |
| `wrd/` | Wesley's Roguelike Dungeons 2.3.6 | `Wesley's Roguelike Dungeons 1.20.1-2.3.6.jar` | `data/wrd/structures/<family>_south_<piece>.nbt` |
| `epicd/` | Epic Dungeons 0.1.04 | `Epic Dungeons-0.1.04-Forge-1.19-1.20.1.jar` | `data/overhauledstructures/structures/` under the same path |
| `trials/` | Trials (Jusey1, MIT) | `Trials-Final.jar` | `data/trials/structures/` (see `trials/README.md`) |

The jars are in the test instance (`~/curseforge/minecraft/Instances/Test modpack/mods/`). `docs/delve/REFERENCES.md` lists every mod's
structure library and what each piece is good for.

Also here (2026-11-11, the Mebahel sets and every set's huge cave rooms): `mebahel_dw/`, `mebahel_dr/`, `mebahel_es/` (Mebahel, CC0), `antarchy/`, `cftd/`, `eai/`, `la/`,
`morebosses/`, `thunder/`, `travel/`: read by `tools/make_mebahel_rooms.py` and `tools/make_cave_ports.py`; which piece became which room is in `docs/delve/MEBAHEL.md`.

`cataclysm/` (2026-11-13, the Frozen Prison wave, `tools/frozen_models.py`): L_Ender's Cataclysm 3.31 textures used as painted sources for the
Frostbound Prisoner and the Cellmaster: `frosted_stone_bricks.png`, its frost cap cut out as `frost_hem.png` (brick behind the drips made
see-through), `black_steel_block.png`, `strange_key.png` (first frame), `chain_of_soul_binding.png`. Credited in `docs/THIRD_PARTY.md`.
