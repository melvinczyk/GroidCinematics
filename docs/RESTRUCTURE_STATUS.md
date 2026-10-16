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

> **Unverified:** the final full `./gradlew test` run after the WispQA fix was interrupted. Run it first; if a snapshot differs only because of the tie fix, re-record with `-Pgolden.update`.

## Next: package moves (approved by the user)
Do one domain per commit, and run `./gradlew compileJava test` after each one. Only `WispGoldenTest.WISP` (the package constant) should need editing in the tests.

```
com.groid.cinematics
├─ core/     GroidCinematics, CineConfig, net/, command/
├─ cinema/   scene/, perform/, client/ core (CineScript, Shot, CineCamera, CineFx, CineHud, CineSound, ClientScenes, SceneCtx, fx/), dev/ (autoshot)
├─ wisp/     lore/helvar/wisp + client/WispRenderer, WispClicks, WispPhotoFx
├─ voice/    unchanged
├─ helvar/   bfb/helvar + lore/helvar (army, clone, eye, Brand, Bearers...) + client/Helvar* + geckolib/host mobs
├─ gear/     armor/, weapon/
├─ lore/     LoreCommand, LoreData, LoreEvents, LoreTooltips, LoreQuotes
└─ compat/   one package per optional boss mod (alexscaves, azazel, bark, cataclysm, dnl, eeeab, hadean, legendary, mutantmonsters, mutantmore, roaring, simplyswords)
```

Things a move must keep or update:
- The `@Mod` / `@EventBusSubscriber` classes. They self-register, so nothing references them (e.g. `CineClientEvents`, `HelvarLayers`, `WispClicks`, `HelvarScale`). Don't mistake them for dead code.
- The optional-mod isolation: compat classes must only be loaded behind `ModList.isLoaded` checks.
- Package names in comments, docs, `tools/*.sh`, `tools/*cases.txt` headers and `mods.toml`.
- `VoiceLive` / `VoiceBench` are developer CLIs (`main`). Keep them.

## Still to do after the moves
- Method-level dead code (unused methods and fields) still needs a pass per package. Only class-level dead code has been checked so far.
- Update `CLAUDE.md` architecture paths and `docs/*.md` to the new packages.

## Why the modid is not renamed
Renaming `groidcinematics` to `groidlore` would make Forge delete every saved item, entity and effect from this mod, orphan SavedData, and break pack scripts and quests. If the name has to change, change only `displayName` in `mods.toml`, or do a full `MissingMappingsEvent` migration with world backups.
