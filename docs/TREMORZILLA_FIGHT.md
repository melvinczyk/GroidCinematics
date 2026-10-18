# The Tremorzilla fight

Code: `compat/alexscaves/tremorzilla` (`TremorBoss` phases and scenes, `TremorAttacks` moves, `TremorSpawner`, `client/TremorBossRenderer`).
Needs Alex's Caves only; nothing depends on the angrytremorzilla addon (it was read for ideas and skins, then dropped).

## Spawn and size

Natural spawn: Overworld, around a survival player at least `tremorzilla_spawn_distance` (5000) blocks from spawn, only where it would
rise on a **deep ocean** floor, 1 in `tremorzilla_spawn_chance` a minute. `/groid tremor spawn` ignores the biome. Scale 3.5
(`tremorzilla_scale`; it was 5.0 until 0.86.0). It is the **Fledgling**: Dagonzilla's brood (`docs/proposals/DAGONZILLA.md`).
Its death blast ends in the `tremor_awaken` scene: black, two eyes open far off, Dagonzilla awake.

## Phases (health)

| Phase | From | Look | Changes |
|---|---|---|---|
| 1 | full | Alex's Caves green | |
| 2 | under 66% | charred grey (`tremorzilla_ash`) | in the world, no cutscene: it reels, smoke and ash pour off it, the hide greys in flickers, it roars, then the atomic pulse and a chain of blasts; +20% speed, unlocks grab, breath more often |
| 3 Ultra | under 33% | red-veined (`tremorzilla_ember`, spent skin `_ember_empty` while the spines are drawn in), red beam | the Ultra scene, +35% speed, +50% damage, spines kept charged, shorter rests |
| Stagger | a rush into a wall, a grab broken by damage | frozen skin (`tremorzilla_frozen`) | frozen for 50 to 60 ticks, takes 1.5x damage |

The look rides a scoreboard team (`groid_tz_ash`, `groid_tz_ultra`, `groid_tz_stagger`): teams sync to every client.

## Scenes

Only two cutscenes (`TremorBeats`, `client/TremorScript`):

- **It Rises** (`tremor_wake`): the ground shakes, cracks open in green light, its spines break the surface and it climbs out of
  the earth (the renderer sinks the model by what is left to climb), roars, lights its spines tail to head and throws its breath
  level across the land; the horizon goes up in a mushroom cloud.
- **Ultra** (`tremor_ultra`): bowed and steaming, red cracks through the grey, the light gathering in its chest, a nuclear pulse
  dome, then red: the roar and a red breath into the sky.

Death has no cutscene: held standing, it roars, the core runs away (light, steam, Alex's Caves' siren, popping blasts) and after
130 ticks it goes up in Alex's Caves' own nuclear explosion (size 1; no crater when `mobGriefing` is off) and a chain of 14 blasts.
It stays killable: Immortality is refused and nothing here makes it invulnerable outside scenes and the ash turn.

## Moves (`TremorAttacks`)

Relentless: with no target it picks the nearest player within 120 blocks; a move is chosen the moment the last one's short rest ends
(10 to 24 ticks, 4 to 12 in Ultra; melee moves chain 40% of the time, 60% in Ultra). Each big move is telegraphed. Moves are picked by
weight among what is off cooldown, by distance from its body edge: under 12 blocks swipe/tail/stomp/grab/breath (a swipe is the fallback,
so it never idles at its feet), 12 to 40 rush/breath/roar, beyond that breath/rush. Hitting it makes the attacker its target and the
next move comes within a few ticks (reprisal, once per 2 s). It carries its own boss stats (+30% speed, knockback immune).

- **Swipe** (close): a quick claw swipe at everything in front of it.

- **Tail sweep / stomp** (close): Alex's Caves' tail and stomp animations, then a ring that hurts and throws. A stomp hits only what is on the ground (jump it).
- **Charging rush** (mid range, on land): roaring wind-up, then a straight run that hurts and throws everything and tears blocks. Into a wall it staggers.
- **Grab** (phase 2+, close): the bite animation snatches a player into its jaws; the spines charge for 40 ticks; point-blank blast (100 damage, the real beam fires on them). Hurt it for 4% of its max health in that time and it lets go and staggers.
- **Beam sweep** (any range; rarer in phase 1): 40 ticks of charge and roar, then Alex's Caves' own beam, which sweeps around the target.
  It ignores armor: `alexscaves:tremorzilla_beam` is in `minecraft:bypasses_armor` (our data tag), and the grab's blast uses the same damage type.
- **Roar** (any phase, within 40 blocks): rears and roars; everything near is blown back, anyone in front slowed and darkened. No damage.
- **Atomic pulse** (existing): radiation ring, stronger in Ultra, with the sky barrage.

## Skins

`ash`, `ember`, `ember_empty`, `ember_glow`, `frozen` are from the angrytremorzilla addon by **ghari** (MCreator); the beam and the
ash glow are our recolours of the earlier violet set. Credit them wherever the pack lists credits.

## Autoshot

`./gradlew runClient -Pautoshot=tremor`: summoned on the ground and filmed rising as a viewer, then the camera goes spectator and
plays each move straight off `/groid tremor move <tail|stomp|rush|grab|beam|roar>` at an iron golem it cannot hurt, from spots
that follow it; the ash turn, the Ultra scene, Ultra moves, the death blast. Frames `run/screenshots/tremor_*`.
`tremorwalk` and `tremorside` are kept for the footsteps.
