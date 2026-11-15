# Barioth (M3H): the snow beast

Generator `tools/barioth_anims.py` (on `tools/beastrig.py`), moves `added/m3h/BariothMoves.java`, kit `BeastKits` (Barioth). Drawn at its original size
(`BeastScale.K` 1.0). Process: `BEAST_PLAYBOOK.md`; motion: `ANIMATION_STYLE.md`. The M3H source AI that fought with the source clips
(`BariothAttacksProcedure`, `BariWildAssaultProcedure`, `BariothFireballProcedure`, its roar's leap) stands down (`BariothMoves.OWNS_FIGHT`): the kit
is the whole fight, so every clip that plays is ours.

## Research (Monster Hunter 3U, 4U, GU, World Iceborne, Rise/Sunbreak)

A Fanged Wyvern built like a great sabre-toothed cat: white fur frosted with ice, a spined back, huge sabre fangs, a heavy tail, and ice fins grown along
its forearms that it uses like skates and blades. It lives on frozen peaks, lurks low, climbs walls, and fights from a crouch.

- **Moves.** Fang stabs, claw rakes in threes, a barrel roll along the ground (its back spines raking), a leaping pounce, a tail sweep, a body slam,
  digging its claws in and flinging the snow, spraying shards of ice, a rearing double smash that splits the ice in a line.
- **Tells.** The head drawn high and back before a stab; a fore paw raised and held before a rake; the haunches wiggling before a spring; it drops flat and
  tucks its limbs before the roll; the fins flaring before a blade sweep; it rears and shudders before the quake.
- **Body.** Weak head (the sabres), weak tail; the forearm fins armoured (they break); the spined back and legs normal.

**Brief.** *Patient, savage, ice-cold.* Body: ~19 blocks nose to tail tip but only ~2 blocks tall, four short sprawled limbs. It stalks with its head level
and only its tail tip alive, sits like a cat, washes a paw, shakes the snow off in a spray. In a fight its shoulder blades ride up over its head as it
creeps, its haunches wiggle before a spring, it hisses with its sabres bared and its fins flared.

## Source (Phase 1b)

The M3H Barioth's own clips were studied before anything was written: `bariothattack3` turned the root 738 degrees (a barrel roll), `bariothattack5` moved
the root 268 px (a charge), `bariothwildassault` 307 px with falling ice shards, `bariothattack1` 5.5 s of leaps and spins, `leap` and `run` threw the
limbs 85-118 degrees. Each of ours matches or beats that range (the full-range gate, `tools/beast_range_audit.py`). The source's ground patch, claw
slashes and shard planes (`specialfx1-5`) stay hidden (`hidden=FX`).

## Rig (`tools/rerig.py barioth`)

The source model hung the neck and head off the root, the arms off one body block, and had a two-piece tail.
- **Spine in three**: `chest` (the shoulders' cube cut at z -2; pivot z -8; carries the arms, neck, head) / `body` (the waist; now turns about z -1) /
  `lowerbody` (the hips, `pelvis=`; carries the hind legs and tail). Controls `arch bend curl` work through it.
- **Neck in two**: `neck` / `neck2` (cut at z -23; the head on `neck2`).
- **Tail in four**: `tail` / `tail_b` (z 55) / `tail2` / `tail2_b` (z 89, with the tip). Rotated cubes are never cut: they go to the piece their own pivot is in.
- **Fore limbs in 3D** (`kind='fore3'`) with a designed home stance (the paw tucked under the shoulder), as Nargacuga's. The hind feet are drawn from
  cubes rotated -90 degrees about x: `beastrig.Beast._contact` now turns every corner of a rotated paw cube about its pivot (checked against Blockbench's
  own bounds: sign -rx) and takes the middle of the sole, so the planted foot is the sole, not the cube's unrotated corner.
- Rest pose after the re-rig: 58 seam pixels of 518 400 differ (the paint is kept). Zones (`BeastParts`) cover the new bones.

## Moves (one per idea)

| Where | Moves |
|---|---|
| In front | Sabre Stab (the head rears, holds, and drives down like a pick; it levers the fangs out and shakes), Frost Claws (a fore paw held high, then three rakes: right, left backhand, a rearing double smash; the fins slash with each) |
| Flanks | Blade Spin (both fins thrown out like skate blades, a full turn on its fore paws, the head leading, the tail flying), Hip Check |
| Behind | Tail Lash (looks back, tail cocked, a wide low crack with the tip snapping last), Tail Hammer (the tail whips up and over and down behind it, the hind legs kicking) |
| Under it | Rear Crash (rears high, fins spread, falls flat: all four limbs splay, the ice cracks out), Hip Check |
| Far | Ice Pounce (haunch wiggle, a full stretch, lands with both paws and stabs: `leap`), Fang Charge (head down between the paws, sabres levelled, a low bound: `charge_run`), Ice Roll (drops flat, topples, barrel-rolls along the ground: `roll_loop`), Snow Fling (digs both paws in turn, heaves and hurls the real ground), Ice Shards (the chest swells, the head whips and spits), Frost Spike Line (rears, fins like axes, brings them down: a line of spikes) |
| Repositioning | Hop L/R, Back Hop |
| Ultras | Glacier Roll (three barrel-rolls round three corners, a slam), Pin and Maul (leaps and pins; the hind claws rake like a cat's; bites; one last sabre stab; flung off), Whiteout Pounce (enraged: it springs into a squall, is glimpsed twice upside down, comes down on its prey in a ring of ice), Permafrost Quake (enraged: it rears and roars, then three paw-slams each with a wider ring of ice pillars) |

Ice is `BlockProp.icePillar` (the same prop as Anjanath's magma, snow and a freeze instead of flame and a burn) and the ground's own blocks flung
(`BlockProp.debris`). No particle-only attacks.

## Beyond attacks

- **Idles**: calm (patient stand, look round and up at the snow, sniffing, shaking the snow off with the fins flapping, a cat's stretch, a sit, washing the
  tail, listening, a yawn that shows the sabres); fight (a crouched pant, scraping the ground, tail lash, a stalking sway, a hiss, the pre-spring haunch
  wiggle).
- **Hurt**: flinches, head toss, the sabre break, each fin shattering (the limb snatched up), the tail tip lost (it spins after the stump), a trip, stagger,
  knockdown, struggle, get up, death; limps, a heavy limp, exhaustion, bleeding; flee, rest, a sleep curled like a cat, wake, alert, enrage roar, last stand.
- **World** (`BeastReact`): shake off water, startle, a blast, a rival, its prey down, eat, drink, hot ground.
- **Movement**: walk 3.0, prowl (the stalk), trot, gallop, a 13 b/s bounding sprint, back-step, side-steps, turns, circling, wade, fall, land.

## Checks

`python tools/barioth_anims.py --check` (planted paws), `--hits` (each move's hit fraction for `BeastKits`), `python tools/beast_range_audit.py
barioth_anims` (the full-range gate), `python tools/bb_ground_fix.py m3h/bariothremaster` (nothing under the ground), then sheets and GIFs
(`tools/bb_beast.py`).
