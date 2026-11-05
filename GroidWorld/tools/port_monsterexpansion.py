#!/usr/bin/env python3
"""Copies the decompiled Monster Expansion (Saksolm, 1.20.1-v0.7.6, All Rights Reserved, ported with the author's permission recorded 2026-11-05) into
com.groid.cinematics.added.monsterexpansion: package renamed, SRG names remapped to Mojang's (tools/srg_to_moj.py), the parts a mob port does not use left out.

  java -jar forgeflower.jar <mod jar> <out>;  unzip the result;  python tools/port_monsterexpansion.py <decompiled root> [--clean]

Left out (EXCLUDE): quests, screens, recipes, JEI/KubeJS/CraftTweaker, datagen, armor and cosmetic items, the Foundry blocks. Everything else is copied whole and
then cut down by hand where it does not compile (changes are marked GROID). Resources go through tools/port_mod_assets.py.
"""
import os
import re
import shutil
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import srg_to_moj

SRC = 'net/saksolm/monsterexpansion'
OLDPKG, NEWPKG = 'net.saksolm.monsterexpansion', 'com.groid.cinematics.added.monsterexpansion'
DEST = os.path.join(HERE, '..', 'src', 'main', 'java', *NEWPKG.split('.'))
EXCLUDE = ['quest', 'screen', 'recipe', 'integration', 'datagen', 'item', 'compat', 'mixin', 'block/Foundry', 'MonsterExpansion.java',
           'event/QuestEvents', 'event/TitleScreenEvents', 'event/ActionWeapon', 'event/WeaponAction', 'event/Roll', 'event/DuskrendEvents',
           'event/IgnathosSetBonus', 'event/KobekoRhyzaSetBonus', 'event/KobekoSkrytheSetBonus', 'event/LeivekilthSetBonus', 'event/RakothSetBonus',
           'event/RhyzaSetBonus', 'event/SkrytheSetBonus', 'capabilities/IMonsterArmor', 'capabilities/IMonsterWeapon', 'capabilities/IWeaponActionState',
           'capabilities/WeaponActionState', 'capabilities/IPlayerQuestData', 'capabilities/PlayerQuestData', 'capabilities/IRoll', 'capabilities/RollImpl',
           'network/WeaponAction', 'network/WeaponStateSync', 'network/Roll', 'network/QuestSync', 'network/ServerboundStartQuest',
           'network/ClientboundQuest', 'network/ClientboundMonsterology', 'data/ArmorDataManager', 'data/WeaponDataManager', 'data/QuestDataManager',
           'data/MonsterologyDataManager', 'entity/client/cosmetics', 'util/ModItemProperties',
           'client/Quest', 'client/ClientQuest', 'command', 'commands', 'entity/client/ArborixRoyalCosmetic', 'entity/client/Kobeko', 'entity/client/Ignathos',
           'entity/custom/Kobeko', 'entity/custom/Ignathos', 'entity/ai/kobeko', 'entity/ai/ignathos', 'entity/ai/behavior/custom/Kobeko',
           'entity/ai/behavior/custom/Ignathos', 'entity/animations/Kobeko', 'entity/animations/Ignathos', 'entity/variant/Kobeko', 'event/KobekoFaint',
           'event/MonsterTargetWildKobeko', 'event/IgnathosSet']


def main():
    root = os.path.join(sys.argv[1], SRC)
    if '--clean' in sys.argv and os.path.isdir(DEST):
        shutil.rmtree(DEST)
    n = 0
    for d, _, fs in os.walk(root):
        for f in fs:
            if not f.endswith('.java'):
                continue
            rel = os.path.relpath(os.path.join(d, f), root).replace(os.sep, '/')
            if any(rel.startswith(e) for e in EXCLUDE):
                continue
            t = open(os.path.join(d, f), encoding='utf8').read().replace(OLDPKG, NEWPKG)
            out = os.path.join(DEST, rel)
            os.makedirs(os.path.dirname(out), exist_ok=True)
            open(out, 'w', encoding='utf8', newline='\n').write(t)
            n += 1
    print(n, 'files copied;', srg_to_moj.apply(DEST, srg_to_moj.build()), 'remapped')


if __name__ == '__main__':
    main()
