"""The added clips of every KOTM beast (docs/beasts/KOTM_OVERHAUL.md), composed from that beast's OWN clips by tools/kotm_blend.py.

blow(clip, strike, pre, post, ...) is one slice around a clip's strike frame (`python tools/kotm_blend.py info <beast>` lists them), amplified and/or
mirrored, whose end is a contact; chained, the blows make a new combination the mod never had, in the mod's own poses. Names here are `g_<name>`.
Each beast is its own: its blows come from its own anatomy (a tail, wings, fists, a jet, a saw, a coil).
"""
import os
import sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from kotm_blend import seg  # noqa: E402


def blow(clip, strike, pre=0.5, post=0.2, amp=1.0, mirror=False, hold=0.08, speed=1.0):
    return seg(clip, max(0.0, strike - pre), strike + post, amp=amp, mirror=mirror, hold=hold, hit=True, speed=speed, strike=strike)


def wind(clip, t0, t1, amp=1.0, mirror=False, hold=0.0, speed=1.0):
    return seg(clip, t0, t1, amp=amp, mirror=mirror, hold=hold, speed=speed)


CLIPS = {
    # Grumpzilla: it listens and it is loud. Stomps that ring out as sound, a roar that is a weapon.
    'gumpzilla': {
        'chorus': [blow('k_stomp', 0.7), blow('k_stomp', 0.7, mirror=True, amp=1.1), blow('k_belly', 0.95, pre=0.8, amp=1.2)],
        'deafen': [wind('roar', 0.0, 1.45, amp=1.1, hold=0.5), blow('attack_3', 0.2, pre=0.2, post=0.5, amp=1.2)],
        'quake': [blow('k_stomp', 0.7), blow('k_stomp', 0.7, mirror=True, amp=1.15), blow('k_stomp', 0.7, amp=1.35), blow('k_belly', 0.95, pre=0.8, amp=1.4)],
        'maul': [blow('k_bite', 0.6, amp=1.1), blow('k_rake', 0.5, amp=1.2), blow('k_tail_l', 0.5, amp=1.2), blow('k_tail_r', 0.5, amp=1.25)],
    },
    # Vissiyah: fire, wings and spines.
    'vissiyah': {
        'firestorm': [blow('k_pounce', 0.5), blow('k_claws', 0.7, mirror=True), blow('k_wingslam', 0.7, amp=1.2)],
        'wingstorm': [blow('k_wingslam', 0.7), blow('k_wingslam', 0.7, mirror=True), blow('k_impale', 0.8, amp=1.15)],
    },
    # Jet Oxuwar: boxing with rockets.
    'oxuwar': {
        'barrage': [blow('k_fist_r', 0.45), blow('k_fist_l', 0.45), blow('k_cross', 0.4), blow('k_jetpunch', 0.6, amp=1.15)],
        'orbital': [wind('k_hover', 0.0, 1.0, hold=0.3), blow('k_slam', 0.75, pre=0.6, amp=1.2)],
        'quake': [blow('k_stomp', 0.7), blow('k_stomp', 0.7, mirror=True, amp=1.15), blow('k_slam', 0.75, pre=0.6, amp=1.35)],
        'haymaker': [blow('k_fist_r', 0.45, amp=1.2), blow('k_hook', 2.2, pre=1.0, amp=1.25), blow('k_jetpunch', 0.6, amp=1.3)],
    },
    # Dragan: blades and strings.
    'thedragan': {
        'tempest': [blow('k_upper', 0.4), blow('k_lower', 0.45), blow('attack5', 0.45, amp=1.1)],
        'execution': [blow('k_dash', 0.55), blow('k_guillotine', 1.4, pre=0.9, amp=1.1)],
        'quake': [blow('k_stomp', 0.7), blow('k_stomp', 0.7, mirror=True, amp=1.15), blow('k_stomp', 0.7, amp=1.35)],
        'bladedance': [blow('k_upper', 0.4, amp=1.15), blow('k_lower', 0.45, amp=1.15), blow('attack5', 0.45, amp=1.2), blow('k_parry', 0.45, amp=1.2)],
    },
    # Anguirus: the ground itself.
    'anguirus_fish': {
        'tectonic': [blow('k_heave', 0.6), blow('k_stomp', 0.7), blow('attack3', 1.15, pre=0.7, amp=1.1)],
        'spinestorm': [wind('k_backspines', 0.0, 0.9, hold=0.3), blow('k_spoil', 0.45, amp=1.1)],
        'quake': [blow('k_stomp', 0.7), blow('k_stomp', 0.7, mirror=True, amp=1.2), blow('k_heave', 0.6, amp=1.3)],
        'rollcrash': [blow('k_under', 0.45), blow('k_surface', 0.5, amp=1.2), blow('attack3', 1.15, pre=0.7, amp=1.3)],
    },
    # Titanosalmon: water.
    'titanosalmon': {
        'tide': [blow('k_tailslap', 0.65), blow('k_tailslap', 0.65, mirror=True), blow('k_breach', 1.1, pre=0.8, amp=1.1)],
        'maelstrom': [blow('k_dive', 1.1, pre=0.9), blow('attack2', 0.62, amp=1.15)],
        'quake': [blow('k_stomp', 0.7), blow('k_stomp', 0.7, mirror=True, amp=1.2), blow('k_stomp', 0.7, amp=1.4)],
        'thrash': [blow('k_tailslap', 0.65, amp=1.15), blow('k_tailslap', 0.65, mirror=True, amp=1.2), blow('k_snap', 0.5, amp=1.2), blow('k_breach', 1.1, pre=0.8, amp=1.3)],
    },
    # Anglopine: quills.
    'anglopine': {
        'quillstorm': [wind('k_bristle', 0.0, 1.4, hold=0.4), blow('attack2', 0.5, amp=1.1), blow('attack3', 1.41, pre=0.8, amp=1.15)],
        'spiral': [blow('attack', 0.55), blow('attack', 0.55, mirror=True), blow('k_emerge', 0.55, amp=1.1)],
        'quake': [blow('k_stomp', 0.7), blow('k_stomp', 0.7, mirror=True, amp=1.2), blow('k_stomp', 0.7, amp=1.4)],
        'bristle_rush': [blow('attack2', 0.5, amp=1.2), blow('attack', 0.55, mirror=True, amp=1.2), blow('attack3', 1.41, pre=0.8, amp=1.3)],
    },
    # Nostarion: the grove.
    'nostarioncompletecherry': {
        'stampede': [blow('k_rear', 0.75, pre=0.9), blow('k_stomp', 0.7), blow('k_antler', 0.6, amp=1.15)],
        'groveburst': [blow('k_plant', 0.7), blow('k_snare', 0.45, amp=1.1)],
        'quake': [blow('k_stomp', 0.7), blow('k_stomp', 0.7, mirror=True, amp=1.2), blow('k_rear', 0.75, pre=0.9, amp=1.35)],
        'gore': [blow('k_antler', 0.6, amp=1.2), blow('k_antler', 0.6, mirror=True, amp=1.25), blow('attack_1', 0.4, amp=1.2), blow('k_rear', 0.75, pre=0.9, amp=1.3)],
    },
    # Nectra: the swarm and its queen.
    'nectra': {
        'swarm': [blow('k_jab', 0.45), blow('attack2', 0.72), blow('k_stingdive', 1.1, pre=0.8, amp=1.1)],
        'decree': [wind('k_command', 0.0, 1.2, hold=0.4), blow('attack4', 0.37, pre=0.3, amp=1.2)],
        'barrage': [blow('k_jab', 0.45, amp=1.2), blow('attack2', 0.72, amp=1.15), blow('attack4', 0.37, pre=0.3, amp=1.25), blow('k_stingdive', 1.1, pre=0.8, amp=1.25)],
        'hive_crush': [blow('attack3', 0.25, pre=0.25, post=0.6, amp=1.3), blow('attack', 0.78, pre=0.6, amp=1.2)],
    },
    # Fish Nectra: sigils and the pin.
    'fish_nectra': {
        'sigilstorm': [wind('k_sigil', 0.0, 1.0, hold=0.3), wind('k_mirror', 0.0, 1.0, hold=0.3)],
        'pinning': [blow('k_pin', 0.4), blow('k_stingdive', 0.65, amp=1.15)],
        'skewer': [blow('k_pin', 0.4, amp=1.2), blow('attack3', 0.3, pre=0.3, post=0.6, amp=1.2), blow('k_stingdive', 0.65, amp=1.3)],
        'hex_flurry': [blow('k_sigil', 0.3, pre=0.3, post=0.6), blow('attack2', 0.3, pre=0.3, post=0.6, amp=1.2), blow('k_pin', 0.4, amp=1.25)],
    },
    # Lucimus: the sky.
    'lucimus': {
        'comet': [blow('k_divebite', 0.7, pre=0.8, amp=1.1)],
        'astral': [blow('attack2', 0.3, pre=0.3, post=0.6), wind('attack3', 0.0, 1.0, hold=0.3), blow('attack', 0.1, pre=0.1, post=0.5, amp=1.2)],
        'rend': [blow('attack', 0.15, pre=0.15, post=0.6, amp=1.2), blow('attack2', 0.3, pre=0.3, post=0.7, amp=1.2), blow('k_divebite', 0.7, pre=0.8, amp=1.3)],
        'seize_crush': [blow('k_seize', 0.4, pre=0.4, post=0.8, amp=1.2), blow('attack3', 0.95, pre=0.9, post=0.5, amp=1.2)],
    },
    # Caligan: the saw.
    'caligan': {
        'sawstorm': [blow('k_sawsweep', 0.5), blow('k_sawlunge', 0.6), blow('k_sawthrow', 0.55, amp=1.15)],
        'scrapnel': [blow('attack2', 0.6), blow('attack', 0.95, pre=0.7, amp=1.1)],
        'quake': [blow('k_sawlunge', 0.6), blow('k_sawsweep', 0.5, mirror=True, amp=1.2), blow('attack2', 0.6, amp=1.35)],
        'sawblender': [blow('k_sawsweep', 0.5, amp=1.2), blow('k_sawsweep', 0.5, mirror=True, amp=1.25), blow('k_sawlunge', 0.6, amp=1.3), blow('attack', 0.95, pre=0.8, amp=1.25)],
    },
    # Skewdan: tail and wings.
    'edit_skewdan': {
        'tailstorm': [blow('k_stail_r', 0.45), blow('k_stail_l', 0.45), blow('attack3', 1.35, pre=0.9, amp=1.1)],
        'wingdrop': [blow('k_wgrab', 0.55), blow('attack2', 1.4, pre=0.8, amp=1.1)],
        'rend': [blow('k_wgrab', 0.55, amp=1.2), blow('k_stail_r', 0.45, amp=1.25), blow('k_stail_l', 0.45, amp=1.25)],
        'cyclone': [blow('k_stail_r', 0.45, amp=1.3), blow('k_stail_l', 0.45, amp=1.3), blow('k_stail_r', 0.45, amp=1.4), blow('attack', 0.15, pre=0.15, post=0.6, amp=1.2)],
    },
    # Titanoserpant: coils.
    'titanoserpant': {
        'constrict': [blow('k_lungebite', 0.55), wind('k_coil', 1.8, 3.0, hold=0.2), blow('k_tlash_r', 0.5), blow('k_tlash_l', 0.5)],
        'whiplash': [blow('k_tlash_r', 0.5, amp=1.2), blow('k_tlash_l', 0.5, amp=1.2, mirror=False), blow('claw', 0.95, pre=0.7)],
        'maul': [blow('k_lungebite', 0.55, amp=1.2), blow('k_tlash_r', 0.5, amp=1.3), blow('k_tlash_l', 0.5, amp=1.3), blow('claw', 0.95, pre=0.7, amp=1.2)],
        'crush_coil': [wind('k_coil', 1.2, 3.0, hold=0.3), blow('k_lungebite', 0.55, amp=1.3)],
    },
}
