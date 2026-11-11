# Gem-fed beast candidates (owner's picks, 2026-11-05; final answers below)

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

## Final answers (2026-11-05, second pass, from the picker: `tools/beast_picker/`)

The owner went through every mob of 11 mods (the six above plus Antarchy, Earth and Water, Infinity, King Gumborah; Anthology has no mobs) in the picker and answered each Beast, Maybe or Not.
This **supersedes the earlier splits** (first 26 / 11 / 38, then 37 / 19 / 63). Counts: **52 Beast, 2 Maybe, 76 Not, none undecided.**

`*` = maybe memory boss (Delve or Boss Rush instead of the far lands).

### Beast (52)

- **M3H (11):** Arzuros, Barioth, Basarios, Bulldrome, Nargacuga, Plesioth (also picked from Unnamed Monster: choose one), Popo, Rhenokaika, Tetsucabra, Uragaan, Zamtrios
- **Unnamed Monster (8):** Anjanath, Barroth, Great Girros, Great Jagras, Jyuratodus, Plesioth (see above), Rathalos, Zinogre
- **Kaiju Calamity (11):** Anguirus (fish), Nectra (fish), Kinghog, Nostarion, Grumpzilla*, Lucimus*, Jet Oxuwar*, Vissiyah* (base and phases 1, 2, 3: four models of one boss)
- **Grugantuar (1):** Grugantuar* (three damage-state skins)
- **Sharp Sweet (2):** Dragan, Nectra (the same Nectra as the Kaiju fish form?)
- **Earth and Water (3):** Anglopine, Dragan (same model as Sharp Sweet's), Titano Salmon
- **Antarchy (11):** Basilisk, Hercules Beetle, King, Kraken, Manticore, Mantis, Nightmare, Queen, Spit Bug, Springbug, Stratoshark
- **Monster Expansion (4):** Arborix, Leivekilth, Rakoth, Skrythe
- **King Gumborah (1):** King Gumborah (texture only, no model preview)

### Maybe (2)

- Emperor Scorpion (Antarchy), Rhyza (Monster Expansion)

### Not (76)

- **M3H:** Anteka, Apceros, Aptonoth, Blangonga, Bullfango, Gendrome, Genprey, Giadrome, Giaprey, Hermitaur, Iodrome, Ioprey, Khezu, Kut-Ku, Malfestio, Palico, Somnacanth, Velocidrome, Velociprey, Vespoid
- **Unnamed Monster:** Baby Seikret, Bitterbug, Bulldrome, Felyne, Gastodon, Gekko, Genprey, Giaprey, Jagras, Porkeplume, Seikret, Velociprey
- **Kaiju Calamity:** Baby G. **Sharp Sweet:** Dragan Arms. **Earth and Water:** Nectra
- **Antarchy (37):** Alpha Jerry, Ant, Apple Cow (and baby), Bed Bug, Big Bertha, Brutalfly, Butterfly, Caterpillar, Cheep, Crawling Blight, Dorrie, Easter Bunny, Elka (and baby), Eye Of The Storm, Flying Squirrel, Flytrap, Gamma Jerry, Infant Jerry, Lucid, Mature Jerry, Molevore, Moleworm, Ouranwood Deer (and baby), Prince, Princess, Reverie, Rolly Polly, Scorpion, Skulking Fright, Stink Bug, Termite, Toreterror, Wasp, Worm Large
- **Monster Expansion:** Ignathos, Kobeko. **Infinity:** Ant, Bishop

Duplicates to settle: **Plesioth** (M3H or Unnamed Monster), **Dragan** (Sharp Sweet or Earth and Water: one model), **Nectra** (Kaiju fish, Sharp Sweet; Earth and Water's is a Not). With 52 Beasts this is a long list: the next step is a first release subset.

## Ported so far

- **Monster Expansion (2026-11-05):** Skrythe, Rhyza, Rakoth, Leivekilth, mobs only (`added/monsterexpansion`, docs/THIRD_PARTY.md): hostile, no items, weapons, armour, riding or taming.
  **Arborix is not ported**: the owner picked it Beast, but it has no attack moves or animations at all (it only wanders, flees, climbs, glides and is ridden), so with the riding and taming cut nothing is left of it as a boss.
  Decide: skip it, or design a moveset for it. Ignathos and Kobeko were Not picks. Rhyza (a Maybe) was ported with the Beasts.
- **KOTM (2026-11-06):** all 14 KOTM-family Beasts, mobs only (`added/kotm`, docs/THIRD_PARTY.md): Grugantuar; Sharp Sweet's Dragan and Nectra; Anglopine, Titanosalmon; Kaiju Calamity's
  Anguirus, Nectra (fish), Kinghog, Nostarion, Grumpzilla, Lucimus, Jet Oxuwar, Vissiyah (with phases one to three); King Gumborah. Hostile, no items, taming, owners or riding.
  Duplicates settled: one Dragan (Sharp Sweet's; Earth and Water never registered its copy); both Beast Nectras are ported, as `nectra` (Sharp Sweet) and `fish_nectra` (Kaiju Calamity).

- **M3H (2026-11-08):** all 11 M3H Beasts, ported 1:1 with their own AI (`added/m3h`, `tools/port_m3h.py`, docs/THIRD_PARTY.md): Arzuros, Barioth, Basarios, Bulldrome,
  Nargacuga, Plesioth, Popo, Rhenokaika, Tetsucabra, Uragaan, Zamtrios (and the Bullfangos Bulldrome calls). Duplicate settled: **Plesioth is M3H's** (Unnamed Monster's not ported).
- **Antarchy (2026-11-10):** all 11 Antarchy Beasts and the Emperor Scorpion (a Maybe), with their own AI (`added/antarchy`, `tools/port_antarchy.py`, docs/THIRD_PARTY.md): Basilisk,
  Hercules Beetle, King, Queen, Kraken, Manticore, Mantis, Nightmare, Spit Bug, Springbug, Stratoshark. The King keeps his decrees; no items, taming, riding, glimmer variants, judgment menu.
- **Unnamed Monster (2026-11-11):** its seven Beasts and its two variants on their models, 1:1 with their own AI (`added/unnamed`, `tools/port_unnamed.py`, docs/THIRD_PARTY.md):
  Anjanath, Barroth, Jade Barroth, Great Girros (with the Girros it calls), Great Jagras, Jyuratodus, Rathalos, Zinogre, Stygian Zinogre. Hostile, no items or natural spawns.

## Observations for the design

- The picks lean to **big, bipedal or quadrupedal bosses with a clear silhouette** (wyverns, brutes, kaiju), which suits the standard in `POST_AZAZEL.md`: a roaming boss with a moveset, not a mob with a gimmick.
- Five picks are flagged as possible **memory bosses**: all Kaiju Calamity plus Grugantuar. They are the most boss-like (phases, damage states), so they may fit the Delve and Boss Rush better than the open world.
- Two duplicates to settle: **Plesioth** (M3H and Unnamed Monster) and **Nectra** (Kaiju fish form is a Candidate, Sharp Sweet is a Maybe).
- Monster Expansion is the only mod without GeckoLib assets; three of its picks (Skrythe, Rakoth, Leivekilth) cannot be evaluated or ported the same way.
- Still to do per pick: read its real moveset in game (the renders are poses, not fights), check the licence, and decide its gem family and which chassis it shares.
