# Restructure status (2026-10-16)

Goal: make the codebase (~450 classes, ~92k lines) easy for agents and new work to read: remove dead code, group packages by domain,
cut operator command sprawl, and keep behaviour identical. **The modid stays `groidcinematics`.** Renaming it would delete items and entities from existing worlds (see the end of this doc).

## Done

### Pass 1 (branch `claude/restructure`, merged in 0.66.0)
1. **Class-level dead code.** Removed `ScyllaRig`, `HelvarPoses` and 14 tracked sync-conflict copies (`X 2.*`).
2. **Refactor safety net** (`./gradlew test`, JUnit 5).
   - `WispGoldenTest`: snapshots of every `tools/wisp_*_cases.txt` runner, plus every case sentence (~3000) through `WispTalk.parse`, `WispHearing.pick` and 9 readers.
   - `LiteralsTest`: pins every string literal in `GroidWorld/src/main/java` (registry IDs, NBT/SavedData keys, commands, resource paths, lang keys, dialogue), and checks every `com.groid.cinematics.*` class name written in a string still exists.
   - Snapshots live in `GroidWorld/src/test/resources/golden/`. Re-record with `./gradlew test "-Pgolden.update"` (quote it in PowerShell) **only after a deliberate behaviour change**.
   - Not covered: scenes, rendering, entities and boss fights. Check those with `./gradlew runClient -Pautoshot=<scene>`.
3. **Package moves** (one commit, 453 classes):

```
com.groid.cinematics
├─ GroidCinematics, CineConfig   (@Mod entry and config, kept at the root)
├─ core/     net/, command/ (CineCommand: the /groid root)
├─ cinema/   scene/, perform/, client/ (CineScript, Shot, CineCamera, CineFx, CineHud, CineSound, ClientScenes, SceneCtx, BlurFx, CullingCompat, CineClientEvents), fx/, dev/ (autoshot)
├─ wisp/     the Wisp + wisp/client (renderer, clicks, photo); WispTestCommands (/groid wisp)
├─ voice/    voice chat hearing
├─ helvar/   Helvar's world (army, clone, eye) + host/ (GeckoLib mobs) + client/ (his Fx and renderers); HelvarTestCommands (/groid helvar, plus eye/fetching/regard/dawn/king)
├─ gear/     armor/, weapon/
├─ lore/     LoreData, LoreEvents + client/ (tooltips, quotes)
└─ compat/   one package per optional mod. compat/bfb/helvar is Helvar's BFB boss fight; it stays under compat because it needs Block Factory's Bosses.
```

### Pass 2 (branch `claude/restructure-2`, 0.67.0)
1. **Commands: four roots down to two** (`docs/COMMANDS.md`). `/groidcine`, `/groidlore` and `/wispspot` are gone. Operators use `/groid scene|boss|wisp|helvar|world`;
   players keep `/wisp` (with `spot` folded in). `lore/LoreCommand` (a 390-line flat list of ~45 subcommands) was split into `wisp/WispTestCommands` and
   `helvar/HelvarTestCommands`. The seven rider variants became `rider soul|pale [near|far]|knight|omen`. All dev shot scripts and docs were updated.
2. **Tests green and deterministic.** `Golden.check` normalises CRLF (Windows `println`), which had failed 8 of 12 tests on Windows. `WispQA.synthesize` iterated a
   `HashMap<Pool, ...>` whose keys hash their arrays by identity, so ties for a subject's owner pool changed every JVM run; it is a `LinkedHashMap` now (file order).
   The suite passed twice in a row afterwards.
3. **Method-level dead code** (found by name-reference scan, then read by hand): `HelvarAnims.Frame.mixBones`, `HelvarDeathScript.faceAt`, `CataFx.ignisExplode`,
   `IgnisFx.drawVeins/drawVortex/overShoulder` and its colour constants, `IgnisIntroScript.veinDir`, `ScyllaFx.rainCloud`, `PaladinFx.ledgerLine/strikeOut`,
   `PaladinPoseModel.lookUp/boneAt`, `Powers.ownSource`, `HostDirector.tierName`, `HelvarFxDraw.rifts/gusts`, `WispBattleTalk.looksLike`, unused private fields
   (`Camps.PATROL_EVERY`, `Bearers.MAX_KEPT`, `SoulRider.aimYaw`) and unused imports.
4. **The superseded Echo body**: `helvar_echo.geo.json`, `helvar_echo(_emissive).png`, `tools/gen_helvar_echo.py` and their constants. Since dc58c7d the Echo wears his own skin.
5. Stale package names in docs/comments fixed (`lore/helvar/...`, `geckolib.host`). `tools/repackage.py` removed (one-off, in git history).
6. `libs/` synced with the pack's mods (citadel 2.6.3, summonerscrolls groid151, bettercombat 1.9.0, cloth-config 11.1.136, Jaden's groid7).
   bettercombat and cloth-config had been missing from `libs/`, so the build could not resolve on this machine.

7. **Scripts and docs.** `tools/bb_pose_hadean.py` folded into `tools/bb_pose.py` (`... hadean`), `tools/contact.py` dropped for `tools/sheet.py`,
   `tools/rp.sh` and tracked `logs/*.gz` removed (`logs/` ignored). `docs/HANDOFF_2026-10-14.md` and `lore/WORLD_TOUCHES.md` (a duplicate of
   `world_mechanics.md`'s quick map) removed; the unbuilt Wisp mob-lore proposal moved to `docs/proposals/`. `CLAUDE.md` cut to rules + pointers.
8. Autoshot hides the GUI (F1) from its first tick; `-Pautoshotgui` keeps it. Plans that show the HUD for a shot still can.

Asset generators and Blockbench viewers in `tools/` that nothing references (`gen_fx.py`, `gen_wisp_motes.py`, `gen_paladin_blade.py`; `bb_hound.py`, `bb_roaring.py`,
`bb_weapons.py`; `voice_live.sh`) were kept: the generators are how shipped assets were made, the viewers are how a model is reviewed.

### Pass 5: the engine leaves (branch `claude/engine-own-mod`, 2026-12-23)
The Cinematic Engine is its own repository, `github.com/melvinczyk/CinematicEngine` (its history went with it), checked out as `../CinematicEngine`. This one
builds Groid World alone, against the engine's jar in `libs/`. The passes below are as they were: their `CinematicEngine/` paths are in that repository now.

### Pass 3: two mods (branch `claude/engine-split`, 2026-10-26)
The repo builds two mods. `CinematicEngine/` (modid `cinematicengine`, package `com.groid.cine`): what was `cinema/scene|client|perform|fx|mixin`,
made mod-agnostic (its own channel `CineNet`, config, mixins; voice banks, hushed scenes and player casts registered by the mod that owns
them) and extended (see `docs/CINEMATIC_ENGINE.md`). `GroidWorld/` (modid `groidcinematics`, package `com.groid.cinematics`, jar
`groidworld-<ver>.jar`): everything else, depending on the engine. `cinema/dev` (autoshot) stayed in Groid World. Gradle: one root,
`settings.gradle` includes both, shared setup in `gradle/forge-common.gradle`, `run/` and `libs/` at the root (run/ moved in pass 4).

### Pass 4: one folder per mod, a smaller jar (branch `claude/repo-cleanup`, 2026-10-28)
1. **The root is the two mods and the Gradle build.** `docs/CINEMATIC_ENGINE.md` went to `CinematicEngine/docs/`; the other docs, `tools/`, `lore/`
   and `panoramas/` went into `GroidWorld/`, and the dev `run/` to `GroidWorld/run/` (the engine already had `CinematicEngine/run/`). `libs/` stays at
   the root: both builds read it. Paths in Groid World's docs and tools are now relative to `GroidWorld/` (run tools from there); tests run in
   `GroidWorld/` too (`Golden.DIR`, `LiteralsTest.SRC`).
2. **Tools' paths.** Each tool's `ROOT` is now the Groid World folder: `'GroidWorld/src/...'` became `'src/...'` and `libs` became `../libs`. Eleven
   tools (`make_*_music.py`, `make_rider_sfx.py`, `gen_twisted_anims.py`, `bb_weapons.py`, `host_mobs/{build,build2,abomination,hound,hunt_alpha,reskins}.py`)
   still wrote to the one-mod layout's `src/main/...` at the root (the stray empty root `src/` came from them); they are right again. `bb_hadean.py`
   picks the newest hadean jar instead of a deleted 0.25.5.
3. **Deleted.** Two orphaned copies of the old one-mod repo in `.claude/worktrees/` (1.7 GB, unregistered) and `../GroidCinematics-helvar-boss`
   (0.64.0, its one extra doc already in `docs/proposals/`); the stale root `build/`; old jars; duplicate `libs/` versions. Dead classes: eleven empty
   `wop/client/fx/moves/*VfxClient` stubs, `PaimonDisabledMove`, `PaimonTuning` (decompile leftovers nothing called). `tools/WispHearBench.java.txt`
   (a one-off). Stale docs: worktree set-up notes in `HELVAR_ENDGAME.md`, `setup_vosk.py` in the voice config comment (it is `/wisp voice setup`).
4. **Jar 37.3 MB to 31.6 MB.** What it was: music 12.1 MB (5 tracks, ffmpeg's built-in Vorbis at q5), voices 11.1 MB (332 takes, 32 minutes, q4),
   classes 4.9 MB, textures 6.7 MB (Paimon's basalt 1.5 MB alone). Music is libvorbis q3 now (7.4 MB; `make_*_music.py` encode so),
   the basalt 512 px (0.4 MB; `gen_paimon_assets.py` halves it). Voices stay as they are: re-encoding the q4 takes at q2 saved 2.9 MB but
   sounded awful (a second lossy pass) and was reverted. Checked and not worth it: unreferenced assets (0.16 MB, nearly all looked up by name at runtime),
   byte-identical duplicates (0.28 MB, solo trophies that share a texture on purpose), lossless PNG recompression (0.2 MB).

## The cleanup of 2026-11-14 (0.240.0)

- **Branches.** Everything unmerged went into master (dens wave 3, the authored memory arenas, the Draugr summon fix: 0.239.0); every merged branch and
  worktree was deleted, local and remote. Left on purpose: `claude/memory-arenas` (worktree `../GroidCinematics-arenas`), whose last commit is the
  half-written standing arena sites (`memory/Sites`, does not compile yet).
- **Autoshots.** `cinema/dev/AutoShot` is one table of modes (`MODES`: name, test world, plan) plus each boss compat's own (`otherPlan`: `helvar*`, `azaz*`,
  `dragon*`). Every mode written before 2026-10-24 is gone with its `*Shots` class: the Ignis default, the Cataclysm/Legendary/Hadean/Fairkeeper scene shots,
  armor powers, weapons, the mansion seal, boss reset, the Wisp, the host, the Eye, lore, the Calling, most of Tremorzilla and Lux. An unknown mode now says so
  in the log and lists the modes. To bring a scene shot back, write a plan and add one `modes(...)` line.
- **Commands.** 482 command nodes to about 365: the test and preview trees are deleted (list in `docs/COMMANDS.md`). What is left is what an operator runs,
  what the Memory Hall summons with, and what the kept autoshots call.
- **Settings screen.** Eight tabs, folding groups, 116 of 193 settings listed (`docs/SETTINGS_SCREEN.md`).
- **Dead code.** 62 ported classes nothing named, and about 3,600 static or private members nothing named (unused ported settings and their setters, constants,
  the helpers of the removed tests): about 21,000 lines in all. The scan is name based (a name used anywhere else, even in a string or a doc, keeps the
  member), skips annotated members, mixins and fields whose initialiser calls something, and was checked by a full build and the golden tests.
- **Not split:** `memory/delve/Delve.java` (2.9k lines) and `wisp/WispMind.java` (2.4k) are single stateful classes with no nested-type seam; splitting them
  is design work on features still being built, not a mechanical move.

## The cleanup of 2026-11-14, second pass (0.241.0): docs, tools, shared code

- **Tools: 68 MB to 6 MB.** `tools/refs/` (721 structure pieces of other mods) is no longer tracked: `tools/refs/README.md` says which jar each came from,
  for the day a new room is ported. Deleted: 33 one-off scripts (the `_more`/`_expanse`/`_3` room makers, the `fix_*` and old `wire_*` passes, checks
  that newer tools replaced), the two picker pages, `srg_to_mojmap.py` (a copy of `srg_to_moj.py --apply`). **Kept on purpose:** each set's base room
  maker (`make_<set>_rooms.py`): newer tools import them for their palettes and parts (`make_smithies.py`, `delve_kit.py`, `make_flow_arenas.py`), and every
  `port_*.py` (they hold the fixes a re-port needs).
- **Docs: 93 files to 53, 11 MB to 1.2 MB.** Built or dropped proposals, one-time audits, research and all images deleted. One doc per feature:
  `delve/SETS.md` (the eleven set notes), `delve/ROGUELIKE.md` (+ branches, curses, kits, rating, smith), `delve/MOBS.md` (the mob waves),
  `delve/FIGHTS.md` (+ normalize, skill hold), `delve/MEMORY_HALL.md` (+ duel), `WISP.md` (the four wisp docs), `bosses/` (every boss doc; `boss.md` is
  `bosses/STATUS.md`), `beasts/`. `delve/ENGINE.md` is the old Memory Dungeons proposal: the code cites it by section. Every path in code, tools and docs
  was repointed. `proposals/` holds only what is not built.
- **Resources: left alone.** A name scan flagged under 4 MB of 366 MB, nearly all names built at runtime (Wisp faces, glow masks, numbered frames). The
  size is real content: structures 123 MB, sounds 70 MB, textures 53 MB, the Exo Mechs' models 49 MB.
- **Shared code.** `core/scene/SceneHold` (hold, release, face the nearest player: eleven identical copies in the boss directors now call it),
  `added/PortCommands.summon` (six ported mods' identical summon command), the Roaring armor layers share `hsv` and `toArmorLocalDelta`. A scan for
  methods repeated word for word outside `added/` found about 400 lines in all; what is left of it is pose-model `rot`/`pos` and scene-script helpers
  inside separate optional compats.

## The jar diet of 2026-11-14 (0.243.0): 185 MB to 144 MB

What the jar is made of was measured first (compressed size per folder: `unzip -lv`), because the folder sizes on disk mislead: the Exo Mechs' 49 MB of
models were 11 MB in the jar, the 120 MB of structures 25 MB.

- **Sound effects, 59 MB to 37 MB** (`tools/shrink_sounds.py`): mono for anything up to 20 s (an entity sound has to be mono to fade with distance), 44.1 kHz
  at most, Vorbis q3, replaced only when under 90% of the file. **Not touched: `sounds/voice`** (the cloned takes; the rule above stands) **and `sounds/music`**.
- **Textures, 45 MB to 29 MB** (`tools/shrink_textures.py`): lossless for all but 19 files (strongest zlib, palette PNGs where a texture has 256 colours or
  fewer; every pixel checked identical). The 19: the Soul of Cinder's 2048x3616 skin and two lightning strips at half size, a 1024 particle at 512, and every
  boss trophy's texture capped at 512 on its long side (some were the boss's full skin). Our own hand-painted art is not in that list.
- **Exo Mech models, 49 MB to 39 MB on disk, 11 MB to 7 MB in the jar** (`tools/slim_bbmodel.py`): the mod ships Blockbench project files and parses them at
  start; editor state, embedded images, unused vertices and digits past a thousandth of a pixel are gone. All 286,589 faces were compared with the originals
  (same order, same texture, within 0.0006 px); bones and animations are byte for byte. Fewer polygons would be an art change, not done.
- **Structures: nothing gained, nothing changed.** Half of every delve room file is stored air, but the jar's own compression already removes it: stripping
  it saved 1.2 MB of jar for a change to 1,001 rooms, so it was reverted. Their 24 MB is real blocks; only fewer or smaller rooms would cut it.
- Also measured and not worth it: byte-identical duplicate files (0.9 MB of images and sounds), sounds no `sounds.json` names (0.6 MB).
- What is left in the jar: sounds 51 MB (voice 10.6 and music 7.1 of it), textures 28 MB, structures 25 MB, classes 16 MB, Exo models 7 MB.

## Still to do
- **Dead-code scan of the remaining hits.** The scan (a name that appears only at its declaration) also lists Minecraft overrides and `@SubscribeEvent` handlers;
  those are live. Things that look unused but were kept on purpose: `ScyllaBeats.SLEEP` and `ObliteratorBeats.RITUAL` (they document the other mod's values).
- **Large files** worth splitting next, by size: `memory/delve/Delve.java` (~2.9k), `wisp/WispMind.java` (~2.4k), `cinema/dev/MemoryShots.java` (~2.3k), `wisp/Wisp.java` (~1.9k), `wisp/Wisps.java` (~1.4k; its commands could move to `wisp/WispCommands`).
- **Duplicated boss plumbing.** Every `compat/*/*Commands` repeats "find the nearest boss within N blocks, else fail" (each with its own class and range). A shared helper in `core/command` would cut that.
- Port long `if (t < ...)` scene scripts to `Storyboard` when they are next touched (not before: they work).
- Check the renamed commands in game (`-Pautoshot=eye`, `-Pautoshot=host`, the boss autoshots).

## Why the modid is not renamed
Renaming `groidcinematics` would make Forge delete every saved item, entity and effect from this mod, orphan SavedData, and break pack scripts and quests. If the name has to change, change only `displayName` in `mods.toml`, or do a full `MissingMappingsEvent` migration with world backups.
