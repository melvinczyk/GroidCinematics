# Base clips: the originals are back (0.269, 2026-11-15)

**Owner, on Uragaan:** "its body is so close to the ground, its legs spiral out of control everywhere and spin way too much ... it spins 360 degrees which is
impossible. This is a systemic problem with all of the ones we have retouched." Confirmed in the data on every re-rigged M3H beast.

## What was wrong (measured, not guessed)

Every IK generator (`tools/<beast>_anims.py` on `tools/beastrig.py`) replaced the mod's own `idle`, `walk` and `run` with its own. All of them came out wrong:

| Fault | Uragaan, ours | Uragaan, the mod's |
|---|---|---|
| Body height, walk | sunk 6-7 px the whole cycle (`body` y -6..-7) | dips 0-3 px (`uragaan` y 0..-3) |
| Body height, run | sunk 8-11 px | dips 0-3 px |
| Body height, idle | sunk 6.6 px, legs folded 53/-58 deg | dips 0-2 px, legs straight |
| Thigh, walk | `leftleg` x 9 -> 392 deg each stride: **a full revolution** | -12..22 deg |
| Foot, walk | `leftfoot` x 49 -> -311 deg (counter-spins a full turn) | -46..9 deg |
| Knee, run | `lowerleftleg` -383..-151 (folds through 230 deg) | -19..17 deg |
| Clip length | walk 1.8 s, run 0.75 s, idle 9 s | walk 4 s, run 2 s, idle 4 s |

Every re-rigged beast had the same: `idle`/`walk`/`run` replaced, and many clips with a limb past 200 deg (scan before the fix: Arzuros 46 clips, Barioth 24,
Basarios 28, Blangonga 51, Khezu 39, Nargacuga 69, Tetsucabra 9, Uragaan 27).

## The causes

1. **Low: `base_crouch` plus `drop`.** `Beast.base_crouch` (0.265, default 15% of the shortest leg since 0.268) lowers every IK pose, and each gait adds its own
   `drop` (Uragaan walk 6, run 8) on top. The mod's beasts stand on near-straight legs; ours squat.
2. **The 360-degree spin: the rate limiter hides IK flips instead of removing them.** When the IK flips branch (or wraps) mid-swing, `Clip.unwrap` keeps the
   channel continuous, so the angle keeps winding; `Clip.limit_limbs` (1,400 deg/s) then spreads the jump over ~8 keys. The result is a visible full turn of the
   thigh and foot, every stride.
3. **The gate was blind to it.** `beast_jerk_audit.py` fails a step over 85 deg between two keys. The limiter caps each step at ~47 deg (30 fps), so a full
   revolution passes the audit: "jerk 0 of 93" was reported on Uragaan with its legs spinning. **A range check is needed too**: no limb channel of a gait may span
   more than ~180 deg, and no hip/knee may leave the source's own range by much (the scan in this doc's tool section).

## The fix

- **`tools/restore_base_clips.py <model> | --all [--check]`**: puts the mod's own `idle`, `walk`, `run` back under their own names, baked onto the re-rig by
  `beastrig.retarget` with every source bone the re-rig still has (so a bone under a new parent, e.g. Uragaan's neck now under `chest`, stays exactly where the
  original put it). `sprint`, where a generator made one, becomes the original run. The raw `<name>_src` copies are dropped. The source is
  `tools/refs/rig_src/<model>.animation.json` (checked: identical to M3H 1.5.3's own clips). Run on all eight: Arzuros, Barioth, Basarios, Blangonga, Khezu,
  Nargacuga, Tetsucabra, Uragaan.
- **The generated gait clips are off for these beasts** (`BeastGait.originalGait(...)`, `BeastGait.generatedGait(g)`): no prowl, trot, gallop, circle, back-step,
  strafe, turn-on-the-spot, wade, limps, bleeding/exhausted idles or idle variants; locomotion is the original idle, walk and run only, and a DASH move runs on
  the original run instead of `g_gallop`. The generated clips stay in the files (attacks and reactions still use theirs) and come back per beast only when its
  regenerated gaits pass the checks below.
- **Gait speeds are the originals' again** (`BeastGait.m3h`: walk/run speed and length measured with `tools/beast_gait.py` on the restored clips); `chase` (the
  owner's character speeds) is unchanged, so a beast chasing faster than its original run plays it at up to the 2.4x rate cap.
- **Re-running a generator would undo this**, so `tools/regen_beast.py` now runs `restore_base_clips.py` after its last unwrap, never ground-fixes
  `idle/walk/run/sprint`, and `unwrap_anims.py` skips those names in M3H files. Run `restore_base_clips.py <model>` by hand after any other generation.

## The down state and deaths (owner, 2026-11-15)

"g_down_struggle has them up in the air on the side like they're floating" (every beast) and "don't redo the death animations ... they fall sideways like a
mob, not a proper death like they already had". Measured: in `g_down_struggle` the lowest cube touched the ground but the BODY hovered 10-62 px up
(Uragaan 10, Arzuros 12, Khezu 46-63, Nargacuga 52): a leg stuck out sideways props it, and `bb_ground_fix --float` only grounds the lowest point. The
mod's own lying poses keep the body on the ground (-5..+1 px).
- **Deaths are the mod's own** (`death`, retargeted; M3H gaits name it, `BeastAnim.deathClip` plays it). Generators must not write `death`; `g_death` is unused
  for these beasts.
- **The down set is built from the mod's death** (`restore_base_clips.py`, `down_set`): `g_knockdown` = the mod's death (its fall, as drawn), `g_down_struggle`
  = its last pose held with the legs paddling, head lifting and tail sweeping (2.4 s loop), `g_get_up` = that pose eased back to standing (2.0 s). The body
  lies where the mod's death leaves it.

## The gate: `tools/beast_fidelity.py` (seconds, no Blockbench)

Measures what the owner looks at, every frame, with the real cubes (cube rotations included), against the mod's own clip of the same name where there is
one (an original that dips is canon):
- **UNDER** any cube under the ground (FAIL > 2 px, or > the mod's + 1); **HEAD** head/jaw/neck cubes under the ground (FAIL > 1 px);
- **FLOAT** a lying clip whose BODY (body/chest/pelvis cubes) ends > 4 px above the ground;
- **LOW** a standing loop whose body sits > 3 px under the mod's idle; **SPIN** a limb channel spanning > 200 deg.
`python tools/beast_fidelity.py m3h/<model>` or `--all`; exit 1 on any FAIL. On 0.268 it failed 54 of Uragaan's 91 clips and 80 of Nargacuga's 128, and
every original clip passed: it sees exactly what the owner saw and the jerk audit did not.

`tools/beast_head_clamp.py m3h/<model> | --all`: where a generated clip puts the head under the ground, the first neck bone pitches up just enough (both
directions tried, binary search, held +-0.15 s and eased). Never touches the mod's clips or the ones built from them.

## The process, so nothing is redone a third time

1. **The originals are never regenerated.** `idle`, `walk`, `run`, `sprint`, `death`, `sleep` and the mod's attacks come from the source; the down set from
   its death. `tools/regen_beast.py` restores them after the generator, every time (a generator cannot undo this any more).
2. **The gate runs in the chain and decides "done".** `regen_beast.py` ends with the head clamp and `beast_fidelity.py`; a beast with a FAIL is not shown to
   the owner. Show the gate's output with the sheets.
3. **Fix the library once, then regenerate in a batch.** The generated faults are library faults (base_crouch + drop, IK flips spread by `limit_limbs`, blow
   targets below the ground), so every beast inherited them. Fix `beastrig.py` against the gate, regenerate all eight unattended (one `regen_beast.py` after
   another, in the background), and turn a beast's generated gaits back on (`BeastGait.originalGait`) only when its gate prints 0 FAIL.
4. **New beasts** (Zamtrios, Plesioth...) start from the restored originals and the gate, not from another beast's template numbers.

## Why the same faults appear on every beast (the systemic causes)

Every beast is built by the same pipeline, so every fault in it is copied to every beast. Seven causes, each now fixed at the source or gated:

| # | Cause | What the owner saw | Fixed by |
|---|---|---|---|
| 1 | Generators replaced the mod's `idle`/`walk`/`run` (`REPLACED`) | low bodies, wrong gait | `restore_base_clips.py` in the chain; `unwrap_anims.py` and the ground fix skip those names |
| 2 | `base_crouch` (15% of the leg) + each gait's `drop` | "so close to the ground" | originals restored; gate LOW |
| 3 | `limit_limbs` clamped toward the raw number: an IK result one turn away was chased the long way | a full 360-degree leg turn every stride | limiter now takes the shortest way round (`beastrig.Clip.limit_limbs`, `unwrap_anims.py`); gate SPIN |
| 4a | `retarget` re-extracted Euler angles for EVERY bone (legs, hands) though the re-rig moved 1-9 per beast (Uragaan: head, neck); near gimbal lock it picked the other Euler twin | 110-180 degree flips in one key inside the mod's own attacks (Nargacuga `nargaattack5`) | `beastrig.rig_moved`: only moved bones are retargeted, the rest keep the mod's channels verbatim (`restore_base_clips.py` restores EVERY original clip this way; `write_originals` uses it) |
| 4 | Clips on different 360-degree branches (a foot at 363 in one clip, 3 in the next), mixed as plain numbers by `BeastPose` and by GeckoLib's transition | "the right leg snaps from one spot to another" (Nargacuga) | `BeastPose` blends rotations as quaternions (GeckoLib's Z-Y-X order) and takes the Euler triple nearest the bone's last frame (no 360 branch, no 180 twin); `beast_branch_norm.py` (every channel's first key within +-180) for GeckoLib's own transitions |
| 5 | Ground fixes judged the lowest point or the feet only | heads in the floor (Nargacuga), `g_down_struggle` floating on its side | `beast_head_clamp.py`; the down set built from the mod's death; gate HEAD and FLOAT (body cubes) |
| 6 | Hunt clips generated per beast (`g_death`, `g_knockdown`, `g_down_struggle`) instead of the mod's own | deaths and knockdowns "fall sideways like a mob" | the mod's death plays; the down set comes from it |
| 7 | The gates measured the wrong thing (largest step between two keys; foot corners) and were run, not read | "tested, jerk 0 of 93" on a beast whose legs spun | `beast_fidelity.py`: what the owner looks at, against the mod's own, exit 1 = not done |

A related code fault: **the 0.25x busy guard** (`if (M3hCombat.busy(e)) return;` atop each M3H ROAR procedure) also cut per-tick motion that lives in
the same procedure. The mod's moves give the beast Slowness 10 to stop its walking AI, which IS what `busy` tests, so Uragaan's roll (pushed every tick
while `uragaanrolling`) rolled in place, and Barioth's flying lunge the same. Fixed: the push is its own method, run on the busy path too
(`UragaanROARProcedure.roll`, `BariothROARProcedure.fly`). *Check on every M3H procedure with a guard: anything per tick behind it.*

Measured on Nargacuga after the fixes (45 s fight, pose log): frames with a limb turning over 1 rad in one frame went from dozens to 8, and those 8
are in the mod's own clips (`nargaattack1` whips `lowerrightarm` -92 -> -443 deg in 0.04 s and snaps back at its end; the run played at the 2.4x rate cap).

## Faster: what a beast costs now

| Step | Before | Now |
|---|---|---|
| Find what is wrong | owner watches in game, reports by eye | `beast_fidelity.py`: ~10 s a beast, every clip, every frame |
| Ground / head | `bb_ground_fix.py` 5 passes in Blockbench, 3-20 min, feet only | `beast_head_clamp.py` (seconds) + the gate; Blockbench only for sheets |
| Originals | regenerated, then broken | never regenerated: restored in ~30 s a beast |
| Regenerate | per beast, by hand, one at a time, ~25-80 min | fix the library once, then `regen_beast.py` for all eight in one background batch; only 0-FAIL beasts are shown |

## Rules from now on

1. **Never replace the mod's `idle`, `walk`, `run`.** Ours go under new names, like every other addition (owner rule 1 already said so; the generators broke it
   through `REPLACED`).
2. **Compare with the original before calling a gait done:** body height (root/body y) and each limb channel's range against the mod's own clip, side by side in
   a sheet. A gait that sits lower than the original or swings a limb wider than ~1.5x the original's range is wrong.
3. **Gate on range, not only on step:** a limb channel spanning more than 180 deg in a loop clip is a spin, whatever the per-key step.

## 0.269: done

The library fixes (PITFALLS.md P1-P34) and one batch over all eight plus Zinogre: every file 0 FAIL, their generated gaits back on under new names
(`g_walk`, `g_run`; the mod's walk/run untouched) at character speeds (`BeastGait.gen`). The gate gained SNAP (a one-key limb jump in a stepping loop).

## Not done yet (0.268's list, kept for the record)

- The generated gaits themselves are still broken in the files (unused for now): fix the library (drop the default `base_crouch`, reject IK branch flips instead of
  rate-limiting them, add the range gate to `beast_jerk_audit.py`) before turning any beast's generated gaits back on.
- Our generated attacks and reactions on these beasts also have limbs past 200 deg in many clips (the counts above); they were not touched here.
- Anjanath, Rathalos (MHEF) and Zinogre (UM) were not part of this pass.
