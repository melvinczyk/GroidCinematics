#!/usr/bin/env python3
"""The Withered Beast (Legendary Monsters' Withered Abomination in our soul retexture) in Blockbench, through
tools/bb_obliterator.py's loader. Needs Withered_AbominationModel.java and WitheredAbominationAnimationsNew.java decompiled
(ForgeFlower, as bb_obliterator does) into tools/.cache/abomination/dec.

  python3 tools/host_mobs/abomination.py sheet <out.png> <anim>:<t> [...]     anims: idle walk slam sweep_l sweep_r horn death
"""
import os
import shutil
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(HERE))
import bb_obliterator as o  # noqa: E402

o.CACHE = os.path.join(o.ROOT, 'tools', '.cache', 'abomination')
DEC = os.path.join(o.CACHE, 'dec')
NAMES = {'idle': 'idle', 'walk': 'walk', 'slam': 'slamattack', 'sweep_l': 'leftArmSweep', 'sweep_r': 'rightArmSweep', 'death': 'death',
         'horn': 'hornAttack'}


def decompile():
    if not os.path.exists(os.path.join(DEC, 'Withered_AbominationModel.java')):
        raise SystemExit('decompile the Withered Abomination model and animations into ' + DEC + ' first')
    return DEC


def model_source():
    s = open(os.path.join(DEC, 'Withered_AbominationModel.java')).read()
    for k, v in o.NAMES.items():
        s = s.replace(k, v)
    return s


o.decompile = decompile
o.model_source = model_source
o.anim_definitions = lambda: {k: ('WitheredAbominationAnimationsNew', v) for k, v in NAMES.items()}

if __name__ == '__main__':
    shutil.copy(os.path.join(o.ROOT, 'src/main/resources/assets/groidcinematics/textures/entity/host/withered_beast.png'), os.path.join(o.CACHE, 'tex.png'))
    real = o.ev
    # never close the user's own projects: only the one this opens (bb_obliterator closes every project)
    o.ev = lambda js: real(js.replace('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true',
                                      'ModelProject.all.slice().forEach(p => { if (p.name == "obliterator") { try { p.close(true); } catch (e) {} } }); true'))
    if sys.argv[1] == 'sheet':
        o.sheet(sys.argv[2], sys.argv[3:])
