# Beast pitfalls: read this before animating or wiring any beast

Every beast is built by the same pipeline (`tools/beastrig.py`, a generator `tools/<beast>_anims.py`, `tools/regen_beast.py`, `BeastGait`/`BeastPose`/
`BeastKit` in Java), so **every fault in it is copied to every beast**. The beasts were redone three times (0.252 -> 0.268 -> 0.269) because faults were
fixed per beast by eye instead of in the library, and checked by tools that could not see them. This file is the list of everything that went wrong, why,
what fixes it now, and how it is caught. Background and numbers: `BASE_CLIPS.md`. Art rules: `docs/MOB_ART.md` (its "Known pitfalls").

## The workflow that avoids all of this

1. **Never regenerate the mod's own clips.** `idle`, `walk`, `run`, `death`, `sleep` and every attack the mod ships come from the source
   (`tools/refs/rig_src/<model>.animation.json`), retargeted only where the re-rig moved a bone (`beastrig.rig_moved`). Ours are ADDITIONS under `g_*` names.
2. **Fix the library, then batch.** A fault seen on one beast is in the library; fix `beastrig.py` (or a chain tool), then re-run every beast
   (`regen_beast.py` one after another, in the background). Never hand-patch one beast's JSON.
3. **The gate decides done.** `tools/regen_beast.py m3h/<model> <generator>.py` ends with `beast_fidelity.py`; it prints `GATE PASS` or `GATE FAIL`. A beast
   with a FAIL is not shown, wired or merged. ~3 s a beast (Nargacuga's generator alone is ~45 min: run it last, in the background).
4. **Then look.** The gate catches what is measurable; the owner's eye still judges style. Sheets (`tools/sheet.py`) and the agent bridge after the gate.

## The chain (`tools/regen_beast.py`), in order, and why each step is where it is

| # | Step | Why here |
|---|---|---|
| 1 | the generator | writes our `g_*` clips and attacks |
| 2 | `unwrap_anims.py <this file>` | continuous channels; skips the mod's names |
| 3 | `restore_base_clips.py <model>` | puts EVERY original clip back (a generator cannot undo it), builds the down and sleep sets from the mod's death/sleep |
| 4 | `beast_branch_norm.py` | Euler-twin continuity (OUR clips only, P26) + first key within +-180. **Before the ground fix**: the twin fixes change how keys interpolate, so a ground fix judged before it misses dips (Barioth's flips were 24 px under after a "fixed" pass) |
| 5 | `beast_desnap.py` | spreads a leg's one-key jump in a stepping loop over 0.2 s |
| 6 | `beast_ground_fix.py` x2 | body (top bone), tail, neck lifts. Twice: a sniff deeper than the neck cap (35 deg) needs a second pass on top |
| 7 | `beast_branch_norm.py` | the ground fix's new keys normalised again |
| 8 | jerk audit, then **`beast_fidelity.py` (the gate)** | |

## Pitfalls: posture and ground

**P1. The body sits low ("so close to the ground").** Cause: `Beast.base_crouch` (15% of the leg) under every pose plus each gait's `drop`. Fix: no default
crouch (`base_crouch = 0`), `max_drop = 2.5` px caps a gait's drop, `act()` caps a crouch at 30% of the leg (`act_crouch`). Check: gate LOW (a standing loop
> 3 px under the mod's idle).

**P2. Feet or paws in the ground at push-off.** Cause: the heel roll turned the last segment about the ankle, pushing the toes 3-4 px down. Fix: the ankle
rises by the paw's length x sin(roll) (`foot_path`); stepping clips may lift the body 5 px. Check: gate UNDER.

**P3. Heads in the floor (Nargacuga).** Cause: ground fixes judged the feet or the lowest point only; generators aim bites and sniffs below the ground. Fix:
`beast_head_clamp.py` (neck pitch, capped 35 deg) inside `beast_ground_fix.py`, then the whole body rises for what the neck cannot clear. A frog-like head
(Tetsucabra) already sits at the ground: a hiss is thrust OUT, not down (crouch 8 + look -16 + jaw 50 put the jaw 22 px under). Check: gate HEAD.

**P4. The ground fix lifted the wrong bone.** Cause: it lifted `body`, which sits under the rotated root: on a flip (root pitched 180) "up" in `body`'s
frame is down in the world, and an upside-down Barioth went 200 px INTO the floor. Fix: lift the TOP bone (the root with the most descendants: its position
is world space). Never pick "the first parentless bone": spare roots (`specialfx*`, `boulder*`) come first in some files.

**P5. Short dips between samples.** Cause: the ground fix sampled at 20 fps; a paw on a quick hop dipped between samples. Fix: 40 fps. Gate samples 24 per clip.

**P6. A tail the base pitch cannot clear (`tail_hammer`).** Fix: after the tail pitch (capped 40 deg) the body rises the rest (non-stepping clips only).

**P7. g_down_struggle floated on its side; deaths "fell sideways like a mob".** Cause: hunt clips generated per beast; a leg stuck out propped the body 10-62 px
up. Fix: the mod's own `death` plays; `g_knockdown` = the death, `g_down_struggle` = its last pose held with a paddle, `g_get_up` = a blend back. Generators
never write `death`/`g_death`. Check: gate FLOAT (body cubes > 4 px up at the end of a lying clip).

## Pitfalls: limbs that spin, flip or snap

**P8. Full 360-degree leg turns every stride.** Cause: `limit_limbs` chased a wrapped IK result the long way round, spreading the jump over 8 keys (each under
the jerk audit's 85 deg). Fix: the limiter takes the shortest way round. Check: gate SPIN (quaternion path vs direct turn between keys; per-axis range > 200
only away from gimbal lock).

**P9. Leg spirals on a short thigh / long shin (Uragaan).** Cause: lifting the foot swung the thigh past 115 deg, then the knee flipped sides. The mod lifts
such legs by POSITION, not rotation. Fix (`Beast.ik`): thigh limit 75 deg; when no solve fits, the target is lowered toward the ground and then drawn toward
the rest foot along ONE continuous path, found by bisection (the least change that fits); still nothing: the thigh is clamped at its limit.

**P10. One-key thigh snaps (Tetsucabra 28 deg in 0.02 s).** Causes found: (a) the retry used fixed steps (k 0.75/0.5/0.25), so a foot crossing from one step
to the next jumped the thigh: now bisection (P9); (b) the swing phase started flat on the ground while the stance had ended with the heel up and the ankle raised:
every lift-off snapped the thigh 25 deg back. Fix: the swing starts from the stance's end and lets it go over its first third (`foot_path`); (c) the thigh
clamp (P9) to a valid solve 35 deg away: `beast_desnap.py` spreads what is left over 0.2 s. Check: gate SNAP (a limb > 15 deg in one key < 0.05 s, 3x its
neighbours; stepping loops and idles only: attacks may strike fast on purpose).

**P11. Knee inverts through straight (Arzuros).** Fix: the knee keeps its rest-side bend (rest cross product); hysteresis only for legs straight at rest.

**P12. Joint clamps flipping between extremes.** Cause: a paw clamped at -100 then +100; failed retries polluted the stored previous angles. Fix: a clamp is
sticky to the previous sign, a joint holds on any jump > 100 deg, never crosses +-180 from rest; retries save and restore `_pk`/`_prevd`; every clip start resets
`_pk`, `_prevd`, `_side`.

**P13. A fore paw counter-spun 280 degrees on a flip (Barioth's whiteout).** Cause: `_fore3` kept the paw flat to the WORLD while the body went upside down.
Fix: `_cap_turn` limits the hand to 100 deg from rest; past that it hangs, turning with the body.

**P14. Euler twins and gimbal lock.** One rotation has two Euler triples (x, y, z) and (x+180, 180-y, z+180); near |y| = 90, x and z turn about one axis.
GeckoLib interpolates the NUMBERS, so a channel switching triple between keys swings the limb half a turn (Khezu's arms 18 -> 167 on x and z). Fix:
`beast_branch_norm.twin_continuous` (each key takes the triple nearest the key before; near gimbal lock x and z shift together when the turn stays within 3 deg).
`retarget` re-extracts Euler angles: only bones the re-rig MOVED are retargeted (`rig_moved`), the rest keep the mod's channels verbatim.

**P15. Snaps between clips (cross-fades).** Cause: clips on different 360 branches (a foot at 363 in one clip, 3 in the next) mixed as numbers. Fix:
`BeastPose` blends quaternions (GeckoLib's Z-Y-X) and takes the triple nearest the last frame; `beast_branch_norm.py` puts every channel's first key within +-180.

**P13b. The 3D fore-leg solve wound the elbow round on a flip (Zinogre's flip_slam: -180 -> -282 -> -142 in 0.2 s).** Fix: `FORE3_BOUND` keeps each of the
five angles near the leg's home stance, an elbow drawn bent folds one way only (40 deg past straight at most), the solve holds on a jump past 100 deg, and
it starts from home at every clip (`_g5` reset; before, it warm-started from the last clip).

**P13c. A knee bent through straight under a clamped thigh (Arzuros' fore leg in a hind limp: -67 -> +160).** The thigh-clamp fallback aimed the shin at the
target. Fix: the knee keeps the rest pose's bend sign (or the last valid solve's); past straight it stays straight.

**P13d. A 3 px thigh on a 16 px shin (Rhenokaika).** No limit rule saves a leg whose knee pivot sits just under the hip: the knee flips through straight.
Fix in the RE-RIG: move the knee pivot to where the thigh and shin cubes overlap (`rerig.py rhenokaika`: lower legs y 23, lower arms y 19). Check every new
model's leg pivots before generating: thigh and shin within ~2x of each other.

## Pitfalls: chain order and the mod's own clips

**P26. The Euler-twin pass rewrote the mod's own clips.** `twin_continuous` picks each key's triple nearest the last; a mod clip that swings 200 deg
between two keys on purpose was reversed the short way (Basarios' attack6 3.6 -> 19.9 px into the ground). Fix: the twin pass runs on OUR clips only
(`beast_fidelity.mod_clip`); the mod's get whole-turn shifts of the whole channel, nothing else.

**P27. A beast whose slots hold OUR clips by design (Zinogre: the Unnamed Monster's hit1-5 are a jaw snap and a root spin).** `restore_base_clips.ONLY`
and `beast_fidelity.MOD_ONLY` name the clips that really are the mod's; every other slot is ours (ground-fixed, de-snapped, gated as ours).

**P28. A mod with no death or no sleep.** Zinogre (UM) has no death: ours dies into the mod's own sleep pose (`death_from_sleep`, lifted where the
transition passes the legs through the floor). The boars and Popo have no sleep: they sleep in their death's last pose, breathing (`sleep_from_death`).
The gate judges those against the clip they came from (canon death <-> sleep). Never generate a lying pose: it floats or sinks.

**P29. Prefixed clip names (`animation.zinogre.idle`).** Every chain tool strips the prefix for its name rules (`beast_fidelity.unprefix`) and puts it
back on write; `beastrig.write` renames a prefixed `walk` to `<prefix>g_walk`. A rule written for bare names silently skips a prefixed beast.

**P30. A big pose snapped in one key sweeps a planted foot through the floor.** `pp(..., True)` snaps over 0.05 s; a 30 deg rear dropped that fast
interpolates the IK keys straight through the ground (Plesioth's geyser_burst: 8 px). Snap small changes; give a big drop 0.1-0.15 s.

**P31. Regenerating from a template drops the generic brawl clips** (`g_claw_r`, `g_kick_l`, `g_hip_r`...: the template's `OLD` list). A beast whose kit
used `brawl(...)` must get its own close moves in `BeastKits` (Zamtrios, Rhenokaika 0.269), and the Hunt's theme moves (`HuntBeasts.moves`:
`g_lunge_bite`, `g_claw_combo`, `g_tail_slam`, `g_hop_slam`, `g_flip_slam`) must exist in the file: alias them to the new clips in `attacks()`.

**P32. A re-rig moves cubes out of the bones the hit zones name.** `BeastParts` zones list bones; after `rerig.py` cut the trunk into chest / body /
pelvis (and Zamtrios' belly / chest_puff) the old `body` zone had no cubes. Update the zones with the re-rig.

**P33. A bone's scale reaches its children.** Puffing up a trunk bone scales the legs under it into the ground. Put the cubes to swell in a leaf bone
of their own (`rerig.py zamtrios`: `belly`, `chest_puff`) and scale only those.

**P34. Leg length of a two-bone leg (thigh + shin, the hoof the shin's end).** `leg_reach` summed bone pivots only (5 px of a 16 px boar leg), so the gait
fit shrank every stride to a scurry. Fixed: a two-bone leg adds the contact point.

## Pitfalls: gates that lie

**P16. "jerk 0 of 93" on a beast whose legs spun.** The jerk audit measures the largest step between two keys; a limiter keeps steps small while the limb
winds a full turn. Never accept a step-only check. The gate measures what is SEEN: cubes vs the ground, per frame, against the mod's own clip.

**P17. Gate false positives that tempt you to loosen it.** Judge a derived clip against its source (`CANON`: `sprint` -> `run`, the down set -> `death`,
the sleep set -> `sleep`, `roll_*` exempt: a ball spinning is the move); the canon is measured on OUR rig from the restored original. A pose the mod itself
draws (Khezu's sleep floats) is canon. Euler twins are not spins (P14). Fix the metric, never the threshold.

**P18. A fix judged on a stale file.** The batch reads the library when each generator starts: a library edit mid-batch is not in the beasts already
started. Re-run after the last library change; the commit's beasts must all come from one library.

## Pitfalls: speed and gaits

**P19. Every beast moved at one speed.** Gaits are tuned per beast by character (`docs/beasts/*.md`, `BeastGait`): a bear (Arzuros) runs slowly, cats and
T-rex types (Nargacuga, Barioth, Anjanath) fast, Uragaan walks slowly and ROLLS fast (its primary movement, `UragaanRoll`), Basarios and Khezu are slow.
The gait's stride is fit to its speed (`fit gait: cycle -> s, lift -> px` in the log): a fast clip played slow skates, a slow one played fast scurries.
Chase speed = run / 0.55; the rate cap is 2.4x. Measure with `tools/beast_gait.py m3h/<model> g_walk 1.0` before wiring.

**P20. Glide and stutter.** `BeastGait` picks clips by the speed the entity really moves; a clip whose natural speed is far from it glides. Wire the measured
natural speeds, not guesses; check with the gait log on the bridge (`feedback_beast_movement_verify`).

## Pitfalls: AI and Java

**P21. Per-tick motion behind a busy guard.** M3H procedures start with `if (M3hCombat.busy(e)) return;`. The mod's moves give Slowness 10 (= busy), so
motion pushed every tick in the same procedure stopped: Uragaan's roll rolled in place, Barioth's lunge too. Put per-tick pushes in their own method run on the
busy path (`UragaanROARProcedure.roll`, `BariothROARProcedure.fly`), or drive the move from the entity tick (`UragaanRoll.tick` from `baseTick`).

**P22. A move driven by target events stops when the target is lost.** Drive a signature movement from the entity's own tick with its own state machine
(`UragaanRoll`: CURL -> ROLL -> UNCURL), set its own motion each tick (deaf to knockback), and hold Slowness 10 while it runs so the kit and procedures wait.

**P23. Loops the client must own.** A looping state clip (`roll_loop`) is played by the client while a synced flag is set (`OwnLoop`), not re-sent each tick.

## Pitfalls: attacks and props

**P24. Particle-only or drawn effects.** Signature attacks get real models (ice spikes, fireballs, boulders) from the source mods' effect art (`fx_kit.py`,
`BlockProp`), never flat drawn effects or mob skin (`feedback_boss_moves_unique_modelled`, `docs/MOB_ART.md`).

**P25. Reused moves.** Every beast's additions are its own, in the mod's style; the mod's own attacks stay. One move per idea.

## Pitfalls found on the Unnamed Monster beasts (0.271)

**P35. Retarget mirrored y/z turns and x shifts.** Cause: `beastrig._local` used GeckoLib's signs (-x, -y, +z, translate -px) in the file's own,
unflipped frame; seen there GeckoLib is (-x, +y, -z, translate +px). Side-plane x turns were right, so the M3H beasts barely showed it; Barroth's
re-rig (legs under the reparented hips, a body with z-roll and a position key) put the mod's own run 1.2 px lower than drawn. Fix: `_local` and the
inverse in `retarget` corrected; every restored original now lands within 0.001 px (UM) / 0.2 px (M3H) of the mod's. Check: gate UNDER on the mod's own clips.

**P36. LOW read a re-pivoted body as a low body.** The gate compared the body bone's pivot height with the source's; a re-rig that moves the body's
pivot (Barroth, Jyuratodus) reads 1.5 px low with no motion at all. Fix: each pivot's drop from its OWN rest height is compared. (Measuring the source's
pivot point riding our body instead read every forward lean as low: 21 false FAILs on the M3H beasts.)

**P37. The down struggle's tail sweep went into the floor.** A lying pose with the tail rolled turns a sideways sweep into a downward one (Barroth: 23 px
under; the lift then floated the body). Fix: `restore_base_clips` tries the sweep both ways, smaller, or none, keeping the one no deeper than the
death's own pose; the leg paddle eases to nothing at the loop's ends (the held pose IS the death's).

**P38. The ground fix undid a burrow.** Frames where the beast is hidden (`vis` 0: a parentless bone at scale 0) were judged and lifted (Mud Dive's body
+27 px). Fix: `beast_fidelity.gone()`; the gate, the ground fix and the head clamp skip hidden frames. A dive vanishes the instant its snout meets the ground
(a burst of mud covers it) and reappears in the air out of a geyser: nothing is drawn under the ground.

**P39. A sticky paw cap.** `_cap_turn` held a fore paw at 100 deg from rest per frame, but past upside down the cap jumped to the other side (+100 -> -100)
and the continuous Euler pick made a 300-degree roll of the hand (Nargacuga's flip_slam, SPIN 352). Fix: a capped pose more than 60 deg from the last one holds.

**P40. Scaling a hidden inner cube.** Great Jagras' `inflation` is a cube inside the belly the mod never scales; scaled it pokes out as a flat box. Read the
mod's own clips for a bone before scaling it.

**P41. `beast_branch_norm` crashed on a first key that is not a vector** (UM files: bare numbers): the norm pass silently did nothing for the whole file.
Fixed; check the chain's step lines for `exit 1`, not only the gate.

## Pitfalls found on the KOTM beasts (0.279, Kinghog)

**P42. The mod's walks are Molang, and `retarget` read every expression as 0.** KOTM clips key `"30+math.cos(60+query.anim_time*360)*3"`. A re-rig that
changes a bind or a parent made `retarget` write constants (Kinghog's walk became body -30, arms +30, legs fixed: an upright, rigid beast). Fix:
`beastrig.bake_molang` samples every expression into keys (40 fps) and `new_beast.py` snapshots KOTM originals baked. Check: the retargeted clips must match the
source's world positions (body, head, arm pivots, lowest points) within ~0.1 px at several times of every clip; they did to 0.03 px.

**P43. A re-rig of a KOTM model was the wrong tool (Kinghog, rejected).** Its parts are single blocks; the mod's idle, walk and run key body +30 / arms -30 (a hunch) on those blocks. Cutting a gauntlet into
forearm and hand, a leg into hip and shin, and the slab into chest/waist/pelvis made pieces move that the original never moves, opened wedges at the seams, and a baked-in stance still did not make a
generated walk right. KOTM beasts get NO re-rig and NO generated locomotion: the mod's own clips stay, additions are keyframes on the original bones (`tools/kinghog_fk.py`).

**P44. Never replace the mod's own animations (owner, 2026-11-17).** Not its walk, run, idle, attacks; not with IK, not with a smoothed copy. We add under new names, in the mod's style.

**P45. Mods with no death or sleep, only a sitting loop.** `restore_base_clips` / `beast_fidelity` treat `sit` as the sleep pose; a death built from a
pose the mod itself drew sunk is lifted onto the ground (`lift_get_up(..., None)`).

**P46. A navigated walk is throttled by the next path node (found 2026-11-19, Vissiyah crawled at 1-2 blocks/s).** `SlowRotMoveControl` scaled speed by the distance to the move
control's wanted position, which on a path is always the next node (under 6 blocks): every navigated chase ran at x0.45 or less. Slow only by the distance to the **quarry**; measure real
blocks/s from game ticks (`ents` positions against `state.tick`), not by eye. See `CALAMITY_REDO.md`.

## Checklist before showing a beast

- [ ] `regen_beast.py` printed `GATE PASS` (0 FAIL: UNDER, HEAD, FLOAT, LOW, SPIN, SNAP) with the final library.
- [ ] The mod's clips are untouched (`restore_base_clips.py --check`).
- [ ] Gait speeds measured (`beast_gait.py`) and wired; chase = run / 0.55.
- [ ] Signature attacks have props from source art.
- [ ] Bridge test: it walks, runs, attacks, flinches, goes down and dies with the mod's death.

## P47: a swarm effect collapsed to one line (2026-11-20)

Cause: sprite height from `frac(i * 0.618)` and angle from `i * 2.399963` (the golden angle, 0.382 turns): angle in turns is `1 - height`, so all sprites of a height share an angle. Hit: Vissiyah's cyclone drew
as one thin tilted spiral. Fix: independent multipliers (0.7549 for angle, 0.5698 / 0.3247 / 0.8192 for jitter). Check: render the effect once from the side and from above before judging the look.

## P48: a clip tore the body in half (2026-11-24, Titanoserpant Undertow)

Cause: `upperbody` and `lowerbody` are siblings under `body` with pivots 100 units apart; the clip turned them by unequal angles (-36 and +8) and moved `lowerbody.pos` alone, so the
waist opened 36 units. Also: the neck chain hangs off the ROOT, not the body, so it does not follow a pitched body; and `fk_polish` overshoots `body` and `body.pos` by itself, which
un-carries a hand-carried neck. The first frame-by-frame review looked at side frames and missed it.
Fix: pitch the whole `body` bone (everything under it turns together) about the hind feet and carry the neck's base by `neck.pos` (`bodyp()` in `tools/titanoserpant_fk.py`); never
turn siblings against each other; no `fk_polish` on a clip that carries bones by hand. Rotations down a chain ADD (head = neck + upperneck + head). Position keys: y up, z toward the
FRONT (opposite the geo's z). Check: `python tools/fk_joints.py <geo> <animation> <clip>` (forward kinematics, no Blockbench) must report 0 detached pairs, then look at every frame in
a side view AND a rear 3/4 view (`tools/bb_kotm.py gif`, CAM=1 and CAM=0).

## P49: a breath beam came out of the body (2026-11-24, Titanoserpant venom jet)

Cause: `KotmFx.beam` placed every breath at a fixed offset from the hitbox (`bbWidth * 0.5 + 2` ahead, 62% up). The Titanoserpant's hitbox is 2.5 wide but its jaws are
seven blocks out on its neck, so the jet started 3 blocks out, inside its neck and chest. Fix (0.373.0): `KotmBeamEntity.mouth()` asks `KotmBeast.mouthNow()`, the front of the
posed `head` zone (`BeastParts.box("head")`), every tick; the old offset stays only for a beast with no head zone and for `.side()` beams. Check: `ents` during the charge, the
beam's position must sit at the head part's front, then one third-person shot (`view back`) of the jet leaving the jaws.
