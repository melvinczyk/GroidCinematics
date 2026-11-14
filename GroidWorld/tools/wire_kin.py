"""Puts the Delve's wave-3 set mobs (docs/delve/KIN.md, memory/delve/kin) into their sets: families and elites in themes.json, names in the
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
    'archaion': [('shriekwing', 'flyer', 3, 0, 6, False), ('resonant_custodian', 'defender', 5, 1, 4, True), ('gibbeted', 'disruptor', 4, 0, 5, False),
                 ('echo_reliquary', 'summoner', 5, 1, 3, False)],
    'asterion': [('aspis_twin_shield', 'defender', 5, 1, 4, True), ('stymphalian_harpy', 'flyer', 4, 0, 5, False), ('bronze_cicada', 'support', 3, 0, 4, False),
                 ('maze_scorpion', 'skirmisher', 3, 0, 6, False)],
}

NAMES = {
    'shriekwing': 'Shriekwing', 'resonant_custodian': 'Resonant Custodian', 'gibbeted': 'The Gibbeted', 'echo_reliquary': 'Echo Reliquary',
    'hollowmaw': 'The Hollowmaw',
    'aspis_twin_shield': 'Aspis Twin-Shield', 'stymphalian_harpy': 'Stymphalian Harpy', 'bronze_cicada': 'Bronze Cicada', 'maze_scorpion': 'Maze Scorpion',
    'arachne': 'Arachne, the Thread-Weaver',
}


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
