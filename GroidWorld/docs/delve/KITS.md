# Delve kits: pack gear, variants, evolving weapons

Built 2026-11-04 on `claude/delve-kits-variants` (0.172.0), on the owner's call to redo kits from the whole pack. Builds on `CURSES.md` (mastery, classes) and `OVERHAUL.md` (no Forge room, no verbs, plain words).

## What a kit is now (`classes.json`)

- **Ten base classes** (Warrior, Ranger, Berserker, Duelist, Pyromancer, Bulwark, Stormcaller, Gambler, Alchemist, **Summoner**) and **two variants each**: 30 forms.
- **Kit:** a themed armour set (tier 1-2, from Epic Paladins, Immersive Armors, Twilight Forest, Aether or vanilla), the **signature weapon** (first item, tier 1-2) from Simply Swords, Simply Bows, Cataclysm,
  Withers Weapons, Epic Paladins, Blazegear, Twilight Forest, Opposing Force, Aether and others, consumables, and one **real accessory** (`kit.curios`: Artifacts, Relics, More Relics, Odd Accessories,
  Aether, Skill Tree) worn from the start. The accessory's tags count for synergies, so a Cryomancer's Ice Ring and a Reaver's Flaying Tool feed boons tagged ice and bleed from the first room.
- **Variants** change the weapon family, armour, accessory and passive, not just numbers: Crusader (kills heal, reflect), Vanguard (absorb, take less), Sharpshooter (far foes, crits), Trapper (poison),
  Reaver (bleed), Bloodsworn (life steal, wounded), Blade Dancer (speed on kill/crit), Assassin (opening strikes, deadly crits), Infernal Knight (burning), Cryomancer (chill, reactions),
  Stoneward (absorb, blasts when struck), Thornguard (reflect), Thunder Knight (shock chain), Coil Mage (reactions), High Roller (huge crits), Smuggler (Fragments), Herbalist (healing),
  Plague Doctor (poison), Necromancer (kills heal, bleed), Warden (golem scroll, absorb).
- **Opening a variant:** mastery II of its class (8 clears as the class **or any of its variants**: `Build`/`Delve.tally` count a variant's clears toward its base). The class screen lists open variants
  (it already pages). A variant has the base's mastery passive too; mastery boons are shared.

## Evolving weapons (no new room or screen)

Each form has two `evolve` steps. After each **guardian**, the signature weapon the player still carries becomes its next form, made Apotheosis loot (rare, then epic) so it gains affixes and sockets:
`Classes.evolve`, called from `Delve` at the guardian clear, one step per guardian (`evolveStep`). If the player swapped the weapon away, nothing happens. The curve is tier 1-2 to 3 at most (so run
gear and gear picks can still beat it), checked by `KitTest`. Examples: Warrior Iron Longsword -> Diamond Longsword -> Runic Longsword; Pyromancer Emberlash -> Nethersteel Sword -> Emberblade;
Ranger Earth Bow -> Triple Bow -> Phoenix Bow.

## Balance

Starting kits are tier 1-2 only; the pack's strong items (tier 3-4) stay as drops and shop gear. Variants trade breadth for focus (a variant has no more power than its base passive plus its own, and most
carry a cost: take-more, slower, or a narrower condition). Summoner scrolls are the pack's own mechanic, so the removed Summoner class returns without bespoke code.

## Not verified

Only data and unit tests were run (`KitTest`: every item is in gear.json/curios.json, tiers, two variants per class; plus the earlier suite). **Not tried in the game client:** the summoner scroll items
(use, cooldown and whether the scrolls need a focus are the mod's), curios equipping from `Classes.equip`, the weapon swap at a guardian, and balance by play. Use `-Pautoshot` or walk a delve as
each new form before relying on it.
