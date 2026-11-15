# The beast playbook: one beast from research to a merged, tested fight

**Owner-approved standard (2026-11-14, Anjanath 0.252-0.254):** movement "absolutely perfect... amazing life, flow and distribution of the
weight"; attacks "a true fire beast". This is the whole process, start to finish, written so that another session or model can take any beast
and make it the same. `ANIMATION_STYLE.md` is the motion reference this playbook points into (the sections are cited as AS-n).

Every beast gets, at a minimum (owner, 2026-11-14):

| Set | Clips |
|---|---|
| Movement | walk, prowl, trot, gallop, sprint (`run`), back-step, sidesteps L/R, turns L/R |
| Idle | calm idle + 3 calm variants (look round, sniff/scent, shake or groom), 3 fight variants (pant, threat display, tail lash or the beast's own) |
| Environment | fall loop, heavy landing, wade (and swim where it lives in water) |
| Reactions | flinch front/left/right/rear, head toss, break reel, stagger, knockdown, down struggle (loop), get up, death |
| Hunt acts | limps (one per leg that can break), limping run, bleeding idle, flee start, rest down, sleep (loop), wake, alert, last stand, enrage roar |
| Attacks | 10+ of its own, each a blow of its body or a real thing, **plus at least 4 ultra / signature attacks** that only it could do |

## Read this first: what Nargacuga cost, and how to skip it (2026-11-15)

Nargacuga took three rejected rounds. Every rejection was one of the failures below, and each one was found by the owner, not by me. Do
these checks **before** showing anything.

### What the owner rejected, in their words, and the cause

| Owner's words | Real cause | Now handled by |
|---|---|---|
| "you are constraining each model too much" | joints moved 10-40 degrees, the body planted; the source's own clips leapt, flipped, stood up | Phase 1b (study the source's best clip first) |
| "keep the arms in this weird awkward position", "never bend the body or the head" | the fore legs kept the source's lizard sprawl; slashes were made by spinning a forearm bone 100+ degrees on top of the leg IK (it fought the IK); one-piece spine and neck | the 3D fore-leg solve (`kind='fore3'`), a 3-piece spine (`pelvis=`, controls `arch bend curl`), a 2-piece neck: AS-10.1c |
| "it just rises the entire body... looks like it's floating", "you didn't take into account weight... the arm is supposed to be on the ground to push it up" | `rooty`/`rootz`/`rear` moved the root and the legs rode along: nothing pushed, tucked or landed | `beastrig.act` now plants paws in the world under root motion; legs push until out of reach, then hang tucked, then plant where they come down |
| "too many duplicate animations" | 50+ moves by count: mirrored L/R pairs, a second bite, three tail lashes, three quill shots | one clip per idea; an L/R pair only when the side is the move (hops) |
| "nothing you have created can rival nargawildassault" | smooth, evenly eased beats everywhere | pose-to-pose timing: hold, then snap in 0.04-0.2 s (`snap()` in `nargacuga_anims.py`); travel across the arena; glimpses (`vis`) |

### Why it was hard (so you do not rediscover it)

1. **The 3D solve had y and z backwards** (fixed 0.255). GeckoLib and Blockbench mirror x on load, so in the geo's own frame a bone turns by
   (gx, -gy, -gz) of its GeckoLib angles. The 2D (side-plane) legs only use x and never showed it; any limb turned on two axes did. Found by
   keying a known rotation (file 10, 30, -50 on one arm) and reading the bone's world position in Blockbench (`Group.mesh.getWorldPosition`).
   **Rule: when Python and Blockbench disagree, test one known rotation; do not tune numbers.**
2. **"Below the ground" was measured wrong once.** The lowest corner of a foot is a different corner as the foot tilts (the heel), which
   looked like a pivot error; I fitted a fake "rear lever" to it. The real fix was solving the legs against the root (feet stay flat).
   **Rule: measure a named point (a pivot), not a bounding-box minimum, when you are checking a transform.**
3. **A low head and a long tail reach the floor** with ordinary nods and rear-ups (70 clips a block under). `tools/bb_ground_fix.py` measures
   every frame in Blockbench and lifts the neck, tail or body just enough. Run it after every generation (4 passes; idles only correct the
   head and tail, their paws are planted).
4. **The source's limbs were drawn for its own clips** (cubes with their own rotations, a humerus lying sideways): its x axis spins, it
   does not swing. Do not try a hinge solve on it; solve the paw position in 3D over all the angles with a pull toward a designed home stance.
5. **`length` shadowed `length()`** inside `act()` (its parameter). Inside `beastrig.act` use `math.hypot`.
6. **Generation is slow** (the 3D arm solve is pure Python: ~13 min for ~110 clips). Test a move with a 1-3 clip script (write `zz_` clips with
   `hidden=FX`, render them with a sheet) before regenerating everything. Without `hidden=FX` the source's trail planes show as a white cage.
7. **Retarget only source bones.** `RETARGET` (the kept source clips) may list only bones the source model has; new bones rest at 0.

### Do / don't (kept up to date as rounds are judged; newest first)

**Round 4 (2026-11-15), what changed in answer:** every kept move rewritten in Anjanath's full-body manner (`round4()` in
`tools/nargacuga_anims.py`, helpers `arm()` and `leg()` for limb phrases, `shake()` for secondary action): the Blade Cyclone now coils low
with its arms folded, springs up, and through the spin its leading arm cuts while the trailing arm sweeps back (swapping every half turn),
the hind feet stamp the pivot, the spine bends into the turn, the head leads, and it drops and compresses. All 30 attack clips pass
`tools/beast_range_audit.py` (before: 21 of 33 failed). How the gate is fooled: the IK moves a paw while it stays in the same visual pose
relative to the body (the V), so the audit measures each paw in the body's own frame, and you still look at the sheets.

**Round 3 verdict (2026-11-15): "awful... like blade cyclone you didn't even bother bending the body or the head or the arms, you don't
have to keep them in a V position the entire time... you didn't bend the legs more".**

| Don't | Do |
|---|---|
| Hold a limb in one pose for the whole move (both arms out in a V through a spin) | Give each limb its own phrase: fold in on the wind-up, fling out, the leading arm cuts while the trailing arm sweeps back, swap every half turn, gather in on the landing |
| Animate a subset of controls and leave the rest at 0 | Every control moves in every move, with 3-6 beats each (read `anjanath_anims.py` `bite`, `headbutt`, `grapple_drag`: crouch, hipz, lean, chest, neck 40, head, yaw, twist, roll, hroll, jaw, shift, feet, tail, tailp, arms all move) |
| A straight back and a still head | The spine coils away before the blow and uncoils into it (`bend`, `arch`, `curl`), the head leads turns and chases blows (neck chain 45+ degrees), secondary action in the recovery (a head shake, a snarl) |
| Shallow crouches (4-8 px) and planted, unmoving feet | Deep loads (12-18 px crouch: the legs visibly fold), push-off extension, steps during the blow (`<leg>_y` lift + `<leg>_z` reach), pivot stamps in a spin, a compression on every landing |
| Lift the body on the root with the legs riding along | Let `act` plant the feet: the body rises over them, they push, then tuck in the air and reach down to land |
| Count moves | One move per idea; quality of each over the number |
| Trust a number | Run `tools/beast_range_audit.py` (a FAIL never ships) **and** look at side and front sheets: the audit cannot tell a designed arm arc from IK drift |

### Before you show the owner anything (the checklist that would have saved three rounds)
- [ ] `python tools/beast_range_audit.py <beast>_anims`: no FAIL (paws, neck, spine, tail ranges; no limb held still).
- [ ] Sheet from the **side** at the wind-up, the peak and the landing of every move that leaves the ground: are the legs pushing, tucked,
      reaching? Is anything floating?
- [ ] Sheet from the **front** of every arm move: does the paw travel in an arc with the elbow folding, or does a bone just spin?
- [ ] Does the spine bend (arch, bend, curl) and the neck curl in every move and idle? A straight back is a rejection.
- [ ] One clip per idea. Count near-copies and cut them.
- [ ] Hold-and-snap timing on the signature moves; compare side by side with the source's best clip (render both).
- [ ] `--check` (planted gaits: all four legs at their speed, nothing under 0), then `bb_ground_fix.py`, then GIFs.

## Phase 1. Research the beast (do not skip; it is where the character comes from)

1. **The source.** Read the beast's own mod: its model and every clip (render them at their hit frames: `tools/bb_beast.py sheet`), its AI
   procedures (which clips, which ticks deal damage, what effects: `grep setAnimation` and `queueServerWork` in `m3h/procedures/`,
   `unnamed/procedures/`...), and the effects it ships (projectile entities, hitbox entities, `specialfx` bones of painted trails).
2. **The creature.** What it is in its source game or myth: how it moves, hunts and fights, its signature moves, its tells, its temper
   (Anjanath: a short-tempered, scent-hunting theropod with a nose sail that flares to make fire; Nargacuga: a silent, panther-like flying
   wyvern that fights with bladed wing-arms and a spiked tail, hopping sideways in a blur and slamming its tail overhead).
3. **Write a brief** (keep it in the beast's generator docstring and in its file under `docs/beasts/`):
   - *Body plan* (biped, quadruped, winged quadruped, serpent, arthropod, swimmer) and proportions in blocks at its drawn size.
   - *Personality in three words* and how each shows in an idle, in its gait and in its attacks.
   - *Weapons* (jaws, blades, tail, horns, mass, element) and *tells* (what the player learns to read).
   - *Its signature* (the one thing that makes it this beast): those are the ultra attacks.
   - *Weak points and armour* (hit zones: weak, normal, armored), and what breaks.

## Phase 1b. Study the source's own clips before writing a single key (owner, 2026-11-14, on Nargacuga)

**The lesson:** the M3H Nargacuga's own attacks were far more dynamic than my first rewrite of them. I kept the body planted and moved joints
10-40 degrees; its author leapt the whole creature across the arena inside the clip, stood it up vertical on its hind legs, flipped and spun
it a full turn, windmilled a forearm through 443 degrees, and swept painted slash trails along every cut. The owner: "you are constraining
each model too much and not using them to their full potential". **The source's best clips are the floor, not the ceiling.**

Do this for every beast:
1. **Profile every source clip in numbers** (length, bones keyed, keys, the biggest rotation and translation per bone; the snippet below). A
   clip whose root moves hundreds of pixels or turns 360 degrees is a full-body move; its joints' ranges tell you how far this model can go.
2. **Watch them in motion** from the original files (`git show` the pre-re-rig geo and animation into the scratchpad, point
   `bb_kotm.paths` at them, `bb_kotm.gif`). Write down each one's technique: in-clip leaps (root `position`), rear-ups (root pitch about the
   hind feet), flips and spins (root rotation through 360), limb windmills, trail bones (`specialfx`) sweeping with the blow, how it lands.
3. **Keep what is good.** A source clip that is dynamic and right stays (re-rig it without changing its look: `beastrig.retarget`, world
   matrices matched per frame, exact to 0.001 px). Its sleep, its signature attacks, its roar: use them, and build what is missing around them
   (a lie-down and a wake that blend into its own sleep pose: `beastrig.blend_pose`).
4. **Match or beat its range in everything new.** Planted IK is for walking and standing. Attacks use the whole model: rear onto the hind legs
   (`rear`), lunge the body forward in the clip (`rootz`), leap (`rooty`), turn (`rootyaw`), flip (`rootpitch` with `rooty`), throw limbs
   through their full range, and lay the source's trail tracks on the blow (`beastrig.shift_tracks`). The hit zones follow the posed bones,
   so a blow lands where the body really went.

```python
# profile a source clip: the biggest motion per bone (degrees, pixels)
for b, chs in A[name]['bones'].items():
    for ch, keys in chs.items():   # 'rotation' / 'position'; values may be {'vector': v} or {'pre': v, 'post': v}
        ...
```
(`tools/nargacuga_anims.py` has the working profiler in its docstring's study notes.)

## Phase 2. The rig: audit and re-rig (AS-4)

1. **Audit** with the snippet in AS-8.1: bone tree, pivots, binds, cubes per bone; the bones the source's clips key that the model lacks; the
   empty pivots the clips animate. Render the rest pose large from the side, front and below.
2. **Find what is missing for the motion you want**: legs with fewer than three joints, a one-piece neck, a head not carried by its neck
   (Nargacuga: head and neck were siblings of the body under the root, so every body motion had to be repeated on the head by hand), one body
   bone where the spine must flex (a quadruped's gallop needs hips and chest), a tail of fewer than four segments, no toes or claws.
3. **Re-rig** with a recipe in `tools/rerig.py`: split cubes at joints (paint kept: per-face UVs), regroup cubes onto new bones by position,
   reparent (pivots unchanged). New bones rest at 0; old bone names stay. Check: rest-pose render before and after differ only in seam pixels.
4. **Update the hit zones** (`BeastParts` layout): add every new bone to its zone (legs down to the toes: a player under the feet stands in a zone).

## Phase 3. The generator (one file per beast, on the shared library)

`tools/beastrig.py` is the shared library (FK and IK on any leg chain, gait loops for any leg count, the action rig with chain lag, the idle
helpers, the clip writer, the planted-foot check). A beast's file (`tools/<beast>_anims.py`) holds only what is its own: the rig description
(which bones are legs, hips, chest, neck, head, jaw, tail, arms; the facing; the draw scale), the gait parameters, the idles, the reactions'
flavour and the attacks. `tools/anjanath_anims.py` is the first, written before the library; it is the reference for timing and feel.

Rules that make it alive (AS-5, with numbers):
- **Feet first**: every stepping clip is an IK foot path (planted, sliding back at exactly its speed; push-off rolling over the toes; a
  clearing swing). Check with the generator's `--check`: ground speed equal to the design speed, nothing under the ground.
- **The body rides the legs** (hip bob at twice the step rate, chest roll over the stance leg, counter-twist), **the head rides steady** (neck
  counters the body), **the tail is a counterweight, late** (lag per segment, amplitude growing to the tip).
- **Quadrupeds**: four foot paths with phase offsets per gait (walk: a lateral sequence LH 0, LF 0.25, RH 0.5, RF 0.75; trot: diagonals; gallop:
  rotary; bound: pairs), the spine flexing in the gallop (chest and hips pitch against each other), the shoulders and hips rolling with their
  stance legs, the fore legs' elbows pointing back, the hind legs' hocks pointing back.
- **Idles have a temper**: beats eased with smoothstep over continuous breathing; each idle a little scene that shows who it is.

## Phase 4. The clips every beast gets

Names are the slots the game looks up (AS-2). Write them all; a missing slot falls back to the generated generic clip, which is the stiff look
we are replacing.

- Movement and idles (Phase 3).
- **Environment**: `g_fall` (loop: legs reaching down, tail up, arms or wings out), `g_land` (one-shot, the knees give: the game lays it over
  whatever follows, weighted by the fall), `g_wade` (high, slow steps, body up, tail floating). The game picks these itself (`BeastPose`).
- **Reactions and Hunt acts** (the Hunt plays them; names in HUNT.md 2). Lying on the side uses the root controls (`rootroll`, `rootx`,
  `rooty`); **measure the lowest point of every lying, belly or folded pose in Blockbench** (AS-10.3) and lift it to the ground.
- **Death** is its own (`MhBeast.deathClip`, or `Gait.death`) and the corpse lingers long enough to play it (`corpseTicks`).

## Phase 5. Attacks (AS-10)

### 5.1 Design
- **10+ ordinary moves** that cover every place a player can stand: in front (bites, swipes, lunges), at the flanks (side swipes, hip checks),
  behind (kicks, tail swipes), **under it** (stomps, tramples, a belly drop: the kit picks only body moves when the target is under it), far
  (pounces, charges, projectiles that lead a running target), and combos that chase a dodge (left-right-left).
- **4+ ultras**: the beast's signature turned up to its loudest (Anjanath: Magma Pillars, Inferno Ring, Sail Flare, Grapple Drag). An ultra
  changes the arena or the player's situation: things erupting, the ground thrown, the player pinned or dragged, the beast transformed.
- **No particle-only attacks.** Every blow is the body (a STRIKE on its posed zones) or a real thing (`BlockProp`: the ground's own blocks,
  pillars, embers; the source mod's own projectile and effect entities; the source's own painted trail bones). Particles only decorate.
- **Never filler**: each move answers a player choice (dodging left, hugging the legs, running away, hiding behind it).

### 5.2 Animate (the action rig)
A move is a dict of controls with eased beats (AS-10.1): wind-up 0.25-0.6 s before the hit, the blow on the hit, overshoot 0.1-0.25 s, settle by
the end. The rig lags every chain, so follow-through is automatic. `mirror()` makes the other side. Lengths are authored seconds; the game
plays them at the move tempo (1.7).

### 5.3 Wire (`BeastKits`, the beast's moves file)
`move(id, KIND, clip, minRange, maxRange, cooldownTicks, hitFraction)` and its options:

| Option | Use |
|---|---|
| `.dmg(Move)` | the damage share (BITE 1.0, CLAW 0.85, TAIL 0.75, SLAM 1.1, CHARGE 1.2, POUNCE 1.4, GRAB 1.3, WAVE 0.95, SPIKE 0.95, SHOT 0.8...) of its ATTACK_DAMAGE |
| `.zones(...)` `.a(inflate)` `.n(window ticks)` | STRIKE: the posed zones that hit, how far round them, for how many ticks after the hit |
| `.arc(reach, halfDeg)` `.front()` `.behind()` | a cone that also counts (in front, or behind with `.behind()`): a rear move without `.behind()` never lands |
| `.trunk()` | a body move: picked (x4) when the target is under it |
| `.turn(deg)` | how fast it tracks through the wind-up (then it is locked: the dodge window) |
| `.b(lunge)` | a lunge into a STRIKE at the hit |
| `.then(id, chance)` | a combo: the next move at once |
| `.run(m -> ...)` | at the impact: props, debris, pillars, buffs (`AnjanathMoves` is the pattern: one class per beast) |
| `.when(pred)` | only while... (enraged: `BeastParts::enraged`) |
| `.runClip(name)` | a DASH's own run clip |
| `.knock(h, v)` `.hits(effect)` `.shake(s)` `.fx(particle)` | the blow's feel |

**Hit timing**: the hit fraction is the hit time over the clip length (authored seconds). For a source procedure that deals damage after
`queueServerWork(N)` (tempo-scaled), the hit is at N / 20 authored seconds: keep the source's clip names and land the new clip's blow there.

**Moving the body during a move** (a plow, a step into a bite, a drag): `BeastKit.push(mob, v, ticks)`, never `setDeltaMovement` from a
scheduled task (it did not hold). Timed follow-ups: `BeastKit.later(level, ticks, task)`.

### 5.4 Hitboxes (zones)
- A beast's zones are boxes on its own bones, posed every tick from the clip playing (`BeastParts`): `W` weak (x1.5), `N` normal, `A` armored
  (x0.45), the number after it is the part's wound share. Put weak points where the source game has them (heads, tail tips) and armour where
  it is armoured.
- A STRIKE hits with its zones as they really move (so a sweeping head hits along its sweep), plus its arc. Check every new move in game
  (Phase 6) for both a hit at its intended spot and a miss where it should miss.
- `BeastBody` profile (front, back, radius, style): what "under it", its reach and its head's position mean. Fit it to the drawn model.

### 5.5 Speed and weight
- Set `Gait` walk/run to the clips' measured speeds (`--check`), the chase so the beast really reaches it (`BeastGait.chase` reads low: measure
  `v ahead` in the gait log; AS-10.4). Players run at 1.5x (owner): a hunter needs ~13 blocks a second.
- Aggression: the Hunt's pause between moves (`RELENTLESS` for brutes), the kit's weights. Hard hits: its ATTACK_DAMAGE (Anjanath 34).
- Footfalls shake the ground (`BeastFeel`, every family with a profile).

## Phase 6. Test in game (the agent bridge; AS-10.3 for the traps)

```
python tools/agent.py start --keep                      # own GROID_AGENT_PORT per checkout
cmd summon <id> 0 -60 10 {Tags:["b"],Rotation:[180f,0f]}
cmd groid beast pick off                                # it does only what you force
cmd execute as @e[tag=b] at @s rotated ~ 0 run tp @p ^ ^ ^6 facing entity @s
cmd groid beast move <Move Name>                        # force one move
cmd groid beast gaitlog                                 # [pose]/[gait]/[engage] lines in latest.log
```
For every move: damage dealt (health_boost, no resistance), props spawned (`ents 60 block_prop`), the body moved where intended. For the
gaits: `frozen 0/n`, every clip used, jumps over 0.6 only inside actions. For the Hunt: `/groid beast hit <part> <n>` (limp), `meter 100`
(stagger, knockdown), `hp 0.2` (flee). Fall: summon it 25 blocks up. Under its feet: a player tagged and kept at its middle.

## Phase 7. Show, merge, record
GIFs of every new clip (AS-8.2, `ZOOM=1.7 VIEW='1,0.2,-0.35'`) and in-game shots of the props; build, bump, merge, tag (CLAUDE.md); record
any new trap in AS-7/AS-10.3 or MOB_ART "Known pitfalls".

---

## Worked example: Anjanath, start to finish (0.250-0.254)

1. **Research.** MHEF's Anjanath (CC0) on a 40-bone model; its 25 clips keyed 70% bones from another dinosaur template (`torso`, `Nosa`,
   `bone14`): half its motion never showed. The MH Anjanath: a short-tempered theropod that tracks by scent, nose sail flaring to make fire,
   bites and body checks, tiny arms. Brief: *brutal, scent-led, hot-tempered*.
2. **Rig.** Added `torso` (the clips' chest), a two-piece neck, a jointed tail (the clips turned an empty `Tail2`), ankles, three toes per foot;
   paint kept (163 seam pixels of 360 000 differed). Zones to the toes.
3. **Movement and idles** (`tools/anjanath_anims.py`): IK walk 2.5, prowl 1.5, trot 4.5, gallop 7.25, sprint 13 b/s; idles of a scent hunter
   (looks down at its feet, scents the air with its mouth parted, sniffs the ground sweeping side to side, pants, scrapes the ground twice).
   Approved first time.
4. **Attacks**, three rounds: the kit's 16 moves re-animated on their own hit frames; then its arms (Claw Rake, Pin Bite), physical fire
   (Searing Sweep drags burning jaws on the ground: no particle-only breath), stomps for leg-huggers; then 13 more with `BlockProp`
   (Quake Stomp's flung ground, Magma Pillars, Inferno Ring, Ember Volley) and pushes (Ground Plow, Twin Fang Rush, Grapple Drag).
5. **Reactions, Hunt acts, environment**: knockdown onto its side (root roll, lifted 15 px after measuring), struggle, get up, death; limps
   (asymmetric gait: the bad leg's short stance and low swing, the head jerking up on it), rest, sleep, wake; fall, land, wade.
6. **Fight tuning**: attack 24 -> 34, a third of the Hunt's pause, chase measured and corrected to a real 13 b/s, footfalls shaking the ground.
7. **Tests**: every move forced and measured (damage 27-120 on a 120 hp unarmoured player; 22 debris, 7 marching pillars, 36 ring pillars);
   under its feet it uses only body moves; dropped from 25 blocks it falls and lands; leg broken it limps, stance broken it is knocked down.
