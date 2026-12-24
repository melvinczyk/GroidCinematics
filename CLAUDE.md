# Groid World

A Forge 1.20.1 (47.4.10) mod, Java 17 (`github.com/melvinczyk/GroidCinematics`, branch `master`), and the engine it films with:
- **Groid World** (`GroidWorld/`): the Groid Pack's lore mod: boss cutscenes, the Wisp, Helvar's world, boss gear, world mechanics. Modid
  `groidcinematics` (never rename it: worlds would lose every item and entity), package `com.groid.cinematics`, version `gradle.properties:mod_version`,
  jar `groidworld-<ver>.jar`. Needs the engine. Its folder also holds `docs/`, `lore/`, `tools/` (asset generators, Blockbench viewers, voice) and `run/`.
- **Cinematic Engine**: a mod and repository of its own (`github.com/melvinczyk/CinematicEngine`), checked out beside this one as `../CinematicEngine`.
  Modid `cinematicengine`, package `com.groid.cine`. Groid World builds against its jar in `libs/` (`gradle.properties:engine_version`) and needs
  `engine_version_range`; `./gradlew install` in the engine puts the jar there. Its own `CLAUDE.md` is the short guide. Never copy its source in here.
- **A new cutscene is a film** (a JSON file or `Film.of` in Java), checked and pictured without the game: `../CinematicEngine/docs/SCENE_FILES.md`,
  `python ../CinematicEngine/tools/cine.py check|frames <file>`. Groid World's go in `GroidWorld/src/main/resources/data/groidcinematics/cine/`.

The root holds only `GroidWorld/` and the Gradle build (`settings.gradle`, `build.gradle`, `gradle.properties`, `gradle/`, the
wrapper) plus `libs/` (gitignored). Nothing else goes at the root. Paths in Groid World's docs, comments and tools are relative to `GroidWorld/`:
run `./gradlew` from the root and `python tools/...` from `GroidWorld/`.

## Rules

- **Branch for every change.** Start: `git fetch origin && git switch -c claude/<task> origin/master`. When finished: `./gradlew build`, bump
  `mod_version` (never reuse a released one; when the engine changed, set `engine_version` to its new jar, and widen `engine_version_range` on a major), merge into `master` (`git switch master && git pull --ff-only && git merge --no-ff claude/<task>`), build again, `git push`,
  then tag `git tag -a v<ver> -m "Groid Cinematics <ver>" && git push origin v<ver>`.
- Avoid making new worktrees, prefer making a new branch.
- At the end of every main fix, always merge back into master, always do this but if there are conflicts then notify the user.
- **Ask with options.** When a choice is the user's, ask it up front with AskUserQuestion, batching every open question into one call with concrete
  options. Fewer round trips, fewer messages.
- **Textures, icons, sprites, pixel animation: use the `codixel` skill** (`docs/PIXEL_ART.md`), preview first.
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

`../CinematicEngine/src/main/java/com/groid/cine/`: `film/` (scene files), `scene/` (server: `SceneManager`, `SceneSpec` audiences, `Ferry`, `VoiceBank`, `Staged`),
`client/` (`ClientScenes` + `CineScript`: `shot()` camera, `tick()` events, `render()` world fx, `hud()`/`fog()`; `Storyboard`, `Cam`, `CamPath`,
`CineCamera`, `CineSound`, `CineHud`, `CineFx`, `CineDebug`), `perform/`, `fx/`, `net/CineNet`, `command/SceneCommands`.
`GroidWorld/src/main/java/com/groid/cinematics/`: `cinema/dev/` (autoshot), `wisp/`, `voice/`, `helvar/`, `gear/`, `lore/`, `core/` (net, commands),
`boss/` (fight tracking, the ledger, gates: docs/BOSS_FIGHTS.md), `compat/<mod>`. Commands: operators `/groid scene|boss|wisp|helvar|world`, players `/wisp`; never add a root (`docs/COMMANDS.md`).

Docs (in `GroidWorld/docs/` unless named). Read the one for the area you touch:
- Engine (`../CinematicEngine/docs/`): `SCENE_FILES.md` (writing a scene: start here), `CINEMATIC_ENGINE.md` (scenes in Java, sound, audiences, debugging), `DIRECTING.md`. Repo state: `docs/RESTRUCTURE_STATUS.md` (layout, the cleanups, what is left).
- Operating the mod: `docs/COMMANDS.md`, `docs/SETTINGS_SCREEN.md`, `docs/DAMAGE_CAPS.md`, `docs/BOSS_FIGHTS.md` (fights, the ledger, the website's data), `docs/TROPHIES.md`, `docs/ARMOR_POWERS.md`.
- **The endgame economy (materials, gems, beast parts, essence, calamity drops, what is blocked): `docs/ENDGAME.md`: start there, then `docs/proposals/ENDGAME_REWARDS.md`.**
- Bosses: `docs/bosses/STATUS.md` (every boss), then one file per boss in `docs/bosses/`.
- Helvar and after: `docs/world_mechanics.md`, `docs/post_enforcer.md`, `docs/HELVAR_ENDGAME.md`, `docs/AGE_OF_THE_OPEN_HAND.md`. The Wisp: `docs/WISP.md`.
- The Delve and the Memory Hall (`docs/delve/`): `ENGINE.md` (the spec the code cites by section), `ROGUELIKE.md` (the loop, pacts, curses, kits, orb rating, the smith), `UPGRADES.md` (class talent trees and ranks, ranked Hall lines, the Upgrades screen, the kit audit), `FLOW.md` (how a floor is assembled; `-Pautoshot=delveflow`), `ROOMS.md` + `SETS.md` + `REFERENCES.md` (rooms: the rules, each set, the reference libraries), `GRAND_ROOMS.md`, `ENCOUNTERS.md` (bosses, minibosses, variants: no tier 5, tier 4 only in hard runs), `MOBS.md` (the mob waves), `FIGHTS.md` (fights, foe stats fit the run, the skill hold), `OVERHAUL.md` (verbs, relics, statuses), **`PROGRESSION.md` (proposal: gear/boon/mob balance audit, rings, Descents, the Crypt Keeper, meta budget)**, `MEMORY_HALL.md` (the hub, memory bosses, the 1v1 rules; `-Pautoshot=duel`), **`ROOM_AUDIT.md` (the hand audit of every generated room: the method, `tools/hand_room.py`, references, mistakes, what is done; read it before touching a room)**.
- Beasts (`docs/beasts/`): **`PITFALLS.md` (every way a beast went wrong, why, and the gate that catches it: read it first)**, **`BEAST_PLAYBOOK.md` (one beast from research to a merged, tested fight: the whole process, what every beast gets, wiring and hitboxes)**, **`ANIMATION_STYLE.md` (the approved animation style and recipe: re-rig, IK locomotion, idles; read it before animating any beast)**, `KOTM.md`, `ANTARCHY.md`, `GEMFED.md`, `MHEF.md`, `COMBAT.md`, `HUNT.md`.
- **Pixel art, textures, icons, sprites and mob skins: invoke the `codixel` skill first (Skill tool) and read `docs/PIXEL_ART.md`.** Art and effects: **`docs/MOB_ART.md` (mob models, textures, animations: the rules, what never to do, Blockbench verification; read it before any art work)**, `docs/VFX.md` (the effect library and its editor).
- Third parties: `docs/THIRD_PARTY.md`, `docs/notices/`. Not built yet: `docs/proposals/`.
Record decisions there, not here.

## Build and test

- **Test in game through the agent bridge: this is how we test everything now.** Start one client (`python tools/agent.py start --keep` from
  `GroidWorld/`) and keep it up; drive it live with `cmd`, `state`, `ents`/`ent`, `mode <test>` + `waitidle`, `log`, `report`, `shot`, `reload`
  (assets) and `datareload` (datapacks); restart (`stop`, `start --keep`) only for Java changes. Check facts (PASS/FAIL, entity data) before
  frames. A one-shot `-Pautoshot` launch is only for a final contact sheet or a batch (`-Pautoshot=a,b,c`). Guide: `docs/AGENT_TESTING.md`.

- `libs/` holds the pack's mod jars (gitignored, versions in `gradle.properties`); copy updated ones from the pack instance's `mods/`.
  The `-dev` jars (Simply Swords, Simply Tooltips: SRG mixins, no refmap) are never plain copies, or `runClient` dies at launch:
  make them with `python GroidWorld/tools/dev_remap_mixins.py <pack jar> libs/<name>-dev.jar`, then delete their folders in
  `~/.gradle/caches/forge_gradle/deobf_dependencies/local/`.
- `./gradlew build` (`GroidWorld/build/libs`; the engine's jar must be in `libs/`); `./gradlew test` (golden snapshots;
  `./gradlew test "-Pgolden.update"` re-records after a deliberate change). The pack needs both jars in `mods/`.
- In game: `./gradlew runClient -Pautoshot=<mode>` (Groid World with the engine; modes: the `MODES` table in `cinema/dev/AutoShot`, plus each boss compat's own). Frames go to
  `GroidWorld/run/screenshots/`. The log names every bad camera frame: `grep "\[cine\] clip" GroidWorld/run/logs/latest.log`.
  The engine alone: `./gradlew runClient` in `../CinematicEngine`.
  Autoshot hides the GUI (F1) for clean frames; `-Pautoshotgui` keeps it. Look at the frames before calling it done
  (from `GroidWorld/`: `python tools/sheet.py <glob> out.png`, `python tools/make_preview.py <scene> out.mp4`).
- Jar size (144 MB at 0.243.0; measure with `unzip -lv`, not folder sizes): after porting a mod's assets run `tools/shrink_sounds.py`,
  `tools/shrink_textures.py` and, for Blockbench-file models, `tools/slim_bbmodel.py` (docs/RESTRUCTURE_STATUS.md, the jar diet). Audio is most of it. Music is Vorbis q3 (`tools/make_*_music.py`). Never re-encode the shipped voice
  takes: they are already lossy, and a q2 pass over them (2026-10-28) sounded awful and was reverted.
- Worktrees (only when a branch will not do): `git worktree add ../GroidCinematics-<task> -b claude/<task>`; `libs/` may be a symlink there,
  never commit it. Never put one inside the repo (`.claude/worktrees/` copies were the "mods inside the mod").
- GitHub on the Windows box: no `gh`; use the REST API with `GH_TOKEN`.
