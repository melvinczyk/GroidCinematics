# Blangonga (M3H): the snow ape

Generator `tools/blangongaremaster_anims.py` (made by `tools/new_beast.py --template arzuros --write`, then edited), moves `added/m3h/BlangongaMoves.java`,
kit `BeastKits` (Blangonga). **The first beast made with the scaffold: audit to planted gaits at every speed took six tool calls** (the template's gaits
planted on the first run). Process: `BEAST_PLAYBOOK.md`; status of all beasts: `OVERHAUL_STATUS.md`.

**Brief.** *Agile, savage, frost-furred.* A stocky ape on four pillar limbs with a mane and a two-piece tail. Quicker than a bear (it is the agile one): walk 2.6,
run 10 b/s.

## Rig (`tools/rerig.py blangonga`)
Body turned about the shoulders (pivot z -22), head a sibling under the root (no neck), tail on the body: three-piece spine (chest: shoulders, arms, mane;
body: waist; pelvis: hips, legs, tail), two empty neck bones. Limbs are straight pillars: `kind='ik'` (not `fore3`).

## The mod's own moves stay
Attacks 1-4, wild assault, roar, leap, sleep, death, spawn are kept and retargeted (`KEEP`); its procedures run; the kit keeps Frost Pounce, Fang Rush,
Permafrost Slam. Its roar is the standing pose (body pitched -100, hind legs vertical, arms flung): every stand-up here blends THAT and its attack3/attack4 poses.

## Additions
Frost Hook (R/L, fast), Fang Snap, Hip Check, Back Kick, hops; **Frost Stomp** (its rear-up then its slam, blended from its own poses); signatures **Ice Chunk
Barrage** (stands in the roar pose and heaves four chunks of ice, one per arm, along a lead: `BlangongaMoves.barrage`, packed-ice `BlockProp` debris) and
**Blizzard Spin** (two spins, three rings of shattered ice).

## Findings
- The Arzuros template needed only: `N` (tail list), `WALK`/run speed, `FX` list, the counterweight tail (a beast WITH a tail needs `_counterweight` in `mk`),
  the `KEEP`/`RETARGET` lines (written by the tool) and a fresh `attacks()`. Do the same for similar beasts.
- The template's Arzuros-specific `source_poses`/`raw_clip` helpers read `arzurosattack3`; use the generic `br.source_poses` / `br.raw_clip` with this beast's own clip names.
- The leap clip flips the root 378 degrees and has no y track, so `.air(...)` was not measured (still the old flight).

## 0.265: limbs, aggression, four more signatures (owner)
- **Spazzing limbs** were the IK angle wrap (playbook: "The limb spaz"): fixed in every beast's file.
- **Aggression:** pause between moves 8-26 ticks (was 14-40), hooks on a 40-tick cooldown at weight 20, a hook chains into the other at 55%.
- **Four more signatures:** **Snowball Roll** (scoops snow into a lump, rolls it under its chest, heaves it up and hurls it: a 2.6-size packed-snow mass on a lead),
  **Frostbite Flurry** (five claw swipes in a breath, advancing, then both paws), **Frost Pin** (leaps onto its prey, comes down in the slam of its own attack4,
  pins and mauls: Barioth's `leapIn`/`pinMaul`), **Glacier Cage** (rears in its roar pose; two rings of ice spears rise round the player and close in).
  With Ice Chunk Barrage, Blizzard Spin and Frost Stomp that is seven additions beyond the hooks, snaps and hops.
