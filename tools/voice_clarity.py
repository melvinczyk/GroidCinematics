#!/usr/bin/env python3
"""How clearly each built line of a boss is said, as Whisper hears it (a word it is unsure of is a word a player will miss),
and whether the line reaches its end: the last two words meant must be heard, sure of themselves -- a line cut off ends
early, or quietly on a word Whisper cannot make out.

  tools/.cache/venv/Scripts/python tools/voice_clarity.py obliterator

Reads assets/groidcinematics/sounds/voice/<boss>/*.ogg, prints what Whisper heard against what was meant, the mean and
least word confidence, and any weak or missing ending. Runs on Modal (tools/voice_modal.py: clarity).
"""
import difflib
import glob
import os
import re
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import modal
import voice_modal

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, 'GroidWorld/src/main/resources/assets/groidcinematics')


def words(t):
    return re.sub(r"[^a-z' ]+", ' ', t.lower().replace('-', ' ')).split()


def like(a, b):
    """Whisper's spelling of a word close enough to the word meant (a letter out in a long word)."""
    return difflib.SequenceMatcher(None, a, b).ratio() >= 0.7


def ending(meant, r):
    """The line reaches its end: the last two words meant are the last two heard (spelling aside), and Whisper is sure
    of them. Returns what is wrong with the ending, or '' when it is sound. (A word carried in the mod's own quotes,
    'Now i fight as..', is compared without them.)"""
    want = [w.strip("'") for w in words(meant)[-2:] if w.strip("'")]
    if not want:
        return ''
    got = [' '.join(words(w)).strip("'") for w, _ in r['words']]
    if len(got) < len(want) or not all(like(got[-len(want) + i], want[i]) for i in range(len(want))):
        return 'MISSING (meant "%s", heard "%s")' % (' '.join(want), ' '.join(got[-len(want):]))
    low = [w for (w, p) in r['words'][-len(want):] if p < 0.5]
    if low:
        return 'WEAK (Whisper unsure of %s)' % ' '.join(low)
    return ''


def main():
    boss = sys.argv[1]
    import json
    lang = json.load(open(os.path.join(ASSETS, 'lang/en_us.json'), encoding='utf-8'))
    clips = {os.path.basename(f)[:-4]: open(f, 'rb').read() for f in sorted(glob.glob(os.path.join(ASSETS, 'sounds/voice', boss, '*.ogg')))}
    with modal.enable_output(), voice_modal.app.run():
        res = voice_modal.clarity.remote(clips)
    weak = []
    for line, r in res.items():
        meant = lang.get('cine.groidcinematics.%s.%s' % (boss, line), '')
        ok = words(meant) == words(r['heard'])
        why = ending(meant, r)
        print('%-14s %s conf %.2f min %.2f | heard: %s%s%s' % (line, 'OK ' if ok else 'DIFF', r['conf'], r['minconf'], r['heard'],
                                                               '' if ok else '   | meant: ' + meant, '' if not why else '   | tail: ' + why))
        if why:
            weak.append(line)
    if weak:
        print('%d lines end weak or cut off: %s' % (len(weak), ', '.join(sorted(weak))))


if __name__ == '__main__':
    main()
