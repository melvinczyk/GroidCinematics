# Groid Cinematics — boss cutscenes for the Groid Pack

Forge 1.20.1 (47.4.10) mod, modid `groidcinematics`, package `com.groid.cinematics`. Version: `mod_version` in
`gradle.properties`. Pack instance: `~/Documents/curseforge/minecraft/Instances/Groid Pack OG` (its own `CLAUDE.md`: **the
server is production**; never push to it unattended). Clients need this mod: shipping it is a pack release.

Goal: extravagant, creative cutscenes for the pack's bosses, starting with every **Mythic (tier 5)** boss
(`kubejs/server_scripts/boss_rewards.js`): Cataclysm's Ignis, Harbinger, Leviathan, Ender Guardian, Netherite Monstrosity,
Ancient Remnant, Maledictus, Scylla; Azazel (both), the Obliterator, the Roaring Knight, the Immortal. Done: **Ignis**.
Repeat fights always play the full scenes (user's choice). Bosses speak: a stock TTS stand-in until their cloned voices exist.

## How a scene works (Papon's cutscene method, generalised)
- **Server** (`scene/SceneManager`, `ActiveScene`): a boss director starts a scene (key, anchor, front yaw, length, ticker,
  onEnd). Everyone within `range` (64) gets one `CineNetwork.Start`; late arrivals get it with the original start time.
  Viewers take no damage. `Subject` names the boss once he exists. onEnd always runs (server stop included).
- **Client** (`client/ClientScenes` + a `CineScript` per key): everything is computed from the scene clock
  (`level gameTime - start`): `shot()` per tick (Marker camera, `CineCamera`: cuts, easing, wall avoidance), `tick(c, t)` cues
  for every tick (caught up after lag), `render()` world fx after particles, `hud()`, `fog()`, `showSelf()`.
- Screen fx `CineFx` (shake, flash, fade, tint, vignette, blur), `CineHud` (letterbox, subtitles, Souls-style title cards),
  `CineSound` (positional/flat sounds, voice lines with subtitles), `fx/Draw` + `CineRenderTypes` (additive, no depth write),
  `fx/Ember` (sprite particles: drift/spiral/converge, any particle-atlas sprite).
- `CineClientEvents`: player frozen, HUD/hand hidden, clicks cancelled (Papon's self-attack kick), fov/roll, fog.
- `CullingCompat.protect(type)`: Entity Culling + Sodium Extras whitelists for filmed bosses.
- Boss mods are **optional**: compat lives in `com.groid.cinematics.<mod>`, loaded only with the mod (mods.toml
  `mandatory=false`, `ordering=AFTER`). Compile against pack jars copied into `libs/` (gitignored) as `<name>-<ver>.jar`.

## Ignis (`cataclysm/ignis`)
- `IgnisBeats`: all four scenes' beats from line lengths (`voice/ignis.json`), shared by server and client.
- `IgnisDirector` (server): **Rekindling** on Burning Ashes into an Altar of Fire (right-click → checked next tick). The
  altar's public `summoningticks` is capped (`holdAltar`) so Cataclysm itself summons him on our `ignite` beat (both sides
  hold it; the client BE breaks blocks too). He is held (NoAI, invulnerable, no gravity, faced to the summoner, lowered onto
  the altar); target set at the title (Cataclysm starts his theme). **Soulfire**/**No Quarter**: his own PHASE_2/PHASE_3
  starting, animation tick held at 20 until `release`. **Extinguished Fire**: death clock held (`REMOVED_AT - FADE`).
  Holds are written on him (`GroidCineHeld`) and undone at scene end or his next load; done flags `GroidCineDone`.
- Client: `IgnisCineRenderer` replaces Cataclysm's (registered in an enqueued client setup, after Cataclysm's direct
  `EntityRenderers.register`), with `IgnisPoseModel` (bones by reflection on Ignis_Model's private fields; scene poses added
  after his own animation; tint) and `IgnisCineLayer` (white-hot pass, eye/heart flares, shield glow, bone positions caught
  into `IgnisStage` via the AFTER_SKY view matrix). Scripts implement `IgnisStage.Acting`.
- Rig (Ignis_Model, front = −Z, Y down): rot X > 0 tips forward/down; arms X < 0 swing forward/up; the sword runs along −Z
  of the fist (forward when the arm hangs). Bones: root, upperbody, head, right_arm_joint→right_arm→right_hand→right_fist→
  sword(blade at −49), left_arm_joint→left_arm→left_hand→left_big_guantlet→shield_root→shield.
- Burning Arena: 8 templates (`burning_arena1-8`, offsets in `AutoShot.PIECES`), ~85 square, round bowl, altar at
  +42 +44 +42, floor top one below the altar's base, four roads (a blackstone cross) to four gates ~36 out.

## Voice
`python3.11 tools/gen_voice.py [boss [line]]`: macOS `say` (Daniel) → pitched down, octave layer, saturation, crackle,
stone-hall reverb → `sounds/voice/<boss>/<line>.ogg`, `sounds.json`, lang subtitles, `voice/<boss>.json` (ticks + loudness
digits per tick). Lines in `LINES`; the scenes re-time themselves from the bank. Cloned voices later replace the engine.
Generated JSON: never hand-edit; titles/names in `lang/en_us.json` are hand-kept (gen_voice merges).

## Build, test
```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
./gradlew compileJava
./gradlew runClient -Pautoshot=ignis     # or intro|soulfire|berserk|death: run/screenshots/cine_*.png, then quits
./gradlew build                          # build/libs/groidcinematics-<ver>.jar
```
AutoShot makes/opens world `cine_shots`, builds the arena in the Nether at 0 40 0, plays the scenes, logs `[autoshot]`.
`run/options.txt`: muted, no pause on focus loss, no accessibility onboarding. In game: `/groidcine ignis
intro|soulfire|berserk|death`, `/groidcine list|stop`. Config `groidcinematics-common.toml`: `enabled`, `range`, `ignis`.
Textures: `python3.11 tools/gen_fx.py`.

## Rules
- Bump `mod_version` on every jar; never ship two jars with one version.
- Never push anything to the Groid server from here.
- Keep this file current and terse.
