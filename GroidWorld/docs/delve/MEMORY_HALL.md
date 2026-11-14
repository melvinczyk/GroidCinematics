# The Memory Hall: the memory bosses' hub

Built 2026-11-13. Memory bosses are fought one on one (the Memory Duel, `DUEL.md`: own gear, stats capped, the boss fixed) and chosen in a hub, the **Memory Hall**.
An orb whose memory is a boss (`MemoryRealm.Kind.TRIAL`) opens the hall instead of a single fight. The Delve and the Labyrinth are untouched.

![the Flame](memory_hall/hall_flame.png) Plan: `memory_hall/hub_plan.png`.

## The building

The owner's shrine schematic (`firelink-shrine-dsiii.schem`: a bloxelizer.com voxel build of the Dark Souls III shrine, 117 x 96 x 155), converted to 1.20.1
(tuff blocks to stone and andesite, the stray Cobblemon entities dropped) and edited: the voxeliser left the hall's middle and the thrones' aisle hollow under
their rim stairs, so they were filled to one floor; the Memory Flame (a soul campfire on a dais) sits in the middle; one shrine per memory boss. Every shrine is on a
pad a player can walk to and back from the Flame (checked by `tools/memory_hall/hubedit.py`). Structure `memory/hall`, placed once per world at (-58, 40, 4600) in
the memory dimension (clear of the run plots); positions and summons in `data/groidcinematics/memory/hall.json`. To rebuild it: `tools/memory_hall/hubedit.py`'s header.

The schematic is a fan copy of a FromSoftware level: fine in the pack, but it is not ours to publish on its own.

## Where each tier is

| Zone | Shrines |
|---|---|
| The Hall, round the Flame | Tier I: Copper Monstrosity, Marble Guardian, Agony Soul |
| Gatehouse (south) | Tier II: Deepest Spawn, Mech Monstrosity, Slopstrocity, Last of Deepslate, Draugr Overlord, Ice Sentinel, Fire Gargoyle |
| The Old Tower (north-west), on its landings as you climb | Tier III: Minotaur of Asterion, Lothric, Melkor, Abyss Watcher, Dead Horn |
| The thrones' aisle (north), down both sides | Tier IV: Soul of Cinder, Nightlord, Tide Sourcer, Time Eraser |
| The Far Tower's top (north-east) | World: the Devourer of Gods |
| The cliff path (south) | The legends (Tier IV pedestals): Herobrine, Notch, Null, Entity 303, Naeus, BlackBone; sealed (not ported): Thunder King |

Every ported boss with a boss bar is here except the KOTM kaiju and the Antarchy royals (the owner's call, 2026-11-13: they stay world beasts).

## A shrine

A stepped plinth in the hall's own stone, one design per tier (`TIERS` in `tools/memory_hall/hubedit.py`): steps on four sides up to the stone, a post with the
tier's light at each corner. Tier I stone bricks and white candles; II deepslate and soul lanterns; III polished blackstone, gilded corners and lanterns; IV
blackstone on gold with gold candles; World deepslate tiles, crying obsidian and end rods; sealed cracked stone, bars and cobwebs (owner, 2026-11-13: the
per-boss materials did not fit the bosses; the tier is what a pedestal says). Above each floats **the boss's head**, high over the stone, turning and bobbing,
lit as by day, a shimmer in its tier's colour under it (end rod, soul fire, flame, gold wax, portal): its trophy (the head cut from its own model,
`docs/TROPHIES.md`), shown by an item display. A sealed shrine holds a chain. No text hangs in the hall: walk up to a shrine and its name, tier and state (open, sealed, still forming) show in the action bar.

Heads made for the hall (each also a trophy now): all 26 above, built with `tools/gen_trophies.py add --part <head bone>` from the boss's own geo or Java model;
Lothric's from his Animated Java rig's `head` model by `tools/trophy_from_block.py` (its six textures packed into one atlas). The Tide Sourcer's id is
`abyssal_corrupter`, the Draugr Overlord's `mb_draugr_overlord`.

## How it plays

- **In:** use an orb; you arrive at the Flame in your own gear. Nothing is taken off you.
- **A shrine:** right-click its stone: a card (name, tier, your best time and record, the cost). Right-click again within five seconds to step in.
- **Cost:** the orb you came in with pays for the first fight it is enough for; after that, an orb from your bag (the lowest that will do). Tier I and II need an
  Artifact orb, III a Heirloom, IV and the world memories an Esoteric. Leave without fighting and the orb you came in with is given back.
- **Unlocks:** a tier opens when every boss of the tier below is beaten once (Tier I is open). Sealed shrines never open until their boss is ported.
- **The fight:** a Memory Duel on a run plot. Win: the reward (the orb's table), your time recorded, back at the Flame. Lose, die or run out of time (15 min):
  no death, back at the Flame, rested.
- **The Flame:** right-click to rest (full health); again within five seconds to leave, back where you stood.
- **Progress shows:** a beaten boss's shrine burns with soul fire for you. Records: wins, tries, best time per boss (`groidcinematics_memory_records`); memory
  kills stay out of the boss ledger.

## Not done yet

- **Arenas:** a boss with its own arena fights in it: `arena` in `hall.json` lists its structure's pieces at their jigsaw offsets, its processor list, where the
  player starts and whether the structure brings the boss (`Hall.Ground`); the arena is placed on the plot, the player on its floor, and it is cleared after.
  Done: the **Slopstrocity** in his Slopping Arena (he comes with it); the **Ice Sentinel** in the vault's round chamber and the **Fire Gargoyle** in the
  cathedral's great hall (`ember/*_arena`, cut from their dungeons); the **six legends** each in the Legendary Bosses' **Monument** (`"arena": {"legend": id}`:
  built on the plot by `added/legend/arena/LegendArena`, the chosen legend's statue stirs while its Domain reshapes the ring, the legend steps out about three
  seconds in, then the trial's leash, seal and Domain run as the mod ran them; its blocks are put back and the Monument cleared when the fight ends). Next with the same mechanism: Melkor's Keep, the Tree of Light (Nightlord), the Cinder
  arenas (Kiln, Lothric Castle, catacombs), the Minotaur's catacombs; then a hand-built arena for each of the rest, shown as renders first. The others still use
  the plain trial disc (the Devourer a 40-block disc in open sky).
- The Minotaur is created bare (its AI wants its catacomb arena).
- A boss summoned on a freshly placed plot can be unseen for a moment (its chunk still loading): the duel waits up to 10 s for it before ending
  (`Duel.UNSEEN`), so the clamp never drops mid-fight. Test the second batch with `-Pautoshot=duelnew` (each new boss: shrine, arena, 20 s of its moves, win, cleanup).

Code: `memory/Hall.java` (hall, shrines, fights, records), `memory/Duel.java`. In game: `./gradlew runClient -Pautoshot=duel` (the whole loop, checked).
