"""The kit every Delve miniboss variant is built with (docs/MOB_ART.md; the models: tools/variant_models.py; Blockbench: tools/bb_variants.py).

A variant is its host mob's own model (a pack mod's Java model turned into Bedrock geometry by tools/java_model_geo.py, or a GeckoLib geo
already in the repo) with parts added. Its texture is the host's texture, kept at its size and place (so the host's own renderer can still
use it in game), with new rows below for the added parts.

- skin(): re-shades the host's own painting bone by bone onto another material's ramp (its middle six of eight steps), never a hue shift
  over the whole texture.
- cube()/pair(): an added part painted from the host artist's own faces (cropped, nine-sliced, mirrored, re-shaded: dwemer_paint), so it
  looks like the same hand made it. "<material>/<style>[@bone]": @bone samples only faces of host bones whose name holds that text.
- dup()/dup_pair()/dup_group(): a host cube (or a whole host bone) placed again elsewhere with its own UVs: the strongest kit-bash.
- asymmetric(): every added cube is centred on x = 0 or has a mirror twin.
"""
import glob
import io
import json
import os
import subprocess
import sys
import zipfile
import zlib

from PIL import Image

import dwemer_paint as P

TOOLS = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(TOOLS)
RES = os.path.join(ROOT, 'src', 'main', 'resources', 'assets')
CACHE = os.path.join(TOOLS, '.cache', 'hosts')
MODS = os.environ.get('GROID_MODS', os.path.expanduser('~/Documents/curseforge/minecraft/Instances/Groid Pack OG/mods'))

# name: ('java', jar glob, model class, texture in the jar) | ('repo', geo under assets/, texture under assets/)
HOSTS = {
    'executioner': ('java', 'eeeabsmobs*.jar', 'com.eeeab.eeeabsmobs.client.model.entity.ModelImmortalExecutioner',
                    'assets/eeeabsmobs/textures/entity/immortal_executioner.png'),
    'shaman': ('java', 'eeeabsmobs*.jar', 'com.eeeab.eeeabsmobs.client.model.entity.ModelImmortalShaman',
               'assets/eeeabsmobs/textures/entity/immortal_shaman.png'),
    'ripper': ('java', 'eeeabsmobs*.jar', 'com.eeeab.eeeabsmobs.client.model.entity.ModelRelicRipper',
               'assets/eeeabsmobs/textures/entity/relic_ripper.png'),
    'observer': ('java', 'eeeabsmobs*.jar', 'com.eeeab.eeeabsmobs.client.model.entity.ModelRelicObserver',
                 'assets/eeeabsmobs/textures/entity/relic_observer.png'),
    'corpse': ('java', 'eeeabsmobs*.jar', 'com.eeeab.eeeabsmobs.client.model.entity.ModelCorpseWarlock',
               'assets/eeeabsmobs/textures/entity/corpse_warlock.png'),
    'prowler': ('java', 'L_Enders_Cataclysm*.jar', 'com.github.L_Ender.cataclysm.client.model.entity.The_Prowler_Model',
                'assets/cataclysm/textures/entity/factory/the_prowler.png'),
    'aptrgangr': ('java', 'L_Enders_Cataclysm*.jar', 'com.github.L_Ender.cataclysm.client.model.entity.Aptrgangr_Model',
                  'assets/cataclysm/textures/entity/draugar/aptrgangr.png'),
    'c_draugr': ('java', 'L_Enders_Cataclysm*.jar', 'com.github.L_Ender.cataclysm.client.model.entity.Draugr_Model',
                 'assets/cataclysm/textures/entity/draugar/draugr.png'),
    'royal_draugr': ('java', 'L_Enders_Cataclysm*.jar', 'com.github.L_Ender.cataclysm.client.model.entity.Royal_Draugr_Model',
                     'assets/cataclysm/textures/entity/draugar/royal_draugr.png'),
    'kobolediator': ('java', 'L_Enders_Cataclysm*.jar', 'com.github.L_Ender.cataclysm.client.model.entity.Kobolediator_Model',
                     'assets/cataclysm/textures/entity/koboleton/kobolediator.png'),
    'mzombie': ('java', 'MutantMonsters*.jar', 'fuzs.mutantmonsters.client.model.MutantZombieModel',
                'assets/mutantmonsters/textures/entity/mutant_zombie.png'),
    'draugr': ('repo', 'mebahelcreaturesdraugr/geo/draugr.geo.json', 'mebahelcreaturesdraugr/textures/entity/draugr/draugr_cold.png'),
    'wight_axe': ('repo', 'mebahelcreaturesdraugr/geo/draugr_wight.geo.json',
                  'mebahelcreaturesdraugr/textures/entity/draugr/draugr_wight_cold_axe.png'),
    'wight': ('repo', 'mebahelcreaturesdraugr/geo/draugr_wight.geo.json',
              'mebahelcreaturesdraugr/textures/entity/draugr/draugr_wight_cold.png'),
    'overlord': ('repo', 'mebahelcreaturesdraugr/geo/draugr_overlord.geo.json',
                 'mebahelcreaturesdraugr/textures/entity/draugr/draugr_overlord.png'),
    'skeleton_warrior': ('repo', 'mebahelcreaturesdraugr/geo/skeleton_warrior.geo.json',
                         'mebahelcreaturesdraugr/textures/entity/skeleton_warrior/skeleton_warrior.png'),
}


def host_files(name):
    """The host's geo and texture on disk (a Java model converted once and cached)."""
    if name not in HOSTS:                                                       # a GeckoLib model read from its mod's jar (tools/jar_hosts.py)
        import jar_hosts
        jar_hosts.load_candidates()
        gp, tp, _ = jar_hosts.files(name)
        return gp, tp
    kind, a, b, *rest = HOSTS[name]
    if kind == 'repo':
        return os.path.join(RES, a), os.path.join(RES, b)
    os.makedirs(CACHE, exist_ok=True)
    gp, tp = os.path.join(CACHE, name + '.geo.json'), os.path.join(CACHE, name + '.png')
    jar = sorted(glob.glob(os.path.join(MODS, a)))[-1]
    if not os.path.exists(gp):
        subprocess.run([sys.executable, os.path.join(TOOLS, 'java_model_geo.py'), jar, b, gp], check=True, capture_output=True)
    if not os.path.exists(tp):
        with zipfile.ZipFile(jar) as z:
            Image.open(io.BytesIO(z.read(rest[0]))).convert('RGBA').save(tp)
    return gp, tp


def jar_png(jar_glob, path):
    jar = sorted(glob.glob(os.path.join(MODS, jar_glob)))[-1]
    with zipfile.ZipFile(jar) as z:
        return Image.open(io.BytesIO(z.read(path))).convert('RGBA')


# ------------------------------------------------------------------ materials ------------------------------------------------------------------

# Real hand-painted block faces used as they are (no re-shade, no re-hue): 'blk/<name>' paints a face with a window of that texture, mirror-
# tiled when the face is larger than it, so an added part is the material it depicts (owner 2026-11-13: re-hued host paint read washed out).
BLOCKS = {
    'polished_sandstone': ('L_Enders_Cataclysm*.jar', 'assets/cataclysm/textures/block/polished_sandstone.png'),
    'sandstone': ('mc', 'assets/minecraft/textures/block/sandstone.png'),
    'smooth_sandstone': ('mc', 'assets/minecraft/textures/block/sandstone_top.png'),
    'cut_sandstone': ('mc', 'assets/minecraft/textures/block/cut_sandstone.png'),
    'chiseled_sandstone': ('mc', 'assets/minecraft/textures/block/chiseled_sandstone.png'),
    'gold': ('mc', 'assets/minecraft/textures/block/gold_block.png'),
    'lapis': ('mc', 'assets/minecraft/textures/block/lapis_block.png'),
    'terracotta': ('mc', 'assets/minecraft/textures/block/terracotta.png'),
    'linen': ('mc', 'assets/minecraft/textures/block/white_wool.png'),
    'dark_oak': ('mc', 'assets/minecraft/textures/block/dark_oak_planks.png'),
    'lightning_rod': ('mc', 'assets/minecraft/textures/block/lightning_rod.png'),
    'cut_copper': ('mc', 'assets/minecraft/textures/block/cut_copper.png'),
    'galena': ('alexscaves*.jar', 'assets/alexscaves/textures/block/galena.png'),
    'packed_galena': ('alexscaves*.jar', 'assets/alexscaves/textures/block/packed_galena.png'),
    'galena_bricks': ('alexscaves*.jar', 'assets/alexscaves/textures/block/galena_bricks.png'),
    'energized_azure': ('alexscaves*.jar', 'assets/alexscaves/textures/block/energized_galena_azure.png'),
    'energized_scarlet': ('alexscaves*.jar', 'assets/alexscaves/textures/block/energized_galena_scarlet.png'),
    'blast_furnace': ('mc', 'assets/minecraft/textures/block/blast_furnace_front_on.png'),
    'radrock': ('alexscaves*.jar', 'assets/alexscaves/textures/block/radrock.png'),
    'acidic_radrock': ('alexscaves*.jar', 'assets/alexscaves/textures/block/acidic_radrock.png'),
    'uranium_ore': ('alexscaves*.jar', 'assets/alexscaves/textures/block/radrock_uranium_ore.png'),
    'uranium': ('alexscaves*.jar', 'assets/alexscaves/textures/block/block_of_uranium.png'),
    'acid': ('alexscaves*.jar', 'assets/alexscaves/textures/block/acid_still.png'),
    'sulfur': ('alexscaves*.jar', 'assets/alexscaves/textures/block/sulfur.png'),
    'rusty_barrel': ('alexscaves*.jar', 'assets/alexscaves/textures/block/rusty_barrel.png'),
    'metal_barrel': ('alexscaves*.jar', 'assets/alexscaves/textures/block/metal_barrel.png'),
    'hazard': ('alexscaves*.jar', 'assets/alexscaves/textures/block/hazmat_warning_block.png'),
}
_BLOCK_CACHE = {}

# Designed ramps for real repaints (Variant.recolor): eight steps, shadows cooled toward violet or teal and lights warmed toward yellow, the way
# a pixel artist hue-shifts a ramp, never one hue scaled up and down (owner 2026-11-13: re-hues read washed out; unchanged paint read lazy).
PALETTES = {
    'containment': [(34, 20, 30), (66, 30, 34), (118, 48, 30), (170, 76, 34), (214, 112, 42), (238, 152, 66), (248, 196, 112), (252, 230, 170)],
    'strap': [(14, 14, 22), (26, 26, 36), (40, 40, 50), (56, 56, 66), (76, 74, 82), (98, 96, 100), (124, 120, 118), (150, 146, 138)],
    'visor': [(10, 24, 30), (16, 40, 46), (24, 62, 64), (36, 88, 84), (60, 124, 108), (98, 164, 132), (146, 204, 160), (200, 236, 190)],
    'waste_grime': [(22, 26, 14), (38, 46, 22), (58, 70, 30), (80, 96, 38), (104, 122, 46), (132, 150, 58), (162, 176, 76), (190, 200, 100)],
    'sand_shell': [(44, 30, 42), (82, 52, 52), (124, 84, 62), (164, 120, 78), (196, 154, 98), (222, 186, 124), (240, 214, 156), (250, 236, 194)],
    'shell_shade': [(30, 26, 44), (52, 40, 58), (82, 58, 66), (114, 80, 72), (146, 106, 82), (176, 136, 98), (204, 168, 120), (228, 200, 150)],
    'grave_linen': [(54, 46, 54), (88, 78, 80), (124, 112, 104), (158, 146, 128), (190, 178, 152), (216, 206, 178), (236, 228, 204), (248, 244, 228)],
    'rad_chitin': [(14, 18, 24), (24, 32, 34), (36, 48, 40), (52, 66, 44), (74, 88, 48), (102, 112, 54), (134, 140, 66), (168, 168, 86)],
    'sick_wing': [(60, 58, 52), (90, 88, 72), (122, 120, 92), (152, 150, 110), (178, 176, 128), (200, 198, 148), (220, 218, 170), (236, 234, 194)],
    'sulfur_crust': [(40, 30, 40), (70, 52, 50), (102, 80, 56), (134, 108, 62), (164, 138, 72), (188, 164, 90), (208, 188, 118), (226, 210, 150)],
    'irradiated_flesh': [(46, 22, 36), (82, 38, 48), (122, 62, 64), (160, 92, 82), (190, 124, 100), (210, 156, 120), (222, 186, 146), (232, 212, 176)],
    'charred': [(10, 12, 14), (20, 24, 24), (32, 38, 34), (46, 54, 44), (62, 72, 54), (84, 92, 64), (110, 114, 76), (140, 138, 92)],
    'vein_glow': [(30, 70, 10), (52, 110, 16), (76, 150, 24), (104, 190, 34), (136, 220, 54), (170, 238, 92), (204, 248, 140), (234, 255, 196)],
    'tomb_stone': [(40, 34, 42), (70, 60, 62), (104, 92, 84), (136, 122, 104), (166, 150, 122), (192, 176, 142), (214, 200, 164), (232, 220, 188)],
    # hue-shifted twins of the set materials ('<material>_hs'): a builder that sets v.p.hs paints its added parts on these, and repaint() lays
    # the host's own paint on them, so host and parts share one ramp per material
    'deepslate_hs': [(16, 16, 26), (28, 28, 40), (42, 42, 56), (58, 58, 72), (78, 78, 90), (100, 100, 108), (126, 124, 128), (152, 148, 148)],
    'soul_hs': [(8, 22, 30), (10, 36, 44), (14, 54, 60), (22, 76, 78), (36, 100, 96), (60, 126, 114), (92, 156, 136), (130, 186, 160)],
    'bone_hs': [(60, 50, 58), (96, 84, 84), (132, 120, 108), (166, 154, 132), (194, 184, 156), (216, 208, 178), (232, 226, 198), (244, 240, 218)],
    'iron_hs': [(20, 22, 32), (36, 38, 50), (54, 58, 70), (76, 80, 90), (100, 104, 112), (128, 130, 134), (156, 156, 156), (184, 182, 176)],
    'steel_hs': [(30, 30, 38), (50, 50, 58), (72, 72, 78), (96, 96, 100), (122, 120, 120), (148, 146, 142), (174, 170, 162), (198, 194, 182)],
    'shroud_hs': [(14, 10, 20), (26, 18, 32), (40, 28, 46), (56, 40, 60), (74, 54, 74), (94, 70, 88), (116, 90, 104), (140, 112, 122)],
    'bronze_hs': [(40, 22, 24), (70, 38, 28), (106, 60, 32), (144, 88, 40), (178, 118, 52), (206, 150, 70), (226, 182, 100), (240, 212, 140)],
    'mazesteel_hs': [(18, 20, 28), (30, 32, 42), (46, 48, 58), (64, 64, 74), (86, 84, 92), (110, 106, 110), (136, 130, 128), (162, 154, 146)],
    'brick_hs': [(34, 12, 20), (60, 20, 24), (92, 30, 28), (124, 44, 34), (152, 62, 42), (176, 84, 54), (196, 110, 70), (214, 138, 92)],
    'hide_hs': [(30, 20, 26), (52, 34, 36), (78, 52, 46), (104, 72, 56), (128, 94, 68), (152, 118, 84), (174, 142, 104), (194, 168, 128)],
    'verdigris_hs': [(14, 30, 34), (22, 50, 52), (32, 74, 70), (46, 100, 88), (66, 128, 106), (94, 154, 124), (126, 180, 146), (162, 204, 172)],
    'linen_hs': [(54, 46, 54), (88, 78, 80), (124, 112, 104), (158, 146, 128), (190, 178, 152), (216, 206, 178), (236, 228, 204), (248, 244, 228)],
    'dark_hs': [(14, 10, 14), (24, 18, 22), (36, 28, 30), (50, 38, 38), (64, 50, 46), (80, 64, 56), (98, 80, 68), (118, 98, 82)],
    'brass_hs': [(46, 24, 18), (84, 46, 22), (126, 74, 26), (168, 108, 34), (204, 144, 48), (228, 178, 72), (242, 208, 108), (250, 232, 156)],
    'copper_hs': [(44, 18, 22), (76, 32, 28), (112, 50, 34), (148, 72, 42), (180, 98, 56), (204, 128, 74), (222, 158, 98), (236, 188, 128)],
    'leather_hs': [(24, 14, 18), (42, 24, 24), (62, 38, 30), (84, 52, 36), (106, 68, 44), (128, 86, 54), (150, 106, 68), (170, 128, 86)],
    'ivory_hs': [(38, 30, 36), (64, 52, 54), (94, 80, 72), (124, 108, 90), (152, 136, 110), (178, 162, 130), (198, 184, 150), (214, 202, 170)],
    'galena_hs': [(18, 16, 26), (30, 28, 42), (46, 42, 60), (64, 60, 80), (86, 80, 100), (110, 104, 122), (138, 130, 146), (166, 158, 170)],
    'scarlet_hs': [(40, 6, 14), (74, 10, 20), (112, 16, 26), (152, 26, 32), (192, 40, 40), (222, 72, 62), (240, 116, 96), (250, 164, 140)],
    'azure_hs': [(6, 16, 44), (10, 28, 78), (16, 44, 116), (24, 64, 156), (40, 92, 196), (70, 126, 226), (112, 164, 240), (164, 204, 250)],
    'wood_hs': [(30, 18, 20), (52, 30, 26), (76, 46, 32), (100, 62, 40), (124, 80, 50), (146, 100, 62), (166, 122, 78), (184, 144, 98)],
}


def block_png(name):
    if name not in _BLOCK_CACHE:
        src, path = BLOCKS[name]
        if src == 'mc':
            cj = glob.glob(os.path.expanduser('~/.gradle/caches/forge_gradle/minecraft_repo/versions/1.20.1/client-extra.jar'))[0]
            with zipfile.ZipFile(cj) as z:
                im = Image.open(io.BytesIO(z.read(path))).convert('RGBA')
        else:
            im = jar_png(src, path)
        _BLOCK_CACHE[name] = im.crop((0, 0, im.width, im.width))
    return _BLOCK_CACHE[name]


def block_face(name, w, h, salt):
    t = block_png(name)
    out = Image.new('RGBA', (w, h))
    ox, oy = salt % max(1, t.width - min(w, t.width) + 1), (salt // 7) % max(1, t.height - min(h, t.height) + 1)
    for ty in range(0, h, t.height):
        for tx in range(0, w, t.width):
            tile = t
            if (tx // t.width) % 2:
                tile = tile.transpose(Image.FLIP_LEFT_RIGHT)
            if (ty // t.height) % 2:
                tile = tile.transpose(Image.FLIP_TOP_BOTTOM)
            win = tile.crop((ox if w <= t.width else 0, oy if h <= t.height else 0, (ox if w <= t.width else 0) + min(w, t.width),
                             (oy if h <= t.height else 0) + min(h, t.height)))
            out.paste(win, (tx, ty))
    return out


def ramp(*stops, n=8):
    """n even steps through the given colours, dark to light."""
    out = []
    for i in range(n):
        t = i / (n - 1) * (len(stops) - 1)
        k = min(len(stops) - 2, int(t))
        f = t - k
        out.append(tuple(round(stops[k][c] + (stops[k + 1][c] - stops[k][c]) * f) for c in range(3)))
    return out


RAMPS = dict(P.RAMPS)
RAMPS.update({
    'iron': ramp((34, 36, 42), (92, 96, 104), (178, 182, 186)),
    'slate': ramp((22, 26, 34), (58, 66, 80), (126, 138, 152)),
    'copper': ramp((70, 30, 16), (164, 82, 46), (236, 164, 108)),
    'verdigris': ramp((24, 54, 50), (64, 128, 110), (156, 210, 184)),
    'brass': ramp((70, 42, 10), (178, 120, 34), (250, 214, 120)),
    'bronze': ramp((52, 30, 14), (140, 84, 38), (224, 168, 92)),
    'gold': ramp((84, 46, 8), (204, 140, 30), (255, 230, 130)),
    'soul': ramp((12, 22, 26), (38, 70, 74), (122, 170, 166)),
    'linen': ramp((70, 58, 42), (150, 132, 100), (226, 212, 176)),
    'sand': ramp((92, 66, 40), (178, 140, 90), (236, 214, 160)),
    'stone': ramp((44, 44, 46), (104, 102, 98), (176, 172, 164)),
    'moss': ramp((26, 40, 18), (66, 98, 38), (140, 168, 76)),
    'frost': ramp((36, 52, 74), (104, 140, 170), (214, 234, 246)),
    'magnetite': ramp((16, 18, 26), (52, 58, 74), (122, 132, 152)),
    'rust': ramp((52, 22, 12), (126, 58, 26), (196, 114, 56)),
    'hazmat': ramp((74, 54, 10), (176, 140, 26), (240, 220, 96)),
    'rubber': ramp((18, 20, 18), (48, 52, 46), (100, 104, 94)),
    'toxic': ramp((20, 40, 12), (72, 128, 30), (178, 232, 90)),
    'leather': ramp((38, 24, 14), (98, 64, 38), (168, 124, 80)),
    'crimson': ramp((40, 10, 12), (112, 30, 30), (196, 90, 76)),
    'bone': ramp((70, 64, 54), (150, 142, 124), (226, 220, 200)),
    'ice': ramp((40, 70, 104), (110, 168, 210), (220, 244, 255)),
    'obsidian': ramp((12, 8, 20), (40, 26, 58), (98, 76, 124)),
    'fur': ramp((34, 28, 22), (96, 84, 70), (184, 172, 152)),
    'wood': ramp((40, 24, 14), (104, 70, 40), (172, 128, 82)),
    'shroud': ramp((14, 18, 24), (46, 56, 66), (118, 134, 146)),
    'rime': ramp((14, 20, 32), (40, 56, 80), (112, 136, 160)),
    'cairn': ramp((30, 34, 38), (84, 90, 96), (156, 162, 164)),
    # set palettes (docs/proposals/delve_set_palettes.png; MOB_ART rules 19-27): muted, for big areas
    'lapis': ramp((18, 28, 44), (52, 82, 116), (132, 162, 190)),
    'lead': ramp((28, 30, 28), (78, 82, 78), (156, 160, 150)),
    'radrock': ramp((18, 20, 16), (50, 54, 44), (112, 116, 100)),
    'sludge': ramp((26, 32, 16), (78, 92, 44), (150, 164, 100)),            # waste sludge: murky olive, never the acid's green (rule 20)
    'ochre': ramp((56, 46, 22), (138, 120, 62), (206, 190, 128)),
    'brick': ramp((40, 18, 16), (110, 50, 40), (180, 108, 88)),
    'mazesteel': ramp((20, 18, 20), (54, 50, 52), (122, 114, 110)),
    'hide': ramp((24, 26, 30), (72, 74, 80), (182, 180, 178)),
    'glacier': ramp((52, 70, 88), (138, 164, 184), (226, 236, 242)),     # pale, grey-blue ice: the Frozen Prison's (rime grey to frost)
    'granite': ramp((34, 34, 36), (102, 100, 96), (200, 196, 186)),       # stone with room for light (MOB_ART rule 23)
    'deepslate': ramp((18, 20, 26), (60, 64, 74), (168, 172, 182)),     # the Keep's slate, its polished edges catching light
    # glows: painted lenses re-lit on these (the upper steps light up)
    'tesla': ramp((40, 70, 130), (120, 190, 250), (242, 252, 255)),
    'soulfire': ramp((10, 60, 66), (40, 190, 196), (220, 255, 250)),
    'acid': ramp((30, 70, 10), (130, 220, 40), (240, 255, 190)),
    'rune': ramp((20, 70, 110), (90, 190, 240), (230, 252, 255)),
    'molten': ramp((110, 30, 6), (250, 130, 24), (255, 244, 190)),
    'amber': ramp((90, 44, 10), (228, 150, 62), (255, 238, 184)),
})
RAMPS.update(PALETTES)                                     # so a part's spec can name one ('bronze_hs/soft@head')


def block_ramp(name, n=8):
    """A ramp of a block texture's own colours: its distinct colours ranked by light, n picked evenly (the block artist's own hue shift)."""
    t = block_png(name)
    lum = lambda c: 0.3 * c[0] + 0.59 * c[1] + 0.11 * c[2]
    cs = sorted({px[:3] for px in t.getdata() if px[3]}, key=lum)
    return [cs[int(i * (len(cs) - 1) / (n - 1))] for i in range(n)]


for _k, _b in enumerate(('copper_block', 'exposed_copper', 'weathered_copper', 'oxidized_copper')):
    BLOCKS.setdefault(_b, ('mc', 'assets/minecraft/textures/block/%s.png' % _b))
    PALETTES['cu%d' % _k] = RAMPS['cu%d' % _k] = None          # filled on first use (needs the client jar)


def copper_ramps():
    for k, b in enumerate(('copper_block', 'exposed_copper', 'weathered_copper', 'oxidized_copper')):
        if RAMPS.get('cu%d' % k) is None:
            RAMPS['cu%d' % k] = PALETTES['cu%d' % k] = block_ramp(b)
GLOWS = ('glow', 'ember', 'tesla', 'soulfire', 'acid', 'rune', 'molten', 'amber')
P.GLOWING = tuple(set(P.GLOWING) | set(GLOWS))


def reshade(img, mat, lo=None, hi=None, steps=(1, 6)):
    """A painted face re-mapped by its own light onto mat's ramp, middle six steps (no black, no white; 'soft' parts: the middle four).
    'host' keeps the paint."""
    if mat == 'host':
        return img
    r = RAMPS[mat]
    a, n = steps[0], steps[1] - steps[0]
    px = list(img.getdata())
    lum = [0.3 * p[0] + 0.59 * p[1] + 0.11 * p[2] for p in px]
    lo = min(lum) if lo is None else lo
    hi = max(lum) if hi is None else hi
    out = Image.new('RGBA', img.size)
    out.putdata([r[a + min(n, max(0, int((l - lo) / max(1, hi - lo) * (n + 0.999))))] + (p[3],) for l, p in zip(lum, px)])
    return out


# ------------------------------------------------------------------ the host's painted faces ------------------------------------------------------------------

def cube_faces(c):
    """Box-UV face rects (x, y, w, h, face name) of a cube; per-face UVs as given."""
    uv = c.get('uv')
    if isinstance(uv, dict):
        out = []
        for f, d in uv.items():
            u, v = d['uv']
            w, h = d.get('uv_size', [0, 0])
            out.append((int(min(u, u + w)), int(min(v, v + h)), int(abs(w)), int(abs(h)), f))
        return out
    if not isinstance(uv, list):
        return []
    w, h, d = [max(0, int(round(s))) for s in c['size']]
    u, v = int(uv[0]), int(uv[1])
    return [(u + d, v, w, d, 'up'), (u + d + w, v, w, d, 'down'), (u, v + d, d, h, 'east'), (u + d, v + d, w, h, 'north'),
            (u + d + w, v + d, d, h, 'west'), (u + 2 * d + w, v + d, w, h, 'south')]


def library(sources):
    """Every fully painted face (3 px or more each way) of the sources, tagged by bone: [(image, bone name)]."""
    lib = []
    for gp, tp in sources:
        im = Image.open(tp).convert('RGBA') if isinstance(tp, str) else tp
        g = json.load(open(gp))['minecraft:geometry'][0]
        for b in g['bones']:
            for c in b.get('cubes', []):
                for x, y, w, h, _ in cube_faces(c):
                    if w < 3 or h < 3 or x + w > im.width or y + h > im.height:
                        continue
                    crop = im.crop((x, y, x + w, y + h))
                    if min(p[3] for p in crop.getdata()) < 255:
                        continue
                    lib.append((crop, b['name']))
    return lib


def pick(lib, w, h, salt, tag=None, smooth=False):
    """A host face for a w x h slot: among the eight smallest that fit, the most detailed (or, smooth, the calmest: cloth, big panels)."""
    pool = [f for f, n in lib if not tag or tag.lower() in n.lower()] or [f for f, _ in lib]
    fits = [f for f in pool if f.width >= w and f.height >= h]
    if fits:
        fits.sort(key=lambda f: f.width * f.height)
        near = fits[:8]
        near.sort(key=P._detail, reverse=not smooth)
        return P._slice(near[salt % min(3, len(near))], w, h)
    big = max(pool, key=lambda f: f.width * f.height)               # bigger than any face: the biggest, tiled mirrored
    out = Image.new('RGBA', (w, h))
    for ty in range(0, h, big.height):
        for tx in range(0, w, big.width):
            t = big
            if (tx // big.width) % 2:
                t = t.transpose(Image.FLIP_LEFT_RIGHT)
            if (ty // big.height) % 2:
                t = t.transpose(Image.FLIP_TOP_BOTTOM)
            out.paste(t, (tx, ty))
    return out


# ------------------------------------------------------------------ swatches: an artist's own cloth and armour, ragged hems and all ------------------------------------------------------------------
# A swatch is a strip of a source texture chosen by eye (x, y, w, h, hem rows at its bottom). A face painted from it is cropped from the strip
# (mirror-tiled when wider, never scaled); a side face keeps the strip's hem along its bottom edge, ragged teeth and see-through gaps
# included, the way Mebahel ends every plate and cloth. 'sw/<name>[+<tone>]': tone re-colours rank for rank onto another of the artist's
# own ranges (TONES), so a cloak can be rime-dark or shroud-black and still be his paint.
MEB = 'mebahelcreaturesdraugr/textures/entity/'
SWATCHES = {
    'ov_leather': (MEB + 'draugr/draugr_overlord.png', 24, 44, 48, 8, 3),     # dark leather, frost creeping up from its edge
    'ov_iron': (MEB + 'draugr/draugr_overlord.png', 0, 42, 24, 8, 2),          # dark iron plate, a ragged see-through hem
    'ov_mail': (MEB + 'draugr/draugr_overlord.png', 0, 40, 24, 6, 0),           # the same iron with its frosted upper rim
    'ar_leather': (MEB + 'draugr_archer/draugr_archer_cold.png', 32, 4, 16, 10, 5),   # brown leather rotting into frost
    'sc_leather': (MEB + 'draugr_scourge/draugr_scourge_cold.png', 24, 38, 28, 10, 4),
    'dr_iron': (MEB + 'draugr/draugr_cold.png', 28, 34, 24, 8, 2),             # the Draugr's breastplate, pale flecks, ragged
    'skin': (MEB + 'draugr/draugr_cold.png', 0, 24, 32, 8, 0),
    'chest_stone': ('mebahelcreaturesdraugr/textures/block/draugr_chest_texture.png', 8, 35, 24, 5, 0),   # the chest's grey stone rim
}


def _tones(path, box, k=1.0, tint=(1, 1, 1)):
    im = Image.open(os.path.join(RES, path)).convert('RGBA').crop(box)
    px = sorted({p[:3] for p in im.getdata() if p[3] > 0}, key=lambda c: 0.3 * c[0] + 0.59 * c[1] + 0.11 * c[2])
    step = max(1, len(px) // 8)
    return [tuple(min(255, int(c[i] * k * tint[i])) for i in range(3)) for c in px[::step]][:8]


TONES = {}


def tones(name):
    """The artist's own tone ranges, dark to light, for re-colouring a swatch: iron, skin, and darker or tinted versions of them."""
    if not TONES:
        iron = (MEB + 'draugr/draugr_overlord.png', (0, 40, 24, 48))
        skin = (MEB + 'draugr/draugr_cold.png', (0, 24, 32, 32))
        TONES.update({
            'shroud': _tones(*iron, k=0.72, tint=(0.92, 1.0, 1.12)),           # the overlord's iron, darker and colder: grave cloth
            'rime': _tones(*skin, k=0.55, tint=(0.8, 0.95, 1.15)),             # frost skin sunk to a deep blue-teal: a seeress's cloak
            'fur': _tones(*iron, k=1.0, tint=(1.12, 1.02, 0.9)),               # warm grey: an old pelt
            'iron': _tones(*iron),
            'wood': _tones(MEB + 'draugr/draugr_overlord.png', (24, 40, 72, 44), k=1.15, tint=(1.1, 1.0, 0.9)),
        })
    return TONES[name]


_SW = {}


def swatch(name):
    if name not in _SW:
        path, x, y, w, h, hem = SWATCHES[name]
        _SW[name] = (Image.open(os.path.join(RES, path)).convert('RGBA').crop((x, y, x + w, y + h)), hem)
    return _SW[name]


def _tile(src, w, h, ox):
    """src mirror-tiled to w x h starting ox pixels in (never scaled)."""
    out = Image.new('RGBA', (w, h))
    for ty in range(0, h, src.height):
        for tx in range(-ox, w, src.width):
            t = src
            if ((tx + ox) // src.width) % 2:
                t = t.transpose(Image.FLIP_LEFT_RIGHT)
            if (ty // src.height) % 2:
                t = t.transpose(Image.FLIP_TOP_BOTTOM)
            out.paste(t, (tx, ty))
    return out


def swatch_face(name, w, h, side, salt):
    img, hem = swatch(name)
    body = img.crop((0, 0, img.width, img.height - hem)) if hem else img
    ox = salt % max(1, img.width - min(w, img.width) + 1)
    if not side or not hem or h < 3:
        by = (salt // 7) % max(1, body.height - min(h, body.height) + 1)
        return _tile(body.crop((0, by, body.width, body.height)) if h <= body.height - by else body, w, h, ox)
    hh = min(hem, max(2, h // 2))
    out = Image.new('RGBA', (w, h))
    top = _tile(body.crop((0, max(0, body.height - (h - hh)), body.width, body.height)) if h - hh <= body.height else body, w, h - hh, ox)
    out.paste(top, (0, 0))
    out.paste(_tile(img.crop((0, img.height - hem, img.width, img.height - hem + hh)), w, hh, ox), (0, h - hh))
    return out


def retone(img, name):
    """Re-colours a painted face rank for rank (its own light order) onto one of the artist's tone ranges; alpha kept."""
    r = tones(name)
    px = list(img.getdata())
    lum = [0.3 * p[0] + 0.59 * p[1] + 0.11 * p[2] for p in px]
    vis = sorted(l for l, p in zip(lum, px) if p[3] > 0)
    if not vis:
        return img
    lo, hi = vis[len(vis) // 40], vis[-1 - len(vis) // 40]
    a, n = 2, len(r) - 5                              # four middle steps only: no near-black blotches, no glare (owner 2026-11-13: too contrasty)
    out = Image.new('RGBA', img.size)
    out.putdata([(r[a + min(n, max(0, int((l - lo) / max(1, hi - lo) * n + 0.5)))] + (p[3],)) if p[3] else (0, 0, 0, 0)
                 for l, p in zip(lum, px)])
    return out


class Painter(P.Painter):
    """The host texture at the top, unchanged in size and place; added parts' slots in new rows under it."""

    def __init__(self, base_png, rows, width, lib):
        b = Image.open(base_png).convert('RGBA')
        self.w, self.top = max(width, b.width), b.height
        self.base_size = b.size
        self.img = Image.new('RGBA', (self.w, b.height + rows), (0, 0, 0, 0))
        self.img.paste(b, (0, 0))
        self.glow = Image.new('RGBA', self.img.size, (0, 0, 0, 0))
        self.px, self.gx = self.img.load(), self.glow.load()
        self.x, self.y, self.row_h = 0, self.top, 0
        self.lib = lib

    def slot(self, size, spec):
        w, h, d = [max(1, int(round(s))) for s in size]
        bw, bh = 2 * (w + d), d + h
        if self.x + bw > self.w:
            self.x, self.y, self.row_h = 0, self.y + self.row_h, 0
        u, v = self.x, self.y
        if v + bh > self.img.height or bw > self.w:
            raise RuntimeError('texture full (%s at %d,%d): add rows' % (size, u, v))
        self.x += bw
        self.row_h = max(self.row_h, bh)
        spec, _, tag = spec.partition('@')
        mat, _, style = spec.partition('/')
        if getattr(self, 'hs', False) and mat + '_hs' in RAMPS:    # a repainted mob: its parts on the hue-shifted twin
            mat = mat + '_hs'
        if mat == 'cu':                                            # copper at the mob's weathering stage (the Patina Warden: cu0..cu3)
            mat = 'cu%d' % getattr(self, 'stage', 0)
        faces = [(u + d, v, w, d, 'top'), (u + d + w, v, w, d, 'bottom'), (u, v + d, d, h, 'east'),
                 (u + d, v + d, w, h, 'north'), (u + d + w, v + d, d, h, 'west'), (u + 2 * d + w, v + d, w, h, 'south')]
        salt = zlib.crc32(('%s %s %s' % (spec, size, self.y)).encode())
        for fx, fy, fw, fh, name in faces:
            if fw <= 0 or fh <= 0:
                continue
            if mat in GLOWS and (style == 'lens' or name in ('north', 'south')):
                self.lens_face(fx, fy, fw, fh, mat, tag)
                continue
            if mat in ('blk', 'blkg'):                              # a real block's own painted face, as it is ('blkg': lit, in its own colours)
                face = block_face(style, fw, fh, salt)
                half = face.crop((0, 0, (fw + 1) // 2, fh))
                face.paste(half.transpose(Image.FLIP_LEFT_RIGHT), (fw - half.width, 0))
                self.img.paste(face, (fx, fy))
                if mat == 'blkg':
                    self.glow.paste(face, (fx, fy))
                continue
            if mat == 'sw':                                         # an artist's swatch (hems kept on side faces), optionally re-toned
                sname, _, tone = style.partition('+')
                face = swatch_face(sname, fw, fh, name in ('north', 'south', 'east', 'west'), salt)
                if tone:
                    face = retone(face, tone)
                half = face.crop((0, 0, (fw + 1) // 2, fh))
                face.paste(half.transpose(Image.FLIP_LEFT_RIGHT), (fw - half.width, 0))
                self.img.paste(face, (fx, fy))
                continue
            m = 'iron' if mat in GLOWS else mat
            steps = {'soft': (2, 5), 'cloth': (1, 4), 'dark': (1, 4), 'calm': (3, 5), 'still': (4, 5)}.get(style, (1, 6))   # cloth: dark, calm faces for big areas; calm: light ones (ice)
            face = reshade(pick(self.lib, fw, fh, salt, tag, smooth=style in ('cloth', 'calm', 'still')), m, steps=steps)
            half = face.crop((0, 0, (fw + 1) // 2, fh))                  # symmetric about its centre line
            face.paste(half.transpose(Image.FLIP_LEFT_RIGHT), (fw - half.width, 0))
            self.img.paste(face, (fx, fy))
        return [u, v]

    def region(self, w, h):
        """A free w x h rectangle in the added rows (a grafted model's whole texture)."""
        if self.x + w > self.w:
            self.x, self.y, self.row_h = 0, self.y + self.row_h, 0
        u, v = self.x, self.y
        if v + h > self.img.height:
            raise RuntimeError('texture full (region %dx%d): add rows' % (w, h))
        self.x += w
        self.row_h = max(self.row_h, h)
        return u, v

    def lens_face(self, x0, y0, w, h, mat, tag=None):
        """A painted face re-lit onto the glow ramp's upper steps, brightest in the middle, in a dark painted rim when it has room; only lit
        pixels go to the glowmask."""
        r = RAMPS[mat]
        f = pick(self.lib, max(w, 3), max(h, 3), w * 31 + h, tag).crop((0, 0, w, h))
        lum = [0.3 * p[0] + 0.59 * p[1] + 0.11 * p[2] for p in f.getdata()]
        lo, hi = min(lum), max(lum)
        cx, cy, rad = (w - 1) / 2, (h - 1) / 2, max(0.5, min(w, h) / 2)
        rim = w >= 4 and h >= 4
        for y in range(h):
            for x in range(w):
                k0 = int((lum[y * w + x] - lo) / max(1, hi - lo) * 2.999)
                if rim and (x in (0, w - 1) or y in (0, h - 1)):
                    self.px[x0 + x, y0 + y] = RAMPS['iron'][1 + k0] + (255,)
                    continue
                dd = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5 / rad
                c = r[min(7, 3 + k0 + (1 if dd < 0.5 else 0))]
                self.px[x0 + x, y0 + y] = c + (255,)
                self.gx[x0 + x, y0 + y] = c + (255,)
        for y in range(h):
            for x in range(w // 2):
                for img in (self.px, self.gx):
                    img[x0 + w - 1 - x, y0 + y] = img[x0 + x, y0 + y]


# ------------------------------------------------------------------ a variant ------------------------------------------------------------------

class Variant:
    face = -1                                         # the side the model faces in Blockbench (-z)

    def __init__(self, host, rows=96, width=128, extra_sources=()):
        self.host = host
        gp, tp = host_files(host)
        self.geo = json.load(open(gp))
        self.g = self.geo['minecraft:geometry'][0]
        self.added = []
        self.cloned = set()
        self.p = Painter(tp, rows, width, library([(gp, tp)] + list(extra_sources)))
        self.host_png = tp
        hg = tp[:-4] + '_glowmask.png'                     # the host's own lit pixels (Mebahel's eyes) stay lit
        if os.path.exists(hg):
            self.p.glow.paste(Image.open(hg).convert('RGBA'), (0, 0))
            self.p.gx = self.p.glow.load()

    # -- bones --
    def bones(self):
        return {b['name']: b for b in self.g['bones']}

    def B(self, bone):
        return bone if isinstance(bone, dict) else self.bones()[bone]

    def bone(self, name, parent, pivot, rotation=None):
        b = {'name': name, 'pivot': list(pivot), 'cubes': []}
        if parent:
            b['parent'] = parent
        if rotation:
            b['rotation'] = list(rotation)
        self.g['bones'].append(b)
        return b

    def hide(self, *names):
        for b in self.g['bones']:
            if b['name'] in names:
                b['cubes'] = []

    def drop(self, *names):
        """Removes bones (and their cubes) the variant has no use for (a host's empty spare bones)."""
        self.g['bones'] = [b for b in self.g['bones'] if b['name'] not in names]
        live = {id(c) for b in self.g['bones'] for c in b.get('cubes', [])}
        self.added = [c for c in self.added if id(c) in live]          # a dropped grafted bone's cubes leave the added list too

    def neutral(self, *names):
        """Clears a host bone's rest rotation (Mebahel poses its arms and head at rest): our animations key every pose, and a mirrored pair
        only reads as one at a neutral rest."""
        for b in self.g['bones']:
            if b['name'] in names:
                b.pop('rotation', None)

    def clone_mirror(self, src, name, parent):
        """A host bone and its cubes copied across x = 0 onto another parent (a weapon for the other hand): positions and pivots mirrored,
        y and z rotations negated, box UVs flagged mirror, per-face UVs with east and west swapped."""
        s = self.bones()[src]
        b = self.bone(name, parent, [-s['pivot'][0], s['pivot'][1], s['pivot'][2]],
                      [s['rotation'][0], -s['rotation'][1], -s['rotation'][2]] if s.get('rotation') else None)
        for c0 in s.get('cubes', []):
            c = json.loads(json.dumps(c0))
            c['origin'][0] = -(c0['origin'][0] + c0['size'][0])
            if isinstance(c['uv'], dict):
                if 'east' in c['uv'] or 'west' in c['uv']:
                    c['uv']['east'], c['uv']['west'] = c0['uv'].get('west'), c0['uv'].get('east')
                    c['uv'] = {k: v for k, v in c['uv'].items() if v}
            else:
                c['mirror'] = not c0.get('mirror', False)
            if 'rotation' in c:
                c['rotation'] = [c0['rotation'][0], -c0['rotation'][1], -c0['rotation'][2]]
                c['pivot'] = [-c0['pivot'][0], c0['pivot'][1], c0['pivot'][2]]
            self.cloned.add(id(self._add(b, c)))
        return b

    def sprite_weapon(self, png_path, side_bones, grip, px=0.7, depth=0.7, hand=(5.5, 12.5, -0.5), tilt=0):
        """A weapon built from the mod's own item sprite the way Mebahel builds them in its models: one thin cube per run of opaque pixels
        in each sprite row, its broad faces painted with exactly those pixels (the sprite pasted into the added rows), never scaled. The
        sprite lies in the side (y-z) plane: its right goes forward (-z), its top goes up; grip is the sprite pixel the fist closes on.
        side_bones: (left arm, right arm); the left weapon sits at +x, the right one is its mirror at -x (same paint).
        tilt is a geo (file) rotation about x: negative raises the tip (the sprite's diagonal is 45° up), positive lowers it.
        Returns the two weapon bones (pivot at the fist, for animations)."""
        im = Image.open(png_path).convert('RGBA')
        u0, v0 = self.p.region(im.width, im.height)
        self.p.img.paste(im, (u0, v0))
        gx, gy = grip
        out = []
        for k, (arm, sx) in enumerate(((side_bones[0], 1), (side_bones[1], -1))):
            hx, hy, hz = hand[0] * sx, hand[1], hand[2]
            b = self.bone(('weapon_l', 'weapon_r')[k], arm, [hx, hy, hz], [tilt, 0, 0] if tilt else None)
            for r in range(im.height):
                c = 0
                while c < im.width:
                    if im.getpixel((c, r))[3] == 0:
                        c += 1
                        continue
                    c0 = c
                    while c < im.width and im.getpixel((c, r))[3] > 0:
                        c += 1
                    n = c - c0
                    z = hz - (c - gx) * px                   # sprite right is forward (-z)
                    y = hy + (gy - r - 1) * px               # sprite top is up
                    uv = {'east': {'uv': [u0 + c0 + n, v0 + r], 'uv_size': [-n, 1]}, 'west': {'uv': [u0 + c0, v0 + r], 'uv_size': [n, 1]},
                          'up': {'uv': [u0 + c0, v0 + r], 'uv_size': [1, 1]}, 'down': {'uv': [u0 + c0, v0 + r], 'uv_size': [1, 1]},
                          'north': {'uv': [u0 + c - 1, v0 + r], 'uv_size': [1, 1]}, 'south': {'uv': [u0 + c0, v0 + r], 'uv_size': [1, 1]}}
                    cube = {'origin': [round(hx - depth / 2, 4), round(y, 4), round(z, 4)], 'size': [depth, px, round(n * px, 4)], 'uv': uv}
                    self._add(b, cube)
            out.append(b)
        return out

    def graft(self, geo_path, png_path, parent, offset, prefix, rotation=None):
        """Another model of the same artist placed whole (its cubes with their own painting): its texture is pasted into the added rows and its
        UVs moved there. offset moves every cube and pivot; bones are renamed prefix + name, the root parented to parent."""
        g = json.load(open(geo_path))['minecraft:geometry'][0]
        im = Image.open(png_path).convert('RGBA')
        u0, v0 = self.p.region(im.width, im.height)
        self.p.img.paste(im, (u0, v0))
        names = {b['name'] for b in g['bones']}
        out = []
        for b0 in g['bones']:
            par = prefix + b0['parent'] if b0.get('parent') in names else parent
            pv = [b0['pivot'][k] + offset[k] for k in range(3)]
            rot = b0.get('rotation') if b0.get('parent') in names else rotation
            b = self.bone(prefix + b0['name'], par, pv, rot)
            for c0 in b0.get('cubes', []):
                c = json.loads(json.dumps(c0))
                c['origin'] = [c0['origin'][k] + offset[k] for k in range(3)]
                if 'pivot' in c:
                    c['pivot'] = [c0['pivot'][k] + offset[k] for k in range(3)]
                if isinstance(c['uv'], dict):
                    for f in c['uv'].values():
                        f['uv'] = [f['uv'][0] + u0, f['uv'][1] + v0]
                else:
                    c['uv'] = [c['uv'][0] + u0, c['uv'][1] + v0]
                self._add(b, c)
            out.append(b)
        return out

    # -- added parts, painted from the host's faces --
    def _add(self, bone, c):
        self.B(bone).setdefault('cubes', []).append(c)
        self.added.append(c)
        return c

    def cube(self, bone, origin, size, spec='host', rotation=None, pivot=None, inflate=0):
        c = {'origin': list(origin), 'size': list(size), 'uv': self.p.slot(size, spec)}
        if inflate:
            c['inflate'] = inflate
        if rotation:
            c['rotation'] = list(rotation)
            c['pivot'] = list(pivot or [origin[i] + size[i] / 2 for i in range(3)])
        return self._add(bone, c)

    def pair(self, bone_l, bone_r, origin, size, spec='host', rotation=None, pivot=None, inflate=0):
        """A cube on bone_l and its mirror across x = 0 on bone_r, sharing one painted slot (mirrored), so both sides match."""
        a = self.cube(bone_l, origin, size, spec, rotation, pivot, inflate)
        o = [-(origin[0] + size[0]), origin[1], origin[2]]
        c = {'origin': o, 'size': list(size), 'uv': list(a['uv']), 'mirror': True}
        if inflate:
            c['inflate'] = inflate
        if rotation:
            c['rotation'] = [rotation[0], -rotation[1], -rotation[2]]
            pv = a['pivot']
            c['pivot'] = [-pv[0], pv[1], pv[2]]
        return a, self._add(bone_r, c)

    # -- host parts placed again (their own UVs) --
    def host_cube(self, sbone, idx=0):
        return self.bones()[sbone]['cubes'][idx]

    def dup(self, bone, sbone, idx, origin, rotation=None, pivot=None, mirror=None, size=None):
        c0 = self.host_cube(sbone, idx)
        c = {'origin': list(origin), 'size': list(size or c0['size']), 'uv': json.loads(json.dumps(c0['uv']))}
        m = c0.get('mirror', False) if mirror is None else mirror
        if m:
            c['mirror'] = True
        if 'inflate' in c0:
            c['inflate'] = c0['inflate']
        if rotation:
            c['rotation'] = list(rotation)
            c['pivot'] = list(pivot or [origin[i] + c['size'][i] / 2 for i in range(3)])
        return self._add(bone, c)

    def dup_pair(self, bone_l, bone_r, sbone, idx, origin, rotation=None, pivot=None):
        a = self.dup(bone_l, sbone, idx, origin, rotation, pivot)
        s = a['size']
        o = [-(origin[0] + s[0]), origin[1], origin[2]]
        r = [rotation[0], -rotation[1], -rotation[2]] if rotation else None
        pv = [-a['pivot'][0], a['pivot'][1], a['pivot'][2]] if rotation else None
        return a, self.dup(bone_r, sbone, idx, o, r, pv, mirror=not a.get('mirror', False))

    # -- the host's own paint, re-shaded by bone --
    def skin(self, rules, glow_rules=()):
        """rules: [(bone name text, material[, (low step, high step)])], first match wins (a bone matches when its name or an ancestor's holds the text). The pixels of
        every face of a matching bone's cubes are re-shaded together (one light range per material, so faces keep their relative light)."""
        bones = self.bones()

        def chain(n):
            while n:
                yield n
                n = bones[n].get('parent')
        regions = {}
        W, H = self.p.base_size
        for b in self.g['bones']:
            rule = next((r for r in rules for n in chain(b['name']) if r[0].lower() in n.lower()), None)
            mat = rule and (rule[1] if len(rule) == 2 else (rule[1],) + tuple(rule[2]))
            if not mat or mat == 'host':  # a tuple (material, low, high) when the rule gives steps
                continue
            for c in b.get('cubes', []):
                if id(c) in {id(a) for a in self.added}:
                    continue
                for x, y, w, h, _ in cube_faces(c):
                    for yy in range(y, min(H, y + h)):
                        for xx in range(x, min(W, x + w)):
                            regions.setdefault(mat, set()).add((xx, yy))
        src = self.p.img.copy()
        sp = src.load()
        for key, pts in regions.items():
            mat, a, z = (key, 1, 6) if isinstance(key, str) else key
            pts = [q for q in pts if sp[q][3] > 0]
            if not pts:
                continue
            lum = {q: 0.3 * sp[q][0] + 0.59 * sp[q][1] + 0.11 * sp[q][2] for q in pts}
            vals = sorted(lum.values())
            lo, hi = vals[len(vals) // 50], vals[-1 - len(vals) // 50]   # light range without the odd outlier pixel
            r = RAMPS[mat]
            for q in pts:
                if mat in GLOWS:
                    k = 3 + min(4, max(0, int((lum[q] - lo) / max(1, hi - lo) * 4.999)))
                    self.p.gx[q] = r[k] + (255,)
                else:
                    k = a + min(z - a, max(0, int((lum[q] - lo) / max(1, hi - lo) * (z - a + 0.999))))
                self.p.px[q] = r[k] + (sp[q][3],)

    # -- a real repaint: the source's shading kept, each colour class laid on its own designed, hue-shifted ramp --
    def regions(self, bone_text=None, include_added=False):
        """Host texture pixels of the bones whose name (or an ancestor's) holds bone_text (all bones when None); with include_added, the
        added and grafted cubes' pixels too (a grafted model's own paint, to repaint it with its new host)."""
        bones = self.bones()

        def chain(n):
            while n:
                yield n
                n = bones[n].get('parent')
        W, H = self.p.img.size if include_added else self.p.base_size
        added = set() if include_added else {id(a) for a in self.added}
        pts = set()
        for b in self.g['bones']:
            if bone_text and not any(bone_text.lower() in n.lower() for n in chain(b['name'])):
                continue
            for c in b.get('cubes', []):
                if id(c) in added:
                    continue
                for x, y, w, h, _ in cube_faces(c):
                    for yy in range(y, min(H, y + h)):
                        for xx in range(x, min(W, x + w)):
                            pts.add((xx, yy))
        return pts

    def recolor(self, rules, keep=0.2, include_added=False, span=(1, 6)):
        """rules: [(bone text or None, test(rgb) -> bool, palette name)], first match per pixel wins. Each rule's pixels are ranked by their
        own light and spread over the palette's middle six steps (full contrast, never black or white), then a share (keep) of the source's
        own colour deviation is mixed back so the paint keeps its life. Palettes are designed ramps (PALETTES): cool shadows, warm lights."""
        src = self.p.img.copy()
        sp = src.load()
        lum = lambda c: 0.3 * c[0] + 0.59 * c[1] + 0.11 * c[2]
        done = set()
        for bone_text, test, pal in rules:
            pts = [q for q in self.regions(bone_text, include_added) if q not in done and sp[q][3] > 0 and self.p.gx[q][3] == 0 and test(sp[q][:3])]
            if not pts:
                continue
            done.update(pts)
            if pal is None:                                             # kept as painted (eyes, lenses)
                continue
            vals = sorted(lum(sp[q]) for q in pts)
            lo, hi = vals[len(vals) // 30], vals[-1 - len(vals) // 30]
            r = PALETTES[pal]
            mean = [sum(sp[q][k] for q in pts) / len(pts) for k in range(3)]
            for q in pts:
                c = sp[q]
                f = min(1.0, max(0.0, (lum(c) - lo) / max(1, hi - lo)))
                t = span[0] + f * (span[1] - span[0])                # a busy source (Mebahel brass) takes a narrower span: rule 6
                i = min(span[1] - 1, int(t))
                a, b = r[i], r[min(span[1], i + 1)]
                fr = t - i if f < 1 else 0
                base = [a[k] + (b[k] - a[k]) * fr for k in range(3)]
                dev = [(c[k] - mean[k]) - (lum(c) - lum(mean)) for k in range(3)]       # the source's own colour wobble, light taken out
                out = tuple(int(min(255, max(0, base[k] + keep * dev[k]))) for k in range(3))
                self.p.px[q] = out + (c[3],)

    def grime(self, bone_text, rows, palette, strength=0.55):
        """Dirt with a cause: the bottom rows of every side face of those bones blended toward a palette's dark steps, strongest at the hem."""
        r = PALETTES[palette]
        added = {id(a) for a in self.added}
        bones = self.bones()
        for b in self.g['bones']:
            if bone_text.lower() not in b['name'].lower():
                continue
            for c in b.get('cubes', []):
                if id(c) in added:
                    continue
                for x, y, w, h, name in cube_faces(c):
                    if name in ('up', 'down') or h < 2:
                        continue
                    for k in range(min(rows, h)):
                        yy = y + h - 1 - k
                        f = strength * (1 - k / max(1, rows))
                        for xx in range(x, x + w):
                            if xx >= self.p.base_size[0] or yy >= self.p.base_size[1]:
                                continue
                            c0 = self.p.px[xx, yy]
                            if c0[3] == 0:
                                continue
                            d = r[2]
                            self.p.px[xx, yy] = tuple(int(c0[j] * (1 - f) + d[j] * f) for j in range(3)) + (c0[3],)

    def shift(self, dy):
        for b in self.g['bones']:
            b['pivot'][1] += dy
            for c in b.get('cubes', []):
                c['origin'][1] += dy
                if 'pivot' in c:
                    c['pivot'][1] += dy

    def finish(self, vid, out_dir):
        d = self.g['description']
        d['identifier'] = 'geometry.' + vid
        d['texture_width'] = self.p.w
        d['texture_height'] = self.p.crop()
        for b in self.g['bones']:
            if not b.get('cubes'):
                b.pop('cubes', None)
        gp, tp = os.path.join(out_dir, vid + '.geo.json'), os.path.join(out_dir, vid + '.png')
        json.dump(self.geo, open(gp, 'w'), indent=1)
        self.p.img.save(tp)
        self.p.glow.save(os.path.join(out_dir, vid + '_glowmask.png'))
        return gp, tp


def asymmetric(v):
    """Added cubes neither centred on x = 0 nor matched by a mirrored twin of the same size."""
    key = lambda o, s: (round(o[0], 2), round(o[1], 2), round(o[2], 2), tuple(round(x, 2) for x in s))
    have = {key(c['origin'], c['size']) for c in v.added}
    bad = []
    for c in v.added:
        o, s = c['origin'], c['size']
        if id(c) in getattr(v, 'cloned', ()) or abs(o[0] + s[0] / 2) < 0.01:          # clones mirror a host bone whole
            continue
        if key([-(o[0] + s[0]), o[1], o[2]], s) not in have:
            bad.append((o, s))
    return bad
