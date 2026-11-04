# The Soul Sanctum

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

## Roles

| Role | Room |
|---|---|
| Start | Sanctum Gate (the mod's starting crossroads, a flight up each of its four roof blocks) |
| Guardian | Sanctum Arena (the mod's own arena, 45x14x42, its plain floor; the pyramid floor is a combat room, not the guardian's variant) |
| Boss room | The Treacherous Ring (`boss_arena`, 105x44x105) and its variant the Nave (`boss_arena_b`, same box and doorway) |
| Miniboss arenas (`elite`) | Ossified Colosseum 63 round, Ectoplasm Cistern 57 square, Gargoyle Court 59x51, and the mod's flat arenas: Bland Court (and `_b`), Burning Bland, Wart Cloister |
| Passages | Crypt Tunnel, Crypt Turn, Crypt Cross, Crypt Stair (the mod's crypt tunnels) |
| Quiet | Reliquary (a hidden strongroom), Relic Store, Brazier Vault, Brazier Hideout, Breaker Room (treasure/rest); Anchor Shrine, Chapel, Cipher Archive (boon); Soul Brewery (curse) |

## Arenas: Archaion's room is the model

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

## The rest of the library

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

## Not done

- No floor of the set has been played in game, and none of its rooms has been shot in game.
- The last floor's boss is left to the orb tier's memory boss (`boss` unset): Nether Expansion has no boss of its own.
- The mob table is Nether Expansion's mobs and vanilla skeletons; roles and costs are first guesses.
