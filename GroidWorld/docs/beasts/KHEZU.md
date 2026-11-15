# Khezu (M3H): the pale, blind, electric wyvern

Generator `tools/khezu_anims.py` (on `tools/beastrig.py`), moves `added/m3h/KhezuMoves.java`, kit `BeastKits` (Khezu). Drawn at its own size (`BeastScale.K`
1.0). Process: `BEAST_PLAYBOOK.md`; motion: `ANIMATION_STYLE.md`.

## Research (Monster Hunter 3U, 4U, GU, Rise)

The **Pale Wyvern**: eyeless, bone-white, a hunched biped with wing-arms (claw hooks at the elbows) that fold against its flanks. It hunts in snowy
caves by sound and the air on its skin, hangs from ceilings and drops on what walks under, builds static in its body and discharges it.

- **Moves.** A long neck lunge (the neck stretches), a side whip of the head, wing rakes and claps, a tail whip, a belly flop / body press, a
  pounce, a low shock rush, spat bolts of lightning, the Thunder Nova (rears, wings wide, the current leaves it in a ring), the Shock Shield (it
  curls into its wings wrapped in current), and the ceiling drop (the Wild Assault: gone above, a shadow turning on the ground, then a stoop).
- **Tells.** The neck drawn back in an S before every bite; the wings lifting before a clap or rake; a long freeze, head high and quivering,
  before a pounce; it rears and its whole body shivers before the Nova (a long, readable wind-up).
- **Body.** Head weak (blind: the whole face), wing tips armored, tail fan weak.

**Brief.** *Blind, hungry, static.* Calm it listens: the head weaving on the neck, freezing toward a sound, the wings twitching at noises, the
weight shifting. Fighting it crouches with the neck coiled like a cobra's and the wings half flared, the skin crawling with static.

## Source (Phase 1b)

The mod's own clips were strong and were matched or beaten: `khezuattack1` and `khezuattack4` stretch the neck (a scaled neck bone, the head
carried out on it, jaw 195 degrees); `khezuattack3` and `leap` throw the root 80 px forward and 32 up; `khezuwildassault` lifts the root 319 px
(out of sight from 1.04 s to 4.0 s), with its own painted shadow ring, falling bolts and crash column (specialfx tracks, kept by copying them into
our clip). The originals stay beside ours as `<name>_src`. The mod's procedures still time the Wild Assault (hitbox at 4.75 s authored).

## Rig (`tools/rerig.py khezu`)

The head and neck hung off the root beside the body, so no body motion reached them. Now: a **spine in three** (chest on `chest`, waist on `body`
with its pivot at the middle, hips on `body2`; the wing-arms and neck ride the chest, the legs and tail the hips), the **head on the neck's
second piece** (`neck2`), a **five-piece tail** (`tail`, `tail_b`, `tail2`, `tail2_b`, `tail3`). Rest pose: 20 seam pixels of 388 800 differ.
Zones (`BeastParts`) cover the new bones. Pre-rig model: `tools/refs/rig_src/khezu.geo.json`.

### The wings (read this before animating them)
The model's arms rest as a T (full span); the mod's home pose folds them against the flanks. `wing()` blends folded and spread by `open` in
quaternions (blending the Euler triples twists through nonsense) and adds `raise / sweep / roll / elbow / tip` about the shoulder, elbow and wrist.
**Measured in Blockbench: z and y turn the opposite way to the naive geo-frame sense** (the mirrored x): positive `raise` first lowered the tip
into the floor (idles 18-40 px under). Probe a pose grid in Blockbench before trusting a sign. Controls in `act`: `w_open`, `wr_`/`wl_` `open raise
sweep roll elbow tip sweep2`, and `stretch` (0..1: the neck bones scaled along z, the head counter-scaled and carried out on it).

## Moves (one per idea)

| Where | Moves |
|---|---|
| In front | Neck Snap (the S-coil, then a whip: the neck stretches to twice its length), Rake Combo (right wing up and ripped across, then the left), Wing Clap (wings wide, then together with a crack) |
| Flanks and behind | Whip Bite (the stretched neck lashes across its whole front), Tail Whip (looks back, pivots, the fan cracks) |
| Under it | Pale Stamp (rises on its toes, the ground cracked under each foot), Belly Flop (rears, throws itself chest-first, a crater and a ring) |
| Far | Static Leap, Shock Rush (its own low run, neck stretched, wings swept back), Thunder Bolts (head thrown back, three thrusts, three of the mod's own bolts) |
| Repositioning | Hop L / R / Back |
| Ultras | Thunder Nova (compress, shiver, rear with the neck to the sky, the long held tremor, slam down: ring + paralysis), Shock Shield (enraged: curls into a ball and bursts out in the mod's Shock Shield), Wing Cyclone (enraged: two spins, wings flat, the neck biting round), Ceiling Drop (the Wild Assault) |

## Checks

`python tools/khezu_anims.py --check` (planted feet), `--hits` (hit fractions for `BeastKits`), `python tools/beast_range_audit.py khezu_anims <clips>`
(pass the clip names: the `HITS` table is filled only by a run), `python tools/bb_ground_fix.py m3h/khezuremaster` after every generation.
Viewing: Blockbench's timeline keeps **playing** after `a.select()` and overrides `Timeline.setTime`: call `Timeline.pause()` first, take each camera
shot twice and keep the second (sheet helper used here: pause, set time, preview, two shots). Blockbench is shared between sessions: take turns.
