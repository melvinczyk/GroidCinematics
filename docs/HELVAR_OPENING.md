# Reign of Helvar: the opening titles

An anime-style opening (Evangelion, JoJo: a cut on every beat, cast introductions, freeze-frame washes, speed lines) for the final phase of
Reign of Helvar, cut to Linkin Park's **"Faint"**. The song is laid on in the edit and never plays in game. Purely cinematic: every body is a
client-only actor (`cinema/fx/Actor`), so nothing is spawned, nothing fights, and the real world's mobs are hidden while it plays.

Code: server `compat/bfb/helvar/HelvarOpening` (the parts, the command); client `compat/bfb/helvar/client/Opening*`
(`OpeningScript` picks the reel for each moment; `OpeningThrone`, `OpeningHost`, `OpeningFour`, `OpeningTaken`; `OpeningKit` the beat grid
and actors; `OpeningMelee` the foes). The Paladin and the Enforcer come in through `compat/legendary/paladin/client/PaladinOpening` and
`compat/hadean/client/HadeanOpening`, each loaded only with its mod.

## Recording

`/groid helvar opening <part> [here]` (operators). The stage centres on the block you look at, its front turned back toward you; with `here`
it centres on your feet and faces the way you look. Each part's clock starts at its own time in the song, so its recording drops into the
edit at that time. Record at 20 TPS (singleplayer or an idle server): the scene clock is game ticks.

| part | song | where to run it |
|---|---|---|
| `throne` | 0:00.00 to 0:15.75 | Helvar's hall (the drawn throne sits where you look; his real body is hidden) |
| `nether` | 0:15.75 to 0:31.10 | the Nether, open ground (a soul sand valley or basalt flats read best) |
| `overworld` | 0:15.75 to 0:31.10 | the Overworld at night, open ground. Same cut points as `nether`, mirrored, so the edit can alternate them |
| `players` | 0:31.10 to 0:51.35 | flat open ground (the cards draw their own colour field) |
| `bosses` | 0:51.35 to 1:18.40 | the Nether (the fights) |
| `full` | 0:00.00 to 1:18.40 | anywhere: everything in one take, for timing |

No text is drawn (clean plates): titles go on in the edit. Only Helvar's three lines are heard (`voice.helvar.g_*`, no subtitle).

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
| 1:15.40 | 1508 | verse 2, quiet | Azazel in the dark: red eyes open, a smile. Black at 1:18.40 |

Retiming: the grid is `OpeningKit.beat(n)` (beat 0 at the drums); the edges are `HelvarOpening` (DRUMS, VERSE, CHORUS, BREAK1..3, END).

## The four (their own skin and gear)

Skins are bundled (`textures/opening/<name>.png`, from Mojang 2026-10-24). Gear is each player's own as worn on the Groid server
(playerdata pulled read-only 2026-10-24), full NBT in `assets/groidcinematics/opening/players.json`: armor, the weapon they carry, the offhand.
An item whose mod is missing is left off (the weapon falls back to a netherite sword), so the dev client shows less than the pack does.

| player | colour | armor | weapon |
|---|---|---|---|
| Zerobarbecue117 | ember | Enforcer hood, chest, legs; Resisteel boots | Resisteel sword |
| mysteriousmex21 | sculk teal | Sculk set (Epic Paladins) | Tempest |
| blindhustler | paladin gold | Possessed Paladin set (ours) | Slumbering Lichblade |
| melvin0czyk | soul blue | Orion set (ours) | Soul Great Sword |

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
- [x] All five parts and `full`, autoshot `-Pautoshot=helvaropening` (or `helvaropening<part>`)
- [x] Helvar's three lines voiced (Modal, 2026-10-24: `g_done` take 3, `g_near` take 3, `g_god` take 4, each checked to end on silence)
- [ ] The user to record in the pack and cut it to the song
