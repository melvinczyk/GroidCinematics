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
