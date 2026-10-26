#!/usr/bin/env python3
"""A watchable preview of a filmed scene: AutoShot's video frames (run/screenshots/cine_<scene>_<i>_t<tick>.png, one every
other tick from `./gradlew runClient -Pautoshot=helvarvideo`) as an MP4 at 10 frames a second, with the scene's voice lines
laid in where the client played them (the "[cine] line <boss>.<line> at scene tick <t>" log lines), a low drone under it
all, and the boss's music from his title on (optional).

  python tools/make_preview.py helvar_intro out.mp4 [--music <ogg>] [--music-at <tick>]
Needs ffmpeg, numpy, soundfile.
"""
import argparse
import glob
import os
import re
import subprocess
import tempfile

import numpy as np
import soundfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SHOTS = os.path.join(ROOT, 'run', 'screenshots')
LOG = os.path.join(ROOT, 'run', 'logs', 'latest.log')
VOICE = os.path.join(ROOT, 'GroidWorld/src/main/resources/assets/groidcinematics/sounds/voice')
SR = 44100


def load(path):
    out = subprocess.run(['ffmpeg', '-loglevel', 'error', '-i', path, '-ac', '1', '-ar', str(SR), '-f', 'f32le', 'pipe:1'],
                         capture_output=True, check=True).stdout
    return np.frombuffer(out, dtype=np.float32).copy()


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('scene')
    ap.add_argument('out')
    ap.add_argument('--music')
    ap.add_argument('--music-at', type=int, default=-1)
    a = ap.parse_args()
    frames = []
    for f in glob.glob(os.path.join(SHOTS, 'cine_%s_*_t*.png' % a.scene)):
        m = re.search(r'_t(\d+)\.png$', f)
        frames.append((int(m.group(1)), f))
    frames.sort()
    if not frames:
        raise SystemExit('no frames for ' + a.scene)
    end_tick = frames[-1][0] + 2
    seconds = end_tick / 20
    # the lines, as the client played them (the last run of this scene in the log)
    cues = []
    for line in open(LOG, encoding='utf-8', errors='ignore'):
        m = re.search(r'\[cine\] line (\w+)\.(\w+) at scene tick (\d+)', line)
        if m:
            cues.append((m.group(1), m.group(2), int(m.group(3))))
    mix = np.zeros(int(seconds * SR) + SR * 6, np.float32)
    t = np.arange(len(mix)) / SR
    mix += 0.05 * np.sin(2 * np.pi * 41 * t) * (0.6 + 0.4 * np.sin(2 * np.pi * 0.07 * t))
    mix += 0.03 * np.sin(2 * np.pi * 55 * t + 0.4 * np.sin(2 * np.pi * 0.11 * t))
    if a.music and a.music_at >= 0:
        mus = load(a.music) * 0.35
        at = int(a.music_at / 20 * SR)
        n = min(len(mus), len(mix) - at)
        if n > 0:
            fade = np.minimum(1, np.arange(n) / (SR * 1.5))
            mix[at:at + n] += mus[:n] * fade
    seen = set()
    for boss, line, tick in cues:
        if (line, tick) in seen:
            continue
        seen.add((line, tick))
        path = os.path.join(VOICE, boss, line + '.ogg')
        if not os.path.exists(path):
            continue
        v = load(path)
        at = int(tick / 20 * SR)
        n = min(len(v), len(mix) - at)
        if n > 0:
            mix[at:at + n] += v[:n] * 0.9
    mix = mix[:int(seconds * SR)]
    mix = mix / max(1.0, np.abs(mix).max() / 0.95)
    with tempfile.TemporaryDirectory() as tmp:
        wav = os.path.join(tmp, 'a.wav')
        soundfile.write(wav, mix, SR, subtype='PCM_16')
        lst = os.path.join(tmp, 'frames.txt')
        with open(lst, 'w') as f:
            for i, (tick, path) in enumerate(frames):
                nxt = frames[i + 1][0] if i + 1 < len(frames) else tick + 2
                f.write("file '%s'\nduration %.3f\n" % (path.replace('\\', '/'), (nxt - tick) / 20))
            f.write("file '%s'\n" % frames[-1][1].replace('\\', '/'))
        subprocess.run(['ffmpeg', '-loglevel', 'error', '-y', '-f', 'concat', '-safe', '0', '-i', lst, '-i', wav,
                        '-vf', 'scale=1280:-2,format=yuv420p', '-r', '20', '-c:v', 'libx264', '-crf', '20', '-preset', 'medium',
                        '-c:a', 'aac', '-b:a', '160k', '-shortest', a.out], check=True)
    print(a.out, '%.1f s, %d frames, %d lines' % (seconds, len(frames), len(seen)))


if __name__ == '__main__':
    main()
