# The hand audit of the delve rooms (started 2026-11-19)

The owner's brief: hand-audit **every** generated delve room, one by one, and fix and enrich it. No blanket script that "checks" or
"fixes" rooms. Rooms ported from other mods are left alone. This file is the whole method, so another session can carry on exactly where
the last one stopped: what to fix, how each room is rebuilt, the tools, the references, the mistakes already made, and what is done.

Branch: `claude/delve-dungeons-audit-0efc19` (each finished set merges into `master`, below). Progress: the table at the end.

## 1. What the owner asked for (keep every point)

- Rooms that make no sense: **chains blocking doors, stairs leading nowhere, random blocks on floors, floating candles, random pressure
  plates, things not symmetric, fences not connecting, floating objects, chains not connected to the ceiling.**
- Every **miniboss arena** was bland, with a narrow 1×4 entrance. Arenas need a real entrance (a flared, arched gate) and a reason to exist.
- **Large rooms** do not all have to be huge caves with a ceiling 50 up: "it could just be a large room or something, get creative".
- **Verticality**: multi-area rooms, a hallway inside a room, more than one floor, things to explore. Exception: boss, guardian and
  miniboss arenas stay one fighting floor (ROOMS.md "Arenas"); they get height from vaults, stands, daises and terraces instead.
- **Don't over-texture** walls and floors (per-block mixes look messy). Broad patches of a close tone (memory: calm surfaces).
- **Flavour per set**. The Stone Labyrinth is "a dungeon in the middle of a sprawling jungle": green, trees coming in from the ceiling,
  stone cracking, nature breaking out, vines and moss.
- **Don't touch ported rooms** (detailed, they make sense); fix the generated ones (clunky, bland, off).
- **Render every room through the structure MCP** while making and checking it.
- After the first rebuild, the owner corrected the method. This is the rule that matters most:
  > a mass of stone bricks all in a line as a wall, no variation ... the tree and dirt behind it have no texture or lifelikeness, all the
  > same dirt and all the same moss ... each room [in the reference mods] has its own story ... you just put stone blocks wrapping around
  > the whole structure or you stack multiple blocks on top of each other (e.g. reinforced deepslate all on each other) and it looks lazy.
  So: no filled box, no uniform wall band, no stacked single block, no terrain from a formula, and a story for every room.
- The owner asked for the bar to be pushed further after the first arena: when a room "works", look for what is still flat (the floor
  field, height, thin trees) and fix that before moving on.
- Order chosen by the owner: **arenas in every set first** (miniboss courts, entrance, guardian, boss rooms, boss-arena variants), then the
  grand rooms, then the rest. **Merge per set** when a set's batch is done (build, bump `mod_version`, merge, tag; CLAUDE.md).

## 2. Which rooms are ours (audit) and which are ported (leave)

- **Ported, leave alone**: `wrd_*` (When Dungeons Arise), `epic_*` (Epic Structures), the Archaion `ancient_keep` pieces, Asterion's own,
  the Mebahel sets' pieces, the Sanctum's Nether Expansion pieces, the cave ports (`tools/make_cave_ports.py`), DNL ports in the Stone
  Labyrinth (`six_pillars`, `hollow_chamber`, `ore_deposit`, `spike_checker`, `skeleton_bridge`, `prison_cell`, `spiral_tower`,
  `sunken_court`: ported and re-dressed; judge by eye, fix only plain defects like a chain open above).
- **Ours, audit**: `flow_court`, `flow_court_b`, `flow_court_c`, `flow_entrance`, `flow_guardian`, `flow_boss` in every set
  (`tools/make_flow_arenas.py`: all one bland template, an octagon or square of cobble with a dais and lantern grid), `boss_arena`,
  `boss_arena_b` (`tools/make_boss_arenas.py`), and everything `tools/make_<set>_rooms.py`, `make_grand_caverns.py`, `make_smithies.py`
  write. To list what a generator writes without writing: patch `delve_kit.Room.write` to record names and run the script (the session
  that started this did that; `make_toxic_rooms` etc. also touch `themes.json`, so `git checkout` it afterwards).
- `docs/delve/rooms_index` style listing: `python - <<EOF` over `memory/delve/themes.json` (`themes[i].rooms[].id/template/kinds/variants`).

## 3. Tools

### The structure MCP (`mcp__minecraft-structure__*`)
Registered in Claude Code (`~/.claude.json`, server `minecraft-structure`, `python -m mcstructure_mcp.server`, source
`~/Documents/minecraft-structure-mcp`, textures from the vanilla jar + `MCSTRUCT_EXTRA_ASSETS` = our resources + the pack's mod jars).
- `open_structure(path, name)` takes an absolute path. `save_structure(name, path)` round-trips a room **exactly** (checked: every block and
  the jigsaw NBT identical), so editing in the MCP and saving back is safe.
- `render(name, view, cut_y, max_size, scale)`: **the view names the far corner**: `view="ne"` looks from the south-west (near walls = low x,
  high z); `view="sw"` looks from the north-east. Near walls hide the inside, so render a **cutaway** (below), from two opposite corners.
- Close-ups: `new_structure` + `copy_region(source=..., box)` into a small structure, then `render` it with `scale` 30-40. Used for the
  idol, the facade.
- `layer_text(name, y)`: exact character map of a layer (cheap; use it to find coordinates). `structure_info`: the palette.
- `transform_region(op="mirror_x")` mirrors a whole room with stairs and fences turned (how `boss_arena_b` was made from `boss_arena`).
- The invisible `light` block renders as a small pale cube. It is not a prop.

### `tools/hand_room.py` (the editor and the checks; report-only, it never fixes a room by itself)
- `Ed(path)`: `E.s(x,y,z,"state[props]")`, `E.fill(...)`, `E.g(x,y,z)`, `E.save()`. **Absent cells stay absent** (never written as air):
  a room file lists only what it places. It switches off `delve_kit.declutter` (a blanket pass).
- `shell(E, keep=2)`: after carving a room out of a filled box, drop every solid cell more than 2 from the room's air, so walls are 2
  thick and nothing wraps the room. `trim_base(E)`: drop the base slab outside the walls.
- `leaks(E)`: absent cells next to the room's air or anything see-through (leaves, bars, slabs...): holes to outside.
  `seal(E, pick)`: fill them with `pick(cell)`, chosen to match the wall it closes. `fill_interior(E)`: enclosed absent cells become air.
- `lint`: chain open above, lantern hanging from air or floating, floating carpets/candles/pots/plants, pressure plates, fences/walls/bars
  connecting to air or not joined to a neighbour, doorway blocked within 3 of a jigsaw, leaks. `python tools/hand_room.py set <set>` lints
  a whole set (the 2026-11-19 run: 93 Stone Labyrinth files, 21 clean; similar elsewhere; Dwemer 1 of 26 clean).
  **Stair shapes**: for every stair, `lint` works out the shape the game itself would give it from its neighbours (`H.stair_shape`, a
  copy of `StairBlock.getStairsShape` 1.20.1: straight, inner_left/right, outer_left/right) and reports `stair shape (has -> game makes)`
  when the written shape differs. Rooms are placed with no shape updates (Floor.java flag 2; `placeInWorld` only updates the template's
  outer edge), so a stair written `straight` in a bend stays straight in game. Fix each by deciding what the design wants: a cornice or a
  dome ring bending round a corner takes the game's corner (`pr["shape"] = H.stair_shape(E, x, y, z)`); a stair meant to stand alone next
  to another stair (an armrest beside a seat) becomes another block (a slab, a full block) so no corner forms.
  False positives: leaves on a pillar's side, the stair tops of broken columns.
- `cut <room> <out> [--near ne|sw] [--top Y]`: cutaway copy for the MCP render.

### Other checks
- `python tools/room_check.py <room.nbt> [--plan]`: the walk (reach %, unreached floor by height, doors, spawns). After a rebuild,
  everything inside must be reached; roof and wall tops show as unreached now that rooms have no solid mass (that is expected).
- **In game** (the bridge, docs/AGENT_TESTING.md): this worktree uses `GROID_AGENT_PORT=25641`.
  `python tools/agent.py start --keep -- -Pagentport=25641` (needs `run/logs/` to exist, and `libs/` copied into the worktree: a link once
  emptied the main `libs/`). Then: `cmd forceload add 190 -10 250 50`, `cmd place template groidcinematics:<set>/delve/<room> 200 -60 0`,
  `cmd effect give @s night_vision 99999 0 true`, `cmd tp @s <x> <y> <z> <yaw> <pitch>`, `wait 60`, `shot <name>`. The in-game shot of
  the Root Court found sky through its bank: a leak the renders did not show. **Every rebuilt room gets an in-game shot.**

### The lock: `tools/hand_rooms.txt`
Every hand-built room is listed there (`<set>/delve/<room>`). `delve_kit.Room.write` refuses to overwrite a listed file, so re-running a
generator never loses hand work. `GROID_REGEN_HAND=1` overrides it (use only to save a deliberate repair through `Ed.save`).

## 4. The method, room by room

1. **Look**: copy the room to a work folder, `cut` it, render both corners in the MCP, `room_check` it, `lint` it. Read its doors
   (`room_check` prints them; the jigsaws' positions and orientations must not change: variants must match).
2. **Decide what it is**: a place with a story in the set's world, not "a hall with things in it". Write it in one line first:
   "the Idol Hall: a colonnaded temple hall whose seated idol lost its head; the head rolled into the nave and is the cover".
3. **Keep or rebuild**: a bland template (all `flow_*`, `boss_arena*`) is rebuilt from an empty box keeping only its jigsaws. A room
   with a working idea gets fixed in place.
4. **Carve**: fill the box with the wall block, carve the volumes (room, vault steps, gates, side chambers) as air, put the jigsaws back,
   then `shell` + `trim_base` at once. Never dress a room while it is still a solid box.
5. **Gates**: 3 wide × 4 high at the box face (the corridor's size), 5 wide inside the wall, 7 wide × 6 high where it meets the room, an
   arch (upside-down stairs at the top corners), pilasters either side, a lintel or frieze over it.
6. **Compose the walls bay by bay**, never one band all round: pilasters (the set's pillar block) at a rhythm that answers the room's
   columns; a footing course *in* the wall face (not a kerb in the room); a frieze or string course **only between pilasters**; each bay
   gets its own treatment: a niche with props, a tall blind lancet, a recessed panel, a collapsed bay with rough rock behind and its
   courses heaped below as cover, roots through a joint, ivy. Leave one or two plain on purpose.
7. **Ceiling**: ribs or transverse arches springing from the pilaster capitals (lanterns hang from where ribs cross), a stepped vault or
   dome, never a flat lid over a big room.
8. **Floor**: one main material and one accent (tiles + a polished runner on the gate axis); variety comes from things (cracked tiles round
   a root, moss spreading in a broad patch from where water or earth is), never a per-block mix.
9. **Height in arenas** without a second floor: a sunken ring with a slab rim, stepped stands round it, a raised dais up broad stairs,
   a terrace, mounds of earth and rubble.
10. **Terrain and nature by hand**: a bank of earth is a drawn height map (rows of numbers) plus a drawn material map
    (moss, rooted dirt, coarse dirt, gravel, mud, stone boulders, a fallen wall chunk, a buried column drum, bones), plants placed per cell.
    Trees are built limb by limb: a twisting trunk of `*_wood`, limbs of `*_log` along an axis, the canopy as **lobes at the limb ends**
    with gaps (a disc of leaves looks generated), hanging roots and glow berries (`cave_vines` / `cave_vines_plant`) as light.
11. **Props with intent**: a guard post has a trestle table, stools, racks, barrels, a hay bed; a map room a table with a cartography table,
    shelves, a lectern; a shrine a skull and candles. One workstation of a kind per room.
12. **Light**: lanterns on chains that reach the ceiling block (check `lint`), wall torches on pilasters, braziers (campfires on a
    chiseled block), glow berries; the set's own light (Frozen: soul light only).
13. **Spawn markers**: the eight concretes (white ×2, light grey ×2, black, grey, cyan, yellow) on open floor, never inside props.
14. **Check**: `lint` clean, `leaks` 0, `room_check` reach (inside fully reached), cutaway renders from both corners, a close-up of the
    centrepiece, then an in-game shot. Install to `src/main/resources/.../<set>/delve/`, add the line to `hand_rooms.txt`, commit.

### Mistakes already made (do not repeat)
- Filling the box and carving it, then dressing: the walls read as one slab. Fixed by `shell` right after carving.
- A smooth-stone band at one height round the whole room, mossy bricks in a box-shaped region: blanket passes. Removed.
- A bank of dirt whose height was a formula (terraces in straight diagonal lines) and whose top was "moss by radius". Redrawn by hand.
- A canopy as a round disc of leaves. Rebuilt as lobes.
- Hanging vines placed under leaves (`up=true`) and every-other-block greenery on pillars: they float. Use cave vines from a solid block,
  vines against a wall face.
- A pass over the floor (`abs(x-36)<=2 → polished andesite`) paved over the doorway's jigsaw. Never write over `jigsaw` cells; re-check
  `room_check` doors after every pass.
- Chains threaded "up to the first air" went through the dome, because absent cells read as air. Thread chains only through real air.
- An "outside air" flood from the box edges got into the room through a hole and deleted the room's own air; `trim_base` then dropped floor
  under it. Repair: restore air from the room's designed volumes, then `seal` the real holes. Run `leaks` before any flood.
- `Room.write` on Windows rewriting a .py with CRLF: edit tools with the Edit tool, not `open(...,"w")`.

## 4b. The build-script workflow, exactly as done (Frozen, 2026-11-19)

This is the procedure that produced every Frozen arena now on master (0.311.0). Follow it step by step for each remaining room.

### Step 0: set up
- Work on the audit branch (`claude/delve-dungeons-audit-0efc19`, or a new `claude/<task>` from `origin/master`). `git fetch` and merge
  `origin/master` first: other sessions change rooms too.
- Load the structure MCP tools (`ToolSearch` "select:mcp__minecraft-structure__open_structure,mcp__minecraft-structure__render,
  mcp__minecraft-structure__render_layer").
- Scratch work goes in the session's scratchpad (`<scratch>/w/`); only finished rooms and their build scripts go in the repo.

### Step 1: get the room's template (only its jigsaws, size and floor row are kept)
- Take the file **from before any earlier hand pass** you are replacing:
  `git show 07d331048:GroidWorld/src/main/resources/data/groidcinematics/structures/<set>/delve/<room>.nbt > <scratch>/w/o_<room>.nbt`
  (07d331048 = 0.302.0, before the parallel session's pass). For a room never touched, the file on master is the template.
- Print its size, its jigsaws (position, `orientation`, the `name`/`target`/`pool` NBT) and the air extents per layer:
  `E = H.Ed(path)`, `E.R.sx, E.R.sy, E.R.sz`, `[(p, E.R.b[p][1]) for p, (n, _) in E.R.b.items() if n.endswith("jigsaw")]`.
  `E.R.nbt[p]` is a tagged tuple `(10, {...})`: read it with `str()` or `[1]`, not `.get`.
- `render_layer` the floor layer (y=2) and a mid layer to see the doors. The old layout is thrown away; the door floor is the jigsaw's row.

### Step 2: write the room's story before any block
One paragraph, in the build script's docstring: what the place was, what happened to it, one thing per corner or bay. Examples: Intake
Hall (each corner one step of intake), Wardens' Hall (where the guardian holds court; one chandelier fallen), Frozen Chapel (the glacier
came through the altar window), Binding Hall (twelve chains held one prisoner; he broke free). Every court in a set must be a different
kind of place (yard, interrogation hall, cistern...); the entrance, guardian and boss rooms tell the floor's arrival, lair and heart.

### Step 3: the build script, `tools/hand_builds/<set>_<room>.py`
One script per room, run from `GroidWorld/` as `python tools/hand_builds/<set>_<room>.py <template.nbt> <out.nbt> [b]`. It is the record
of every coordinate chosen; rerunning it rebuilds the room exactly. Write it as a file (the Write tool), never as a shell heredoc. Its
sections, in this order (`frozen_flow_guardian.py` is a complete example):
1. **Keep the jigsaws, clear the rest**: `jig = {p: (R.b[p], R.nbt.get(p)) ...}`, `R.b.clear(); R.nbt.clear()`. Put the jigsaws back
   *after* the gates are cut (item 4), so nothing paves over them.
2. **The shell**: for each column inside, the floor block at y=1, air up to the ceiling, the roof above; walls exactly **two cells** thick
   round the open cells and nothing beyond (cells outside stay absent = never placed). Shaped rooms (apse, round hall, vault) first build
   `open_cells[(x, z)] = ceiling height` from the plan (a circle, a curve `top(x)`), then wrap every open cell's neighbours within 2 in
   wall up to that ceiling + 2.
3. **Wall composition**: a frost line (the set's weathered brick) at the wall foot whose height changes bay by bay (a short list of
   heights indexed by `i // bay_width`, never one band); pilasters (`cataclysm:stone_pillar`, chiseled capital) on the lines that answer
   the piers and ribs; one or two bays with a story (a niche with a chained skeleton, a warders' alcove, snow through a crack).
4. **Gates**: 3 wide, 4-5 high, floor = the jigsaw row. Cut the corridor to the box edge, then **jambs and a lintel out to the box edge**
   (x=0, z=0, z=max too), or the corridor's sides are open to outside and `leaks` reports them. Frame the inner mouth with chiseled
   pilasters and a row of upside-down stairs as the head; a raised portcullis (iron bars) in the wall above on the main gate.
5. **Structure**: piers (pillar block, chiseled capital), ribs or beams under the roof on the pier lines (`stone_pillar[axis=x|z]`),
   haunches (upside-down stairs facing the pier) where ribs meet piers. Big arenas: a nave on arcades with low aisles (an aisle roof at
   y~9 and a clerestory wall over each arcade line up to the nave roof, so no air touches absent cells), a domed round hall, a vaulted
   cistern. Vaults: ceiling height as a function of position, the steps smoothed with upside-down stairs, then the stair-shape pass.
6. **The story pieces**, each in its own commented block, cell by cell: cages, a fallen chandelier under its snapped chain, a dais one
   step up (arenas keep one fighting floor: one step only), the warden's seat, braziers in black-steel cages, desks, racks (fences under
   trapdoor shelves), pews, graves, confessionals, a fallen pillar as drums across the floor, a split binding post.
7. **The set's nature, by hand** (Frozen: the glacier). A breach in one wall turned to packed ice up to the roof, and the ice inside as a
   **dict of (x, z) -> top height written out by hand** with lumps, dips and outliers. Never `top = a - b * distance` (it comes out as a
   stepped pyramid). Blue ice only as one or two veins (a fixed band of z, the cells under a cascade), never `(x+y+z) % n` (a
   checkerboard). Snow layers on a few tops and in the lee of things, chosen cells or a sparse rule like `(x*7 + z*3) % 11 == 0` (a `% 3`
   rule speckles a whole slope white). Icicles (`cataclysm:pointed_icicle[thickness=tip,vertical_direction=down,waterlogged=false]`) only
   under a solid cell: search down from the roof for the first air below a block.
8. **Light**: soul lanterns on chains that end on a beam, rib or roof block; pick lantern spots on the rib lines so the chain has
   something to hang from (`lint` reports a chain open above).
9. **Spawn markers**: the eight concretes on open floor one above the floor row (`white` x2, `light_gray` x2, `black`, `gray`, `cyan`,
   `yellow`), spread over the fighting floor, never in props or ice.
10. **Joins**: a last pass sets every fence and bars cell's `north/south/east/west` from what is really next to it (true for another
    fence or bars, or a full block: bricks, tiles, pillars, ice, planks, concrete), `waterlogged=false`.
11. **Stair shapes**: in vaults and domes, a pass setting `shape = H.stair_shape(E, x, y, z)` on the ring stairs only (chosen by y).
12. `E.save(out)`.
A variant (`boss_arena_b`) is the same script with a flag: every coordinate mirrored (`mx(x) = size - 1 - x`), east/west facings swapped,
plus the variant's own story (a quarter of the dome down as a slope of rubble and ice, the glacier further in).

### Step 4: check, look, fix, repeat
- `python tools/hand_room.py lint <scratch>/w/<out>.nbt` must print `ok`: no open chains, nothing floating, no pressure plates,
  fences and bars joined, doorways clear, no leaks, no stair the game would reshape.
- `python tools/hand_room.py cut <out> <cut> --near ne --pad 3 --top <just under the roof>`, and the same with `--near sw`; open each in
  the MCP and `render` with `view="ne"` and `view="sw"` respectively (`scale` 20-26 for a 29-45 room, 11-12 for 75-81). Raise `--pad`
  past the wall thickness or the near walls hide the room.
- Look at the render as the owner would and fix what reads as generated. In this pass that was: a checkerboard glacier, a stepped-pyramid
  ice mound (twice), snow speckled over a whole slope, striped rubble from a `% 3` rule, a chapel's aisles too empty (graves, a toppled
  statue, stacked pews added). Edit the script, rerun, lint, render again until it reads as a place.

### Step 5: install, record, commit
- `cp <scratch>/w/<out>.nbt src/main/resources/data/groidcinematics/structures/<set>/delve/<room>.nbt`; make sure the room is listed
  in `tools/hand_rooms.txt` (the lock).
- Write the room into section 6 or 9 here: its name, story and parts.
- Commit the .nbt and its script together: `Delve audit: <Set> <Room Name> redone by hand (<parts>)`.

### Step 6: merge per set (the owner's choice)
When every arena of a set is done: `git fetch`, read `origin/master`'s `mod_version` and bump past it in the root `gradle.properties`,
`./gradlew build` from the repo root, commit `Version <v>: ...`. Master is checked out in another folder, so merge detached:
`git switch --detach origin/master && git merge --no-ff <branch> -m "Merge delve room audit <v> (...)" && git push origin HEAD:master`,
then `git tag -a v<v> -m "Groid Cinematics <v>" && git push origin v<v>`, `git switch <branch>`, fast-forward it to `origin/master`.
Still owed for every set: an in-game shot of each room through the agent bridge (section 3).

### Mistakes in this pass
- A parallel session's pass (bookshelves set in outer walls, flat brick boxes, no story) had to be redone. Always start from the pre-pass
  template and this method, never from another pass's output.
- Shell heredocs containing an apostrophe broke the command: build scripts and doc edits go through the Write and Edit tools.

## 5. References (what to study, where)

Extract a mod's structures with Python into the scratchpad (`zipfile`, every `*.nbt`), `cut` them and render them in the MCP. Jars in
`~/curseforge/minecraft/Instances/Test modpack/mods/`:

| reference | file | what it teaches |
|---|---|---|
| Epic Jungle Temples | `data/epic/structure/epic_jungle_temple/temple1.nbt` (47×48×47) | the jungle palette: mossy cobble, cracked/mossy bricks, packed mud, rooted dirt, mangrove roots, moss carpet, dripstone, leaves over ruin |
| lrdynamicdungeon | `swamp/standard/shallow_hub.nbt` | trees as architecture: trunks out of walls, branches spanning the room, leaves draped heavily, glowing fruit (shroomlight) |
| lrdynamicdungeon | `stone_fort/standard/suspended_hub.nbt` | wall composition: a frame of pillars and a string course with rough panels between; platforms at many heights; framed doorways |
| Dungeons Arise | `infested_temple/infested_temple_level_1.nbt` | plain walls, overhead beams, few strong props, a floor split into rooms by walls with doorways, the stair in a corner |
| dungeons2 | `end_rooms/classic/large_boss_1.nbt` | a boss room with a roof structure and a pit |
| Trials, Epic Dungeons, DungeonsArise, Lost Architects, Dungeons Enhanced, Mebahel draugr/dwarven, Travel Optics | (not yet studied close up) | study one per set before building it |
| DNL (CC0) labyrinth and Temple of Duality | SETS.md "Stone Labyrinth" | the set's own language: coiling pillars, bordered stone, stone tiles, wall racks, book and ore piles |

## 6. What has been built (the room log)

**Stone Labyrinth** (a buried temple in a jungle: stone bricks on a cobble footing, DNL coiling pillars and bordered stone, stone tiles,
and the jungle breaking in through every room):

| file | room | story and parts |
|---|---|---|
| `flow_court` | **the Root Court** (miniboss) | a warders' duelling court. Sunken ring with a slab rim and the broken statue of the warden at its centre; stepped stone stands round the ring cut by aisles on the gate axes, heaved where roots came through; ribbed vault (ribs from the pilaster capitals, bosses where they cross, lanterns from the crossings); bays: practice racks in a niche (N-W), roots through a niche (N-E), a shrine with a skull (S-W), faded green banner (S-E), ivy (W), the warden's seat on a dais under a tall blind arch (W centre), recessed panels with torches; the north-east corner burst, an earth bank drawn by hand (boulders, a fallen wall chunk, a buried drum, bones), a tree come down through the vault as a twisting column with a branch under the vault, lobed leaves, glow berries; an old basin with a lily pad (S-W corner), broken column stumps as cover, fallen vault stones (N-W) |
| `flow_court_b` | **the Idol Hall** (miniboss) | colonnaded hall, two rows of coiling pillars with a bordered architrave, the nave under pointed transverse arches, aisles with lower roofs; a seated headless idol on a throne against the north wall (thighs, shins to a footrest, arms with forearms on the thighs, belted waist, chest plates, snapped neck), an offering cauldron and candles between its feet up a short flight; roots through the aisle roof wrapping its right shoulder and arm; its head in the nave as the main cover (face to the west door: brow, eyes of polished blackstone, nose, open mouth, headdress band, a broken corner, moss on top), tiles cracked round it; the south aisle flooded in a channel with lily pads under vines and glow lichen; wall niches (urn, spear rack, a warder's bones, a banner); offerings at the idol's feet (N-W); a roof fall with earth and roots (S-E) |
| `flow_court_c` | **the Warders' Garden** (miniboss) | a cloister: an arcaded walk round a sunken garden (slab step down), the arcade of coiling pillars with arches between, pilasters across the walk, stone benches in the walk, a gardeners' corner (composter, water cauldron, barrels, potted fern and bamboo, racks), a small shrine (S-W); the garden quartered by tiled paths to the three doors, a broken fountain with a pot-bearing column at the crossing; four beds drawn cell by cell: a bamboo grove (N-W), a jungle tree grown through the vault with buttress roots, cocoa, lobed canopy and glow berries (N-E), wild azaleas (S-W), an arcade arch and the walk roof fallen into the bed, drums and arch stones in it, a puddle and mushrooms (S-E) |
| `flow_entrance` | **the Root-Split Vestibule** (start) | a cross of four barrel-vaulted arms with inner gate frames, meeting under a domed crossing; the dome's eye cracked, a curtain of roots down to a pool with lily pads; four corner chambers off the crossing: the warders' guard post (trestle table, stools, racks, barrels, hay bed), a corner the jungle filled (earth bank, a young tree), the warden's map room (stone table with a cartography table, shelves, a chiseled bookshelf, a lectern), a cistern with a wellhead and a chain into the water |
| `flow_guardian` | **the Warden's Tomb** (guardian) | gatehouse with a wound-up portcullis and skulls on its posts; a nave of six compound piers (coiling pillars at the corners), one fallen into a heap with its drums rolled away; pilasters, a string course between them, blind lancets in the upper bays and niches below; broad stairs up to an apse with a balustrade, braziers and urns; the warden's sarcophagus open with its lid shoved off onto the steps; a carved mask on the apse wall (brow, soul-lit eye sockets, nose, open mouth, headdress) half taken by roots; the east wall burst by a tree that fell in from outside onto a mound of earth, its crown jammed under the vault |
| `flow_boss` | **the Heart of the Labyrinth** (boss) | a round sanctum under a stepped dome; a raised round duelling floor with a ring and a seal; a broken colonnade round it; eight great roots of the jungle's oldest tree coming down through the dome like buttresses, splaying into buttress roots, the dome broken to earth where they enter; a knot of roots in the dome's eye with long glow-berry strands; braziers round the dais; lanterns on long chains; the north wall a temple front: two seated guardians (one cracked, one missing a forearm) flanking a giant face whose barred mouth is sealed with rubble |
| `boss_arena` | **the Two Thrones** | a round hall split down the gate axis: the west half alive (stone tiles, a spring out of the wall feeding a stream to a pool, moss and grass along it, azaleas and ferns, a living jungle tree, warm lanterns, flowering pillars), the east half dead (polished blackstone, cracked, coarse dirt and soul soil, dead bushes, bones, a dead stripped tree, empty chains, soul lanterns, two pillars broken); a two-toned turning seal inlaid in the floor; the two thrones side by side on a dais up a broad flight (white with leaves and an azalea, black with cobwebs and a skull) |
| `boss_arena_b` | **the Two Thrones, fallen** | the same hall mirrored, after the dark won: the light throne's back and canopy thrown down on its steps, the living tree fallen across its garden with its leaves gone |

**Frozen Prison** (soul light only; frosted stone bricks, Cataclysm stone tiles and stone pillars, black steel; ice and snow):

| file | room | story and parts |
|---|---|---|
| `flow_court` | **the Exercise Yard** (miniboss) | a prison yard under the glacier: cells in the east and west walls behind black-steel fronts (three torn open, the north-east ones filled by the glacier with a prisoner's skull in the ice), bunks and what each prisoner left; stone-pillar piers and cornices; the vault split at the north-east and a frozen fall of packed and blue ice down the corner onto an iced pool, icicles, snow drifted in the corners; a shackle line of posts with chains strung between and bones at its feet; a guard post by the south gate (desk, stool, barrels, lantern), black-steel-caged soul fires, soul lanterns from the vault |

Built 0.303.0: Frozen `flow_court_b` as **the Question Hall** (three booths N with chair, rack and ice-crept cell; keeper's desk, frozen records and a glacier tongue S; dais with the accused's chair, hanging cages, a burst cage, a drain grate) and `flow_court_c` as **the Frozen Cistern** (ice lake with a stone causeway cross and ledge ring, pillar rows and transverse ribs, objects frozen in the ice, the glacier through the east wall, a ceiling fall NE; one in-game shot still owed). Earlier plan for the Question Hall, kept for the record (interrogation hall: three booths on the north side with
chained chairs, tables and caged fires, done; still to build: iron cages hung over the nave on chains with one fallen and burst, the
glacier tongue through the south-west wall, the warders' frozen records in the south-east, a drain grate, light, spawns). Restart it
from the template if the scratch copy is gone.
Planned rest of the Question Hall (worked out 2026-11-19, not built): corbels (upside-down stairs) at y=6 over the six booth shackle
chains (they end open at y=5, z=3); pilasters on the south wall at x=7,13,21,27 and beside both doors (z=14, z=20); stone_pillar ribs at
y=11 (axis x along z=10 and z=24, axis z along x=7,13,21,27); hanging cages (iron bars ring, iron trapdoor floor and lid, chain to the
ceiling) at (10,z14) bottom y=6, (17,z20) bottom y=5, (26,z15) bottom y=7; the fallen cage burst on the floor near (23,z26) under its
broken chain; the glacier tongue through the SW corner (x3-9, z25-31: packed/blue ice clumps, snow, fallen bricks, icicles, engulfing
pillar (7,z24)'s base); the frozen records in the SE bay (bookshelves x22-26 on z31 and on the east wall, desk, lectern, book piles,
ice crust); a 2x2 drain grate (iron trapdoor half=top) at x16-17, z21-22 over mud; soul lanterns hung under the ribs at z=17; spawn
markers at y=2 like the Exercise Yard.

Stair shapes (added 2026-11-19 at the owner's request): `hand_room.py lint` computes the shape the game gives each stair from its
neighbours (StairBlock.getStairsShape: straight, inner/outer left/right) and reports every stair written with another shape. Rooms are
placed with no shape updates, so a wrong corner stays wrong in game. Every set has some (tomb 236, toxic 172, magnetic 121, frozen 82,
dwemer 70, stone_labyrinth 65, copper 56, asterion 47, draugr 44, sanctum 21, archaion 16, ported rooms included); fix them room by room
during each room's audit, checking that the corner the game makes is the one the design wants.

## 7. Ideas already worked out for the next arenas

- Frozen `flow_court_c`: **the Frozen Cistern**: a pillared cistern hall whose lake froze, objects frozen into the ice, drifts as ramps,
  the glacier's blue wall breaking in; one floor (ice), a stone walkway round it.
- Frozen entrance/guardian/boss/boss arenas: the warden's hall (guardian), the frozen chapel (boss: Maledictus).
- Every set's three courts must differ from each other (yard, hall, garden, cistern...), and the entrance, guardian and boss rooms tell
  the floor's story: arrival, the guardian's lair, the set's heart.

## 8. Progress

| set | arenas rebuilt | rest audited |
|---|---|---|
| Stone Labyrinth | flow_court, _b, _c, flow_entrance, flow_guardian, flow_boss, boss_arena, boss_arena_b (8 of 8) | 0 of ~60 ours (wrd_/epic_ ported) |
| Frozen | all 8 arena files by hand: flow_court (Exercise Yard), flow_court_b (Question Hall), flow_court_c (Frozen Cistern), flow_entrance (Intake Hall), flow_guardian (Wardens' Hall), flow_boss (Frozen Chapel), boss_arena + boss_arena_b (Reforged Reservoir, and fallen) | 0 of ~60 ours; no in-game shot yet |
| Copper | all 7 arena files by hand (0.314.0): flow_court, _b, _c, flow_entrance, flow_guardian, flow_boss, boss_arena (no `_b` of the boss arena exists yet) | 0 of the rest; no in-game shot yet |
| Sanctum | all 7 arena files by hand (section 14) | 0 |
| Tomb | all 8 arena files (section 15) | 0 |

Not merged into `master` yet: the Stone Labyrinth batch is the first to merge once built and checked in game.

### Order the owner set (2026-11-19, third pass)
Frozen, Toxic, Magnetic, Archaion (the keep), Asterion, Draugr, Dwemer, then the rest. **Every room gets its own script** in `tools/rooms/<set>_<room>.py`
(design in the header, built with `hand_kit.py`); a *palette re-skin of one layout across sets was tried and thrown away on 2026-11-19: the owner called it bland.*
Each room needs its own story and plan, not a template.

**Toxic (0.305.0)**: all 8 arena files by hand (`tools/rooms/toxic_*.py`): Decontamination Plant (court), Control Room (b), Pump Station (c), Checkpoint (entrance),
Furnace Hall (guardian), Reactor Hall (boss), the Silo and the Silo after the bomb (arena, arena_b). Owner rules learned the same day: the Toxic floors must read as
**cave ground** (broad patches of a close tone, rock humps, wall bumps, stalactites: `tools/rooms/toxic_dress*.py`, hand coordinates per room) and **no office props in a cave**
(no lecterns, redstone lamps, brick stairs, cauldrons: `toxic_kit.finish` swaps them). Not yet shot in game; the rest of Toxic (non-arena rooms) is untouched.
Next in the owner's order: Magnetic, Archaion (the keep), Asterion, Draugr, Dwemer, then Copper, Sanctum, Tomb; then every set's non-arena rooms.

**0.306.0**: (1) **Frozen water**, a new fluid only the Frozen Prison places (`memory/FrozenWater.java`; id `groidcinematics:frozen_water`): standing in it raises the freeze
(powder-snow frostbite, damage when fully frozen), applies Slowness III and drags movement, thick (slow flow, short reach). Its textures are animated, made from the vanilla water
frames (`textures/block/frozen_water_still|flow`, built with the codixel core; **v1, awaiting the owner's approval of the look**). Pools are sealed in the floor
(`tools/rooms/frozen_pools.py`): the Cistern, both Reservoir arenas and the Chapel's font. (2) Acid sumps in more Toxic rooms (same tool). (3) **Magnetic**: all 8 arena
files by hand (`tools/rooms/magnetic_*.py`): Lodestone Yard, Sorting Floor, Spindle Hall, Works Gate, Foundry (lava trough, sealed), Coil Works, the Pole and the Pole after the
rock fell; cave dressing in `magnetic_dress_all.py`. In-game shots still owed. Next: Archaion (the keep), Asterion, Draugr, Dwemer, then Copper, Sanctum, Tomb.

**0.307.0 / 0.308.0**: Archaion (Parade Ground, Stelae Hall, Catacomb Crossing, Keep Gate, Silent Vault; it has no boss files) and Asterion (Bull Ring, Thread Hall, Minos Garden,
Labyrinth Gate, Hall of Horns; no boss files) by hand, scripts `tools/rooms/archaion_*.py`, `asterion_*.py`. Draugr: only `flow_court` (the Moot Ring) is done; `draugr_kit.py` is
written. Next: the rest of Draugr (court_b, court_c, entrance, guardian, boss), then Dwemer, Copper, Sanctum, Tomb; then every set's non-arena rooms; in-game shots owed for all.

## 9. Redo of the other session's arenas (2026-11-19)

The owner did not like a parallel session's hand pass over 33 arena files (Frozen except the Exercise Yard; Toxic, Magnetic, Archaion,
Asterion; Draugr's flow_court): bookshelves set into outer walls, flat brick boxes, no story. Each is being rebuilt again by this method,
from the room's template before that pass (`git show 07d331048:<path>` keeps the jigsaws). Each rebuild's script is kept in
`tools/hand_builds/<set>_<room>.py` so the coordinates chosen are on record. Done: Frozen flow_court_b (Question Hall), flow_court_c
(Frozen Cistern: a pillared cistern whose lake froze, a fallen pillar in drums, a well chain to a frozen bucket, the north inlet frozen
mid-fall, the glacier through the east wall). Then the rest of Frozen: flow_entrance (Intake Hall: four gates under a cross vault, the warders' counter round a caged fire, a
corner for each step of intake: holding pen, shackling bench and anvil, the wash with a frozen trough, confiscated belongings under a
cracked vault), flow_guardian (Wardens' Hall: a tall nave on two arcades with low aisles, the warden's seat on a one-step dais with
caged braziers, one chandelier hanging and one fallen, the armoury aisle, the long-table aisle crushed by the glacier), flow_boss
(Frozen Chapel: a vaulted nave, an apse up one step whose window the glacier came through as a frozen cascade onto the altar, pews
only at the back, a fallen vault bay, graves in the west aisle, confessionals and a toppled saint in the east), boss_arena/_b (the
Binding Hall: a domed round hall, twelve piers whose chains held one prisoner to a centre post, the post split and the chains
snapped, two piers torn down, the glacier at the north-west with the guard frozen in it; _b mirrored, a quarter of the dome down).
The dome's ring of stairs takes the game's corner shapes (`H.stair_shape`) so the bends join. Left: Toxic, Magnetic, Archaion,
Asterion, Draugr flow_court.

## 10. Copper Works arenas (0.314.0, 2026-11-19)

Scripts `tools/rooms/copper_*.py` on `tools/rooms/copper_kit.py` (the palette, `gate`, `post`, `hang`, `round_hall`, `panel`, `finish` = connect + shell + trim + seal leaks). Each script takes the
template (`git show de510456f:GroidWorld/src/main/resources/data/groidcinematics/structures/copper/delve/<room>.nbt`) and an output path. All pass `hand_room.py lint`; `room_check` reach 92-99% on the
square rooms (the rest is roof/rib tops). **In-game shots owed for all seven.**

| file | room | story and parts |
|---|---|---|
| `flow_court` | **the Casting Floor** | a casting bed sunk one step (tile floor, flush stairs on the gate axis) with two cooled copper bars and a third still glowing (magma); a gantry bridge on rails with its ladle on chains; wall bays of lit blast furnaces under copper hoods, a tool niche, an oxidised plate, the ingot store, a bay the wall let go; ingot stacks and crucible stands as cover; slag spilled SE |
| `flow_court_b` | **the Stamping Mill** | two rows of three drop-stamps (bed, anvil die, four guide posts, copper ram on an iron-bar shaft), one ram jammed halfway, one dropped through its die; a grate catwalk 5 up along the north wall (five-step stair, top step flush) over the die racks and a coal bunker; a leaking quench trough and belt bay south; copper drive-shaft pipes under the roof |
| `flow_court_c` | **the Verdigris Cistern** | a square tank (knee-deep water) crossed by two oxidised causeways meeting at an island with the valve post (copper column, rods, iron-bar hand wheel); four oxidised columns in the water; verdigris plates above a dark footing; a pipe run from the east wall; the SE corner dropped (heap, broken roof) |
| `flow_entrance` | **the Tally Hall** | a cross of four arms round a tiled ring; a copper balance beam with two pans (the west one weighed down to the floor under ingots); four quarters behind low walls: tally counter, tool lockers, lamp store, cooling pit (grate over lava) |
| `flow_guardian` | **the Annealing Hall** | a tall nave on two arcades with low aisles and clerestories; the annealing furnace in the north wall (lava mouth, copper hood, oxidised chimney) with blast furnaces and a one-step dais; west aisle cooling racks, east aisle a quench channel under bars; a crane bridge on rails; a lamp ring fallen; the SW pier down in drums |
| `flow_boss` | **the Beam Engine Hall** | (redone in 0.315.0, see section 16) |
| `boss_arena` | **the Heart Engine** | round foundry r37: the crucible (lava pool in an oxidised chimney ring with arches, rising through the dome), a tile island, a moat of lava under grate (the floor, glowing) cut by four tile bridges, a 12-up gallery of grate on sixteen posts with a bank of lit blast furnaces behind it, two ladders at the back, ribs and lamps under the dome |

## 11. Magnetic Caves arenas (0.317.0, 2026-11-19)

Redo of the earlier thin pass (section 9's "left" list). Scripts `tools/rooms/magnetic_*.py` on `tools/rooms/magnetic_kit.py` (galena bricks/pillars, scrap plate, red and blue bands as the two poles, `drip` spires, `mound` heaps;
helpers from `copper_kit`). Templates: `git show 07d331048:GroidWorld/.../magnetic/delve/<room>.nbt`; run `python tools/rooms/magnetic_<room>.py <template> <out>` (`magnetic_arena.py ... b` for the variant). All pass `lint`; **in-game shots owed for all eight.**

| file | room | story and parts |
|---|---|---|
| `flow_court` | **the Lodestone Yard** | gantry crane on four galena legs, its scarlet magnet over the lodestone heap (ore with energized galena); scrap heap west, ore bins east; wall bays: dock, scrap chute, workshop, cave breach, magnet cabinet |
| `flow_court_b` | **the Spindle Hall** | a sunk levitation-rail channel gate to gate (stairs up at both ends); two rows of spindles with a roof gantry; three caged coil stands north; spool store and the fallen crane south |
| `flow_court_c` | **the Sorting Floor** | round sorting table with three rail lines to the gates; a sorting beam with magnets over scarlet (N) and azure (S) bins; overseer's booth NE, weighbridge NW, reject heap against a breach SW |
| `flow_entrance` | **the Works Gate** | cross of four arms round a square pass with the polarity dial inlaid and two pylons; gatekeepers' post W, tally walls N, carriers' bay E, the cave coming in S |
| `flow_guardian` | **the Foundry** | lava trough (sealed in plate) with two flush bridges, furnace mouth and chimney N, crane rails and ladle, pylons, iron ingot stacks, cave pressing in E |
| `flow_boss` | **the Coil Works** | round hall r33: the great coil (3x3 galena tower, energized rings, tesla), eight pylons, ring beam and ribs to a collar, field-line rings in the floor, four coil stands, eight bays, a fallen dome fragment |
| `boss_arena` | **the Pole** | round r37: scarlet and azure poles to the dome, field-line arcs inlaid, a great rock held above the middle by the field |
| `boss_arena_b` | **the Pole after the rock fell** | the rock a heap in the middle, its crater in the dome, scarlet pole snapped with its drums rolled SW, cracked floor |

**0.318.0 (v2 of the above, the owner called v1 barren and its blocks nonsensical).** Every room now has: fat galena piers (2x2, plate collars, energized stripes) carrying real structure (crane rails, bridges, trolleys whose chains reach a beam and end in a magnet; `hoist`, `rib`, `fat`), magnets only ever on an activator on a plinth (`mag`), a brick footing with a stair cornice and flush pilasters with magnetic lights (`rect_walls`, `panel`), hand-placed rubble and rock outcrops (`rubble`, `outcrop`), scaffold watch posts, bays with working machines (blast furnaces, grindstone, tesla banks, quench tanks), and no floating pieces. The v1 mistakes to avoid: single-block pillars as "posts", magnets hanging with nothing above them, bands of concrete floating on walls, flat unbroken brick faces, empty centres.

## 12. Toxic Caves arenas, v2 (0.319.0, 2026-11-20)

Scripts `tools/rooms/toxic_*.py` on `tools/rooms/toxic_kit.py` (cinder-block piers with chiseled caps, radrock-brick footing and stair cornice, rusted plate beams, rusty scaffolding and rebar, acid, uranium rods on chains as the light, waste puddles, sulfur,
`ground` for cave-floor patches, `outcrop`/`rubble` for rock, `tank` for acid cisterns, `watchpost`). Same rules as the Magnetic v2 entry: nothing floats, every chain reaches a beam, no office props, no lanterns. Templates: `git show 07d331048:...toxic/delve/<room>.nbt`.
The two stale blanket dressing scripts (`toxic_dress*.py`) are removed. All pass `lint`; **in-game shots owed.**

| file | room | story and parts |
|---|---|---|
| `flow_court` | **the Decontamination Plant** | two kerbed acid troughs with flush plate bridges and pipe runs on cinder piers with hung rods; changing booths (one let go) down the west; a scaffold gantry deck NE; the cave-in SW with sulfur and a seep |
| `flow_court_b` | **the Control Room** | the supervisors' house (barred window, patched plate roof), console desk rows with ore dials, status board, ductwork with a burst pipe and a waste puddle, rails and rods |
| `flow_court_c` | **the Pump Station** | acid lake, island pump house with a roof stair and a crane beam with a drum, three catwalks (west one dropped), rock columns in the lake, sulfur SE |
| `flow_entrance` | **the Checkpoint** | guard booth with a siren pole, four windmill barriers, a gantry with the scrap sign (a bare twin south), queue rail, drum stacks, the SW corner cracked open |
| `flow_guardian` | **the Furnace Hall** | uranium furnace stack through a plate funnel in the roof, ring road, eight piers and a square ring beam with rods, four acid cooling tanks, the sealed hatch with a siren, the rock fall NE |
| `flow_boss` | **the Reactor Hall** | vessel on an island in an acid moat with four bridges, three cooling tanks, the crater NW with a waste pool, a control deck on the north wall with two stair flights, a truss roof with rods |
| `boss_arena` | **the Silo** | round shaft: pad with the bomb, acid moat and four bridges, ring beam on eight piers with a crane bridge and hook, doors overhead with ore seams, twelve piers, bays |
| `boss_arena_b` | **the Silo after the bomb** | the pad a crater with a waste pool, the crane bridge fallen, the ring beam broken in three places |

## 13. Accessibility pass (0.323.3, 2026-11-20)

The owner found impassable places (stairways blocked, fences closing a way, steps 2+ blocks high). `tools/room_access.py` walks every room from its doors
with one-block jumps allowed (as in game) and reports real floor (2x2, headroom 3, under a ceiling) no walk reaches, with the reason: `step N high`,
`fenced`, `drop: no way back`, `no link`. `tools/room_unblock.py` repairs the clear cases and keeps an edit only if the re-walk proves it: a stair
ramp of N cells (stairs on full blocks) up a step of 2..6, or a gap (two cells) cut in the fence/wall/bars line. Run on all 11 sets: 215 repairs in 75 rooms.
Left for hand work: `no link` patches (ledges, lofts and islands: decorative or needing a design call), `drop: no way back`, and ramps over 6 high.
Run `python tools/room_access.py <folder> -v` after any room change; it should list no `step` or `fenced` patch.

## 14. Soul Sanctum arenas (2026-11-20)

Scripts `tools/rooms/sanctum_*.py` on `sanctum_kit.py` (soul slate bricks/tiles, pillar piers and ribs, pale inlay, soul glass, soul magma under netherite grate, ectoplasm,
stacked bones, bone fences, skull candles, soul lanterns on chains, the mod's gargoyles). Template = the file on master before replacing. All pass `lint`; **in-game shots owed.**

| file | room | story and parts |
|---|---|---|
| `flow_court` | **the Ossuary Court** | three rows of fat piers with ribs, bone-packed shelf niches, two cremation pits (grate over soul magma), west bier row (one tipped), east reliquary, bone cairns, fallen SE vault with an ectoplasm seep |
| `flow_court_b` | **the Weeping Gallery** | an ectoplasm channel crossed by one flush bridge, two pillar rows with ribs, six gargoyles, the judge's bench on a dais, a fallen pillar in drums |
| `flow_court_c` | **the Ectoplasm Cistern** | square lake kerbed in low walls, three causeways to a pale island with a sealed gargoyle, the east causeway collapsed, drain, gargoyle spouts |
| `flow_entrance` | **the Gate of Names** | cross of arms round a pale ring and plinth; quarters: registry, shrine, lantern store, toll pit |
| `flow_guardian` | **the Reliquary Nave** | nave on two arcades with low aisles, apse dais with the sealed gargoyle seat, bone biers west, fallen bay east |
| `boss_arena` | **the Treacherous Ring** | round r47 under a stepped dome, 16 piers, ring beam, ribs, magma trench with four bridges, 16 gargoyles |
| `boss_arena_b` | **the Ring after the fight** | bridges broken, piers down in drums, ring beam gapped, cracked floor |

## 15. Cursed Tomb arenas (2026-11-20)

`tools/rooms/tomb_kit.py` maps the Sanctum kit's block names to sandstone (cut sandstone walls, smooth sandstone floors, chiseled sandstone columns, cut red sandstone trim, red sandstone
rubble, gold idols, amber glass, bone blocks, magma pits, water for the ectoplasm), so `tomb_court|court_b|court_c|entrance|guardian.py` are the Sanctum scripts in the Tomb's
palette: the same bones of a room, so **a later pass should give each a story of its own** (an embalming table, a scale of judgement, an oasis, a jackal throne).
`tomb_arena.py` builds the round halls from the template size: mode `a` the Burial Chamber (`boss_arena`, 75), `b` after the fight (`boss_arena_b`), `c` the Sun Chamber (`flow_boss`, 69,
no trench, a round dais with the king's sarcophagus). All pass `lint`; in-game shots owed.
## 16. Boss rooms, lava, hallways (0.315.0, 2026-11-19)

**A boss room must stay open in the middle.** The boss is brought in at the room's measured `spot` (`tools/room_meta.py`, `Arena.Space`, `Floor.arenaSpot`): the middle of the largest square of
level floor with nothing on it and 4+ of head room, then searched outward for a cell where the boss's whole body has no collision. `RoomMetaTest` needs `clear >= 36`, `head >= 12` for a
theme's `boss_room`. So: nothing stands in the middle (radius 27 of a round hall), floor inlays are flush (same y), what hangs over it ends 17+ up, and every machine is on the rim.
Re-run `python tools/room_meta.py` after any room change (RoomMetaTest fails if stale; it takes several minutes).

**flow_boss, the Beam Engine Hall (Copper's boss room, the Relic Annihilator).** Open round hall r33, dome 20-26: a great gear inlaid flush in the floor (toothed ring, six spokes, hub);
four forge stacks on the diagonals (oxidised copper ring into the dome, lava pool inside, glass viewport toward the room) each feeding two molten channels along the foot of the wall;
the flywheel on the north wall; two great pistons east and west; eight machine posts, a ring beam, eight ribs to a crown ring, a hanging piston head over the middle (underside 17 up).

**Lava, contained.** Rules (checked by `python tools/rooms/copper_kit.py <room.nbt...>` = `contain_check`, also run at the end of every copper script):
- Lava is a source cell in the floor row (y=1) with the base (y=0) solid under it; never at y=0 (nothing is known under the template) and never over air.
- Every side of every lava cell (same y) is a solid full block or more lava: a kerb, a cap at each end of a channel, a wall. **Iron bars, slabs, stairs, trapdoors, chains, ladders let a fluid
  through or away**: a lava mouth behind bars (the guardian's furnace did this in 0.314.0, now glass) leaks. Glass is a full block: use it for a viewport.
- Air above is fine (a source does not spread up). Spawn markers stay clear.
Lava now in: Casting Floor (molten trough S), Stamping Mill (dross channel under the catwalk), Tally Hall (cooling pit, open), Annealing Hall (furnace mouth behind glass), Heart Engine (open moat
with four bridges, crucible pool), Beam Engine Hall (stacks and channels). Hallways: `slag_duct` (13x9x17, doors N and S: a channel down the middle row in two pools split by a stone crossing)
and `slag_well` (13x9x13, doors W, E, S: a lava pool in the north alcove), both passages in `themes.json`, `tools/rooms/copper_hallways.py`.
The existing `slag_run` (a miniboss court) is untouched.
