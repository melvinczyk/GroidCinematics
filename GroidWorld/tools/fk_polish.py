"""Follow-through for the KOTM added clips (kinghog_fk.py, grugantuar_fk.py): the polish a hand animator adds after the blocking.

polish(poses, stance, L): returns poses with
  * the head lagging the body by `lag` s (a heavy head is dragged by the shoulders, not locked to them),
  * an overshoot after every snap pose (the body / arms / body drop carry `over` of their last move past the mark for `settle` s, then ease back):
    a blow lands and the mass rings through it instead of stopping dead,
  * a rebound before every snap pose (a small move AWAY from the blow just before it: the anticipation a stiff windup lacks).
Hit times stay where they were: the overshoot comes after the contact frame, the rebound ends on it.
"""
ROT = ('body', 'upper_body', 'left_arm', 'right_arm')


def polish(poses, stance, L, lag=0.08, over=0.14, settle=0.09, rebound=0.06):
    state = {k: list(v) for k, v in stance.items()}
    out = []
    for t, d, snap in poses:
        prev = {k: list(v) for k, v in state.items()}
        d = dict(d)
        head = d.pop('head', None)
        if snap:
            # anticipation: just before the blow, wind a little the other way
            tb = t - 0.07
            back = {}
            for b in ROT + ('body.pos', 'upper_body.pos'):
                if b in d and b in prev:
                    a0, a1 = prev[b][0 if b in ROT else 1], d[b][0 if b in ROT else 1]
                    if abs(a1 - a0) > 6:
                        v = list(prev[b])
                        i = 0 if b in ROT else 1
                        v[i] = a0 - (a1 - a0) * rebound
                        back[b] = v
            if back and not out or back and out and out[-1][0] < tb - 0.02:
                out.append((tb, back, False))
        out.append((t, d, snap))
        for k, v in d.items():
            state[k] = list(v)
        if head is not None:
            out.append((round(t + lag, 4), {'head': head}, False))
            state['head'] = list(head)
        if snap and t + settle < L - 0.05:
            ov = {}
            for b in ROT + ('body.pos', 'upper_body.pos'):
                if b in d and b in prev:
                    i = 0 if b in ROT else 1
                    delta = d[b][i] - prev[b][i]
                    if abs(delta) > 6:
                        v = list(d[b])
                        v[i] = d[b][i] + delta * over
                        ov[b] = v
            if ov:
                out.append((t + settle, ov, False))
    out.sort(key=lambda p: p[0])
    # a head pose that lands after the next full pose must not undo it: keep only times below L
    return [p for p in out if p[0] < L - 0.01]
