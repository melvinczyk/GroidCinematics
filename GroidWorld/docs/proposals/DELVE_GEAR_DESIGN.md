# Delve gear, loot and synergies: technical design

Branch `claude/delve-gear` (off `claude/delve-loot-shops`). Scope of the first slice: rarity caps, reward picks of three, relics, tags and synergies. The Forge (reform, temper, socket, salvage) is the next slice. Fragments are the only Forge currency (decided; the Hungry `reforge1` stones are not imported).

## 1. What already exists (found, not rebuilt)

- `GearPool` + `gear.json`: 440 weapons and 358 armour pieces from the pack's mods, tiered 1 to 4, made into Apotheosis loot by `LootController.createLootItem` (reflection, so Apotheosis stays optional).
- `Delve.gear / vaultGear / shop`: tier by floor, rarity by floor, price by rarity. Shops sell four pieces; vaults give one.
- `Build` + `Boon` + `boons.json`: effects are data (`attr`, `crit`, `lifesteal`, `hit_effect`...). `DelveEvents` applies them in fights.
- Installed Apotheosis 7.3.5-groid5: six rarities (common to ancient, plus mythic), about 100 affixes in `data/apotheosis/affixes`, 27 gems, sockets. We use its affixes, not a second affix system.

## 2. What this slice adds

**Tags.** Every boon, relic and equipped item has tags: `fire ice crit fast heavy ranged sustain guard storm bleed swarm loot`. Tags of gear are derived, never listed per item: attack speed (fast at 1.8 or more, heavy at 1.0 or less), bow or crossbow (ranged), and keywords in the item's Apotheosis affix ids (`infernal` fire, `glacial` ice, `vampiric` sustain, `thunderstruck` storm, `lacerating` bleed, `executing` / `cleaving` / `giant_slaying` heavy...). A new weapon from any mod joins the synergies for free.

**Relics** (`relics.json`, same record as a boon, family `Relic`). Stackable passives: a plain one becomes a build when stacked or when it matches your gear. Effects are the boon effect vocabulary plus:

| effect | meaning |
|---|---|
| `tag` on any effect | strength is multiplied by how many items you hold with that tag (Risk of Rain stacking, Isaac synergies) |
| `when` on `dmg` | only against `burning`, `slowed`, `elite`, `wounded` (under 35%), or while `surrounded` (per foe within 6) |
| `kill_effect` | on kill, an effect on you (speed after a kill) |
| `kill_burst` | on kill, a burst of fire damage around the victim |
| `crit_burst` | on a crit, a share of the damage hits foes within 4 blocks |
| `hurt_effect` | when struck, an effect on you |
| `kill_heal` with `when` | heals only when the foe was burning |

A tag count is the sum of tagged boons and relics (times stacks) plus tagged gear in hand and worn. A weapon swap changes it, so `Build.apply` re-runs when the gear signature changes.

**Rewards by source** (`RunLoot`): one table of rarity ceilings and weights, floor by source. Floor 1 tops at rare, floor 2 at epic; elites and guardians one step higher; mythic only from the final boss. A vault and the guardian now offer **three cards (gear, gear, relic), take one or skip for Fragments**, instead of one random item.

## 3. Balance rules

- Relic power is flat per stack and capped (`max`): no relic doubles damage on its own. Every relic with a big upside carries a cost or a condition (Glass Edge: more damage taken; Pack Hunter: needs a crowd; Ember Brand: needs burning foes).
- A relic never replaces gear: gear sets the base, relics shape how it plays.
- All numbers are in JSON, so balancing needs no code change.

## 4. Integration API for the main Delve agent and the UI

- `RunLoot.pick(source, floor, rnd)`: the three cards for a reward source (`VAULT`, `GUARDIAN`, `ELITE`, `SHOP`). A card is `Card(ItemStack stack, Boon relic, int price)`.
- `GearInfo.of(ItemStack)`: tags, Apotheosis rarity, plus the item's own affix keys, for tooltips and "compare with equipped".
- `Tags.count(player, build, tag)`: for a HUD build summary.
- Not built yet (next slice): Forge operations (reform, temper, socket, salvage), a `Reward.GEAR` door icon, relic shop slot, and the draft screen that replaces pedestals.
