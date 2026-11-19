"""Audit memory arenas: flood-fill what a boss/player can walk from the start, report area, leaks (edges that drop out), roof coverage.
   python tools/memory_hall/audit.py [name ...]   (reads data/.../hall.json and the arenas' structure files)"""
import json, os, sys, collections
sys.path.insert(0, os.path.join(os.path.dirname(__file__), '..'))
import fastnbt
R = os.path.join(os.path.dirname(__file__), '../../src/main/resources/data/groidcinematics/structures')
SOFT = ('air', 'carpet', 'torch', 'candle', 'banner', 'button', 'pressure_plate', 'dead_bush', 'lantern', 'chain', 'vine', 'fire', 'web', 'rail', 'grass', 'fern', 'flower', 'sign', 'head', 'skull', 'rod', 'bars', 'ladder', 'snow', 'moss_carpet', 'light', 'barrier')
def load(pieces):
    g = {}
    for rl, ox, oy, oz in pieces:
        p = os.path.join(R, rl.split(':')[1] + '.nbt')
        size, pal, blocks, _ = fastnbt.structure(p)
        for x, y, z, s, n in blocks:
            nm = pal[s][0].split(':')[-1] if 0 <= s < len(pal) else 'air'
            if nm != 'air' and nm != 'structure_void' and nm != 'jigsaw': g[(x + ox, y + oy, z + oz)] = nm
    return g
def solid(g, p): n = g.get(p); return n is not None and not any(k in n for k in SOFT)
def audit(name, a):
    g = load(a['pieces']); X, Y, Z = a['size']
    px, pz = a['player']; bx, bz = a['boss']
    ys = [y for (x, y, z) in g if x == px and z == pz and solid(g, (x, y, z)) and not solid(g, (x, y + 1, z)) and not solid(g, (x, y + 2, z))]
    if not ys: print(name, 'no floor at player'); return
    y0 = min(ys, key=lambda y: abs(y - (min(ys)))) ; y0 = max(ys) if len(ys) == 1 else min(ys)
    start = (px, y0 + 1, pz)
    def head(p): return not any(solid(g, (p[0], p[1] + i, p[2])) for i in range(0, 3))   # 3 tall (a big boss needs more; reported below)
    seen = {start}; q = collections.deque([start]); leaks = set(); void = set()
    while q:
        x, y, z = q.popleft()
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            nx, nz = x + dx, z + dz
            if not (0 <= nx < X and 0 <= nz < Z): leaks.add((x, y, z)); continue
            cand = None
            for dy in (0, 1, -1, -2, -3):
                p = (nx, y + dy, nz)
                if solid(g, (nx, y + dy - 1, nz)) and head(p): cand = p; break
            if cand is None:
                col = [yy for yy in range(0, y) if solid(g, (nx, yy, nz))]
                if not col or max(col) < y - 3:
                    if any(solid(g, (nx, y + i, nz)) for i in range(0, 3)): continue     # a wall: fine
                    leaks.add((x, y, z))                                                  # steps off into a drop
                continue
            if cand not in seen: seen.add(cand); q.append(cand)
    cols = {(x, z) for x, y, z in seen}
    roofed = sum(1 for (x, z) in cols if any(solid(g, (x, yy, z)) for yy in range(y0 + 4, Y)))
    # open height: columns whose clear height above floor
    hs = []
    for (x, y, z) in seen:
        h = 0
        while y + h < Y + 2 and not solid(g, (x, y + h, z)): h += 1
        hs.append(h)
    box = (max(x for x, _ in cols) - min(x for x, _ in cols) + 1) * (max(z for _, z in cols) - min(z for _, z in cols) + 1)
    hs.sort()
    print(f'{name}: start y{y0+1}, walkable cols {len(cols)} (bbox {box}, {100*len(cols)//box}%), roofed {100*roofed//len(cols)}%, leaks {len(leaks)}, '
          f'clear height p10/p50 {hs[len(hs)//10]}/{hs[len(hs)//2]}')
    if leaks: print('   leak samples', sorted(leaks)[:6])
if __name__ == '__main__':
    d = json.load(open(os.path.join(os.path.dirname(__file__), '../../src/main/resources/data/groidcinematics/memory/hall.json')))
    for s in d['shrines']:
        a = s.get('arena')
        if a and 'pieces' in a and (len(sys.argv) < 2 or s['name'] in sys.argv[1:]): audit(s['name'], a)
