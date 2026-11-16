# Handoff for the next session

**2026-11-16 (0.270): all M3H and Unnamed Monster beasts pass the gate and are bridge-tested** (`UM_0270.md`, `PITFALLS.md` P35-P41). What is left is
the owner's look at them in game, then the other engines (Torvosaurus, KOTM, Antarchy: `OVERHAUL_STATUS.md` "Also to do"). The rest of this file is
the 0.268/0.269 history.

# (2026-11-15, mid-task)

**FIRST: read `PITFALLS.md`, then `BASE_CLIPS.md` (0.269).** The owner found every re-rigged beast low, spinning its legs 360 degrees, Nargacuga's head in the ground, the down
pose floating and deaths redone like a mob's. The originals are back (idle/walk/run, the down set from the mod's death), the generated gaits are OFF for
the eight (`BeastGait.originalGait`), and `tools/beast_fidelity.py` is the gate that decides "done". Do not regenerate a beast to "fix" it by eye: fix the
library against the gate, then batch (BASE_CLIPS.md "The process").


Read in this order: this file, `OVERHAUL_STATUS.md` (every beast, done/to do, open problems), `BEAST_PLAYBOOK.md` ("The two owner rules", "Before you start", the checklist, the combat and limb-spaz sections),
`ANIMATION_STYLE.md` section 11, `MOB_ART.md` pitfalls 18-35, and the beast's own file (`ARZUROS.md`, `BLANGONGA.md`...). Memory has the owner's rules too.

## Where things stand
- **master is at v0.267.0** (Tetsucabra). Done and merged: Anjanath, Rathalos, Zinogre, Nargacuga, Khezu, Barioth, Arzuros, Basarios, Blangonga, Tetsucabra. All shipped beasts' animation files were repaired in place (angle wraps, limb rate limit, lying poses on the ground).
- **UNFINISHED: regenerating the five beasts generated before the limb-spaz fixes** (Arzuros, Basarios, Khezu, Barioth, Nargacuga) so their gaits and blows are built with the fixed library. The user chose this ("Regenerate old beasts first"), then the next new beast is **Uragaan**.
  - Branch `claude/regenerate-beasts` (worktree `GroidWorld/`, NOT committed): `tools/beastrig.py` now auto-fits every gait to the legs it is written for (`_fit`: cycle <= 1.25 x leg length of stance travel, lift <= 45% of the leg; `leg_reach`) and gives every `Beast` a default `base_crouch` of 15% of the shortest leg; new `tools/regen_beast.py`.
  - **Arzuros is regenerated (done, committed on the branch as WIP, NOT yet tested in game):** generator 25 s, ground fix 17 min, float 4 min; jerk audit 0 of 100 clips fail; ground check as before (idle paw corners 4-5 px, `back_kick` jaw 2 px). **Tested in game (all 15 moves land, 0 exceptions).** Log: `run/review/regen_arzurosremaster.log`. Check `pgrep -f regen_beast` before touching Blockbench (one Blockbench job at a time); a full chain takes ~25 min per IK beast.
  - **Basarios is regenerated and tested in game (all 10 moves land, jerk 0 of 91, 0 exceptions; chain 33 min).** **Khezu is regenerated and tested (jerk 0 of 97, no exceptions; chain 20 min).** **Barioth is regenerated (jerk 0 of 111; generator 11 min, chain 28 min); **tested in game: all moves land, 0 exceptions.** Order to do: Nargacuga (chain RESTARTED after a crash: its generator takes ~32 min of pure Python before Blockbench is used; the first run died at the very end on `Clip.unwrap` meeting a source-copied `{'vector': ...}` channel, now skipped; log `run/review/regen_nargacuga_run.log`; the generator no longer overwrites the mod's own `sleep`), then Barioth and Nargacuga (`fore3`: the generator alone ~6 min, run in the background). Each: `python tools/regen_beast.py <fam>/<model> <generator>.py`, then restart the client and force every move (below), then record. Nargacuga's generator has its OWN main (not `start_from_source`/`write_originals`): check it keeps retargeting the mod's own clips before running.
  - When all five are done: build (`./gradlew test "-Pgolden.update"` then `./gradlew build`), bump `mod_version`, commit on the branch, merge into master from `../GroidCinematics-master` (detached: `git checkout --detach origin/master && git merge --no-ff claude/regenerate-beasts && git push origin HEAD:master`), tag `v<ver>`.
- **Then Uragaan** and the other M3H beasts: Zamtrios, Plesioth, Somnacanth, Rhenokaika, Bulldrome, Bullfango, Popo (Plesioth has no arms, Zamtrios two arm pairs, Somnacanth wings: adapt the template by hand). Start each with `python tools/new_beast.py <model> --template arzuros|barioth|khezu|basarios [--write]`.

## The owner's rules (non-negotiable)
1. Keep the mod's own clips, moves and procedures (retargeted onto the re-rig); ours are additions under new names, in the originals' style, with 2+ new signature attacks per beast (real things: `BlockProp`, never particles).
2. Copy the originals' style, above all stand-ups: blend the source's own poses (`br.source_poses` + `br.raw_clip`), never an IK `rear`.
3. Speed is character: only agile beasts and T-rex types run 10-13 b/s; a bear, rock wyvern or toad walks 1.5-2.5 and runs 6-8. Always measure the planted speed (`--check`) and set `BeastGait.m3h`.
4. No parts under the ground, no floating lying poses, no limb spaz, no stutter, attacks must reach the player, nothing hurts the beast itself, leaps land when their clips do, spikes look like what they are.
5. Document everything (playbook + the beast's file); save new feedback to memory.

## The chain for one beast (all in the playbook)
`new_beast.py` -> `rerig.py <recipe>` (use `Geo.carve`; `cut_rotated=True` for rotated cubes) -> edit the generator (N/LEGS, speeds, `FX` incl. the mod's prop bones, `KEEP`, `RETARGET`, additions with `pp()`/`raw_clip`) -> `tools/regen_beast.py` (generator, unwrap, ground fix on our names, `--float`, unwrap, jerk audit, check) -> kit/zones/gait/Hunt in `BeastKits`/`BeastParts`/`BeastGait`/`HuntBeasts` (kit keeps the original moves, no `extend(brawl(...))`, drop the old Hunt `moves(...)`; add `.air(launch, land)` to every LEAP) -> a `<Beast>Moves` class using `M3hFx` -> bridge test.

## Bridge testing recipe (one client per checkout, port 25671 here)
```
export JAVA_HOME=$(/usr/libexec/java_home -v 17) GROID_AGENT_PORT=25671
python tools/agent.py stop; python tools/agent.py start --keep -- -Pagentport=25671        # after any Java change (compile first: ../gradlew :GroidWorld:compileJava)
python tools/agent.py respawn                                                                 # the test player died
python tools/agent.py "cmd gamemode survival ;; cmd effect give @p resistance infinite 3 true ;; cmd tp @p 0 -60 0 ;; cmd summon groidcinematics:m3h_<beast> 0 -60 14 {Tags:[\"b\"]} ;; cmd groid beast pick off ;; wait 40"
python tools/agent.py "cmd execute as @e[tag=b] at @s rotated ~ 0 run tp @p ^ ^ ^6 facing entity @s ;; wait 3 ;; cmd groid beast move <Move Name> ;; wait 200"   # hp before/after via `state`
```
Then a free fight with `groid beast pick on` (35-60 s), count `[beastkit]` lines in `run/logs/latest.log` and watch the beast's hp stay constant (self-damage), `grep -c "NullPointer\|Exception in"` must be 0. Sheets: `python tools/bb_beast.py sheet out.png <fam>/<model> <clip>:<t> ...` (`ZOOM` is a distance multiple: 0.75 for a wide-winged model, 1.7 for a bear).

## Gotchas
- macOS: `sed -i ''`; no `timeout`; zsh does not split `$VAR` (use `${=VAR}`); long jobs go in the background with a Monitor; Blockbench (MCP :3000) serves one tool at a time.
- Do not run `unwrap_anims.py` expecting it to touch other mobs: it only rewrites beast files (it rewrites them even when nothing changed; `git status` noise is fine).
- `--names` on a `fore3` generator rebuilds every clip (6 min): derive our clip names from the file (`regen_beast.py` does).
- Entity ids `groidcinematics:m3h_<beast>`; a move name in `groid beast move` is the kit move's display name.
- Never push to or change the Groid server; copying jars into the pack instance needs the owner's OK. Every change goes on a `claude/<task>` branch, merged into master at the end with a version bump and tag (CLAUDE.md).

## Known open problems
See `OVERHAUL_STATUS.md` "Known open problems" (unmeasured `.air` leaps, idle foot-corner measurements, ~15-20% glide ticks after hops/leaps, possible projectile self-hits on other re-rigged beasts, the wild-assault re-land unverified in game, the mud geyser prop shape never seen in a screenshot, Rathalos/Anjanath still replace some originals).

## Uragaan (done, 0.268 pending merge)
Made with `new_beast.py --template khezu`, chain ran (jerk 0 of 91), all 10 moves land in game, no self-damage, 0 exceptions. Docs: `URAGAAN.md`. Remaining M3H beasts after it: Zamtrios, Plesioth, Somnacanth, Rhenokaika, Bulldrome, Bullfango, Popo.
Lessons this round: a `fore3` generator can take 30+ minutes AND crash at the end: test `br.write` paths on a copy of the file first (or run `python tools/<gen>.py --check` and a small group) before a 30-minute run; while a generator is pure Python, Blockbench is idle: run another beast's chain then (chains must not overlap in Blockbench).
