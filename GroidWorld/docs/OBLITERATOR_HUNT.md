# The Hunt (Obliterator, after the Dragon)

Status: built (see below). Code lives only in `compat/legendary/obliterator/` (gated by `ModList.isLoaded`). Test commands go under `/groid hunt ...`.

## Palette (sampled from Legendary Monsters 2.2.3: Annihilation Pursuer, Wandering Eye, Flameborn Guard, enderstone, Annihilation Lantern)

| Role | Colours |
|---|---|
| Shadow / body dark | `#111111` `#132e37` `#18353e` `#24433b` |
| Mid teal (stone, plates) | `#2f584e` `#427367` `#316364` |
| Acid green (trim, veins) | `#579143` `#71ac49` `#88c35a` |
| Glow (eyes, lantern, beams) | `#659b7d` `#b5e45a` `#c0f09b` `#cbfcdd` |

Endersent purple is a different faction: do not use it. New mobs reuse the Pursuer / Wandering Eye / Guard bodies and the enderstone brick look; glow layers use the Pursuer glow style.

## The Hunt (as built, 0.70.0)

The Dragon was the Obliterator's jailer. When one dies (`HuntState.open`, also seeded from the End's own `hasPreviouslyKilledDragon`) the gate has no
keeper and the Obliterator is free: from then on the Hunt runs in **every dimension**, forever, until the Obliterator is killed (`HuntState.end`, on any
`the_obliterator` death; then every hound leaves and nothing spawns again). Like Helvar's heat, but harder.

**The Mark (0-5)**, persisted, survives death, never fades with time. Shown on the action bar whenever it changes.
- **+1**: a Watcher's finished scan (3 s in sight, 30 blocks, clear line), or a **Seeker Drone's** finished scan (its 3 s beam, held to the end).
- **-1**: killing **any Wandering Eye** (ours or the Station's own) or a **Seeker Drone**.
- **0**: killing the hound hunting you (the Hunt on you is over), or being killed by it.
- The Dragon's death scene marks everyone who saw it to 3 at "Marked. You will be found." (the hound it sends off in the scene comes 40 s after it ends).

**Who comes**
| Mark | What |
|---|---|
| any | Watchers: End about one per 20 s near you (up to 3); every other world about one per 2-3 minutes (up to 1), day or night. They drift in to some 16 blocks, scan, drift off, blink out after 90 s; left 128 blocks behind they despawn. |
| 1-4 | A Seeker Drone circles you (one at a time, every 130-70 s); its scan every 20 s marks you; while it lives the hound comes and steps sooner. |
| 3+ | **One** Annihilation Pursuer (`Pursuers`), and a Sky Lance (every 70 s if none). |
| 5 | The hound is the **Hunt Alpha**: one already out is crowned where it stands. 1.35x larger, albino with red eyes (`tools/host_mobs/hunt_alpha.py`), 1.5x a plain hound's life, harm and pace, counted after the pack's buffs: life and pace are total multipliers, and each hit is scaled last (`LivingDamageEvent`, lowest priority), so a hit a plain hound lands for 60 the Alpha lands for 90. |

**The hound** (one at a time, the Soul Rider's tracking made harder): out of a rift 70-110 blocks off (36-60 if no ground), the player's light dims and a
toll sounds. Its chunk is ticketed wherever it is (a restart wakes it where it was last; lost for 30 s, another is sent). Beyond 44 blocks it **rift-steps**
18-26 blocks toward you every 4 s (each Drone second shortens it; past 160 blocks it lands 40-60 off you); within it, its own AI fights. Heard every 10 s from
its side. **Follows through every world**, the same hound with the same wounds, `max(3, 13 - 2 x Mark)` seconds after the crossing. **Bite unmakes**:
each bite takes a heart off max health (up to 5) until it is gone. **No sleeping** while it hunts you.
It **goes** (still, its own teleport clip, state 18, gone 16 ticks later) when your Mark falls to 2 or less, when it has killed you (Mark to 0), when you log
out, or when the Hunt ends. **Killed**, the Hunt on its quarry is over: the Mark is wiped to 0 and its bites come back (the Watchers can mark you again). It drops its own loot, the Eye Crystal included:
the key to the Door, where the Hunt can be ended.

The Null Eye is no longer dropped (the item stays registered so worlds keep it; using one still takes a Mark off).

## The Wisp helps (it is the ally here)

- **Warns**: new `Wisps#warn` kinds: *watcher near* (compass point, within 60 blocks), *scanned* (Mark rose), *pursuer coming* (before the rift opens), *crossing* (a Pursuer will follow you through the portal you are about to use).
- **Marks Watchers** within 34 blocks (Glowing) like it marks the Helvar hosts, so you can hunt them.
- **Veil**: ask it (or `/wisp`) to veil you: Watchers need 6 s to scan instead of 3 and cannot start a scan beyond 15 blocks. Short duration, long cooldown, Wisp must be present.
- **Reads the Mark** when asked (level, what lowers it, nearest Watcher direction).
- **Spark** also fires on a Pursuer bite that leaves you nearly dead.

## New mobs (first pass)

Watcher (Wandering Eye reuse), Annihilation Pursuer (hound clips from `tools/bb_pursuer.py`), plus:

| Mob | Role | Body |
|---|---|---|
| **Sky Lance** | Tall thin enderstone-and-green pylon; fires a slow, telegraphed beam at long range. Mark 3+ in open ground. | Flameborn Guard plates + Annihilation Lantern core |
| **Seeker Drone** | Tiny eye that tags and follows; while it lives the Pursuer finds you at any distance. Killing it is the mini-game. | Wandering Eye, scaled down, two fins |
| **Unmade Husk** (proposal) | Player-shaped silhouette in teal, mini-boss at Mark 4. | Soul Clone model, Annihilation palette |

Textures sampled from the base mod's, low contrast. Models designed in Blockbench (check `localhost:3000` first), animations reviewed there.

## Open questions

- Exact Null Eye drop rate and Eye-Seal recipe.
- Whether Mark persists through death (suggest: yes).
- One cue scene for the first Mark (no music, per rules); voice lines via `tools/gen_voice.py`.

## Commands

`/groid hunt mark <n> | watcher | pursuer | alpha | leave | lance | drone | veil | gate open|shut | end | status`. Autoshots: `-Pautoshot=hunt` (the
Lance and Drone), `-Pautoshot=huntpack` (the hound sent, its steps, crowned, beside a plain one, leaving).

Not yet: Watcher scans, a portal crossing and the Freed scene's marking checked in a real playthrough; the `/wisp veil` player command.

## Models (Sky Lance, Seeker Drone)

What the mod's end mobs share (studied from the Pursuer, Guard, Warrior, Flame Drifter, Wandering Eye, Annihilator armour, buckler and the projectile armour): **cream/bone plating**
bordered in teal-green with lime piping, **nested squares with a dark core**, Greek-key meanders, **fluted teal-green columns** (the Drifter's cannons), thin lime **wire frames** (the Drifter's
rings, the Eye's rings), black noisy under-cloth, and the Eye's slit iris. Armour and shields are mostly cream plate; the base mobs add the fluted green and the black cloth; the Eye is the
brightest lime. The first attempt flat-coloured everything and was wrong.

`python tools/host_mobs/hunt_mobs.py` writes geo, animations, textures and glow masks under `*/entity/hunt/` (needs `libs/legendarymonsters-*.jar`). **Every face is a crop of a real face** of a
source cube (`paint_hunt.py`: Drifter head, cannon, muzzle and ring; the Eye's face, shell and ring; the Guard's cloth; the Lantern), scaled nearest-neighbour: no flat or generated colour.
- **Sky Lance**: built like a Drifter cannon: cream stepped base, fluted column, cream collars, two turning wire rings, a cream head block with the Eye's iris, four fluted prongs with lantern tips and a
  lantern core; four cored shards circle the foot. Idle, charge, fire, spawn, death.
- **Seeker Drone**: the Wandering Eye exactly as the mod draws it (eye cube, shell, wire ring), made a Seeker by a cream brow plate over the lid (it lifts when scanning), a chin plate and a lantern on a short antenna. Idle, move, scan, death.
Every cream texel is eased 22% toward the mod's teal so nothing washes out.
Preview: `MOB=sky_lance|seeker_drone|rift_lurker python tools/bb_hunt.py sheet out.png rest:0 animation.<mob>.<anim>:<t>`. **Models only: no entity classes, renderers or behaviour yet.**

## Entities (built, tested in `-Pautoshot=hunt`)

`HuntMob` (base: GeckoLib body from `entity/hunt/<name>`, idle/move loops, named "act" moves, owner = the marked player), `SkyLance` (never moves; sees its quarry within 46 blocks, charges 1.8 s, aim
follows 1.2 s, then freezes and shows a green line for 0.6 s, fires: 7 magic damage along it plus Slowness II, 80 tick cool-down; sinks away when its owner is below Mark 3 or gone 15 s; 20% Null Eye),
`SeekerDrone` (flies, circles its owner 9.5 blocks off and 4 above, never attacks, runs a visible scan every 14 s; while alive `Pursuers.hasten` doubles the Pursuer clock; 30% Null Eye),
`HuntEntities` (registry, attributes, spawning: a Lance for Mark 3+ every 70 s if none, a Drone for Mark 2+ every 90 s if none), `client/HuntRenderer`. Only when GeckoLib is installed.
Wisp kinds `HUNT_LANCE`, `HUNT_DRONE`. Dev: `/groid hunt lance | drone`; `./gradlew runClient -Pautoshot=hunt` (stills of both, then the Hunt live at Mark 3).
Not yet verified in game: the Lance's hit (beam damage), the scan/charge animations in motion, Pursuer crossing a real portal, Watcher scans.
