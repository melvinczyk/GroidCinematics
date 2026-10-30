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

## Fully fixed (hit like nothing against scaled players), before 0.139.0

Tremorzilla, Chesed, Geburah, Malkuth, Paimon, Hadean Enforcer, Possessed Paladin, Ender Dragon, Annihilation Alpha, The Obliterator,
Azazel human, Roaring Knight, and the Void Worm's bite. Partly fixed: Helvar's moves, Azazel's and the Twisted Warden's own moves,
Dagonzilla Evolved's beam and grab, Cataclysm's magic projectiles, the EEEAB lasers. What is left of this list: below (0.139.0).

## Note on the old audit run

`boss/DamageAudit` loaded `Boss Base Armor.zip` and `Nether Attributes.zip` but not `Auto Leveling.zip`, so bosses spawned near level 10
instead of their pinned 295–680: its "MATCH" lines checked the right formula at the wrong level.

## Our code, 2026-10-30 (0.137.1)

Our moves written as fixed numbers now multiply them by the boss's live attack damage over the mod's own base attack (the number they were
written against), never under ×1, as `Pursuers.scale` does: Tremorzilla (30), Paimon (9), Dagonzilla Evolved's pillars (45), the Kaizo Knight's
spells (20). The pack's datapack and Auto Leveling now reach them; an Ultra/Evolved attack modifier counts once (Tremorzilla's Ultra-only literal
bumps on the stomp and the ram were removed). Left as they are: the Ender Dragon (no attack attribute, not levelled; `dragon_damage` config) and
the Hunt's Sky Lance (a pylon with no attack and no level). Still to do: the other mods' own fixed moves (table above).

## Their own moves, 2026-10-30 (0.139.0)

Rule (the user's): raising a boss's attack damage raises every blow it deals by the same factor. `boss/BossScale` is one hurt-event hook: a
blow a boss's mod writes as a number lands for that number × live attack ÷ the attack its mod gives it (`DefaultAttributes`), never under ×1.
The part of a blow that is a share of the victim's max health is kept as written (only the number scales). Projectile-typed blows are left
(Auto Leveling's projectile bonus already raises them, more per level than attack). Blows of ours that already scale wrap themselves in
`BossScale.own`. Each compat registers its bosses with what their fixed moves are; the raw amount is taken at LivingAttackEvent (a player's
blow is scaled by difficulty before LivingHurtEvent). Read from the pack's jars (decompiled, javap for Legendary Monsters):

| Boss | Fixed moves now scaled | Reference attack | How they are told apart |
|---|---|---|---|
| Void Worm | bite 8–16 | 5 (its own) | every non-projectile blow (it never reads attack) |
| Azazel | launch 8, pull 5, wind 5, wheel 4 | 8 (his launch: the mod leaves attack at the game's 2) | every blow but ours (`own`) |
| Azazel (human) | stomp, scythes, spears, charge 10–30 | 30 (the charge) | every non-projectile blow |
| Hadean Enforcer | sprint 24, kick 8, uppercut 12, jump 10/14, charge 30 + 10%, spin/barrage 1.5–2 + % | 10 | exact table (number + share) |
| Twisted Warden | spin 15 + 1.875%, swipe 41.67, ring 22.5/30, sonic shot 5 + 2.5% | 20 | its own type `ydtwo:twisted_warden_attack`, table |
| Dagonzilla Evolved | grab 5/tick and 60, slam 60, beam 30 (also as our titan_beam), pulses 5/10 | 45 | exact table on mob_attack / titan_beam |
| Cataclysm's eight | every effect they leave (flame strike, storms, runes, rift, death laser, tongue...) | each one's own | direct entity ≠ boss; the number is the effect's `getDamage()`, the rest a health share; Ignis's bash 4 + 2% |
| Immortal | laser, shuriken | 12 | direct entity; share from `IMob.getDamageAmountByTargetHealthPct` |
| Underworld Knight (Helvar) | sword waves | 15 | direct entity `SwordWaveEntity` |
| Roaring Knight | spells 5–18, both phases (Kaizo's own ×3 stays) | 20 | every blow that is not a mob attack (was Kaizo-only) |
| The Obliterator | every blow (number × 1.5 + a health share) | 27 (a slash, as its Pursuers) | share noted from `IAnimatedBoss.entityBasedHpDamage` (`compat/legendary/mixin/HpShareMixin`) |
| Possessed Paladin | 14, 16, 18 × 1.15, some + 3% | 15 | exact table; its damaging blocks (11 × n + min) are left |

Ours: the titans' walking stomps (Tremorzilla 45, Dagonzilla 55/70) and knock-down crush/roar (30, 12) now × `BossScale.of`; Tremorzilla's
Ultra-only 60 stomp is gone (Ultra's +50% attack is in the factor). Left as they are (the user's call): the Ender Dragon, the Wither and the
three FD bosses (no attack attribute), and every projectile-typed blow. Too small to bother: the Kraken's trident 5, the Infernal Dragon's 3–4.
Not verified in game yet: the Legendary Monsters mixin and the Paladin table were read from bytecode; the exact-table bosses fall back to
"not scaled" if a mod's numbers change.

## A strength per boss, 2026-10-30 (0.140.0)

No special case for Auto Leveling: it is one more multiplier on attack damage, ours to set. Every written move is a fixed multiple of the
boss's attack (written number ÷ its mod's own attack), whatever raises that attack. On top, each boss has a strength (`boss/BossStrength`,
`config/groidcinematics-bossdamage.json`, default 1): `/groid config > Boss fights > Boss move strength`, 0 to 100, live; it multiplies only
the written part of a blow (a health share stays). The multiples per move: the table below.

### Every Apex and Mythic boss's moves, as multiples of its attack (0.140.0)

Multiple = written number ÷ the attack its mod gives it ("+ n% hp": a share of the victim's max health on top, kept). Melee: the mod's own
attack-damage hits (1× unless noted). Projectile-typed and the five no-attack bosses are not scaled.

| Boss (own attack) | Melee | Written moves (multiple of attack) |
|---|---|---|
| Paimon (9) | 1× | arena 0.2–0.4, beam 0.53, shockwave 0.67, line 0.89, orb 0.91, satellite/strike 1.0, impact/spear 1.1–1.2, eruption/rings 1.4–1.6, burst 1.8, final beam/spirit 2.0, **final explosion 3.8** |
| Tremorzilla (30) | — (ours only) | knock-down roar 0.4, crush 1.0, release 0.67, swim 0.8, stomps 0.47–1.33 × phase 1–1.6, walking stomp 1.5, **beam 3.3** |
| Dagonzilla Evolved (45) | 1× (scratch, tail; slam +10) | pulses 0.11–0.22, grab tick 0.11, beam 0.67, pillars 0.44–0.53, grab/slam 1.33, walking stomp 1.56 |
| Void Worm (5) | — | **bite 1.6–3.2** |
| Azazel (8: his launch) | — | wheel 0.5, pull/wind 0.63, launch 1.0; ours 0.45–0.75 of live attack |
| Azazel human (30: charge) | — | spikes/push 0.33, scythe 0.5–0.83, spear 0.67, stomp 0.83, charge 1.0 |
| Hadean Enforcer (10) | — | barrage/spin 0.15–0.2 + 0.75–1% hp, kick 0.8, jump 1.0–1.4, uppercut 1.2, **sprint 2.4, charge 3.0 + 10% hp** |
| Twisted Warden (20) | ours: attack | sonic shot 0.25 + 2.5% hp, spin 0.75 + 1.9% hp, ring 1.1–1.5, **swipe 2.1** |
| Helvar / Underworld Knight (15) | 1×; ours 0.6 | sword waves ~0.33 × speed |
| Roaring Knight (20) | 1× | spells 0.25–0.9 (×3 in Kaizo) |
| The Obliterator (27: slash) | — | blows 0.44–1.28 + 3–10% hp |
| Possessed Paladin (15) | — | 1.07–1.38, some + 3% hp |
| Ancient Remnant (25) | 1× × config | earthquake/stele 0.44 (stele is projectile-typed: not scaled) |
| Ender Guardian (16) | 1× + 10–15% hp | void runes 1.25 |
| Ignis (14) | 1× × config | shield bash 0.29 + 2% hp, flame strikes 0.43–0.57 + hp share |
| Maledictus (13) | 1× + 5–25% hp | **phantom halberds 2.3** |
| Netherite Monstrosity (25) | 1× + 12% hp | flare bomb/flame jet: projectile-typed |
| Scylla (18) | 1× + 8–9% hp | lightning area 0.44, storm 0.83 + 6% hp, anchor 1.4, **storm serpent (snake) 1.9** |
| The Harbinger (9) | 1× + 6% hp | missiles/laser: projectile-typed; **death laser 4.4 + 10% hp** |
| The Leviathan (15) | 1× + 5–10% hp | abyss blast 0.67 + 10% hp, rift 0.67, tongue 0.4 |
| Immortal (12) | 1× + hp share | laser, shuriken: config × 1–1.5 + hp share |
| Lux (ours) | 0.5–1.2 of live attack | — |
| Annihilation Pursuer / Alpha | slash = 1× | laser 0.3 |
| Kept as they are | Ender Dragon, Wither, Chesed, Geburah, Malkuth | no attack attribute |
