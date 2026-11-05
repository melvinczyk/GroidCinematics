# Gem-fed beast candidates (owner's picks, 2026-11-05)

The owner went through 75 mobs from six monster mods, rendered in Blockbench (idle animation, 3/4 front), and marked each Candidate, Maybe or Skip.
These are **candidates for the gem-fed beasts** of `POST_AZAZEL.md` (roaming, far-out bosses with real movesets, not stat bumps), not a decision to add all of them.
Nothing here is ported or built. Every jar is a third-party mod: check each licence before porting a model or code, as `POST_AZAZEL.md` section 13 did for the Devourer.

## Source mods

| Short name | Jar (in the `test` instance) | Modid / package | What it is |
|---|---|---|---|
| M3H | `M3H-1.5.3-1.20.1.jar` | `mhheavenandhell` | Monster Hunter creatures (GeckoLib; modid `mhheavenandhell`) |
| Unnamed Monster | `unnamed_monster-1.1.3-forge-1.20.1.jar` | `unnamed_monster` | Monster Hunter creatures (GeckoLib) |
| Kaiju Calamity | `kaiju_calamity-1.0.0.jar` | `kc` | Kaiju-style bosses (GeckoLib) |
| Grugantuar | `kotm_grugantuar-2.0.0-forge-1.20.1.jar` | `kotm_grugantuar` | One boss, three damage-state skins (GeckoLib) |
| Sharp Sweet | `kotmsharpsweet-1.1.0-forge-1.20.1.jar` | `kotmsharpsweet` | Dragan, Dragan Arms and Nectra (GeckoLib) |
| Monster Expansion | `monsterexpansion-1.20.1-v0.7.6.jar` | `monsterexpansion` | Compiled Java models, **no GeckoLib files**: needs in-game look or a Java-model port |

## Candidates (26)

`*` = the owner's note: **maybe memory boss** (could belong in the Delve or Boss Rush instead of the far lands).

| Mob | Mod | Note |
|---|---|---|
| Bulldrome | M3H | |
| Nargacuga | M3H | |
| Plesioth | M3H | also picked from Unnamed Monster: choose one |
| Popo | M3H | |
| Zamtrios | M3H | |
| Rathalos | Unnamed Monster | |
| Anjanath | Unnamed Monster | |
| Barroth | Unnamed Monster | |
| Jyuratodus | Unnamed Monster | |
| Plesioth | Unnamed Monster | also picked from M3H: choose one |
| Grumpzilla | Kaiju Calamity | * maybe memory boss |
| Lucimus | Kaiju Calamity | * maybe memory boss |
| Jet Oxuwar | Kaiju Calamity | * maybe memory boss |
| Vissiyah (base, phases 1, 2 and 3) | Kaiju Calamity | * maybe memory boss. Four models of one boss |
| Nostarion | Kaiju Calamity | |
| Kinghog | Kaiju Calamity | |
| Anguirus (fish) | Kaiju Calamity | |
| Nectra (fish) | Kaiju Calamity | |
| Grugantuar | Grugantuar | * maybe memory boss. Three damage-state skins (75, 50, 25) |
| Dragan | Sharp Sweet | |
| Skrythe | Monster Expansion | texture only, no model preview |
| Rakoth | Monster Expansion | texture only |
| Leivekilth | Monster Expansion | texture only |

(Vissiyah counts as four rows in the 26.)

## Maybe (11)

| Mob | Mod |
|---|---|
| Arzuros, Barioth, Blangonga, Rhenokaika, Tetsucabra, Uragaan | M3H |
| Zinogre | Unnamed Monster |
| Nectra | Sharp Sweet |
| Arborix, Ignathos, Rhyza | Monster Expansion (texture only) |

## Skipped (38)

- **M3H:** Anteka, Apceros, Aptonoth, Basarios, Bullfango, Gendrome, Genprey, Giadrome, Giaprey, Hermitaur, Iodrome, Ioprey, Khezu, Kut-Ku, Malfestio, Palico, Somnacanth, Velocidrome, Velociprey, Vespoid
- **Unnamed Monster:** Baby Seikret, Bitterbug, Bulldrome, Felyne, Gastodon, Gekko, Genprey, Giaprey, Great Girros, Great Jagras, Jagras, Porkeplume, Seikret, Velociprey
- **Kaiju Calamity:** Baby G, Falling Star
- **Sharp Sweet:** Dragan Arms
- **Monster Expansion:** Kobeko

## Observations for the design

- The picks lean to **big, bipedal or quadrupedal bosses with a clear silhouette** (wyverns, brutes, kaiju), which suits the standard in `POST_AZAZEL.md`: a roaming boss with a moveset, not a mob with a gimmick.
- Five picks are flagged as possible **memory bosses**: all Kaiju Calamity plus Grugantuar. They are the most boss-like (phases, damage states), so they may fit the Delve and Boss Rush better than the open world.
- Two duplicates to settle: **Plesioth** (M3H and Unnamed Monster) and **Nectra** (Kaiju fish form is a Candidate, Sharp Sweet is a Maybe).
- Monster Expansion is the only mod without GeckoLib assets; three of its picks (Skrythe, Rakoth, Leivekilth) cannot be evaluated or ported the same way.
- Still to do per pick: read its real moveset in game (the renders are poses, not fights), check the licence, and decide its gem family and which chassis it shares.
