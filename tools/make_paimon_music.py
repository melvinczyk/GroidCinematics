#!/usr/bin/env python3
"""Paimon's fight music, cut from one track (the pack owner's choice, 2026-10-25: "Twin Princes"): its first half scores his first phase, the
climax (the second half, from the hit at 93.3 s to just before the track's own ending fades) his second shape. Each is made to loop.
Needs ffmpeg (native Vorbis, stereo: it is streamed music).

  python tools/make_paimon_music.py "<track>.mp3"      # writes sounds/music/paimon_one.ogg and paimon_two.ogg

Both loops crossfade their tail into their head, so the seam is not heard. (After tools/make_helvar_music.py.)
"""
import os
import subprocess
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'groidcinematics', 'sounds', 'music')
START = 1.0              # seconds: past the track's first silence
SPLIT = 93.34            # the hit where the climax begins
END = 180.3              # where the climax stops, just before the track's ending fades
XFADE = 3.0


def ff(src, filt, name):
    os.makedirs(OUT, exist_ok=True)
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', src, '-filter_complex', filt, '-map', '[o]', '-ar', '44100', '-ac', '2',
                    '-c:a', 'vorbis', '-strict', '-2', '-q:a', '5', os.path.join(OUT, name)], check=True)


def loop(src, lo, hi, name):
    """[lo + XFADE, hi - XFADE] then the tail (fading out) mixed over the head (fading in)."""
    a = hi - XFADE
    ff(src, f'[0:a]asplit=3[x][y][z];[x]atrim={lo + XFADE}:{a},asetpts=PTS-STARTPTS[mid];'
            f'[y]atrim={a}:{hi},asetpts=PTS-STARTPTS,afade=t=out:d={XFADE}[tail];'
            f'[z]atrim={lo}:{lo + XFADE},asetpts=PTS-STARTPTS,afade=t=in:d={XFADE}[head];'
            f'[tail][head]amix=inputs=2:normalize=0[cf];[mid][cf]concat=n=2:v=0:a=1[o]', name)


def main():
    src = sys.argv[1]
    loop(src, START, SPLIT, 'paimon_one.ogg')
    loop(src, SPLIT, END, 'paimon_two.ogg')


if __name__ == '__main__':
    main()
