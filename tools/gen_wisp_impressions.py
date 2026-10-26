"""Writes GroidWorld/src/main/resources/assets/groidcinematics/qa/wisp_impressions.json from the boss barks in gen_voice.py: the lines the Wisp quotes when asked for an impression.
Only the bosses' own spoken lines (idle, hurt, kill, low), never the scene scripts, so the Wisp invents nothing."""
import ast, json, pathlib
here = pathlib.Path(__file__).parent
tree = ast.parse((here / "gen_voice.py").read_text(encoding="utf-8"))
barks = {}
for n in tree.body:
    if isinstance(n, ast.Assign) and any(getattr(t, "id", "") in ("BARKS", "OBLITERATOR_BARKS") for t in n.targets):
        d = ast.literal_eval(n.value)
        if n.targets[0].id == "BARKS": barks.update(d)
        else: barks["obliterator"] = d
out = {}
for boss, lines in barks.items():
    out[boss] = [v[0] for k, v in lines.items() if k.startswith("b_") and k[2:6] in ("idle", "hurt", "kill", "low_"[:4])]
dest = here.parent / "GroidWorld/src/main/resources/assets/groidcinematics/qa/wisp_impressions.json"
dest.write_text(json.dumps(out, indent=1, ensure_ascii=False) + "\n", encoding="utf-8")
print({k: len(v) for k, v in out.items()})
