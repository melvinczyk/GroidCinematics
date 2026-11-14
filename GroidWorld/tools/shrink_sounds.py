"""Re-encodes the mod's sound effects smaller (0.242.0): mono for anything up to 20 s (an entity sound must be mono to fade with distance; stereo
ones played at full volume everywhere), 44.1 kHz at most, Vorbis q3. A file is replaced only if the result is under 90% of it.

    uv run --with soundfile --with numpy python tools/shrink_sounds.py [--dry]        (from GroidWorld/)

ffmpeg decodes, libsndfile (soundfile) encodes: the Mac's ffmpeg has only its weak built-in Vorbis.

Never touched: sounds/voice (the cloned takes: a second lossy pass over speech was tried on 2026-10-28 and sounded awful) and sounds/music
(already q3, tools/make_*_music.py). Run it once after porting a mod's sounds; running it again changes nothing (nothing gets under 90%).
"""
import concurrent.futures as cf, json, os, subprocess, sys, tempfile

import numpy as np
import soundfile as sf

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets")
SKIP = ("/sounds/voice/", "/sounds/music/")
DRY = "--dry" in sys.argv


def probe(p):
    r = subprocess.run(["ffprobe", "-v", "error", "-show_entries", "stream=channels,sample_rate:format=duration", "-of", "json", p], capture_output=True, text=True)
    j = json.loads(r.stdout)
    s = j["streams"][0]
    return int(s["channels"]), int(s["sample_rate"]), float(j["format"]["duration"])


def one(p):
    old = os.path.getsize(p)
    try:
        ch, rate, dur = probe(p)
    except Exception as e:
        return p, old, old, "unreadable"
    out_ch = 1 if (dur <= 20 and ch > 1) else ch
    out_rate = min(rate, 44100)
    fd, tmp = tempfile.mkstemp(suffix=".ogg")
    os.close(fd)
    try:
        raw = subprocess.run(["ffmpeg", "-v", "error", "-i", p, "-map", "0:a:0", "-ac", str(out_ch), "-ar", str(out_rate), "-f", "f32le", "-"], capture_output=True)
        if raw.returncode != 0 or not raw.stdout: return p, old, old, "failed"
        pcm = np.frombuffer(raw.stdout, dtype="<f4").reshape(-1, out_ch)
        with sf.SoundFile(tmp, "w", out_rate, out_ch, format="OGG", subtype="VORBIS", compression_level=0.7) as f:      # Vorbis q3
            for i in range(0, len(pcm), 8192): f.write(pcm[i:i + 8192])       # in blocks: libsndfile crashes on one long Vorbis write
        new = os.path.getsize(tmp)
        if new >= old * 0.9: return p, old, old, "kept"
        if not DRY:
            with open(tmp, "rb") as a, open(p, "wb") as b: b.write(a.read())
        return p, old, new, "smaller"
    finally:
        os.remove(tmp)


if __name__ == "__main__":
    files = [os.path.join(dp, f) for dp, _, fn in os.walk(ROOT) for f in fn if f.endswith(".ogg")]
    files = [f for f in files if not any(s in f.replace(os.sep, "/") for s in SKIP)]
    with cf.ProcessPoolExecutor(6) as ex: res = list(ex.map(one, files, chunksize=8))
    old = sum(r[1] for r in res)
    new = sum(r[2] for r in res)
    kinds = {}
    for r in res: kinds[r[3]] = kinds.get(r[3], 0) + 1
    print(f"{len(res)} sounds: {old / 1048576:.1f} MB -> {new / 1048576:.1f} MB {kinds}{' (dry run)' if DRY else ''}")
    for r in res:
        if r[3] in ("failed", "unreadable"): print(" ", r[3], r[0])
