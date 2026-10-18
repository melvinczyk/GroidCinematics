# Boss damage caps

The 13 apex bosses (Azazel, Luxtructosaurus, Tremorzilla, Boros, Ouros, Infernal Dragon, Underworld Knight, Annihilation Pursuer, Void Worm, Sandworm,
Realm Warden, Nameless Guardian, Twisted Warden; `core/caps/CapBosses`) can lose only so much health per blow and per second, however hard the hit.

- **Per hit**: one drop of health is held to this. **Per second**: in ANY 20 ticks (a true rolling second) the drops add up to no more than this. 0 = no limit.
- The numbers are what the boss really loses, **after** armor, Resistance and protection (not the raw hit, as Legendary Monsters' own caps are: armor then
  shrinks those a second time, and Azazel took ~2 per swing).
- Set them in game: `/groid config` > Boss fights > Damage caps (operators). A change holds from the next blow; nothing is cached. `enabled` switches all of them off.

## How

`core/caps/mixin/LivingEntityCapMixin` raises the value passed to `LivingEntity.setHealth` for a capped boss so the drop fits (`DamageCapMath`, no Minecraft, unit tested).
setHealth is the one place every loss ends, which matters: Sandworm, Luxtructosaurus, Tremorzilla, Void Worm and Boros never raise Forge's damage events, so the earlier
KubeJS caps (`LivingDamageEvent`) never fired and one Tempest swing took 8,000 to 12,000. Healing is never touched; a drop of 1e9 or more (`/kill`, `Float.MAX_VALUE`) is never limited.
The first time a boss is held, `[caps] <boss>: a blow of X was held to Y` is logged.

## Test

`DamageCapMathTest`. In game (scratch copy of the pack): 9 bosses hit with the Tempest at 200,000 attack damage: every swing cost the boss exactly its per-hit cap,
and a second swing inside the same second cost 0. Needs `groidcinematics.caps.mixins.json` in the jar's `MixinConfigs` (done in `build.gradle`).

## Not covered

A script that sets a boss's health to 0 at high health to kill it is held like a blow (use `/kill`). Only the apex list; add a boss in `CapBosses`.
