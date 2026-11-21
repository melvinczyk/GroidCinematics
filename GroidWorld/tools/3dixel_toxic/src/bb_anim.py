"""python3 bb_anim.py <model> <out png> [clip ...]   export the model with its bones, load it in Blockbench, key its ANIMS(), render frames of each clip."""
import json, os, sys, time
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import bb_render
import bb_variants as V
import bb_dwemer as D
from dwemer_anims import blockbench

if __name__ == "__main__":
    name, out = sys.argv[1], sys.argv[2]
    only = sys.argv[3:]
    tag = os.path.basename(out).replace(".png", "")
    m, (gp, tp) = bb_render.build_export(name, tag)
    V.load_files(tag, gp, tp)
    cs = m.ANIMS()
    for cname, length, loop, bones in cs:
        D.ev('var a = new Animation({name: %s, length: %s, loop: %s, snapping: 20}).add(); var K = %s; '
             'for (var b in K) { var g = Group.all.find(g => g.name == b); if (!g) continue; var an = a.getBoneAnimator(g); '
             'K[b].forEach(k => an.addKeyframe(k)); } true' % (json.dumps(cname), length, json.dumps(loop), json.dumps(blockbench(bones))))
    lo, hi = V.bounds(gp)
    mid = (lo[1] + hi[1]) / 2
    d = max(hi[1] - lo[1], hi[0] - lo[0], hi[2] - lo[2]) * float(os.environ.get("ZOOM", 1.5)) + 6
    cx, cz = (lo[0] + hi[0]) / 2, (lo[2] + hi[2]) / 2
    cam = [cx + 0.75 * d, mid + 0.3 * d, cz - 0.75 * d]
    if os.environ.get('SIDE'):
        cam = [cx + d, mid, cz]
    D.view("dw", 230, 230)
    tiles = []
    for cname, length, loop, _ in cs:
        if only and cname not in only:
            continue
        for f in [float(x) for x in os.environ.get('FR', '0.12,0.3,0.5,0.7,0.88').split(',')]:
            t = round(length * f, 3)
            D.pose(cname, t)
            tiles.append(("%s %.2f" % (cname, t), D.shot(cam, [cx, mid, cz])))
            time.sleep(0.25)
    D.grid(tiles, 5, os.path.join(HERE, "..", "sheets", out), tag)
    D.close()
    print("rendered", out)
