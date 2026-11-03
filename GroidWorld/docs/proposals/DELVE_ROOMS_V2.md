# Delve rooms, second pass (proposal, 2026-11-02)

The first pass of generated rooms (`tools/make_keep_rooms.py`, the new rooms in `make_asterion_rooms.py`, `make_toxic_rooms.py`) was rejected:
too big, too empty, square, high ceilings, poor texturing, toxic rooms that are not caves. This is what the reference mods do instead,
measured and looked at (real-texture renders: the minecraft-structure tool; in game: `-Pautoshot=refrooms`), and the plan that follows.

## What the references do

| | ceiling over floor | decor per floor block | block kinds a room | commonest block |
|---|---|---|---|---|
| Archaion keep | 6-9 (library, tram station 6) | 0.6-3.9 | 22-59 | 35-60% |
| When Dungeons Arise rooms | 3-8 | 1-4 | 20-66 | 13-43% |
| Lost Architects | 6 | 1.6-1.9 | ~240 (whole building) | 15-26% |
| Trials chambers (15x15) | 5 (11 in tall ones) | low, one centrepiece | 13-21 | 50-60% |
| Alex's Caves toxic ruins (8-16) | 3-7 | 0.7-1.0 | 18-27 | 26-31% |
| first-pass rooms | 11-15 | 0.06-0.5 | 22-29 | 52-64% |

- **Size.** WDA rooms are 15x15 (monastery) or 17x17 (asylum), joined by 7x7 passages; Trials are 15x15 chambers and hallways; dungeons2
  5x5 to 17x21 with corridors; Asterion 19x19 cells and corridors. Big rooms are rare and are set pieces (a library tower, an arena).
- **Every surface is articulated.** Walls are frames with infill: log or pillar posts every 3-4 blocks, plank or trim beams, stair corbels and
  braces under them (WDA's timber frames, Archaion's dark-oak pilasters round the library's shelves, Lost Architects' log corners). Trim
  bands (Trials' copper bands). Nothing is a flat plane of one block.
- **Wear.** Floors mix their main block with patches (coarse and rooted dirt, cracked and mossy variants, moss, carpet runners); walls break
  in steps at their tops; ruins lose parts of roofs and walls.
- **One idea a room, and cover from it.** The library's freestanding stacks; a smith's dais; a tree in a court; a lava pit crossed by grates;
  an atrium ringed by railings (Lost Architects' guild). Furniture and fittings fill corners: barrels, chests, lecterns, shelves, chains and
  lanterns, cauldrons, anvils.
- **Levels inside small rooms.** Ledges built into thick walls (Trials), lofts and mezzanines on posts with fence or trapdoor rails (WDA,
  the library's three storeys), a sunken atrium (the guild), stairs as features, not afterthoughts.
- **Light low and warm,** from lanterns on chains, wall lights in the frames, bulbs in the trim, not grids in the ceiling.
- **Caves are caves.** WDA's mining system is a raw stone hollow with plank walkways on posts at several heights, rails and rubble. Alex's
  Caves' toxic ruins are small ruined pre-war buildings (stone and smooth-stone bricks, oxidised copper windows, patchy rusted scrap-metal
  roofs, rusty scaffolding frames, rebar sticking out, waste drums outside) standing in radrock with acidic patches: no hazmat stripes, no
  square halls.

## The plan

1. **Hand-authored rooms.** Each room built block by block with the minecraft-structure tool, rendered with real textures from several
   corners and cut heights, critiqued and fixed, then walked (`room_check`, the tool's `check_walkable`). No more room generators; the kit
   stays for checks, markers and variants.
2. **A bar every room must clear:** footprint 11-23 (set pieces up to ~31), ceiling 4-7 over walking floor (a feature may rise higher in part
   of a room), at least 1.2 decor blocks per floor block, at least 25 block kinds, the commonest block at most 35%, walls framed, floors worn,
   no jump over a block.
3. **Passages.** Short connector pieces (corridors 5-9 long, stairs up or down, turns, small junctions, 5-9 wide) that the floor builder
   places between rooms and does not count as rooms (`Layout`: a passage kind, no fights). Each set gets its own: keep corridors, Asterion's
   own catacomb corridors (ported, with permission), cave tunnels and ruined service corridors for the toxic set.
4. **Variants** stay (same shell, other props and cover), now authored by hand: a room's second and third dressing.
5. **The sets.**
   - **Ancient Keep**: Archaion's own rooms stay. New small rooms in its language (dark-oak and deepslate, frames round shelves and doors,
     soul lamps in the frames): a scriptorium, an armoury, a cell corridor, a pump room, a smithy alcove, a map vault, a shrine; keep
     passages. A new Sentinel Forge (small, dense) as the guardian; the boss in Archaion's arena.
   - **Labyrinth**: Asterion's ported rooms stay. New rooms in its style (wet floors, mazesteel frames, dead-wood lofts, niches) and
     Asterion's corridors as passages; a new guardian room; the Bull Gate rebuilt.
   - **Toxic caves**: radrock caverns carved by hand, low and irregular (ledges, stalactites, acid pools, sulfur, uranium veins, vents), with
     new ruined buildings in Alex's Caves' manner built into them; cave tunnels and ruined corridors as passages; a containment cavern as
     the guardian; a meltdown cavern as the boss room.
6. **New rooms after the references the user named**, made new (not ported): rooms in the manner of EEEAB's coreforge halls (dungeon brick,
   copper, forges, sliding doors), of the Trials chambers (compact chambers with built-in ledges and one centrepiece), and of Alex's
   Caves' ruins, placed in the set they suit (or a set of their own later).

What stays from the first pass: Stellaria removed, room variants and `boss_room` in `themes.json`, the walk check and `room_check`, the
`refrooms` autoshot. The first-pass rooms themselves are replaced.
