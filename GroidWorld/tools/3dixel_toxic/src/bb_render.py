"""python3 bb_render.py <model dir name> <out png name>   build the 3dixel model, export it as geo, render four views in Blockbench."""
import importlib.util, os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
TOOLS = os.path.abspath(os.path.join(HERE, "..", ".."))
sys.path.insert(0, HERE)
sys.path.insert(0, TOOLS)
import export_geo


def load(name):
    spec = importlib.util.spec_from_file_location("model_" + name, os.path.join(HERE, name, "model.py"))
    m = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(m)
    return m


def build_export(name, tag):
    m = load(name)
    parts = m.build_parts()
    bones = m.bones() if hasattr(m, "bones") else {"body": (None, (0, 0, 0))}
    tmp = os.path.join(HERE, "..", "bbtmp")
    return m, export_geo.export(parts, bones, tmp, tag)


if __name__ == "__main__":
    name, out = sys.argv[1], sys.argv[2]
    tag = os.path.basename(out).replace(".png", "")
    m, (gp, tp) = build_export(name, tag)
    import bb_variants as V
    V.four(tag, gp, tp, os.path.join(HERE, "..", "sheets", out))
    print("rendered", out)
