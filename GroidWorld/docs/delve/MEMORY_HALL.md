# The Memory Hall: the memory bosses' hub

Built 2026-11-13. Memory bosses are fought one on one (the Memory Duel, `delve/MEMORY_HALL.md`: own gear, stats capped, the boss fixed) and chosen in a hub, the **Memory Hall**.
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

## Progression: an orb on an altar, two payouts (2026-11-14)

The soul currency (v2) is gone, like the tier ladder before it: a currency earned by fighting gets farmed, and its cards were text. Now a boss pays out
twice at most and nothing can be ground. (Reversed 0.244.0, the owner: nobody could tell how to start a fight. The action bar now says what an altar takes, "step onto the altar" once an orb lies on it, and the welcome title names the right-click.)

- **Open from the start:** every ported boss. What gates an altar is the orb it takes, set per boss by `orb` in `hall.json` (artifact, heirloom or esoteric; no boss difficulty, 2026-11-20, the old `souls` cut-offs were turned into it once: 11 / 13 / 12; a world memory Esoteric; a higher orb fits too, `Hall.need`). The
  easiest stand nearest the Flame.
- **Every orb leads here** (0.373.0, the owner): using any orb, plain or Unquiet, with or without a Pact or facet, brings you into the Hall (`MemoryOrb` asks
  `MemoryRealm.enter` for `Kind.TRIAL`); no orb drops you into a random dungeon any more. A dungeon is entered from its pedestal in the Hall.
- **The orb is kept** on the way in (`MemoryOrb` does not spend it in the hall).
- **The orb is the price** (0.373.0, the owner): it is spent the moment a fight begins (`Hall.commit`) or a delve starts (`MemoryRealm.enter` settles the
  journal), **win or lose**: no refund for a death, a time-out, leaving, a logout or a crash. Only a fight or dungeon that never began (it could not be built)
  gives it back.
- **Unquiet orbs:** double rewards as before, **plus a beast gem** (`BeastLoot.bonusGem`: one beast's element gem, purity rolled as a kill's) on every win and
  every delve's end, and an Unquiet delve **banks all its Fragments, death included** (`Bank.afterRun`, not the usual quarter). An exception, by the owner, to
  element gems being hunting-only (docs/ENDGAME.md). Drawn grander too: a 48-frame animated texture (`tools/gen_unquiet_orbs.py`) and, on an altar, a wider
  breathing halo and corona, a third ring and a spiral of sparks (`OrbFx`).
- **Starting a fight:** right-click the altar with a fitting orb: the orb lies on it and the boss's head turns to you. Step onto the altar and you are in.
  Walk away (10 blocks) and the orb comes back. One orb on one altar at a time. An altar that will not take what you hold puffs smoke with a dull click.
- **Ascended, by itself:** once a boss is beaten, every fight at its altar is its **Ascended** form (no sneaking): health x1.75, damage x1.4, +6 armour,
  20 % faster, knockback-resistant, its own moves sharpened (gaps cut to 60 %, `memory/Ascend`), glowing violet. Its record is its own.
- **Payouts:** the first win spends the orb for the orb's table, the boss's trophy head and the boss's own loot (its drops, given to you). The first
  Ascended win spends it for the table twice and a gilded head. Every other win pays Ashes and moves your record. The orb is spent either way.
- **Losing costs the orb:** death, time out (15 min) or leaving: back at the Flame, rested, the orb gone. A fight that cannot start gives it back.

Added 2026-11-14 (appended to `hubedit.py`'s roster so no earlier altar moved): the **Abyssal Warden** (Warden Reborn; a Heirloom orb, the plain plot)
and **the Cruncher** (The Creaking Forest; an Artifact orb, fought in its own boss room, `creaking/boss_room`, sealed for the plot: its dome's gaps
capped and its rim closed, since its near blow throws you up and its blink lands it up to 8 blocks off).

**Vaskar's Bestiary** (2026-11-14): Skarrn, the Ice Colossus, the Ember Heart and the Trap Crown on the plain plot; the Sand Maw on a floor of sand nine deep
(it swims in it), the Deep Mother in a pool 15 across and 14 deep inside a stone shore (`"terrain"` in `hall.json`, `Arena.build`). Each dies as any boss
(the Hall's win is its death). Their own arenas (the mod's lairs) are not ported yet. Checked by `-Pautoshot=bestiary`.

**The Exo Mechs** (Exo Mech; an Esoteric orb, a world memory in open sky on the Devourer's platform, the altar facing his): four mechs assembled round the
player, one chosen to lead off as the original's hologram would. Their end is their own: a mech that falls is one of four and lingers defeated, so the
Hall neither counts a mech's death nor a missing boss as a win; it waits for the encounter to report (`ExoBoot.ended`): won after all four fall and their
death scene plays (about 13 s), given up when the player is gone. A loss, time-out or leaving tears down all four (`ExoBoot.dismiss`). Ascended: all four
take the Hall's Ascended health and glow, and their config-driven beams and shots hit x1.4. Checked by `-Pautoshot=exo`.

Every ported boss with a boss bar is here except the KOTM kaiju and the Antarchy royals (the owner's call, 2026-11-13: they stay world beasts).

## An altar

One block (v2: the 3x3 stepped plinths are gone): a lodestone, used to choose the boss. Above it floats **the boss's head**, turning and bobbing, lit as by day,
and what the altar shows you in fire, never words: not yet beaten, a faint shimmer in the colour of the orb it takes (brighter while you hold one that
fits); beaten, soul fire; beaten Ascended, violet. A sealed altar holds a chain and shows nothing.

## Firelink, second pass (2026-11-14, 0.236.0)

The shrine as Dark Souls III's: one cold grey stone, warm only where fire is. All in `hubedit.py` (re-run it; no altar moves, it runs after the layout):
- **Stone** (`stone()`): the voxeliser's ~400 patterned lodestones in walls and floors to chiseled stone bricks (a lodestone is an altar, nothing
  else may look like one); its red brick and granite roof to weathered slate (deepslate tiles, cracked in patches); the low halls' mud and dirt floors
  to flagstone; the grounds outside to the Cemetery of Ash: grey ash and scorched earth with ash thistle, the brown debris drifted over with ash.
- **The thrones** (`build_thrones`): each Lord's altar is a seat under a tall polished-deepslate back with a hood, the Soul of Cinder's tallest in the
  middle, deepslate arms with candles between them.
- **Light**: the bonfire's warmth carried up the bowl by hidden light in two rings (11 near, 8 at the rim: `bonfire_glow`); standing candelabras
  against the walls about ten blocks apart through the whole shrine, never where an altar or a set piece is, each checked reachable (`candelabras`).
  The lightmap (`HallClient.Sky`): a cool blue-grey floor so the stone always reads, the open roof's pale light, firelight steeper and more
  saturated. Checked by `-Pautoshot=firelink` (a twelve-frame tour: graves, doors, both halls, Handmaid, Andre, the bowl, gallery, thrones, Keeper, bridge).
- **No dark corners** (0.237.0, `dark_candles`): the hall's block light is computed as the game spreads it, and wherever a walkable cell of the halls,
  galleries, thrones or entrance is under light 6, a cluster of four candles goes on the nearest ledge or tight to a wall that reaches it (never mid-way,
  never by an altar), the biggest dark patch first: 99 clusters.
- **The Lords' arenas fixed** (0.237.0, the owner): a start is found on the arena's own floor near its marker (`OwnArenas.stand`), never its roof; the
  Kiln of the First Flame is placed whole (all ten pieces: two cut its ring in half; `tools/port_cinder_structures.py`); an arena may name an `anchor`, the
  boss its structure carries: Melkor's Keep brings 1.0.4's Melkor, who is removed and the Time Eraser summoned where he stood, the player on his floor in front
  of him; the Tree of Light is placed from its crown's floor up only (`OwnArenas.CROWN`) and its own Nightlord is the boss (none summoned). The Cinder arenas'
  place names are not shown in a memory.
- **One Melkor** (0.237.0, the owner): the Hall had both Souls Like Bosses Melkors, 1.0.4's Melkor and 1.1.2's Time Eraser (the author's own rewrite
  of him: two phases, its shockwave turn, fire cracks, the fuller fight). Only the Time Eraser is fought now, on Melkor's throne; 1.0.4's Melkor stays
  in the mod (his Keep, `/groid soulslike melkor spawn`) but has no altar.

## Light, sky and music (v2; the hall itself is ashen dusk since 0.231.0, above)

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

- **In:** use an orb; you arrive at the Flame in your own gear. Nothing is taken off you, the orb included.
- **An altar:** lay a fitting orb on it, step onto it (above).
- **The fight:** a Memory Duel on a run plot, in the boss's own arena where it has one. Win: the payout if one is due, your time recorded, back at the Flame.
  Lose, die or run out of time (15 min): no death, back at the Flame, rested, the orb back.
- **The Flame:** right-click to rest (it flares); again while it burns high (5 s) to leave, back where you stood.
- Records: wins, tries, best time per boss and per Ascended form (`groidcinematics_memory_records`); memory kills stay out of the boss ledger.

## Not done yet

- **Arenas:** a boss with its own arena fights in it: `arena` in `hall.json` lists its structure's pieces at their jigsaw offsets, its processor list, where the
  player starts and whether the structure brings the boss (`Hall.Ground`); the arena is placed on the plot, the player on its floor, and it is cleared after.
  Every boss gets its own arena (the plan and roster: `docs/proposals/MEMORY_ARENAS.md`; the v2 themed template was rejected). Authored for the five
  whose mods have none (`tools/memory_hall/authored.py`, `structures/memory/arena/*`, 2026-11-14): the Mech Monstrosity's **Proving Ground**, the Dead
  Horn's **Fossil Quarry**, the Abyssal Warden's **Echo Well** (a night arena), the Devourer's **sixteen chunks of overworld** (`memory/WorldArena`) and the Exo Mechs'
  **Assembly Deck** (both world memories). A boss still without its arena fights on the plain disc and the log says so (`[hall] ... has no arena yet`).
  Done: the **Slopstrocity** in his Slopping Arena (he comes with it); the **Ice Sentinel** in the vault's round chamber and the **Fire Gargoyle** in the
  cathedral's great hall (`ember/*_arena`, cut from their dungeons); the **six legends** each in the Legendary Bosses' **Monument** (`"arena": {"legend": id}`:
  built on the plot by `added/legend/arena/LegendArena`, the chosen legend's statue stirs while its Domain reshapes the ring, the legend steps out about three
  seconds in, then the trial's leash, seal and Domain run as the mod ran them; its blocks are put back and the Monument cleared when the fight ends). Next with the same mechanism, each its own mod's arena: Melkor's Keep, the Tree of Light
  (Nightlord), the Cinder arenas (Kiln: Soul of Cinder; Carthus: Abyss Watcher; Lothric Castle: Lothric), the Minotaur's catacombs. Until then those six use the
  plain trial disc.
- A boss whose summon takes its time (the Devourer's ritual) is awaited for up to 20 s after the fight begins; if it never comes the orb is given back.
- The Minotaur is created bare (its AI wants its catacomb arena).
- A boss summoned on a freshly placed plot can be unseen for a moment (its chunk still loading): the duel waits up to 10 s for it before ending
  (`Duel.UNSEEN`), so the clamp never drops mid-fight. Test the second batch with `-Pautoshot=duelnew` (each new boss: shrine, arena, 20 s of its moves, win, cleanup).

Code: `memory/Hall.java` (hall, shrines, fights, records), `memory/Duel.java`. In game: `./gradlew runClient -Pautoshot=duel` (the whole loop, checked).

## Bosses to add (owner, 2026-11-14)

Approved: Vaskar's Bestiary's six lair beasts (Skarrn, Sand Maw, Ice Colossus, Ember Heart, Deep Mother, Trap Crown; the Sand Maw and Deep Mother only in
their own lairs), Warden Reborn's Abyssal Warden, Exo Mech's Exo Mechs with Draedon (endgame, open sky, beside the Devourer; check a capped melee player
can reach them). Maybe: Creaking Forest's Cruncher (see it first). Skip: Salmon's Genesis (maybe its Nether Warlord). The Glacier Warden is an elite: Delve.
Each new boss's model sheet is shown and approved before it is ported.

## The Memory Duel

A memory boss is fought one on one, in the player's own gear, and the fight is the same every time: the boss does not scale and the player's stats are capped.
It is its own mechanic, apart from the Delve (the roguelike, which keeps its Kit, run gear and depth scaling). Decided 2026-11-13.

### Where

A memory boss, chosen at its shrine in the Memory Hall (`MEMORY_HALL.md`). Not the Delve, not the Labyrinth.

### The player: their own body

Nothing is taken off: inventory, armour, curios, skill tree, effects and movement stay theirs. The journal records only where they stood and the orb (`Journal.save(..., own)`),
and a restore puts nothing back, so what they spend in the fight stays spent and nothing is doubled. Win, loss, leaving or a crash: they come back where they stood, in what they
have on; a death in the memory is not a death (nothing dropped), the orb is lost.

### The boss: fixed

At the start of the duel every modifier on the boss's max health, attack damage, armor and toughness comes off, and Auto Leveling's level tag with it: no Auto Leveling or
Unquiet buff. Then:

- **Named in the file** (`bosses`): its health, damage, armor and toughness become exactly those numbers. This is the hand-tuned path: tune each boss against a player
  sitting at the ceiling.
- **Not named**: its own base numbers times its `trials.json` health/damage. Still the same fight every time.

### The player: capped

The player's own stats are clamped to `player_ceiling` while the duel lasts: a stat above its ceiling is brought down to it exactly (a MULTIPLY_TOTAL modifier applied last,
`DuelMath.clamp`), one below it is left alone. Re-applied twice a second, so changing gear mid-fight does not get past it. A ceiling of 0 takes all of that stat (overheal,
ghost health, current-health damage). The clamp is transient: it comes off when the duel ends, the run ends, or the player leaves the realm, and is never saved.

**Backstop:** what attributes miss (affix procs, armor powers, on-hit effects) is caught by the boss-side caps: at most `boss_max_per_hit` health per blow and
`boss_max_per_second` per second, through the same `setHealth` mixin as `docs/DAMAGE_CAPS.md`, regardless of that file's master switch.

### Nobody else

- **Other players:** every run has its own plot; a duel is never shared.
- **Pets and summons:** anything the player owns (`OwnableEntity`) within 96 blocks is sent off when the duel begins, and nothing they own may join the realm while it lasts.
  Mod summons that do not report an owner that way are not caught.
- **The Wisp:** never in the memory realm (`Wisps`).
- **Consumables:** allowed.

### The file

`config/groidcinematics-duel.json`, written with the defaults the first time, read at the start of every duel (an edit holds from the next duel).

| Key | Meaning |
|---|---|
| `player_ceiling` | attribute id -> the most the player has of it. Leave one out to leave it alone. |
| `boss_max_per_hit` | the most health the boss loses to one blow (0: no limit). Default 40. |
| `boss_max_per_second` | the most it loses in one second (0: no limit). Default 80. |
| `bosses` | entity id -> `{health, damage, armor, toughness}`; a field left out keeps base x table. |

Default ceiling: 60 max health, 24 armor, 12 toughness, 24 attack damage, crit 50% / x2.0, life steal 10%, armor and protection pierce 10, shred 25%, dodge 25%,
fire and cold damage 4, no overheal, ghost health or current-health damage. These are starting values: tune them and each boss in play.

Code: `memory/Duel.java` (rules, boss fix, clamp, summons), `memory/DuelMath.java` (unit tested), `MemoryRealm.enter` and `Journal` (own gear),
`core/caps/DamageCaps` (backstop). In game: `./gradlew runClient -Pautoshot=duel` (the hall's whole loop).

## 0.244.0 (2026-11-14)

- Altar hints on the action bar (`Hall.hint`, `wants`, `nearHint`): what an altar takes, that the orb lies on it, to step onto it.
- Firelink bowl: 12 floor holes round the bonfire (columns open down to y 1) filled in `hall.nbt`.

## 0.245.0 (2026-11-14)

- The bonfire's bed: a 1x3 strip of ash layer sat over air beside the fire (the player sank through it); ash blocks put under it in `hall.nbt` and `hubedit.py` now always lays the bed's floor.
- The hall's song no longer loops all the time (`HallClient`): twenty quiet seconds after arriving, then it eases in over ~15 s at 0.3 volume (was 0.7), plays two minutes, fades out, and returns after two to four quiet minutes.
- Delve music (`DelveAmbience.MUSIC`): each set plays its mod's own pieces (Alex's Caves biome music for Toxic, Magnetic, Tomb; Aquamirae's ice maze and blizzard themes for Frozen; Nether Expansion's vent mire, black ice glaciers and warped forest; the Nether's own for the rest), one track after another with only a short breath between (first within seconds, then 15-55 s apart), eased in, ducked (not stopped) in a fight, never a loop. Each set draws from 3-4 pieces (adds Biomes O' Plenty nether, Galosphere cave and Dungeon Now Loading temple music); the biome loops sit at half volume under a playing piece, and plain `ambient.cave` noise is gone (0.323.2).

## 0.293-0.294: sealed arenas, every boss its own (2026-11-18)

- **Heads:** every altar shows its boss's head except the sealed Thunder King (a chain). New heads: the Bestiary six (`tools/trophy_from_beast.py`: beast bone models and Skarrn's rig, head subtree only), Zaevorath (`gen_trophies add --geo`), the Exo Mechs (Ares's skull group, `tools/trophy_from_bbmodel.py`).
- **Barrier skin:** `Hall.seal` puts invisible barrier on every empty block of an arena box's six faces, so no boss can ever leave; cleared with the box.
- **Authored four, closed and cleared:** Proving Ground (roofed hall, crane/pillboxes/rods/targets removed), Fossil Quarry (cavern ceiling, ribcages cleared off the floor), Echo Well (capped), Assembly Deck (square walled hall, roofed). Edited as `.nbt`; `authored.py` no longer matches them.
- **The mods' own arenas, cut to the boss room:** Copper (`copper_hall`, workshop6's trap hall), Marble (`marble_forge`, the shaft with its pit floored in), Agony (`agony_court`), Deepest (`deepest_basin`, capped). Cut with the structure MCP from `memory/own/*`.
- **Handcrafted (the mods ship none we have), second pass:** `tools/memory_hall/handcrafted.py` (stdlib structure writer `canvas.py`): each its own architecture in two or three materials laid in bands, rings and grids, never random speckle: Draugr barrel-vault crypt (dragon ribs, skull), Tide cruciform Reliquary, Skarrn round timber lodge, Ice Colossus Glacier Cathedral, Sand Maw columned hypostyle, Deep Mother octagonal sanctum, Ember Heart terraced foundry caldera, Trap Crown hollow stump. Props stay off the player/boss spots.
- `tools/memory_hall/audit.py`: flood-fills each arena from its start (area, roof, leaks). Its soft-block list calls snow/grass blocks soft, so ice and swamp domes over-report leaks.

## 0.312.0: the hub (2026-11-19): one block per altar, a portal for the dungeons

The hall is the schematic's own, untouched: only single blocks were placed (`tools/memory_hall/hub2.py`, reads the pristine `hall.nbt` and `hall.json` from `origin/master`, so a rerun never stacks). No altar may narrow a path or a stair: each block is tried against the hall's walking map (`sites.py`) and refused if it costs a standing cell or puts any cell more than 2 steps farther from the Flame.

- **Dungeons** (`gates` in `hall.json`): a plain pedestal block each, eleven in a ring on the bowl's own floor round the Flame, the dungeon's block (`block`) floating over it for a player who has beaten its floor 3 boss (`Descents.attuned`), a **chain** until then. Sent to that player alone (entities never added to the world: `Hall.gateShows`), resent when the state changes. Right-click with an orb: it lies on the pedestal and a **portal opens**; step into it and the run starts in that dungeon at the player's highest Descent (sneak-use the pedestal to pick a lower one). Right-click the pedestal again: the orb comes back and the portal closes (so does walking 14 blocks away). A sealed pedestal says why on the action bar.
- **The random pedestal** (the Portal, an end portal frame on the north arm): the same, but a random dungeon (`Descents.portalPick`, 60 % on the unbeaten). The main way in; it is also how a dungeon is first found.
- **The portal** is Tempad's Timedoor (Tempad 2.3.4, CodexAdrian, in the pack) ported with its shaders and open/close squash, at about 2.2 times the size, as a bare entity (`MemoryPortal`, `client/PortalFx`; no blocks). Tempad's two mixins became Forge render-stage events. Its colour is the orb's tier.
- **Bosses**: still one lodestone, its head now 2.8 times larger and floating 3.2 blocks up, moved to the flat floor nearest the Flame, 4 apart, in three courts (`court` in `hall.json`; the five Lords' thrones stay as built). No beams, no name plates.
- A run from a pedestal takes over the hall's journal (`Journal.promote`, `MemoryRealm.enterFromHall`): the player returns where they first stood. `Hall.sweep` discards heads and labels that no shrine owns (earlier builds').
- Dev: `/groid memory hall use <x y z>` right-clicks an altar block; `/groid memory dungeon unlock <set> 2` attunes a dungeon.

## 0.315.0: the hub, symmetric (2026-11-19)

The owner's verdict on 0.312: altars not symmetric, several on walkways and stairs, the Portal's pedestal on a slab and its portal opening in the air over the
bowl. Redone by `tools/memory_hall/hub3.py` (reads `hall.nbt`/`hall.json` at 0.313.0, lifts hub2's blocks, places again). The hall is mirror-symmetric about
x = 64 (the Flame's line), so every altar is a west cell and its mirror (128 - x), or on the axis.
- **Rules** (`World.why_not`, `place`): a boss's lodestone stands against an edge, never mid-floor; never on a stair or slab nor beside one (a step is someone's
  way up); three free blocks for its head; and the walking map (`sites.py`) may lose no other standing cell and no cell may get more than one step farther.
- **The Portal**: an end portal frame set into the middle of the north alcove's back step (the stair there led into the wall), on the axis; the portal opens on the
  alcove floor at (64.5, 12, 59.5), facing the Flame. It is larger: 4.2 by 6.5 blocks (`MemoryPortal.WIDTH/HEIGHT`, about 2.9 times Tempad's door).
- **The dungeons**: one group round the Portal along the alcove's back and side walls, twelve slots in mirrored pairs (`DUNGEON_SLOTS`), clear of the bowl's north
  stair. Every dungeon's pedestal opens the same portal. Eleven are used; the spare slot and any later ones take the next dungeons (add slots to the list).
  The dungeon's block floats 1.6 over its pedestal (was 1.9).
- **The bosses**, a court per group: the Bestiary on the twin terraces (an arc along each outer wall), the Works and the Deep on the landings south of the terraces
  and the gallery over the avenue (the sealed Thunder King among them), the Court of Legends on the north gallery over the alcove (one on the axis) and the balconies.
  The easiest of a court nearest the Flame. Heads float 2.2 over the lodestone's foot (was 3.2). The five thrones are untouched.

**0.316.0**: `Hall.VERSION` 14. 0.315 left it at 13, so a world that already had the hall kept the old layout. Its heads stayed at the old spots, so `spin` (which finds a head
by its new spot) turned none of them. A new layout always needs the bump. Zaevorath's head rebuilt: it was cut with the rig's neck chain still pitched about 85
degrees, so it lay tilted. It is now `--rot` straightened (Bodymidlast, Midbody, Chest, Neck, Head to 0) and grown 1.6 (`groid_trophies.json` `built`, `grow`).

## Portal and orb pass (0.323.0)

- **The Delve portals** (0.361.0: ON by default; the dungeon is built ahead and the portal works, checked in game). `Hall.portalEnabled` (was default false until the dungeon was real; dev: `/groid memory hall portal true|false`). Shut, an orb laid on a dungeon altar only lies on it (no portal, no hall darkening, no entry: the old path wiped the player's gear and gave the kit while the delve was not yet generated). Flip the default in `Hall` when the dungeon is real.
- **One delver at the portal.** While portals are open, a second player's altar answers "Another delver holds the portal" (`Hall.busyElsewhere`).
- **Sound.** `memory_portal_hum` (a seamless 10 s mono loop, `tools/make_portal_hum.py`) follows each portal entity on every client (`client/PortalSound`, volume 5 = audible about 80 blocks off); the opening swell is also volume 5.
- **Dark hall.** While an open portal stands in the hall the client eases to black (`HallClient.dark`: lightmap, fog, sky); the portal's own light (backlight, floor pool, bloom in `memory_portal_blur.fsh`) is the only light. The server dims the heads' and gate blocks' fullbright (`Hall.light`).
- **The orb on an altar** is now `OrbDisplay`, drawn by `client/OrbFx`: rises with an overshoot, floats, sways facing the viewer, halo and floor pool in its tier colour, two turning rings with beads, motes; taken back it lifts and flares out. Not yet checked in game (the first dev-client session was cut short): look at the orb's facing and the dark hall first.

## 0.325.1: arena fixes (2026-11-20)

- **Lothric never appeared**: his castle's door piece (the `lothran_door` marker) is not ported, so nothing woke him. `Hall.fight` now calls `CinderArenas.summonLothric` once the castle is placed; he stands at his spawn marker and the fight starts when the player walks to the detect markers.
- **Open arenas**: a mod's own structure arena (Lothric, Abyss Watcher, Kiln, Melkor's Keep, Tree) now gets a two-thick skin of polished blackstone bricks on the six faces of its box (`Hall.sealBox`), so no arch looks out on the void and nothing leaves. Plain `seal` (barrier) still backs the cut arenas.
- **The world memories are pseudo superflat** (`WorldArena`, `"style"` in `hall.json`): sixteen chunks of dead-flat ground under open sky, an invisible rim wall, the client haze (`HallClient.haze`, daylight amplifier 2) hiding the edge. Devourer: grass over dirt over stone on bedrock. Exo Mechs: a steel plain (light-grey concrete panels, dark seams every 16, a yellow ring at the middle); the Assembly Deck is retired. The Devourer's hills, river and woods are gone.
- **Calm surfaces** (owner: walls and ceilings read as noise): `tools/memory_hall/calm.py` folds speckle variants (cracked, mossy, cobbled, tile/brick mixes, sculk patches, terracotta flecks on the quarry floor) into one block per wall. Idempotent; run it after editing an arena.
- Dev: `/groid memory fight <shrine name>` starts that fight from the hall with no orb.
- Plot spacing is 768 (`Plots.SPACING`); no arena reaches another's. Reported "too close" arenas not reproduced; needs a sighting.

### 0.324.0: the dungeon is built before the portal opens

- Laying an orb on a dungeon altar now **builds the dungeon first** (`Delve.prebuild`, `MemoryRealm.prepareFromHall`: the first floor stands in a free plot, nobody in it; the server pauses while it builds, tens of seconds the first time) and only then spawns the portal (`Hall.openGate`). Stepping through takes the prebuilt floor (`Delve.descend`), the portal closes and the orb flares out with it. Taking the orb back, walking off or logging out takes the dungeon down (`MemoryRealm.discardPrepared`). If it cannot be built the orb is kept.
- The block that floats over a dungeon's altar goes while the orb lies there. The hall's sweep keeps one head per shrine spot (leftovers of earlier sessions go, tagged or not) and keeps the laid orb.
- **Pitfall (OrbFx):** never write to a `VertexConsumer` after drawing an item or entity in the same buffer source: the draw ends the batch, and the stale consumer corrupted the frame (the portal's veil vanished). Fetch `buf.getBuffer(...)` again after it.

## Far arenas and open skies (2026-11-20)

The owner's brief: other dungeons were seen from inside a boss room and broke the immersion, which is why arenas were closed boxes. Instead the fight is moved away and the
sky opened.

- **Far plots** (`Plots.takeFar`): every Hall fight gets its own plot, 4096 apart from x 24000 (slots `Plots.FAR + i`, 16 of them), far from the Delve's runs (768 apart, within
  3072 of the origin), from the hall (z 4600) and from each other.
- **Built before you can enter** (`Hall.reserve`/`ready`, like the Delve portal waiting for its dungeon): laying an orb on an altar holds a far plot and force-loads the 17 x 17
  chunks round it; stepping onto the altar waits ("The way to X is forming...") until they are all loaded, then the fight places the arena into ready ground. The orb coming back,
  or the fight ending, frees the plot and un-forces the chunks (`Hall.release`, `clear`).
- **Open roofs on our own arenas** (`tools/memory_hall/open_roof.py`): floods the room's air (only air under a ceiling counts), removes the ceiling and what hung from it; the box's top
  face stays sealed by invisible barrier (`Hall.seal`), so nothing leaves. Mod-supplied structures (`memory/own`, the Cinder/Keep/Monument arenas) keep their roofs. Done:
  **Fossil Quarry** (reads as a real open dig). Rebuilt open-air from scratch by `tools/memory_hall/open_air.py` (floor, low rim walls, set pieces, no lid): **Proving Ground** (hazard-banded rim, hangar with its assembly cradle, four pillboxes, tank traps, craters, control tower, radar mast, floodlights), **Glacier Cathedral** (ruined nave: broken walls and lancets, two colonnades some snapped, the ice throne and its fan of spires) and **Reliquary** (cruciform, crying-obsidian dais ringed by eight sea-lantern pillars, bone fangs, flooded east and west arms, a toppled statue). Not applied blind to the rest: audit by render (2026-11-20): Reliquary (a solid slab with a cruciform shaft: opening it leaves a narrow pit),
  Glacier Cathedral (a plain ice box, near empty) and Proving Ground (speckled walls) need rebuilding as open-air designs, not a lid off.

### Remaining own arenas opened (2026-11-20)
agony_court, assembly_deck, copper_hall, deepest_basin, draugr_crypt, drowned_sanctum, echo_well, foundry_caldera, hollow_stump, marble_forge and sand_hypostyle ran through `tools/memory_hall/open_roof.py` (ceiling, domes and hanging pieces removed; walls kept; the Hall's invisible barrier still seals the top). Checked in renders. Not yet in-game tested; rebuild any that read poorly from inside (drowned_sanctum is bland, marble_forge is a tall shaft).

### Round 2: eleven arenas rebuilt wide and calm (2026-11-20)
The roof-stripped boxes (previous section) read as cramped, noisy holes, so copper_hall, marble_forge, agony_court, deepest_basin, draugr_crypt, echo_well, drowned_sanctum, sand_hypostyle, foundry_caldera, hollow_stump and the missing skarrn_lodge are rebuilt from scratch by `tools/memory_hall/open_air2.py`: same sizes and spots, low ragged rims, floors of two or three blocks in big patches or clean inlay (no speckle), handplaced set pieces per boss (gantry crane, marble colonnade and forge, gibbet gallows, sculk crater, dragon-rib nave and skull, tiered echo bowl, drowned pool with tentacle stumps, sand funnel under a hypostyle, lava moat with bridges, tree-ring stump with roots, burned lodge with antler seat). Not yet tested in game. `assembly_deck.nbt` is unused by hall.json and left as is.

## Hand-built boss arenas, batch 1 (2026-11-24)
Four of the script-built arenas rebuilt by hand as boss arenas (a bounded stage, a rhythm of lit piers, a gate let down, a raised focal piece),
each with its own build script in `tools/hand_builds/memory_*.py` (rerun it to rebuild the .nbt exactly) and the shared parts in
`tools/hand_builds/arena_kit.py`:
- **Marble Guardian**: the Sculptors' Court (`marble_forge`, 61x40x61): an octagonal quarry court, a seated colossus half cut from the rock, the guardian's dais and obelisks, strata in the faces, a seep, a camp, a crater, a fallen pier.
- **The Deep Mother**: the Drowned Cloister (`drowned_sanctum`, 67x34x67), **flooded to its lid**: the fight is under water over one flat floor (a first version's cistern caught her in its bottom; gone). Three conduits on the standing columns (about 20 frame blocks each) give Conduit Power (water breathing) within 32 and never strike (that needs 42). `Hall.floor` now counts water as room to stand in.
- **Ice Colossus**: the Frozen Tarn (`glacier_cathedral`, 55x44x91): a deepslate hall taken by a glacier, the ice throne between two frozen falls, frozen guards, a sunken banquet table.
- **Tide Sourcer (Abyssal Corrupter)**: the Sculk Hollow (`reliquary`, 71x40x71): the boss is deep dark, not sea. A domed cavern under an ancient city, a sculk wound with shriekers that cannot summon, the city's reinforced-deepslate frame on a dais, a broken city room in the east.

Rules these brought (owner, the same day):
- **Isolated**: `arena_kit.contain` turns every empty cell outside the fighting floor into invisible barrier up to a lid, and `portcullis` lets the gate down. The Hall's box seal is only the backstop.
- **No boss is trapped**: `support.py <nbt> --boss x,z` checks that the boss's spawn is open 4 across and 8 up (the Deep Mother was caged by a conduit, then caught in a cistern; the Marble Guardian was boxed between the colossus's shins: its spawn moved onto the ring). The Marble Guardian never walks (movement speed 0 in its own code): that is the mob, not the arena.
- **Nothing floats, nothing falls**: `python tools/hand_builds/support.py <nbt>` must print ok (islands, props over air, lanterns hanging from a horizontal chain, banners and ladders on nothing, candles on stairs).
- **Stairs face their tall back**: a step's `facing` points up the climb (into the dais); a cornice or arch stair's back is against the wall or jamb it hangs from.
- `datareload` does not refresh a structure the server already loaded, and the dev client reads resources as they were at launch: restart to test an arena change.
- Test each with `/groid memory enter artifact trial`, then `/groid memory fight <name>`; end with `/kill` of the boss. Survival mode (the agent's shots leave you in spectator).

## Hand-built boss arenas, batch 2 (2026-11-24)
Same method and checks as batch 1 (`support.py --boss`, `arena_kit.contain`, `joins`); scripts in `tools/hand_builds/`:
- **Agony Soul**: the Court of Wails (`agony_court`, 61x34x61, night): a blackstone court of judgement over soul sand; the Scale (soul fire in four basins) where the Agony Soul is held (it never walks), gibbet cages on chains down both walls, the judge's seat between two hooded judges, the Wall of the Waiting (a grid of niches with soul lights and candles), basalt and ribs where the valley broke in.
- **Deepest Spawn**: the Broken Geode (`deepest_basin`, 67x44x67, closed): a cathedral-sized geode (basalt, calcite, amethyst, clusters growing inward), the spawn's calcite nest ringed by crystal spires as cover (it never walks), the miners' track, cart, lantern and crate at the crack they broke in by.
- **Draugr Overlord**: the Frozen Sanctum (`draugr_crypt`, 51x32x75, closed), in the Draugr mod's own blocks (owner: not a longship hall; he is a frozen draugr): a barrow's innermost vault of stone bricks over cobble and andesite, cyan knotwork panels, a stepped vault on ribs; the glacier through the north wall half burying the dais and the open sarcophagus, frozen guards, snow drifts with deathbell, two-storey burial shelves with hanging moss, the warrior standing stone, a fallen pilaster, ochre braziers.
- **Abyssal Warden**: the Listening Hall (`echo_well`, 67x40x67, night): an ancient-city amphitheatre, a round stage with sculk sensors, six tiers of seats, the reinforced-deepslate organ with its pipes, sculk on the seats, a passage through the tiers from the gate.
`arena_kit.joins` sets every bars/fence connection from its real neighbours (the first gibbet cages were four loose bars).

## Hand-built boss arenas, batch 3 (2026-11-24)
Same method and checks as batches 1-2 (`support.py --boss`, `arena_kit.contain`, `joins`); scripts in `tools/hand_builds/`. Each was viewed through the structure MCP with the barrier stripped (render a copy: `hand_room.cut` after deleting `barrier`):
- **Skarrn**: the Burned Lodge (`skarrn_lodge`, 61x34x61, open sky): a round timber hall burnt in one night, sixteen charred posts with hung lanterns on a blackstone footing, burn-through windows onto a clearing of dead trunks, a two-tier bench ring, the hearth in a ring of slabs, two tie beams (one broken) with antler chandeliers, the hunter's stripped-log throne with a pair of bone antlers on a two-step dais, a gatehouse half burnt down. Script `memory_burned_lodge.py`. The dais stays off the boss spawn (30,18) (support check: open 4 across, 8 up).
- **The Sand Maw**: the Buried Hypostyle (`sand_hypostyle`, 61x34x61, open sky): a columned hall under dunes. A terrace eight up around a round sand funnel (flat bottom nine across for the Maw to turn in, then six rings up), two rows of five papyrus columns (some snapped, one fallen), architrave with lanterns, piers with glowstone in the long walls, sand poured in through a breach in each long wall, the king's sanctuary (gold-lidded sarcophagus between two seated pharaohs), a pylon gate. Script `memory_buried_hypostyle.py`.
- **The Trap Crown**: the Heartwood (`hollow_stump`, 61x40x61, open eye): a hollow mangrove trunk leaning into a dome shut but for a round eye rimmed in leaves and green froglights, a floor of stump rings (stripped dark oak, end-on) with mud, moss and three pools, eight root buttresses climbing into ribs, froglights in the bark, the Crown's bed (a root knot with a green bud) in the north, a split-trunk gate. Script `memory_heartwood.py`. Mangrove's stripped wood is pink, so the floor and gate use dark oak.
Not yet in-game tested (restart the dev client first: `datareload` does not refresh a loaded structure). Still script-built (`open_air2.py`): Copper Hall only (batch 4 below did the rest).

## Hand-built boss arenas, batch 4 (2026-11-24, 0.366.0)
Same method and checks (`support.py --boss`, `arena_kit.contain`, `joins`); viewed through the structure MCP on a barrier-stripped copy:
- **Ember Heart**: the Foundry Crater (`foundry_caldera`, 63x42x63, open sky): a polished blackstone island (the Heart's seat, flat 9 across) in a lava moat, four blackstone-brick bridges, a smooth basalt ring, two tiers of seating cut into a ragged crater wall with cooled magma falls, four chimney stacks with magma bands and fires as the only cover, anvils and fires on the island, a gate in the south. Script `memory_foundry_crater.py`.
- **Dead Horn**: the Fossil Dig (`fossil_quarry`, 64x34x100, open sky): a long oval dig in banded terracotta strata (a bone seam, ribs embedded in the west wall), floor of packed mud with coarse dirt, two low benches, the horned skull at the north end with glowing sockets and open jaw, the tar pit two steps down before it (black concrete, no slowness: cosmetic), a rib cage of three arches south of the boss's spot (the charge runs under it), three half-buried ribs, scaffolds with ladders, lantern posts, barrels. Script `memory_fossil_dig.py`.
- **Mech Monstrosity**: the Proving Range (`proving_ground`, 80x30x64, open sky): a light-concrete apron with white panels and painted lanes, the hangar it walked out of at the north (open mouth, gantry cradle, hanging chains, crane rail, blue windows lit from behind), iron blast walls with hazard bands between lit piers, three hollow pillboxes with slits, four shot-through target frames, a radar mast and a floodlight tower, a gate in the south. Script `memory_proving_range.py`.
Not yet in-game tested. Only the Copper Monstrosity's Copper Hall (`open_air2.py`) was still script-built (batch 5 below).

## Hand-built boss arenas, batch 5 (2026-11-24, 0.368.0)
- **Copper Monstrosity**: the Copper Works (`copper_hall`, 100x22x78, open sky): the engineers' assembly hall. A weathered copper shop floor, the turntable in the middle (copper disc, iron ring and eight spokes, waxed hub), the Great Cog in the north wall, a trap lane on each flank made of More Bosses' own floor plates (`mb_copper_booom` blows, `mb_copper_fall` drops away, `mb_copper_lava` turns to lava; engineers and the Monstrosity pass over them; `ArenaBlocks.Trap`) with a safe path of plain copper down the middle and a pressure plate at each lane end, four smelter towers with lit furnace mouths, an iron gantry with hanging lanterns across the north, ingot stacks and benches between copper-lit piers, a gate in the south. Script `memory_copper_works.py`. All 16 own-built arenas are now hand-built; none of batches 3-5 has been tested in game (the trap lanes most need a play: check the plates fire for a player and not for the boss).

## Boss portals (0.369.0)

- Laying an orb on a boss altar shrinks its head away (`spin`: scale 0 while any visit has `staked == s`; it grows back when the orb returns) and the orb rises as before.
- The altar then waits for the way to be ready: the reserved plot's chunks loaded (`ready`) and `structureReady` (the boss is registered, every `ground` template exists, an own-structure id is in the registry). Only then a **boss portal** opens: a `MemoryPortal` at scale 0.6 (`setScale`; the Delve's gateway is 1) standing on the altar, squared to the side the player laid from, in the orb's colour. Until then: "The way to X is forming...".
- Stepping into it begins the fight (`fight`, which closes the portal). Walking 14 blocks off closes it and returns the orb. With `/groid memory hall portal false` the old step-onto-the-altar returns.
- **Built ahead (0.370.0):** `fight` is split into `build` (arena placed, boss summoned or found, spawn point kept: nothing of the player's touched) and `enter` (teleport, duel, records). The altar builds as soon as `ready` and `structureReady` hold, and the portal opens only once `wayReady`: the boss stands in its arena, or (a slow summon, an arena's own script) 10 s have passed and the entry awaits it. A legend's Monument and the Minotaur's bout need the player and are begun on entering (`late`). The orb taken back or walked away from (`spend`) takes a built arena down (`clear`). The dev `fight` command and the shut-portal path call `fight`, which builds then enters in one go.
- Glow effects (orb, portal) draw with `client/FxTypes.glow()`: additive, no depth write (vanilla `lightning` wrote depth and hid particles and other draws).


## Hand-built boss arenas, batch 6 (2026-11-24, 0.370.0)
The mods' own rooms that had been used as cut, rebuilt by hand (same method; viewed through the structure MCP). Not yet in-game tested.
- **Ice Sentinel**: the Sentinel's Vault (`ember/ice_sentinel_arena`, 63x39x63, night): a round deepslate drum leaning in to a round sky opening, a flat dais eight across with a blue-ice star and four soul fires, a slippery ring of blue ice round it (a gimmick: the Sentinel's fight on ice), packed ice in broad patches, eight columns with sea lanterns set in them, five frozen falls into ice mounds, ice spires, snow on the rim, a gate in the south. `memory_frozen_vault.py`.
- **Fire Gargoyle**: the Ash Cathedral (`ember/fire_gargoyle_arena`, 99x33x101, open sky): a cross-shaped cathedral with its roof burnt away (tall enough for a flyer): a nave with a pillar row each side (a small gargoyle on every capital), orange slit windows, lava channels along the aisles, a transept with a lava pool at each end, a round inlay under the boss at the crossing, the chancel up three steps with the great gargoyle crouched on its plinth (wings spread, shroomlight eyes), a gate in the south. `memory_ash_cathedral.py`.
- **The Cruncher**: the Creaking Heart (`creaking/boss_room`, 28x19x28, closed): the hollow of a pale oak, a bark dome over a round chamber, a floor of stump rings with pale stone patches, the heart (a mound of rotten pale logs crowned with amber) in the north, amber-in-wood veins running out over the floor and up the wall, stripped-wood ribs, four root buttresses, hanging flowers and glow mushrooms. The Creaking Forest's own blocks (`ck_*`; the veins use `ck_amber_in_wood`, not `ck_creaking_nerves`, whose `facing` rules are unknown). No gate: sealed, the player starts inside. `memory_creaking_heart.py`.
- **The Exo Mechs** (world memory): the plain stays flat (the owner's call, 2026-11-20), but `WorldArena.begin` now places `memory/arena/exo_assembly` (95x28x95, `memory_exo_assembly.py`) on the steel plain: four assembly cradles at the diagonals (hazard-banded pads, four gantry towers each joined by a crane beam, chains and red lamps, an empty cradle bed) and the relay pylon north of the middle, all outside the yellow ring and clear of the mechs' spot and the player's start. Cleared with the arena (`WorldArena.clear` empties the whole box).
- **The Devourer of Gods**: left bare on purpose: its grass plain is the owner's superflat call and nothing in its lore asks for a set piece.

## Legends' own arenas: Herobrine, Null, Notch (2026-11-24, 0.374.0)
The trial stays (owner's call): `LegendArena.begin` places `structures/memory/arena/legend_<id>.nbt` when it exists (`buildOwn`: 63x32x63, floor 6 up, only that
legend's statue), else the Monument. Every one keeps the ring the trial needs (`tools/hand_builds/legend_ring.py`: a flat open floor of radius 20 with nothing
over it to 16 up, the alcove on the legend's angle with the plinth at radius 25, the way in on the south spoke); the Domain still reshapes the floor.
- **Herobrine**: the Hollowed World (`memory_legend_herobrine.py`): a dead overworld clearing at night in a bowl of stone cliffs, two-high tunnels bored straight
  into them with torches at their ends, leafless trees, a cave mouth in the east with his statue on mossy cobble and redstone torches, a gap and path in the south.
- **Null**: the Server Room (`memory_legend_null.py`): a square black hall under light strips, a raised floor of grey panels, dead and lit screens and
  missing-texture panels on the walls, racks with lit and dead lamps in all four corners, cable chains and trays, the core bay in the south-west (obsidian
  plinth before a wall of missing texture), a hazard-striped blast door in the south.
- **Notch**: the Gilded Throne (`memory_legend_notch.py`): a round quartz hall open at its middle, two gold rings in the floor, a colonnade of twelve quartz
  pillars with gold capitals under an ambulatory roof, windows of white and yellow glass, the throne bay in the north (two-step plinth, the throne's back with a
  gold sun, banners), an arched gate in the south.
Checked in game with `-Pautoshot=duelnew -Pduelnew=Herobrine,Null,Notch` (the dev fight path): each arena placed, the statue stirs, the legend steps out
and targets the player, the Domain reshapes the ring. Null's later frames show the player elsewhere (his own deletion move, not checked further). Entity 303,
Naeus and BlackBone still use the Monument.
