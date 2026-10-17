# The Tremorzilla fight

Code: `compat/alexscaves/tremorzilla` (`TremorBoss` phases and scenes, `TremorAttacks` moves, `TremorSpawner`, `client/TremorBossRenderer`).
Needs Alex's Caves only; nothing depends on the angrytremorzilla addon (it was read for ideas and skins, then dropped).

## Spawn and size

Natural spawn: Overworld, around a survival player at least `tremorzilla_spawn_distance` (5000) blocks from spawn, only where it would
rise on a **deep ocean** floor, 1 in `tremorzilla_spawn_chance` a minute. `/groid tremor spawn` ignores the biome. Scale 5.0
(`tremorzilla_scale`).

## Phases (health)

| Phase | From | Look | Changes |
|---|---|---|---|
| 1 | full | Alex's Caves green | |
| 2 | under 66% | charred grey (`tremorzilla_ash`) | roar, atomic pulse and a chain of blasts, +20% speed, unlocks grab and beam sweep |
| 3 Ultra | under 33% | red-veined (`tremorzilla_ember`, spent skin `_ember_empty` while the spines are drawn in), red beam | the Ultra scene, +35% speed, +50% damage, shorter rests, faster charges |
| Stagger | a rush into a wall, a grab broken by damage | frozen skin (`tremorzilla_frozen`) | frozen for 50 to 60 ticks, takes 1.5x damage |

The look rides a scoreboard team (`groid_tz_ash`, `groid_tz_ultra`, `groid_tz_stagger`): teams sync to every client. Death: held
standing, the Kaiju Falls scene, then a chain of 14 blasts with the meltdown. It stays killable: Immortality is refused and nothing
here makes it invulnerable outside scenes.

**Meltdown (no death scene):** it is held standing, not falling, for 300 ticks (15 s) after it dies: the spines charge to white-hot, the real beam
fires straight up for the last 150 ticks, sirens and a countdown on the action bar (everyone within 300 blocks). Then `TremorAttacks.meltdownBlast`:
the atomic blast at 200 blocks and double damage (cover blocks still soak it), the ground blown out, a chain of 24 blasts. The Kaiju Falls scene
(`tremor_fall`) is no longer played on death.

## The hide and the weak spots (`TremorAttacks.onHurt`)

No free melee. Anywhere on the body a blow gets through at **20%** (`ARMOR`). Only two places take full damage, and only while
they are open:

- **Glowing dorsal spines**: the spines light **tail to head** (the charge value); only the lit part counts. The tail is low
  and reachable, the neck is not. Where a blow lands: a projectile's own position, or the first point of its box a melee
  attacker's aim crosses.
- **Belly core**: open only while it is discharging or staggered.

Discharge (after an atomic blast) and stagger: spines and core take full damage (x1.5 in stagger), the rest of the hide 50%.
Everything else (voids, `/kill`) bypasses. Immortality is still refused; nothing makes it invincible outside scenes.

## Moves (`TremorAttacks`)

Relentless: with no target it picks the nearest player within 120 blocks; a move is chosen the moment the last one's short rest ends
(24 to 45 ticks, 12 to 26 in Ultra). Each big move is telegraphed.

- **Atomic charge** (any range to 110, any phase; the first one 12 s in, then 30/24/19 s apart): it plants itself and roars; the
  spines light tail to head over 100 / 90 / 80 ticks, with coloured motes on every lit one. **Lit spines hit for 3% of its
  health break it**: the charge goes out, it staggers 70 ticks. **Ignored**, it lets go: a radiation blast out of the core
  (110, Ultra 150, falling to half at 110 blocks, Irradiated). **Solid blocks between it and you absorb it**, harder blocks
  more (cost 0.5 + 0.4 x blast resistance, cap 15, 12 blocks' worth stops it); the first block of each ray is blasted away.
  Then 45 ticks of discharge, open.
- **Tail whip** (close): Alex's Caves' tail animation and a ring that hurts and throws; phase 2+ the whip comes back the other way.
- **Stomp** (close): the stomp animation and a ring, grounded targets only (jump it). Phase 2+ shock waves (2, Ultra 3) roll out
  behind it for 70 blocks; they only hurt what is on the ground in their band.
- **Charging rush** (mid range, on land): roaring wind-up, then a straight run that hurts and throws everything and tears
  blocks. Unchanged. Into a wall it staggers.
- **Grab** (phase 2+, close): the bite animation snatches a player into its jaws; the spines charge for 40 ticks (open as they
  light); point-blank blast (100 damage, the real beam fires on them). Hurt it for 4% of its max health in that time and it lets go and staggers.
- **Beam sweep** (phase 2+, far): 40 ticks of charge and roar, then Alex's Caves' own beam, which sweeps around the target.
- **Radiation rain** (phase 2+, mid to far): it roars at the sky and marked bolts of its breath (8, Ultra 12) come down where you
  are heading, each marked 24 ticks before.

Dev: `/groid tremor move <tail|stomp|rush|grab|beam|atomic|barrage>`.

## Skins

`ash`, `ember`, `ember_empty`, `ember_glow`, `frozen` are from the angrytremorzilla addon by **ghari** (MCreator); the beam and the
ash glow are our recolours of the earlier violet set. Credit them wherever the pack lists credits.

## Scenes (`TremorScript`, `TremorBeats`)

Each phase change is a scene that shows the transformation. Skins crossfade on the client (`TremorMorph`: the old skin, the new
one drawn over it at the scene's progress, the glow dying and coming up with it); the look itself changes for good on the server
at the turn.

- **The Kaiju Rises** (`tremor_wake`): green storm, lightning into the spot, the reveal, the roar, breath thrown into the sky.
- **Ash** (`tremor_ash`, under 66%): a slow wide look at it, the spines charging; round it low as the green skin cracks (rock
  off the chest, smoke, lightning); right in on the chest as the grey comes up through it; white flash, hard cut to the ground
  and a low hero angle up its length as the spines let go and it roars; then its own beam into the sky, ash-white; ash coming
  down, pull out wide. Then a ring blast and its chain of blasts.
- **Ultra** (`tremor_ultra`, under 33%): ash to red-veined, the crossfade stuttering as the old skin fights back, flash, roar,
  breath into the sky, the title.
- **The Kaiju Falls** (`tremor_fall`): it staggers, the last roar, the breath sputters, the red-veined skin drains to frozen as
  the core runs away, then the meltdown.

**The breath in every scene is the real one**: Alex's Caves' own roar and beam-firing sequence (`TremorBoss.sky`), its end pushed
straight up, the beam timer held to the scene, no block breaking (the beam's break length is 0 and mob griefing is switched off
for the breath, then put back) and no hurt. Colour by phase: green beam and glow, ash-white (`tremorzilla_ash_beam_*`, ours,
from the green), ember red.

No music in any of them. Test: `./gradlew runClient -Pautoshot=tremor` (all four, frames in `run/screenshots/cine_tremor_*`),
`-Pautoshot=tremormoves|tremorwalk|tremorside|tremorfight|tremoratomic` for the moves, the gait and the charge cycle. Dev commands:
`/groid tremor spawn|wake|ultra|death|hp <percent>|move <tail|stomp|rush|grab|beam|atomic|barrage>|walkto <x> <z>`.
