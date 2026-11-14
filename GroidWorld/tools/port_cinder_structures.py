"""The Cinder arenas out of Souls Like Bosses 1.1.2 (an extracted jar folder), cut to the boss room like Melkor's Keep was:
the Catacombs of Carthus (Abyss Watchers: the first four pieces, the arena is the fourth), the Kiln of the First Flame (Soul of Cinder: whole, its ten pieces;
the arena marker and the fog wall are in the second) and Lothric Castle (the three tiles around his gate and their foundations). Pieces we leave out keep
their template pool, as one empty element, so the jigsaw blocks that point at them place nothing. Never world-generated (no structure set): a memory or
`/groid soulslike arena` places them. Usage: python tools/port_cinder_structures.py <extracted jar dir>."""
import json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import port_mod_assets as P
SRC = sys.argv[1]
RES = P.RES
NS = "souls_like_bosses"
NAMES = {"fog_wall"}
fix = lambda s: P.rewrite_ref(s, NS, "cinder", NAMES, {})
# structure -> (all pools in the original, the pieces we keep)
CUT = {
    "catacombs_of_carthus": ([str(i) for i in range(1, 9)], ["1", "2", "3", "4"]),
    "kiln_of_the_first_flame": ([str(i) for i in range(1, 11)], [str(i) for i in range(1, 11)]),   # whole: two pieces cut its ring in half (owner, 2026-11-14)
    "lothric_castle": ([f"t_{a}_{b}_{c}" for a in range(4) for b in range(2) for c in range(5)],
                       ["t_1_1_0", "t_1_1_1", "t_1_1_2", "t_1_0_0", "t_1_0_1", "t_1_0_2"]),
}
EMPTY = {"fallback": "minecraft:empty", "elements": [{"weight": 1, "element": {"element_type": "minecraft:empty_pool_element"}}]}
for name, (pools, keep) in CUT.items():
    wd = f"{SRC}/data/{NS}/worldgen"
    out = f"{RES}/data/groidcinematics"
    s = json.loads(fix(open(f"{wd}/structure/{name}.json", encoding="utf-8").read()))
    os.makedirs(f"{out}/worldgen/structure/cinder", exist_ok=True)
    json.dump(s, open(f"{out}/worldgen/structure/cinder/{name}.json", "w"), indent=2)
    os.makedirs(f"{out}/worldgen/template_pool/cinder/{name}", exist_ok=True)
    os.makedirs(f"{out}/structures/cinder/{name}", exist_ok=True)
    for p in pools:
        pf = f"{out}/worldgen/template_pool/cinder/{name}/{p}.json"
        if p in keep:
            open(pf, "w", encoding="utf-8").write(json.dumps(json.loads(fix(open(f"{wd}/template_pool/{name}/{p}.json", encoding="utf-8").read())), indent=2))
            P.rewrite_nbt(f"{SRC}/data/{NS}/structures/{name}/{p}.nbt", f"{out}/structures/cinder/{name}/{p}.nbt", fix)
        else:
            d = dict(EMPTY); d["name"] = fix(f"{NS}:{name}/{p}")
            open(pf, "w").write(json.dumps(d, indent=2))
    print(name, "kept", keep)
