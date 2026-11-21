"""Drive one running dev client instead of relaunching it for every change (docs/AGENT_TESTING.md). Run from GroidWorld/.

  python tools/agent.py start [--mode m[,m2]] [--keep] [--gui] [-- extra gradle args]   launch (background) and wait for the bridge
  python tools/agent.py <bridge command...>       e.g. ping | state | ents 24 zombie | cmd summon zombie ~ ~ ~3 | mode memory | waitidle
  python tools/agent.py log [--all] [--grep RE]   new log lines since the last call (only the telling ones unless --all)
  python tools/agent.py report [LOG]              one summary of a run's log: PASS/FAIL, errors, bad camera frames, shots
  python tools/agent.py stop                      close the client

Several bridge commands in one call: separate them with ';;' (python tools/agent.py "cmd time set day ;; wait 20 ;; shot noon").
"""
import os
import re
import socket
import subprocess
import sys
import time

HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))          # GroidWorld/
ROOT = os.path.dirname(HERE)
LOG = os.path.join(HERE, "run", "logs", "latest.log")
OFFSET = os.path.join(HERE, "run", "logs", ".agent_offset")
GRADLE_LOG = os.path.join(HERE, "run", "logs", "agent_gradle.log")
PORT = int(os.environ.get("GROID_AGENT_PORT", "25599"))
TELLING = re.compile(r"PASS|FAIL|ERROR|Exception|\[agent\]|\[autoshot\]|\[cine\] clip|-test\]|Caused by|\bat com\.groid")


def connect(timeout):
    for host in ("127.0.0.1", "::1"):                 # older bridges bound the IPv6 loopback
        try:
            return socket.create_connection((host, PORT), timeout=timeout)
        except OSError as e:
            err = e
    raise err


def send(lines, timeout=3700):
    with connect(10) as s:
        s.settimeout(timeout)
        f = s.makefile("rw", encoding="utf-8", newline="\n")
        for line in lines:
            f.write(line + "\n")
            f.flush()
            out = []
            while True:
                r = f.readline()
                if not r or r.rstrip("\r\n") == ".":          # the bridge's println ends lines in \r\n on Windows
                    break
                out.append(r.rstrip("\r\n"))
            if len(lines) > 1:
                print(f"> {line}")
            print("\n".join(out))


def up():
    try:
        connect(1).close()
        return True
    except OSError:
        return False


def start(args):
    if up():
        print("already up")
        return
    mode, extra = "agent", []
    gradle = [os.path.join(ROOT, "gradlew.bat") if os.name == "nt" else "./gradlew", ":GroidWorld:runClient"]
    i = 0
    while i < len(args):
        a = args[i]
        if a == "--mode":
            mode = args[i + 1]
            i += 1
        elif a == "--keep":
            gradle.append("-Pkeepworld")
        elif a == "--gui":
            gradle.append("-Pautoshotgui")
        elif a == "--":
            extra = args[i + 1:]
            break
        i += 1
    gradle += [f"-Pautoshot={mode}", f"-Pagentport={PORT}"] + ([] if mode == "agent" else ["-Pagent"]) + extra
    if os.path.exists(OFFSET):
        os.remove(OFFSET)
    with open(GRADLE_LOG, "w") as out:
        p = subprocess.Popen(gradle, cwd=ROOT, stdout=out, stderr=subprocess.STDOUT, start_new_session=True)
    print(f"launched pid {p.pid}: {' '.join(gradle)} (output: run/logs/agent_gradle.log)")
    t0 = time.time()
    while time.time() - t0 < 900:
        if p.poll() is not None:
            print(f"client exited ({p.returncode}) before the bridge opened; tail of agent_gradle.log:")
            print("".join(open(GRADLE_LOG, errors="replace").readlines()[-30:]))
            sys.exit(1)
        if up():
            print(f"bridge up after {time.time() - t0:.0f}s")
            send(["ping"])
            return
        time.sleep(2)
    print("timed out waiting for the bridge")
    sys.exit(1)


def log(args):
    show_all = "--all" in args
    pat = None
    if "--grep" in args:
        pat = re.compile(args[args.index("--grep") + 1])
    if not os.path.exists(LOG):
        print("no log yet")
        return
    off = int(open(OFFSET).read()) if os.path.exists(OFFSET) else 0
    size = os.path.getsize(LOG)
    if off > size:
        off = 0                                       # a new run's log
    with open(LOG, "rb") as f:
        f.seek(off)
        data = f.read().decode("utf-8", "replace")
    with open(OFFSET, "w") as o:
        o.write(str(size))
    rows = [l for l in data.splitlines() if (show_all or TELLING.search(l)) and (pat is None or pat.search(l))]
    if len(rows) > 300:
        print(f"... {len(rows) - 300} earlier lines left out")
        rows = rows[-300:]
    print("\n".join(rows) if rows else "(nothing new)")


def report(args):
    path = args[0] if args else LOG
    lines = open(path, errors="replace").read().splitlines()
    passes = [l for l in lines if re.search(r"\bPASS\b", l)]
    fails = [l for l in lines if re.search(r"\bFAIL\b", l)]
    clips = [l for l in lines if "[cine] clip" in l]
    shots = [m.group(1) for l in lines for m in [re.search(r"(\S+\.png)", l)] if m and ("autoshot" in l or "Saved screenshot" in l)]
    errors, seen = [], set()
    start = next((i for i, l in enumerate(lines) if "[autoshot] at " in l), 0)      # from the world being up: boot-time errors are the pack's
    for i, l in enumerate(lines):
        if i < start:
            continue
        if "/WARN]" in l or "[mixin/]" in l or "/INFO]" in l and "Exception" not in l:
            continue                                  # the pack's own load-time noise
        if re.search(r"/ERROR\]|Exception|Caused by", l):
            key = re.sub(r"\d+", "#", l.split("]: ")[-1])[:160]
            if key in seen:
                continue
            seen.add(key)
            frame = next((x.strip() for x in lines[i + 1:i + 15] if "at com.groid" in x), "")
            errors.append(l.strip()[:300] + (f"\n      {frame}" if frame else ""))
    modes = [l.split("mode ")[1].split(" ")[0] for l in lines if "[autoshot] mode " in l and " begins" in l]
    print(f"log: {path}")
    print(f"modes: {', '.join(modes) or '-'}")
    print(f"PASS {len(passes)}  FAIL {len(fails)}  bad camera frames {len(clips)}  screenshots {len(shots)}  distinct errors {len(errors)}")
    for l in fails:
        print("  FAIL " + l.split("FAIL", 1)[1].strip()[:240])
    if clips:
        print("  first bad frames:")
        for l in clips[:5]:
            print("   " + l.split("[cine] clip", 1)[1].strip()[:200])
    if errors:
        print("  errors:")
        for e in errors[:15]:
            print("   " + e)
    if shots:
        print("  shots: " + " ".join(shots[-20:]))
    ended = next((l for l in reversed(lines) if "[autoshot] done" in l or "plan done" in l), None)
    print("plan finished" if ended else "plan did not finish (crashed, still running or stopped early)")


def main():
    a = sys.argv[1:]
    if not a or a[0] in ("-h", "--help"):
        print(__doc__)
        return
    if a[0] == "start":
        return start(a[1:])
    if a[0] == "log":
        return log(a[1:])
    if a[0] == "report":
        return report(a[1:])
    if a[0] == "stop":
        a = ["quit"]
    if not up():
        print("bridge is not up: python tools/agent.py start")
        sys.exit(1)
    send([c.strip() for c in " ".join(a).split(";;") if c.strip()])


if __name__ == "__main__":
    main()
