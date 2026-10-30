# Boss damage audit (tier 4 and 5), 2026-10-29

Read from each mod's own code (pack jars, decompiled) and ours. Question: does a boss's damage follow the attack damage that
AttributeSetter (`Boss Base Armor.zip`) and Auto Leveling (`Auto Leveling.zip`) give it?

## How the pack scales a boss

- **AttributeSetter**: every tier 4/5 boss has an attack_damage line, shred and pierce, except the Annihilation Alpha (none).
  The Ender Dragon and the Wither have **no attack_damage attribute**, so their line does nothing.
- **Auto Leveling**: every tier 4/5 boss is pinned (levels 295 to 680). Per level: attack_damage +2.5% (a MULTIPLY_TOTAL modifier,
  so ×12 at level 435 and ×17.8 at 670), and `projectile_damage_bonus` +3.5%. Only hits whose damage type has the `is_projectile` tag get that bonus
  (mob_projectile, arrow, trident, fireball, wither_skull, thrown, cataclysm:laser / maledictio_sagitta / storm_bringer). Explosions:
  +0.1% per level (almost nothing). **Every other fixed number gets no level bonus at all.**
- Apothic shred/pierce works on any hit the boss is the source of, fixed or not, unless the damage type bypasses armor.

## Per boss

ATK: the hit is attack_damage × a multiplier (it scales). FIXED: a number written in code or config (it does not).

| Boss | Tier | Mod's own moves | Our moves | Verdict |
|---|---|---|---|---|
| Luxtructosaurus | 4 | ATK ×0.5–1.2 (burn 3 fixed) | ATK (LuxFight) | **scales** |
| Tremorzilla | 4 | FIXED 10 (stomp/tail), 20 (beam) | 14–40 × phase 1–1.6, beam 100, swim 24 × live attack ÷ 30 (0.137.1, `TremorBoss.hit`) | **ours scale, its own fixed** |
| Void Worm | 4 | bite FIXED 8–16; shot 4 (mob_projectile: gets the level bonus) | none | **mostly fixed** |
| Infernal Dragon | 4 | ATK ×0.67–1.0 (`attackEntity`); 3–4 fixed odds and ends | none | **scales** |
| Kraken | 4 | tentacle ATK × scale; trident 5 fixed | none | **scales** |
| Sandworm | 4 | ATK (`attackEntity`) | none | **scales** |
| Helvar (underworld_knight) | 4 | melee ATK; sword waves 5, tick hit 12 fixed | 60% of live attack (0.134.1, `HelvarAttacks.damage`) | **scales** |
| Fairkeeper Boros / Ouros | 4 | ATK everywhere; projectiles are % of ATK and also get the projectile bonus | none | **scales** |
| Nameless Guardian | 4 | ATK × config + a share of the target's max health; laser FIXED | ATK (NamelessFight) | **scales (laser fixed)** |
| Realm Warden | 4 | ATK (EEEAB doHurtTarget) | ATK (RealmFight) | **scales** |
| Chesed / Geburah / Malkuth | 4 | FIXED: config number × difficulty multiplier, never attack | none | **fixed** |
| Paimon | 4 | (ours) | every working 2–34 × live attack ÷ 9 (0.137.1, `PaimonHitboxes.scaled`) | **scales** |
| Hadean Enforcer | 4 | FIXED 8–30 + 0.75–10% of target's max health | none | **fixed** |
| Possessed Paladin | 4 | FIXED literal × config 1.15 (+% health on some) | none | **fixed** |
| Ender Dragon | 4 | (replaced) | FIXED × `dragon_damage` (1.0); has no attack attribute | **fixed** |
| Wither | 4 | FIXED skulls 8 (wither_skull: gets the projectile bonus) | none | **projectile bonus only** |
| Azazel | 4 | config 4–8 (launch, pull, wind, wheel), splash, spikes, fangs, lasers, Midas: put on ATK as they land (0.139.0, `AzazelDamage`) | ATK ×0.45–0.75 × move | **scales** |
| Twisted Warden | 4 | FIXED 15–41.67 + % of target health; sonic 5 + 2.5% | ATK (TwistedFight) | **ours scale, its own fixed** |
| Annihilation Pursuer / Alpha | 4 | slash FIXED 18 × config 1.5 | every hit × live attack ÷ slash (0.136.2, `Pursuers.scale`); laser = live attack × 0.3 | **scales** |
| Dagonzilla Evolved | 5 | melee, stomp, tail ATK; grab 60, beam 30, pulses 5–22.5, clash 150 FIXED | pillars 20–24 × live attack ÷ 45 (0.137.1, `DagonAttacks.hit`) | **mixed** |
| Ancient Remnant, Ender Guardian, Ignis, Maledictus, Netherite Monstrosity, Scylla, Harbinger, Leviathan | 5 | melee/area ATK × config + % health; projectiles and spawned effects FIXED config (mob_projectile ones get the projectile bonus, magic/custom ones do not) | none | **melee scales, projectiles mostly fixed** |
| Immortal | 5 | melee ATK; laser, shuriken FIXED | none | **melee scales** |
| The Obliterator | 5 | FIXED literal × config 1.5 + % health | none | **fixed** |
| Azazel (human) | 5 | FIXED config 10–30; splash and flying spikes are mob_projectile (get the projectile bonus) | none | **fixed** |
| Roaring Knight | 5 | FIXED 5–18 (MCreator procedures) | Kaizo: ×3 of those; its spells also × live attack ÷ 20 (0.137.1, `KaizoController.tripleDamage`) | **phase 1 fixed, Kaizo scales** |

## Fully fixed (hit like nothing against scaled players)

Tremorzilla, Chesed, Geburah, Malkuth, Paimon, Hadean Enforcer, Possessed Paladin, Ender Dragon, Annihilation Alpha, The Obliterator,
Azazel human, Roaring Knight, and the Void Worm's bite. Partly fixed: Helvar's moves, the Twisted Warden's own moves,
Dagonzilla Evolved's beam and grab, Cataclysm's magic projectiles, the EEEAB lasers.

## Note on the old audit run

`boss/DamageAudit` loaded `Boss Base Armor.zip` and `Nether Attributes.zip` but not `Auto Leveling.zip`, so bosses spawned near level 10
instead of their pinned 295–680: its "MATCH" lines checked the right formula at the wrong level.

## Our code, 2026-10-30 (0.137.1)

Our moves written as fixed numbers now multiply them by the boss's live attack damage over the mod's own base attack (the number they were
written against), never under ×1, as `Pursuers.scale` does: Tremorzilla (30), Paimon (9), Dagonzilla Evolved's pillars (45), the Kaizo Knight's
spells (20). The pack's datapack and Auto Leveling now reach them; an Ultra/Evolved attack modifier counts once (Tremorzilla's Ultra-only literal
bumps on the stomp and the ram were removed). Left as they are: the Ender Dragon (no attack attribute, not levelled; `dragon_damage` config) and
the Hunt's Sky Lance (a pylon with no attack and no level). Still to do: the other mods' own fixed moves (table above).
