"""Close-up sheet of a keeper geo in Blockbench: python3 tools/keepers/shoot.py <geo> <png> <out.png> [name]  (views: head front, head 3/4, head side, back mane, chest 3/4, whole)"""
import os, sys, time
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
import bb_variants as V
import bb_dwemer as D

gp, tp, out = sys.argv[1:4]
V.load_files('keeper', gp, tp)
D.view('dw', 380, 380)
views = [('head front', [13, 160, -150], [13, 158, -20]), ('head 3/4', [110, 200, -110], [13, 158, -20]), ('head side', [-130, 165, -20], [13, 158, -20]),
         ('back mane', [13, 130, 190], [13, 110, 30]), ('chest 3/4', [-120, 150, -70], [13, 110, 20]), ('whole', [200, 120, -330], [13, 60, 0])]
tiles = []
for n, cam, tgt in views:
    tiles.append((n, D.shot(cam, tgt)))
    time.sleep(0.3)
D.grid(tiles, 3, out, 'keeper')
D.close()
