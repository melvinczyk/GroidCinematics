"""
Builds data/groidcinematics/memory/delve/talents.json: the class talent trees (docs/delve/UPGRADES.md).

Every base class has three paths of four talents. A path is a chain: a talent needs the one before it in its path. Talents cost 1, 2, 3 and 4 talent points
(a class earns one point per rank; ranks 1-10 come from the class's XP), so ten points buy exactly one whole path, or a spread of the cheap early talents
across all three. Variants share their base class's tree. Effects use the same vocabulary as boons (Build.fx), so no talent needs code of its own.

    python tools/gen_talents.py            (from GroidWorld/)

Budget rules (TalentTest checks them): a whole path adds at most +0.16 life steal, +0.5 thorns, -0.22 damage taken, +0.30 crit chance, +12 health.
"""
import json

OUT = "src/main/resources/data/groidcinematics/memory/delve/talents.json"
COST = [1, 2, 3, 4]
ICON = {"red": "reforge_red", "blue": "reforge_blue", "green": "reforge_green", "orange": "reforge_orange", "purple": "reforge_purple", "yellow": "reforge_yellow"}
TIER_ICON = ["small1", "small2", "big1", "big3"]


# ---- effect helpers (every one is a Build.fx effect) ----
def attr(a, v, op="multiply_base"):
    return {"t": "attr", "attr": "minecraft:generic." + a, "op": op, "v": v}


def hp(n): return attr("max_health", n, "add")
def dmg(p): return attr("attack_damage", p)
def aspd(p): return attr("attack_speed", p)
def spd(p): return attr("movement_speed", p)
def armor(n): return attr("armor", n, "add")
def tough(n): return attr("armor_toughness", n, "add")
def kbr(n): return attr("knockback_resistance", n, "add")
def taken(p): return {"t": "taken_mult", "v": -p}
def risk(p): return {"t": "taken_mult", "v": p}
def thorns(v): return {"t": "thorns", "v": v}
def steal(v): return {"t": "lifesteal", "v": v}
def killheal(v): return {"t": "kill_heal", "v": v}
def killabsorb(v): return {"t": "kill_absorb", "v": v}
def lowhp(v): return {"t": "low_health", "v": v}
def first(v): return {"t": "first_strike", "v": v}
def when(w, v): return {"t": "dmg", "when": w, "v": v}
def crit(chance, mult): return {"t": "crit", "chance": chance, "v": mult}
def critfx(effect, dur, amp=0): return {"t": "crit_effect", "effect": "minecraft:" + effect, "dur": dur, "amp": amp, "chance": 1}
def frag(v): return {"t": "frag_mult", "v": v}
def heal(v): return {"t": "heal_mult", "v": v}
def react(v): return {"t": "reaction_mult", "v": v}
def novaw(v): return {"t": "hurt_nova", "v": v}
def nth(every, share, ignite=False):
    f = {"t": "nth_hit", "amp": every, "v": share}
    if ignite: f["effect"] = "ignite"
    return f
def markat(n): return {"t": "mark_at", "v": n}
def mark(n, share): return {"t": "mark", "amp": n, "v": share}
def burst_on(on, share, r=3, cd=40, chance=1):
    f = {"t": "proc", "on": on, "act": "burst", "v": share, "r": r, "cd": cd}
    if chance < 1: f["chance"] = chance
    return f
def proc(on, act, v, chance=1, r=0, cd=0):
    f = {"t": "proc", "on": on, "act": act, "v": v}
    if chance < 1: f["chance"] = chance
    if r: f["r"] = r
    if cd: f["cd"] = cd
    return f
def buff(on, effect, dur, amp=0, cd=0):
    f = {"t": "proc", "on": on, "act": "effect", "v": 0, "effect": "minecraft:" + effect, "dur": dur, "amp": amp}
    if cd: f["cd"] = cd
    return f
def firefx(secs): return {"t": "hit_fire", "v": secs}


def node(cls, path, i, name, desc, color, fx):
    pid = path.lower().replace(" ", "_")
    return {"id": f"{cls}_{pid}_{i + 1}", "class": cls, "name": name, "desc": desc, "tier": i + 1, "cost": COST[i], "path": path,
            "needs": "" if i == 0 else f"{cls}_{pid}_{i}", "icon": f"{ICON[color]}_{TIER_ICON[i]}", "fx": fx}


TREES = {
    "warrior": [
        ("Bastion", "blue", [
            ("Iron Skin", "Take 5% less damage", [taken(.05)]),
            ("Shield Wall", "+2 armor, +1 toughness", [armor(2), tough(1)]),
            ("Stand Firm", "Each room starts with 4 shield", [proc("room_start", "absorb", 4)]),
            ("Immovable", "Take 7% less, cannot be knocked back", [taken(.07), kbr(.6)])]),
        ("Reprisal", "red", [
            ("Spiked Plate", "Reflect 10% of damage taken", [thorns(.10)]),
            ("Counterblow", "Struck: a blast hits foes nearby", [burst_on("hurt", .6, 3, 40)]),
            ("Blood Price", "Kills heal 1 health", [killheal(1.0)]),
            ("Wall of Thorns", "Reflect 20% more; struck, you shield and blast", [thorns(.20), novaw(.8)])]),
        ("Command", "yellow", [
            ("Veteran", "+6% damage", [dmg(.06)]),
            ("Heavy Blows", "Every 4th blow sends a shockwave", [nth(4, .5)]),
            ("Rally", "Kills give 1.5 shield", [killabsorb(1.5)]),
            ("Warlord", "+8% damage, +4 health", [dmg(.08), hp(4)])]),
    ],
    "ranger": [
        ("Marksman", "yellow", [
            ("Steady Aim", "+10% damage to far foes", [when("far", .10)]),
            ("Longshot", "8% chance for a 1.7x critical", [crit(.08, 1.7)]),
            ("Eagle Eye", "+15% damage to far foes", [when("far", .15)]),
            ("Deadeye", "Marks burst a hit sooner; +7% crit chance", [markat(4), crit(.07, 2.0)])]),
        ("Hunter", "green", [
            ("Snare", "25% of hits chill the foe", [proc("hit", "chill", 40, .25)]),
            ("Tracker", "+10% damage to marked foes", [when("marked", .10)]),
            ("Quarry", "+15% damage to elites", [when("elite", .15)]),
            ("Apex Hunter", "+20% damage to elites and +5% speed", [when("elite", .20), spd(.05)])]),
        ("Skirmisher", "blue", [
            ("Light Step", "+5% speed", [spd(.05)]),
            ("Fleet", "+6% speed, +2 health", [spd(.06), hp(2)]),
            ("Hit and Run", "Kills give Speed II for 3 seconds", [buff("kill", "speed", 60, 1, 40)]),
            ("Phantom", "Struck: Speed for 3 seconds; take 6% less", [{"t": "hurt_effect", "effect": "minecraft:speed", "dur": 60, "amp": 1, "chance": 1}, taken(.06)])]),
    ],
    "berserker": [
        ("Bloodlust", "red", [
            ("Thirst", "+2% life steal", [steal(.02)]),
            ("Rage", "+15% damage when you are low", [lowhp(.15)]),
            ("Feast", "Kills heal 1 health", [killheal(1.0)]),
            ("Unbound", "+20% damage when low, +2% life steal", [lowhp(.20), steal(.02)])]),
        ("Reaver", "orange", [
            ("Rend", "25% of hits make the foe bleed", [proc("hit", "bleed", 1, .25)]),
            ("Open Wounds", "+12% damage to bleeding foes", [when("bleeding", .12)]),
            ("Gore", "Kills burst the foes nearby", [burst_on("kill", .5, 3, 20)]),
            ("Butcher", "More bleeding, +12% damage to the bleeding", [proc("hit", "bleed", 1, .2), when("bleeding", .12)])]),
        ("Hardy", "green", [
            ("Thick Skin", "+4 health", [hp(4)]),
            ("Pain Tolerance", "Take 5% less damage", [taken(.05)]),
            ("Scarred", "+2 armor, +1 toughness", [armor(2), tough(1)]),
            ("Undying Fury", "Struck: 4 shield (every 10s); +4 health", [proc("hurt", "absorb", 4, 1, 0, 200), hp(4)])]),
    ],
    "duelist": [
        ("Precision", "yellow", [
            ("Keen", "6% chance for a 1.8x critical", [crit(.06, 1.8)]),
            ("Opening Strike", "+25% damage to the first blow on a foe", [first(.25)]),
            ("Lethal Edge", "6% chance for a 2.2x critical", [crit(.06, 2.2)]),
            ("Perfect Form", "6% crit chance (2.4x), +30% opening strike", [crit(.06, 2.4), first(.30)])]),
        ("Tempo", "purple", [
            ("Light Feet", "+5% speed", [spd(.05)]),
            ("Flurry", "+6% attack speed", [aspd(.06)]),
            ("Momentum", "Crits give Haste for 3 seconds", [critfx("haste", 60)]),
            ("Whirlwind", "+8% attack speed; kills give Speed", [aspd(.08), buff("kill", "speed", 60, 0, 40)])]),
        ("Poise", "blue", [
            ("Evasion", "Take 4% less damage", [taken(.04)]),
            ("Focus", "+2 health, +1 armor", [hp(2), armor(1)]),
            ("Parry", "Struck: 3 shield (every 5s)", [proc("hurt", "absorb", 3, 1, 0, 100)]),
            ("Untouchable", "Take 6% less, +4% speed", [taken(.06), spd(.04)])]),
    ],
    "pyromancer": [
        ("Inferno", "orange", [
            ("Kindle", "+10% damage to burning foes", [when("burning", .10)]),
            ("Spreading Flame", "Kills burst the foes nearby", [{"t": "kill_burst", "v": .10}]),
            ("Immolate", "+15% damage to burning foes", [when("burning", .15)]),
            ("Pyre", "Longer burns, bigger kill bursts", [firefx(5), {"t": "kill_burst", "v": .15}])]),
        ("Ember Ward", "red", [
            ("Ash Skin", "Take 4% less damage", [taken(.04)]),
            ("Cinder Cloak", "Struck: the attacker ignites", [proc("hurt", "ignite", 3)]),
            ("Heat Haze", "+2 armor, +2 health", [armor(2), hp(2)]),
            ("Phoenix", "Each room starts with 5 shield; +4 health", [proc("room_start", "absorb", 5), hp(4)])]),
        ("Spellburn", "purple", [
            ("Spark", "20% of hits burst for a little damage", [burst_on("hit", .35, 2.5, 20, .2)]),
            ("Overload", "+15% reaction damage", [react(.15)]),
            ("Combustion", "Every 4th blow is a fiery shockwave", [nth(4, .6, True)]),
            ("Meteor", "Kills call a big burst; +15% reactions", [burst_on("kill", .6, 4, 40), react(.15)])]),
    ],
    "bulwark": [
        ("Fortress", "blue", [
            ("Plated", "+2 armor", [armor(2)]),
            ("Reinforced", "+2 toughness", [tough(2)]),
            ("Unmoved", "Cannot be knocked back", [kbr(.7)]),
            ("Colossus", "Take 8% less, +4 health", [taken(.08), hp(4)])]),
        ("Shatter", "red", [
            ("Shield Bash", "Struck: a blast hits foes nearby", [burst_on("hurt", .5, 3, 40)]),
            ("Shockwave", "Struck with shield: bigger blast", [novaw(.8)]),
            ("Earthquake", "Every 4th blow sends a shockwave", [nth(4, .6)]),
            ("Avalanche", "Heavier shield blasts and shockwaves", [novaw(.7), nth(3, .4)])]),
        ("Aegis", "green", [
            ("Guard Up", "Kills give 1 more shield", [killabsorb(1.0)]),
            ("Rest Shield", "Each room starts with 3 shield", [proc("room_start", "absorb", 3)]),
            ("Phalanx", "Clearing a room heals 6% health", [proc("room_clear", "heal", .06)]),
            ("Last Stand", "Struck: 5 shield (every 8s); take 5% less", [proc("hurt", "absorb", 5, 1, 0, 160), taken(.05)])]),
    ],
    "stormcaller": [
        ("Tempest", "purple", [
            ("Static", "12% more hits shock the foe", [proc("hit", "shock", 1, .12)]),
            ("Conduit", "+10% damage to shocked foes", [when("shocked", .10)]),
            ("Chain Lightning", "Hits arc to a second foe", [proc("hit", "chain", .3, 1, 4, 20)]),
            ("Storm Lord", "More shocks, +10% damage to shocked foes", [proc("hit", "shock", 1, .15), when("shocked", .10)])]),
        ("Galeforce", "blue", [
            ("Gale", "+5% speed", [spd(.05)]),
            ("Charged", "+6% attack speed", [aspd(.06)]),
            ("Overcharge", "+20% reaction damage", [react(.20)]),
            ("Thunderstep", "Kills give Speed II for 4 seconds", [buff("kill", "speed", 80, 1, 60), spd(.04)])]),
        ("Grounded", "green", [
            ("Grounding", "Take 4% less damage", [taken(.04)]),
            ("Insulation", "+2 armor, +2 health", [armor(2), hp(2)]),
            ("Surge", "Struck: foes nearby are shocked", [proc("hurt", "shock", 1, 1, 3, 60)]),
            ("Lightning Rod", "Struck with shield: big blast; take 5% less", [novaw(1.0), taken(.05)])]),
    ],
    "gambler": [
        ("High Stakes", "yellow", [
            ("Loaded", "5% chance for a 2.4x critical", [crit(.05, 2.4)]),
            ("Double Down", "5% more crit chance", [crit(.05, 2.4)]),
            ("Jackpot", "4% crit chance, 2.8x damage", [crit(.04, 2.8)]),
            ("All In", "5% crit chance, 3x damage; take 10% more", [crit(.05, 3.0), risk(.10)])]),
        ("Greed", "orange", [
            ("Pickpocket", "+10% Fragments", [frag(.10)]),
            ("Cut of the Pot", "Clearing a room pays 4 Fragments", [proc("room_clear", "frag", 4)]),
            ("Fat Purse", "+15% Fragments", [frag(.15)]),
            ("The House Wins", "+20% Fragments; rooms pay 4 more", [frag(.20), proc("room_clear", "frag", 4)])]),
        ("Luck", "green", [
            ("Lucky Charm", "+2 health", [hp(2)]),
            ("Fold", "Take 5% less damage", [taken(.05)]),
            ("Safety Net", "Struck: 4 shield (every 8s)", [proc("hurt", "absorb", 4, 1, 0, 160)]),
            ("Ace", "+4% crit chance, +4 health", [crit(.04, 2.4), hp(4)])]),
    ],
    "alchemist": [
        ("Brewing", "green", [
            ("Potent", "Healing +15%", [heal(.15)]),
            ("Quick Brew", "Clearing a room heals 6% health", [proc("room_clear", "heal", .06)]),
            ("Elixir", "Healing +20%", [heal(.20)]),
            ("Panacea", "Each room starts with Regeneration; healing +15%", [buff("room_start", "regeneration", 120), heal(.15)])]),
        ("Toxins", "purple", [
            ("Venom", "25% of hits poison the foe", [proc("hit", "poison", 60, .25)]),
            ("Corrode", "+12% damage to poisoned foes", [when("poisoned", .12)]),
            ("Plague", "Kills poison the foes nearby", [proc("kill", "poison", 80, 1, 4)]),
            ("Pandemic", "+20% reactions, more poison", [react(.20), proc("hit", "poison", 60, .15)])]),
        ("Transmutation", "yellow", [
            ("Gold Touch", "+10% Fragments", [frag(.10)]),
            ("Transmute", "Kills give 1 shield", [killabsorb(1.0)]),
            ("Hardened Flesh", "+4 health", [hp(4)]),
            ("The Great Work", "Each room starts with 4 shield; healing +10%", [proc("room_start", "absorb", 4), heal(.10)])]),
    ],
    "summoner": [
        ("Horde", "red", [
            ("Gathering", "+8% damage per foe on you (up to 5)", [when("surrounded", .08)]),
            ("Pack Tactics", "+10% more per foe on you", [when("surrounded", .10)]),
            ("Swarm Heart", "Kills heal 0.5 health", [killheal(.5)]),
            ("Legion", "+12% more per foe on you, +4 health", [when("surrounded", .12), hp(4)])]),
        ("Spirits", "blue", [
            ("Wardstone", "Each room starts with 3 shield", [proc("room_start", "absorb", 3)]),
            ("Soul Link", "Kills heal 0.5 health", [killheal(.5)]),
            ("Spirit Shield", "Take 5% less damage", [taken(.05)]),
            ("Lich", "Kills make nearby foes bleed; heal 1 more", [proc("kill", "bleed", 1, 1, 4), killheal(1.0)])]),
        ("Arcane", "purple", [
            ("Focus", "+2 health", [hp(2)]),
            ("Siphon", "+2% life steal", [steal(.02)]),
            ("Haunt", "Blows build marks that burst on the fifth", [mark(5, .06)]),
            ("Overlord", "+8% damage; each room starts with 4 shield", [dmg(.08), proc("room_start", "absorb", 4)])]),
    ],
}


def main():
    out = []
    for cls, paths in TREES.items():
        for path, color, nodes in paths:
            assert len(nodes) == 4, (cls, path)
            for i, (name, desc, fx) in enumerate(nodes):
                out.append(node(cls, path, i, name, desc, color, fx))
    json.dump({"_comment": "Class talent trees (docs/delve/UPGRADES.md). Generated by tools/gen_talents.py: do not edit by hand. A path is a chain; tiers cost 1-4 talent points.",
               "ranks": [40, 100, 180, 280, 400, 540, 700, 880, 1100, 1350], "talents": out}, open(OUT, "w", encoding="utf8", newline="\n"), indent=1)
    print(len(out), "talents")


if __name__ == "__main__":
    main()
