# Endgame rewards: where every material comes from, and what each system is for

> **Read `../ENDGAME.md` first.** It is the current state (decided, built, blocked, open) and wins over this file where they differ. This file keeps the detailed design;
> sections 13 to 16 record what was built. Sections 1 to 12 were written 2026-11-18 as design: the parts, drops, addons, element abilities and calamity zones they
> describe are built since (sections 13 to 16); the Awakening paragraph in section 5 is **not** an agreed material (there is none).

Decided with the owner, 2026-11-18. Design only at the time of writing. Builds on `POST_AZAZEL.md` (tiers, orbs), `FAR_PRESSURE.md` (the zone rule, rings, stakes),
`DELVE_DEPTH.md` (rating bands, the rung-up item), `BEAST_ECOLOGY.md` (dens, structures) and `../beasts/HUNT.md` (parts, wounds). Resource list: the "Endgame Resource Ledger" artifact.

## 1. Fallen Gems & Affixes: kept, trimmed, forked

A private fork lives at `Groid Pack OG/FallenGemsAffixes-Groid` (branch `groid`, `upstream` = KiraKayn's repo, not pushed anywhere). LGPL code and All-Rights-Reserved art
are not a concern for a private pack.

- **Kept:** gems, tiered sockets with the Sigil of Elevation and Reinforced Gem Slate, entity affixes (the Delve mutator pool), Fabled and its Reforging Table.
- **Removed:** the seven augments (`maxAugmentSlots` and `fabledAugmentDropChance` default 0), the Ascension, Erasure, Severance, Transmutation, Confluence and Prismatic sigils,
  the universal boss loot (Fabled and rarity materials now come only from our own code), the Gem Case and Ender Gem Case recipes.
- **Open:** the ~25 Iron's Spellbooks and 13 Celestisynth gems are inert in this pack. They are to be re-themed onto what the pack has (Apothic Attributes, Cataclysm, Alex's Caves),
  keeping each gem's element. Show the "gem, new bonus" list first. Untested in game: the trimmed fork, and that a world loads with the augment code idle.

## 2. The frame: one dimension, one rung

| Dimension | Far border | Orb | Memory run pays |
|---|---|---|---|
| Overworld | 25,000 | Artifact | Artifact Shards |
| Nether | 15,000 | Heirloom | Core of the Family |
| End | 10,000 | Esoteric | Galactic Core |

The gate is **danger, not a lock** (owner, 2026-11-18). Each dimension is harder than the one before; Far Pressure applies to all three far zones from day one. The Wanderer's
Ascended Coin trade for Artifact and Ancient material is closed. Spill-down and the rung-up item are as in `DELVE_DEPTH.md` section 4.

## 3. What each system is for

| System | Pays | Point |
|---|---|---|
| Far lands | The orb, beast parts, maps to dens | The open, unscripted test; find, endure, extract |
| Memory runs | The rung's material, eye-gem reagents | Authored mechanics, safe to retry |
| Beasts | Parts | Break the part to get the part (section 4) |
| Delve | Dust, materials to Ancient, gems, Rebirth sigils, Awakening | The big mechanic (section 5) |
| Mythic bosses | Fabled only | Unchanged |
| A new Memory skill tree | Points from bosses and Delve missions | Section 6 |

## 4. Beast parts: break it to get it

- A beast's part (foreleg, hindleg, horn, wing, tail, special) drops as an item when **that part is broken or severed**, only to the player who dealt the break.
- Each beast has its own part set, so hunting one by name means wanting its parts, and clearing the Field Guide means hunting them all.
- **Attune:** a part biases the next reroll toward its beast's affix family. A full set from one beast unlocks that beast's **Primordial affix** (far-only, new rungs).
- **Craft:** a long hunt's worth of parts crafts a beast set (armor or weapon) with set bonuses, separate from the reforge ladder.
- Dens hold no chests. A part is proof of the kill. Open: the exact part-to-item table, and how a craft set sits against the Far Pressure clamp.

## 5. Delve: Awakening

Deep Delve clears let a player **awaken a Simply Swords weapon into its Esoteric form**, paid in Echoes plus a new Delve-only material. The awakening is skill-expressed (it
follows clears, not rolls) and separate from the reforge ladder and Fabled. The Delve still feeds the bulk faucet (dust, materials to Ancient, gems, sigils).
Open: which weapons, each form's mechanic, the material's name and count.

## 6. A general Memory skill tree

A permanent tree (not Delve-only) that earns points from boss kills and Delve missions, so every boss and mission counts toward one progression. Open: the tree's shape,
what a point buys, and whether Remembrance's Echoes feed it or stay separate.

## 7. Exploring past the border

Already designed, to be built in this order of value: player-built outposts (safe zone and extraction), Hunters' Outposts (a map to the nearest den), natural landmarks
(Fossil Ridge, Beast Graveyard, the Sinkhole, Calving Grounds), calamity signs and landmarks, ring rules, the Revenant on an unsecured haul and the totem lockout, contracts
(Bountiful) and the first-discovery ledger. See `FAR_PRESSURE.md` sections 1-5 and `BEAST_ECOLOGY.md` section 6.

## 8. Beast classes and the part table (decided 2026-11-18)

Classified by the owner from the model sheets (Beast Classifier artifact). Unmarked rows kept the suggested class. 56 creatures.

| Class | Count | Pays |
|---|---|---|
| **Lesser** | 7: Bulldrome, Popo, Springbug, Spit Bug, Hercules Beetle, Mantis, Basilisk | Two common parts (a hide and a fang or claw). No gem. |
| **Beast** | 29 | Four to five parts by kind, plus its **element gem** (purity by variant and difficulty). A full set of one beast's parts unlocks its Primordial affix. |
| **Calamity** | 20 | Three to four unique parts and its **own gem**. Some roam; others keep signs, a landmark and a fight of rounds. |

**Parts are by kind, per body plan** (HUNT.md section 1.1). Item name is `<Beast> <Kind>`; the **Signature** part is the special kind and is what Attunement leans on.
Body plans: quadruped (head, foreleg, hindleg, tail), biped (head, arm or claw, leg, tail), winged (adds wing), serpent or aquatic (head, fin or coil, tail), arthropod (head, claw or pincer, carapace).

### Beasts: element and signature part

| Beast | Dim | Element | Signature part |
|---|---|---|---|
| Arzuros | OW | Nature | Honey Gland |
| Great Jagras | OW | Nature | Gullet Sac |
| Rhenokaika | OW | Nature | Horn |
| Anjanath | OW | Fire | Nose Crest |
| Rathalos | OW | Fire | Wing Membrane |
| Uragaan | Nether | Fire | Jaw Slab |
| Zinogre | OW | Lightning | Thunder Sac |
| Khezu | OW | Lightning | Shock Gland |
| Barioth | OW | Ice | Ice Fang |
| Blangonga | OW | Ice | Fang Tusk |
| Leivekilth | OW | Ice | Frost Heart |
| Zamtrios | OW | Ice | Ice Crest |
| Plesioth | OW | Water | Tail Fin |
| Somnacanth | OW | Water | Dream Gland |
| Basarios | OW | Stone | Ore Core |
| Tetsucabra | Nether | Stone | Tusk |
| Rakoth | OW | Stone | Hammer Claw |
| Barroth | OW | Swamp | Mud Crown |
| Jade Barroth | OW | Swamp | Jade Crown |
| Jyuratodus | OW | Swamp | Mud Fin |
| Great Girros | OW | Swamp | Venom Fang |
| Emperor Scorpion | OW | Swamp | Venom Stinger |
| Torvosaurus | OW | Blood | Maw Plate |
| Manticore | Nether | Blood | Barbed Tail |
| Skrythe | OW | Wind | Wing Spine |
| Stratoshark | OW | Wind | Dorsal Blade |
| Nargacuga | OW | Shadow | Tail Spike |
| Rhyza | OW | Shadow | Burrow Claw |
| Nightmare | End | Ender | Void Pearl |

Eleven element gems for Beasts (Nature, Fire, Lightning, Ice, Water, Stone, Swamp, Blood, Wind, Shadow, Ender). **Holy** is held back for Calamities. The ~38 gems dead in this pack are re-themed
onto these, reusing their art. Beast and part names above are placeholders for the owner's review.

### Calamities (20): a Prime gem and a unique gem (decided 2026-11-18)

Each calamity pays **both**: a **Prime** gem of its element (top purity, fusable like any element gem) and its **own unique gem**, plus three or four unique parts.
Eight unique gems are Fallen's Cataclysm boss gems, repurposed: they no longer drop from the Cataclysm bosses (the fork removes their loot modifiers) and are re-themed to the calamity they are given to,
keeping their art and a bonus that fits it. Twelve more come from the dead Iron's Spellbooks and Celestisynth gem art, re-themed.

| Calamity | Unique gem (renamed) | Source gem and art | Fits because |
|---|---|---|---|
| Vissiyah | Brood Ember of Vissiyah | Infernal Overlord | blazing brand, permanent fire |
| Titanoserpant | Coil-Storm Pearl | Howling Storm | wetness, speed, storm sea |
| Kraken | Kraken's Ink Stone | Ruler of the Abyss | abyssal curse and fear |
| Grugantuar | Grugantuar Core | Void Guardian | toughness, knockback resistance |
| Anguirus | Amethyst Shellheart | Withered Sentinel | armor, damage reduction, shell |
| Kinghog | Blackstone Heart of Kinghog | Guardian of Hell | monstrous, damage reduction, health |
| Caligan | Fossil Marrow of Caligan | Blood Tyrant | bone fracture, stun, all stats |
| Dragan | Dragan's Saberstone | Fallen Warrior | cold damage, dodge, current-health damage |
| Lucimus | Starfall Core of Lucimus | Divine Stone | Holy, the star |
| Nostarion | Blossom Singularity | Nyxite Crystal | cherry grove, black hole |
| Nectra | Royal Honeycomb | Verdanite Shard | honey and mana, the swarm |
| Nectra (fish) | Nectra's Royal Pearl | Abyssal Pearl | the sea form |
| Titano Salmon | Tidal Heart of the Salmon | Thunderheart Fragment | geysers, tidal wall |
| Skewdan | Skewdan's Watching Eye | Voidmancer's Eye | (Skewdan's own kit to confirm) |
| Grumpzilla | Sculk Resonator | Power Eldritch | sculk, sonic roar |
| Anglopine | Lure Amber of Anglopine | Emberheart Shard | lure, quills, sand |
| King Gumborah | Gumdrop Core of Gumborah | Spell General | gum, three colours |
| Jet Oxuwar | Afterburner Core of Oxuwar | Spell Fire | rockets, afterburner |
| King (Antarchy) | Sovereign's Frostvein | Frostvein Crystal | frost and fire crown |
| Queen (Antarchy) | Queen's Tear | Hemolith Shard | her tears, the hive |

The first eight are Fallen's Cataclysm boss gems; the other twelve are the dead Iron's Spellbooks and Celestisynth gems, kept for their art (matched by colour and theme). **Renamed in the fork**
(lang only, commit `8912a0b`). **Not done:** the twelve dead-pool gems still carry their original conditions (Iron's Spellbooks and Additional Attributes), so they do not load; each needs its
conditions removed and a bonus rewritten from what this pack has (list to be shown first). The Cataclysm bosses' own gems from Apotheotic Additions (Ignis, Leviathan and others) are untouched.

### Fusion Altar

A new station (decided 2026-11-18), not the Gem Cutting Table. Two element gems of the same purity fuse into a curated hybrid (Fire + Ice = Steam, Lightning + Water = Storm, Fire + Stone = Magma,
Swamp + Blood = Plague, Ice + Ender = Void-frost, Nature + Holy = Bloom ...). Hybrids have no other source. Open: where the altar is built (a far-lands outpost, the Memory Hall, or crafted anywhere), and the fusion list.

## 9. Beasts locked (owner, 2026-11-18)

- **Every beast always drops its material** (element gem). Parts are a second, hunted layer on top, never a replacement.
- **Part trait = kind x element** (kind sets the stat, element the flavor); Signature parts feed Attunement. Parts are not only a weakening: they are also addons, Attune fuel and calamity set pieces (open: exact use).
- **Breaking is a meter, not a health bar.** Each part has a rupture meter that fills per hit (by damage) and **decays every tick**, so it breaks only under fast, sustained, aggressive attack; chip damage never breaks it. A part drops only on a deliberate break, to the player who broke it. Never on a plain kill.
- **Fusion Altar is in the Memory Hall.** Fusion costs gem dust scaled by purity; top purity needs a Prime gem.
- **No Gem Codex.** The gems themselves are the reward.
- **Sockets (this pack's datapacks, not stock):** Ancient 3, Artifact 4, Heirloom 5, Esoteric 5, Fabled 6. Tiered sockets only on Artifact and above (the Ancient sockets are the old, untiered kind).
- **Calamity slot:** its own section, separate from the sockets, takes only calamity gems: Artifact 1, Heirloom 1, Esoteric 2, Fabled 3.
- **Each calamity gets an armor set** from its own parts, and still drops its Prime and unique gems (open: section below).
- Open: the rupture numbers, kind-to-stat table, resonance thresholds (sockets are 4 to 6, so 2/4/6 may fit after all), the fusion list, calamity set rarity and models.
- **Rupture meter (decided):** fills by damage, about 3 s of sustained pressure, a combo bonus for hits inside 2 s, decays each tick after a short grace period, scaled by beast tier.
- **Calamity sets (decided):** an armor set like any boss set (`ARMOR_POWERS.md`, "Making a set"), no "base set". A full set gives that calamity's own 3 to 4 moves (X, Y, mouse 4, mouse 5). Made at a smithing table from **the calamity's upgrade template + Artifact material + netherite armor or any other calamity/boss armor piece**, so players swap between sets with a template and **keep every stat, gem and enchant**. The **template always drops**, as boss templates do. Not started: moves, recipes, models.

## 10. Beasts: everything decided so far (2026-11-18)

**Classes (56 creatures):** Lesser 7 (two common parts, no gem), Beast 29 (4 to 5 parts by kind + its element gem), Calamity 20 (3 to 4 unique parts, a Prime gem of its element and its unique gem, plus its upgrade template: no set drops, the set is crafted from the template).
**Drops:** every kill pays the beast's material (element gem, purity by variant and difficulty); calamities also pay the template. Parts are a separate hunted layer, only from a deliberate break, to the breaker.
**Breaking:** the rupture meter (section 9). Parts are by body plan and kind (`HUNT.md` 1.1); Signature part is the special kind.
**Part uses:** armor addon, one per armor piece (head on helmet, hide on chest, hindleg on leggings, tail or foot on boots), trait = kind x element; four parts of one beast give a set bonus; Attune biases a reroll to the beast's affix family; a full set of one beast's parts unlocks its Primordial affix (far-only). A part may be spent at the Augmenting Table to steer an affix reroll to the beast's family (same as Attune; one mechanic, not two). No Field Guide completion.
**Gems:** 11 element gems (Nature, Fire, Lightning, Ice, Water, Stone, Swamp, Blood, Wind, Shadow, Ender; Holy held for calamities); the Fusion Altar (Memory Hall) fuses two same-purity gems into a curated hybrid, dust scaled by purity, top purity needs a Prime gem. Resonance (matching sockets give a bonus) designed but numbers open. No Gem Codex.
**Sockets:** Ancient 3, Artifact 4, Heirloom 5, Esoteric 5, Fabled 6 (tiered only on Artifact+). **Calamity slots** (separate, calamity gems only): Artifact 1, Heirloom 1, Esoteric 2, Fabled 3.
**Open:** kind-to-stat table, rupture numbers in code, resonance thresholds, the fusion list, part-to-item table, each calamity's moves, whether the 12 dead-pool calamity gems get bonuses, Far Pressure clamp on addons.

## 11. Scope cut and the stat table (2026-11-18)

Owner: too much for one mechanic. **Deferred until the core is built and played:** Fusion Altar and hybrids, resonance, Primordial affix, set bonus from four parts. **Core now:** every kill pays the element gem; a deliberate break pays a part; a part is an armor addon (a stat) or Attune fuel at the Augmenting Table; calamities pay a template; calamity gems and slots as in section 9.

**Addon stat by kind (Apothic Attributes and vanilla attributes; flat, small, scaled by class, Clean break only):**

| Armor piece | Part kinds | Attribute |
|---|---|---|
| Helmet | head, horn | `attributeslib:crit_chance` |
| Chestplate | hide, shell, back, body | `generic.max_health` |
| Leggings | foreleg, hindleg, arm | `generic.movement_speed` |
| Boots | tail, fin, wing | `attributeslib:dodge_chance` |

The Signature part gives no stat: it is the Attune part. The beast's element is carried by its gem, not the addon. Calamity parts give a larger value of the same attribute. All addon values count against the Far Pressure clamp.

## 12. Element gems as abilities (proposal, 2026-11-18; not decided)

**Audit** (Apotheosis 7.4.8, Apotheotic Additions 2.2.2, Fallen 2.1.5: 137 gems, 22 bonus types). 193 gem lines are plain attributes (cold and fire damage, max health, armor, toughness lead), 58 are on-hit potion effects, 37 multi-attribute, 23 enchantments, 21 drop transforms. About a third of the attribute lines name attributes the pack lacks (Iron's Spellbooks, Eidolon, Ars Nouveau, Malum, Vampirism, Additional Attributes). Live attributes nobody uses well: crit chance and damage (7 lines), dodge (5), current-HP damage (5), overheal (2), life steal (6). No element except fire and cold has its own damage attribute, so Water, Stone, Swamp, Wind, Shadow, Ender and Lightning have no identity in data. **No gem gives the wearer an active, visible ability**; the Fallen fork's active bonuses (Blood Nova, Holy Wrath, Echoing Strike, Void Hunter) use Iron's Spellbooks and sit unused.
**Proposal (revised, owner 2026-11-18: it must look cool, hit hard enough for endgame, and carry real stats).** A new gem bonus type in the fork, `fallen_gems_affixes:element_aura`, driven by a player tick handler. Every element gem gives three things: a **look** (an aura or trail on the wearer, drawn with the VFX library, `VFX.md`, not vanilla particles), an **ability** (a periodic or triggered move, its damage a share of the wearer's real hit like the armor powers, so it scales and the damage caps still hold) and **stats** (+10 / 15 / 20% attack damage on weapons at epic / mythic / ancient, plus an element stat on armor). More sockets of one element shorten its cooldown and widen it: resonance with no extra rule.

| Element | Look | Ability | Armor stat |
|---|---|---|---|
| Lightning | crackling arcs around the body, a lightning trail when sprinting | Stormcaller: bolts strike foes near you every few seconds and chain | attack speed, crit chance |
| Fire | embers and a heat shimmer | Pillars: columns of fire erupt under foes in a ring | fire damage, armor |
| Ice | frost halo, icy breath, ice trail underfoot | Glacier: spikes erupt in a line and freeze what they hit | cold damage, toughness |
| Water | a ring of water, a wet sheen | Tidal Wave: one huge wave sweeps forward, lifts and throws foes | max health, healing received |
| Stone | orbiting rock shards | Quake: a ringed shockwave, rocks thrown up | armor, knockback resistance, damage reduction |
| Swamp | green spore haze | Pestilence: a plague on foes in range that ticks a share of their health and spreads when one dies | max health, armor pierce |
| Nature | petals and vines | Verdant Surge: roots erupt, hold foes fast, and mend you and allies | healing received, regeneration |
| Blood | blood motes, a crimson streak | Crimson Tithe: drains foes near you, heals you, kills refill it | life steal, overheal |
| Wind | spiralling gusts, a speed streak | Cyclone: a tornado that follows you, throws foes into the air; air dash | move speed, dodge |
| Shadow | black afterimages when you move | Umbral Clones: afterimages strike with you; a dodge turns you unseen, the next blow crits | crit damage, dodge |
| Ender | rift motes, purple distortion | Rift: portals open under foes and drag them in; a heavy hit blinks you away | armor pierce, max health |

Open: the cooldown and damage share of each ability, the look of each (shown first), Far Pressure's cap on the +% damage.

**Built (2026-11-18, `gear/gem/`, `tools/gen_gem_vfx.py`; the fork's `tools/element_gems.py`).** All eleven abilities run in Groid World (a worn gem is read from `affix_data.gems` of the armor and hands), each with its aura and 2 to 4 effect files (`vfx/gem/<element>/`). Cooldowns: lightning 8 s, fire 12, ice 8, water 15, stone 8, swamp 15, nature 15, blood 12, wind 10, shadow 12, ender 15; purity (epic, mythic, ancient) is +20% damage and -10% cooldown a step; each further gem of one element -8% cooldown (floor 40%) and +5% reach (cap 30%). **Damage is a percent of the wearer's real hit per blow, never a share of the foe's health** (`gem.<element>` in `groidcinematics-moves.json`, retune with `/groid moves set`); Pestilence ticks 33% of a hit a second for 6 s and spreads once. The gem JSONs give +10/15/20% attack damage on weapons (arrow damage on bows) beside the element's stat, and an element stat on chest and boots. Dev: `/groid gem give|cast|clear`. Tested on the bridge: all eleven fire, draw and hurt; lightning's cooldown measured at about 8 s. Not tested: with real socketed gems (Apotheosis is not in the dev client), Rift's escape, resonance.

## 13. Parts built (2026-11-19)

**Drops:** every broken part (head, body, arms, legs, tail, wing) pays one `beast_part` to the breaker; the stack carries the beast, the part, its class and its model `bones`. **Icon:** the part's own 3D model (`PartRenderer`: the beast's GeckoLib model cut to those bones, in its skin; a bone for a beast whose renderer is not GeckoLib's). **Addon:** armor on the left of an anvil, a part on the right (1 part, 3 levels), one addon a piece (`BeastAddon`): head to the helmet (crit chance), body to the chestplate (max health), legs and arms to the leggings (movement speed), tail and wing to the boots (dodge chance); +3/5/10% crit and dodge, +2/4/10 health, +2/4/8% speed for lesser/beast/calamity (placeholders; the Far Pressure clamp is not applied).
**What a broken part costs the beast** (`BeastBreaks`, on top of the Hunt's reel, limp and lost moves): head: bites, grabs and charges 40% weaker, it fixes on whoever hurt it last (sight +50%) and its other blows hit 10% harder; fore leg or arm: claws, slams and strikes 35% weaker, 6% slower; hind leg: charges and pounces 40% weaker, 12% slower; tail: tail blows half, 3% slower; wing: wing claws 30% weaker, 8% slower; body: every blow 10% weaker, 5% slower. No blow under 35%, no slowing past 45%.
**Blood:** wounds are red (a dark-blooded beast's too, never black); hurt, wounded and broken parts drip, steadier with each state, and a break gushes (`vfx/beast/bleed`, `bleed_heavy`, `gush`, the pixel blood of Majrusz's Difficulty and Jaden's Nether Expansion: `docs/THIRD_PARTY.md`). Dev: `/groid beastpart break <part>`.

## 14. Drop audit and the part gap (2026-11-19)

**Kills** (`BeastLoot.kill`): a beast pays its element gem (purity rolls epic 60 / mythic 30 / ancient 10, placeholder); a lesser beast pays no gem; a calamity pays its unique gem, a **Prime gem** of its element at ancient purity (`element` per calamity in `beast_loot.json`: Vissiyah and Kinghog fire; Titanoserpant, Kraken and Nectra's fish form water; Grugantuar, Anguirus stone; Caligan and the Queen blood; Dragan and the King ice; Lucimus holy (`compat/spell_holy`); Nostarion ender; Nectra nature; Titano Salmon lightning; Skewdan and Grumpzilla shadow; Anglopine and Gumborah swamp; Jet Oxuwar wind) and its template. All 51 entries resolve to a real entity and every gem id to a gem file. Gems need Apotheosis, so they are untested in the dev client.
**Parts:** only a beast with a `BeastParts` layout (rupture zones) drops parts. This paragraph first said 21 of 51 with the Antarchy beasts missing: wrong, they had layouts; see section 16.
**Bleeding:** a hurt, wounded and broken part drips every 14 / 5 / 2 ticks, with bigger bursts and faster drops (`beast/bleed`, `beast/bleed_heavy`).
**Dev:** `/groid beastpart audit` (what each entry pays, to the log), `selftest` (spawns each entry, breaks every part, logs parts / broke / dropped, `[loot]`), `break <part>`, `parts`. Gem catalog artifact: claude.ai/artifact/44P63YQEbmKLU7Ygu4zugw.


## 15. The economy, as agreed (owner, 2026-11-23)

Supersedes the deleted `ENDGAME_TODO.md` (see `../ENDGAME.md`): **there is no Awakening material and no new "rung sigil".** The materials are four existing groups: (1) the rung materials Artifact Shards, Core of the Family, Galactic Core; (2) gems (11 element, 20 calamity, 19 eye); (3) attribute upgrades: the Sigil of Enhancement at the Augmenting Table, recipe unchanged; (4) socket upgrades from the Fallen mod: the Sigil of Elevation and Reinforced Gem Slate.

| Source | Pays |
|---|---|
| Beasts and calamities | element and calamity gems (kill), parts (break). Gems are hunting-only. |
| Beast parts | **Beast Essence** (below), or an armor addon. A part is one or the other. |
| Delve | the **main source of rung materials**, by rating band (not a flat rate: it is repeatable); old Apotheosis and Fallen gems, never the new ones |
| Memory bosses (one difficulty each; the `orb` in `hall.json` is the difficulty) | mostly **socket items**: Reinforced Gem Slate from every boss, the Sigil of Elevation from the hardest (Esoteric-orb) ones; little or no rung material. First win and first Ascended win only, as now. |
| Mythic bosses | Fabled only, unchanged |

**Beast Essence** (`beast_essence`, built 2026-11-23, untested): the reforging fuel of the Artifact, Heirloom and Esoteric rungs, in place of gem dust. Common to Ancient stay on dust or the Sigil of Rebirth. A beast part ground at a **grindstone** (the part alone in it) gives essence: lesser 1, beast 3, calamity 10, head and body double (placeholders, `BeastLoot.essence`). Icon is the blood-drop sprite, a placeholder for art.

**Not wired, and why**
- The live pack is Apotheosis 7.3.5 (groid5): Common to Ancient only. Artifact, Heirloom, Esoteric and their materials ship with Apotheotic Additions and the 7.4.8 swap (`../APOTHEOSIS_UPDATE.md`), which has not happened. Until it does, nothing can pay the rung materials, and there is no Artifact+ reforge for essence to fuel. In 7.3.5 the reforge menu takes dust in slot 2 (`ReforgingMenu`, `DustValues`); the essence swap for the new rungs belongs in the Apotheosis fork or the Esoteric Reforging Table.
- `memory/rewards.json` still pays 7.3.5 items (superior sigils among them, removed in 7.4.8).

## 16. Calamity parts (2026-11-23, 0.346.0)

Generic zones by body plan, as for every other beast (head, neck, body, arms, legs, wings or fins, tail, tail tip; the head is the weak zone, wings and shells armored): the 16 `KotmBeast` calamities have layouts in `BeastParts` (renderer scale per beast), and `KotmBeast` is a `BeastPartsHolder` (zones take the hits, `isPickable` false). The zones follow the one-shot it is playing (`groid$actionClip`, synced `ANIMATION`) at tempo 1, else its gait. **Verified (selftest, `/groid beastpart selftest`):** 47 of 51 table entries break every part and drop one item each; `/groid beastpart hit <part> <damage>` (new) routes a blow through a zone: Kinghog and Vissiyah lose health and break the head. Popo (lesser) got a layout and the zones.
**Light Hunt (0.347.0):** the 16 KOTM calamities have a *light* Hunt profile (`Hunt.enableLight`): their parts take wounds, break, bleed (red drips, a gush on a break) and are drawn wounded (`HuntWounds` layer in `KotmRenderer`), a broken leg or wing slows them and a broken head makes them target the one who hurt them (`BeastBreaks.tick`), and their blows are cut as a whole by what is broken (`BeastBreaks.hurt`, `blended`: fore legs and head x0.85, hind legs x0.9, body x0.92, tail and wings x0.95, floor x0.5). They never reel, stagger, flee or sleep: their own fight stays theirs. Checked live on Kinghog (red wounds on head, arm and leg, drips, slowed). The blow cut is by code, not measured. **Not done:** King and Queen (Antarchy)** keep their own six wound boxes (`RoyalWounds`): a broken head or wing now drops a part (the model's bones for the icon); **untested**. **Kraken** has its own multipart layout (tentacles) and **King Gumborah** is not a GeckoLib model (`kotm_gum_models`): neither has parts yet.

**Kraken, King Gumborah, King and Queen (0.348.0).** These keep boxes of their own, so they pay parts through `MultipartWounds` (blows counted per box; a box that takes its share of the beast's health breaks once, drops its part to whoever hurt the beast last with the model's bones as its icon, mends after a minute; no behaviour change). **Kraken:** its five Anthology boxes (tentacle arms 10%, head 7%, back head 6%, crest 6%; the mantle never). **King Gumborah** (not GeckoLib: no rig to follow): `GumZones` adds eight Forge boxes where the model's bones stand at rest (three heads, two wings, tail, two legs), turned with its body, extra to its own box (a blow on one passes to it); they do not follow a wing beat. **King and Queen:** `RoyalWounds`, as before. `/groid beastpart selftest` now breaks all of them: **all 51 table entries break every part and drop it** (the Royals and the Kraken and Gumborah by wounding each box past its pool; the real hit path was checked for Kinghog and Vissiyah only). Not done for these four: the break weakening, bleeding and wound skin of the light Hunt.

## 13. Worn beast parts v2 (owner 2026-11-29; built 0.384.0, armor and the calamity rule 0.385.0)

Builds on section 11 (`added/beast/BeastAddon`, the anvil). What the owner decided and what is built:

- **Where a part fits** (`BeastAddon.fits`): a head on the helmet; an arm, the body, a wing or a tail on the chestplate; a leg on the leggings or the boots. The stat still follows the piece (section 11 table: helmet crit, chestplate health, leggings speed, boots dodge). **A new part replaces the old one** on the anvil; the old part is lost.
- **Look** (`AddonLayer`, client): the player keeps their own armor with the part on it, in the beast's skin at rest (`PartRenderer.draw`), **bloody** (the beast's broken-part wound skin, `HuntWounds`, also on the item icon) and **bleeding** (the beasts' `vfx/beast/bleed` played on the client now and then from each worn part, `AddonClient`). Head: on the helmet, facing forward. Arm: over the player's arm. Leg: its first bone (the thigh) on the leggings, the rest (shin and foot) on the boots. **Limbs and wings are drawn on both sides** (the other side mirrored). Body: a hide over the back; tail: off the lower back; wings: at the shoulders (not yet seen in game).
- **Hunter's edge** (not elements: the calamity gems carry those): each worn part of a beast gives, against that beast (same entity type), more damage dealt, less taken, and a faster part-break meter, by class: lesser 4%, beast 6%, calamity 10% a piece, at most 60%. Measured (0.384.0, Arzuros, iron): 1 piece +10% hp taken off it, 2 pieces +31%, 4 pieces +65% (the beast's damage curve amplifies the raw +6/18/36%); a 10-point Arzuros hit 3.17 bare, 2.78 with 2 pieces.
- **2-piece**: two or more parts of one beast worn: the edge, and those pieces' slot stats, +50% (a transient attribute modifier kept each second).
- **Extra armor** (owner 2026-11-29, in place of the 4-piece signature moves, which are scrapped): each worn part adds armor points on top of its slot stat: lesser +1, beast +2.
- **No calamity parts on armor** (owner 2026-11-29): calamities have their own armor sets, so the anvil refuses their parts.
