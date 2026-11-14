# The Obliterator: his scenes and the Hunt

## Obliterator cinematics: how the pieces work

Source: `com.groid.cinematics.legendary.obliterator` (optional Legendary Monsters compat).

### Posing the boss (`ObliteratorPoseModel`, `ObliteratorCineRenderer`, `ObliteratorStage.Acting`)
The Obliterator's own animations are Java `AnimationDefinition`s and cannot be edited, so a scene *acts* on top of them: the renderer
is replaced (registered after the mod's, in `LegendaryCompat`) with one whose model is a `Performance.Sink`. A script that implements
`ObliteratorStage.Acting` gets `act(...)` as the boss is posed and lays a `perform/Performance` (timeline layers keyed in scene ticks)
on the model's bones. Poses are offsets from rest, in the Java conventions (degrees, model units). The Door script does this
(`ObliteratorWakeScript.perform()`): dormant slump, eye lights, shell tears open (the eight corner cubes), arms wide, one-hand dismissal,
sweep, spread, roar (its own clip owns the body), sovereign, point.

Design poses without the game: `tools/bb_pose.py poses.json out.png` (Blockbench MCP on :3000). Hound clips: `tools/bb_pursuer.py`.

### Sound mix (`ObliteratorFx.line/at/flat`)
Every effect in these scenes goes through `ObliteratorFx` and plays at 0.62 of its written volume, 0.26 while one of its lines is
speaking. Lines are played with `ObliteratorFx.line`, which also starts the ducking. Never call `CineSound` directly from these scripts.

### The sky eye (`ObliteratorFx.eye`)
Flame tongues round a heavy slanted lid, a fibred iris and a slit pupil. It searches (snapping saccades) and periodically locks on the
camera (iris slides to the lens, pupil narrows, fire flares, rays open). `lockOverride` forces the lock while it speaks.

### The Dragon's death (`ObliteratorFreedScript`)
The Obliterator has no body here (it is at its Station): only its eye. The scout comes out over the island above the horizon
(`meet`/`scoutEnd`, 4.2 -> 2.2 blocks over the player's eyes) so the lens never looks at the ground. The hound vision is: dormant
(`hound`), its face (`face`), eyes lit (`ignite`), it stands (`wake`), the order, its stance (`hunt`), the run (`RUN`), the leap
(`LEAP`), through the portal (`GONE`). `HEAD_KNEEL/HEAD_STAND/EYE_*` place its helm and eyes for the close-up and the eye flares.

### The Dragon's death, 0.68.0
- Its eye here is `ObliteratorSkyEye` (built like Helvar's `EyeFx`: lens, sclera, veins, iris, slit; Eye-of-Ender greens), huge in the sky. The Door keeps `ObliteratorFx.eye`.
- The speaker is `???` in this scene only (`cine.groidcinematics.obliterator.unknown`); the Door names it.
- After "I see all": sky eye + beam on you (`skyLook`), the lens's own view with the scan HUD (`pov`, `weak`, `lock`, `mark`; your body is shown via `showSelf`), then the vision. In the hall a likeness of you is shown to the hound (`quarry`).
- New lines `free_scan/weak/mark/quarry` (gen_voice accepts `obliterator a,b,c`). The scout model is drawn `SCOUT_LIFT` lower so the lens centres on the eye.

## The Hunt (Obliterator, after the Dragon)

Status: built (see below). Code lives only in `compat/legendary/obliterator/` (gated by `ModList.isLoaded`). Test commands go under `/groid hunt ...`.

### Palette (sampled from Legendary Monsters 2.2.3: Annihilation Pursuer, Wandering Eye, Flameborn Guard, enderstone, Annihilation Lantern)

| Role | Colours |
|---|---|
| Shadow / body dark | `#111111` `#132e37` `#18353e` `#24433b` |
| Mid teal (stone, plates) | `#2f584e` `#427367` `#316364` |
| Acid green (trim, veins) | `#579143` `#71ac49` `#88c35a` |
| Glow (eyes, lantern, beams) | `#659b7d` `#b5e45a` `#c0f09b` `#cbfcdd` |

Endersent purple is a different faction: do not use it. New mobs reuse the Pursuer / Wandering Eye / Guard bodies and the enderstone brick look; glow layers use the Pursuer glow style.

### The Hunt (as built, 0.70.0)

The Dragon was the Obliterator's jailer. When one dies (`HuntState.open`, also seeded from the End's own `hasPreviouslyKilledDragon`) the gate has no
keeper and the Obliterator is free: from then on the Hunt runs in **every dimension**, forever, until the Obliterator is killed (`HuntState.end`, on any
`the_obliterator` death; then every hound leaves and nothing spawns again). Like Helvar's heat, but harder.

**The Mark (0-7, 0.147.0; it was 0-6)**, persisted, survives death, never fades with time. Shown as green stars above the hunger bar (`hunt/client/MarkHud`, textures from `tools/gen_mark_stars.py`; the server sends `CineNetwork.MarkState` on every change and at login), one lit per Mark, glowing once the hound is sent.
- **+1**: a Watcher's finished scan (3 s in sight, 30 blocks, clear line), or a **Seeker Drone's** finished scan (its 3 s beam, held to the end).
- **-1**: killing **any Wandering Eye** (ours or the Station's own) or a **Seeker Drone**.
- **0**: killing the hound hunting you (the Hunt on you is over), or being killed by it.
- The Dragon's death scene gives everyone who saw it **+1** at "Marked. You will be found." (0.138.0; it was straight to 3). One already at 4+ has its hound 40 s after the scene ends.

**Who comes**
| Mark | What |
|---|---|
| any | Watchers: End about one per 20 s near you (up to 3); every other world about one per 2-3 minutes (up to 1), day or night. They drift in to some 16 blocks, scan, drift off, blink out after 90 s; left 128 blocks behind they despawn. |
| 1-6 | A Seeker Drone circles you (one at a time; the next comes after the End 10-14 min (0.148.4, was 4-6; configurable: `huntDroneEndMinMinutes`, `huntDroneEndMaxMinutes`, and `huntDroneGapScale` for every world), Overworld 8-15, Twilight Forest 12-17, Nether 20, any other world 10-15: `HuntEntities.droneGap`; at Mark 3 the gap is halved: twice the drones); its scan every 20 s marks you, only while it sees you (a wall breaks the scan off); while it lives the hound comes and steps sooner. |
| 4+ | **One** Annihilation Pursuer (`Pursuers`), and a Sky Lance (every 70 s if none; it aims only while it sees you, and its shot stops at the first block). |
| 7 | The hound is the **Annihilation Alpha** (`groidcinematics:annihilation_alpha`, see below): a Pursuer one already out is replaced by it where it stands, with the same share of its life. Bring the Mark back under 7 and the Alpha gives way to a plain Pursuer the same way (`Pursuers.demote`); under 4 the hound leaves: lowering the Mark is the third way out, besides killing it or being killed. |

**The hound** (one at a time, the Soul Rider's tracking made harder): out of a rift 70-110 blocks off (36-60 if no ground), the player's light dims and a
toll sounds. Its chunk is ticketed wherever it is (a restart wakes it where it was last; lost for 30 s, another is sent). Beyond 44 blocks it **rift-steps**
18-26 blocks toward you every 5 s (3 s while a Drone tags you; past 160 blocks it lands 40-60 off you), landing under the open sky or in sight of you before any cave pocket; **stuck** (not moved 3 blocks in 8 s, 8+ blocks off) it steps to 8-16 blocks off you where it can see you (0.138.0); within it, its own AI fights. Heard every 10 s from
its side. **Follows through every world**, the same hound with the same wounds, `max(3, 13 - 2 x Mark)` seconds after the crossing. **Bite unmakes**:
each bite takes a heart off max health (up to 5) until it is gone. **No sleeping** while it hunts you.
It **goes** (still, its own teleport clip, state 18, gone 16 ticks later) when your Mark falls to 3 or less, when it has killed you (Mark to 0), when you log
out, or when the Hunt ends. **Killed**, the Hunt on its quarry is over: the Mark is wiped to 0 and its bites come back (the Watchers can mark you again). It drops its own loot, the Eye Crystal included:
the key to the Door, where the Hunt can be ended.

The Null Eye is no longer dropped (the item stays registered so worlds keep it; using one still takes a Mark off).


### The Annihilation Alpha

Its own entity (`AnnihilationAlpha`, a subclass of Legendary Monsters' Pursuer: same body, moves, sounds and loot table; in the `annihilation_team` tag),
registered in `HuntEntities`. Alphas of the old kind (a Pursuer tagged `GroidAlpha`) are replaced by one when they load.

- **Tier**: the Alpha is an **Apex** boss (tier 4: Groid Tags `bosses_tier4`, the apex attribute list, a pinned level of 415, a damage cap of 930, the
  Field Guide's boss tag, the Wisp's Apex list, its own trophy); the plain Pursuer is an **Elite** boss (tier 3: Groid Tags `bosses_tier3`, the Wisp's Elite
  list, a tier-3 trophy) that keeps the stats it had as an apex boss, at a pinned level of 300, and its damage cap of 620. Tiers live in the pack's
  datapacks (`BossRoster`); `tools/alpha_pack.py` shows where each entry sits.
- **Hardware**: 44 bone-white cubes on its head and neck (lens housings over the eyes, a brow visor, cheek plates and vents, jaw clamps, rear fins, a neck
  collar), drawn by `AlphaParts` / the `Hardware` layer of `AlphaRenderer` from the *posed* `face` and neck bones, so they ride the jaw, the laser pose
  and every attack. The cubes' definitions are Blockbench's own export; they sample two flat swatches painted into the Alpha's skin
  (`tools/host_mobs/hunt_alpha.py`, at (0,184) and (50,184)). `-Pautoshot=huntalphahead` films the head through a fight.
- **Trophy**: `groidcinematics_annihilation_alpha_trophy` (the head, with the hardware but not the collar, which is outside the head's bones).
- **Look**: 1.35x larger, albino with red eyes and a red eye glow (`tools/host_mobs/hunt_alpha.py`), on `client/AlphaModel`.
- **Stats** (0.138.0: **1x**, as a plain hound; the pack's own Alpha entries make it stronger, and its moves run at a Pursuer's pace, `HASTE` 1). Before: 1.5x a plain hound's life, harm and pace, counted after the pack's buffs. Life and pace are total multipliers, so they scale whatever the pack
  stacks on it. A Pursuer's moves are fixed numbers times Legendary Monsters' damage multiplier (they never read its attack damage), so each hit is
  scaled last (`LivingDamageEvent`, lowest priority): a hit a plain hound lands for 60 the Alpha lands for 90, absorption hearts and the server's on-hit
  Harming included (`Pursuers.onDamage`).
- **Pack entries**: everything the pack keys to the Pursuer's id is keyed to the Alpha's too, so it is buffed as a Pursuer is, before its own 1.5x:
  `python tools/alpha_pack.py <pack instance>` writes the datapack (Attribute Setter list, Auto Leveling) and `CONFIG_PATCH.txt` (potion effects, damage
  cap, tags: config, added by hand). Nothing touches the server from here.
- **Faster**: its moves run 1.5x (`AnnihilationAlpha.HASTE`): the server runs the move's ticks that much quicker and shortens its cooldowns; the client
  draws the clips at the same speed (`AlphaModel`).
- **Eye laser** (`AlphaLaser`): in sight 6 to 40 blocks off it stops, charges 1.2 s (its arms flare, a thin red line on its quarry; its 2.1 s charge sound is played at 1.8x so it ends as the charge does, and the shot sound opens at full volume as the beams do), then fires twin beams for
  1.2 s, a pulse every 0.2 s of 0.3 of a slash (`AlphaLaser.HARM`; the player's hit cooldown lets about one pulse in three land, on purpose), and the aim sweeps after its quarry the whole time (12 degrees a tick charging, 5 firing); cover stops it.
  The beams are an `AlphaBeam` entity (GeckoLib: `geo/entity/hunt/alpha_laser`, built by `tools/host_mobs/alpha_laser.py`) stretched to the length of the shot
  by `client/AlphaBeamRenderer` (after the animations: they undo a stretch put in `preRender`). `/groid hunt laser` makes it fire now.
- **Check**: `-Pautoshot=huntalpha` logs its stats against a Pursuer's (and a blow through absorption), `-Pautoshot=huntlaser` films the laser.

### The Wisp helps (it is the ally here)

- **Warns**: new `Wisps#warn` kinds: *watcher near* (compass point, within 60 blocks), *scanned* (Mark rose), *pursuer coming* (before the rift opens), *crossing* (a Pursuer will follow you through the portal you are about to use).
- **Marks Watchers** within 34 blocks (Glowing) like it marks the Helvar hosts, so you can hunt them.
- **Veil**: ask it (or `/wisp`) to veil you: Watchers need 6 s to scan instead of 3 and cannot start a scan beyond 15 blocks. Short duration, long cooldown, Wisp must be present.
- **Reads the Mark** when asked (level, what lowers it, nearest Watcher direction).
- **Spark** also fires on a Pursuer bite that leaves you nearly dead.

### New mobs (first pass)

Watcher (Wandering Eye reuse), Annihilation Pursuer (hound clips from `tools/bb_pursuer.py`), plus:

| Mob | Role | Body |
|---|---|---|
| **Sky Lance** | Tall thin enderstone-and-green pylon; fires a slow, telegraphed beam at long range. Mark 4+ in open ground. | Flameborn Guard plates + Annihilation Lantern core |
| **Seeker Drone** | Tiny eye that tags and follows; while it lives the Pursuer finds you at any distance. Killing it is the mini-game. | Wandering Eye, scaled down, two fins |
| **Unmade Husk** (proposal) | Player-shaped silhouette in teal, mini-boss at Mark 5. | Soul Clone model, Annihilation palette |

Textures sampled from the base mod's, low contrast. Models designed in Blockbench (check `localhost:3000` first), animations reviewed there.

### Open questions

- Exact Null Eye drop rate and Eye-Seal recipe.
- Whether Mark persists through death (suggest: yes).
- One cue scene for the first Mark (no music, per rules); voice lines via `tools/gen_voice.py`.

### Commands

`/groid hunt mark <n> | watcher | pursuer | alpha | leave | lance | drone | veil | gate open|shut | end | status`. Autoshots: `-Pautoshot=hunt` (the
Lance and Drone), `-Pautoshot=huntpack` (the hound sent, its steps, crowned, beside a plain one, leaving).

Not yet: Watcher scans, a portal crossing and the Freed scene's marking checked in a real playthrough; the `/wisp veil` player command.

### Models (Sky Lance, Seeker Drone)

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

### Entities (built, tested in `-Pautoshot=hunt`)

`HuntMob` (base: GeckoLib body from `entity/hunt/<name>`, idle/move loops, named "act" moves, owner = the marked player), `SkyLance` (never moves; sees its quarry within 46 blocks, charges 1.8 s, aim
follows 1.2 s, then freezes and shows a green line for 0.6 s, fires: 7 magic damage along it plus Slowness II, 80 tick cool-down; sinks away when its owner is below Mark 3 or gone 15 s; 20% Null Eye),
`SeekerDrone` (flies, circles its owner 9.5 blocks off and 4 above, never attacks, runs a visible scan every 14 s; while alive `Pursuers.hasten` doubles the Pursuer clock; 30% Null Eye),
`HuntEntities` (registry, attributes, spawning: a Lance for Mark 4+ every 70 s if none, a Drone for Mark 1-6 on its dimension's gap (halved at Mark 3) if none), `client/HuntRenderer`. Only when GeckoLib is installed.
Wisp kinds `HUNT_LANCE`, `HUNT_DRONE`. Dev: `/groid hunt lance | drone`; `./gradlew runClient -Pautoshot=hunt` (stills of both, then the Hunt live at Mark 4).
Not yet verified in game: the Lance's hit (beam damage), the scan/charge animations in motion, Pursuer crossing a real portal, Watcher scans.
