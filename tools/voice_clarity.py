#!/usr/bin/env python3
"""How clearly each built line of a boss is said, as Whisper hears it (a word it is unsure of is a word a player will miss).

  tools/.cache/venv/Scripts/python tools/voice_clarity.py obliterator

Reads assets/groidcinematics/sounds/voice/<boss>/*.ogg, prints what Whisper heard against what was meant, and the mean and
least word confidence. Runs on Modal (tools/voice_modal.py: clarity).
"""
import glob
import os
import re
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import modal
import voice_modal

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, 'src/main/resources/assets/groidcinematics')


def words(t):
    return re.sub(r"[^a-z' ]+", ' ', t.lower().replace('-', ' ')).split()


def main():
    boss = sys.argv[1]
    import json
    lang = json.load(open(os.path.join(ASSETS, 'lang/en_us.json'), encoding='utf-8'))
    clips = {os.path.basename(f)[:-4]: open(f, 'rb').read() for f in sorted(glob.glob(os.path.join(ASSETS, 'sounds/voice', boss, '*.ogg')))}
    with modal.enable_output(), voice_modal.app.run():
        res = voice_modal.clarity.remote(clips)
    for line, r in res.items():
        meant = lang.get('cine.groidcinematics.%s.%s' % (boss, line), '')
        ok = words(meant) == words(r['heard'])
        print('%-14s %s conf %.2f min %.2f | heard: %s%s' % (line, 'OK ' if ok else 'DIFF', r['conf'], r['minconf'], r['heard'], '' if ok else '   | meant: ' + meant))


if __name__ == '__main__':
    main()
