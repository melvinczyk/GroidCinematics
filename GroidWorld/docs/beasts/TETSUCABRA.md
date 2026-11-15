# Tetsucabra (M3H): the toad wyvern

Generator `tools/tetsucabraremaster_anims.py` (from `new_beast.py --template barioth --write`: a sprawled quadruped, `fore3` arms), moves `added/m3h/TetsucabraMoves.java`,
kit `BeastKits` (Tetsucabra). Process and rules: `BEAST_PLAYBOOK.md`; status of every beast: `OVERHAUL_STATUS.md`.

**Brief.** *Heavy, mud-caked, lunging.* A wide toad on sprawled arms (shoulder x 14, hand x 38) and frog hind legs, tusks, a tail. Slow: walk 1.8, a 6.8 b/s lope; it hops and lunges, it does not run.

## Rig (`tools/rerig.py tetsucabra`)
Body and head both carry a bind rotation of -10 degrees, the head hangs off the root. Three-piece spine (chest: shoulders and arms; body: waist; pelvis: hips, legs, tail), a two-piece
neck, and the head's own -10 moved to the chain (it inherits the body's). **The body's cubes are rotated, so `Geo.carve(..., cut_rotated=True)` cuts them in their OWN frame** (both
halves keep the pivot and rotation: exact): new in this recipe.

## The mod's own moves stay
Attacks 1-4, wild assault, roar, leap, sleep, death, spawn kept and retargeted; its procedures run; the kit keeps Tusk Charge, Mud Spit, Slam Quake.

## Additions
Tusk Gore (the head driven in and heaved up), Mud Slap, hops; signatures **Mud Bomb Barrage** (three mud blobs lobbed on a lead), **Triple Hop Quake** (three bounds, each landing a ring),
**Belly Flop Crash** (a spring and a flat landing: its own leap and slam poses blended), **Bog Geyser** (a line of mud geysers toward the prey: a new prop shape, a bulging mud mound with
bubbles, `BlockProp.mudGeyser`, slows instead of burning). Every stand-up and slam blends the mod's own poses (`br.source_poses` + `br.raw_clip`).

## Findings
- Its legs are 22 px: gaits fitted with `_g` (`STRIDE_PX = 27`, lift <= 9) and `drop` <= 3. A gallop/bound sequence with hinds-together does not plant a short hind leg: the lope uses the trot's build (`TROT_SEQ`, duty 0.5).
- A toad's arms sprawl, so `fore3` (the 3D solver) is right for them (the pillar-armed beasts use `ik`); generation takes ~6 minutes.
