#!/usr/bin/env python3
"""Set up the Wisp's voice-chat hearing: downloads the Vosk speech library and a small English model, and lays them out as the mod expects:

    <config dir>/groidcinematics_vosk/lib/libvosk.(dll|so|dylib)
    <config dir>/groidcinematics_vosk/model/...

Usage: python tools/setup_vosk.py <path to the server's (or instance's) config folder>

Downloads (about 65 MB, both Apache-2.0): the vosk jar from Maven Central (only its native library is used) and vosk-model-small-en-us-0.15 from alphacephei.com.
Nothing is uploaded anywhere. Run it on the machine that runs the Minecraft server (the speech is turned into text there).
"""
import io, os, shutil, sys, urllib.request, zipfile

JAR = "https://repo1.maven.org/maven2/com/alphacephei/vosk/0.3.45/vosk-0.3.45.jar"
MODEL = "https://alphacephei.com/vosk/models/vosk-model-small-en-us-0.15.zip"
NATIVE = {"win32": ("win32-x86-64", "libvosk.dll"), "linux": ("linux-x86-64", "libvosk.so"), "darwin": ("darwin", "libvosk.dylib")}


def fetch(url):
    print("downloading", url)
    with urllib.request.urlopen(url) as r:
        return io.BytesIO(r.read())


def main():
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    key = "win32" if sys.platform.startswith("win") else "linux" if sys.platform.startswith("linux") else "darwin"
    folder, name = NATIVE[key]
    root = os.path.join(sys.argv[1], "groidcinematics_vosk")
    lib = os.path.join(root, "lib")
    os.makedirs(lib, exist_ok=True)
    with zipfile.ZipFile(fetch(JAR)) as z:
        for n in z.namelist():                                    # the library and, on Windows, the runtime DLLs it needs beside it
            if n.startswith(folder + "/") and n.endswith((".dll", ".so", ".dylib")):
                with z.open(n) as src, open(os.path.join(lib, os.path.basename(n)), "wb") as dst:
                    shutil.copyfileobj(src, dst)
    model = os.path.join(root, "model")
    if os.path.isdir(model):
        shutil.rmtree(model)
    with zipfile.ZipFile(fetch(MODEL)) as z:
        top = z.namelist()[0].split("/")[0]
        z.extractall(root)
    os.rename(os.path.join(root, top), model)
    print("done:", root)


main()
