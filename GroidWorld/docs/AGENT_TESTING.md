# Agent testing: one client, driven over a socket

Autoshot (`-Pautoshot=<mode>`) boots a client (about 2-4 minutes), makes a fresh world, runs one plan and quits. For an agent iterating on
a change that is the expensive part, and screenshots are the only thing it gets back. The agent bridge keeps one client up and answers in
data. Use it first; take screenshots only for what only pixels can show.

## Which tool for which question

| Question | Use |
|---|---|
| Pure logic: math, plans, maze/flow layout, damage caps | JUnit (`./gradlew test`): no game at all |
| Does a mechanic work (HP, gear kept, gates, loot, AI targets, attack lands) | bridge: `cmd`, `ents`, `ent`, the mode's `PASS/FAIL` lines via `log` |
| A whole existing test plan | bridge `mode <name>` then `waitidle`, then `log`; or batch launch `-Pautoshot=a,b,c` |
| Textures, models, lang, sounds changed | bridge `reload` (no relaunch) |
| Datapacks, loot, tags changed | bridge `datareload` |
| Java changed | relaunch (`stop`, `start --keep`): the kept world skips world generation |
| How it looks: framing, art, a scene | `shot` at the moments that matter, or a cinematic's mode with its `shots(...)` |
| What happened in a finished run | `agent.py report`: PASS/FAIL, distinct errors with the first `com.groid` frame, bad camera frames, shots |

## Commands

From `GroidWorld/`:

```
python tools/agent.py start [--mode m[,m2]] [--keep] [--gui] [-- -Pother=x]   # background launch, returns when the bridge is up
python tools/agent.py ping
python tools/agent.py state                       # pos, dim, hp, screen, running scene + its tick, camera, fps, queue idle
python tools/agent.py cmd summon zombie ~ ~ ~4    # any command, op 4; replies with its chat output
python tools/agent.py ents 24 zombie              # nearby entities: id, type, pos, hp, target, running AI goals
python tools/agent.py ent 123                     # one entity in full: attributes, effects, tags, motion, NBT
python tools/agent.py mode memory                 # queue a test plan; then:
python tools/agent.py waitidle 600
python tools/agent.py log                         # new telling lines since the last call (PASS/FAIL, errors, [autoshot], camera clips)
python tools/agent.py waitscene <key> 120         # block through a scene
python tools/agent.py use                         # right-click with the main-hand item, as the player (an orb: into the Memory Hall)
python tools/agent.py click 400 210               # left-click the open screen at GUI-scaled x y (a button, a tab)
python tools/agent.py view back                   # third person (first | back | front): to see the player's own effects, e.g. the element gems' auras
python tools/agent.py shot boss_open [gui]        # run/screenshots/boss_open.png (path printed)
python tools/agent.py "cmd time set day ;; wait 20 ;; shot noon"   # several in one call
python tools/agent.py report [log]                # summary of latest.log (also works on a normal autoshot run)
python tools/agent.py stop
```

The bridge listens on 127.0.0.1 only (port 25599, `-Pagentport`, `GROID_AGENT_PORT` for the tool).
**One port per checkout.** Several sessions run clients at once (other worktrees). A second client cannot take 127.0.0.1:25599, binds it on IPv6
instead, and `agent.py` (IPv4) then talks to the *other* session's client: commands land in someone else's world (2026-11-14). Every worktree
sets its own `GROID_AGENT_PORT` (e.g. 25633) for both `start` and every later call, and checks `state` (dimension, position) before acting.
Find your own client by its working directory (`lsof -a -p <pid> -d cwd`) before killing anything. Protocol: one line in; reply lines,
then a line holding `.`. Code: `cinema/dev/AgentBridge.java`, launched by `AutoShot` in mode `agent` or with `-Pagent` after any mode.

## Launch options

- `-Pautoshot=a,b,c`: several modes in one launch and one world (the first mode's). A mode that wants another world logs a warning. A boss
  compat's own modes (`helvar*`, `azaz*`, `dragon*`) run only as the first.
- `-Pkeepworld`: reopen the last test world instead of deleting and generating it.
- `-Pagent`: keep the client up after the plan and open the bridge.

## Writing tests the bridge can read

- Log checks as `[<area>-test] PASS|FAIL <what>` (`MemoryShots.check`): `log` and `report` pick them up.
- Prefer facts over frames: log the numbers (HP before/after, distance, phase, which goal ran) next to any screenshot.
- New plan: add it to `AutoShot.MODES`; it then runs from a launch, a batch and the bridge's `mode`.

## Considered and not built

- GameTests on a dedicated server: the pack's client-only mods do not load there (see `build.gradle`'s damageaudit note), and the
  memory/Delve plans need a real player.
- Java hotswap: plain JDK 17 swaps only method bodies; relaunch with `--keep` instead.
- Pixel diffs against golden frames: the pack's random mobs, particles and lighting make frames differ run to run.

## Real gear: the planned Apotheosis stack (`-Papoth`)
Anything that reads affixes, rarities or sockets is tested on real Apotheosis loot, never on hand-written `affix_data` (owner, 2026-11-24). The live pack is
on Apotheosis 7.3.5; the planned stack is opt-in for the dev client: `python tools/agent.py start --keep -- -Papoth`. It loads, from `libs/`:
`Apotheosis-1.20.1-7.4.8.jar` (upstream, from the Gradle cache; our `Apotheosis-Groid` 7.4.8 fork was not found on disk), `apotheotic_additions-2.2.2.jar`
(cursemaven file 6393313: Artifact, Heirloom, Esoteric), `fallen_lib_core-1.4.6.jar` and `fallen_lib_runtime-1.4.6.jar` (its dev builds, from the Gradle cache)
and `fallen_gems_affixes-groid.jar` (built from `Documents/FallenGemsAffixes-Groid`, `./gradlew build --offline -x test`, copied in by hand). Placebo and
Apothic Attributes are the usual ones. The Fallen fork logs errors for its add-ons of mods the dev client lacks (guns, Ice and Fire): harmless.
Real loot: hold a base item and `/apoth lootify <rarity>` (`apotheotic_additions:artifact|heirloom|esoteric`, `apotheosis:rare` ...; it answers "result 0"
but works), then move it off the hand (`item replace entity @s hotbar.N from entity @s weapon.mainhand`). `/apoth set_sockets <n>` sets the count.
Rebuilt 2026-11-25 from the `test` instance's `mods/`: `Apotheosis-1.20.1-7.4.8.jar`, `ApotheoticAdditionsV2.2.2.jar` as `apotheotic_additions-2.2.2.jar`, and
`fallen_lib-1.4.6.jar`: its nested `META-INF/runtime/fallen_lib-1.4.6-runtime.jar` goes to `libs/fallen_lib_runtime-1.4.6.jar`, and the outer jar, with that entry
deleted (`zip -d`), to **`GroidWorld/run/mods/`** (on the classpath it loads twice: "Modules fallen.lib.core and fallen_lib export package"). The Fallen fork:
`sh ./gradlew build -x test` in `FallenGemsAffixes-Groid` (online: `--offline` misses the foojay plugin). Under `-Papoth` the dev client loads **our** forks (2026-11-28): `Apotheosis-1.20.1-7.4.8-groid1.jar` (`Apotheosis-Groid`), `PassiveSkillTree-1.20.1-BETA-0.6.13a-groid4.jar` (`PassiveSkillTree-Groid`: the `-all` build, with jarJar) and `ancientreforging-1.2.4-groid4.jar` (`AncientReforging-Groid`); after replacing any of these in `libs/`, delete its folder in `~/.gradle/caches/forge_gradle/deobf_dependencies/local/` or the old one keeps loading. `GroidWorld/run/mods/` needs `fallen_lib_core-1.4.6.jar` (see above).

## Notes from the beast overhauls (0.259-0.260)
- A test player killed by what it tests leaves the client on the death screen and every later command meaningless: `python tools/agent.py respawn`.
  Test with `effect give @p resistance infinite 3` (a move's damage is a fifth) and read `state` hp before and after each forced move.
- Summon by registry name `groidcinematics:m3h_<beast>`; `execute as @e[tag=b] at @s rotated ~ 0 run tp @p ^ ^ ^4 facing entity @s` puts the player in front.
- A move that kills the player ends the series: check hp is above 0 before trusting the next result.

## Rebuilding `libs/` (2026-11-23)

`libs/` is gitignored and **a deleted worktree takes it with it**. To rebuild it (the dev jars are `libs/<name>-<version>.jar`, names and versions from `gradle.properties`):
1. Copy the pack instance's `mods/*.jar` into `libs/`, then copy each jar `./gradlew :GroidWorld:compileJava` reports missing as `libs/<name>-<version>.jar` from the pack jar that matches (the pack names differ: `L_Enders_Cataclysm-3.31.jar` is `cataclysm-3.31.jar`, `geckolib-forge-1.20.1-4.8.4.jar` is `geckolib-4.8.4.jar`, `curios-forge-5.14.1+1.20.1.jar` is `curios-5.14.1.jar`, a `-groid152` jar can stand in for `-groid151`). The error lists the real gaps; the `_mapped_official` lines are knock-on.
2. Jars not on the Mac: `betterendisland` 2.0.6 (Modrinth `yungs-better-end-island`), `holyhell` 1.1.0 (Modrinth `holyhell`), `attributesetter` 2.1.1-forge (Modrinth `attributesetter`); `embeddium` 0.3.31 is in the `test` instance. Downloading is the owner's call: ask.
3. The two `-dev` jars (Simply Swords, Simply Tooltips) are made, not copied: run `./gradlew :GroidWorld:createSrgToMcp` first (it writes `GroidWorld/build/createSrgToMcp/output.srg`, which `tools/dev_remap_mixins.py` needs), then the tool, then delete their folders in `~/.gradle/caches/forge_gradle/deobf_dependencies/local/`.
4. `mkdir -p GroidWorld/run/logs` before the first `tools/agent.py start` (its log file lives there).

## Tables and menus (2026-11-29)
`useblock` right-clicks the block in the crosshair (aim with `cmd "tp @s <x> <y> <z> <yaw> <pitch>"`; a low block such as the gem cutting table needs a flatter pitch, and `tp ... facing`
aims from the feet), `slots` lists the open menu, `slot <n> shift` shift-clicks slot n (`slot <n>` picks it up), `button <n>` presses menu button n (cut, the old-style reforge buttons).
Two sessions' clients cannot share a bridge port: set `GROID_AGENT_PORT` (for example 25611) for `start` and every command when another client is up.

