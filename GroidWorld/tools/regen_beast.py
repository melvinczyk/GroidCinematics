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
    fam, name = model.split('/')
    log = os.path.join(HERE, '..', 'run/review/regen_%s.log' % name)
    os.makedirs(os.path.dirname(log), exist_ok=True)
    open(log, 'w').write('')
    py = sys.executable
    if '--no-gen' not in sys.argv:
        run('generator', [py, 'tools/' + gen], log)
    run('unwrap', [py, 'tools/unwrap_anims.py'], log)
    src = json.load(open(os.path.join(HERE, 'refs/rig_src', name + '.animation.json')))['animations']
    A = json.load(open(os.path.join(RES, 'animations', fam, name + '.animation.json')))['animations']
    ours = [k for k in A if not k.endswith('_src') and k not in ('idle', 'walk', 'run', 'sprint') and (k not in src or k.startswith('g_'))]   # 0.269: never the mod's base clips
    print('our clips:', len(ours))
    run('ground fix (5 passes)', [py, 'tools/bb_ground_fix.py', model, '--passes', '5'] + ours, log)
    run('float fix', [py, 'tools/bb_ground_fix.py', model, '--float'], log)
    run('unwrap again', [py, 'tools/unwrap_anims.py'], log)
    run('restore base clips', [py, 'tools/restore_base_clips.py', name], log)   # 0.269: the generator rewrote idle/walk/run; the mod's own go back (docs/beasts/BASE_CLIPS.md)
    run('head clamp', [py, 'tools/beast_head_clamp.py', model], log)   # 0.269: no head in the ground in our clips
    run('branch norm', [py, 'tools/beast_branch_norm.py', model], log)   # 0.269: every channel starts within +-180 (no full-turn cross-fades)
    rc, out = run('jerk audit', [py, 'tools/beast_jerk_audit.py', model, '--max', '85'], log)
    run('ground check', [py, 'tools/bb_ground_fix.py', model, '--check'] + ours, log)
    rc2, _ = run('fidelity gate', [py, 'tools/beast_fidelity.py', model], log)   # 0.269: UNDER/HEAD/FLOAT/LOW/SPIN against the mod's own: exit 1 = not done
    print('GATE', 'PASS' if rc2 == 0 else 'FAIL (see the log: not done, do not show)')
    print('log:', log)
