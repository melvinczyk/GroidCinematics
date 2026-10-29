# Boss damage caps

Capped bosses lose at most so much health per blow and inside an "invulnerability window". Which bosses, and how much, is **data, not code**:
`config/groidcinematics-damagecaps.json` (one entry per entity id), edited in game or by hand. A new apex boss never needs a new jar.

## In game: `/groid config` > Boss fights

- **Add a boss to the damage caps**: type part of a mob's name or id; every living mob in the pack is searched and the best matches list under the box
  (already-capped ones are marked). Click one, press Add. It starts at 1000 per hit and 1000 per 20 ticks and gets its own group below.
- Each capped boss has **Remove** on its header, and five settings:

| Setting | Meaning |
|---|---|
| enabled | this boss's caps are on |
| max_per_hit | most health one blow can take, after armor, Resistance and protection (0: no limit) |
| invulnerability_window | on: the boss loses at most max_per_window in any window_ticks ticks (a rolling window, like a damage-per-time counter). Off: only the per-hit cap |
| window_ticks | window length (20 = 1 second) |
| max_per_window | most health lost inside one window (0: no limit) |

- `Boss fights > Damage caps > enabled` is the master switch (Forge config). Changes hold from the next blow; a hand edit of the file within a few seconds.

## Why after armor

The numbers are what the boss really loses. Legendary Monsters caps the raw hit at the top of `hurt()`, so armor then shrinks it again (Azazel took ~2 per swing).
A 100,000 hit that armor brings down to 2,000, against a cap of 1,000, costs the boss exactly 1,000.

## How

`core/caps/mixin/LivingEntityCapMixin` raises the value passed to `LivingEntity.setHealth` for a capped boss so the drop fits (`DamageCapMath`, no Minecraft, unit tested;
`CapRules` is the file). setHealth is the one place every loss ends: Sandworm, Luxtructosaurus, Tremorzilla, Void Worm and Boros never raise Forge's damage events, so the earlier
KubeJS caps never fired and one Tempest swing took 8,000 to 12,000. Healing is never touched; a drop of 1e9 or more (`/kill`) is never limited.
The first time a boss is held, `[caps] <boss>: a blow of X was held to Y` is logged. The file is written once with the 13 starting bosses (`CapBosses`) and never reset.

## Tested

`DamageCapMathTest`; in game on a scratch copy of the pack, Tempest at 200,000 attack damage: every swing cost a boss exactly its cap; windows of 5, 20 and 100 ticks and
"off" behave to the tick (setHealth driven directly); add, remove, edit and hand-edit of the file all hold at once. Note the Sandworm has its own hit immunity (~20+ ticks),
so back-to-back swings on it can read 0 for that reason, not the cap's.

## Not covered

A script that sets a boss's health to 0 at high health to kill it is held like a blow (use `/kill`), unless it goes through `DamageCaps.uncapped`:
Paimon's death at the end of his Ash scene does (2026-10-28: held to 475, he was marked ash, the Chariot came, and his body stood in the hall for good),
as do the dev commands `groid paimon fell` / `rise`.
