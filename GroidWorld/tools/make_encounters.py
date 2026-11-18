"""Writes data/groidcinematics/memory/delve/encounters.json (docs/delve/ENCOUNTERS.md): the elements, the variants and each set's roster. Edit the tables
here and run it; adding a boss variant is a v(...) line and its id in a roster.

    python tools/make_encounters.py        (from GroidWorld/)
"""
import json, sys

def el(tel, burst, linger, aura, charge, impact, roar, summon, hazard, effect, ticks, amp, color, bar, ward, freeze=0):
    o = {"particles": {"telegraph": tel, "burst": burst, "linger": linger, "aura": aura},
         "sounds": {"charge": charge, "impact": impact, "roar": roar, "summon": summon, "hazard": hazard},
         "color": color, "bar": bar, "ward": ward}
    if effect: o.update({"effect": effect, "effect_ticks": ticks, "effect_amp": amp})
    if freeze: o["freeze"] = freeze
    return o

elements = {
 "frost": el("dust:#9fd8ff:1.6", "twilightforest:snow", "block_factorys_bosses:snow_flake", "twilightforest:snow",
             "block_factorys_bosses:entity.yeti.ranged_control", "legendary_monsters:ice_spike_emerge", "block_factorys_bosses:entity.yeti.enrage",
             "twilightforest:entity.twilightforest.minion.summon", "twilightforest:entity.twilightforest.ice.ambient", "minecraft:slowness", 60, 1, "#9fd8ff", "blue", "minecraft:blue_ice", 90),
 "toxic": el("dust:#7dff3a:1.6", "alexscaves:green_vent_smoke", "alexscaves:acid_bubble", "alexscaves:fallout",
             "alexscaves:nucleeper_charge", "alexscaves:acid_burn", "alexscaves:tremorzilla_roar", "alexscaves:brainiac_throw", "alexscaves:acid_idle",
             "alexscaves:irradiated", 100, 0, "#7dff3a", "green", "minecraft:verdant_froglight"),
 "magnetic": el("dust:#4fb3ff:1.6", "eeeabsmobs:spark", "more_critters:zap", "eeeabsmobs:spark",
                "alexscaves:magnetron_assemble", "alexscaves:boundroid_slam", "alexscaves:magnetron_attack", "alexscaves:magnetron_assemble",
                "more_critters:ambient.electric_hum", "minecraft:slowness", 40, 0, "#4fb3ff", "purple", "minecraft:raw_iron_block"),
 "curse": el("dust:#e0b84a:1.6", "cataclysm:sandstorm", "mutantmore:sand", "legendary_monsters:soul_sigil",
             "cataclysm:remnant_charge_prepare", "cataclysm:remnant_shockwave", "cataclysm:remnant_roar", "graveyard:block.sarcophagus.use", "cataclysm:sandstorm",
             "minecraft:wither", 60, 0, "#e0b84a", "yellow", "minecraft:gilded_blackstone"),
 "stone": el("dust:#c9c1b0:1.6", "block_factorys_bosses:dust_cloud", "block_factorys_bosses:falling_dust", "block_factorys_bosses:ground_dust",
             "legendary_monsters:ominous_windup", "legendary_monsters:ground_impact", "legendary_monsters:ancient_guardian_roar",
             "illagerinvasion:item.horn_of_sight.blow", "fdbosses:rumbling", "minecraft:slowness", 40, 1, "#c9c1b0", "white", "minecraft:amethyst_block"),
 "soul": el("dust:#5ff3ff:1.6", "netherexp:soul_ember", "netherexp:soul_cloud", "netherexp:wisp",
            "netherexp:entity.vessel.warn", "netherexp:entity.vessel.fire", "illageandspillage:entity.spiritcaller.soul_scream",
            "netherexp:block.treacherous_candle.spawn", "netherexp:block.ectoplasm.whispering", "minecraft:weakness", 60, 0, "#5ff3ff", "blue", "minecraft:crying_obsidian"),
 "sculk": el("dust:#1fb5b5:1.6", "minecraft:sculk_soul", "minecraft:sculk_charge_pop", "minecraft:sculk_soul",
             "minecraft:block.sculk_shrieker.shriek", "alexscaves:forsaken_aoe", "alexscaves:forsaken_screech", "alexscaves:underzealot_chant",
             "alexscaves:forlorn_hollows_ambience", "minecraft:darkness", 60, 0, "#1fb5b5", "blue", "minecraft:sculk_catalyst"),
 "forge": el("dust:#ff9a3c:1.6", "ancient_forgemastery:ember_spark", "ancient_forgemastery:gauntlet_steam", "eeeabsmobs:spark",
             "eeeabsmobs:entity.immortal.accumulating", "eeeabsmobs:entity.immortal.shake_ground", "eeeabsmobs:entity.relic_annihilator.active",
             "eeeabsmobs:entity.immortal_shaman.spell_casting", "eeeabsmobs:entity.realm_warden.hum", "minecraft:slowness", 30, 0, "#ff9a3c", "red", "minecraft:waxed_copper_block"),
 "bronze": el("dust:#ff5a1f:1.6", "minecraft:lava", "minecraft:flame", "minecraft:smoke",
              "legendary_monsters:ominous_windup", "twilightforest:entity.twilightforest.minoshroom.slam", "mutantmonsters:entity.mutant_zombie.roar",
              "illagerinvasion:item.horn_of_sight.blow", "minecraft:block.fire.ambient", None, 0, 0, "#ff5a1f", "red", "minecraft:gilded_blackstone"),
}

def ph(at, say, moves=(), every=0, adds=0, ward=False, hazard=False, speed=0.0):
    o = {"at": at, "say": say}
    if moves: o["moves"] = list(moves)
    if every: o["every"] = every
    if adds: o["adds"] = adds
    if ward: o["ward"] = True
    if hazard: o["hazard"] = True
    if speed: o["speed"] = speed
    return o

def v(id, name, title, entity, tier, element, moves, phases, every=80, health=1.0, damage=1.0, speed=1.0, armor=0, bar=True, adds=(), requires=None, hard=False, headliner=False):
    o = {"id": id, "name": name, "title": title, "entity": entity, "tier": tier, "element": element, "moves": moves, "every": every, "phases": phases}
    if health != 1.0: o["health"] = health
    if damage != 1.0: o["damage"] = damage
    if speed != 1.0: o["speed"] = speed
    if armor: o["armor"] = armor
    if not bar: o["bar"] = False
    if adds: o["adds"] = list(adds)
    if requires: o["requires"] = requires
    if hard: o["hard"] = True
    if headliner: o["headliner"] = True
    return o

G = "groidcinematics:"
# Which bosses (docs/delve/ENCOUNTERS.md): mostly tier 1-3 bosses and the pack's minibosses, repurposed; a tier 4 boss ("hard": True) only in a hard run;
# never a Mythic (tier 5) one. bar=False where the mob shows its own boss bar.
variants = [
 # ---- Frozen Prison ----
 v("frost_sentinel", "Frost Sentinel", "Warden of the Rime", G + "frost_sentinel", "boss", "frost", ["lance", "nova", "field"],
   [ph(0.6, "The rime thickens.", ["barrage"], hazard=True), ph(0.3, "It wraps itself in ice.", ["storm"], ward=True, every=60)]),
 v("rime_yeti", "Rime Yeti", "Alpha of the Cold Cells", "twilightforest:alpha_yeti", "boss", "frost", ["slam", "barrage", "field"],
   [ph(0.5, "The cells freeze over.", ["storm"], hazard=True, adds=2)], bar=False),
 v("malkuth_frozen", "Malkuth", "The Frozen Crown", "fdbosses:malkuth", "boss", "frost", ["barrage", "nova"],
   [ph(0.5, "The prison answers its crown.", ["storm"], hazard=True)], bar=False, hard=True),
 v("frostbitten_colossus", "Frostbitten Colossus", "Lord of the Lower Halls", "legendary_monsters:frostbitten_golem", "boss", "frost", ["slam", "field", "nova"],
   [ph(0.6, "The lower halls freeze over.", ["barrage"], hazard=True), ph(0.3, "It stops to chant.", ["rite"], every=60)], bar=False),
 v("rime_aptrgangr", "Rime-Bound Aptrgangr", "Jailer of the Deep Cells", "cataclysm:aptrgangr", "miniboss", "frost", ["slam", "lance"],
   [ph(0.5, "It calls the prisoners.", ["barrage"], adds=2)], bar=False),
 v("frostbitten_warden", "Frostbitten Golem", "Keeper of the Lower Halls", "legendary_monsters:frostbitten_golem", "miniboss", "frost", ["slam", "field"],
   [ph(0.66, "Ice spreads from it.", ["nova"], hazard=True), ph(0.33, "It stops to chant.", ["rite"], every=60)], bar=False),
 v("frozen_mutant", "Mutant Frozen Zombie", "The Thawless", "mutantmore:mutant_frozen_zombie", "miniboss", "frost", ["slam", "charge"],
   [ph(0.5, "It roars for the dead.", ["field"], adds=3)]),
 # ---- Cursed Tomb ----
 v("dune_sentinel_tomb", "Dune Sentinel", "The Pyramid's Guard", "legendary_monsters:dune_sentinel", "boss", "curse", ["barrage", "lance", "nova"],
   [ph(0.6, "Sand fills the chamber.", ["storm"], hazard=True), ph(0.3, "Its seals glow.", ward=True)], bar=False),
 v("cursed_pharaoh", "Cursed Pharaoh", "Who Was Buried Here", "arkane_domains:cursed_pharaoh", "boss", "curse", ["field", "barrage", "rite"],
   [ph(0.5, "The curse rises from the floor.", ["storm"], hazard=True, adds=2)], bar=False),
 v("sirok_tomb", "Sirok", "The Worm Under the Sands", "block_factorys_bosses:sandworm", "boss", "curse", ["barrage", "field"],
   [ph(0.5, "The floor gives way to sand.", ["storm"], hazard=True)], bar=False, hard=True),
 v("mummified_aptrgangr", "Mummified Aptrgangr", "Bound in the King's Linen", G + "mummified_aptrgangr", "miniboss", "curse", ["slam", "field", "charge"],
   [ph(0.5, "The linen tightens.", ["rite"], adds=2, speed=0.15)]),
 v("tomb_gladiator", "Kobolediator", "Champion of the Burial Games", "cataclysm:kobolediator", "miniboss", "curse", ["charge", "slam"],
   [ph(0.5, "The crowd of the dead roars.", ["barrage"], adds=2)], bar=False),
 v("tomb_wadjet", "Wadjet", "Serpent of the Threshold", "cataclysm:wadjet", "miniboss", "curse", ["lance", "field"],
   [ph(0.5, "The glyphs wake.", ["barrage"], hazard=True)], bar=False),
 v("tomb_trawler", "Trawler", "Swimmer of the Dunes", "skarrier_mobs:trawler", "miniboss", "curse", ["pull", "charge"],
   [ph(0.5, "The sand boils.", ["field"], hazard=True)]),
 v("tomb_emperor_scorpion", "Emperor Scorpion", "Sting of the Sealed Chambers", G + "antarchy_emperor_scorpion", "miniboss", "curse", ["charge", "slam", "field"],
   [ph(0.5, "It digs in.", ["barrage"], hazard=True)], health=0.5, damage=0.6),
 v("sand_husk", "Sand-Cursed Husk", "What the Dig Woke", "mutantmore:mutant_husk", "boss", "curse", ["slam", "barrage", "field"],
   [ph(0.6, "Sand geysers burst.", ["storm"], hazard=True), ph(0.3, "It calls the buried.", ["rite"], adds=3)]),
 # ---- Copper Works ----
 v("forge_annihilator", "Relic Annihilator", "The Works' Last Engine", "eeeabsmobs:relic_annihilator", "boss", "forge", ["slam", "lance", "barrage"],
   [ph(0.66, "The furnaces open.", ["field"], hazard=True), ph(0.33, "Its plates lock shut.", ["storm"], ward=True, every=60)], bar=False),
 v("forge_prowler", "The Prowler", "Engine of the Lower Shafts", "cataclysm:the_prowler", "miniboss", "forge", ["lance", "barrage"],
   [ph(0.5, "Its boilers vent.", ["field"], hazard=True, adds=2)], bar=False),
 v("forge_wrought", "Wrought", "Iron Hulk of the Works", "skarrier_mobs:wrought", "miniboss", "forge", ["slam", "nova", "field"],
   [ph(0.5, "The floor shudders.", ["barrage"], hazard=True)]),
 v("forge_earthshaker", "Relic Earthshaker", "The Deep Hammer", "eeeabsmobs:relic_earthshaker", "boss", "forge", ["slam", "nova", "barrage"],
   [ph(0.5, "The shafts shake.", ["storm"], hazard=True)], bar=False),
 # ---- Stone Labyrinth ----
 v("ancient_guardian_stone", "Ancient Guardian", "Old Stone that Remembers", "legendary_monsters:ancient_guardian", "boss", "stone", ["slam", "lance", "barrage"],
   [ph(0.6, "The maze shakes.", ["storm"], hazard=True), ph(0.3, "Its runes close round it.", ward=True)], bar=False),
 v("unbreakable_stone", "The Unbreakable", "Last Legion of the Maze", "legionary:unbreakable", "boss", "stone", ["charge", "slam"],
   [ph(0.5, "It sets its shield.", ["barrage"], ward=True)], bar=False),
 v("ouros_hard", "Fairkeeper Ouros", "The Duality's Keeper", "dungeonnowloading:fairkeeper_ouros", "boss", "stone", ["barrage", "field"],
   [ph(0.5, "The throne wakes.", ["storm"], hazard=True)], bar=False, hard=True),
 v("petrified_gladiator", "Petrified Gladiator", "The Labyrinth's Last Champion", G + "petrified_gladiator", "miniboss", "stone", ["charge", "slam", "barrage"],
   [ph(0.6, "Stone cracks across the floor.", ["field"], hazard=True), ph(0.3, "It sets its feet.", ["rite"], every=60)]),
 v("labyrinth_garhold", "Garhold", "Chain-Warden of the Maze", "dungeonnowloading:garhold", "miniboss", "stone", ["barrage", "field"],
   [ph(0.5, "The chains drag loose.", ["storm"], adds=2)], bar=False),
 v("stone_giant", "Stone-Skinned Giant", "Who Walls the Maze", "majruszsdifficulty:giant", "miniboss", "stone", ["slam", "charge"],
   [ph(0.5, "Rubble falls.", ["barrage"], hazard=True)]),
 v("stone_jungle_zombie", "Mutant Jungle Zombie", "Grown Into the Walls", "mutantmore:mutant_jungle_zombie", "miniboss", "stone", ["charge", "pull"],
   [ph(0.5, "The vines tighten.", ["field"], hazard=True)]),
 v("overgrown_colossus", "Overgrown Colossus", "Moss over Old Stone", "legendary_monsters:overgrown_colossus", "boss", "stone", ["slam", "field", "nova"],
   [ph(0.5, "Roots break the floor.", ["storm"], hazard=True, adds=2)], bar=False),
 # ---- Magnetic Caves ----
 v("polarized_prowler", "Polarized Prowler", "The Twin-Pole Engine", G + "polarized_prowler", "boss", "magnetic", ["pull", "lance", "nova"],
   [ph(0.66, "Azure and scarlet split the room.", ["barrage"], hazard=True), ph(0.33, "The poles lock round it.", ["storm"], ward=True, every=60)], health=1.6),
 v("chesed_magnetic", "Chesed", "Storm in the Lodestone", "fdbosses:chesed", "boss", "magnetic", ["lance", "barrage", "pull"],
   [ph(0.5, "The field becomes a storm.", ["storm"], hazard=True)], bar=False, hard=True),
 v("tesla_executioner", "Tesla Executioner", "The Coil's Headsman", G + "tesla_executioner", "miniboss", "magnetic", ["pull", "charge", "lance"],
   [ph(0.5, "The field surges.", ["storm"], hazard=True, speed=0.15)]),
 v("cave_magnetron", "Magnetron", "Lord of the Lodestone", "alexscaves:magnetron", "miniboss", "magnetic", ["pull", "barrage"],
   [ph(0.5, "The metal answers it.", ["field"], adds=2)], bar=False),
 v("magnetic_amethyst_crab", "Amethyst Crab", "Burrower in the Galena", "cataclysm:amethyst_crab", "miniboss", "magnetic", ["slam", "charge"],
   [ph(0.5, "It burrows.", ["field"], hazard=True)]),
 v("lodestone_golem", "Lodestone Golem", "Drawn from the Deep Ore", "cataclysm:ender_golem", "boss", "magnetic", ["slam", "pull", "barrage"],
   [ph(0.5, "Iron leaps to it.", ["storm"], hazard=True)], bar=False),
 # ---- Toxic Caves ----
 v("irradiated_creeper", "Irradiated Mutant Creeper", "Fallout Given Form", G + "irradiated_creeper", "boss", "toxic", ["field", "nova", "barrage"],
   [ph(0.66, "It glows brighter.", ["charge"], hazard=True), ph(0.33, "Containment fails.", ["storm"], ward=True, every=60)]),
 v("containment_prowler", "Containment Prowler", "Unit Zero, Breached", G + "containment_prowler", "miniboss", "toxic", ["field", "lance", "barrage"],
   [ph(0.5, "Its tanks rupture.", ["nova"], hazard=True, adds=2)]),
 v("cave_brainiac", "Brainiac", "Head of Research", "alexscaves:brainiac", "miniboss", "toxic", ["barrage", "field"],
   [ph(0.5, "It calls the test subjects.", ["rite"], adds=3)], bar=False),
 v("toxic_mutant_zombie", "Mutant Zombie", "It Rises Again", "mutantmonsters:mutant_zombie", "miniboss", "toxic", ["slam", "field"],
   [ph(0.5, "The waste feeds it.", ["nova"], hazard=True)]),
 v("toxic_tank", "Hazmat Brute", "Subject Twelve", "majruszsdifficulty:tank", "miniboss", "toxic", ["slam", "field"],
   [ph(0.5, "Its suit splits.", ["nova"], hazard=True)]),
 v("breached_prowler", "Breached Prowler", "The Leak at the Core", G + "containment_prowler", "boss", "toxic", ["field", "barrage", "storm"],
   [ph(0.5, "The core spills over.", ["nova"], hazard=True, adds=3)], health=1.4),
 # ---- Ancient Keep ----
 v("keep_sentinel", "Deepslate Sentinel", "Warden of the Keep", G + "deepslate_sentinel", "miniboss", "sculk", ["slam", "lance"],
   [ph(0.5, "The sculk stirs.", ["field"], hazard=True, adds=2)]),
 v("keep_forsaken", "Forsaken", "What the Dark Kept", "alexscaves:forsaken", "miniboss", "sculk", ["nova", "barrage"],
   [ph(0.5, "It screams.", ["pull"], hazard=True)], bar=False),
 v("keep_wretch", "Wretch", "Blind, and Hunting", "skarrier_mobs:wretch", "miniboss", "sculk", ["nova", "pull"],
   [ph(0.5, "It has your scent.", ["field"], hazard=True)]),
 # ---- the wave-3 set mobs (docs/delve/MOBS.md): their own moves lead, a light kit on top, rarely ----
 v("keep_hollowmaw", "The Hollowmaw", "Glutton of the Keep", G + "hollowmaw", "miniboss", "sculk", ["field"],
   [ph(0.5, "It hungers.", ["barrage"], hazard=True, adds=2)], every=160),
 v("maze_arachne", "Arachne", "The Thread-Weaver", G + "arachne", "miniboss", "bronze", ["field"],
   [ph(0.5, "Her web catches fire.", ["barrage"], hazard=True)], every=160),
 v("tomb_crab", "Sarcophagus Crab", "Shell of a Dead King", G + "sarcophagus_crab", "miniboss", "curse", ["field"],
   [ph(0.5, "It heaves its lid.", ["barrage"], hazard=True)], every=160),
 v("copper_patina", "Patina Warden", "Copper That Weathers", G + "patina_warden", "miniboss", "forge", ["field"],
   [ph(0.5, "Its plates turn faster.", ["barrage"], hazard=True)], every=160),
 v("magnetic_array", "Observer Array", "The Works' Watch", G + "observer_array", "miniboss", "magnetic", ["field"],
   [ph(0.5, "An eye blows out.", ["barrage"], hazard=True)], every=160),
 v("toxic_fallout", "Fallout Incarnation", "The Waste Given Form", G + "fallout_incarnation", "miniboss", "toxic", ["field"],
   [ph(0.5, "Its core runs hot.", ["barrage"], hazard=True)], every=160),
 v("toxic_sump_wyrm", "Sump Wyrm", "What the Sump Fed", G + "sump_wyrm", "miniboss", "toxic", ["field"],
   [ph(0.5, "It rears higher.", ["barrage"], hazard=True)], every=160),
 v("frozen_sentinel", "Prison Sentinel", "The Gaol's Last Warden", G + "prison_sentinel", "miniboss", "frost", ["field"],
   [ph(0.5, "It rains ice.", ["barrage"], hazard=True)], every=160),
 v("draugr_ghastly_general", "Ghastly General", "Commander of the Barrow", G + "ghastly_general", "miniboss", "frost", ["field"],
   [ph(0.5, "He calls his guard.", ["barrage"], hazard=True)], every=160),
 v("keep_warden_old", "The Keep's Warden", "Blind, and Listening", "minecraft:warden", "boss", "sculk", ["nova", "field"],
   [ph(0.5, "The keep goes silent.", ["storm"], hazard=True)]),
 v("keep_warden", "Twisted Warden", "Echo of the Deep", "ydtwo:twisted_warden", "boss", "sculk", ["nova", "lance", "barrage"],
   [ph(0.6, "The keep goes silent.", ["storm"], hazard=True), ph(0.3, "It shrouds itself.", ward=True)], bar=False, hard=True),
 # ---- Labyrinth of Asterion ----
 v("maze_beheaded", "Beheaded Knight", "Who Lost the Maze's Duel", "legendary_monsters:beheaded_knight", "miniboss", "bronze", ["charge", "lance"],
   [ph(0.5, "It will not fall.", ["slam"], speed=0.15)]),
 v("maze_mutant_skeleton", "Mutant Skeleton", "Keeper of the Ossuary", "mutantmonsters:mutant_skeleton", "miniboss", "bronze", ["barrage", "charge"],
   [ph(0.5, "The niches rattle.", ["slam"], adds=2)]),
 v("maze_hercules", "Hercules Beetle", "Horned Champion of the Maze", G + "antarchy_hercules_beetle", "miniboss", "bronze", ["charge", "slam", "pull"],
   [ph(0.5, "Its wing cases beat the air.", ["storm"], hazard=True)], health=0.3, damage=0.6),
 v("maze_minoshroom", "Minoshroom", "The Lesser Bull", "twilightforest:minoshroom", "boss", "bronze", ["charge", "slam", "barrage"],
   [ph(0.5, "It lowers its horns.", ["nova"], hazard=True, speed=0.15)], bar=False),
 v("maze_minoshroomtaur", "Minoshroomtaur", "The Bull Reborn", "better_minoshroomtaur:better_minoshroomtaur", "boss", "bronze", ["charge", "slam", "nova"],
   [ph(0.5, "The maze closes in.", ["storm"], hazard=True)], bar=False),

 # ---- Sanctum (rosters only: the set's rooms are not built yet) ----
 v("soul_gladiator", "Soul Gladiator", "Champion of the Candles", G + "soul_gladiator", "boss", "soul", ["nova", "barrage", "lance"],
   [ph(0.66, "Souls pour from the walls.", ["field"], hazard=True, adds=3), ph(0.33, "The candles ward it.", ["storm"], ward=True, every=60)]),
 v("sanctum_spiritcaller", "Spiritcaller", "Voice of the Sanctum", "illageandspillage:spiritcaller", "boss", "soul", ["pull", "field", "rite"],
   [ph(0.5, "The dead answer.", ["storm"], hazard=True)], bar=False),
 v("soul_executioner", "Soul Executioner", "Headsman of the Candles", G + "soul_executioner", "miniboss", "soul", ["charge", "pull", "field"],
   [ph(0.5, "The candles gutter.", ["rite"], hazard=True, adds=2)]),
 v("soul_abomination", "Withered Abomination", "Kept in the Slate", "legendary_monsters:withered_abomination", "miniboss", "soul", ["charge", "slam"],
   [ph(0.5, "The souls feed it.", ["field"], hazard=True)]),
 v("soul_skeletosaurus", "Skeletosaurus", "Bones of the Old Beast", "legendary_monsters:skeletosaurus", "miniboss", "soul", ["charge", "slam"],
   [ph(0.5, "Soul fire fills its ribs.", ["field"], hazard=True)]),
 v("draugr_overlord", "Draugr Overlord", "Lord of the Barrow", G + "mb_draugr_overlord", "miniboss", "frost", ["slam", "charge"],
   [ph(0.5, "Rubble rains from the vault.", ["field"], hazard=True)], bar=False),
 v("dwemer_automaton", "Automaton", "Bronze Warden of the Ruin", G + "myth_automaton", "miniboss", "forge", ["slam", "nova", "field"],
   [ph(0.5, "Steam vents from its joints.", ["barrage"], hazard=True)], health=2.0),
 # ---- Promotions ----
 v("keep_custodian", "Custodian", "Statue of the Deep City", "more_critters:custodian", "miniboss", "sculk", ["lance", "nova"],
   [ph(0.5, "Its shell opens wide.", ["barrage"], hazard=True)], health=1.3),
 v("keep_brave", "Brave Duelist", "Last Blade of the Keep", G + "brave", "miniboss", "sculk", ["charge", "lance"],
   [ph(0.5, "It will not yield.", ["slam"], speed=0.15)], health=3.5),
 v("keep_watcher", "Watcher Prime", "Eyes in the Dark", "alexscaves:watcher", "miniboss", "sculk", ["pull", "field"],
   [ph(0.5, "The dark looks back.", ["nova"], hazard=True)], health=4.0),
 v("maze_executioner", "Immortal Executioner", "Headsman of the Legion", "eeeabsmobs:immortal_executioner", "miniboss", "bronze", ["charge", "field"],
   [ph(0.5, "The legion answers.", ["barrage"], adds=2)], health=1.6, bar=False),
 v("maze_shaman", "Immortal Shaman", "Voice of the Legion", "eeeabsmobs:immortal_shaman", "miniboss", "bronze", ["rite", "barrage"],
   [ph(0.5, "The dead rise in the niches.", ["field"], adds=3)], health=2.4),
 v("maze_centipede", "Cave Centipede", "Coiled in the Walls", "alexsmobs:centipede_head", "miniboss", "bronze", ["charge", "slam"],
   [ph(0.5, "It wraps the hall.", ["field"], hazard=True, speed=0.15)], health=5.0),
 v("toxic_viruleon", "Viruleon Alpha", "First of the Strain", "skarrier_mobs:viruleon", "miniboss", "toxic", ["charge", "field"],
   [ph(0.5, "Its claws drip.", ["nova"], hazard=True)], health=1.8),
 v("magnetic_boundroid", "Boundroid Overseer", "Winch of the Works", "alexscaves:boundroid", "miniboss", "magnetic", ["slam", "pull"],
   [ph(0.5, "The cable sings.", ["storm"], hazard=True)], health=3.0),
 v("tomb_guster", "Guster Vortex", "The Breath of the Dunes", "alexsmobs:guster", "miniboss", "curse", ["pull", "barrage"],
   [ph(0.5, "The sand rises.", ["storm"], hazard=True)], health=5.0),
 v("tomb_manticore", "Manticore", "Quill of the Sealed Sky", G + "antarchy_manticore", "miniboss", "curse", ["barrage", "charge"],
   [ph(0.5, "It takes to the air.", ["lance"], hazard=True)], health=3.0),
 v("forge_ripper", "Relic Ripper", "Saw of the Coreforge", "eeeabsmobs:relic_ripper", "miniboss", "forge", ["charge", "lance"],
   [ph(0.5, "Its saws spin up.", ["storm"], hazard=True)], health=2.5),
 v("forge_boiler", "The Boiler", "Plated Flame of the Works", G + "sm_armoredblaze", "miniboss", "forge", ["barrage", "field"],
   [ph(0.5, "Its plates glow.", ["nova"], hazard=True)], health=4.0),
 v("forge_factory", "Factory Overseer", "The Line Never Stops", "illageandspillage:factory", "miniboss", "forge", ["rite", "field"],
   [ph(0.5, "The line runs faster.", ["barrage"], adds=3)], health=6.0),
 v("frozen_royal", "Royal Draugr Captain", "Shield of the Cells", "cataclysm:royal_draugr", "miniboss", "frost", ["charge", "slam"],
   [ph(0.5, "The captain calls the watch.", ["field"], adds=2)], health=5.0),
 v("frozen_icy_enderman", "Icy Stalker", "What Walks Between Cells", G + "sm_icyenderman", "miniboss", "frost", ["lance", "pull"],
   [ph(0.5, "The cold thickens.", ["field"], hazard=True)], health=4.0),
 v("frozen_winter_wolf", "Winter Wolf Alpha", "Hunter of the Glacier", "twilightforest:winter_wolf", "miniboss", "frost", ["charge", "barrage"],
   [ph(0.5, "The pack howls.", ["nova"], adds=2)], health=5.0),
 v("stone_ballista", "Ballista Golem", "Siege of the Maze", "dungeonnowloading:ballista_golem", "miniboss", "stone", ["barrage", "slam"],
   [ph(0.5, "It reloads with fire.", ["lance"], hazard=True)], health=2.0),
 v("stone_carrier", "Spawner Carrier", "The Walking Nest", "dungeonnowloading:spawner_carrier", "miniboss", "stone", ["slam", "rite"],
   [ph(0.5, "The cage burns hotter.", ["field"], adds=3)], health=2.5),
 v("stone_carniflore", "Carniflore Bloom", "Root of the Overgrowth", "skarrier_mobs:carniflore", "miniboss", "stone", ["pull", "field"],
   [ph(0.5, "It flowers.", ["nova"], hazard=True)], health=3.5),
 v("soul_mutant_wither", "Mutant Wither Skeleton", "Bones of the Furnace", "mutantmore:mutant_wither_skeleton", "miniboss", "soul", ["charge", "slam"],
   [ph(0.5, "Soul fire runs in its bones.", ["field"], hazard=True)]),
 v("soul_wither_knight", "Wither Knight Captain", "Shield of the Catacombs", "bygonenether:wither_skeleton_knight", "miniboss", "soul", ["charge", "lance"],
   [ph(0.5, "The catacombs stir.", ["field"], adds=2)], health=3.0),
 v("soul_corpor", "Corpor Hulk", "The Heaped Dead", "bygonenether:corpor", "miniboss", "soul", ["slam", "charge"],
   [ph(0.5, "It sheds souls.", ["nova"], adds=2)], health=3.0),
 v("soul_mutant_skeleton", "Mutant Soul Skeleton", "The Ribcage of Candles", G + "mutant_soul_skeleton", "miniboss", "soul", ["barrage", "pull"],
   [ph(0.5, "Its ribs burn blue.", ["field"], hazard=True)]),
 v("soul_mutant_knight", "Mutant Soul Knight", "Iron Over Ash", G + "mutant_soul_knight", "miniboss", "soul", ["charge", "slam"],
   [ph(0.5, "Its blade takes fire.", ["nova"], hazard=True)]),
 v("draugr_infernal", "Infernal Draugr", "Fire Under the Barrow", G + "mb_infernal_draugr", "miniboss", "frost", ["barrage", "rite"],
   [ph(0.5, "Atronachs answer.", ["field"], adds=2)], health=2.5),
 v("draugr_scourge", "Draugr Scourge Lord", "Ice of the Barrow", G + "mb_draugr_scourge", "miniboss", "frost", ["lance", "barrage"],
   [ph(0.5, "The barrow freezes over.", ["storm"], hazard=True)], health=3.5),
 v("dwemer_guardian", "Spider Guardian", "Keeper of the Brass Halls", G + "mb_dwarven_spider_guardian", "miniboss", "forge", ["charge", "slam"],
   [ph(0.5, "Its legs lock and steam.", ["field"], hazard=True)], health=3.0),
 # ---- Dwemer constructs (our own mobs with their own fights: docs/delve/SETS.md); a light kit on top, rarely ----
 v("dwemer_sphere_prime", "Sphere Prime", "Shield of the Ruin", G + "sphere_prime", "miniboss", "forge", ["field"],
   [ph(0.5, "Its core runs hot.", ["barrage"], hazard=True)], every=160),
 v("dwemer_spider_queen", "Spider Queen", "Mother of the Works", G + "spider_queen", "miniboss", "forge", ["field"],
   [ph(0.5, "The forge on her back roars.", ["barrage"], hazard=True)], every=160),
 v("dwemer_steam_ballista", "Steam Ballista", "Gun of the Gallery", G + "steam_ballista", "miniboss", "forge", ["field"],
   [ph(0.5, "Its boiler screams.", ["barrage"], hazard=True)], every=160),
 v("dwemer_arbiter", "Arbiter", "Judge of the Brass Halls", G + "arbiter", "miniboss", "forge", ["field"],
   [ph(0.5, "Steam pours from its grille.", ["barrage"], hazard=True)], every=160),
 # ---- 2026-11-13: one more type of our own for every set (docs/delve/ENCOUNTERS.md, "Variant types") ----
 v("rime_executioner", "Rimeclad Executioner", "Headsman of the Cells", G + "rime_executioner", "miniboss", "frost", ["charge", "lance", "field"],
   [ph(0.5, "Its axe grows a rime edge.", ["nova"], hazard=True, speed=0.1)]),
 v("gilded_gladiator", "Gilded Gladiator", "Favoured of the Pharaoh", G + "gilded_gladiator", "miniboss", "curse", ["charge", "barrage", "lance"],
   [ph(0.6, "Gold dust fills the air.", ["field"], hazard=True), ph(0.3, "It raises its shield to the sun.", ward=True)]),
 v("verdigris_prowler", "Verdigris Prowler", "Rusted in the Lower Shafts", G + "verdigris_prowler", "miniboss", "forge", ["lance", "slam", "field"],
   [ph(0.5, "Green steam bursts from its seams.", ["barrage"], hazard=True, adds=2)], health=1.2),
 v("mossbound_aptrgangr", "Moss-Bound Aptrgangr", "Sleeper in the Walls", G + "mossbound_aptrgangr", "miniboss", "stone", ["slam", "pull", "field"],
   [ph(0.5, "The walls let go of it.", ["charge"], hazard=True, speed=0.15)]),
 v("lodestone_gladiator", "Lodestone Gladiator", "Champion of the Pull", G + "lodestone_gladiator", "miniboss", "magnetic", ["pull", "charge", "slam"],
   [ph(0.6, "Iron flies to its shield.", ["barrage"], ward=True), ph(0.3, "The field turns on you.", ["storm"], hazard=True, every=60)]),
 v("blighted_executioner", "Blighted Executioner", "Headsman of the Quarantine", G + "blighted_executioner", "miniboss", "toxic", ["charge", "field", "pull"],
   [ph(0.5, "Its plates leak.", ["barrage"], hazard=True, adds=2)]),
 v("sculkbound_gladiator", "Sculk-Bound Gladiator", "Champion of the Silent Keep", G + "sculkbound_gladiator", "miniboss", "sculk", ["charge", "nova", "lance"],
   [ph(0.5, "The sculk hums with it.", ["field"], hazard=True, adds=2)]),
 v("brazen_prowler", "Brazen Prowler", "Engine of the Maze", G + "brazen_prowler", "miniboss", "bronze", ["charge", "barrage", "slam"],
   [ph(0.6, "Fire spills from its vents.", ["field"], hazard=True), ph(0.3, "It locks its plates.", ["nova"], ward=True, every=60)]),
 v("barrow_aptrgangr", "Barrow Aptrgangr", "Oath-Sworn of the Barrow", G + "barrow_aptrgangr", "miniboss", "frost", ["slam", "charge"],
   [ph(0.5, "It calls its oath-kin.", ["field"], adds=2)]),
 v("barrow_king", "Barrow-King Aptrgangr", "First of the Barrow", G + "barrow_aptrgangr", "boss", "frost", ["slam", "lance", "barrage"],
   [ph(0.6, "The barrow wakes around it.", ["field"], hazard=True, adds=2), ph(0.3, "Frost seals its wounds.", ["storm"], ward=True, every=60)], health=1.2),
 v("dwemer_brass_prowler", "Brass Prowler", "Engine of the Deep Halls", G + "brass_prowler", "miniboss", "forge", ["lance", "barrage", "slam"],
   [ph(0.5, "Its boilers scream.", ["field"], hazard=True)]),
 v("dwemer_prime_prowler", "Brass Prowler Prime", "Heart of the Deep Halls", G + "brass_prowler", "boss", "forge", ["lance", "barrage", "slam", "nova"],
   [ph(0.6, "The halls' pipes open.", ["field"], hazard=True, adds=2), ph(0.3, "Its plates lock shut.", ["storm"], ward=True, every=60)], health=1.2),
 # ---- the Draugr Barrow's own (the Draugr wave); a light kit on top, rarely ----
 v("draugr_jarl", "Draugr Jarl", "King Under the Cairn", G + "draugr_jarl", "miniboss", "frost", ["field"],
   [ph(0.5, "His horn sounds through the barrow.", ["barrage"], hazard=True)], every=160),
 v("draugr_wraith_lord", "Wraith Lord", "Mist in the Walls", G + "wraith_lord", "miniboss", "frost", ["field"],
   [ph(0.5, "Frost creeps over every wall.", ["barrage"], hazard=True)], every=160),
 v("draugr_frost_volva", "Frost V\u00f6lva", "Seeress of the Barrow", G + "frost_volva", "miniboss", "frost", ["field"],
   [ph(0.5, "The runes on the floor wake.", ["barrage"], hazard=True)], every=160),
 v("draugr_skull_herald", "Skull Herald", "Champion of the Dead", G + "skull_herald", "miniboss", "frost", ["field"],
   [ph(0.5, "Its head looks on from above.", ["barrage"], hazard=True)], every=160),
]

# ---- The Dungeon Guardian: Zaevorath's clone, coloured and armed by the set it guards (GuardianProfile). A headliner: it takes the last
#      boss's place only on the Esoteric orb or at Pact 5+ (docs/proposals/DELVE_BOSS_LADDER.md). No moves of ours: it keeps Zaevorath's kit.
# Each set's Keeper fights its own way on top of Zaevorath's kit (its pools and weights are GuardianProfile's): its own telegraphed moves in the
# set's element, its own phase events (the set's own mobs as adds, wardstones, the room's hazard, the storm), its own pace.
# set: (element, where, moves, every, phases)
GUARDIAN_SETS = {
    "toxic": ("toxic", "The Toxic Caves", ["field", "barrage"], 120,
              [ph(0.66, "The air turns to acid.", hazard=True), ph(0.33, "The sump gives up its dead.", adds=3)]),
    "frozen": ("frost", "The Frozen Prison", ["nova", "lance"], 110,
               [ph(0.6, "The cold closes in.", ["storm"]), ph(0.3, "Ice seals it in.", ward=True)]),
    "tomb": ("curse", "The Cursed Tomb", ["pull", "field"], 120,
             [ph(0.5, "It calls the entombed.", ["rite"], adds=2), ph(0.25, "The sand runs.", hazard=True)]),
    "copper": ("forge", "The Copper Works", ["lance", "storm"], 130,
               [ph(0.5, "The rods ring.", ward=True), ph(0.25, "Everything arcs.", ["barrage"], every=90)]),
    "stone_labyrinth": ("stone", "The Stone Labyrinth", ["slam", "nova"], 100,
                        [ph(0.5, "The walls come down.", hazard=True), ph(0.25, "It roots itself.", ["pull"], ward=True)]),
    "magnetic": ("magnetic", "The Magnetic Caves", ["pull", "lance"], 100,
                 [ph(0.5, "The field turns.", ["storm"]), ph(0.25, "Iron flies.", ["barrage"], every=80)]),
    "archaion": ("sculk", "The Ancient Keep", ["nova", "field"], 120,
                 [ph(0.5, "It listens.", ["rite"]), ph(0.25, "The keep goes dark.", hazard=True)]),
    "asterion": ("bronze", "The Labyrinth of Asterion", ["slam", "barrage"], 90,
                 [ph(0.5, "The maze sends its champions.", adds=3), ph(0.25, "Greek fire runs the floor.", hazard=True)]),
    "draugr": ("frost", "The Draugr Barrow", ["lance", "nova"], 110,
               [ph(0.66, "The barrow wakes.", adds=3), ph(0.33, "Rime grows over it.", ward=True)]),
    "dwemer": ("forge", "The Dwemer Ruin", ["barrage", "storm"], 120,
               [ph(0.5, "The ruin's machines answer.", adds=2), ph(0.25, "Steam fills the hall.", hazard=True)]),
    "sanctum": ("soul", "The Soul Sanctum", ["rite", "pull", "field"], 110,
                [ph(0.5, "The candles gutter.", adds=3), ph(0.25, "Souls storm the hall.", ["storm"])]),
}
GUARDIANS = [v("guardian_" + sid, "Keeper of the " + where[4:], "Dungeon Guardian", G + "dungeon_guardian", "boss", el, moves, phases,
               every=every, bar=False, headliner=True)
             for sid, (el, where, moves, every, phases) in GUARDIAN_SETS.items()]
variants += GUARDIANS
# Confluct, the lab's fox (Zaevorath's arena port, 0.27x): a Toxic miniboss with its own moves only.
variants.append(v("lab_confluct", "Confluct", "The Statue's Fox", G + "confluct", "miniboss", "toxic", [], []))

def sq(name, say, slots, rooms=(), elite=False):
    o = {"name": name, "say": say, "slots": [{"role": r, "min": a, "max": b} for r, a, b in slots]}
    if rooms: o["rooms"] = list(rooms)
    if elite: o["elite"] = True
    return o

def common(names):
    """The squad shapes every set uses, under its own names."""
    n = names
    return [
        sq(n[0], "A shieldwall: break the defender to reach the shooters.", [("defender", 1, 1), ("ranged", 2, 3), ("melee", 0, 1)], ["MEDIUM", "LARGE"]),
        sq(n[1], "A summoner and its guard: reach the summoner.", [("summoner", 1, 1), ("melee", 2, 3)], ["MEDIUM", "LARGE"]),
        sq(n[2], "They come from both sides.", [("skirmisher", 2, 3), ("ranged", 1, 2)], ["LARGE", "VERTICAL"]),
        sq(n[3], "A mender keeps them standing: kill it first.", [("support", 1, 1), ("melee", 2, 2), ("brute", 0, 1)]),
        sq(n[4], "Snares and a brute: keep moving.", [("disruptor", 1, 2), ("brute", 1, 1), ("ranged", 0, 1)], ["MEDIUM", "LARGE"]),
        sq(n[5], "", [("melee", 2, 4)], ["SMALL"]),
        sq(n[6], "Shooters up high, a guard below.", [("ranged", 2, 3), ("defender", 1, 1)], ["VERTICAL"]),
        sq(n[7], "A champion with its guard: the defender and mender first.", [("defender", 1, 1), ("support", 1, 1), ("melee", 1, 2)], elite=True),
    ]

def more(names):
    """Six more shapes (2026-11-13: the owner asked for more squad shapes), under each set's names. A shape whose role a set cannot fill is skipped."""
    n = names
    return [
        sq(n[0], "Two brutes lead: split them up.", [("brute", 2, 2), ("melee", 1, 2)], ["MEDIUM", "LARGE"]),
        sq(n[1], "Look up.", [("flyer", 2, 3), ("ranged", 1, 1)], ["LARGE", "VERTICAL"]),
        sq(n[2], "Two callers behind a guard: get past it.", [("summoner", 2, 2), ("defender", 1, 1)], ["LARGE"]),
        sq(n[3], "They snare, then pounce.", [("disruptor", 1, 1), ("skirmisher", 2, 3)], ["MEDIUM", "LARGE"]),
        sq(n[4], "A whole warband: thin it from the back.", [("melee", 2, 3), ("ranged", 1, 2), ("support", 1, 1)], ["LARGE"]),
        sq(n[5], "Fast ones, all at once.", [("skirmisher", 3, 4)], ["SMALL", "MEDIUM"]),
    ]

MORE = {
 "frozen": ["Rime Brutes", "Hoarfrost Wings", "Gaolers' Call", "Frostbite Hunt", "Cellblock Riot", "Breakout"],
 "tomb": ["Tomb Breakers", "Carrion Wings", "Twin Embalmers", "Scarab Hunt", "Necropolis Host", "Jackal Rush"],
 "copper": ["Hammer Crew", "Gyre Flight", "Twin Foremen", "Sparkline Hunt", "Shift Change", "Rivet Rush"],
 "stone_labyrinth": ["Wall Breakers", "Vault Bats", "Twin Shamans", "Moss Hunt", "Labyrinth Host", "Goblin Rush"],
 "magnetic": ["Ironclads", "Drone Swarm", "Twin Coils", "Lodestone Hunt", "Ferrous Host", "Shard Rush"],
 "toxic": ["Mutant Brutes", "Spore Wings", "Twin Breeders", "Gas Hunt", "Outbreak", "Roach Flood"],
 "archaion": ["Deepslate Brutes", "Shrieker Wings", "Twin Zealots", "Echo Hunt", "Keep Garrison", "Wight Rush"],
 "asterion": ["Bull Breakers", "Harpy Wings", "Twin Acolytes", "Labyrinth Hunt", "Hoplite Host", "Satyr Rush"],
 "draugr": ["Barrow Brutes", "Raven Wings", "Twin Seers", "Wolf Hunt", "Cairn Host", "Ghoul Rush"],
 "dwemer": ["Piston Crew", "Gyro Flight", "Twin Forges", "Spider Hunt", "Hall Host", "Spider Rush"],
 "sanctum": ["Bone Brutes", "Wisp Wings", "Twin Candles", "Soul Hunt", "Vigil Host", "Ember Rush"],
}

# Minibosses meet the bar (2026-11-13): no family of the set, a learnable signature, presence;
# pack mobs that are a set's families were demoted to its elites (themes.json); their v() lines stay for re-use.
rosters = {
 "frozen": {"element": "frost", "minibosses": ["rime_executioner", "frozen_mutant", "frozen_sentinel"], "guardians": ["rime_executioner", "frozen_mutant", "frozen_sentinel"],
            "bosses": ["frost_sentinel", "rime_yeti", "frostbitten_colossus"], "nemeses": ["frostbitten_warden", "rime_yeti"],
            "squads": common(["Ice Wall", "Cell Keeper", "Wolf Pack", "Frost-Mended", "Cold Snare", "Prisoners", "Watch Tower", "Warden's Guard"])},
 "tomb": {"element": "curse", "minibosses": ["tomb_crab", "mummified_aptrgangr", "tomb_gladiator", "tomb_wadjet", "tomb_trawler", "tomb_emperor_scorpion"], "guardians": ["tomb_crab", "mummified_aptrgangr", "tomb_gladiator", "tomb_wadjet"],
          "bosses": ["dune_sentinel_tomb", "cursed_pharaoh", "sirok_tomb"], "nemeses": ["sand_husk"],
          "squads": common(["Shield Bearers", "Embalmer's Rite", "Raptor Hunt", "Linen-Mended", "Curse Snare", "Grave Robbers", "Gallery Archers", "Pharaoh's Guard"])},
 "copper": {"element": "forge", "minibosses": ["copper_patina", "forge_prowler", "forge_wrought"], "guardians": ["copper_patina", "forge_prowler", "forge_wrought"],
            "bosses": ["forge_annihilator", "guardian_copper"], "nemeses": ["forge_earthshaker"],
            "squads": common(["Iron Line", "Shaman's Circle", "Flank Crew", "Repair Crew", "Spark Trap", "Work Gang", "Catwalk Guns", "Foreman's Guard"])},
 "stone_labyrinth": {"element": "stone", "minibosses": ["mossbound_aptrgangr", "petrified_gladiator", "labyrinth_garhold", "stone_jungle_zombie"], "guardians": ["mossbound_aptrgangr", "petrified_gladiator", "labyrinth_garhold"],
                     "bosses": ["ancient_guardian_stone", "unbreakable_stone", "ouros_hard"], "nemeses": ["overgrown_colossus"],
                     "squads": common(["Goblin Line", "Carrier Swarm", "Kobold Raid", "Mended Dead", "Chain Snare", "Hollow Pack", "Ballista Nest", "Goblin Knight's Guard"])},
 "magnetic": {"element": "magnetic", "minibosses": ["magnetic_array", "lodestone_gladiator", "tesla_executioner", "cave_magnetron", "magnetic_amethyst_crab"], "guardians": ["magnetic_array", "lodestone_gladiator", "cave_magnetron", "tesla_executioner"],
              "bosses": ["polarized_prowler"], "nemeses": ["lodestone_golem"],
              "squads": common(["Slime Wall", "Coil Caller", "Drone Sweep", "Field-Mended", "Polar Snare", "Ferrous Swarm", "Teletor Perch", "Pole Guard"])},
 "toxic": {"element": "toxic", "minibosses": ["toxic_fallout", "toxic_sump_wyrm", "blighted_executioner", "containment_prowler", "cave_brainiac", "toxic_mutant_zombie", "lab_confluct"], "guardians": ["toxic_fallout", "toxic_sump_wyrm", "blighted_executioner", "containment_prowler", "cave_brainiac", "lab_confluct"],
           "bosses": ["irradiated_creeper", "guardian_toxic"], "nemeses": ["breached_prowler", "irradiated_creeper"],
           "squads": common(["Hazmat Line", "Breeder", "Roach Rush", "Gene-Mended", "Gas Snare", "Swarm", "Raycat Ledge", "Containment Guard"])},
 "archaion": {"element": "sculk", "minibosses": ["keep_hollowmaw", "sculkbound_gladiator", "keep_sentinel", "keep_forsaken", "keep_wretch"], "guardians": ["keep_hollowmaw", "sculkbound_gladiator", "keep_sentinel"], "bosses": [],
              "nemeses": ["keep_warden_old", "keep_warden"],
              "squads": common(["Guard Line", "Zealot's Chant", "Brave Raid", "Haunted Host", "Watcher's Snare", "Slated Pack", "Wight Gallery", "Sentinel's Guard"])},
 "asterion": {"element": "bronze", "minibosses": ["maze_arachne", "brazen_prowler", "maze_beheaded", "maze_mutant_skeleton", "maze_hercules"], "guardians": ["maze_arachne", "brazen_prowler", "maze_beheaded"], "bosses": [],
              "nemeses": ["maze_minoshroom", "maze_minoshroomtaur"],
              "squads": common(["Goblin Line", "Acolyte's Rite", "Revenant Raid", "Shaman's Host", "Chain Snare", "Ghoul Pack", "Archer Lofts", "Knight's Guard"])},
 "draugr": {"element": "frost", "minibosses": ["barrow_aptrgangr", "draugr_overlord", "draugr_jarl", "draugr_wraith_lord", "draugr_frost_volva", "draugr_skull_herald", "draugr_ghastly_general"], "guardians": ["barrow_aptrgangr", "draugr_overlord"], "bosses": ["guardian_draugr"], "nemeses": ["barrow_king"],
            "squads": common(["Shield Line", "Barrow Rite", "Hunting Pack", "Mended Dead", "Frost Snare", "Barrow Guard", "Crypt Archers", "Overlord's Guard"])},
 "dwemer": {"element": "forge", "minibosses": ["dwemer_brass_prowler", "dwemer_sphere_prime", "dwemer_spider_queen", "dwemer_steam_ballista", "dwemer_arbiter"], "guardians": ["dwemer_brass_prowler", "dwemer_sphere_prime"], "bosses": ["guardian_dwemer"], "nemeses": ["dwemer_prime_prowler"],
            "squads": common(["Brass Line", "Forge Rite", "Spider Swarm", "Tinker Crew", "Steam Snare", "Worker Gang", "Gallery Guns", "Automaton's Guard"])},
 "sanctum": {"element": "soul", "minibosses": ["soul_executioner", "soul_abomination", "soul_skeletosaurus", "soul_mutant_wither", "soul_mutant_skeleton", "soul_mutant_knight"], "guardians": ["soul_executioner"], "bosses": ["soul_gladiator", "sanctum_spiritcaller", "guardian_sanctum"],
             "nemeses": ["sanctum_spiritcaller"],
             "squads": common(["Bone Wall", "Spiritcaller's Rite", "Wraith Raid", "Candle-Mended", "Soul Snare", "Ember Pack", "Reliquary Lofts", "Vigil Guard"])},
}

def fm(id, prefix, moves, phase, health=1.0, damage=1.0, speed=1.0, armor=0, every=1.0):
    o = {"id": id, "prefix": prefix, "moves": list(moves), "phase": phase}
    if health != 1.0: o["health"] = health
    if damage != 1.0: o["damage"] = damage
    if speed != 1.0: o["speed"] = speed
    if armor: o["armor"] = armor
    if every != 1.0: o["every"] = every
    return o

def forms4(el, bulwark, frenzy, caller, storm):
    """Every element's four forms (docs/delve/ENCOUNTERS.md, "Forms"): the same four shapes of fight under the set's own words.
    bulwark: tougher and slower, a ward at half; frenzy: frailer, faster, hits harder, acts sooner; caller: calls aid twice and learns the rite;
    storm: learns the storm and the barrage, bad ground from two thirds. Each is (prefix, the phase line)."""
    return [
        fm(el + "_bulwark", bulwark[0], ["slam"], ph(0.5, bulwark[1], ward=True), health=1.35, damage=0.9, speed=0.88, armor=6),
        fm(el + "_frenzy", frenzy[0], ["charge"], ph(0.4, frenzy[1], speed=0.15), health=0.85, damage=1.2, speed=1.15, every=0.75),
        fm(el + "_caller", caller[0], ["rite"], ph(0.66, caller[1], adds=2), health=1.1),
        fm(el + "_storm", storm[0], ["storm", "barrage"], ph(0.66, storm[1], hazard=True), health=1.05, every=0.9),
    ]

for _k, _n in MORE.items(): rosters[_k]["squads"] += more(_n)

# A miniboss, guardian or optional boss takes one of its element's forms (the last boss never): its name gets the prefix, its kit the moves and phase.
forms = {
 "frost": forms4("frost", ("Glacial", "Ice locks over its hide."), ("Ravening", "The cold drives it mad."), ("Wight-Calling", "It calls the frozen dead."), ("Hailborn", "Hail fills the room.")),
 "curse": forms4("curse", ("Gilded", "Its seals flare gold."), ("Scarab-Mad", "Scarabs pour from its wounds."), ("Grave-Calling", "The buried answer."), ("Sandstorm", "The sand rises.")),
 "forge": forms4("forge", ("Riveted", "Its plates bolt shut."), ("Overdriven", "Its engine redlines."), ("Foreman", "It calls the line."), ("Sparkstorm", "Sparks rain from the vents.")),
 "stone": forms4("stone", ("Granite", "Stone grows over it."), ("Shattering", "It cracks, and quickens."), ("Moss-Calling", "The walls give up their dead."), ("Rockfall", "The ceiling gives.")),
 "magnetic": forms4("magnetic", ("Plated", "Iron sheathes it."), ("Overcharged", "It crackles and quickens."), ("Coil-Calling", "The coils answer it."), ("Polestorm", "The poles break loose.")),
 "toxic": forms4("toxic", ("Lead-Lined", "Its shielding seals."), ("Mutagenic", "It mutates, and quickens."), ("Hive-Calling", "The vats burst open."), ("Fallout", "Fallout fills the air.")),
 "sculk": forms4("sculk", ("Slate-Bound", "Deepslate closes over it."), ("Shrieking", "It shrieks, and quickens."), ("Echo-Calling", "Echoes take shape."), ("Deepdark", "The dark itself strikes.")),
 "bronze": forms4("bronze", ("Bronze-Clad", "It raises its bronze."), ("Bloodmad", "Blood drives it on."), ("Legion-Calling", "The legion marches in."), ("Greek-Fire", "Fire runs over the floor.")),
 "soul": forms4("soul", ("Ash-Clad", "Ash hardens over it."), ("Soul-Starved", "It hungers, and quickens."), ("Candle-Calling", "The candles call the dead."), ("Soulstorm", "Souls storm the room.")),
}

out = {
 "_comment": "Who a delve set's big fights are with (docs/delve/ENCOUNTERS.md). elements: how a set's attacks look, sound and bite (particles by id, or dust:#rrggbb[:size]; a missing mod falls back to vanilla). variants: a boss or miniboss, its entity (a variant type of ours, its own id and skin: memory/delve/VariantTypes, or a pack mob as it is), tier (miniboss, boss), hard (only in a hard run: a tier 4 boss; never a tier 5 one), element, moves (nova, lance, barrage, slam, field, pull, rite, storm, charge), every (ticks between moves), phases (at: health share; say; moves learned; every; adds; ward: wardstones; hazard: the room's bad ground; speed), health/damage/speed multipliers, bar (false when the mob shows its own). rosters: per set, the variants for its miniboss arenas, guardian rooms, boss room and optional boss, its element, and its squads (name, what is said, rooms: SMALL MEDIUM LARGE VERTICAL, slots of a role min-max, elite: for an elite room). A variant whose entity is not installed is skipped.",
 "elements": elements, "variants": variants, "forms": forms, "rosters": rosters}
with open(sys.argv[1] if len(sys.argv) > 1 else "src/main/resources/data/groidcinematics/memory/delve/encounters.json", "w", encoding="utf-8", newline="\n") as f:
    json.dump(out, f, indent=2, ensure_ascii=False)
    f.write("\n")
