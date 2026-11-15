# Rathalos (MHEF): the King of the Skies

Generator `tools/rathalos_anims.py` (on `tools/beastrig.py`), moves `added/mhef/RathalosMoves.java`, kit `BeastKits.mhef` (`rath`), flight
`added/mhef/MhefRathalos.java`. Drawn at 0.85. Process: `BEAST_PLAYBOOK.md`; motion: `ANIMATION_STYLE.md`. Source: MHEF 0.0.4 (CC0).

## Research

**Monster Hunter (1 to Wilds).** A Flying Wyvern: two great hind legs, wings that are its arms (a clawed wrist), a long S-neck under a crowned
head, a long tail ending in a club of poison spikes. Territorial, proud, fiery; it patrols from the air. Fights from the ground and the air:
bites and a charging bite, tail spins (poison), the charge (it trips at the end), single and triple fireballs, a hop back and fireball, the
**backflip** (a somersault, the poison tail scything the front), a talon dive and grab from the air, fire over the ground while it hovers,
the wingbeat that throws hunters back. Tells: head drawn back before fire; a deep crouch with the wings cocked before the backflip; wings
raised before a takeoff. Weak: head (the crown breaks), wings (broken: it falls out of the sky), tail (cut: its poison is gone).

**Brief.** *Proud, territorial, fiery.* Calm, it stands tall and surveys its ground, preens and stretches its wings, scents the air, yawns.
In a fight it carries its wings low and wide, half-opens them to look bigger, smoke leaks from its jaws, it stamps, lashes and coils its tail.

## The wings (Phase 1b, the lesson of round 1)

Owner, 2026-11-15: "way too stiff and doesn't take into account its wings, study the existing ones like idle_normal... they are not always
stretched out". The model's rest pose is the wings **spread flat** (a T-pose); every source clip folds them. Profiled every source clip:

| Source | Shoulder (x, y, z) | Elbow y | Finger y | What it is |
|---|---|---|---|---|
| idle_normal, walk_normal | 63..75, -65, -26..-14 | 108..112 | -130..-126 | **calm**: folded high along the back, breathing +-6 with the elbow, finger and trailing membrane lagging |
| idle_aggro, walk_aggro, charge, bite, spin | ~1, -70..-58, -50..-34 | 92..118 | -130..-112 | **aggro**: folded low and wide; in a bite it half-opens for balance, in the spin it swings out |
| roar, Fire_ball, flight | -5..85, -70..49, -84..53 | to -26 | to 0 | **open**: thrown wide and high; wing beats +-40 |

So the rig (`wing_bones`): a fold (calm, or aggro by `wa`) opened by `wo`, shoulder `wx wy wz` (z + raises), elbow `we`, finger `wh`,
membrane fan `wm`, per side `_l`/`_r`; every joint lags the one before it (elbow 45 ms, finger 90, membranes 110) and a breath runs under
everything. Actions default to the aggro fold; idles and walks to the calm one. Nothing holds a wing still.

The source's ranges are the floor for the body too: rear-ups to 75-88 degrees (roar, Fire_ball), the head thrown 100, the root lunging 49 px.

## Rig (`tools/rerig.py rathalos`)

- **Spine in three**: chest (pivot z -8) / waist (`body`) / pelvis (pivot z 14). The wings (`armcore`) and the neck ride the chest; the legs
  (`legcore`, which hung off a sibling pivot so no body motion reached them) and the tail ride the pelvis. legcore takes -2.5 degrees to
  cancel the body's bind it now inherits (0.17 px).
- **Neck in two** (`Neck` / `neck2`, cut at z -54), **tail in five** (`tail1horizontal`, `tail1b`, `tail2`, `tail2b`, `tail3` with the spikes),
  **an ankle** on each leg (the shin cut at y 14).
- Sides: the source's `left*` bones are its left (+X); `+yaw` turns it right (checked in Blockbench). Rest-pose diff: renderer noise only.

## Moves (one per idea)

| Where | Moves |
|---|---|
| In front | Bite (into the Charging Bite: three driving snaps), Wing Rake (the wrist claws sweep a wide arc), Fireball, Fire Breath (the jaws swept along the ground dropping burning embers) |
| Flanks | Hip Check (into the Tail Lash), Tail Spin (a full turn, wings thrown out to drive it; poison) and its reverse |
| Behind | Tail Lash (it looks back and whips the spiked tail across) |
| Under it | Stomp (poisoned talons), Wing Slam (it rears and crashes chest and wings down; the ground breaks) |
| Far | Talon Pounce (a wingbeat launch, talons first), Charge (on its 12 b/s run), Backstep Fireball (a wingbeat back, a fireball down), Wing Gale (the great downstroke: everyone thrown) |
| Signature | Flame Backflip (MH's somersault: the poison club comes up through the front; three fireballs as it lands) |
| Ultras (enraged) | Sky Dive (a leap ~22 blocks up, a glide over its prey, a burning talon dive: crater and fire pillars), Inferno Breath (the long sweep), Crown Inferno (rears to full height, three fireballs fanned) |
| Tail (round 2: "use its tail more") | Tail Lash (into the Tail Spin), Tail Slam (the club raised high over its back and brought down: the ground breaks and burns), Tail Spin and its reverse, the backflip, the Tail Swoop from the air; tail moves weigh more in its kit |

## Fire (round 2, owner: "make its fire breath not just particles, it needs to be an actual attack")

All of its fire is made of things (`BlockProp`, two modes added in 0.258):
- **JET**: a mass of fire (the game's fire block round a magma core) flying on an arc. It strikes whoever it passes through (BREATH share, set
  burning, pushed) and where it lands the ground burns. Size over 1.5 is a **fireball**: it bursts (SHOT share all round, a wide patch of
  burning ground ringed with five smaller ones).
- **FLAME**: **burning ground**: a patch of the game's own fire (a cluster of fire block models, flickering, dying down), 1-2 blocks round,
  for 4-6 s; whoever stands in it burns and is struck every half second.

So the breath is a stream of jets (two a tick) poured from its jaws along the clip's sweep, 5 to 10 blocks out (Inferno Breath: 5 to 14, a wider
arc): the ground it sweeps is left burning. The kit's STRIKE on the head and neck zones still hits whoever the jaws pass through. No cone of
particles is left in any of its moves.

## Flight (round 2, owner: "very awkward when flying... just stands in the same place"; then "way too slow... it should prefer flying to walking")

**Clips** (`flight()` in the generator; the source's single hover loop with a flap overlay is gone): `fly_hover` (real wingbeats: down fast
and forward, up slow with the elbow and finger folding, a figure eight; the body pitched up 28 degrees, rising on each downstroke; legs dangling
a beat late; the tail hanging and steering; the neck curled down to watch), `fly_glide` (wings wide and flexing, one beat a cycle, banking,
legs tucked back, the tail streaming), and its air moves. The body is pitched by `Fly_ctrl_chest` (the legs ride it: nothing is planted in the
air). `MhefRathalos.airClip` picks the glide when it moves faster than 0.35 blocks a tick, the hover otherwise.

**AI** (`MhefRathalos`): it prefers the air. On the ground it stays 6-11 s (a fight starts with it taking off within 3 s), and takes off at
once when its prey is more than 14 blocks off (it does not run after it). In the air for 22-35 s, never parked, a new manoeuvre each time:

| Manoeuvre | What it does | Speed |
|---|---|---|
| Circle | round its prey 16 out, 9-12 up, gliding and banking, facing where it flies | 1.35 b/t (27 b/s) |
| Hover | off to one side, drifting round; two or three of: Air Fireball, Fireball Barrage (three fanned), Hellfire Rain (enraged: five down all round its prey); right over its prey: Hover Gale or Blaze Down | 0.6 b/t |
| Strafing run | climbs off 20 blocks past its prey, turns, and comes in low (4.5 up) and fast straight across it: **Sky Scorch** pours fire on the ground ahead and under it; it pulls up beyond | 1.4-1.5 b/t |
| Grab pass | low and fast at its prey: **Sky Grab** (talons thrown forward); if they close, it carries its prey up, poisoned and struck, and drops it high above the ground | 1.45 b/t |
| Swoop | in close beside and above its prey: **Tail Swoop** (the poison club whipped through a full arc under it) | 1.2 b/t |

Then a **Talon Dive** (`fly_dive`: wings swept back, talons first; the ground breaks and burns round it) or a **landing** (`fly_land`: back-beats,
legs reaching down, the knees taking it). Struck for 12% of its health in one flight it falls (`g_knockdown`).

Air moves (forced by the AI; BeastKits): Air Fireball, Fireball Barrage, Hellfire Rain, Hover Gale, Blaze Down, Sky Scorch, Sky Grab, Tail Swoop,
Talon Dive. Measured (2026-11-15, 60 s fight): 56 s in the air, passes at 10-35 blocks a second, eight different air moves.

## Beyond attacks

- **Idles**: calm (proud stand, survey of sky and ground, sniff, a plumage shake, preening a lifted wing, the full-span stretch with a yawn,
  listening, a yawn); fight (heaving with smoke-throated breaths, stamping, tail lash, the wing display, the snake-sway hiss, the tail coiled
  over its back like a scorpion's).
- **Hurt**: flinches (the struck side's wing jerks up to guard), head toss, break reel (wings beating), its own breaks (crown, each wing
  torn and hanging, the tail club cut), stagger, knockdown onto its side (one wing splayed, one flailing), struggle, get up, death; limps,
  a grounded flier dragging its broken wing (`g_drag_wing`), bleeding, exhaustion (wings sagging), flee, rest, sleep (lying like a great bird
  on its nest), wake, alert, enrage roar, last stand; the charge's trip.
- **World** (`BeastReact`): shake, startle (a hop on a wingbeat), blast, rival (the full display), victory roar, eat (wings mantled), drink, hot ground.
- **Movement**: walk 2.4 (calm and aggro), prowl, trot, gallop, a 12 b/s sprint (wings half out and pumping), back-step, side-steps, turns,
  circling, wade, fall (wings beating), land.

## Checks

`python tools/rathalos_anims.py --check` (planted feet, exact speeds), `--hits` (hit fractions for `BeastKits`),
`python tools/beast_range_audit.py rathalos_anims <the attack clips>` (all 20 pass), `python tools/bb_ground_fix.py mhef/rathalos`.

## Round 3 (0.259, owner: "just floats in the sky with wings out... faster, deadlier")

- **Layered animation** (`BeastPose`, all beasts): an action that keeps the legs near their pose (no leg bone swings more than ~35 degrees: bites, fireballs,
  breath, head work; `Clip.upperOnly`) plays over the locomotion instead of replacing it. Every leg, foot and toe bone keeps its walk, strafe or flap by
  `1 - 0.92 * moveAmt` (how fast the body travels), the rest of the body follows the action. So a beast strafing and biting does both.
  Whole-body moves (leaps, spins, rear-ups) swing the legs and stay full-body.
- **Flight AI**: circle 1.8 b/t (36 b/s, was 27) with fireballs thrown on the wing, hover drifts and fires every 0.7 s instead of parking, strafing runs
  and grab passes 2.0 b/t, fewer circle and hover turns (a run or grab is 50% of the picks), flights 18-28 s, and a **talon dive that does not land**
  60% of the time: a downstroke throws it back up for another strafing run. Measured: in the air all fight, 8 move types in 100 s, within 2-25 blocks of its prey.
