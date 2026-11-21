#!/usr/bin/env python3
"""Writes the Delve enemy research (docs/delve/research/) from the bytecode audit, the spawn scan and the decisions below.

  python tools/foe_audit.py && python tools/foe_spawns.py && python tools/foe_research.py      (from GroidWorld/)

The decisions (SEL, REJ, PENDING) are the hand-made part: change them here and re-run; the four documents and every count follow.
Research only: nothing here touches themes.json or encounters.json.
"""
import json, os, re, zipfile
from collections import Counter, defaultdict

GW = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
CACHE = os.path.join(GW, 'tools', '.cache', 'foe_audit')
OUT = os.path.join(GW, 'docs', 'delve', 'research')
SM_JAR = r'C:/Users/Nick/curseforge/minecraft/Instances/Test modpack/mods/specialmobs-1.20.1-4.1.25.jar'

SETS = [('archaion', 'Ancient Keep', 'Archaion (ported) + Alex\'s Caves Forlorn Hollows'), ('asterion', 'Asterion', 'Asterion (ported)'),
        ('toxic', 'Toxic Caves', 'Alex\'s Caves (Toxic Caves)'), ('magnetic', 'Magnetic Caves', 'Alex\'s Caves (Magnetic Caves)'),
        ('tomb', 'Cursed Tomb', 'Cataclysm (Cursed Pyramid) + desert mobs'), ('copper', 'Copper Works', 'concept: no source mod'),
        ('frozen', 'Frozen Prison', 'Cataclysm (Frosted Prison)'), ('stone_labyrinth', 'Stone Labyrinth', 'Dungeon Now Loading'),
        ('sanctum', 'Soul Sanctum', 'Jaden\'s Nether Expansion'), ('dwemer', 'Dwemer Ruin', 'Mebahel\'s Dwarven (ported)'),
        ('draugr', 'Draugr Barrow', 'Mebahel\'s Draugrs (ported)')]
N, A, E, M = 'Normal', 'Advanced', 'Elite', 'Miniboss'

# (set, id, class, role, habitat, structure, why)
SEL = [
 # ---- Ancient Keep
 ('archaion', 'groidcinematics:slated', N, 'melee', 'Archaion: the deepslate keep', 'Archaion keep rooms (spawners)', 'The source mod\'s own foot soldier: a deepslate-plated zombie (30 hp, 10 dmg). The line every Keep fight is built on.'),
 ('archaion', 'groidcinematics:wight', N, 'ranged', 'Archaion: the deepslate keep', 'Archaion keep rooms', 'Archaion\'s archer skeleton (22 hp): the Keep\'s ranged baseline, same palette as the Slated.'),
 ('archaion', 'alexscaves:corrodent', N, 'skirmisher (burrower)', 'alexscaves:forlorn_hollows (w90), underground', 'none', 'Digs through the floor and surfaces under you (CorrodentDigRandomly, CorrodentFearLight): a Deep Dark creature that makes the dark itself unsafe. Black and red, eyeless.'),
 ('archaion', 'alexscaves:vesper', N, 'flyer', 'alexscaves:forlorn_hollows (w60), cave ceilings', 'none', 'Hangs from the ceiling and swoops (VesperFlyAndHang): the Keep\'s tall halls get a threat from above.'),
 ('archaion', 'opposing_force:umber_spider', N, 'skirmisher', 'deep caves (opposing_force:has_monster/umber_spider)', 'none', 'Light-fearing cave spider with its own Gloom Toxin (UmberSpiderFearLight, leap). Black and violet: reads as a Deep Dark animal, not a recoloured spider.'),
 ('archaion', 'more_critters:shriekbat', N, 'flyer (disruptor)', 'caves outside the Alex\'s Caves biomes', 'none', 'A bat whose shriek is its attack (shriekbat_shriek particle, teleport dodge): sound as a weapon belongs with sculk.'),
 ('archaion', 'groidcinematics:haunter', A, 'support', 'Archaion: the deepslate keep', 'Archaion keep rooms', 'Archaion\'s own caster (40 hp). The Keep\'s support slot from its source mod.'),
 ('archaion', 'groidcinematics:grimoray', A, 'flyer', 'Archaion: the deepslate keep', 'Archaion keep rooms', 'Archaion\'s flying ray (GrimorayFlight): the source mod\'s aerial threat.'),
 ('archaion', 'alexscaves:underzealot', A, 'summoner (cultist)', 'alexscaves:forlorn_hollows (w100)', 'none (digs its own sacrifice pits)', 'Breaks light sources, moves in procession and drags victims to a sacrifice (UnderzealotBreakLight, CaptureSacrifice, Procession): the cult of an underground civilisation, exactly the brief.'),
 ('archaion', 'alexscaves:watcher', A, 'disruptor', 'alexscaves:forlorn_hollows', 'none', 'Possesses your view and walks you about (WatcherAttack): a mechanic nothing else in the pack has.'),
 ('archaion', 'groidcinematics:sm_darkcreeper', A, 'disruptor (exploder)', 'Special Mobs: replaces creepers in the dark', 'none', 'Its blast breaks every light nearby and leaves a Blindness cloud: the one creeper variant made for a dungeon about darkness.'),
 ('archaion', 'groidcinematics:brave', E, 'skirmisher', 'Archaion: the deepslate keep', 'Archaion keep rooms', 'Archaion\'s duelist (55 hp, 12 dmg, BraveDistanceAway / BraveSpreadTarget: it spaces itself and splits its attention between players).'),
 ('archaion', 'more_critters:custodian', E, 'ranged (beam)', 'More Critters: ancient cities', 'Ancient City (wakes from an Ancient Custodian statue)', 'A deepslate-and-sculk machine (150 hp) that opens, charges a laser and fires (custodian_lazer, laser_shoot_warden): an actual Ancient City guardian we had never used.'),
 ('archaion', 'groidcinematics:deepslate_sentinel', M, 'brute', 'Archaion: the deepslate keep', 'Archaion keep halls', 'Archaion\'s giant (100 hp, 15 dmg, PickUpRiders: it grabs and carries). The source mod\'s own miniboss.'),
 ('archaion', 'alexscaves:forsaken', M, 'brute (sonic)', 'alexscaves:forlorn_hollows (summoned by Underzealot sacrifice)', 'none', 'Groid miniboss tag. 250 hp, leaps, sonic attacks; in its own mod it is what the Underzealots\' ritual raises, so the two belong in one dungeon.'),
 ('archaion', 'skarrier_mobs:wretch', M, 'brute (blind hunter)', 'skarrier_mobs:alcaves_forlornhollows', 'none', '300 hp, blind: hunts by smell (detected_by_smell), roars, crumbles armour and narrows your sight (wretch_sight_reduction). Written for the Forlorn Hollows; we overlooked it entirely.'),
 # ---- Asterion
 ('asterion', 'graveyard:ghoul', N, 'melee', '#graveyard:ghoul_spawns (w25)', 'graveyard small/medium/large, ruins', 'Grey-brown rotting dead from graveyards and ruins: the crypt\'s common corpse.'),
 ('asterion', 'graveyard:revenant', N, 'melee', '#graveyard:revenant_spawns (w25)', 'graveyards, ruins', 'A grey skeleton with a split jaw (GeckoLib, own attack animation): the brown-and-grey skeleton the brief asks for.'),
 ('asterion', 'eeeabsmobs:immortal_skeleton', N, 'melee', 'EEEAB: only as the Immortal host', 'the Immortal\'s structure', 'Grey bone legionaries with their own weapons and animations: Asterion\'s skeleton rank and file.'),
 ('asterion', 'eeeabsmobs:immortal_archer', N, 'ranged', 'EEEAB: only as the Immortal host', 'the Immortal\'s structure', 'The same legion\'s archer: the ranged line, in the same bones.'),
 ('asterion', 'twilightforest:maze_slime', N, 'melee (splitter)', 'Twilight Forest', 'Labyrinth', 'A slime skinned in maze brick, native to a labyrinth: the cheap filler that already looks like the walls.'),
 ('asterion', 'twilightforest:slime_beetle', N, 'ranged', 'Twilight Forest', 'Labyrinth', 'Spits slowing slime from range and backs off (AvoidEntity + RangedAttack). Asterion\'s own roster is beetles; this is the nearest we have installed.'),
 ('asterion', 'twilightforest:minotaur', A, 'brute (charger)', 'Twilight Forest', 'Labyrinth', 'The labyrinth\'s herd under the Minotaur boss: a telegraphed charge (ChargeAttackGoal).'),
 ('asterion', 'twilightforest:fire_beetle', A, 'ranged (breath)', 'Twilight Forest', 'Labyrinth', 'A cone of fire breath (BreathAttackGoal): Greek fire on legs, standing in for Asterion\'s Bombardier Beetle.'),
 ('asterion', 'twilightforest:pinch_beetle', A, 'disruptor (grabber)', 'Twilight Forest', 'Labyrinth', 'Charges, pinches and carries you off (40 hp): dangerous next to a spike pit or a spewer.'),
 ('asterion', 'eeeabsmobs:immortal_knight', A, 'defender', 'EEEAB: only as the Immortal host', 'the Immortal\'s structure', 'The legion\'s armoured line-holder.'),
 ('asterion', 'graveyard:skeleton_creeper', A, 'disruptor (exploder)', '#graveyard:skeleton_creeper_spawns (w20)', 'graveyards, ruins', 'A creeper of bones: the crypt\'s exploder without a green creeper in a brown dungeon.'),
 ('asterion', 'crypticfoes:petrified', A, 'ranged (kiter)', 'Cryptic Foes (no biome spawn: placed)', 'none found', 'A tan, clay-coloured skeleton hung from a stone that throws rocks and keeps away (PetrifiedShootStoneGoal, AvoidEntity): the right clay palette and a real ranged pattern.'),
 ('asterion', 'groidcinematics:sm_ninjaskeleton', A, 'ambusher', 'Special Mobs: replaces skeletons', 'none', 'Disguises itself as a block and springs when you pass: made for a maze of identical brick.'),
 ('asterion', 'alexsmobs:centipede_head', E, 'brute (segmented)', 'Alex\'s Mobs: caves below y0', 'none', 'A long armoured cave centipede (35 hp head, 8 dmg, armour 6). Asterion\'s own Centipede is not ported; this is the installed equivalent.'),
 ('asterion', 'eeeabsmobs:immortal_shaman', E, 'support / summoner', 'EEEAB: only as the Immortal host', 'the Immortal\'s structure', '80 hp: summons, bombs, turns your allies (ShamanSummon, ShamanBombing, ShamanWololo) and keeps its distance. An elite by behaviour, not by health.'),
 ('asterion', 'eeeabsmobs:immortal_executioner', E, 'brute', 'EEEAB: only as the Immortal host', 'the Immortal\'s structure', '120 hp with two named attacks (ExecutionerCull, ExecutionerSharpImpact). Used as itself here, not as a re-skin.'),
 ('asterion', 'mutantmonsters:mutant_skeleton', M, 'ranged / melee', 'Mutant Monsters: replaces a skeleton rarely', 'none', 'Groid miniboss tag. Multishot, a rib-cage constrict and a leap (MultiShot, ConstrictRibs): a giant brown-grey skeleton for the ossuary arena.'),
 # ---- Toxic
 ('toxic', 'alexscaves:gammaroach', N, 'melee (swarm)', 'alexscaves:toxic_caves (w55)', 'none', 'The Toxic Caves\' own vermin (14 hp, fast). Swarm filler from the source biome.'),
 ('toxic', 'opposing_force:slug', N, 'melee (infests)', 'opposing_force:has_monster/slug (w100), damp caves', 'none', 'Its bite leaves Slug Infestation (more slugs burst from the victim) and poison: disease as a mechanic.'),
 ('toxic', 'dungeonsdelight:rotten_zombie', N, 'melee', 'Dungeons Delight: raised by the Monster Yam', 'none', 'A zombie mottled teal and purple with rot (armour 6): reads as contaminated flesh.'),
 ('toxic', 'groidcinematics:sm_poisonspider', N, 'skirmisher', 'Special Mobs: replaces spiders', 'none', 'A full-size spider with the cave spider\'s venom, in acid green.'),
 ('toxic', 'alexscaves:nucleeper', A, 'disruptor (exploder)', 'alexscaves:toxic_caves (w45)', 'none', 'The source biome\'s signature: a walking warhead (40 hp) with a siren and a huge radioactive blast. Kill it or leave.'),
 ('toxic', 'more_critters:amalgam', A, 'melee (mutant)', 'More Critters (no biome spawn found)', 'none', 'A zombie, a skeleton and a creeper fused in one body: the "mutated anatomy" the brief asks for, already modelled.'),
 ('toxic', 'skarrier_mobs:gadlisk', A, 'disruptor (plague)', 'any overworld (w12)', 'none', 'A lime, frilled lizard whose attacks give Contagion and Poison and leave a gas cloud (gad_cloud).'),
 ('toxic', 'groidcinematics:sm_potionslime', A, 'melee (random effect)', 'Special Mobs: replaces slimes', 'none', 'A slime filled with a random potion it gives on every hit, coloured by it: chemical sludge.'),
 ('toxic', 'skarrier_mobs:viruleon', E, 'brute', 'any overworld (w100)', 'none', '100 hp, a black scorpion-tailed beast with green claws, a wind-up strike and a cooldown (ViruleonAttackTimer/Cooldown). The elite Toxic never had.'),
 ('toxic', 'alexscaves:brainiac', M, 'ranged / melee', 'alexscaves:toxic_caves (w160)', 'none', 'Groid miniboss tag. Picks up waste barrels and throws them, lashes with its tongue (BrainiacEntity$PickupBarrel): the source biome\'s own heavy.'),
 ('toxic', 'mutantmonsters:mutant_zombie', M, 'brute', 'Mutant Monsters: replaces a zombie rarely', 'none', 'Groid miniboss tag. Roar, ground slam, throw, and it gets back up unless burned: a mutant in the literal sense.'),
 # ---- Magnetic
 ('magnetic', 'alexscaves:teletor', N, 'ranged', 'alexscaves:magnetic_caves (w225)', 'none', 'Floats and fights with a weapon it holds magnetically (magnetic_weapon entity): the biome\'s commonest mob.'),
 ('magnetic', 'alexscaves:ferrouslime', N, 'melee (merges)', 'alexscaves:magnetic_caves (w200)', 'none', 'Iron-filing slimes that pull together into a bigger one (FerrouslimeEntity$FormGoal): kill them apart.'),
 ('magnetic', 'opposing_force:volt', N, 'ranged', 'opposing_force:has_monster/volt (w60), caves', 'none', 'Leaps and fires electric charges (VoltShoot, VoltLeap); dark blue with cyan arcs, the caves\' colours.'),
 ('magnetic', 'alexsmobs:rocky_roller', N, 'skirmisher (roller)', 'Alex\'s Mobs: dripstone caves', 'none', 'A stone-shelled cave animal that rolls into you (armour 20) and drops stalactites: the "appropriate cave creature" beside the magnetic ones.'),
 ('magnetic', 'alexscaves:boundroid', A, 'skirmisher (dropper)', 'alexscaves:magnetic_caves (w350)', 'none', 'Hangs from its winch on the ceiling and drops on you (armour 20; boundroid_winch): uses the cave roof.'),
 ('magnetic', 'more_critters:shock_cube', A, 'disruptor', 'More Critters (no biome spawn found)', 'none', 'A hollow cyan cube that throws you about with shocks.'),
 ('magnetic', 'eeeabsmobs:relic_observer', A, 'flyer (turret)', 'EEEAB: Guling relic ruins', 'EEEAB ruins', 'A black, cyan-lit machine eye that calls lightning (50 hp, armour 10).'),
 ('magnetic', 'groidcinematics:sm_lightningcreeper', A, 'disruptor (exploder)', 'Special Mobs: replaces creepers', 'none', 'Calls lightning where it blows: an electrical exploder in pale blue.'),
 ('magnetic', 'alexscaves:magnetron', E, 'brute (assembles)', 'alexscaves:magnetic_caves (w80)', 'none', 'Builds its body out of loose metal blocks and rolls as a wheel (moving_metal_block): only 30 hp, an elite by mechanic.'),
 ('magnetic', 'eeeabsmobs:relic_ripper', E, 'melee', 'EEEAB: Guling relic ruins', 'EEEAB ruins', '75 hp machine with a sawing combo (RRCuttingAttack) and lightning.'),
 ('magnetic', 'eeeabsmobs:relic_earthshaker', M, 'brute', 'EEEAB: Guling relic ruins', 'EEEAB ruins', 'Groid miniboss tag. 150 hp, armour 15, ground-shaking dust rings.'),
 ('magnetic', 'cataclysm:amethyst_crab', M, 'brute', 'underground', 'cataclysm:amethyst_nest', 'Groid miniboss tag. A crystal-backed cave crab (200 hp) with a burrow and a smash: the "crystalline and cave-dwelling" half of the brief.'),
 # ---- Tomb
 ('tomb', 'cataclysm:koboleton', N, 'skirmisher', 'desert', 'cataclysm:desert_site, desert_occupied_village, Cursed Pyramid', 'The pyramid\'s own skeleton raider (fast, 25 hp; it knocks your weapon away). Named in the brief.'),
 ('tomb', 'minecraft:husk', N, 'melee', 'desert', 'desert pyramids, villages', 'The desert dead; Hunger on hit.'),
 ('tomb', 'enemyexpansion:scorpion', N, 'skirmisher', 'hot overworld biomes (w100)', 'none', 'A brown, plated scorpion with a leap and a venomous tail: the brief\'s scorpion.'),
 ('tomb', 'groidcinematics:sm_weatheredskeleton', N, 'ranged', 'Special Mobs: replaces skeletons in deserts', 'none', 'Fast, sun-proof, Hunger on arrows: a desert skeleton archer, which the Tomb lacked.'),
 ('tomb', 'alexsmobs:guster', A, 'ranged', 'Alex\'s Mobs: deserts and badlands', 'none', 'A living sandstorm: sand shots, and it lifts and throws you.'),
 ('tomb', 'legendary_monsters:bomber', A, 'disruptor (exploder)', 'desert (w75)', 'legendary_monsters:ruined_pyramid', 'A sand-coloured bomber that swells and bursts (BomberSwellGoal), native to a ruined pyramid.'),
 ('tomb', 'skarrier_mobs:snap', A, 'trap', 'desert (w20)', 'none', 'Buried jaws: 5 hp, 10 damage, does not move. A living trap for corridors.'),
 ('tomb', 'groidcinematics:sm_desertspider', A, 'disruptor', 'Special Mobs: replaces spiders in deserts', 'none', 'Blinds, slows, nauseates and gives Vulnerability: the curse-giver.'),
 ('tomb', 'cataclysm:wadjet', E, 'ranged / melee', 'desert', 'cataclysm Cursed Pyramid (own room)', 'Groid miniboss tag, but 150 hp and a pyramid room guard in its own mod: used here as the Tomb\'s elite. Spear charge and sandstorm magic.'),
 ('tomb', 'cataclysm:kobolediator', M, 'brute', 'desert', 'cataclysm Cursed Pyramid (own room)', 'Groid miniboss tag. The pyramid\'s gladiator (180 hp, sleeps until woken). Belongs here and nowhere else.'),
 ('tomb', 'mutantmore:mutant_husk', M, 'brute', 'Mutant More: deserts', 'none', 'Groid miniboss tag. Sand geysers and a boss bar of its own.'),
 # ---- Copper
 ('copper', 'dungeonnowloading:copper_creep', N, 'disruptor (exploder)', 'Dungeon Now Loading', 'none found in its structures', 'A creeper of copper that sits, hates water and calls lightning: the only mob in the pack literally made of copper.'),
 ('copper', 'ydtwo:flame_construct', N, 'melee', 'Yazz\'s Dungeons', 'Yazz dungeon rooms', 'A furnace on legs with a brazier head (fire, knockback): machinery that walks.'),
 ('copper', 'illageandspillage:poker', N, 'melee', 'Illage and Spillage: built by a Factory', 'none', 'A small iron machine with cyan lights that stabs (6 hp): the factory\'s melee unit.'),
 ('copper', 'illageandspillage:sniper', N, 'ranged', 'Illage and Spillage: built by a Factory', 'none', 'The factory\'s ranged unit (4 hp).'),
 ('copper', 'illageandspillage:beeper', N, 'disruptor (exploder)', 'Illage and Spillage: built by a Factory', 'none', 'The factory\'s bomb: beeps, swells, bursts (BeeperSwellGoal).'),
 ('copper', 'groidcinematics:mb_oil_engineer', N, 'ranged', 'Lu\'s More Bosses: the Copper Monstrosity\'s crew', 'none', 'The Copper Monstrosity\'s own worker (8 hp, ranged): already ported with the boss.'),
 ('copper', 'cataclysm:the_watcher', A, 'flyer (turret)', 'overworld', 'the Harbinger\'s laboratory', 'A red-eyed machine drone that strafes and shoots.'),
 ('copper', 'illageandspillage:engineer', A, 'summoner', 'Illage and Spillage: raids', 'none', 'Throws machines down, repairs them, keeps away (ThrowMachineGoal, RepairGoal): kill the engineer or fight the factory.'),
 ('copper', 'illageandspillage:chagrin_sentry', A, 'ranged (turret)', 'Illage and Spillage: placed by Engineers', 'none', 'A fixed gun: rapid fire, can be stunned (RapidFireGoal, StunGoal).'),
 ('copper', 'twilightforest:carminite_golem', A, 'brute', 'Twilight Forest', 'Dark Tower', 'The Dark Tower\'s iron golem (40 hp, 9 dmg): a machine built to guard machinery.'),
 ('copper', 'legionary:wheel_of_death', A, 'hazard', 'Legionary', 'the Unbreakable\'s arena', 'A spiked wheel that bounces round the room (64 hp, no attack of its own: contact): a moving gear.'),
 ('copper', 'groidcinematics:sm_gatlingskeleton', A, 'ranged (suppressor)', 'Special Mobs: replaces skeletons', 'none', 'Fires almost every tick while walking slowly: a gun crew.'),
 ('copper', 'illageandspillage:factory', E, 'summoner (objective)', 'Illage and Spillage: thrown by an Engineer', 'none', 'A stationary machine (30 hp) that keeps building Pokers, Snipers and Beepers until it is broken: an encounter objective.'),
 ('copper', 'groidcinematics:sm_armoredblaze', E, 'ranged (plated)', 'Special Mobs: replaces blazes', 'none', 'Untouchable until its iron plates are knocked off by melee blows: a boiler with a lock on it.'),
 ('copper', 'cataclysm:the_prowler', M, 'brute', 'overworld', 'the Harbinger\'s laboratory', 'Groid miniboss tag. A sawblade war machine (160 hp).'),
 ('copper', 'skarrier_mobs:wrought', M, 'brute', 'any overworld outside Alex\'s Caves (w34)', 'none', 'Groid miniboss tag. A hulk of dark wrought iron and stone (120 hp) with shockwaves and three attack patterns.'),
 # ---- Frozen
 ('frozen', 'cataclysm:draugr', N, 'melee', 'frozen biomes', 'cataclysm Frosted Prison (draugr_axe, draugr_sword pieces)', 'The Frosted Prison\'s inmate (28 hp): the source structure\'s base enemy.'),
 ('frozen', 'minecraft:stray', N, 'ranged', 'frozen biomes', 'none', 'Slowing arrows; the vanilla frozen dead.'),
 ('frozen', 'aquamirae:tortured_soul', N, 'melee', 'aquamirae:ice_maze', 'frozen ships (aquamirae shelters)', 'A drowned sailor cased in ice shards: frozen undead from another frozen structure, visually distinct from the draugr.'),
 ('frozen', 'aquamirae:maw', N, 'skirmisher', 'aquamirae:ice_maze (w200)', 'none', 'A pale ice-maze predator that leaps (LeapAtTarget): the prison\'s vermin.'),
 ('frozen', 'cataclysm:elite_draugr', A, 'ranged', 'frozen biomes', 'cataclysm Frosted Prison (own piece)', 'Crossbow draugr with a reload you can punish (CrossBowReload/Shoot).'),
 ('frozen', 'twilightforest:winter_wolf', A, 'skirmisher (breath)', 'twilightforest:snowy_forest (w5)', 'none', 'A cone of frost breath and a leap.'),
 ('frozen', 'skarrier_mobs:freeze', A, 'disruptor', 'any overworld (w10), cold', 'none', 'A pillar of living ice (40 hp) that freezes you solid (setTicksFrozen, Frostbite).'),
 ('frozen', 'groidcinematics:sm_snowcreeper', A, 'disruptor (exploder)', 'Special Mobs: replaces creepers in snow', 'none', 'Its blast cases the room in ice and raises strays.'),
 ('frozen', 'groidcinematics:sm_icewitch', A, 'support', 'Special Mobs: replaces witches in snow', 'none', 'Slows you, then walls you in with ice: you need a pickaxe mid-fight.'),
 ('frozen', 'cataclysm:royal_draugr', E, 'defender', 'frozen biomes', 'cataclysm Frosted Prison (own pieces)', 'The prison\'s shielded captain (blocks, armour 5). Low health for an elite: an elite by its block.'),
 ('frozen', 'groidcinematics:sm_icyenderman', E, 'skirmisher', 'Special Mobs: replaces endermen in snow', 'none', 'Slowness V and Mining Fatigue on hit, teleports: the one that punishes standing still.'),
 ('frozen', 'cataclysm:aptrgangr', M, 'brute', 'frozen biomes', 'cataclysm Frosted Prison (own room)', 'Groid miniboss tag. The prison\'s giant (160 hp).'),
 ('frozen', 'mutantmore:mutant_frozen_zombie', M, 'brute', 'Mutant More: frozen biomes', 'none', 'Groid miniboss tag. Icicle attacks, its own boss bar.'),
 # ---- Stone Labyrinth
 ('stone_labyrinth', 'dungeonnowloading:hollow', N, 'melee (charger)', 'Dungeon Now Loading', 'dungeonnowloading:labyrinth', 'The Labyrinth\'s shade: a pair of eyes that breaks torches and charges (HollowBreakLight, HollowChargeAttack).'),
 ('stone_labyrinth', 'dungeonnowloading:whimper', N, 'flyer', 'Dungeon Now Loading', 'labyrinth (set free from Sealed Chaos)', 'A small flying charger (WhimperChargeAttack).'),
 ('stone_labyrinth', 'skarrier_mobs:zombiflore', N, 'melee (two-stage)', 'jungle, sparse_jungle, lush_caves (w20)', 'none', 'A corpse run by a jungle flower: kill it and the flower head (flore_head) comes off and keeps coming.'),
 ('stone_labyrinth', 'opposing_force:hanging_spider', N, 'ambusher', 'opposing_force:has_monster/hanging_spider (w50)', 'none', 'Hangs on a thread from the ceiling and drops (HangingSpiderCeilingTarget): for the overgrown halls.'),
 ('stone_labyrinth', 'dungeonnowloading:scuttle', A, 'ranged (turret)', 'Dungeon Now Loading', 'labyrinth (sleeps until you come near)', 'A stone crab-statue (50 hp, armour 20) that wakes and sweeps a flamethrower.'),
 ('stone_labyrinth', 'dungeonnowloading:sealed_chaos', A, 'ranged (stationary)', 'Dungeon Now Loading', 'labyrinth', 'A caged thing that cannot move and throws chaos bolts; breaking it frees a Whimper.'),
 ('stone_labyrinth', 'twilightforest:skeleton_druid', A, 'ranged (caster)', 'twilightforest:dark_forest, spooky_forest (w5)', 'treehouses', 'Nature bolts that poison: the priest of an overgrown ruin.'),
 ('stone_labyrinth', 'skarrier_mobs:carniflore', A, 'trap', 'jungle, lush_caves (w60)', 'none', 'A rooted carnivorous plant (60 hp, 8 dmg, resistance while closed).'),
 ('stone_labyrinth', 'legendary_monsters:ambusher', A, 'ambusher', 'Legendary Monsters', 'legendary_monsters:ancient_stronghold', 'A spiked slab that lies in the floor of an ancient stronghold and bites (50 hp): a ruin\'s own trap creature.'),
 ('stone_labyrinth', 'dungeonnowloading:garhold', E, 'flyer (grabber)', 'Dungeon Now Loading', 'labyrinth (chained to the ceiling)', 'A stone gargoyle that hovers, dives, seizes you and carries you (GarholdDiveCapture); breaks into a Broken Garhold.'),
 ('stone_labyrinth', 'dungeonnowloading:ballista_golem', E, 'ranged', 'Dungeon Now Loading', 'labyrinth (sleeps)', '100 hp, 19 dmg: explosive bolts, a reload window and a melee swat.'),
 ('stone_labyrinth', 'dungeonnowloading:spawner_carrier', E, 'summoner', 'Dungeon Now Loading', 'dungeonnowloading:labyrinth (spawn override)', 'Walks with a live spawner on its back (100 hp), smashes, and the spawner keeps working.'),
 ('stone_labyrinth', 'mutantmore:mutant_jungle_zombie', M, 'brute', 'Mutant More: jungles', 'none', 'Groid miniboss tag. A vine-grown giant with a choke grab.'),
 # ---- Sanctum
 ('sanctum', 'netherexp:vessel', N, 'ranged', 'soul_sand_valley, black_ice_glaciers (w30)', 'netherexp:sanctum, mega_fossil_campsite', 'The Sanctum\'s soul-thrower (24 hp): source structure, source biome.'),
 ('sanctum', 'netherexp:ecto_slab', N, 'melee (splitter)', 'Nether Expansion', 'netherexp:sanctum', 'A soul-fire slime whose touch levitates and confuses.'),
 ('sanctum', 'netherexp:carcass', N, 'melee (rises again)', 'Nether Expansion', 'netherexp:sanctum', 'A red, flayed skeleton that lies as a prop and reanimates after it is killed (IsReanimated, ReanimationCooldown). In the Sanctum\'s own files and never used by us.'),
 ('sanctum', 'bygonenether:wex', N, 'flyer', 'Bygone Nether', 'catacombs (soul sand valley), with Wraithers', 'A pale blue soul vex: the Catacombs\' swarm.'),
 ('sanctum', 'bygonenether:wraither', N, 'melee', 'Bygone Nether', 'catacombs (soul sand valley)', 'A ragged wither skeleton that releases a Wex when it dies.'),
 ('sanctum', 'alexsmobs:soul_vulture', N, 'flyer (leech)', 'Alex\'s Mobs: soul sand valley, on fossils', 'none', 'Perches on bones, dives, drains health to heal itself.'),
 ('sanctum', 'netherexp:apparition', A, 'support (possessor)', 'soul_sand_valley, black_ice_glaciers (w30)', 'netherexp:sanctum', 'A ghost that enters the room\'s gargoyle statues and fights from them (PossessGargoyleStatueGoal).'),
 ('sanctum', 'netherexp:banshee', A, 'flyer (disruptor)', 'Nether Expansion', 'netherexp:sanctum (spawn override)', 'Teleports and screams: Nausea, Slowness, Weakness.'),
 ('sanctum', 'bygonenether:corpor', A, 'brute', 'Bygone Nether', 'catacombs', 'A heavy wither skeleton (60 hp).'),
 ('sanctum', 'endermanoverhaul:soulsand_valley_enderman', A, 'skirmisher', '#endermanoverhaul:soulsand_valley_spawns (w2)', 'none', 'A fast, skeletal enderman wrapped in soul fire (30 hp, 10 dmg, speed 0.35).'),
 ('sanctum', 'netherexp:stampede', E, 'brute', 'Nether Expansion', 'none found', '80 hp: charges, picks things up, heals; anger spreads to its kind.'),
 ('sanctum', 'bygonenether:wither_skeleton_knight', E, 'defender', 'Bygone Nether', 'catacombs', '60 hp with a shield it can lose (disable it with an axe).'),
 ('sanctum', 'legendary_monsters:withered_abomination', M, 'brute', 'Nether', 'legendary_monsters:soul_fortress_remains', 'Groid miniboss tag. The soul fortress\'s guardian (190 hp).'),
 ('sanctum', 'legendary_monsters:skeletosaurus', M, 'brute', 'soul_sand_valley (w0.5)', 'skeletosaurus_nest', 'Groid miniboss tag. A fossil that walks; its own mod puts it in the Soul Sand Valley, not the desert we had it in.'),
 # ---- Dwemer
 ('dwemer', 'groidcinematics:mb_dwarven_spider', N, 'melee', 'Mebahel: Dwemer ruins', 'Dwemer ruins', 'The source mod\'s worker automaton.'),
 ('dwemer', 'groidcinematics:mb_dwarven_sphere', A, 'ranged / melee', 'Mebahel: Dwemer ruins', 'Dwemer ruins', 'Rolls as a ball, unfolds, shoots a crossbow and fights with a blade.'),
 ('dwemer', 'groidcinematics:mb_dwarven_spider_guardian', A, 'skirmisher', 'Mebahel: Dwemer ruins', 'Dwemer ruins', 'The larger spider with a jump attack.'),
 ('dwemer', 'groidcinematics:myth_automaton', E, 'brute', 'Mobs of Mythology (ported)', 'none', 'A brass colossus (100 hp, 16 dmg): the only other brass construct we have.'),
 ('dwemer', 'groidcinematics:mb_dwarven_centurion', M, 'brute (steam)', 'Mebahel: Dwemer ruins', 'Dwemer ruins', 'The source mod\'s giant: steam breath, hammer and axe arms.'),
 # ---- Draugr Barrow
 ('draugr', 'groidcinematics:mb_draugr', N, 'melee', 'Mebahel: Nordic barrows', 'barrows', 'Blocks, drinks potions, melee: the barrow\'s dead.'),
 ('draugr', 'groidcinematics:mb_draugr_archer', N, 'ranged', 'Mebahel: Nordic barrows', 'barrows', 'The archer.'),
 ('draugr', 'groidcinematics:mb_skeleton_warrior', N, 'melee', 'Mebahel: Nordic barrows', 'barrows', 'A skeleton that loses its head and fights on.'),
 ('draugr', 'graveyard:wraith', N, 'flyer', 'The Graveyard', 'crypts, graveyards', 'A hooded ghost that passes through the fight: the barrow has no flyer of its own.'),
 ('draugr', 'groidcinematics:mb_draugr_wight', A, 'caster / melee', 'Mebahel: Nordic barrows', 'barrows', 'Frost spells and a blade.'),
 ('draugr', 'groidcinematics:mb_draugr_scourge', A, 'disruptor', 'Mebahel: Nordic barrows', 'barrows', 'Ice-spike spell from range.'),
 ('draugr', 'groidcinematics:mb_flame_atronach', A, 'ranged', 'Mebahel (conjured)', 'barrows', 'Firebolts; the Infernal Draugr\'s companion.'),
 ('draugr', 'groidcinematics:mb_infernal_draugr', E, 'caster', 'Mebahel: Nordic barrows', 'barrows', 'Fire magic, dodges, conjures Flame Atronachs.'),
 ('draugr', 'legendary_monsters:haunted_knight', E, 'melee (parry)', 'Legendary Monsters', 'legendary_monsters:collapsed_kingdom', 'A ghost in plate that parries (KnightParryGoal, a parry frame): punishes button-mashing.'),
 ('draugr', 'groidcinematics:mb_draugr_overlord', M, 'brute', 'Mebahel: Nordic barrows', 'barrow end rooms', 'The source mod\'s lord: shouts, blocks, its own boss bar.'),
 ('draugr', 'legendary_monsters:beheaded_knight', M, 'brute', 'Legendary Monsters', 'collapsed_kingdom dungeon', 'Groid miniboss tag. Grab-and-throw and a ghost uppercut (BHGrabAndThrow, GhostUppercut): a headless burial guardian.'),
]

# Notable rejections: id -> reason (the rest get a reason by rule, below).
REJ = {
 'alexscaves:raycat': 'Tameable cat, hunts only small animals. It was Toxic\'s "ranged" slot; it never attacks a player.',
 'alexscaves:notor': 'Harmless scanner (NotorScan, NotorHologram): no attack.',
 'alexscaves:boundroid_winch': 'Part of the Boundroid (its ceiling half), not a foe of its own.',
 'alexscaves:deep_one': 'Abyssal Chasm, underwater; neutral barterer.', 'alexscaves:deep_one_knight': 'Abyssal Chasm, underwater.', 'alexscaves:deep_one_mage': 'Abyssal Chasm, underwater.',
 'alexscaves:mine_guardian': 'Abyssal ruins, water only.', 'alexscaves:licowitch': 'Candy Cavity.', 'alexscaves:caniac': 'Candy Cavity.',
 'alexscaves:gumbeeper': 'Candy Cavity.', 'alexscaves:gum_worm': 'Candy Cavity miniboss.', 'alexscaves:gingerbread_man': 'Candy Cavity.',
 'alexscaves:caramel_cube': 'Candy Cavity.', 'alexscaves:tremorsaurus': 'Primordial Caves dinosaur (miniboss tag); no set is a dinosaur cave.',
 'alexscaves:hullbreaker': 'Abyssal Chasm sea monster.', 'alexscaves:relicheirus': 'Primordial Caves herbivore.',
 'alexsmobs:skreecher': 'Deep Dark native, but its only move is to call a Warden (a tier 3 boss).',
 'alexsmobs:murmur': 'Cave mob with a detachable head; a good idea, but its neck-stretch needs open cave space and it duplicates the Watcher\'s role.',
 'alexsmobs:bone_serpent': 'Lives in Nether lava; no lava sea in the Sanctum.', 'alexsmobs:straddler': 'Basalt Deltas, rides Stradpoles on lava.',
 'alexsmobs:farseer': 'World-border creature.', 'alexsmobs:mimicube': 'End/overworld structure mimic; purple, no set fits.',
 'alexsmobs:crimson_mosquito': 'Crimson Forest.', 'alexsmobs:warped_mosco': 'Warped Forest miniboss.', 'alexsmobs:dropbear': 'Nether; drops from ceilings: could suit the Sanctum but is a red-brown bear, not a spirit.',
 'alexsmobs:skelewag': 'Underwater skeleton fish.', 'alexsmobs:froststalker': 'Neutral pack animal; the Winter Wolf already holds the frost-breath skirmisher slot.',
 'alexsmobs:rattlesnake': 'Neutral: strikes only when stepped on.', 'alexsmobs:tusklin': 'Ice-age boar, neutral.', 'alexsmobs:underminer': 'Harmless ghost miner.',
 'cataclysm:ignited_berserker': 'Burning Arena (Nether, Ignis). It was an Asterion miniboss: wrong structure, wrong palette.',
 'cataclysm:ignited_revenant': 'Burning Arena (Nether, Ignis).', 'cataclysm:endermaptera': 'Ruined Citadel (End).', 'cataclysm:ender_golem': 'Ruined Citadel (End) miniboss.',
 'cataclysm:deepling': 'Sunken City, amphibious.', 'cataclysm:deepling_angler': 'Sunken City.', 'cataclysm:deepling_brute': 'Sunken City.', 'cataclysm:deepling_priest': 'Sunken City.',
 'cataclysm:deepling_warlock': 'Sunken City.', 'cataclysm:coral_golem': 'Sunken City miniboss.', 'cataclysm:coralssus': 'Sunken City miniboss.', 'cataclysm:lionfish': 'Sunken City.',
 'cataclysm:clawdian': 'Scylla\'s structure (sea) miniboss.', 'cataclysm:hippocamtus': 'Scylla\'s structure.', 'cataclysm:cindaria': 'Scylla\'s structure.',
 'cataclysm:urchinkin': 'Scylla\'s structure.', 'cataclysm:symbiocto': 'Scylla\'s structure.', 'cataclysm:drowned_host': 'Scylla\'s structure.',
 'legendary_monsters:frostbitten_golem': 'Tier 2 boss. It was Frozen\'s elite, miniboss and boss at once.',
 'legendary_monsters:dune_sentinel': 'Tier 3 boss. It was a Tomb family mob and elite.',
 'legendary_monsters:skeloraptor': 'Tameable (revived from a fossil), not hostile by default. It was a Tomb skirmisher.',
 'legendary_monsters:haunted_guard': 'Collapsed Kingdom. Was the Keep\'s defender: white-and-purple ghost armour, not sculk. The Haunted Knight (its parrying sibling) is used in the Barrow; one of the pair is enough.',
 'legendary_monsters:resurrected_knight': 'Miniboss tag; Collapsed Kingdom. Works only beside the Beheaded Knight (RSSynergy); one miniboss of that pair is enough.',
 'legendary_monsters:mossy_golem': 'Tameable golem you repair and keep. Would suit Stone Labyrinth by look, but it is an ally mob.',
 'legendary_monsters:guard': 'Tameable.', 'legendary_monsters:knights_armor': 'Tameable.',
 'legendary_monsters:fractured': 'Collapsed Kingdom; cyan crystal ghost. Good model; no set is crystal-haunted (nearest: Magnetic, but it is a ghost).',
 'legendary_monsters:fractured_apostle': 'Collapsed Kingdom; red-and-gold crystal priest. No set fits.',
 'legendary_monsters:flame_drifter': 'Space station (End).', 'legendary_monsters:flameborn_guard': 'Space station (End).', 'legendary_monsters:flameborn_warrior': 'Space station (End).',
 'legendary_monsters:wandering_eye': 'Space station (End).', 'legendary_monsters:chorusling': 'End.', 'legendary_monsters:stratling': 'Cloud temple (sky).',
 'legendary_monsters:hovering_hurricane': 'Cloud temple (sky).', 'legendary_monsters:warped_fungussus': 'Warped Forest.', 'legendary_monsters:lava_eater': 'Lava-lake miniboss; no set has a lava lake.',
 'legendary_monsters:spiky_bug': 'Ancient Stronghold vermin (7 hp); the Ambusher already covers that structure.',
 'eeeabsmobs:immortal_golem': 'A summoned pile of bones (12 hp) that only copies its owner\'s target.',
 'eeeabsmobs:immortal_mage': 'Good caster, but Asterion already has the Shaman and the Petrified; a third ranged skeleton adds nothing.',
 'eeeabsmobs:immortal_warrior': 'Same role as the Immortal Skeleton.',
 'eeeabsmobs:corpse': 'The Corpse Warlock\'s minion: follows an owner.', 'eeeabsmobs:corpse_villager': 'The Corpse Warlock\'s minion.', 'eeeabsmobs:corpse_to_player': 'A player\'s summon.',
 'dungeonnowloading:broken_garhold': 'The Garhold\'s second form, not a spawn of its own.', 'dungeonnowloading:repulsor': 'A trap device (1 hp), not a foe.',
 'netherexp:false_carcass': 'The Carcass\'s waxed decoy twin: same body, same role.', 'netherexp:wisp': 'Passive (2 hp), burrows in soul sand: ambience, not an enemy.',
 'netherexp:warphopper': 'Warped Forest animal; no entity class found in the jar (registry name only).',
 'bygonenether:warped_enderman': 'Citadel (Warped Forest).', 'bygonenether:piglin_hunter': 'Piglin Manor.', 'bygonenether:piglin_prisoner': 'Piglin Manor; neutral.',
 'block_factorys_bosses:soul_skeleton': 'Underworld arena. Would suit the Sanctum, but Bygone Nether\'s catacomb skeletons already fill those roles in the right biome.',
 'block_factorys_bosses:soul_knight_wither_skeleton': 'Underworld arena; same as above.',
 'block_factorys_bosses:flaming_skeleton_guard_sword': 'Infernal Dragon\'s tower.', 'block_factorys_bosses:flaming_skeleton_guard_fireball': 'Infernal Dragon\'s tower.',
 'block_factorys_bosses:dragon_guard_sword': 'Infernal Dragon\'s tower.', 'block_factorys_bosses:pirate_captain': 'Kraken\'s ship.', 'block_factorys_bosses:pirate_rook': 'Kraken\'s ship.',
 'block_factorys_bosses:crossbow_pirate': 'Kraken\'s ship.',
 'graveyard:acolyte': 'Crypt cultist (an illager). Asterion\'s dead need no living priest; cut to keep the set undead and beetles.',
 'graveyard:corrupted_pillager': 'Illager.', 'graveyard:corrupted_vindicator': 'Illager.', 'graveyard:nightmare': 'A black teleporting stalker: horror, not burial. Fits no set cleanly.',
 'graveyard:reaper': 'The Lich\'s summon (follows an owner).',
 'twilightforest:blockchain_goblin': 'Goblin Knight Stronghold. Was in Asterion and Stone Labyrinth: armoured goblins are neither crypt dead nor jungle ruin.',
 'twilightforest:upper_goblin_knight': 'Goblin Knight Stronghold; as above.', 'twilightforest:lower_goblin_knight': 'Goblin Knight Stronghold.',
 'twilightforest:kobold': 'Hollow hills and dark forest. Was in Stone Labyrinth: blue-furred gnolls with no tie to a jungle ruin.',
 'twilightforest:stable_ice_core': 'Aurora Palace. Was in Frozen; the Stray and Elite Draugr already shoot.', 'twilightforest:unstable_ice_core': 'Aurora Palace exploder; the Snow Creeper does the same with a better aftermath.',
 'twilightforest:snow_guardian': 'Aurora Palace (10 hp). Was Frozen\'s defender; the Royal Draugr is the prison\'s own.',
 'twilightforest:carminite_ghastling': 'Dark Tower ghast; fireballs indoors with no room to fly.', 'twilightforest:towerwood_borer': 'Dark Tower silverfish.',
 'twilightforest:redcap': 'Hollow hill goblin.', 'twilightforest:redcap_sapper': 'Hollow hill goblin with TNT.', 'twilightforest:death_tome': 'Lich Tower book; no library set.',
 'twilightforest:wraith': 'Hollow hill ghost; the Graveyard\'s Wraith is the better model.', 'twilightforest:troll': 'Troll caves (highlands).', 'twilightforest:yeti': 'Snowy forest; throws its rider. Frozen has enough.',
 'twilightforest:helmet_crab': 'Stronghold crab; no set.', 'twilightforest:mosquito_swarm': 'Swamp. Could read as plague, but it is a surface swamp mob.',
 'twilightforest:ice_crystal': 'The Snow Queen\'s summon.', 'twilightforest:king_spider': 'Dark forest.', 'twilightforest:hedge_spider': 'Hedge maze.', 'twilightforest:swarm_spider': 'Hollow hill.',
 'opposing_force:trembler': 'Rolling armoured cave shell: same role as the Rocky Roller, which has the better-known habitat.',
 'opposing_force:dicer': 'A laser-eyed cave lurker in purple. Considered for Magnetic; the Volt and the Relics cover it.',
 'opposing_force:guzzler': 'A 100 hp basalt blob that spits fire slimes: Nether-themed, no set.', 'opposing_force:terror': 'Water monster.', 'opposing_force:rambler': 'A bone cage on legs that flails: good, but found nothing tying it to any set\'s habitat.',
 'opposing_force:frowzy': 'A plain grey zombie-like.', 'opposing_force:whizz': 'End-like sprite.', 'opposing_force:fire_slime': 'The Guzzler\'s spawn.',
 'more_critters:ancient_skeleton': 'A museum exhibit prop (its sounds are "place" and "hurt"); not a fighter.', 'more_critters:ancient_custodian': 'The Custodian\'s dormant statue form.',
 'more_critters:nauticrawl': 'A diving-helmet crab in brass. Considered for Copper; it is a swimmer (its effect is "swimmer") and fights poorly on land.',
 'more_critters:corpse_captain': 'Ghost-ship pirate crew.', 'more_critters:corpse_tank': 'Ghost-ship pirate crew.', 'more_critters:corpse_mate': 'Ghost-ship pirate crew.',
 'more_critters:corpse_lookout': 'Ghost-ship pirate crew.', 'more_critters:corpse_quartermaster': 'Ghost-ship pirate crew.', 'more_critters:corpse_crew': 'Ghost-ship pirate crew.', 'more_critters:corpse_parrot': 'Ghost-ship pirate crew.',
 'more_critters:snowflake_spider': 'Frozen has its skirmishers (Maw, Winter Wolf).', 'more_critters:frightshroom': 'Mushroom giant (150 hp); no fungal set.', 'more_critters:mightshroom': 'Mushroom giant; no fungal set.',
 'more_critters:fungal_zombie': '15 hp plain zombie with a cap.', 'more_critters:rot_zombie': '10 hp; the Rotten Zombie is the better rot.', 'more_critters:nervoid': 'A purple brain-stem; no set.',
 'more_critters:warptrap': 'Warped Forest.', 'more_critters:dripper': 'Dripstone hopper: could suit Magnetic, weak (20 hp, jump only).', 'more_critters:evolutioner': 'An illager that transforms critters.',
 'skarrier_mobs:bowlder': 'A tan boulder golem with spin attacks (60 hp). Considered for Magnetic and Stone Labyrinth; its sandstone colour fits neither.',
 'skarrier_mobs:breacher': 'A mossy skull-golem that breaks blocks (BreacherBlockDestroyerProjectile): block breaking has no place in a built room.',
 'skarrier_mobs:blare': 'Dripstone caves; a horn-headed screamer. Considered for the Keep; the Shriekbat and Wretch cover sound.',
 'skarrier_mobs:trawler': 'Miniboss tag; badlands sand-swimmer that grabs. Could be a Tomb miniboss; the Tomb already has three.',
 'skarrier_mobs:carnager': 'Miniboss tag; a raid beast.', 'skarrier_mobs:crimlin': 'Crimson Forest.', 'skarrier_mobs:hellamander': 'Nether Wastes.', 'skarrier_mobs:voidrake': 'End.',
 'skarrier_mobs:wisper': 'Soul Sand Valley native that fires wither-skull barrages. A strong Sanctum candidate; left out only because its model was not seen (it did not render).',
 'skarrier_mobs:dangle': 'Bamboo jungle; model did not render, so not chosen for Stone Labyrinth.', 'skarrier_mobs:eater': 'Eats ore; drops ore.', 'skarrier_mobs:gorger': 'The Eater\'s big form.',
 'skarrier_mobs:dragger': 'Web-dragging cave thing (20 hp); model did not render.', 'skarrier_mobs:stone_golem': 'Tameable, neutral. It was Stone Labyrinth\'s brute.', 'skarrier_mobs:istukan': 'A neutral idol that hands out blessings and curses.',
 'skarrier_mobs:freeze': None, 'skarrier_mobs:colossadon': '800 hp roaming titan.', 'skarrier_mobs:vicemaw': 'Water.', 'skarrier_mobs:slither_matriarch': 'Brood mother; no set.',
 'enemyexpansion:huntsman': 'A skeleton in hunting leathers: surface hunter.', 'enemyexpansion:starved': 'Hot-biome bone snake; small and unclear in play.', 'enemyexpansion:sprinter': 'A 10 hp fast zombie; considered for Toxic, adds only speed.',
 'enemyexpansion:slugger': 'A slow heavy zombie.', 'enemyexpansion:troll': 'Surface troll that turns to stone.', 'enemyexpansion:vampire': 'Surface night mob.', 'enemyexpansion:tarantula': 'Dripstone caves; the scorpion\'s cousin: no set needs a second spider.',
 'enemyexpansion:goblin': 'A thief.', 'enemyexpansion:wasp': 'Surface.', 'enemyexpansion:ladybug': 'Lush surface.',
 'arkane_domains:mummy_cat_entity': 'Pharaoh\'s pyramid. Right theme for the Tomb, but its model did not render and the mod\'s mobs are thin (no goals of their own). Left as a candidate.',
 'arkane_domains:reanimated': 'Pharaoh\'s pyramid mummy; as above.', 'arkane_domains:resurrected_guard': 'Found in arkane_domains:templo. It was the Tomb\'s defender; model not seen, tameable class, 20 hp.',
 'arkane_domains:beetle': '1 hp scarab with poison; as above.', 'arkane_domains:gargoyle_entity': 'It was a Tomb flyer; 10 hp, no behaviour of its own found.', 'arkane_domains:ice_bound': 'Warlock\'s tower; model not seen.',
 'illageandspillage:igniter': 'An illager with fireballs: a person, not a machine.', 'illageandspillage:crashager': 'The Magispeller\'s hologram summon (500 hp).', 'illageandspillage:kaboomer': 'The Magispeller\'s hologram summon.',
 'illageandspillage:hinder': 'A stationary factory piece with no attack; the Factory is the better objective.', 'illageandspillage:illashooter': 'Same role as the Sniper.', 'illageandspillage:absorber': 'Miniboss tag; an illager brute.',
 'illageandspillage:illager_soul': 'The Spiritcaller\'s summon.', 'illageandspillage:mob_spirit': 'The Spiritcaller\'s summon.',
 'netherman:gilded_golem': 'A gold iron-golem from Azazel\'s city. A candidate for Dwemer by colour; model not seen and it belongs to the cult\'s story.',
 'netherman:statue_entity': 'Azazel\'s cult.', 'netherman:guardian': 'Azazel\'s cult.', 'netherman:manipulator': 'Azazel\'s cult.', 'netherman:welcomer': 'Azazel\'s cult.',
 'ancient_forgemastery:wardling': '1 hp flying wisp. It was Copper\'s skirmisher.', 'ancient_forgemastery:wardlet': '1 hp.',
 'aether:sentry': 'Bronze Dungeon cube. Considered for Dwemer: it is the Aether\'s, grey-black, and only hops and bursts.', 'aether:valkyrie': 'Silver Dungeon; neutral until struck.',
 'ydtwo:excavator': 'An illager miner that breaks blocks.',
 'crypticfoes:howler': 'A brown bat-eared beast that screams blocks apart (howler_scream destroys blocks).', 'crypticfoes:brancher': 'A walking stump that explodes; considered for Stone Labyrinth, thin.',
 'galosphere:preserved': 'A zombie in pink amber; no set is pink crystal.', 'mobcompack:crystallineslime': 'Magenta crystal slime; wrong colour for Magnetic.',
 'endermanoverhaul:cave_enderman': 'An enderman with no new attack.', 'endermanoverhaul:desert_enderman': 'An enderman with no new attack.', 'endermanoverhaul:ice_spikes_enderman': 'The Icy Enderman (Special Mobs) has the mechanic; this one is a skin.',
 'endermanoverhaul:scarab': '4 hp; spawned by an enderman.',
 'mutantmonsters:mutant_creeper': 'Miniboss tag; already the base of Toxic\'s boss variant (main bosses are out of scope).', 'mutantmonsters:mutant_enderman': 'Miniboss tag; no set.',
 'mutantmonsters:mutant_snow_golem': 'Miniboss tag, but a golem that is on the player\'s side by design.', 'mutantmore:mutant_wither_skeleton': 'Miniboss tag. Would suit the Sanctum; it already has two minibosses from its own biome.',
 'mutantmore:mutant_blaze': 'Miniboss tag; fire, no set.', 'mutantmore:mutant_hoglin': 'Miniboss tag; crimson.', 'mutantmore:mutant_phantom': 'Miniboss tag; needs sky.', 'mutantmore:mutant_shulker': 'Miniboss tag; End.',
 'mutantmore:sentry_vine': 'A golem-class vine (friendly by default).',
 'majruszsdifficulty:cursed_armor': 'Animated armour: right for a barrow or crypt, but its class did not resolve in the audit and its model was not seen. Candidate.',
 'majruszsdifficulty:tank': 'Miniboss tag; class not resolved.', 'majruszsdifficulty:giant': 'Miniboss tag.', 'majruszsdifficulty:cerberus': 'Miniboss tag; Nether.',
 'metus_oblita:vicious': 'Blood-occult demon: its own story, no set.', 'metus_oblita:predator_specter': 'A ghost that shoots; occult red-grey, not soul blue.',
 'realmrpg_demons:demon': 'Red winged demons: Nether surface.', 'hadean_breathe:flamed_husk': 'Blackstone temple (Hadean); fire, not sand.',
 'stalwart_dungeons:incomplete_wither': 'Awful Dungeon (Nether fortress): no model rendered.', 'stalwart_dungeons:reinforced_blaze': 'Awful Dungeon.',
 'dungeonsdelight:monster_yam': 'A magenta plant that breeds Rotten Zombies; off-palette for Toxic (pink-purple).',
 'groidcinematics:sm_plaguezombie': 'Plague by mechanic, but its skin is dark teal with cyan lights: it reads as sculk, not waste. Not used in Toxic; a possible Keep extra.',
 'groidcinematics:sm_madscientistzombie': 'Needs vanilla-class creepers beside it to do anything; the Nucleeper is not one.',
 'groidcinematics:sm_undeadwitch': 'A "Lich" that raises skeletons: the summoner the Barrow lacks, in a witch\'s body. Could fit; held back because a witch in a Nordic tomb looks wrong.',
 'groidcinematics:sm_frozenzombie': 'The Tortured Soul is the better frozen corpse.', 'groidcinematics:sm_knightskeleton': 'The Immortal Knight holds this slot.',
 'groidcinematics:sm_sandcreeper': 'The Bomber is the Tomb\'s exploder and is native to a pyramid.', 'groidcinematics:sm_desiccatedsilverfish': 'Swarm filler; the Tomb is full.',
 'groidcinematics:soul_skeleton': 'Helvar\'s host (lore mob), not a Delve spawn.', 'groidcinematics:soul_zombie': 'Helvar\'s host (lore mob).', 'groidcinematics:soul_hound': 'Helvar\'s host (lore mob).',
 'groidcinematics:kept_legionary': 'Helvar\'s host (lore mob).', 'groidcinematics:kept_archer': 'Helvar\'s host (lore mob).', 'groidcinematics:kept_cavalier': 'Helvar\'s host (lore mob).',
}
REJ = {k: v for k, v in REJ.items() if v}

# Wanted, but cannot be chosen yet.
PENDING = [
 ('asterion', 'Rune Beetle, Bombardier Beetle, Queen Beetle, Centipede, Construct', 'Asterion 1.6.9 (not ported)',
  'Asterion\'s own lesser creatures. Our port took only the Minotaur and its arena (docs/THIRD_PARTY.md: "Not ported at all: ... beetles, centipede, construct"); their names are still in our en_us. The Asterion jar is no longer on this machine, so none of them could be inspected: registry names only. These are the dungeon\'s true roster and should replace the Twilight Forest beetles and the Alex\'s Mobs centipede once ported.'),
 ('tomb', 'Mummy Cat, Reanimated, Scarab Beetle', 'Arkane Domains (pharaoh\'s pyramid)', 'Right habitat (a cursed pharaoh\'s pyramid); models did not render and the code is thin. Need an in-game look before a decision.'),
 ('sanctum', 'Wisper', 'Skarrier Mobs', 'Soul Sand Valley native (w4), floats, fires wither-skull barrages. Model did not render.'),
 ('draugr', 'Cursed Armor', 'Majrusz\'s Progressive Difficulty', 'Animated armour; class and model not resolved by the audit.'),
 ('dwemer', 'Gilded Golem', 'Cult of Azazel', 'Gold golem; model not seen.'),
]

MOD_RULE = [  # (jar regex, default reason for an unselected hostile)
 (r'walking crops', 'Vegetable mobs (comedy); no set.'), (r'More Critters', 'Surface, ocean or novelty critter; no set.'), (r'unusualfish', 'Fish.'),
 (r'roaring', 'The Roaring Knight\'s attack entities.'), (r'arkane', 'Arkane Domains boss props and spells; models did not render.'), (r'metus_oblita', 'Blood-occult mod with its own story; no set.'),
 (r'endermanoverhaul', 'A biome enderman: a skin, no new attack.'), (r'IllagerInvasion', 'Illagers: living raiders, no set is an illager fort.'), (r'illageandspillage', 'Illager raid mob or a boss\'s summon.'),
 (r'aether|lost_aether', 'Aether dimension mob.'), (r'realmrpg', 'Surface or Nether-surface monster with idle and walk animations only.'), (r'hadean', 'Hadean (Nether fire) structure mob.'),
 (r'stalwart', 'Nether dungeon mob.'), (r'aquamirae', 'Sea mob.'), (r'notsoshrimple', 'Giant shellfish (water).'), (r'benstitans', 'Titan.'), (r'simplyswords', 'A sword\'s summon.'),
 (r'skarrier', 'Roaming overworld monster; no set fits, or a boss part.'), (r'Opposing', 'No set fits.'), (r'EnemyExpansion', 'Surface monster; no set fits.'),
 (r'groidworld_ports', 'A ported boss, a boss part, or a lore mob of ours.'), (r'cataclysm|Cataclysm', 'Belongs to another Cataclysm structure.'), (r'alexsmobs', 'Animal; not a dungeon foe.'),
 (r'alexscaves', 'Belongs to another Alex\'s Caves biome.'), (r'twilightforest', 'Belongs to another Twilight Forest structure.'), (r'legendary', 'Belongs to another Legendary Monsters structure.'),
]
NONMOB = re.compile(r'^(Entity|Projectile|ThrowableProjectile|ThrowableItemProjectile|AbstractArrow|AbstractHurtingProjectile|Boat|ChestBoat|FallingBlockEntity|FireworkRocketEntity|'
                    r'EntityRenderer|Fireball|SmallFireball|LargeFireball|ItemEntity|Arrow|ThrownTrident|WitherSkull|ShulkerBullet|LlamaSpit|EvokerFangs|AreaEffectCloud|LightningBolt|PrimedTnt|'
                    r'HangingEntity|Painting|Marker|AbstractMinecart|Minecart|ThrownPotion|Snowball|ExperienceOrb|FishingHook|DragonFireball|Display|SkullBlockEntity|BlockEntity|'
                    r'RandomizableContainerBlockEntity|AbstractContainerScreen|MobEffect)$')
NOTMOB_ID = re.compile(r'(_hitbox|_part$|_segment|_tail$|projectile|_marker|spawner_entity|_dummy|_effect$|shockwave|magma_blast|tornado$|_echo$|^model_|bubble_entity|web_entity|slash_effect|laser$|'
                       r'smoke_entity|_portal$|jaws|energy_jaws|grave_spike|grave_skull|healing_flesh|lit_tremor_bomb|gad_cloud|helmet_bite|spell(_2)?$|^bomb$|goblin_fear|chariot|war_banner|offering)')
# Mods whose mobs were rendered (three.js, tools/.cache/foe_picker) and looked at in this pass; a mob counts as seen only if its bundle entry has geometry.
SEEN_MOD = re.compile(r'skarrier|Opposing|crypticfoes|Yazz|forgemastery|mobcompack|Galosphere|dungeonsdelight|EnemyExpansion|Graveyard|bygonenether|Nether-Expansion|legendarymonsters|eeeabs|'
                      r'Dungeon Now|illageandspillage|cultofazazel|aquamirae|stalwart|arkane|block_factorys|hadean|majrusz|realmrpg_imps|groidworld_ports', re.I)
SEEN_EXTRA = set('''alexscaves:underzealot alexscaves:watcher alexscaves:corrodent alexscaves:vesper alexscaves:nucleeper alexscaves:gammaroach alexscaves:teletor alexscaves:magnetron
alexscaves:boundroid alexscaves:ferrouslime alexscaves:brainiac alexscaves:forsaken cataclysm:koboleton cataclysm:draugr cataclysm:elite_draugr cataclysm:royal_draugr cataclysm:the_watcher
cataclysm:aptrgangr cataclysm:kobolediator cataclysm:wadjet cataclysm:the_prowler cataclysm:amethyst_crab alexsmobs:guster alexsmobs:rocky_roller alexsmobs:soul_vulture
endermanoverhaul:soulsand_valley_enderman mutantmonsters:mutant_skeleton mutantmonsters:mutant_zombie mutantmonsters:mutant_creeper mutantmonsters:mutant_enderman mutantmonsters:mutant_snow_golem
mutantmore:mutant_husk mutantmore:mutant_frozen_zombie mutantmore:mutant_jungle_zombie mutantmore:mutant_blaze mutantmore:mutant_hoglin mutantmore:mutant_phantom mutantmore:mutant_shulker
mutantmore:mutant_wither_skeleton more_critters:custodian more_critters:shriekbat more_critters:amalgam more_critters:shock_cube more_critters:ancient_custodian more_critters:ancient_skeleton
more_critters:corpse_captain more_critters:corpse_quartermaster more_critters:dripper more_critters:frightshroom more_critters:fungal_zombie more_critters:gravedigger more_critters:mightshroom
more_critters:nightshroom more_critters:snowflake_spider more_critters:treeplet more_critters:zombie_nauticrawl more_critters:carrybug
groidcinematics:sm_darkcreeper groidcinematics:sm_ninjaskeleton groidcinematics:sm_plaguezombie groidcinematics:sm_poisonspider groidcinematics:sm_lightningcreeper
groidcinematics:sm_weatheredskeleton groidcinematics:sm_desertspider groidcinematics:sm_sandcreeper groidcinematics:sm_gatlingskeleton groidcinematics:sm_snowcreeper groidcinematics:sm_icewitch
groidcinematics:sm_icyenderman groidcinematics:myth_automaton'''.split())
# Rendered as "no model" or untextured in the sheet: the code was read, the look is taken from the mod as known, not from this pass.
UNSEEN = set('''groidcinematics:slated groidcinematics:wight groidcinematics:haunter groidcinematics:grimoray groidcinematics:brave groidcinematics:deepslate_sentinel twilightforest:minotaur
twilightforest:maze_slime twilightforest:fire_beetle twilightforest:pinch_beetle twilightforest:slime_beetle twilightforest:carminite_golem twilightforest:winter_wolf twilightforest:skeleton_druid
alexsmobs:centipede_head legionary:wheel_of_death groidcinematics:sm_potionslime groidcinematics:sm_armoredblaze graveyard:ghoul eeeabsmobs:immortal_skeleton eeeabsmobs:immortal_archer
eeeabsmobs:immortal_knight bygonenether:wraither legendary_monsters:haunted_knight minecraft:husk minecraft:stray groidcinematics:mb_dwarven_spider groidcinematics:mb_dwarven_sphere
groidcinematics:mb_dwarven_spider_guardian groidcinematics:mb_dwarven_centurion groidcinematics:mb_draugr groidcinematics:mb_draugr_archer groidcinematics:mb_skeleton_warrior
groidcinematics:mb_draugr_wight groidcinematics:mb_draugr_scourge groidcinematics:mb_flame_atronach groidcinematics:mb_infernal_draugr groidcinematics:mb_draugr_overlord
groidcinematics:mb_oil_engineer arkane_domains:mummy_cat_entity arkane_domains:reanimated arkane_domains:resurrected_guard arkane_domains:beetle arkane_domains:gargoyle_entity
arkane_domains:ice_bound skarrier_mobs:wisper skarrier_mobs:dangle skarrier_mobs:dragger skarrier_mobs:snap skarrier_mobs:zombiflore majruszsdifficulty:cursed_armor netherman:gilded_golem
stalwart_dungeons:incomplete_wither'''.split())


def main():
    rows = json.load(open(os.path.join(CACHE, 'audit.json')))
    jars = json.load(open(os.path.join(CACHE, 'jars.json')))
    spawns = json.load(open(os.path.join(CACHE, 'spawns.json')))
    by = {r['id']: r for r in rows}
    GEO = set()                                              # ids the picker holds real geometry and a skin for (so the sheet drew them)
    pk = os.path.join(GW, 'tools', '.cache', 'foe_picker')
    for man in ('manifest.json', 'manifest2.json'):
        if not os.path.exists(os.path.join(pk, man)): continue
        for b in json.load(open(os.path.join(pk, man)))['bundles']:
            f = os.path.join(pk, b['key'] + '.json')
            if os.path.exists(f): GEO |= {m['id'] for m in json.load(open(f)) if m.get('geo') and m.get('tex')}
    for v in ('minecraft:husk', 'minecraft:stray'):
        by.setdefault(v, {'id': v, 'name': v.split(':')[1].title(), 'jar': 'minecraft', 'class': v.split(':')[1].title(), 'vanilla': 'Zombie' if 'husk' in v else 'AbstractSkeleton',
                          'category': 'MONSTER', 'hostile': True, 'bossbar': False, 'attrs': {}, 'goals': [], 'projectiles': [], 'tags': [], 'colour': ''})
    sel = {s[1]: s for s in SEL}
    missing = [i for i in sel if i not in by]
    assert not missing, missing
    assert not (set(sel) & set(REJ)), set(sel) & set(REJ)
    for i, s in sel.items():
        t = by[i]['tags']
        assert not any(x.startswith('bosses_tier') for x in t), ('boss selected', i, t)
    os.makedirs(OUT, exist_ok=True)

    def tier(r):
        for t in r['tags']:
            if t.startswith('bosses_tier'): return 'tier ' + t[-1]
        return ''

    def is_mob(r):
        if not r['class']: return None                       # unknown
        if NONMOB.match(r['vanilla'] or 'Entity') and not r['attrs'].get('hp'): return False
        if NOTMOB_ID.search(r['id'].split(':')[1]): return False
        return True

    def seen(r):
        i = r['id']
        if i in UNSEEN: return False
        if i in SEEN_EXTRA: return True
        if re.search(r'More Critters|alexscaves|Cataclysm|alexsmobs|twilightforest|Mutant|mutantmore|endermanoverhaul', r['jar']): return False
        if i.startswith('groidcinematics:') and not re.match(r'groidcinematics:(dodo_dead_horn|soul_zombie|wight|seeker_drone|sky_lance|shy_guy|myth_automaton|hierophant)', i): return False
        return bool(SEEN_MOD.search(r['jar'])) and i in GEO

    def status(r):
        i = r['id']
        if i in sel: return 'Selected'
        m = is_mob(r)
        if m is False: return 'Not a mob'
        if tier(r): return 'Boss'
        if m is None: return 'Registry only'
        if not r['hostile']: return 'Passive'
        return 'Rejected'

    def inspect(r):
        if not r['class']: return 'Registry only'
        if is_mob(r) is False: return 'Registry only'
        return 'Full' if seen(r) else 'Code'

    def why(r):
        i = r['id']; st = status(r)
        if i in sel: return sel[i][6]
        if i in REJ: return REJ[i]
        if st == 'Not a mob': return 'Projectile, effect, part or vehicle.'
        if st == 'Boss': return 'Main boss (%s): out of scope.' % tier(r)
        if st == 'Registry only': return 'Name in the language file; no entity class resolved, so not evaluated.'
        if st == 'Passive': return 'Passive, neutral or tameable; no combat case.'
        if 'minibosses' in r['tags']: return 'Groid miniboss; its theme matches no Delve set.'
        for pat, txt in MOD_RULE:
            if re.search(pat, r['jar']): return txt
        return 'No set fits its look or habitat.'

    def habitat(i):
        s = spawns.get(i, {})
        b = '; '.join(re.sub(r"#?[a-z_]+:is_", 'is_', x) for x in s.get('biomes', []))
        if b.startswith('{'): b = 'any biome' if "'f:any'" in b else 'overworld (not deep dark)'
        return b[:90], ', '.join(sorted(set(s.get('struct', []) + s.get('nbt', []))))[:90]

    def mech(r):
        a = r['attrs']; bits = []
        if a.get('hp'): bits.append('%g hp' % a['hp'])
        if a.get('dmg'): bits.append('%g dmg' % a['dmg'])
        if a.get('arm'): bits.append('arm %g' % a['arm'])
        g = [re.sub(r'^.*\$', '', x.replace('Goal', '')) for x in r['goals']]
        g = [x for x in dict.fromkeys(g) if x and not re.match(r'^(Float|LookAtPlayer|RandomLookAround|WaterAvoidingRandomStroll|RandomStroll|HurtByTarget|NearestAttackableTarget|MeleeAttack|Target|Move|'
                                                              r'Selector|Wrapped|Panic|Flag|RandomSwimming|OpenDoor|Brain|Provider|Behavior.*|Tempt|Breed|FollowParent)$', x)]
        if g: bits.append(' '.join(g[:5]))
        if r['projectiles']: bits.append('shoots')
        return ', '.join(bits)[:110]

    modname = lambda j: re.sub(r'[-_ ]?(forge|neoforge|fabric)?[-_ ]?\(?v?\d[\w.+()\- ]*\.jar$', '', j, flags=re.I).replace('.jar', '').strip('-_ ') or j

    # ------------------------------------------------------------------ MOB_AUDIT
    st_count = Counter(); insp_count = Counter(); per_mod = defaultdict(Counter)
    lines = ['# Delve enemy research: master entity audit', '',
             'Every entity id in every pack jar and in Groid World\'s own ports, by source mod. Written by `tools/foe_research.py` from `tools/foe_audit.py` (bytecode: class, vanilla base, goals, attributes, '
             'boss bar, Groid Tags tier), `tools/foe_spawns.py` (biome modifiers, biome spawner lists, structure spawn overrides, entity ids inside structure files) and the decisions in the script.', '',
             '**Inspection**: `Full` = entity class read (goals, attributes, effects), spawn data scanned, model rendered and looked at. `Code` = class and spawn data read, model not looked at in this pass. '
             '`Registry only` = a name with no entity class resolved, or a projectile/effect: not evaluated.', '',
             '**Decision**: `Selected` (see DUNGEON_ASSIGNMENTS.md), `Rejected` (hostile, not chosen), `Passive` (excluded as unsuitable), `Boss` (Groid Tags tier 1-5: out of scope), `Not a mob`, `Registry only`.', '',
             'Columns: H = hostile (Monster base, MONSTER category or targets players), N = neutral/passive.', '']
    order = sorted(set(r['jar'] for r in by.values()), key=str.lower)
    for jar in order:
        rs = sorted([r for r in by.values() if r['jar'] == jar], key=lambda r: r['id'])
        lines += ['## %s' % ('Groid World ports (added/, incl. Special Mobs and Mebahel)' if jar == 'groidworld_ports.jar' else modname(jar)), '', '`%s`: %d entities' % (jar, len(rs)), '',
                  '| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |', '|---|---|---|---|---|---|---|---|---|']
        for r in rs:
            st = status(r); ins = inspect(r); b, s = habitat(r['id'])
            if r['id'] in sel: b, s = sel[r['id']][4], sel[r['id']][5]
            st_count[st] += 1; insp_count[ins] += 1; per_mod[jar][st] += 1
            dec = st if st != 'Selected' else 'Selected: %s (%s)' % (dict((a, b_) for a, b_, _ in SETS)[sel[r['id']][0]], sel[r['id']][2])
            tg = ' [miniboss tag]' if 'minibosses' in r['tags'] else ''
            lines.append('| %s | `%s` | %s | %s | %s | %s | %s | %s | %s |' % (r['name'].replace('|', '/'), r['id'], 'H' if r['hostile'] else 'N', ins, b or '-', s or '-',
                                                                             (mech(r) + tg) or '-', dec, why(r).replace('|', '/')))
        lines.append('')
    # Special Mobs not ported
    sm_un = []
    if os.path.exists(SM_JAR):
        z = zipfile.ZipFile(SM_JAR); lang = json.loads(z.read('assets/specialmobs/lang/en_us.json'))
        ours = {r['id'].split(':sm_')[1] for r in by.values() if ':sm_' in r['id']}
        for k, v in sorted(lang.items()):
            m = re.match(r'entity\.specialmobs\.([a-z_]+)$', k)
            if m and m.group(1) not in ours: sm_un.append((m.group(1), v))
        lines += ['## Special Mobs: species not ported', '', '`specialmobs-1.20.1-4.1.25.jar` (the attached variant mod): %d ids, %d ported as `groidcinematics:sm_*` (above), %d not. '
                  'Each is its vanilla family\'s body with a skin and one mechanic; these were read from the class list and names only (`Registry only`) and are not selectable until ported.' % (len(sm_un) + len(ours), len(ours), len(sm_un)), '',
                  '| Entity | Registry ID | Note |', '|---|---|---|']
        for k, v in sm_un:
            note = ('vanilla base species or projectile' if re.match(r'^(blaze|cavespider|creeper|drowned|enderman|ghast|magmacube|silverfish|skeleton|slime|spider|witch|witherskeleton|zombie|zombifiedpiglin|'
                                                                    r'bone_shrapnel|fishing_bobber|incorporeal_fireball|slab_fireball|mob_boat)$', k) else
                    'water or fishing variant: no water rooms' if re.search(r'drowned|fishing|water|puffer|amphib', k) else
                    'giant / brute stat variant' if re.search(r'giant|brute', k) else 'not ported')
            lines.append('| %s | `specialmobs:%s` | %s |' % (v, k, note))
        lines.append('')
    open(os.path.join(OUT, 'MOB_AUDIT.md'), 'w', encoding='utf-8').write('\n'.join(lines))

    # ------------------------------------------------------------------ DUNGEON_ASSIGNMENTS
    label = dict((a, b) for a, b, _ in SETS)
    cls_count = Counter(s[2] for s in SEL)
    d = ['# Delve enemy research: the rosters', '',
         'Research only (2026-11-12): nothing in `themes.json` or `encounters.json` has changed. Normal, Advanced, Elite and Miniboss enemies for the eleven sets; main bosses are out of scope. '
         'Chosen from the audit of %d entity ids in %d jars (MOB_AUDIT.md); what was looked at and how is in MOD_COVERAGE.md; the near misses are in REJECTED_MOBS.md.' % (len(by), sum(1 for _, n in jars if n)), '',
         '**%d enemies selected**: %d Normal, %d Advanced, %d Elite, %d Miniboss. No mob is in two sets. No tier 1-5 boss is in any set.' % (len(SEL), cls_count[N], cls_count[A], cls_count[E], cls_count[M]), '',
         'Classes: **Normal** carries the fights; **Advanced** brings a mechanic you must answer; **Elite** is rare and dangerous by what it does; **Miniboss** justifies a room of its own. '
         'A class is by behaviour, not by health: several elites have little health (Magnetron 30, Royal Draugr 30) and are elites for what they do.', '',
         '"Model seen: no" marks a pick whose model did not render in this pass (its code and spawns were read): look at it in game before it ships.', '']
    for key, name, src in SETS:
        ss = [s for s in SEL if s[0] == key]
        c = Counter(s[2] for s in ss); mods = sorted({modname(by[s[1]]['jar']) if by[s[1]]['jar'] != 'groidworld_ports.jar' else 'Groid World ports' for s in ss})
        d += ['## %s (`%s`)' % (name, key), '', 'Source: %s. **%d enemies**: %d Normal, %d Advanced, %d Elite, %d Miniboss. Mods: %s.' % (src, len(ss), c[N], c[A], c[E], c[M], ', '.join(mods)), '',
              '| Mob | Registry ID | Source Mod | Classification | Original Habitat | Structure Associations | Combat Role | Reason for Selection | Model seen |', '|---|---|---|---|---|---|---|---|---|']
        for s in sorted(ss, key=lambda s: [N, A, E, M].index(s[2])):
            r = by[s[1]]
            d.append('| %s | `%s` | %s | %s | %s | %s | %s | %s | %s |' % (r['name'], s[1], 'Groid World port' if r['jar'] == 'groidworld_ports.jar' else modname(r['jar']), s[2], s[4], s[5], s[3], s[6],
                                                                         'yes' if seen(r) else 'no'))
        pend = [p for p in PENDING if p[0] == key]
        if pend:
            d += ['', '**Wanted, not selectable yet:**', '']
            d += ['- **%s** (%s): %s' % (p[1], p[2], p[3]) for p in pend]
        d += ['', NOTES.get(key, ''), '']
    open(os.path.join(OUT, 'DUNGEON_ASSIGNMENTS.md'), 'w', encoding='utf-8').write('\n'.join(d))

    # ------------------------------------------------------------------ REJECTED
    rj = ['# Delve enemy research: rejected and held-back mobs', '', 'The candidates that were weighed and left out, with the reason. Mobs rejected by rule (animals, projectiles, another structure\'s mob) are in MOB_AUDIT.md only.', '']
    cur = None
    for i in sorted(REJ, key=lambda i: (by[i]['jar'].lower() if i in by else 'zz', i)):
        if i not in by: continue
        r = by[i]
        if r['jar'] != cur:
            cur = r['jar']; rj += ['', '## %s' % ('Groid World ports' if cur == 'groidworld_ports.jar' else modname(cur)), '', '| Mob | Registry ID | Was in | Reason |', '|---|---|---|---|']
        rj.append('| %s | `%s` | %s | %s |' % (r['name'], i, WAS.get(i, '-'), REJ[i]))
    open(os.path.join(OUT, 'REJECTED_MOBS.md'), 'w', encoding='utf-8').write('\n'.join(rj) + '\n')

    # ------------------------------------------------------------------ MOD_COVERAGE
    hostile = [r for r in by.values() if is_mob(r) and r['hostile'] and not tier(r)]
    full = [r for r in by.values() if inspect(r) == 'Full']
    code = [r for r in by.values() if inspect(r) == 'Code']
    cv = ['# Delve enemy research: coverage and numbers', '', '## Method', '',
          '1. `tools/foe_audit.py`: every jar in the pack\'s `mods/` (%d jars) and Groid World\'s own compiled ports. For each entity id: its class (from the registry bytecode), vanilla base, goal and behaviour classes, '
          'attribute defaults, boss bar, GeckoLib, MobCategory, Groid Tags tier, texture palette.' % len(jars),
          '2. `tools/foe_spawns.py`: every `forge:add_spawns` biome modifier, every worldgen biome\'s spawner list, every structure\'s `spawn_overrides`, and every entity id inside every structure `.nbt` (spawners and placed mobs).',
          '3. A constant-pool pass over each lesser-known mod\'s entity classes and the procedures they call (MCreator mods keep their logic there): status effects given, blocks broken, entities spawned, teleports, attack states.',
          '4. Models: rendered from each mod\'s own geometry and skin with three.js (`tools/foe_picker`, `tools/.cache/foe_picker/sheet.html`) and looked at as contact sheets. Blockbench was not used: it has crashed on these '
          'batches before and the picker draws the same Bedrock geometry.',
          '5. Groid Tags (`global_packs/required_data/Groid Tags.zip`): `bosses_tier1..5` (79 ids) excluded outright; `minibosses` (68 ids) considered only as minibosses, with one stated exception (Wadjet, as the Tomb\'s elite).', '',
          '## Limits of this pass (read before trusting a row)', '',
          '- **Asterion\'s own creatures could not be inspected.** The Asterion jar is not on this machine and our port holds only the Minotaur. See DUNGEON_ASSIGNMENTS.md, Asterion.',
          '- **Bytecode, not decompiled source.** Goals, attributes, effects and calls were read; damage formulas and timings were not.',
          '- **Twilight Forest, the Archaion ports, the Mebahel ports and some Java-model mobs did not render** (no geometry in the picker, or untextured). They are marked "Model seen: no"; their look is taken from the mods as known.',
          '- **Arkane Domains, Majrusz\'s Difficulty**: classes resolved poorly and models did not render. Their candidates are held back, not chosen.',
          '- Biome tags of Opposing Force (`has_monster/*`) and Enderman Overhaul were not expanded to biome lists.', '',
          '## Numbers', '',
          '| | |', '|---|---|',
          '| Jars in the pack | %d |' % len(jars), '| Jars (mods) with entities | %d (+ Special Mobs and 2 Mebahel jars from the test pack) |' % sum(1 for _, n in jars if n),
          '| Registered entity ids found | %d (+ %d Special Mobs species not ported) |' % (len(by), len(sm_un)),
          '| Living, hostile, not a main boss (the candidates) | %d |' % len(hostile),
          '| Fully evaluated (code + spawns + model seen) | %d |' % len(full), '| Code and spawns read, model not seen | %d |' % len(code),
          '| Registry only (names, projectiles, parts) | %d |' % insp_count['Registry only'],
          '| Main bosses excluded (Groid Tags tiers 1-5) | %d |' % st_count['Boss'],
          '| Passive / neutral excluded | %d |' % st_count['Passive'],
          '| **Selected** | **%d** |' % len(SEL), '| Rejected (hostile mobs not chosen) | %d |' % st_count['Rejected'],
          '| Selected Normal / Advanced / Elite / Miniboss | %d / %d / %d / %d |' % (cls_count[N], cls_count[A], cls_count[E], cls_count[M]), '',
          '### Per dungeon', '', '| Dungeon | Total | Normal | Advanced | Elite | Miniboss | Source mods |', '|---|---|---|---|---|---|---|']
    for key, name, src in SETS:
        ss = [s for s in SEL if s[0] == key]; c = Counter(s[2] for s in ss)
        mods = sorted({modname(by[s[1]]['jar']) if by[s[1]]['jar'] != 'groidworld_ports.jar' else 'Groid World ports' for s in ss})
        cv.append('| %s | %d | %d | %d | %d | %d | %s |' % (name, len(ss), c[N], c[A], c[E], c[M], ', '.join(mods)))
    cv += ['', FINDINGS, '', '## Mods', '', '| Jar | Entities | Selected | Rejected | Boss | Passive | Not a mob / registry only | Looked at |', '|---|---|---|---|---|---|---|---|']
    for jar in order:
        c = per_mod[jar]; n = sum(c.values())
        looked = 'models rendered' if SEEN_MOD.search(jar) else ('picks rendered' if any(r['jar'] == jar and seen(r) for r in by.values()) else 'code and spawns')
        cv.append('| %s | %d | %d | %d | %d | %d | %d | %s |' % (jar, n, c['Selected'], c['Rejected'], c['Boss'], c['Passive'], c['Not a mob'] + c['Registry only'], looked))
    cv += ['', 'Jars with no entities (%d): libraries, client mods, structure packs, food and gear mods. Listed in `tools/.cache/foe_audit/jars.json`.' % sum(1 for _, n in jars if not n), '']
    open(os.path.join(OUT, 'MOD_COVERAGE.md'), 'w', encoding='utf-8').write('\n'.join(cv))
    print('selected', len(SEL), dict(cls_count), '| entities', len(by), '| hostile candidates', len(hostile), '| full', len(full), '| code', len(code), '| rejected', st_count['Rejected'])
    for key, name, _ in SETS: print('  %-16s %d' % (name, sum(1 for s in SEL if s[0] == key)))


WAS = {'alexscaves:raycat': 'Toxic', 'legendary_monsters:frostbitten_golem': 'Frozen', 'legendary_monsters:dune_sentinel': 'Tomb', 'legendary_monsters:skeloraptor': 'Tomb',
       'legendary_monsters:haunted_guard': 'Ancient Keep', 'cataclysm:ignited_berserker': 'Asterion (miniboss)', 'twilightforest:blockchain_goblin': 'Asterion, Stone Labyrinth',
       'twilightforest:upper_goblin_knight': 'Asterion, Stone Labyrinth', 'twilightforest:kobold': 'Stone Labyrinth', 'twilightforest:stable_ice_core': 'Frozen', 'twilightforest:unstable_ice_core': 'Frozen',
       'twilightforest:snow_guardian': 'Frozen', 'skarrier_mobs:stone_golem': 'Stone Labyrinth', 'arkane_domains:resurrected_guard': 'Tomb', 'arkane_domains:gargoyle_entity': 'Tomb',
       'graveyard:acolyte': 'Asterion, Tomb', 'ancient_forgemastery:wardling': 'Copper', 'eeeabsmobs:immortal_mage': 'Copper', 'eeeabsmobs:immortal_warrior': 'Copper, Asterion (elite)',
       'netherexp:warphopper': 'Sanctum', 'alexscaves:notor': 'Magnetic', 'mutantmonsters:mutant_snow_golem': 'Frozen (miniboss)', 'legendary_monsters:resurrected_knight': 'Sanctum (miniboss)'}

NOTES = {
 'archaion': 'Why this set: the Keep\'s own mod (Archaion, six mobs) gives the garrison; Alex\'s Caves\' Forlorn Hollows is the only biome in the pack written as "the dark under the world" and gives it a cult '
             '(Underzealot), a thing the cult raises (Forsaken), and animals that fear light. Left the set: Haunted Guard (ghost armour from another structure). '
             'Not touched: the boss (Last of Deepslate) and the optional bosses.',
 'asterion': 'Why this set: Asterion\'s own roster is **beetles, a centipede and a construct** under a Minotaur, and none of them is ported. Until they are, the nearest installed mobs stand in: Twilight Forest\'s '
             'labyrinth natives (minotaurs, three beetles, the brick slime), a cave centipede, and for the crypt half, grey skeletons (the Immortal legion, the Revenant) and the Graveyard\'s dead. '
             'Left the set: Kobolediator (a desert pyramid\'s gladiator), Ignited Berserker (a Nether arena), goblin knights, the Acolyte, the Graveyard Wraith (moved to the Barrow).',
 'toxic': 'Why this set: the Toxic Caves biome has only three hostile mobs of its own (Gammaroach, Nucleeper, Brainiac); the Raycat we had as "ranged" is a pet. The rest are chosen for disease or mutation as a '
          '**mechanic** (Slug infestation, Gadlisk contagion, a potion-filled slime, a fused Amalgam). **Gap: no flyer, and no ranged mob but the Brainiac.** Nothing installed is both airborne and toxic.',
 'magnetic': 'Why this set: all four hostile Magnetic Caves mobs, then electricity (Volt, Shock Cube, Lightning Creeper), EEEAB\'s Relic machines (black, cyan-lit, lightning: they read as things the magnetism woke), '
             'and two plain cave animals for the "cave" half (Rocky Roller, Amethyst Crab). The Notor is left out: it only scans. Toxic and Magnetic share no mob.',
 'tomb': 'Why this set: Cataclysm\'s Cursed Pyramid inhabitants (Koboleton, Kobolediator, Wadjet) plus mobs whose own mods put them in deserts and pyramids (Bomber, Guster, Scorpion, Snap, Husk). '
         'The Wadjet carries the miniboss tag and is used here as the elite: in its own mod it is a room guard, 150 hp. Left the set: Dune Sentinel (tier 3 boss), Skeloraptor (a pet), ghouls, wraiths and gargoyles '
         '(graveyard and tower mobs), Skeletosaurus (moved to the Sanctum, where its own mod spawns it).',
 'copper': 'Why this set: there is no copper mod, so this is the pack\'s machines: Illage and Spillage\'s whole **factory line** (an Engineer who throws down a Factory that builds Pokers, Snipers and Beepers, and a Sentry gun), '
           'which we had never used; the Harbinger\'s lab machines; a walking furnace; a Dark Tower golem; a bouncing spiked wheel. Left the set: the Immortal skeletons (undead, moved to Asterion), '
           'Wardlings (1 hp), Spawner Carrier (it is the Labyrinth\'s), the Automaton (brass: Dwemer). **Thin on elites** (a Factory and a plated blaze).',
 'frozen': 'Why this set: the Frosted Prison\'s four inmates (Draugr, Elite Draugr, Royal Draugr, Aptrgangr) and frozen things from other frozen places: Aquamirae\'s ice maze (Tortured Soul, Maw), a living ice pillar, '
           'a frost-breathing wolf. Left the set: every Mebahel draugr (they are the Barrow\'s), the Frostbitten Golem (tier 2 boss), Twilight\'s ice cores and Snow Guardian.',
 'stone_labyrinth': 'Why this set: every non-boss Labyrinth mob of Dungeon Now Loading except the Copper Creep (Copper Works) and the Repulsor (a trap). The jungle half comes from mobs that spawn in jungles '
                    '(Zombiflore, Carniflore, Mutant Jungle Zombie) and a ruin\'s own trap creature (Ambusher). Left the set: vanilla zombies and skeletons, kobolds, goblin knights, the tame Stone Golem.',
 'sanctum': 'Why this set: six Nether Expansion mobs, four of them listed in the Sanctum structure\'s own files (Vessel, Apparition, Banshee, Ecto Slab, plus the Carcass we had missed), '
            'then the Soul Sand Valley\'s other natives: Bygone Nether\'s catacomb dead and their Wex, the Soul Vulture, the valley\'s enderman, the Skeletosaurus and the soul fortress\'s Abomination. '
            'Left the set: vanilla skeletons, the Warphopper (a Warped Forest animal), the Wisp (passive).',
 'dwemer': 'Why this set: Mebahel\'s Dwarven mod has four automatons and all four are here, with our one other brass construct. **This is the thinnest set (5)** and nothing else in the pack is brass: the '
           'iron-and-cyan factory machines are the Copper Works\', stone golems are the Labyrinth\'s. Gap: no flyer, no support, one Normal.',
 'draugr': 'Why this set: all eight of Mebahel\'s Draugr-mod mobs, and three burial guardians it lacks: a ghost that flies (Wraith), a parrying ghost knight and a headless one. '
           'No Cataclysm draugr here and no Mebahel draugr in the Frozen Prison: the two sets share nothing.',
}

FINDINGS = '''## What the audit found

**Overlooked until now**
- **Illage and Spillage\'s factory line** (Engineer, Factory, Poker, Sniper, Beeper, Chagrin Sentry): a complete, linked machine ecosystem. Copper Works.
- **Custodian** (More Critters): an Ancient City laser machine in deepslate and sculk. Ancient Keep.
- **Wretch** (Skarrier): a blind 300 hp hunter written for the Forlorn Hollows. Ancient Keep.
- **Carcass** (Nether Expansion): in the Sanctum\'s own structure files; dies, lies still, gets up. Soul Sanctum.
- **Bygone Nether\'s catacomb dead** (Wraither, Corpor, Wither Skeleton Knight, Wex): Soul Sand Valley natives. Soul Sanctum.
- **Tortured Soul** (Aquamirae): frozen undead from an ice maze. Frozen Prison.
- **Ambusher** (Legendary Monsters): a floor trap that is a creature. Stone Labyrinth.
- **Viruleon, Gadlisk, Slug, Amalgam**: Toxic had no elite and no disease mechanic.
- **Wheel of Death, Flame Construct, Carminite Golem**: moving machinery for the Copper Works.
- **Petrified** (Cryptic Foes) and the Twilight Forest labyrinth beetles: Asterion.

**The best of each source mod**: Archaion: Brave, Deepslate Sentinel. Alex\'s Caves: Underzealot + Forsaken (one ritual), Watcher, Nucleeper, Magnetron, Boundroid. Cataclysm: the Frosted Prison four; Koboleton, Wadjet,
Kobolediator. Dungeon Now Loading: Garhold, Spawner Carrier, Scuttle, Ballista Golem. Nether Expansion: Apparition (possesses statues), Banshee, Carcass. Mebahel: Draugr Overlord, Infernal Draugr, Dwarven Sphere, Centurion.

**Wrong where they were**: Raycat (a pet, as Toxic\'s ranged). Frostbitten Golem and Dune Sentinel (tier 2 and 3 bosses, as family mobs). Kobolediator and Ignited Berserker in Asterion. Mebahel draugr in the Frozen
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
- Whole themes with strong mobs and no set: the sea (Deeplings, Aquamirae), the End (Legendary Monsters\' station crew), the Collapsed Kingdom\'s crystal ghosts (Fractured, Apostle), illager casters.'''

if __name__ == '__main__':
    main()
