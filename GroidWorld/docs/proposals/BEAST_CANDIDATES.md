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

## Final answers (2026-11-05, from the picker: `tools/beast_picker/`)

The owner went through all 171 entries of 11 mods (the six above plus Antarchy, Earth and Water, Infinity, King Gumborah, Anthology: no mobs) in the picker and answered each Beast, Maybe or Not.
This **supersedes the earlier 26 / 11 / 38 split**. Counts: 37 Beast, 19 Maybe, 63 Not, 1 undecided.

`*` = maybe memory boss (Delve or Boss Rush instead of the far lands).

### Beast (37)

- **M3H:** Bulldrome, Nargacuga, Plesioth (also picked from Unnamed Monster: choose one), Popo, Zamtrios
- **Unnamed Monster:** Anjanath, Barroth, Jyuratodus, Plesioth (see above), Rathalos
- **Kaiju Calamity:** Anguirus (fish), Nectra (fish), Kinghog, Nostarion, Grumpzilla*, Lucimus*, Jet Oxuwar*, Vissiyah* (base and phases 1, 2, 3: four models of one boss)
- **Grugantuar:** Grugantuar* (three damage-state skins)
- **Sharp Sweet:** Dragan (same model as Earth and Water's)
- **Earth and Water:** Anglopine, Titano Salmon
- **Antarchy:** King, Kraken, Manticore, Nightmare, Queen, Spit Bug, Springbug, Stratoshark
- **Monster Expansion:** Leivekilth, Rakoth, Skrythe
- **King Gumborah:** King Gumborah (texture only, no model preview)

### Maybe (19)

- **M3H:** Arzuros, Barioth, Basarios, Blangonga, Rhenokaika, Tetsucabra, Uragaan
- **Unnamed Monster:** Great Girros, Great Jagras, Zinogre
- **Sharp Sweet:** Nectra (also Nectra (fish) in Kaiju Calamity)
- **Earth and Water:** Dragan (same as Sharp Sweet's)
- **Antarchy:** Basilisk, Emperor Scorpion, Lucid, Mantis
- **Monster Expansion:** Arborix, Ignathos, Rhyza

### Undecided (1)

- Bulldrome (Unnamed Monster): M3H's Bulldrome is a Beast; decide whether this one is the same pick.

### Not (63)

- **M3H:** Anteka, Apceros, Aptonoth, Bullfango, Gendrome, Genprey, Giadrome, Giaprey, Hermitaur, Iodrome, Ioprey, Khezu, Kut-Ku, Malfestio, Palico, Somnacanth, Velocidrome, Velociprey, Vespoid
- **Unnamed Monster:** Baby Seikret, Bitterbug, Felyne, Gastodon, Gekko, Genprey, Giaprey, Jagras, Porkeplume, Seikret, Velociprey
- **Kaiju Calamity:** Baby G
- **Sharp Sweet:** Dragan Arms. **Earth and Water:** Nectra (also in Sharp Sweet)
- **Antarchy:** Alpha Jerry, Ant, Apple Cow (and baby), Bed Bug, Big Bertha, Brutalfly, Butterfly, Caterpillar, Cheep, Crawling Blight, Dorrie, Easter Bunny, Elka (and baby), Eye Of The Storm, Flying Squirrel, Flytrap, Gamma Jerry, Hercules Beetle, Infant Jerry, Mature Jerry, Molevore, Moleworm, Ouranwood Deer (and baby), Prince, Princess, Reverie, Rolly Polly, Scorpion, Skulking Fright, Stink Bug, Termite, Toreterror, Wasp, Worm Large
- **Monster Expansion:** Kobeko. **Infinity:** Ant, Bishop

Changes from the first pass: Basarios, Great Girros and Great Jagras moved Skip to Maybe; the new mods are Antarchy (8 Beast, 4 Maybe), Earth and Water (2 Beast), King Gumborah (Beast), Infinity (Not).

## Observations for the design

- The picks lean to **big, bipedal or quadrupedal bosses with a clear silhouette** (wyverns, brutes, kaiju), which suits the standard in `POST_AZAZEL.md`: a roaming boss with a moveset, not a mob with a gimmick.
- Five picks are flagged as possible **memory bosses**: all Kaiju Calamity plus Grugantuar. They are the most boss-like (phases, damage states), so they may fit the Delve and Boss Rush better than the open world.
- Two duplicates to settle: **Plesioth** (M3H and Unnamed Monster) and **Nectra** (Kaiju fish form is a Candidate, Sharp Sweet is a Maybe).
- Monster Expansion is the only mod without GeckoLib assets; three of its picks (Skrythe, Rakoth, Leivekilth) cannot be evaluated or ported the same way.
- Still to do per pick: read its real moveset in game (the renders are poses, not fights), check the licence, and decide its gem family and which chassis it shares.
