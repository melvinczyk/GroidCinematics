# Delve roster expansion: new mobs, variants, minibosses (proposal, 2026-11-12, not built)

Continues `DELVE_VARIANTS.md` (the handoff: 16 miniboss variants, 2 modelled, 14 left) and `DELVE_MINIBOSSES.md`. Every creature follows
`docs/MOB_ART.md` to the letter; the Dwemer constructs (`docs/delve/DWEMER.md`) are the bar for quality, not a template.

## Where we stand

- **Dwemer Ruin (0.210.0)**: five constructs of ours on Mebahel's models: Sphere Prime, Spider Queen, Steam Ballista, Arbiter (minibosses) and the
  Brass Roller (defender), 14-22 animations each, one shared brain (`Construct`: weighted named moves, `react()` to bows and projectiles, leading
  shots, rate-limited turning, synced `ACTION`/`SERIAL` animations). Five plain enemies (gyro copter, hound, sentry, bellows, arc walker) were cut
  as too plain.
- **Handoff**: Tesla Executioner modelled, Soul Executioner modelled (crown not re-rendered); 3-16 not built. The nine live "variants" are hue
  shifts and break MOB_ART. Java hosts need a way to play animations of our own (below).
- **Thin sets** (FINAL_MOB_EVALUATION): miniboss counts Draugr 3, Magnetic 4, Toxic 5, Copper 5, Frozen 5. Role gaps: Toxic ranged + defender,
  Tomb defender + support, Copper defender + support, Stone and Magnetic support.
- **Hosts we can read**: Mebahel (Draugr, Dwemer) and Antarchy and Asterion models are GeckoLib in the repo; eeeab, Cataclysm, Mutant Monsters and
  Legendary Monsters are Java models (`java_model_geo.py`); Skarrier ships geo files; Dungeon Now Loading, Nether Expansion, Bygone Nether are Java
  (readability to be checked per host). Alex's Caves (Citadel) and Cataclysm's AdvancedModelBox mobs cannot be read.

## One technical decision first: how variants animate

Java hosts animate in their own mod's code, so a variant built as "host renderer + our parts as a layer" (the handoff's plan) can only play the
host's animations: no new attacks, no Phase 4. **Proposal: every variant and new mob is a GeckoLib mob of ours**, on the host's converted geo plus
our parts, with its whole animation set authored by us (idle, walk, attacks...) and our brain. Costs more animation work per mob; it is the only
way to get unique moves with hitboxes on the strike frame. Textures stay the host's own paint, re-shaded (`variant_kit.py`); host credits in
`docs/THIRD_PARTY.md` checked per host.

**Shared brain**: lift `Construct` into `memory/delve/foe/Foe` (moves, react, lead, turnTowards, the synced action) with `Construct` extending
it unchanged; each new mob is one class plus a renderer like `ConstructRenderer`. Shared helpers only where two mobs genuinely need the same thing
(a tether, a weak-point part with its own hit box, a placed hazard entity).

## Dungeon by dungeon

Kinds: **H** = handoff variant (continuing it), **N** = new creature, **M** = miniboss. Every one gets 12+ animations of its own (two idles, an
ambient, walk, run/turn, each attack with wind-up and recovery, hit, stagger, death; minibosses an intro/threat), and moves that use the VFX library
(`vfx/`, effects from source art, `fx_kit.py` props) in the set's element.

### Draugr Barrow (frost, Nordic dead) — 1 miniboss today, the thinnest; GeckoLib hosts, so first

| | Creature | Host | Design |
|---|---|---|---|
| H/M | **Draugr Jarl** | Draugr Wight | Fur mantle, a war horn centred on the back, a frost axe in each hand (twins, for symmetry), round shields slung on both hips. *Shieldwall*: blows a horn note and two Draugr lock shields in front of him (frontal block, he strikes over them); *Horn of the Barrow* raises a fallen Draugr once per fight; *Axe hook* pulls your shield down (disables it 2 s). Answer: flank the wall. |
| H/M | **Wraith Lord** | Skeleton Warrior / Scourge | Spectral tatters, a soul crown. *Wall-walk*: sinks into a wall and comes out of another wall behind you (telegraph: frost spreading over the stone he will exit). *Grave chill*: a wake that slows. Answer: watch the frost on the walls. |
| H/M | **Frost Völva** | Draugr | Rune staff, frost-rimed cloak, bone charms. *Rune circles*: carves three runes into the floor; each freezes its section of floor in turn (a sequence you read). *Seiðr*: binds a Draugr's soul to her; it takes half her damage until you kill it. |
| N/M | **Skull Herald** (Skeleton Warrior Champion) | Skeleton Warrior + its head geo | A tall skeleton warrior with a horned helm and a rune-carved greatshield. At half health its head comes off and **becomes a second foe**: the head floats, casts frost bolts and calls; the body fights blind, striking where it last heard you (sprinting, hitting, drinking reveal you; sneaking hides you). Kill the head first and the body berserks; kill the body first and the head flies to a Skeleton Warrior and takes it over. |
| N | **Cairnbearer** (advanced brute/support) | Draugr + draugr_chest geo | A hunched giant draugr with its own burial chest strapped to its back and a grave slab as a shield. *Slab slam* (cone); *Set the cairn*: drops the chest, which opens and breathes a grave mist that mends the dead in it. The chest is a weak point you smash; standing in the mist yourself chills you. |

### Toxic Caves (toxic, radiation) — 5 minibosses, no ranged, no defender

| | Creature | Host | Design |
|---|---|---|---|
| H/M | **Containment Prowler** (rebuilt) | The Prowler | Twin cracked glass tanks, hoses to the forearms, respirator grille. The tanks are weak points; a broken tank leaks a pool and makes it faster and reckless (more damage taken). |
| H/M | **Hazmat Mutant** | Mutant Zombie | Torn hazmat suit, gas tanks, respirator. *Purge*: vents its tanks into a ring; *Tank toss* (rips one off and throws it: a lingering cloud). The more tanks it spends, the weaker its armour. |
| H/M | **Plague Censer Warlock** | Corpse Warlock | Swinging censer, pustules. The censer's smoke **follows the swing**: it paints a trail of gas you must route around; *Bloom*: pustules burst into small adds. |
| N | **Isotope Lugger** (defender) | Mutant Zombie (renderer 0.7) | A hunched worker hauling a lead-lined waste cask on a harness. Plants the cask as a frontal shield for the mobs behind it. **Shooting or striking the cask overloads it**: it ruptures into a radiation pool that hurts mobs too. A defender you turn against its own side. |
| N | **Rod Slinger** (ranged) | Immortal Skeleton | Lead apron, a quiver of glowing fuel rods. Rods stick upright in the floor and **pulse** Irradiated in a ring until knocked over (one hit). Ranged that builds area denial over time: kill it or keep clearing rods. |

### Magnetic Caves (magnetic) — 4 minibosses, no support

| | Creature | Host | Design |
|---|---|---|---|
| H/M | **Tesla Executioner** (finish) | Immortal Executioner | Modelled. *Arc slam* chains between iron blocks and iron-armoured players; a grounding window after each discharge. |
| H/M | **Observer Array** | three Relic Observers | Three eyes on a magnetite ring frame. Lightning lines run between the eyes; the ring turns, so the lines sweep the room. Kill an eye and the pattern changes. |
| H/M | **Lodestone Gladiator** | Kobolediator | Magnetite armour, iron shards orbiting, a magnet-bar greatsword. Pulls iron-armoured players into its swing; reverses polarity to throw the orbiting shards outward. |
| N/M | **Ferroclast** | Relic Observer core + Immortal Golem parts | A body of iron scrap plates held round a lit magnetite core. Each hit knocks plates off; they orbit. It flings them or **calls them back as armour**. The core is exposed only while the plates are out. |
| N | **Degausser** (support) | Relic Observer (small) | A floating drone that wraps an ally in a field: arrows curve away from it and iron-armoured strikes glance (weakness). Hit the drone to drop the field. |

### Cursed Tomb (curse) — no defender, no support

| | Creature | Host | Design |
|---|---|---|---|
| H/M | **Mummified Aptrgangr** | Aptrgangr | Bandage streamers, pharaoh headdress, canopic jars on the belt. *Bandage lash* pulls you in; breaking a jar frees a curse or scarabs. |
| N | **Canopic Priest** (support) | Koboleton | A tall embalmer with four canopic jars on a yoke; each jar a different gift (haste, mending, strength, resistance) he pours on an ally. **Shatter a jar on his yoke and its gift spills as a cloud on the floor that anyone can use**, you included. |
| N | **Sarcophagus Bearer** (defender) | Kobolediator (renderer 0.8) | Carries a standing sarcophagus lid as a tower shield. *Entomb*: slams the lid shut round you for a moment (a cage you break out of). The lid cracks over the fight; broken, it fights with the mummy wrappings inside. |

### Copper Works (forge, copper and lightning) — no defender, no support

| | Creature | Host | Design |
|---|---|---|---|
| H/M | **Riveter** | Relic Ripper | Boiler drum with twin stacks, rivet-gun forearms, chest gauge. Rivets **pin** you to walls (short root) and stay in the floor as caltrops. The gauge climbs as it fires; at red it must vent: the window. |
| H/M | **Prowler Smelter** | The Prowler | A crucible arm in place of the launcher. Pours molten copper that **runs along the floor's slope** and sets into a hot plate. |
| N | **Patina Warden** (defender) | Immortal Golem | Copper plate armour in four stages, unweathered to fully oxidised, painted from the host's faces. Oxidised plates take little damage; **axes scrape a stage off**, as an axe scrapes copper blocks. Its blows patina you: stacks of slowness that root you at the top. |
| N | **Rod Bearer** (support) | Immortal Skeleton | Carries a copper lightning rod; plants it, and allies near it are charged (their next blow chains lightning). Knock the rod down, or lure a charged foe away from it. |

### Frozen Prison (frost, an ice gaol) — no variant of its own

| | Creature | Host | Design |
|---|---|---|---|
| N/M | **Glacial Turnkey** | Royal Draugr | The gaoler: a ring of iron keys, chains, a lantern. *Shackle*: throws a chain that tethers you to a wall ring (you can't go past its length until you break it). *Unlock*: frees two prisoners encased in ice in the room. *Key flail* (combo). |
| N | **Frostbound Prisoner** (normal) | Draugr (Cataclysm) | A prisoner still half in its ice block, shuffling, hard to hurt. Break the ice and a fast, feral prisoner comes out. A two-stage normal mob that rewards fire and heavy blows. |

### Stone Labyrinth (stone, DNL) — no support

| | Creature | Host | Design |
|---|---|---|---|
| H/M | **Petrified Gladiator** (rebuilt) | Kobolediator | Stone skin, moss in the seams, cracked stone shields. Turns to a statue (immune) until a heavy blow cracks it: shards, then it takes extra damage. |
| N/M | **Mantis Empress** | Antarchy Mantis | Crowned, carapace plates, longer scythes. **Moves only while unwatched** (the Mantis's brain, grown): you lose her the moment you look away. Her catch hauls you across the room. |
| N | **Wallwright** (support) | DNL Hollow (if readable) or Immortal Skeleton | A hunched mason with chisel and mallet. **Raises stone partitions** (temporary, entity walls, never room blocks) to cut you off from it and its shooters, and patches stone allies' cracks. Kill it first or fight in a maze it makes. |

### Ancient Keep (sculk, silence)

| | Creature | Host | Design |
|---|---|---|---|
| N | **Hush Bellringer** (disruptor) | Slated (Archaion, ours) | A tall deepslate monk carrying a cracked sculk bell on a yoke. Your noise (sprinting, jumping, blows) fills the bell; at full it tolls: a shockwave and Darkness. Sneak and it stays quiet. |
| N/M | **Mutant Sculk Zombie** | Mutant Zombie | Sculk growths and a shrieker on its back: each shriek darkens the room further; break the shrieker to stop it. |

### Asterion (bronze, Greek fire)

| | Creature | Host | Design |
|---|---|---|---|
| H/M | **Bronze Hoplite Oracle** | Immortal Shaman | Crested bronze helm, aegis, spear. Sees one move ahead: a ghost of its next strike shows where it will land. |
| H/M | **Gaoler Beetle** | Hercules Beetle | Bronze harness, a chained cage on its back. Carries you off and **pins you in a wall niche** (break out), while the room keeps fighting. |
| N | **Greek-Fire Bombardier** (ranged) | Asterion bombardier beetle | A bombardier beetle with a bronze siphon. Its fire **runs along the corridor** in a straight line from where it lands. |

### Soul Sanctum (soul) — 8 minibosses, already full

| | Creature | Host | Design |
|---|---|---|---|
| H/M | **Soul Executioner** (finish) | Immortal Executioner | Modelled. Each hit tears out a soul wisp: pick it up or it flies back and heals it. |
| N | **Candlewarden** (support) | Wither Skeleton Knight (if readable) | Keeps a Treacherous Candle on its head lit (lore: the Sanctums' candles, §6.4); its light wards allies. Strike the candle when it bows to tend it: the ward breaks, and it walks to a soul brazier to relight; stop it there. |

### Dwemer Ruin

Nothing new here unless asked: the cut plain enemies could come back last, one at a time.

## Totals and order

14 handoff variants (+ 2 to finish) and 18 new creatures: 32. The Dwemer five took one release and five rejected rounds, so this is waves, one set
at a time, each creature: design sheet, symmetry and bone checks, animation frames, **shown to you**, then Java, then in game.

1. **Groundwork**: `Foe` lifted out of `Construct`; a GeckoLib variant pipeline on converted Java hosts (export, renderer); tests unchanged.
2. **Draugr** (5), 3. **Toxic** (5), 4. **Copper** (4), 5. **Tomb** (3), 6. **Magnetic** (5), 7. **Frozen** (2), 8. **Stone** (3),
   9. **Keep** (2), 10. **Asterion** (3), 11. **Sanctum** (2).

Each wave ends in a build, a version bump and a merge to master.

## Tools

`variant_kit.py` / `variant_models.py` / `bb_variants.py` (variants on hosts), `dwemer_models.py` / `dwemer_paint.py` / `dwemer_anims.py` /
`bb_dwemer.py` (patterns for new mobs, copied per family), `java_model_geo.py` (hosts), `fx_kit.py` (props from source FX art), the VFX library
and editor, `make_encounters.py` + `themes.json` (wiring), Blockbench MCP (up on port 3000).

## Testing, per creature (the checklist)

Model: sheet, symmetry checker prints nothing, texture at 6x, bone tree rotated by hand. Animations: frames at start, middle, strike, end; bone
names match the geo; lengths match move ticks. In game: `-Pautoshot=dwemer`-style lineup and a move cycle per mob, F3+B hitbox at render scale,
strike tick vs damage, glowmask in the dark, navigation in its set's rooms; `./gradlew test` (EncountersTest); the set's existing foes still spawn.
