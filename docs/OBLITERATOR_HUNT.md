# The Hunt (Obliterator, after the Dragon)

Status: design, nothing built. Code lives only in `compat/legendary/obliterator/` (gated by `ModList.isLoaded`). Test commands go under `/groid boss hunt ...`.

## Palette (sampled from Legendary Monsters 2.2.3: Annihilation Pursuer, Wandering Eye, Flameborn Guard, enderstone, Annihilation Lantern)

| Role | Colours |
|---|---|
| Shadow / body dark | `#111111` `#132e37` `#18353e` `#24433b` |
| Mid teal (stone, plates) | `#2f584e` `#427367` `#316364` |
| Acid green (trim, veins) | `#579143` `#71ac49` `#88c35a` |
| Glow (eyes, lantern, beams) | `#659b7d` `#b5e45a` `#c0f09b` `#cbfcdd` |

Endersent purple is a different faction: do not use it. New mobs reuse the Pursuer / Wandering Eye / Guard bodies and the enderstone brick look; glow layers use the Pursuer glow style.

## Loop: Watch, Mark, Pursue, Break

1. **Watcher** (the Wandering Eye, plus a few new variants). Drifts in the End; rare in the Nether and the Overworld (night / high altitude only). Never attacks.
   - Sees a player from **at most 30 blocks**, with line of sight.
   - **Scan takes 3 seconds** of unbroken sight; green ring HUD and a rising tone. Break line of sight, kill it, or go invisible and it cancels.
   - A finished scan adds one **Mark** (0 to 5).
2. **Mark** only goes down through the **Null Eye** (below). It does not decay with time, sleep or distance.
3. **Annihilation Pursuer** arrives through a rift 40-60 blocks off and tracks the marked player.
   - It **follows through dimensions**: when the player changes dimension (portal, End gateway, command) a Pursuer arrives in the new one a short while after, from a rift; the time is shorter at higher Mark.
   - Pounce and cold bite as the Soul Hound, with a green unmake bite that shaves max health for a while.
   - Mark 1-2: one Pursuer. Mark 3-4: two, plus an Eye trailing overhead. Mark 5: the **Hunt Alpha**, a larger Pursuer; killing it ends the Hunt and sets Mark to 0.
4. **Null Eye** (the only way to lower Mark): dropped by a Watcher (small chance, better at higher Mark). Used at an Eye-Seal (craftable from enderstone bricks + the Null Eye), or consumed from the hand with a short channel: Mark -1 each. Killing the Alpha clears Mark fully.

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

## Built so far (branch `claude/obliterator-hunt`, unreleased)

`compat/legendary/obliterator/hunt/`: `Mark` (0-5, persisted, survives death; veil timestamp), `Watchers` (the mod's own `legendary_monsters:wandering_eye`, tagged, no AI, drifting;
spawns End 6%/s cap 3, Nether and night-sky Overworld rare; scan by `huntScanSeconds` 3 and `huntSight` 30; Null Eye drop 12% + 8% per Mark), `Pursuers` (the mod's own
`annihilation_pursuer`; 1 at Mark 1-2, 2 at 3+, the Alpha at 5; follows through dimensions, arriving 14 - 2 x Mark seconds after the crossing; killing the Alpha clears the Mark),
`NullEye` (item, 3 s channel, -1 Mark), `HuntCommands` (`/groid boss hunt mark <n> | watcher | pursuer | alpha | veil | status`). Wisp kinds `HUNT_WATCHER`, `HUNT_SCANNED`,
`HUNT_PURSUER`, `HUNT_CROSSING` (the Wisp may speak in the End for these). Config: `hunt`, `huntScanSeconds`, `huntSight`.

Not yet: the scan HUD (particles and chime only), the `/wisp veil` player command (only the dev command sets it), Eye-Seal block, Sky Lance, Seeker Drone, in-game verification.

## Models (Sky Lance, Seeker Drone)

Built from the mod's own parts. `python tools/host_mobs/hunt_mobs.py` writes geo, animations, textures and glow masks under `*/entity/hunt/` (needs `libs/legendarymonsters-*.jar`).
- **Seeker Drone** is the Wandering Eye itself: its eye cube and two wire rings, converted from the mod's Java model by `tools/java_model_geo.py`, at 55%, on the Eye's own texture
  (a derived copy, as the host models derive theirs), plus two fins, an antenna and a thruster cut from single texels of it. Idle, move, scan (rings spread and spin), death.
- **Sky Lance**: textures sampled from the mod's enderstone bricks, chiseled bricks, Annihilation Lantern and the Flameborn Guard's cloth (`paint_hunt.py`); its lens is the Wandering Eye's own
  iris in a translucent glass shell held by four prongs. Idle, charge, fire, spawn, death.
Preview: `MOB=sky_lance|seeker_drone python tools/bb_hunt.py sheet out.png rest:0 animation.<mob>.<anim>:<t>`. **Models only: no entity classes, renderers or behaviour yet.**
