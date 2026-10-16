#!/usr/bin/env python3
"""The Possessed Paladin's own clips, retargeted onto the player (for Player Animator), so a player with his blade moves as he does.

  python tools/paladin_retarget.py preview <anim> [times...]   Blockbench (MCP on :3000) sheet: him and the player side by side
  (used by gen_power_anims.py: ANIMS -> Player Animator animations)

How: his model (java_model_geo.py's tools/.cache/paladin.geo.json) is posed by his clip (paladin_anims.py) with forward kinematics in
Java model space (y down, -z ahead), every tick. Relative to his root:
  * right arm: from his shoulder to his grip, rolled so the player's held blade points where his blade points;
  * left arm: shoulder to hand, rolled as his forearm; legs: hip to ankle, rolled as the thigh;
  * torso and head: his body's and head's turn; the player's whole body: his root's turn (rolls, spins, flips) and its rise.
Each is turned into the Java ModelPart angles (Rz*Ry*Rx, degrees) Player Animator applies, unwrapped so spins stay spins.
A clip is played at SPEED x his pace; the server's beats use the same factor (beat(t) = round(t * SPEED)).
"""
import json
import math
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import paladin_anims as P  # noqa: E402

GEO = os.path.join(HERE, '.cache', 'paladin.geo.json')
TICK = 0.05
POS_SCALE = 0.8   # his rise and fall, at a player's size


# ------------------------------------------------------------------ small linear algebra (3x3 lists)
def mm(a, b):
    return [[sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)] for i in range(3)]


def mv(a, v):
    return [sum(a[i][k] * v[k] for k in range(3)) for i in range(3)]


def tr(a):
    return [[a[j][i] for j in range(3)] for i in range(3)]


def rx(d):
    c, s = math.cos(math.radians(d)), math.sin(math.radians(d))
    return [[1, 0, 0], [0, c, -s], [0, s, c]]


def ry(d):
    c, s = math.cos(math.radians(d)), math.sin(math.radians(d))
    return [[c, 0, s], [0, 1, 0], [-s, 0, c]]


def rz(d):
    c, s = math.cos(math.radians(d)), math.sin(math.radians(d))
    return [[c, -s, 0], [s, c, 0], [0, 0, 1]]


def rot(x, y, z):
    """A Java ModelPart's rotation: rotationZYX(z, y, x), so x is applied first."""
    return mm(rz(z), mm(ry(y), rx(x)))


def euler(m):
    """Back to ModelPart angles (degrees)."""
    y = math.degrees(math.asin(max(-1.0, min(1.0, -m[2][0]))))
    x = math.degrees(math.atan2(m[2][1], m[2][2]))
    z = math.degrees(math.atan2(m[1][0], m[0][0]))
    return [x, y, z]


def norm(v):
    n = math.sqrt(sum(c * c for c in v)) or 1.0
    return [c / n for c in v]


def sub(a, b):
    return [a[i] - b[i] for i in range(3)]


def cross(a, b):
    return [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]]


def dot(a, b):
    return sum(a[i] * b[i] for i in range(3))


def frame_ahead(ahead, down):
    """The rotation whose -z is exactly {@code ahead}, with +y as near {@code down} as that allows (the blade first, the arm after)."""
    zv = [-c for c in norm(ahead)]
    d = sub(down, [dot(down, zv) * c for c in zv])
    if math.sqrt(dot(d, d)) < 1e-4:
        d = [0, 1, 0]
    yv = norm(d)
    xv = cross(yv, zv)
    return [[xv[i], yv[i], zv[i]] for i in range(3)]


def frame(down, ahead):
    """The rotation whose +y is {@code down} and whose -z is {@code ahead} (made square to it)."""
    yv = norm(down)
    a = sub(ahead, [dot(ahead, yv) * c for c in yv])
    if math.sqrt(dot(a, a)) < 1e-4:
        a = [0, 0, -1]
    zv = [-c for c in norm(a)]
    xv = cross(yv, zv)
    return [[xv[i], yv[i], zv[i]] for i in range(3)]


# ------------------------------------------------------------------ his rig
class Rig:
    def __init__(self):
        g = json.load(open(GEO))['minecraft:geometry'][0]
        self.bones = {}
        for b in g['bones']:
            pb = b['pivot']
            rb = b.get('rotation') or [0, 0, 0]
            self.bones[b['name']] = {
                'parent': b.get('parent'),
                'pivot': [-pb[0], 24 - pb[1], pb[2]],
                'rest': [-rb[0], -rb[1], rb[2]],
                'cubes': [[[-(c['origin'][0] + dx * c['size'][0]), 24 - (c['origin'][1] + dy * c['size'][1]), c['origin'][2] + dz * c['size'][2]]
                           for dx in (0, 1) for dy in (0, 1) for dz in (0, 1)] for c in b.get('cubes', [])],
            }
        self.order = [b['name'] for b in g['bones']]
        # the blade: its tip (the sword's corner furthest from the grip), in SoulGreatSword's own frame
        world = self.pose({})
        grip = world['sword'][1]
        best, tip = -1, None
        for name in self.order:
            if not self._under(name, 'SoulGreatSword'):
                continue
            m, o = world[name]
            piv = self.bones[name]['pivot']
            for cube in self.bones[name]['cubes']:
                for corner in cube:
                    # cube corners are given unrotated: carried by the bone's rotation about its pivot
                    at = [o[i] + mv(m, sub(corner, piv))[i] for i in range(3)]
                    d = sub(at, grip)
                    if dot(d, d) > best:
                        best, tip = dot(d, d), at
        m, o = world['SoulGreatSword']
        self.tip_local = mv(tr(m), sub(tip, o))
        self.rest_world = world

    def _under(self, name, anc):
        while name:
            if name == anc:
                return True
            name = self.bones[name]['parent']
        return False

    def pose(self, chans):
        """{bone: (rot add, pos add)} -> {bone: (world rotation, world pivot)} in Java model space."""
        out = {}
        for name in self.order:
            b = self.bones[name]
            r_add, p_add = chans.get(name, ([0, 0, 0], [0, 0, 0]))
            r = rot(*[b['rest'][i] + r_add[i] for i in range(3)])
            if b['parent']:
                pm, po = out[b['parent']]
                off = sub(b['pivot'], self.bones[b['parent']]['pivot'])
                off = [off[i] + p_add[i] for i in range(3)]
                o = [po[i] + mv(pm, off)[i] for i in range(3)]
                m = mm(pm, r)
            else:
                o = [b['pivot'][i] + p_add[i] for i in range(3)]
                m = r
            out[name] = (m, o)
        return out


def sample(clip, t):
    """His clip's channels at time t: {bone: (rot add, pos add (Java: y down))}."""
    _, _, bones = clip
    out = {}
    for bone, chans in bones.items():
        r = _interp(chans.get('rotation'), t) or [0, 0, 0]
        p = _interp(chans.get('position'), t) or [0, 0, 0]
        out[bone] = (r, [p[0], -p[1], p[2]])
    return out


def _interp(pts, t):
    if not pts:
        return None
    if t <= pts[0][0]:
        return list(pts[0][1])
    if t >= pts[-1][0]:
        return list(pts[-1][1])
    for i in range(len(pts) - 1):
        t0, v0, _ = pts[i]
        t1, v1, mode = pts[i + 1]
        if t0 <= t <= t1:
            k = 0 if t1 == t0 else (t - t0) / (t1 - t0)
            if pts[i][2] == 'catmullrom':
                vm = pts[i - 1][1] if i > 0 else v0
                vp = pts[i + 2][1] if i + 2 < len(pts) else v1
                return [_cat(vm[c], v0[c], v1[c], vp[c], k) for c in range(3)]
            return [v0[c] + (v1[c] - v0[c]) * k for c in range(3)]
    return list(pts[-1][1])


def _cat(p0, p1, p2, p3, t):
    return 0.5 * (2 * p1 + (-p0 + p2) * t + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t * t + (-p0 + 3 * p1 - 3 * p2 + p3) * t * t * t)


# ------------------------------------------------------------------ him -> the player, one moment
def player_pose(rig, clip, t, side=1):
    ch = sample(clip, t)
    w = rig.pose(ch)
    # the player's whole body is his hips (Player Animator turns the body about a point 0.7 up, as near his hips as makes no odds):
    # rolls, flips and leaps; his upper body's turn on the hips goes to it too (a player's arms hang off fixed shoulders)
    hm, ho = w['lowerbody']
    fwd = mv(tr(hm), mv(w['body'][0], [0, 0, -1]))
    yaw = math.degrees(math.atan2(-fwd[0], -fwd[2]))
    ref = mm(hm, ry(yaw))
    inv = tr(ref)
    ro = ho

    def rel(p):
        return mv(inv, sub(p, ro))

    def relm(name):
        return mm(inv, w[name][0])

    out = {}
    # right arm: shoulder to grip; the held blade (the player's arm -z) along his blade
    sh, grip = rel(w['rightArm'][1]), rel(w['sword'][1])
    sm, so = w['SoulGreatSword']
    tip = rel([so[i] + mv(sm, rig.tip_local)[i] for i in range(3)])
    out['right_arm'] = euler(frame_ahead(sub(tip, grip), sub(grip, sh)))
    # left arm: shoulder to the end of the forearm, rolled as the forearm
    lsh, lhand = rel(w['leftArm'][1]), rel(w['dagger'][1])
    out['left_arm'] = euler(frame(sub(lhand, lsh), mv(relm('lowerarm'), [0, 0, -1])))
    for leg, shin, key in (('rightLeg', 'lowerlegright', 'right_leg'), ('leftLeg', 'lowerleg', 'left_leg')):
        hip = rel(w[leg][1])
        sm2, so2 = w[shin]
        ankle = rel([so2[i] + mv(sm2, [0, 5, 0])[i] for i in range(3)])
        out[key] = euler(frame(sub(ankle, hip), mv(relm(leg), [0, 0, -1])))
    # a player's parts are not joined: a torso turned far off its hips, or a leg twisted, opens gaps. The torso keeps a lean (what is
    # beyond it stays with the whole body's turn), the legs a stride, the head a glance
    out['torso'] = euler(relm('body'))
    out['head'] = euler(mm(tr(relm('body')), relm('head')))   # the head as it turns on the body
    out['head'] = [out['head'][i] + (out['torso'][i] if i == 0 else 0) for i in range(3)]
    out = clamp(out)
    # Player Animator turns the body Rz Ry Rx in the world, its x and y read negated: the same numbers as a Java part's angles
    out['body'] = euler(ref)
    out['body_pos'] = [0, -(ho[1] - rig.rest_world['lowerbody'][1][1]) * POS_SCALE, 0]   # rise only: the server moves the player
    return out


LIMITS = {'torso': ((-25, 30), (-20, 20), (-15, 15)), 'head': ((-45, 45), (-50, 50), (-25, 25)),
          'right_leg': ((-100, 60), (-25, 25), (-5, 35)), 'left_leg': ((-100, 60), (-25, 25), (-35, 5))}


def wrap(a):
    return (a + 180) % 360 - 180


def clamp(pose):
    for k, lim in LIMITS.items():
        x, y, z = pose[k]
        # of the two ZYX solutions, the smaller turn
        a, b = [wrap(x), wrap(y), wrap(z)], [wrap(x + 180), wrap(180 - y), wrap(z + 180)]
        v = min((a, b), key=lambda c: sum(t * t for t in c))
        pose[k] = [max(lo, min(hi, t)) for t, (lo, hi) in zip(v, lim)]
    return pose


def unwrap(series, branches=True):
    """Each frame's angles made continuous with the last: whole turns added, and of the two ZYX solutions the nearer one."""
    out, prev = [], None
    for v in series:
        if prev is not None:
            cands = [v, [v[0] + 180, 180 - v[1], v[2] + 180]] if branches else [v]
            best = None
            for c in cands:
                c = [c[i] + 360 * round((prev[i] - c[i]) / 360) for i in range(3)]
                d = sum((c[i] - prev[i]) ** 2 for i in range(3))
                if best is None or d < best[0]:
                    best = (d, c)
            v = best[1]
        out.append(v)
        prev = v
    return out


def retarget(parts, speed, hold=0.0, tail=0.35):
    """{@code parts}: [(clip key, field, start s, end s)] played one after another at {@code speed}; {@code hold}: seconds the last
    frame is held; {@code tail}: seconds to ease back to rest. -> (length, {bone: [(t, [x, y, z])]})."""
    rig = RIG()
    frames = []
    for key, field, a, b in parts:
        clip = P.parse(key, field)
        end = clip[0] if b is None else b
        t = a
        while t <= end + 1e-6:
            frames.append(player_pose(rig, clip, t))
            t += TICK * speed
    for _ in range(int(round(hold / TICK))):
        frames.append(frames[-1])
    keys = ['right_arm', 'left_arm', 'right_leg', 'left_leg', 'torso', 'head', 'body', 'body_pos']
    tracks = {k: unwrap([f[k] for f in frames], k != 'body') if k != 'body_pos' else [f[k] for f in frames] for k in keys}
    n = len(frames)
    length = round((n - 1) * TICK + tail, 2)
    out = {k: [(round(i * TICK, 2), [round(c, 2) for c in v]) for i, v in enumerate(tracks[k])] for k in keys}
    # back to rest: the body's turn to its nearest whole turn, so a spin does not unwind
    for k in keys:
        last = out[k][-1][1]
        rest = [360 * round(c / 360) for c in last] if k == 'body' else [0, 0, 0]
        out[k].append((length, rest))
    return length, out


_RIG = None


def RIG():
    global _RIG
    if _RIG is None:
        _RIG = Rig()
    return _RIG


# ------------------------------------------------------------------ Blockbench: him and the player, side by side
def preview(name, times):
    import bb_mcp
    from PIL import Image, ImageDraw
    sys.path.insert(0, HERE)
    import gen_power_anims as G
    spec = G.RETARGET[name]
    length, tracks = retarget(*spec[:1], speed=spec[1], hold=spec[2] if len(spec) > 2 else 0)
    clip_parts = spec[0]

    def ev(js):
        out = bb_mcp.tool('risky_eval', {'code': js})
        if out.startswith('[isError]') or out.startswith('ERROR'):
            raise RuntimeError(out[:800])
        return out

    ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')
    bb_mcp.tool('create_project', {'name': 'paladin_retarget', 'format': 'free'})
    geo = json.load(open(GEO))['minecraft:geometry'][0]
    steve = [
        ('p_body', None, [0, 11.2, 0], []),
        ('p_torso', 'p_body', [0, 24, 0], [([-4, 12, -2], [8, 12, 4])]),
        ('p_head', 'p_body', [0, 24, 0], [([-4, 24, -4], [8, 8, 8])]),
        ('p_right_arm', 'p_body', [-5, 22, 0], [([-8, 12, -2], [4, 12, 4]), ([-6.5, 12, -32], [1, 1, 30])]),
        ('p_left_arm', 'p_body', [5, 22, 0], [([4, 12, -2], [4, 12, 4])]),
        ('p_right_leg', 'p_body', [-1.9, 12, 0], [([-3.9, 0, -2], [4, 12, 4])]),
        ('p_left_leg', 'p_body', [1.9, 12, 0], [([-0.1, 0, -2], [4, 12, 4])]),
    ]
    data = {'paladin': [{'name': b['name'], 'parent': b.get('parent'), 'origin': [b['pivot'][0] + 30, b['pivot'][1], b['pivot'][2]],
                         'rotation': b.get('rotation') or [0, 0, 0],
                         'cubes': [{'from': [c['origin'][0] + 30, c['origin'][1], c['origin'][2]], 'size': c['size'], 'rot': c.get('rotation'),
                                    'pivot': [c['pivot'][0] + 30, c['pivot'][1], c['pivot'][2]] if c.get('pivot') else None} for c in b.get('cubes', [])]}
                        for b in geo['bones'] if not any(w in b['name'] for w in ('Wing', 'cape', 'lower_r1', 'shield', 'trident', 'dagger', 'cube_r4', 'cube_r5', 'cube_r6', 'cube_r7', 'cube_r8', 'cube_r9', 'cube_r10', 'cube_r11'))],
            # the player in the same sense as his converted model (java_model_geo.py turns Java's x over): mirrored in x
            'player': [{'name': n, 'parent': p, 'origin': [-o[0], o[1], o[2]], 'rotation': [0, 0, 0],
                        'cubes': [{'from': [-(f[0] + sz[0]), f[1], f[2]], 'size': sz} for f, sz in cs]} for n, p, o, cs in steve]}
    ev('var G = {}; var D = %s; [].concat(D.paladin, D.player).forEach(p => { var g = new Group({name: p.name, origin: p.origin, rotation: p.rotation}).init(); '
       'G[p.name] = g; if (p.parent && G[p.parent]) g.addTo(G[p.parent]); p.cubes.forEach(c => { var cu = new Cube({name: p.name, from: c.from, '
       'to: [c.from[0] + c.size[0], c.from[1] + c.size[1], c.from[2] + c.size[2]], origin: c.pivot || p.origin, rotation: c.rot || [0, 0, 0], color: p.name.startsWith("p_") ? 1 : (p.name.match(/Sword|bone|cube_r[123]$/) ? 4 : 7)}); '
       'cu.addTo(g).init(); }); }); Canvas.updateAll(); Cube.all.length' % json.dumps(data))
    # his clip (Bedrock sense: rotation x, y negated; position x negated), at the player's pace
    speed = spec[1]
    kf = {}
    t0 = 0.0
    for key, field, a, b in clip_parts:
        clip = P.parse(key, field)
        end = clip[0] if b is None else b
        for bone, chans in clip[2].items():
            for ch, pts in chans.items():
                if ch == 'scale':
                    continue
                for t, v, it in pts:
                    if a - 1e-6 <= t <= end + 1e-6:
                        val = [-v[0], -v[1], v[2]] if ch == 'rotation' else [-v[0], v[1], v[2]]
                        kf.setdefault(bone, []).append({'channel': ch, 'time': round(t0 + (t - a) / speed, 3), 'interpolation': it,
                                                        'data_points': [dict(zip('xyz', val))]})
        t0 += (end - a) / speed
    names = {'right_arm': 'p_right_arm', 'left_arm': 'p_left_arm', 'right_leg': 'p_right_leg', 'left_leg': 'p_left_leg', 'torso': 'p_torso',
             'head': 'p_head', 'body': 'p_body'}
    for k, g in names.items():
        for t, v in tracks[k]:
            val = [-v[0], -v[1], v[2]]
            kf.setdefault(g, []).append({'channel': 'rotation', 'time': t, 'interpolation': 'linear', 'data_points': [dict(zip('xyz', val))]})
    for t, v in tracks['body_pos']:
        kf.setdefault('p_body', []).append({'channel': 'position', 'time': t, 'interpolation': 'linear', 'data_points': [dict(zip('xyz', v))]})
    ev('var a = new Animation({name: "cmp", length: %s, loop: "once"}).add(); var K = %s; for (var b in K) { var g = Group.all.find(g => g.name == b); '
       'if (!g) continue; var an = a.getBoneAnimator(g); K[b].forEach(k => an.addKeyframe(k)); } true' % (length, json.dumps(kf)))
    vid = 'rt_view'
    try:
        bb_mcp.tool('delete_offscreen_view', {'id': vid})
    except Exception:
        pass
    bb_mcp.tool('create_offscreen_view', {'id': vid, 'width': 300, 'height': 300, 'antialias': False, 'copy_view': 'none'})
    cams = [[float(x) for x in v.split(',')] for v in os.environ.get('VIEW', '15,28,-150;150,28,0').split(';')]
    tiles = []
    for t in times:
        ev('Modes.options.animate.select(); var a = Animation.all.find(a => a.name == "cmp"); a.select(); Timeline.setTime(%f); '
           'Animator.showDefaultPose(); for (var u in a.animators) a.animators[u].displayFrame(1); true' % t)
        for cam in cams:
            for who, show in (('him', 'paladin'), ('player', 'player')):
                ev('Group.all.forEach(g => { g.visibility = (g.name.startsWith("p_") == %s); }); Cube.all.forEach(c => { c.visibility = '
                   '(c.name.startsWith("p_") == %s); }); Canvas.updateVisibility(); true' % (('true',) * 2 if show == 'player' else ('false',) * 2))
                off = 0 if show == 'player' else 30
                pos = [cam[0] + off, cam[1], cam[2]]
                out = bb_mcp.tool('set_camera_angle', {'view': vid, 'position': pos, 'target': [off, 18, 0], 'projection': 'perspective'})
                img = next(Image.open(l[6:]).convert('RGBA') for l in out.splitlines() if l.startswith('IMAGE '))
                tiles.append(('%s %s %.2fs' % (name, who, t), img))
    tw, th = tiles[0][1].size
    cols = len(cams) * 4
    im = Image.new('RGBA', (tw * cols, th * ((len(tiles) + cols - 1) // cols)), (24, 24, 28, 255))
    d = ImageDraw.Draw(im)
    for i, (label, img) in enumerate(tiles):
        x, y = (i % cols) * tw, (i // cols) * th
        im.alpha_composite(img, (x, y))
        d.text((x + 6, y + 4), label, fill=(255, 210, 90, 255))
    out = os.path.join(os.environ.get('OUT', '/tmp'), 'retarget_%s.png' % name)
    im.save(out)
    print(out)


if __name__ == '__main__':
    if sys.argv[1] == 'preview':
        preview(sys.argv[2], [float(t) for t in sys.argv[3:]] or [0.5, 1.0, 1.5, 2.0])
