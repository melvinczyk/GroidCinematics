#!/usr/bin/env python3
"""Regenerates a beast's clips through the whole gate chain (BEAST_PLAYBOOK "after every generation"), one reproducible command.

    python tools/regen_beast.py <fam>/<model> <generator script> [--no-gen]        e.g. m3h/arzurosremaster arzuros_anims.py

Steps (each timed): 1. the generator (writes our clips, retargets the mod's own onto the file it started from the source) 2. unwrap_anims (angle wraps, limb rate limit)
3. bb_ground_fix, 5 passes, on OUR clip names only (never the mod's own) 4. bb_ground_fix --float (lying poses on the ground) 5. unwrap_anims again 6. beast_jerk_audit
(limb steps over 85 degrees: FAIL) 7. bb_ground_fix --check. Our clips = every clip not in tools/refs/rig_src/<model>.animation.json, plus the generic g_* it holds.
0.269: idle/walk/run/sprint are the mod's own, put back by tools/restore_base_clips.py after the last unwrap (with the down set from the mod's death),
then tools/beast_head_clamp.py, and tools/beast_fidelity.py (the gate) runs last (docs/beasts/BASE_CLIPS.md).
Blockbench (MCP on :3000) must be up; run it in the background for fore3 beasts (the generator alone takes ~6 minutes).
"""
import json
import os
import subprocess
import sys
import time

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, '..', 'src/main/resources/assets/groidcinematics')


def run(label, cmd, log):
    t = time.time()
    r = subprocess.run(cmd, cwd=os.path.join(HERE, '..'), capture_output=True, text=True)
    out = (r.stdout + r.stderr).strip()
    open(log, 'a').write('\n=== %s\n%s\n' % (label, out))
    print('%-34s %5.0f s  exit %d  %s' % (label, time.time() - t, r.returncode, out.splitlines()[-1][:90] if out else ''), flush=True)
    return r.returncode, out


if __name__ == '__main__':
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    model, gen = args[0], args[1]
    fam, name = model.rsplit('/', 1)
    log = os.path.join(HERE, '..', 'run/review/regen_%s.log' % name)
    os.makedirs(os.path.dirname(log), exist_ok=True)
    open(log, 'w').write('')
    py = sys.executable
    if '--no-gen' not in sys.argv:
        run('generator', [py, 'tools/' + gen.split()[0]] + gen.split()[1:], log)   # 'm3h_extras_anims.py <model>': a generator's own arguments
    run('unwrap', [py, 'tools/unwrap_anims.py', os.path.join(RES, 'animations', fam, name + '.animation.json')], log)   # 0.269: this beast's file only
    src = json.load(open(os.path.join(HERE, 'refs/rig_src', name + '.animation.json')))['animations']
    A = json.load(open(os.path.join(RES, 'animations', fam, name + '.animation.json')))['animations']
    ours = [k for k in A if not k.endswith('_src') and (k not in src or k.startswith('g_'))]
    print('our clips:', len(ours))
    # 0.269: no Blockbench in the chain (bb_ground_fix took 3-20 min and judged a different pose than the gate): the mod's own clips back, then the
    # Python ground fix on the gate's own model (body, tail, head), all in seconds. docs/beasts/BASE_CLIPS.md
    run('restore originals', [py, 'tools/restore_base_clips.py', model], log)   # every mod clip, + the down and sleep sets from its death and sleep
    # branch norm FIRST: its Euler-twin fixes change how keys interpolate, so a ground fix judged before it misses dips (Barioth's flips: 24 px)
    run('branch norm', [py, 'tools/beast_branch_norm.py', model], log)
    run('de-snap', [py, 'tools/beast_desnap.py', model], log)   # a leg's one-key jump in a stepping loop spread over 0.2 s
    run('ground fix', [py, 'tools/beast_ground_fix.py', model], log)
    run('ground fix 2', [py, 'tools/beast_ground_fix.py', model], log)   # a sniff deeper than the neck cap (35 deg) takes a second pass on top
    run('branch norm', [py, 'tools/beast_branch_norm.py', model], log)   # 0.269: every channel starts within +-180 (no full-turn cross-fades)
    rc, out = run('jerk audit', [py, 'tools/beast_jerk_audit.py', model, '--max', '85'], log)
    rc2, _ = run('fidelity gate', [py, 'tools/beast_fidelity.py', model], log)   # 0.269: UNDER/HEAD/FLOAT/LOW/SPIN against the mod's own: exit 1 = not done
    print('GATE', 'PASS' if rc2 == 0 else 'FAIL (see the log: not done, do not show)')
    print('log:', log)
