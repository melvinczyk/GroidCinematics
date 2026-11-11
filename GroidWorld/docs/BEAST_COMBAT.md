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
