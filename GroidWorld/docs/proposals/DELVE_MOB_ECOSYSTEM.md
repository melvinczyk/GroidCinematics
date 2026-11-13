# Delve mob ecosystem: review, reclassification, new designs (proposal, 2026-11-13, not built)

The review the owner asked for before more mobs are made: the miniboss roster judged against a bar, the design rules (`docs/MOB_ART.md`)
audited, each dungeon's gaps, and a small set of new mobs and variations designed to fill them. Nothing here is wired or built yet. Bosses are
out of scope.

Read with: `docs/MOB_ART.md` (the rulebook), `docs/delve/ENCOUNTERS.md` (how fights use mobs), `docs/delve/WAVE2.md` (the 20 unwired wave-2
models), `docs/delve/research/FINAL_MOB_EVALUATION.md` (the roster decisions), `docs/proposals/DUNGEON_ROSTER_EXPANSION.md` (earlier ideas,
several reused here). Palette sheet: `docs/proposals/delve_set_palettes.png`.

## 1. What a mob is: four classes, one bar each

MOB_ART says how a mob must look; nothing says what makes it a miniboss. That gap is why pack mobs were "promoted" by multiplying health. The
classes below are FINAL_MOB_EVALUATION's, made testable:

| class | the test | where it fights |
|---|---|---|
| **Normal** | carries fights; readable at a glance; one job (its role) | squads |
| **Advanced** (a variation) | the family's silhouette with **one** visible change and **one** mechanic the player must answer | squads, as the role's knack |
| **Elite** | dangerous by what it does, not by health; a rule-changing trait; never alone | elite rooms, with a guard squad |
| **Miniboss** | passes **all five** below | its own arena |

**The miniboss bar** (proposed for MOB_ART and ENCOUNTERS):

1. **A signature the player learns**: one mechanic that changes how you fight it (a tell and an answer), not a stat or a generic BossKit move.
2. **A state change the player causes or sees**: a weak point broken, a form shifted, a phase with a new rule.
3. **Presence**: a silhouette nothing in the set's squads has; at least 1.5x player height or 2x width at its render scale; an intro.
4. **Its own animations for the signature** (a host's clips plus a dust ring is not enough).
5. **Not a family of the same set.** A miniboss entity is never also that set's normal, elite or brute; if it fights in squads it is not
   special in its arena.

Every set already gets four **forms** per miniboss (bulwark, frenzy, caller, storm: ENCOUNTERS), so a set needs **four to six real minibosses**,
not ten. Four real ones with four forms is sixteen fights.

## 2. Miniboss audit (live roster, `tools/make_encounters.py`)

Verdicts: **Keep** (passes the bar), **Demote** (to its set's elites; it is already a family there, or its fight is a regular's), **Placeholder**
(a hue shift of ours: kept only until the set has four real ones, then retired), **Cut**.

| set | keep | demote to elite | placeholder (hue shift) |
|---|---|---|---|
| Frozen | Mutant Frozen Zombie | Rime-Bound Aptrgangr (Aptrgangr is the set's brute), Royal Draugr Captain (a family), Icy Stalker (a family), Winter Wolf Alpha (a family; a wolf at x5 health) | Rimeclad Executioner |
| Tomb | Kobolediator, Wadjet, Trawler, Emperor Scorpion | Guster Vortex (a family), Manticore (a family) | Mummified Aptrgangr; **cut** Gilded Gladiator (a second Kobolediator in the same set) |
| Copper | The Prowler, Wrought | Relic Ripper, The Boiler, Factory Overseer (all families) | **cut** Verdigris Prowler (a second Prowler in the same set) |
| Stone | Garhold, Mutant Jungle Zombie | Ballista Golem, Spawner Carrier, Carniflore (families); Stone-Skinned Giant (an unresolved big zombie: cut) | Petrified Gladiator, Moss-Bound Aptrgangr |
| Magnetic | Magnetron, Amethyst Crab | Boundroid Overseer (a family) | Lodestone Gladiator; Tesla Executioner (its MOB_ART model exists in `variant_models.py`: finish it, then it is a keep) |
| Toxic | Brainiac, Mutant Zombie | Hazmat Brute (Majrusz Tank: unresolved, plain), Viruleon Alpha (a family) | Containment Prowler, Blighted Executioner |
| Keep | Deepslate Sentinel, Forsaken, Wretch | Custodian, Brave Duelist, Watcher Prime (families) | Sculk-Bound Gladiator |
| Asterion | Beheaded Knight, Mutant Skeleton, Hercules Beetle | Immortal Executioner, Immortal Shaman, Cave Centipede (families) | Brazen Prowler |
| Sanctum | Withered Abomination, Skeletosaurus, Mutant Wither Skeleton, Mutant Soul Skeleton, Mutant Soul Knight | Wither Knight Captain, Corpor Hulk (families) | Soul Executioner (modelled version exists: finish it) |
| Draugr | Overlord, Jarl, Wraith Lord, Frost Völva, Skull Herald | Infernal Draugr, Scourge Lord (families) | Barrow Aptrgangr |
| Dwemer | Sphere Prime, Spider Queen, Steam Ballista, Arbiter | Automaton, Spider Guardian (families) | Brass Prowler |

Also: a set's families and elites should drop any entity its minibosses use (Kobolediator, Wadjet, Garhold, Magnetron, Brainiac, Prowler,
Aptrgangr appear as both today).

**Applied 2026-11-13** (`make_encounters.py`, `themes.json`): the table above, with the Hazmat Brute and the Stone-Skinned Giant dropped
outright (neither is a family; both classes unresolved). Wadjet, the Prowler and the Brainiac left their sets' families and elites; the
Kobolediator, Garhold, Magnetron and Deepslate Sentinel left the elites but stay **families** for now, as each is its set's only brute
(a squad whose required role a set cannot fill is skipped): they leave when the set has another brute (Tomb: none yet; Stone, Magnetic, Keep:
wave 2's reclassified brutes or a new one). Added as elites: Manticore (Tomb), The Boiler (Copper), Carniflore (Stone), Watcher (Keep).
Guardians now draw only real minibosses. Frozen and Copper have two minibosses each until their new ones land: the price of the bar.

**The hue shifts are the biggest quality problem in the live game.** Nineteen variant types are `make_delve_skins.py` hue shifts of four
bases: the Prowler six times, the Kobolediator six, the Aptrgangr four, the Executioner four. Every set fights the same four bodies in
different paint (`run/screenshots/foes_lineup_*.png`: a purple Prowler, a teal Kobolediator), which breaks MOB_ART rule 4 and makes the
sets feel alike. ENCOUNTERS' "Adding a variant" still teaches this pipeline; it should point to MOB_ART instead.

## 3. Wave 2 (20 models, unwired): judged against the bar and by eye

Looked at the turnaround sheets (`run/screenshots/wave2/`). The concepts are mostly good; the painting is the weak part (section 4).
The Silver Queen and the Graveyard undead (I read "the Ghoul variations" as the Revenant, Reaper and Lich hosts) are reclassified as asked.

| model | verdict | why | art fixes before anything else |
|---|---|---|---|
| Sarcophagus Crab (Tomb) | **miniboss** | huge, the lid is a learnable facing rule, nothing else in Tomb is shaped like it | nemes purple to lapis faience; good otherwise |
| Fallout Incarnation (Toxic) | **miniboss** | the meltdown (break it in time or it detonates) is a real state change | all-green monochrome: body to lead and radrock, green only in its rods and vents |
| Gaol Carnager (Frozen) | **miniboss** | the shackle (tethered until you hit it twice) is the prison's own rule | all pale blue: dark hide and black-steel fetters, rime only at the edges, one lit point |
| Labyrinth Arataurus (Stone) | **miniboss** | stone form until a heavy blow; keeps the "petrify" signature for the whole pack (see Cairn Troll) | moss as a patch on its feet reads as a mistake: put it in the seams everywhere; cyan gem to torch amber or none |
| Hush Dragger (Keep) | **miniboss** | the bell that fills with your noise makes the whole room play differently | the bell, its signature, cannot be seen: make it the focal part, big, on its back |
| Bronze Gorespawn (Asterion) | **miniboss** | the oracle circle is a read; the shield answer is a skill check | muddy single brown: real bronze ramp (four steps), red cloth from the set's brick red, one Greek-fire glow |
| Soul Lich (Sanctum) | **miniboss** | second phase, summons, a caster in a melee set | render scale 0.6 is smaller than a player: 1.1 or more; presence is part of the bar |
| Wall Colossus (Stone) | **hold** | the tongue drag is a fourth "pull" in the pack; look is flat grey with no focal point | rethink: it steps out of the maze wall it was part of; or cut |
| Silver Queen → **Ferrous Matron** (Magnetic) | **elite (defender)** | iron guard and a shard volley are an elite's trait | the red-and-black striped horns and blue tips clash: drop them; galena body, one scarlet and one azure point, mirrored |
| Mummy Revenant (Tomb) | **elite** | fake death is a fine elite trait, not a room | nemes sits tilted off the skull (host rest pose: pitfall 9's cause); purple to lapis with gold stripes |
| Barrow Reaper (Draugr) | **elite** | blink-behind duplicates the Wraith Lord | near-black all over reads as a hole in the barrow's dark: lift the values, add frost-hem cloth |
| Sump Crayfish (Toxic) | **elite (brute)** | claws, slam, spit: a strong brute, no signature | saturated orange legs on saturated green clash: shell in lead and rust, hazard ochre on the drums only |
| Rime Brutehound (Frozen) | **advanced (skirmisher)** | breath and pounce are a pack hunter's | all blue: grey-white fur, dark muzzle, rime at the tips |
| Cairn Troll (Draugr) | **advanced (brute)** | a third "stone skin"; give the signature to the Arataurus only | the ice slab on its head reads as a block; drop it |
| Lodestone Maneater (Magnetic) | **advanced (disruptor)** | a stationary maw that drags iron in is an ambusher | reads as a spiky disc: one clear mouth, fewer spires |
| Sludge Purgeraux (Toxic) | **advanced (disruptor)** | puke cone and a trail | saturated green slab: lead suit, waste only in the trail |
| Foundry Warden (Copper) | **advanced (defender)** | overheats after three blows: a good tell | the checkerboard mail is noise: paint mail from a source strip |
| Rivet Huntsman (Copper) | **advanced (ranged)** | pins and caltrops; fills Copper's Advanced gap | fine; check its bow is a sprite weapon (rule 8) |
| Candle Curatrix (Sanctum) | **advanced (support)** | the candle ward is a support's knack; Sanctum has six real minibosses | the best-looking of the wave; keep |
| Brass Bowlder (Dwemer) | **normal (brute)** | the Ruin needs regulars, not a fifth miniboss | flat saturated gold blocks: Mebahel's eight soft brass steps, kit-bash its plates |

Wave 2's Java plan (`Hosted extends Foe`) stands; the reclassified ones use the same base with a lighter brain.

## 4. MOB_ART: what it is missing (recommendations)

MOB_ART is strong on construction (kit-bash, symmetry, bones, animation signs). It has **no rules for colour composition**, and that is where
wave 2 failed. What the sheets show, and the rule each needs:

| seen in wave 2 | proposed rule |
|---|---|
| a whole mob in one ramp (Carnager, Brutehound, Incarnation, Purgeraux, Colossus, Matron, Reaper) | **C1 Three materials.** A dominant (about 60%), a secondary (about 30%), an accent (10% or less), plus at most two lit points. Never one ramp over the whole mob. |
| saturated colour over big areas (Bowlder's gold, the toxic greens, the Crayfish) | **C2 Saturation budget.** Dominant material at most 35% saturation (HSV), secondary 50%, only accent and glow higher. |
| complements at full strength (orange on green, red stripes beside blue) | **C3 Complements are muted.** When two opposite hues meet, one is desaturated (25% or less) or small. |
| no focal point (Colossus), or the signature part invisible (Dragger's bell) | **C4 The signature is the focal point.** The part the mechanic lives in (weak point, bell, tank, rod) holds the mob's highest contrast and its glow. A player should see where to hit. |
| all-dark mobs that vanish in a dark set (Reaper), all-mid mobs that read flat | **C5 Value check.** A greyscale render must show the silhouette, a light and a dark area, and the focal point. Dark sets need lighter mobs, not darker. |
| a variation that is its host in new paint (Matron, Brutehound) | **C6 Variation test.** Put the host and the variation side by side at thumbnail size (64 px): the variation must differ in **silhouette**, not only colour. |
| accents that read as mistakes (moss on the feet, a slab on a head) | **C7 Accents have a cause.** Moss grows in seams, frost on edges and hems, rust where water runs, soot over vents. Place it where it would form. |
| a 0.6-scale lich | **C8 Presence by class.** Normal and advanced near player size; elites a head taller or broader; minibosses at least 1.5x height or 2x width. |
| sets drifting apart in colour | **C9 Set palettes.** Each set has a dominant / secondary / accent / glow table (`delve_set_palettes.png`); a mob takes its dominant and glow from it, and its family's anchor material (below) from its host. |
| | **C10 Family anchor.** A family keeps one material and one silhouette feature across every member (Mebahel draugr: leather, iron, frost hems; Dwemer: brass). A variation changes the rest. |

**Adopted 2026-11-13** as MOB_ART rules 19-27 and "What a miniboss is". C2 and C3 were recalibrated against the passed Dwemer and
Draugr art when `tools/palette_check.py` was written: HSV saturation calls Mebahel's brass loud, so the rules now measure chroma, keep the
source's own richness, and check value spread (MOB_ART rules 20, 21, 23).

**Process** (each step catches a failure that reached a finished model this time):

1. **A one-paragraph brief before Blockbench**, shown to the owner: concept in a sentence, class (against the bar), silhouette change, three
   materials and glow from the set palette, where the signature lives on the body. Briefs are cheap to reject; models are not.
2. **A palette check tool** (`tools/palette_check.py`, to write): from the exported texture and geo, report material shares (C1), saturation
   of the biggest areas (C2), lit-pixel count (MOB_ART rule 7), neighbour step jumps (rule 6) and a greyscale sheet (C5). Run before showing.
3. **Sheets show the host beside the variation** (C6), and a **set lineup** (every mob of the set at its render scale, one image) before a wave
   is shown, so a set reads as one ecosystem.
4. **A signature register** (section 6) so mechanics are not repeated: wave 2 planned a third stone-skin mob (with the Petrified Gladiator's rebuild) and two more pullers.
5. ENCOUNTERS "Adding a variant" rewritten to point at MOB_ART (it still teaches the hue-shift pipeline).

## 5. What each dungeon needs (after the reclassification)

Real minibosses after sections 2 and 3, and the role gaps FINAL_MOB_EVALUATION and the earlier proposal found that are still open:

| set | real minibosses | needs |
|---|---|---|
| Frozen Prison | Mutant Frozen Zombie, Gaol Carnager | **one miniboss**; a two-stage normal (nothing uses the prison's prisoners) |
| Copper Works | Prowler, Wrought | **one miniboss** (the thinnest); Advanced filled by Rivet Huntsman and Foundry Warden |
| Magnetic Caves | Magnetron, Amethyst Crab (+ Tesla Executioner when finished) | **one miniboss** that is not a puller; a support |
| Toxic Caves | Brainiac, Mutant Zombie, Fallout Incarnation | a ranged and a defender (none); flyer stays open (no fitting host) |
| Cursed Tomb | Kobolediator, Wadjet, Trawler, Emperor Scorpion, Sarcophagus Crab | a support and a defender (none) |
| Stone Labyrinth | Garhold, Mutant Jungle Zombie, Labyrinth Arataurus | a support (none) |
| Dwemer Ruin | four constructs | a support; Brass Bowlder as a brute normal |
| Keep, Asterion, Sanctum, Draugr | 4, 4, 6, 5 | nothing new; art fixes only |

## 6. New designs

Eleven new mobs (three minibosses, eight regulars), chosen so each fills a gap above and each sits in a **family ladder** (a normal, its variation, its elite or miniboss), so a set's
foes read as related. Palettes are the set tables in C9; every texture is painted from the host's own faces by MOB_ART (no new painter).

### Frozen Prison: the prisoners and their keeper

**Frostbound Prisoner** (normal, melee; host Cataclysm Draugr, the set's own normal). *Concept:* a prisoner still half inside the ice block
it was frozen in. *Silhouette:* a shuffling draugr whose torso and both arms (mirrored) are locked in a block of packed ice, head bowed
out of the top. *Paint:* the draugr's own faces; the ice block from vanilla packed-ice faces re-toned to rime grey, cracks painted, frost on the
block's edges only. *Mechanic:* encased it is slow and takes a fifth of damage; fire or three heavy blows shatter the ice (a clear crack stage in
between) and out comes a fast, fragile, feral prisoner. *Answer:* shatter it on your terms, or walk away from it.

**The Cellmaster** (miniboss; host Cataclysm Royal Draugr, demoted from miniboss above: same family as the prisoners). *Concept:* the gaoler
bound by chains to the prisoners he kept. *Silhouette:* taller than the Royal Draugr, a long black-steel coat, a ring of keys and a soul lantern
on the belt (the one lit point), three chains running from a collar yoke across the floor. *Paint:* black steel dominant, rime-grey cloth,
frost on hems; chains dark iron. *Signature:* three Frostbound Prisoners stand chained to him around the room; while any chain holds he takes
a quarter damage (the chain shivers as it carries the blow). Break a prisoner's ice and its chain snaps (he staggers), but the prisoner wakes
and fights. Last chain gone: he frenzies. *Moves:* chain whip (an arc round him: jump), lantern flare (a cone of blindness), key-ring throw
(snares). *Answer:* free one prisoner at a time and kill it before the next. Distinct from the Gaol Carnager: the Carnager chains *you*.

### Copper Works: copper that weathers

**Patina Warden** (miniboss; host EEEAB Immortal Golem, converted, render scale about 1.8). *Concept:* a copper construct whose plates
weather during the fight, as copper blocks do. *Silhouette:* hunched and broad, armour as separate plates that stand off the frame (so each
plate's stage reads), a furnace grille in the chest (the one lit point), a lightning rod on the back. *Paint:* plates on the copper ramp's four
stages (fresh to oxidised, the vanilla copper blocks' own ramp as the reference), iron and tuff frame, forge glow. *Signature:* it starts
fresh: fast, hard-hitting, soft. Every 12 seconds its plates weather a stage: more armour, slower, its blows leave patina (stacking slowness,
a root at the top). **Axe blows scrape a plate back a stage** (the wax-off sparks), exactly as on copper blocks. Fully oxidised, it raises its
rod and calls lightning onto itself (a telegraphed strike that resets it to fresh and arcs to anyone close). *Answer:* choose your fight:
keep it fresh with an axe (fast and dangerous, but soft) or let it weather (slow and armoured); stand clear when the rod rises.

### Magnetic Caves: the observer family

**Degausser** (normal, support; host EEEAB Relic Observer, the set's flyer, small). *Concept:* a drone that wraps an ally in a field. *Silhouette:*
the Observer with a ring coil round its body. *Paint:* galena and iron, one azure lens. *Mechanic:* the shielded ally's arrows curve away and
iron-armoured blows glance (weakness); hit the drone to drop the field.

**Observer Array** (miniboss; three Relic Observers on a turning magnetite ring frame). *Concept:* the works' watch, three eyes on one ring.
*Silhouette:* a ring wider than it is tall, eyes at the top and mirrored low left and right. *Paint:* galena frame, iron fittings, the set's
scarlet and azure as the eyes (the weak points: C4). *Signature:* lightning lines run between the eyes; the ring turns, so the lines sweep the
room, one low (jump it) and one high (crouch under it). Kill an eye and the pattern changes: two eyes make a single beam that tracks you slowly.
*Answer:* read the sweep, strike the eyes. No pull: the set has four pullers already.

### Cursed Tomb: the Koboleton's servants

**Canopic Priest** (normal, support; host Cataclysm Koboleton, the set's normal). *Concept:* an embalmer with four canopic jars on a yoke.
*Silhouette:* the Koboleton with a shoulder yoke, two jars each side (mirrored), a linen hood. *Paint:* linen dominant, bone, lapis faience
jars with gold lids; no glow. *Mechanic:* pours one jar's gift on an ally (haste, mending, strength, resistance: each jar a colour on its lid).
**Shatter a jar and its gift spills as a cloud anyone can use, you included.**

**Sarcophagus Bearer** (normal, defender; host Koboleton at 1.2). *Concept:* carries a standing sarcophagus lid as a tower shield. *Paint:*
the lid from Cataclysm's own sandstone glyph faces, gold bands, a lapis face mask. *Mechanic:* frontal block for the shooters behind it;
*Entomb* slams the lid round you (a cage of a few seconds to break). The lid cracks over the fight; broken, the bearer fights bare.

### Toxic Caves: ranged and defender

**Rod Slinger** (normal, ranged; host EEEAB Immortal Skeleton). *Concept:* a waste handler throwing spent fuel rods. *Silhouette:* lead apron,
a quiver of rods on the back. *Paint:* lead dominant, bone, hazard ochre straps; the rods are the only green (glow). *Mechanic:* rods stick in
the floor and pulse Irradiated in a ring until knocked over (one hit). *Answer:* kill it or keep clearing rods.

**Isotope Lugger** (normal, defender; host Graveyard Ghoul, hunched). *Concept:* a worker hauling a lead-lined waste cask. *Mechanic:* plants
the cask as a frontal shield; striking or shooting the cask overloads it into a pool that hurts mobs too. A defender you turn on its own side.

### Stone Labyrinth and Dwemer Ruin: supports

**Wallwright** (normal, support; host DNL Hollow, the set's normal). A hunched mason with chisel and mallet: raises temporary stone partitions
(entities, never room blocks) between you and its shooters and patches stone allies' cracks. Stone, leather apron, moss in the seams; no glow.

**Dwarven Bellows** (normal, support; kit-bashed from Mebahel's Sphere and Centurion parts). A squat construct with a leather bellows on its
back, venting steam that mends and hastens constructs near it. The bellows is the weak point and the focal part. Mebahel brass, leather, one
aether lens.

### Signature register (one owner per mechanic across the Delve)

| signature | owner | not to be reused by |
|---|---|---|
| stone form until a heavy blow | Labyrinth Arataurus | Petrified Gladiator, Cairn Troll |
| tethered to the mob | Gaol Carnager | the Cellmaster (chained to others instead) |
| shielded by chained foes | the Cellmaster | |
| weathering armour, axes scrape | Patina Warden | |
| sweeping beams | Observer Array | |
| pull toward it | Magnetron, Tesla Executioner, Lodestone Gladiator, Maneater | no new miniboss |
| blink behind you | Wraith Lord | Barrow Reaper (elite only) |
| noise fills a meter | Hush Dragger | |
| fake death | Mummy Revenant | |

## 7. Order of work

1. **Roster data** (JSON only, `make_encounters.py` and `themes.json`): the demotions, the two duplicate cuts, families stripped of miniboss
   entities. Small and reversible; `EncountersTest`.
2. **MOB_ART**: add C1-C10 as a "Colour and value" section and the miniboss bar; write `tools/palette_check.py`.
3. **Wave 2 art fixes** for the seven kept minibosses, checked with the tool, re-shown as sheets beside their hosts.
4. **New mobs, one set at a time, brief first**: Frozen (Prisoner, Cellmaster), Copper (Patina Warden), Magnetic (Degausser, Observer Array),
   then the supports and defenders (Tomb, Toxic, Stone, Dwemer).
5. Retire each set's hue-shift placeholders once it has four real minibosses.
