# Special Mobs (Delve enemies)

A curated set of FatherToast's **Special Mobs** (`specialmobs-1.20.1-4.1.25.jar`, GPLv3; credit in `docs/THIRD_PARTY.md`), ported into
`added/specialmobs` by `tools/port_specialmobs.py` with their own AI, attacks, projectiles and renderers. They **never spawn naturally**: no spawn
placements, no biome modifiers, no vanilla-mob replacer. They exist only when the Delve (or `/summon`) spawns them by id.

Ids are `groidcinematics:sm_<species>`; textures and the implode sound keep the `specialmobs` asset namespace (`assets/specialmobs/`); names are in our
`en_us`. Every number is the mod's default, fixed in code (`added/specialmobs/config`: no config files, no Crust). Spawn them with `finalizeSpawn`
(the Delve's spawner, `/summon`): that is where a species gets its gear (the mad scientist's syringe, the knights' armour, a skeleton's bow or sword).
`SpecialMobsTest` checks that every id below registers and has its attributes, name and textures.

## The ids, and what each does in a fight

Each line: the mechanic, then the player's answer. Families keep their vanilla base (a special zombie is still a zombie: undead, burns in daylight).

### Zombies
| id | name | mechanic | answer |
|---|---|---|---|
| `sm_madscientistzombie` | Mad Scientist Zombie | runs to nearby creepers and charges them with its syringe (charged blasts are double, a tenth are supercharged); poisons on hit while it has charges | kill it before the creepers it reaches; keep creepers away from it |
| `sm_plaguezombie` | Plague Zombie | each hit (and arrow) gives a random plague effect | milk, distance; don't trade hits |
| `sm_hungryzombie` | Hungry Zombie | fast, regenerates, steals and eats food from your inventory to heal | burst it down; carry food in few stacks |
| `sm_frozenzombie` | Frozen Zombie | armoured, slow; hits and arrows slow you | keep moving, outrange it |
| `sm_firezombie` | Fire Zombie | sets you on fire, fire-immune, hurt by water | water, fire resistance |
| `sm_brutezombie` | Zombie Brute | big, armoured, hits through armour (life loss) and knocks back hard; Instant Damage arrows | don't stand at walls or ledges; armour piercing does not help, distance does |

### Creepers
| id | name | mechanic | answer |
|---|---|---|---|
| `sm_splittingcreeper` | Splitting Creeper | its blast scatters a brood of mini creepers | back off and kill the minis apart, or kill it at range |
| `sm_minicreeper` | Mini Creeper | tiny, fast, a small blast | kill on sight; it is weak |
| `sm_lightningcreeper` | Lightning Creeper | calls lightning where it blows and around; charged, it starts a thunderstorm | never let it reach you; fire resistance |
| `sm_implodingcreeper` | Imploding Creeper | no blast: pulls everything in its radius toward it (players included) | break line of sight with a block between you; keep away from ledges and lava |
| `sm_snowcreeper` | Snow Creeper | walks on water (freezing it); blows a small blast that encases the area in ice (sometimes, and always underwater, a "snow globe" around you) and raises strays from it | pickaxe out of the ice; kill it at range |
| `sm_sandcreeper` | Sand Creeper | dries all water in its radius, leaves a Hunger cloud; charged, it clears the weather | don't fight it in water; step out of the cloud |
| `sm_gravelcreeper` | Gravel Creeper | its blast throws a shower of falling gravel; immune to falling blocks | step back after the blast; don't get buried |
| `sm_darkcreeper` | Dark Creeper | its blast breaks every light source nearby and leaves a Blindness cloud; charged, it turns the world to night | bring torches to relight; leave the cloud |

### Skeletons
| id | name | mechanic | answer |
|---|---|---|---|
| `sm_ninjaskeleton` | Skeleton Ninja | disguises itself as a nearby block and waits; reveals with an ambush (slows you) when you come near or touch it | watch for out-of-place blocks; hit it first |
| `sm_gatlingskeleton` | Gatling Skeleton | fires arrows almost every tick, wildly, while walking slowly | shield, cover; close in |
| `sm_sniperskeleton` | Sniper Skeleton | very long range, near-perfect aim that leads your movement, knockback arrows | break line of sight; rush it |
| `sm_knightskeleton` | Skeleton Knight | full iron armour, sword and shield, heavy hits, slower | axe to break the shield; kite |
| `sm_spitfireskeleton` | Spitfire Skeleton | giant; shoots three small fireballs, burns on hit, hurt by water | fire resistance, water, dodge sideways |
| `sm_fireskeleton` | Fire Skeleton | fire arrows, burns on hit; fire-immune, hurt by water | fire resistance, water |
| `sm_weatheredskeleton` | Weathered Skeleton | fast; Hunger on hit and on arrows; never burns in sunlight | kill fast, eat after |
| `sm_strayskeleton` | Stray | slowness on hit and arrows (the snow creeper's summons) | keep moving |

### Wither skeletons
| id | name | mechanic | answer |
|---|---|---|---|
| `sm_knightwitherskeleton` | Wither Skeleton Knight | chainmail and iron sword, armoured, wither on hit | shield, axe, kite |
| `sm_gatlingwitherskeleton` | Gatling Wither Skeleton | a wither skeleton's gatling bow | cover, close in |
| `sm_ninjawitherskeleton` | Wither Skeleton Ninja | the ninja's block disguise and ambush, with wither | watch for odd blocks |
| `sm_spitfirewitherskeleton` | Spitfire Wither Skeleton | huge; four fireballs a volley, burns and knocks back on hit, hurt by water | fire resistance, dodge, water |

### Spiders and cave spiders
| id | name | mechanic | answer |
|---|---|---|---|
| `sm_motherspider` | Mother Spider | armoured, regenerates; hits on her may shed a baby, and she bursts into a brood when she dies | sweep attacks, kill the babies after |
| `sm_babyspider` | Baby Spider | tiny and weak (the mothers' brood) | sweep |
| `sm_webspider` | Weaver | spins cobwebs on you when it hits, spits web; leaves a web where it dies | sword cuts webs; keep distance |
| `sm_flyingspider` | Flying Spider | leaps across the room at you, takes no fall damage | shield the leap, step aside |
| `sm_desertspider` | Desert Spider | blinds, slows, nauseates, Vulnerability (+25% damage taken per level) | kill it first; milk |
| `sm_palespider` | Pale Spider | heavily armoured; Weakness and Mining Fatigue on hit | armour piercing, sustained damage |
| `sm_poisonspider` | Venomous Spider | a cave spider's poison at full spider size | milk, don't trade hits |
| `sm_mothercavespider` | Mother Cave Spider | the mother's brood, cave spider size | as the mother |
| `sm_babycavespider` | Baby Cave Spider | tiny (the cave mother's brood) | sweep |
| `sm_webcavespider` | Cave Weaver | the weaver's webs, cave spider size | sword |
| `sm_desertcavespider` | Desert Cave Spider | the desert spider's bite, cave spider size | as the desert spider |

### Silverfish
| id | name | mechanic | answer |
|---|---|---|---|
| `sm_desiccatedsilverfish` | Desiccated Silverfish | undead; soaks up water around it like a sponge; Hunger on hit | smite; eat after |
| `sm_toughsilverfish` | Tough Silverfish | big, heavily armoured | sustained damage |
| `sm_blindingsilverfish` | Blinding Silverfish | Blindness on hit (strips Night Vision) | kill at range |
| `sm_firesilverfish` | Firebrat | burns on hit; its aura gives other silverfish fire resistance | water; kill it first |

### Endermen
| id | name | mechanic | answer |
|---|---|---|---|
| `sm_lightningenderman` | Lightning Enderman | calls lightning on what it hits, then teleports; fire-immune, not hurt by water | fire resistance; stay out of its reach |
| `sm_icyenderman` | Icy Enderman | Slowness V and Mining Fatigue on hit; walks on water, freezing it | keep moving; don't let it close |
| `sm_runicenderman` | Runic Enderman | charges a long beam at range; levitates and knocks you back on hit | break its line of sight while it charges; fight where a fall is short |
| `sm_blindingenderman` | Blinding Enderman | blinds you while it is within ten blocks of its target | kill it first; it is otherwise an enderman |
| `sm_mirageenderman` | Mirage Enderman | every teleport leaves an illusion where it stood (one hit kills it, it deals nothing, it vanishes in ten seconds); one time in four the real one stays and the illusion is the one that jumped | hit whichever one moves; illusions die in one blow |

### Blazes
| id | name | mechanic | answer |
|---|---|---|---|
| `sm_joltblaze` | Jolt | no fireballs; fast, teleports to you from afar, dodges projectiles by teleporting | melee it |
| `sm_infernoblaze` | Inferno | a twelve-fireball barrage, widely spread; hits through armour | cover, then close in |
| `sm_armoredblaze` | Armored Blaze | untouchable while its iron plates last; each melee blow of 2+ breaks one (arrows and magic don't) and knocks the attacker back; slow, steady fireballs | hammer the plates off in melee, then kill it |
| `sm_hellfireblaze` | Hellfire | shoots a ghast-style large fireball that explodes | deflect it back; cover |
| `sm_wildfireblaze` | Wildfire | throws cinders at you instead of some fireballs, and bursts into cinders when it dies; regenerates | fire resistance; sweep the cinders |
| `sm_conflagrationblaze` | Conflagration | grows stronger each time it is hurt by plain damage (halved); regenerates, steals life | explosions, magic, drowning or snowballs don't feed it; burst it |
| `sm_cinderblaze` | Cinder | a small, fast blaze that sets you alight (the wildfire's) | sweep, fire resistance |

### Magma cubes and slimes
| id | name | mechanic | answer |
|---|---|---|---|
| `sm_stickymagmacube` | Sticky Magma Cube | grabs you and holds you (you ride it), hurting you through armour | kill it from inside, or stay out of reach |
| `sm_volatilemagmacube` | Volatile Magma Cube | fuses and explodes like a creeper; falls shorten its fuse | back off when it hisses |
| `sm_hardenedmagmacube` | Hardened Magma Cube | heavily armoured, leaps at you and knocks you far | don't fight at edges |
| `sm_potionslime` | Potion Slime | filled with a random effect it gives on every hit | read its colour; milk |
| `sm_frozenslime` | Frozen Slime | Slowness IV on hit; walks on water, freezing it | keep away, ranged |

### Witches and ghasts
| id | name | mechanic | answer |
|---|---|---|---|
| `sm_icewitch` | Ice Witch | throws strong Slowness, then walls you in with ice (or an ice sheet over you underwater); walks on water | pickaxe; keep moving |
| `sm_undeadwitch` | Lich | raises skeletons (iron helmet, bow) instead of throwing potions, and harming potions; undead | kill her before the army grows; smite |
| `sm_shadowswitch` | Witch of Shadows | Blindness and Wither potions, and strips your Night Vision while you are blind | kill fast; milk |
| `sm_babyghast` | Baby Ghast | a tiny ghast that flies at you and bites | swat it |

### Projectiles
| id | what |
|---|---|
| `sm_bug_spit` | spit (spitting spiders and silverfish: carries their effect, the weaver's web) |

Also registered: `groidcinematics:sm_melting_ice` (block: the ice the snow creeper and ice witch leave, melts away), `sm_syringe` (item: what the mad
scientist holds), `sm_vulnerability` (effect, Crust's: +25% damage taken per level), `sm_grab` (damage type: the sticky magma cube's),
`sm_imploding_creeper_implode` (sound event).

## Mind the world-wide ones

Three charged creepers reach past the fight (as in the original): a charged **dark** creeper sets the time to night, a charged **sand** creeper clears the
weather, a charged **lightning** creeper starts a thunderstorm. Creepers are charged by lightning (the lightning creeper's, the lightning enderman's) and by
the mad scientist. In a dimension whose level data is the overworld's derived copy these setters do nothing; in the overworld they apply.

## What was cut

- Natural spawning, spawn placements, biome modifiers and the **vanilla-mob replacer**: nothing turns vanilla mobs into these, and the families'
  vanilla replacements (`_SpecialXEntity`) are not registered. The Lich raises vanilla skeletons for that reason.
- Every species not listed above; the **drowned** and **zombified piglin** families (zombies here never turn into drowned).
- Crust: its config system (defaults are fixed in `config/`), its effects (Vulnerability is ours, Weight is cut: a potion slime no longer carries it).
- Spawn eggs, **loot tables** (they drop nothing of their own: the Delve's loot rules), the bestiary's advancements, the creative tab, datagen,
  Jade / Tinkers' / Ryoamic compat, dispenser behaviours, the fire charges, the infested blocks, fishing rods, mob boats, the network.
- Its **mixins**: arrows bouncing off special endermen (they still dodge projectiles by teleporting), the cinder's smoke, the secret spin.
- Its **access transformer**: the vanilla members it opened are reached by reflection (`lib/Access`). Two behaviours depended on overriding private
  methods: the creeper blast (each creeper's own blast now fires from `tick`, one tick before vanilla's would) and the endermen's teleport (their random
  hops reach the icy and mirage endermen's own; the stare-teleport of `EnderMan.teleportTowards` stays vanilla).

## Bugs fixed on the way (marked `GROID FIX`)

- The icy enderman and the jolt blaze searched for ground down to y 0 only: below it (deep floors) every teleport failed. Down to the world's floor now.
- The melting ice pointed at vanilla's frosted ice models, which have no render type: it drew opaque. Ours are translucent.
- The sticky magma cube's grab had no death message (the raw key showed).
- The decompiler's empty-method stripping and clashing locals, fixed where they did not compile.
