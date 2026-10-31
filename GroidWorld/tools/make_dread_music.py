"""The Labyrinth's score, cut from tools/dread_source/horror.ogg (126 s: a quiet start, a long bed to ~70 s, a tense plateau to ~90 s, the climax 94-115 s).
Three seamless loops, blended in game by memory/client/DreadMusic according to how close the hunters are: calm (roaming), tense (searching), intense (locked on).
Each loop's tail is cross-faded into its head so it repeats without a seam. Run from GroidWorld/: python tools/make_dread_music.py"""
import subprocess, sys, pathlib

SRC = pathlib.Path(__file__).parent / "dread_source" / "horror.ogg"
OUT = pathlib.Path(__file__).parent.parent / "src/main/resources/assets/groidcinematics/sounds/labyrinth"
LIBVORBIS = b"libvorbis" in subprocess.run(["ffmpeg", "-hide_banner", "-encoders"], capture_output=True).stdout
CLIPS = {"dread_calm": (14.0, 68.0, 3.0), "dread_tense": (70.0, 90.0, 2.0), "dread_intense": (95.5, 114.5, 2.0)}   # start, end, cross-fade (s)


def build(name, a, b, x):
    seg = b - a
    f = (f"[0:a]atrim={a}:{a + x},asetpts=PTS-STARTPTS[head];"
         f"[0:a]atrim={a + x}:{b - x},asetpts=PTS-STARTPTS[body];"
         f"[0:a]atrim={b - x}:{b},asetpts=PTS-STARTPTS[tail];"
         f"[tail][head]acrossfade=d={x}:c1=qsin:c2=qsin[blend];[body][blend]concat=n=2:v=0:a=1[out]")
    out = OUT / f"{name}.ogg"
    enc = ["-c:a", "libvorbis", "-q:a", "3"] if LIBVORBIS else ["-c:a", "vorbis", "-strict", "-2", "-b:a", "112k"]      # the Mac build of ffmpeg has only the built-in encoder
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", str(SRC), "-filter_complex", f, "-map", "[out]", "-ar", "44100", "-ac", "2"] + enc + [str(out)], check=True)
    print(out, f"{seg - x:.1f}s")


if __name__ == "__main__":
    OUT.mkdir(parents=True, exist_ok=True)
    for n, (a, b, x) in CLIPS.items():
        build(n, a, b, x)
