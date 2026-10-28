# The Tremorzilla fight

Code: `compat/alexscaves/tremorzilla` (`TremorBoss` phases and scenes, `TremorAttacks` moves, `TremorSpawner`, `client/TremorBossRenderer`).
Needs Alex's Caves only; nothing depends on the angrytremorzilla addon (it was read for ideas and skins, then dropped).

## Spawn and size

Two ways in. **Natural:** Overworld, around a survival player at least `tremorzilla_spawn_distance` (5000) blocks from spawn, only where
it would rise on a **deep ocean** floor, 1 in `tremorzilla_spawn_chance` a minute; it is tagged `GroidTzSea` and plays the sea scene.
**Egg** (`TremorEgg`): a Tremorzilla egg set down by a player summons the boss: it shakes and cracks for 4 seconds, the ground
trembling, then bursts into a grown Tremorzilla facing whoever set it down, which plays the land scene (the sea scene in deep water).
Alex's Caves' own hatching (only in a nuke, into a baby) is never reached. Any other wild adult (a spawn egg, `/summon`) is crowned
the same way. `/groid tremor spawn` ignores the
biome. Size 2.0 (`tremorzilla_size`; was 3.5 as `tremorzilla_scale`, renamed in 0.92.0 so old configs take the new size). In the lore it is
Dagonzilla's brood (`docs/proposals/DAGONZILLA.md`), but nothing on screen says so: its titles are "Tremorzilla / Nuclear Titan", Ultra
"Unstable Tremorzilla / Nuclear Titan", its death "Titan Killed", and the eyes after it have no title at all (a secret).

Its tail parts (Alex's Caves' `TremorzillaPartEntity`, five) are sized by its size event and placed at its size by
`compat/titanmixin/TremorzillaPartsMixin` (Alex's Caves hangs them at its own scale, so they sat tiny and close in).

## The titan fight (`core/titan/Titans`, shared with Dagonzilla)

- **Legs**: two hitboxes of their own (drawn orange with F3+B), computed from Alex's Caves' own model and walk (hips 53 px up and 31 px
  out, legs 28x34x64 px; the swing `cos(swing*0.25+1.5)*0.4` about the hip, the lift and pull as the model has them), the cycle stretched by
  its size like the renderer's. Every footfall (and every stomp, quake slam) shakes the camera of anyone within 80 blocks, throws rubble
  (the ground's own blocks) and dust, crushes what is under the foot (45, 60 in Ultra; stomps 40) and throws what is within three foot-widths (a third of it).
- **Under it**: Alex's Caves' own attack goal is taken off the boss (it bit at random, at the air over whoever was under it); it closes in
  itself, and with the target between its feet it only stomps them (the foot on their side), quakes or sweeps its tail. The grab needs them in front of its jaws.
- **Hide**: standing, a blow to its legs or body does 5%, at most 0.25% of its health a hit; the **spines** on its back (upper half,
  from the shoulders back) are the only place it is really hurt (at most 3% a hit; half again while it charges or fires, and all through Ultra).
- **Toppling**: every leg blow strains that leg (heavy blows 2 or 3, a blast near its feet 3); at 18 the leg gives: it crashes to its
  knees (the chest slamming down ahead of it, 30), for 8 seconds or until it has lost 15% of its health; blows land in full, twice on
  the head (the front of it). It rises with a roar that throws everything off it (12), and its legs harden for 10 seconds. Strain heals
  off slowly. A scene (ash, Ultra, death) stands it up first. `/groid tremor topple` (and `/groid dagon topple`) force it.
- The grab is broken by 2.5% of its health (was 4%), since only the spines and a fall hurt it now.

## Phases (health)

| Phase | From | Look | Changes |
|---|---|---|---|
| 1 | full | Alex's Caves green | |
| 2 | under 66% | charred grey (`tremorzilla_ash`) | in the world, no cutscene: it reels, smoke and ash pour off it, the hide greys in flickers, it roars, then the atomic pulse and a chain of blasts; +20% speed, unlocks grab, breath more often |
| 3 Ultra | under 33% | red-veined (`tremorzilla_ember`, spent skin `_ember_empty` while the spines are drawn in), red beam | the Ultra scene, +35% speed, +50% damage, spines kept charged, shorter rests |
| Stagger | a rush into a wall, a grab broken by damage | frozen skin (`tremorzilla_frozen`) | frozen for 50 to 60 ticks, takes 1.5x damage |

The look rides a scoreboard team (`groid_tz_ash`, `groid_tz_ultra`, `groid_tz_stagger`): teams sync to every client.

## Scenes

Rebuilt in 0.88.0 (`TremorBeats`, server `TremorBoss`, client `client/TremorScript`). Nothing is drawn into the world: everything seen is
Alex's Caves' Tremorzilla doing it (walk, roars, spines, charge and its **real beam**, fired and aimed on cue by `TremorBeam`), plus one
motion of ours, the death, posed on its own model (`client/TremorActing`, through the renderer's model).

- **Land** (`tremor_wake`): footfalls shake the ground in the haze before it is seen; a foot comes down by the lens; it walks out of
  its dust (from 26 blocks back), the camera low, tilting up the whole height of it; it stops, looks down (its growl), roars; the spines
  light tail to head; its beam sweeps the land to its left, wide of whoever it faces.
- **Sea** (`tremor_sea`): still water; its lit spines cut the surface and come at the camera; it stands up waist-deep, the sea pouring
  off it, roars, charges, and its beam crosses the sea, the far water boiling. The water line is found above it, so it works in any
  ocean (and in AutoShot's basin).
- **Ultra** (`tremor_ultra`): the reel, smoke, the red through the grey in flickers while the spines charge red, the atomic pulse with
  Alex's Caves' own mushroom cloud, the roar, the red beam into the sky.
- **Death** (`tremor_death`): the killing blow is held off (1 health, invulnerable) so its real beam still works: it reels, roars at the
  sky, the spines sputter, a last breath chokes in its jaw, its legs tremble and buckle, and it goes over forwards and lands flat on its
  belly, its whole length on the ground (arms flung out, head on its cheek, tail laid out), with a jolt as it hits; the light runs out of it.
  The poses were designed in Blockbench (`tools/bb_tremor.py`, which loads Alex's Caves' model and checks every part rests on the ground). Then
  it dies for real (loot and kill credit from the blow).
- **The Drowned Father** (`tremor_awaken`): the frame cleared to black (no world at all), and Ben's Titans' own Dagonzilla head in it:
  its glow texture on the head alone, so only the eyes light; they crack, flicker, open (its own blink moves the lids), narrow on the
  viewer; its roar. Sets `DagonAwake`. Without Ben's Titans two plain eyes stand in (`compat/benstitans/client/DagonEyes`).
- **Meltdown**: 15 seconds after that scene (`TremorBeats.MELTDOWN`), the body lying as it fell: siren every 5 s, an action-bar count,
  the spines flickering back on faster and faster, steam and light, popping blasts, then Alex's Caves' nuclear explosion at the size of
  its own bomb (`nuclear_explosion_size_modifier`; no crater when `mobGriefing` is off).

The turn to ash at two thirds is still played in the fight, no cutscene.

## In the water (`TremorSwim`)

Water at least 7 blocks deep is its home: it swims with Alex's Caves' own swim (body laid out, tail driving; the stroke not stretched
like its steps, and the whole body pitched with its dives and climbs), steering itself instead of Alex's Caves' water pathing, which
left it wallowing at the top. Its swimming hitbox is scaled like the rest of it (Alex's Caves' swim size is a fixed one, which
`EntityDimensions.scale` ignores, so it used to shrink to 4x5 in the water).

- **Hunting** (a target within 64 blocks): back just breaking the surface, only the spines out (spray, wake, bubbles), at 1.5 / 1.75 /
  2.0 blocks a tick by phase, turning up to 14 degrees a tick; close in it goes down to whatever depth the target is at. It never climbs
  out above its cruise height after someone standing over it, so it does not bob at the surface.
- **Surge** (12 to 70 blocks out, every few seconds): a roar, then 2.8 blocks a tick straight at them, ramming (boats smashed, 24
  damage, 32 in Ultra).
- **Making for land** (nobody within 64 blocks): it looks for the nearest shore every 4 seconds (rings out to 192 blocks) and swims
  for it at full speed; in the shallows it walks up out of the water. With no shore in reach it cruises slowly on.
- Swimming it does not stomp, tail sweep or rush; swipe, grab and roar still come, and the beam only now and then (it closes in instead).
- **Never stuck** (0.121.0): every 2 s it checks how far it got; under 3 blocks while it meant to swim somewhere, it rises to the
  surface and turns 70 degrees off for 1.5 s (the other way next time), breaking what holds it. A target on the shore close by
  (within 16 blocks of its edge): it hauls itself out after them instead of grinding at the water's edge. In water too shallow to swim
  (under 7 deep) with a target near, it wades straight at them, climbing what it walks into (Alex's Caves' ground pathing cannot
  steer it through water and left it standing).

## Moves (`TremorAttacks`)

0.121.0: **one rest for all its breath.** Beam, snap, cross, rake and volley share a rest of 20 s / 15 s / 11 s by phase (plus up to
3 s): one breath, then its feet, tail and jaws until it is rested. Close in the beam and snap are weighted 1 each (the swipe, tail
and stomp 3). In the water it used to roll for a breath every tick it was free (12% / 20%), so it all but always stopped to breathe:
now only once rested. Far off with its breath resting it closes in. A test swim (`-Pautoshot=tremorswim`): 13 moves, 2 of them
breath (the dev log says each move: `[tremor] move`).

Dagonzilla (`compat/benstitans/DagonAttacks`) the same: its own beam charges at Ben's Titans' own rate (it was hurried up to three
times over), and none of our moves (all of them its beam) starts while it fires or within 18 s (Evolved 11 s) of any breath. A test
fight of each form (`-Pautoshot=dagonpace`, `[dagon]` in the log): 4 breaths in 76 s each, against one every few seconds before.

0.92.4: deadlier, and its breath hunts.

- **Its breath is aimed by us** (`TremorAttacks.breath`, through `TremorBeam`), not left to Alex's Caves' own sweep: it opens 10 blocks
  short of the target and runs after where they are going (their measured pace, 8 ticks ahead), closing 10% / 16% / 24% of the gap a
  tick by phase, the body turning with it. Charge 40 / 26 / 18 ticks, burn 70 / 90 / 110, back in 90 / 55 / 35.
- **Snap** (new, any range, swimming too): the same breath on a short charge (14 / 10 / 8) and burn (24 / 30 / 36), tracking harder; back in 70 / 45 / 30.
- **Cross** (new, phase 2 on, on land): the beam comes down 26 blocks to one side of the target and is dragged across through them
  (the line kept on them as they run) and out the other side; the ground behind it blows up 8 ticks later. Back in 160 (110 Ultra).
- It reaches for targets up to 170 blocks out (beam and snap; volley from phase 2) instead of waiting to close in, hunts players
  within 220, and its path is refreshed every 5 ticks at 1.25 / 1.45 / 1.6 speed.
- Blows hit 1x / 1.3x / 1.6x by phase (was 1x until Ultra's 1.4x). Rests 5 to 12 / 2 to 7 / 1 to 4 ticks; melee chains 40% / 60% / 75%.
- **Phase 2 (ash)**: +35% speed (was 20%), the atomic pulse every 13 to 16 s (green 17 to 21, Ultra 9 to 12) with six bolts of
  breath after it (Ultra eight), and the cross unlocked.
- Every bolt and strike from the sky (volley, rake, cross, the pulse's barrage) is a blast of its breath's own damage
  (`alexscaves:tremorzilla_beam`, armor does not stop it), no longer a plain explosion. Each is drawn as its beam coming down out
  of the sky (Alex's Caves' beam, textures and end model, green or Ultra violet, through `TremorBossRenderer.bolt` and
  `core/titan/client/TitanBolts`), marked first by a stub of the same beam on the ground; the pulse's barrage sends one up out
  of its back. The old particle columns are gone.

0.92.0: more aggressive (rests 5 to 12 ticks, 2 to 6 in Ultra; the beam back in 150/100/70 ticks by phase and weighted higher at every
range; atomic pulse every 19 to 24 s, 11 to 14 in Ultra; it hunts players within 160) and three new moves:

- **Quake** (close and mid range, on land): it rears and drives one foot down, then the other; each slam crushes what is close (26) and
  sends a ring of broken ground running out 40 blocks, two a tick; whoever is on the ground as it passes is hurt (14) and launched. Jump it.
- **Rake** (mid and far, on land): spines lit, head back, then its real beam comes down just ahead of its feet and is dragged out at
  the target and 16 blocks past, the ground blowing up along the line.
- **Volley** (phase 2 on): its beam into the sky, then 10 bolts (16 in Ultra) come down around the target, each marked first.

Older notes:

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

`./gradlew runClient -Pautoshot=tremor`: the land scene, Ultra, death, the eyes, the meltdown and the blast (frames
`run/screenshots/cine_tremor_*` and `tremor_*`). `tremorsea`: the sea scene in a 160-block basin built on the flat world.
`tremorswim`: the sea scene, then it hunts the player across the basin from pillar to pillar (frames `tremor_*`, its speed in the log).
`tremoregg`: the player sets an egg down, it hatches, the rise plays.
`tremorawaken`: straight to the death. `tremormoves`: every move off `/groid tremor move` at an iron golem. `tremorhard`: snap, beam, the ash, cross at a golem walking about.
`tremorwalk` and `tremorside` are kept for the footsteps.
