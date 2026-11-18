# Delve enemy research: coverage and numbers

## Method

1. `tools/foe_audit.py`: every jar in the pack's `mods/` (208 jars) and Groid World's own compiled ports. For each entity id: its class (from the registry bytecode), vanilla base, goal and behaviour classes, attribute defaults, boss bar, GeckoLib, MobCategory, Groid Tags tier, texture palette.
2. `tools/foe_spawns.py`: every `forge:add_spawns` biome modifier, every worldgen biome's spawner list, every structure's `spawn_overrides`, and every entity id inside every structure `.nbt` (spawners and placed mobs).
3. A constant-pool pass over each lesser-known mod's entity classes and the procedures they call (MCreator mods keep their logic there): status effects given, blocks broken, entities spawned, teleports, attack states.
4. Models: rendered from each mod's own geometry and skin with three.js (`tools/foe_picker`, `tools/.cache/foe_picker/sheet.html`) and looked at as contact sheets. Blockbench was not used: it has crashed on these batches before and the picker draws the same Bedrock geometry.
5. Groid Tags (`global_packs/required_data/Groid Tags.zip`): `bosses_tier1..5` (79 ids) excluded outright; `minibosses` (68 ids) considered only as minibosses, with one stated exception (Wadjet, as the Tomb's elite).

## Limits of this pass (read before trusting a row)

- **Asterion's own creatures could not be inspected.** The Asterion jar is not on this machine and our port holds only the Minotaur. See DUNGEON_ASSIGNMENTS.md, Asterion.
- **Bytecode, not decompiled source.** Goals, attributes, effects and calls were read; damage formulas and timings were not.
- **Twilight Forest, the Archaion ports, the Mebahel ports and some Java-model mobs did not render** (no geometry in the picker, or untextured). They are marked "Model seen: no"; their look is taken from the mods as known.
- **Arkane Domains, Majrusz's Difficulty**: classes resolved poorly and models did not render. Their candidates are held back, not chosen.
- Biome tags of Opposing Force (`has_monster/*`) and Enderman Overhaul were not expanded to biome lists.

## Numbers

| | |
|---|---|
| Jars in the pack | 208 |
| Jars (mods) with entities | 67 (+ Special Mobs and 2 Mebahel jars from the test pack) |
| Registered entity ids found | 1762 (+ 91 Special Mobs species not ported) |
| Living, hostile, not a main boss (the candidates) | 887 |
| Fully evaluated (code + spawns + model seen) | 272 |
| Code and spawns read, model not seen | 939 |
| Registry only (names, projectiles, parts) | 551 |
| Main bosses excluded (Groid Tags tiers 1-5) | 71 |
| Passive / neutral excluded | 253 |
| **Selected** | **139** |
| Rejected (hostile mobs not chosen) | 749 |
| Selected Normal / Advanced / Elite / Miniboss | 49 / 49 / 21 / 20 |

### Per dungeon

| Dungeon | Total | Normal | Advanced | Elite | Miniboss | Source mods |
|---|---|---|---|---|---|---|
| Ancient Keep | 16 | 6 | 5 | 2 | 3 | Groid World ports, More Critters, Opposing-Force, alexscaves, skarrier_mobs |
| Asterion | 17 | 6 | 7 | 3 | 1 | Groid World ports, MutantMonsters, The_Graveyard, alexsmobs, crypticfoes, eeeabsmobs, twilightforest |
| Toxic Caves | 11 | 4 | 4 | 1 | 2 | Groid World ports, More Critters, MutantMonsters, Opposing-Force, alexscaves, forge-dungeonsdelight, skarrier_mobs |
| Magnetic Caves | 12 | 4 | 4 | 2 | 2 | Groid World ports, L_Enders_Cataclysm, More Critters, Opposing-Force, alexscaves, alexsmobs, eeeabsmobs |
| Cursed Tomb | 11 | 4 | 4 | 1 | 2 | EnemyExpansion, Groid World ports, L_Enders_Cataclysm, alexsmobs, legendarymonsters, minecraft, mutantmore, skarrier_mobs |
| Copper Works | 16 | 6 | 6 | 2 | 2 | Dungeon Now Loading, Groid World ports, L_Enders_Cataclysm, Yazz's Dungeons The Sequel, illageandspillagerespillaged, legionary, skarrier_mobs, twilightforest |
| Frozen Prison | 13 | 4 | 5 | 2 | 2 | Groid World ports, L_Enders_Cataclysm, aquamirae, minecraft, mutantmore, skarrier_mobs, twilightforest |
| Stone Labyrinth | 13 | 4 | 5 | 3 | 1 | Dungeon Now Loading, Opposing-Force, legendarymonsters, mutantmore, skarrier_mobs, twilightforest |
| Soul Sanctum | 14 | 6 | 4 | 2 | 2 | Jadens-Nether-Expansion, alexsmobs, bygonenether, endermanoverhaul, legendarymonsters |
| Dwemer Ruin | 5 | 1 | 2 | 1 | 1 | Groid World ports |
| Draugr Barrow | 11 | 4 | 3 | 2 | 2 | Groid World ports, The_Graveyard, legendarymonsters |

## What the audit found

**Overlooked until now**
- **Illage and Spillage's factory line** (Engineer, Factory, Poker, Sniper, Beeper, Chagrin Sentry): a complete, linked machine ecosystem. Copper Works.
- **Custodian** (More Critters): an Ancient City laser machine in deepslate and sculk. Ancient Keep.
- **Wretch** (Skarrier): a blind 300 hp hunter written for the Forlorn Hollows. Ancient Keep.
- **Carcass** (Nether Expansion): in the Sanctum's own structure files; dies, lies still, gets up. Soul Sanctum.
- **Bygone Nether's catacomb dead** (Wraither, Corpor, Wither Skeleton Knight, Wex): Soul Sand Valley natives. Soul Sanctum.
- **Tortured Soul** (Aquamirae): frozen undead from an ice maze. Frozen Prison.
- **Ambusher** (Legendary Monsters): a floor trap that is a creature. Stone Labyrinth.
- **Viruleon, Gadlisk, Slug, Amalgam**: Toxic had no elite and no disease mechanic.
- **Wheel of Death, Flame Construct, Carminite Golem**: moving machinery for the Copper Works.
- **Petrified** (Cryptic Foes) and the Twilight Forest labyrinth beetles: Asterion.

**The best of each source mod**: Archaion: Brave, Deepslate Sentinel. Alex's Caves: Underzealot + Forsaken (one ritual), Watcher, Nucleeper, Magnetron, Boundroid. Cataclysm: the Frosted Prison four; Koboleton, Wadjet,
Kobolediator. Dungeon Now Loading: Garhold, Spawner Carrier, Scuttle, Ballista Golem. Nether Expansion: Apparition (possesses statues), Banshee, Carcass. Mebahel: Draugr Overlord, Infernal Draugr, Dwarven Sphere, Centurion.

**Wrong where they were**: Raycat (a pet, as Toxic's ranged). Frostbitten Golem and Dune Sentinel (tier 2 and 3 bosses, as family mobs). Kobolediator and Ignited Berserker in Asterion. Mebahel draugr in the Frozen
Prison. Immortal skeletons in the Copper Works. Skeletosaurus in the Tomb (its mod spawns it in the Soul Sand Valley). Goblin knights in two sets. Tame mobs as enemies (Skeloraptor, Stone Golem).

**Could fit more than one set** (placed once): Immortal legion (Asterion; was Copper). Skeletosaurus (Sanctum by habitat, Tomb by look). The Watcher and Prowler (Copper; Magnetic by look). Plague Zombie
(Toxic by mechanic, Keep by skin: used in neither). Custodian (Keep; a Dwemer-like machine). Wraith (Barrow; Asterion). Relic machines (Magnetic; Copper). Mutant Wither Skeleton (Sanctum; not used).

**Gaps in what the pack has**
- **Asterion**: its real roster is unported (and uninspectable here: the jar is gone).
- **Dwemer Ruin**: five mobs. Nothing else is brass. Needs new work or a second Dwemer source if it is to match the others.
- **Toxic Caves**: no flyer, almost no ranged.
- **Copper Works**: nothing but one creeper is actually copper; few elites.
- **Frozen Prison, Draugr Barrow**: no natural summoner.
- **Tomb**: mummies. The only ones (Arkane Domains) could not be judged.
- Whole themes with strong mobs and no set: the sea (Deeplings, Aquamirae), the End (Legendary Monsters' station crew), the Collapsed Kingdom's crystal ghosts (Fractured, Apostle), illager casters.

## Mods

| Jar | Entities | Selected | Rejected | Boss | Passive | Not a mob / registry only | Looked at |
|---|---|---|---|---|---|---|---|
| aether-1.20.1-1.4.0-neoforge.jar | 38 | 0 | 14 | 3 | 4 | 17 | code and spawns |
| alexscaves-2.0.2.jar | 81 | 12 | 13 | 2 | 17 | 37 | picks rendered |
| alexsmobs-1.22.9.jar | 117 | 4 | 31 | 1 | 56 | 25 | picks rendered |
| ancient_aether-0.8.8.jar | 8 | 0 | 2 | 1 | 1 | 4 | code and spawns |
| ancient_forgemastery-1.5.0-forge-1.20.1.jar | 2 | 0 | 2 | 0 | 0 | 0 | models rendered |
| Apotheosis-1.20.1-7.3.5-groid5.jar | 4 | 0 | 0 | 0 | 0 | 4 | code and spawns |
| Aquaculture-1.20.1-2.5.7.jar | 40 | 0 | 0 | 0 | 3 | 37 | code and spawns |
| aquamirae-forge-1.20.1-7.1.14.jar | 14 | 2 | 3 | 1 | 5 | 3 | models rendered |
| arkane_domains-1.8.2-forge-1.20.1.jar | 26 | 0 | 19 | 4 | 0 | 3 | models rendered |
| artifacts-forge-9.5.19.jar | 1 | 0 | 1 | 0 | 0 | 0 | code and spawns |
| benstitans-1.0.0-forge-1.20.1-groid1.jar | 3 | 0 | 2 | 1 | 0 | 0 | code and spawns |
| better_minoshroomtaur-1.2.0-forge-1.20.1.jar | 1 | 0 | 0 | 0 | 0 | 1 | code and spawns |
| BiomesOPlenty-1.20.1-18.0.0.595.jar | 2 | 0 | 0 | 0 | 0 | 2 | code and spawns |
| block_factorys_bosses-2.1.2-forge-1.20.1.jar | 41 | 0 | 13 | 5 | 0 | 23 | models rendered |
| bygonenether-1.3.2-1.20.x.jar | 8 | 4 | 3 | 0 | 1 | 0 | models rendered |
| crypticfoes-1.0.4.jar | 6 | 1 | 2 | 0 | 0 | 3 | models rendered |
| cultofazazelforge-1.1.4.12.jar | 22 | 0 | 7 | 2 | 8 | 5 | models rendered |
| deep_aether-1.20.1-1.0.2.jar | 4 | 0 | 1 | 0 | 2 | 1 | code and spawns |
| dummmmmmy-1.20-1.8.17b.jar | 1 | 0 | 0 | 0 | 0 | 1 | code and spawns |
| Dungeon Now Loading-forge-1.20.1-2.2.jar | 19 | 8 | 1 | 3 | 1 | 6 | models rendered |
| eeeabsmobs-1.20.1-0.98.1.jar | 40 | 8 | 6 | 5 | 1 | 20 | models rendered |
| endermanoverhaul-forge-1.20.1-1.0.4.jar | 32 | 1 | 22 | 0 | 0 | 9 | picks rendered |
| EnemyExpansion-1.20.1-2.1.0.jar | 22 | 1 | 20 | 0 | 0 | 1 | models rendered |
| exoticbirds-1.20.1-1.0.1.jar | 40 | 0 | 1 | 0 | 38 | 1 | code and spawns |
| FarmersDelight-1.20.1-1.3.4.jar | 1 | 0 | 0 | 0 | 0 | 1 | code and spawns |
| fdbosses-3.2-1.20.1.jar | 12 | 0 | 0 | 0 | 0 | 12 | code and spawns |
| forge-dungeonsdelight-1.20.1-1.3.1.jar | 6 | 1 | 1 | 0 | 0 | 4 | models rendered |
| fromtheshadows-1.45.jar | 5 | 0 | 4 | 0 | 0 | 1 | code and spawns |
| Galosphere-1.20.1-1.4.1-Forge.jar | 11 | 0 | 1 | 1 | 4 | 5 | models rendered |
| geckolib-forge-1.20.1-4.8.4.jar | 8 | 0 | 1 | 0 | 7 | 0 | code and spawns |
| groidworld_ports.jar | 292 | 32 | 165 | 1 | 14 | 80 | models rendered |
| hadean_breathe-0.25.7-1.20.1-forge.jar | 16 | 0 | 7 | 1 | 0 | 8 | models rendered |
| illageandspillagerespillaged-1.2.8.jar | 34 | 6 | 21 | 4 | 1 | 2 | models rendered |
| IllagerInvasion-v8.0.4-1.20.1-Forge.jar | 11 | 0 | 11 | 0 | 0 | 0 | code and spawns |
| Jadens-Nether-Expansion-2.3.5-groid7.jar | 14 | 6 | 1 | 0 | 1 | 6 | models rendered |
| L_Enders_Cataclysm-3.31.jar | 97 | 10 | 18 | 8 | 3 | 58 | picks rendered |
| legendarymonsters-2.2.4 MC 1.20.1.jar | 37 | 6 | 17 | 10 | 1 | 3 | models rendered |
| legionary-1.0.1-forge-1.20.1.jar | 3 | 1 | 1 | 1 | 0 | 0 | code and spawns |
| lootr-forge-1.20-0.7.35.94.jar | 1 | 0 | 0 | 0 | 1 | 0 | code and spawns |
| lost_aether_content-1.20.1-1.2.3.jar | 4 | 0 | 0 | 1 | 0 | 3 | code and spawns |
| majruszs-difficulty-forge-1.20.1-1.9.10.jar | 6 | 0 | 0 | 0 | 0 | 6 | models rendered |
| MARRelics-1.20.1-1.0.1.jar | 2 | 0 | 1 | 0 | 0 | 1 | code and spawns |
| metus_oblita-1.1.6(alpha)-forge-1.20.1.jar | 35 | 0 | 26 | 0 | 1 | 8 | code and spawns |
| minecraft | 2 | 2 | 0 | 0 | 0 | 0 | code and spawns |
| mobcompack-0.0.3.9-1.20.1.jar | 3 | 0 | 2 | 0 | 0 | 1 | models rendered |
| More Critters 1.4.3.jar | 104 | 4 | 76 | 0 | 8 | 16 | picks rendered |
| MutantMonsters-v8.0.4-1.20.1-Forge.jar | 16 | 2 | 5 | 0 | 1 | 8 | picks rendered |
| mutantmore-1.20.1-early_access-2.0.0.jar | 31 | 3 | 8 | 0 | 2 | 18 | picks rendered |
| notsoshrimple-forge-1.20.1-2.3.3.jar | 4 | 0 | 3 | 0 | 0 | 1 | code and spawns |
| oddaccessories-1.1.6.jar | 1 | 0 | 0 | 0 | 1 | 0 | code and spawns |
| Opposing-Force-1.20.1-2.0.3.jar | 30 | 4 | 12 | 0 | 0 | 14 | models rendered |
| realmrpg_creep_and_crop_1.0.2_forge_1.20.1.jar | 3 | 0 | 3 | 0 | 0 | 0 | code and spawns |
| realmrpg_dragon_wyrms_1.0.1_forge_1.20.1.jar | 2 | 0 | 2 | 0 | 0 | 0 | code and spawns |
| realmrpg_imps_and_demons_0.9.1_forge_1.20.1.jar | 7 | 0 | 7 | 0 | 0 | 0 | models rendered |
| roaring-beta-0.3.jar | 32 | 0 | 31 | 1 | 0 | 0 | code and spawns |
| simplyswords-forge-neoforge-1.70.2-1.20.1.jar | 28 | 0 | 3 | 0 | 4 | 21 | code and spawns |
| skarrier_mobs-1.1.3-forge-1.20.1.jar | 65 | 8 | 39 | 2 | 4 | 12 | models rendered |
| spelunkers_charm-3.6.0-1.20.1.jar | 2 | 0 | 2 | 0 | 0 | 0 | code and spawns |
| stalwart-dungeons-1.20.1-1.2.8.jar | 11 | 0 | 6 | 3 | 1 | 1 | models rendered |
| starcatcher-2.3.19-FORGE-1.20.1.jar | 1 | 0 | 0 | 0 | 1 | 0 | code and spawns |
| summonerscrolls-1.0.6-groid152.jar | 16 | 0 | 0 | 0 | 16 | 0 | code and spawns |
| supplementaries-1.20-3.1.43-forge.jar | 12 | 0 | 1 | 0 | 1 | 10 | code and spawns |
| The_Graveyard_3.1_(FORGE)_for_1.20.1.jar | 12 | 4 | 6 | 1 | 1 | 0 | models rendered |
| twilightforest-1.20.1-4.3.2508-universal.jar | 81 | 8 | 32 | 8 | 8 | 25 | code and spawns |
| unusualfishmod-1.1.10.jar | 56 | 0 | 19 | 0 | 35 | 2 | code and spawns |
| vzling-0.98.8-1.20.1-forge.jar | 3 | 0 | 1 | 0 | 0 | 2 | code and spawns |
| walking crops-1.0.7.jar | 69 | 0 | 52 | 0 | 0 | 17 | code and spawns |
| Yazz's Dungeons The Sequel - 1.20.1 - 1.0.1.jar | 4 | 1 | 1 | 1 | 0 | 1 | models rendered |

Jars with no entities (141): libraries, client mods, structure packs, food and gear mods. Listed in `tools/.cache/foe_audit/jars.json`.
