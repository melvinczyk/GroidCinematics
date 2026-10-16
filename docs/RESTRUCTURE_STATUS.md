# Restructure status (branch `claude/restructure`, 2026-10-16)

Goal: audit the codebase (468 files, ~92k lines), remove dead code, and regroup the packages by domain so new sessions can find things. **The modid stays `groidcinematics`.** Renaming it would delete items and entities from existing worlds (see the end of this doc).

## Done
1. **Dead-code pass 1** (commit 7153f01)
   - Removed `cataclysm/scylla/client/ScyllaRig` (never referenced) and `bfb/helvar/client/HelvarPoses` (superseded by `HelvarAnims`).
   - Removed 14 tracked sync-conflict copies (`X 2.*`). Each one was identical to or older than its original.
2. **Refactor safety net** (`./gradlew test`, JUnit 5)
   - `src/test/.../WispGoldenTest`: snapshots of every `tools/wisp_*_cases.txt` runner. It also feeds every case sentence (~3000) through `WispTalk.parse`, `WispHearing.pick` and 9 readers (Calc, QA, JunkAsk, ScanAsk, Undo, Affect, Memory, View, Give).
   - `src/test/.../LiteralsTest`: pins every string literal in `src/main/java`. That covers registry IDs, NBT/SavedData keys, commands, resource paths, lang keys and dialogue. Literals naming our own packages are skipped. The test also checks that every `com.groid.cinematics.*` class name written in a string still exists.
   - Snapshots live in `src/test/resources/golden/`. Re-record them with `./gradlew test -Pgolden.update` **only after a deliberate behaviour change**.
   - Fixed a bug the tests found: `WispQA.best` broke score ties by `HashMap` order over a record holding a `String[]` (identity hash), so the same question could get a different answer pool on each run. It now uses `LinkedHashMap`, which makes ties deterministic.
   - Not covered: scenes, rendering, entities and boss fights, which need a running Minecraft. Check those with `./gradlew runClient -Pautoshot=<scene>`.

## Package moves: DONE (tools/repackage.py, one commit)
453 classes moved; compileJava and compileTestJava pass. The final layout:

```
com.groid.cinematics
├─ GroidCinematics, CineConfig   (@Mod entry and config, kept at the root)
├─ core/     net/, command/
├─ cinema/   scene/, perform/, client/ (CineScript, Shot, CineCamera, CineFx, CineHud, CineSound, ClientScenes, SceneCtx, BlurFx, CullingCompat, CineClientEvents), fx/, dev/ (autoshot)
├─ wisp/     the Wisp (was lore/helvar/wisp) + wisp/client (renderer, clicks, photo)
├─ voice/    unchanged
├─ helvar/   Helvar's world (was lore/helvar: army, clone, eye) + host/ (GeckoLib mobs, was geckolib/host) + client/ (his Fx and renderers)
├─ gear/     armor/, weapon/
├─ lore/     LoreCommand, LoreData, LoreEvents + client/ (tooltips, quotes)
└─ compat/   one package per optional mod. compat/bfb/helvar is Helvar's BFB boss fight; it stays under compat because it needs Block Factory's Bosses.
```

Optional-mod gating is unchanged (`ModList.isLoaded` in `GroidCinematics`). Registry IDs and the modid are untouched.

## Open issues for the next agent
- **Tests not green after the move.** `./gradlew test` was not run after the move. Before the move, everything passed except `WispGoldenTest.readers` for **WispQA**: its output still changes between JVM runs even with the RNG seeded and the `LinkedHashMap` fix. There is more hash-order or identity-hash nondeterminism in `wisp/WispQA` (look for other `HashMap`/`HashSet` iteration over records holding arrays, and for any other `Random`). Fix it, then re-record with `-Pgolden.update`, then run the full suite twice.
- A few short package names in comments and docs are stale (`geckolib.host` in `helvar/army/Units.java` and `docs/world_mechanics.md`).
- Optional: delete `tools/repackage.py` once nobody needs it for reference.

## Still to do after the moves
- Method-level dead code (unused methods and fields) still needs a pass per package. Only class-level dead code has been checked so far.
- Update `CLAUDE.md` architecture paths and `docs/*.md` to the new packages.

## Why the modid is not renamed
Renaming `groidcinematics` to `groidlore` would make Forge delete every saved item, entity and effect from this mod, orphan SavedData, and break pack scripts and quests. If the name has to change, change only `displayName` in `mods.toml`, or do a full `MissingMappingsEvent` migration with world backups.
