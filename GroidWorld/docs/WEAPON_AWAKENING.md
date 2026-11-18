# Weapon awakening (Simply Swords)

How the boss weapons (`gear/weapon/Weapons`, a boss's own item) take Simply Swords' systems, and where the pack's own *Awakened* tier will sit
above them (`docs/bosses/STATUS.md` for which bosses drop what). The bridge is `compat/simplyswords/SimplySwordsCompat`, called by name so the
mod builds and runs without Simply Swords installed.

## What Simply Swords 1.70 gives

Since 1.70 the mod has no `runic_power` tag and no `RunicMethods`: a power is a `GemPowerComponent` data component (one runic slot, one nether
slot), gems are socketed at the **Runic Forge** or by right-clicking one onto a weapon, and a weapon's power scales with its **awakening** level
(0&ndash;8, raised at the forge with Runic Tablets). The mod's own mixins only serve the items it knows about (`enableUniqueGemSockets` plus its
`additionalGemSocketItems` config), so a foreign item gets nothing on its own.

## What the compat does

| Feature | How |
|---|---|
| Sockets | `ItemStackedOnOtherEvent` (secondary click) on a boss weapon: `SimplySwordsAPI.onClickedGemSocketLogic` fills the empty runic or nether slot, spends the gem, plays its own sound and hands back a displaced gem |
| Power at work | `Weapons.onStrike` → `SimplySwordsAPI.postHitGemSocketLogic` (the mod's own path for its uniques) |
| Held powers | `PlayerTickEvent` for a boss weapon in either hand (or off hand) → `GemPowerComponent.inventoryTick` |
| Awakening | Every boss weapon is registered with `AwakeningProfileRegistry` and profile `(1.0, 1.0, 0)`: no dormant attribute penalty (its damage is not Simply Swords'), its own moves are never sealed, and the Runic Forge accepts it for levels 0&ndash;8. Gem powers scale as on its own weapons (inert at level 0, full at 8) |
| Tooltip | `ItemTooltipEvent` → `appendTooltipGemSocketLogic`, then its "Awakening: n/8" line and the forge hint |
| Old stacks | A stack still carrying `runic_power` has the name resolved against `GemPowerRegistry` and written as the matching slot component, once, the first time it is held or strikes |

The profiles are registered at `FMLCommonSetupEvent`, not in the mod's constructor where the bridge is set up: at construction no item is
in the registry yet (`ForgeRegistries.ITEMS.getValue` answers air for every id, so every weapon would have been given the same profile).

Not given: gem powers whose effect is a held right-click of their own (Momentum, Ward, Immolation). A boss weapon's right-click is its first
move; such a gem's on-hit and passive parts still run.

Boss weapons' gems are inert until the weapon is awakened at least once, exactly as on Simply Swords' own uniques.

## Existing weapons are never wiped

The bridge is strictly additive, which matters for weapons that already exist in a world:

- Nothing is ever written to a stack at load, on tick, on a blow or on hover. The only writes are: opening a closed socket (keeping any power
  already in the other one), carrying an old `runic_power` into the component, and what Simply Swords' own socket code writes when a gem is put
  in by hand.
- Every write goes through `ItemStack.setTag`/a data component on the stack itself, never a fresh `ItemStack`, so enchantments, display name,
  attribute modifiers, `CustomModelData`, other mods' data and the awakening level all survive.
- The old `runic_power` tag is only removed once the power is in the component. A name this version does not know, a socket that already holds
  a power, or a lookup that throws leaves the stack exactly as it was.
- The profiles are a registry lookup keyed by `Item`; they carry no per-stack state, and removing/adding the mod again changes nothing on a
  stack (the awakening level lives in Simply Swords' own component, which simply stops being read).

## Checking it

`-Pautoshot=ssgear` (or the bridge: `mode ssgear`, `waitidle 200`, `log`) gives a boss weapon a gem, sets it to awakening 8 and strikes a
dummy, then logs `[ssgear-test] PASS|FAIL` lines: the profile is registered, the gem went into the socket, and the socketed power (freeze)
landed. `compat/simplyswords/SimplySwordsShots`.

## The Awakened tier (to come)

A state *above* awakening 8: `groid_awakened` on the stack, unlocked by a rite in the Memory Hall, giving each weapon two new moves, an in-hand
and inventory model swap, and its own VFX. Planned in three phases: this compat, then the framework, then the kits (one per unique).
