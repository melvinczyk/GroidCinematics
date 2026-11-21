# Beast overhaul status (the handoff)

**0.271 (2026-11-16): the Unnamed Monster beasts are done (`UM_0271.md`)**: Great Jagras, Great Girros, Barroth, Jade Barroth, Jyuratodus on one shared
generator (`tools/um_base.py`), 0 FAIL, bridge-tested. Nargacuga (skipped by the 0.269 batch: 22 FAIL) regenerated. Library fixes P35-P41 (`PITFALLS.md`),
then every re-rigged beast's chain re-run so the mod's own clips are restored with the corrected retarget. **Every M3H and UM beast now passes the gate.**
Left: UM Anjanath/Rathalos (retired, MHEF replaced them), Torvosaurus, KOTM and Antarchy gem-fed beasts (their own engines).

**0.269 (2026-11-16): read `PITFALLS.md` first.** The library is fixed and every re-rigged beast (the eight, Zinogre) was regenerated in one batch: 0 FAIL on
the gate, their own tuned gaits back on (`BeastGait.gen`, character speeds). The last seven M3H beasts are done (`M3H_0269.md`).

**0.268 (2026-11-15): read `BASE_CLIPS.md` first.** The mod's own clips are restored on all eight re-rigged beasts, their generated gaits/idles are off
(`BeastGait.originalGait`), and `tools/beast_fidelity.py` is the gate. Generated clips still FAIL it (library faults): fix `beastrig` against the gate, then batch-regenerate.

Written 2026-11-15 at the end of the first overhaul session (0.258-0.264). Read `BEAST_PLAYBOOK.md` first ("The two owner rules", "Before you start", the checklist), then `ANIMATION_STYLE.md` section 11 and `MOB_ART.md` pitfalls 18-35. **Start a beast with `python tools/new_beast.py <model> --template <t> [--write]`** (audit, snapshot, generator).

## The owner's rules (all learned the hard way, all in memory too)

1. **Keep the originals**: the mod's own clips, moves and procedures stay; ours are ADDITIONS under new names, in the originals' style, **with new, spectacular signature attacks** (2+ per beast), not only re-animations.
2. **Copy the originals' style**, above all standing on the hind legs: blend the source's own poses (`br.source_poses` + `br.raw_clip`), never an IK `rear`.
3. **Speed is character**: only agile beasts (cats, Blangonga ape, Girros) and T-rex types (Anjanath, Nargacuga) run 10-13 b/s; bears, rock wyverns, brutes walk 1.5-2.5 and run 6-8; fliers fly fast.
4. **Nothing under the ground, no spazzing legs** (no hand-keyed leg zigzags; `bb_ground_fix.py` on our clip names after every generation), **no stutter** (the GeckoLib partialTick bug is fixed in `BeastPose`), attacks must **reach** (hit areas from the body's reach, softer knockback, wild assaults re-land on the player), nothing hurts the beast itself, leaps land when their clips do (`.air(launch, land)`).
5. **Document everything** in the playbook and the beast's own file; save feedback to memory.

## Done

| Beast | Version | Doc | Notes |
|---|---|---|---|
| Anjanath (MHEF) | 0.252-0.254 | MHEF.md, ANIMATION_STYLE.md | the reference; approved |
| Rathalos (MHEF) | 0.258-0.259 | RATHALOS.md | flight AI rebuilt, layered animation |
| Zinogre (UM) | 0.256 | ZINOGRE.md | **not audited** for replaced originals (UM, different engine) |
| Nargacuga | 0.255 | NARGACUGA.md | originals retargeted from the start |
| Khezu, Barioth | 0.258, 0.261 | KHEZU.md, BARIOTH.md | originals restored 0.261 |
| Arzuros | 0.260 | ARZUROS.md | the pilot for every rule above |
| Basarios | 0.262 | BASARIOS.md | slow-gait tuning, combat bug checklist |
| Blangonga | 0.264-0.265 | BLANGONGA.md | first beast made with `new_beast.py`; the limb spaz found on it |
| Uragaan | 0.268 | URAGAAN.md | khezu template with the wing helpers neutralised; volcanic signatures; IN PROGRESS until merged (see HANDOFF.md) |
| Tetsucabra | 0.267 | TETSUCABRA.md | sprawled `fore3` arms, rotated body cubes cut in their own frame (`carve(cut_rotated=True)`), a new mud prop shape; hide the mod's prop bones (`boulder1-3`) in our clips |

## To do (M3H, in this order; each row is a model that is STILL the mod's original: the snapshot and `new_beast.py` apply)

| Model | Bones | Mod's own clips (KEEP) | Kit moves now (originals: keep) | Template / notes |
|---|---|---|---|---|
| bulldrome | 12 | death, attack |  | arzuros (small: 12 bones) |
| bullfangoremaster | 12 | death, attack |  | arzuros (small) |
| plesiothremaster | 25 | swim, death, plesiothroar, sleep, spawn, plesiothattack1, plesiothattack2, plesiothattack3, plesiothattack4, plesiothattack5, plesiothattack6, plesiothwildassault | Water Jet (BREATH: plesiothattack1), Tail Cyclone (SPIN: plesiothattack4), Belly Flop (LEAP: plesiothattack3) | none close: a swimmer on land (no arms): write from khezu legs+tail; see notes |
| poporemaster | 9 | death, popoattack |  | arzuros (small, 9 bones) |
| rhenokaikaremaster | 24 | leap, death, rhenokaikaroar, sleep, spawn, rhenokaikaattack1, rhenokaikaattack2, rhenokaikaattack3, rhenokaikaattack4, rhenokaikawildassault | Horn Rush (DASH: rhenokaikaattack2), Quill Barrage (VOLLEY: rhenokaikaattack1), Tail Whip (SPIN: rhenokaikaattack3) | barioth or arzuros (check limbs) |
| somnacanthremaster | 32 | swim, leap, death, DSsomnaroar, sleep, spawn, somnaattack1, somnaattack2, somnaattack3, somnaattack4, somnawildassault |  | basarios/khezu (wings? 32 bones) or plesioth family |
| zamtriosremaster | 24 | leap, death, zamtriosroar, sleep, spawn, zamtriosattack1, zamtriosattack2, zamtriosattack3, zamtriosattack4, zamtriosattack5, zamtrioswildassault | Slide Charge (DASH: zamtriosattack1), Ice Shard Barrage (VOLLEY: zamtriosattack5), Freezing Breath (BREATH: zamtriosattack2), Belly Crush (SHOCK: zamtriosattack4) | barioth (4 arms: 2 pairs) |

## Also to do (not M3H: different engines, check each doc first)

- ~~Unnamed Monster (UM) beasts~~: done in 0.271 (`UM_0271.md`).
- **Torvosaurus** (Dinosauria, MHEF family): ordinary gem-fed beast, MHEF.md.
- **KOTM and Antarchy gem-fed beasts**: their own brains and clip sets (KOTM.md, ANTARCHY.md, GEMFED.md); the GeckoLib partialTick fix may not reach them: check how each is posed.

## Known open problems (found, not fixed)

- **Regenerate Arzuros, Barioth, Khezu, Basarios, Nargacuga with the fixed `beastrig` (0.265 limb-spaz causes: playbook "The limb spaz"):** their files were repaired in place (angle wraps unwrapped, limb rate limit 1,400 deg/s) but their gaits/blows were generated with legs that stand straight and strides longer than the leg. Run `beast_jerk_audit.py <model>` on each; set `N.base_crouch`; fit gait lengths to the leg (`gait()` warns).
- **Not yet seen in game after the angle-wrap repair (0.265):** every generated file was rewritten by `unwrap_anims.py`; confirm walks, runs and attacks look right on each beast (a 360-degree limb whip should be gone).
- Leaps not yet measured for `.air(...)`: Nargacuga pounce, Tetsucabra, Zamtrios, Uragaan, Rhenokaika, Blangonga (the clip flips the root, no y track), Plesioth. The roar procedures' own leaps (`M3hCombat.leap(mob, 0.8)`) are untouched.
- Idle and reaction clips measure 2-9 px under at a foot or forearm corner in `bb_ground_fix --check` (a front sheet looks fine: judged foot tilt, not proven). Barioth's roll loops graze 18 px.
- ~15-20% of fight ticks "glide" (clip cannot keep up) after hops and leaps (`/groid beast gaitlog`, `GLIDE`).
- Other re-rigged beasts with projectiles may still hit themselves: check Khezu (shockball), Barioth (fireball), Nargacuga (bullets) with the stack-logging probe in the playbook.
- The wild-assault re-land (`M3hCombat.pounce(mob, target, hitDelay)`) compiles and is in 11 procedures but was not watched in game.
- Rathalos and Anjanath still replace some originals (owner said not to touch them).

## Tools added this session

`new_beast.py` (audit + scaffold), `rerig.py` `Geo.carve`, `beastrig.start_from_source / write_originals / source_poses / raw_clip`, `bb_ground_fix.py` (tailless beasts, clip-name arguments), `beast_range_audit.py` (tailless waiver), `BeastKit.Def.air`, `M3hFx` (shared effects helpers), `BlockProp.stonePillar`.

## Gotchas (macOS, this repo)
- The mod's own prop bones (Tetsucabra `boulder1-3`) show in every clip that does not key their scale: put them in the generator's `FX` list (hidden by `write`).
- `tetsucabraremaster_anims.py --names` rebuilds every clip (6 minutes with `fore3`): derive our clip names from the file (not in `refs/rig_src` and not the kept originals) instead when you only need the list.

- `sed -i` needs `''` on macOS; there is no `timeout`; zsh does not word-split `$VAR` (use `${=VAR}`); `agent.py respawn` after the player dies; one client port per checkout (25671 here).
- Long jobs (`bb_ground_fix` 5 passes: 3-12 min; the 3D `fore3` generator: ~6 min) run in the background with a monitor; Blockbench can serve one tool at a time.
- Entity ids: `groidcinematics:m3h_<beast>`; sheets: `ZOOM` is a distance multiple (0.75 for a wide-winged model, 1.7 for a bear).
