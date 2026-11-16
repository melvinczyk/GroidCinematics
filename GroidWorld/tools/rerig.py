#!/usr/bin/env python3
"""Re-rig a GeckoLib/Bedrock geo without touching its paint: split cubes at a joint, add bones, regroup cubes, reparent.

A split cube keeps exactly the pixels it had: its box UV is turned into per-face UVs and each half takes its crop of every face (a face
lying across the cut is cut with it; the faces on the cut itself, hidden inside, reuse the end faces). Existing bones keep their names,
pivots and bind rotations, so every clip that keys them plays as before; the new bones rest at 0 until a clip keys them.

  python tools/rerig.py anjanath            # the MHEF Anjanath recipe (docs/beasts/MHEF.md, "The re-rig")
  python tools/rerig.py anjanath --check    # print what would change, write nothing

Verify with a rest-pose render before and after (tools/bb_beast.py sheet ... __rest__:0): the two must match pixel for pixel.
"""
import copy
import json
import os
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'src/main/resources/assets/groidcinematics')

AX = {'x': 0, 'y': 1, 'z': 2}


def box_faces(c):
    """Per-face UV rects {face: [u, v, w, h]} of a box-UV cube (Bedrock layout; mirror flips each face and swaps east/west).
    The down face is stored flipped vertically, as Blockbench exports it."""
    u, v = c['uv']
    w, h, d = c['size']
    f = {
        'north': [u + d, v + d, w, h],
        'east': [u, v + d, d, h],
        'south': [u + d + w + d, v + d, w, h],
        'west': [u + d + w, v + d, d, h],
        'up': [u + d, v, w, d],
        'down': [u + d + w, v + d, w, -d],
    }
    if c.get('mirror'):
        f['east'], f['west'] = f['west'], f['east']
        for k in f:
            x, y, ww, hh = f[k]
            f[k] = [x + ww, y, -ww, hh]
    return f


def crop(rect, a0, a1, horizontal, reverse):
    """The part [a0, a1] (fractions 0-1 along the face's u (horizontal) or v axis; reversed: measured from the other end) of a face rect."""
    x, y, w, h = rect
    if reverse:
        a0, a1 = 1 - a1, 1 - a0
    if horizontal:
        return [x + w * a0, y, w * (a1 - a0), h]
    return [x, y + h * a0, w, h * (a1 - a0)]


# which faces run along each axis, and along which of their own axes (True: u) and from which end (True: from the far end)
# x: north (u runs -x... from the viewer's left), south, up, down; y: the four sides along v (top first); z: east, west, up, down
ALONG = {
    'x': {'north': (True, True), 'south': (True, False), 'up': (True, False), 'down': (True, False)},
    'y': {'north': (False, True), 'south': (False, True), 'east': (False, True), 'west': (False, True)},
    'z': {'east': (True, True), 'west': (True, False), 'up': (False, True), 'down': (False, False)},
}
ENDS = {'x': ('west', 'east'), 'y': ('down', 'up'), 'z': ('north', 'south')}   # the face at the low end, at the high end


def split(c, axis, at):
    """Split cube c at model coordinate `at` on `axis`: (low part, high part), each with per-face UVs."""
    i = AX[axis]
    o, s = c['origin'], c['size']
    lo_len = at - o[i]
    assert 0 < lo_len < s[i], ('cut outside the cube', axis, at, o, s)
    k = lo_len / s[i]
    faces = box_faces(c) if isinstance(c.get('uv'), list) else {f: [r['uv'][0], r['uv'][1], r['uv_size'][0], r['uv_size'][1]] for f, r in c['uv'].items()}
    parts = []
    for a0, a1, end in ((0, k, 0), (k, 1, 1)):
        p = copy.deepcopy(c)
        p.pop('mirror', None)
        p['origin'] = list(o)
        p['size'] = list(s)
        p['origin'][i] = o[i] + s[i] * a0
        p['size'][i] = s[i] * (a1 - a0)
        uv = {}
        for f, r in faces.items():
            if f in ALONG[axis]:
                hz, rev = ALONG[axis][f]
                r = crop(r, a0, a1, hz, rev)
            elif f == ENDS[axis][1 - end]:        # the face on the cut: hidden inside; the cut end's own face stands in
                r = faces[ENDS[axis][end]]
            uv[f] = {'uv': [round(r[0], 4), round(r[1], 4)], 'uv_size': [round(r[2], 4), round(r[3], 4)]}
        p['uv'] = uv
        parts.append(p)
    return parts


class Geo:
    def __init__(self, path):
        self.path = path
        self.data = json.load(open(path))
        self.g = self.data['minecraft:geometry'][0]
        self.log = []

    def bone(self, name):
        for b in self.g['bones']:
            if b['name'] == name:
                return b
        raise KeyError(name)

    def has(self, name):
        return any(b['name'] == name for b in self.g['bones'])

    def add(self, name, parent, pivot, after=None):
        if self.has(name):
            raise ValueError('bone exists: ' + name)
        b = {'name': name, 'parent': parent, 'pivot': [round(x, 5) for x in pivot]}
        bones = self.g['bones']
        idx = next(i for i, x in enumerate(bones) if x['name'] == (after or parent)) + 1
        bones.insert(idx, b)
        self.log.append('add %s under %s at %s' % (name, parent, b['pivot']))
        return b

    def reparent(self, name, parent):
        self.bone(name)['parent'] = parent
        self.log.append('reparent %s -> %s' % (name, parent))

    def move_cube(self, src, index, dst):
        c = self.bone(src)['cubes'].pop(index)
        self.bone(dst).setdefault('cubes', []).append(c)
        self.log.append('cube %s[%d] -> %s' % (src, index, dst))
        return c

    def split_cube(self, bone, index, axis, at, high_to=None, low_to=None):
        """Split bone's cube `index` at `at`; the high part (larger coordinate) goes to `high_to`, the low to `low_to` (None: stays)."""
        cubes = self.bone(bone)['cubes']
        lo, hi = split(cubes[index], axis, at)
        cubes[index] = lo if low_to is None else hi
        other, dst = (hi, high_to) if low_to is None else (lo, low_to)
        if dst is None:
            cubes.insert(index + 1, other)
        else:
            self.bone(dst).setdefault('cubes', []).append(other)
        self.log.append('split %s[%d] at %s=%s, %s part -> %s' % (bone, index, axis, at, 'high' if low_to is None else 'low', dst or bone))

    def carve(self, bone, axis, at, low_to=None, high_to=None, cut_rotated=False):
        """Hand everything of `bone` on one side of the plane axis=at to another bone: whole cubes by where they lie, a cube the plane crosses is
        cut (paint kept), a rotated cube (never cut) by its own pivot, or with cut_rotated=True cut in its OWN frame (both halves keep its pivot and rotation: exact). Replaces the loop every recipe used to repeat (0.259)."""
        i = AX[axis]
        cubes = self.bone(bone)['cubes']
        for k in range(len(cubes) - 1, -1, -1):
            c = cubes[k]
            if c.get('rotation') and any(c['rotation']) and not cut_rotated:
                piv = c.get('pivot') or [c['origin'][j] + c['size'][j] / 2 for j in range(3)]
                if piv[i] < at and low_to:
                    self.move_cube(bone, k, low_to)
                elif piv[i] >= at and high_to:
                    self.move_cube(bone, k, high_to)
            elif c['origin'][i] < at < c['origin'][i] + c['size'][i] and c['size'][i] > 0:
                self.split_cube(bone, k, axis, at, high_to=high_to, low_to=low_to) if (low_to is None) != (high_to is None) else None
            elif c['origin'][i] + c['size'][i] <= at and low_to:
                self.move_cube(bone, k, low_to)
            elif c['origin'][i] >= at and high_to:
                self.move_cube(bone, k, high_to)

    def set_pivot(self, name, pivot):
        """A new pivot for a bone with no bind rotation (its rest pose does not change; only what it turns about)."""
        b = self.bone(name)
        assert not b.get('rotation') or not any(b['rotation']), name
        b['pivot'] = [round(x, 5) for x in pivot]
        self.log.append('pivot %s -> %s' % (name, b['pivot']))

    def save(self):
        json.dump(self.data, open(self.path, 'w'), indent=1)


def anjanath(check):
    g = Geo(os.path.join(RES, 'geo/mhef/anjanath.geo.json'))
    if g.has('torso'):
        print('already re-rigged')
        return
    # 1. the chest swings on its own: MHEF's clips key "torso" (the walk's roll, the bite's twist) and almost never Body2
    b2 = g.bone('Body2')
    g.add('torso', 'body', b2['pivot'], after='body')
    g.reparent('Body2', 'torso')
    # 2. a two-piece neck: the long neck cube cut in half, the front half and the head on "neck2"
    g.add('neck2', 'neck', [0, 58.47296, -50.0])
    g.split_cube('neck', 0, 'z', -50.0, low_to='neck2')        # the front half (smaller z: toward the head) to neck2
    g.reparent('Head_Main', 'neck2')
    # 3. the tail joints the clips already key: Tail2 (an empty pivot at z 84 that 23 clips turn) becomes a real joint, tail3 the tip
    g.split_cube('Tail_2', 0, 'z', 84.30384, high_to='Tail2')
    g.reparent('Tail_3', 'Tail2')
    g.split_cube('Tail_3', 0, 'z', 125.30384, high_to='tail3')
    # 4. an ankle on each leg: the 40-tall shin cut at y 15 (tibia above, metatarsus below), the foot under the ankle
    for knee, foot, ankle in (('kneeleft', 'feetright', 'ankleleft'), ('kneeright', 'feetleft', 'ankleright')):
        k = g.bone(knee)
        x = k['pivot'][0]
        sc = k['cubes'][0]
        zc = sc['origin'][2] + sc['size'][2] / 2
        g.add(ankle, knee, [x, 15.0, zc])
        g.split_cube(knee, 0, 'y', 15.0, low_to=ankle)
        g.reparent(foot, ankle)
    # 5. toes: the three toe cubes of each foot on their own bones, hinged where they meet the pad
    for foot, side in (('feetright', 'l'), ('feetleft', 'r')):
        f = g.bone(foot)
        cubes = f['cubes']
        pad = cubes[0]
        pad_front = pad['origin'][2]                                   # the front of the pad (toward the head, -z)
        names = {1: 'toe_mid_' + side, 2: 'toe_out_' + side, 3: 'toe_in_' + side}
        for idx in (3, 2, 1):                                          # from the end, so indices hold
            c = cubes[idx]
            cx = c['origin'][0] + c['size'][0] / 2
            g.add(names[idx], foot, [cx, c['origin'][1] + c['size'][1] / 2, min(pad_front + 2, c['origin'][2] + c['size'][2])])
            g.move_cube(foot, idx, names[idx])
    print('\n'.join(g.log))
    if not check:
        g.save()
        print('saved', g.path)


def nargacuga(check):
    """Nargacuga (M3H): the head carried by the neck and the neck by a chest that flexes against the hips (its gallop, its pounces), the body
    turning about its middle, a five-piece tail (its signature weapon). No cube with its own rotation is cut (only plain tail cubes are)."""
    g = Geo(os.path.join(RES, 'geo/m3h/nargacugaremaster.geo.json'))
    if g.has('chest'):
        print('already re-rigged')
        return
    g.set_pivot('body', [0, 30, -8])                          # it turned about its shoulders: now about its middle
    g.add('chest', 'body', [0, 32, -28])
    for _ in range(4):                                        # the shoulder hump (the body's first four cubes) rides the chest
        g.move_cube('body', 0, 'chest')
    for b in ('rightarm', 'leftarm', 'neck'):
        g.reparent(b, 'chest')
    g.reparent('head', 'neck')                                # the head was a sibling of the body under the root
    g.add('tail_b', 'tail', [0, 39, 41.5])
    g.split_cube('tail', 0, 'z', 41.5, high_to='tail_b')
    g.reparent('tail2', 'tail_b')
    g.add('tail2_b', 'tail2', [0, 38, 77])
    g.split_cube('tail2', 0, 'z', 77, high_to='tail2_b')
    for b in ('spikes1', 'spikes2', 'spikes3', 'spikes4', 'tail3'):
        g.reparent(b, 'tail2_b')
    print('\n'.join(g.log))
    if not check:
        g.save()
        print('saved', g.path)


def nargacuga2(check):
    """Nargacuga, round 2 (owner, 2026-11-14: "never bend the body or the head"): a three-piece spine (chest, body, hips: it arches, curls
    and bends side to side; the hind legs and tail ride the hips) and a two-piece neck (neck, neck2: the head curls down and round). Cubes are
    cut in their own frame, so the halves keep their pivot and rotation and the rest pose is unchanged."""
    g = Geo(os.path.join(RES, 'geo/m3h/nargacugaremaster.geo.json'))
    if g.has('hips'):
        print('already re-rigged')
        return
    # the spine: the long belly cube cut where the chest bends; the hip block, legs and tail onto a new hips bone
    g.set_pivot('chest', [0, 31, -12])
    g.split_cube('body', 0, 'z', -12, low_to='chest')
    g.add('hips', 'body', [0, 30, 6])
    hip = next(i for i, c in enumerate(g.bone('body')['cubes']) if c['origin'][2] == -3)
    g.move_cube('body', hip, 'hips')
    for b in ('rightleg', 'leftleg', 'tail'):
        g.reparent(b, 'hips')
    # the neck: cut at its middle, the front half and the head on neck2
    g.add('neck2', 'neck', [0, 28, -52])
    g.split_cube('neck', 0, 'z', -52, low_to='neck2')
    g.reparent('head', 'neck2')
    print('\n'.join(g.log))
    if not check:
        g.save()
        print('saved', g.path)


def zinogre(check):
    """Zinogre (Unnamed Monster; Stygian shares the model): a three-piece spine (chest / waist on body / hips: it arches, bends and curls),
    the fore legs and the neck carried by the chest and the hind legs and tail by the hips (all four legs and the neck hung off the root or a
    sibling pivot, so no body motion reached them), a two-piece neck, a four-piece tail (its hammer). Rotated cubes are never cut."""
    g = Geo(os.path.join(RES, 'geo/um/zinogre.geo.json'))
    if g.has('chest'):
        print('already re-rigged')
        return
    # the spine: "bone" (the back, z -17..9) cut at z -4; the front half on a new chest that turns about its waist
    g.add('chest', 'body', [0, 32, -4], after='body')
    for i in range(4):
        g.split_cube('bone', i, 'z', -4, low_to='chest')   # the low z part (toward the head) to the chest
    for b in ('front_left_leg', 'front_right_leg', 'neck'):
        g.reparent(b, 'chest')
    for b in ('back_left_leg', 'back_right_leg'):
        g.reparent(b, 'body2')                             # body2 (the hips, pivot z 9) carries the hind legs (and the tail already)
    # the neck in two: the short neck block and its crest cut at z -20.5, the front half and the head on neck2
    g.add('neck2', 'neck', [0, 28.75, -20.5])
    for i in range(3):
        g.split_cube('neck', i, 'z', -20.5, low_to='neck2')
    g.reparent('head', 'neck2')
    # the tail in four: tail cut at z 33 (tail_b), tail2 at z 62 (tail2_b, with the blade tips: decorationtail2)
    g.add('tail_b', 'tail', [0, 34.5, 33])
    for i in range(4):
        g.split_cube('tail', i, 'z', 33, high_to='tail_b')
    g.reparent('tail2', 'tail_b')
    g.add('tail2_b', 'tail2', [0, 34, 62])
    g.split_cube('tail2', 0, 'z', 62, high_to='tail2_b')
    g.add('decorationtail2', 'tail2_b', [0, 34, 62])
    for idx in (9, 8, 7, 6, 4, 3, 2, 1):                    # the hook and the tip blades (z 65-88); the long side fins (z 43-70) stay
        g.move_cube('decorationtail', idx, 'decorationtail2')
    print('\n'.join(g.log))
    if not check:
        g.save()
        print('saved', g.path)


def rathalos(check):
    """Rathalos (MHEF): the spine in three (chest / waist on body / pelvis: it arches, bends and curls; the wings and the neck ride the chest, the
    hind legs and the tail the pelvis: the source hung the legs off a sibling pivot, so no body motion reached them), a two-piece neck, a
    five-piece tail (its poisoned spikes ride the last piece), an ankle on each leg (tibia above, metatarsus below). Cubes with their own
    rotation are never cut. The body's 2.5 degree bind is carried by the pelvis, so legcore takes -2.5 to keep the legs where they stood."""
    g = Geo(os.path.join(RES, 'geo/mhef/rathalos.geo.json'))
    if g.has('chest'):
        print('already re-rigged')
        return
    # the spine: the barrel (body, z -36..39) and its dorsal fin cut at z -8 (chest) and z 14 (pelvis)
    g.add('chest', 'body', [0, 62, -8], after='body')
    for i in range(2):
        g.split_cube('body', i, 'z', -8, low_to='chest')
    g.add('pelvis', 'body', [0, 62, 14], after='chest')
    for i in range(2):
        g.split_cube('body', i, 'z', 14, high_to='pelvis')
    for b in ('Neck', 'armcore'):
        g.reparent(b, 'chest')
    for b in ('legcore', 'tail1vertical'):
        g.reparent(b, 'pelvis')
    g.bone('legcore')['rotation'] = [-2.5, 0, 0]
    # the neck in two: cut at z -54, the front half and the head on neck2
    g.add('neck2', 'Neck', [0, 67.25, -54.0])
    for i in range(2):
        g.split_cube('Neck', i, 'z', -54.0, low_to='neck2')
    g.reparent('head', 'neck2')
    # the tail in five: tail1 cut at z 58 (tail1b), tail2 at z 95 (tail2b); the spiked tip stays on tail3
    g.add('tail1b', 'tail1horizontal', [0, 72, 58.0])
    g.split_cube('tail1horizontal', 0, 'z', 58.0, high_to='tail1b')
    g.reparent('tail2', 'tail1b')
    g.add('tail2b', 'tail2', [-0.25, 71.5, 95.0])
    g.split_cube('tail2', 0, 'z', 95.0, high_to='tail2b')
    g.reparent('tail3', 'tail2b')
    # an ankle on each leg: the 42-tall shin cut at y 14, the foot under the ankle
    for knee, foot, ankle, x in (('kneeleft', 'feetleft', 'ankleleft', 20.0), ('kneeright', 'feetright', 'ankleright', -20.0)):
        g.add(ankle, knee, [x, 14.0, 30.8])
        g.split_cube(knee, 0, 'y', 14.0, low_to=ankle)
        g.reparent(foot, ankle)
    print('\n'.join(g.log))
    if not check:
        g.save()
        print('saved', g.path)


def khezu(check):
    """Khezu (M3H): the head hung off the root and the neck beside the body, so no body motion reached them: a three-piece spine (chest on
    `chest`, the waist on `body`, hips on `body2`: it arches, bends, curls; the neck and wing-arms ride the chest, the legs and tail the hips),
    the head on the neck's second piece, a five-piece tail (the cuts are plain cubes). Rotated cubes are never cut."""
    g = Geo(os.path.join(RES, 'geo/m3h/khezuremaster.geo.json'))
    if g.has('chest'):
        print('already re-rigged')
        return
    g.set_pivot('body', [0, 28, 2])                                     # it turned about its shoulders: now about its waist
    g.add('chest', 'body', [0, 28, -4])
    g.add('body2', 'body', [0, 28, 9], after='chest')
    for i in (1, 0):                                                    # the belly block and the spine ridge: front to the chest, rear to the hips
        g.split_cube('body', i, 'z', -4, low_to='chest')
    for i, c in enumerate(g.bone('body')['cubes']):
        g.split_cube('body', i, 'z', 9, high_to='body2')
    for b in ('rightarm', 'leftarm', 'neck'):
        g.reparent(b, 'chest')
    for b in ('rightleg', 'leftleg', 'tail'):
        g.reparent(b, 'body2')
    g.reparent('head', 'neck2')                                         # the head was a sibling of the body under the root
    g.add('tail_b', 'tail', [0, 29, 22.5])
    g.split_cube('tail', 0, 'z', 22.5, high_to='tail_b')
    g.reparent('tail2', 'tail_b')
    g.add('tail2_b', 'tail2', [0, 29, 35.5])
    g.split_cube('tail2', 0, 'z', 35.5, high_to='tail2_b')
    g.reparent('tail3', 'tail2_b')
    print('\n'.join(g.log))
    if not check:
        g.save()
        print('saved', g.path)


def barioth(check):
    """Barioth (M3H): a sabre-fanged ice cat on four short, sprawled limbs. Round 1 of its overhaul: a three-piece spine (chest on the
    shoulders / body, the waist / lowerbody, the hips: it arches, bends and curls, the gallop flexes it), a two-piece neck (neck / neck2,
    the head on neck2), a four-piece tail (tail / tail_b / tail2 / tail2_b). Cubes with their own rotation are never cut: they go to the
    piece their own pivot lies in."""
    g = Geo(os.path.join(RES, 'geo/m3h/bariothremaster.geo.json'))
    if g.has('chest'):
        print('already re-rigged')
        return
    # the spine: the shoulders' cube cut at z -2, the front on a new chest (pivot mid-chest); the waist (body) now turns about its middle
    g.add('chest', 'body', [0, 29, -8], after='body')
    g.set_pivot('body', [0, 29, -1])
    cubes = g.bone('body')['cubes']
    for i in range(len(cubes) - 1, -1, -1):
        c = cubes[i]
        if c.get('rotation') and c.get('pivot'):
            if c['pivot'][2] < -3:
                g.move_cube('body', i, 'chest')
        elif c['origin'][2] < -2 < c['origin'][2] + c['size'][2]:
            g.split_cube('body', i, 'z', -2, low_to='chest')
        elif c['origin'][2] + c['size'][2] <= -2:
            g.move_cube('body', i, 'chest')
    for b in ('rightarm', 'leftarm', 'neck'):
        g.reparent(b, 'chest')
    g.reparent('head', 'neck')   # the head was a sibling of the body under the root; neck2 (below) carries it
    # the neck in two: cut at z -23, the front half and the head on neck2
    g.add('neck2', 'neck', [0, 29, -23], after='neck')
    cubes = g.bone('neck')['cubes']
    for i in range(len(cubes) - 1, -1, -1):
        c = cubes[i]
        if c.get('rotation') and c.get('pivot'):
            if c['pivot'][2] < -23:
                g.move_cube('neck', i, 'neck2')
        elif c['origin'][2] < -23 < c['origin'][2] + c['size'][2]:
            g.split_cube('neck', i, 'z', -23, low_to='neck2')
        elif c['origin'][2] + c['size'][2] <= -23:
            g.move_cube('neck', i, 'neck2')
    g.reparent('head', 'neck2')
    # the tail in four: tail cut at z 55 (tail_b), tail2 at z 89 (tail2_b, with the tip)
    g.add('tail_b', 'tail', [0, 27, 55], after='tail')
    cubes = g.bone('tail')['cubes']
    for i in range(len(cubes) - 1, -1, -1):
        c = cubes[i]
        if c.get('rotation') and c.get('pivot'):
            if c['pivot'][2] > 55:
                g.move_cube('tail', i, 'tail_b')
        elif c['origin'][2] < 55 < c['origin'][2] + c['size'][2]:
            g.split_cube('tail', i, 'z', 55, high_to='tail_b')
        elif c['origin'][2] >= 55:
            g.move_cube('tail', i, 'tail_b')
    g.reparent('tail2', 'tail_b')
    g.add('tail2_b', 'tail2', [0, 26, 89], after='tail2')
    cubes = g.bone('tail2')['cubes']
    for i in range(len(cubes) - 1, -1, -1):
        c = cubes[i]
        if c.get('rotation') and c.get('pivot'):
            if c['pivot'][2] > 89:
                g.move_cube('tail2', i, 'tail2_b')
        elif c['origin'][2] < 89 < c['origin'][2] + c['size'][2]:
            g.split_cube('tail2', i, 'z', 89, high_to='tail2_b')
        elif c['origin'][2] >= 89:
            g.move_cube('tail2', i, 'tail2_b')
    print('\n'.join(g.log))
    if not check:
        g.save()
        print('saved', g.path)


def barioth2(check):
    """Barioth, round 1b: the hind legs' joints. The source put the leg bones' pivots where its clips wanted them (hip to knee 5 px), not where the leg
    cubes bend, so a leg solved over them could not reach and sank 4-7 px into the ground at speed. The thigh, shin and flat foot are drawn from
    cubes rotated about their own pivots, so a bone's pivot can move to the true joint without moving a pixel of the paint (measured from the
    rotated cubes' corners: thigh from (y 24.7, z 29) to (15.4, 46.8), shin to (2, 54), the pad flat under it)."""
    g = Geo(os.path.join(RES, 'geo/m3h/bariothremaster.geo.json'))
    if g.bone('rightleg')['pivot'][1] > 24:
        print('legs already re-pivoted')
        return
    for side, x in (('right', 14.0), ('left', -14.0)):
        g.set_pivot(side + 'leg', [x, 24.7, 30.0])
        g.set_pivot('lower' + side + 'leg', [x, 19.0, 46.5])
        g.set_pivot(side + 'foot', [x, 4.0, 54.0])
    print('\n'.join(g.log))
    if not check:
        g.save()
        print('saved', g.path)


def arzuros(check):
    """Arzuros (M3H): a bear. One body bone with the head a sibling under the root and no neck, no tail: a three-piece spine (chest carries the
    shoulders and arms, body the waist, pelvis the hips and legs: it arches, bends, curls), a two-piece neck (empty bones the head rides: the
    head pivots at the shoulder's front, so the neck is what lets it reach and swing)."""
    g = Geo(os.path.join(RES, 'geo/m3h/arzurosremaster.geo.json'))
    if g.has('chest'):
        print('already re-rigged')
        return
    g.set_pivot('body', [0, 26, 5])
    g.add('chest', 'body', [0, 26, -6], after='body')
    g.add('pelvis', 'body', [0, 24, 17], after='chest')
    g.carve('body', 'z', 2, low_to='chest')
    g.carve('body', 'z', 12, high_to='pelvis')
    for b in ('rightarm', 'leftarm'):
        g.reparent(b, 'chest')
    for b in ('rightleg', 'leftleg'):
        g.reparent(b, 'pelvis')
    g.add('neck', 'chest', [0, 25, -13], after='chest')
    g.add('neck2', 'neck', [0, 24, -18], after='neck')
    g.reparent('head', 'neck2')
    print('\n'.join(g.log))
    if not check:
        g.save()
        print('saved', g.path)


def basarios(check):
    """Basarios (M3H): a rock wyvern. Body, neck and a two-piece tail all hung off one pivot (z -28) so nothing flexed: a three-piece spine (chest
    carries the wing-arms and neck, body the waist, pelvis the legs and tail), the neck in two (head on neck2), the tail in four."""
    g = Geo(os.path.join(RES, 'geo/m3h/basariosremaster.geo.json'))
    if g.has('chest'):
        print('already re-rigged')
        return
    g.set_pivot('body', [0, 32, -4])
    g.add('chest', 'body', [0, 34, -18], after='body')
    g.add('pelvis', 'body', [0, 32, 8], after='chest')
    g.carve('body', 'z', -8, low_to='chest')
    g.carve('body', 'z', 4, high_to='pelvis')
    for b in ('leftarm', 'rightarm', 'neck'):
        g.reparent(b, 'chest')
    for b in ('leftleg', 'rightleg', 'tail'):
        g.reparent(b, 'pelvis')
    g.set_pivot('neck', [0, 32, -26])
    g.add('neck2', 'neck', [0, 31, -40], after='neck')
    g.carve('neck', 'z', -40, low_to='neck2')
    g.reparent('head', 'neck2')
    g.set_pivot('tail', [0, 33, 12])
    g.add('tail_b', 'tail', [0, 33, 26], after='tail')
    g.carve('tail', 'z', 26, high_to='tail_b')
    g.reparent('tail2', 'tail_b')
    g.add('tail2_b', 'tail2', [0, 33, 48], after='tail2')
    g.carve('tail2', 'z', 48, high_to='tail2_b')
    print('\n'.join(g.log))
    if not check:
        g.save()
        print('saved', g.path)


def tetsucabra(check):
    """Tetsucabra (M3H): a toad wyvern, arms sprawled to the sides, its body and head turned -10 degrees at bind. The body cubes are rotated, so they are cut in their
    own frame (carve cut_rotated). Three-piece spine (chest: shoulders, arms; body: waist; pelvis: hips, legs, tail) and a two-piece neck for the head, whose own bind
    rotation moves to the neck chain (it now inherits the body's -10)."""
    g = Geo(os.path.join(RES, 'geo/m3h/tetsucabraremaster.geo.json'))
    if g.has('chest'):
        print('already re-rigged')
        return
    g.add('chest', 'body', [0, 30, -16], after='body')
    g.add('pelvis', 'body', [0, 32, 12], after='chest')
    g.carve('body', 'z', -12, low_to='chest', cut_rotated=True)
    g.carve('body', 'z', 8, high_to='pelvis', cut_rotated=True)
    for b in ('leftarm', 'rightarm'):
        g.reparent(b, 'chest')
    for b in ('leftleg', 'rightleg', 'tail'):
        g.reparent(b, 'pelvis')
    g.add('neck', 'chest', [0, 26, -24], after='chest')
    g.add('neck2', 'neck', [0, 25, -26], after='neck')
    g.reparent('head', 'neck2')
    g.bone('head')['rotation'] = [0, 0, 0]   # the body's bind (-10) now reaches the head through the chain
    print('\n'.join(g.log))
    if not check:
        g.save()
        print('saved', g.path)


def uragaan(check):
    """Uragaan (M3H): a huge rock-plated brute on short pillar legs with tiny one-bone arms. Body, neck, head and the whole thing hung off two root bones, the neck a SIBLING of
    the body and the head of the root: a three-piece spine (chest: shoulders, arms; body: waist; pelvis: hips, legs, tail), the neck under the chest in two pieces (head on
    neck2), the tail in two (tail / tail_b). Most cubes are rotated, so they are cut in their own frame (carve cut_rotated)."""
    g = Geo(os.path.join(RES, 'geo/m3h/uragaanremaster.geo.json'))
    if g.has('chest'):
        print('already re-rigged')
        return
    g.add('chest', 'body', [0, 36, -24], after='body')
    g.add('pelvis', 'body', [0, 36, 4], after='chest')
    g.carve('body', 'z', -20, low_to='chest', cut_rotated=True)
    g.carve('body', 'z', 0, high_to='pelvis', cut_rotated=True)
    for b in ('leftarm', 'rightarm'):
        g.reparent(b, 'chest')
    for b in ('leftleg', 'rightleg', 'tail'):
        g.reparent(b, 'pelvis')
    g.reparent('neck', 'chest')
    g.add('neck2', 'neck', [0, 38, -50], after='neck')
    g.carve('neck', 'z', -50, low_to='neck2', cut_rotated=True)
    g.reparent('head', 'neck2')
    g.add('tail_b', 'tail', [0, 36, 50], after='tail')
    g.carve('tail', 'z', 50, high_to='tail_b', cut_rotated=True)
    print('\n'.join(g.log))
    if not check:
        g.save()
        print('saved', g.path)


def blangonga(check):
    """Blangonga (M3H): a snow ape on four pillar limbs with a mane and a two-piece tail. The body turned about the shoulders (pivot z -22), the head hung off
    the root (no neck) and the tail off the body: a three-piece spine (chest: shoulders, arms, mane; body: the waist; pelvis: hips, legs, tail), a two-piece
    neck (empty bones the head rides)."""
    g = Geo(os.path.join(RES, 'geo/m3h/blangongaremaster.geo.json'))
    if g.has('chest'):
        print('already re-rigged')
        return
    g.set_pivot('body', [0, 29, 2])
    g.add('chest', 'body', [0, 29, -10], after='body')
    g.add('pelvis', 'body', [0, 27, 14], after='chest')
    g.carve('body', 'z', -4, low_to='chest')
    g.carve('body', 'z', 12, high_to='pelvis')
    for b in ('mane', 'rightarm', 'leftarm'):
        g.reparent(b, 'chest')
    for b in ('rightleg', 'leftleg', 'tail'):
        g.reparent(b, 'pelvis')
    g.add('neck', 'chest', [0, 31, -22], after='chest')
    g.add('neck2', 'neck', [0, 30, -27], after='neck')
    g.reparent('head', 'neck2')
    print('\n'.join(g.log))
    if not check:
        g.save()
        print('saved', g.path)


def _spine(model, piv, chest, pelvis, cut_lo, cut_hi, arms, hinds, neck, neck2=None, head='head', rot=True, check=False, extra=None):
    """0.269: the three-piece spine + neck every M3H beast gets (chest: shoulders and arms; body: the waist; pelvis: hips, legs, tail), then the head on
    the neck chain. Shared by the beasts added in 0.269 (each recipe below is just its numbers)."""
    g = Geo(os.path.join(RES, 'geo/m3h/%s.geo.json' % model))
    if g.has('chest'):
        print('already re-rigged')
        return
    g.set_pivot('body', piv)
    g.add('chest', 'body', chest, after='body')
    g.add('pelvis', 'body', pelvis, after='chest')
    g.carve('body', 'z', cut_lo, low_to='chest', cut_rotated=rot)
    g.carve('body', 'z', cut_hi, high_to='pelvis', cut_rotated=rot)
    for b in arms:
        g.reparent(b, 'chest')
    for b in hinds:
        g.reparent(b, 'pelvis')
    if g.has('neck'):
        g.reparent('neck', 'chest')
    else:
        g.add('neck', 'chest', neck, after='chest')
    last = 'neck'
    if neck2:
        g.add('neck2', 'neck', neck2, after='neck')
        last = 'neck2'
    g.reparent(head, last)
    if extra:
        extra(g)
    print('\n'.join(g.log))
    if not check:
        g.save()
        print('saved', g.path)


def zamtrios(check):
    """Zamtrios (M3H): a shark-headed frog wyvern on four limbs; the head and body hung off one pivot at the shoulders (z -27), no neck."""
    def ex(g):   # its puff-up swells the trunk: the waist's and chest's cubes in leaf bones of their own (a bone's scale reaches its children: the legs)
        for src, leaf, piv in (('body', 'belly', [0, 31, 0]), ('chest', 'chest_puff', [0, 31, -14])):
            g.add(leaf, src, piv, after=src)
            while g.bone(src).get('cubes'):
                g.move_cube(src, 0, leaf)
    _spine('zamtriosremaster', [0, 31, 0], [0, 31, -14], [0, 27, 14], -8, 8, ('leftarm', 'rightarm', 'bodyicearmor'), ('leftleg', 'rightleg', 'tail1'),
           [0, 31, -24], [0, 30, -29], check=check, extra=ex)


def rhenokaika(check):
    """Rhenokaika (M3H): a horned, spined quadruped; the neck and head siblings of the body under the root."""
    def ex(g):
        g.set_pivot('neck', [0, 33, -10])
        # its knees sat 3-4 px under the hips (a 3 px thigh on a 16 px shin: the IK knee flipped through straight, PITFALLS P9): moved down to
        # where the thigh and shin cubes overlap
        for side in ('left', 'right'):
            x = g.bone('lower%sleg' % side)['pivot'][0]
            g.set_pivot('lower%sleg' % side, [x, 23, 29.84383])
            x = g.bone('lower%sarm' % side)['pivot'][0]
            g.set_pivot('lower%sarm' % side, [x, 19, -2.15617])
    _spine('rhenokaikaremaster', [0, 34, 10], [0, 34, -6], [0, 34, 26], 0, 22, ('leftarm', 'rightarm'), ('leftleg', 'rightleg', 'tail'),
           None, [0, 33, -19], check=check, extra=ex)


def bulldrome(check):
    """Bulldrome (M3H): the great boar. One body bone, head and tail siblings under the root."""
    _spine('bulldrome', [0, 22.5, 0], [0, 22.5, -8], [0, 21, 10], -4, 6, ('leftarm', 'rightarm'), ('leftleg', 'rightleg', 'tail'),
           [0, 24, -12], None, check=check)


def bullfango(check):
    """Bullfango (M3H): the small boar, Bulldrome's model at a smaller scale."""
    _spine('bullfangoremaster', [0, 15, 0], [0, 15, -6], [0, 14, 7], -3, 5, ('leftarm', 'rightarm'), ('leftleg', 'rightleg', 'tail'),
           [0, 16, -8], None, check=check)


def popo(check):
    """Popo (M3H): the woolly herbivore; body (front) and lowerbody (rear) already split; the head hangs off the root: a neck under the body carries it."""
    g = Geo(os.path.join(RES, 'geo/m3h/poporemaster.geo.json'))
    if g.has('neck'):
        print('already re-rigged')
        return
    g.add('neck', 'body', [0, 24, -24], after='body')
    g.reparent('head', 'neck')
    print('\n'.join(g.log))
    if not check:
        g.save()
        print('saved', g.path)


def _neck_onto_body(model, body='body', neck='neck', head='head'):
    g = Geo(os.path.join(RES, 'geo/m3h/%s.geo.json' % model))
    if g.bone(head).get('parent') == neck:
        print('already re-rigged')
        return None
    g.reparent(neck, body)
    g.reparent(head, neck)
    return g


def plesioth(check):
    """Plesioth (M3H): the neck and head hung off the root beside the body: a lunge or a rear left the head behind. Neck under the body, head on it."""
    g = _neck_onto_body('plesiothremaster')
    if g:
        print('\n'.join(g.log))
        if not check:
            g.save()


def somnacanth(check):
    """Somnacanth (M3H): the same as Plesioth (neck and head beside the body under `somna`)."""
    g = _neck_onto_body('somnacanthremaster')
    if g:
        print('\n'.join(g.log))
        if not check:
            g.save()


# ---- 0.270: the Unnamed Monster beasts (Zinogre is the pilot: zinogre() above). Same rig as every beast: a three-piece spine (chest: shoulders,
# fore limbs, neck; body: the waist; pelvis: hips, hind legs, tail), the head on a neck chain, every limb riding the spine (the mod hung them off the root).

def _um(model):
    g = Geo(os.path.join(RES, 'geo/um/%s.geo.json' % model))
    return None if g.has('chest') or g.has('neck2') else g


def _done(g, check):
    print('\n'.join(g.log))
    if not check:
        g.save()
        print('saved', g.path)


def barroth(check):
    """Barroth (UM; Jade Barroth shares it): a two-legged brute wyvern with a crowned, mud-caked head and small fore arms. Its legs hung off the root
    (bone2/bone3): no hip motion reached them. The body (shoulders to waist) turned about the shoulders: now about the waist, with a chest."""
    g = _um('barroth')
    if not g:
        return print('already re-rigged')
    g.set_pivot('body', [0, 33, -10])
    g.add('chest', 'body', [0, 38, -22], after='body')
    g.carve('body', 'z', -22, low_to='chest')
    for b in ('neck', 'left_arm', 'right_arm'):
        g.reparent(b, 'chest')
    for b in ('bone2', 'bone3'):
        g.reparent(b, 'body2')
    g.add('neck2', 'neck', [0, 43, -33], after='neck')
    g.carve('neck', 'z', -33, low_to='neck2')
    g.reparent('head', 'neck2')
    _done(g, check)


def great_girros(check):
    """Great Girros (UM): a fanged-wyvern quadruped. Neck and all four legs hung off the root; one-bone fore legs (cut at the elbow here, so the paws
    plant); the neck in two (head on neck2). The front of the trunk (`bone`) is the chest, `body2` the pelvis."""
    g = _um('great_girros')
    if not g:
        return print('already re-rigged')
    for b in ('neck', 'front_left_leg', 'front_right_leg'):
        g.reparent(b, 'bone')
    for b in ('back_left_leg', 'back_right_leg'):
        g.reparent(b, 'body2')
    g.set_pivot('bone', [0, 26, -4])
    for side, x in (('left', 7), ('right', -7)):
        g.add('front_%s_leg2' % side, 'front_%s_leg' % side, [x, 12, -14], after='front_%s_leg' % side)
        g.carve('front_%s_leg' % side, 'y', 12, low_to='front_%s_leg2' % side)
    g.add('neck2', 'neck', [0, 28, -28.5], after='neck')
    g.carve('neck', 'z', -28.5, low_to='neck2')
    g.reparent('head', 'neck2')
    _done(g, check)


def great_jagras(check):
    """Great Jagras (UM): a big-bellied lizard on four sprawled legs (it swallows prey whole and swells: `inflation`). Neck and legs hung off the root."""
    g = _um('great_jagras')
    if not g:
        return print('already re-rigged')
    g.add('chest', 'body', [0, 28, -10], after='body')
    g.carve('body', 'z', -10, low_to='chest', cut_rotated=True)
    for b in ('neck', 'front_left_leg', 'front_right_leg'):
        g.reparent(b, 'chest')
    for b in ('back_left_leg', 'back_right_leg'):
        g.reparent(b, 'body2')
    _done(g, check)


def jyuratodus(check):
    """Jyuratodus (UM): a two-legged mud-swimming piscine wyvern, fin-arms. Neck, legs and arms hung off the root; one body bone."""
    g = _um('jyuratodus')
    if not g:
        return print('already re-rigged')
    g.set_pivot('body', [0, 36, -4])
    g.add('chest', 'body', [0, 38, -16], after='body')
    g.add('pelvis', 'body', [0, 38, 6], after='chest')
    g.carve('body', 'z', -16, low_to='chest')
    g.carve('body', 'z', 6, high_to='pelvis')
    for b in ('neck', 'left_arm', 'right_arm', 'front_left_body_fin', 'front_right_body_fin'):
        g.reparent(b, 'chest')
    for b in ('left_leg', 'right_leg', 'tail', 'back_left_body_fin', 'back_right_body_fin'):
        g.reparent(b, 'pelvis')
    g.add('neck2', 'neck', [0, 41, -37], after='neck')
    g.carve('neck', 'z', -37, low_to='neck2')
    g.reparent('head', 'neck2')
    _done(g, check)


if __name__ == '__main__':
    if len(sys.argv) < 2 or sys.argv[1] not in ('anjanath', 'nargacuga', 'nargacuga2', 'zinogre', 'rathalos', 'khezu', 'barioth', 'barioth2', 'arzuros', 'basarios', 'blangonga', 'tetsucabra', 'uragaan', 'zamtrios', 'rhenokaika', 'bulldrome', 'bullfango', 'popo', 'plesioth', 'somnacanth', 'barroth', 'great_girros', 'great_jagras', 'jyuratodus'):
        print(__doc__)
        sys.exit(1)
    globals()[sys.argv[1]]('--check' in sys.argv)
