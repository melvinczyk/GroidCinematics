# The Memory Hall: the memory bosses' hub

Built 2026-11-13. Memory bosses are fought one on one (the Memory Duel, `DUEL.md`: own gear, stats capped, the boss fixed) and chosen in a hub, the **Memory Hall**.
An orb whose memory is a boss (`MemoryRealm.Kind.TRIAL`) opens the hall instead of a single fight. The Delve and the Labyrinth are untouched.

![the Flame](memory_hall/hall_flame.png) Plan: `memory_hall/hub_plan.png`.

## The building

The owner's shrine schematic (`firelink-shrine-dsiii.schem`: a bloxelizer.com voxel build of the Dark Souls III shrine, 117 x 96 x 155), converted to 1.20.1
(tuff blocks to stone and andesite, the stray Cobblemon entities dropped). The hall keeps the schematic's own floor: Firelink's sunken, stepped bowl (v2,
2026-11-13: an earlier fill of 17.6k stone that flattened it to one slab is gone, the owner's call). The Memory Flame (a soul campfire on magma) is at the bowl's
bottom; the altars stand on its rings. Every altar is reachable from the Flame and back (checked by `tools/memory_hall/hubedit.py`). Structure `memory/hall`,
placed once per world at (-58, 40, 4600) in the memory dimension (clear of the run plots); positions, souls, summons and arenas in
`data/groidcinematics/memory/hall.json`. To rebuild it: `tools/memory_hall/hubedit.py`'s header.

The schematic is a fan copy of a FromSoftware level: fine in the pack, but it is not ours to publish on its own.

## Souls, not tiers (v2)

No ladder: every boss is open. The orb that opens the hall is **banked as souls** (Artifact 400, Heirloom 900, Esoteric 2000; an unquiet orb half again); a
fight costs its boss's souls (`souls` in `hall.json`: 100 for the Copper Monstrosity up to 1200 for the Devourer) and a win pays back 1.4 times what was paid
(2 times the first time), so the strong bosses are saved up for. Short of souls at an altar, an orb from the bag is banked by itself. Balance and records in
`Hall.Records` (per player). The cheapest altars stand nearest the Flame. New bosses (the revamped vanilla ones to come) join with one line in `ROSTER`.

**Ascended**: once a boss is beaten, sneak and use its altar for its Ascended form: 2.5 times the souls, harder (health x1.75, damage x1.4, +6 armour, 20 %
faster, knockback-resistant), its own moves sharpened (no new attacks): gaps between moves cut to 60 % (the Legendary Bosses through their move cooldowns,
the rest through their cooldown countdowns, `memory/Ascend`), and it glows violet. Its record is its own; an altar whose Ascended form you have beaten burns violet.

Every ported boss with a boss bar is here except the KOTM kaiju and the Antarchy royals (the owner's call, 2026-11-13: they stay world beasts).

## An altar

One block (v2: the 3x3 stepped plinths are gone): a lodestone, used to choose the boss. Above it floats **the boss's head**, turning and bobbing, lit as by day,
a shimmer under it whose colour says how dear the fight is (end rod, soul fire, flame, gold wax; portal for the Devourer). A sealed altar holds a chain. No text
hangs in the hall: walk up to an altar and its name, souls, Ascended cost and your balance show in the action bar.

## Light, sky and music (v2)

The memory dimension stays night (the Delve and the Labyrinth want it). In the hall and the air round it (`memory/client/HallClient`, through the dimension's
own effects `groidcinematics:memory`) it is golden hour: a low warm sun in the west with a wide halo, long lit streaks of cloud, day's light everywhere (the
lightmap), a golden haze. The owner's Firelink Shrine plays there, fading in and out at the edge: one seamless 137 s cycle of it, mono Vorbis, 819 KB
(`tools/make_hall_music.py`).
A Hall fight is fought by day too: the player carries a hidden effect (`memory_daylight`) for the fight and the client lights and paints the sky by it
(`"night": true` on an altar in `hall.json` keeps its arena dark; none does yet).

Heads made for the hall (each also a trophy now): all 26, built with `tools/gen_trophies.py add --part <head bone>` from the boss's own geo or Java model;
Lothric's from his Animated Java rig's `head` model by `tools/trophy_from_block.py` (its six textures packed into one atlas). The Tide Sourcer's id is
`abyssal_corrupter`, the Draugr Overlord's `mb_draugr_overlord`. Checked against their models on 2026-11-13 with `tools/trophy_sheet.py` (an offline
contact sheet, front and three-quarter): rebuilt the Fire Gargoyle and Ice Sentinel (their glow maps are black where nothing glows and had been painted over the
whole head: keyed to transparency first) and Last of Deepslate (no head bone: its core-bearing upper body, arms hidden). Time Eraser and Melkor share a face
because the Cinder mod's Time Eraser is its Melkor; Lothric's helmet is flat white and gold in his rig; Nightlord's head is a tall crowned veil.

## How it plays

- **In:** use an orb; you arrive at the Flame in your own gear. Nothing is taken off you.
- **An altar:** right-click its stone: a card (name, your record, the cost, your souls). Right-click again within five seconds to step in. Sneak for the
  Ascended form (once the boss is beaten).
- **Cost:** souls (above). A fight that cannot be started (no free plot, the boss would not come) gives its souls back.
- **The fight:** a Memory Duel on a run plot. Win: the reward (the orb's table), your time recorded, back at the Flame. Lose, die or run out of time (15 min):
  no death, back at the Flame, rested.
- **The Flame:** right-click to rest (full health); again within five seconds to leave, back where you stood.
- **Progress shows:** a beaten boss's shrine burns with soul fire for you. Records: wins, tries, best time per boss (`groidcinematics_memory_records`); memory
  kills stay out of the boss ledger.

## Not done yet

- **Arenas:** a boss with its own arena fights in it: `arena` in `hall.json` lists its structure's pieces at their jigsaw offsets, its processor list, where the
  player starts and whether the structure brings the boss (`Hall.Ground`); the arena is placed on the plot, the player on its floor, and it is cleared after.
  Themed arenas (v2, `tools/memory_hall/arenas.py`, `memory/arenas/*`) for the bosses whose mods have none: Copper Monstrosity (copper foundry), Marble
  Guardian (marble temple), Agony Soul (soul valley), Deepest Spawn (deep dark), Mech Monstrosity (iron works), Last of Deepslate (deepslate ruin), Draugr
  Overlord (frozen barrow), Dead Horn (bone hollow, sculk), Tide Sourcer (drowned court), Time Eraser (shattered hour), Devourer (void rim, 81 wide).
  Done: the **Slopstrocity** in his Slopping Arena (he comes with it); the **Ice Sentinel** in the vault's round chamber and the **Fire Gargoyle** in the
  cathedral's great hall (`ember/*_arena`, cut from their dungeons); the **six legends** each in the Legendary Bosses' **Monument** (`"arena": {"legend": id}`:
  built on the plot by `added/legend/arena/LegendArena`, the chosen legend's statue stirs while its Domain reshapes the ring, the legend steps out about three
  seconds in, then the trial's leash, seal and Domain run as the mod ran them; its blocks are put back and the Monument cleared when the fight ends). Next with the same mechanism, each its own mod's arena: Melkor's Keep, the Tree of Light
  (Nightlord), the Cinder arenas (Kiln: Soul of Cinder; Carthus: Abyss Watcher; Lothric Castle: Lothric), the Minotaur's catacombs. Until then those six use the
  plain trial disc.
- A boss whose summon takes its time (the Devourer's ritual) is awaited for up to 20 s after the fight begins; if it never comes the souls are given back.
- The Minotaur is created bare (its AI wants its catacomb arena).
- A boss summoned on a freshly placed plot can be unseen for a moment (its chunk still loading): the duel waits up to 10 s for it before ending
  (`Duel.UNSEEN`), so the clamp never drops mid-fight. Test the second batch with `-Pautoshot=duelnew` (each new boss: shrine, arena, 20 s of its moves, win, cleanup).

Code: `memory/Hall.java` (hall, shrines, fights, records), `memory/Duel.java`. In game: `./gradlew runClient -Pautoshot=duel` (the whole loop, checked).
