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
