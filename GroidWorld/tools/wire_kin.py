"""Puts the Delve's wave-3 set mobs (docs/delve/MOBS.md, memory/delve/kin) into their sets: families and elites in themes.json, names in the
lang. Minibosses go in tools/make_encounters.py (a v() line and the set's roster). Idempotent: run after adding a set's mobs.

    python3 tools/wire_kin.py
"""
import json
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
THEMES = os.path.join(ROOT, 'src/main/resources/data/groidcinematics/memory/delve/themes.json')
LANG = os.path.join(ROOT, 'src/main/resources/assets/groidcinematics/lang/en_us.json')
G = 'groidcinematics:'

# set: [(id, role, cost, min floor, weight, elite?)]
FAMILIES = {
    'archaion': [('shriekwing', 'flyer', 3, 0, 6, False), ('resonant_custodian', 'defender', 5, 1, 4, True),
                 ('echo_reliquary', 'summoner', 5, 1, 3, False), ('banshaa', 'flyer', 4, 0, 5, False)],
    'asterion': [('aspis_twin_shield', 'defender', 5, 1, 4, True), ('stymphalian_harpy', 'flyer', 4, 0, 5, False), ('bronze_cicada', 'support', 3, 0, 4, False),
                 ('maze_scorpion', 'skirmisher', 3, 0, 6, False)],
    'dwemer': [('arc_spider', 'disruptor', 3, 0, 7, False), ('coffer_mimic', 'skirmisher', 3, 0, 3, False), ('dwarven_bellows', 'support', 3, 0, 5, False),
               ('crucible_guardian', 'brute', 6, 1, 4, True), ('pressure_junction', 'ranged', 4, 1, 3, False), ('magma_watcher', 'ranged', 4, 1, 3, False)],
    'toxic': [('fallout_fly', 'flyer', 2, 0, 7, False), ('sulfur_shellback', 'support', 4, 1, 5, False), ('nuclear_slime', 'melee', 4, 0, 7, False),
              ('hazmat_trooper', 'ranged', 3, 0, 8, False), ('blistered_brute', 'brute', 6, 1, 4, True)],
    'copper': [('coppersmith', 'support', 3, 0, 5, False), ('coil_wisp', 'flyer', 2, 0, 7, False), ('verdigris_mite', 'skirmisher', 3, 0, 5, False),
               ('rod_sentry', 'ranged', 4, 1, 4, False), ('copper_reanimate', 'brute', 6, 1, 4, True)],
    'magnetic': [('degausser', 'support', 3, 0, 5, False), ('repulsor', 'disruptor', 4, 0, 5, True), ('lodestone_shulker', 'ranged', 4, 0, 5, False),
                 ('ferrous_hound', 'skirmisher', 2, 0, 8, False), ('shock_cube', 'disruptor', 3, 0, 5, False)],
    'frozen': [('shackled', 'melee', 3, 0, 6, False), ('frost_seer', 'ranged', 4, 0, 5, False), ('snowflake_spider', 'skirmisher', 3, 0, 6, False)],
    'tomb': [('sarcophagus_bearer', 'defender', 4, 0, 6, False)],
}

NAMES = {
    'shriekwing': 'Shriekwing', 'resonant_custodian': 'Resonant Custodian', 'echo_reliquary': 'Echo Reliquary',
    'hollowmaw': 'The Hollowmaw',
    'aspis_twin_shield': 'Aspis Twin-Shield', 'stymphalian_harpy': 'Stymphalian Harpy', 'bronze_cicada': 'Bronze Cicada', 'maze_scorpion': 'Maze Scorpion',
    'arachne': 'Arachne, the Thread-Weaver',
    'arc_spider': 'Arc Spider', 'coffer_mimic': 'Coffer Mimic', 'dwarven_bellows': 'Dwarven Bellows', 'crucible_guardian': 'Crucible Guardian',
    'pressure_junction': 'Pressure Junction',
    'fallout_fly': 'Fallout Fly', 'patina_warden': 'Patina Warden', 'degausser': 'Degausser', 'repulsor': 'Repulsor', 'lodestone_shulker': 'Lodestone Shulker',
    'ferrous_hound': 'Ferrous Hound', 'observer_array': 'Observer Array', 'coppersmith': 'Coppersmith', 'coil_wisp': 'Coil Wisp', 'verdigris_mite': 'Verdigris Mite',
    'rod_sentry': 'Rod Sentry', 'sarcophagus_bearer': 'Sarcophagus Bearer',
    'sarcophagus_crab': 'Sarcophagus Crab', 'nuclear_slime': 'Nuclear Slime', 'hazmat_trooper': 'Hazmat Trooper', 'blistered_brute': 'Blistered Brute', 'sulfur_shellback': 'Sulfur Shellback',
    'fallout_incarnation': 'Fallout Incarnation',
    'copper_reanimate': 'Copper Reanimate', 'banshaa': 'Banshaa', 'shackled': 'Shackled', 'frost_seer': 'Frost Seer', 'snowflake_spider': 'Snowflake Spider',
    'prison_sentinel': 'Prison Sentinel', 'ghastly_general': 'Ghastly General', 'magma_watcher': 'Magma Watcher', 'shock_cube': 'Shock Cube',
}


# mobs of ours the lang lacked (the runtime audit in -Pautoshot=delvefoes: "[lang] missing"), named here so no raw id shows in game
MISSING = {
    'mb_dwarven_sphere': 'Dwarven Sphere', 'mb_dwarven_centurion': 'Dwarven Centurion', 'mb_dwarven_spider_guardian': 'Dwarven Spider Guardian',
    'mb_dwarven_spider': 'Dwarven Spider', 'mb_infernal_draugr': 'Infernal Draugr', 'mb_flame_atronach': 'Flame Atronach',
    'mb_draugr_overlord': 'Draugr Overlord', 'mb_skeleton_warrior_head': 'Skeleton Warrior Head', 'mb_skeleton_warrior': 'Skeleton Warrior',
    'mb_draugr_scourge': 'Draugr Scourge', 'mb_draugr_wight': 'Draugr Wight', 'mb_draugr_archer': 'Draugr Archer', 'mb_draugr': 'Draugr',
    'asterion_minotaur': 'Minotaur of Asterion', 'gem_copy': 'Gem Copy', 'mirror_chariot': 'Mirror Chariot',
}
NAMES.update(MISSING)


def main():
    d = json.load(open(THEMES))
    for t in d['themes']:
        for vid, role, cost, mn, w, elite in FAMILIES.get(t['id'], []):
            e = G + vid
            if not any(f['entity'] == e for f in t['families']):
                t['families'].append({'entity': e, 'role': role, 'cost': cost, 'min': mn, 'weight': w})
            if elite and e not in t['elites']:
                t['elites'].append(e)
    with open(THEMES, 'w', encoding='utf-8', newline='\n') as f:
        json.dump(d, f, indent=2, ensure_ascii=False)
        f.write('\n')
    lang = json.load(open(LANG))
    for vid, name in NAMES.items():
        lang.setdefault('entity.groidcinematics.' + vid, name)
    with open(LANG, 'w', encoding='utf-8', newline='\n') as f:
        json.dump(lang, f, indent=2, ensure_ascii=False)
        f.write('\n')


if __name__ == '__main__':
    main()
