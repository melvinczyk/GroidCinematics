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

## Foe strength: no Auto Leveling in the realm (2026-11-13)

Auto Leveling is **barred from the memory realm** (`memory/delve/Levels.java`, the owner's call, for balance). The old stamped level (0.173.0-0.214.0)
is gone, with its config (`delveLevelShare`, `delveLevelPerBlock`). Two layers keep it out:

- the datapack `data/groidcinematics/leveling_settings/dimensions/memory.json` pins the realm to level 1 with no distance, depth or random bonus;
- after Auto Leveling's own join handler, every living thing that joins the realm loses its `LEVEL` tag and Auto Leveling's bonus modifier
  (`6a102cb4-...`) on every attribute, its health kept within its new maximum. `BossFix` skips its pinned level there too. No level plate shows.

Foes are scaled by the delve alone: the depth ramp (`Spawner`: +6% health, +4% damage a depth step; `BossKit`: +3% health a step for variants),
times the **boost** (`Rating.boost`): **+5% health and +3% damage per rating point** (so the top rating, 10, is x1.5 / x1.3), **+3% health and
+2% damage per Difficulty (Pact) level**. Unquiet stays x1.5 / x1.4.

## Not done

- A rating is not carried through the 4-to-1 Unquiet fusion (the result has none).
- Tests: `RatingTest` (steps from the configured distance, caps, the boost by rating and Pact).
