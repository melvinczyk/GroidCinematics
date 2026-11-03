"""Stairs and doors that do not work, for every room in a folder: a stair whose bottom step cannot be entered, whose top has nothing to step onto (a drop, a wall, a fence)
or whose head room is blocked. Uses the minecraft-structure MCP's checker (its repo is on the path below).

    python tools/stair_check.py <folder | file.nbt> ... [--summary]

Exit status is the number of rooms with a problem. Run from GroidWorld/.
"""
import collections, glob, os, sys

MCP = os.environ.get("MCSTRUCT_REPO", os.path.expanduser("~/Documents/minecraft-structure-mcp"))
sys.path.insert(0, MCP)
from mcstructure_mcp.structure import Structure
from mcstructure_mcp import walkable


def rooms(args):
    for a in args:
        if os.path.isdir(a):
            yield from sorted(glob.glob(os.path.join(a, "*.nbt")))
        else:
            yield a


def main(argv):
    summary = "--summary" in argv
    bad = 0
    kinds = collections.Counter()
    for f in rooms([a for a in argv if not a.startswith("--")]):
        try:
            probs, stats = walkable.check(Structure.load(f))
        except Exception as e:
            print(os.path.basename(f), "UNREADABLE", e)
            continue
        if probs:
            bad += 1
            for p in probs: kinds[str(p).split("]")[0] + "]"] += 1
            print(f"{os.path.basename(f):34} {len(probs)} problem(s)")
            if not summary:
                for p in probs[:12]: print("    ", p)
    print("--", bad, "rooms with stair or door problems", dict(kinds))
    return bad


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
