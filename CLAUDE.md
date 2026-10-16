# Groid Cinematics

Forge 1.20.1 (47.4.10), modid `groidcinematics`, package `com.groid.cinematics`.

Repo: `https://github.com/melvinczyk/GroidCinematics`
Main branch: `master`
Version: `gradle.properties:mod_version`

## Mission

Groid Cinematics adds cinematic boss scenes to the Groid Pack. Preserve existing architecture, cinematics, lore, and mod compatibility.

The full lore source is `lore/GROID_LORE_BIBLE.md`. Do not duplicate the lore here.

## Critical Rules

* **Never push to or modify the Groid server unattended.**
* Copying the built jar into the pack instance is a pack change: **ask first**.
* Boss mods are optional. Keep compat isolated under `com.groid.cinematics.compat.<mod>` and respect `mods.toml` optional dependencies.
* Do not rewrite working code without a reason.
* Before major changes, inspect the existing implementation and follow its patterns.
* Prefer small, targeted changes over broad refactors.
* Do not invent lore. Use the lore bible and existing mod dialogue as sources of truth.
* Keep this file concise. Put detailed system knowledge in dedicated documentation.

## Workflow

1. Create a task branch:
   `git fetch origin && git switch -c claude/<task> origin/master`
2. Inspect relevant code/docs before editing.
3. Implement the smallest correct change.
4. Test the affected feature in-game when possible.
5. Review screenshots/logs/results before declaring success.
6. Commit meaningful changes with `Co-Authored-By`.
7. Before landing:
   `./gradlew build`
8. Merge to `master`, push, tag a new version, and create the GitHub release when the task is complete.
9. Never reuse a released `mod_version`.

### Release

```bash
./gradlew build
# bump mod_version and commit
git switch master
git pull --ff-only
git merge --no-ff claude/<task>
./gradlew build
git push
git tag -a v<ver> -m "Groid Cinematics <ver>"
git push origin v<ver>
```

Release jar:
`build/libs/groidcinematics-<ver>.jar`

On the Windows box, do not use `gh`; use the GitHub REST API with the available `GH_TOKEN`.

## Architecture

### Scenes

Server:
`cinema/scene/SceneManager`, `ActiveScene`

Client:
`cinema/client/ClientScenes`, `CineScript`

Scene flow:

* Server starts a scene and synchronizes viewers.
* Client runs the scene from its clock.
* `shot()` controls cameras.
* `tick()` controls timed events.
* `render()` handles world effects.
* `hud()` / `fog()` handle presentation.
* `CineFx`, `CineHud`, and `CineSound` provide shared effects.
* Players are protected/frozen during scenes.
* **No music during scenes.**

When changing scene infrastructure, inspect existing scene implementations first.

### Boss Compatibility

Boss-specific code belongs under:

`com.groid.cinematics.compat.<mod>`

Boss mods are optional and must not make the base mod fail to load.

Compile against pack jars in `libs/`; `libs/` is gitignored.

### Layout

Domains: `cinema/` (scene engine), `wisp/`, `voice/`, `helvar/`, `gear/` (armor, weapons), `lore/`, `core/` (net, commands), `compat/<mod>` (optional boss mods). Details: `docs/RESTRUCTURE_STATUS.md`. Tests: `./gradlew test` (golden snapshots, `-Pgolden.update` re-records).

Commands: operators use one root, `/groid scene|boss|wisp|helvar|world`; players use `/wisp`. Never add a new root. See `docs/COMMANDS.md`.

### Lore

Canonical lore:
`lore/GROID_LORE_BIBLE.md`

The condensed lore in older versions of this file has been intentionally removed. Read the bible when a task involves story, dialogue, characters, factions, or canon.

### Voice

Voice tooling:
`tools/gen_voice.py`

Modal is for cost, not speed: one container, an L4, few takes (see `tools/voice_modal.py`).

Generated voice data should not be hand-edited. Generated scene timing/JSON should be regenerated through the tooling.

## Build / Test

Java 17.

```bash
./gradlew compileJava
./gradlew build
./gradlew runClient -Pautoshot=<scene>
```

Autoshot output is under `run/screenshots/`.

Common test scenes can be found by searching existing `-Pautoshot` usage rather than maintaining a large list here.

For previews:

```bash
python tools/make_preview.py <scene> out.mp4
```

## Development Environment

`libs/` may be symlinked when using worktrees; never commit the symlink.

For parallel work:

```bash
git worktree add ../GroidCinematics-<task> -b claude/<task>
```

Keep each major boss/task isolated when parallel sessions share the repository.

Do not kill arbitrary Java processes. Identify the dev client's PID first.

If synced-folder conflict copies such as `X 2.java` or duplicate build files appear, remove them before testing/building.

## Documentation

Use the repository as the persistent source of truth.

Before starting a task, inspect:

1. Relevant source code.
2. Relevant existing scene/boss implementation.
3. Relevant documentation.
4. Lore bible only when the task needs lore.

When a significant architectural decision is made, document it in the appropriate project file rather than expanding this file.

## Context Management

Claude sessions are disposable; the repository is persistent.

Do not depend on information that exists only in conversation history.

When a task becomes large:

* Re-read the relevant repository files.
* Prefer current code over remembered conversation state.
* Preserve working implementations.
* Record important decisions in project documentation.

**Keep `CLAUDE.md` short.**
