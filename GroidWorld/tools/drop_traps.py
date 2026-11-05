"""Takes the rooms door_audit still finds a TRAP in out of play (weight 0), after fix_traps.py has given the ones it can a ladder.

    python tools/drop_traps.py [--dry]      (from GroidWorld/): a variant that traps is dropped from its room's variants; a room whose main template traps stands at weight 0
"""
import concurrent.futures, json, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import door_audit as da

THEMES = os.path.join(da.RES, "memory/delve/themes.json")


def main():
    data = json.load(open(THEMES, encoding="utf8"))
    files = sorted({da.path_of(tp) for t in data["themes"] for r, temps in da.rooms_of(t) for tp in temps if da.path_of(tp) and os.path.exists(da.path_of(tp))})
    with concurrent.futures.ProcessPoolExecutor() as pool:
        trap = {f for f, x in zip(files, pool.map(da.audit, files, chunksize=2)) if any(k == "TRAP" for k, _ in x["found"])}
    for t in data["themes"]:
        for r in t["rooms"]:
            if da.path_of(r["template"]) in trap and r.get("weight", 1) > 0:
                print(f"  {t['id']}/{r['id']}: weight {r.get('weight', 1)} -> 0")
                r["weight"] = 0
            v = r.get("variants", "")
            vs = v.split() if isinstance(v, str) else list(v)
            keep = [x for x in vs if da.path_of(x) not in trap]
            if keep != vs:
                print(f"  {t['id']}/{r['id']}: variants {[x.split('/')[-1] for x in vs if x not in keep]} dropped")
                r["variants"] = " ".join(keep) if isinstance(v, str) else keep
    if "--dry" not in sys.argv:
        with open(THEMES, "w", encoding="utf8") as f:
            json.dump(data, f, indent=2, ensure_ascii=False)
            f.write("\n")


if __name__ == "__main__":
    main()
