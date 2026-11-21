# The beast animation style: how Anjanath was made, and how to make the next one the same way

**0.269: `PITFALLS.md` overrides anything here it contradicts (no default crouch, the mod's idle/walk/run/death never regenerated, the gate decides done).**

**Approved by the owner, 2026-11-14 (Anjanath round 1, 0.252.0):** "absolutely perfect and what we are looking for. They have amazing life to
them, have amazing flow and distribution of the weight and everything." This document is the recipe. A session or model that follows it
should produce the same quality on any beast. Read it all before animating a beast; read `docs/MOB_ART.md` too (its rules and pitfalls hold).

Files: `tools/rerig.py` (re-rig without touching the paint), `tools/anjanath_anims.py` (the reference generator: copy it per beast),
`tools/bb_beast.py` + `tools/bb_kotm.py` (Blockbench renders and GIFs), `added/beast/BeastPose.java` (how the game plays the clips),
`added/beast/BeastAnim.java` (actions), `added/beast/BeastGait.java` (the speed table).

---

## 1. The standard, in one paragraph

A beast must move like an animal that has weight. Its feet **stay planted** on the ground while it walks (no sliding, no paddling in the air),
its body **rides on its legs** (the hips bob with the steps, the chest rolls over the leg that carries it), its **head stays steady** while
the body moves under it (the neck absorbs the motion), its **tail is a counterweight** that answers the body a beat late, and when it stands
it is **never a statue** (it breathes, shifts its weight, looks round, sniffs, has a temper). Every clip is written for **this** body: its
leg lengths, its proportions, its personality. A shared template renamed per beast is exactly what the owner rejected.

## 2. How the game plays a beast's clips (the contract a clip must meet)

Since 0.251 a converted beast (UM, M3H, MHEF; see section 9 for the rest) has no "movement controller". Three layers build its pose each
frame (`BeastPose`, a render layer added first in its renderer):

1. **The locomotion blend space.** Every movement clip the beast has is weighted by how its body really moves (ahead, aside, turning;
   smoothed), and the weights ease. Nothing switches: a beast speeding up crossfades walk into trot into run; drifting sideways while
   walking is walk plus sidestep, per bone.
2. **The action.** A move, flinch, roar or death plays on GeckoLib's one controller (`BeastAnim.Body`), started and ended by the server
   (`BeastAnim.action/stop`, through `BeastKit.play` / `Hunt.play`). Its pose is crossfaded over the locomotion (in fast, out slower).
3. **The look.** The head and neck turn toward the nearest player it hunts (or look round slowly when calm), added along the neck chain,
   eased down to 30% during an action.

What this asks of every movement clip:

| Rule | Why |
|---|---|
| **Named for its slot:** `idle`, `walk`, `run` (the `Gait` table's names), and the generated slot names `g_trot`, `g_gallop`, `g_prowl`, `g_back`, `g_strafe_l`, `g_strafe_r`, `g_turn_l`, `g_turn_r`, idles `g_idle_look`, `g_idle_sniff`, `g_idle_shake` (calm) and `g_idle_breathe`, `g_idle_paw`, `g_idle_lash` (in a fight); the Hunt's `g_limp_*`, `g_down_struggle`, `g_sleep`, `g_bleed_idle` | `BeastPose.targets` looks them up by these names (with the gait's prefix: `""` for MHEF and M3H, `animation.<name>.` for Unnamed). |
| **Carries the body at its natural speed** (the planted foot slides back at exactly that speed) | The blend space plays a clip at body speed / natural speed. Natural speeds: `walk` = `Gait.walkSpeed`, `run` = `Gait.runSpeed`, and the ratios in `BeastPose`: prowl 0.6, trot 1.8, gallop 2.9, back 0.7, sidestep 0.6 times walk. Write the clip to those speeds and put the measured walk/run in `BeastGait` (section 5.6). |
| **Loops seamlessly** (frame 0 = last frame, every channel) | It loops on a shared stride phase. |
| **Stepping clips share one stride rhythm** | All stepping clips are sampled at one phase; each clip's own "sync marker" (the phase where one foot reaches furthest forward, found automatically) lines them up. Keep one full cycle per clip (left and right foot each step once) so the markers mean the same thing. |
| **Do not key bones another controller owns** | Anjanath's sails belong to its sail controller: the movement clips leave `Wing_*` alone, so the sails stay as that controller sets them. A bone no movement clip keys keeps GeckoLib's value. |
| **Do not key the look's bones with big yaw in movement clips** | The look adds on top of the neck and head; a walk with a big head turn fights it. Keep neck/head motion in movement clips to stabilisation and small nods. |

Actions (attacks, reactions) are ordinary `play_once` clips at the move tempo (1.7: author in real seconds, the game plays them faster,
docs/MOB_ART.md pitfall 23). Their end pose should be near the stance pose, because the locomotion takes the bones back over a short blend.

## 3. The workflow, step by step (commands from `GroidWorld/`)

1. **Blockbench up** (port 3000). Never animate blind.
2. **Audit the rig.** List bones, parents, pivots, bind rotations, cubes per bone, and which bones the source clips key that the model lacks
   (the snippet in section 8.1). Look for: legs with too few joints, a one-piece neck, empty pivots the source clips animate (Anjanath's
   `Tail2`: 23 clips turned an empty bone, so the tail never moved), clip bones that do not exist (and what they did: `torso` was the chest
   roll; `Nosa` was a squash hack, left out).
3. **Render the rest pose** large from the side, front and below (`ZOOM=0.95 VIEW='1,0.05,0;-1,0.05,0;0,0.3,-1;0,-0.6,0.6' COLS=4 python
   tools/bb_beast.py sheet <out.png> <fam>/<model> __rest__:0`). Keep it: it is the "before" of the re-rig check.
4. **Re-rig** with a recipe in `tools/rerig.py` (section 4). Run it, render the same views, diff the two images: only scattered seam pixels may
   differ (Anjanath: 163 of 360 000). A block of difference is a wrong UV direction: fix the tool, `git checkout` the geo, run again.
5. **Find the facing and the signs** (section 6) and write them at the top of the generator.
6. **Write `tools/<beast>_anims.py`** by copying `tools/anjanath_anims.py`: the leg tables, the foot path, the gait parameters, the idle
   beats, all re-thought for this body (section 5 is how to think).
7. **Run its check** (`python tools/<beast>_anims.py --check`): each stepping clip's planted-foot ground speed must equal its design speed and
   the lowest point must sit on the ground (Anjanath: walk 2.50, prowl 1.50, trot 4.50, run 7.25, back 1.75 blocks a second; lowest -1.90 px
   = the pad's rest underside). A 0.00 speed or a lowest point below ground is a bug.
8. **Write the clips**, put the measured walk and run in `BeastGait` (and any new slot), compile.
9. **Render GIFs** for the owner (section 8.2), look at every one yourself first (framing: the whole body; broken joints; feet in the floor).
10. **Send the GIFs and wait for approval** (the owner chose GIF approval, 2026-11-14).
11. **In game**: the agent bridge, `/groid beast gaitlog` on, a fight and a calm stand (section 8.3): `[pose]` lines must show `frozen 0/n`,
    every movement clip used, every `jump` over 0.6 rad inside an action (`act 1.00`).
12. **Merge** (CLAUDE.md: build, bump, merge, tag), and record anything new in this file.

## 4. Re-rigging without touching the paint (`tools/rerig.py`)

The owner's rule (MOB_ART 12, 13): never scale cubes, one bone per moving part with its pivot at the joint. The re-rig adds joints by
**splitting cubes at the joint and regrouping them**, and keeps every pixel:

- A box-UV cube becomes per-face UVs; each half takes its crop of every face that crosses the cut; the faces on the cut (hidden inside) reuse
  the end faces. Mirrored cubes flip each face and swap east/west. Bedrock's down face is stored flipped vertically (`[u+d+w, v+d]`, height
  `-d`). The crop directions per axis are in `ALONG` (verified by the render diff: z-axis up and down read from the far end).
- **Existing bones keep their names, pivots and binds.** New bones are children that rest at 0, so every source clip still plays exactly as
  before; only the new clips use the new joints.
- New bones are named so the systems find them: the neck chain's bones contain `neck`/`head` (the look walks up from the head through bones
  so named), legs keep the source's naming. Add the new bones to the beast's hit zones in `BeastParts` (Anjanath's legs now reach the toes:
  a player standing under its feet stands in a zone).

What Anjanath got (`rerig.anjanath`), as a model for others:

| Joint added | How | Why |
|---|---|---|
| `torso` (chest) | an empty bone wrapping `Body2`, at its pivot | the source clips' chest roll and twist had nowhere to go |
| `neck2` | the 42-long neck cube cut at its middle, front half and head on the new bone | an S-curve: the head can look down at its feet, the neck absorbs the body's nod |
| `Tail2`, `tail3` | `Tail_2` cut at the empty `Tail2` pivot (z 84), `Tail_3` cut at z 125 | five tail segments for a wave that grows to the tip |
| `ankleleft`/`ankleright` | the 40-tall shin cut at y 15 (tibia above, metatarsus below) | a digitigrade leg: the knee forward, the heel up behind |
| three toes per foot | the foot's toe cubes moved to bones hinged where they meet the pad | toe roll at push-off, curl in the swing, spread at the plant |

Cut legs at anatomical proportions (a theropod's tibia longer than its metatarsus: Anjanath 22 px above the ankle, 12 below to the foot
pivot). Never cut through a cube that has its own rotation (move the whole cube instead).

## 5. How to think about the motion (the thought process that made it work)

### 5.1 Start from the feet: planted IK, not swinging limbs
The single biggest difference between "stiff" and "alive" is that **the feet are where the motion comes from**. The source walk rotated
hips and knees back and forth (and even lifted legs by translating them), so the feet slid and paddled. Ours does the reverse: write where
each foot must be, then solve the joints.

- **Foot path per leg** (`foot_path`, its own phase 0-1): *stance* (duty fraction of the cycle) the pad flat on the ground, sliding back an
  even `stride` px; *swing* the rest: up and forward on an eased arc (`smooth()` = smoothstep), with a little extra early lift.
- **Push-off**: in the last fifth of stance the heel lifts and the foot rolls over the toe joint, which stays pinned to the ground (compute
  the toe joint's position, turn the foot, move the pivot so the joint has not moved); the toes counter-rotate to stay flat; the metatarsus
  lifts a little with the heel.
- **Swing**: the toes curl (as if dragging clear), the shank folds up, and just before the plant the toes spread and the foot tips toes-up
  so it lands heel-first; **clearance** is enforced: no point of pad, heel or toe tip may go below the ground in the swing (the tilts swing
  the pad's ends down; raise the foot where needed).
- **IK** (`ik`): the metatarsus angle comes from the path (it lifts at push-off, folds in the swing); that fixes the ankle; the hip-ankle
  pair is solved as two circles (thigh and shin lengths from the rig); **choose the knee forward of the hip-ankle line** (a theropod's: the
  knee forward, the heel behind). The rest leg being nearly straight, "bend the way the rest pose bends" was unstable and the knee flipped
  mid-stance: decide anatomically, never from the rest pose.
- **Deltas**: angles are converted back to per-bone rotation deltas against the bound rest angles (child = its absolute minus its parent's),
  so binds in the model are respected automatically.

### 5.2 The body rides the legs
- **Hip bob at twice the step rate**: lowest on the double-support beats (both feet down: phase 0 and 0.5 of the cycle), highest mid-stance
  (`-bob * (0.5 + 0.5 cos 4πp)`), applied to the hips (`legcore`) and the body together so the IK stays exact. Bigger at faster gaits
  (walk 1.4 px, trot 2.0, run 3.0).
- **Chest roll over the stance leg** (`torso` z, `±roll` at the step rate: walk 4°, trot 5°, prowl 2.5°) and a small **counter-twist**
  between hips (`body` y +2°) and chest (`torso` y -1.5°).
- **Lean** grows with speed (walk 0, trot 3°, run 8° nose down); the body nods 1.2° with the bob.

### 5.3 The head rides steady
The neck **counters** the body: `neck` pitch = -0.6 x the body's pitch, so the head stays level while the body nods; `neck2` and `head`
add a smaller, later nod (phase lag 0.6 and 1.0 rad at the bob rate) so the head floats rather than bobs. The neck rolls against the chest
roll (-0.6x, -0.3x). A predator's head is the stable point of its body: this, more than anything, sells weight.

### 5.4 The tail is a counterweight, late
Five segments, each with a side wave at the step rate, **amplitude growing to the tip** (1.0, 1.2, 1.4, 1.7, 2.1 x the base) and **lagging
0.08 of a cycle per segment**, plus a small pitch wave at the bob rate. It lifts when the head drops (sniff: tail +4°) and stiffens at speed
(run: amplitude 2.5, lifted 3°). A tail that moves in phase with the body reads as a stick; the lag reads as mass.

### 5.5 Small parts, loose
The little arms swing a beat behind (phase lag 0.15, elbows 0.3) with small amplitude. The jaw is never locked: it parts a little at
speed (run -5°) and on breaths.

### 5.6 Gait parameters (Anjanath's, tuned to its 28-block body)

| Clip | Cycle (s) | Duty | Stride (px) | Lift (px) | Body drop | Lean | Head low | Speed |
|---|---|---|---|---|---|---|---|---|
| walk | 2.4 | 0.62 | 34 | 9 | 0 | 0 | 0 | 2.50 b/s |
| g_prowl | 2.8 | 0.70 | from speed | 6 | 5 | 0 | 12 | 0.6 x walk |
| g_trot | 1.4 | 0.50 | from speed | 11 | 1 | 3 | 5 | 1.8 x walk |
| run / g_gallop | 0.95 | 0.36 | from speed | 14 | 2 | 8 | 10 | 2.9 x walk |
| g_back | 2.6 | 0.65 | from speed | 7 | 2 | -2 | 4 | 0.7 x walk |

Speed (blocks a second) = stride / 16 x drawn scale / (duty x cycle); the drawn scale is the renderer's scale x `BeastScale.K` (1.0 since 0.255, owner: "too much for now"; it was 1.75, and the Anjanath speeds in this file are at 1.75: divide by 1.75).
For the slower and faster gaits, choose cycle and duty, and **derive the stride from the required speed** (the generator does). Duty
falls with speed (walk above 0.6, trot 0.5, run below 0.4: a flight phase). Heavier beasts: longer cycles, higher duty, smaller lift.

### 5.7 Turning and sidestepping
- **Turn on the spot** (`turn`): short steps (stride 8) while the stance foot's hip yaws under the body as it comes round, the chest twisted
  into the turn (6°), the neck and head **leading** it (14°, 8°), the tail swinging out.
- **Sidestep** (`strafe`): no forward stride; the stance foot slides sideways under the body on a hip roll (±9°, linear in stance, eased
  back in swing), the chest rolls into the step, the head watches the target (neck yaw 10° toward it).

### 5.8 Idles: authored beats, eased, with a temper
Idles are not noise. Each is a little scene of **beats** (time, value) eased with smoothstep (`ease_keys`), layered over continuous
breathing:

- `stand()` keeps both feet planted (IK to the rest foot positions) while the hips lower (`crouch`) and **shift onto one leg** (`shift`: the
  loaded leg's knee bends, the hips roll 2° toward it), and breathe (a breath every 3.2 s; in a fight 2.2x faster and deeper).
- `look(yaw, pitch)` shares a head turn along the neck (0.35 / 0.3 / 0.35) with a slight roll into the turn.
- `tail_sway` is a slow travelling wave (0.18 Hz) with the same lag-and-grow rule.

Anjanath's set and the reasoning behind each (choose a set that fits the beast's nature; do not copy these):

| Clip | What happens | Why it is Anjanath |
|---|---|---|
| `idle` (9 s) | breathes; weight to the right, holds, to the left; a slow look left then right; jaw parts on the breath; toes flex once | a big animal at rest is never symmetric for long |
| `g_idle_look` (8 s) | looks left (held), **down at its feet** (held), right (held), **up to scent the air with its mouth parted** | it tracks prey by smell (its nose sail): it reads its surroundings, high and low |
| `g_idle_sniff` (7 s) | crouches, chest and neck lower until the snout is at the ground, quick nose nods while sweeping side to side, tail rises to balance | its signature behaviour: a scent hunter |
| `g_idle_shake` (4 s) | a 3 Hz shake through chest, neck and head (roll 30°), tail flicks, envelope in and out | animals shake off; it breaks the stillness |
| `g_idle_breathe` (fight) | crouched, panting (fast deep breaths), head low, **jaw opens on each exhale**, tail low and restless | short-tempered: it is winding up |
| `g_idle_paw` (fight) | **scrapes the ground twice** with its right foot (forward, down, dragged back; toes dig in on the drag), head low, growl (fast jaw tremor) | a territorial threat display before a charge |
| `g_idle_lash` (fight) | its tail lashes in big travelling waves, the body counter-sways, eyes on the prey | aggression it cannot hold still |

### 5.9 Timing and keys
Keys are sampled densely (12 a second) from the continuous functions, linear between them: smooth at any play rate. Seamless loops come
free from periodic functions and beats that start and end equal. Never key a continuous spin (MOB_ART pitfall 2).

## 6. Signs and spaces (get these right first, or every move goes backwards)

- **File values vs GeckoLib angles**: GeckoLib negates X and Y rotations on load (geo binds and clip keys alike). All the leg math runs in
  GeckoLib's own angles (radians, `rot()` turns a (y, z) side-plane vector so its `atan2(z, y)` angle increases); `deg()` converts to file X
  (`-degrees`). Never reason from file signs.
- **Facing**: Anjanath faces **-Z** (the head is at z -97, the tail at +125). On a -Z model: a leg swinging forward is a **negative file X**;
  **positive file X lowers the head and pitches the body's front down**; positive file X on the tail lifts it. Confirm on the source's own
  walk before trusting a sign (Anjanath's `LegLeft` swings -32.5 to +20 file X in MHEF's walk: negative is forward).
- **Left and right names may be swapped in the source** (Anjanath: `feetleft` hangs under `kneeright`). Map by parent, not by name (`LEGS`).
- **Geo space**: pivots and cubes are in model space before any bind; binds apply about each bone's pivot; a child's pivot is carried by its
  parents' rotations. `fk()` reproduces exactly this, and the check uses it.

## 7. Traps hit on Anjanath (each cost a round; do not repeat them)

1. The source clips animated **bones that do not exist** in the model (half of them: a template from other dinosaurs). Restore only what
   has a real job (`torso`), never hacks (`Nosa` squashed the nose).
2. The clips turned **empty pivots** (`Tail2`): make them real joints.
3. Re-rig UVs: Bedrock's **down face is flipped**; the z-axis crops of up and down read from the far end. The rest-pose diff finds these.
4. **Knee flip**: choose the knee by anatomy, not by the rest pose.
5. **Swing clearance**: the toe-off and heel-first tilts drop the pad's ends; clamp the swing above the ground.
6. **Pitch polarity**: the first draft lowered the head with negative X and lifted it in the sniff. On a -Z model, +X is down.
7. **Camera framing**: GIFs at `ZOOM=1.65 VIEW='1,0.15,-0.3'` show the whole body; tighter crops cut the head off.
8. The **speed table** must be the clip's measured speed. The old table said Anjanath walked at 6.3 b/s; its clip carried far less, so it slid.

## 8. Snippets

### 8.1 Rig audit
```python
import json, collections
g = json.load(open('src/main/resources/assets/groidcinematics/geo/<fam>/<model>.geo.json'))['minecraft:geometry'][0]
bones = {b['name']: b for b in g['bones']}
A = json.load(open('src/main/resources/assets/groidcinematics/animations/<fam>/<model>.animation.json'))['animations']
miss, hit = collections.Counter(), collections.Counter()
for n, a in A.items():
    if n.startswith('g_'): continue
    for b in a.get('bones', {}): (hit if b in bones else miss)[b] += 1
print('missing', miss.most_common()); print('never keyed', sorted(set(bones) - set(hit)))
for n, b in bones.items(): print(n, '<-', b.get('parent'), b['pivot'], b.get('rotation'), len(b.get('cubes', [])))
```

### 8.2 GIFs for approval (from `tools/`)
```
BB_SID=/tmp/bb_mcp.sid BB_SHOTS=/tmp/bb_shots ZOOM=1.65 VIEW='1,0.15,-0.3' FPS=12 python3 -c "
import os, bb_mcp; bb_mcp.SID_FILE=os.environ['BB_SID']; bb_mcp.SHOTS=os.environ['BB_SHOTS']
import bb_beast, bb_kotm
bb_kotm.gif('<outdir>', '<fam>/<model>', ['walk', 'g_trot', 'run', 'idle', ...], fps=12)"
```
Send the source's original walk first, for comparison.

### 8.3 In-game check
`python tools/agent.py start --keep` (own `GROID_AGENT_PORT`), resistance on the player, summon the beast, `/groid beast gaitlog`, fight
30 s, again off. In `run/logs/latest.log` each `[pose]` line shows the slot weights (`walk=0.58@1.22`: weight at play rate), the action
weight, the look, the worst bone turn of the tick (`jump`, with the bone when over 0.6) and `frozen k/n` (frames with no motion while
stepping). `/groid beast pose` prints the same for the nearest beast.

## 9. Other body plans: how to carry the method over

The principles do not change; the leg tables and phase relationships do.

- **Quadrupeds** (Barioth, Zinogre, Arzuros, Tetsucabra...): four foot paths. Walk: a lateral sequence (left hind 0, left fore 0.25, right
  hind 0.5, right fore 0.75), duty about 0.65-0.75. Trot: diagonal pairs together (LH+RF at 0, RH+LF at 0.5), duty 0.5. Gallop or bound:
  hinds together then fores (0, 0.1, 0.5, 0.6) with a flight phase; the **spine flexes and extends** with the stride (chest and hips pitch in
  opposition). Fore legs: shoulder-elbow-wrist IK with the elbow pointing back; hind legs: hip-knee-hock IK with the hock pointing back
  (choose the bend anatomically, section 5.1). The shoulders and hips roll with the stance legs; the head still rides steady.
- **Cats** (Barioth, Nargacuga): low, long steps, the head held level and forward, the shoulder blades rising and falling over the stance
  fore leg, a stalk with very high duty; a pounce wind-up that sinks the hips.
- **Heavy beasts** (Uragaan, Basarios, Barroth): long cycles, high duty, small lift, big hip bob and side sway, the head low and swinging
  a little against the steps.
- **Serpents and swimmers**: no feet: a travelling body wave (phase lag per segment, amplitude growing to the tail), the head steady.
- **Fliers** (Rathalos in the air): wing beats with a down-stroke faster than the up-stroke, the body bobbing against the beat, the legs
  tucked, the tail as a rudder. Done on Rathalos (0.258, `rathalos_anims.wingbeats`, `hover_body`): the downstroke in 35% of the cycle swept
  forward with the wing straight, the upstroke swept back with the elbow and finger folding (a figure eight); pitch the body with the bone
  above the hips and legs (`Fly_ctrl_chest`), never the root, so `act` plants nothing in the air; give the beast a hover and a glide and let
  its class pick by speed. Folded wings are the default everywhere else (MOB_ART pitfall 29).

When a beast lacks joints for this (a one-piece leg, a stiff neck), re-rig it first (section 4). The owner approved re-rigging, keeping the
paint and the silhouette.

## 10. Actions (attacks and reactions) in the same style

The same principles hold for one-shots: **anticipation** (the body loads: hips sink, head draws back, weight onto the back leg), **the blow**
(fast, the whole body behind it: legs drive, chest twists, tail swings the other way), **follow-through and recovery** (overshoot, settle,
back to stance so the blend out is short). The strike frame must match the tick the code deals damage (the move's hit fraction x the clip's
length; MOB_ART 18).

### 10.1 The action rig (`act_clip` in `tools/anjanath_anims.py`)
A move is not keyed per bone. It is a dict of **controls**, each a list of eased beats `(t, value)`: `crouch`, `hipz` (weight back or a
lunge), `shift` (which leg carries it), `lean`, `twist`, `roll`, `chest`, `neck`, `yaw`, `head`, `hroll`, `jaw`, `tail`, `tailp`, `arms`, the
per-arm `arml`/`armr` (+`z`, `e` for the elbow), `nose`, per-foot `fl_z fl_y fr_z fr_y fl_r fr_r`, extra joint bends `fl_hip fl_knee...`, and
`rootroll rootx rooty rootpitch` (the whole body: falling over, lying on its side). The rig maps them onto the bones with **lag down every
chain** (neck -> neck2 35 ms -> head 70 ms; each tail segment 55 ms behind the last): overlapping action and follow-through come for free.
Feet stay planted through the leg IK unless a foot control moves them. `mirror()` makes the other side's version of any move.

Reading Anjanath's moves (`bite`, `headbutt`, `tail_swipe`, `stamps`, `searing_sweep`, `grapple_drag`...) is the fastest way to learn the
timing: wind-up beats 0.25-0.6 s before the hit, the blow on the hit, overshoot 0.1-0.25 s after, settle by the end.

### 10.1b Range: use the whole model (owner, 2026-11-14, Nargacuga)
Attacks are not walking. My first Nargacuga moves kept its feet planted and its joints within 10-40 degrees; the source's own moved the
root hundreds of pixels (leaps inside the clip), stood the body vertical, spun it 360, windmilled limbs. That range is the bar (BEAST_PLAYBOOK
1b). Action-rig controls for it: `rear` (degrees: the body pitched up about its hind feet, which stay put; 60-90 stands it up), `rootz`
(px, the body lunges in the clip; negative is forward on a -Z model), `rooty` (a leap), `rootyaw` (a whole-body turn), `rootpitch` with
`rooty` (a flip about its middle). Wind-ups and follow-throughs at full joint range, not a few degrees.

### 10.1c The body and the limbs must articulate (owner, 2026-11-14, Nargacuga round 2)
"You keep the arms in this weird awkward position all the time and never bend the body or the head." What fixed it, for every beast:
- **A spine of three pieces** (chest / body / pelvis: `Beast(pelvis=...)`), driven by `arch`, `bend`, `curl`; twists and rolls run through
  it automatically. Every move should use it: coil away before a blow and uncoil into it, hump on landing, stretch in a leap, curl in a flip.
- **A neck of two pieces** at least (cut the neck cube in its own frame: the halves keep its pivot and rotation, so even a rotated cube cuts
  exactly).
- **Limbs solved, not spun.** A strike is a paw arc (`<leg>_x/_y/_z`); the IK folds the elbow. Spinning a forearm bone through 100+ degrees
  on top of the IK is what looked stuck and awkward. A limb drawn in a sprawl gets the 3D solver (`kind='fore3'`) and a designed home stance.
- **A flip is a curl**: the spine balled, the head tucked, all four paws drawn in, then opening out to land.

### 10.1d Traps found on Nargacuga
- **`rear` sank the hind feet** (0.55 px a degree): the root's effective pivot in Blockbench is not the 2D model's. Measure it (pose a pure
  30 degree pitch, read the paw) and set `beast.rear_lever` (Nargacuga: (-23.6, 53.6)); check a 30 and a 60 degree rear keep the paw at 0.
- **Low heads and long tails go into the floor**: a 20 degree nod or a 40 degree rear put Nargacuga's jaw or tail tip a block under in 70
  clips. Run `tools/bb_ground_fix.py <model>` after every generation: it measures every frame in Blockbench and lifts the neck, tail or body
  by just enough.

### 10.2 Moves that hit and things that are real (owner, 2026-11-14)
- **No particle-only attacks.** Fire is a burning blow of the body (the Searing Sweep drags the jaws along the ground: a STRIKE on the head
  zone for 16 ticks, with a flame trail), or it makes a thing: `BlockProp` (added/mhef) draws the game's own block models: chunks of the
  real ground flung by a stomp or a plow (the world keeps its blocks), magma-rock pillars that erupt, throw up, burn and sink, spat magma
  lumps that burst into a small pillar. Particles only ever decorate a body or a thing.
- **STRIKE with the posed zones is the default blow** (`zones(...)`, a window `n` of ticks after the hit): the clip is the hitbox, so a head
  that sweeps, a rake, a run of stamps hits where it really goes. Mark rear moves `.behind()` (the reach cone points backward); a move with
  no bearing has its cone in front.
- **Players hug the legs**: give every big beast body moves (`trunk()`, SPIN, SHOCK from BODY); the kit picks only those, four times as
  often, when its target is under it (`BeastBody.under`).
- **Engine hooks** (BeastKit, 0.254): `.run(m -> ...)` at the impact of any move kind (debris, pillars, a buff); `.when(pred)` (an enraged-only
  move); `.runClip(name)` (a dash's own run clip); `BeastKit.later(level, ticks, task)` (a pillar line marching out); `BeastKit.push(mob, v,
  ticks)` (a body moved during a move: a plow, steps into bites, a drag: velocity set from a level task does not hold); `BeastKit.zone(mob,
  name)` (a zone's posed middle); dev `/groid beast move <name>` and `/groid beast pick off|on`.

### 10.3 Testing moves in game (traps that cost this round time)
- `execute as @e[type=<beast>]` can pick one of its **part entities** (they share its type): tag the beast on summon (`{Tags:["x"]}`) and
  select by tag.
- Place a test player with `execute as @e[tag=x] at @s rotated ~ 0 run tp @p ^ ^ ^<d>`: without `rotated ~ 0` the beast's head pitch tilts the
  offset and the player lands underground (11 blocks down for a 12-block offset: "fell out of the world").
- Measure damage with `health_boost` (no resistance), `/groid beast pick off` so it does nothing but the forced move, and wait out the last
  move's scheduled tasks (marching pillars) before the next.
- **Check every lying, sitting or belly pose for the ground**: measure the lowest point per pose in Blockbench (`bb_kotm.extent()`, or per
  bone) and lift or fold until it is within ~2 px of the rest feet. Anjanath's first side-lying poses sank 15 px; its folded arms and lifted
  heels went through the floor.

### 10.4 Speed
`BeastGait.chase` over-reads the ground physics: a requested 13 blocks a second gave 7.2 in game (measured with `[engage]` lines, `v ahead`).
Measure a beast's real chase speed before tuning; Anjanath's entry asks 23.5 for a real 13 (TODO: recalibrate the constant for every beast).
Plan for players at 1.5x speed (owner): a sprinting player makes ~8.4 b/s, so a hunter needs ~13.

## 11. Findings from Arzuros (0.259, a tailless pillar-limbed bear)

- **Straight pillar limbs are `kind='ik'`, bend `'back'`** (not `fore3`): the sprawl solver left the fore paws 5.8 px above the floor and walked them at
  2 of 3 b/s; IK planted all four and built 93 clips in a second (`fore3`: ~13 minutes).
- **No tail, no neck bones:** add empty `neck`/`neck2` bones the head rides (the head must not be a sibling of the body); pass `tail=[]` and drop every
  `tail`/`tailp` control and `c.add('tail', ...)` line the template had; the audit and ground-fix tools tolerate it.
- **Spine ranges are per body** (MOB_ART 31). **Speeds are per character** (playbook "Before you start" 4): Arzuros walk 2.2, trot 4.0, gallop 6.4, lope 8.
- **`pp()` (pose to pose)** writes a move as a few `(time, {control: value})` poses with `snap=True` on the blow: the hold-then-snap of the Wild Assault with
  none of the per-control beat lists.
- **Steps in a blow:** `step(leg, t, up, dz, dur, back)` lifts and sets a paw; use it for the paw that actually moves, hold it 0.3 s or more, never loop it.
