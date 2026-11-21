# Calamity redo: AI first, then hand-crafted moves (owner, 2026-11-19)

Owner's verdict on the 0.285 KOTM pass (`KOTM_OVERHAUL.md`): some calamities are **buggy, barely move, are not aggressive, or have crazy attacks**. Vissiyah (the big red one)
"never moves, is like frozen, and when it does move it is super slow". Animations are not good, attacks are **bland, predictable and the same across calamities**
(same FX, same shockwaves, same ground attacks). The `kotm_blend` clips (slices of the mod's own attacks) and the shared-helper signature moves (`KotmSig`: `slam`, `cone`,
`lane`, `ring`, `rain`, `pull`) are the cause of the sameness.

## Rules for this redo

1. **AI and movement first**, for every calamity, before any art. A calamity that does not chase, or stands rooted between moves, is a bug, not a design.
2. **Scrap every attack model and effect that looks cheap**: flat ground discs (`KotmFx.wave`, the crater decal), flat rings (`KotmFx.ring`), flat spine/quill planes, meteors, generic
   projectiles, the shared `vfx/kotm/*` kit. Nothing is recoloured and reused: each calamity gets its own.
3. **Hand-craft each calamity**: its own moves, its own modelled props (Blockbench, 3dixel recipe: low cube count, hand-painted textures, `docs/MOB_ART.md`), its own effect art
   (codixel, `docs/PIXEL_ART.md`), and its animations authored in Blockbench (poses, not blends). Preview first; the owner says yes before it ships.
4. Keep the originals (P44): the mod's own idle, walk, run and attacks stay; ours are `g_*` additions.
5. Test on the live bridge (`docs/AGENT_TESTING.md`), measure speeds, then look at frames.

## Findings (2026-11-19, live on the bridge, Vissiyah)

| Finding | Evidence | Fix |
|---|---|---|
| **Chase crawled at 1-2 blocks/s** (expected about 7: speed 0.2 x chase 1.9 x ~18.7 blocks/s per unit) | sampled game-tick positions of a chasing Vissiyah, 30 samples | `SlowRotMoveControl.pace` slowed by the distance to the **next path node** (always under 6 on a navigated walk, so x0.45 or less). Now it slows only in the last 4 blocks to the **quarry**, and the off-nose floor is 0.3 (was 0.12) |
| Stands still with no `Engage` goal while a target exists | goal list showed only `RandomLookAroundGoal` for stretches at 12 blocks | `root()`/`acting` windows after long-range picks (tail spines, recall, climb) leave the chase off; being reworked per beast (below) |
| Mid-range moves are all "get away and rain something": sky crush climbs 60 blocks away, pyre snatch, spines | she leaves the fight for seconds at a time | moves redesigned to close with the target |
| Effects look cheap | frames: flat orange disc under a crush, flat pink ring, flat red spine planes, grey puff | scrap and rebuild (rule 2) |
| One FX kit for all 20 | `KotmFx.crater` 46 uses, `ring` 33, `shake` 56, `wave` 10, `blast` 7, `debris` 8 across the calamities | each calamity's own FX files and props |

## Status

| Calamity | AI / movement | Moves and FX | Animations |
|---|---|---|---|
| Vissiyah | done (see below); to confirm in game | to redo | to redo |
| Others (19) | same shared fix applies (all use `SlowRotMoveControl`); per-beast audit pending | to redo | to redo |

Update this table as each calamity is done. Every pitfall found goes in `PITFALLS.md` too (P46+).

## Vissiyah: AI findings and fixes (2026-11-19)

Sampled live (bridge, flat world, survival player 60-90 blocks away): the shared `pace` fix alone did not change her walk, because the walk was never the main problem.

- From any range over 9 her top weighted pick was **sky_crush** (a gap closer, min 9, cooldown 200): she climbed, glided at about 26 blocks/s and dropped, then stood through `root(16)`, the claw follow-up and
  the cooldowns. She almost never walked, so she read as "frozen". The crater also dug her two blocks into the floor.
- Her base speed was 0.2 (walk clip carries 6.6 blocks/s, run 15.2), against Dragan's 0.3 which measures 12-14 blocks/s on a chase.

Fixes: `MOVEMENT_SPEED` 0.2 to 0.32; `sky_crush` now min 26, weight 3, cooldown 300 (a real gap closer, not an opener); `tail_spines` min 14, max 45, weight 3, cooldown 240. The list of every
calamity's gap-closer ranges was read off `registerAttacks` (all others start at 3 to 8 blocks; only Vissiyah's and Skewdan's `dive_rake` (min 0) were out of line).

How to measure (so the next calamity is not guessed): `python tools/agent.py ents 300 <type>` positions against `state.tick`, blocks/s = distance / (ticks / 20); `ent <id>` for attributes and motion.
Entity ids are `groidcinematics:kotm_<name>`.

## Chase-speed survey, every calamity (2026-11-19, first pass)

Each beast summoned 70 blocks from a survival player on a flat world, position sampled against `state.tick` 12 times (about 6 s). Blocks/second, grounded samples only. **First pass: the
client died mid-survey, so zeros need a re-run before they are trusted** (Grumpzilla showed `Engage` with a target and did not move for 25 ticks, which is the bug to chase).

| Beast | Median | Max | Read |
|---|---|---|---|
| Nostarion | 15.0 | 17.1 | fine |
| Dragan | 6.1 | 14.0 | fine |
| Anglopine | 6.2 | 15.4 | fine |
| Jet Oxuwar | 3.9 | 6.7 | slow for a boxer |
| Vissiyah | 1.8 | 2.6 | slow (fixed: speed 0.32, gap closers) |
| Caligan | 1.1 | 10.7 | stop-start |
| Kinghog | 0.1 | 11.7 | stop-start |
| Skewdan | 0.0 | 2.4 | not moving |
| Titanosalmon, Grumpzilla, Titanoserpant, Lucimus, Nectra, Anguirus, Grugantuar, Fish Nectra | 0.0 | 0.0 to 0.1 | not moving in the sample window: re-test, then fix |

## Vissiyah: the new kit (design; each prop is shown as a Blockbench sheet and approved before it is built)

Identity: fire, wings, a spined tail, her brood. Nothing below uses `KotmFx.crater/wave/ring` or the shared `vfx/kotm` sprites; every move has its own modelled prop and its own effect file.
She is a hunter that closes and presses, not a thing that leaves the fight.

| Move | What the player sees | Own art (to build) |
|---|---|---|
| **Cinder Stride** (passive) | each footfall stamps a glowing ash print that burns a moment; her wings shed embers that drift up | `ash_print` decal model, ember sprite sheet |
| **Wing Cyclone** | she beats her wings and a fire tornado stands up beside her and drifts at the target, drawing it in, burning as it spins | `fire_cyclone` model: stacked flame ribbons, animated rotation |
| **Tail Brand** | the tail goes white-hot, she lashes it in an arc and leaves a molten line on the ground that slows and burns | `brand_ribbon` model (slag strip with cooling cracks) |
| **Sun Dive** (gap closer, far only) | she climbs, a corona disc blooms behind her, she comes down a long diagonal and skids into a rake | `corona_disc` model, scorch skid trail |
| **Molten Maw** | head thrust, jaws clamp and shake the target, magma drips from the teeth | jaw-drip particles from the real jaw bone, `magma_drip` sprites |
| **Pyre Snatch** (kept, rebuilt) | as now, but the pyre is a modelled pile of black stone and embers, not a flat crust | `pyre_heap` model |
| **Brood** (kept) | hatchlings keep their own small kit | none |

Animations: authored in Blockbench on her existing bones (`bb_kotm.py` for the sheets), not blended from the mod's clips: a Cyclone wing-beat, a Brand lash with the tail chain
leading, a Dive with a real take-off crouch and a skid recovery, a Maw thrust. Hit ticks stay the clip's strike frames.

## Survey correction and the brain change (2026-11-19, later)

- The "still" counts above include fights in melee reach (the player stood still, the beast stood and fought), so they overstate idling. A second pass with the diagnostic below caught one idle
  in ten-second windows over 16 beasts (Titanoserpant, in reach, nothing holding it): **locomotion is no longer the main fault; the kits, animations and FX are.** A fair approach metric
  needs only samples taken while the quarry is more than 12 blocks off.
- `KotmBeast.brainTick`: from more than 24 blocks a non-gap-closer ranged move weighs x0.2 (x0.05 past 40), so a calamity walks in before it starts a long planted move.
- Dev diagnostic in `KotmBeast.aiStep`: a beast with a quarry that is neither acting nor moving logs `[kotm-idle] <type> d= rooted= own= brainFree= acting=` at most every 10 s (`agent.py log --all --grep kotm-idle`).
- Harness notes: do not test with the player standing in craters (the player sank to y -63 and beasts could not path to him); `start --keep` of a world last used by the Memory Hall test plan
  teleports the player back to the hall and a stale mutantmore config can crash world load; use a fresh `start --mode agent`.

## Wing Cyclone art (2026-11-19)

The first 3dixel blockout (stacked flame-tongue cards, `v2`) was rejected by the owner ("looks awful, you didn't use the skills"). Redone with **codixel**: `tools/vfx_art/fire_cyclone.js`
(a funnel profile, ribbons wound around a cylinder with `asin(dx)`, a dark-red body between them, torn edge from `P.loopNoise`, orbiting embers, `P.hueRamp` ember ramp, 24-frame seamless loop).
Preview only: `run/fire_cyclone_preview/` (`sheet.png`, `cyclone.gif`). Game textures are written only after the owner approves it. Lesson: fire and funnels are effects, built in
code with codixel's flow method and a hue-shifted ramp, not as stacks of 3dixel cards; use 3dixel for solid props (the pyre heap, the corona disc).

Update, same day (owner: "a lot better, but too detailed; more pixel art, and make it look good in game, not only as a sprite"): `fire_cyclone.js` now draws a **44x60 sprite, 5 flat ramp colours, no dither, a two-tone selout outline**
(was 96x128 and 7 colours), and exports `frame_strip.png` (24 frames stacked, 46x62 each). **In game** the prop is **three crossed double-sided planes (0/60/120 degrees) carrying that strip as an
animated texture**, rendered fullbright, the whole prop spinning slowly, so it reads as a volume from every side; checked with the 3dixel renderer. Not yet wired into the game.

## Owner verdicts, 2026-11-20 (and what changed)

- **Vissiyah is artillery, not a brawler** ("it looks like it would shoot beams of concentrated lava, not punch you"). Her kit now: `lava_beam` (12-70 blocks, slow-turning orange beam from the throat), `firestorm`
  (pyre-burst lanes, 6-50 blocks: the fire explosions the owner likes, to be used more), `wingstorm` = **Wing Cyclone**, `sky_crush`, `tail_spines`, `pyre_snatch`, brood, mending. **Pounce, claws and tail impale are
  out of the rotation**; wing slam and the tail sweeps stay only as answers to a hugger. New `KotmBeast.artillery()` hook: no walk-in bias, no close-range preference, no far-range penalty. She stops walking at 16
  blocks (`engageReach`) and gives ground when the quarry is under 9 (retreats 14 blocks, `combatTick`). Measured: she holds 8-30 blocks and keeps moving.
- **Wing Cyclone is now a swarm, not a model** (`client/fx/KSwarm.java`, sheet `tools/vfx_art/fire_swarm.py` -> `textures/kotm/fx/swarm_fire.png`: 4 flame frames x 3 heats, codixel ember ramp, rounded teardrop
  flames): 460 upright camera-facing flame sprites on a widening helix, each with its own size, radius and lean, growing in from embers and cooling as they rise. Used by `KotmVortexEntity` whenever the palette is
  RED or ORANGE; other palettes keep the old rings until they are redone. 3dixel solid tiers (candy-cane look) and codixel crossed planes (clip) were both rejected. Seen in game (frames in the session).
- Test switch: `/groid kotm brain off|on` (off: only forced moves, so one move can be filmed alone).
- **Still open**: Vissiyah's animations (every move still plays the old near-identical clips, the owner says they are awful), the other 19 calamities (AI, kit, FX, animations), the shared `KotmFx` FX for every
  other beast, and the crater digging beasts into the floor.

### Pitfalls found this round (also in PITFALLS.md)

- A swarm that uses `i * 0.618` for height and `i * 2.4` (the golden angle) for angle puts every sprite of one height at one angle: the whole effect collapses to a single spiral line (it read as a "red lance").
  Use unrelated multipliers (0.618 vs 0.7549) for independent properties.
- Harness: a death in the agent world respawns the player in the Memory Hall dimension; `stop` takes about 25 s (a `start` before it is down says "already up"); to get a clean flat overworld `stop`, wait until
  `state` says "not up", `rm -rf run/saves/agent_test`, then `start --mode agent`.

## Mass and beams (0.328.0, 2026-11-20)

Owner: calamities must be Godzilla-level threats: mass, stomping legs, crazy beams, smart AI; animations, models and textures redone.

Done (shared, all calamities, `KotmBeast`):
- **Footfalls** (`footfall()`): one per stride walked or run (`strideLen()` = body width x 0.9, 2.5 to 7 blocks), alternating feet: screen shake scaled by size, the ground's own block and dust thrown up under the foot, warden + golem step thuds pitched
  down for big bodies, and anyone under the foot struck (30% of its blow, thrown clear, once per victim per 4 s: a hazard, not a combo). `stomps()` is false for Nectra, Fish Nectra, Lucimus, Titanoserpant (no legs on the ground).
- **Beam move** (`breath(...)`): every calamity but Kinghog, Grugantuar (rail cannon) and Fish Nectra (Mana Ray) gets one: plants, roars, light builds at the throat, then a beam sweeps after the quarry (`KotmFx.beam`, 2.0x its blow a second,
  burns, craters where it lands). Names: `sonic_beam` Grumpzilla, `saber_beam` Dragan, `seismic_beam` Anguirus, `tide_jet` Titanosalmon, `grove_beam` Nostarion, `gale_beam` Skewdan, `arc_cutter` Caligan, `jet_beam` Jet Oxuwar,
  `spine_ray` Anglopine, `star_beam` Lucimus, `hive_ray` Nectra, `venom_jet` Titanoserpant (Vissiyah keeps `lava_beam`). 14 to 80 blocks, weight 7-8. Seen firing in game (Grumpzilla: picked by the brain at 49 blocks, burns the player).
  The beam art is still the shared `KotmBeamEntity` in each beast's palette; each beam needs its own art.

Still open (needs owner sign-off per the preview-first rules, one calamity at a time): new animations authored per beast (stomp-synced gaits, beam head-throw, attack poses), model and texture redo with 3dixel/codixel, per-beast beam art,
per-beast AI audit (the survey above), the shared `KotmFx` wave/ring/crater look.

Harness note: in a fresh worktree `libs/` must be a symlink to the main checkout's, `GroidWorld/run/logs/` must exist, and `GROID_AGENT_PORT=25599` is needed when other sessions have clients up.

## Vissiyah: animations, attacks, AI (0.333.0, 2026-11-20)

**Owner: no redesign of models or textures** (a 3dixel redesign preview was rejected): only animations, AI and attacks. The "redo models/textures" rule in the section above is withdrawn.

- Clips (`tools/vissiyah_fk.py`, plain keyframes on her own bones, adds `g_*` only): `g_lava_beam` (brace low, head thrown back, jaw open, trembling hold), `g_nova_beam`, `g_titan_stomp` (leg hauled up, driven down at 0.7 s and 1.5 s), `g_ember_rain` (rears, four wing beats, slams down).
- Moves: `nova_beam` (a beam that sweeps a full circle round her while she turns), `titan_stomp` (two stamps, each a crushing blow and a ring of pyre bursts), `ember_rain` (16 marked bursts that land where the quarry stands now). `lava_beam` uses its own clip.
- AI: **she no longer backs away.** The retreat under 9 blocks, the 16-block engage reach and the circling strafe I first added made her orbit the player at a radius (owner caught it). Now `artillery()` is false and she walks in to 7 blocks, uses beams from range and stomps/blows up close. Measured: closes from 50 blocks to melee in about 10 s.
- Wing flare signs in the clips (`left_wing z -`, `right_wing z +`) are taken from `k_breath`; check them by eye.

## The other calamities: combos (2026-11-20)

Same rules as Vissiyah: no model or texture changes, no backing away (none of the others ever retreated; only Vissiyah had that code). Each of the 13 other composed beasts got **two new combo moves**, each a new
`g_*` clip composed from that beast's own clips (`tools/kotm_clips.py`, `python tools/kotm_blend.py build <beast>`, amplified and mirrored, each blow later and harder) played by `KotmBeast.combo(...)`: it steps toward the quarry
before each blow and lands a crushing blow at each contact tick, a **quake** (a stomp combo: blows under its own feet, a widening ring of the beast's own burst effect) or a forward combo. Plus the shared footfalls and beam (above).

| Beast | New moves |
|---|---|
| Grumpzilla | `quake` (chorus rings), `maul` |
| Jet Oxuwar | `quake` (rocket bursts), `haymaker` |
| Dragan | `quake` (guillotine bursts), `bladedance` |
| Anguirus | `quake` (spine bursts), `rollcrash` |
| Titanosalmon | `quake` (tidal bursts), `thrash` |
| Anglopine | `quake` (quill bursts), `bristle_rush` |
| Nostarion | `quake` (root bursts), `gore_combo` |
| Caligan | `quake` (saw bursts), `sawblender` |
| Nectra | `barrage` (swarm bursts), `hive_crush` |
| Fish Nectra | `skewer` (pin bursts), `hex_flurry` |
| Lucimus | `rend` (star bursts), `seize_crush` |
| Skewdan | `rend_combo` (tail bursts), `cyclone` |
| Titanoserpant | `maul_combo` (coil bursts), `crush_coil` |

All 39 moves (these plus the beams) forced in game on a survival player with no exceptions; Grumpzilla's quake watched (sonic rings, debris, steps in). Kinghog and Grugantuar (hand-keyed clips) and Gumborah (own port) are not done.

## Kinghog and Grugantuar combos (2026-11-20)

Hand-keyed clips (`tools/kinghog_fk.py`, `tools/grugantuar_fk.py`, polish pass included), played by `KotmBeast.combo(...)` like the others: Kinghog `pound` (three ground pounds, a great overhead fourth; lava bursts) and `tantrum`
(six alternating fists, quakes); Grugantuar `hammerfall` (fists down left-right-left-right) and `iron_march` (five stamps, quicker than the Siege Stride; stamp rings). All four forced in game, 0 exceptions.
Only Gumborah (its own baked port, not a `KotmBeast`) is left.

Gumborah (own baked port, `KingGumborahEntity`, a helper-type entity that wanders and sleeps rather than hunting): it already has beams, kicks, bites, flight, a gum wall and a lightning storm, and no code that backs away from a target, so
it only got the shared **footfalls** (a port of `KotmBeast.footfall` into its `serverTick`). Summon id `groidcinematics:kotm_king_gumborah`; ran 30 s in game, 0 exceptions. Every calamity is now covered.
