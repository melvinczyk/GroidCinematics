# Cinematic Engine

The scene engine every cutscene is filmed with, split out of Groid Cinematics on 2026-10-26 so later mods can use it. Its own mod
(`CinematicEngine/`, modid `cinematicengine`, package `com.groid.cine`); Groid World (`GroidWorld/`, modid `groidcinematics`) needs it.
The engine knows nothing of Groid: a mod registers its scripts, voice namespace, hushed scenes and player casts.

## How a scene runs

1. **Server** (`scene/`): a director starts a scene, `SceneManager.start(level, key, anchor, yaw, duration, ticker, onEnd)` or
   `SceneSpec.of(...)...start()`. The `ticker` runs every server tick (spawn, hold and release the boss); `onEnd` always runs once.
2. Every viewer is sent `CineNet.Start` once (key, anchor, front, seed, the scene's tick now). Late joiners get it mid-way.
3. **Client** (`client/`): `ClientScenes` makes the script registered for the key, runs its `tick(c, t)` cues on the scene's clock, and
   `CineCamera` films `shot(c)` (or `frameShot(c, partial)` every frame). `CineHud`, `CineFx`, `CineSound` draw and play what the cues ask.

## Writing a scene

A `CineScript` (shot, tick, render, hud, fog, hideMobs, end) is still the full interface. For new scenes use a **`Storyboard`**: shots laid
end to end, cues at ticks, no `if (t < 40) ... else if` chains.

```java
ClientScenes.register("mymod_reveal", () -> Storyboard.of()
    .shot(0, 60, "wide", (c, k, t) -> Cam.orbit(c.anchor, 22, 6, -30, 10, k, 60))
    .shot(60, 110, "push in", (c, k, t) -> Cam.dolly(c.at(14, 3, 2), c.at(6, 1, 2), c.anchor.add(0, 2, 0), Ease.INOUT.shape(k), 50))
    .path(110, 170, "whip", CamPath.of().key(0, a, look, 50).key(20, b, look, 40).key(60, d, look, 30, 0, Ease.OUT))
    .line(65, "boss", "reveal_1", NAME, 0xFF6020)
    .card(0, Component.literal("The Nether"), Component.literal("Burning Arena"), 100)
    .every(110, 170, 10, (c, t) -> CineSound.flat("minecraft:entity.warden.heartbeat", 1, 0.6F))
    .title(150, new CineHud.Title(...))
    .fog((c, pt) -> new CineScript.Fog(Cam.window(c.time(pt), 0, 20, 150, 170), 40, 0, 0, 0)));
```

- Each `shot` cuts in on its first tick (`.blend()` after it eases in instead). A `ShotFn` gets `k` (0..1 through the shot) and `time`: use
  them, not `c.t()`, so the director's view can draw the path ahead.
- `Cam`: `look`, `dolly`, `crane`, `orbit` (round a point or an entity's facing), `dollyZoom` (subject stays, world rushes), `overShoulder`,
  `track` (ride along), `handheld` (smooth, same on every screen), `dutch`; envelopes `ramp`, `window`, `k`.
- `CamPath`: ReplayMod-style keyframes (centripetal Catmull-Rom eye and aim, monotone fov and roll), placed every frame.
- `SceneCtx`: `c.at(front, right, up)` places anything on the scene's own axes; `c.random(salt)` is the same on every screen.

## Sound, speech and text

- `CineSound.at` (a point, or `at(id, c, f, r, u, ...)` on the scene's axes), `follow` (carried with an entity), `flat` (in your head),
  `ramp(id, at|null, volumeCurve, pitchCurve)` (a held sound shaped by the scene's clock, stopped with the scene), `sting`.
- Voices: `assets/<ns>/voice/<bank>.json` (lengths and loudness per tick) + sound `<ns>:voice.<bank>.<line>` + lang `cine.<ns>.<bank>.<line>`.
  A mod registers its namespace (`VoiceBank.register("groidcinematics")`); a bank is found by name (`"ignis"`) or named fully (`"mymod:ignis"`).
  `CineSound.line` (in your head, subtitled), `lineAt` (heard from where it is said), `lineTyped` (subtitle typed out at the voice's pace),
  `voice` (no subtitle), `bark` (in a fight, above the hotbar; `CineSound.speakerKey(bank, key)` for a speaker named otherwise).
  `VoiceBank.level(bank, line, t)` is how loud a line is at a tick (mouths, eyes, glows).
- `CineHud.title` (the boss card), `say` / `sayTyped` (the letterbox subtitle), `card` (a place card, low left), `caption` (words at a point in
  the world, a fixed size on screen), `speech` (words over an entity's head, carried with it).
- `CineFx`: `shake`, `flash`, `fade`, `tint`, `vignette`, `blur`.

## Even playback: what the engine does, what a scene can do (1.7.0)

- **After a hang** the scene is level with its sound again in the same frame. The game runs at most ten ticks a frame and forgets the rest, so
  half a second and more used to put the picture behind the voices for good. `GameClock` counts what was lost, `ClientScenes` makes it up and runs
  every cue missed (200 ticks at most), and a sound whose cue comes late starts that far in, or not at all if it would be over. `CineSound.late()`
  is how late the cue running now is, for a scene that starts sounds of its own making. A streamed sound (music) starts from its beginning.
- **Behind or ahead of the server** without a hang: a client more than 3 ticks behind runs 1.1x, one more than 10 ahead 0.5x, until level.
- **Sounds before their cue**: the game decodes a sound the first time it is played, so it was heard 16 to 410 ms late. A `Storyboard` has its
  `line`s decoded as it starts. Name the rest: `.preload(p -> p.sounds("mymod:boom").voice("ignis", "roar").textures(SKIN))`, or
  `CineScript.preload` in a script of your own. `ClientScenes.prepare(key)` does it before the scene (the boss is near): a cue in the first
  half second needs that.
- **A place nobody is at**: `SceneSpec.of(...).prepare()` a few seconds before `start()` has the server load it (held 20 s).
- **What is behind the camera** is still drawn if the scene draws it: `if (CineFx.seen(at, radius)) Actor.draw(...)`. Give the radius room. Not
  for a GeckoLib actor whose clip starts when it is first drawn, unless it may start late.
- **Zoom and roll** move every frame as the camera does. A shot marked exact is still put in place tick by tick: give it a `frameShot`.

## A scene a client runs by itself (1.8.0)

A fight whose cutscenes follow a synced state (Papon's) starts its own on each client: `ClientScenes.start(new CineNet.Start(id, key, ...))` with a
negative id, `ClientScenes.stop(id)` when the state is over. Its script answers `skippable` false (there is no server scene to vote on),
`keepsMusic` true if the song on stage plays on through it, and `untouched` true if its free, exact shots are to stand exactly where it says.

## Who watches: audiences and ferrying

`SceneSpec.audience(NEARBY | LEVEL | SERVER | LISTED)`, `.range(blocks)`, `.players(list)`. A scene with `.ferry(true)` (on by default for
SERVER and LISTED) takes viewers who are out of reach (another dimension, or farther than `ferryBeyond`) to its `viewPoint` as spectators
and puts them back exactly after (level, place, facing, game mode, flight). Their way home is saved on the player the moment they leave,
so a disconnect, crash or stop mid-scene still brings them back (at logout, or their next login). Example: a Nether boss's death shown to
everyone on the server:

```java
SceneSpec.of(nether, "ignis_death", altar, yaw, 400).ticker(beats::tick).onEnd(release)
    .audience(SceneSpec.Audience.SERVER).viewPoint(altar.add(0, 6, 0)).start();
```

Config `config/cinematicengine-common.toml`: `range`, `ferry`, `ferryBeyond`. Groid World keeps its own `scenes.range`
(`SceneManager.defaultRange`).

Spectators watch scenes like anyone else in the audience (and vote on the skip), but are never ferried. A mod can name *followers*:
`SceneManager.followers(player -> list)` gives, for a viewer, the players who see what they see; they join every scene that viewer
watches, mid-way if need be, from wherever they are, and count toward its skip like any viewer. `SceneManager.drop(player)` takes one out
of their scene at once (a following that ended). The scene camera hands the view back to whatever it was on before (Groid World's battle
view: the viewed player), unless the server has moved it since. Groid World's battle view (`/view`) uses this.

## The camera and walls

Non-free shots whose subject is walled off are turned round it, craned, then drawn in (`CineCamera.unblock`). New: every shot, free and exact
ones included, and every eased step between two shots, is kept 0.2 blocks clear of any block face (`CineCamera.clearOf`): an eye inside a
block or so close that the near plane cuts it open is moved forward along its aim, or lifted, until it has room. A shot that still clips is
logged: `[cine] clip: '<scene>' tick N (<shot>): camera inside a block ...` (a warning) or `... subject hidden from ...` (info), once per shot.
Search an autoshot run's log for them.

## Seeing and fixing a scene

- `/groid scene debug` (or the unbound "Scene debug" key): the overlay names the scene, its tick, the shot (`CineScript.shotName`; every
  `Storyboard` names its own), the camera's place, aim, lens and roll, whether the view is clear, and the last cues fired with their ticks.
- `/groid scene debug director`: the scene plays but the camera is not taken; walk the set while the camera is drawn (frustum, aim), with its
  trail and the path ahead (`CineScript.preview`), and the scene's anchor and axes (front red, right green, up blue).
- **How evenly it plays**: the overlay's frame line (fps, average, slowest 1 in 100, worst, and the scene's own share). In the log, every scene ends with
  `[cine] '<scene>' played: ... fps, slowest 1% ..., worst ... at tick N (<shot>)`, and a frame over 100 ms is named with its shot: `[cine] slow: ...`.
- `./gradlew runEngineClient -Pcinebench` (or `=stall,crowd`): films small scenes in a flat world, measures all of the above, logs `[bench] ...`
  and quits; about a minute after the game is up (`client/dev/CineBench`).
- `/groid scene pause|resume|step [ticks]|seek <tick>`: hold the clock on the server and every screen, run it on a few ticks, jump ahead.
- `/groid scene view <id> [players]`: watch a running scene from anywhere.

## Other mods using it

Depend on `cinematicengine` (mandatory, `[1.0,2)`), register scripts in client setup (`ClientScenes.register`), your voice namespace
(`VoiceBank.register(modid)`), mount `SceneCommands.scene()` under your own command, and start scenes with `SceneSpec`. Put
`cinematicengine.mixins.json` in your dev runs' `-mixin.config` args (see `GroidWorld/build.gradle`).
