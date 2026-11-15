# Nargacuga (M3H): the silent panther wyvern

Generator `tools/nargacuga_anims.py` (on `tools/beastrig.py`), moves `added/m3h/NargacugaMoves.java`, kit `BeastKits` (Nargacuga), reactions to the
world `added/beast/BeastReact.java`. Drawn at its original size (`BeastScale.K` 1.0 since 0.255). Process: `BEAST_PLAYBOOK.md`; motion: `ANIMATION_STYLE.md`.

## Research (Monster Hunter: FU, 3U, 4U, GU, World Iceborne, Rise/Sunbreak)

A flying wyvern that moves like a panther: it hunts at night in bamboo and forest, watches with its head low and only its tail tip moving,
and fights in sudden bursts. Its forelimbs are wing-arms with blades along the forearm; its tail is long, spiked, and its main weapon.

- **Tells.** It crouches low with its tail raised before the Cutwing Barrage; it raises its head to one side before a Quick Bite (dodge away
  from that side); it snarls before the Spiked Tail Slam; it walks sideways, eyes locked, before the Furious Tail Slam; it swings its raised
  tail before a Quill Shot. Enraged, its eyes glow red and leave trails, and it chains its moves (two bites, three slashes, two slams, two sweeps).
- **Movement.** Short side hops to flank, a hop back before quills or a whip, long leaps to reposition, a low charging lunge across the
  arena; in Rise it springs onto walls and launches off them.
- **Variants.** Lucent Nargacuga fades out (invisible) and reappears somewhere else to bite or whip; Silverwind flies (not used: ours stays on
  the ground).
- **Body.** Weak head and tail tip; the wing blades deflect weak blows and break; the tail can be cut (its tail attacks shrink). Sensitive
  hearing. Turf wars with Rathalos, Rathian, Anjanath.

**Brief.** *Silent, patient, explosive.* Body: a long low cat body on four legs (the fore legs are the bladed wing-arms), a five-piece spiked
tail. Personality: it grooms, sits, stretches, listens; in a fight it sways with its eyes locked, humps its back and hisses, coils its tail.

## Rig (round 2, 0.255)

`tools/rerig.py nargacuga` (round 1: chest, a jointed tail, the head carried by the neck) and `nargacuga2` (owner, 2026-11-14: "you keep
the arms in this awkward position... never bend the body or the head"):
- **Spine in three**: chest (pivot z -12, the belly cube cut there) / body / hips (pivot z 6; the hind legs and tail ride it). Controls in
  the action rig: `arch` (+ the back humped, - hollowed), `bend` (+ curved to its right: head and tail both toward it), `curl` (a roll
  through the spine). A twist or a roll goes through the spine automatically.
- **Neck in two**: neck / neck2 (the neck cube cut at its middle; the head on neck2).
- **Fore legs in 3D** (`kind='fore3'`): the source draws them as a lizard's sprawl (upper arm sideways, paws 47 px out). A damped
  least-squares solve over five angles places the wrist under the shoulder (28 px out), the elbow high and back, and keeps the paw flat;
  controls `lf_x/y/z`, `rf_x/y/z` move the paw (out, up, forward), `_r` rolls it. Strikes are paw arcs (the elbow folds by itself); never
  spin the forearm bone (the old windmills fought the IK and looked stuck).
- Rest pose after both re-rigs: 31 seam pixels of 360 000 differ (the paint is kept).

## Moves (32, one per idea)

Round 3 (owner, 2026-11-15: "too many duplicates... nothing rivals nargawildassault"): every near-copy was cut (mirrored L/R pairs, a second bite, a
third tail lash, three quill shots...). What is left are distinct moves; the specials are built in the Wild Assault's idiom (held poses that
snap, travel across the arena, shadow passes it is only glimpsed in, legs that push off, tuck and land).

| Where | Moves |
|---|---|
| In front | Quick Bite, Cutwing Barrage (low with the tail raised, three lunging slashes), Leaping Cutwing (far back, then in), Rising Cut, Paw Swipe, Razor Flurry, Tail Stab, Spiked Tail Slam (Tail Guillotine: it leaps, turns its rear and slams), Furious Tail Slam (rage), Night Lunge |
| At range | Pounce, Shadow Dash, Tail Spike Fan, Back-hop Quills |
| Flanks and behind | Tail Whip, Tail Lash, Hind Kick, Hip Check, Tail Sweep, Shadow Backflip |
| Under it | Paw Stomp, Belly Roll, Hip Check |
| Repositioning | Side Hop L/R (the only pair: the side is the move) |
| Specials | Pin and Maul, Tail Impale, Ground Rake, Wall Leap, Spike Field |
| Ultras | Shadow Spiral (after the Wild Assault: gone, glimpsed four times mid-dash round its prey, a dive, a roll-out), Silent Ambush, Eclipse Slam, Blade Cyclone |

Spikes are M3H's own `NargacugaBulletEntity`; earth is `BlockProp` debris (the real ground's blocks). No particle-only attacks.

### What the Wild Assault does (the bar)
0-0.5 s a coiled wind-up; 0.5-1.0 s a 16-block leap, body stretched nose-up, hind legs straight back, arms reaching, jaw wide; 1.08 s it
vanishes (root scale 0) and is seen for one frame at each of four points round the arena, upside down mid-dash with a slash trail; 3.75 s
it reappears 15 blocks up, upside down, and dives; a crushing landing (head and neck down 80, hind legs folded 128, blades flared), a skid,
and a full barrel roll back upright. Its timing is pose to pose: holds, then snaps of 0.04-0.2 s.

### Legs under a moving body (rig, round 3)
`beastrig.act` solves the legs against the root: paws stay planted in the world while the body rises, lunges or rears over them (the legs
push), and past their reach they leave the ground and hang folded under the body (tucked in the air), planting where they come down. A move
never lifts the whole model on its root with the legs riding along (owner: "floating... cheap").

## Beyond attacks

- **Idles**: calm (look, sniff, groom a paw, stretch into a play bow, sit like a cat, groom the tail with its head bent right round, listen, yawn, shake
  off the rain); fight (crouch with the haunch wiggle, threat display humped side-on with its blades out, tail lash, eye-locked sway, hiss,
  tail coiled over its back). `BeastPose` picks among every idle a beast has.
- **World** (`BeastReact`): shakes off after deep water, cringes from a blast with a paw to its head, jumps aside when hurt unaware, hops off
  hot ground, threat display at another beast, drinks at the water's edge, sits over a fallen player, eats a kill.
- **Hurt**: flinches that bend away from the blow, own breaks (a blade snapping, the tail cut: it spins after the stump), a trip when a leg
  breaks at speed, a heavy limp under 15%, exhaustion under 20%, a living sleep (breathing, twitches, a dream paddle, a resettle).
- **Movement**: walk, prowl, trot, gallop, a 13 b/s bounding sprint, back-step, sidesteps, turns, circling, wade, fall, land.

## Checks

`python tools/nargacuga_anims.py --check` (planted paws), `--hits` (each move's hit fraction for BeastKits), then
`python tools/bb_ground_fix.py m3h/nargacugaremaster` (nothing under the ground: run after every generation).
