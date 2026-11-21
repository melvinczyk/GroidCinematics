"""The beast gate: every clip of a re-rigged beast against the mod's own, in pure Python (no Blockbench, seconds per beast).

    python tools/beast_fidelity.py m3h/nargacugaremaster [clip ...]       # every clip (or the named ones); exit 1 on any FAIL
    python tools/beast_fidelity.py --all                                   # every beast with a snapshot in tools/refs/rig_src
    python tools/beast_fidelity.py m3h/uragaanremaster --src               # the same numbers for the mod's own file on its own rig (the baseline)

Why (owner, 2026-11-15, after the third redo): the body sat low, legs spun 360 degrees, Nargacuga's head went into the ground, every g_down_struggle
floated on its side, and the jerk audit passed all of it. This measures what the owner looks at, every frame, with the real cubes (cube rotations included):

  UNDER   the lowest point of any cube below the ground (px; the ground is the rest pose's lowest point). FAIL over 2 px, or over the mod's own clip of
          the same name + 1 px (an original that already dips is canon).
  HEAD    the same for the head/jaw/neck cubes alone. FAIL over 1 px (a head in the floor reads worst of all).
  FLOAT   lying clips (sleep, down, knockdown, rest, death, last stand, exhausted): the BODY's lowest point (body/chest/pelvis cubes) above the
          ground at the clip's held end. FAIL over 4 px. (Not the lowest point of any cube: a leg stuck out sideways touched the ground while the body
          hovered 10-60 px up, and bb_ground_fix --float was satisfied.)
  LOW     a standing loop (idle, walk, run, g_* gaits and idles): the body bone's mean height against the mod's own idle. FAIL lower than 3 px.
  SPIN    a limb rotation channel spanning more than 200 degrees in one clip (a full turn hidden by the rate limit). FAIL.

Docs: docs/beasts/BASE_CLIPS.md ("The gate"). Run it after every generation (tools/regen_beast.py does) and before showing anything.
"""
import json, math, os, re, sys
import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'groidcinematics')
SRC = os.path.join(HERE, 'refs', 'rig_src')
LIMB = re.compile(r'leg|foot|arm|hand|knee|shin|thigh|paw|wrist|ankle|toe', re.I)
HEADB = re.compile(r'^(head|jaw|neck\d*|neck2|skull|mouth|horn)', re.I)
LYING = re.compile(r'sleep|down|knockdown|rest_down|death', re.I)   # (last_stand and exhausted stand: not lying)
CANON = {'sprint': 'run', 'g_knockdown': 'death', 'g_down_struggle': 'death', 'g_get_up': 'death', 'g_death': 'death',
         'g_rest_down': 'sleep', 'g_sleep': 'sleep', 'g_wake': 'sleep', 'roll_start': 'leap', 'roll_loop': 'leap', 'roll_end': 'leap'}
EXEMPT = re.compile(r'^roll_')   # cut from the mod's own spinning ball (leap): sampled at other phases of the same spin, judged by eye, not by UNDER/HEAD   # restore_base_clips.py builds these from the mod's
STAND = re.compile(r'^(idle|walk|run|sprint|g_(walk|run|sprint|idle|trot|prowl|gallop|circle_[lr]|strafe_[lr]|back|turn_[lr]|idle_\w+|wade|limp_\w+))$')


def unprefix(A):
    """0.269: a file whose clips are all named `animation.<beast>.<clip>` (the UM beasts: Zinogre) -> (prefix, {clip: data}) with the SAME data
    objects, so the tools' name rules (LYING, STEPLOOP, CANON...) see the bare names. reprefix() puts the names back."""
    ks = list(A)
    m = re.match(r'^(animation\.[^.]+\.)', ks[0]) if ks else None
    if not m or not all(k.startswith(m.group(1)) for k in ks):
        return '', A
    p = m.group(1)
    return p, {k[len(p):]: v for k, v in A.items()}


# 0.269: beasts whose mod slots (attacks, roar) hold OUR clips by design: only these names are the mod's own (restore_base_clips.ONLY)
MOD_ONLY = {'zinogre': ('idle', 'walk', 'sprint', 'sleep')}


def mod_clip(name, k, S):
    """Whether clip k (bare name) is the mod's own, played as drawn: never ground-fixed, de-snapped or twin-normalised."""
    return k in S and not k.startswith('g_') and k in MOD_ONLY.get(name, (k,))


def reprefix(p, A):
    return {p + k: v for k, v in A.items()} if p else A


def num(e):
    try:
        return float(e)
    except (TypeError, ValueError):
        return 0.0


def vec(e):
    if isinstance(e, list):
        return np.array([num(x) for x in e[:3]])
    if isinstance(e, dict):
        for k in ('vector', 'post', 'pre'):
            if k in e:
                return vec(e[k])
    f = num(e)
    return np.array([f, f, f])


def track(e):
    if isinstance(e, dict) and not any(k in e for k in ('vector', 'post', 'pre')):
        ks = []
        for k, v in e.items():
            try:
                ks.append((float(k), vec(v)))
            except ValueError:
                pass
        ks.sort(key=lambda x: x[0])
        if ks:
            return ks
    return [(0.0, vec(e))]


def at(tr, t):
    if t <= tr[0][0] or len(tr) == 1:
        return tr[0][1]
    for i in range(1, len(tr)):
        if t < tr[i][0]:
            k = (t - tr[i - 1][0]) / max(1e-6, tr[i][0] - tr[i - 1][0])
            return tr[i - 1][1] * (1 - k) + tr[i][1] * k
    return tr[-1][1]


def T(v):
    m = np.eye(4)
    m[:3, 3] = v
    return m


def R(axis, a):
    c, s = math.cos(a), math.sin(a)
    m = np.eye(4)
    if axis == 'x': m[1, 1] = c; m[1, 2] = -s; m[2, 1] = s; m[2, 2] = c
    if axis == 'y': m[0, 0] = c; m[0, 2] = s; m[2, 0] = -s; m[2, 2] = c
    if axis == 'z': m[0, 0] = c; m[0, 1] = -s; m[1, 0] = s; m[1, 1] = c
    return m


def rot3(r):
    return R('z', r[2]) @ R('y', r[1]) @ R('x', r[0])


class Model:
    """Bones in px, Bedrock's x flipped (as GeckoLib draws): each cube as its 8 corners in its bone's space (cube rotation applied)."""

    def __init__(self, geo):
        g = json.load(open(geo))['minecraft:geometry'][0]
        self.bones = {}
        for b in g['bones']:
            p = vec(b.get('pivot', [0, 0, 0]))
            r = vec(b.get('rotation', [0, 0, 0]))
            corners = []
            for c in b.get('cubes', []):
                o, s = vec(c['origin']), vec(c['size'])
                inf = num(c.get('inflate', 0))
                xs = (-(o[0] + s[0] + inf), -(o[0] - inf))
                ys = (o[1] - inf, o[1] + s[1] + inf)
                zs = (o[2] - inf, o[2] + s[2] + inf)
                pts = np.array([[x, y, z, 1.0] for x in xs for y in ys for z in zs])
                if 'rotation' in c:
                    cp = vec(c.get('pivot', [0, 0, 0]))
                    cp = np.array([-cp[0], cp[1], cp[2]])
                    cr = vec(c['rotation'])
                    M = T(cp) @ rot3(np.radians([-cr[0], -cr[1], cr[2]])) @ T(-cp)
                    pts = (M @ pts.T).T
                corners.append(pts)
            self.bones[b['name']] = dict(parent=b.get('parent'), pivot=np.array([-p[0], p[1], p[2]]), rot=np.radians([-r[0], -r[1], r[2]]),
                                         pts=np.vstack(corners) if corners else None)
        self.trunk = {n for n in self.bones if re.match(r'^(body|chest|pelvis|torso|belly|abdomen)$', n) and self.bones[n]['pts'] is not None}
        self.head = set()
        for n in self.bones:   # the head and everything under it
            m = n
            while m is not None:
                if HEADB.match(m):
                    self.head.add(n)
                    break
                m = self.bones[m]['parent']

    def pose(self, clip, t):
        memo = {}
        rot, pos = clip

        def world(n):
            if n in memo:
                return memo[n]
            b = self.bones[n]
            m = world(b['parent']).copy() if b['parent'] in self.bones else np.eye(4)
            r = b['rot'].copy()
            if n in rot:
                v = at(rot[n], t)
                r = r + np.radians([-v[0], -v[1], v[2]])
            if n in pos:
                p = at(pos[n], t)
                m = m @ T([-p[0], p[1], p[2]])
            m = m @ T(b['pivot']) @ rot3(r) @ T(-b['pivot'])
            memo[n] = m
            return m

        return world

    def trunk_low(self, clip, t):
        w = self.pose(clip, t)
        ys = [(w(n) @ self.bones[n]['pts'].T)[1].min() for n in self.trunk]
        return min(ys) if ys else None

    def lows(self, clip, t, hidden):
        w = self.pose(clip, t)
        lo, hlo = 1e9, 1e9
        for n, b in self.bones.items():
            if b['pts'] is None or n in hidden:
                continue
            y = (w(n) @ b['pts'].T)[1].min()
            lo = min(lo, y)
            if n in self.head:
                hlo = min(hlo, y)
        return lo, hlo


def channels(a):
    rot, pos, hidden = {}, {}, set()
    for bn, ch in a.get('bones', {}).items():
        if 'rotation' in ch:
            rot[bn] = track(ch['rotation'])
        if 'position' in ch:
            pos[bn] = track(ch['position'])
        if 'scale' in ch:
            sc = track(ch['scale'])
            if all(abs(v).max() < 1e-3 for _, v in sc):
                hidden.add(bn)   # a hidden prop bone (scale 0)
    return (rot, pos), hidden


def gone(a, model):
    """0.271: t -> True while the beast is hidden (its TOP bone, the root with the most descendants, at scale ~0: the `vis` control; Jyuratodus'
    Mud Dive is gone under the mud): nothing is drawn then, so nothing is judged or lifted then. Prop bones' scales do not count."""
    roots = [n for n, b in model.bones.items() if b['parent'] is None]
    def under(n):
        return sum(1 for m in model.bones if top_of(model, m) == n)
    top = max(roots, key=under) if roots else None
    tops = [bn for bn, ch in a.get('bones', {}).items() if 'scale' in ch and bn == top]
    tr = [track(a['bones'][bn]['scale']) for bn in tops]
    tr = [t for t in tr if any(abs(v).max() > 1e-3 for _, v in t) and any(abs(v).max() < 0.3 for _, v in t)]
    return lambda t: any(abs(at(x, t)).max() < 0.3 for x in tr)


def top_of(model, n):
    while model.bones[n]['parent'] in model.bones:
        n = model.bones[n]['parent']
    return n


def _q(v):
    x, y, z = -math.radians(v[0]), -math.radians(v[1]), math.radians(v[2])
    cx, sx, cy, sy, cz, sz = math.cos(x / 2), math.sin(x / 2), math.cos(y / 2), math.sin(y / 2), math.cos(z / 2), math.sin(z / 2)
    return np.array([cz * cy * cx + sz * sy * sx, cz * cy * sx - sz * sy * cx, cz * sy * cx + sz * cy * sx, sz * cy * cx - cz * sy * sx])


def _qa(p, q):
    return math.degrees(2 * math.acos(min(1.0, abs(float(p @ q)))))


def spin(a):
    """0.269: what is SEEN. Per limb, between each pair of keys, the angle GeckoLib's interpolated Euler path sweeps (sampled 8 times) less the direct
    rotation: a detour over 60 degrees is a flick or a flip (an Euler twin, a gimbal jump). And a limb whose per-axis range passes 200 degrees while
    its y stays clear of gimbal lock (|cos y| > 0.7) winds a real turn. Returns the worst figure, in degrees."""
    worst = 0.0
    for bn, ch in a.get('bones', {}).items():
        if not LIMB.search(bn) or 'rotation' not in ch:
            continue
        tr = track(ch['rotation'])
        if len(tr) < 2:
            continue
        for (t0, v0), (t1, v1) in zip(tr, tr[1:]):
            path, prev = 0.0, _q(v0)
            for i in range(1, 9):
                q = _q(v0 + (v1 - v0) * i / 8)
                path += _qa(prev, q)
                prev = q
            worst = max(worst, path - _qa(_q(v0), _q(v1)) + (200 if path - _qa(_q(v0), _q(v1)) > 60 else 0))
        v = np.array([x for _, x in tr])
        if all(abs(math.cos(math.radians(y))) > 0.7 for y in v[:, 1]):
            worst = max(worst, float((v.max(0) - v.min(0)).max()))
    return worst


STEPLOOP = re.compile(r'^g_(walk|run|sprint|trot|prowl|gallop|back|wade|limp|strafe|turn|circle|idle)')


def snap(a):
    """0.269: a limb that jumps in a stepping loop or an idle: over 15 degrees between keys under 0.05 s apart that its neighbours do not
    share (Tetsucabra's thigh: -61 -> -33 in one 0.02 s key as the IK retry switched step). Returns the worst jump, 0 when none."""
    worst = 0.0
    for bn, ch in a.get('bones', {}).items():
        if not LIMB.search(bn) or 'rotation' not in ch:
            continue
        tr = track(ch['rotation'])
        for i in range(1, len(tr) - 1):
            (t0, v0), (t1, v1), (t2, v2) = tr[i - 1], tr[i], tr[i + 1]
            if t1 - t0 > 0.05:
                continue
            d = _qa(_q(v0), _q(v1))
            near = max(_qa(_q(v1), _q(v2)), _qa(_q(tr[i - 2][1]), _q(v0)) if i >= 2 else 0.0)
            if d > 15 and d > 3 * near:
                worst = max(worst, d)
    return worst


def spin_axes(a):
    worst = 0.0
    for bn, ch in a.get('bones', {}).items():
        if not LIMB.search(bn) or 'rotation' not in ch:
            continue
        tr = track(ch['rotation'])
        if len(tr) < 2:
            continue
        v = np.array([x for _, x in tr])
        worst = max(worst, float((v.max(0) - v.min(0)).max()))
    return worst


def measure(model, a, n=24):
    clip, hidden = channels(a)
    hidden |= {b for b in model.bones if b.startswith('specialfx')}
    L = num(a.get('animation_length', 0)) or 1.0
    los, hlos = [], []
    off = gone(a, model)
    for i in range(n + 1):
        if off(L * i / n):
            continue
        lo, hlo = model.lows(clip, L * i / n, hidden)
        los.append(lo)
        hlos.append(hlo)
    ends = [e for e in (model.trunk_low(clip, L * 0.97), model.trunk_low(clip, L)) if e is not None]   # 0.269: and the final frame (a held pose: the down set)
    end = max(ends) if ends else None
    return dict(under=-min(los), head=-min(hlos) if hlos[0] < 1e8 else 0.0, end=end, spin=spin(a))


def body_y(model, a, bone, n=12, pt=None):
    """The mean height of a point riding `bone` (its pivot, or `pt`)."""
    clip, _ = channels(a)
    L = num(a.get('animation_length', 0)) or 1.0
    p = np.append(model.bones[bone]['pivot'] if pt is None else pt, 1.0)
    ys = [(model.pose(clip, L * i / n)(bone) @ p)[1] for i in range(n + 1)]
    return float(np.mean(ys))


def run(fm, names=None, src_only=False):
    fam, name = fm.rsplit('/', 1)
    geo = os.path.join(SRC, name + '.geo.json') if src_only else os.path.join(RES, 'geo', fam, name + '.geo.json')
    anim = os.path.join(SRC, name + '.animation.json') if src_only else os.path.join(RES, 'animations', fam, name + '.animation.json')
    model = Model(geo)
    _, A = unprefix(json.load(open(anim))['animations'])
    smodel = Model(os.path.join(SRC, name + '.geo.json'))
    _, S = unprefix(json.load(open(os.path.join(SRC, name + '.animation.json')))['animations'])
    if 'sleep' not in S and 'death' not in S and 'sit' in S:   # KOTM (Kinghog): no sleep or death in the mod; its sitting loop stands for both (restore_base_clips)
        S = dict(S)
        S['sleep'] = S['sit']
    ground = model.lows(({}, {}), 0, {b for b in model.bones if b.startswith('specialfx')})[0]
    sground = smodel.lows(({}, {}), 0, {b for b in smodel.bones if b.startswith('specialfx')})[0]
    body = next((b for b in ('body', 'torso', 'chest') if b in model.bones), None)
    base_y = body_y(smodel, S['idle'], body) if body and 'idle' in S and body in smodel.bones else None
    fails = 0
    for k, a in A.items():
        if names and k not in names:
            continue
        if k.endswith('_src') or not a.get('bones'):
            continue
        m = measure(model, a)
        under, head = m['under'] + ground, m['head'] + ground
        canon, cfloat = None, None
        ck = CANON.get(k, k) if CANON.get(k, k) in S or CANON.get(k, k) in A else k   # clips built from a source clip are judged against it
        if ck == 'death' and 'death' not in S and 'sleep' in S:   # a mod with no death (Zinogre): ours dies into its sleep (restore_base_clips)
            ck = 'sleep'
        if ck in ('sleep', 'g_sleep', 'g_rest_down', 'g_wake') and 'sleep' not in S and 'death' in S:   # no sleep (the boars): it sleeps in its death's pose
            ck = 'death'
        if ck in S and (not ck.startswith('g_') or k != ck) and mod_clip(name, ck, S):
            # measured on OUR rig from the restored original when it is in the file (world-exact, and the source rig may have no trunk cubes to measure)
            mm, aa, gg = (model, A[ck], ground) if (ck in A and ck != k and not src_only) else (smodel, S[ck], sground)
            s = measure(mm, aa)
            canon = (s['under'] + gg, s['head'] + gg)
            cfloat = None if s['end'] is None else s['end'] - gg
        bad = []
        if EXEMPT.match(k):
            under = head = 0.0
        if under > max(2.0, (canon[0] + 1.0) if canon else 0):
            bad.append('UNDER %.1f px%s' % (under, ' (mod %.1f)' % canon[0] if canon else ''))
        if head > max(1.0, (canon[1] + 1.0) if canon else 0):
            bad.append('HEAD %.1f px%s' % (head, ' (mod %.1f)' % canon[1] if canon else ''))
        if LYING.search(k) and not mod_clip(name, k, S) and not k.startswith('g_get_up') and m['end'] is not None and m['end'] - ground > max(4.0, (cfloat or 0) + 1.0):
            bad.append('FLOAT body %.1f px above the ground at the end' % (m['end'] - ground))
        if STAND.match(k) and base_y is not None and body in model.bones:
            dy = (body_y(model, a, body) - model.bones[body]['pivot'][1]) - (base_y - smodel.bones[body]['pivot'][1])   # 0.271: each pivot's drop from its own rest height (a re-pivoted body is not read as low, P36)
            if dy < -3.0:
                bad.append('LOW body %.1f px under the mod\'s idle' % dy)
        sn = snap(a) if STEPLOOP.match(k) else 0.0
        if sn > 0:
            bad.append('SNAP %.0f deg in one key' % sn)
        if m['spin'] > 200 and not (k in S and spin(S[k]) > 200) and not (ck in S and spin(S[ck]) > 200):   # a copy of a mod clip that spins (Somnacanth's death)
            bad.append('SPIN %.0f deg' % m['spin'])
        if bad:
            fails += 1
            print('FAIL %-28s %s' % (k, '; '.join(bad)))
    print('%s: %d of %d clips FAIL' % (fm, fails, len([k for k in A if (not names or k in names) and not k.endswith('_src')])))
    return fails


if __name__ == '__main__':
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    if '--all' in sys.argv:
        models = ['m3h/' + f[:-len('.animation.json')] for f in sorted(os.listdir(SRC)) if f.endswith('.animation.json')]
        names = None
    else:
        models, names = args[:1], args[1:] or None
    total = sum(run(m, names, '--src' in sys.argv) for m in models)
    sys.exit(1 if total else 0)
