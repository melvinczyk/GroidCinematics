"""Small helpers shared by the host models: mirroring a part to the other side."""


def X(x, w, sx):
    """Origin x of a cube w wide given for the +X side, on side sx (+1 / -1)."""
    return x if sx > 0 else -(x + w)


def mat(m, sx):
    """A per-face material dict with east/west swapped for the mirrored side."""
    if sx > 0 or not isinstance(m, dict):
        return m
    out = dict(m)
    out['east'], out['west'] = m.get('west', m.get('*')), m.get('east', m.get('*'))
    return out


def rot(r, sx):
    return None if r is None else [r[0], r[1] * sx, r[2] * sx]


def piv(p, sx):
    return None if p is None else [p[0] * sx, p[1], p[2]]


def side(model, bone, sx, x, y, z, w, h, d, m, inflate=0.0, r=None, p=None):
    """A cube on side sx, everything given for the +X side."""
    return model.cube(bone, [X(x, w, sx), y, z], [w, h, d], mat(m, sx), inflate, rot(r, sx), piv(p, sx))
