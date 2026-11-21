"""Memory orb art: Gateways to Eternity's gate pearls (MIT, Shadows_of_Fire; see docs/notices/ORB_ART_NOTICE.txt)
recoloured per tier, and the item models. Run from GroidWorld/:  python tools/gen_orbs.py [path/to/GatewaysToEternity.jar]

memory_orb_<tier>: the pearl in the tier's colour (small, medium, large = Artifact, Heirloom, Esoteric).
unquiet_orb_<tier>: the same pearl dark with a bright rim.
"""
import io, json, sys, zipfile
from pathlib import Path
from PIL import Image

JAR = sys.argv[1] if len(sys.argv) > 1 else str(Path(__file__).resolve().parents[2].parent / "Apotheosis-Groid/libs/GatewaysToEternity-1.19.2-3.2.0-dev.jar")
RES = Path(__file__).resolve().parents[1] / "src/main/resources/assets/groidcinematics"
TIERS = {"artifact": (0xEC, 0x99, 0x6B, "gate_pearl_small", None),
         "heirloom": (0xBD, 0x23, 0x23, "gate_pearl_med", {"animation": {"frametime": 3, "interpolate": True}}),
         "esoteric": (0x80, 0x30, 0xD0, "gate_pearl_large", {"animation": {"frametime": 4}})}


def tint(im, col, unquiet):
    out = im.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            rim = g - r > 12                                    # the pearl's teal outline
            L = (r + g + b) / 3 / 255
            if unquiet:
                k = 1.0 if rim else 0.12 + 0.55 * L
                mix = 0.45 if rim else 0.0
            else:
                k = 0.45 if rim else 0.28 + 0.95 * L
                mix = 0.0
            c = [min(255, int(v * k + (255 - v * k) * mix)) for v in col]
            px[x, y] = (*c, a)
    return out


def payload():
    """The Labyrinth's payload: a small violet-white crystal (drawn here, no source art)."""
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = im.load()
    pts = {(7, 2): 0, (8, 2): 0, (6, 3): 1, (7, 3): 2, (8, 3): 2, (9, 3): 1, (5, 4): 1, (6, 4): 2, (7, 4): 3, (8, 4): 3, (9, 4): 2, (10, 4): 1}
    for y in range(5, 12):
        w = 5 - abs(y - 7) // 2
        for x in range(8 - w, 8 + w):
            pts[(x, y)] = 3 if x < 8 else 2
    for y in range(12, 14):
        for x in (6 + (y - 12), 9 - (y - 12)):
            pts[(x, y)] = 1
    pal = [(0x40, 0x14, 0x70, 255), (0x72, 0x2E, 0xB8, 255), (0xA8, 0x6A, 0xE8, 255), (0xE6, 0xD2, 0xFF, 255)]
    for (x, y), c in pts.items():
        px[x, y] = pal[c]
    for xy in ((7, 7), (8, 7), (7, 8)):
        px[xy] = (255, 255, 255, 255)
    im.save(RES / "textures/item/memory_payload.png")
    (RES / "models/item/memory_payload.json").write_text(json.dumps({"parent": "item/generated", "textures": {"layer0": "groidcinematics:item/memory_payload"}}, indent=2))


def main():
    z = zipfile.ZipFile(JAR)
    (RES / "textures/item").mkdir(parents=True, exist_ok=True)
    (RES / "models/item").mkdir(parents=True, exist_ok=True)
    for tier, (r, g, b, src, anim) in TIERS.items():
        base = Image.open(io.BytesIO(z.read(f"assets/gateways/textures/item/{src}.png"))).convert("RGBA")
        for name, unq in ((f"memory_orb_{tier}", False), (f"unquiet_orb_{tier}", True)):
            tint(base, (r, g, b), unq).save(RES / f"textures/item/{name}.png")
            mc = RES / f"textures/item/{name}.png.mcmeta"
            if anim:
                mc.write_text(json.dumps(anim, indent=2))
            elif mc.exists():
                mc.unlink()
            (RES / f"models/item/{name}.json").write_text(json.dumps({"parent": "item/generated", "textures": {"layer0": f"groidcinematics:item/{name}"}}, indent=2))
    payload()
    print("orb textures and models written")


if __name__ == "__main__":
    main()
