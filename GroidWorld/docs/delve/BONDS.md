# Bonds: foes that fight as teams (2026-11-14; 0.247.0 builds the engine, four verbs and 21 bonds)

The owner's call after the Cell/Ambush test: rooms are too thin (four mobs in a huge ambush room), foes fight side by side but not *together*,
and the encounters do not feel alive. A **bond** is two or three foes of a set that are *spawned together and behave as one machine*: one
guards, one is guarded; one coats, one is coated; one carries, one is thrown. Each has a tell (what you can see), a counter (what you do) and
a break (what dissolves it). At least **five bonds per dungeon**, eleven dungeons, 60 in all.

## 1. The engine (one system, not 60 scripts)

A bond is data (`data/groidcinematics/memory/delve/bonds.json`: members by entity id, a verb, numbers, a tell colour) plus one of a dozen **verbs**
(`memory/delve/bond/Verbs`). Nothing is coded per bond; a bond is a verb applied to two entity types.

- **Spawn.** `Director.team`: when a fight's budget is bought, each bond the set has is a candidate "unit" with a price (the sum of its members). From depth 0 one bond
  in three fights, rising to every fight by depth 6; a bond counts for the squad's roles, so a phalanx leans to screens, snipers to spots. Bonds appear first in the
  room's waves (the units are the fight's backbone), loose foes fill the rest. Members spawn together at one foretold spot.
- **Link.** `Bonds.link(a, b, verb)` keeps the pair's UUIDs on both (persistent data, so a chunk reload keeps it), draws the tell, and registers the pair with the fight.
- **Behaviour without rewriting the mobs.** Most verbs steer with a goal added at spawn (`BondGoal`, priority 1, the same pathing any mob already uses) and
  act through events (`LivingHurtEvent` to redirect or soak damage, `MobEffect`s for coats and charges, `Foe` clips for our own mobs). A mob from another mod is
  never edited; it is driven. Our own `Foe` subclasses get `bondHold()` and `bondRelease()` hooks where a pose matters (the sphere's wall, the ballista's anchor).
- **Break.** Every bond has an explicit break: the partner dies, the link is cut, the coat is popped. A break is always a *tell* (a sound, a particle burst, the
  survivor staggers or enrages) so the player is rewarded for reading it.
- **Pacing.** A bond's verb has a visible build-up (1 to 1.5 s) and a cooldown; none is permanent damage the player cannot answer.

### The twelve verbs

| verb | what it does | tell | the player's answer |
|---|---|---|---|
| **Screen** | the guard stands on the line from you to its ward (re-steered every 5 ticks, always keeping 2.5 blocks ahead of the ward); the ward shoots or casts from behind it; frontal blows on the guard are reduced by a third while it holds | the guard's stance clip, a faint shared line on the floor | flank (the line is one-wide), arcing or piercing shots, lure the guard off, kill the ward first |
| **Coat** | a support throws a layer on an ally: absorption plus a coating effect for 12 s (it re-casts every 18 s) | the ally wears a shell/aura of the coat's colour | pop it (a heavy blow or the right element strips it), kill the coater, outlast the cooldown |
| **Charge** | a source wraps/attaches to an ally and loads it: its next three hits carry an element | an arc/ring around the ally, a hum that rises | stagger the carrier, kill the source in the 1.2 s it is attached (it is exposed) |
| **Tether** | a beam between two foes; crossing it hurts and slows; the beam gives both the Screen of a wall | a particle beam, its ends flare | cut the beam (step through at the gap, or kill one end), tether breaks past 14 blocks |
| **Carry** | a big foe holds a small one and, at range, throws it (it lands and acts at once) | the small one rides it | kill the carrier mid-throw (the rider drops stunned), or sidestep the landing ring |
| **Spot** | a spotter lights you; shooters hit you harder and track while the mark is on | a beam on you, a glow | break line of sight, kill the spotter (shortest-lived foe in the room) |
| **Raise** | when a member falls, its partner raises or feeds on it: a heal, an echo, a hazard | a corpse markers glow before it acts | clear the corpse (strike it), or kill in the open where the partner cannot reach |
| **Pack** | an alpha with followers: while the alpha lives followers share its speed and focus its target | a horn/howl, matching glow | kill the alpha first; followers scatter and slow when it dies |
| **Shelter** | a ranged foe hides behind a guard and **leans out** (a 1 s window) to shoot | the head pops past the guard | hit it during the lean, or strike the guard's weak side |
| **Battery** | two shooters time their volleys (A fires, 0.6 s later B): a cross-pattern | shots coloured per shooter | break one's line of sight, close on one |
| **Anvil** | a pulling foe drags you to a waiting brute (vortex, hook, magnet) | a lasso/line, a wind-up | break line, brace (shield/stagger), kill the puller |
| **Fuse** | two bodies make one for a moment (a bomb thrown onto a shield wall, an acid wick lit by a flame) | the pair glow together | split them, or leave the blast ring |

## 2. The room scale (this answers "four mobs in a huge room")

Measured: `budget` buys six to nine foes, then `sizeMult` is capped at 1.45 however large the room, and ambush rooms are sprung "all at once" from only the
budget. A 2,000-cell grand room holds the same fight as a 400-cell one. Plan:

- `sizeMult` grows with the room's open floor: `1 + (cells - 350) / 600`, capped at 3.0; a grand room (1,200+ cells) is two to three times a normal fight.
- Bonds scale with it: one unit per 150 open cells (cap 5), loose foes fill the budget after.
- The live-foe cap (`alive()`, 6 + depth/3) rises with the room: `6 + depth/3 + cells/200`.
- Ambush rooms spring in three clusters from three sides (each cluster a bond), the second 6 s after the first.
- Hunts and nests keep their goal; bonds appear in their escorts.

## 3. The bonds, by dungeon

Mobs are the set's own roster (`themes.json`). "New art" names what must be modelled/painted (see section 4); everything else reuses the mob's model and a
particle or an effect shell.

### Ancient Keep (sculk)

| bond | members | mechanic | tell | counter | new art |
|---|---|---|---|---|---|
| Bulwark Line | Deepslate Sentinel + 2 Wights | **Screen**: the Sentinel plants itself in front; the Wights fire from behind it | a sculk-pulse line between them | flank; shoot the Wights over the gaps; wait for the Sentinel to swing | none |
| Tuning | Haunter + Slated | **Coat**: the Haunter tunes the Slated in an echo hide; its strikes release a ringing shockwave ring | a violet resonance shell on the Slated | pop the shell with one heavy blow; kill the Haunter | sculk echo shell overlay |
| Shriek Spotters | Shriekwing (hung) + 3 Wights | **Spot**: the Shriekwing hangs over the room and marks you with its shriek; marked, the Wights track and hit +25% | glow on you, the bat's open mouth | shoot it down while it hangs, break line of sight | none |
| Watcher's Lamp | Watcher + Underzealot | **Spot/Raise**: while the Watcher has sight of you, the Underzealot's summons come double | a cone of light from the Watcher | break line of sight; kill the Watcher | none |
| The Rite | Resonant Custodian + 3 Corrodents | **Tether**: each Corrodent feeds the Custodian by a beam; every feed grows its shockwave ring by one step | three beams to the Custodian | cut a beam (kill a Corrodent); ring shrinks | none |
| Diver | Brave + Dark Creeper | **Carry**: the Brave leaps carrying a Creeper and drops it on you | the Creeper rides its back | kill the Brave in the air, or leave the ring | the Creeper's riding pose |

### Labyrinth of Asterion (bronze)

| bond | members | mechanic | tell | counter | new art |
|---|---|---|---|---|---|
| Shield Wall | Aspis Twin Shield + 2 Immortal Archers | **Screen**: the Aspis walks in front, both shields up; archers loose from behind | the shields lock together | break the guard (8+ blow), flank | none |
| The Song | Bronze Cicada + Immortal Knight | **Coat**: while the Cicada sings the Knight wears a bronze verse (absorption, +speed) | rings from the Cicada, bronze aura | kill the Cicada first | bronze song shell |
| Minotaur's Herd | Minotaur (TF) + 3 Maze Slimes | **Pack**: slimes share the Minotaur's charge; when it charges they follow in a line | horn, glowing eyes | sidestep the charge lane; kill the Minotaur | none |
| Sting Line | Maze Scorpion + Fire Beetle | **Fuse**: the beetle breathes a fire strip, the scorpion's sting through it ignites for a poison-fire line | a lit line that holds fire | stand off the line, strike the beetle | none |
| Harpy Battery | 2 Stymphalian Harpies + Immortal Shaman | **Battery**: harpies fan feathers on the Shaman's cue (a staff beat) | the beat, shot colours | read the beat, break the Shaman | none |
| Executioner's Table | Immortal Executioner + Spit Bug | **Anvil**: the Bug's spit pins you (slow, sticky) and the Executioner's cleave follows | green spit, a wind-up | cleanse, kill the Bug first | none |

### Toxic Caves (lead and waste)

| bond | members | mechanic | tell | counter | new art |
|---|---|---|---|---|---|
| Slime Coat | Potion Slime (disruptor) + Gammaroach or Slug | **Coat**: the slime flings itself at an ally, wraps it in protective slime (absorption, thorns of acid) for 12 s | a glossy green shell | pop it (a heavy blow splashes it off); kill the slime | slime shell overlay model + texture |
| Wick | Nucleeper + Blistered Brute | **Fuse**: the brute carries a lit Nucleeper and slams it down: a radiation burst | the Nucleeper on its back, pulsing | kill the brute before the slam; leave the ring | the riding pose |
| Fume Gunners | Hazmat Trooper + Sulfur Shellback | **Screen**: the Shellback sits with its back to you, venting; the Trooper fires from inside its cloud | green cloud line | burn the cloud, flank | none |
| Contagion | Viruleon + Nuclear Slime | **Raise**: when the slime dies near the Viruleon it infects it: speed and acid trail | acid sparks on the Viruleon | kill the slime away from it | none |
| Fallout Swarm | Fallout Fly x4 + Gadlisk | **Spot**: the flies light you in green; the Gadlisk's gas follows the mark | the glow on you | kill the flies, break line | none |
| Barrel Roll | Amalgam + Rotten Zombie | **Carry**: the Amalgam hurls a rotten zombie that bursts in a spore cloud | the arm, a ring | sidestep the ring | none |

### Cursed Tomb

| bond | members | mechanic | tell | counter | new art |
|---|---|---|---|---|---|
| Sand Wall | Sarcophagus Bearer + 2 Petrified | **Screen**: the Bearer holds its lid before the archers | lid lit gold | arc shots, flank | none |
| Wrapped | Mummy Cat + Reanimated | **Coat**: the cat winds bandage onto the reanimated: absorption and a leech on hit | bandage shell | strike the cat | bandage wrap overlay |
| Sun Spotter | Antarchy Manticore (hung overhead) + 3 Koboletons | **Spot**: the manticore's tail glint marks you; marked, the Koboletons charge in a straight line | the glint | break sight | none |
| Kobolediator's Court | Kobolediator + 3 Scorpions | **Pack**: scorpions follow its stomps, striking into each shockwave | ground cracks | avoid the lane | none |
| Gust & Dust | Guster + Desert Spider | **Anvil**: the gust drags you into the spider's web zone | wind lines | brace; jump | none |
| Bomber's Bearer | Bomber + Sarcophagus Bearer | **Fuse**: the Bomber hides in the Bearer's open lid and is thrown | the lid ticking | kill the Bearer open | none |

### Copper Works

| bond | members | mechanic | tell | counter | new art |
|---|---|---|---|---|---|
| Battery Line | Chagrin Sentry + Rod Sentry | **Battery**: alternating volleys | colour per shooter | close on one | none |
| Weld | Coppersmith + Copper Reanimate | **Coat**: the Coppersmith welds plates onto the Reanimate (absorption, 60% frontal) | sparks, a copper plate shell | strike the Smith, pop the plate | plate overlay |
| Fuse Train | Beeper + Poker | **Fuse**: the Beeper rides the Poker and detonates on you | the Beeper on the Poker | kill the Poker early | the riding pose |
| Factory Line | Factory (summoner) + Verdigris Mites | **Raise**: a fallen mite is rebuilt into a new one at the Factory | a conveyor tell | kill the Factory | none |
| Coil Charge | Coil Wisp + Flame Construct | **Charge**: the wisp wraps the Construct: its hits arc | wisp around it, hum | stagger the Construct | wisp wrap fx |
| Oil Fire | Oil Engineer + Flame Construct | **Fuse**: the Engineer's oil slick, the Construct lights it | oil sheen then flame | stay off the sheen | none |

### Frozen Prison

| bond | members | mechanic | tell | counter | new art |
|---|---|---|---|---|---|
| Rime Cloak | Ice Witch + Royal Draugr | **Coat**: the witch cloaks the Draugr in rime: absorption and a freezing aura | a pale shell | pop it with fire, kill the witch | rime shell overlay |
| Ice Wall | Aptrgangr + 2 Frost Seers | **Screen**: the Aptrgangr lowers its shield before the seers | frost line | flank | none |
| Wolf Pack | Winter Wolf x3 + Icy Enderman | **Pack**: the Enderman blinks to you, the wolves follow into the gap | blink sparks | focus the Enderman | none |
| Frozen Chains | Shackled + Tortured Soul | **Tether**: chain between them: crossing it roots | a chain beam | cut it | the chain fx model |
| Snow Spotters | Snowflake Spider + Elite Draugr | **Spot**: the spider's web marks you, the Draugr's bolts home | web line | break sight | none |
| Snow Carry | Aptrgangr + Snow Creeper | **Carry**: it throws a creeper bomb | creeper on shoulder | kill in air | the riding pose |

### Stone Labyrinth

| bond | members | mechanic | tell | counter | new art |
|---|---|---|---|---|---|
| Ballista Nest | Ballista Golem + 2 Hollows | **Screen**: Hollows stand as wall pieces before the ballista | stance, bolt line | flank | none |
| Moss Coat | Carniflore + Garhold | **Coat**: vines wrap the Garhold: absorption and regrowth | vine shell | burn/pop | vine shell overlay |
| Spawner's Carry | Spawner Carrier + Scuttles | **Raise**: scuttles hatch from the carrier's back and rejoin it | carrier shaking | kill carrier | none |
| Gravel Anvil | Gravel Creeper + Garhold | **Anvil**: the creeper's pull drags you to Garhold | pull lines | break sight | none |
| Druid's Roots | Skeleton Druid + Zombiflore | **Tether**: roots between them hold you | root line | cut | none |
| Chaos Seal | Sealed Chaos + Whimper | **Battery**: pulsed volleys | colours | close | none |

### Magnetic Caves

| bond | members | mechanic | tell | counter | new art |
|---|---|---|---|---|---|
| Shock Wrap | Shock Cube + any melee (Rocky Roller, Ferrous Hound, Boundroid) | **Charge**: the cube wraps the ally in electricity; its next three hits arc to everything near you; 1.2 s attached = exposed | an electric cage on the ally | kill the cube during the wrap | the cage wrap model + texture |
| Ferrous Wall | Ferrouslime + Teletor | **Screen**: the slime pulls in front; the Teletor teleports shots over it | magnet line | flank | none |
| Polarity | Repulsor + Magnetron | **Anvil**: the Repulsor flings you, the Magnetron pulls you onto its fist | pull/push lines | brace | none |
| Lodestone Battery | Lodestone Shulker + Volt | **Battery**: alternate bolts | colours | close | none |
| Observer Spot | Relic Observer + 3 Dicer | **Spot**: the Observer's eye marks, Dicers fire in a spread | the red beam | break sight | none |
| Imploder | Imploding Creeper + Magnetron | **Fuse**: the Magnetron grabs a creeper and hurls it | the creeper in hand | kill early | none |

### Soul Sanctum

| bond | members | mechanic | tell | counter | new art |
|---|---|---|---|---|---|
| Soul Shroud | Apparition + Corpor | **Coat**: the Apparition shrouds the Corpor in souls (absorption, the Corpor passes through hits for 3 s) | wraith shell | pop with a blow, kill the ghost | soul shroud overlay |
| Wither Wall | Wither Skeleton Knight + 2 Vessels | **Screen** | shield line | flank | none |
| Stampede | Stampede + Carcasses | **Pack**: carcasses ride its charge | horn | sidestep the lane | none |
| Wex Chorus | Wex + Banshee | **Battery** | notes | break line | none |
| Wraither Raise | Wraither + Ecto Slab | **Raise**: it raises the fallen slab as a spirit | corpse glow | clear the corpse | none |
| Wisper Spot | Wisper + 3 Vessels | **Spot** | beam | break sight | none |

### Dwemer Ruin

| bond | members | mechanic | tell | counter | new art |
|---|---|---|---|---|---|
| Sphere Wall | Dwarven Sphere + Pressure Junction or **Bolt-Thrower** | **Screen**: the sphere rolls in front of its charge and locks into a shield wall; the sphere's shield flares, and the thrower fires from behind it | the sphere turns a brass wall | flank, hit it from behind, kill the thrower | **Dwemer Bolt-Thrower** (a small ballista on spider legs, from the Steam Ballista's own model) |
| Bellows Forge | Dwarven Bellows + Crucible Guardian | **Coat**: the bellows heat the guardian (fire coat: its pour burns longer) | red-hot shell | puncture the bellows | forge shell overlay |
| Arc Line | 2 Arc Spiders + Myth Automaton | **Tether**: the arc runs between the spiders; the automaton walks the line safely | arc line | go round, kill an end | none |
| Mimic Spring | Coffer Mimic + Brass Roller | **Carry**: the roller carries a coffer and drops it as an ambush | a chest rolled | kill the roller | none |
| Steam Anvil | Pressure Junction + Magma Watcher | **Fuse**: the Watcher's lava lights the steam: a scalding blow | steam glow | stay out | none |
| Spider Pack | Dwarven Spider x3 + Spider Guardian | **Pack** | glow | kill the Guardian | none |

### Draugr Barrow

| bond | members | mechanic | tell | counter | new art |
|---|---|---|---|---|---|
| Shield Line | Cursed Armor + 2 Draugr Archers | **Screen** | line | flank | none |
| Cairn Rite | Cairnbearer + Draugr Wights | **Raise**: the bearer raises each fallen draugr once | marked corpses | clear the corpse | none |
| Flame Rite | Infernal Draugr + Flame Atronach | **Charge**: the atronach wraps a draugr in flame: its strikes burn | fire wrap | kill atronach | fire wrap |
| Scourge Pack | Draugr Scourge + 3 Draugr | **Pack** | horn | kill scourge | none |
| Wraith Spot | Wraith + Skeleton Warrior x3 | **Spot** | glow | break sight | none |
| Carried Dead | Wight + Draugr | **Carry**: the Wight throws a draugr | rider | kill carrier | rider pose |

## 4. New art (shown in Blockbench before any code, per docs/MOB_ART.md)

A shell/wrap is a model of its own: a low-poly overlay (a mesh round the ally's bounds, painted by hand in the set's language), spawned as a display
entity that follows the ally. Never a flat effect.

| asset | for | note |
|---|---|---|
| Slime shell (glossy, translucent, bulging) | Toxic Slime Coat | one shell scaled to the host's bounds |
| Electric cage (bars of arc, a core spark) | Magnetic Shock Wrap, Copper Coil Charge | animated: crackle loop |
| Echo shell, soul shroud, rime shell, bandage wrap, vine shell, plate shell, forge shell, bronze song shell | the other Coats | one per set, same rig |
| Chain beam | Frozen Chains | line fx model |
| Dwemer Bolt-Thrower | Dwemer Sphere Wall | scaled-down Steam Ballista, own texture |
| Rider poses | the Carry bonds | an extra bone each on the carrier, no new mob |

## 5. Order of work

1. This document, then the owner's pass on it (which bonds stay, what is cut).
2. Room scale and ambush clusters (section 2): quick, changes feel at once.
3. The engine and four verbs: **Screen, Coat, Charge, Carry**, with Dwemer Sphere Wall, Toxic Slime Coat, Magnetic Shock Wrap and a Carry as the pilots.
4. Art for the pilots in Blockbench (sheets shown first).
5. The rest of the verbs, then the other bonds set by set, one test per bond (`BondsTest`, a bridge fight per set).

## 6. Built (`memory/delve/Bonds.java`; engine 0.247.0, all twelve verbs and 66 bonds 0.248.0)

- **Room scale:** `Director.hall` grows a fight with the room (up to 3x a plain fight), the trickle cap grows with open cells.
- **Engine:** bond defs in `Bonds.DEFS` (the shape the json would have); the Director adds pairs to a purge's first wave (a third of fights at depth 0, all by depth 6; one unit per 150 open cells, five at most); any guard and ward standing in a room also link by themselves. A guard or ward is steered by `Steer` goals (re-asked every five ticks) and acts through effects, riding and the hurt event; no mob of another mod is edited.
- **Verbs:** Screen (holds the point 2.5 ahead of the ward on the line to you; a third less from the front), Coat (absorption, a block-display shell riding the ward, a thorn effect on melee, a pop strips it, recast after 18 s), Charge (the source runs to its ward, exposed x2 for 1.2 s, the ward then carries three arcing blows in a cage), Carry (rides; near you a one-second wind-up, then thrown), Tether (a current beam between the pair, the guard stands beyond you so the line crosses you; 3 damage and slow when you stand in it; snaps past 15 blocks), Spot (the spotter marks you while it sees you, glowing; marked, the ward hits 25% harder; the mark outlasts sight by 4 s), Raise (the raiser stoops over the fallen ward for 3 s and raises it at half health, once; the fight counts it), Pack (the follower runs fast and hard near its alpha and takes its target; the alpha's fall scatters it), Shelter (the ward hides behind its guard, target cleared, 3 s; leans out for 1.2 s glowing, x1.5 damage, and fires), Battery (two shooters live in turns of 1.5 s, the other holds fire, a note and a halo of its colour), Anvil (1.2 s wind-up with a beam, then pulls you to its hastened brute; broken line of sight cancels, a shield halves it), Fuse (the guard clamps on the ward, a shrinking ring, then a blast on the ring; the ward is fed, the guard spent).
- **Bonds (66):** every row of section 3, same ids as the tables (`bond list`). A bond whose mob is missing (the `sm_*` ports and a few mods in the dev client) does not spawn there.
- **Shells are stand-ins:** a scaled block (slime, ice, wool, gold, moss, magma, waxed copper, iron bars) until the Blockbench shells of section 4 are modelled.
- **Test without a fight:** `/groid memory delve bond <id>` spawns the pair ten blocks ahead, links them and runs them against you (`bond list`); `GROID_BOND=<id>` forces a bond into every fight of its set (stop the Gradle daemon between values). All 66 spawned and ran clean in a bridge sweep.
- **Bolt-Thrower (built, 0.249.0):** `dwemer/BoltThrower` (a `SteamBallista` subclass: 48 health, same anchor, aim and bolt moves), its geo and clips copied from the Ballista, its texture hue-shifted to verdigris, rendered at 0.8; first ward of Sphere Wall.
- **Not built yet:** hand-modelled shell models (the stand-in blocks stay), and a Bolt-Thrower of its own silhouette.
