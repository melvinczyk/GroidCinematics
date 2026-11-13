#!/usr/bin/env python3
"""The Draugr Barrow wave's effects (docs/VFX.md; the mobs: memory/delve/draugr): written to assets/groidcinematics/vfx/delve/draugr/.
Regenerate with this script, never hand-edit the files. Tints come from the code (frost teal and deep blue; soul cyan for the Herald's head).

    python3 tools/gen_draugr_vfx.py
"""
import json
import os

OUT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), 'src', 'main', 'resources', 'assets', 'groidcinematics',
                   'vfx', 'delve', 'draugr')
FADE = [[0, 1], [0.6, 1], [1, 0]]
IN_OUT = [[0, 0], [0.2, 1], [0.7, 1], [1, 0]]


def sprite(tex, n, **k):
    d = {'tex': tex, 'emit': {'burst': n}}
    d.update(k)
    return d


EFFECTS = {
    # a weapon's swing: a pale arc of frost along the blade's path, ice chips flung off it
    'cleave': {'layers': [
        {'type': 'arc', 'tex': 'arc', 'span': 150, 'radius': 2.8, 'width': 1.1, 'dur': 6, 'tilt': 15, 'tail': 100, 'offset': [0, 1.4, 0],
         'color': [[0, 'white'], [0.5, 'tint:0.6'], [1, 'tint']], 'alpha': FADE},
        sprite('shard', 8, dur=6, offset=[0, 1.4, 0], shape={'type': 'ring', 'r': 2.6}, vel={'mode': 'out', 'speed': [0.1, 0.25]},
               life=[8, 14], size=[0.12, 0.25], color='tint:0.5', gravity=0.02, alpha=[[0, 1], [1, 0]])]},
    # heavy blows into the floor: a cracked ring, a shock ring, rock and rime thrown up, a low cold smoke
    'slam': {'layers': [
        {'type': 'ring', 'tex': 'shock', 'dur': 12, 'offset': [0, 0.1, 0], 'radius': [[0, 0.4], [1, 4.5, 'out3']], 'width': [[0, 2], [1, 0.3]],
         'color': 'tint:0.5', 'alpha': [[0, 0.9], [1, 0]]},
        sprite('crack', 1, dur=40, offset=[0, 0.05, 0], orient='flat', life=40, size=3.2, blend='alpha', color='tint*0.4',
               alpha=[[0, 1], [0.7, 1], [1, 0]]),
        sprite('rock', 14, dur=4, offset=[0, 0.3, 0], shape={'type': 'disc', 'r': 1.6}, vel={'mode': 'up', 'speed': [0.25, 0.45], 'spread': 0.5},
               life=[14, 24], size=[0.15, 0.35], blend='alpha', color='tint*0.5', gravity=0.06, collide=True),
        sprite('smoke', 12, dur=4, offset=[0, 0.4, 0], shape={'type': 'ring', 'r': 1.2}, vel={'mode': 'out', 'speed': [0.06, 0.12]},
               life=[24, 40], size=[1.0, 1.8], sizeLife=[[0, 0.6], [1, 1.4]], blend='alpha', color='tint:0.8', alpha=[[0, 0.6], [1, 0]],
               drag=0.08)]},
    # a rune carved in the floor: it glows up slowly, turning, then holds (the telegraph of the Völva's freeze)
    'rune': {'life': 44, 'layers': [
        sprite('rune', 1, dur=44, offset=[0, 0.06, 0], orient='flat', life=44, size=[[0, 0.8], [0.3, 2.4, 'out'], [1, 2.4]],
               rot=0, spin=0.6, color='tint:0.4', alpha=IN_OUT),
        {'type': 'ring', 'tex': 'band', 'dur': 44, 'offset': [0, 0.08, 0], 'radius': 1.3, 'width': 0.18, 'color': 'tint',
         'alpha': [[0, 0], [0.3, 0.8], [0.9, 0.8], [1, 0]]}]},
    # the rune wakes: frost bursts up out of it, the ground there frozen
    'rune_burst': {'layers': [
        {'type': 'column', 'tex': 'energy', 'dur': 10, 'radius': [[0, 1.2], [1, 0.4]], 'height': [[0, 0.5], [0.3, 3.5, 'out'], [1, 3.5]],
         'color': 'tint:0.5', 'alpha': [[0, 1], [1, 0]]},
        sprite('shard', 22, dur=4, offset=[0, 0.2, 0], shape={'type': 'disc', 'r': 1.2}, vel={'mode': 'up', 'speed': [0.3, 0.6], 'spread': 0.35},
               life=[14, 26], size=[0.18, 0.4], color='tint:0.3', gravity=0.05),
        sprite('smoke', 10, dur=6, offset=[0, 0.3, 0], shape={'type': 'disc', 'r': 1.4}, vel={'mode': 'up', 'speed': [0.02, 0.06]},
               life=[30, 50], size=[1.2, 2.0], blend='alpha', color='white', alpha=[[0, 0.5], [1, 0]])]},
    # the war horn: three rings of sound rolling out from the Jarl, frost snow shaken off the ceiling
    'horn': {'layers': [
        {'type': 'ring', 'tex': 'sonic', 'dur': 16, 'delay': d, 'offset': [0, 1.6, 0], 'radius': [[0, 0.6], [1, 9, 'out']], 'width': [[0, 1.4], [1, 0.4]],
         'color': 'tint:0.6', 'alpha': [[0, 0.8], [1, 0]]} for d in (0, 6, 12)] + [
        sprite('soft', 30, dur=30, offset=[0, 5, 0], shape={'type': 'disc', 'r': 7}, vel={'mode': 'rand', 'speed': 0.01}, life=[40, 60],
               size=[0.06, 0.12], color='white', gravity=0.008, alpha=[[0, 0], [0.2, 1], [1, 0]])]},
    # the Wraith Lord's grave chill: cold wind wound round it, mist sinking off it
    'chill': {'life': 40, 'layers': [
        sprite('windlines', 0, dur=40, emit={'rate': 1.5}, offset=[0, 1.2, 0], shape={'type': 'ring', 'r': 2.2}, vel={'mode': 'rand', 'speed': 0.04},
               swirl=0.2, life=[14, 22], size=[0.8, 1.4], color='tint:0.5', alpha=[[0, 0], [0.3, 0.7], [1, 0]]),
        sprite('smoke', 0, dur=40, emit={'rate': 1}, offset=[0, 1.4, 0], shape={'type': 'sphere', 'r': 0.8}, vel={'mode': 'out', 'speed': 0.05},
               life=[30, 50], size=[1.0, 1.6], blend='alpha', color='tint*0.6', gravity=0.004, alpha=[[0, 0.5], [1, 0]])]},
    # frost spreading over a wall where the Wraith Lord will step out (a telegraph: the face is given by dir)
    'wall_frost': {'life': 30, 'layers': [
        sprite('crack', 1, dur=30, orient='dir', life=30, size=[[0, 0.5], [1, 2.6, 'out']], color='tint:0.5', alpha=IN_OUT),
        sprite('shard', 0, dur=30, emit={'rate': 1.2}, shape={'type': 'disc', 'r': 1.2}, vel={'mode': 'dir', 'speed': 0.04, 'spread': 0.6},
               life=[10, 16], size=[0.1, 0.2], color='tint:0.4', alpha=[[0, 1], [1, 0]])]},
    # sinking into stone or rising out of it: a dark grave smoke and a rime of shards
    'wraith_smoke': {'layers': [
        sprite('smoke', 22, dur=6, offset=[0, 1, 0], shape={'type': 'box', 'box': [0.6, 1.0, 0.6]}, vel={'mode': 'out', 'speed': [0.03, 0.08]},
               life=[24, 40], size=[1.2, 2.0], blend='alpha', color='tint*0.3', alpha=[[0, 0.8], [1, 0]], drag=0.05),
        sprite('shard', 10, dur=4, offset=[0, 1, 0], shape={'type': 'sphere', 'r': 0.8}, vel={'mode': 'out', 'speed': [0.1, 0.2]}, life=[10, 18],
               size=[0.1, 0.2], color='tint:0.5', gravity=0.03)]},
    # the flame trailing from the Herald's severed neck (played every few ticks while it flies)
    'neck_flame': {'layers': [
        sprite('cf_flame', 4, dur=2, shape={'type': 'sphere', 'r': 0.12}, vel={'mode': 'up', 'speed': [0.02, 0.05], 'spread': 0.3}, life=[8, 14],
               size=[[0, 0.35], [1, 0.1]], color=[[0, 'white'], [0.3, 'tint'], [1, 'tint*0.5']], alpha=[[0, 1], [1, 0]], gravity=-0.004)]},
    # the Cairnbearer's chest breathing grave mist round itself: the ring it mends the dead in
    'grave_mist': {'life': 40, 'layers': [
        {'type': 'ring', 'tex': 'band', 'dur': 40, 'offset': [0, 0.08, 0], 'radius': 5, 'width': 0.25, 'color': 'tint',
         'alpha': [[0, 0], [0.2, 0.7], [0.8, 0.7], [1, 0]]},
        sprite('smoke', 0, dur=40, emit={'rate': 2}, offset=[0, 0.3, 0], shape={'type': 'disc', 'r': 4.6}, vel={'mode': 'up', 'speed': 0.01},
               life=[40, 60], size=[1.4, 2.4], blend='alpha', color='tint:0.7', alpha=[[0, 0], [0.3, 0.45], [1, 0]])]},
    # the Völva's seiðr binding: a thin cold beam from her to the bound dead
    'bind': {'life': 20, 'layers': [
        {'type': 'beam', 'tex': 'beamcore', 'dur': 20, 'at': 'origin', 'width': 0.25, 'jitter': 0.15, 'rejitter': 4, 'color': 'tint:0.5',
         'alpha': [[0, 0], [0.2, 0.9], [0.8, 0.9], [1, 0]]}]},
    # any of them falling: a burst of rime and grave dust
    'death': {'layers': [
        sprite('dust', 24, dur=4, offset=[0, 0.8, 0], shape={'type': 'box', 'box': [0.5, 0.9, 0.5]}, vel={'mode': 'out', 'speed': [0.04, 0.1]},
               life=[24, 40], size=[0.6, 1.2], blend='alpha', color='tint*0.5', alpha=[[0, 0.7], [1, 0]], gravity=0.004),
        sprite('shard', 16, dur=4, offset=[0, 1, 0], shape={'type': 'sphere', 'r': 0.7}, vel={'mode': 'out', 'speed': [0.12, 0.25]},
               life=[12, 20], size=[0.12, 0.25], color='tint:0.5', gravity=0.04)]},
}


def main():
    os.makedirs(OUT, exist_ok=True)
    for name, eff in EFFECTS.items():
        json.dump(eff, open(os.path.join(OUT, name + '.json'), 'w'), indent=1)
    print(len(EFFECTS), 'effects ->', OUT)


if __name__ == '__main__':
    main()
