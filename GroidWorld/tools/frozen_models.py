"""The Frozen Prison's own mobs (docs/delve/FROZEN_WAVE.md): the Frostbound Prisoner and the Cellmaster, on Cataclysm's Draugr and Royal
Draugr (the Frosted Prison's own kept), by docs/MOB_ART.md. Registered with bb_variants:

    python3 tools/bb_variants.py sheet <id> out.png
"""
from variant_kit import Variant


def host_c_draugr():
    """The Prisoner's host as it ships (reference sheet)."""
    return Variant('c_draugr', rows=64)


def host_royal_draugr():
    """The Cellmaster's host as it ships (reference sheet)."""
    return Variant('royal_draugr', rows=64)


MODELS = {'host_c_draugr': host_c_draugr, 'host_royal_draugr': host_royal_draugr}
