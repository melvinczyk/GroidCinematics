# Delve rooms

The memory delve (`memory/delve/`) builds each floor from one room set in `data/groidcinematics/memory/delve/themes.json`. A run draws one set:

- **The Ancient Keep** (Archaion): the ported keep rooms, plus rooms from `tools/make_keep_rooms.py` (structures in `structures/archaion/delve/`).
- **The Labyrinth of Asterion**: Asterion's own catacomb and forge rooms, ported, plus new ones, all from `tools/make_asterion_rooms.py`
  (structures in `structures/asterion/delve/`; it reads the Asterion jar from a CurseForge instance, or `--jar`). Mobs are the pack's (The Graveyard,
  Eeeab's immortals, Twilight Forest's minotaur). The last floor ends with Asterion's own Minotaur, fought in its own arena: its AI is tied to the arena at a
  level's origin, so `memory/delve/MinotaurBout` builds the arena round the Memory dimension's origin (that plot is never given to a run), brings the player in
  by the south gate and, two seconds later (once the player's chunks hold it), wakes the Minotaur behind the north gate, whose chunks stay force-loaded for the
  bout. One bout at a time; a second run reaching it meanwhile gets the memory boss. `-Pautoshot=delveboss -Pdelvetheme=asterion` goes straight to it.

Both generators share the `Room` builder in `make_keep_rooms.py`. Run them from `GroidWorld/`; they write gzip without a timestamp, so rooms that did not
change stay byte-identical.

## A room's parts

- **Doorways**: a jigsaw in the floor on the room's face under a 3 wide, 3 or 4 high opening (`Room.door`, or `Room.doorway` for the jigsaw alone). The start
  room's way to the guardian has a pool ending in `main_path`. Doorways may sit at any height; a room with doors on two levels joins two levels.
- **Spawn spots**: Archaion's coloured concrete at foot height (any colour; the colour is only a note of who was meant to stand there). Without them the floor
  walks the room from its doorways for places to stand.
- **Events**: data markers, structure blocks in DATA mode whose metadata names an event (`Room.event`). `Floor` takes them out when the room is placed and
  puts `base=<block state>` in their place; `RoomEvents` runs them from the moment the doors bar until the room is cleared, then restores everything.

| event | arguments | what it does |
|---|---|---|
| `pulse` | `every phase len from base` | a redstone block for `len` ticks every `every` ticks (from wave `from`): fires what it touches |
| `crumble` | `r depth at` | on wave `at` the floor within `r` cracks for 2.5 s, then falls away, lowest layer first |
| `rise` | `fluid h r every from` | lava or water fills the basin within `r`, one layer every `every` ticks, `h` layers at most; drained when cleared |
| `lights` | `at flicker` | on wave `at` every light in the room goes out (`flicker=true`: they stutter back now and then) |

## Traps a pulse can fire

Put the pulse cell next to the trap (behind a wall face, under a floor trap): a redstone block powers only the six blocks touching it.

- Asterion's **fire burst trap** and **spewer** (`asterion_fire_burst_trap`, `asterion_spewer`, ported here): a burst of Greek fire 7 blocks down its facing
  (14 damage, Greek fire), or a poison cloud. They fire on a rising redstone edge; their own timer runs only if the template gives a `PeriodSeconds`.
- Legendary Monsters' **small and big spike traps**: spikes up while powered (the pulse's `len` is how long).
- Hadean Breathe's **shooting flame trap** (set in the floor): a pillar of fire on a pulse, and whenever something steps on it.
- Vanilla **dispensers** (`Room.dispenser`, loaded with arrows or fire charges) and pistons.

Traps that need no pulse: Supplementaries' bamboo spikes and Dungeon Now Loading's spikes (hurt whatever stands in them), Eeeab's stepping traps.
Archaion's teleporter pads (`Room.teleporter`) carry a player to the nearest pad of the same colour: give each pair in a room its own colour.

## Looking at rooms

- Without the game: `python tools/room_preview.py out.png <room.nbt> ...` draws them from above with the roof cut away.
- In game: `./gradlew runClient -Pautoshot=keeprooms -Pkeeprooms=<id,id,...> [-Pdelvetheme=asterion]` places each room alone and shoots it from its
  doorway, from above, and from above after its events have run two waves (`keep_<id>_c.png`).
