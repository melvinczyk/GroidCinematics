"""Copper / flow_guardian: THE ANNEALING HALL (45 x 17 x 45, one gate S on x = 22). The guardian's lair.
A tall nave on two arcades of polished-deepslate piers (x=11 and x=33, every six), low aisles either side under their own roofs with a clerestory over each arcade. At the north end the great
annealing furnace: a mouth of lava in the wall under a copper hood with a chimney of oxidised copper rising through the roof, flanked by blast furnaces, a one-step dais before it (the
guardian's place). West aisle: the cooling racks, ingots stacked on iron-bar frames. East aisle: the quench channel (a trench of water under iron bars) and a tongs-and-anvil bay. A crane bridge
spans the nave at z=20 on rails along both clerestories; a lamp ring hangs over the runner, one lamp ring fallen. The south-west pier has come down: drums across the floor.
Template: git show de510456f:GroidWorld/.../copper/delve/flow_guardian.nbt. Run from GroidWorld/: python tools/rooms/copper_guardian.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from copper_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 45
AW, AE = 11, 33; ROOF = 15; AROOF = 9
f(0, 0, 0, 44, 16, 44, DB); f(0, 1, 0, 44, 1, 44, PA)
# carve: nave x 12..32 up to y=14; aisles x 2..10 and 34..42 up to y=8
air(E, 12, 2, 2, 32, 14, 42); air(E, 2, 2, 2, 10, 8, 42); air(E, 34, 2, 2, 42, 8, 42)
# the arcade lines x=11 and x=33: open below an arch course, closed above (clerestory)
for x in (AW, AE):
    air(E, x, 2, 2, x, 8, 42)
    f(x, 9, 2, x, 14, 42, DB)
    f(x, 9, 2, x, 9, 42, PD)
f(2, 9, 2, 10, 9, 42, DT); f(34, 9, 2, 42, 9, 42, DT)             # aisle roofs
f(12, 15, 2, 32, 15, 42, DT)                                       # nave roof
gate(E, "s", 22, N, top=6)
# floor: tile runner to the dais, polished andesite nave, smooth-stone aisles
f(20, 1, 12, 24, 1, 43, DT)
f(2, 1, 2, 10, 1, 42, SM); f(34, 1, 2, 42, 1, 42, SM)
for (x, z) in ((21, 30), (23, 24), (22, 36), (20, 18), (24, 14)): s(x, 1, z, CDT)
# the dais: one step up, z 3..9, x 15..29; stairs along its south edge flush
f(15, 1, 3, 29, 1, 9, PD); f(16, 1, 3, 28, 1, 9, DT)
for x in range(15, 30): s(x, 1, 10, PSTAIR + "[facing=north,half=bottom]")
s(15, 1, 10, PD); s(29, 1, 10, PD)
# the furnace in the north wall (face z=1): lava mouth, hood, chimney, blast furnaces either side
f(18, 2, 1, 26, 5, 1, "air"); f(18, 2, 0, 26, 5, 0, DB)
f(19, 2, 1, 25, 3, 1, "lava")
f(18, 6, 1, 26, 6, 1, cu("cut_copper_stairs", 0, "[facing=south,half=top]")); f(18, 7, 1, 26, 12, 1, cu("cut_copper", 3))
f(18, 2, 1, 18, 5, 1, PD); f(26, 2, 1, 26, 5, 1, PD)
f(19, 4, 1, 25, 5, 1, "iron_bars") if False else None
for x in range(19, 26): s(x, 4, 1, "iron_bars"); s(x, 5, 1, "iron_bars")
f(21, 13, 1, 23, 14, 1, cu("cut_copper", 3)); s(22, 15, 1, DB)
for x in (15, 16, 28, 29): s(x, 2, 2, "blast_furnace[facing=south,lit=true]")
f(15, 3, 2, 16, 3, 2, cu("cut_copper_slab", 1, "[type=bottom]")); f(28, 3, 2, 29, 3, 2, cu("cut_copper_slab", 1, "[type=bottom]"))
# pilasters along the clerestory/arcade piers: piers at x=11 and 33 every six from z=8
for z in range(8, 42, 6):
    for x in (AW, AE):
        f(x, 2, z, x, 8, z, PD); s(x, 8, z, cu("cut_copper", 1)); s(x, 2, z, cu("cut_copper", 1))
        f(x + (1 if x == AW else -1), 9, z, x + (1 if x == AW else -1), 14, z, PD)          # the pier runs up the nave face
    f(12, 14, z, 32, 14, z, PD)                                                          # rib across the nave
    for x in (12, 32): s(x, 14, z, cu("cut_copper", 1))
# wall bays in the aisles (outer faces x=1 and x=43): racks in the west, trough bay in the east
# west aisle: the cooling racks, ingots on iron-bar frames
for z0 in (4, 10, 16, 22, 28, 34):
    f(2, 2, z0, 2, 2, z0 + 2, "iron_bars")
    for z in range(z0, z0 + 3):
        s(2, 3, z, cu("copper_block", 1 if z % 2 else 0)); s(2, 4, z, cu("cut_copper_slab", 1, "[type=bottom]")) if z != z0 + 1 else None
    s(2, 5, z0 + 1, cu("copper_block", 0))
# east aisle: the quench channel, 3 wide, one deep, under iron bars; tongs and anvils on the wall bay
f(36, 0, 6, 38, 0, 36, DT)
f(36, 1, 6, 38, 1, 36, "water")
for z in range(6, 37): s(35, 1, z, PD); s(39, 1, z, PD)
for x in (36, 37, 38):
    for z in (6, 36): s(x, 1, z, PD)
for z in range(7, 36):
    if (z // 6) % 2 == 0: f(36, 2, z, 38, 2, z, "iron_bars")  # bar covers in alternate spans
for z in (14, 28): f(41, 2, z, 41, 2, z, "anvil[facing=east]")
for z in (12, 24, 32): s(42, 3, z, "iron_bars"); s(42, 4, z, "iron_bars"); s(42, 4, z + 1, EDB)
# --- crane bridge at z=20: rails along the clerestory tops (y=13), bridge of copper over the nave, a hook down
f(12, 13, 3, 12, 13, 41, cu("cut_copper", 2)); f(32, 13, 3, 32, 13, 41, cu("cut_copper", 2))
f(13, 13, 20, 31, 13, 20, cu("cut_copper", 1)); f(13, 13, 21, 31, 13, 21, GRATE)
f(22, 9, 20, 22, 12, 20, "chain[axis=y]"); s(22, 8, 20, cu("copper_block", 1)); s(22, 7, 20, "iron_bars")
# lamp rings over the runner, one fallen
for z in (14, 30):
    f(20, 14, z, 24, 14, z, PD) if False else None
    for dx in (-2, 2): f(22 + dx, 12, z, 22 + dx, 14, z, "chain[axis=y]") if False else None
    hang(E, 22, z, 14, 4)
    for dx in (-2, 2): hang(E, 22 + dx, z, 14, 3)
# fallen ring near z=36: a dropped lamp cluster
for (x, z) in ((21, 36), (22, 37), (23, 36)): s(x, 2, z, "lantern[hanging=false]")
for (x, z) in ((22, 36),): s(x, 2, z, "chain[axis=x]");
for x in (20, 21, 23, 24): s(x, 2, 37, "chain[axis=x]") if False else None
# the fallen pier: SW pier at (11,32) down: drums across the floor
f(11, 2, 32, 11, 8, 32, "air"); f(11, 9, 32, 11, 9, 32, PD)
for (x, z, h) in ((13, 32, 1), (14, 32, 1), (13, 33, 0), (12, 34, 0), (15, 31, 0), (9, 31, 0), (8, 33, 0)):
    for y in range(2, 3 + h): s(x, y, z, PD if (x + z) % 2 else CDB)
s(14, 3, 32, cu("cut_copper_slab", 2, "[type=bottom]"))
# markers
markers(E, [(16, 2, 14, "white"), (28, 2, 14, "white"), (16, 2, 24, "light_gray"), (28, 2, 24, "light_gray"), (22, 2, 12, "black"), (22, 2, 30, "gray"), (14, 2, 38, "cyan"), (30, 2, 38, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
