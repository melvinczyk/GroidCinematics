#!/usr/bin/env python3
"""The horse voices of Helvar's riders, made from a recording of real neighs (the pack owner's, 2026-10-09): cut into single calls and
dropped, clipped, crushed and echoed until they come out of a nightmare. Needs ffmpeg and soundfile (pip install soundfile; ffmpeg's own Vorbis encoder is stereo-only and Minecraft wants mono).

  python tools/make_rider_sfx.py "<neigh recording>.mp3"        # writes sounds/host/rider_*.ogg and cav_*.ogg (mono, positional)

Cuts are (start, length) seconds in that recording; each voice is cuts + a filter chain (asetrate drops pitch and slows the call).
"""
import os
import subprocess
import sys
import tempfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'groidcinematics', 'sounds', 'host')


def chain(rate, low=6000, drive=0.45, crush=0.0, echo=None, gain=1.0, fade=0.25, length=1.0):
    f = ['asetrate=%d' % int(44100 * rate), 'aresample=44100', 'highpass=f=45', 'lowpass=f=%d' % low,
         'asoftclip=type=tanh:threshold=%g' % drive]
    if crush:
        f.append('acrusher=bits=9:mode=log:aa=1:mix=%g' % crush)
    if echo:
        f.append('aecho=0.8:0.75:%s:%s' % echo)
    f += ['volume=%g' % gain, 'alimiter=limit=0.95', 'afade=t=out:st=%g:d=%g' % (max(0.0, length / rate - fade + 0.3), fade)]
    return ','.join(f)


# name: (start, length, filter chain)
VOICES = {
    'rider_neigh1': (8.45, 2.0, chain(0.62, 4800, 0.4, 0.25, ('90|210|420', '0.5|0.35|0.2'), 1.3, 0.5, length=2.0)),
    'rider_neigh2': (19.1, 2.2, chain(0.55, 4200, 0.35, 0.3, ('110|260|500', '0.5|0.4|0.25'), 1.35, 0.6, length=2.2)),
    'rider_hurt1': (0.35, 0.75, chain(0.7, 5200, 0.3, 0.2, ('60|140', '0.4|0.3'), 1.5, 0.15, length=0.75)),
    'rider_hurt2': (1.9, 0.8, chain(0.66, 5200, 0.3, 0.2, ('60|140', '0.4|0.3'), 1.5, 0.15, length=0.8)),
    'rider_hurt3': (3.9, 0.75, chain(0.62, 5200, 0.3, 0.25, ('60|140', '0.4|0.3'), 1.5, 0.15, length=0.75)),
    'rider_roar': (29.9, 2.3, chain(0.42, 3600, 0.25, 0.35, ('140|330|640|900', '0.55|0.45|0.35|0.25'), 1.6, 0.9, length=2.3)),
    'rider_charge': (16.0, 1.4, chain(0.5, 4200, 0.3, 0.3, ('100|220', '0.5|0.35'), 1.4, 0.3, length=1.4)),
    'rider_death': (5.1, 1.5, chain(0.38, 3400, 0.28, 0.4, ('160|380|700', '0.55|0.45|0.3'), 1.5, 1.1, length=1.5)),
    'cav_neigh': (11.2, 0.85, chain(0.8, 6500, 0.55, 0.0, ('70|160', '0.4|0.25'), 1.2, 0.2, length=0.85)),
    'cav_hurt': (34.4, 0.7, chain(0.85, 6500, 0.5, 0.0, None, 1.3, 0.15, length=0.7)),
    'cav_death': (22.1, 0.7, chain(0.6, 4800, 0.4, 0.2, ('100|240', '0.45|0.3'), 1.4, 0.5, length=0.7)),
}


def main(src):
    import soundfile
    os.makedirs(OUT, exist_ok=True)
    for name, (start, length, filt) in VOICES.items():
        out = os.path.join(OUT, name + '.ogg')
        with tempfile.TemporaryDirectory() as tmp:
            wav = os.path.join(tmp, name + '.wav')
            subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-ss', str(start), '-t', str(length), '-i', src, '-ac', '1', '-af', filt, wav], check=True)
            data, rate = soundfile.read(wav, dtype='float32')
            soundfile.write(out, data, rate, format='OGG', subtype='VORBIS')
        print(name, '%.1fs' % (len(data) / rate), os.path.getsize(out) // 1024, 'KB')


if __name__ == '__main__':
    main(sys.argv[1])
