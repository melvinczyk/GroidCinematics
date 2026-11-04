# The Frozen Prison (delve theme `frozen`): hand-off

Status: research done, building rooms. Maker: `tools/make_frozen_rooms.py` (from `GroidWorld/`), writing
`src/main/resources/data/groidcinematics/structures/frozen/delve/<room>.nbt`. Not yet in `themes.json` (fragment below).

## The idea

An ice-locked prison-fortress under a glacier: cell blocks stacked two high behind black-steel fronts, a warden's hall, interrogation
rooms, a flooded and frozen cistern, collapsed galleries where the glacier broke in (packed and blue ice and drifted snow pushing
through the masonry), chains and shackles everywhere. Light is low and cold: soul lanterns on chains, soul campfires caged in black
steel, soul candles; no warm light.

## Palette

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

## References studied (render kit: `$SP/kit/look.py`, sections and plans)

| Reference | Path (under `$SP/refs`) | What it taught |
|---|---|---|
| Cataclysm Frosted Prison | `cataclysm/data/cataclysm/structures/frosted_prison_{bottom,mid,upper,top}_*.nbt` (48^3 pieces) | Main reference. Stone mass with stone-brick faces, frosted bricks patched in (about 1 in 7). Cells about 4x4 inside, 4 high, stacked two storeys with a slab floor between, fronted by stone-pillar posts with black-steel fence infill. Stone-tile floors with polished-andesite checker and borders. Clustered stone pillars rising through storeys with chiseled pillar beams laid sideways every 5-6 blocks. Soul campfires in black-steel fence cages as braziers; soul lanterns hung on chains under a black-steel fence cradle. Snow drifts stepped up against walls, snow layers on ledges, icicles both ways at eaves and ceilings. Open courts under an iron-bar pergola. Draugr heads and Aptrgangr: its mobs. |
| Legendary Monsters Frostbitten Temple | `lm/data/legendary_monsters/structures/frostbitten_temple.nbt` (45x39x45) | An arena of snow floor with blue/packed ice dappled into it at ragged edges; ruined calcite/diorite/tuff walls broken in steps; a central dais; an ice spire as the centrepiece. |
| BFB Yeti arena | `bfb/data/block_factorys_bosses/structures/yeti_arena.nbt` (15x8x15) | Only ice: a ring of ice/packed/blue ice with a raised ice boss block: mixing the three ices by weight reads as a glacier. |
| Aquamirae pirate shelter | `aquamirae/data/aquamirae/structures/pirate_shelter/main.nbt` (48^3) | A cavity carved in blue ice; snow piled in stepped drifts on its floor; a spruce deck on log posts built into the cavity: timber against ice reads well. |
| Archaion keep (joinery) | `archaion/data/archaion/structure/ancient_keep/sentinel_barracks.nbt` | Bunk alcoves in a two-level gallery along one wall; runner lines in the floor; pillars in a close rhythm. |

## Room roster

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

## Rebuild and view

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

## themes.json fragment

Wired into `themes.json` as theme `frozen` (19 rooms): start `glacier_gate`, guardian `warden_hall`, boss room `frozen_chapel`, boss `cataclysm:maledictus`. Mobs: `cataclysm:draugr` (melee), `minecraft:stray` (ranged), `cataclysm:elite_draugr` (ranged), `cataclysm:royal_draugr` (melee), `minecraft:vex` (flyer), `cataclysm:aptrgangr` (brute), `legendary_monsters:frostbitten_golem` (brute).

## Open items

- Play a floor in game (`-Pautoshot=delve -Pdelvetheme=frozen`).
- Legendary Monsters' swinging axe (Axe Hall) is placed as a block under a beam: check in game that it hangs and swings as expected.
- In game: check powder snow pits read as traps in the room's own light; check `crumble` over the cistern ice.

## Ports

None so far (all rooms hand-built in the Frosted Prison's manner; Cataclysm is All Rights Reserved-style licensing, used as a
reference only).

## More rooms (0.161.0), `tools/make_frozen_more.py`

Guard Barracks (27x10x19: bunk bays, a table aisle, an officers' loft), Frozen Kitchen (17x11x23: hearth wall, butchers' block, a sunk cold store),
Torture Chamber (trap: a spiked trench round a dais, four bridges), Gallows Court (25x13x25: a gallows platform, a colonnade gallery, a pen),
Frozen Lake (33x15x29, a big fight: a lake of slick ice, three islands, a half-sunk longship, a watchers' hut) and Watch Stair (13x32x13, vertical:
a spiral stair round a bell). Each has a `_b` variant.

## Expansion (0.169.0), `tools/make_frozen_expanse.py`

Large rooms, landmarks, ports from the reference mods and a second boss arena (`boss_arena_b`, a variant of the boss room): the audit, the roster and the
ports are in [EXPANSION.md](EXPANSION.md).
