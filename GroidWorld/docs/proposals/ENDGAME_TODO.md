# Endgame TODO: decisions, open questions, work (2026-11-18)

Handoff for any session picking up the endgame. Design only: **nothing here is built**. Read with `ENDGAME_REWARDS.md` (materials, beast classes, calamity gems),
`POST_AZAZEL.md` (tiers, orbs), `DELVE_DEPTH.md` (rating bands, rung-up item), `FAR_PRESSURE.md` (the zone rule and stat cap), `../APOTHEOSIS_UPDATE.md` (what the jars ship),
`../WEAPON_AWAKENING.md`, `../beasts/HUNT.md`. The owner's goal: **kill all 13 Mythic bosses**; every system feeds that.
Working pages (Claude artifacts, private, owner's account): Endgame Mechanics (every mechanic, answerable questions stored in its `answers` collection), Endgame Plan, Endgame Road.

## 1. Decided (owner, 2026-11-18)

**Ladder.** Ancient > Artifact > Heirloom > Esoteric > Fabled. The **Esoteric Reforging Table** climbs Artifact, Heirloom and Esoteric (Heirloom and Esoteric **are reforgeable**, unlike the
shipped data). The **Fabled Reforging Table** makes Fabled. The **material** sets the rarity and the cost. **Each rung adds more of everything** (own rarity files; the shipped ones are
Artifact 2 stats / 1 ability / 4 sockets, Heirloom 1 / 1 / 1, Esoteric 5 / 5 / 5, which do not fit). Mythic bosses pay Fabled only.

**Fuel.** Common to Ancient reforging keeps Sigils of Rebirth (made from slate and dust). The new rungs get **their own sigil** (name open), paid by the **Delve**. Beast parts only lower or steer the cost.
**The Delve pays no gem dust** (it is abundant); it must pay a meta upgrade instead (section 4).

**Sockets.** Tiered sockets exist **only on Artifact and above**, never on Common to Ancient gear. Old gems get Artifact+ values by whitelist; Combatant and the others the owner names stay Ancient.

**Gems.** About 30 new gems: 11 element (beasts), 20 calamity (calamities), 19 eye (memory boss reagents). To make them matter: a **Calamity slot** (a dedicated socket that takes only calamity gems),
**element resonance** (2, 4, 6 sockets of one element give a bonus), a **Gem Codex** (finding a gem unlocks a small permanent bonus).

**Awakening.** Simply Swords **legendary** weapons only, starting with ones players already own: Tempest, Shadowsting, Lichblade. It **works everywhere** (owner's choice).
Simply Swords 1.70 already has awakening levels 0 to 8 at the Runic Forge; ours is the state above 8 (`groid_awakened`, see `WEAPON_AWAKENING.md`).

**Beasts.** A part drops to whoever breaks it. Parts attach to armor as **addons, one slot per armor piece**: head on helmet, hide on chest, hindleg on leggings, tail or foot on boots.
A trait comes from the beast (a Zinogre head gives a lightning trait). Four addons from one beast give a set bonus. Calamity parts give bigger addons.

**Trees.** The Passive Skill Tree (200 points) is maxed, so a **Memory tree** gives big, character-changing abilities, earned from memory bosses and the Delve.

**Cut from the fork** (kept in `FallenGemsAffixes-Groid`, branch `groid`): augments and their sigils, Ascension, Erasure, Severance, Transmutation, Confluence, Prismatic, Gem Case, universal boss loot.
The 20 calamity gems are written (`tools/calamity_gems.py`, commit `76b6ef9`), unique and drop-less, one per item.

## 2. Open questions (owner to answer; also in the Mechanics artifact)

1. **Old-gem whitelist:** which base gems get Artifact, Heirloom, Esoteric values; which stay Ancient.
2. **Awakening:** which legendaries beyond Tempest, Shadowsting, Lichblade; what each awakened form does; what decides it (proposed: a Delve clear at a rating threshold while holding the weapon, plus a material); the material's name and count; whether it has stages. Safeguards for "works everywhere": stat cap in the far lands, high cost, a cooldown on the signature move.
3. **Memory tree:** how many abilities, how many equipped at once (proposed about 3), what a Delve point buys, whether Echoes feed it. Hunter tree: yes or no.
4. **Augmenting Table payment:** proposed Sigils of Enhancement plus the item rung's material (gives Core of the Family and Galactic Core a sink; the data has none). Level cap and cost curve are in Java: read `config/apotheosis/adventure.cfg` after a launch.
5. **Fusion Altar:** proposed gem dust scaled by purity; top purity needs a Prime gem. Where it is built; the fusion list.
6. **Rung sigil:** its name, cost per rung, and Delve drop rate. Does Fabled also use it.
7. **Sockets:** tier chance per rung at drop, Elevation cost (proposed Reinforced Gem Slate plus rung material, slate paid by the Delve), new tiers for Artifact, Heirloom, Esoteric.
8. **Calamity slot:** which pieces carry one (weapons too?); resonance bonuses; what a Codex entry grants.
9. **Far dungeons:** the owner's list of far-exclusive dungeons is not in the repo (only the structure-mod names in `BEAST_ECOLOGY.md` section 6 and `delve/REFERENCES.md`). Real structures or instanced; what they pay (proposed: far relics, sealed orbs with bonus rating, keys, den maps).
10. **Rebirth** is cheap because dust is abundant: leave, raise the recipe, or gate the slate.
11. **Fabled supply:** repeat Mythic kills pay full or less (34 per full round vs about 31 for a full set).
12. **Rename** one of the two "Awakening" things (Apotheotic Additions' Sigil of Awakening crafts eye gems; ours is the weapon form).
13. **Affix safety:** ceilings for `max_health_damage`, `current_hp_damage`, armor shred on bosses; check `boss_damage_caps.js` and the Obliterator fight.

## 3. Work, in a sensible order

1. **Verify in game before building** (Java behaviour not in data): who reforges Artifact; whether a Fabled reforge keeps sockets and gems; the Augmenting Table's cap and per-level cost; socket carry-over after the 7.3.5 to 7.4.8 swap; Fabled and Ancient sharing ordinal 5. Run through the agent bridge (`docs/AGENT_TESTING.md`).
2. **Pack swap:** Apotheosis 7.4.8, Apotheotic Additions 2.2.2, Fallen (needs `fallen_lib`), remove 7.3.5-groid4; decide the `ancientreforging` mod vs AA's Ancient recipe; close the Wanderer Ascended Coin trades and the End's 0.5% Fabled roll. (Details in `APOTHEOSIS_UPDATE.md` section 10.)
3. **Rarity files** for Artifact, Heirloom, Esoteric (more of everything per rung), tiered sockets for Artifact+, and the Esoteric Reforging Table (reforge cost curve).
4. **New sigil** and the Delve payout (`rewards.json`, `Spoils`; tests `RewardsTest`, `EconomySimTest`), removing dust from the Delve's payout.
5. **Fallen fork:** finish the 38 dead element-pool gems re-themed onto the 11 elements; extend whitelisted old gems; show the "gem, new bonus" list first; load a world to test the trimmed fork. Art needed for Fire, Water, Stone, Swamp, Wind element gems.
6. **Calamity slot, resonance, Gem Codex** (design the numbers first).
7. **Beast addons and part table** (`beasts/HUNT.md`): the part-to-item table, addon traits per beast, set bonuses against the Far Pressure clamp.
8. **Awakening kits** for the named legendaries (one per weapon; model sheet or design first).
9. **Memory tree** (design the shape first).
10. **Far dungeons** once the list exists.

## 4. What the Delve pays instead of dust (ideas, none chosen except the first two)

Decided: the rung sigil; Awakening material. Ideas: Memory tree points; more affix alternatives in the Augmenting Table's reroll (Echoes widen it); Reinforced Gem Slate for socket tiers; a keep-one-affix token for climbing; Delve-cut gems with a trait.

## 5. Facts to keep in mind

- Apotheosis 7.4.8 removed Condensed Gem Dust, the superior sigils and the Vials. Sigil of Enhancement fuels the Augmenting Table (per-affix upgrade and reroll); it does not raise enchantment levels.
- Apotheosis and all Fallen gems stop at Ancient; only AA's 67 gems have Artifact to Esoteric values.
- Esoteric has no source in the data and never rolls: we hand it out from our own code or loot tables.
- Boss mods stay optional (`compat/<mod>`); the base mod must load without them.
- Do not invent lore; name new items with working names and mark them for the owner's review.
