# Zinogre (Unnamed Monster): the thunder wolf

Generator `tools/zinogre_anims.py` (on `tools/beastrig.py`), moves `added/unnamed/ZinogreMoves.java`, kit `BeastKits.zinogre` (Zinogre and Stygian
Zinogre: the same model and clip file, Stygian in its own element), the Hunt theme `added/beast/theme/ZinogreTheme.java` (the charge). Drawn at 1.4
(Stygian 1.45). Process: `BEAST_PLAYBOOK.md`; motion: `ANIMATION_STYLE.md`.

## Research

**Monster Hunter (Portable 3rd, 3U, 4U, GU, World Iceborne, Rise/Sunbreak).** A Fanged Wyvern built like a great wolf, the "Thunder Wolf
Wyvern": thick fore legs with heavy paws, a horned head, a fur-covered back where it gathers thunderbugs, a heavy tail ending in a hooked,
shell-plated club. It fights on a charge it builds itself: it stops, howls and draws the thunderbugs into its back (the **charge-up**), and
supercharged its back glows, it hits harder and faster and every slam calls lightning.

- **Moves.** Paw slams (one fore paw raised high and slammed down, up to three in a row charged, marching forward), the somersault tail slam
  (it flips forward over its own head and brings the tail club down in front), the hip check, a shoulder charge, a headbutt and a bite, a
  pouncing double-paw slam, its back-hops and side-hops (it fights like a boxer), the tail spin, the back press (charged, it throws itself on
  its back), thunderbug orbs released from its back, lightning called down round its prey.
- **Tells.** The raised paw (the longer it is held, the more slams follow), the low coil before the somersault, the head swung aside before
  the shoulder charge, the howl before it charges, its back lit before the lightning.
- **Body.** Head (horns break) and fore legs weak; the back armored and, charged, its weak point (break it and the charge bursts out of it:
  it crashes down); the tail club breaks.

**Brief.** *Proud, agile, electric.* At rest it stands tall and looks at the sky, shakes like a dog, sits, howls. In a fight it circles low
with its hackles up, rakes the ground, snarls, sways like a boxer, crackles with static.

## Source (Phase 1b)

The Unnamed Monster Zinogre's own clips are few and small: `hit1` (a rear-up and smash, body 37 degrees, the root up 29 px), `hit2` (a jaw
snap only), `hit3` (a rolled shoulder dash: the root turned 77/94/77), `hit4` (a 360 turn of the root), `hit5` (one fore leg swung through
137 degrees), `roar` (the neck up 26), `walk`, `sprint`, a `sleep` that keys nothing. None is kept: every one is matched or beaten in range by
its replacement (the slots `hit1`-`hit5`, `roar`, `idle`, `walk`, `sprint`, `sleep` now hold our clips; the originals sit beside them as
`<name>_src`).

## Rig (`tools/rerig.py zinogre`)

The source hung all four legs off the root and the neck off a pivot beside the body, so no body motion reached them, and had one neck
piece and a two-piece tail.
- **Spine in three**: chest (the back block cut at z -4; pivot z -4) / waist (`bone`, on `body`) / hips (`body2`, pivot z 9). The fore legs
  and the neck ride the chest, the hind legs and the tail the hips. Controls `arch bend curl` work through it.
- **Neck in two**: `neck` / `neck2` (cut at z -20.5; the head on `neck2`).
- **Tail in four**: `tail` / `tail_b` (z 33) / `tail2` / `tail2_b` (z 62); the club's blades and hook (`decorationtail2`) ride the last piece,
  the long side fins stay on `tail2`. Rotated cubes are never cut.
- **Fore legs in 3D** (`kind='fore3'`), drawn upright: home stance with the shoulder a little back and the elbow bent so it folds backward
  (a dog's; without it the solve raised the paw by throwing the elbow forward like a horse's knee).
- Rest pose after the re-rig: 126 seam pixels of 90 000 differ (the paint is kept). The pre-rig model: `tools/refs/rig_src/zinogre.geo.json`.
- Zones (`BeastParts`) cover the new bones.

## Moves (one per idea)

| Where | Moves |
|---|---|
| In front | Bite (`hit2`), Paw Slam (`hit5`: held high, then down; the ground cracks), Horn Ram, Thunder Flip (the somersault tail slam: carried a length forward, a line of broken ground) |
| Flanks | Hip Check, Tail Spin (`hit4`: a full turn on its fore paws, the club flung flat) |
| Behind | Tail Hammer (it looks back, heaves the club over its back, hammers it down) |
| Under it | Back Press (thrown on its back, legs flailing, the ground thrown up), Ground Smash (`hit1`: rears high and crashes both paws down) |
| Far | Static Leap (`pounce`), Shoulder Charge (`hit3`, on its own `charge_run`), Lightning Orbs (`orbs`: two jump-spins the other way each, the tail club slammed to fling two thunderbug orbs to each side; they curve out and home on its prey) |
| Lightning (40 charge, supercharged or enraged) | Rising Claw (MH: rears, feints with the left claw, the right charged low and trembling, then a rising rake that tears three lines of lightning out of the ground) |
| Repositioning | Hop L/R, Back Hop |
| Ultras (supercharged or enraged) | Thunderfall Somersault, Triple Thunder Slam, Thunder Storm, Lightning Zigzag (the Wild Assault's idiom: a back-hop, four ricochets round its prey at ~35 b/s with a bolt at each corner, a high leap and a plunge in a ring of bolts) |
| Its finisher (supercharged only) | Thunderbomb (MH: a roar, a lightning dash straight through its prey with bolts falling in its wake, a skid round, a somersault onto its back high in the air and a dive-bomb back first: two rings of bolts walk out from the crater) |

Every blow is its body or a real thing: the ground's blocks (`BlockProp` debris) and the game's lightning bolts (which hurt only through
`ZinogreTheme.bolt`). The charge-up is its own clip (`charge`), played by `ZinogreTheme`.

## The charge and its aura

Charging (`charge`, `ZinogreTheme` flag 2) the aura builds over 2.5 s; supercharged (flag 1) it holds: `ZinogreAuraLayer` glows the source's
own charged veins (cut from Unnamed Monster's `zinogre_enraged.png` as `zinogre_charge.png`, full-bright and flickering) and wraps the body in
a crackling lightning shell (the charged creeper's swirl, tinted; Stygian's is red, no veins); on the server arcs jump off its head, paws and
tail club every few ticks (`Cfx.BOLT`) besides its back. Research (2026-11-15, MH Rise wiki and guides): the Claw Stomp chain, Horn Uppercut,
Headbutt, Shoulder Tackle, Lightning Orbs, Somersault Tail Slam, Rising Tail Sweep, Rising Claw (enraged), Thunderbomb (supercharged); its
fur stands on end and glows silver charged, it gets faster and its blows carry lightning.

## Beyond attacks

- **Idles**: calm (proud stand with an ear flicking, a look at the sky, sniffing, a dog's shake, a play-bow stretch, listening, a yawn, a
  sit, a howl sitting back); fight (a crouched growl with its hackles up, raking the ground, the tail club lashing, a boxer's sway, a snarl,
  a static shiver with the club raised).
- **Hurt**: flinches, head toss, the horn break (`g_break_head`), the back burst (`g_break_back`), the club cut (`g_break_tail_tip`), a trip,
  stagger, knockdown, struggle, get up, death; limps, a heavy limp, exhaustion, bleeding; flee, rest, a sleep curled like a dog (breathing,
  an ear twitch, a dreaming paddle, a resettle), wake, alert, enrage roar, last stand.
- **World** (`BeastReact`): shake off water, startle, a blast, a rival, its prey down (it howls), eat, drink, hot ground.
- **Movement**: walk 2.2, prowl, trot, gallop 8, a 13 b/s rotary gallop (`run`), back-step, side-steps, turns, circling, wade, fall, land.

## Checks

`python tools/zinogre_anims.py --check` (planted paws), `--hits` (each move's hit fraction for `BeastKits`), `python tools/beast_range_audit.py
zinogre_anims` (the full-range gate), `python tools/bb_ground_fix.py um/zinogre` (nothing under the ground), then sheets and GIFs
(`tools/bb_beast.py`).
