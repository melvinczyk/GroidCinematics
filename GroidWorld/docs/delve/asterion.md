# The Labyrinth of Asterion (theme `asterion`)

Asterion's own rooms (ported with permission by `tools/make_asterion_rooms.py` from the mod's jar) and rooms built by hand in its language:
red ancient-brick partitions framed in dark mazesteel, tall bar gates, lofts and walks at several heights, dead-wood bridges, the dead stacked in
niches, Greek fire low on the walls, labyrinth vines and moss. Makers: `make_asterion_rooms.py` (ports and the first hand-built rooms),
`make_labyrinth_more.py` (0.161.0), `make_labyrinth_rooms_3.py` (round 5). Rooms: `structures/asterion/delve`.

Entrance: Gate Hall. Guardian: Threshing Floor. Boss room: Bull Gate (Asterion's Minotaur, `memory/delve/MinotaurBout`).

## Round 5 (0.162.0), `tools/make_labyrinth_rooms_3.py`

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
