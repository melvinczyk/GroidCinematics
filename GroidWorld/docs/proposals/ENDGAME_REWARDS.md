# Endgame rewards: where every material comes from, and what each system is for

Decided with the owner, 2026-11-18. Design only; nothing here is built. Builds on `POST_AZAZEL.md` (tiers, orbs), `FAR_PRESSURE.md` (the zone rule, rings, stakes),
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
| **Calamity** | 20 | Three to four unique parts and its **own gem**. Never roams: signs, a landmark, a fight of rounds. |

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
