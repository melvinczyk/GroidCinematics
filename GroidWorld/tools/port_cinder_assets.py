"""Copies the Cinder engine's assets and data out of Souls Like Bosses 1.1.2 (an extracted jar folder) into Groid World, under a `cinder` sub-folder:
the Abyss Watchers, Soul of Cinder, Lothric and Time Eraser (his Melkor). Usage: python tools/port_cinder_assets.py <extracted jar dir>.
Ours: assets/groidcinematics/{geo,animations,textures,models,aj_rigs}/cinder, assets/groidcinematics/cinder (atlases, item templates), data/groidcinematics/.
Sounds already ported with 1.0.4 stay; only the missing events and files are added. Music is never copied (no music in scenes)."""
import json, os, re, shutil, sys
SRC = sys.argv[1]
OURS = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")
A = os.path.join(OURS, "assets", "groidcinematics"); D = os.path.join(OURS, "data", "groidcinematics")
S = os.path.join(SRC, "assets", "souls_like_bosses"); SD = os.path.join(SRC, "data", "souls_like_bosses")
n = 0

def fix(t):
    t = t.replace("minecraft:aj_rig/", "groidcinematics:cinder/aj_rig/").replace("animated_java:aj_rig/", "groidcinematics:cinder/aj_rig/")
    t = t.replace("souls_like_bosses:", "groidcinematics:")
    return t

def put(src, dst, text=False, minify=False):
    global n
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    if text:
        t = fix(open(src, encoding="utf-8").read())
        if minify: t = json.dumps(json.loads(t), separators=(",", ":"), ensure_ascii=False)
        open(dst, "w", encoding="utf-8").write(t)
    else:
        shutil.copyfile(src, dst)
    n += 1

# geo / animations / atlases for the three geo bosses (Time Eraser is "melkor" in his files)
for name in ("abyss_watcher", "soul_of_cinder", "melkor"):
    put(f"{S}/geo/{name}.geo.json", f"{A}/geo/cinder/{name}.geo.json", True, True)
    put(f"{S}/animations/{name}.animation.json", f"{A}/animations/cinder/{name}.animation.json", True, True)
    put(f"{S}/{name}_atlas.json", f"{A}/cinder/{name}_atlas.json", True, True)
    put(f"{S}/textures/entity/{name}/{name}.png", f"{A}/textures/cinder/entity/{name}/{name}.png")

# the AJ rigs, their baked models and textures
for f in os.listdir(f"{S}/aj_rigs"):
    put(f"{S}/aj_rigs/{f}", f"{A}/aj_rigs/cinder/{f}", True, True)
for ns in ("minecraft", "animated_java"):               # the rigs name their models in either
    for dp, _, fs in os.walk(f"{SRC}/assets/{ns}/models/aj_rig"):
        for f in fs:
            rel = os.path.relpath(os.path.join(dp, f), f"{SRC}/assets/{ns}/models/aj_rig")
            put(os.path.join(dp, f), f"{A}/models/cinder/aj_rig/{rel}", True, True)
    for dp, _, fs in os.walk(f"{SRC}/assets/{ns}/textures/aj_rig"):
        for f in fs:
            rel = os.path.relpath(os.path.join(dp, f), f"{SRC}/assets/{ns}/textures/aj_rig")
            put(os.path.join(dp, f), f"{A}/textures/cinder/aj_rig/{rel}", f.endswith(".mcmeta"))

# fonts: the boss overlays (Time Eraser's time skip, the "slain" banners)
put(f"{S}/font/original_bosses.json", f"{A}/font/cinder/original_bosses.json", True)
fp = f"{A}/font/cinder/original_bosses.json"
_t = open(fp).read().replace("groidcinematics:original_font/", "groidcinematics:cinder/original_font/")
open(fp, "w").write(_t)
for dp, _, fs in os.walk(f"{S}/textures/original_font"):
    for f in fs:
        rel = os.path.relpath(os.path.join(dp, f), f"{S}/textures/original_font")
        put(os.path.join(dp, f), f"{A}/textures/cinder/original_font/{rel}")
for dp, _, fs in os.walk(f"{S}/textures/gui/timeskip"):
    for f in fs: put(os.path.join(dp, f), f"{A}/textures/cinder/gui/timeskip/{f}")

# the weapons and miracles: item templates, models, textures
for f in os.listdir(f"{S}/item_templates"): put(f"{S}/item_templates/{f}", f"{A}/cinder/item_templates/{f}", True)
for m in ("firelink_greatsword", "farron_greatsword", "light_wave_miracle", "spinning_strike_miracle", "sunlight_spear_miracle", "teleport_miracle",
          "abyss_watcher_spawn_egg", "soul_of_cinder_spawn_egg", "lothric_spawn_egg"):
    put(f"{S}/models/item/{m}.json", f"{A}/models/item/{m}.json", True)
for t in ("light_wave_scroll", "spinning_scroll", "teleport_scroll", "dark_moon_lights"):
    p = f"{S}/textures/item/{t}.png"
    if os.path.exists(p): put(p, f"{A}/textures/item/cinder/{t}.png")

# sounds: only what we lack (never music)
sj = json.load(open(f"{S}/sounds.json", encoding="utf-8"))
ours_path = f"{A}/sounds.json"
ours = json.load(open(ours_path, encoding="utf-8"))
added = []
for k, v in sj.items():
    if ".music" in k or k in ours: continue
    new = {"sounds": []}
    for s in v["sounds"]:
        nm = s if isinstance(s, str) else s["name"]
        rel = nm.split(":", 1)[1]
        src = f"{S}/sounds/{rel}.ogg"
        if not os.path.exists(src): continue
        dst = f"{A}/sounds/soulslike/{rel}.ogg"
        if not os.path.exists(dst): put(src, dst)
        e = {"name": f"groidcinematics:soulslike/{rel}"} if isinstance(s, str) else dict(s, name=f"groidcinematics:soulslike/{rel}")
        new["sounds"].append(e["name"] if isinstance(s, str) else e)
    for kk in v:
        if kk != "sounds": new[kk] = v[kk]
    ours[k] = new; added.append(k)
txt = open(ours_path, encoding="utf-8").read().rstrip()
fresh = [f"  {json.dumps(k)}: {json.dumps(ours[k], ensure_ascii=False)}" for k in added]
if fresh:
    txt = txt[:-1].rstrip() + ",\n" + ",\n".join(fresh) + "\n}\n"
    open(ours_path, "w", encoding="utf-8").write(txt)
print("sound events added:", added)

# data: tags, advancements
for dp, _, fs in os.walk(f"{SD}/tags"):
    for f in fs:
        rel = os.path.relpath(os.path.join(dp, f), f"{SD}/tags")
        a, b = rel.split("/", 1)
        put(os.path.join(dp, f), f"{D}/tags/{a}/cinder/{b}", True)
for f in ("defeat_aw", "defeat_soc", "defeat_lothric"):
    put(f"{SD}/advancements/{f}.json", f"{D}/advancements/cinder/{f}.json", True)
for f in ("link_the_flame", "end_of_fire"):
    put(f"{SD}/advancements/{f}.json", f"{D}/advancements/cinder/{f}.json", True)
import re as _re
for f in ("defeat_aw", "defeat_soc", "defeat_lothric", "link_the_flame", "end_of_fire"):     # their parent is our soulslike root, their icons (boss souls, the Bonfire) are not ported
    ap = f"{D}/advancements/cinder/{f}.json"
    _t = open(ap, encoding="utf-8").read().replace('"groidcinematics:root"', '"groidcinematics:soulslike/root"').replace('"groidcinematics:defeat_', '"groidcinematics:cinder/defeat_').replace('"groidcinematics:link_the_flame"', '"groidcinematics:cinder/link_the_flame"')
    _t = _re.sub(r'("icon":\s*\{\s*"item":\s*")groidcinematics:[a-z_]+', r'\1groidcinematics:firelink_greatsword', _t)
    open(ap, "w", encoding="utf-8").write(_t)

# the fog wall block
put(f"{S}/blockstates/fog_wall.json", f"{A}/blockstates/fog_wall.json", True)
put(f"{S}/models/block/fog_wall.json", f"{A}/models/block/fog_wall.json", True)
for e in ("", ".mcmeta"): put(f"{S}/textures/block/fog_wall.png{e}", f"{A}/textures/block/cinder/fog_wall.png{e}")
bm = f"{A}/models/block/fog_wall.json"
_t = open(bm).read().replace("groidcinematics:block/fog_wall", "groidcinematics:block/cinder/fog_wall")
open(bm, "w").write(_t)

# lang: ours gets the keys of what this port registers (Melkor's rewrite is the "time_eraser")
lang = json.load(open(f"{S}/lang/en_us.json", encoding="utf-8"))
mine = f"{A}/lang/en_us.json"
ours_l = json.load(open(mine, encoding="utf-8"))
keep = ("soul_of_cinder", "abyss_watcher", "fog_wall", "lothric", "miracle", "firelink", "farron", "melkor")
for k, v in lang.items():
    if not any(w in k for w in keep) or any(w in k for w in ("dark_moon", "spear_of_melkor", "soul_of_the", "lothric_soul", "melkor_soul", "nightlord", "bonfire", "mod_logo", "boss_soul")): continue
    k2 = k.replace(".souls_like_bosses.", ".groidcinematics.").replace("melkor", "time_eraser")
    if k2 == "entity.groidcinematics.time_eraser": v = "Time Eraser"
    if k2 not in ours_l: ours_l[k2] = v
ours_l["itemGroup.groidcinematics.cinder"] = "Cinder Bosses"
json.dump(ours_l, open(mine, "w", encoding="utf-8"), indent=2, ensure_ascii=False)
open(mine, "a").write("\n")
print("copied", n, "files")
