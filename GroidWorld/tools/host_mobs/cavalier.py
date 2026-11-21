"""The Kept Cavalier: one body, horse and rider. The horse is Minecraft's own skeleton horse (HorseModel, read from the game's
bytecode by bfb_java) in the soul-bleached bone of Helvar's castle, barded in his plate with his seal on the caparison, soul fire
for a mane, a tail and at every fetlock; the rider is a Soul Knight Wither Skeleton of his castle (Block Factory's Bosses),
bones prefixed rider_, sitting the saddle with its sword. Front is -Z; the saddle is at y ~21.
"""
from derive import Derived


def build(ident='kept_cavalier'):
    d = Derived(ident, 'skeleton_horse', 'soul').soft()
    d.remove('left_hind_baby_leg', 'right_hind_baby_leg', 'left_front_baby_leg', 'right_front_baby_leg', 'left_saddle_mouth',
             'right_saddle_mouth', 'left_saddle_line', 'right_saddle_line', 'head_saddle', 'mouth_saddle_wrap', 'saddle')
    rider = Derived(ident, 'soul_knight').soft()
    rider.eyes()
    rider.cage()
    d.merge(rider, 'rider_', (0, 4.2, -2.5), 'body')

    # barding: a caparison over the flanks with the seal, a chest plate, a crupper plate, the saddle
    for sx in (1, -1):
        x = 5.05 if sx > 0 else -5.55
        d.cube('body', [x, 12.5, -9], [0.5, 8, 14], {'east': 'cloth_seal', 'west': 'cloth_seal', '*': 'cloth'})
    d.cube('body', [-5.6, 10.6, -12.8], [11.2, 10, 1.6], {'north': 'plate_seal', '*': 'iron_trim'})
    d.cube('body', [-5.4, 19.4, 3], [10.8, 2.2, 8], 'iron_trim')
    d.cube('body', [-4.6, 21, -7.5], [9.2, 1.4, 7], 'leather')
    d.cube('body', [-4, 22.4, -1.5], [8, 2, 1.5], 'iron_trim')
    d.cube('body', [-3, 22.4, -7.8], [6, 1.6, 1.2], 'iron_trim')
    # head: a chanfron over the skull with Helvar's crown swept back as horns; the eyes burn
    d.cube('head', [-3.3, 19.2, -14.3], [6.6, 1.2, 7.4], {'up': 'plate_seal', '*': 'iron_trim'}, 0, [30, 0, 0], [0, 20, -12])
    for sx in (1, -1):
        d.cube('head', [1.6 * sx - 0.5, 20.6, -9.6], [1, 4.5, 1], 'iron_trim', 0, [55, 0, -12 * sx], [1.6 * sx, 20.6, -9.6])
        d.cube('head', [3.05 * sx - 0.3, 15.9, -15.6], [0.6, 1, 1.4], 'eye', 0, [30, 0, 0], [0, 20, -12])
    d.bone('soul_mane', 'head_parts', [0, 20, -12], [30, 0, 0])
    d.cube('soul_mane', [0, 20, -11.5], [0, 15, 9], 'flame')
    d.cube('soul_mane', [-0.7, 21, -10.8], [0, 12, 7], 'flame')
    d.bone('soul_tail', 'tail', [0, 16, 7], [30, 0, 0])
    d.cube('soul_tail', [0, 2, 6.5], [0, 15, 6], 'flame')
    d.cube('soul_tail', [-2.5, 3, 8.5], [5, 13, 0], 'flame')
    for leg in ('left_hind_leg', 'right_hind_leg', 'left_front_leg', 'right_front_leg'):
        p = d.bones[leg]['pivot']
        d.cube(leg, [p[0] - 1, 0, p[2] - 3.2], [0, 6, 5], 'flame')
        d.cube(leg, [p[0] - 2.2, 2.6, p[2] - 2.3], [4.4, 1.2, 4.4], 'iron_trim')
    # one skeleton: the head, legs and tail hang from the body so a rear or a gallop pitch carries the whole horse (and the rider)
    # about the hind hip, instead of leaving the forelegs and head standing where they were
    for b in d.geo['bones']:
        if b['name'] in ('head_parts', 'left_hind_leg', 'right_hind_leg', 'left_front_leg', 'right_front_leg'):
            b['parent'] = 'body'
        elif b['name'] == 'body':
            b['pivot'] = [0, 10, 7]
    return d
