# Delve upgrades: class talents, ranked Hall lines, the Upgrades screen

Built 2026-11-19 on `claude/delve-upgrades-classes`. Replaces the flat "Unlocks" list as the way a player grows between runs. Read `ROGUELIKE.md` (Echoes, Remembrance, classes,
mastery) and `OVERHAUL.md` first; this adds to them and changes none of the rules there (principle: a long career opens **options and depth**, run 100 differs from run 1).

## What was wrong

- Upgrades were one-time switches in a flat list (most a single icon, bought once, done). Nothing to build, nothing to choose between, nothing that grew.
- **Classes could not be upgraded at all.** A class was bought once; its only growth was two mastery goals (clears) that gave one small passive.
- The screen clipped: ten class unlocks in one row ran under the detail panel, and the panel did not scale a long list.

## The three layers

1. **Class talents** (`talents.json`, built by `tools/gen_talents.py`, `Talents.java`). Every one of the ten base classes has **three paths of four talents** (120 talents). A path is a chain (a talent
   needs the one before it) and the tiers cost **1, 2, 3 and 4 points**. A class earns **XP from every run it plays**, won or lost (the run's Echoes, 10 per floor reached, 30 for a clear); XP
   becomes a **rank 1-10** (40, 100, 180, 280, 400, 540, 700, 880, 1100, 1350 XP) and each rank is one **talent point**. Ten points buy exactly one whole path, so the choice is real: commit to a path's
   capstone, or spread over the cheap first talents of all three. **Variants share their base class's tree** and earn its XP. **Respec is free** and gives every point back, before the first room is
   cleared (a build is chosen at the door). Talents use the boon effect vocabulary (`Build.fx`), so none needs code of its own.
2. **Ranked Hall lines** (`Upgrades.java`, `remembrance.json`): Vitality (+2 health, 4 ranks), Might (+2% damage, 4), Haste (+2% speed, 3) and Resolve (+1 armor, 4). Each rank is its own unlock chained to the
   one before (`hardy_1`..`hardy_4`, `edge_`, `swift_`, `resolve_`), priced 40-260 Echoes, and applied as an attribute bonus by `Build.apply`. Small on purpose: they are the Echo sink for the long tail.
3. **The one-time unlocks** (Coin, Boons, Start, Survive, Legend, Trade) are unchanged; the class unlocks moved onto the Classes tab.

## The Remembrance screen (`RemembranceScreen`)

Tabs: **Upgrades** (a row per line with links between ranks, scrolls with a bar), **Classes** (class list with rank, XP bar, the three paths as four-step chains, the talent under the mouse explained on the
right, Learn and Respec buttons; a locked class shows its price and an Unlock button), **Goals**, **Found**, **Runs**. One 380x222 panel, scaled down to fit any window; no tab draws outside it.
Talent buys and respec go through the existing `RemembranceBuy` packet (ids `tal_<id>` and `respec_<class>`); the server (`Delve.talent`) checks the price, the chain and the point count.

## Persistence

Nothing new is stored: class XP is `counts["cxp.<class>"]` and a learned talent is `owned["tal_<id>"]` in the player's own `Remembrance.Record`. XP is added in `Delve.tally`.

## Budget (checked by `TalentTest`)

A whole path adds at most +0.16 life steal, +0.5 thorns, -0.22 damage taken, +0.30 crit chance, +12 health, +16% damage, +16% speed, +6 armor. Crit multipliers rise to 3.0 at most (the Gambler
trades +10% damage taken for it).

## Class pick no longer wipes the inventory (`Classes.equip`)

The old pick called `clearContent()`, which deleted **everything**: a gear pick from the Armoury Key, a starting-shop buy, a relic, anything picked up before the class was chosen. Switching class a second
time (or choosing a Signature weapon whose mod is gone) could also leave the first hotbar slot empty. Now every stack a kit hands out carries the NBT flag `groid_kit` and a class change takes back
**exactly those** (inventory, armour, offhand, worn curios) and gives the new kit; an armour slot the run already filled keeps the run's piece, a missing armory weapon falls back to the kit's own, and a
full pack drops the item at the player's feet. `Classes.evolve` makes a fresh stack, so an evolved weapon is no longer a kit item.

## Kit audit and balance (`tools/audit_kits.py`)

`/groid memory delve kitstats` (dev) writes `run/kit_stats.json`: every kit, evolution and path item with its real attributes. `python tools/audit_kits.py "<pack>/kubejs/exported/armor.json"
["<pack>/kubejs/exported/weapons.json"]` scores each form (armor, toughness, signature DPS, evolutions, accessory tier) and flags outliers. Armor is complete (all 120 kit pieces are in the pack's live
dump, KubeJS rebalance included). **Weapons are not**: the dev client has only some of the pack's mods (84 of 201 kit items are missing there), so run `/dumpweapons` once in the pack and pass the file.

Findings and changes (0.298.0): armor ranged 7-18 with toughness 0-16, and toughness is worth more than it looks (a 30-damage hit is reduced by ~14% at 18 armor / 0 toughness but ~64% at 18 / 16), so
Thornguard moved from the heavy set (18/16, same as Bulwark) to the Warrior set (15/4); the seven light classes (Ranger, Sharpshooter, Smuggler, Plague Doctor, Gambler, Herbalist, Summoner)
and High Roller, at 7-8 armor, gain a class armor bonus (+2 to +4) so a hit is not simply unblocked; the Gamblers' crits come down (Gambler 20% x2.4 to 17% x2.2, High Roller 25% x3.0 to 20% x2.8) since
their expected damage was +50% against peers' +15-25%. Left for the weapon dump: Stoneward's Hogfist Gauntlet (18 DPS tier 1 in the jar, the pack's rebalance would make it 33 if that item honours it).

## Dev

`/groid memory delve classxp <class> <n>` gives class XP; `/groid memory delve echoes <n>`; the Classes tab opens from the pedestal in the first entrance (`delveverbs` plan: `devEntrance(p, 0)`). Tests: `TalentTest`.

## Gear and icons (0.299.0)

- **One kit, set once.** `Kit.give` (the old Warrior-only kit) used to put a leather/iron set on every delve player *before* `Classes.equip`, so the Warrior wore that set and carried the knight set in the pack, and every other class's armour fell into the pack. `Kit.give` now only heals and feeds; `Classes.equip` is the only thing that hands out gear, and a piece already in an armour slot goes to the pack so the class's own is worn.
- **Armour progression:** the worn kit set tempers with the weapon. Each guardian (`Classes.temper`, called with the weapon's evolution) lifts every worn kit piece to Apotheosis rare, then epic (epic, then mythic after the class's second trial). Start tier 1-2 set, same set at the end of the run, better affixes.
- **Boon and curse icons** (`tools/icons/delve_runes.js`, built from the original rune stones in `tools/icons/source/`; every boon and curse has its own stone, rune, colour and motion): each school has its own stone shape, palette and animation (Edge red kite with a sweeping glint, Guard blue bastion that shimmers, Step green hexagon that bobs, Spark amber burst with flickering sparks, Mind violet orb with a turning ring, Tide teal drop with a rising wave, Curse a black thorn ring with climbing wisps), and each boon or curse wears a motif from what it does (sword, star, target, wing, shield, heart, spikes, drop, flame, eye, coin, bolt, spiral, halo, cross, skull, chain). The ids are in `rune_icons.json` (boon id -> item), read by `DelveItems` and the Remembrance codex.

## The upgrade menu, redone (0.301.0)

`RemembranceScreen` keeps the Hall's iron-and-ember look (panel, plates, ember and heat glow) and is rebuilt around what each tab is for:
- **Upgrades**: the four ranked lines as gauges, each with its own pictogram plate (heart, crossed blades, chevrons, shield), four rungs to climb, the bonus you have now and the total of all lines at the foot.
- **Classes**: a roster showing each class's real signature weapon, rank and XP bar; the three paths as lanes of rune plates; learned links carry running light.
- **Unlocks**: the one-time unlocks in a row per group; **Goals**, **Found**, **Runs** as before.
- **Icons**: `RuneIcon` draws a carved rune plate (the delve's own stone with a rune built from a stave and branches, as the boon icons) for every talent and unlock, so none repeats or borrows a vanilla item; the colour is the family (path, group or line). Nothing new is stored: the rune comes from the id.
- **Reactions**: plates lift and grow under the mouse; what you can afford pulses gold; a purchase flashes the plate and throws sparks (found by comparing the new view with the last); the Echo count rolls to its new value; a refused click shakes the button; the tab bar slides and content slides in; arrows or Q/E change tab.
