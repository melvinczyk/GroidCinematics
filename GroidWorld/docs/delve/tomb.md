# The Cursed Tomb (delve theme `tomb`)

Hand-off notes for the Cursed Tomb room set. Maker: `tools/make_tomb_rooms.py`; rooms: `src/main/resources/data/groidcinematics/structures/tomb/delve/`.
Wired into `themes.json` as theme `tomb` (21 rooms, 41 templates with variants).

## Idea and palette

A sand-buried royal necropolis, the trap-heavy set: embalming rooms, sarcophagus halls, a flooded gallery, a treasury behind a gauntlet, a shaft
tomb going down, a hypostyle hall, a scarab pit. More trap rooms than other sets, each trap a readable puzzle with a safe line.

- Mass: smooth sandstone (with sandstone, cut sandstone). Floors: Cataclysm `polished_sandstone` glyph tiles mixed with smooth/cut sandstone, sand drifts.
- Walls: red-sandstone plinth course, a glyph band (`cataclysm:polished_sandstone`), cut-sandstone pilasters with chiseled capitals every 3-4,
  upside-down stair cornice. Stepped piers ringed with string courses (cursed pyramid). Lotus columns: chiseled base, cut shaft, blue band, flared capital.
- Colour: glazed terracotta murals (orange/blue/yellow), lapis and gold inlays (sparingly), cut red sandstone bands and lintels, mud brick and packed mud
  for the embalmers' rooms, dark oak beams/decks, decorated pots and Graveyard urns, skull piles and skeletons.
- Light: soul campfires on chiseled posts (braziers), soul lanterns on chains, candles. Curse light is soul fire.
- Doors: chiseled sandstone posts, cut red sandstone lintel, smooth sandstone threshold; pool `tomb/delve`.

## References studied (renders under the session scratchpad `work/tomb/`)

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

## How the traps fire (read from the Cataclysm 3.31 jar, javap)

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

## Mobs (verified in the pack jars)

`cataclysm:koboleton` (melee), `cataclysm:kobolediator` (brute/elite), `cataclysm:wadjet` (elite, ranged spear snake), `cataclysm:ancient_remnant`
(boss), `minecraft:husk`, `legendary_monsters:dune_sentinel` (boss/elite), `legendary_monsters:skeloraptor`, `graveyard:ghoul`, `graveyard:wraith`.
The Cataclysm sandstone traps ignore the remnant's team and husks: the tomb's own dead walk its traps freely.

## Room roster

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

## Rebuild and view

```
cd GroidWorld && python3 tools/make_tomb_rooms.py [room ...]          # writes structures/tomb/delve, runs delve_kit.check on each
python3 tools/room_check.py src/main/resources/data/groidcinematics/structures/tomb/delve/*.nbt --brief
python3 tools/room_check.py src/main/resources/data/groidcinematics/structures/tomb/delve/<room>.nbt --plan
# MCP renderer (does not need the game): see tools/mcp_room.py
~/Developer/tools/minecraft-structure-mcp/.venv/bin/python tools/mcp_room.py render \
    src/main/resources/data/groidcinematics/structures/tomb/delve/<room>.nbt --out /tmp/tomb-renders --view se,nw --cut <y>
```
In game: `./gradlew runClient -Pautoshot=keeprooms -Pkeeprooms=<id,...> -Pdelvetheme=tomb`.

## themes.json

Wired as theme `tomb`: start `dig_site`, guardian `hall_of_judgement`, boss room `royal_burial`, boss `cataclysm:ancient_remnant`,
size 9, seal `cataclysm:polished_sandstone`, bars `minecraft:iron_bars`. The 21 rooms carry 41 templates (every room but `jackal_shrine` has a
`_b` variant). Passages are `tomb_corridor`/`tomb_stair`/`tomb_bend`; the elite pool is `scarab_pit`, `obelisk_court`, `sunken_barque`,
`well_of_souls`; `jackal_shrine` is the boon/curse/rest room.
Families: `cataclysm:koboleton` (melee), `minecraft:husk` (melee), `legendary_monsters:skeloraptor` (skirmisher), `cataclysm:kobolediator`
(brute), `cataclysm:wadjet` (ranged), `graveyard:ghoul` (melee), `graveyard:wraith` (flyer), `legendary_monsters:dune_sentinel` (brute).
Elites: `cataclysm:kobolediator`, `cataclysm:wadjet`, `legendary_monsters:dune_sentinel`.

## Open items

- The structure renderer draws decorated pots, Graveyard candle holders and gravestones as grey boxes and the sarcophagus as a black box (no
  block-entity models); judge those in game with `-Pkeeprooms=<id,...> -Pdelvetheme=tomb`.
- Check the Cataclysm trap blocks (`sandstone_ignite_trap`, `sandstone_falling_trap`, `sandstone_poison_dart_trap`) and the Legendary Monsters
  spikes in game: their block-entity behaviour is what makes the trap rooms readable.

## Ports

None: every room is hand-built. Ideas taken (not blocks copied) from Cataclysm (LGPL-3.0), Legendary Monsters, WDA (ARR, reference only).

## More rooms (0.161.0), `tools/make_tomb_more.py`

Great Hypogeum (35x16x31, a big fight: four rows of piers, a stepped pit with a gilded sarcophagus, galleries), Embalmers' Stair (15x36x15, vertical),
Scribes' Archive (19x11x25: reading hall, stacks, loft, scriptorium dais), Spear Gauntlet (trap: pulsed spike plates and dart eyes, ledges as the way round)
and Offering Hall (21x11x19, a rest: a lotus pool, side chapels). Each has a `_b` variant.

## Expansion (0.169.0), `tools/make_tomb_expanse.py`

Large rooms, landmarks, ports from the reference mods and a second boss arena (`boss_arena_b`, a variant of the boss room): the audit, the roster and the
ports are in [EXPANSION.md](EXPANSION.md).
