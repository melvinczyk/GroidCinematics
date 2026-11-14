# Groid World + Cinematic Engine

Two Forge 1.20.1 (47.4.10) mods, Java 17, one repo (`github.com/melvinczyk/GroidCinematics`, branch `master`):
- **Groid World** (`GroidWorld/`): the Groid Pack's lore mod: boss cutscenes, the Wisp, Helvar's world, boss gear, world mechanics. Modid
  `groidcinematics` (never rename it: worlds would lose every item and entity), package `com.groid.cinematics`, version `gradle.properties:mod_version`,
  jar `groidworld-<ver>.jar`. Needs the engine. Its folder also holds `docs/`, `lore/`, `tools/` (asset generators, Blockbench viewers, voice) and `run/`.
- **Cinematic Engine** (`CinematicEngine/`): the reusable scene engine. Modid `cinematicengine`, package `com.groid.cine`, version
  `gradle.properties:engine_version` (Groid World needs `engine_version_range`). Knows nothing of Groid: mods register scripts, voice namespaces,
  hushed keys, casts. Guide: `CinematicEngine/docs/CINEMATIC_ENGINE.md`.

The root holds only the two mod folders and the shared Gradle build (`settings.gradle`, `build.gradle`, `gradle.properties`, `gradle/`, the
wrapper) plus `libs/` (gitignored). Nothing else goes at the root. Paths in Groid World's docs, comments and tools are relative to `GroidWorld/`:
run `./gradlew` from the root and `python tools/...` from `GroidWorld/`.

## Rules

- **Branch for every change.** Start: `git fetch origin && git switch -c claude/<task> origin/master`. When finished: `./gradlew build`, bump
  `mod_version` (never reuse a released one; bump `engine_version` too when the engine changed, and widen `engine_version_range` on a major), merge into `master` (`git switch master && git pull --ff-only && git merge --no-ff claude/<task>`), build again, `git push`,
  then tag `git tag -a v<ver> -m "Groid Cinematics <ver>" && git push origin v<ver>`.
- Avoid making new worktrees, prefer making a new branch.
- At the end of every main fix, always merge back into master, always do this but if there are conflicts then notify the user.
- **Ask with options.** When a choice is the user's, ask it up front with AskUserQuestion, batching every open question into one call with concrete
  options. Fewer round trips, fewer messages.
- **Models, textures, animations, cinematics: check Blockbench first.** Before that kind of work, check that the Blockbench MCP plugin is up on
  port 3000 (`Test-NetConnection localhost -Port 3000`, or `GroidWorld/tools/bb_mcp.py`). If it is not, ask the user to open it.
- Never push to or change the Groid server unattended. Copying the jar into the pack instance is a pack change: ask first.
- Boss mods are optional: their code lives only in `compat/<mod>`, gated by `ModList.isLoaded`; the base mod must load without them.
- Do not invent lore unless asked but if you are asked you must reference the lore bible. Canon is `GroidWorld/lore/GROID_LORE_BIBLE.md` (read it when a task touches story or dialogue) and the mods' own dialogue.
- Small, targeted changes; follow the existing pattern next to the code you touch. Do not rewrite working code without a reason.
- No music during scenes. Generated voice/timing data is regenerated with `GroidWorld/tools/gen_voice.py`, never hand-edited (Modal: one container, L4, few takes).
- **Cloned voices cut off the last word.** The clone (Qwen3-TTS) stops generating inside the final syllable of almost every take: the
  spectrogram ends on a hard vertical edge. A trailing "..." does not fix it and an end-of-file level check is fooled by zero padding.
  Fix: put every new line in `PADDED` in `tools/gen_voice.py`. It is spoken with " Hmm." after it, and `cut_pad` cuts in the first 150 ms of
  silence after Whisper's end of the line's last word (so a final plosive's release survives). Verify by eye with a spectrogram of the
  built `.ogg`: the last word must decay into silence.
- Do not kill arbitrary Java processes; find the dev client's PID first. Delete sync-conflict copies (`X 2.java`) before building.

## Layout

`CinematicEngine/src/main/java/com/groid/cine/`: `scene/` (server: `SceneManager`, `SceneSpec` audiences, `Ferry`, `VoiceBank`, `Staged`),
`client/` (`ClientScenes` + `CineScript`: `shot()` camera, `tick()` events, `render()` world fx, `hud()`/`fog()`; `Storyboard`, `Cam`, `CamPath`,
`CineCamera`, `CineSound`, `CineHud`, `CineFx`, `CineDebug`), `perform/`, `fx/`, `net/CineNet`, `command/SceneCommands`.
`GroidWorld/src/main/java/com/groid/cinematics/`: `cinema/dev/` (autoshot), `wisp/`, `voice/`, `helvar/`, `gear/`, `lore/`, `core/` (net, commands),
`boss/` (fight tracking, the ledger, gates: docs/BOSS_FIGHTS.md), `compat/<mod>`. Commands: operators `/groid scene|boss|wisp|helvar|world`, players `/wisp`; never add a root (`docs/COMMANDS.md`).

Docs (in `GroidWorld/docs/` unless named): `CinematicEngine/docs/CINEMATIC_ENGINE.md` (the engine: writing, viewing and debugging scenes), `docs/RESTRUCTURE_STATUS.md` (layout, what is left to clean), `docs/boss.md` + `docs/*_CINEMA.md` (bosses), `docs/world_mechanics.md`, `docs/TROPHIES.md` (boss trophies: adding one),
`docs/BOSS_FIGHTS.md` (boss fights, the ledger, the website's data), `docs/delve/FLOW.md` (how a Delve floor is assembled: spine, branches, pacing, what a room can hold; `-Pautoshot=delveflow`), `docs/delve/ENCOUNTERS.md` (Delve bosses, minibosses, variants: no tier 5, tier 4 only in hard runs), `docs/delve/GRAND_ROOMS.md` (grand caverns, finds and hazards, reward shrines, the Fragment bank and starting shop), `docs/delve/SKILL_HOLD.md` (the Passive Skill Tree is off in a delve and given back; no Auto Leveling in the realm: `RATING.md`), `docs/delve/MEMORY_HALL.md` + `DUEL.md` (memory bosses: the hub you choose them in, tiers, the 1v1 rules; `-Pautoshot=duel`), `docs/delve/NORMALIZE.md` (delve foe stats fit the run: a table for big fights, a band by cost for the rest), `docs/post_enforcer.md`, `docs/HELVAR_ENDGAME.md` (Helvar's world), `docs/HELVAR_OPENING.md` (Reign of Helvar's opening titles), `docs/wisp_*.md` (the Wisp), `docs/ARMOR_POWERS.md`, `docs/VFX.md` (the effect library: data-driven effects, its editor), **`docs/MOB_ART.md` (mob models, textures, animations: the rules, what never to do, Blockbench verification; read it before any art work)**, `docs/proposals/` (not built).
Record decisions there, not here.

## Build and test

- `libs/` holds the pack's mod jars (gitignored, versions in `gradle.properties`); copy updated ones from the pack instance's `mods/`.
  The `-dev` jars (Simply Swords, Simply Tooltips: SRG mixins, no refmap) are never plain copies, or `runClient` dies at launch:
  make them with `python GroidWorld/tools/dev_remap_mixins.py <pack jar> libs/<name>-dev.jar`, then delete their folders in
  `~/.gradle/caches/forge_gradle/deobf_dependencies/local/`.
- `./gradlew build` (both jars: `CinematicEngine/build/libs`, `GroidWorld/build/libs`); `./gradlew test` (golden snapshots;
  `./gradlew test "-Pgolden.update"` re-records after a deliberate change). The pack needs both jars in `mods/`.
- In game: `./gradlew runClient -Pautoshot=<mode>` (Groid World with the engine; modes: the `MODES` table in `cinema/dev/AutoShot`, plus each boss compat's own). Frames go to
  `GroidWorld/run/screenshots/`. The log names every bad camera frame: `grep "\[cine\] clip" GroidWorld/run/logs/latest.log`. `./gradlew runEngineClient`:
  the engine alone (its own `CinematicEngine/run/`).
  Autoshot hides the GUI (F1) for clean frames; `-Pautoshotgui` keeps it. Look at the frames before calling it done
  (from `GroidWorld/`: `python tools/sheet.py <glob> out.png`, `python tools/make_preview.py <scene> out.mp4`).
- Jar size: audio is most of it. Music is Vorbis q3 (`tools/make_*_music.py`). Never re-encode the shipped voice
  takes: they are already lossy, and a q2 pass over them (2026-10-28) sounded awful and was reverted.
- Worktrees (only when a branch will not do): `git worktree add ../GroidCinematics-<task> -b claude/<task>`; `libs/` may be a symlink there,
  never commit it. Never put one inside the repo (`.claude/worktrees/` copies were the "mods inside the mod").
- GitHub on the Windows box: no `gh`; use the REST API with `GH_TOKEN`.
