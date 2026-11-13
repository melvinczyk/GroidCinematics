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
| Gatehouse (south) | Tier II: Deepest Spawn, Mech Monstrosity, Slopstrocity |
| The Old Tower (north-west), one per landing as you climb | Tier III: Minotaur of Asterion, Lothric, Melkor, Abyss Watcher |
| The thrones' aisle (north) | Tier IV: Soul of Cinder, Nightlord |
| The Far Tower's top (north-east) | World: the Devourer of Gods |
| The cliff path (south) | Sealed (not ported yet): Thunder King, Herobrine, Notch, Null, Entity 303, Ice Sentinel |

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

- **Arenas:** every fight is in the plain trial disc; the Devourer on a 40-block disc in open sky. Next: the bosses' own arenas (Slopping Arena, Melkor's Keep,
  the Tree of Light, the Cinder arenas, the Minotaur's catacombs), then a hand-built arena for each of the rest, shown as renders first.
- The Minotaur is created bare (its AI wants its catacomb arena).

Code: `memory/Hall.java` (hall, shrines, fights, records), `memory/Duel.java`. In game: `./gradlew runClient -Pautoshot=duel` (the whole loop, checked).
