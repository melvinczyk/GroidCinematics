# Delve enemy research: the rosters

Research only (2026-11-12): nothing in `themes.json` or `encounters.json` has changed. Normal, Advanced, Elite and Miniboss enemies for the eleven sets; main bosses are out of scope. Chosen from the audit of 1762 entity ids in 67 jars (MOB_AUDIT.md); what was looked at and how is in MOD_COVERAGE.md; the near misses are in REJECTED_MOBS.md.

**139 enemies selected**: 49 Normal, 49 Advanced, 21 Elite, 20 Miniboss. No mob is in two sets. No tier 1-5 boss is in any set.

Classes: **Normal** carries the fights; **Advanced** brings a mechanic you must answer; **Elite** is rare and dangerous by what it does; **Miniboss** justifies a room of its own. A class is by behaviour, not by health: several elites have little health (Magnetron 30, Royal Draugr 30) and are elites for what they do.

"Model seen: no" marks a pick whose model did not render in this pass (its code and spawns were read): look at it in game before it ships.

## Ancient Keep (`archaion`)

Source: Archaion (ported) + Alex's Caves Forlorn Hollows. **16 enemies**: 6 Normal, 5 Advanced, 2 Elite, 3 Miniboss. Mods: Groid World ports, More Critters, Opposing-Force, alexscaves, skarrier_mobs.

| Mob | Registry ID | Source Mod | Classification | Original Habitat | Structure Associations | Combat Role | Reason for Selection | Model seen |
|---|---|---|---|---|---|---|---|---|
| Slated | `groidcinematics:slated` | Groid World port | Normal | Archaion: the deepslate keep | Archaion keep rooms (spawners) | melee | The source mod's own foot soldier: a deepslate-plated zombie (30 hp, 10 dmg). The line every Keep fight is built on. | no |
| Wight | `groidcinematics:wight` | Groid World port | Normal | Archaion: the deepslate keep | Archaion keep rooms | ranged | Archaion's archer skeleton (22 hp): the Keep's ranged baseline, same palette as the Slated. | no |
| Corrodent | `alexscaves:corrodent` | alexscaves | Normal | alexscaves:forlorn_hollows (w90), underground | none | skirmisher (burrower) | Digs through the floor and surfaces under you (CorrodentDigRandomly, CorrodentFearLight): a Deep Dark creature that makes the dark itself unsafe. Black and red, eyeless. | yes |
| Vesper | `alexscaves:vesper` | alexscaves | Normal | alexscaves:forlorn_hollows (w60), cave ceilings | none | flyer | Hangs from the ceiling and swoops (VesperFlyAndHang): the Keep's tall halls get a threat from above. | yes |
| Umber Spider | `opposing_force:umber_spider` | Opposing-Force | Normal | deep caves (opposing_force:has_monster/umber_spider) | none | skirmisher | Light-fearing cave spider with its own Gloom Toxin (UmberSpiderFearLight, leap). Black and violet: reads as a Deep Dark animal, not a recoloured spider. | yes |
| Shriekbat | `more_critters:shriekbat` | More Critters | Normal | caves outside the Alex's Caves biomes | none | flyer (disruptor) | A bat whose shriek is its attack (shriekbat_shriek particle, teleport dodge): sound as a weapon belongs with sculk. | yes |
| Haunter | `groidcinematics:haunter` | Groid World port | Advanced | Archaion: the deepslate keep | Archaion keep rooms | support | Archaion's own caster (40 hp). The Keep's support slot from its source mod. | no |
| Grimoray | `groidcinematics:grimoray` | Groid World port | Advanced | Archaion: the deepslate keep | Archaion keep rooms | flyer | Archaion's flying ray (GrimorayFlight): the source mod's aerial threat. | no |
| Underzealot | `alexscaves:underzealot` | alexscaves | Advanced | alexscaves:forlorn_hollows (w100) | none (digs its own sacrifice pits) | summoner (cultist) | Breaks light sources, moves in procession and drags victims to a sacrifice (UnderzealotBreakLight, CaptureSacrifice, Procession): the cult of an underground civilisation, exactly the brief. | yes |
| Watcher | `alexscaves:watcher` | alexscaves | Advanced | alexscaves:forlorn_hollows | none | disruptor | Possesses your view and walks you about (WatcherAttack): a mechanic nothing else in the pack has. | yes |
| Dark Creeper | `groidcinematics:sm_darkcreeper` | Groid World port | Advanced | Special Mobs: replaces creepers in the dark | none | disruptor (exploder) | Its blast breaks every light nearby and leaves a Blindness cloud: the one creeper variant made for a dungeon about darkness. | yes |
| Brave | `groidcinematics:brave` | Groid World port | Elite | Archaion: the deepslate keep | Archaion keep rooms | skirmisher | Archaion's duelist (55 hp, 12 dmg, BraveDistanceAway / BraveSpreadTarget: it spaces itself and splits its attention between players). | no |
| Custodian | `more_critters:custodian` | More Critters | Elite | More Critters: ancient cities | Ancient City (wakes from an Ancient Custodian statue) | ranged (beam) | A deepslate-and-sculk machine (150 hp) that opens, charges a laser and fires (custodian_lazer, laser_shoot_warden): an actual Ancient City guardian we had never used. | yes |
| Deepslate Sentinel | `groidcinematics:deepslate_sentinel` | Groid World port | Miniboss | Archaion: the deepslate keep | Archaion keep halls | brute | Archaion's giant (100 hp, 15 dmg, PickUpRiders: it grabs and carries). The source mod's own miniboss. | no |
| Forsaken | `alexscaves:forsaken` | alexscaves | Miniboss | alexscaves:forlorn_hollows (summoned by Underzealot sacrifice) | none | brute (sonic) | Groid miniboss tag. 250 hp, leaps, sonic attacks; in its own mod it is what the Underzealots' ritual raises, so the two belong in one dungeon. | yes |
| Wretch | `skarrier_mobs:wretch` | skarrier_mobs | Miniboss | skarrier_mobs:alcaves_forlornhollows | none | brute (blind hunter) | 300 hp, blind: hunts by smell (detected_by_smell), roars, crumbles armour and narrows your sight (wretch_sight_reduction). Written for the Forlorn Hollows; we overlooked it entirely. | yes |

Why this set: the Keep's own mod (Archaion, six mobs) gives the garrison; Alex's Caves' Forlorn Hollows is the only biome in the pack written as "the dark under the world" and gives it a cult (Underzealot), a thing the cult raises (Forsaken), and animals that fear light. Left the set: Haunted Guard (ghost armour from another structure). Not touched: the boss (Last of Deepslate) and the optional bosses.

## Asterion (`asterion`)

Source: Asterion (ported). **17 enemies**: 6 Normal, 7 Advanced, 3 Elite, 1 Miniboss. Mods: Groid World ports, MutantMonsters, The_Graveyard, alexsmobs, crypticfoes, eeeabsmobs, twilightforest.

| Mob | Registry ID | Source Mod | Classification | Original Habitat | Structure Associations | Combat Role | Reason for Selection | Model seen |
|---|---|---|---|---|---|---|---|---|
| Ghoul | `graveyard:ghoul` | The_Graveyard | Normal | #graveyard:ghoul_spawns (w25) | graveyard small/medium/large, ruins | melee | Grey-brown rotting dead from graveyards and ruins: the crypt's common corpse. | no |
| Revenant | `graveyard:revenant` | The_Graveyard | Normal | #graveyard:revenant_spawns (w25) | graveyards, ruins | melee | A grey skeleton with a split jaw (GeckoLib, own attack animation): the brown-and-grey skeleton the brief asks for. | yes |
| Immortal Skeleton | `eeeabsmobs:immortal_skeleton` | eeeabsmobs | Normal | EEEAB: only as the Immortal host | the Immortal's structure | melee | Grey bone legionaries with their own weapons and animations: Asterion's skeleton rank and file. | no |
| Immortal Skeleton(Archer) | `eeeabsmobs:immortal_archer` | eeeabsmobs | Normal | EEEAB: only as the Immortal host | the Immortal's structure | ranged | The same legion's archer: the ranged line, in the same bones. | no |
| Maze Slime | `twilightforest:maze_slime` | twilightforest | Normal | Twilight Forest | Labyrinth | melee (splitter) | A slime skinned in maze brick, native to a labyrinth: the cheap filler that already looks like the walls. | no |
| Slime Beetle | `twilightforest:slime_beetle` | twilightforest | Normal | Twilight Forest | Labyrinth | ranged | Spits slowing slime from range and backs off (AvoidEntity + RangedAttack). Asterion's own roster is beetles; this is the nearest we have installed. | no |
| Minotaur | `twilightforest:minotaur` | twilightforest | Advanced | Twilight Forest | Labyrinth | brute (charger) | The labyrinth's herd under the Minotaur boss: a telegraphed charge (ChargeAttackGoal). | no |
| Fire Beetle | `twilightforest:fire_beetle` | twilightforest | Advanced | Twilight Forest | Labyrinth | ranged (breath) | A cone of fire breath (BreathAttackGoal): Greek fire on legs, standing in for Asterion's Bombardier Beetle. | no |
| Pinch Beetle | `twilightforest:pinch_beetle` | twilightforest | Advanced | Twilight Forest | Labyrinth | disruptor (grabber) | Charges, pinches and carries you off (40 hp): dangerous next to a spike pit or a spewer. | no |
| Immortal Skeleton(Knight) | `eeeabsmobs:immortal_knight` | eeeabsmobs | Advanced | EEEAB: only as the Immortal host | the Immortal's structure | defender | The legion's armoured line-holder. | no |
| Skeleton Creeper | `graveyard:skeleton_creeper` | The_Graveyard | Advanced | #graveyard:skeleton_creeper_spawns (w20) | graveyards, ruins | disruptor (exploder) | A creeper of bones: the crypt's exploder without a green creeper in a brown dungeon. | yes |
| Petrified | `crypticfoes:petrified` | crypticfoes | Advanced | Cryptic Foes (no biome spawn: placed) | none found | ranged (kiter) | A tan, clay-coloured skeleton hung from a stone that throws rocks and keeps away (PetrifiedShootStoneGoal, AvoidEntity): the right clay palette and a real ranged pattern. | yes |
| Skeleton Ninja | `groidcinematics:sm_ninjaskeleton` | Groid World port | Advanced | Special Mobs: replaces skeletons | none | ambusher | Disguises itself as a block and springs when you pass: made for a maze of identical brick. | yes |
| Cave Centipede | `alexsmobs:centipede_head` | alexsmobs | Elite | Alex's Mobs: caves below y0 | none | brute (segmented) | A long armoured cave centipede (35 hp head, 8 dmg, armour 6). Asterion's own Centipede is not ported; this is the installed equivalent. | no |
| Immortal Shaman | `eeeabsmobs:immortal_shaman` | eeeabsmobs | Elite | EEEAB: only as the Immortal host | the Immortal's structure | support / summoner | 80 hp: summons, bombs, turns your allies (ShamanSummon, ShamanBombing, ShamanWololo) and keeps its distance. An elite by behaviour, not by health. | yes |
| Immortal Executioner | `eeeabsmobs:immortal_executioner` | eeeabsmobs | Elite | EEEAB: only as the Immortal host | the Immortal's structure | brute | 120 hp with two named attacks (ExecutionerCull, ExecutionerSharpImpact). Used as itself here, not as a re-skin. | yes |
| Mutant Skeleton | `mutantmonsters:mutant_skeleton` | MutantMonsters | Miniboss | Mutant Monsters: replaces a skeleton rarely | none | ranged / melee | Groid miniboss tag. Multishot, a rib-cage constrict and a leap (MultiShot, ConstrictRibs): a giant brown-grey skeleton for the ossuary arena. | yes |

**Wanted, not selectable yet:**

- **Rune Beetle, Bombardier Beetle, Queen Beetle, Centipede, Construct** (Asterion 1.6.9 (not ported)): Asterion's own lesser creatures. Our port took only the Minotaur and its arena (docs/THIRD_PARTY.md: "Not ported at all: ... beetles, centipede, construct"); their names are still in our en_us. The Asterion jar is no longer on this machine, so none of them could be inspected: registry names only. These are the dungeon's true roster and should replace the Twilight Forest beetles and the Alex's Mobs centipede once ported.

Why this set: Asterion's own roster is **beetles, a centipede and a construct** under a Minotaur, and none of them is ported. Until they are, the nearest installed mobs stand in: Twilight Forest's labyrinth natives (minotaurs, three beetles, the brick slime), a cave centipede, and for the crypt half, grey skeletons (the Immortal legion, the Revenant) and the Graveyard's dead. Left the set: Kobolediator (a desert pyramid's gladiator), Ignited Berserker (a Nether arena), goblin knights, the Acolyte, the Graveyard Wraith (moved to the Barrow).

## Toxic Caves (`toxic`)

Source: Alex's Caves (Toxic Caves). **11 enemies**: 4 Normal, 4 Advanced, 1 Elite, 2 Miniboss. Mods: Groid World ports, More Critters, MutantMonsters, Opposing-Force, alexscaves, forge-dungeonsdelight, skarrier_mobs.

| Mob | Registry ID | Source Mod | Classification | Original Habitat | Structure Associations | Combat Role | Reason for Selection | Model seen |
|---|---|---|---|---|---|---|---|---|
| Gammaroach | `alexscaves:gammaroach` | alexscaves | Normal | alexscaves:toxic_caves (w55) | none | melee (swarm) | The Toxic Caves' own vermin (14 hp, fast). Swarm filler from the source biome. | yes |
| Slug | `opposing_force:slug` | Opposing-Force | Normal | opposing_force:has_monster/slug (w100), damp caves | none | melee (infests) | Its bite leaves Slug Infestation (more slugs burst from the victim) and poison: disease as a mechanic. | yes |
| Rotten Zombie | `dungeonsdelight:rotten_zombie` | forge-dungeonsdelight | Normal | Dungeons Delight: raised by the Monster Yam | none | melee | A zombie mottled teal and purple with rot (armour 6): reads as contaminated flesh. | yes |
| Venomous Spider | `groidcinematics:sm_poisonspider` | Groid World port | Normal | Special Mobs: replaces spiders | none | skirmisher | A full-size spider with the cave spider's venom, in acid green. | yes |
| Nucleeper | `alexscaves:nucleeper` | alexscaves | Advanced | alexscaves:toxic_caves (w45) | none | disruptor (exploder) | The source biome's signature: a walking warhead (40 hp) with a siren and a huge radioactive blast. Kill it or leave. | yes |
| Amalgam | `more_critters:amalgam` | More Critters | Advanced | More Critters (no biome spawn found) | none | melee (mutant) | A zombie, a skeleton and a creeper fused in one body: the "mutated anatomy" the brief asks for, already modelled. | yes |
| Gadlisk | `skarrier_mobs:gadlisk` | skarrier_mobs | Advanced | any overworld (w12) | none | disruptor (plague) | A lime, frilled lizard whose attacks give Contagion and Poison and leave a gas cloud (gad_cloud). | yes |
| Potion Slime | `groidcinematics:sm_potionslime` | Groid World port | Advanced | Special Mobs: replaces slimes | none | melee (random effect) | A slime filled with a random potion it gives on every hit, coloured by it: chemical sludge. | no |
| Viruleon | `skarrier_mobs:viruleon` | skarrier_mobs | Elite | any overworld (w100) | none | brute | 100 hp, a black scorpion-tailed beast with green claws, a wind-up strike and a cooldown (ViruleonAttackTimer/Cooldown). The elite Toxic never had. | yes |
| Brainiac | `alexscaves:brainiac` | alexscaves | Miniboss | alexscaves:toxic_caves (w160) | none | ranged / melee | Groid miniboss tag. Picks up waste barrels and throws them, lashes with its tongue (BrainiacEntity$PickupBarrel): the source biome's own heavy. | yes |
| Mutant Zombie | `mutantmonsters:mutant_zombie` | MutantMonsters | Miniboss | Mutant Monsters: replaces a zombie rarely | none | brute | Groid miniboss tag. Roar, ground slam, throw, and it gets back up unless burned: a mutant in the literal sense. | yes |

Why this set: the Toxic Caves biome has only three hostile mobs of its own (Gammaroach, Nucleeper, Brainiac); the Raycat we had as "ranged" is a pet. The rest are chosen for disease or mutation as a **mechanic** (Slug infestation, Gadlisk contagion, a potion-filled slime, a fused Amalgam). **Gap: no flyer, and no ranged mob but the Brainiac.** Nothing installed is both airborne and toxic.

## Magnetic Caves (`magnetic`)

Source: Alex's Caves (Magnetic Caves). **12 enemies**: 4 Normal, 4 Advanced, 2 Elite, 2 Miniboss. Mods: Groid World ports, L_Enders_Cataclysm, More Critters, Opposing-Force, alexscaves, alexsmobs, eeeabsmobs.

| Mob | Registry ID | Source Mod | Classification | Original Habitat | Structure Associations | Combat Role | Reason for Selection | Model seen |
|---|---|---|---|---|---|---|---|---|
| Teletor | `alexscaves:teletor` | alexscaves | Normal | alexscaves:magnetic_caves (w225) | none | ranged | Floats and fights with a weapon it holds magnetically (magnetic_weapon entity): the biome's commonest mob. | yes |
| Ferrouslime | `alexscaves:ferrouslime` | alexscaves | Normal | alexscaves:magnetic_caves (w200) | none | melee (merges) | Iron-filing slimes that pull together into a bigger one (FerrouslimeEntity$FormGoal): kill them apart. | yes |
| Volt | `opposing_force:volt` | Opposing-Force | Normal | opposing_force:has_monster/volt (w60), caves | none | ranged | Leaps and fires electric charges (VoltShoot, VoltLeap); dark blue with cyan arcs, the caves' colours. | yes |
| Rocky Roller | `alexsmobs:rocky_roller` | alexsmobs | Normal | Alex's Mobs: dripstone caves | none | skirmisher (roller) | A stone-shelled cave animal that rolls into you (armour 20) and drops stalactites: the "appropriate cave creature" beside the magnetic ones. | yes |
| Boundroid | `alexscaves:boundroid` | alexscaves | Advanced | alexscaves:magnetic_caves (w350) | none | skirmisher (dropper) | Hangs from its winch on the ceiling and drops on you (armour 20; boundroid_winch): uses the cave roof. | yes |
| ShockCube | `more_critters:shock_cube` | More Critters | Advanced | More Critters (no biome spawn found) | none | disruptor | A hollow cyan cube that throws you about with shocks. | yes |
| Relic Observer | `eeeabsmobs:relic_observer` | eeeabsmobs | Advanced | EEEAB: Guling relic ruins | EEEAB ruins | flyer (turret) | A black, cyan-lit machine eye that calls lightning (50 hp, armour 10). | yes |
| Lightning Creeper | `groidcinematics:sm_lightningcreeper` | Groid World port | Advanced | Special Mobs: replaces creepers | none | disruptor (exploder) | Calls lightning where it blows: an electrical exploder in pale blue. | yes |
| Magnetron | `alexscaves:magnetron` | alexscaves | Elite | alexscaves:magnetic_caves (w80) | none | brute (assembles) | Builds its body out of loose metal blocks and rolls as a wheel (moving_metal_block): only 30 hp, an elite by mechanic. | yes |
| Relic Ripper | `eeeabsmobs:relic_ripper` | eeeabsmobs | Elite | EEEAB: Guling relic ruins | EEEAB ruins | melee | 75 hp machine with a sawing combo (RRCuttingAttack) and lightning. | yes |
| Relic Earthshaker | `eeeabsmobs:relic_earthshaker` | eeeabsmobs | Miniboss | EEEAB: Guling relic ruins | EEEAB ruins | brute | Groid miniboss tag. 150 hp, armour 15, ground-shaking dust rings. | yes |
| Amethyst Crab | `cataclysm:amethyst_crab` | L_Enders_Cataclysm | Miniboss | underground | cataclysm:amethyst_nest | brute | Groid miniboss tag. A crystal-backed cave crab (200 hp) with a burrow and a smash: the "crystalline and cave-dwelling" half of the brief. | yes |

Why this set: all four hostile Magnetic Caves mobs, then electricity (Volt, Shock Cube, Lightning Creeper), EEEAB's Relic machines (black, cyan-lit, lightning: they read as things the magnetism woke), and two plain cave animals for the "cave" half (Rocky Roller, Amethyst Crab). The Notor is left out: it only scans. Toxic and Magnetic share no mob.

## Cursed Tomb (`tomb`)

Source: Cataclysm (Cursed Pyramid) + desert mobs. **11 enemies**: 4 Normal, 4 Advanced, 1 Elite, 2 Miniboss. Mods: EnemyExpansion, Groid World ports, L_Enders_Cataclysm, alexsmobs, legendarymonsters, minecraft, mutantmore, skarrier_mobs.

| Mob | Registry ID | Source Mod | Classification | Original Habitat | Structure Associations | Combat Role | Reason for Selection | Model seen |
|---|---|---|---|---|---|---|---|---|
| Koboleton | `cataclysm:koboleton` | L_Enders_Cataclysm | Normal | desert | cataclysm:desert_site, desert_occupied_village, Cursed Pyramid | skirmisher | The pyramid's own skeleton raider (fast, 25 hp; it knocks your weapon away). Named in the brief. | yes |
| Husk | `minecraft:husk` | minecraft | Normal | desert | desert pyramids, villages | melee | The desert dead; Hunger on hit. | no |
| Scorpion | `enemyexpansion:scorpion` | EnemyExpansion | Normal | hot overworld biomes (w100) | none | skirmisher | A brown, plated scorpion with a leap and a venomous tail: the brief's scorpion. | yes |
| Weathered Skeleton | `groidcinematics:sm_weatheredskeleton` | Groid World port | Normal | Special Mobs: replaces skeletons in deserts | none | ranged | Fast, sun-proof, Hunger on arrows: a desert skeleton archer, which the Tomb lacked. | yes |
| Guster | `alexsmobs:guster` | alexsmobs | Advanced | Alex's Mobs: deserts and badlands | none | ranged | A living sandstorm: sand shots, and it lifts and throws you. | yes |
| Bomber | `legendary_monsters:bomber` | legendarymonsters | Advanced | desert (w75) | legendary_monsters:ruined_pyramid | disruptor (exploder) | A sand-coloured bomber that swells and bursts (BomberSwellGoal), native to a ruined pyramid. | no |
| Snap | `skarrier_mobs:snap` | skarrier_mobs | Advanced | desert (w20) | none | trap | Buried jaws: 5 hp, 10 damage, does not move. A living trap for corridors. | no |
| Desert Spider | `groidcinematics:sm_desertspider` | Groid World port | Advanced | Special Mobs: replaces spiders in deserts | none | disruptor | Blinds, slows, nauseates and gives Vulnerability: the curse-giver. | yes |
| Wadjet | `cataclysm:wadjet` | L_Enders_Cataclysm | Elite | desert | cataclysm Cursed Pyramid (own room) | ranged / melee | Groid miniboss tag, but 150 hp and a pyramid room guard in its own mod: used here as the Tomb's elite. Spear charge and sandstorm magic. | yes |
| Kobolediator | `cataclysm:kobolediator` | L_Enders_Cataclysm | Miniboss | desert | cataclysm Cursed Pyramid (own room) | brute | Groid miniboss tag. The pyramid's gladiator (180 hp, sleeps until woken). Belongs here and nowhere else. | yes |
| Mutant Husk | `mutantmore:mutant_husk` | mutantmore | Miniboss | Mutant More: deserts | none | brute | Groid miniboss tag. Sand geysers and a boss bar of its own. | yes |

**Wanted, not selectable yet:**

- **Mummy Cat, Reanimated, Scarab Beetle** (Arkane Domains (pharaoh's pyramid)): Right habitat (a cursed pharaoh's pyramid); models did not render and the code is thin. Need an in-game look before a decision.

Why this set: Cataclysm's Cursed Pyramid inhabitants (Koboleton, Kobolediator, Wadjet) plus mobs whose own mods put them in deserts and pyramids (Bomber, Guster, Scorpion, Snap, Husk). The Wadjet carries the miniboss tag and is used here as the elite: in its own mod it is a room guard, 150 hp. Left the set: Dune Sentinel (tier 3 boss), Skeloraptor (a pet), ghouls, wraiths and gargoyles (graveyard and tower mobs), Skeletosaurus (moved to the Sanctum, where its own mod spawns it).

## Copper Works (`copper`)

Source: concept: no source mod. **16 enemies**: 6 Normal, 6 Advanced, 2 Elite, 2 Miniboss. Mods: Dungeon Now Loading, Groid World ports, L_Enders_Cataclysm, Yazz's Dungeons The Sequel, illageandspillagerespillaged, legionary, skarrier_mobs, twilightforest.

| Mob | Registry ID | Source Mod | Classification | Original Habitat | Structure Associations | Combat Role | Reason for Selection | Model seen |
|---|---|---|---|---|---|---|---|---|
| Copper Creep | `dungeonnowloading:copper_creep` | Dungeon Now Loading | Normal | Dungeon Now Loading | none found in its structures | disruptor (exploder) | A creeper of copper that sits, hates water and calls lightning: the only mob in the pack literally made of copper. | yes |
| Flame Construct | `ydtwo:flame_construct` | Yazz's Dungeons The Sequel | Normal | Yazz's Dungeons | Yazz dungeon rooms | melee | A furnace on legs with a brazier head (fire, knockback): machinery that walks. | yes |
| Poker | `illageandspillage:poker` | illageandspillagerespillaged | Normal | Illage and Spillage: built by a Factory | none | melee | A small iron machine with cyan lights that stabs (6 hp): the factory's melee unit. | yes |
| Sniper | `illageandspillage:sniper` | illageandspillagerespillaged | Normal | Illage and Spillage: built by a Factory | none | ranged | The factory's ranged unit (4 hp). | yes |
| Beeper | `illageandspillage:beeper` | illageandspillagerespillaged | Normal | Illage and Spillage: built by a Factory | none | disruptor (exploder) | The factory's bomb: beeps, swells, bursts (BeeperSwellGoal). | yes |
| Oil Engineer | `groidcinematics:mb_oil_engineer` | Groid World port | Normal | Lu's More Bosses: the Copper Monstrosity's crew | none | ranged | The Copper Monstrosity's own worker (8 hp, ranged): already ported with the boss. | no |
| The Watcher | `cataclysm:the_watcher` | L_Enders_Cataclysm | Advanced | overworld | the Harbinger's laboratory | flyer (turret) | A red-eyed machine drone that strafes and shoots. | yes |
| Engineer | `illageandspillage:engineer` | illageandspillagerespillaged | Advanced | Illage and Spillage: raids | none | summoner | Throws machines down, repairs them, keeps away (ThrowMachineGoal, RepairGoal): kill the engineer or fight the factory. | yes |
| Chagrin Sentry | `illageandspillage:chagrin_sentry` | illageandspillagerespillaged | Advanced | Illage and Spillage: placed by Engineers | none | ranged (turret) | A fixed gun: rapid fire, can be stunned (RapidFireGoal, StunGoal). | yes |
| Carminite Golem | `twilightforest:carminite_golem` | twilightforest | Advanced | Twilight Forest | Dark Tower | brute | The Dark Tower's iron golem (40 hp, 9 dmg): a machine built to guard machinery. | no |
| Wheel of Death | `legionary:wheel_of_death` | legionary | Advanced | Legionary | the Unbreakable's arena | hazard | A spiked wheel that bounces round the room (64 hp, no attack of its own: contact): a moving gear. | no |
| Gatling Skeleton | `groidcinematics:sm_gatlingskeleton` | Groid World port | Advanced | Special Mobs: replaces skeletons | none | ranged (suppressor) | Fires almost every tick while walking slowly: a gun crew. | yes |
| Factory | `illageandspillage:factory` | illageandspillagerespillaged | Elite | Illage and Spillage: thrown by an Engineer | none | summoner (objective) | A stationary machine (30 hp) that keeps building Pokers, Snipers and Beepers until it is broken: an encounter objective. | yes |
| Armored Blaze | `groidcinematics:sm_armoredblaze` | Groid World port | Elite | Special Mobs: replaces blazes | none | ranged (plated) | Untouchable until its iron plates are knocked off by melee blows: a boiler with a lock on it. | no |
| The Prowler | `cataclysm:the_prowler` | L_Enders_Cataclysm | Miniboss | overworld | the Harbinger's laboratory | brute | Groid miniboss tag. A sawblade war machine (160 hp). | yes |
| Wrought | `skarrier_mobs:wrought` | skarrier_mobs | Miniboss | any overworld outside Alex's Caves (w34) | none | brute | Groid miniboss tag. A hulk of dark wrought iron and stone (120 hp) with shockwaves and three attack patterns. | yes |

Why this set: there is no copper mod, so this is the pack's machines: Illage and Spillage's whole **factory line** (an Engineer who throws down a Factory that builds Pokers, Snipers and Beepers, and a Sentry gun), which we had never used; the Harbinger's lab machines; a walking furnace; a Dark Tower golem; a bouncing spiked wheel. Left the set: the Immortal skeletons (undead, moved to Asterion), Wardlings (1 hp), Spawner Carrier (it is the Labyrinth's), the Automaton (brass: Dwemer). **Thin on elites** (a Factory and a plated blaze).

## Frozen Prison (`frozen`)

Source: Cataclysm (Frosted Prison). **13 enemies**: 4 Normal, 5 Advanced, 2 Elite, 2 Miniboss. Mods: Groid World ports, L_Enders_Cataclysm, aquamirae, minecraft, mutantmore, skarrier_mobs, twilightforest.

| Mob | Registry ID | Source Mod | Classification | Original Habitat | Structure Associations | Combat Role | Reason for Selection | Model seen |
|---|---|---|---|---|---|---|---|---|
| Draugr | `cataclysm:draugr` | L_Enders_Cataclysm | Normal | frozen biomes | cataclysm Frosted Prison (draugr_axe, draugr_sword pieces) | melee | The Frosted Prison's inmate (28 hp): the source structure's base enemy. | yes |
| Stray | `minecraft:stray` | minecraft | Normal | frozen biomes | none | ranged | Slowing arrows; the vanilla frozen dead. | no |
| Tortured Soul | `aquamirae:tortured_soul` | aquamirae | Normal | aquamirae:ice_maze | frozen ships (aquamirae shelters) | melee | A drowned sailor cased in ice shards: frozen undead from another frozen structure, visually distinct from the draugr. | yes |
| Maw | `aquamirae:maw` | aquamirae | Normal | aquamirae:ice_maze (w200) | none | skirmisher | A pale ice-maze predator that leaps (LeapAtTarget): the prison's vermin. | yes |
| Elite Draugr | `cataclysm:elite_draugr` | L_Enders_Cataclysm | Advanced | frozen biomes | cataclysm Frosted Prison (own piece) | ranged | Crossbow draugr with a reload you can punish (CrossBowReload/Shoot). | yes |
| Winter Wolf | `twilightforest:winter_wolf` | twilightforest | Advanced | twilightforest:snowy_forest (w5) | none | skirmisher (breath) | A cone of frost breath and a leap. | no |
| Freeze | `skarrier_mobs:freeze` | skarrier_mobs | Advanced | any overworld (w10), cold | none | disruptor | A pillar of living ice (40 hp) that freezes you solid (setTicksFrozen, Frostbite). | yes |
| Snow Creeper | `groidcinematics:sm_snowcreeper` | Groid World port | Advanced | Special Mobs: replaces creepers in snow | none | disruptor (exploder) | Its blast cases the room in ice and raises strays. | yes |
| Ice Witch | `groidcinematics:sm_icewitch` | Groid World port | Advanced | Special Mobs: replaces witches in snow | none | support | Slows you, then walls you in with ice: you need a pickaxe mid-fight. | yes |
| Royal Draugr | `cataclysm:royal_draugr` | L_Enders_Cataclysm | Elite | frozen biomes | cataclysm Frosted Prison (own pieces) | defender | The prison's shielded captain (blocks, armour 5). Low health for an elite: an elite by its block. | yes |
| Icy Enderman | `groidcinematics:sm_icyenderman` | Groid World port | Elite | Special Mobs: replaces endermen in snow | none | skirmisher | Slowness V and Mining Fatigue on hit, teleports: the one that punishes standing still. | yes |
| Aptrgangr | `cataclysm:aptrgangr` | L_Enders_Cataclysm | Miniboss | frozen biomes | cataclysm Frosted Prison (own room) | brute | Groid miniboss tag. The prison's giant (160 hp). | yes |
| Mutant Frozen Zombie | `mutantmore:mutant_frozen_zombie` | mutantmore | Miniboss | Mutant More: frozen biomes | none | brute | Groid miniboss tag. Icicle attacks, its own boss bar. | yes |

Why this set: the Frosted Prison's four inmates (Draugr, Elite Draugr, Royal Draugr, Aptrgangr) and frozen things from other frozen places: Aquamirae's ice maze (Tortured Soul, Maw), a living ice pillar, a frost-breathing wolf. Left the set: every Mebahel draugr (they are the Barrow's), the Frostbitten Golem (tier 2 boss), Twilight's ice cores and Snow Guardian.

## Stone Labyrinth (`stone_labyrinth`)

Source: Dungeon Now Loading. **13 enemies**: 4 Normal, 5 Advanced, 3 Elite, 1 Miniboss. Mods: Dungeon Now Loading, Opposing-Force, legendarymonsters, mutantmore, skarrier_mobs, twilightforest.

| Mob | Registry ID | Source Mod | Classification | Original Habitat | Structure Associations | Combat Role | Reason for Selection | Model seen |
|---|---|---|---|---|---|---|---|---|
| Hollow | `dungeonnowloading:hollow` | Dungeon Now Loading | Normal | Dungeon Now Loading | dungeonnowloading:labyrinth | melee (charger) | The Labyrinth's shade: a pair of eyes that breaks torches and charges (HollowBreakLight, HollowChargeAttack). | yes |
| Whimper | `dungeonnowloading:whimper` | Dungeon Now Loading | Normal | Dungeon Now Loading | labyrinth (set free from Sealed Chaos) | flyer | A small flying charger (WhimperChargeAttack). | yes |
| Zombiflore | `skarrier_mobs:zombiflore` | skarrier_mobs | Normal | jungle, sparse_jungle, lush_caves (w20) | none | melee (two-stage) | A corpse run by a jungle flower: kill it and the flower head (flore_head) comes off and keeps coming. | no |
| Hanging Spider | `opposing_force:hanging_spider` | Opposing-Force | Normal | opposing_force:has_monster/hanging_spider (w50) | none | ambusher | Hangs on a thread from the ceiling and drops (HangingSpiderCeilingTarget): for the overgrown halls. | yes |
| Scuttle | `dungeonnowloading:scuttle` | Dungeon Now Loading | Advanced | Dungeon Now Loading | labyrinth (sleeps until you come near) | ranged (turret) | A stone crab-statue (50 hp, armour 20) that wakes and sweeps a flamethrower. | yes |
| Sealed Chaos | `dungeonnowloading:sealed_chaos` | Dungeon Now Loading | Advanced | Dungeon Now Loading | labyrinth | ranged (stationary) | A caged thing that cannot move and throws chaos bolts; breaking it frees a Whimper. | yes |
| Skeleton Druid | `twilightforest:skeleton_druid` | twilightforest | Advanced | twilightforest:dark_forest, spooky_forest (w5) | treehouses | ranged (caster) | Nature bolts that poison: the priest of an overgrown ruin. | no |
| Carniflore | `skarrier_mobs:carniflore` | skarrier_mobs | Advanced | jungle, lush_caves (w60) | none | trap | A rooted carnivorous plant (60 hp, 8 dmg, resistance while closed). | yes |
| Ambusher | `legendary_monsters:ambusher` | legendarymonsters | Advanced | Legendary Monsters | legendary_monsters:ancient_stronghold | ambusher | A spiked slab that lies in the floor of an ancient stronghold and bites (50 hp): a ruin's own trap creature. | yes |
| Garhold | `dungeonnowloading:garhold` | Dungeon Now Loading | Elite | Dungeon Now Loading | labyrinth (chained to the ceiling) | flyer (grabber) | A stone gargoyle that hovers, dives, seizes you and carries you (GarholdDiveCapture); breaks into a Broken Garhold. | yes |
| Ballista Golem | `dungeonnowloading:ballista_golem` | Dungeon Now Loading | Elite | Dungeon Now Loading | labyrinth (sleeps) | ranged | 100 hp, 19 dmg: explosive bolts, a reload window and a melee swat. | no |
| Spawner Carrier | `dungeonnowloading:spawner_carrier` | Dungeon Now Loading | Elite | Dungeon Now Loading | dungeonnowloading:labyrinth (spawn override) | summoner | Walks with a live spawner on its back (100 hp), smashes, and the spawner keeps working. | no |
| Mutant Jungle Zombie | `mutantmore:mutant_jungle_zombie` | mutantmore | Miniboss | Mutant More: jungles | none | brute | Groid miniboss tag. A vine-grown giant with a choke grab. | yes |

Why this set: every non-boss Labyrinth mob of Dungeon Now Loading except the Copper Creep (Copper Works) and the Repulsor (a trap). The jungle half comes from mobs that spawn in jungles (Zombiflore, Carniflore, Mutant Jungle Zombie) and a ruin's own trap creature (Ambusher). Left the set: vanilla zombies and skeletons, kobolds, goblin knights, the tame Stone Golem.

## Soul Sanctum (`sanctum`)

Source: Jaden's Nether Expansion. **14 enemies**: 6 Normal, 4 Advanced, 2 Elite, 2 Miniboss. Mods: Jadens-Nether-Expansion, alexsmobs, bygonenether, endermanoverhaul, legendarymonsters.

| Mob | Registry ID | Source Mod | Classification | Original Habitat | Structure Associations | Combat Role | Reason for Selection | Model seen |
|---|---|---|---|---|---|---|---|---|
| Vessel | `netherexp:vessel` | Jadens-Nether-Expansion | Normal | soul_sand_valley, black_ice_glaciers (w30) | netherexp:sanctum, mega_fossil_campsite | ranged | The Sanctum's soul-thrower (24 hp): source structure, source biome. | yes |
| Ecto Slab | `netherexp:ecto_slab` | Jadens-Nether-Expansion | Normal | Nether Expansion | netherexp:sanctum | melee (splitter) | A soul-fire slime whose touch levitates and confuses. | yes |
| Carcass | `netherexp:carcass` | Jadens-Nether-Expansion | Normal | Nether Expansion | netherexp:sanctum | melee (rises again) | A red, flayed skeleton that lies as a prop and reanimates after it is killed (IsReanimated, ReanimationCooldown). In the Sanctum's own files and never used by us. | yes |
| Wex | `bygonenether:wex` | bygonenether | Normal | Bygone Nether | catacombs (soul sand valley), with Wraithers | flyer | A pale blue soul vex: the Catacombs' swarm. | yes |
| Wraither | `bygonenether:wraither` | bygonenether | Normal | Bygone Nether | catacombs (soul sand valley) | melee | A ragged wither skeleton that releases a Wex when it dies. | no |
| Soul Vulture | `alexsmobs:soul_vulture` | alexsmobs | Normal | Alex's Mobs: soul sand valley, on fossils | none | flyer (leech) | Perches on bones, dives, drains health to heal itself. | yes |
| Apparition | `netherexp:apparition` | Jadens-Nether-Expansion | Advanced | soul_sand_valley, black_ice_glaciers (w30) | netherexp:sanctum | support (possessor) | A ghost that enters the room's gargoyle statues and fights from them (PossessGargoyleStatueGoal). | yes |
| Banshee | `netherexp:banshee` | Jadens-Nether-Expansion | Advanced | Nether Expansion | netherexp:sanctum (spawn override) | flyer (disruptor) | Teleports and screams: Nausea, Slowness, Weakness. | yes |
| Corpor | `bygonenether:corpor` | bygonenether | Advanced | Bygone Nether | catacombs | brute | A heavy wither skeleton (60 hp). | yes |
| Soulsand Valley Enderman | `endermanoverhaul:soulsand_valley_enderman` | endermanoverhaul | Advanced | #endermanoverhaul:soulsand_valley_spawns (w2) | none | skirmisher | A fast, skeletal enderman wrapped in soul fire (30 hp, 10 dmg, speed 0.35). | yes |
| Stampede | `netherexp:stampede` | Jadens-Nether-Expansion | Elite | Nether Expansion | none found | brute | 80 hp: charges, picks things up, heals; anger spreads to its kind. | yes |
| Wither Skeleton Knight | `bygonenether:wither_skeleton_knight` | bygonenether | Elite | Bygone Nether | catacombs | defender | 60 hp with a shield it can lose (disable it with an axe). | yes |
| Withered Abomination | `legendary_monsters:withered_abomination` | legendarymonsters | Miniboss | Nether | legendary_monsters:soul_fortress_remains | brute | Groid miniboss tag. The soul fortress's guardian (190 hp). | yes |
| Skeletosaurus | `legendary_monsters:skeletosaurus` | legendarymonsters | Miniboss | soul_sand_valley (w0.5) | skeletosaurus_nest | brute | Groid miniboss tag. A fossil that walks; its own mod puts it in the Soul Sand Valley, not the desert we had it in. | yes |

**Wanted, not selectable yet:**

- **Wisper** (Skarrier Mobs): Soul Sand Valley native (w4), floats, fires wither-skull barrages. Model did not render.

Why this set: six Nether Expansion mobs, four of them listed in the Sanctum structure's own files (Vessel, Apparition, Banshee, Ecto Slab, plus the Carcass we had missed), then the Soul Sand Valley's other natives: Bygone Nether's catacomb dead and their Wex, the Soul Vulture, the valley's enderman, the Skeletosaurus and the soul fortress's Abomination. Left the set: vanilla skeletons, the Warphopper (a Warped Forest animal), the Wisp (passive).

## Dwemer Ruin (`dwemer`)

Source: Mebahel's Dwarven (ported). **5 enemies**: 1 Normal, 2 Advanced, 1 Elite, 1 Miniboss. Mods: Groid World ports.

| Mob | Registry ID | Source Mod | Classification | Original Habitat | Structure Associations | Combat Role | Reason for Selection | Model seen |
|---|---|---|---|---|---|---|---|---|
| Dwarven Spider | `groidcinematics:mb_dwarven_spider` | Groid World port | Normal | Mebahel: Dwemer ruins | Dwemer ruins | melee | The source mod's worker automaton. | no |
| Dwarven Sphere | `groidcinematics:mb_dwarven_sphere` | Groid World port | Advanced | Mebahel: Dwemer ruins | Dwemer ruins | ranged / melee | Rolls as a ball, unfolds, shoots a crossbow and fights with a blade. | no |
| Dwarven Spider Guardian | `groidcinematics:mb_dwarven_spider_guardian` | Groid World port | Advanced | Mebahel: Dwemer ruins | Dwemer ruins | skirmisher | The larger spider with a jump attack. | no |
| Automaton | `groidcinematics:myth_automaton` | Groid World port | Elite | Mobs of Mythology (ported) | none | brute | A brass colossus (100 hp, 16 dmg): the only other brass construct we have. | yes |
| Dwarven Centurion | `groidcinematics:mb_dwarven_centurion` | Groid World port | Miniboss | Mebahel: Dwemer ruins | Dwemer ruins | brute (steam) | The source mod's giant: steam breath, hammer and axe arms. | no |

**Wanted, not selectable yet:**

- **Gilded Golem** (Cult of Azazel): Gold golem; model not seen.

Why this set: Mebahel's Dwarven mod has four automatons and all four are here, with our one other brass construct. **This is the thinnest set (5)** and nothing else in the pack is brass: the iron-and-cyan factory machines are the Copper Works', stone golems are the Labyrinth's. Gap: no flyer, no support, one Normal.

## Draugr Barrow (`draugr`)

Source: Mebahel's Draugrs (ported). **11 enemies**: 4 Normal, 3 Advanced, 2 Elite, 2 Miniboss. Mods: Groid World ports, The_Graveyard, legendarymonsters.

| Mob | Registry ID | Source Mod | Classification | Original Habitat | Structure Associations | Combat Role | Reason for Selection | Model seen |
|---|---|---|---|---|---|---|---|---|
| Draugr | `groidcinematics:mb_draugr` | Groid World port | Normal | Mebahel: Nordic barrows | barrows | melee | Blocks, drinks potions, melee: the barrow's dead. | no |
| Draugr Archer | `groidcinematics:mb_draugr_archer` | Groid World port | Normal | Mebahel: Nordic barrows | barrows | ranged | The archer. | no |
| Skeleton Warrior | `groidcinematics:mb_skeleton_warrior` | Groid World port | Normal | Mebahel: Nordic barrows | barrows | melee | A skeleton that loses its head and fights on. | no |
| Wraith | `graveyard:wraith` | The_Graveyard | Normal | The Graveyard | crypts, graveyards | flyer | A hooded ghost that passes through the fight: the barrow has no flyer of its own. | yes |
| Draugr Wight | `groidcinematics:mb_draugr_wight` | Groid World port | Advanced | Mebahel: Nordic barrows | barrows | caster / melee | Frost spells and a blade. | no |
| Draugr Scourge | `groidcinematics:mb_draugr_scourge` | Groid World port | Advanced | Mebahel: Nordic barrows | barrows | disruptor | Ice-spike spell from range. | no |
| Flame Atronach | `groidcinematics:mb_flame_atronach` | Groid World port | Advanced | Mebahel (conjured) | barrows | ranged | Firebolts; the Infernal Draugr's companion. | no |
| Infernal Draugr | `groidcinematics:mb_infernal_draugr` | Groid World port | Elite | Mebahel: Nordic barrows | barrows | caster | Fire magic, dodges, conjures Flame Atronachs. | no |
| Haunted Knight | `legendary_monsters:haunted_knight` | legendarymonsters | Elite | Legendary Monsters | legendary_monsters:collapsed_kingdom | melee (parry) | A ghost in plate that parries (KnightParryGoal, a parry frame): punishes button-mashing. | no |
| Draugr Overlord | `groidcinematics:mb_draugr_overlord` | Groid World port | Miniboss | Mebahel: Nordic barrows | barrow end rooms | brute | The source mod's lord: shouts, blocks, its own boss bar. | no |
| Beheaded Knight | `legendary_monsters:beheaded_knight` | legendarymonsters | Miniboss | Legendary Monsters | collapsed_kingdom dungeon | brute | Groid miniboss tag. Grab-and-throw and a ghost uppercut (BHGrabAndThrow, GhostUppercut): a headless burial guardian. | yes |

**Wanted, not selectable yet:**

- **Cursed Armor** (Majrusz's Progressive Difficulty): Animated armour; class and model not resolved by the audit.

Why this set: all eight of Mebahel's Draugr-mod mobs, and three burial guardians it lacks: a ghost that flies (Wraith), a parrying ghost knight and a headless one. No Cataclysm draugr here and no Mebahel draugr in the Frozen Prison: the two sets share nothing.
