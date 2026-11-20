"""Sanctum / flow_guardian: THE RELIQUARY NAVE (45 x 17 x 45, one gate S on x=22).
The guardian's lair: a tall nave on two arcades (pillars with chiseled arches) with low aisles under their own roofs and lancet clerestories over each arcade.
A runner of chiseled tile leads from the gate to an apse on a one-step dais: the sealed gargoyle seat between two soul lantern stands. West aisle: stone biers of
stacked-bone slabs. East aisle: the arcade bay fell in, a heap of cracked brick with an ectoplasm seep. Soul lanterns hang from the nave ribs.
Run from GroidWorld/: python tools/rooms/sanctum_guardian.py <template.nbt> <out.nbt>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from sanctum_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 45; C = 22
f(0, 0, 0, 44, 16, 44, BR); f(0, 1, 0, 44, 1, 44, TL)
# nave x13..31 up to y14 (roof 15); aisles x2..11, 33..42 up to y8 (roof 9); arcade lines x=12 and x=32
air(E, 13, 2, 2, 31, 14, 42); f(13, 15, 2, 31, 15, 42, TL)
for (x0, x1) in ((2, 11), (33, 42)):
    air(E, x0, 2, 2, x1, 8, 42); f(x0, 9, 2, x1, 9, 42, TL)
# arcade: pillars at z in {8, 14, 20, 26, 32, 38}, wall above y7 between them, lancets high
for x in (12, 32):
    f(x, 2, 2, x, 14, 42, BR)
    for z in range(2, 43):
        pz = z in (2, 8, 14, 20, 26, 32, 38, 42)
        if not pz and 3 <= z <= 41:
            f(x, 2, z, x, 6, z, "air")
            s(x, 7, z, CT) if z % 6 in (2, 4) else s(x, 7, z, BR)
    for z in (8, 14, 20, 26, 32, 38):
        f(x, 2, z, x, 8, z, PIL + "[axis=y]"); s(x, 2, z, CT); s(x, 8, z, CT)
    for z in range(3, 42):
        if z % 6 not in (2, 3, 4) : pass
    for z in (5, 11, 17, 23, 29, 35, 41):
        f(x, 10, z - 1, x, 13, z + 1, GLASS) if False else f(x, 11, z - 1, x, 13, z + 1, GLASS)
    # arch haunches: upside-down stairs either side of each opening
    for z in range(3, 42):
        if z % 6 == 3: s(x, 6, z, BST + "[facing=south,half=top]")
        if z % 6 == 1 and z > 3: s(x, 6, z, BST + "[facing=north,half=top]")
for sd in "s": gate(E, sd, C, N)
# floor
f(21, 1, 2, 23, 1, 42, CT)
for x in range(13, 32):
    for z in range(2, 43):
        if abs(x - C) + abs(((z - 14) % 12) - 6) <= 5 and abs(x - C) > 1 and 14 <= z <= 40: s(x, 1, z, PL)
for (x, z) in ((6, 12), (38, 30), (16, 36), (28, 24), (9, 30), (35, 10), (18, 12), (26, 38)): s(x, 1, z, CBR)
# nave ribs at the arcade pillar lines
for pz in (8, 14, 20, 26, 32, 38): rib(E, 13, 14, pz, 31, pz)
for x in (12, 32):
    for pz in (8, 14, 20, 26, 32, 38):
        for (dx, fc) in ((1 if x == 12 else -1, "west" if x == 12 else "east"),): pass
rib(E, 22, 14, 2, 22, 42)
# apse: dais one step up, the sealed gargoyle seat, lantern stands
f(15, 2, 2, 29, 2, 6, TL); f(17, 2, 2, 27, 2, 4, CT)
f(15, 2, 7, 29, 2, 7, BST + "[facing=north,half=bottom]")
f(20, 3, 2, 24, 3, 3, BR); s(22, 4, 2, BR); s(22, 5, 2, NX + "sealed_gargoyle_statue[facing=south,half=lower,salted=false]"); s(22, 6, 2, NX + "sealed_gargoyle_statue[facing=south,half=upper,salted=false]")
for x in (17, 27):
    f(x, 3, 3, x, 6, 3, PIL + "[axis=y]"); s(x, 3, 3, CT); s(x, 7, 3, "soul_lantern[hanging=false]")
for x in (18, 26): s(x, 3, 5, SKULL)
f(15, 2, 2, 15, 8, 2, PIL + "[axis=y]"); f(29, 2, 2, 29, 8, 2, PIL + "[axis=y]")
# west aisle: biers of stacked-bone slabs
for z in (12, 18, 24, 30):
    f(5, 2, z, 8, 2, z, NX + "stacked_bone_slab[type=bottom,waterlogged=false]"); s(6, 3, z, SKULL)
    f(4, 2, z - 1, 4, 2, z + 1, BR) if False else None
f(3, 2, 6, 3, 4, 6, BONES); f(3, 2, 8, 3, 3, 8, BONES)
# east aisle: the fallen bay
for (x, z, h) in ((36, 22, 2), (37, 22, 3), (38, 22, 2), (36, 23, 3), (37, 23, 4), (38, 23, 3), (39, 23, 2), (37, 24, 3), (38, 24, 2), (36, 24, 1), (37, 21, 1), (38, 21, 1), (39, 24, 1)):
    f(x, 2, z, x, 1 + h, z, CBR)
for (x, z) in ((36, 25), (37, 26), (38, 26), (36, 27), (37, 27)): s(x, 1, z, ECTO)
for (x, z) in ((35, 21), (34, 24), (39, 21)): s(x, 2, z, BSL + "[type=bottom]")
# lanterns from the ribs
for (x, z) in ((17, 8), (27, 8), (17, 14), (27, 14), (17, 20), (27, 20), (17, 26), (27, 26), (17, 32), (27, 32), (17, 38), (27, 38), (22, 11), (22, 23), (22, 35)):
    if g(x, 14, z) == "soul_slate_brick_pillar" and g(x, 13, z) == "air": hang(E, x, z, 13, 3)
markers(E, [(17, 2, 12, "white"), (27, 2, 12, "white"), (17, 2, 24, "light_gray"), (27, 2, 24, "light_gray"), (22, 2, 14, "black"), (22, 2, 30, "gray"), (17, 2, 36, "cyan"), (27, 2, 36, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
