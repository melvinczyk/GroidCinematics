# Reward ledger: every resource the new systems need, where it comes from today, what is missing (2026-11-20)

Replaces the first `BOSS_REWARDS.md` draft (deleted: it invented a tier table instead of starting from the resources the systems already require).
Sources read: `ENDGAME_REWARDS.md`, `ENDGAME_TODO.md`, `POST_AZAZEL.md`, `DELVE_DEPTH.md`, `../APOTHEOSIS_UPDATE.md`, `../WEAPON_AWAKENING.md`, `../delve/*`, `../beasts/HUNT.md`,
`rewards.json`, `beast_loot.json`. **Design only.** Counts are not proposed until the owner confirms what each system must cost.

## 1. The systems and what each one consumes (sinks)

| System | Status | Consumes (must be obtainable) |
|---|---|---|
| **Material ladder** Ancient > Artifact > Heirloom > Esoteric (> Fabled) | data in AA jar; our rarity files, Esoteric Reforging Table not built | rung material per reforge; the **rung sigil** (name open); Sigils of Rebirth below Ancient; levels |
| **Rung-up item** (DELVE_DEPTH 4) | proposal | one per rung, from a deep (Abyssal+) clear: the scarce gate |
| **Fabled** + Fabled Reforging Table | AA/Fallen data | Relic of the Renowned (5 per reforge, plus Rebirth sigils 10); the only Relic sinks are the table and Confluence (cut) |
| **Sockets**, tiered, Artifact+ only | data + whitelist open | Sigil of Elevation = Reinforced Gem Slate + rung material; Socketing / Superior Socketing sigils |
| **Gems**: 11 element, 20 calamity, 19 eye | element abilities built (`gear/gem/`); calamity gems written; eye gems exist | element gems (every beast kill), Prime gem + unique gem (calamities), eye reagent (matching Memory boss), gem dust (fusion, slates) |
| **Calamity slot** (separate socket, calamity gems only) | design | calamity gems; Artifact 1, Heirloom 1, Esoteric 2, Fabled 3 slots |
| **Augmenting Table** (per-affix upgrade/reroll) | exists in 7.4.8; cost curve in Java, unread | Sigils of Enhancement; proposed: plus the item rung's material (the only sink for Core of the Family and Galactic Core) |
| **Beast parts**: addons, Attune (steer rerolls) | addon built (anvil, 1 part, 3 levels); Attune not | `beast_part` items (21 of 51 beasts can drop them) |
| **Fusion Altar** (Memory Hall), hybrids, resonance, Primordial affix | deferred | two same-purity element gems + gem dust by purity; a Prime gem for top purity |
| **Weapon Awakening** (state above Simply Swords 8) | planned | Awakening material (Delve-only, name/count open) + Delve clear at a rating + the weapon |
| **Calamity armour sets** | not built | the calamity's template (always drops) + Artifact material + a netherite/boss piece |
| **Memory tree** (permanent, character-changing abilities) | shape open | points from Memory bosses and Delve missions |
| **Delve meta**: Remembrance unlocks, class talents, Hall lines | built | Echoes, class XP, Fragments (in-run) |
| **Boss armour sets** | built | boss template (always) + Godforged Pearl (Mythic material) + netherite piece |
| **Reforging Common to Ancient** | built | Rebirth sigils (6 from 6 slate + 3 dust), materials, levels |
| **Memory runs / Delve** | built | **Memory orbs** (Artifact / Heirloom / Esoteric): found 15% per far chest, far boss drops |
| **Wanderer Ascended Coin trade** | closed by decision | (removed: was the cheap Artifact/Ancient faucet) |

Note: no doc or code mentions an **"attribute upgrader"**. Nearest things: the Augmenting Table (per-affix level and reroll), the Hall lines (Vitality, Might, Haste, Resolve), the Memory
tree, and beast addons (attribute on armour). If it is a separate station, it needs its own row here, with its cost, before any source is balanced.

## 2. Where each resource comes from today (sources)

| Resource | Source today | Gap |
|---|---|---|
| Artifact / Heirloom / Esoteric material | Delve and Memory orb table (`rewards.json`); items not in the pack yet, so Mythic/Ancient fallbacks pay | **Items don't exist**; Esoteric pays Ancient x3-6 |
| Rung sigil | none | name, cost, source all open; decided: "paid by the Delve" |
| Rung-up item | none | proposal only |
| Fabled relic | none after the fork cut universal boss loot | **No source in code**: must be written for Mythic kills |
| Orb | far chests 15%; far boss drops (Mythic 3%, Ancient 10%, Artifact+ 25% in docs) | Memory first win returns the orb: no sink |
| Element gem (11) | every beast kill (purity 60/30/10 placeholder) | Fire/Water/Stone/Swamp/Wind art missing; untested without Apotheosis |
| Calamity gem + Prime gem + template | every calamity kill | gem bonuses for 12 of 20 not written |
| Eye gem reagent | the matching Memory boss | no code seen; 19 gems, 16 matching bosses |
| Beast part | a rupture break, 21 of 51 beasts | 20 calamities and 10 beasts have no layout, so they drop none |
| Gem dust | Delve and salvage | "abundant", so Rebirth is cheap (open item 10) |
| Sigils of Socketing / Enhancement / Superior | Delve table by Pact, crafting | Enhancement has no Core/Galactic sink yet |
| Reinforced Gem Slate | none | Elevation needs it; "paid by the Delve" |
| Awakening material | none | Delve-only, not named |
| Memory tree points | none | tree not designed |
| Echoes / class XP | Delve (every run, won or lost) | fine |
| Boss template | every boss kill (world); Memory pays head + loot | fine |
| Godforged Pearl | salvage, Mythic crafting | fine |

## 3. What this says about boss rewards

Bosses should not get a new tier table. They should be the **faucet for the items above that have no source**, in the places the design already assigns them:

- **Mythic (tier 5) bosses -> Fabled relics**, the one source the docs give them (`POST_AZAZEL` section 4) and the one with no code. Memory versions pay none.
- **Memory bosses -> their eye-gem reagent** and the orb's rung material (already the plan), plus **Memory tree points** once the tree exists.
- **Calamities -> their unique gem, Prime gem, template** (built), and the hard part: parts.
- **World bosses -> template + trophy** (built), plus a share of **rung sigils / rung-up items / Reinforced Gem Slate** only if the Delve cannot carry all three.
- **Far-lands bosses -> the orb** and an extra, because that is what the far border is for.

## 4. Decisions needed before any numbers (the owner's)

1. The rung sigil: name, and does Fabled use it.
2. Awakening material: name, count, stages.
3. Is there an attribute upgrader station? If so: what it raises, cost, where it sits.
4. Memory tree: shape, points per boss tier, whether Echoes feed it.
5. Which of rung-up item / Reinforced Gem Slate / Awakening material the Delve pays and which bosses pay.
6. Fabled supply: full on every repeat Mythic kill, or less.

## 5. Corrections from the jars and the fork (Apotheosis 7.4.8, Apotheotic Additions 2.2.2, Apothic Extensions 1.0.4, `FallenGemsAffixes-Groid`)

- **Apothic Extensions adds no items, recipes or materials.** It is two client screens: the **Affix Codex** (browse every affix by rarity and category) and a search box in the Attributes GUI. Nothing to source; useful as the in-game reference for what each rung's affixes are.
- **Reinforced Gem Slate is craftable now** (fork recipe `NGN/GDG/NGN`: 4 netherite scrap, 4 Gem-Fused Slate, 1 gem dust), so section 2's "no source" is wrong: its cost is netherite scrap plus slate, not a Delve drop. Decide whether to leave it craftable or gate it.
- **Sigil of Elevation is craftable now**: 4 Reinforced Gem Slate plus one each of Common, Uncommon, Rare, Epic and Mythic material. It does not use a rung material. `ENDGAME_TODO` proposed "Reinforced slate plus rung material"; the data does not do that, so a change is ours to write.
- **Fabled:** item `fallen_gems_affixes:fabled_material` (Relic of the Renowned). Table recipe: nether star, 2 Relics, a Reforging Table, 2 deepslate bricks, a netherite block. Reforge: 5 Relics, 10 Rebirth sigils, 50 levels. Source after the fork's cuts: none.
- **Artifact reforging** exists as a recipe (AA: 2 material, 5 sigils, 150 levels, same as Ancient) with **no table** that can run it; our Esoteric Reforging Table is the fix.
- **Socket tiers** (fork `socket_tiers/`): Common 40%, Uncommon 30%, Rare 20%, Epic 15%, Mythic 10%, Ancient 5% chance, plus the Catalyst socket (power per socket 0.1). No Artifact, Heirloom or Esoteric tier exists yet.
- **Gem Cutting Table** (Gem Dust + rarity materials upgrades a gem) and **Salvaging Table** (affix gear to rarity materials, gems to dust) are further sinks and sources not in the table above. Gem dust is therefore needed for cutting, slates, sigils, reforging and fusion.
- **Sigil of Awakening (AA `gemboundsigil`)** crafts the 19 eye gems; our weapon Awakening is a different thing (rename pending).
- **Coins:** Apotheotic Coin (rogue spawners), Infused, Ascended Coin (enchanting table): the Wanderer trade for Artifact and Ancient material is to be closed.
- **Reforging inputs by rarity** are unchanged from section 1 of `../APOTHEOSIS_UPDATE.md`.
- Still no "attribute upgrader" anywhere. The Augmenting Table ("uses Sigils of Enhancement to augment individual affixes") is the only upgrade station for stats.

## 6. Decided, open, and further upgrade ideas (2026-11-20)

### Decided (owner, 2026-11-18, `ENDGAME_TODO` section 1, plus built code)
- Ladder Ancient > Artifact > Heirloom > Esoteric > Fabled; Esoteric Reforging Table climbs the first three (Heirloom and Esoteric reforgeable); Fabled Reforging Table makes Fabled; Mythic bosses pay Fabled only.
- Each rung adds more of everything (own rarity files); orb tier = its own material, no spill-down; dimension is the gate, danger not a lock.
- Rung sigil is the new fuel, paid by the Delve; Rebirth stays for Common to Ancient; the Delve pays no gem dust but a meta upgrade.
- Tiered sockets only on Artifact+; old gems whitelisted to Artifact+ values; Calamity slot (Artifact 1, Heirloom 1, Esoteric 2, Fabled 3); sockets Ancient 3, Artifact 4, Heirloom 5, Esoteric 5, Fabled 6.
- Gems: 11 element (every beast kill, abilities built), 20 calamity (written, drop-less), 19 eye (Memory boss reagents); Prime gem + unique gem + template from calamities.
- Parts: break meter, drop to the breaker, armour addon (built); Attune steers rerolls. Cut for now: Fusion Altar, resonance, Primordial affix, four-part set bonus, Gem Codex.
- Calamity armour sets from template + Artifact material + a netherite/boss piece (design).
- Awakening: Simply Swords legendaries (Tempest, Shadowsting, Lichblade first), `groid_awakened` above level 8, works everywhere.
- Memory tree beside the maxed 200-point Passive tree. Wanderer coin trade closed. Solo rewards cosmetic only.

### Open
Old-gem whitelist; which legendaries awaken, what each form does, what unlocks it, its material; Memory tree shape and point costs; Augmenting Table payment and level cap (in Java, unread); rung sigil name and cost; socket tier chances for the new rungs; Elevation cost; Calamity slot pieces; far dungeons list and pay; Rebirth being cheap; Fabled supply on repeats; rename the two Awakenings; affix safety ceilings; whether Artifact has a table; whether a Fabled reforge keeps sockets and gems.

### Further upgrade ideas (none decided)
**Weapon awakening, stages.** Make `groid_awakened` a ladder, not one step: Awakened I to III, each paid by Awakening material and a harder Delve clear, adding a move, then a stronger move, then a visual form. The Runic Forge's 0-8 stays the gem-power dial; ours is the weapon's identity.
**Awakening beyond legendaries.** A boss weapon line (`gear/weapon/Weapons`) could awaken from its own boss's Memory Ascended win, so each boss weapon has a reason to return.
**Socket upgrades.** (1) Elevation by single socket instead of all at once; (2) a Socket Reforge that rerolls one socket's tier (risky, cheap); (3) Catalyst socket tuned per rung; (4) new Artifact/Heirloom/Esoteric tiered sockets with chances rising per rung; (5) a Calamity slot you can add once with a calamity template; (6) Withdrawal that returns the gem intact (the sigil exists).
**Affix upgrades.** Augmenting Table paid in Sigils of Enhancement plus the item rung's Core (a sink for Core of the Family and Galactic Core); a keep-one-affix token for climbing a rung; Attune with beast parts to bias a reroll; Delve Echoes widening the reroll's choices.
**Gem upgrades.** Gem Cutting Table with Prime gems for top purity; Fusion Altar hybrids when un-deferred; a gem's ability level raised by socketing a duplicate (resonance without a new rule).
**Armour upgrades.** Addon level 1-3 (built) extended to calamity parts at larger values; set bonus from four addons of one beast when un-deferred; Primordial affix, far-only.
**Account-wide.** Memory tree points; a Codex entry per gem or part found; Hall lines (Vitality, Might, Haste, Resolve) capped at about 15% of effective strength.

### Clarification (owner, 2026-11-20): sockets start Common, Elevation is the only way up
Tiered sockets exist only on Artifact+ gear. **Every one starts at the default Common tier** and is raised only with the socket upgrade material (Sigil of Elevation, which is made from Reinforced Gem Slate). This matches `POST_AZAZEL` section 5.1 ("Sockets start Common; only a Sigil of Elevation raises them").
Consequences to build: the fork's `socket_tiers/*.json` roll chances (Common 40, Uncommon 30, Rare 20, Epic 15, Mythic 10, Ancient 5) must not apply to Artifact+ drops (set the non-Common chances to 0 or `enabled: false` there); Elevation's own cap ("Cannot exceed: item rarity" in the fork) needs checking against the new rungs; the socket tiers above Mythic are the cost curve the Elevation recipe has to climb, so Elevation's price per step is now the main socket sink (Reinforced Slate: netherite scrap + slate + dust). This replaces the earlier open item "socket tier chance per rung at drop".

## 7. Wiring status (2026-11-20, branch `claude/materials-rewards-balance-3310c9`)

**Done**
- Memory Hall altars no longer have a boss difficulty: `hall.json` carries `orb` (artifact 11, heirloom 13, esoteric 12, the old `souls` cut-offs turned into it once); `Hall.need` reads it. `hubedit.py`, `hub2.py`, `hub3.py` follow. Compiles; the Hall/Reward/Economy test run printed no failures.
- The three rung materials **already exist** in Apotheotic Additions 2.2.2: `apotheotic_additions:artifact_material` (Artifact Shards), `heirloom_material` (Core of the Family), `esoteric_material` (Galactic Core). `rewards.json` named three ids that do not exist (`artifact_shards`, `core_of_the_family`, `galactic_core`); removed, so the real ones pay the moment AA is in the pack. The "blocked on the pack" note in `DELVE_DEPTH.md` section 4 is out of date.

**Still to wire**
1. `apotheosis:superior_sigil_of_socketing` and `superior_sigil_of_enhancement` do not exist in 7.4.8: those `rewards.json` rows pay nothing. Replace or drop (the rung sigil is the real replacement).
2. Rung sigil: item, recipe, Delve drop (open: name, cost).
3. Rung-up item, Awakening material: items and drops.
4. Fabled relic: `fallen_gems_affixes:fabled_material` has no source; add the Mythic-kill drop in our code.
5. Esoteric Reforging Table (Artifact/Heirloom/Esoteric recipes) and our rarity files; an Artifact table does not exist.
6. Socket rule: Artifact+ sockets start Common (turn off the fork's per-tier roll chances there); Elevation's cap and cost per step for the new rungs.
7. Memory boss payouts: first win pays the orb's table; add the boss's eye-gem reagent (no code seen); Memory tree points later.
8. `rewards.json` Esoteric and Heirloom tables fall back to Ancient/Mythic material if AA is absent, which spills down; decide whether to keep the fallback once AA is a hard dependency.
