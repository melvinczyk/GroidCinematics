# Orb rating: the further out, the harder and richer

Built 2026-11-04 on `claude/delve-orb-rating` (0.173.0), on the owner's call: an orb is stronger the further it was found, measured from the configured minimum distance, so a player short on Fragments goes further out for a higher-rated orb.

## What was wrong

The orb tier changed the boss and the payout, nothing else: `Director.budget` is the same for all three. Auto Leveling (pack config: +0.02375 levels per block from spawn, +0.05 per block of depth, random 0-4) ran on the delve's plots by accident: plots sit on a 256-block grid
(`Plots`), so a delve's foe level depended on which slot it got, and bosses were the only mobs the mod pinned (`BossFix`).

## The rating (`Rating.java`)

- Every orb that is found records **where**: `groid_found` (blocks from the origin) on the stack. Far-out chests (`OrbLoot`) and Apotheosis boss drops (`OrbBossDrops`) set it; the orb a Pact 3+ clear gives back keeps the orb's distance.
- **Rating** = whole steps beyond the tier's **configured far distance** (`orbFarOverworld` 25,000, `orbFarNether` 4,000, `orbFarEnd` 8,000): one point per `orbRatingStep` (0.25 = every extra quarter of that distance), up to `orbRatingMax` (10).
  So the configured minimum is rating 0 whatever its value, and a nearer far distance (Nether) rates on the same scale. Orbs with no distance (commands, creative, fusions, older orbs) are rating 0.
- Each point: **+12% Fragments** (`Delve.fragMult`) and **+8% rewards** (the Spoils payout, via `Spoils.bonus`). The tooltip says it: distance, rating, bonuses.

## Foe levels (`Levels.java`, `Director.mobLevel`, `Spawner`)

The delve **stamps** an Auto Leveling level on every foe after it joins (reflection, optional, same calls as `BossFix`). **Rebalanced 2026-11-13**: the old formula (find distance x share) put floor 1 at level ~71 (7x health, 2.8x damage): unwinnable. Now the level follows **depth** (0-17, 3 floors): `1 + 1.2 x depth`, +5% per orb rating point, +4% per Pact, times `delveLevelScale` (default 1.0). Floor 1 foes are level 1-7, floor 2 8-14, floor 3 15-21 (a rating-10 orb about 1.5x that). Gear is tiered by floor (`RunLoot.gear`: tier 1-4, rarity up to epic) to match. When a level is stamped the older flat
per-depth hp/damage ramp in `Spawner` is skipped (the level carries depth); the Unquiet bonus stays. `delveLevelScale` 0 turns it all off and leaves Auto Leveling alone.

**Tune in the config:** `delveLevelScale`, `orbRatingStep`, `orbRatingMax`. Not play-tested: Auto Leveling gives roughly +8.5% health, +2.5% damage per level.

## Not done

- A rating is not carried through the 4-to-1 Unquiet fusion (the result has none).
- No separate dampening of Auto Leveling's armour bonus (7% of base per level); lower `delveLevelScale` if armoured foes are too sponge-like.
- Tests: `RatingTest` (steps from the configured distance, caps, level rises with distance/depth/Pact, share 0 off). Not verified in the game client.
