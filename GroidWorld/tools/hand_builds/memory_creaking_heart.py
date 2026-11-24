"""The Cruncher's memory arena (creaking/boss_room), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
Story: the Creaking Heart. The hollow of a pale oak older than the forest: a round chamber of bark closed by a dome, its floor the stump's
own rings (stripped pale oak, end-on) with patches of pale stone. In the north the heart itself, a mound of rotten pale logs crowned with
amber; veins of amber-in-wood run from it across the floor and up the walls to the dome, where ribs of stripped wood meet. Four root
buttresses at the foot of the wall, hanging pale flowers from the dome, glow mushrooms on the floor and the wall. Closed above and all round
(its near blow throws you up and its blink lands it up to 8 blocks off): no gate, the player starts inside. Uses the Creaking Forest's own
blocks (CkBlocks, `groidcinematics:ck_*`).
Run from GroidWorld/: python tools/hand_builds/memory_creaking_heart.py <blank 28x19x28 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
N = 28; H_ = 19; C = 14
G = "groidcinematics:"
BARK = G + "ck_pale_oak_wood[axis=y]"; RING = G + "ck_pale_oak_strippedwood[axis=y]"; STONE = G + "ck_pale_stone"; AMB = G + "ck_blockof_amber"
VEIN = G + "ck_amber_in_wood[axis=y]"; ROT = G + "ck_rotten_pale_log[axis=y]"
def r(x, z): return math.hypot(x - C + 0.0, z - C + 0.0)
def ang(x, z): return math.degrees(math.atan2(z - C, x - C)) % 360
def da(x, z, A): return ((ang(x, z) - A + 180) % 360) - 180
def noise(x, z, a=0.45, b=0.3): return (math.sin(x * a + z * b + 0.7) + math.sin(x * b * 1.8 - z * a * 1.1 + 1.4)) / 2
RIN = 11.8
def Rin(y): return RIN if y <= 5 else RIN * math.sqrt(max(0.0, 1 - ((y - 5) / 13.6) ** 2))
def inside(x, y, z): return y >= 2 and r(x, z) <= Rin(y)

# --- the shell: solid bark everywhere, the chamber carved out of it --------------------------------------------------------------------------------------
for x in range(N):
    for y in range(H_):
        for z in range(N):
            if y == 0: s(x, y, z, BARK)
            elif y == 1: s(x, y, z, RING if r(x, z) <= RIN else BARK)
            elif inside(x, y, z): s(x, y, z, "air")
            else: s(x, y, z, BARK)
for x in range(N):                                                           # floor: pale stone in broad patches
    for z in range(N):
        if r(x, z) <= RIN - 0.5 and noise(x, z) > 0.42: s(x, 1, z, STONE)

# --- the heart in the north: a mound of rotten logs crowned with amber, veins running out of it ---------------------------------------------------------
HX, HZ = C, 6
for x in range(HX - 4, HX + 5):
    for z in range(HZ - 3, HZ + 4):
        d = math.hypot((x - HX) / 4.0, (z - HZ) / 3.2)
        if d <= 1.0 and inside(x, 2, z):
            h = 1 + int(3 * (1 - d))
            for y in range(2, 2 + h): s(x, y, z, ROT)
for (dx, dy) in ((0, 0), (1, 0), (-1, 0), (0, 1)):
    s(HX + dx, 5 + dy - 1 if False else 5 + dy, HZ, AMB)
for dz in (-1, 1): s(HX, 5, HZ + dz, AMB)
def top(x, z):
    y = 2
    while (x, y, z) in R.b and g(x, y, z) != "air": y += 1
    return y
for A in (95, 125, 155, 205, 235, 265, 35, 325):                                  # a vein: out over the floor, up the wall to the dome
    for rad in range(3, 12):
        x, z = round(C + rad * math.cos(math.radians(A))), round(C + rad * math.sin(math.radians(A)))
        if A < 90 or A > 270:
            pass
        if inside(x, 2, z):
            s(x, 1, z, VEIN)
    x, z = round(C + (RIN + 0.4) * math.cos(math.radians(A))), round(C + (RIN + 0.4) * math.sin(math.radians(A)))
    for y in range(2, 15):
        ri = Rin(y)
        cx, cz = round(C + (ri + 0.6) * math.cos(math.radians(A))), round(C + (ri + 0.6) * math.sin(math.radians(A)))
        if (cx, y, cz) in R.b and g(cx, y, cz) != "air": s(cx, y, cz, VEIN)
for A in range(0, 360, 60):                                                       # ribs of stripped wood up the dome, standing a block proud
    for y in range(6, 18):
        ri = Rin(y)
        for rr in (ri - 0.6, ri - 1.4):
            x, z = round(C + rr * math.cos(math.radians(A + 30))), round(C + rr * math.sin(math.radians(A + 30)))
            if inside(x, y, z): s(x, y, z, G + "ck_pale_oak_strippedwood[axis=y]")
# four root buttresses at the wall's foot
for A in (45, 135, 225, 315):
    for x in range(N):
        for z in range(N):
            d = r(x, z)
            if RIN - 3.2 <= d <= RIN and abs(d * math.radians(da(x, z, A))) <= 1.8 - (RIN - d) * 0.3 and inside(x, 2, z):
                h = 1 + int((d - (RIN - 3.2)) / 1.6)
                for y in range(2, 2 + h): s(x, y, z, ROT)
# --- flowers hanging from the dome, glow mushrooms on the floor and the wall ----------------------------------------------------------------------------
for (rad, A) in ((6, 20), (7, 80), (6.5, 140), (7.5, 200), (6, 260), (8, 320), (9, 50), (9, 170), (9, 290), (4, 110), (4, 230), (4.5, 350)):
    x, z = round(C + rad * math.cos(math.radians(A))), round(C + rad * math.sin(math.radians(A)))
    if abs(x - C) <= 5 and abs(z - 14) <= 5: continue
    y = H_ - 1
    while y > 6 and (x, y, z) in R.b and g(x, y, z) != "air": y -= 1
    if y > 8:
        s(x, y, z, G + "ck_hangingpalefloversdown")
        s(x, y + 1, z, G + "ck_hangingflovers") if False else None
FACE = {0: "east", 1: "south", 2: "west", 3: "north"}
for k, (rad, A) in enumerate(((9.5, 10), (10, 70), (9.8, 130), (10.2, 190), (9.6, 250), (10, 310), (8.5, 160), (8.8, 340))):
    x, z = round(C + rad * math.cos(math.radians(A))), round(C + rad * math.sin(math.radians(A)))
    if g(x, 2, z) == "air" and g(x, 1, z) != "air": s(x, 2, z, G + "ck_paleglowmushroom[blockstate=0,facing=%s]" % FACE[k % 4])
for A in range(15, 360, 30):
    x, z = round(C + (RIN - 0.4) * math.cos(math.radians(A))), round(C + (RIN - 0.4) * math.sin(math.radians(A)))
    f = "west" if x > C + 5 else "east" if x < C - 5 else ("north" if z > C else "south")
    for y in (4, 9):
        if g(x, y, z) == "air": s(x, y, z, G + "ck_paleglowmushroomwall[facing=%s]" % f)

E.save(sys.argv[2])
print("saved", sys.argv[2])
