"""The Memory Hall's song: the owner's Firelink Shrine (an mp3 kept out of the repo), cut to one seamless cycle and encoded small.
The piece restates its opening at ~137 s, so one cycle (0.5 s .. the matching point, found by cross-correlation) loops without a seam; the cycle's tail
is cross-faded into its head. Mono, 32 kHz, libvorbis through soundfile (the Mac's ffmpeg has only its weak built-in Vorbis).
Run from GroidWorld/:  uv run --with soundfile --with numpy python tools/make_hall_music.py "<Firelink Shrine.mp3>"
memory/client/HallClient plays it in the hall, fading in and out."""
import subprocess, sys, pathlib
import numpy as np
import soundfile as sf

SR = 32000
OUT = pathlib.Path(__file__).parent.parent / "src/main/resources/assets/groidcinematics/sounds/memory/firelink.ogg"
HEAD, GUESS, FADE = 0.5, 137.5, 1.5            # the cycle's start, where the opening comes back (by ear and a spectral match), the cross-fade (s)

raw = subprocess.run(["ffmpeg", "-v", "error", "-i", sys.argv[1], "-ac", "1", "-ar", str(SR), "-f", "f32le", "-"], capture_output=True, check=True).stdout
x = np.frombuffer(raw, dtype=np.float32).astype(np.float64)

h = int(HEAD * SR)
ref = x[h:h + SR * 2]                          # two seconds of the opening, matched within half a second of the guess
lo, hi = int((GUESS - 0.5) * SR), int((GUESS + 0.5) * SR)
best, at = -1e9, lo
for k in range(lo, hi, 4):
    seg = x[k:k + len(ref)]
    c = float(np.dot(seg, ref) / (np.linalg.norm(seg) * np.linalg.norm(ref) + 1e-12))
    if c > best: best, at = c, k
print(f"cycle {HEAD:.2f}..{at / SR:.3f} s (match {best:.3f})")

f = int(FADE * SR)
cycle = x[h:at].copy()
tail = x[at:at + f]                            # what would follow the loop point (the opening again): the head starts as it and fades into the real head
ramp = np.sin(np.linspace(0, np.pi / 2, f)) ** 2
cycle[:f] = cycle[:f] * ramp + tail * (1 - ramp)
cycle *= 0.89 / max(1e-9, np.max(np.abs(cycle)))
OUT.parent.mkdir(parents=True, exist_ok=True)
with sf.SoundFile(str(OUT), "w", SR, 1, format="OGG", subtype="VORBIS", compression_level=0.85) as o:   # in blocks: a one-shot Vorbis write crashes on long files
    for i in range(0, len(cycle), 8192): o.write(cycle[i:i + 8192].astype(np.float32))
print(OUT, f"{len(cycle) / SR:.1f} s, {OUT.stat().st_size // 1024} KB")
