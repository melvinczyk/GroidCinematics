# The Mech Monstrosity

Ported from MechMonstrosity 1.19.2 Beta 0.2.1 by bbsdbz / Judica (MCreator, with permission; `docs/notices/NOTICE-mechmonstrosity.txt`) into `added/mechmonstrosity`,
a memory trial boss: never spawned by the world. `/groid mechmonstrosity summon|cleanup|attack <name>`; `-Pautoshot=portedmech` films it
(`MECH_ATTACKS=laser,gatling,... ./gradlew runClient -Pautoshot=portedmech` one frame set per attack; `MECH_FIGHT=1` lets it fight a decoy villager unaided).

## What changed from the original

* **Brain** (`combat/MechDirector`): the original picked one attack every 6 s from a queue of four (`MBMODE`) and never walked. The director starts a move when the last one
  ended and a short beat has passed (44 ticks at full health, 24 below a third), never twice running, picks by range and weight, and walks to a far target. The old attacks
  (`A01..A17`) are wrapped as `LegacyAttack`s with a length and range. The boss targets the nearest player (and a mob tagged `mechtarget`, for the test).
* **Animation driver** (`combat/MechAnimBridge`, `MechMonstrosityEntity#playAnim`): the original chose its animation on the client every frame from two attributes
  and replayed or cut it. The server now watches those attributes and tells the clients once (`ANIM_NAME`/`ANIM_SEQ`); one GeckoLib controller plays it and falls
  back to `idle` or `walk` (by speed).
* **Animations** (`tools/gen_mech_anims.py`): the original keyframes (8,000 per channel, bounce and elastic eases) are resampled and simplified into smooth 20 Hz curves
  (1.4 MB to 0.5 MB); new `idle`, `walk` and the attacks below are written in code. `tools/data/mech_original.animation.json.gz` is the mod's own file.
  GeckoLib turns rotation x and y the other way from Blockbench's preview: the generator negates them for the new animations and `tools/bb_mech.py` (the viewer) negates them on load.
* **Model**: two gatling guns (`gun1`, `gun2`, with spinning barrels `gunN_rot` and a muzzle marker `gunN_tip`) on the forearms, drawn by `tools/gen_mech_fx.py` into spare rows
  under `mechbehemoth.png` and its glow layer (176 to 240 px high). They are scaled to nothing in every animation but `gatling`.

## The new attacks (real entities, in `fx/`, drawn in `client/fx/`)

| Attack | What it does |
|---|---|
| `laser` (`laser`/`laserR` animations) | Eye cannon charges (a flare swells), locks on, fires `MechBeamEntity`: a huge blue beam (2 blocks radius, 72 long, stops at blocks) that sweeps about 96 degrees in 3 s, burns what it crosses. |
| `gatling` | The guns unfold and spin up, then `MechBulletEntity` rounds (tracer, 2.8 blocks/tick, led, tracked) from both muzzles, 10 a second for 3.3 s. |
| `tesla` | Antennas open, `MechArcEntity` lightning jumps between their tips, arcs into everyone within 20 blocks and chains to whoever stands near them; ground strikes are marked by a closing ring (`MechWaveEntity`), then a bolt from the sky and a blast ring. |
| `salvo` | Back rods swing up as launch tubes and fire 11 homing missiles (the boss's own MBA-03; homing in `MBA03Entity#tick`). |
| `emp` | Crouch, overload (arcs to the chest, a ring closing on its feet), then two expanding rings along the ground that hurt, throw back and slow; jump them. |

The beam, bolts, rings and tracers are drawn additive and full-bright from textures drawn by `tools/gen_mech_fx.py` (`textures/mechmonstrosity/fx/`, premultiplied so
nothing clear adds light). Damage is reset to land through invulnerability frames (`MechFx#hurt`).

## Not ported / differences

Creative tab, spawn eggs and the MBA-03 hand weapon. The original's "ignore armour" hits are plain mob attacks (1.20 damage types cannot be set per hit).
