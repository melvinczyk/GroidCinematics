#!/usr/bin/env python3
"""The Divine Chariot's speech: no voice, a sound that sounds like talking (as Undertale does it).

Writes
  assets/groidcinematics/sounds/voice/azazel/blip1..blip5.ogg    one short blip each: three stacked, slightly detuned
                                                                  square-ish voices (a root, a fifth, an octave), "many voices
                                                                  at once", low and a little hollow
  assets/groidcinematics/sounds.json                              event voice.azazel.blip (the five, picked at random)
The scenes play one blip per letter typed (azazel/client/AzazelTalk), pitched a little at random.

Needs numpy and ffmpeg.  python tools/gen_azazel_blip.py
"""
import os
import subprocess
import tempfile
import wave

import numpy as np

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "groidcinematics")
OUT = os.path.join(ROOT, "sounds", "voice", "azazel")
SR = 44100
# semitones from G2 for each of the five blips
STEPS = [0, 2, -3, 5, -5]


def square(freq, n, duty=0.5, soft=6):
    t = np.arange(n) / SR
    ph = (t * freq) % 1.0
    # a soft-edged square: tanh of a sine keeps the buzz of a square without the click of one
    return np.tanh(soft * np.sin(2 * np.pi * (ph - (duty - 0.5) * 0.5)))


def blip(semi, seed):
    rng = np.random.default_rng(seed)
    n = int(SR * 0.085)
    root = 98.0 * 2 ** (semi / 12)
    voices = [
        (root, 0.55, 0.50),
        (root * 1.5 * 1.004, 0.32, 0.40),  # the fifth, a hair sharp
        (root * 2.0 * 0.995, 0.22, 0.30),  # the octave, a hair flat
        (root * 0.5, 0.25, 0.50),          # one under
    ]
    y = np.zeros(n)
    for f, a, d in voices:
        # each voice slides a little, as a spoken syllable does
        slide = 1 + 0.045 * np.linspace(0, 1, n) * (1 if rng.random() > 0.5 else -1)
        t = np.cumsum(f * slide) / SR
        ph = t % 1.0
        y += a * np.tanh(5 * np.sin(2 * np.pi * (ph - (d - 0.5) * 0.4)))
    # a hollow throat: a one-pole low pass, then a hair of the low voice's own breath
    k = 0.32
    z = 0.0
    for i in range(n):
        z += k * (y[i] - z)
        y[i] = z
    env = np.minimum(1, np.arange(n) / (SR * 0.006)) * np.exp(-np.arange(n) / (SR * 0.045))
    y *= env
    y /= max(1e-6, np.abs(y).max())
    return (y * 0.8).astype(np.float32)


def write_ogg(name, y):
    with tempfile.TemporaryDirectory() as tmp:
        wav = os.path.join(tmp, "b.wav")
        with wave.open(wav, "wb") as w:
            w.setnchannels(1)
            w.setsampwidth(2)
            w.setframerate(SR)
            w.writeframes((y * 32767).astype("<i2").tobytes())
        subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", wav, "-c:a", "libvorbis", "-q:a", "4", name], check=True)


def main():
    os.makedirs(OUT, exist_ok=True)
    for i, s in enumerate(STEPS, 1):
        write_ogg(os.path.join(OUT, f"blip{i}.ogg"), blip(s, 7 + i))
    # one line into sounds.json, in the file's own one-entry-per-line style (the rest of the file is left as it is)
    path = os.path.join(ROOT, "sounds.json")
    with open(path, encoding="utf-8") as f:
        lines = f.read().split(chr(10))
    names = ", ".join('{"name": "groidcinematics:voice/azazel/blip%d", "volume": 0.9}' % i for i in range(1, len(STEPS) + 1))
    entry = '  "voice.azazel.blip": {"sounds": [%s]},' % names
    lines = [ln for ln in lines if not ln.startswith('  "voice.azazel.blip"')]
    lines.insert(1, entry)
    with open(path, "w", encoding="utf-8", newline=chr(10)) as f:
        f.write(chr(10).join(lines))
    print("wrote", len(STEPS), "blips")


if __name__ == "__main__":
    main()
