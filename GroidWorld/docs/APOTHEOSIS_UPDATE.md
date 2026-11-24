# Apotheosis update: Artifact, Heirloom, Esoteric, Fabled, the Augmenting Table

> **2026-11-23:** the Apotheosis 7.4.8 port exists as branch `groid-7.4.8` of `Apotheosis-Groid` (worktree `Apotheosis-Groid-7.4.8`, unpushed): it builds, with the Groid patches that still apply, and has never been run. The pack is still 7.3.5. Current plan and what waits on this swap: `ENDGAME.md` section 5.

Reference for what the four new jars add and how it differs from the pack today. Nothing here is built or enabled yet. It was read from the jars' data files
and lang files (recipes, rarities, gems, set affixes, loot modifiers). **Behaviour that lives in Java (the Augmenting Table's costs, the Gem Case upgrade
costs, how sockets carry over a reforge) was not decompiled, and is marked "unverified"** so nobody builds on a guess. Companion to
`docs/proposals/POST_AZAZEL.md`, which designs how players *earn* the new tiers; this doc is only what the mods do.

Jars read (all from `Collection of Cool mods/mods/`): Apotheosis 7.4.8, Apotheotic Additions (AA) 2.2.2, Apothic Attributes 1.3.7, Fallen Gems & Affixes (Fallen) 2.1.5.

## 1. The pack today vs the new set

| | Pack now | New |
|---|---|---|
| Apotheosis | `7.3.5-groid4` | 7.4.8 (needs Placebo >= 8.6.2 and Apothic Attributes >= 1.3.5; the pack has Placebo 8.6.3) |
| Apothic Attributes | 1.3.7 | 1.3.7, **same version, nothing new** |
| Apotheotic Additions | not installed | 2.2.2 (needs only Minecraft + Apotheosis) |
| Fallen Gems & Affixes | not installed | 2.1.5 (needs Apotheosis + `fallen_lib`, see below) |
| Top rarity | **Ancient** (ordinal 5) | Ancient stays 5, then Artifact 6, Heirloom 7, Esoteric 8. Fabled is a side tier (section 4) |
| Ancient reforging | `ancientreforging` mod (own table) | AA ships Ancient and Artifact reforging recipes of its own (section 5) |
| Gems | Apotheosis' 21 | + 67 AA gems + 36 Fallen gems + 13 Iron's Spellbooks gems |

Apotheosis' own data barely changed between 7.3.5 and 7.4.8: **the 21 gems, the 81 affixes, the six rarities and the boss files are byte-identical.** What changed is
the crafting economy (sigils, slates, the Augmenting Table, section 5-6) and one removal (the `socket` affix file, section 7).

**Dependencies that decide what is live in the pack:**

- Fallen hard-requires **`fallen_lib`**, which is not in the pack and is not jar-in-jar (its jarjar holds only MixinExtras). It must be added.
- Fallen's spell content needs **Iron's Spellbooks**, which the pack does not have: the 13 ISS gems, all `compat/*` spell gems, and the staff affixes sit inert. Cataclysm is in the pack (`L_Enders_Cataclysm`), so the 8 Cataclysm boss gems are live.
- AA ships content for ~40 mods; a gem or boss whose mod is missing simply does not load. The pack has Aether, Alex's Caves, Alex's Mobs, Cataclysm, Twilight Forest,
  Farmer's Delight and Galosphere; it lacks Apothic Curios, Eidolon, Blue Skies, Undergarden, Iron's Spellbooks, Malum and most others.
- **Create is not installed**, so every `create:crushing` recipe is dead (the gem and rarity-material crushing). **Gateways is not installed**, so AA's 5 gateway arenas are dead.

## 2. The rarity ladder

| # | Rarity | Colour | Material (display name) | Natural weight | Quality | Rules (stats / abilities / sockets / durability) |
|---|---|---|---|---|---|---|
| 0-4 | Common..Mythic | | Common..Mythic material | 400/320/150/90/40 | 0..20 | unchanged from the pack |
| 5 | **Ancient** | rainbow | `apotheosis:ancient_material` | **0 in Apotheosis 7.4.8, 1 in AA** (the pack's `ancientreforging` also sets 1) | 0 / 5 | 6 stats (4 with ability backup), 4 abilities, **5 sockets** (1.0, .85, .65, .45, .25), 75% durability |
| 6 | **Artifact** | `#ec996b` | **Artifact Shards** | 5 | 8 | 2 stats, 1 ability, **4 sockets (all 100%)**, 50% durability. Fewer rolls than Ancient, but every socket is guaranteed |
| 7 | **Heirloom** | `#bd2323` | **Core of the Family** | 25 | 5 | 1 stat, 1 ability, 1 socket, 70% durability. "One very strong affix" |
| 8 | **Esoteric** | `#551097` | **Galactic Core** | **0, never rolls** | 0 | 5 stats, 5 abilities, **5 sockets (all 100%)**, 70% durability. The AA advancement text calls it "containing infinite power" |
| Fabled | **Fabled** (Fallen) | `fabled` | **Relic of the Renowned** | 0 | 0 | one rule only: `set_affix` at 100%. Declared with `ordinal: 5`, the same ordinal as Ancient |

Notes that matter for design:

- Heirloom's weight (25) is **higher** than Artifact's (5), though its ordinal is higher. Heirloom is *narrow* (one affix), not strictly stronger, and appears in
  the End as a boss-gear floor (`heirloom_enderman`, `heirloom_zombie`, `heirloom_brute`).
- **Esoteric has no source anywhere in the data.** No boss, no loot entry, no trade, no recipe produces it. `grep esoteric` over AA's bosses, minibosses and loot entries finds nothing.
  It can only be handed out by our code or a loot table we write. Its material only comes from salvaging an Esoteric item.
- Fabled's `ordinal 5` collision with Ancient is in the data. Whether the engine sorts them as equals is unverified.
- AA overrides `apotheosis:ancient` (weight 1, quality 5). Vanilla 7.4.8 gives Ancient weight 0 and quality 0, so without AA Ancient only drops from the sources that force it.
  The pack today already has the weight-1 version via `ancientreforging`.

### How the new tiers drop (AA's bosses and loot entries)

- `bosses/` has **110 boss files** across overworld, nether, end, aether, twilight, everbright/everdawn, undergarden, abyss, tropicraft, rats, astral, plus **84 minibosses**.
- Boss gear floors: 8 files floor at Ancient, 2 at Artifact, 3 at Heirloom, none at Esoteric. The End has `artifact_enderman`/`artifact_zombie` (Artifact..Heirloom) and Heirloom zombies and endermen.
- `affix_loot_entries/` (585 files): 13 floor at Ancient, **71 at Artifact**, 8 at Heirloom. Those are gear templates that can roll that rarity in each dimension's loot tier
  (basic / medium / exquisite / prime).
- 25 rogue spawners and `chests/*_spawner` loot tables (aa_spawner, ender_spawner, ...) carry the coins and extras below.
- The pack's `ancientreforging` already ships three End bosses (enderman, evoker, shulker) pinned to Ancient only, with 300+ bonus HP and attack x3.

## 3. Materials: where each comes from, where each goes

| Material | Obtained by | Spent on |
|---|---|---|
| Artifact Shards | salvaging an Artifact item (1-2); the Wandering Trader for **5 Ascended Coins** each, max 5 trades; salvaging an Esoteric Galactic Core (1-2); Create crushing (dead) | Artifact/Ancient reforging, the 19 "eye" crafted gems (4 each) |
| Core of the Family (Heirloom) | salvaging an Heirloom item (1-2); Create crushing (dead) | Nothing in the data uses it as a cost. It only salvages down to Rare material |
| Galactic Core (Esoteric) | salvaging an Esoteric item (1-2); Create crushing (dead) | Nothing uses it as a cost; salvages down to Artifact Shards |
| Relic of the Renowned (Fabled) | Fallen **universal boss loot**: a Fabled boss drops 1-2 at 15%; nothing else | Fabled Reforging Table (5 each per reforge), the table's own recipe (2), Sigil of Confluence (4) |
| Ancient material | salvaging Ancient items (1-4 in AA; 1-3 in the pack today); Wanderer Trader for 5 Ascended Coins, max 5; universal boss loot at Ancient (15%, 1-2) | Ancient/Artifact reforging, the pack's Ancient Reforging Table |
| Gem Dust | salvaging gems (Artifact gem 9-14, Heirloom 13-18, Esoteric 20-24) and by crushing | everything (slates, sigils) |

**The downward chain:** Esoteric -> Artifact -> Mythic -> Epic -> Rare -> Uncommon -> Common, one step per salvage of the *material* (1-2 each). Ancient material also salvages to Mythic.
Heirloom salvages straight to **Rare**. There is no upward conversion anywhere.

**Ascended Coin** (the Wanderer currency for Artifact/Ancient material): Apotheotic Coin (found in rogue spawners) -> **Infused Coin** at an enchanting table (Eterna 20, Quanta 10) ->
**Ascended Coin** at an enchanting table (Eterna 50, Quanta 35, Arcana 50). The trade is 5 Ascended Coins for 1 Artifact Shard or 1 Ancient material, max 5 trades per Wanderer.
**This is the cheap faucet the POST_AZAZEL proposal wants closed.**

**Gem Fused Slate** is now the base craft item: 8 slates from 8 deepslate + 1 gem dust. It replaces what Gem Dust and Dragon Breath did alone in the pack. AA adds alternative slate
recipes (Aether holystone, Blue Skies, Undergarden stone) giving 12.

## 4. Fabled: the whole system

Fabled is not "a higher rarity". It is a **set item**: a Fabled item carries one **set affix**, and wearing 2-5 pieces of the same set unlocks bonuses.

- **Material:** Relic of the Renowned. **Table:** the **Fabled Reforging Table**
  (Nether Star, 2 Relics, a Reforging Table, 2 deepslate bricks, a Netherite Block). It "sets the reforged item's rarity to Fabled and adds a Set Affix to it".
  **Cost per reforge: 5 Relics + 10 Sigils (of Rebirth) + 50 levels.**
- **Three sets**, each with 5 pieces:
  - **Trickster** (weapon + 4 armor): Shadow Clones. 2pc clones inherit max health; 3pc +speed and dodge per active clone (0.1 and 0.05 each);
    4pc a clone's death cuts affix cooldowns; 5pc killing refreshes the clone cooldown (20%), shift for extra clones. Weapon: 40% damage, 40-tick cooldown.
  - **Colossus** (shield + 4 armor): Bastion Orbs. 2pc max health from missing health per orb; 3pc survive death at max orbs for a shockwave and invulnerability;
    4pc orb gain or loss heals and boosts attack speed; 5pc at max orbs immune to negative effects and knockback, melee emits shockwaves.
  - **Deadeye** (bow + 4 armor): Focus. 2pc arrow damage and velocity per focus; 3pc a chance to not consume focus at max; 4pc more max focus and arrows hit Marked enemies harder;
    5pc killing a Marked enemy spawns a Spirit Echo you can shoot for focus.
- **Which set a Fabled item gets** depends on its loot category (weapon / bow / shield / armor slot). The data has one set affix file per slot per set. Whether the roll is random
  among eligible sets or fixed is **unverified (Java)**.
- **"Fabled sockets":** there is **no Fabled socket tier** in the data. Socket tiers are Common..Ancient plus the Catalyst socket (section 7). A Fabled item's rarity rule list contains only
  the set affix, so a Fabled item arrives with whatever sockets and affixes the *source item* already had. **Whether those survive the reforge is unverified (Java).**
- **Fabled stats** exist only on the universal boss. Its Fabled mob stat block is far above Ancient's (multiply-base max health 5.0 vs 2.5, attack 2.5 vs 1.0, armor +15 vs +8,
  toughness +10 vs +2, knockback resist 1.0, crit chance .30+, crit damage +1.0+, fire and cold damage +10, life steal .15+, **max_health_damage .10+**, armor and prot shred). See section 8.
- The Sigil of Confluence (below) and Fabled both need the Relic. They are the only two Relic sinks, so the Relic supply is the real gate to the whole system.

## 5. Reforging: how it transforms

| | Pack today (7.3.5) | New (7.4.8) |
|---|---|---|
| Currency | **Gem Dust** | **Sigil of Rebirth** (field renamed `dust_cost` -> `sigil_cost`) |
| Common | 1 material, 0 dust, 2 levels | 1 material, 0 sigil, 2 levels |
| Uncommon | 2 mat, 1 dust, 5 lvl | 2 mat, 1 sigil, 5 lvl |
| Rare | 2 mat, 2 dust, 15 lvl | 2 mat, 2 sigil, 15 lvl |
| Epic | 2 mat, 4 dust, 30 lvl | 2 mat, 4 sigil, 30 lvl |
| Mythic | 2 mat, 5 dust, 50 lvl | 2 mat, 5 sigil, 50 lvl |
| Ancient | `ancientreforging`: **3 mat, 10 dust, 125 lvl** | AA: **2 mat, 5 sigil, 150 lvl** |
| Artifact | none | AA: **2 mat, 5 sigil, 150 lvl** (same as Ancient) |
| Heirloom, Esoteric | none | **none: they cannot be reforged** |
| Fabled | none | Fallen: 5 Relics, 10 sigils, 50 lvl, at its own table |

- **Sigil of Rebirth:** 6 from `SSS / GGG / SSS` (6 gem-fused slate, 3 gem dust). It is the new mandatory reforge fuel, so reforging is now gated by slate and dust supply.
- Tables: Simple Reforging Table (Rare cap), Reforging Table (Mythic cap), the pack's Ancient Reforging Table (Ancient cap), Fabled Reforging Table (sets Fabled).
  The Reforging Table recipe is unchanged (netherite ingot, 2 Epic materials, simple table, nether bricks).
- **Open: who can reforge Artifact?** AA ships an Artifact reforging *recipe* but no table block for it, and Apotheosis' table caps at Mythic. The pack's Ancient Reforging
  table caps at Ancient. Unless the Ancient table's cap is raised in Java, **Artifact items have no table** in these four jars. **Verify in game before promising anything.**
- **Conflict to resolve:** AA's Ancient recipe (`2 / 5 / 150`) and the pack's `ancientreforging` recipe (`3 / 10 / 125`) are for the same rarity. Whichever datapack wins
  load order sets the cost. Either drop `ancientreforging` or pick on purpose.
- **Heirloom and Esoteric gear is permanent.** Whatever it rolls at drop is what the player keeps. That is a design lever: give them from our own loot with chosen affixes.

## 6. The Augmenting Table, sigils, and augments

### Augmenting Table (Apotheosis)

New block, `apotheosis:augmenting_table`. Recipe: `N / GEG / BBB` = Nether Star, 2 Mythic material, Enchanting Table, 3 polished blackstone. It needs only the `adventure` module.
It "uses Sigils of Enhancement to **augment individual affixes**". UI buttons: **Upgrade Selected Affix** (costs N x Sigil of Enhancement), **Reroll Selected Affix**
(swaps one affix for an alternative), plus the refusals "No Affix Selected", "Already Max Level", "No Alternative Affixes".
- **Sigil of Enhancement:** 4 from `GSG / SPS / GSG` (gem dust, gem-fused slate, **Mythic material** in the middle).
- Per-level sigil cost and the level cap come from config (Java): **unverified**. Read `config/apotheosis/adventure.cfg` after the first launch.
- It is a **per-affix** upgrade, which is why Fallen's **Genesis augment** forbids it ("Once socketed, this item can no longer be placed in the Augmenting Table").

### Other sigils (Apotheosis)

| Sigil | Recipe | Effect |
|---|---|---|
| Sigil of Socketing | 3 from `GDG / SSS / GAG` (dust, dragon breath, 3 slate, amethyst) | adds one socket; max 3 on an item via the `add_sockets` recipe |
| Sigil of Withdrawal | 4: slate, blaze rod, ender pearls, lava bucket, dust | removes all socketed gems |
| Sigil of Unnaming | 6: 6 slate + 3 **flint** | removes the affix name from an item |
| Sigil of Rebirth / Enhancement | above | reforge / augment fuel |

**Removed in 7.4.8:** `superior_sigil_of_socketing`, `superior_sigil_of_enhancement`, **Condensed Gem Dust**, the three **Vials** (Expulsion, Extraction, Unnaming).
Anything players hold of these either vanishes or becomes an unknown item. (Unverified: how the registry migrates; test an old world.)

### Fallen's augment system (separate from the Augmenting Table)

An **augment slot** ("Empty Inlay") is made from an **untiered socket** with the **Sigil of Ascension** (made at an enchanting table from a Sigil of Socketing, Eterna 22.5, Quanta 25, Arcana 35).
Augment items go in via the `add_augment` recipe. Seven augments exist:

| Augment | Effect (values from data) | Fits |
|---|---|---|
| **Empowerment** | data value `power: 0.5`, shown as "increases socketed gem power to %sx". Looks like a nerf next to Supremacy's 1.5; **verify in game** | anything |
| **Supremacy** | affix power x**1.5** | anything |
| **Convergence** | +5% gem power per affix and +5% affix power per gem | anything |
| **Genesis** | starts at -50% affix and gem power, +5% each per boss kill. Locks the item out of the Augmenting Table | anything |
| **Malice** | 50/50 on application: *Affix Dominant* (+100% affix, -50% gem) or *Gem Dominant*. The roll is hidden until it applies | anything |
| **Cascade** | on overcrit, 35% chance for +40% damage; scales with crit chance above 100% and crit damage above 200% | sword, heavy weapon, staffs, Celestisynth |
| **Duality** | crit chance x2, crit damage -30%, on crit 50% original damage and 50% magic | same as Cascade |

- **Sigil of Severance** removes all socketed augments (from a Sigil of Withdrawal at an enchanting table). **Sigil of Erasure** removes all scroll-applied affixes (from Severance).
- **Affix Scroll:** salvaging gear yields scrolls; an anvil applies the scroll's affix to equipment of the *same rarity*. Scroll affixes cannot be rerolled.
- A level lock exists: with an augment on, the Augmenting Table refuses ("Level is locked due to Augment").

## 7. Sockets and the rest of Fallen's gear tools

- **The `socket` affix file is gone from Apotheosis 7.4.8.** In 7.3.5 it was the `apotheosis:socket` affix (display "Socketed (n)"). 7.4.8 keeps the socket *rules* in rarities but drops that file.
  **Do not assume existing socketed gear in the world survives the swap. Test with old items before pushing.** (Unverified: the replacement in Java.)
- **Tiered sockets** (Fallen `socket_tiers`): a socket can have a rarity tier that **caps the gem rarity it accepts**. Chances: Common 40%, Uncommon 30%, Rare 20%, Epic 15%,
  Mythic 10%, **Ancient 5%** (rainbow). **There are no Artifact, Heirloom, Esoteric or Fabled tiers.** Empty tiered sockets read "Empty Mythic Socket" etc.
- **Sigil of Elevation:** lifts every tiered socket to the next rarity, with a "Cannot exceed: X" hint. Craft: 4 Reinforced Gem Slate + 1 each of Common, Uncommon, Rare, Epic and Mythic material.
- **Sigil of Prismatic Conversion:** merges all (empty) sockets into one **Catalyst Socket** (cyan), with gem power **+10% per socket consumed**. Craft: Sigil of Elevation + 4 gem dust + 4 Reinforced Slate.
- **Reinforced Gem Slate:** 4 gem-fused slate + 1 dust + 4 netherite scrap around the edges.
- **Sigil of Transmutation:** moves affixes, sockets and gems onto a fresh item of the *same loot category*; the target must be bare. Craft: Withdrawal + Rebirth + Enhancement + Unnaming + slate + 4 Mythic material.
- **Sigil of Confluence:** combine two **identical** items in a Smithing Table; shared affixes merge into one stronger one, unique gems fill empty sockets, extras are lost. Neither may hold
  augments. The merge can be done **once**. Craft: Transmutation + 4 Relics + 4 Reinforced Slate. This is the only way to stack affix power besides augments.
- **Socketed Bonus affix** ("Socketed ... of Many Gems"): adds extra sockets to an item as a normal affix.
- **Gem Case** (`GGG / BEB / BNB` with a Gem Cutting Table and an Ender Chest) stores gems. It has a button "Upgrade 2 X gems to Y" costing materials. The **Ender Gem Case**
  ("Gem Case of House Fabergé") is the Gem Case enchanted at Eterna 50, Quanta 100, Arcana 45. **Costs and capacity: unverified (Java).**

## 8. Mob affixes and the universal boss (Fallen)

Fallen turns *every* mob into a possible boss. `universal_boss.json`:

- **Tier chance per mob:** Common 6%, Uncommon 5%, Rare 4%, Epic 3%, Mythic 2%, **Ancient 1%, Fabled 0.5%**. Gear bonus per tier up to +2% at Fabled.
- **By dimension:** Overworld Common..Rare; Nether Rare..Epic; **End Epic, Mythic, Ancient, Fabled**. So Ancient and Fabled are End-only.
- **Gear affixes** the mob wears: Berserker, Afflicted, Fortify, Adaptive (Adaptive only at Ancient and Fabled).
- **16 entity affixes** a boss rolls (mob modifiers, `entity_affixes/`): Enrage, Thorns, Regeneration, **Phase, Fear Aura, Undying, Pack Leader, Soul Drain, Shadow Step, Arcane Shield,
  Executioner, Colossus, Overload, Predator, Apex, Hunter**. Ancient rolls 11 of them, Fabled all 16 at higher chance. (Berserker, Afflicted, Fortify and Adaptive are the *gear* affixes above.)
- **Stat scaling per tier** (attribute lists): Ancient mob gets multiply-base max health 2.5+, attack 1.0+, armor +8, toughness +2, knockback resist .75+, crit .18+, armor pierce 4+, plus `current_hp_damage`
  and the new `fallen_gems_affixes:max_health_damage` attribute. Fabled is a large step above (see section 4).
- **Drops** (`universal_boss_loot`): per-tier gem dust and material. Ancient: gem dust 4-8 at 25%, Ancient material 1-2 at 15%. **Fabled: only the Relic, 1-2 at 15%.** 15% chance of an enchanted book.
- Cataclysm bosses also drop their gem directly (e.g. Ancient Remnant: Blood Tyrant gem at Epic 50%, Mythic 25%, **Ancient 5%**), see section 9.

## 9. Gems

**Apotheosis' 21 gems are unchanged**, still the same six rarities. They only have values up to **Ancient**: Apotheosis' own gems cannot be Artifact, Heirloom or Esoteric.
Only AA's gems (below) carry Artifact/Heirloom/Esoteric values.

**Rarity ceilings:** Apotheosis gems and **all 36 Fallen gems stop at Ancient.** AA's 67 gems have values through Esoteric (verified: AA's midnight gem lists Uncommon..Esoteric).

**Crafted "eye" gems (AA, 19 of them).** Craft: **4 Artifact Shards + 1 Gembound Sigil (named "Sigil of Awakening") + 1 boss block + 3 boss reagents**
(only Ignis was read in full: Ignitium block + 3 Burning Ashes; the other 18 follow the same shape with their own boss items). They produce an Artifact-rarity gem tied to that boss (`weight 0`, never drops): **Cornelia, Ender Dragon, Frostmaw, Harbinger,
Hydra, Ignis, Leviathan, Lich, Maledictus, Monstrosity, Naga, Remnant, Slider, Snow Queen, Sunbird, Ur-ghast, Warden, Wither, Wroughtnaut.** The **Gembound Sigil** itself is
`sigil_of_awakening`: 4 items from the `slate_reagents` tag, 4 gem dust, 2 sculk and 1 gem-fused slate.

## 9a. Gem lists (generated from the jar data)

Top value = the highest rarity that has values in the gem file. Dimensions = where it can naturally drop (blank = any). "Live" = every mod its condition names is in the pack today (Iron's Spellbooks and Apothic Curios are not).

### Apotheotic Additions gems (67)
Weight 0 means never drops; the `crafted/*` gems are made at a crafting table from Artifact Shards.

| Gem | Min rarity | Weight | Top value | Dimensions | Live in pack? |
|---|---|---|---|---|---|
| aether/aether | mythic | 1 | esoteric | the_aether | yes |
| aether/candied | rare | 5 | esoteric | the_aether | yes |
| aether/purity | rare | 5 | esoteric | the_aether | yes |
| aether/zanite_alchemist | rare | 5 | esoteric | the_aether | yes |
| blue_skies/arachnarch | rare | 7 | esoteric | everdawn, everbright | no: needs irons_spellbooks, apothiccurios, blue_skies |
| blue_skies/blue_skies | rare | 5 | esoteric | everdawn, everbright | no: needs blue_skies |
| blue_skies/horizonite_alchemist | rare | 5 | esoteric | everdawn, everbright | no: needs blue_skies |
| blue_skies/twin_magi | rare | 7 | esoteric | everdawn, everbright | no: needs eidolon, irons_spellbooks, apothiccurios, blue_skies |
| blue_skies/ventium_alchemist | rare | 5 | esoteric | everdawn, everbright | no: needs blue_skies |
| bumblezone/bee_queen | uncommon | 7 | esoteric | the_bumblezone | no: needs the_bumblezone |
| bumblezone/hive | rare | 7 | esoteric | the_bumblezone | no: needs irons_spellbooks, apothiccurios, the_bumblezone |
| crafted/cornelia | artifact | 0 | esoteric | none (crafted) | yes |
| crafted/ender_dragon | artifact | 0 | esoteric | none (crafted) | yes |
| crafted/frostmaw | artifact | 0 | esoteric | none (crafted) | no: needs mowziesmobs |
| crafted/harbringer | artifact | 0 | esoteric | none (crafted) | yes |
| crafted/hydra | artifact | 0 | esoteric | none (crafted) | yes |
| crafted/ignis | artifact | 0 | esoteric | none (crafted) | yes |
| crafted/leviathan | artifact | 0 | esoteric | none (crafted) | yes |
| crafted/lich | artifact | 0 | esoteric | none (crafted) | no: needs eidolon |
| crafted/maledictus | artifact | 0 | esoteric | none (crafted) | yes |
| crafted/monstrosity | artifact | 0 | esoteric | none (crafted) | yes |
| crafted/naga | artifact | 0 | esoteric | none (crafted) | yes |
| crafted/remnant | artifact | 0 | esoteric | none (crafted) | yes |
| crafted/slider | artifact | 0 | esoteric | none (crafted) | yes |
| crafted/snow_queen | artifact | 0 | esoteric | none (crafted) | yes |
| crafted/sunbird | artifact | 0 | esoteric | none (crafted) | no: needs mowziesmobs |
| crafted/ur-ghast | artifact | 0 | esoteric | none (crafted) | yes |
| crafted/warden | artifact | 0 | esoteric | none (crafted) | yes |
| crafted/wither | artifact | 0 | esoteric | none (crafted) | yes |
| crafted/wroughtnaut | artifact | 0 | esoteric | none (crafted) | no: needs mowziesmobs |
| curios/reinforced | uncommon | 3 | esoteric | any | no: needs apothiccurios |
| curios/twisted | uncommon | 3 | esoteric | any | no: needs apothiccurios |
| curios/vitalic | uncommon | 3 | esoteric | any | no: needs apothiccurios |
| midnight/darkheart | rare | 7 | esoteric | the_midnight | no: needs ars_nouveau, apothiccurios, midnight |
| midnight/midnight | rare | 7 | esoteric | the_midnight | no: needs midnight |
| modded/amber | rare | 1 | esoteric | overworld | yes |
| modded/archmage | rare | 5 | esoteric | any | no: needs ars_nouveau |
| modded/armor | - | 7 | esoteric | any | yes |
| modded/ars_mana | - | 4 | esoteric | any | no: needs ars_nouveau |
| modded/bloodcaster | rare | 3 | esoteric | any | no: needs eidolon, irons_spellbooks, apothiccurios |
| modded/cataclysm | rare | 3 | esoteric | the_end, the_nether | yes |
| modded/depths | epic | 1 | esoteric | overworld | yes |
| modded/draconic_legacy | uncommon | 5 | esoteric | overworld | no: needs iceandfire |
| modded/dracula | rare | 2 | esoteric | any | no: needs vampirism |
| modded/engineer | rare | 5 | esoteric | any | no: needs enderio |
| modded/felfire | uncommon | 3 | esoteric | any | no: needs born_in_chaos_v1 |
| modded/flesh | uncommon | 5 | esoteric | overworld, the_nether | no: needs biomancy |
| modded/flux | rare | 2 | esoteric | the_end | no: needs cofh_core, thermal |
| modded/heartland | epic | 1 | esoteric | overworld | yes |
| modded/hearty | - | 5 | esoteric | any | yes |
| modded/marrow | uncommon | 5 | esoteric | overworld, the_nether | no: needs biomancy, eidolon, irons_spellbooks, apothiccurios |
| modded/midas | epic | 5 | esoteric | the_end | yes |
| modded/mystic | rare | 3 | esoteric | any | no: needs eidolon, irons_spellbooks, apothiccurios |
| modded/rat_chef | uncommon | 3 | esoteric | any | no: needs eidolon, rats |
| modded/safari | rare | 7 | esoteric | any | yes |
| modded/soultwisted | rare | 7 | esoteric | any | no: needs eidolon |
| modded/thermal | uncommon | 5 | esoteric | overworld | no: needs cofh_core, thermal |
| modded/uranium | rare | 3 | esoteric | any | yes |
| modded/weeping_well | epic | 1 | esoteric | overworld | no: needs malum |
| modded/witch_queen | uncommon | 5 | esoteric | moon, mars, mercury, venus, glacio | no: needs eidolon, ad_astra |
| modded/witherstorm | rare | 2 | esoteric | any | no: needs witherstormmod |
| otherside/sculk | rare | 7 | esoteric | the_aether, otherside | no: needs apothiccurios, deeperdarker |
| twilight/umbral_matrimony | rare | 7 | esoteric | the_aether, twilight_forest | no: needs apothiccurios |
| twilight/wildheart | rare | 7 | esoteric | the_aether, twilight_forest | no: needs apothiccurios |
| undergarden/decay | rare | 5 | esoteric | undergarden | no: needs undergarden |
| undergarden/forlorn | rare | 7 | esoteric | undergarden, overworld | no: needs irons_spellbooks, apothiccurios, undergarden |
| undergarden/undergarden | rare | 5 | esoteric | undergarden | no: needs undergarden |

### Fallen gems (36)
The 8 `boss_gems` also drop directly from Cataclysm bosses.

| Gem | Min rarity | Weight | Top value | Dimensions | Live in pack? |
|---|---|---|---|---|---|
| boss_gems/blood_tyrant | epic | 0 | ancient | any | yes |
| boss_gems/fallen_warrior | epic | 0 | ancient | any | yes |
| boss_gems/guardian_of_hell | epic | 0 | ancient | any | yes |
| boss_gems/howling_storm | epic | 0 | ancient | any | yes |
| boss_gems/infernal_overlord | epic | 0 | ancient | any | yes |
| boss_gems/ruler_of_abyss | epic | 0 | ancient | any | yes |
| boss_gems/void_guardian | epic | 0 | ancient | any | yes |
| boss_gems/withered_sentinel | epic | 0 | ancient | any | yes |
| compat/arcane_catalyst | rare | 10 | ancient | any | no: needs irons_spellbooks |
| compat/divine_stone | rare | 10 | ancient | any | no: needs irons_spellbooks |
| compat/emberheart_shard | rare | 10 | ancient | any | no: needs irons_spellbooks |
| compat/frostvein_crystal | rare | 10 | ancient | any | no: needs irons_spellbooks |
| compat/hemolith_shard | rare | 10 | ancient | any | no: needs irons_spellbooks |
| compat/iceandfire/abyssal_pearl | common | 2 | ancient | any | yes |
| compat/iceandfire/hydra_scale | common | 0 | ancient | any | no: needs iceandfire |
| compat/iceandfire/yggdrasil | common | 1 | ancient | any | no: needs iceandfire |
| compat/nyxite_crystal | rare | 10 | ancient | any | no: needs irons_spellbooks |
| compat/power_eldritch | - | 5 | ancient | any | no: needs irons_spellbooks |
| compat/spell_blood | epic | 5 | ancient | any | no: needs irons_spellbooks, additional_attributes |
| compat/spell_eldritch | epic | 5 | ancient | any | no: needs irons_spellbooks, additional_attributes |
| compat/spell_ender | epic | 5 | ancient | any | no: needs irons_spellbooks, additional_attributes |
| compat/spell_evocation | epic | 5 | ancient | any | no: needs irons_spellbooks, additional_attributes |
| compat/spell_fire | epic | 5 | ancient | any | no: needs irons_spellbooks, additional_attributes |
| compat/spell_general | mythic | 5 | ancient | any | yes |
| compat/spell_holy | epic | 5 | ancient | any | no: needs irons_spellbooks, additional_attributes |
| compat/spell_ice | epic | 5 | ancient | any | no: needs irons_spellbooks, additional_attributes |
| compat/spell_lightning | epic | 5 | ancient | any | no: needs irons_spellbooks |
| compat/spell_nature | epic | 5 | ancient | any | no: needs irons_spellbooks, additional_attributes |
| compat/thunderheart_fragment | rare | 10 | ancient | any | no: needs irons_spellbooks |
| compat/verdanite_shard | rare | 10 | ancient | any | no: needs irons_spellbooks |
| compat/voidmancers_eye | rare | 10 | ancient | any | no: needs irons_spellbooks |
| hallowed_relic | epic | 1 | ancient | any | no: needs irons_spellbooks |
| hemophage_core | epic | 1 | ancient | any | no: needs irons_spellbooks |
| paradox | epic | 1 | ancient | any | yes |
| ragnarok | common | 1 | ancient | any | yes |
| void_hunter | epic | 1 | ancient | any | no: needs irons_spellbooks |

### Iron's Spellbooks school gems (13, Fallen)
All inert without Iron's Spellbooks.

| Gem | Min rarity | Weight | Top value | Dimensions | Live in pack? |
|---|---|---|---|---|---|
| blood | - | 5 | ancient | any | yes |
| cast_time | - | 5 | ancient | any | yes |
| cooldown | - | 5 | ancient | any | yes |
| ender | - | 5 | ancient | any | yes |
| evocation | - | 5 | ancient | any | yes |
| fire | - | 5 | ancient | any | yes |
| holy | - | 5 | ancient | any | yes |
| ice | - | 5 | ancient | any | yes |
| intelligent | - | 5 | ancient | any | yes |
| lightning | - | 5 | ancient | any | yes |
| nature | - | 5 | ancient | any | yes |
| spell_resist | - | 5 | ancient | any | yes |
| summoning | - | 5 | ancient | any | yes |


## 10. What would change in the pack if we adopt it

1. **Add** Apotheosis 7.4.8, Apotheotic Additions, Fallen, and `fallen_lib`. **Remove** Apotheosis 7.3.5-groid4. The `-groid4` build carries pack patches; re-apply whatever they were
   (unverified: the data files match stock, so the patches are in Java or config).
2. **Decide the Ancient Reforging mod.** AA's own Ancient recipe makes it redundant, but Apotheosis' table caps at Mythic, so the extra table might still be needed. Test before removing.
3. **Close the cheap faucets:** the Wanderer `ancient_material` and `artifact_shards` trades (each 5 Ascended Coins, max 5), and the End's 0.5% Fabled roll.
4. **Esoteric and Heirloom have no sources.** Plan them as hand-built rewards, since a datapack can add a boss or loot entry.
5. **Pack-live gems** (mods present): Aether (4), Alex's Caves (amber, depths, uranium), Alex's Mobs (safari), Cataclysm boss gems (8) and Cataclysm crafted eyes (Harbinger, Ignis, Leviathan, Maledictus, Remnant),
   Twilight Forest crafted eyes (Hydra, Naga, Snow Queen, Ur-ghast), Aether Slider, Ender Dragon, Monstrosity, Warden, Wither, plus the generic ones (armor, hearty, midas, Ragnarok, Paradox, Abyssal Pearl).
6. **Risks:** removed 7.3.5 items (superior sigils, vials, condensed dust, socket affix) in existing worlds; the Ancient/Fabled ordinal clash; the missing Artifact table; Fallen needs `fallen_lib`.
7. Re-check `boss_damage_caps.js` and the Obliterator fights: the new gem and affix attributes (`max_health_damage`, `current_hp_damage`, `armor_shred`) change what a hit can do to a boss.

## 11. What I could not verify (all Java side)

- Augmenting Table: per-level sigil costs, the cap, the reroll rules.
- Whether a Fabled reforge keeps sockets, gems and existing affixes; how a set is chosen.
- Gem Case: capacity and upgrade costs. Socket carry-over after the 7.3.5 -> 7.4.8 socket-affix removal.
- Who reforges Artifact items. Whether Fabled and Ancient (both ordinal 5) interact badly.
