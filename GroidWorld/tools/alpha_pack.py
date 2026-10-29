#!/usr/bin/env python3
"""The pack entries for the Annihilation Alpha (groidcinematics:annihilation_alpha): everything the pack keys to the Annihilation Pursuer's id, copied
under the Alpha's, so it is buffed exactly as a Pursuer is (the Alpha's own 1.5x is applied on top by the mod, as modifiers, after these).

  python tools/alpha_pack.py <pack instance folder> [out folder]

reads, from <pack>/global_packs/required_data (or <pack>/remote_pull/global_packs/required_data):
  Boss Base Armor.zip  data/groid/attributesetter/entity/*.json  the Pursuer's attribute list (health, armour, speed, ...)
  Auto Leveling.zip    data/legendary_monsters/leveling_settings/entities/annihilation_pursuer.json  its pinned level
and writes, under the out folder (default tools/.cache/alpha_pack/), a datapack "Annihilation Alpha" to drop in required_data beside them, plus
CONFIG_PATCH.txt: the lines to add by hand to the pack's config (they are not datapack data): the on-hit and permanent potion effects, the boss
damage cap and the boss tags. Nothing here touches the pack or the server.
"""
import json
import os
import re
import sys
import zipfile

PURSUER = 'legendary_monsters:annihilation_pursuer'
ALPHA = 'groidcinematics:annihilation_alpha'


def find(pack, name):
    for sub in ('global_packs/required_data', 'remote_pull/global_packs/required_data'):
        p = os.path.join(pack, sub, name)
        if os.path.exists(p):
            return p
    raise SystemExit('not found: %s under %s' % (name, pack))


def main():
    pack = sys.argv[1]
    out = sys.argv[2] if len(sys.argv) > 2 else os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), 'tools', '.cache', 'alpha_pack')
    os.makedirs(os.path.join(out, 'data/groid/attributesetter/entity'), exist_ok=True)
    os.makedirs(os.path.join(out, 'data/groidcinematics/leveling_settings/entities'), exist_ok=True)
    notes = []
    with zipfile.ZipFile(find(pack, 'Boss Base Armor.zip')) as z:
        for n in z.namelist():
            if not n.startswith('data/groid/attributesetter/entity/') or not n.endswith('.json'):
                continue
            d = json.loads(z.read(n))
            if PURSUER in d:
                mine = {ALPHA: d[PURSUER]}
                dest = os.path.join(out, 'data/groid/attributesetter/entity/annihilation_alpha.json')
                json.dump(mine, open(dest, 'w'), indent=2)
                notes.append('attribute list: %d entries, from %s' % (len(d[PURSUER]), n))
                break
        else:
            raise SystemExit('the Pursuer is in none of the attribute setter files')
    with zipfile.ZipFile(find(pack, 'Auto Leveling.zip')) as z:
        src = 'data/legendary_monsters/leveling_settings/entities/annihilation_pursuer.json'
        open(os.path.join(out, 'data/groidcinematics/leveling_settings/entities/annihilation_alpha.json'), 'wb').write(z.read(src))
        notes.append('leveling: ' + z.read(src).decode().replace('\n', ' '))
    open(os.path.join(out, 'pack.mcmeta'), 'w').write(json.dumps({'pack': {'pack_format': 15, 'description': 'Annihilation Alpha: the Pursuer\'s pack entries'}}, indent=2))
    patch = ['# Add by hand (config, not datapack). The Alpha is groidcinematics:annihilation_alpha.', '']
    for f in ('ondamageeffects.txt', 'permanenteffects.txt'):
        p = os.path.join(pack, 'config', 'configurablemobpotioneffects', f)
        if not os.path.exists(p):
            p = os.path.join(pack, 'remote_pull', 'config', 'configurablemobpotioneffects', f)
        for line in open(p, encoding='utf-8'):
            if line.startswith("'" + PURSUER + "'"):
                patch += ['# config/configurablemobpotioneffects/' + f + ': a new line, the Pursuer\'s with the id changed', line.replace(PURSUER, ALPHA).rstrip(), '']
    patch += ["# kubejs/server_scripts/boss_damage_caps.js, beside the Pursuer's line:", "  '%s': 400," % ALPHA, '',
              '# config/groidcinematics-damagecaps.json: a copy of the "legendary_monsters:annihilation_pursuer" block under "%s" (and add it to "seeded")' % ALPHA, '',
              '# entity tags (the Groid Tags datapack): wherever #groid:bosses_tier4 (and any other tag) lists %s, list %s too' % (PURSUER, ALPHA)]
    open(os.path.join(out, 'CONFIG_PATCH.txt'), 'w', encoding='utf-8').write('\n'.join(patch) + '\n')
    print('\n'.join(notes))
    print('written to', out)


if __name__ == '__main__':
    main()
