# Ported beasts: bodies and fight goal (M3H, Unnamed Monster)

Code: `added/beast/` (`BeastBody`, `BeastEngageGoal`). Test: `./gradlew runClient -Pautoshot=m3hall` / `umall`
(`-Pm3honly=<mob>`, `-Pm3htimeout=<ticks>`). The log gives each move, the pace, and the player's distance from the
beast's middle against "jaws at" (where the goal stops it).

## What was wrong (0.195.0)
- **Box against body.** The Unnamed beasts are 1.9-2.3 wide boxes on 9-17 block models (Anjanath's jaws are 8.7 blocks
  out); the M3H boxes stop short of their heads. The vanilla and M3H melee goals walked in to a reach measured from the
  middle, which is inside the neck. M3H beasts neither push nor are pushed, so a player could stand in them.
- **Idling with a target.** Vanilla's melee goal only starts and keeps going while the pathfinder returns a whole path;
  big beasts' paths often fail, and they stood still with a target.
- **Never aggro'd.** Most Unnamed beasts (and Rhenokaika) only had `HurtByTargetGoal`.
- **Head attacks centred on the middle.** Unnamed bites, head slams, rams and charges hit a box around the middle,
  missing anyone at the jaws.
- **Hits with no animation.** Unnamed beasts' vanilla bite dealt damage with no animation, between skills.
- M3H animation controllers had 0-tick transitions (snapping between idle, walk and attacks).

## What it does now
- `BeastBody`: per beast, measured from the geo models times the renderer scale: `front` (jaws), `back` (tail),
  `radius` (trunk), and a fight style. `separate` eases anyone in the trunk (a capsule along the spine) out sideways,
  without moving the beast or changing its box. `head()` places head attacks out along its facing.
- `BeastEngageGoal` (M3H through `M3hMeleeGoal`): runs for as long as the target is alive. It steers straight in when it
  has no path and hops when stuck, stops with the target at its jaws, turns at a rate its length allows, and backs off
  if the target gets in under its head. After each move it recovers by its style: STALKER (Barioth, Nargacuga, Great
  Girros, Zinogres) paces sideways, CHARGER (Bulldrome, Bullfango, Tetsucabra, Uragaan, Barroths) backs off for a
  run-up, SWEEPER (Plesioth, Rhenokaika, Zamtrios, Great Jagras, Jyuratodus) side-steps, BRUTE (Arzuros, Basarios,
  Anjanath, Rathalos) squares up. Unnamed beasts don't swing; their skills are their attacks.
- `front` never goes past what a beast's skills check (Anjanath: 7, its procedure tests 8 from the middle).
- M3H hits are left as they were: they land where the target stood when the move began, a telegraph to step out of.

## Measured (45 s each, player standing still)
Unnamed: 9-24 moves a minute, every one at the jaws. M3H: 12-16 a minute (Plesioth 8, out of deep water).
Bulldrome and Popo are unchanged. Not checked: animation keyframes in Blockbench, fights with a moving player.

## Hit zones, weak and armored points (0.197.0)
`BeastParts` gives each beast Forge parts (like the Ender Dragon, or Tremorzilla's legs and tail) on its own model's
bones: head, neck, body, hips, legs, wings, fins, tail. `BeastRig` reads the geo and animation files and poses the
bones on the server with GeckoLib's own maths. During a move the zones follow the swinging tail or lowered head; otherwise
they follow walk or idle. The beast's own box no longer takes hits: the crosshair and arrows find the zones.
- WEAK x1.5 (crit sparks), ARMORED x0.45 (a clank and sparks), the rest x1. The layout is in `BeastParts` (Monster
  Hunter's weak points where the model has the bone: heads, Barroth forelegs, Uragaan and Basarios legs, Tetsucabra
  tail; armor on Tetsucabra tusks, Uragaan chin and back, Barroth head, Basarios back and wings, Zamtrios ice).
- Breakable zones break after taking a share of the beast's health: it flinches 1.5 s, armor there is gone for good,
  and it is enraged for 30 s. It is also enraged for good under 40% health. Enraged: half the recovery between moves,
  15% faster, attack clocks a third quicker (Unnamed) or half again as fast (M3H).
- Struck from behind, it wheels round fast for a second.
- Test: `-Pautoshot=m3hall|umall -Pm3hboxes` draws the zones in first person; the log prints each zone's place and
  what a 10-damage strike on each one deals.

## Contact (0.197.0)
In reach, a beast keeps leaning in at a walk instead of parking at its jaws, and its snout shoves the target. A body
pushed into the trunk pushes back a little (a Bullfango a lot, an Uragaan barely). M3H shadows are the trunk's width.

## Faster, attribute-scaled, mouth-fired (0.198.0)
- **Damage** is the beast's `ATTACK_DAMAGE` attribute times the move's share (`BeastDamage.Move`); no hit carries a flat number. The nine main M3H
  beasts had that attribute at 0.0 (their flat hits ignored it): now 8-12 on their entities. The wild-assault hitbox entity and Uragaan's roll hit
  resolve their beast through `BeastDamage.owner`. `BREATH` is a per-hit share (0.25), hit every 5 ticks per victim.
- **Pace**: `TEMPO` 1.3 -> 1.7 in both `M3hCombat` and `UmCombat` (animation speed, delayed hits and freezes all derive from it, so hits stay on
  their frames). Unnamed gap between moves 15 -> 5-11 by beast (`UmCombat.gap`); M3H recovery after a move: stalkers 6-13 ticks (was 18-33),
  chargers 9-13 (was 12-17), sweepers 5 (was 10); swing cooldown 20 -> 12.
- **Anjanath breath** (`BeastBreath`): leaves the posed head zone, aimed along its facing tilted to the target's chest, a 12-block cone;
  flames and hits are the same cone, so a victim is hit where the flames are. Other fire/spit moves can call `BeastBreath.tick`.
- Not done: per-attack windup keyframe edits in Blockbench, new attack repertoires, per-beast tempo (TEMPO is one constant per family).
  Not played in game: check `-Pautoshot=umall -Pm3honly=<mob>`.

## Extra moves and walking up (0.198.0)
- `BeastKit` (engine) + `BeastKits` (the 18 kits, 2-3 moves each, chosen by what the beast lacked): dash, leap, ground ring, tail sweep, volley,
  breath cone, eruption line, delayed strikes, combo. Each plays an existing clip of the beast, impact at the clip's own limb-speed peak, damage =
  attack attribute x `BeastDamage.Move` share. Victims: players and the beast's target only (never the Wisp or a tornado). Dev log: lines
  `[beastkit]` in the autoshot runs (`-Pautoshot=m3hall -Pm3honly=<mob>`). Seen firing: Barioth (all 3), Arzuros (all 3). Not yet seen: the rest.
- **Stalling fixed**: `BeastBody.standoff` is now the trunk's edge (radius + 0.35), not the jaws, and the goal no longer leans in then backs off
  in reach (it paced 3-5 blocks out with its walk animation on). It walks up like any mob, then stands and fights.
- **Like real mobs (0.198.0)**: the nine M3H beasts' boxes were the originals' (Arzuros 5 wide on a 2.8 body), so the box edge, where they
  stopped, pushed and hit, was far off the model. Widths are now the trunk (`BeastBody` radius x2, `M3hEntities`), vanilla pushing is back on
  (`isPushable`, no `doPush`/`pushEntities` overrides), and an M3H beast's contact blows (`BITE CLAW SLAM GRAB COMBO TAIL CHARGE`) only land
  within a swing of its trunk (`BeastDamage.reaches`); kit moves test their own geometry (`hurtDirect`). Slam kit moves land on the player's spot.
- **Back to 1.0 (0.255.0, owner: too much for now)**: `BeastScale.K` is 1.0; boxes back to their originals, the measured gait speeds divided by 1.75.
- **Huge (0.198.0)**: every ported beast is `BeastScale.K` (1.75x) the original: renderer scale and shadow, entity boxes (and the wild-assault
  hitboxes), `BeastBody` profiles, `BeastParts` zones, kit move reach/areas (dashes 1.3x faster), the reach gate's swing, Unnamed skill reach
  clocks, Anjanath's breath. One constant, `beast/BeastScale.java`. The originals' own fixed-size procedure effects (some Unnamed skills' radii) are
  not scaled.
- **No custom pushing, no centre spray (0.198.0)**: `BeastBody.separate` is off (it shoved the player ahead of a beast that walks up to touch,
  so it chased forever and never attacked: Anjanath stayed 12.6 blocks off for 700 ticks). Kit telegraphs no longer spray the move's particles at the
  beast's middle (looked like the ground breaking under it); a dash marks its lane ahead and trails dust behind, a ring starts out from the middle.

## Feet, bodies, aggression (0.199.0)
- **Legs move with the body** (`BeastGait`): each walk/run clip's own ground speed is measured (the planted foot's speed, `tools/beast_gait.py`
  numbers in the table); the "movement" controller picks idle / walk / trot / run / strafe / back-step / turn-in-place from how the body really moves
  against its facing, and plays it at body speed over clip speed, integrated per tick (`BeastGait.Controller`: GeckoLib's speed handler rescaled the
  whole elapsed time and jerked the pose). Its last position is its own: Minecraft sets `xo` to the current position just before each entity's tick.
  Chase speed is per beast (blocks/s): the M3H ones chased at 9-21 b/s before.
- **No sliding**: no strafing on forward clips, no back-pedalling, no lurch, dashes run on the run clip, a player cannot shove a beast (`isPushable`
  false on the big ones), turning on the spot steps.
- **30 generated clips each** (`tools/gen_beast_anims.py`, view: `tools/bb_beast.py`): attacks (rakes L/R, low bite, headbutt, hind kicks L/R, tail
  whips L/R, hip checks L/R, stomp, rear slam, spin, pounce, sidesteps L/R), locomotion (trot, strafe L/R, back, turn L/R), idles (look, sniff,
  shake; in a fight breathe, paw, lash), alert (on a new target) and flinch (a part broken). Catmull-Rom keys (no stop at each key), head and tail
  lag. Each attack has a kit move (`BeastKits.brawl`), with chains.
- **Aggression**: pace a quarter of 0.198's, 92% pick chance, free at 78% of a clip (the next blends over), no recovery stand, stalkers and sweepers
  circle in reach. Measured: Anjanath 38-42 moves a minute (was 18), Zinogre 55.
- **Contact**: the goal stops with the target in under its head, within its close moves' reach (`BeastKit.engage`); close blows fitted to the part
  that strikes. The trunk and every hit zone are solid to the player (`BeastSolidClient`), a zone swinging through a player hits and throws them
  (`BeastContact`). Under the body: body moves only (x4), rings hit their middle, spins hit the centre, and a body move throws the player clear out the
  side, slowed 1.5 s. All throws set motion (players wear 100% knockback resistance, which only damps vanilla `knockback()`).
- **Numbers**: M3H on the pack scale (650-1150 health, 16-26 attack). Animation requests are held 3 ticks on the server (`BeastAnimSync`).
- Test: `-Pautoshot=umall|m3hall -Pm3honly=<mob> [-Pm3hunder]` (drops the player under the beast every 5 s and logs time inside the trunk; the
  state line shows the client's gait; a frame every 2.5 s of how it moves).
