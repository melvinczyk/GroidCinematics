"""The Memory Hall portal's hum: a seamless 10 s loop (docs/delve/MEMORY_HALL.md). Every tone is a whole number of cycles in the loop, the
noise is built in the frequency domain, so the end meets the start with no click. Mono (a positioned sound).
Run from GroidWorld/:  python tools/make_portal_hum.py"""
import subprocess, tempfile, os
import numpy as np
import soundfile as sf

SR, DUR = 44100, 10
n = SR * DUR
t = np.arange(n) / SR
rng = np.random.default_rng(7)

def tone(f, a=1.0, ph=0.0):
    return a * np.sin(2 * np.pi * f * t + ph)

def lfo(f, depth, ph=0.0):                      # f in whole tenths of a Hz: a whole number of cycles in the loop
    return 1 - depth + depth * (0.5 + 0.5 * np.sin(2 * np.pi * f * t + ph))

drone = tone(55.0, 0.8) + tone(55.3, 0.6) + tone(82.5, 0.35, 1.0) + tone(110.2, 0.25, 2.0)
drone *= lfo(0.2, 0.25)
choir = (tone(330.0, 0.10) + tone(495.0, 0.07, 0.7) + tone(660.3, 0.05, 1.9) + tone(990.0, 0.035, 2.6)) * lfo(0.3, 0.7, 1.0)
shimmer = (tone(1320.0, 0.02) + tone(1980.4, 0.015, 1.3) + tone(2640.0, 0.01, 0.4)) * lfo(0.5, 0.9, 2.2) * lfo(0.2, 0.5)
spec = np.zeros(n // 2 + 1, complex)            # airy breath, 500 to 3200 Hz, periodic by construction
fr = np.fft.rfftfreq(n, 1 / SR)
band = np.exp(-((np.log(np.maximum(fr, 1) / 1200.0)) ** 2) / 0.6)
spec = band * np.exp(1j * rng.uniform(0, 2 * np.pi, len(fr)))
spec[0] = 0
air = np.fft.irfft(spec, n)
air = air / np.abs(air).max() * 0.12 * lfo(0.2, 0.8, 0.5)
x = drone * 0.55 + choir + shimmer + air
x = x / np.abs(x).max() * 0.55
out = os.path.join('src', 'main', 'resources', 'assets', 'groidcinematics', 'sounds', 'memory_portal_hum.ogg')
with tempfile.TemporaryDirectory() as d:
    w = os.path.join(d, 'hum.wav')
    sf.write(w, x.astype(np.float32), SR, subtype='PCM_16')
    subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', w, '-ac', '1', '-c:a', 'libvorbis', '-q:a', '3', out], check=True)
print(out, os.path.getsize(out), 'bytes')
