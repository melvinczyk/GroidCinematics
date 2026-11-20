"""Body views of a keeper geo in Blockbench: python3 tools/keepers/shoot_body.py <geo> <png> <out.png>  (back, back 3/4, side: where the flank plates, mast and mane sit)"""
import os, sys, time
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
import bb_variants as V
import bb_dwemer as D

gp, tp, out = sys.argv[1:4]
V.load_files('keeper', gp, tp)
D.view('dw', 380, 380)
views = [('back', [13, 120, 330], [13, 115, 40]), ('back 3/4', [190, 150, 260], [13, 115, 40]), ('side', [-260, 125, 30], [13, 115, 30])]
tiles = []
for n, cam, tgt in views:
    tiles.append((n, D.shot(cam, tgt)))
    time.sleep(0.3)
D.grid(tiles, 3, out, 'keeper')
D.close()
