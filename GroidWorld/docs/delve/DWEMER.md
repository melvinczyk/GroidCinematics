# The Dwemer Ruin's constructs

Our own mobs for the Dwemer Ruin, built on the Mebahel automatons (their models with parts added, their textures' painted faces, their
animations plus ours). Code: `memory/delve/dwemer/` (`Construct` is the shared brain; one class per mob; `DwemerConstructs` registers them,
`client/ConstructRenderer` draws them). Art: `assets/groidcinematics/{geo,animations,textures/entity}/delve/<id>`, made with
`tools/dwemer_models.py`, `tools/dwemer_paint.py`, `tools/dwemer_anims.py` and `tools/bb_dwemer.py` by the rules in `docs/MOB_ART.md`.

## How a construct fights

`Construct` keeps a table of moves (`move(name, anim, length, cooldown, min, max, weight, roots, when, work, next)`). Every 4-11 ticks the
brain first calls `react()` (answers to what the player is doing: drawing a bow, a projectile in flight), then picks a ready move by weight
whose range and condition fit, else walks (`approach`). A move runs its work each tick, can chain into another (`next`), and plays its
animation through the synced `ACTION`/`SERIAL` pair so the client restarts it even when the same move repeats. Attacks aim where the target
will be (`lead`), turn at a limited rate (`turnTowards`), and land on the tick the animation strikes. Constructs alert each other when hit.

## The mobs

| Id | Role | Health | Moves |
|---|---|---|---|
| `sphere_prime` | miniboss | 220, armor 10 | slash, double slash, shield bash, volley (leads its arrows), ram (rolls as a ball; a wall staggers it), blade whirl, vent, overdrive; **guards** when you draw a bow or shoot: frontal damage cut; a heavy blow (9+) breaks the guard into a stagger (1.4x damage taken) |
| `spider_queen` | miniboss | 240 | bite, double bite, pounce (leads the landing), birth (Dwarven Spiders, at most 5), weld (mends a worker or herself), crown pulse (buffs workers), forge drop (fire), rear slam, skitter back |
| `steam_ballista` | miniboss | 190 | anchors to fire; aim (the sight drifts onto you, turning at most 5° a tick) then fire (a pinning bolt: slowness, pierce) and reload; scatter, sweep, kick; 3 hits in 2 s while anchored make it vent; keeps 8-18 blocks away |
| `arbiter` | miniboss | 260 | lance thrusts left and right (re-aim, often chain), lance charge (locked direction; a wall stuns it), steam breath (weakness), smash, whirl, vent fog (invisible, blinds you), overpressure (deal 16 in the window to stun it, else it bursts); stunned takes 1.5x |
| `brass_roller` | enemy (defender) | 16 / 56 / 124 by size | ram, bounce, spin (size 2+); with a Ballista or Sphere Prime near it rolls between you and the shooter and **becomes a wall**: plants its feet, swings its wheels forward, frontal projectiles do 5%, melee half; shoves; a big one splits into two smaller ones |

Render scale: Ballista 1.3, Arbiter 0.68, Roller 0.35 + 0.3 x size (the geo is never scaled: docs/MOB_ART.md).

## In the Delve

- Minibosses (`tools/make_encounters.py`): `dwemer_sphere_prime`, `dwemer_spider_queen`, `dwemer_steam_ballista`, `dwemer_arbiter`, with a light
  kit on top (`every=160`) so their own fights lead. With the Automaton and the Spider Guardian the Ruin has six.
- The Brass Roller is a Ruin family (`themes.json`, role defender, cost 2).

## Animations

Each mob has its base Mebahel animations plus ours (`tools/dwemer_anims.py`): Roller 14, Sphere Prime 22, Spider Queen 16, Ballista 18,
Arbiter 20. The Spider Guardian's own `attack` names bones its model lacks (Mebahel's file); harmless.

## Not done

The cut regular enemies (gyro copter with a laser, hound, sentry, bellows, arc walker) were rejected as too plain. Redo them one at a time,
kit-bashed from the Mebahel parts, by docs/MOB_ART.md. Done in wave 3 (docs/delve/KIN.md): the bellows (Dwarven Bellows) and the arc walker
(Arc Spider, two to a line), with the Coffer Mimic, Crucible Guardian and Pressure Junction; the gyro copter, hound and sentry remain.
