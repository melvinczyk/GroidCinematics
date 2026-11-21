# The dungeon overhaul of 2026-11-11: grand rooms, finds, hazards, shrines, text, the bank

Branch `claude/delve-overhaul-3`. The owner's brief: large rooms first (they had no tie to their set, no reason to exist, flat ground, and stood a block
over the floor), then rooms that are worth exploring, rewards that look like rewards, no paragraphs over the hotbar, and a bank of Fragments between
runs with a shop to spend it at the start.

## 1. The audit of the grand rooms (every one viewed with the structure MCP)

A grand room is one of Raldbthar's footprint (`Flow.GRAND_AREA`); every floor has one or two (FLOW.md "Grand rooms"). There were 26.

**The float.** `cave_wrap.wrap` set a structure whose bottom layers are not 80% solid (`ground_of` = 0: most pieces, their footprint is not a
rectangle) with its layer 0 at `G + 1`, one over the cave's ground: every such building stood on the ground with a block of air under its walls'
gaps and a step up at every door. 19 of the 26 were built that way. Fixed: layer 0 replaces the ground block (`base = G`). The cave floor round
them now rolls in swells of a block (each rise a slab or a stair, never a hop), clear of what stands and of the doorways.

| set | room | source | verdict |
|---|---|---|---|
| Toxic | ancient_lab | Travel Optics' laboratory dome | **replaced**: a sci-fi deepslate ring on a flat field, nothing of Alex's Caves |
| Toxic | radiation_lab | Travel Optics | **replaced**: hazard stripes and teal panels (the set's rule is no hazmat stripes); flat |
| Sanctum | void_cathedral | Travel Optics (purpur, the End) | **replaced**: an End cathedral in a soul cave |
| Sanctum | darkest_altar | Call From The Depth | **replaced**: a plain deepslate ring, nothing of the Nether Expansion |
| Copper | thunder_court | Thunder Relics | **replaced**: blackstone and a purple block, no copper |
| Magnetic | artificer_works | Lost Architects | **replaced**: a pink timber workshop in galena |
| Magnetic | marble_forge | Call From The Depth | **replaced**: quartz marble cylinders |
| Tomb | catacomb_maze | Call From The Depth | **replaced**: 133 across of identical one-wide cells (clear 6), one level |
| Tomb | sunken_library | Call From The Depth | **replaced**: a deepslate library under a flat sandstone lid |
| Stone Labyrinth | tower_ruins | Call From The Depth | **replaced**: four empty drums on a flat floor |
| Keep | fallen_castle | Antarchy's castle | **replaced**: a sandstone-and-gold castle of another world |
| Keep | prison_cavern | Call From The Depth's ancient prison | kept (a keep's deep prison), float fixed, ground rolled |
| Asterion | toreterror_arena, basilisk_lair | Antarchy | kept (a bull's arena and a beast's pit fit the Minotaur's labyrinth), float fixed |
| Copper | copper_workshop | More Bosses' copper workshop | kept (copper, the set's own language), float fixed |
| Frozen | frost_pits, glacier_halls | Dungeons Enhanced, Epic Structures ice rooms | kept (the set's other ports are the same family), float fixed |
| Stone Labyrinth | ruined_prison | Antarchy | kept (cells and passages: a labyrinth's quarter), float fixed |
| Dwemer, Draugr | raldbthar, blackreach, observatory, spires, fort, bastion, churchyard, stone circle, watchtower | Mebahel (the sets' own source) | kept: they are the set; the cave ones rebuilt with the float fix |

## 2. The new grand rooms (`tools/grand_caverns.py`, `tools/make_grand_caverns.py`)

The engine draws a cavern as a **height map**: terraces with cliffs, a basin of the set's fluid with a sloping shore, ramps a block a step between
levels, rolling ground (soft cells never more than a block from a neighbour, every rise softened into a slab or stair). The ceiling domes from head
height at the walls to well over the middle and never comes within four of anything built. **Landmarks** are structures of the set's own source
mod, set on a levelled pad so their bottom layer is the floor (nothing floats). **Doorways** open at the height of the ground they meet, so some rooms
are first seen from an overlook. Every room passes the strict walk check (`delve_kit.check`, no jumps; a landmark's own ledges are its builders').

Every room has, besides its fight: a **find** on its high ground (`find tier=...`), a **grotto** hidden inside a terrace behind a crack a body wide (a
secret find that only rises when the player comes near), most have **hazards** (`hazard kind=...`), and two or three ways between their levels.

| set | room | landmark (source mod) | what is in it |
|---|---|---|---|
| Toxic | acid_sump | Alex's Caves `toxic_ruins_11`, `_9`, `_7` | an acid lake, a ruined block on the west terrace, a pump house on the north overlook (the north door opens onto it), a quonset hut on a mound, a rusted catwalk over the acid with a gap rusted through, fume vents, a drum cache in the mound |
| Toxic | fallout_crater | `toxic_ruins_10`, `_8`, `_6`, `_2` | a crater 11 deep with acid at its bottom, ruins round its rim at three heights, a scaffold climb, a store under the north-west terrace |
| Sanctum | ossuary_hollow | Nether Expansion `mega_fossil/camp_1` (ribcage and diggers' camp), `fossil_2..4`, `chapel`, `roof_brazier_fort`, street lamp posts | a soul-sand valley, bones half sunk, an ectoplasm pool with soul fire, the chapel up a lamp-lit ramp, a reliquary in its terrace |
| Sanctum | brazier_terraces | `staircase`, `roof_brazier_fort_secret`, `roof_brazier`, `devils_bluff`, gazebos | three terraces of a ruined quarter, a soul-slate bridge over ectoplasm, a cache behind the top terrace |
| Magnetic | lodestone_chasm | Alex's Caves `magnetic_ruins_5..8` | a chasm 9 deep north to south, ruins on terraces each side, two scrap bridges, floating rock, a sunken floor at the chasm's end |
| Magnetic | field_hollow_deep | `magnetic_ruins_0..3` | rings of terraces rising to a galena mound, a find at its top, floating boulders |
| Tomb | buried_pyramid | Dungeons Enhanced `desert_temple` (whole), `deep_crypt/tombs` in sandstone | a pyramid in a sand cave, an avenue of obelisks, a sunken court, mastabas on the west terrace, a robbers' cache |
| Tomb | necropolis_steps | `deep_crypt/large_tomb`, `tombs`, `treasure` in sandstone | four terraces of tombs stepping up, obelisks, the king's cache in the top step |
| Copper | copper_vein | (built) a smelter tower of brick and waxed copper | ore-crusted walls, a quench pool, the tower on a rise (a ladder to a find), the foremen's terrace |
| Stone Labyrinth | broken_maze | (built) the maze's walls in pieces | three levels of broken maze, a fallen colonnade, a sunken pool, a sealed cell |
| Keep | fallen_keep | (built) the keep's broken tower | the tower on a crag, ward walls in pieces, the collapse's chasm (a rare find at its bottom), soul lamps in the rock |

The Copper Works', the Labyrinth's and the Keep's source pieces (Trials' chambers, DNL's labyrinth rooms, the keep's own) are closed rooms with a shell:
looked at (`chamber_tower`, `chamber_of_honour`), they read as a block in a cave, so their landmarks are built in the set's language instead.

Toxic rules kept: no lanterns, no radon lamps, no stripes; light from uranium ore in the rock; pipes are lightning rods run along the rock; the ruins
are the mod's own.

## 2b. The sets' language

- **Toxic corridors** are tunnels now, not halls (`themes.json` `corridor.cave`, `Floor.caveDress`): radrock walls that bulge in, a roof that drops
  and hangs knobs of rock, acidic radrock patches on the floor, uranium ore set in the rock for light (no lanterns), sulfur clusters on the walls, a
  pipe (lightning rods) run along the roof's corner on the straights. The walkway always keeps three cells clear. The Magnetic Caves' corridors are
  tunnels the same way (packed galena, energized galena lamps, neodymium nodes).
- **The Sanctum** was 87% one block (`soul_slate_bricks`, 1.1M of 1.3M Nether Expansion blocks). `tools/sanctum_variety.py` weathers every
  Sanctum room in broad patches (never speckle): cracked and etched soul slate bricks, gilded basalt bricks low in thick walls, etched tiles and
  pale soul slate where floors meet walls. Its grand rooms add what the set never used: bone cortical, wither bone, stacked bones, soul swirls,
  sorroweed, soul torchflowers, nightspores, twilight vines, ancient and soul pyrite lanterns, shroomnight, soul magma, eight kinds of gargoyle,
  ancient candles, ectoplasm, soul path, the mod's lamp posts, braziers, gazebos, chapel and fossils.
- **Every other room** got a find where a player has to go out of the way (`tools/add_finds.py`): three rooms in five, on the highest floor reached
  if it is three or more up (six or more: uncommon), else at the cell furthest on foot from every doorway.

## 3. Finds and hazards (memory/delve/Delve: `features`, `find`, `secrets`, `hazards`)

Data markers any room may carry (delve_kit `Room.event`, or `Cave.find` / `Cave.hazard` in the engine):

- `find tier=<common|uncommon|rare|special|major> [secret=1]`: a reward shrine rises there when the room is first entered (a fight room's when it is
  won). A secret one rises only when the player comes within five blocks, with a resonance that turns the head. Pays: common 6+depth Fragments,
  uncommon 14+2·depth, rare Fragments and a pick of gear, special Fragments and a relic, major Fragments, a boon and vault gear.
- `hazard kind=<fumes|soulfire|cold> r=<n>`: breathes all the time (seen before it is stepped in) and bites while the player stands in it: fumes
  poison (green haze, a hiss), soul fire withers, cold slows and freezes.

## 4. Rewards in the world (`Reliquary`, 2026-11-12; supersedes the shrine blocks below)

The owner's call: a reward is opened on purpose, never by walking over it, and must look fun to find, not a barrel or a block of deepslate. Now no block
is placed at all. What a reward gives hangs in the air over the spot, turning and bobbing, glowing in its tier's colour; under it a gem of its tier
turns on its point; shards of the tier circle it; rare, special and major ones stand in a slowly turning cage of stained light. **Right-click (or hit)
it to take it**: an interaction box round it answers; it bursts (end rods, fireworks, a flash for rare and up) and the pick menu opens as before.
Everything is display entities (`Reliquary.raise`, animated by `Reliquary.animate` every 10 ticks with client-side interpolation), so the room's blocks
are never touched. The tier particles and beams of `Shrines.breathe` stay, so a rare find is still seen across a cavern.

| tier | gem | shards | cage | glow |
|---|---|---|---|---|
| choice (boons, routes, services) | amethyst | - | - | lilac |
| common | raw gold | 2 gold | - | pale gold |
| uncommon | emerald | 3 | - | green |
| rare | diamond | 4 prismarine | light blue | sky |
| special | crying obsidian | 6 amethyst | purple | violet |
| major | gold | 8 gold | yellow | gold, the reward hangs larger |

### The old shrines (`Shrines`, before 2026-11-12)

The chiseled-deepslate block with an icon is gone. Every pedestal is a small shrine of a **tier**; the four diagonals hold its furniture (the four
sides stay open, so it is always walked onto), and all it changed is put back when it is taken.

| tier | base | furniture | breath | used for |
|---|---|---|---|---|
| choice | polished deepslate | - | enchanting glyphs | boons, routes, services |
| common | barrel | lit candles | wax glints | a cache, a shop's ware, a common find |
| uncommon | chiseled polished blackstone | lanterns | green motes | a sealed cache, the coffers, a relic for sale, the starting shop |
| rare | gilded blackstone, a blackstone inlay | soul lanterns | a blue beam 7 high, a chime | a trial's prize, a rare find |
| special | crying obsidian | amethyst clusters | reverse portal, a resonance | the optional boss's challenge, secrets |
| major | gold block, a gilded inlay | end rods | a gold beam 14 high seen across a cavern, a bell and totem burst when it rises | the vault, major finds |

Taking one plays its own sound (barrel, chest, amethyst, ender chest, a challenge fanfare).

## 5. Text over the hotbar

Rule: a word or two, only for what the game cannot show. Removed (a sound or particles instead): the goal's description and "The doors are barred"
(the doors' sound), squad and leader hints, the optional boss's and the shrine's sentences, "Something waits at the end", "Choose the way down",
round-won prompts, "The room mends you" (hearts), "It was trapped!" (the wither cry), the hunter's warning (a warden's breath), pylon and circle
endings, spawner counts, "It learns", "It calls for aid" (a horn), "It can be hurt again" (a shield break), Second Wind (totem). Shortened: the
floor line ("Floor 2 · Frenzy"), "Need 40" for any price, "Needs a key", "Hunted", "+1 heart", "+5 Points", "Break the chant", "Break the
wardstones", "Break the spawners", "Find a safe circle", "3 left". Pedestal labels are a name and a number.

## 6. The bank and the starting shop (`Bank`, `BankTest`)

Audited first: a run lost kept a quarter of its unspent Fragments (`Remembrance.carried`), and it was poured into the next run's purse whole; a win or
a leave kept none. Points (Echoes) were and stay kept whole (`Remembrance.echoes`, only ever added to at the end and spent on unlocks).

Now: **every run, however it ends, adds a quarter of the Fragments it still holds to the bank** (`Bank.afterRun`, rounded down; the other three
quarters go). The bank adds up across runs and is not poured into the next run. At the entrance, beside the Unlocks and Class pedestals, the
**starting shop** shows what the bank can afford (uncommon shrines labelled with their price): **Boon** 30, **Gear** 45, **Relic** 70, and the
**Purse**, which draws up to 50 banked Fragments into the run one for one (never through the run's Fragment multiplier). A buy takes its price from
the bank and saves it before it gives anything; each is bought once a run; nothing shows that cannot be paid.

## 7. The Delve mechanic: review and what changed

Read: `Delve`, `Flow`, `Layout`, `Plan`, `Floor`, `Fight`, `Director`, `Spoils`, `Remembrance`, OVERHAUL.md, delve/ROGUELIKE.md, FLOW.md.

What it is: a run of floors from an orb, each floor a spine of stops (fights never two running, halls, side rooms, a miniboss two-thirds along,
the guardian or boss at the end) fitted from the set's rooms; the way to the end bars until a quota of fights is won; between floors a route choice
(mutators, rich routes); a clock and the Dread (a hunter after too long); Fragments are run money, Points permanent.

Weaknesses found, and what this pass does about each:

1. **Exploration paid nothing reliable.** Quiet rooms were a coin flip between a roaming pack and a cache in the middle of the room. Now rooms carry
   authored finds on their hard ground and secrets inside them; the grand rooms each hold three or four, so leaving the spine pays.
2. **Rewards were invisible.** A grey block. Now a shrine whose tier reads at a distance (section 4).
3. **Nothing in the room's ground mattered.** Hazards now make ground a choice (cross the fumes or go round by the catwalk).
4. **The run economy had no decision at the start.** The carried Fragments were simply added. Now the bank is a choice: spend it on a boon, gear, a
   relic, or draw it as Fragments, or keep it for a bigger buy later.
5. **Too much reading.** Section 5.

Proposed, not built (they change the run's balance and want the owner's call):

- **Depth by choice.** At the floor's end, an optional deeper stair (a harder floor, the bank's share for the run raised from 25% to 35%), so risk
  pays into the bank, not only into the run.
- **Secrets as keys.** A secret find that is a vault key, so the vault rooms (now major shrines) are reached by exploring, not only by elites.
- **Hazard rooms as fights.** A room whose fight is to hold a place in a hazard (the fumes rise each wave).

## 8. Re-running

```
python tools/make_grand_caverns.py [room ...]          # the 11 new rooms
python tools/make_cave_ports.py                         # the kept cave ports (float fixed)
python tools/make_mebahel_rooms.py dwemer_observatory dwemer_spires draugr_fort draugr_bastion barrow_churchyard barrow_watchtower barrow_stone_circle
python tools/sanctum_variety.py                         # after make_sanctum_rooms.py
python tools/room_meta.py && python tools/wire_flow.py && python tools/room_meta.py
```

## 9. Round 4 (2026-11-12, 0.206.0)

- **Arenas** (`tools/make_flow_arenas.py`): the entrance, guardian, boss and miniboss rooms of every set were one flat floor (the audit's worst: every
  run meets them). Now a terrace two to four blocks up rings the open middle, outside the square the room's boss needs (`Arena` clear squares, held by
  `RoomMetaTest`); stairs climb it on every side (top step flush); broken pillars and the set's rubble stand on it. Toxic and Magnetic arenas are rock
  caves, their walls wandering as far as the boss's square allows; Toxic lost its stone bricks and hazmat blocks for radrock, uranium in the rock,
  sulfur growth and pipes run up through it.
- **Lairs** (marker `lair tier= r=`): an elite of the set sleeps (smoke and its element's aura, a warden's breath) out of the way; come near and it wakes;
  kill it and a find of its tier rises where it fell. One per grand room.
- **Camps** (`Cave.camp`): a delver's last camp in each grand room, a cold fire, a bedroll, a light, a skull, the set's junk, sometimes a find.
- **Endure** (`Goal.SURGE`): hold one circle in the set's own bad ground until it fills; it bites while you stand in it, harder each wave, the haze rising
  to show it. Leaving drains it slowly.
- **The deep stair** (a route before the last floor): foes three depths harder, one more elite; once taken, the run banks 35% of its Fragments instead of 25%.
- **Secrets as keys**: the first secret found on a floor with a vault drops the vault's key.
- **A crash refunds the starting shop**: a run cut short (disconnect, crash) gives the bank back what its shop took, as the orb is refunded.

## 0.244.0 (2026-11-14): light, a reason to explore, Fragments

- Every grand room is lit by a grid of lit four-candle clusters, one per eighth cell (`Floor.lightGrand`).
- Finds are scattered to a grand room's far corners, farthest-point spread, one rare among them (`Delve.hunt`, once, when its finds are due).
- Fragments doubled (`Delve.BASE_FRAGMENTS`).
- Hall foes: quiet-room packs 10/18/28 % (passage/hall/explore), smaller and softer (two depths down, budget x0.3); lurkers, patrols and wanderers (cap 3 + floor, forty quiet seconds) fewer.
- The 19 textures scaled down by the jar diet (Cinder bosses, trophies, lightning, shockwave) are back at full size; `tools/shrink_textures.py` no longer scales anything.

## 3. Interior ports are their own room (2026-11-16)

The owner: a big port must never be "a huge box with the structure sitting in the middle" that a player can walk round; the room goes straight
into the structure. `cave_wrap.enclose` (used by `make_lab_rooms.py` for all 16 Travel Optics lab rooms and by `make_cave_ports.py` for
`enclose=True` rooms: prison_cavern, toreterror_arena, basilisk_lair, copper_workshop, ruined_prison) keeps the source's own shell (in the
set's rock), fills every empty column, the air outside the shell and every pocket no doorway reaches with rock, roofs it, and cuts each doorway
as a tunnel straight in to the first floor inside. `wrap` (a cave round the piece) stays only for outdoor buildings (the Mebahel forts, churches,
towers, stone circle) and the multi-piece ice clusters (frost_pits, glacier_halls). Rooms that lost floor this way lost the roles they can no
longer measure for (themes.json). Zaevorath's lab is exempt from the boss-room size test: he never moves.

## 0.290.0 (2026-11-18): crater-style caverns only, loot on fixed spots, nothing glows

- **Cut** every ported landmark room that was not the crater's kind: prison_cavern, deepslate_crossvault/rotunda, basilisk_lair, toreterror_arena, copper_workshop,
  frost_pits, glacier_halls, ruined_prison, zaevorath_lab. The Mebahel sets' own rooms (Dwemer, Draugr) stay.
- **Rebuilt without ported structures** (the references are not on every machine and the landmarks read as a block in a cave): acid_sump, ossuary_hollow,
  brazier_terraces, lodestone_chasm, field_hollow_deep, buried_pyramid, necropolis_steps: terrain, basin, ramps, dressing, hazards, lairs, camps stay.
  New: `bull_pit` (Asterion), `glacier_gorge` (Frozen). `fallout_crater` is untouched (the model for the rest).
- **Loot spots are authored.** A grand room's `find` markers are its loot (ledges, grottos, a crag's top); `Delve.hunt`'s random far-corner scatter now runs
  only for a grand room with no markers. Taking every spot raises the hoard on the highest one.
- **Nothing glows.** No glowing outline or full-bright on a reward, no beams, particles and chimes only within 6 blocks, secrets shimmer within 7, the key no longer glows.

## 0.291.0: built landmarks, zaevorath_lab restored

Every grand cavern now carries built landmarks (`ruin_hall`, `stepped_pyramid`, `colonnade`, `bridge` in `tools/make_grand_caverns.py`): broken halls with a find
inside, a stepped pyramid (Buried Pyramid, Necropolis), colonnades, a lake bridge (Glacier Gorge). `zaevorath_lab` is the Toxic boss room, not a grand room: it was
wrongly cut in 0.290.0 and is back.

## 0.292.0: second variants

`sunken_nave` (Archaion), `horn_court` (Asterion), `smelter_gallery` (Copper), `rime_hall` (Frozen), `warders_court` (Stone Labyrinth): every set now has two or
more big rooms. Refined: towers in ossuary_hollow and acid_sump, extra loot spots in bull_pit and glacier_gorge.

## 0.293.0

Buried Pyramid, Necropolis Steps and Field Hollow Deep gained colonnades and sandstone/galena towers. Blackreach (Dwemer) is owner-approved: do not touch it.

## 0.295.0: entrances and doorways

`make_flow_arenas.py` entrances are flat and mirrored (`mirrored()`: four daises with pillars, lamp posts at the doors, no random patches, no terrace);
`delve_kit.Room.door` is 3 wide x 4 high (lintel at +5). Only generated rooms got it (entrances, guardian, courts, bosses); the saved ports keep 3 high.
Door-to-floor audit (2026-11-18): in every set, doorway floor == interior floor in the saved rooms, so no systematic one-block offset there.

## 0.297.0: loot pools, garrisons, secrets

- **Loot pool** (`Cave.spot`, `tools/grand_secrets.py`): each grand room carries 16+ hand-placed `spot` markers besides its authored `find`s (about 22 candidates). `Delve.hoardSpots`
  picks six to eight each run (12+ apart where it can), rolls their tiers (two rare, one special, uncommon, common), hides about 40% till you come near. Spots pay double Fragments;
  taking all of them raises the hoard (major: boon, vault gear and a relic pick).
- **Garrison** (`Delve.garrison`): a grand room is entered full of foes: four to eight packs of three posted across the ground, two elites, all asleep on their posts until you come
  within 24 blocks. Each foe pays Fragments.
- **Secrets**: a vault (hidden chamber behind a body-wide crack in a terrace) in most rooms, a crypt (a chamber sunk four under the floor, stair down, bier and candles, two secret spots)
  in every room, a second lair each. Re-run: `python tools/make_grand_caverns.py <rooms>` then `room_meta.py`. `fallout_crater` and the Dwemer/Draugr rooms are untouched.
