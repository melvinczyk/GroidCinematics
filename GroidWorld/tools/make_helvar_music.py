#!/usr/bin/env python3
"""Helvar's fight music, cut from one track (the pack owner's choice, 2026-10-10: "Pontiff Sulyvahn"): the quiet half scores his
first life, the loud half (it opens on a hit) his second. Each is made to loop. Needs ffmpeg with libvorbis (q3, ~110 kbps stereo: it is streamed music, and q5 nearly doubled the jar for no audible gain).

  python tools/make_helvar_music.py "<track>.mp3"      # writes sounds/music/helvar_calm.ogg and helvar_war.ogg

The calm half's tail is crossfaded into its head (the loop is then seamless); the war half loops hard onto its opening hit, which hides the seam.
"""
import os
import subprocess
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'groidcinematics', 'sounds', 'music')
SPLIT = 137.7            # seconds: where the track turns loud
END = 224.9              # where the loud half stops, just before the track's own ending fades
XFADE = 4.0


def ff(src, filt, name):
    os.makedirs(OUT, exist_ok=True)
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', src, '-filter_complex', filt, '-map', '[o]', '-ar', '44100', '-ac', '2',
                    '-c:a', 'libvorbis', '-q:a', '3', os.path.join(OUT, name)], check=True)


def main():
    src = sys.argv[1]
    a, b = SPLIT - XFADE, SPLIT
    # calm: [XFADE, a] then (tail a..SPLIT fading out) mixed over (head 0..XFADE fading in)
    ff(src, f'[0:a]asplit=3[x][y][z];[x]atrim={XFADE}:{a},asetpts=PTS-STARTPTS[mid];'
            f'[y]atrim={a}:{b},asetpts=PTS-STARTPTS,afade=t=out:d={XFADE}[tail];'
            f'[z]atrim=0:{XFADE},asetpts=PTS-STARTPTS,afade=t=in:d={XFADE}[head];'
            f'[tail][head]amix=inputs=2:normalize=0[cf];[mid][cf]concat=n=2:v=0:a=1[o]', 'helvar_calm.ogg')
    ff(src, f'[0:a]atrim={SPLIT}:{END},asetpts=PTS-STARTPTS,afade=t=out:st={END - SPLIT - 0.03}:d=0.03[o]', 'helvar_war.ogg')


if __name__ == '__main__':
    main()
