#!/usr/bin/env python3
"""Where a clip puts a beast against the ground: the lowest point of its posed cubes over time (Blockbench MCP on :3000).

    python tools/bb_ground.py um/zinogre g_knockdown g_rest_down ...      # min y per sampled time, against the rest pose's

A pose that sinks below the rest pose's lowest point (the feet) goes into the ground; a lying pose should come back to about it.
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import bb_beast  # noqa: E402,F401  (sets bb_kotm.paths for um/ and m3h/ models)
import bb_kotm  # noqa: E402

LOW = """Animator.preview(); scene.updateMatrixWorld(true); var b = new THREE.Box3(); Cube.all.forEach(c => { if (c.mesh) b.expandByObject(c.mesh); });
JSON.stringify([b.min.y, b.max.y])"""


def low():
    return json.loads(json.loads(bb_kotm.ev(LOW)))


def main():
    model, clips = sys.argv[1], [bb_beast.full(sys.argv[1], c) for c in sys.argv[2:]]
    have = json.load(open(bb_kotm.paths(model)[1]))['animations']
    clips = [c for c in clips if c in have]   # a beast has only its own hunt moves
    bb_kotm.open_model(model, anims=clips)
    bb_kotm.pose('__rest__', 0)
    rest = low()
    print('rest: min %.1f max %.1f' % tuple(rest))
    for c in clips:
        length = float(json.loads(bb_kotm.ev('Animation.all.find(a => a.name == %s).length' % json.dumps(c))))
        row = []
        for i in range(9):
            t = round(length * i / 8, 3)
            bb_kotm.pose(c, t)
            row.append('%.1f' % (low()[0] - rest[0]))
        print('%-40s %s' % (c.split('.')[-1], ' '.join(row)))


if __name__ == '__main__':
    main()
