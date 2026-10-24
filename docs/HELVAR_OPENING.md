# Reign of Helvar: the opening titles

An anime-style opening (Evangelion, JoJo: a cut on every beat, cast introductions, freeze-frame washes, speed lines) for the final phase of
Reign of Helvar, cut to Linkin Park's **"Faint"**. The song is laid on in the edit and never plays in game. Purely cinematic: every body is a
client-only actor (`cinema/fx/Actor`), so nothing is spawned, nothing fights, and the real world's mobs are hidden while it plays.

Code: server `compat/bfb/helvar/HelvarOpening` (the parts, the command); client `compat/bfb/helvar/client/Opening*`
(`OpeningScript` picks the reel for each moment; `OpeningThrone`, `OpeningHost`, `OpeningFour`, `OpeningBoss`, `OpeningHall`, `OpeningAzazel`;
`OpeningKit` the beat grid and actors). The four's fights are one table shared by server and client, `HelvarOpeningMoves`. The Paladin and the Enforcer come in through `compat/legendary/paladin/client/PaladinOpening` and
`compat/hadean/client/HadeanOpening`, each loaded only with its mod.

## Recording

`/groid helvar opening <part> [here]` (operators). The stage centres on the block you look at, its front turned back toward you; with `here`
it centres on your feet and faces the way you look. Each part's clock is laid on its own stretch of the song, so its recording drops into
the edit at that time. Parts with real mobs (staged, see below) open on 5 s of black while their cast spawns; the picture starts on the
part's first song tick. Where a part's stretch belongs to another place it shows black: lay the parts over each other in the edit.
Record at 20 TPS (singleplayer or an idle server).

| part | song | where to run it |
|---|---|---|
| `throne` | 0:00.00 to 0:16.15 | Helvar's hall, anywhere in it (the stage finds his throne of bones; his real body and the pile are hidden, ours drawn) |
| `nether` | 0:15.75 to 0:31.40 | the Nether, open real ground (his host marches across it; a soul rider charges past) |
| `overworld` | 0:15.75 to 0:31.40 | the Overworld at night, open real ground. Same cut points as `nether`, mirrored: alternate them |
| `zero` / `mex` / `blind` / `melvin` | each a quarter of 0:31.10 to 0:51.35 | open, flat, dry ground: zero and blind in the Nether, mex and melvin in the Overworld (never water: the foes need ground) |
| `paladin` | 0:51.35 to 1:12.25 | the bottom of the Collapsed Kingdom, standing where he sleeps (`here`, facing the way in). Clear the crypt's own Paladin first |
| `enforcer` | 0:51.35 to 1:14.70 | the Enforcer's gate in the Nether (a nether wastes), on his altar (`here`) |
| `hall` | 1:02.85 to 1:15.60 | Helvar's hall (his throne, his guard, his visor); refuses to run anywhere else |
| `azazel` | 1:15.40 to 1:18.40 | the Nether, anywhere (all of it dark) |

### Staged fights (real mobs)
The fighting parts spawn real mobs (`HelvarOpeningStage`, rules in `cinema/scene/Staged`): the Paladin and the Enforcer fight Helvar's host
with their own AI and animations, every foe aggroed on the boss and he on them; heroes take no harm, the host falls to the first blow; nothing
drops; staged mobs never target a player; our boss directors ignore staged bosses. The world's other mobs are hidden while a part plays. The
players are client actors in their skin and gear, fighting with their weapon's own Better Combat attacks (Player Animator; the
animations and swing sounds the weapon's `weapon_attributes` name); six foes charge an unseen stand-in that goes where the player goes and each
falls to its own blow (`HelvarOpeningMoves`). Only a staged blow fells a foe (no fall, fire or damage cap ends one early). Memories (Helvar's chain on the Paladin, the Enforcer under the candle) and
the two deaths are the bosses' own bodies as actors (their clips, slowed); the real ones are hidden then. His guard in the hall is a
charred knight and a mutant soul knight, in his own hall, dark. Against the Paladin and the Enforcer the four use the same combos
(`OpeningKit.fighter`); the killing blows are each weapon's last attack.

## The song map (fitted to the track: 135.0 BPM, a beat is 8.891 ticks)

| song | tick | what the music does | what plays |
|---|---|---|---|
| 0:00 | 0 | strings | fade up on the hall, low and far |
| 0:02.6 | 52 | | "I see what you have done." (visor, close) |
| 0:07.0 | 140 | | "The time is near." (round the dais) |
| 0:10.0 | 200 | strings swell | the gauntlet clenches; his seal burns up under the throne |
| 0:11.4 | 228 | | "Are you ready... to fight a god?" (pushing in) |
| 0:14.5 | 290 | build | the spiral into his visor |
| 0:15.75 | 315 | **drums** | white; his host: a cut on every beat or two (beats 0 to 34) |
| 0:31.10 | 622 | **verse** | the four, about 101 ticks each: Zerobarbecue117, mysteriousmex21, blindhustler, melvin0czyk |
| 0:51.35 | 1027 | **chorus** | the Paladin and the Enforcer against his host, how he took them, the four come |
| 1:08.50 | 1370 | stab | the Paladin's end (bullet time, his soul goes up gold) |
| 1:12.05 | 1441 | stab | the Enforcer's end |
| 1:14.50 | 1490 | stab | Helvar's visor blazes |
| 1:15.40 | 1508 | verse 2, quiet | Azazel in the dark: the Chariot's own golden mask, lit red from under, its jaw dropping into the grin. Black at 1:18.40 |

Retiming: the grid is `OpeningKit.beat(n)` (beat 0 at the drums); the edges are `HelvarOpening` (DRUMS, VERSE, CHORUS, BREAK1..3, END).

## The four (their own skin and gear)

Skins are bundled (`textures/opening/<name>.png`, from Mojang 2026-10-24). Gear is each player's own as worn on the Groid server
(playerdata pulled read-only 2026-10-24), full NBT in `assets/groidcinematics/opening/players.json`: armor, the weapon they carry, the offhand.
An item whose mod is missing is left off (the weapon falls back to a netherite sword). The weapons are set by the user (2026-10-24), not
read from playerdata. The dev client runs Simply Swords from a copy whose mixins are renamed for it (`tools/dev_remap_mixins.py`; the pack's
jar is untouched).

| player | colour | armor | weapon | how they fight |
|---|---|---|---|---|
| Zerobarbecue117 | ember | Enforcer hood, chest, legs; Resisteel boots | Tempest, frostbitten shield | the chakram thrown through the far two, two spins |
| mysteriousmex21 | sculk teal | Sculk set (Epic Paladins) | Tempest, shield | a blow on the shield, the counter spin, a throw down their line, the long spin |
| blindhustler | paladin gold | Possessed Paladin set (ours) | Awakened Lichblade | its whole combo walking through them: right, left, right, spin, stab |
| melvin0czyk | soul blue | Orion set (ours) | Shadowsting, brimsteel shield | a cut, then shadow blinks to each foe, a stab at each |

Cosmetic armor slots (Melvin's Symbol of Gluttony, Zero's sombrero) are not shown. Regenerate `players.json` from fresh playerdata if their gear changes.

## Engine additions (from ReForgedPlay's camera paths)

- `CineScript.frameShot(c, partial)`: the camera placed every frame from the script's own path (ReplayMod evaluates its path per frame),
  so spirals and whips are as smooth as the frame rate. `Shot.exact` / `asExact()`: never eased after.
- `cinema/client/CamPath`: keyframed camera moves, the eye and look-at on centripetal Catmull-Rom splines (ReplayMod's
  CatmullRomSplineInterpolator; centripetal so tight corners never loop), fov and roll on a clamped cubic, a per-key ease of time.
- `cinema/perform/Warp`: slow motion, ReplayMod's time keyframes: speed keys integrated into the actors' clock.
- `cinema/fx/Actor`, `PlayerActor`, `ActorPose` (+ `HumanoidPoseMixin`, `groidcinematics.cine.mixins.json`): solid client-only actors posed
  from the scene clock, real players in their own skin and gear, held arm and leg poses for humanoids.
- `CineScript.hideMobs`: the world's mobs and other players are not drawn while it is true.
- `CineSound.voice`: a line with no subtitle.

Not taken from ReForgedPlay: recording, replay files, the editor GUI, rendering to video.

## Status
- [x] Autoshot in a normal generated world: `-Pautoshot=helvaropening` (or `helvaropening<part>_<part>`)
- [x] Helvar's three lines voiced (Modal, 2026-10-24: `g_done` take 3, `g_near` take 3, `g_god` take 4, each checked to end on silence)
- [ ] The user to record in the pack and cut it to the song
