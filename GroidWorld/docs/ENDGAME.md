# The endgame economy: start here

**This is the entry point.** It says what is decided, what is built, what is blocked and what is open, as of 2026-11-23 (mod 0.348.0). The detailed design (beast
table, element abilities, calamity gem list) is `proposals/ENDGAME_REWARDS.md`; where the two differ, **this file wins**. The owner's goal: kill all 13 Mythic
bosses; every system feeds that. Do not invent materials: the lists below are complete (a past session invented an "Awakening material" and a "rung sigil" from
a stale doc; neither exists and neither is wanted).

## 1. The materials (four groups, all existing items)

| Group | Items | Where defined |
|---|---|---|
| **Rung materials**, Artifact to Esoteric | `apotheotic_additions:artifact_material` (Artifact Shards), `heirloom_material` (Core of the Family), `esoteric_material` (Galactic Core). Fabled: `fallen_gems_affixes:fabled_material` (Relic of the Renowned). Common to Ancient keep their own. | Apotheotic Additions 2.2.2 and the Fallen fork (not in the live pack yet, section 5) |
| **Gems** | 11 element (Nature, Fire, Lightning, Ice, Water, Stone, Swamp, Blood, Wind, Shadow, Ender), 20 calamity (unique), 19 eye (Memory boss reagents) | fork `FallenGemsAffixes-Groid` (`gems/element`, `gems/boss_gems`, `gems/compat`) |
| **Attribute upgrades** | the **Sigil of Enhancement**, spent at the Augmenting Table (per-affix upgrade and reroll). Recipe unchanged. | Apotheosis 7.4.8 |
| **Socket upgrades** | the **Sigil of Elevation** (4 Reinforced Gem Slate + 1 each Common to Mythic material) and **Reinforced Gem Slate** (4 netherite scrap, 4 gem-fused slate, 1 dust). Sockets start Common on Artifact+ gear; they rise by Elevation, or one at a time for Ashes at the Memory Hall smith, capped by rarity (Artifact Rare, Heirloom Mythic, Esoteric Ancient: `proposals/MEMORY_SMITH.md`). | the Fallen fork |

Plus our own: **Beast Essence** (`groidcinematics:beast_part` ground at a grindstone), **beast parts** (`beast_part`, one item for every kind, tagged with its beast, part,
class and model bones), **calamity smithing templates** (one per calamity; Nectra and her fish form share one).

## 2. Who pays what (agreed 2026-11-23)

| Source | Pays |
|---|---|
| Beasts and calamities | gems on a kill (**hunting-only**: nothing else pays element or calamity gems, except one element gem per Unquiet orb run, docs/delve/MEMORY_HALL.md); parts on a break |
| Beast parts | a break pays the **part** (to wear as an armor addon at the anvil: drawn bloody on the armor, Hunter's edge against its beast, a 2-piece bonus: `docs/proposals/ENDGAME_REWARDS.md` section 13) **and essence** for it; the part can still be ground at a grindstone for its essence again instead of worn. |
| Beast kills | every kill pays **Beast Essence** (lesser 1, beast 2, calamity 6), parts broken or not; breaking parts pays far more (owner 2026-11-29). |
| Beast Essence | **the Artifact+ reforge material** (Artifact, Heirloom, Esoteric), in place of gem dust; Common to Ancient stay on dust. Comes with the 7.4.8 swap (section 5): the **Esoteric Reforging Table** (Ancient Reforging fork 1.2.4-groid7) reforges Artifact, Heirloom and Esoteric for 2 material + 5/8/12 essence + 150/175/200 levels (placeholders); the vanilla and Ancient tables stop at Ancient. |
| **Delve** | the **main source of rung materials**, by rating band (it is repeatable, so never a flat rate); old Apotheosis and Fallen gems, never the new ones. Pays no gem dust. |
| **Memory bosses** (one difficulty each; its `orb` in `memory/hall.json` is the difficulty) | mostly **socket items**: Reinforced Gem Slate from every boss, the Sigil of Elevation from the hardest (Esoteric-orb) ones; little or no rung material. First win and first Ascended win only (no farming). |
| Mythic bosses | Fabled only (unchanged); no source in code yet |
| Wanderer Ascended Coin trade | closed (it was the cheap Artifact/Ancient faucet) |

The loop: **Delve for materials, hunting for essence to climb with them, memory bosses for sockets.**

Standing decisions from earlier (owner, 2026-11-18, still true; detail in `proposals/ENDGAME_REWARDS.md` sections 8 to 11): ladder Ancient > Artifact > Heirloom > Esoteric
> Fabled; an Esoteric Reforging Table climbs the first three, a Fabled table makes Fabled; each rung adds more of everything; orb tier = its own material, no
spill-down; one far zone per dimension (danger, not a lock); sockets Ancient 3, Artifact 4, Heirloom 5, Esoteric 5, Fabled 6, tiered only on Artifact+; a separate
**Calamity slot** (calamity gems only: Artifact 1, Heirloom 1, Esoteric 2, Fabled 3); calamity armor sets from template + Artifact material + a netherite/boss piece;
Fusion Altar in the Memory Hall (two same-purity element gems, a Prime gem for top purity); no Gem Codex; solo rewards cosmetic only.

## 3. What is built (code map, all `GroidWorld/src/main/java/com/groid/cinematics/`)

| What | Where | Notes |
|---|---|---|
| Kill drops | `added/beast/BeastLoot` + `data/groidcinematics/beast_loot.json` (51 entries: class, element, gem, template) | beast: element gem (purity epic 60 / mythic 30 / ancient 10, placeholder); lesser: no gem; calamity: unique gem, **Prime gem** (its element, always Ancient; `element` per calamity, Lucimus = holy via `compat/spell_holy`) and its template. Gems are empty without Apotheosis (dev client has none). |
| Calamity part sets | `beast/CalamityParts` | 4 named parts per calamity (zone, title, moves it powers). **Only these drop** (the other zones still break and weaken it); the item is titled ("Vissiyah Lava Throat"); while one is broken its moves are off the brain's list (`KotmBeast`, the 16 KOTM calamities). `selftest` logs `expected=` and `MISMATCH`. Checked in game: all 20 drop exactly 4. |
| Parts | `BeastParts` (zones, rupture meter, layouts), `BeastPart`, `BeastLoot.partBroken` | a part drops to whoever broke it; **all 51 entries drop** (section 6; a calamity drops only its four signature parts). |
| Part icon | `PartRenderer` (client BEWLR) | the beast's own GeckoLib model cut to the part's bones, in its skin; a bone item for a non-GeckoLib model |
| Armor addon | `BeastAddon` | anvil: armor + part; 1 part, 3 levels; head to helmet (crit), body to chest (max health), legs and arms to leggings (speed), tail and wing to boots (dodge); values by lesser/beast/calamity (placeholders) |
| Beast Essence | `BeastLoot.ESSENCE`, `kill`, `partBroken`, `grind`, `essence()` | 0.382.0 (owner 2026-11-29): every kill pays essence (`killEssence`: lesser 1, beast 2, calamity 6); every break pays the part and its essence by kind (`kindEssence`: head or body 2, a leg, wing or tail 1; a calamity's x3, `classMult`); a part ground at a grindstone gives that same essence. All numbers placeholders. Checked in game: Zinogre head + foreleg + tail broken = 4 essence and 3 parts; an Arzuros kill dropped essence. Icon (0.383.1): Block Factory's Bosses' skull sunk into Apotheosis' gem dust, recoloured to blood (codixel). |
| Break effects, M3H and Unnamed beasts | `BeastBreaks` + `Hunt` | per-move damage cuts, slowing, a broken head makes it target who hurt it, bleeding, wound skin (`HuntWounds`), reel/limp/flee |
| The 16 KOTM calamities | `kotm/KotmBeast` is a `BeastPartsHolder`; layouts at the end of `BeastParts`' static block; `Hunt.enableLight` in `HuntBeasts.init` | generic zones by body plan; the **light Hunt**: wounds, bleeding, slowing, wound skin, blows cut as a whole by what is broken (`BeastBreaks.blended`/`hurt`); never reels, staggers, flees or sleeps |
| Boxes of their own | `beast/MultipartWounds` (Kraken, King Gumborah), `kotm/gumborah/GumZones`, `antarchy/entity/royal/RoyalWounds` (King and Queen) | blows counted per box, a box breaks at its share of the beast's health, drops its part, mends after a minute. Gumborah is not GeckoLib: its 8 boxes sit at the model's rest pose and do not follow a wing beat. The Kraken and King Gumborah (`MultipartWounds.tick`/`blowCut`, 0.350.0) now bleed from a hurt box, slow 5% per broken box (max 35%) and hit 8% weaker per broken box (max 35%); the King and Queen already bled, slowed and lost head/wing moves in `RoyalWounds`. **Wound skin** (0.351.0): the Kraken (`BoxWounds` layer) and Gumborah (`GumWounds`, by hand over its baked model) draw wounds on the bones of each hurt or broken box; `MultipartWounds` sends the box states as the Hunt's part sync. Seen in game. The King and Queen draw it too (`BoxWounds` over `RoyalWounds`, 0.352.0). Gumborah's blood is drawn by the client at the posed bones (`GumWounds.bleed`), since its boxes sit at the rest pose. Untested in game. |
| Element gem abilities | `gear/gem/` (11 abilities), `tools/gen_gem_vfx.py` | built, bridge-tested; not with real socketed gems |
| Memory Hall payouts | `memory/Ashes`, `SmithShop`, `shop.json` | 0.357.0: every win pays **Ashes** (less for each repeat of a boss), dropped as smouldering heaps in the arena with a portal home (0.380.0), spent at the smith at the end of the hallway south of the hall: socket items, sigils, rung materials, beaten bosses' trophies. `proposals/MEMORY_SMITH.md`. |
| Delve payouts | `rewards.json` `table`, `MemoryData.reward` (`minRating`), `MemoryRealm.payDelve` | 0.354.0: the orb's own rung material (7.4.8 ids, Apotheosis fallback), more at rating bands 2, 4, 7; no gem dust; sockets, Enhancement, Rebirth sigils; old gems as before. Counts placeholders. |
| Fabled material | `boss/MythicRewards` (from `BossFights.kill`) | 0.354.0: a Mythic (tier 5) kill pays 1 `fallen_gems_affixes:fabled_material` to every credited player, every kill. Mythics are still sealed (`BossGates`), so it pays nothing until that seal is lifted. |
| Essence as reforge fuel | `recipes/sigil_of_rebirth_from_essence.json` | 0.354.0: 7.4.8 reforges with the Sigil of Rebirth (6 from 3 gem dust + 6 gem-fused slate); this recipe takes 3 essence for the dust. Not limited to Artifact+ (needs the Apotheosis fork). |
| Common sockets on Artifact+ | Fallen fork `TieredSocketHelper.newSocketTier` and `assignSocketTiersToLootItem` | a new socket is never rolled: above Ancient it starts Common, Ancient and below untiered. Elevation is the only way up. Checked in game 2026-11-28 (`-Papoth`, `/apoth lootify`): Artifact `[0,0,0,0]`, Esoteric `[0,0,0,0,0]`, Ancient untiered (section 5). |

## 4. Dev tools

- `/groid beastpart parts | break <part> | hit <part> <damage> | audit | selftest` (operators; `BeastLoot.command`). `selftest` spawns each of the 51 entries beside you, breaks every part
  (wounding the boxes of the four with their own systems), counts the part items and logs one `[loot]` line each (`grep "\[loot\]" GroidWorld/run/logs/latest.log`): a
  line with `NO PART SYSTEM` or `dropped` != `broke` is a bug. `boxwound` breaks every box of the nearest Kraken or Gumborah (prints speed and blow cut). `audit` logs what each entry pays on a kill and whether its entity exists. `hit` sends a player's blow
  through a zone (health before and after, BROKEN). Wait about 10 s after `selftest` before reading the log.
- Run it on a fresh client (`python tools/agent.py start --keep`, `docs/AGENT_TESTING.md`). A first `selftest` in a client that has only just loaded once reported 9 Antarchy
  beasts as having no parts (assets not ready); rerun before believing a `NO PART SYSTEM`.
- Dev client `libs/`: gitignored and **lost with a deleted worktree**. Rebuilding it: `docs/AGENT_TESTING.md`, "Rebuilding libs/".

## 5. The Apotheosis 7.4.8 swap (built and staged 2026-11-28, **not applied**)

**The live pack stays on Apotheosis 7.3.5** (owner, 2026-11-28: the swap comes later). The future set is staged in the pack instance at `future/apoth-7.4.8/` (`SWAP.md` says
what to remove and add): `Apotheosis-1.20.1-7.4.8-groid2` (our fork `Apotheosis-Groid`, branch `groid`; 7.3.5 is tagged `v7.3.5-groid5`), `ApotheoticAdditionsV2.2.2`, `fallen_lib-1.4.6`,
`fallen_gems_affixes-1.20.1-2.1.4-groid` (our fork `FallenGemsAffixes-Groid`, `main`), `PassiveSkillTree-1.20.1-BETA-0.6.13a-groid4` and `ancientreforging-1.2.4-groid6`. Tested on the dev client
(`-Papoth`) only; the pack has never been launched with it and the server needs the same change.
- **Passive Skill Tree** (`PassiveSkillTree-Groid`, branch `groid`, cloned from daripher/Passive-Skill-Tree, GPL-3.0): still **0.6.13a** (the pre-overhaul version the pack uses; 0.6.14a rewrote
  122 bonus classes and 0.7 is the overhaul, so neither is used), plus the pack's old `mergefix-groid2` patch rebuilt from its bytecode (a player's offhand is hotbar slot 0:
  `OffhandFix`, `OffhandShieldAttributes`), plus **0.6.14a's Apotheosis 7.4 compat only** (`compat/apotheosis`, `mixin/apotheosis`: 7.4 moved `adventure.affix.socket` to `adventure.socket`).
  PST's 24 Apotheosis gems lost their "jewelry" bonus (needs Apothic Curios, not in the pack; 7.4.8 rejects an empty gem class and dropped each whole gem). Its 7 jewelry affix files still fail to parse (same reason, harmless).
- **Sockets:** new sockets on Artifact, Heirloom, Esoteric gear are **Common**, never rolled; Ancient and below keep untiered ones (Fallen fork `TieredSocketHelper.newSocketTier`, plus the fix
  that turned the first socket untiered). Checked on `/apoth lootify` loot: Artifact `[0,0,0,0]`, Heirloom `[0]`, Esoteric `[0,0,0,0,0]`, Ancient `[-1,...]`.
- **Nothing changes for Common to Ancient (owner, 2026-11-29).** Reforging Common to Ancient still pays **gem dust, condensed gem dust worth 9** (change back as gem dust), at the 7.3.5
  costs; only Artifact and above pay Sigils of Rebirth (`ReforgingMenu.usesDust`, 7.4.8-groid2). Gem cutting pays dust as now. The **Ancient Reforging Table** (`AncientReforging-Groid`,
  1.2.4-groid6) keeps dust at 3 material, 10 dust, 125 levels, and overrides Apotheotic Additions' Ancient recipe to that same cost. Checked in game 2026-11-29 (`-Papoth`): a Rare
  reforge (2 material, 2 dust from one condensed, 7 dust back), an Epic to Mythic cut (5 Godforged Pearls, 31 dust from 4 condensed, 5 back), an Ancient reforge at the Ancient table
  (3 material, 10 dust from 2 condensed, 8 back; the sword came out Ancient). Its screen draws the 7.3.5 reforge texture, shipped in the mod (7.4.8 redrew Apotheosis' own for a new layout, which made the Ancient table's menu draw wrong; fixed in 1.2.4-groid6).
- **Essence reforge (0.383.0, owner 2026-11-29):** Apotheosis 7.4.8-groid3 takes Beast Essence (`ReforgingMenu.highFuel`, by registry id) for every reforge above Ancient, never gem dust or Sigils of Rebirth; the essence-to-sigil recipe is gone. The Esoteric Reforging Table (1.2.4-groid7: the Ancient table's block and menu at max rarity Esoteric, purpur and violet; recipe: Ancient table, Galactic Core, 2 essence, 3 purpur) carries the reforging recipes for Artifact, Heirloom and Esoteric. Checked in game (`-Papoth`): an Artifact sword reforged for 2 Artifact Shards and 5 essence and stayed Artifact; with gem dust in the fuel slot it refused. Staged in `future/apoth-7.4.8` (SWAP.md).
- **Not done:** rarity files for the new rungs' gem values; the forks
  are not pushed (Fallen `main` is one commit ahead of GitHub; the Apotheosis, PST and Ancient Reforging forks have no remote of ours).

## 6. Part coverage (verified 2026-11-23 with `selftest`)

All 51 entries of `beast_loot.json` break every part and drop one item per part (47 through `BeastParts` zones, 4 through their own boxes). The real hit path (a blow on a zone
losing health, then breaking) was checked on Kinghog and Vissiyah; the Kraken's, Gumborah's, King's and Queen's drops by wounding each box past its pool. The grindstone and the
blow cut are checked by code only. Five table gaps in the design: Leivekilth, Rakoth, Skrythe, Rhyza and Torvosaurus have no entity id in the table (not ported).

## 7. Open decisions (the owner's; ask, do not guess)

1. Old-gem whitelist: which base gems get Artifact to Esoteric values, which stay Ancient.
2. Delve rating bands to rung payouts (which rung at which band, counts); whether `DELVE_DEPTH.md`'s **rung-up item** and **Orb Ascension** are wanted at all (they are not in the agreed
   economy: ask before building either).
3. Weapon Awakening (`WEAPON_AWAKENING.md`): which legendaries, what each form does, what unlocks it. There is **no Awakening material**; and "Sigil of Awakening" (Apotheotic
   Additions, crafts eye gems) is a different thing: rename one.
4. Memory tree: shape, points per boss, whether Echoes feed it.
5. Calamity slot: which pieces; calamity armor set recipes and models (not started); calamity gem bonuses for 12 of 20 (their old Iron's Spellbooks conditions do not load; a bonus
   list from this pack's attributes is to be shown first).
6. Gem balance (purity odds 60/30/10, essence yields, addon values, element ability numbers) and licences of the ported art (`THIRD_PARTY.md`, blood sprites not checked).
7. Far dungeons (the owner's list is not in the repo), the Fusion Altar's fusion list, Fabled supply on repeat Mythic kills.
8. Affix safety ceilings (`max_health_damage`, `current_hp_damage`, armor shred on bosses); the Far Pressure clamp is not applied to addons.
9. (Done 0.353.0, owner 2026-11-24) Each calamity has four named signature parts (`CalamityParts`); open: the King's and Queen's head names, and the lock lists, are my guesses: check them.

## 8. Doc map

`proposals/ENDGAME_REWARDS.md` (beast classes, element table, calamity gems, element abilities, sections 13 to 16 = what was built when) · `APOTHEOSIS_UPDATE.md` (what the four
jars ship; section 3 materials, 5 reforging, 8 Fallen) · `proposals/POST_AZAZEL.md` (tiers, orbs, the Memory Realm) · `proposals/DELVE_DEPTH.md` (rating bands) ·
`proposals/FAR_PRESSURE.md` (the far border, the stat cap) · `proposals/BEAST_ECOLOGY.md` (dens, roaming, cracks) · `beasts/HUNT.md` (parts, wounds, breaks; section 5 = the code) ·
`WEAPON_AWAKENING.md` · `delve/MEMORY_HALL.md` (altars, orbs, payouts). Deleted as duplicates and stale (2026-11-23): `proposals/ENDGAME_TODO.md`, `proposals/REWARD_LEDGER.md`
(their sound content is in sections 1 to 7 here).
