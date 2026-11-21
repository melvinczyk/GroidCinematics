# Delve enemy research: master entity audit

Every entity id in every pack jar and in Groid World's own ports, by source mod. Written by `tools/foe_research.py` from `tools/foe_audit.py` (bytecode: class, vanilla base, goals, attributes, boss bar, Groid Tags tier), `tools/foe_spawns.py` (biome modifiers, biome spawner lists, structure spawn overrides, entity ids inside structure files) and the decisions in the script.

**Inspection**: `Full` = entity class read (goals, attributes, effects), spawn data scanned, model rendered and looked at. `Code` = class and spawn data read, model not looked at in this pass. `Registry only` = a name with no entity class resolved, or a projectile/effect: not evaluated.

**Decision**: `Selected` (see DUNGEON_ASSIGNMENTS.md), `Rejected` (hostile, not chosen), `Passive` (excluded as unsuitable), `Boss` (Groid Tags tier 1-5: out of scope), `Not a mob`, `Registry only`.

Columns: H = hostile (Monster base, MONSTER category or targets players), N = neutral/passive.

## aether

`aether-1.20.1-1.4.0-neoforge.jar`: 38 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Aechor Plant | `aether:aechor_plant` | H | Code | aether:skyroot_forest w7; aether:skyroot_grove w7; aether:skyroot_meadow w7; aether:skyroo | ancient_aether:sentry_laboratory | 15 hp, RangedAttack | Rejected | Aether dimension mob. |
| Aerbunny | `aether:aerbunny` | N | Code | aether:skyroot_forest w11; aether:skyroot_grove w11; aether:skyroot_meadow w11; aether:sky | - | 6 hp, FallingRandomStroll | Passive | Passive, neutral or tameable; no combat case. |
| Aerwhale | `aether:aerwhale` | H | Code | aether:skyroot_forest w10; aether:skyroot_grove w10; aether:skyroot_meadow w10; aether:sky | - | 20 hp, SetTravelCourse | Rejected | Aether dimension mob. |
| Blue Swet | `aether:blue_swet` | H | Code | aether:skyroot_forest w6; aether:skyroot_grove w6; aether:skyroot_meadow w6; aether:skyroo | - | 12 hp, Consume Hunt SwetKeepOnJumping SwetRandomDirection | Rejected | Aether dimension mob. |
| Cloud Crystal | `aether:cloud_crystal` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Cloud Minion | `aether:cloud_minion` | H | Code | - | - | 1 hp | Rejected | Aether dimension mob. |
| Cockatrice | `aether:cockatrice` | H | Code | aether:skyroot_forest w8; aether:skyroot_grove w8; aether:skyroot_meadow w8; aether:skyroo | ancient_aether:sentry_laboratory | 20 hp, FallingRandomStroll RangedAttack | Rejected | Aether dimension mob. |
| Cold Parachute | `aether:cold_parachute` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Enchanted Dart | `aether:enchanted_dart` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Evil Whirlwind | `aether:evil_whirlwind` | H | Code | aether:skyroot_forest w1; aether:skyroot_grove w1; aether:skyroot_meadow w1; aether:skyroo | - | 10 hp | Rejected | Aether dimension mob. |
| Fire Crystal | `aether:fire_crystal` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Fire Minion | `aether:fire_minion` | H | Code | - | - | 40 hp, 15 dmg, ContinuousMeleeAttack FallingRandomStroll MoveTowardsRestriction | Rejected | Aether dimension mob. |
| Floating Block | `aether:floating_block` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Flying Cow | `aether:flying_cow` | N | Code | aether:skyroot_forest w12; aether:skyroot_grove w12; aether:skyroot_meadow w12; aether:sky | - | 10 hp, FallingRandomStroll | Passive | Passive, neutral or tameable; no combat case. |
| Golden Dart | `aether:golden_dart` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Golden Parachute | `aether:golden_parachute` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Golden Swet | `aether:golden_swet` | H | Code | aether:skyroot_forest w6; aether:skyroot_grove w6; aether:skyroot_meadow w6; aether:skyroo | - | 12 hp, Consume Hunt SwetKeepOnJumping SwetRandomDirection | Rejected | Aether dimension mob. |
| Hammer Projectile | `aether:hammer_projectile` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Ice Crystal | `aether:ice_crystal` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Lightning Knife | `aether:lightning_knife` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Mimic | `aether:mimic` | H | Code | - | - | 40 hp, 3 dmg, ContinuousMeleeAttack MoveTowardsRestriction | Rejected | Aether dimension mob. |
| Moa | `aether:moa` | H | Code | aether:skyroot_forest w8; aether:skyroot_grove w8; aether:skyroot_meadow w8; aether:skyroo | - | 35 hp, 5 dmg, ContinuousMeleeAttack FallingRandomStroll MoaFollow | Rejected | Aether dimension mob. |
| Phyg | `aether:phyg` | N | Code | aether:skyroot_forest w10; aether:skyroot_grove w10; aether:skyroot_meadow w10; aether:sky | - | 10 hp, FallingRandomStroll | Passive | Passive, neutral or tameable; no combat case. |
| Poison Dart | `aether:poison_dart` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Poison Needle | `aether:poison_needle` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Sentry | `aether:sentry` | H | Code | - | ancient_aether:bronze_dungeon, ancient_aether:sentry_laboratory | 10 hp, SentryAttack SentryFloat SentryKeepOnJumping SentryRandomDirection SlimeAttack | Rejected | Bronze Dungeon cube. Considered for Dwemer: it is the Aether's, grey-black, and only hops and bursts. |
| Sheepuff | `aether:sheepuff` | N | Code | aether:skyroot_forest w12; aether:skyroot_grove w12; aether:skyroot_meadow w12; aether:sky | deep_aether:lake_oasis | 8 hp, EatAetherGrass FallingRandomStroll | Passive | Passive, neutral or tameable; no combat case. |
| Boat | `aether:skyroot_boat` | N | Registry only | - | - | SkyrootBoatBehavior | Not a mob | Projectile, effect, part or vehicle. |
| Boat with Chest | `aether:skyroot_chest_boat` | N | Registry only | - | - | SkyrootBoatBehavior | Not a mob | Projectile, effect, part or vehicle. |
| Slider | `aether:slider` | H | Code | - | aether:bronze_dungeon, ancient_aether:bronze_dungeon | 400 hp, AvoidObstacles BackOffAfterAttack Collide Crush MostDamageTarget, shoots | Boss | Main boss (tier 2): out of scope. |
| Sun Spirit | `aether:sun_spirit` | H | Code | - | aether:gold_dungeon | 50 hp, DoNothing FlyAround ShootFireball SummonFire SunSpiritLook | Boss | Main boss (tier 1): out of scope. |
| Thunder Crystal | `aether:thunder_crystal` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| TNT Present | `aether:tnt_present` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Valkyrie | `aether:valkyrie` | H | Code | - | - | 50 hp, 10 dmg, Lunge ValkyrieTeleport MostDamageTarget ResetUniversalAngerTarget | Rejected | Silver Dungeon; neutral until struck. |
| Valkyrie Queen | `aether:valkyrie_queen` | H | Code | - | aether:silver_dungeon | 500 hp, 13.5 dmg, Lunge ValkyrieTeleport MostDamageTarget NpcDialogue GetUnstuck | Boss | Main boss (tier 2): out of scope. |
| Whirlwind | `aether:whirlwind` | H | Code | aether:skyroot_forest w3; aether:skyroot_grove w3; aether:skyroot_meadow w3; aether:skyroo | - | 10 hp | Rejected | Aether dimension mob. |
| Zephyr | `aether:zephyr` | H | Code | aether:skyroot_forest w20; aether:skyroot_grove w20; aether:skyroot_meadow w20; aether:sky | - | 5 hp, RandomFloatAround ZephyrLook ZephyrShootSnowball | Rejected | Aether dimension mob. |
| Zephyr Snowball | `aether:zephyr_snowball` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |

## alexscaves

`alexscaves-2.0.2.jar`: 81 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Atlatitan | `alexscaves:atlatitan` | N | Code | alexscaves:primordial_caves w10 | - | 400 hp, 8 dmg, AnimalBreedEggs AnimalLayEgg AtlatitanMelee AtlatitanNibbleTrees LookForwards | Passive | Passive, neutral or tameable; no combat case. |
| Beholder | `alexscaves:beholder_eye` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Boat | `alexscaves:boat` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Boundroid | `alexscaves:boundroid` | H | Full | alexscaves:magnetic_caves (w350) | none | 20 hp, 5 dmg, arm 20, MobTarget3D | Selected: Magnetic Caves (Advanced) | Hangs from its winch on the ceiling and drops on you (armour 20; boundroid_winch): uses the cave roof. |
| Boundroid Winch | `alexscaves:boundroid_winch` | H | Code | - | - | 20 hp, FindShelter Melee WanderUpsideDown | Rejected | Part of the Boundroid (its ceiling half), not a foe of its own. |
| Brainiac | `alexscaves:brainiac` | H | Full | alexscaves:toxic_caves (w160) | none | 40 hp, 5 dmg, arm 8, BrainiacEntity Melee PickupBarrel MoveToBlock [miniboss tag] | Selected: Toxic Caves (Miniboss) | Groid miniboss tag. Picks up waste barrels and throws them, lashes with its tongue (BrainiacEntity$PickupBarrel): the source biome's own heavy. |
| Burrowing Arrow | `alexscaves:burrowing_arrow` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Candicorn | `alexscaves:candicorn` | N | Code | alexscaves:candy_cavity w100 | - | 30 hp, 6 dmg, AnimalFollowOwner AnimalHurtByTargetDefendBabies CandicornMelee OwnerHurtByTarget OwnerHurtTarge | Passive | Passive, neutral or tameable; no combat case. |
| Candy Cane Hook | `alexscaves:candy_cane_hook` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Caniac | `alexscaves:caniac` | H | Code | alexscaves:candy_cavity w100 | - | 38 hp, 2 dmg, AvoidEntity CaniacMelee | Rejected | Candy Cavity. |
| Caramel Cube | `alexscaves:caramel_cube` | H | Code | alexscaves:candy_cavity w40 | - | 4 hp, 2 dmg, Attack KeepOnJumping RandomDirection | Rejected | Candy Cavity. |
| Chest Boat | `alexscaves:chest_boat` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Cinder Brick | `alexscaves:cinder_brick` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Corrodent | `alexscaves:corrodent` | H | Full | alexscaves:forlorn_hollows (w90), underground | none | 16 hp, 3 dmg, arm 2, CorrodentAttack CorrodentDigRandomly CorrodentFearLight MobTarget3D | Selected: Ancient Keep (Normal) | Digs through the floor and surfaces under you (CorrodentDigRandomly, CorrodentFearLight): a Deep Dark creature that makes the dark itself unsafe. Black and red, eyeless. |
| Crushed Block | `alexscaves:crushed_block` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Dark Arrow | `alexscaves:dark_arrow` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Deep One | `alexscaves:deep_one` | H | Code | alexscaves:abyssal_chasm w8 | - | 30 hp, 3 dmg, DeepOneAttack DeepOneBarter HurtByHostileTarget DeepOneDisappear DeepOneReactToPlayer | Rejected | Abyssal Chasm, underwater; neutral barterer. |
| Deep One Knight | `alexscaves:deep_one_knight` | H | Code | alexscaves:abyssal_chasm w4 | - | 60 hp, 5 dmg, DeepOneAttack DeepOneBarter HurtByHostileTarget DeepOneDisappear DeepOneReactToPlayer | Rejected | Abyssal Chasm, underwater. |
| Deep One Mage | `alexscaves:deep_one_mage` | H | Code | alexscaves:abyssal_chasm w2 | - | 80 hp, 4 dmg, DeepOneAttack DeepOneBarter HurtByHostileTarget DeepOneDisappear DeepOneReactToPlayer | Rejected | Abyssal Chasm, underwater. |
| Desolate Dagger | `alexscaves:desolate_dagger` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Dinosaur Spirit | `alexscaves:dinosaur_spirit` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Extinction Spear | `alexscaves:extinction_spear` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Falling Frostmint | `alexscaves:falling_frostmint` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Guano | `alexscaves:falling_guano` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Falling Tree | `alexscaves:falling_tree_block` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Ferrouslime | `alexscaves:ferrouslime` | H | Full | alexscaves:magnetic_caves (w200) | none | 10 hp, 2 dmg, Form Melee MobTarget3D | Selected: Magnetic Caves (Normal) | Iron-filing slimes that pull together into a bigger one (FerrouslimeEntity$FormGoal): kill them apart. |
| Floater | `alexscaves:floater` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Forsaken | `alexscaves:forsaken` | H | Full | alexscaves:forlorn_hollows (summoned by Underzealot sacrifice) | none | 250 hp, 10 dmg, ForsakenAttack ForsakenRandomlyJump [miniboss tag] | Selected: Ancient Keep (Miniboss) | Groid miniboss tag. 250 hp, leaps, sonic attacks; in its own mod it is what the Underzealots' ritual raises, so the two belong in one dungeon. |
| Frostmint Spear | `alexscaves:frostmint_spear` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Gammaroach | `alexscaves:gammaroach` | H | Full | alexscaves:toxic_caves (w55) | none | 14 hp, 2 dmg, Melee | Selected: Toxic Caves (Normal) | The Toxic Caves' own vermin (14 hp, fast). Swarm filler from the source biome. |
| Gingerbread Man | `alexscaves:gingerbread_man` | H | Code | - | alexscaves:gingerbread_town | 10 hp, 2 dmg, GingerbreadManAttack Sit GingerbreadManFlee GingerbreadManOpenDoor GingerbreadManSteal | Rejected | Candy Cavity. |
| Gloomoth | `alexscaves:gloomoth` | N | Code | alexscaves:forlorn_hollows w20 | - | 4 hp, GloomothFindLight GloomothFleeMothBalls GloomothFlight | Passive | Passive, neutral or tameable; no combat case. |
| Gossamer Worm | `alexscaves:gossamer_worm` | N | Code | alexscaves:abyssal_chasm w20 | - | 10 hp, AnimalRandomlySwim AvoidHurt | Passive | Passive, neutral or tameable; no combat case. |
| Grottoceratops | `alexscaves:grottoceratops` | N | Code | alexscaves:primordial_caves w27 | - | 50 hp, 10 dmg, arm 8, AnimalBreedEggs AnimalLayEgg GrottoceratopsEatPlants GrottoceratopsMelee | Passive | Passive, neutral or tameable; no combat case. |
| Guano | `alexscaves:guano` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Gum Worm | `alexscaves:gum_worm` | H | Code | alexscaves:candy_cavity w80 | - | 150 hp, 9 dmg, arm 10, GumWormAttack GumWormDestroyGobthumper GumWormDigRandomly GumWormLeapRandomly GumWormRi [miniboss tag] | Rejected | Candy Cavity miniboss. |
| Gum Worm | `alexscaves:gum_worm_segment` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Gumball | `alexscaves:gumball` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Gumbeeper | `alexscaves:gumbeeper` | H | Code | alexscaves:candy_cavity w100 | - | 14 hp, 4 dmg, arm 4, AvoidEntity Attack | Rejected | Candy Cavity. |
| Gummy Bear | `alexscaves:gummy_bear` | H | Code | alexscaves:candy_cavity w100 | - | 36 hp, 4 dmg, GummyBearBackScratch ProtectBabies Sit GummyBearMelee | Rejected | Belongs to another Alex's Caves biome. |
| Hullbreaker | `alexscaves:hullbreaker` | N | Code | alexscaves:abyssal_chasm w20 | - | 400 hp, 16 dmg, AnimalRandomlySwim HullbreakerInspectMob HullbreakerMelee [miniboss tag] | Passive | Abyssal Chasm sea monster. |
| Ink Bomb | `alexscaves:ink_bomb` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Lanternfish | `alexscaves:lanternfish` | N | Code | alexscaves:abyssal_chasm w100 | - | 2 hp, JoinSchool SwimInSchool | Passive | Passive, neutral or tameable; no combat case. |
| Licowitch | `alexscaves:licowitch` | H | Code | - | alexscaves:licowitch_tower | 40 hp, 3 dmg, LicowitchAttack RandomlyTeleport LicowitchUseCrucible | Rejected | Candy Cavity. |
| Limestone Spear | `alexscaves:limestone_spear` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Luxtructosaurus | `alexscaves:luxtructosaurus` | H | Code | - | - | 600 hp, 12 dmg, arm 20, LookForwards LuxtructosaurusMelee MobTarget3D | Boss | Main boss (tier 4): out of scope. |
| Magnetic Weapon | `alexscaves:magnetic_weapon` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Magnetron | `alexscaves:magnetron` | H | Full | alexscaves:magnetic_caves (w80) | none | 30 hp, 2 dmg, arm 6, Melee | Selected: Magnetic Caves (Elite) | Builds its body out of loose metal blocks and rolls as a wheel (moving_metal_block): only 30 hp, an elite by mechanic. |
| Melted Caramel | `alexscaves:melted_caramel` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Mine Guardian | `alexscaves:mine_guardian` | H | Code | - | alexscaves:abyssal_ruins | 20 hp, 1 dmg, Melee | Rejected | Abyssal ruins, water only. |
| Mine Guardian Anchor | `alexscaves:mine_guardian_anchor` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Magnetizing Block | `alexscaves:moving_metal_block` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Notor | `alexscaves:notor` | N | Code | alexscaves:magnetic_caves w20 | - | 6 hp, NotorFlight NotorHologram NotorScan | Passive | Harmless scanner (NotorScan, NotorHologram): no attack. |
| Nuclear Bomb | `alexscaves:nuclear_bomb` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Nuclear Explosion | `alexscaves:nuclear_explosion` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Nucleeper | `alexscaves:nucleeper` | H | Full | alexscaves:toxic_caves (w45) | none | 40 hp, arm 4, AvoidEntity Melee | Selected: Toxic Caves (Advanced) | The source biome's signature: a walking warhead (40 hp) with a siren and a huge radioactive blast. Kill it or leave. |
| Magnetic Quarry Smasher | `alexscaves:quarry_smasher` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Radgill | `alexscaves:radgill` | N | Code | alexscaves:toxic_caves w10 | - | 8 hp, Wander | Passive | Passive, neutral or tameable; no combat case. |
| Raycat | `alexscaves:raycat` | N | Code | alexscaves:toxic_caves w10 | - | 24 hp, 1 dmg, AnimalFollowOwner LeapAtTarget OcelotAttack RaycatSitOnBlock SitWhenOrderedTo | Passive | Tameable cat, hunts only small animals. It was Toxic's "ranged" slot; it never attacks a player. |
| Relicheirus | `alexscaves:relicheirus` | H | Code | alexscaves:primordial_caves w13 | - | 120 hp, 12 dmg, AnimalBreedEggs AnimalLayEgg RelicheirusMelee RelicheirusNibblePewens RelicheirusPushTrees | Rejected | Primordial Caves herbivore. |
| Sea Pig | `alexscaves:sea_pig` | N | Code | alexscaves:abyssal_chasm w50 | - | 8 hp, Wander | Passive | Passive, neutral or tameable; no combat case. |
| Seeking Arrow | `alexscaves:seeking_arrow` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Purple Soda Bottle Rocket | `alexscaves:soda_bottle_rocket` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Spinning Peppermint | `alexscaves:spinning_peppermint` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Submarine | `alexscaves:submarine` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Subterranodon | `alexscaves:subterranodon` | N | Code | alexscaves:primordial_caves w6 | - | 20 hp, 2 dmg, AnimalBreedEggs AnimalJoinPack AnimalLayEgg SitWhenOrderedTo SubterranodonFlee | Passive | Passive, neutral or tameable; no combat case. |
| Sugar Staff Hex | `alexscaves:sugar_staff_hex` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Sweetish Fish | `alexscaves:sweetish_fish` | N | Code | alexscaves:candy_cavity w10 | - | 4 hp, Wander | Passive | Passive, neutral or tameable; no combat case. |
| Teletor | `alexscaves:teletor` | H | Full | alexscaves:magnetic_caves (w225) | none | 18 hp, 2 dmg, Melee | Selected: Magnetic Caves (Normal) | Floats and fights with a weapon it holds magnetically (magnetic_weapon entity): the biome's commonest mob. |
| Tephra | `alexscaves:tephra` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Thrown Waste Drum | `alexscaves:thrown_waste_drum` | N | Registry only | - | - | BrainiacEntity | Not a mob | Projectile, effect, part or vehicle. |
| Tremorsaurus | `alexscaves:tremorsaurus` | N | Code | alexscaves:primordial_caves w5 | - | 150 hp, 14 dmg, arm 8, AnimalBreedEggs AnimalFollowOwner AnimalLayEgg MobTargetUntamed OwnerHurtByTarget [miniboss tag] | Passive | Primordial Caves dinosaur (miniboss tag); no set is a dinosaur cave. |
| Tremorzilla | `alexscaves:tremorzilla` | N | Code | - | - | 500 hp, 30 dmg, arm 10, AnimalBreedEggs AnimalLayEgg LookAtLargeMobs OwnerHurtByTarget OwnerHurtTarget | Boss | Main boss (tier 4): out of scope. |
| Trilocaris | `alexscaves:trilocaris` | N | Code | alexscaves:primordial_caves w15 | - | 10 hp, 1 dmg, Melee Wander | Passive | Passive, neutral or tameable; no combat case. |
| Tripodfish | `alexscaves:tripodfish` | N | Code | alexscaves:abyssal_chasm w40 | - | 8 hp, AvoidHurt Wander | Passive | Passive, neutral or tameable; no combat case. |
| Underzealot | `alexscaves:underzealot` | H | Full | alexscaves:forlorn_hollows (w100) | none (digs its own sacrifice pits) | 20 hp, 4 dmg, AnimalJoinPack UnderzealotBreakLight UnderzealotCaptureSacrifice UnderzealotHurtByTarget Underze | Selected: Ancient Keep (Advanced) | Breaks light sources, moves in procession and drags victims to a sacrifice (UnderzealotBreakLight, CaptureSacrifice, Procession): the cult of an underground civilisation, exactly the brief. |
| Vallumraptor | `alexscaves:vallumraptor` | N | Code | alexscaves:primordial_caves w6 | - | 28 hp, 3 dmg, AnimalBreedEggs AnimalFollowOwner AnimalJoinPack AnimalLayEgg AnimalLootChests | Passive | Passive, neutral or tameable; no combat case. |
| Vesper | `alexscaves:vesper` | H | Full | alexscaves:forlorn_hollows (w60), cave ceilings | none | 16 hp, 3 dmg, VesperAttack VesperFlyAndHang | Selected: Ancient Keep (Normal) | Hangs from the ceiling and swoops (VesperFlyAndHang): the Keep's tall halls get a threat from above. |
| Watcher | `alexscaves:watcher` | H | Full | alexscaves:forlorn_hollows | none | 30 hp, 4 dmg, MobTarget3D WatcherAttack | Selected: Ancient Keep (Advanced) | Possesses your view and walks you about (WatcherAttack): a mechanic nothing else in the pack has. |
| Water Bolt | `alexscaves:water_bolt` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Wave | `alexscaves:wave` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |

## alexsmobs

`alexsmobs-1.22.9.jar`: 117 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Alligator Snapping Turtle | `alexsmobs:alligator_snapping_turtle` | N | Code | - | - | 18 hp, 4 dmg, arm 8 | Passive | Passive, neutral or tameable; no combat case. |
| Anaconda | `alexsmobs:anaconda` | H | Code | - | - | 40 hp | Rejected | Animal; not a dungeon foe. |
| Anaconda | `alexsmobs:anaconda_part` | N | Registry only | - | - | 10 hp | Not a mob | Projectile, effect, part or vehicle. |
| Anteater | `alexsmobs:anteater` | H | Code | - | - | 20 hp, 6 dmg | Rejected | Animal; not a dungeon foe. |
| Bald Eagle | `alexsmobs:bald_eagle` | N | Code | - | - | 16 hp, 5 dmg, OwnerHurtByTarget OwnerHurtTarget SitWhenOrderedTo, shoots | Passive | Passive, neutral or tameable; no combat case. |
| Banana Slug | `alexsmobs:banana_slug` | N | Code | - | - | 4 hp, 1 dmg | Passive | Passive, neutral or tameable; no combat case. |
| Bison | `alexsmobs:bison` | H | Code | - | - | 40 hp, 8 dmg | Rejected | Animal; not a dungeon foe. |
| Blobfish | `alexsmobs:blobfish` | N | Code | - | - | 3 hp, TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Blue Jay | `alexsmobs:blue_jay` | N | Code | - | - | 10 hp, 1 dmg | Passive | Passive, neutral or tameable; no combat case. |
| Bone Serpent | `alexsmobs:bone_serpent` | H | Code | - | - | 25 hp, 5 dmg, BreathAir | Rejected | Lives in Nether lava; no lava sea in the Sanctum. |
| Bone Serpent Bones | `alexsmobs:bone_serpent_part` | H | Registry only | - | - | 10 hp | Not a mob | Projectile, effect, part or vehicle. |
| Bunfungus | `alexsmobs:bunfungus` | H | Code | - | - | 80 hp, 8 dmg | Rejected | Animal; not a dungeon foe. |
| Whale Echo | `alexsmobs:cachalot_echo` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Cachalot Whale | `alexsmobs:cachalot_part` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Cachalot Whale | `alexsmobs:cachalot_whale` | N | Code | - | - | 160 hp, 30 dmg, FollowBoat TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Caiman | `alexsmobs:caiman` | N | Code | - | - | 20 hp, 3 dmg, arm 8, BreathAir LayEgg Mate MoveToBlock OwnerHurtByTarget, shoots | Passive | Passive, neutral or tameable; no combat case. |
| Capuchin Monkey | `alexsmobs:capuchin_monkey` | N | Code | - | - | 10 hp, 2 dmg, OwnerHurtByTarget OwnerHurtTarget SitWhenOrderedTo, shoots | Passive | Passive, neutral or tameable; no combat case. |
| Catfish | `alexsmobs:catfish` | N | Code | - | - | 10 hp, FascinateLantern TargetFood TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Cave Centipede Body | `alexsmobs:centipede_body` | N | Code | - | - | 10 hp, 8 dmg, arm 6 | Passive | Passive, neutral or tameable; no combat case. |
| Cave Centipede | `alexsmobs:centipede_head` | H | Code | Alex's Mobs: caves below y0 | none | 35 hp, 8 dmg, arm 6 | Selected: Asterion (Elite) | A long armoured cave centipede (35 hp head, 8 dmg, armour 6). Asterion's own Centipede is not ported; this is the installed equivalent. |
| Cave Centipede Tail | `alexsmobs:centipede_tail` | N | Registry only | - | - | 10 hp, 8 dmg, arm 6 | Not a mob | Projectile, effect, part or vehicle. |
| Cockroach | `alexsmobs:cockroach` | N | Code | - | - | 6 hp, AvoidEntity | Passive | Passive, neutral or tameable; no combat case. |
| Cockroach Ootheca | `alexsmobs:cockroach_egg` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Comb Jelly | `alexsmobs:comb_jelly` | N | Code | - | - | 6 hp | Passive | Passive, neutral or tameable; no combat case. |
| Cosmaw | `alexsmobs:cosmaw` | N | Code | - | - | 20 hp, 1 dmg, RandomFly SitWhenOrderedTo | Passive | Passive, neutral or tameable; no combat case. |
| Cosmic Cod | `alexsmobs:cosmic_cod` | N | Code | - | - | 4 hp | Passive | Passive, neutral or tameable; no combat case. |
| Crimson Mosquito | `alexsmobs:crimson_mosquito` | H | Code | - | - | 10 hp, 5 dmg, AvoidEntity RandomFly, shoots | Rejected | Crimson Forest. |
| Crocodile | `alexsmobs:crocodile` | N | Code | - | - | 30 hp, 10 dmg, arm 8, BreathAir LayEgg Mate MoveToBlock OwnerHurtByTarget, shoots | Passive | Passive, neutral or tameable; no combat case. |
| Crocodile Egg | `alexsmobs:crocodile_egg` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Crow | `alexsmobs:crow` | N | Code | - | - | 8 hp, 1 dmg, OwnerHurtByTarget OwnerHurtTarget SitWhenOrderedTo, shoots | Passive | Passive, neutral or tameable; no combat case. |
| Devil's Hole Pupfish | `alexsmobs:devils_hole_pupfish` | N | Code | - | - | 2 hp, Chase EatMoss TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Dropbear | `alexsmobs:dropbear` | H | Code | - | - | 22 hp, 2 dmg | Rejected | Nether; drops from ceilings: could suit the Sanctum but is a red-brown bear, not a spirit. |
| Elephant | `alexsmobs:elephant` | N | Code | - | - | 85 hp, 10 dmg, AvoidEntity OwnerHurtByTarget OwnerHurtTarget SitWhenOrderedTo | Passive | Passive, neutral or tameable; no combat case. |
| Emu | `alexsmobs:emu` | H | Code | - | - | 20 hp, 3 dmg | Rejected | Animal; not a dungeon foe. |
| Endergrade | `alexsmobs:endergrade` | N | Code | - | - | 20 hp, 2 dmg, RandomFly | Passive | Passive, neutral or tameable; no combat case. |
| Enderiophage | `alexsmobs:enderiophage` | N | Code | - | - | 20 hp, 2 dmg | Passive | Passive, neutral or tameable; no combat case. |
| Enderiophage Rocket | `alexsmobs:enderiophage_rocket` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Farseer | `alexsmobs:farseer` | H | Code | - | - | 70 hp, 4.5 dmg, arm 6, Attack RandomFly | Rejected | World-border creature. |
| Fart Cloud | `alexsmobs:fart` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Flutter | `alexsmobs:flutter` | N | Code | - | - | 8 hp, 1 dmg, OwnerHurtByTarget OwnerHurtTarget | Passive | Passive, neutral or tameable; no combat case. |
| Fly | `alexsmobs:fly` | N | Code | - | - | 2 hp, 1 dmg, AvoidEntity AnnoyZombie 1 Sorter Wander | Passive | Passive, neutral or tameable; no combat case. |
| Flying Fish | `alexsmobs:flying_fish` | N | Code | - | - | 6 hp, Glide TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Frilled Shark | `alexsmobs:frilled_shark` | N | Code | - | - | 20 hp, 3 dmg, FollowBoat TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Froststalker | `alexsmobs:froststalker` | H | Code | - | - | 24 hp, 4.5 dmg, arm 2 | Rejected | Neutral pack animal; the Winter Wolf already holds the frost-breath skirmisher slot. |
| Gazelle | `alexsmobs:gazelle` | N | Code | - | - | 8 hp, 2 dmg | Passive | Passive, neutral or tameable; no combat case. |
| Gelada Monkey | `alexsmobs:gelada_monkey` | H | Code | - | - | 18 hp, 4 dmg | Rejected | Animal; not a dungeon foe. |
| Giant Squid | `alexsmobs:giant_squid` | N | Code | - | - | 38 hp, 8 dmg, TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Giant Squid | `alexsmobs:giant_squid_part` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Gorilla | `alexsmobs:gorilla` | N | Code | - | - | 30 hp, 7 dmg, OwnerHurtByTarget OwnerHurtTarget SitWhenOrderedTo, shoots | Passive | Passive, neutral or tameable; no combat case. |
| Grizzly Bear | `alexsmobs:grizzly_bear` | H | Code | - | - | 55 hp, 8 dmg, AttackPlayer NonTameRandomTarget OwnerHurtByTarget OwnerHurtTarget ResetUniversalAngerTarget, sh | Rejected | Animal; not a dungeon foe. |
| Gust | `alexsmobs:gust` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Guster | `alexsmobs:guster` | H | Full | Alex's Mobs: deserts and badlands | none | 16 hp, 1 dmg, Melee, shoots | Selected: Cursed Tomb (Advanced) | A living sandstorm: sand shots, and it lifts and throws you. |
| Hammerhead Shark | `alexsmobs:hammerhead_shark` | N | Code | - | - | 30 hp, 5 dmg, AvoidEntity CirclePrey FollowBoat TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Hemolymph | `alexsmobs:hemolymph` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Hummingbird | `alexsmobs:hummingbird` | N | Code | - | - | 4 hp | Passive | Passive, neutral or tameable; no combat case. |
| Jerboa | `alexsmobs:jerboa` | N | Code | - | - | 4 hp, AvoidEntity | Passive | Passive, neutral or tameable; no combat case. |
| Kangaroo | `alexsmobs:kangaroo` | N | Code | - | - | 22 hp, 4 dmg, OwnerHurtByTarget OwnerHurtTarget SitWhenOrderedTo | Passive | Passive, neutral or tameable; no combat case. |
| Komodo Dragon | `alexsmobs:komodo_dragon` | H | Code | - | - | 30 hp, 4 dmg, OwnerHurtByTarget OwnerHurtTarget SitWhenOrderedTo, shoots | Rejected | Animal; not a dungeon foe. |
| Laviathan | `alexsmobs:laviathan` | N | Code | - | - | 60 hp, 1 dmg, arm 10 | Passive | Passive, neutral or tameable; no combat case. |
| Leafcutter Ant | `alexsmobs:leafcutter_ant` | N | Code | - | - | 8 hp, 2 dmg, Anger ReturnToHive ResetUniversalAngerTarget | Passive | Passive, neutral or tameable; no combat case. |
| Lobster | `alexsmobs:lobster` | N | Code | - | - | 5 hp, 2 dmg, arm 2 | Passive | Passive, neutral or tameable; no combat case. |
| Maned Wolf | `alexsmobs:maned_wolf` | N | Code | - | - | 16 hp, 2 dmg | Passive | Passive, neutral or tameable; no combat case. |
| Mantis Shrimp | `alexsmobs:mantis_shrimp` | N | Code | - | - | 20 hp, 3 dmg, arm 8, OwnerHurtByTarget OwnerHurtTarget SitWhenOrderedTo, shoots | Passive | Passive, neutral or tameable; no combat case. |
| Mimic Octopus | `alexsmobs:mimic_octopus` | N | Code | - | - | 16 hp, 2 dmg, OwnerHurtByTarget OwnerHurtTarget SitWhenOrderedTo | Passive | Passive, neutral or tameable; no combat case. |
| Mimicube | `alexsmobs:mimicube` | H | Code | - | - | 30 hp, 2 dmg, shoots | Rejected | End/overworld structure mimic; purple, no set fits. |
| Moose | `alexsmobs:moose` | N | Code | - | - | 55 hp, 7.5 dmg | Passive | Passive, neutral or tameable; no combat case. |
| Mosquito Blood | `alexsmobs:mosquito_spit` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Mud Ball | `alexsmobs:mud_ball` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Mudskipper | `alexsmobs:mudskipper` | N | Code | - | - | 12 hp, 2 dmg, OwnerHurtByTarget OwnerHurtTarget SitWhenOrderedTo | Passive | Passive, neutral or tameable; no combat case. |
| Mungus | `alexsmobs:mungus` | N | Code | - | - | 15 hp | Passive | Passive, neutral or tameable; no combat case. |
| Murmur | `alexsmobs:murmur` | H | Code | - | - | 30 hp, 3 dmg | Rejected | Cave mob with a detachable head; a good idea, but its neck-stretch needs open cave space and it duplicates the Watcher's role. |
| Murmur | `alexsmobs:murmur_head` | H | Code | - | - | 30 hp, 3 dmg, Attack | Rejected | Animal; not a dungeon foe. |
| Orca | `alexsmobs:orca` | N | Code | - | - | 60 hp, 10 dmg, BreathAir SwimWithPlayer FollowBoat TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Platypus | `alexsmobs:platypus` | N | Code | - | - | 10 hp, BreathAir LayEgg Mate MoveToBlock, shoots | Passive | Passive, neutral or tameable; no combat case. |
| Pollen Ball | `alexsmobs:pollen_ball` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Potoo | `alexsmobs:potoo` | H | Code | - | - | 8 hp, 1 dmg | Rejected | Animal; not a dungeon foe. |
| Raccoon | `alexsmobs:raccoon` | N | Code | - | - | 9 hp, 2 dmg, Stroll LeapAtTarget MoveThroughVillage OwnerHurtByTarget OwnerHurtTarget, shoots | Passive | Passive, neutral or tameable; no combat case. |
| Rain Frog | `alexsmobs:rain_frog` | N | Code | - | - | 6 hp, AvoidEntity | Passive | Passive, neutral or tameable; no combat case. |
| Rattlesnake | `alexsmobs:rattlesnake` | H | Code | - | - | 8 hp, 2 dmg, WarnPredators | Rejected | Neutral: strikes only when stepped on. |
| Rhinoceros | `alexsmobs:rhinoceros` | H | Code | - | - | 60 hp, 8 dmg, arm 12, DefendTrustedTarget Stroll MoveThroughVillage | Rejected | Animal; not a dungeon foe. |
| Roadrunner | `alexsmobs:roadrunner` | H | Code | - | - | 8 hp, 1 dmg | Rejected | Animal; not a dungeon foe. |
| Rocky Roller | `alexsmobs:rocky_roller` | H | Full | Alex's Mobs: dripstone caves | none | 10 hp, 2 dmg, arm 20 | Selected: Magnetic Caves (Normal) | A stone-shelled cave animal that rolls into you (armour 20) and drops stalactites: the "appropriate cave creature" beside the magnetic ones. |
| Thrown Sand | `alexsmobs:sand_shot` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Sea Bear | `alexsmobs:sea_bear` | H | Code | - | - | 200 hp, 8 dmg, TryFindWater | Rejected | Animal; not a dungeon foe. |
| Seagull | `alexsmobs:seagull` | N | Code | - | - | 8 hp, 1 dmg | Passive | Passive, neutral or tameable; no combat case. |
| Seal | `alexsmobs:seal` | H | Code | - | - | 10 hp, 2 dmg, AvoidEntity BreathAir | Rejected | Animal; not a dungeon foe. |
| Shark Tooth Arrow | `alexsmobs:shark_tooth_arrow` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Shoebill | `alexsmobs:shoebill` | H | Code | - | - | 10 hp, 4 dmg | Rejected | Animal; not a dungeon foe. |
| Skelewag | `alexsmobs:skelewag` | H | Code | - | - | 20 hp, 3 dmg, Attack TryFindWater | Rejected | Underwater skeleton fish. |
| Skreecher | `alexsmobs:skreecher` | H | Code | - | - | 2 hp, 1 dmg, AvoidEntity FollowTarget WanderUpsideDown | Rejected | Deep Dark native, but its only move is to call a Warden (a tier 3 boss). |
| Skunk | `alexsmobs:skunk` | N | Code | - | - | 8 hp, 1 dmg, AvoidEntity Spray | Passive | Passive, neutral or tameable; no combat case. |
| Snow Leopard | `alexsmobs:snow_leopard` | H | Code | - | - | 30 hp, 6 dmg | Rejected | Animal; not a dungeon foe. |
| Soul Vulture | `alexsmobs:soul_vulture` | H | Full | Alex's Mobs: soul sand valley, on fossils | none | 12 hp, 4 dmg | Selected: Soul Sanctum (Normal) | Perches on bones, dives, drains health to heal itself. |
| Spectre | `alexsmobs:spectre` | N | Code | - | - | 50 hp, 2 dmg, Fly TemptHeart | Passive | Passive, neutral or tameable; no combat case. |
| Tentacle | `alexsmobs:squid_grapple` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Straddleboard | `alexsmobs:straddleboard` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Straddler | `alexsmobs:straddler` | H | Code | - | - | 28 hp, 2 dmg, arm 5 | Rejected | Basalt Deltas, rides Stradpoles on lava. |
| Stradpole | `alexsmobs:stradpole` | N | Code | - | - | 4 hp | Passive | Passive, neutral or tameable; no combat case. |
| Sugar Glider | `alexsmobs:sugar_glider` | N | Code | - | - | 8 hp, 2 dmg, Glide SitWhenOrderedTo | Passive | Passive, neutral or tameable; no combat case. |
| Sunbird | `alexsmobs:sunbird` | N | Code | - | - | 20 hp, 2 dmg, RandomFly | Passive | Passive, neutral or tameable; no combat case. |
| Tarantula Hawk | `alexsmobs:tarantula_hawk` | N | Code | - | - | 18 hp, 5 dmg, arm 4, OwnerHurtByTarget OwnerHurtTarget SitWhenOrderedTo, shoots | Passive | Passive, neutral or tameable; no combat case. |
| Tasmanian Devil | `alexsmobs:tasmanian_devil` | H | Code | - | - | 14 hp, 2 dmg | Rejected | Animal; not a dungeon foe. |
| Tendon | `alexsmobs:tendon_segment` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Terrapin | `alexsmobs:terrapin` | N | Code | - | - | 10 hp, arm 10, BreathAir LayEgg Mate MoveToBlock, shoots | Passive | Passive, neutral or tameable; no combat case. |
| Tiger | `alexsmobs:tiger` | H | Code | - | - | 50 hp, 12 dmg, Anger AttackPlayer ResetUniversalAngerTarget | Rejected | Animal; not a dungeon foe. |
| Tossed Item | `alexsmobs:tossed_item` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Toucan | `alexsmobs:toucan` | N | Code | - | - | 6 hp | Passive | Passive, neutral or tameable; no combat case. |
| Triops | `alexsmobs:triops` | N | Code | - | - | 4 hp, LayEgg TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Tusklin | `alexsmobs:tusklin` | H | Code | - | - | 40 hp, 9 dmg | Rejected | Ice-age boar, neutral. |
| Underminer | `alexsmobs:underminer` | N | Code | - | - | 20 hp, 3 dmg, Mine | Passive | Harmless ghost miner. |
| Vine Lasso | `alexsmobs:vine_lasso` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Void Portal | `alexsmobs:void_portal` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Void Worm | `alexsmobs:void_worm` | H | Code | - | - | 5 dmg, arm 4, shoots | Boss | Main boss (tier 4): out of scope. |
| Void Worm | `alexsmobs:void_worm_part` | H | Registry only | - | - | 30 hp | Not a mob | Projectile, effect, part or vehicle. |
| Void Crystal | `alexsmobs:void_worm_shot` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Warped Mosco | `alexsmobs:warped_mosco` | H | Code | - | - | 100 hp, 10 dmg, arm 10, Attack [miniboss tag] | Rejected | Warped Forest miniboss. |
| Warped Toad | `alexsmobs:warped_toad` | N | Code | - | - | 30 hp, 2 dmg, OwnerHurtByTarget OwnerHurtTarget SitWhenOrderedTo, shoots | Passive | Passive, neutral or tameable; no combat case. |

## ancient_aether

`ancient_aether-0.8.8.jar`: 8 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Aeronautic Dart | `ancient_aether:aeronautic_dart` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Aeronautic Leaper | `ancient_aether:aeronautic_leaper` | H | Code | - | - | 10 hp, 8 dmg, Attack KeepOnJumping RandomDirection SlimeAttack SlimeFloat | Rejected | Aether dimension mob. |
| Ancient Guardian | `ancient_aether:ancient_guardian` | H | Code | - | - | 500 hp, DoNothing ContinuousMeleeAttack MoveTowardsRestriction | Boss | Main boss (tier 2): out of scope. |
| Boat | `ancient_aether:boat` | N | Registry only | - | - | SkyrootBoatBehavior | Not a mob | Projectile, effect, part or vehicle. |
| Boat with Chest | `ancient_aether:chest_boat` | N | Registry only | - | - | SkyrootBoatBehavior | Not a mob | Projectile, effect, part or vehicle. |
| Festive Swet | `ancient_aether:festive_swet` | N | Registry only | ancient_aether:festive_wyndcap_taiga w12 | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Fluffalo | `ancient_aether:fluffalo` | N | Code | ancient_aether:festive_wyndcap_taiga w16; ancient_aether:wyndcap_highland w16; ancient_aet | - | 20 hp, 4 dmg, EatAetherGrass FallingRandomStroll | Passive | Passive, neutral or tameable; no combat case. |
| Roothyrn | `ancient_aether:roothyrn` | H | Code | - | - | 16 hp, 2 dmg, FallingRandomStroll | Rejected | Aether dimension mob. |

## ancient_forgemastery

`ancient_forgemastery-1.5.0-forge-1.20.1.jar`: 2 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Wardlet | `ancient_forgemastery:wardlet` | H | Full | - | - | 1 hp, 3 dmg | Rejected | 1 hp. |
| Wardling | `ancient_forgemastery:wardling` | H | Code | - | - | 1 hp, 3 dmg | Rejected | 1 hp flying wisp. It was Copper's skirmisher. |

## Apotheosis

`Apotheosis-1.20.1-7.3.5-groid5.jar`: 4 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Broadhead Arrow | `apotheosis:broadhead_arrow` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Explosive Arrow | `apotheosis:explosive_arrow` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Mining Arrow | `apotheosis:mining_arrow` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Obsidian Arrow | `apotheosis:obsidian_arrow` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |

## Aquaculture

`Aquaculture-1.20.1-2.5.7.jar`: 40 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Acacia Fish Mount | `aquaculture:acacia_fish_mount` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Arapaima | `aquaculture:arapaima` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Arrau Turtle | `aquaculture:arrau_turtle` | N | Code | - | - | 10 hp, arm 1.5, MoveToBlock GetOutOfWater TurtleLandSwim | Passive | Passive, neutral or tameable; no combat case. |
| Atlantic Cod | `aquaculture:atlantic_cod` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Atlantic Halibut | `aquaculture:atlantic_halibut` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Atlantic Herring | `aquaculture:atlantic_herring` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Bayad | `aquaculture:bayad` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Birch Fish Mount | `aquaculture:birch_fish_mount` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Blackfish | `aquaculture:blackfish` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Bluegill | `aquaculture:bluegill` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Aquaculture Bobber | `aquaculture:bobber` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Boulti | `aquaculture:boulti` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Box Turtle | `aquaculture:box_turtle` | N | Code | - | - | 10 hp, arm 1.5, MoveToBlock GetOutOfWater TurtleLandSwim | Passive | Passive, neutral or tameable; no combat case. |
| Brown Shrooma | `aquaculture:brown_shrooma` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Brown Trout | `aquaculture:brown_trout` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Capitaine | `aquaculture:capitaine` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Carp | `aquaculture:carp` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Catfish | `aquaculture:catfish` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Dark Oak Fish Mount | `aquaculture:dark_oak_fish_mount` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Gar | `aquaculture:gar` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Jellyfish | `aquaculture:jellyfish` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Jungle Fish Mount | `aquaculture:jungle_fish_mount` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Minnow | `aquaculture:minnow` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Muskellunge | `aquaculture:muskellunge` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Oak Fish Mount | `aquaculture:oak_fish_mount` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Pacific Halibut | `aquaculture:pacific_halibut` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Perch | `aquaculture:perch` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Pink Salmon | `aquaculture:pink_salmon` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Piranha | `aquaculture:piranha` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Pollock | `aquaculture:pollock` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Rainbow Trout | `aquaculture:rainbow_trout` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Red Grouper | `aquaculture:red_grouper` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Red Shrooma | `aquaculture:red_shrooma` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Smallmouth Bass | `aquaculture:smallmouth_bass` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Spruce Fish Mount | `aquaculture:spruce_fish_mount` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Starshell Turtle | `aquaculture:starshell_turtle` | N | Code | - | - | 10 hp, arm 1.5, MoveToBlock GetOutOfWater TurtleLandSwim | Passive | Passive, neutral or tameable; no combat case. |
| Synodontis | `aquaculture:synodontis` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Tambaqui | `aquaculture:tambaqui` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Tuna | `aquaculture:tuna` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Arrow | `aquaculture:water_arrow` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |

## aquamirae

`aquamirae-forge-1.20.1-7.1.14.jar`: 14 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Abyssal Scyphoid | `aquamirae:abyssal_scyphoid` | N | Full | aquamirae:ice_maze w4 | - | - | Passive | Passive, neutral or tameable; no combat case. |
| Anglerfish | `aquamirae:anglerfish` | H | Full | aquamirae:ice_maze w10 | - | AnglerfishBite GenericMeleeAttack GenericRandomSwimming | Rejected | Sea mob. |
| Ghost of Captain Cornelia | `aquamirae:captain_cornelia` | H | Code | - | - | GenericMeleeAttack, shoots | Boss | Main boss (tier 1): out of scope. |
| Eel | `aquamirae:eel` | H | Full | - | aquamirae:pirate_shelter | shoots [miniboss tag] | Rejected | Groid miniboss; its theme matches no Delve set. |
| Golden Moth | `aquamirae:golden_moth` | N | Full | - | aquamirae:arch, aquamirae:pirate_shelter | - | Passive | Passive, neutral or tameable; no combat case. |
| Maw | `aquamirae:maw` | H | Full | aquamirae:ice_maze (w200) | none | GenericMeleeAttack LeapAtTarget | Selected: Frozen Prison (Normal) | A pale ice-maze predator that leaps (LeapAtTarget): the prison's vermin. |
| Maze Mother | `aquamirae:maze_mother` | H | Full | - | - | GenericMeleeAttack [miniboss tag] | Rejected | Groid miniboss; its theme matches no Delve set. |
| Maze Rose | `aquamirae:maze_rose` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Scuttler | `aquamirae:scuttler` | N | Full | aquamirae:ice_maze w10 | - | ScuttlerAvoidEntity ScuttlerSearchForItems ScuttlerStroll | Passive | Passive, neutral or tameable; no combat case. |
| Shellback | `aquamirae:shellback` | N | Full | - | - | ShellbackStroll | Passive | Passive, neutral or tameable; no combat case. |
| Shipbreaker | `aquamirae:shipbreaker` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Spinefish | `aquamirae:spinefish` | N | Full | aquamirae:ice_maze w6 | - | - | Passive | Passive, neutral or tameable; no combat case. |
| Terrible Chakram | `aquamirae:terrible_chakram` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Tortured Soul | `aquamirae:tortured_soul` | H | Full | aquamirae:ice_maze | frozen ships (aquamirae shelters) | GenericMeleeAttack | Selected: Frozen Prison (Normal) | A drowned sailor cased in ice shards: frozen undead from another frozen structure, visually distinct from the draugr. |

## arkane_domains

`arkane_domains-1.8.2-forge-1.20.1.jar`: 26 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Beetle | `arkane_domains:beetle` | H | Code | - | - | 1 hp, 1 dmg | Rejected | 1 hp scarab with poison; as above. |
| Bomb | `arkane_domains:bomb` | H | Registry only | - | - | 3 hp | Not a mob | Projectile, effect, part or vehicle. |
| Brillo | `arkane_domains:brillo` | H | Full | - | - | 10 hp, 3 dmg, shoots | Rejected | Arkane Domains boss props and spells; models did not render. |
| Cursed Pharaoh | `arkane_domains:cursed_pharaoh` | H | Code | - | - | 200 hp, 3 dmg, arm 0.5, RemoveBlock | Boss | Main boss (tier 3): out of scope. |
| Dark Shaman | `arkane_domains:dark_shaman` | H | Code | - | arkane_domains:chiza | 200 hp, BreakDoor LeapAtTarget | Boss | Main boss (tier 2): out of scope. |
| Druid Energy | `arkane_domains:druid_energy` | H | Code | - | - | 11 hp, 3 dmg, RangedAttack, shoots | Rejected | Arkane Domains boss props and spells; models did not render. |
| Ent | `arkane_domains:ent` | H | Full | - | - | 30 hp, 3 dmg, arm 2 | Rejected | Arkane Domains boss props and spells; models did not render. |
| Gargoyle Entity | `arkane_domains:gargoyle_entity` | H | Code | - | - | 10 hp, 3 dmg | Rejected | It was a Tomb flyer; 10 hp, no behaviour of its own found. |
| Gebero | `arkane_domains:gebero` | H | Code | - | arkane_domains:alrededor | 10 hp, 3 dmg | Rejected | Arkane Domains boss props and spells; models did not render. |
| Gebero | `arkane_domains:generachoza` | H | Code | - | arkane_domains:cocaso, arkane_domains:cocaso1, arkane_domains:piedras | 10 hp, 3 dmg | Rejected | Arkane Domains boss props and spells; models did not render. |
| Gebero | `arkane_domains:generarocas` | H | Code | - | - | 10 hp, 3 dmg | Rejected | Arkane Domains boss props and spells; models did not render. |
| Gebero | `arkane_domains:gerro_3` | H | Code | - | arkane_domains:generaodr | 10 hp, 3 dmg | Rejected | Arkane Domains boss props and spells; models did not render. |
| Ice Bound | `arkane_domains:ice_bound` | H | Code | - | arkane_domains:torre_warlock | 25 hp, 5 dmg, arm 1 | Rejected | Warlock's tower; model not seen. |
| Mummy Cat  | `arkane_domains:mummy_cat_entity` | H | Code | - | - | 10 hp, 4 dmg | Rejected | Pharaoh's pyramid. Right theme for the Tomb, but its model did not render and the mod's mobs are thin (no goals of their own). Left as a candidate. |
| Projection | `arkane_domains:projection` | H | Code | - | - | 20 hp, 3 dmg | Rejected | Arkane Domains boss props and spells; models did not render. |
| Reanimated | `arkane_domains:reanimated` | H | Code | - | - | 10 hp, 3 dmg, LeapAtTarget OwnerHurtByTarget OwnerHurtTarget | Rejected | Pharaoh's pyramid mummy; as above. |
| Resurrected Guard | `arkane_domains:resurrected_guard` | H | Code | - | arkane_domains:templo | 20 hp, 3 dmg, OwnerHurtByTarget OwnerHurtTarget RestrictSun | Rejected | Found in arkane_domains:templo. It was the Tomb's defender; model not seen, tameable class, 20 hp. |
| Rune Stone | `arkane_domains:rune_stone` | H | Code | - | - | 10 hp, 3 dmg | Rejected | Arkane Domains boss props and spells; models did not render. |
| Savage Druid | `arkane_domains:savage_druid` | H | Code | - | arkane_domains:cocaso, arkane_domains:cocaso1 | 300 hp, 3 dmg | Boss | Main boss (tier 2): out of scope. |
| Screaming Mandrake | `arkane_domains:screaming_mandrake` | H | Code | - | - | 5 hp, 3 dmg | Rejected | Arkane Domains boss props and spells; models did not render. |
| Silkroute Trader 0 | `arkane_domains:silkroute_trader` | H | Code | - | - | 100 hp, 6 dmg | Rejected | Arkane Domains boss props and spells; models did not render. |
| Spell | `arkane_domains:spell` | H | Registry only | - | - | 10 hp, 3 dmg, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Spell | `arkane_domains:spell_2` | H | Registry only | - | - | 10 hp, 3 dmg, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Trunk | `arkane_domains:trunk` | H | Code | - | - | 10 hp, 3 dmg, shoots | Rejected | Arkane Domains boss props and spells; models did not render. |
| Warlock | `arkane_domains:warlock` | H | Code | - | arkane_domains:torre_warlock | 200 hp, 10 dmg, arm 5 | Boss | Main boss (tier 2): out of scope. |
| Warlock Clone | `arkane_domains:warlock_clone` | H | Code | - | - | 50 hp, 5 dmg, FollowOwner OwnerHurtByTarget OwnerHurtTarget | Rejected | Arkane Domains boss props and spells; models did not render. |

## artifacts

`artifacts-forge-9.5.19.jar`: 1 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Mimic | `artifacts:mimic` | H | Code | - | - | 60 hp, 5 dmg, Attack FaceRandom Hop | Rejected | No set fits its look or habitat. |

## benstitans

`benstitans-1.0.0-forge-1.20.1-groid1.jar`: 3 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Dagonzilla | `benstitans:dagonzilla` | H | Code | - | - | 500 hp, 30 dmg, arm 7.5, DagonzillaAttack DagonzillaRoar DagonzillaWander | Rejected | Titan. |
| Evolved Dagonzilla | `benstitans:dagonzillaevolved` | H | Code | - | - | 750 hp, 45 dmg, arm 10, DagonzillaEvolvedAttack DagonzillaEvolvedRoar DagonzillaEvolvedWander | Boss | Main boss (tier 5): out of scope. |
| Titan-01 (TEST ENTITY) | `benstitans:titan_01` | H | Code | - | - | 500 hp, 30 dmg, arm 10, Titan01Attack Titan01Roar | Rejected | Titan. |

## better_minoshroomtaur

`better_minoshroomtaur-1.2.0-forge-1.20.1.jar`: 1 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Better Minoshroomtaur | `better_minoshroomtaur:better_minoshroomtaur` | H | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |

## BiomesOPlenty

`BiomesOPlenty-1.20.1-18.0.0.595.jar`: 2 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Boat | `biomesoplenty:boat` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Boat with Chest | `biomesoplenty:chest_boat` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |

## block_factorys_bosses

`block_factorys_bosses-2.1.2-forge-1.20.1.jar`: 41 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Anchor | `block_factorys_bosses:anchor` | H | Full | - | block_factorys_bosses:kraken_ship_back | 20 hp, 5 dmg, arm 6, DoNotAttackOwner OwnerHurtByTarget OwnerHurtTarget | Rejected | No set fits its look or habitat. |
| Big Cage | `block_factorys_bosses:big_cage` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Big Cage With Skelly | `block_factorys_bosses:big_cage_skelly` | N | Registry only | - | block_factorys_bosses:dragon_tower1, block_factorys_bosses:dragon_tower2, block_factorys_b | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Helvar Rift Projectile Deluxe | `block_factorys_bosses:big_rift_projectile` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Blazing Fireball | `block_factorys_bosses:blazing_fire_ball` | H | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Cage | `block_factorys_bosses:cage` | N | Registry only | - | block_factorys_bosses:dragon_tower1, block_factorys_bosses:dragon_tower2, block_factorys_b | - | Not a mob | Projectile, effect, part or vehicle. |
| Cage With Skelly | `block_factorys_bosses:cage_skelly` | N | Registry only | - | block_factorys_bosses:dragon_tower1 | - | Not a mob | Projectile, effect, part or vehicle. |
| Cannonball | `block_factorys_bosses:cannonball` | N | Registry only | - | block_factorys_bosses:kraken_ship_back, block_factorys_bosses:kraken_ship_destroyed_back,  | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Crate Pile | `block_factorys_bosses:crate_pile` | H | Full | - | block_factorys_bosses:kraken_ship_back, block_factorys_bosses:kraken_ship_front | 20 hp, 5 dmg, arm 6, DoNotAttackOwner OwnerHurtByTarget OwnerHurtTarget | Rejected | No set fits its look or habitat. |
| Crossbow Pirate | `block_factorys_bosses:crossbow_pirate` | H | Full | - | - | 15 hp, 9 dmg, arm 2, DoNotAttackOwner OwnerHurtByTarget OwnerHurtTarget RangedCrossbowAttack | Rejected | Kraken's ship. |
| Ashlord Guard | `block_factorys_bosses:dragon_guard_sword` | H | Full | - | - | 20 hp, 7 dmg, arm 8 | Rejected | Infernal Dragon's tower. |
| Fire Arena | `block_factorys_bosses:fire_area` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Flaming Ashlord Shooter | `block_factorys_bosses:flaming_skeleton_guard_fireball` | H | Code | - | - | 20 hp, 4 dmg | Rejected | Infernal Dragon's tower. |
| Flaming Ashlord Guard | `block_factorys_bosses:flaming_skeleton_guard_sword` | H | Full | - | - | 30 hp, 9 dmg, arm 4 | Rejected | Infernal Dragon's tower. |
| Frozen Skeleton | `block_factorys_bosses:frozen_skeleton` | N | Registry only | - | block_factorys_bosses:yeti_arena | - | Not a mob | Projectile, effect, part or vehicle. |
| Ghost Tentacle | `block_factorys_bosses:ghost_tentacle` | H | Code | - | - | 20 hp, 5 dmg, arm 6, DoNotAttackOwner OwnerHurtByTarget OwnerHurtTarget | Rejected | No set fits its look or habitat. |
| Ice Cube | `block_factorys_bosses:glacial_shove` | H | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Ice Spike | `block_factorys_bosses:ice_spike` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Ice Spike Cluster | `block_factorys_bosses:ice_spike_cluster` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Ice Spike Projectile | `block_factorys_bosses:ice_spike_pr` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Ashlord, The Infernal Dragon | `block_factorys_bosses:infernal_dragon` | H | Code | - | - | 250 hp, 14 dmg, arm 15, CircleFlight DirectMoveToTarget GroundFollow, shoots | Boss | Main boss (tier 4): out of scope. |
| Helvar's Weakness | `block_factorys_bosses:knight_mark` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Nerakyss, The Kraken | `block_factorys_bosses:kraken` | H | Code | - | - | 500 hp, 10 dmg, arm 20, State | Boss | Main boss (tier 4): out of scope. |
| Kraken Cannon | `block_factorys_bosses:kraken_cannon` | N | Registry only | - | block_factorys_bosses:kraken_ship_back, block_factorys_bosses:kraken_ship_front | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Kraken Tentacle | `block_factorys_bosses:kraken_tentacle` | H | Code | - | - | 50 hp, 10 dmg, arm 20, KrakenTentacleAttack KrakenTentacleCrate KrakenTentacleRunaway | Rejected | No set fits its look or habitat. |
| Pile Of Bones | `block_factorys_bosses:pile_of_bones` | H | Code | - | block_factorys_bosses:dragon_tower1, block_factorys_bosses:underworld_arena_1 | 10 hp, 3 dmg, shoots | Rejected | No set fits its look or habitat. |
| Pirate Captain | `block_factorys_bosses:pirate_captain` | H | Full | - | - | 40 hp, 10 dmg, arm 6 | Rejected | Kraken's ship. |
| Pirate Rook | `block_factorys_bosses:pirate_rook` | H | Code | - | - | 20 hp, 5 dmg, arm 6, DoNotAttackOwner OwnerHurtByTarget OwnerHurtTarget | Rejected | Kraken's ship. |
| Poison Area | `block_factorys_bosses:poison_area` | H | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Poison Spit | `block_factorys_bosses:poison_spit_pr` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Helvar Rift | `block_factorys_bosses:rift` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Helvar Rift Projectile | `block_factorys_bosses:rift_projectile` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Sand Column | `block_factorys_bosses:sand_column` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Sirok, The Sandworm | `block_factorys_bosses:sandworm` | H | Code | - | block_factorys_bosses:sandworm_nest | 150 hp, 10 dmg, arm 20, State | Boss | Main boss (tier 4): out of scope. |
| Wither Knight | `block_factorys_bosses:soul_knight_wither_skeleton` | H | Full | - | block_factorys_bosses:underworld_arena | 30 hp, 8 dmg, arm 6 | Rejected | Underworld arena; same as above. |
| Soul Shockwave | `block_factorys_bosses:soul_shockwave` | H | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Soul Skeleton | `block_factorys_bosses:soul_skeleton` | H | Full | - | block_factorys_bosses:underworld_arena, block_factorys_bosses:underworld_arena_soul_skelet | 20 hp, 6 dmg, arm 4 | Rejected | Underworld arena. Would suit the Sanctum, but Bygone Nether's catacomb skeletons already fill those roles in the right biome. |
| Sword Wave | `block_factorys_bosses:sword_wave` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Crate | `block_factorys_bosses:thrown_crate` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Helvar, the Underworld Knight | `block_factorys_bosses:underworld_knight` | H | Code | - | block_factorys_bosses:underworld_arena_1 | 250 hp, 15 dmg | Boss | Main boss (tier 4): out of scope. |
| Skor, The Yeti | `block_factorys_bosses:yeti` | H | Code | - | block_factorys_bosses:yeti_arena | 250 hp, 18 dmg, arm 2, YetiChase YetiLookAround, shoots | Boss | Main boss (tier 3): out of scope. |

## bygonenether

`bygonenether-1.3.2-1.20.x.jar`: 8 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Corpor | `bygonenether:corpor` | H | Full | Bygone Nether | catacombs | 60 hp, 4 dmg | Selected: Soul Sanctum (Advanced) | A heavy wither skeleton (60 hp). |
| Piglin Hunter | `bygonenether:piglin_hunter` | H | Full | - | bygonenether:piglin_manor | Shield | Rejected | Piglin Manor. |
| Piglin Prisoner | `bygonenether:piglin_prisoner` | H | Full | - | - | 24 hp, 6 dmg | Rejected | Piglin Manor; neutral. |
| Warped Enderman | `bygonenether:warped_enderman` | H | Full | - | bygonenether:citadel | 55 hp, 8.5 dmg, ResetUniversalAngerTarget | Rejected | Citadel (Warped Forest). |
| Wex | `bygonenether:wex` | H | Full | Bygone Nether | catacombs (soul sand valley), with Wraithers | 14 hp, 4 dmg | Selected: Soul Sanctum (Normal) | A pale blue soul vex: the Catacombs' swarm. |
| Wither Skeleton Horse | `bygonenether:wither_skeleton_horse` | N | Full | - | - | 35 hp | Passive | Passive, neutral or tameable; no combat case. |
| Wither Skeleton Knight | `bygonenether:wither_skeleton_knight` | H | Full | Bygone Nether | catacombs | 60 hp, arm 2, Shield | Selected: Soul Sanctum (Elite) | 60 hp with a shield it can lose (disable it with an axe). |
| Wraither | `bygonenether:wraither` | H | Code | Bygone Nether | catacombs (soul sand valley) | 25 hp | Selected: Soul Sanctum (Normal) | A ragged wither skeleton that releases a Wex when it dies. |

## crypticfoes

`crypticfoes-1.0.4.jar`: 6 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Brancher | `crypticfoes:brancher` | H | Full | - | - | 30 hp, LookAtTarget MoveToTarget | Rejected | A walking stump that explodes; considered for Stone Labyrinth, thin. |
| Camera Shake | `crypticfoes:camera_shake` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Howler | `crypticfoes:howler` | H | Full | #is_overworld w30 | - | 40 hp, 10 dmg, arm 10, HowlerPunch HowlerRoar LookAtTarget MoveToTarget | Rejected | A brown bat-eared beast that screams blocks apart (howler_scream destroys blocks). |
| Howler Scream | `crypticfoes:howler_scream` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Petrified | `crypticfoes:petrified` | H | Full | Cryptic Foes (no biome spawn: placed) | none found | 20 hp, AvoidEntity LookAtTarget MoveToTarget PetrifiedShootStone | Selected: Asterion (Advanced) | A tan, clay-coloured skeleton hung from a stone that throws rocks and keeps away (PetrifiedShootStoneGoal, AvoidEntity): the right clay palette and a real ranged pattern. |
| Petrified Stone | `crypticfoes:petrified_stone` | H | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |

## cultofazazel

`cultofazazelforge-1.1.4.12.jar`: 22 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| The Divine Chariot Azazel | `netherman:azazel` | H | Code | - | - | 800 hp, AzazelMove, shoots | Boss | Main boss (tier 4): out of scope. |
| ꖎᒷᔑ⊣ᒷ | `netherman:azazel_earthquake` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| The True Azazel | `netherman:azazel_human` | H | Code | - | netherman:maze_lpart2 | 1000 hp, AzazelHumanLongRange AzazelHumanMelee AzazelHumanMidRange AzazelHumanMovement AzazelHumanPhase2 | Boss | Main boss (tier 5): out of scope. |
| ꖎᒷᔑ⊣ᒷ | `netherman:azazel_spike` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| ꖎᒷᔑ⊣ᒷ | `netherman:azazel_spike_projectile` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| ꖎᒷᔑ⊣ᒷ | `netherman:azazel_splash` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Believer | `netherman:believer` | N | Code | - | netherman:mansion_boss, netherman:mansion_cave, netherman:mansion_city5, netherman:mansion | 20 hp | Passive | Passive, neutral or tameable; no combat case. |
| Preacher | `netherman:believer_villager` | N | Code | - | netherman:believer_house | 20 hp | Passive | Passive, neutral or tameable; no combat case. |
| Bellemoth | `netherman:bell_guardian` | H | Full | - | - | 200 hp, 20 dmg [miniboss tag] | Rejected | Groid miniboss; its theme matches no Delve set. |
| Blacksmith | `netherman:blacksmith` | N | Code | - | - | 20 hp | Passive | Passive, neutral or tameable; no combat case. |
| Doctor | `netherman:doctor` | N | Code | - | - | 20 hp | Passive | Passive, neutral or tameable; no combat case. |
| Ghastly | `netherman:ghastly` | N | Code | - | netherman:gast_chamber | 8 hp, FollowOwner GhastlyBuildNest GhastlyEnterHive GhastlyPollinate WaterAvoidingRandomFlying | Passive | Passive, neutral or tameable; no combat case. |
| Gilded Golem | `netherman:gilded_golem` | H | Code | - | netherman:mansion_city2, netherman:mansion_city6, netherman:mansion_citymid | 100 hp, 15 dmg, MoveTowardsTarget | Rejected | A gold iron-golem from Azazel's city. A candidate for Dwemer by colour; model not seen and it belongs to the cult's story. |
| Gehinnom Guard | `netherman:guardian` | H | Full | - | - | 100 hp, GuardianBehavior | Rejected | Azazel's cult. |
| Laser beam | `netherman:laser` | N | Registry only | - | - | 100 hp | Not a mob | Projectile, effect, part or vehicle. |
| Manipulator | `netherman:manipulator` | H | Full | - | - | 60 hp, ManipulatorAttack ManipulatorConvert | Rejected | Azazel's cult. |
| Prisoner Piglin | `netherman:piglin_prisoner` | N | Code | - | - | 20 hp | Passive | Passive, neutral or tameable; no combat case. |
| Beller | `netherman:statue_bossunit` | H | Full | - | - | 15 hp | Rejected | No set fits its look or habitat. |
| Statue | `netherman:statue_entity` | H | Full | - | - | 50 hp, 10 dmg, StatueAttack | Rejected | Azazel's cult. |
| Trader | `netherman:trader` | N | Code | - | - | 20 hp | Passive | Passive, neutral or tameable; no combat case. |
| Prisoner Villager | `netherman:villager_prisoner` | N | Code | - | - | 20 hp | Passive | Passive, neutral or tameable; no combat case. |
| Welcomer | `netherman:welcomer` | H | Full | - | - | 15 hp | Rejected | Azazel's cult. |

## deep_aether

`deep_aether-1.20.1-1.0.2.jar`: 4 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Aerglow Fish | `deep_aether:aerglow_fish` | N | Code | - | deep_aether:lake_oasis | - | Passive | Passive, neutral or tameable; no combat case. |
| Boat With Chest | `deep_aether:chest_boat` | N | Registry only | - | - | SkyrootBoatBehavior | Not a mob | Projectile, effect, part or vehicle. |
| Quail | `deep_aether:quail` | N | Code | #deep_aether:can_quail_spawn w15 | - | 6 hp, RandomSitting | Passive | Passive, neutral or tameable; no combat case. |
| Venomite | `deep_aether:venomite` | H | Code | deep_aether:yagroot_swamp w13 | - | 10 hp, 2 dmg, FollowPlayer ResetUniversalAngerTarget VenomiteAttack VenomiteBecomeAngryTarget VenomiteHurtByOt | Rejected | Aether dimension mob. |

## dummmmmmy

`dummmmmmy-1.20-1.8.17b.jar`: 1 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Target Dummy | `dummmmmmy:target_dummy` | N | Registry only | - | - | 40 hp, shoots | Not a mob | Projectile, effect, part or vehicle. |

## Dungeon Now Loading

`Dungeon Now Loading-forge-1.20.1-2.2.jar`: 19 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Ballista Arrow | `dungeonnowloading:ballista_arrow` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Ballista Golem | `dungeonnowloading:ballista_golem` | H | Code | Dungeon Now Loading | labyrinth (sleeps) | 100 hp, 19 dmg, arm 15, BallistaGolemArrowAttack BallistaGolemMeleeAttack BallistaGolemReload SlumberingEntity | Selected: Stone Labyrinth (Elite) | 100 hp, 19 dmg: explosive bolts, a reload window and a melee swat. |
| Borus Arrow | `dungeonnowloading:borus_arrow` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Broken Garhold | `dungeonnowloading:broken_garhold` | H | Full | - | dungeonnowloading:labyrinth | 35 hp, arm 10 | Rejected | The Garhold's second form, not a spawn of its own. |
| Chaos Spawner | `dungeonnowloading:chaos_spawner` | H | Code | - | dungeonnowloading:labyrinth | 300 hp, 20 dmg, BossTargetSelector ChaosSpawnerLookAtTarget ChaosSpawnerPush ChaosSpawnerRandomLookAround Chao | Boss | Main boss (tier 3): out of scope. |
| Copper Creep | `dungeonnowloading:copper_creep` | H | Full | Dungeon Now Loading | none found in its structures | 10 hp, CopperCreepInWater CopperCreepSitting CustomMeleeAttack, shoots | Selected: Copper Works (Normal) | A creeper of copper that sits, hates water and calls lightning: the only mob in the pack literally made of copper. |
| Fairkeeper Boros | `dungeonnowloading:fairkeeper_boros` | H | Code | - | - | 500 hp, 20 dmg, BossTargetSelector FairkeeperBorosAwaken FairkeeperBorosCircleAndShootArrow ShootingPattern Fa | Boss | Main boss (tier 4): out of scope. |
| Fairkeeper Ouros | `dungeonnowloading:fairkeeper_ouros` | H | Code | - | - | 500 hp, 20 dmg, BossTargetSelector FairkeeperOurosAwaken FairkeeperOurosCircleAround FairkeeperOurosDropScuttl | Boss | Main boss (tier 4): out of scope. |
| Serpent Caller | `dungeonnowloading:fairkeeper_serpent_caller` | N | Registry only | - | dungeonnowloading:temple_of_duality | BossTargetSelector | Not a mob | Projectile, effect, part or vehicle. |
| Garhold | `dungeonnowloading:garhold` | H | Full | Dungeon Now Loading | labyrinth (chained to the ceiling) | 35 hp, 9 dmg, arm 15, GarholdDiveCapture GarholdHoverAboveTarget GarholdReturnToChain GarholdSideCapture Garho | Selected: Stone Labyrinth (Elite) | A stone gargoyle that hovers, dives, seizes you and carries you (GarholdDiveCapture); breaks into a Broken Garhold. |
| Hollow | `dungeonnowloading:hollow` | H | Full | Dungeon Now Loading | dungeonnowloading:labyrinth | 10 hp, 8 dmg, HollowBreakLight HollowChargeAttack HollowRandomMove, shoots | Selected: Stone Labyrinth (Normal) | The Labyrinth's shade: a pair of eyes that breaks torches and charges (HollowBreakLight, HollowChargeAttack). |
| Repulsor | `dungeonnowloading:repulsor` | N | Full | - | - | 1 hp, shoots | Passive | A trap device (1 hp), not a foe. |
| Scuttle | `dungeonnowloading:scuttle` | H | Full | Dungeon Now Loading | labyrinth (sleeps until you come near) | 50 hp, 15 dmg, arm 20, AllRangeMeleeAttack MoveTowardsRestriction ScuttleFlameThrowerAttack SlumberingEntityLo | Selected: Stone Labyrinth (Advanced) | A stone crab-statue (50 hp, armour 20) that wakes and sweeps a flamethrower. |
| Sealed Chaos | `dungeonnowloading:sealed_chaos` | H | Full | Dungeon Now Loading | labyrinth | 50 hp, 8 dmg, SealedChaosAttack | Selected: Stone Labyrinth (Advanced) | A caged thing that cannot move and throws chaos bolts; breaking it frees a Whimper. |
| Seeping Soul | `dungeonnowloading:seeping_soul` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Spawner Carrier | `dungeonnowloading:spawner_carrier` | H | Code | Dungeon Now Loading | dungeonnowloading:labyrinth (spawn override) | 100 hp, 15 dmg, SpawnerCarrierApproachAndSmash SpawnerCarrierHurtByTarget | Selected: Stone Labyrinth (Elite) | Walks with a live spawner on its back (100 hp), smashes, and the spawner keeps working. |
| Vertex Domain | `dungeonnowloading:vertex_domain_projectile` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Vertex Orb | `dungeonnowloading:vertex_orb_projectile` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Whimper | `dungeonnowloading:whimper` | H | Full | Dungeon Now Loading | labyrinth (set free from Sealed Chaos) | 10 hp, 4 dmg, WhimperChargeAttack WhimperRandomMove | Selected: Stone Labyrinth (Normal) | A small flying charger (WhimperChargeAttack). |

## eeeabsmobs

`eeeabsmobs-1.20.1-0.98.1.jar`: 40 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Alien Portal | `eeeabsmobs:alien_portal` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Annihilator Missile | `eeeabsmobs:annihilator_missile` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Blood Ball | `eeeabsmobs:blood_ball` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Camera Shake | `eeeabsmobs:camera_shake` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Corpse | `eeeabsmobs:corpse` | H | Full | - | - | 30 hp, 5 dmg, CopyOwnerTarget ModLookAt ReFindOwner RedirectOwnerHatred WhenOwnerDead | Rejected | The Corpse Warlock's minion: follows an owner. |
| Corpse Minion | `eeeabsmobs:corpse_to_player` | H | Code | - | - | 30 hp, 6 dmg, CopyOwnerTarget ModLookAt PlayerHatredRedirection ReFindOwner ReFindPlayer | Rejected | A player's summon. |
| Corpse Villager | `eeeabsmobs:corpse_villager` | H | Full | - | - | 30 hp, 5 dmg, CopyOwnerTarget ModLookAt ReFindOwner RedirectOwnerHatred WhenOwnerDead | Rejected | The Corpse Warlock's minion. |
| Corpse Warlock | `eeeabsmobs:corpse_warlock` | H | Code | - | - | 150 hp, 5 dmg, WarlockReinforce WarlockRobust WarlockSummon WarlockTearApart WarlockTeleport | Boss | Main boss (tier 3): out of scope. |
| Crimson Crack | `eeeabsmobs:crimson_crack` | N | Registry only | - | - | EnumAttractorBehavior | Not a mob | Projectile, effect, part or vehicle. |
| Crimson Ray | `eeeabsmobs:crimson_ray` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Crimson Ray | `eeeabsmobs:crimson_ray_pre` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Electromagnetic | `eeeabsmobs:electromagnetic` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Explode | `eeeabsmobs:explode` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Eye Of Structure | `eeeabsmobs:eye_of_structure` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Falling Block | `eeeabsmobs:falling_block` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Guardian Blade | `eeeabsmobs:guardian_blade` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Guardian Laser | `eeeabsmobs:guardian_laser` | N | Registry only | - | - | EnumAttractorBehavior | Not a mob | Projectile, effect, part or vehicle. |
| The Immortal | `eeeabsmobs:immortal` | H | Code | - | - | 400 hp, 12 dmg, arm 10, ImmortalBlock ImmortalCombo ImmortalMagic ImmortalPounce ImmortalShakeGround, shoots | Boss | Main boss (tier 5): out of scope. |
| Immortal Skeleton(Archer) | `eeeabsmobs:immortal_archer` | H | Code | EEEAB: only as the Immortal host | the Immortal's structure | CopyOwnerTarget ModLookAt EnumRingBehavior, shoots | Selected: Asterion (Normal) | The same legion's archer: the ranged line, in the same bones. |
| Immortal Executioner | `eeeabsmobs:immortal_executioner` | H | Full | EEEAB: only as the Immortal host | the Immortal's structure | 120 hp, 8 dmg, arm 6, ExecutionerCull ExecutionerSharpImpact ModLookAt, shoots | Selected: Asterion (Elite) | 120 hp with two named attacks (ExecutionerCull, ExecutionerSharpImpact). Used as itself here, not as a re-skin. |
| Immortal Golem | `eeeabsmobs:immortal_golem` | H | Full | - | - | 12 hp, 2.5 dmg, CopyOwnerTarget ReFindOwner WhenOwnerDead | Rejected | A summoned pile of bones (12 hp) that only copies its owner's target. |
| Immortal Skeleton(Knight) | `eeeabsmobs:immortal_knight` | H | Code | EEEAB: only as the Immortal host | the Immortal's structure | CopyOwnerTarget ModLookAt, shoots | Selected: Asterion (Advanced) | The legion's armoured line-holder. |
| Immortal Laser | `eeeabsmobs:immortal_laser` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Immortal Skeleton(Mage) | `eeeabsmobs:immortal_mage` | H | Code | - | - | CopyOwnerTarget ModLookAt, shoots | Rejected | Good caster, but Asterion already has the Shaman and the Petrified; a third ranged skeleton adds nothing. |
| Immortal Rune Circle | `eeeabsmobs:immortal_magic_circle` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Immortal Shaman | `eeeabsmobs:immortal_shaman` | H | Full | EEEAB: only as the Immortal host | the Immortal's structure | 80 hp, 8 dmg, arm 2, ShamanAnimationCommon ShamanAvoid ShamanBombing ShamanSummon ShamanWololo, shoots | Selected: Asterion (Elite) | 80 hp: summons, bombs, turns your allies (ShamanSummon, ShamanBombing, ShamanWololo) and keeps its distance. An elite by behaviour, not by health. |
| Immortal Shuriken | `eeeabsmobs:immortal_shuriken` | N | Registry only | - | - | EnumDustBehavior, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Immortal Skeleton | `eeeabsmobs:immortal_skeleton` | H | Code | EEEAB: only as the Immortal host | the Immortal's structure | CopyOwnerTarget ModLookAt, shoots | Selected: Asterion (Normal) | Grey bone legionaries with their own weapons and animations: Asterion's skeleton rank and file. |
| Immortal Skeleton(Warrior) | `eeeabsmobs:immortal_warrior` | H | Code | - | - | CopyOwnerTarget ModLookAt, shoots | Rejected | Same role as the Immortal Skeleton. |
| Nameless Guardian | `eeeabsmobs:nameless_guardian` | H | Code | - | - | 350 hp, 15 dmg, arm 10, RelicronRandomStroll GuardianAI GuardianCombo1 GuardianCombo2 GuardianLeap, shoots | Boss | Main boss (tier 4): out of scope. |
| Poison Arrow | `eeeabsmobs:poison_arrow` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Pulsed Grenade | `eeeabsmobs:pulsed_grenade` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Realmwarden | `eeeabsmobs:realm_warden` | H | Code | - | - | 400 hp, 15 dmg, arm 15, RelicronRandomStroll RWBackstep RWElbowStrike RWHeavySwing RWJumpSmash, shoots | Boss | Main boss (tier 4): out of scope. |
| Relic Annihilator | `eeeabsmobs:relic_annihilator` | H | Code | - | - | 300 hp, 12 dmg, arm 10, RelicronRandomStroll KeepDistance RACycloneAttack RALeapAttack RAMeleeAttack, shoots | Boss | Main boss (tier 3): out of scope. |
| Relic Earthshaker | `eeeabsmobs:relic_earthshaker` | H | Full | EEEAB: Guling relic ruins | EEEAB ruins | 150 hp, 9 dmg, arm 15, RelicronRandomStroll EnumDustBehavior EnumRingBehavior, shoots [miniboss tag] | Selected: Magnetic Caves (Miniboss) | Groid miniboss tag. 150 hp, armour 15, ground-shaking dust rings. |
| Relic Observer | `eeeabsmobs:relic_observer` | H | Full | EEEAB: Guling relic ruins | EEEAB ruins | 50 hp, 6 dmg, arm 10, RelicronRandomStroll ModLookAt, shoots | Selected: Magnetic Caves (Advanced) | A black, cyan-lit machine eye that calls lightning (50 hp, armour 10). |
| Relic Ripper | `eeeabsmobs:relic_ripper` | H | Full | EEEAB: Guling relic ruins | EEEAB ruins | 75 hp, 9 dmg, arm 8, RelicronRandomStroll RRCuttingAttack EnumDustBehavior EnumRingBehavior, shoots | Selected: Magnetic Caves (Elite) | 75 hp machine with a sawing combo (RRCuttingAttack) and lightning. |
| Shaman Bomb | `eeeabsmobs:shaman_bomb` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Surge | `eeeabsmobs:surge` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Tester | `eeeabsmobs:tester` | N | Code | - | - | 20 hp, ModLookAt | Passive | Passive, neutral or tameable; no combat case. |

## endermanoverhaul

`endermanoverhaul-forge-1.20.1-1.0.4.jar`: 32 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Ancient Pearl | `endermanoverhaul:ancient_pearl` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Axolotl Pet Enderman | `endermanoverhaul:axolotl_pet_enderman` | H | Code | - | - | 30 hp, 8 dmg, EndermanLeaveBlock EndermanLookForPlayer EndermanTakeBlock EndermanFollowOwner EndermanHurtByTar | Rejected | A biome enderman: a skin, no new attack. |
| Badlands Enderman | `endermanoverhaul:badlands_enderman` | H | Code | #endermanoverhaul:badlands_spawns w10 | - | 40 hp, 8 dmg, EndermanLeaveBlock EndermanLookForPlayer EndermanTakeBlock ResetUniversalAngerTarget | Rejected | A biome enderman: a skin, no new attack. |
| Bubble Pearl | `endermanoverhaul:bubble_pearl` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Cave Enderman | `endermanoverhaul:cave_enderman` | H | Code | #endermanoverhaul:cave_spawns w2 | - | 40 hp, 6 dmg, EndermanLeaveBlock EndermanLookForPlayer EndermanTakeBlock FleeSun ResetUniversalAngerTarget | Rejected | An enderman with no new attack. |
| Coral Enderman | `endermanoverhaul:coral_enderman` | H | Code | #endermanoverhaul:coral_spawns w5 | - | 30 hp, 6 dmg, EndermanLeaveBlock EndermanLookForPlayer EndermanTakeBlock CoralEndermanSwim ResetUniversalAnger | Rejected | A biome enderman: a skin, no new attack. |
| Corrupted Pearl | `endermanoverhaul:corrupted_pearl` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Crimson Forest Enderman | `endermanoverhaul:crimson_forest_enderman` | H | Code | #endermanoverhaul:crimson_forest_spawns w2 | - | 30 hp, 8 dmg, EndermanLeaveBlock EndermanLookForPlayer EndermanTakeBlock ResetUniversalAngerTarget | Rejected | A biome enderman: a skin, no new attack. |
| Crimson Pearl | `endermanoverhaul:crimson_pearl` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Dark Oak Enderman | `endermanoverhaul:dark_oak_enderman` | H | Code | #endermanoverhaul:dark_oak_spawns w10 | - | 50 hp, 8 dmg, EndermanLeaveBlock EndermanLookForPlayer EndermanTakeBlock ResetUniversalAngerTarget | Rejected | A biome enderman: a skin, no new attack. |
| Desert Enderman | `endermanoverhaul:desert_enderman` | H | Code | #endermanoverhaul:desert_spawns w10 | - | 40 hp, 6 dmg, EndermanLeaveBlock EndermanLookForPlayer EndermanTakeBlock ResetUniversalAngerTarget | Rejected | An enderman with no new attack. |
| End Enderman | `endermanoverhaul:end_enderman` | H | Code | #endermanoverhaul:end_spawns w2 | - | 40 hp, 10 dmg, EndermanLeaveBlock EndermanLookForPlayer EndermanTakeBlock ResetUniversalAngerTarget | Rejected | A biome enderman: a skin, no new attack. |
| End Islands Enderman | `endermanoverhaul:end_islands_enderman` | H | Code | #endermanoverhaul:end_islands_spawns w1 | - | 80 hp, 10 dmg, EndermanLeaveBlock EndermanLookForPlayer EndermanTakeBlock EndIslandsEndermanSummonProjectile R | Rejected | A biome enderman: a skin, no new attack. |
| Ender Bullet | `endermanoverhaul:ender_bullet` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Flower Fields Enderman | `endermanoverhaul:flower_fields_enderman` | H | Code | #endermanoverhaul:flower_fields_spawns w5 | - | 20 hp, 1 dmg, EndermanLeaveBlock EndermanLookForPlayer EndermanTakeBlock ResetUniversalAngerTarget | Rejected | A biome enderman: a skin, no new attack. |
| Hammerhead Pet Enderman | `endermanoverhaul:hammerhead_pet_enderman` | H | Code | - | - | 50 hp, 6 dmg, EndermanLeaveBlock EndermanLookForPlayer EndermanTakeBlock EndermanFollowOwner EndermanHurtByTar | Rejected | A biome enderman: a skin, no new attack. |
| Ice Spikes Enderman | `endermanoverhaul:ice_spikes_enderman` | H | Code | #endermanoverhaul:ice_spikes_spawns w10 | - | 60 hp, 8 dmg, EndermanLeaveBlock EndermanLookForPlayer EndermanTakeBlock ResetUniversalAngerTarget | Rejected | The Icy Enderman (Special Mobs) has the mechanic; this one is a skin. |
| Icy Pearl | `endermanoverhaul:icy_pearl` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Mushroom Fields Enderman | `endermanoverhaul:mushroom_fields_enderman` | H | Code | #endermanoverhaul:mushroom_fields_spawns w1 | - | 40 hp, 1 dmg, EndermanLeaveBlock EndermanLookForPlayer EndermanTakeBlock ResetUniversalAngerTarget | Rejected | A biome enderman: a skin, no new attack. |
| Nether Wastes Enderman | `endermanoverhaul:nether_wastes_enderman` | H | Code | #endermanoverhaul:nether_wastes_spawns w1 | - | 40 hp, 7 dmg, EndermanLeaveBlock EndermanLookForPlayer EndermanTakeBlock ResetUniversalAngerTarget | Rejected | A biome enderman: a skin, no new attack. |
| Pet Enderman | `endermanoverhaul:pet_enderman` | H | Code | - | - | 40 hp, 7 dmg, EndermanLeaveBlock EndermanLookForPlayer EndermanTakeBlock EndermanFollowOwner EndermanHurtByTar | Rejected | A biome enderman: a skin, no new attack. |
| Savanna Enderman | `endermanoverhaul:savanna_enderman` | H | Code | #endermanoverhaul:savanna_spawns w10 | - | 40 hp, 7 dmg, EndermanLeaveBlock EndermanLookForPlayer EndermanTakeBlock ResetUniversalAngerTarget | Rejected | A biome enderman: a skin, no new attack. |
| Scarab | `endermanoverhaul:scarab` | H | Code | - | - | 4 hp, 2 dmg, ClimbOnTopOfPowderSnow | Rejected | 4 hp; spawned by an enderman. |
| Snowy Enderman | `endermanoverhaul:snowy_enderman` | H | Code | #endermanoverhaul:snowy_spawns w10 | - | 35 hp, 6 dmg, EndermanLeaveBlock EndermanLookForPlayer EndermanTakeBlock ResetUniversalAngerTarget | Rejected | A biome enderman: a skin, no new attack. |
| Soul Pearl | `endermanoverhaul:soul_pearl` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Soulsand Valley Enderman | `endermanoverhaul:soulsand_valley_enderman` | H | Full | #endermanoverhaul:soulsand_valley_spawns (w2) | none | 30 hp, 10 dmg, EndermanLeaveBlock EndermanLookForPlayer EndermanTakeBlock ResetUniversalAngerTarget | Selected: Soul Sanctum (Advanced) | A fast, skeletal enderman wrapped in soul fire (30 hp, 10 dmg, speed 0.35). |
| Spirit | `endermanoverhaul:spirit` | H | Code | - | - | 2 hp, 2 dmg, WaterAvoidingRandomFlying | Rejected | A biome enderman: a skin, no new attack. |
| Summoner Pearl | `endermanoverhaul:summoner_pearl` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Swamp Enderman | `endermanoverhaul:swamp_enderman` | H | Code | #endermanoverhaul:swamp_spawns w10 | - | 50 hp, 7 dmg, EndermanLeaveBlock EndermanLookForPlayer EndermanTakeBlock ResetUniversalAngerTarget | Rejected | A biome enderman: a skin, no new attack. |
| Warped Forest Enderman | `endermanoverhaul:warped_forest_enderman` | H | Code | #endermanoverhaul:warped_forest_spawns w1 | - | 50 hp, 6 dmg, EndermanLeaveBlock EndermanLookForPlayer EndermanTakeBlock ResetUniversalAngerTarget | Rejected | A biome enderman: a skin, no new attack. |
| Warped Pearl | `endermanoverhaul:warped_pearl` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Windswept Hills Enderman | `endermanoverhaul:windswept_hills_enderman` | H | Code | #endermanoverhaul:windswept_hills_spawns w10 | - | 50 hp, 8 dmg, EndermanLeaveBlock EndermanLookForPlayer EndermanTakeBlock ResetUniversalAngerTarget | Rejected | A biome enderman: a skin, no new attack. |

## EnemyExpansion

`EnemyExpansion-1.20.1-2.1.0.jar`: 22 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Botfly | `enemyexpansion:botfly` | H | Code | - | - | 4 hp, 3 dmg | Rejected | Surface monster; no set fits. |
| Drone | `enemyexpansion:drone` | H | Code | - | - | 16 hp, 3 dmg, arm 2 | Rejected | Surface monster; no set fits. |
| Equestrian | `enemyexpansion:equestrian` | H | Full | is_plains w10 | - | 32 hp, 5 dmg | Rejected | Surface monster; no set fits. |
| Flutteryfly | `enemyexpansion:flutterfly` | H | Full | is_flutterfly w5 | - | 50 hp, 3 dmg | Rejected | Surface monster; no set fits. |
| Goblin Thief | `enemyexpansion:goblin` | H | Full | is_goblin w65 | - | 20 hp, 5 dmg, arm 5, AvoidEntity | Rejected | A thief. |
| Goblin Fear | `enemyexpansion:goblin_fear` | H | Registry only | - | - | 1 hp | Not a mob | Projectile, effect, part or vehicle. |
| Huntsman | `enemyexpansion:huntsman` | H | Full | is_general w50 | - | 36 hp, 4 dmg, arm 8 | Rejected | A skeleton in hunting leathers: surface hunter. |
| Ladybug | `enemyexpansion:ladybug` | H | Full | is_lush w80 | - | 28 hp, 6 dmg, arm 12, LeapAtTarget | Rejected | Lush surface. |
| Meature | `enemyexpansion:meature` | H | Full | is_generalnotemp w30 | - | 20 hp, 3 dmg, FollowOwner LeapAtTarget OwnerHurtByTarget OwnerHurtTarget | Rejected | Surface monster; no set fits. |
| Scorpion | `enemyexpansion:scorpion` | H | Full | hot overworld biomes (w100) | none | 24 hp, 5 dmg, arm 4, LeapAtTarget | Selected: Cursed Tomb (Normal) | A brown, plated scorpion with a leap and a venomous tail: the brief's scorpion. |
| Silverqueen | `enemyexpansion:silverqueen` | H | Full | - | - | 30 hp, 8 dmg | Rejected | Surface monster; no set fits. |
| Dethroned Silverqueen | `enemyexpansion:silverqueenbodiless` | H | Full | - | - | 20 hp, 4 dmg, AvoidEntity | Rejected | Surface monster; no set fits. |
| Slugger | `enemyexpansion:slugger` | H | Full | is_generalnotemp w100 | - | 32 hp, 8 dmg, arm 4 | Rejected | A slow heavy zombie. |
| Sprinter | `enemyexpansion:sprinter` | H | Full | is_generalnotemp w100 | - | 10 hp, 4 dmg | Rejected | A 10 hp fast zombie; considered for Toxic, adds only speed. |
| Starved | `enemyexpansion:starved` | H | Full | is_hot/overworld w100 | - | 16 hp, 5 dmg, shoots | Rejected | Hot-biome bone snake; small and unclear in play. |
| Tarantula | `enemyexpansion:tarantula` | H | Full | is_dripstone w100 | - | 24 hp, 6 dmg, arm 2, LeapAtTarget | Rejected | Dripstone caves; the scorpion's cousin: no set needs a second spider. |
| Troll | `enemyexpansion:troll` | H | Full | is_general w30 | - | 80 hp, 10 dmg, arm 20 | Rejected | Surface troll that turns to stone. |
| Enraged Troll | `enemyexpansion:trollenraged` | H | Full | - | - | 80 hp, 20 dmg | Rejected | Surface monster; no set fits. |
| Vampire Biter | `enemyexpansion:vampbiter` | H | Full | - | - | 4 hp, 3 dmg | Rejected | Surface monster; no set fits. |
| Vampire in Flight | `enemyexpansion:vampflyer` | H | Full | is_general w40 | - | 30 hp, 6 dmg, AvoidEntity | Rejected | Surface monster; no set fits. |
| Vampire | `enemyexpansion:vampire` | H | Full | is_general w40 | - | 30 hp, 6 dmg, AvoidEntity | Rejected | Surface night mob. |
| Wasp | `enemyexpansion:wasp` | H | Full | is_dense w100 | - | 16 hp, 3 dmg, arm 2 | Rejected | Surface. |

## exoticbirds

`exoticbirds-1.20.1-1.0.1.jar`: 40 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Bird Egg | `exoticbirds:bird_egg` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Blue Jay | `exoticbirds:bluejay` | N | Code | is_forest_bird_spawn w12 | - | 5 hp, BirdAvoidEntity BirdBreed BirdTempt LayEggInNest WaterAvoidingRandomFlying | Passive | Passive, neutral or tameable; no combat case. |
| Booby | `exoticbirds:booby` | N | Code | #is_beach w6 | - | 10 hp, BirdBreed LayEggInNest | Passive | Passive, neutral or tameable; no combat case. |
| Budgerigar | `exoticbirds:budgerigar` | N | Code | is_dry_tropic_bird_spawn w10 | - | 5 hp, BirdAvoidEntity BirdBreed BirdTempt LayEggInNest WaterAvoidingRandomFlying | Passive | Passive, neutral or tameable; no combat case. |
| Cardinal | `exoticbirds:cardinal` | N | Code | is_forest_bird_spawn w12 | - | 5 hp, BirdAvoidEntity BirdBreed BirdTempt LayEggInNest WaterAvoidingRandomFlying | Passive | Passive, neutral or tameable; no combat case. |
| Cassowary | `exoticbirds:cassowary` | H | Code | is_cassowary_spawn w5 | - | 20 hp, 4 dmg, BirdBreed CassowaryAttackPlayers CassowaryHurtByTarget CassowaryMeleeAttack CassowaryPanic | Rejected | No set fits its look or habitat. |
| Cloud Phoenix | `exoticbirds:cloud_phoenix` | N | Code | - | - | 50 hp | Passive | Passive, neutral or tameable; no combat case. |
| Cockatoo | `exoticbirds:cockatoo` | N | Code | is_dry_tropic_bird_spawn w8 | - | 12 hp, BirdAvoidEntity BirdBreed BirdTempt LayEggInNest WaterAvoidingRandomFlying | Passive | Passive, neutral or tameable; no combat case. |
| Crane | `exoticbirds:crane` | N | Code | is_desert_bird_spawn w6 | - | 14 hp, BirdBreed LayEggInNest | Passive | Passive, neutral or tameable; no combat case. |
| Desert Phoenix | `exoticbirds:desert_phoenix` | N | Code | - | - | 50 hp | Passive | Passive, neutral or tameable; no combat case. |
| Duck | `exoticbirds:duck` | N | Code | is_water_bird_spawn w10 | - | 8 hp, BirdAvoidEntity BirdBreed BirdTempt LayEggInNest | Passive | Passive, neutral or tameable; no combat case. |
| Ender Phoenix | `exoticbirds:ender_phoenix` | N | Code | - | - | 50 hp | Passive | Passive, neutral or tameable; no combat case. |
| Flame Phoenix | `exoticbirds:fire_phoenix` | N | Code | - | - | 50 hp | Passive | Passive, neutral or tameable; no combat case. |
| Flamingo | `exoticbirds:flamingo` | N | Code | is_water_bird_spawn w8 | - | 10 hp, BirdBreed LayEggInNest | Passive | Passive, neutral or tameable; no combat case. |
| Gouldian Finch | `exoticbirds:gouldianfinch` | N | Code | is_dry_tropic_bird_spawn w5 | - | 4 hp, BirdAvoidEntity BirdBreed BirdTempt LayEggInNest WaterAvoidingRandomFlying | Passive | Passive, neutral or tameable; no combat case. |
| Gull | `exoticbirds:gull` | N | Code | is_water_bird_spawn w12 | - | 6 hp, BirdBreed LayEggInNest WaterAvoidingRandomFlying | Passive | Passive, neutral or tameable; no combat case. |
| Heron | `exoticbirds:heron` | N | Code | is_water_bird_spawn w6 | - | 14 hp, 2 dmg, BirdBreed LayEggInNest LeapAtTarget NonTameRandomTarget OcelotAttack | Passive | Passive, neutral or tameable; no combat case. |
| Hummingbird | `exoticbirds:hummingbird` | N | Code | is_hummingbird_spawn w20 | - | 2 hp, FeedOnFeeder Wander MoveToBlock | Passive | Passive, neutral or tameable; no combat case. |
| Kingfisher | `exoticbirds:kingfisher` | N | Code | #is_river w6 | - | 5 hp, BirdBreed LayEggInNest WaterAvoidingRandomFlying WaterScavenge | Passive | Passive, neutral or tameable; no combat case. |
| Kiwi | `exoticbirds:kiwi` | N | Code | is_tropic_bird_spawn w8 | - | 6 hp, BirdBreed LayEggInNest | Passive | Passive, neutral or tameable; no combat case. |
| Kookaburra | `exoticbirds:kookaburra` | N | Code | #is_savanna w6 | - | 5 hp, BirdBreed LayEggInNest WaterAvoidingRandomFlying | Passive | Passive, neutral or tameable; no combat case. |
| Lyrebird | `exoticbirds:lyrebird` | N | Code | is_tropic_bird_spawn w8 | - | 8 hp, BirdBreed LayEggInNest | Passive | Passive, neutral or tameable; no combat case. |
| Macaw | `exoticbirds:macaw` | N | Code | #is_jungle w6 | - | 12 hp, BirdBreed LayEggInNest WaterAvoidingRandomFlying | Passive | Passive, neutral or tameable; no combat case. |
| Magpie | `exoticbirds:magpie` | N | Code | is_forest_bird_spawn w12 | - | 8 hp, BirdBreed LayEggInNest Scavenge WaterAvoidingRandomFlying | Passive | Passive, neutral or tameable; no combat case. |
| Nether Phoenix | `exoticbirds:nether_phoenix` | N | Code | - | - | 50 hp | Passive | Passive, neutral or tameable; no combat case. |
| Ostrich | `exoticbirds:ostrich` | N | Code | is_desert_bird_spawn w5 | - | 18 hp, BirdBreed LayEggInNest TameOstrich | Passive | Passive, neutral or tameable; no combat case. |
| Owl | `exoticbirds:owl` | N | Code | is_forest_bird_spawn w6 | - | 10 hp, BirdBreed LayEggInNest WaterAvoidingRandomFlying | Passive | Passive, neutral or tameable; no combat case. |
| Peafowl | `exoticbirds:peafowl` | N | Code | is_peafowl_spawn w6 | - | 12 hp, BirdBreed LayEggInNest | Passive | Passive, neutral or tameable; no combat case. |
| Pelican | `exoticbirds:pelican` | N | Code | is_pelican_spawn w6 | - | 14 hp, BirdBreed FollowOwner LayEggInNest FishUpFish PelicanTempt, shoots | Passive | Passive, neutral or tameable; no combat case. |
| Penguin | `exoticbirds:penguin` | N | Code | is_snowy w6 | - | 14 hp, BirdBreed LayEggInNest MoveToBlock PenguinGoHome PenguinGoToWater | Passive | Passive, neutral or tameable; no combat case. |
| Pigeon | `exoticbirds:pigeon` | N | Code | #is_overworld w12 | - | 5 hp, BirdAvoidEntity BirdBreed BirdTempt FollowOwner LayEggInNest, shoots | Passive | Passive, neutral or tameable; no combat case. |
| Roadrunner | `exoticbirds:roadrunner` | N | Code | is_desert_bird_spawn w10 | - | 10 hp, BirdAvoidEntity BirdBreed BirdTempt LayEggInNest | Passive | Passive, neutral or tameable; no combat case. |
| Robin | `exoticbirds:robin` | N | Code | is_forest_bird_spawn w12 | - | 5 hp, BirdAvoidEntity BirdBreed BirdTempt LayEggInNest WaterAvoidingRandomFlying | Passive | Passive, neutral or tameable; no combat case. |
| Skeleton Phoenix | `exoticbirds:skeleton_phoenix` | N | Code | - | - | 50 hp | Passive | Passive, neutral or tameable; no combat case. |
| Snowy Phoenix | `exoticbirds:snowy_phoenix` | N | Code | - | - | 50 hp | Passive | Passive, neutral or tameable; no combat case. |
| Swan | `exoticbirds:swan` | N | Code | is_water_bird_spawn w10 | - | 12 hp, BirdBreed LayEggInNest | Passive | Passive, neutral or tameable; no combat case. |
| Toucan | `exoticbirds:toucan` | N | Code | #is_jungle w6 | - | 6 hp, BirdAvoidEntity BirdBreed BirdTempt LayEggInNest WaterAvoidingRandomFlying | Passive | Passive, neutral or tameable; no combat case. |
| Twilight Phoenix | `exoticbirds:twilight_phoenix` | N | Code | - | - | 50 hp | Passive | Passive, neutral or tameable; no combat case. |
| Water Phoenix | `exoticbirds:water_phoenix` | N | Code | - | - | 50 hp | Passive | Passive, neutral or tameable; no combat case. |
| Woodpecker | `exoticbirds:woodpecker` | N | Code | is_forest_bird_spawn w12 | - | 6 hp, BirdAvoidEntity BirdBreed BirdTempt FlyTowardsTree LayEggInNest | Passive | Passive, neutral or tameable; no combat case. |

## FarmersDelight

`FarmersDelight-1.20.1-1.3.4.jar`: 1 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Rotten Tomato | `farmersdelight:rotten_tomato` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |

## fdbosses

`fdbosses-3.2-1.20.1.jar`: 12 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Chesed | `fdbosses:chesed` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Chesed Boss Spawner | `fdbosses:chesed_boss_spawner` | N | Registry only | - | fdbosses:chesed_arena_part_1 | - | Not a mob | Projectile, effect, part or vehicle. |
| Condensed Lightning | `fdbosses:chesed_crystal` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Chesed Monolith | `fdbosses:chesed_monolith` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Lightning Ray Reflector | `fdbosses:chesed_ray_reflector` | N | Registry only | - | fdbosses:chesed_arena_part_1, fdbosses:chesed_arena_part_3 | - | Not a mob | Projectile, effect, part or vehicle. |
| Malkuth Warrior | `fdbosses:fire_malkuth_warrior` | H | Registry only | - | fdbosses:malkuth_arena | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Geburah | `fdbosses:geburah` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Geburah Boss Spawner | `fdbosses:geburah_boss_spawner` | N | Registry only | - | fdbosses:geburah_arena | - | Not a mob | Projectile, effect, part or vehicle. |
| Malkuth Warrior | `fdbosses:ice_malkuth_warrior` | H | Registry only | - | fdbosses:malkuth_arena | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Malkuth | `fdbosses:malkuth` | N | Registry only | - | fdbosses:malkuth_arena | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Malkuth Boss Spawner | `fdbosses:malkuth_boss_spawner` | N | Registry only | - | fdbosses:malkuth_arena | - | Not a mob | Projectile, effect, part or vehicle. |
| Malkuth Cannon | `fdbosses:malkuth_cannon` | N | Registry only | - | fdbosses:malkuth_arena | shoots | Not a mob | Projectile, effect, part or vehicle. |

## forge-dungeonsdelight

`forge-dungeonsdelight-1.20.1-1.3.1.jar`: 6 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Ancient Egg | `dungeonsdelight:ancient_egg` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Cleaver | `dungeonsdelight:cleaver` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Gunk Arrow | `dungeonsdelight:gunk_arrow` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Monster Yam | `dungeonsdelight:monster_yam` | H | Full | - | - | 30 hp, 6 dmg, arm 6, RotCrop | Rejected | A magenta plant that breeds Rotten Zombies; off-palette for Toxic (pink-purple). |
| Rancid Reduction | `dungeonsdelight:rancid_reduction` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Rotten Zombie | `dungeonsdelight:rotten_zombie` | H | Full | Dungeons Delight: raised by the Monster Yam | none | 5 dmg, arm 6 | Selected: Toxic Caves (Normal) | A zombie mottled teal and purple with rot (armour 6): reads as contaminated flesh. |

## fromtheshadows

`fromtheshadows-1.45.jar`: 5 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Bulldrogioth | `fromtheshadows:bulldrogioth` | H | Code | - | - | arm 15, BiteAttack BulldrogiothGoToBeach BulldrogiothMeleeAttack BulldrogiothSwimUp ComboAttack [miniboss tag] | Rejected | Groid miniboss; its theme matches no Delve set. |
| Cleric | `fromtheshadows:cleric` | H | Code | - | - | arm 2, RaiderOpenDoor BreakDoor AxeMeleeAttack ClericBreakDoor ThrowingAttack | Rejected | No set fits its look or habitat. |
| Coral Thorn | `fromtheshadows:coral_thorn` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Froglin | `fromtheshadows:froglin` | H | Code | - | - | arm 2, AvoidEntity FroglinGoToBeach FroglinJumpAttack FroglinMeleeAttack FroglinStrikeAttack | Rejected | No set fits its look or habitat. |
| Nehemoth | `fromtheshadows:nehemoth` | H | Code | - | - | arm 10, BiteAttack Breath DoNothing DoubleMeleeAttack Guard [miniboss tag] | Rejected | Groid miniboss; its theme matches no Delve set. |

## Galosphere

`Galosphere-1.20.1-1.4.1-Forge.jar`: 11 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Berserker | `galosphere:berserker` | H | Code | - | - | 155 hp, 10 dmg, shoots | Boss | Main boss (tier 1): out of scope. |
| Glow Flare | `galosphere:glow_flare` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Pink Salt Pillar | `galosphere:pink_salt_pillar` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Pink Salt Shard | `galosphere:pink_salt_shard` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Preserved | `galosphere:preserved` | H | Full | - | - | 4 dmg, arm 2 | Rejected | A zombie in pink amber; no set is pink crystal. |
| Silver Bomb | `galosphere:silver_bomb` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Sparkle | `galosphere:sparkle` | N | Code | galosphere:crystal_canyons w30 | - | 10 hp | Passive | Passive, neutral or tameable; no combat case. |
| Spectator Vision | `galosphere:spectator_vision` | N | Code | - | - | 1 hp | Passive | Passive, neutral or tameable; no combat case. |
| Specterpillar | `galosphere:specterpillar` | N | Full | - | - | 2 hp | Passive | Passive, neutral or tameable; no combat case. |
| Spectre | `galosphere:spectre` | N | Full | galosphere:lichen_caves w20 | - | 4 hp, 2 dmg, shoots | Passive | Passive, neutral or tameable; no combat case. |
| Spectre Flare | `galosphere:spectre_flare` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |

## geckolib

`geckolib-forge-1.20.1-4.8.4.jar`: 8 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Bat | `geckolib:bat` | N | Code | - | - | - | Passive | Passive, neutral or tameable; no combat case. |
| Bike | `geckolib:bike` | N | Code | - | - | - | Passive | Passive, neutral or tameable; no combat case. |
| Cool Kid | `geckolib:cool_kid` | N | Code | - | - | - | Passive | Passive, neutral or tameable; no combat case. |
| Fake Glass | `geckolib:fake_glass` | N | Code | - | - | - | Passive | Passive, neutral or tameable; no combat case. |
| Gremlin | `geckolib:gremlin` | N | Code | - | - | - | Passive | Passive, neutral or tameable; no combat case. |
| Mutant Zombie | `geckolib:mutant_zombie` | N | Code | - | - | - | Passive | Passive, neutral or tameable; no combat case. |
| Parasite | `geckolib:parasite` | H | Code | - | - | LeapAtTarget | Rejected | No set fits its look or habitat. |
| Race Car | `geckolib:race_car` | N | Code | - | - | - | Passive | Passive, neutral or tameable; no combat case. |

## Groid World ports (added/, incl. Special Mobs and Mebahel)

`groidworld_ports.jar`: 292 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Abyss Watcher | `groidcinematics:abyss_watcher` | H | Code | - | - | 1024 hp, arm 20 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Abyssal Corrupter | `groidcinematics:abyssal_corrupter` | H | Code | - | - | 1800 hp, 32 dmg, arm 14, SunkenTitanCombat, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Annihilation Alpha Laser | `groidcinematics:alpha_beam` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Statue of Azazel | `groidcinematics:altar_statue` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Ancient Skeleton | `groidcinematics:ancient_skeleton` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Ancient Wraith | `groidcinematics:ancient_wraith` | H | Code | - | - | 480 hp, 10 dmg, arm 7.5, Freeze MoveToTarget, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Annihilation Alpha | `groidcinematics:annihilation_alpha` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Basilisk | `groidcinematics:antarchy_basilisk` | H | Code | - | - | BasiliskBrain BasiliskMeleeAttack PersistentNearestAttackableTarget BrainBoss | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Dimensional Tear | `groidcinematics:antarchy_dimensional_tear` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Emperor Scorpion | `groidcinematics:antarchy_emperor_scorpion` | H | Code | - | - | BrainBoss EmperorScorpionBrain EmperorScorpionCombat | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Hercules Beetle | `groidcinematics:antarchy_hercules_beetle` | H | Code | - | - | arm 12, BrainBoss CavarynBurrowingMobBehavior HerculesBeetleBrain HerculesCombat OwnerHurtByTarget | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| The King | `groidcinematics:antarchy_king` | H | Code | - | - | BrainBoss KingBrain RoyalRetaliationTarget, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| The Kraken | `groidcinematics:antarchy_kraken` | H | Code | - | - | BrainBoss KrakenBrain, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Manticore | `groidcinematics:antarchy_manticore` | H | Code | - | - | BrainBoss ManticoreBrain ManticoreAttack | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Mantis | `groidcinematics:antarchy_mantis` | H | Code | - | - | arm 4, BrainBoss MantisBrain MantisCombat | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Missile Squid | `groidcinematics:antarchy_missile_squid` | H | Code | - | - | - | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Nightmare | `groidcinematics:antarchy_nightmare` | H | Code | - | - | BrainBoss NearestFirstTarget NightmareBrain NightmareFlyToTarget NightmareHurtByTarget | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Octopus Bomb | `groidcinematics:antarchy_octopus_bomb` | H | Code | - | - | 100 hp, 16 dmg, KrakenSummonTarget | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| The Queen | `groidcinematics:antarchy_queen` | H | Code | - | - | BrainBoss NearestFirstTarget QueenBrain RoyalRetaliationTarget, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Singularity | `groidcinematics:antarchy_royal_black_hole` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Royal Bolt | `groidcinematics:antarchy_royal_bolt` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Scorpion | `groidcinematics:antarchy_scorpion` | H | Code | - | - | ScorpionMeleeAttack | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Spit Bug | `groidcinematics:antarchy_spit_bug` | H | Code | - | - | 50 hp, 5 dmg, arm 4, BrainBoss CavarynBurrowingMobBehavior SpitBugBrain SpitAttack | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Springbug | `groidcinematics:antarchy_springbug` | H | Code | - | - | BrainBoss CavarynBurrowingMobBehavior SpringbugBrain ChaseTarget CloseMelee | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Stratoshark | `groidcinematics:antarchy_stratoshark` | H | Code | - | - | BrainBoss StratosharkBrain SharknadoOrbit | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Tentacle | `groidcinematics:antarchy_tentacle` | N | Code | - | - | 20 hp | Passive | Passive, neutral or tameable; no combat case. |
| Arborix | `groidcinematics:arborix` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Believer | `groidcinematics:believer` | H | Code | - | - | - | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Bell-Ringer | `groidcinematics:bell_ringer` | H | Code | - | - | - | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Bombardier Beetle | `groidcinematics:bombadier_beetle` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Brave | `groidcinematics:brave` | H | Code | Archaion: the deepslate keep | Archaion keep rooms | 55 hp, 12 dmg, BraveDistanceAway BraveSpreadTarget | Selected: Ancient Keep (Elite) | Archaion's duelist (55 hp, 12 dmg, BraveDistanceAway / BraveSpreadTarget: it spaces itself and splits its attention between players). |
| The Called Thing | `groidcinematics:called_thing` | H | Code | - | - | - | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Cult Wagon | `groidcinematics:caravan_chariot` | N | Registry only | - | - | 40 hp | Not a mob | Projectile, effect, part or vehicle. |
| Agony soul | `groidcinematics:cf_agonysoul` | H | Code | - | - | 950 hp, arm 15, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Deep darkest spawn | `groidcinematics:cf_deepdarkestspawn` | H | Code | - | - | 1000 hp, arm 20, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Deep darkest spawn | `groidcinematics:cf_deepdarkestspwansecondphase` | H | Code | - | - | 1000 hp, arm 20, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Injured ancient guard | `groidcinematics:cf_injured_ancient_guard` | H | Code | - | - | 1000 hp, arm 25, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Jaws | `groidcinematics:cf_jaws` | H | Registry only | - | - | 10 hp, 20 dmg, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Energy shield | `groidcinematics:cf_marbleguardshield` | H | Code | - | - | 200 hp, 1 dmg, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Energy shield | `groidcinematics:cf_marbleguardshieldrepair` | H | Code | - | - | 200 hp, 1 dmg, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Shelterdespair | `groidcinematics:cf_shelterdespair` | N | Code | - | - | 1 hp, shoots | Passive | Passive, neutral or tameable; no combat case. |
| Shelterdespair | `groidcinematics:cf_sheltervenom` | N | Code | - | - | 1 hp, shoots | Passive | Passive, neutral or tameable; no combat case. |
| Chain Lift | `groidcinematics:chain_lift` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Charon | `groidcinematics:charon` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Charon's Ferry | `groidcinematics:charons_ferry` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Charred Knight | `groidcinematics:charred_knight` | N | Registry only | - | - |  [miniboss tag] | Not a mob | Projectile, effect, part or vehicle. |
| Charred Revenant | `groidcinematics:charred_revenant` | N | Registry only | - | - |  [miniboss tag] | Not a mob | Projectile, effect, part or vehicle. |
| Construct | `groidcinematics:construct` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Cursed Brazier | `groidcinematics:cursed_brazier` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Deepslate Sentinel | `groidcinematics:deepslate_sentinel` | H | Code | Archaion: the deepslate keep | Archaion keep halls | 100 hp, 15 dmg, arm 8, MoveTowardsTarget PickUpRiders | Selected: Ancient Keep (Miniboss) | Archaion's giant (100 hp, 15 dmg, PickUpRiders: it grabs and carries). The source mod's own miniboss. |
| Faith Incinerator | `groidcinematics:devourer_fireball` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| The Devourer of Gods | `groidcinematics:devourer_head` | H | Code | - | - | 500 hp, 10 dmg, DevourerPhase | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Doombeam Array | `groidcinematics:devourer_laser_volley` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| The Devourer of Gods | `groidcinematics:devourer_segment` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| The Devourer of Gods | `groidcinematics:devourer_tail` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Torvosaurus | `groidcinematics:dino_torvosaurus` | H | Code | - | - | 800 hp, 22 dmg, arm 14, BeastEngage | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Dirge Drummer | `groidcinematics:dirge_drummer` | H | Code | - | - | - | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Cm Falling Block | `groidcinematics:dodo_cm_falling_block` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Dead Horn | `groidcinematics:dodo_dead_horn` | H | Full | - | - | 1000 hp, 18 dmg, arm 12, Back_Step DeadPhaseChange HurtByNearestTarget InternalAttack InternalMove | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Screen Shake | `groidcinematics:dodo_screen_shake` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Witherbreath | `groidcinematics:dodo_witherbreath` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Echo Star | `groidcinematics:echo_star` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Gilded Occultore | `groidcinematics:gilded_occultore` | H | Code | - | - | - | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Grimoray | `groidcinematics:grimoray` | H | Code | Archaion: the deepslate keep | Archaion keep rooms | 24 hp, GrimorayFlight | Selected: Ancient Keep (Advanced) | Archaion's flying ray (GrimorayFlight): the source mod's aerial threat. |
| Grimoray Spell | `groidcinematics:grimoray_spell` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Haunter | `groidcinematics:haunter` | H | Code | Archaion: the deepslate keep | Archaion keep rooms | 40 hp | Selected: Ancient Keep (Advanced) | Archaion's own caster (40 hp). The Keep's support slot from its source mod. |
| The Hierophant | `groidcinematics:hierophant` | N | Full | - | - | 2600 hp, 24 dmg, arm 14 | Passive | Passive, neutral or tameable; no combat case. |
| Ignathos | `groidcinematics:ignathos` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Ignathos Part | `groidcinematics:ignathos_part` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Ignathos Tail | `groidcinematics:ignathos_tail` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Infinity Golem | `groidcinematics:infinity_golem` | H | Code | - | - | 600 hp, 10 dmg, arm 15 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Magma Blast | `groidcinematics:infinity_golem_magma_blast` | H | Registry only | - | - | 10 hp, 3 dmg | Not a mob | Projectile, effect, part or vehicle. |
| Shockwave | `groidcinematics:infinity_golem_shockwave` | N | Registry only | - | - | 10 hp, 3 dmg | Not a mob | Projectile, effect, part or vehicle. |
| Infinity Golem Fireball | `groidcinematics:infinity_golem_test_one` | H | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Kaizo Knight | `groidcinematics:kaizo_knight` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Kept Archer | `groidcinematics:kept_archer` | H | Code | - | - | shoots | Rejected | Helvar's host (lore mob). |
| Kept Cavalier | `groidcinematics:kept_cavalier` | H | Code | - | - | - | Rejected | Helvar's host (lore mob). |
| Kept Legionary | `groidcinematics:kept_legionary` | H | Code | - | - | shoots | Rejected | Helvar's host (lore mob). |
| Kobeko | `groidcinematics:kobeko` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Anglopine | `groidcinematics:kotm_anglopine` | H | Code | - | - | 1000 hp, 24 dmg, arm 15 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Anguirus | `groidcinematics:kotm_anguirus` | H | Code | - | - | 850 hp, 28 dmg, arm 25 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Caligan | `groidcinematics:kotm_caligan` | H | Code | - | - | 1050 hp, 26 dmg, arm 10 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Dragan | `groidcinematics:kotm_dragan` | H | Code | - | - | 1100 hp, 26 dmg, arm 12, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Falling Star | `groidcinematics:kotm_falling_star` | H | Code | - | - | 500 hp | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Queen Nectra | `groidcinematics:kotm_fish_nectra` | H | Code | - | - | 750 hp, 24 dmg, arm 4 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Grugantuar | `groidcinematics:kotm_grugantuar` | H | Code | - | - | 900 hp, 34 dmg, arm 12, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Grumpzilla | `groidcinematics:kotm_grumpzilla` | H | Code | - | - | 1250 hp, 38 dmg, arm 20 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Jet Oxuwar | `groidcinematics:kotm_jet_oxuwar` | H | Code | - | - | 650 hp, 24 dmg, arm 5 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| King Gumborah | `groidcinematics:kotm_king_gumborah` | H | Code | - | - | GumWander Chase Wander, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Kinghog | `groidcinematics:kotm_kinghog` | H | Code | - | - | 950 hp, 34 dmg, arm 12 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Lucimus | `groidcinematics:kotm_lucimus` | H | Code | - | - | 1200 hp, 30 dmg, arm 15 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Lucimus | `groidcinematics:kotm_lucimus_part` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Mana Ray | `groidcinematics:kotm_mana_ray` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Nectra | `groidcinematics:kotm_nectra` | H | Code | - | - | 800 hp, 28 dmg, arm 5 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Nostarion | `groidcinematics:kotm_nostarion` | H | Code | - | - | 900 hp, 32 dmg, arm 8 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Skewdan | `groidcinematics:kotm_skewdan` | H | Code | - | - | 900 hp, 24 dmg, arm 10 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Titano Salmon | `groidcinematics:kotm_titanosalmon` | H | Code | - | - | 1100 hp, 30 dmg, arm 10 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Titanoserpant | `groidcinematics:kotm_titanoserpant` | H | Code | - | - | 1000 hp, 22 dmg, arm 8 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Vissiyah | `groidcinematics:kotm_vissiyah` | H | Code | - | - | 1750 hp, 36 dmg, arm 20 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Vissiyah Hatchling | `groidcinematics:kotm_vissiyah_phase_one` | H | Code | - | - | 50 hp, 5 dmg, arm 1 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Vissiyah Flier | `groidcinematics:kotm_vissiyah_phase_three` | H | Code | - | - | 400 hp, 16 dmg, arm 12 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Vissiyah Stalker | `groidcinematics:kotm_vissiyah_phase_two` | H | Code | - | - | 200 hp, 12 dmg, arm 6 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Last of Deepslate | `groidcinematics:last_of_deepslate` | H | Code | - | groidcinematics:archaion | 600 hp, 35 dmg, arm 15, GoToTarget LODAttackableRandomTarget | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Latcher | `groidcinematics:latcher` | H | Code | - | - | 12 hp, 4 dmg, DraconianSwarmCombatMovement LatcherBite LatcherPursuit SuspendedFloatWander Movement | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Leivekilth | `groidcinematics:leivekilth` | N | Code | - | - | 1000 hp, 20 dmg, arm 5, HealPunish HighestThreatTarget IBehavioralEntity LargeMonsterEscapeWater LargeMonsterW | Passive | Passive, neutral or tameable; no combat case. |
| Leivekilth Part | `groidcinematics:leivekilth_part` | N | Registry only | - | - | 1 hp | Not a mob | Projectile, effect, part or vehicle. |
| Leivekilth Tail | `groidcinematics:leivekilth_tail` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Lod Falling Block | `groidcinematics:lod_falling_block` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Lod Intercept Blast | `groidcinematics:lod_intercept_blast` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Lod Slam | `groidcinematics:lod_slam` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| The Lord of Gehinnom | `groidcinematics:lord_of_gehinnom` | H | Code | - | - | - | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Lothric, Lord of Light | `groidcinematics:lothric` | H | Code | - | - | 1024 hp, arm 20 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| WAHitbox2 | `groidcinematics:m3h_arzu_wa_hitbox` | H | Registry only | - | - | 999 hp, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Arzuros | `groidcinematics:m3h_arzuros` | H | Code | - | - | 650 hp, 16 dmg, arm 20, M3hMelee | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| WAHitbox14 | `groidcinematics:m3h_bari_wa_hitbox` | H | Registry only | - | - | 999 hp, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Barioth | `groidcinematics:m3h_barioth` | H | Code | - | - | 1000 hp, 24 dmg, arm 40, M3hMelee | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| WAHitbox13 | `groidcinematics:m3h_basar_wa_hitbox` | H | Registry only | - | - | 999 hp, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Basarios | `groidcinematics:m3h_basarios` | H | Code | - | - | 1050 hp, 24 dmg, arm 40, M3hMelee | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Bulldrome | `groidcinematics:m3h_bulldrome` | H | Code | - | - | 240 hp, 12 dmg, arm 8, LeapAtTarget M3hMelee | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Bullfango | `groidcinematics:m3h_bullfango` | H | Code | - | - | 50 hp, 7 dmg, arm 4, LeapAtTarget M3hMelee | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| WAHitbox7 | `groidcinematics:m3h_narga_wa_hitbox` | H | Registry only | - | - | 999 hp, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Nargacuga | `groidcinematics:m3h_nargacuga` | H | Code | - | - | 950 hp, 24 dmg, arm 25, M3hMelee | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| WAHitbox12 | `groidcinematics:m3h_ples_wa_hitbox` | H | Registry only | - | - | 999 hp, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Plesioth | `groidcinematics:m3h_plesioth` | H | Code | - | - | 1000 hp, 22 dmg, arm 20, FollowBoat M3hMelee | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Popo | `groidcinematics:m3h_popo` | N | Code | - | - | 40 hp, 6 dmg, arm 4, EatBlock M3hMelee | Passive | Passive, neutral or tameable; no combat case. |
| WAHitbox9 | `groidcinematics:m3h_rheno_wa_hitbox` | H | Registry only | - | - | 999 hp, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Rhenokaika | `groidcinematics:m3h_rhenokaika` | H | Code | - | - | 850 hp, 20 dmg, arm 28, M3hMelee | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| WAHitbox5 | `groidcinematics:m3h_tetsu_wa_hitbox` | H | Registry only | - | - | 999 hp, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Tetsucabra | `groidcinematics:m3h_tetsucabra` | H | Code | - | - | 850 hp, 20 dmg, arm 25, M3hMelee | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Tornado | `groidcinematics:m3h_tornado` | H | Registry only | - | - | 999 hp, 10 dmg, arm 99, shoots | Not a mob | Projectile, effect, part or vehicle. |
| WAHitbox8 | `groidcinematics:m3h_urag_wa_hitbox` | H | Registry only | - | - | 999 hp, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Uragaan | `groidcinematics:m3h_uragaan` | H | Code | - | - | 1150 hp, 26 dmg, arm 30, M3hMelee | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| WAHitbox9 | `groidcinematics:m3h_zam_wa_hitbox` | H | Registry only | - | - | 999 hp, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Zamtrios | `groidcinematics:m3h_zamtrios` | H | Code | - | - | 950 hp, 22 dmg, arm 20, M3hMelee | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Copper Monstrosity | `groidcinematics:mb_copper_monstrosity` | H | Code | - | - | 800 hp, 20 dmg, arm 20 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Draugr | `groidcinematics:mb_draugr` | H | Code | Mebahel: Nordic barrows | barrows | ConditionalWanderAroundFar CustomRevenge DraugrBlock DraugrDrinkPotion DraugrMeleeAttack, shoots | Selected: Draugr Barrow (Normal) | Blocks, drinks potions, melee: the barrow's dead. |
| Draugr Archer | `groidcinematics:mb_draugr_archer` | H | Code | Mebahel: Nordic barrows | barrows | ConditionalWanderAroundFar CustomRevenge DraugrArcherShooting DraugrBlock DraugrDrinkPotion, shoots | Selected: Draugr Barrow (Normal) | The archer. |
| Draugr Overlord | `groidcinematics:mb_draugr_overlord` | H | Code | Mebahel: Nordic barrows | barrow end rooms | ConditionalWanderAroundFar CustomRevenge DraugrBlock DraugrDrinkPotion DraugrMeleeAttack, shoots | Selected: Draugr Barrow (Miniboss) | The source mod's lord: shouts, blocks, its own boss bar. |
| Draugr Scourge | `groidcinematics:mb_draugr_scourge` | H | Code | Mebahel: Nordic barrows | barrows | ConditionalWanderAroundFar CustomRevenge DraugrBlock DraugrDrinkPotion DraugrIceSpikeSpell, shoots | Selected: Draugr Barrow (Advanced) | Ice-spike spell from range. |
| Draugr Wight | `groidcinematics:mb_draugr_wight` | H | Code | Mebahel: Nordic barrows | barrows | ConditionalWanderAroundFar CustomRevenge DraugrBlock DraugrDrinkPotion DraugrMeleeAttack, shoots | Selected: Draugr Barrow (Advanced) | Frost spells and a blade. |
| Dwarven Centurion | `groidcinematics:mb_dwarven_centurion` | H | Code | Mebahel: Dwemer ruins | Dwemer ruins | CustomRevenge DwarvenSpiderGuardianJumpAttack DwarvenSpiderGuardianMeleeAttack DwarvenSpiderWanderFar Conditio | Selected: Dwemer Ruin (Miniboss) | The source mod's giant: steam breath, hammer and axe arms. |
| Dwarven Sphere | `groidcinematics:mb_dwarven_sphere` | H | Code | Mebahel: Dwemer ruins | Dwemer ruins | CustomRevenge DwarvenCenturionMeleeAttack DwarvenCenturionShooting Conditional, shoots | Selected: Dwemer Ruin (Advanced) | Rolls as a ball, unfolds, shoots a crossbow and fights with a blade. |
| Dwarven Spider | `groidcinematics:mb_dwarven_spider` | H | Registry only | Mebahel: Dwemer ruins | Dwemer ruins | shoots | Selected: Dwemer Ruin (Normal) | The source mod's worker automaton. |
| Dwarven Spider Guardian | `groidcinematics:mb_dwarven_spider_guardian` | H | Code | Mebahel: Dwemer ruins | Dwemer ruins | CustomRevenge DwarvenSpiderMeleeAttack DwarvenSpiderWanderFar Conditional FollowOwner | Selected: Dwemer Ruin (Advanced) | The larger spider with a jump attack. |
| Flame Atronach | `groidcinematics:mb_flame_atronach` | H | Code | Mebahel (conjured) | barrows | ConditionalWanderAroundFar CustomRevenge Conditional ConditionalTarget FlameAtronachShooting | Selected: Draugr Barrow (Advanced) | Firebolts; the Infernal Draugr's companion. |
| Infernal Draugr | `groidcinematics:mb_infernal_draugr` | H | Code | Mebahel: Nordic barrows | barrows | ConditionalWanderAroundFar CustomRevenge DraugrBlock DraugrDrinkPotion DraugrMeleeAttack, shoots | Selected: Draugr Barrow (Elite) | Fire magic, dodges, conjures Flame Atronachs. |
| Oil Engineer | `groidcinematics:mb_oil_engineer` | H | Code | Lu's More Bosses: the Copper Monstrosity's crew | none | 8 hp, RangedAttack | Selected: Copper Works (Normal) | The Copper Monstrosity's own worker (8 hp, ranged): already ported with the boss. |
| Skeleton Warrior | `groidcinematics:mb_skeleton_warrior` | H | Code | Mebahel: Nordic barrows | barrows | ConditionalWanderAroundFar CustomRevenge DraugrBlock DraugrDrinkPotion DraugrMeleeAttack, shoots | Selected: Draugr Barrow (Normal) | A skeleton that loses its head and fights on. |
| MBA-03 Missile | `groidcinematics:mech_mba_03` | H | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| MBA-05 | `groidcinematics:mech_mba_05` | H | Code | - | - | 500 hp, 1 dmg, arm 1, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| MBA-14 | `groidcinematics:mech_mba_14` | H | Code | - | - | 500 hp, 1 dmg, arm 1, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Mech Monstrosity | `groidcinematics:mech_monstrosity` | H | Code | - | - | 600 hp, 10 dmg, arm 10 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Mech Monstrosity | `groidcinematics:mech_monstrosity_02` | H | Code | - | - | 600 hp, 10 dmg, arm 10, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Rocket | `groidcinematics:mech_rocket` | H | Code | - | - | 500 hp, 1 dmg, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Melkor, Eraser of Time | `groidcinematics:melkor` | H | Code | - | groidcinematics:soulslike | 600 hp, 8 dmg, arm 10, MelkorAttack MelkorTarget, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Clock of Melkor | `groidcinematics:melkor_clock` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Fire Pillar | `groidcinematics:melkor_fire_pillar` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Fire Wave | `groidcinematics:melkor_fire_wave` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Anjanath | `groidcinematics:mhef_anjanath` | H | Code | - | - | 1000 hp, 24 dmg, arm 20, BeastEngage | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Rathalos | `groidcinematics:mhef_rathalos` | H | Code | - | - | 1100 hp, 22 dmg, arm 18, BeastEngage | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Minotaur | `groidcinematics:minotaur` | H | Code | - | - | 720 hp, 10 dmg, arm 14, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Mutant Soul Knight | `groidcinematics:mutant_soul_knight` | N | Registry only | - | - | MutantWitherSkeletonWitherBreathAttack [miniboss tag] | Not a mob | Projectile, effect, part or vehicle. |
| Mutant Soul Skeleton | `groidcinematics:mutant_soul_skeleton` | N | Code | - | - | 260 hp, arm 12 [miniboss tag] | Passive | Passive, neutral or tameable; no combat case. |
| Mutant Soul Zombie | `groidcinematics:mutant_soul_zombie` | N | Code | - | - | 260 hp, 16 dmg, arm 10 [miniboss tag] | Passive | Passive, neutral or tameable; no combat case. |
| Automaton | `groidcinematics:myth_automaton` | H | Full | Mobs of Mythology (ported) | none | 100 hp, 16 dmg | Selected: Dwemer Ruin (Elite) | A brass colossus (100 hp, 16 dmg): the only other brass construct we have. |
| The Nightlord | `groidcinematics:nightlord` | H | Code | - | groidcinematics:soulslike | 500 hp, 8 dmg, arm 10, NightLordAttack NightLordPhaseChange NightLordTarget | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Occultore | `groidcinematics:occultore` | H | Code | - | - | - | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Offering | `groidcinematics:offering` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Echo of Paimon | `groidcinematics:paimon` | H | Code | - | - | 400 hp, 9 dmg, arm 6 | Boss | Main boss (tier 4): out of scope. |
| Echo of Paimon | `groidcinematics:paimon_echo` | H | Registry only | - | - | 400 hp, 9 dmg, arm 6 | Not a mob | Projectile, effect, part or vehicle. |
| The Pale Rider | `groidcinematics:pale_soul_rider` | H | Code | - | - |  [miniboss tag] | Rejected | Groid miniboss; its theme matches no Delve set. |
| The Pale Knight | `groidcinematics:pale_soul_rider_knight` | H | Code | - | - |  [miniboss tag] | Rejected | Groid miniboss; its theme matches no Delve set. |
| Penitent | `groidcinematics:penitent` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Queen Beetle | `groidcinematics:queen_beetle` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Rakoth | `groidcinematics:rakoth` | N | Code | - | - | 750 hp, 15 dmg, arm 5, HealPunish HighestThreatTarget IBehavioralEntity LargeMonsterEscapeWater LargeMonsterWa | Passive | Passive, neutral or tameable; no combat case. |
| Rakoth Part | `groidcinematics:rakoth_part` | N | Registry only | - | - | 1 hp | Not a mob | Projectile, effect, part or vehicle. |
| Rakoth Tail | `groidcinematics:rakoth_tail` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Rhyza | `groidcinematics:rhyza` | N | Code | - | - | 500 hp, 10 dmg, arm 5, HealPunish HighestThreatTarget IBehavioralEntity LargeMonsterEscapeWater LargeMonsterWa | Passive | Passive, neutral or tameable; no combat case. |
| Rhyza Part | `groidcinematics:rhyza_part` | N | Registry only | - | - | 1 hp | Not a mob | Projectile, effect, part or vehicle. |
| Rhyza Tail | `groidcinematics:rhyza_tail` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Rune Beetle | `groidcinematics:rune_beetle` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Centipede | `groidcinematics:scarlet_centipede` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Scroll Binder | `groidcinematics:scroll_binder` | H | Code | - | - | shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Seeker Drone | `groidcinematics:seeker_drone` | H | Full | - | - | - | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Seeping | `groidcinematics:seeping` | H | Code | - | - | HoldRange | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Seraph | `groidcinematics:seraph` | H | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| The Shy Guy | `groidcinematics:shy_guy` | N | Full | - | - | 100 hp | Passive | Passive, neutral or tameable; no combat case. |
| Skrythe | `groidcinematics:skrythe` | N | Code | - | - | 750 hp, 15 dmg, arm 5, HealPunish HighestThreatTarget IBehavioralEntity LargeMonsterEscapeWater LargeMonsterWa | Passive | Passive, neutral or tameable; no combat case. |
| Skrythe Part | `groidcinematics:skrythe_part` | N | Registry only | - | - | 1 hp | Not a mob | Projectile, effect, part or vehicle. |
| Skrythe Tail | `groidcinematics:skrythe_tail` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Sky Lance | `groidcinematics:sky_lance` | H | Full | - | - | - | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Slated | `groidcinematics:slated` | H | Code | Archaion: the deepslate keep | Archaion keep rooms (spawners) | 30 hp, 10 dmg | Selected: Ancient Keep (Normal) | The source mod's own foot soldier: a deepslate-plated zombie (30 hp, 10 dmg). The line every Keep fight is built on. |
| THE SLOPSTROCITY | `groidcinematics:slopstrocity` | H | Code | - | groidcinematics:slopstrocity | 500 hp, 15 dmg, arm 20, AnimatableAttack BandaidMoveToTarget SlopstrocityLeapChequeAttack SlopstrocityRollingB | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Armored Blaze | `groidcinematics:sm_armoredblaze` | H | Code | Special Mobs: replaces blazes | none | SpecialBlazeAttack SpecialHurtByTarget, shoots | Selected: Copper Works (Elite) | Untouchable until its iron plates are knocked off by melee blows: a boiler with a lock on it. |
| Baby Cave Spider | `groidcinematics:sm_babycavespider` | H | Code | - | - | PassiveRangedAttack | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Baby Ghast | `groidcinematics:sm_babyghast` | H | Code | - | - | 4 dmg, SpecialGhastFireballAttack SpecialGhastLookAround SpecialGhastMeleeAttack, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Baby Spider | `groidcinematics:sm_babyspider` | H | Code | - | - | PassiveRangedAttack | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Blinding Enderman | `groidcinematics:sm_blindingenderman` | H | Code | - | - | - | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Blinding Silverfish | `groidcinematics:sm_blindingsilverfish` | H | Code | - | - | PassiveRangedAttack SpecialHurtByTarget | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Zombie Brute | `groidcinematics:sm_brutezombie` | H | Code | - | - | RangedBowAttack SpecialHurtByTarget ZombieAttack, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Bug Spit | `groidcinematics:sm_bug_spit` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Cinder | `groidcinematics:sm_cinderblaze` | H | Code | - | - | SpecialBlazeAttack SpecialHurtByTarget, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Conflagration | `groidcinematics:sm_conflagrationblaze` | H | Code | - | - | SpecialBlazeAttack SpecialHurtByTarget, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Dark Creeper | `groidcinematics:sm_darkcreeper` | H | Full | Special Mobs: replaces creepers in the dark | none | - | Selected: Ancient Keep (Advanced) | Its blast breaks every light nearby and leaves a Blindness cloud: the one creeper variant made for a dungeon about darkness. |
| Desert Cave Spider | `groidcinematics:sm_desertcavespider` | H | Code | - | - | PassiveRangedAttack | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Desert Spider | `groidcinematics:sm_desertspider` | H | Full | Special Mobs: replaces spiders in deserts | none | PassiveRangedAttack | Selected: Cursed Tomb (Advanced) | Blinds, slows, nauseates and gives Vulnerability: the curse-giver. |
| Desiccated Silverfish | `groidcinematics:sm_desiccatedsilverfish` | H | Code | - | - | PassiveRangedAttack SpecialHurtByTarget | Rejected | Swarm filler; the Tomb is full. |
| Firebrat | `groidcinematics:sm_firesilverfish` | H | Code | - | - | PassiveRangedAttack SpecialHurtByTarget | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Fire Skeleton | `groidcinematics:sm_fireskeleton` | H | Code | - | - | RangedBowAttack, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Fire Zombie | `groidcinematics:sm_firezombie` | H | Code | - | - | RangedBowAttack SpecialHurtByTarget ZombieAttack, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Flying Spider | `groidcinematics:sm_flyingspider` | H | Code | - | - | PassiveRangedAttack SpecialLeapAtTarget | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Frozen Slime | `groidcinematics:sm_frozenslime` | H | Code | - | - | - | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Frozen Zombie | `groidcinematics:sm_frozenzombie` | H | Code | - | - | RangedBowAttack SpecialHurtByTarget ZombieAttack, shoots | Rejected | The Tortured Soul is the better frozen corpse. |
| Gatling Skeleton | `groidcinematics:sm_gatlingskeleton` | H | Full | Special Mobs: replaces skeletons | none | RangedBowAttack, shoots | Selected: Copper Works (Advanced) | Fires almost every tick while walking slowly: a gun crew. |
| Gatling Wither Skeleton | `groidcinematics:sm_gatlingwitherskeleton` | H | Code | - | - | RangedBowAttack, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Gravel Creeper | `groidcinematics:sm_gravelcreeper` | H | Code | - | - | - | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Hardened Magma Cube | `groidcinematics:sm_hardenedmagmacube` | H | Code | - | - | SpecialLeapAtTarget | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Hellfire | `groidcinematics:sm_hellfireblaze` | H | Code | - | - | SpecialBlazeAttack SpecialHurtByTarget, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Hungry Zombie | `groidcinematics:sm_hungryzombie` | H | Code | - | - | RangedBowAttack SpecialHurtByTarget ZombieAttack, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Ice Witch | `groidcinematics:sm_icewitch` | H | Full | Special Mobs: replaces witches in snow | none | RangedAttack | Selected: Frozen Prison (Advanced) | Slows you, then walls you in with ice: you need a pickaxe mid-fight. |
| Icy Enderman | `groidcinematics:sm_icyenderman` | H | Full | Special Mobs: replaces endermen in snow | none | - | Selected: Frozen Prison (Elite) | Slowness V and Mining Fatigue on hit, teleports: the one that punishes standing still. |
| Imploding Creeper | `groidcinematics:sm_implodingcreeper` | H | Code | - | - | - | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Inferno | `groidcinematics:sm_infernoblaze` | H | Code | - | - | SpecialBlazeAttack SpecialHurtByTarget, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Jolt | `groidcinematics:sm_joltblaze` | H | Code | - | - | SpecialBlazeAttack SpecialHurtByTarget, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Skeleton Knight | `groidcinematics:sm_knightskeleton` | H | Code | - | - | RangedBowAttack, shoots | Rejected | The Immortal Knight holds this slot. |
| Wither Skeleton Knight | `groidcinematics:sm_knightwitherskeleton` | H | Code | - | - | RangedBowAttack, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Lightning Creeper | `groidcinematics:sm_lightningcreeper` | H | Full | Special Mobs: replaces creepers | none | - | Selected: Magnetic Caves (Advanced) | Calls lightning where it blows: an electrical exploder in pale blue. |
| Lightning Enderman | `groidcinematics:sm_lightningenderman` | H | Code | - | - | - | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Mad Scientist Zombie | `groidcinematics:sm_madscientistzombie` | H | Code | - | - | ChargeCreeper RangedBowAttack SpecialHurtByTarget ZombieAttack, shoots | Rejected | Needs vanilla-class creepers beside it to do anything; the Nucleeper is not one. |
| Mini Creeper | `groidcinematics:sm_minicreeper` | H | Code | - | - | - | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Mirage Enderman | `groidcinematics:sm_mirageenderman` | H | Code | - | - | - | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Mother Cave Spider | `groidcinematics:sm_mothercavespider` | H | Code | - | - | PassiveRangedAttack | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Mother Spider | `groidcinematics:sm_motherspider` | H | Code | - | - | PassiveRangedAttack | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Skeleton Ninja | `groidcinematics:sm_ninjaskeleton` | H | Full | Special Mobs: replaces skeletons | none | Ninja RangedBowAttack, shoots | Selected: Asterion (Advanced) | Disguises itself as a block and springs when you pass: made for a maze of identical brick. |
| Wither Skeleton Ninja | `groidcinematics:sm_ninjawitherskeleton` | H | Code | - | - | Ninja RangedBowAttack, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Pale Spider | `groidcinematics:sm_palespider` | H | Code | - | - | PassiveRangedAttack | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Plague Zombie | `groidcinematics:sm_plaguezombie` | H | Full | - | - | RangedBowAttack SpecialHurtByTarget ZombieAttack, shoots | Rejected | Plague by mechanic, but its skin is dark teal with cyan lights: it reads as sculk, not waste. Not used in Toxic; a possible Keep extra. |
| Venomous Spider | `groidcinematics:sm_poisonspider` | H | Full | Special Mobs: replaces spiders | none | PassiveRangedAttack | Selected: Toxic Caves (Normal) | A full-size spider with the cave spider's venom, in acid green. |
| Potion Slime | `groidcinematics:sm_potionslime` | H | Code | Special Mobs: replaces slimes | none | - | Selected: Toxic Caves (Advanced) | A slime filled with a random potion it gives on every hit, coloured by it: chemical sludge. |
| Runic Enderman | `groidcinematics:sm_runicenderman` | H | Code | - | - | RunicEndermanBeamAttack | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Sand Creeper | `groidcinematics:sm_sandcreeper` | H | Full | - | - | - | Rejected | The Bomber is the Tomb's exploder and is native to a pyramid. |
| Witch of Shadows | `groidcinematics:sm_shadowswitch` | H | Code | - | - | RangedAttack | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Sniper Skeleton | `groidcinematics:sm_sniperskeleton` | H | Code | - | - | RangedBowAttack, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Snow Creeper | `groidcinematics:sm_snowcreeper` | H | Full | Special Mobs: replaces creepers in snow | none | - | Selected: Frozen Prison (Advanced) | Its blast cases the room in ice and raises strays. |
| Spitfire Skeleton | `groidcinematics:sm_spitfireskeleton` | H | Code | - | - | RangedBowAttack, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Spitfire Wither Skeleton | `groidcinematics:sm_spitfirewitherskeleton` | H | Code | - | - | RangedBowAttack, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Splitting Creeper | `groidcinematics:sm_splittingcreeper` | H | Code | - | - | - | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Sticky Magma Cube | `groidcinematics:sm_stickymagmacube` | H | Code | - | - | - | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Stray | `groidcinematics:sm_strayskeleton` | H | Code | - | - | RangedBowAttack, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Tough Silverfish | `groidcinematics:sm_toughsilverfish` | H | Code | - | - | PassiveRangedAttack SpecialHurtByTarget | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Lich | `groidcinematics:sm_undeadwitch` | H | Code | - | - | RangedAttack | Rejected | A "Lich" that raises skeletons: the summoner the Barrow lacks, in a witch's body. Could fit; held back because a witch in a Nordic tomb looks wrong. |
| Volatile Magma Cube | `groidcinematics:sm_volatilemagmacube` | H | Code | - | - | SpecialSwell | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Weathered Skeleton | `groidcinematics:sm_weatheredskeleton` | H | Full | Special Mobs: replaces skeletons in deserts | none | RangedBowAttack, shoots | Selected: Cursed Tomb (Normal) | Fast, sun-proof, Hunger on arrows: a desert skeleton archer, which the Tomb lacked. |
| Cave Weaver | `groidcinematics:sm_webcavespider` | H | Code | - | - | PassiveRangedAttack | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Weaver | `groidcinematics:sm_webspider` | H | Code | - | - | PassiveRangedAttack | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Wildfire | `groidcinematics:sm_wildfireblaze` | H | Code | - | - | SpecialBlazeAttack SpecialHurtByTarget, shoots | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Soul Clerk | `groidcinematics:soul_clerk` | H | Code | - | - | - | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Soul Clone | `groidcinematics:soul_clone` | N | Code | - | - | shoots | Passive | Passive, neutral or tameable; no combat case. |
| Soul Fire | `groidcinematics:soul_fx` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Soul Hound | `groidcinematics:soul_hound` | H | Code | - | - | 30 hp, 6 dmg, arm 2 | Rejected | Helvar's host (lore mob). |
| Soul of Cinder | `groidcinematics:soul_of_cinder` | H | Code | - | - | 1024 hp, arm 20 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Soul Rider | `groidcinematics:soul_rider` | H | Code | - | - |  [miniboss tag] | Rejected | Groid miniboss; its theme matches no Delve set. |
| Soul Rider, Unhorsed | `groidcinematics:soul_rider_knight` | H | Code | - | - |  [miniboss tag] | Rejected | Groid miniboss; its theme matches no Delve set. |
| Soul Skeleton | `groidcinematics:soul_skeleton` | H | Code | - | - | 22 hp, 3 dmg, Freeze MoveToTarget StrafeAroundTarget | Rejected | Helvar's host (lore mob), not a Delve spawn. |
| Soul Tentacle | `groidcinematics:soul_tentacle` | H | Code | - | - | - | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Soul Zombie | `groidcinematics:soul_zombie` | H | Full | - | - | 32 hp, 5 dmg, arm 5 | Rejected | Helvar's host (lore mob). |
| Standard-Bearer of Helvar | `groidcinematics:standard_bearer` | H | Code | - | - | - | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Thrown Echo Mace | `groidcinematics:thrown_echo_mace` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Thrown Impact Pearl | `groidcinematics:thrown_impact_pearl` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Time Eraser | `groidcinematics:time_eraser` | H | Code | - | - | 1024 hp, arm 20 | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Treacherous Candle | `groidcinematics:treacherous_candle` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Anjanath | `groidcinematics:um_anjanath` | H | Code | - | - | 1000 hp, 24 dmg, arm 25, BeastEngage | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Barroth | `groidcinematics:um_barroth` | H | Code | - | - | 800 hp, 20 dmg, arm 15, BeastEngage | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Girros | `groidcinematics:um_girros` | H | Code | - | - | 20 hp, 4 dmg, arm 0.3, LeapAtTarget | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Great Girros | `groidcinematics:um_great_girros` | H | Code | - | - | 600 hp, 15 dmg, arm 10, BeastEngage | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Great Jagras | `groidcinematics:um_great_jagras` | H | Code | - | - | 550 hp, 14 dmg, arm 7, BeastEngage | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Jade Barroth | `groidcinematics:um_jade_barroth` | H | Code | - | - | 950 hp, 23 dmg, arm 20, BeastEngage | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Jyuratodus | `groidcinematics:um_jyuratodus` | H | Code | - | - | 800 hp, 19 dmg, arm 10, BeastEngage | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Rathalos | `groidcinematics:um_rathalos` | H | Code | - | - | 1100 hp, 28 dmg, arm 32, BeastEngage | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Stygian Zinogre | `groidcinematics:um_stygian_zinogre` | H | Code | - | - | 1250 hp, 30 dmg, arm 40, BeastEngage | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Zinogre | `groidcinematics:um_zinogre` | H | Code | - | - | 1000 hp, 22 dmg, arm 35, BeastEngage | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Veilkeeper | `groidcinematics:veilkeeper` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Wanderer | `groidcinematics:wanderer` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| War Banner of Helvar | `groidcinematics:war_banner` | H | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Weaver | `groidcinematics:weaver` | H | Code | - | - | HoldRange | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Whettled | `groidcinematics:whettled` | H | Code | - | - | 16 hp, 4 dmg, DraconianSwarmCombatMovement SuspendedFloatWander Movement WhettledClawAttack WhettledHornCharge | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Wight | `groidcinematics:wight` | H | Code | Archaion: the deepslate keep | Archaion keep rooms | 22 hp, shoots | Selected: Ancient Keep (Normal) | Archaion's archer skeleton (22 hp): the Keep's ranged baseline, same palette as the Slated. |
| Winged | `groidcinematics:winged` | H | Code | - | - | 6 hp, 1.5 dmg, DraconianSwarmCombatMovement SuspendedFloatWander Movement WingedDiveBomb WingedPullAttack | Rejected | A ported boss, a boss part, or a lore mob of ours. |
| Wisp | `groidcinematics:wisp` | N | Code | - | - | 10 hp, Task WispBrain | Passive | Passive, neutral or tameable; no combat case. |
| Wither Steed | `groidcinematics:wither_steed` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Withered Beast | `groidcinematics:withered_beast` | H | Code | - | - | 32 hp, 5 dmg, arm 5 [miniboss tag] | Rejected | Groid miniboss; its theme matches no Delve set. |
| Zealot | `groidcinematics:zealot` | H | Registry only | - | - | HereticAttack | Not a mob | Projectile, effect, part or vehicle. |

## hadean_breathe

`hadean_breathe-0.25.7-1.20.1-forge.jar`: 16 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Armored Beast | `hadean_breathe:armored_beast` | H | Code | - | - | 150 hp, 7 dmg, arm 15, Freeze LookAtTarget MoveToTarget | Rejected | Hadean (Nether fire) structure mob. |
| Ember | `hadean_breathe:ember_spike` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Empowered Hadean Fireball | `hadean_breathe:empowered_hadean_fireball` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Flame Explode | `hadean_breathe:flame_explode` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Flame Guardian | `hadean_breathe:flame_guardian` | H | Full | - | hadean_breathe:enforcer_arena | 120 hp, 7 dmg, arm 10, Freeze LookAtTarget MoveToTarget | Rejected | Hadean (Nether fire) structure mob. |
| Flamed Husk | `hadean_breathe:flamed_husk` | H | Full | - | hadean_breathe:blackstone_temple, hadean_breathe:enforcer_arena | 30 hp, 3 dmg | Rejected | Blackstone temple (Hadean); fire, not sand. |
| Flamesoul Skull | `hadean_breathe:flamesoul_skull` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Hadean Blaster | `hadean_breathe:hadean_blaster` | H | Full | - | - | 250 hp, 7 dmg, arm 12, LookAtTarget MoveToTarget | Rejected | Hadean (Nether fire) structure mob. |
| Hadean Bullet | `hadean_breathe:hadean_bullet` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Hadean Enforcer | `hadean_breathe:hadean_enforcer` | H | Code | - | - | 250 hp, 10 dmg, arm 12, Freeze LookAtTarget MoveToTarget | Boss | Main boss (tier 4): out of scope. |
| Hadean Fireball | `hadean_breathe:hadean_fireball` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Hadean Ghast | `hadean_breathe:hadean_ghast` | H | Full | - | - | 50 hp, shoots | Rejected | Hadean (Nether fire) structure mob. |
| Hadean Smasher | `hadean_breathe:hadean_smasher` | H | Full | - | - | 310 hp, 10 dmg, arm 15, Freeze LookAtTarget MoveToTarget | Rejected | Hadean (Nether fire) structure mob. |
| Mini Hadean Ghast | `hadean_breathe:mini_hadean_ghast` | H | Full | - | hadean_breathe:enforcer_arena | 10 hp, GhastLook GhastShootFireball, shoots | Rejected | Hadean (Nether fire) structure mob. |
| Shooting Flame | `hadean_breathe:shooting_flame` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Soul Flash | `hadean_breathe:soul_flash` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |

## illageandspillagerespillaged

`illageandspillagerespillaged-1.2.8.jar`: 34 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Absorber | `illageandspillage:absorber` | H | Full | - | - | 100 hp, 15 dmg, Attack HoldGroundAttack [miniboss tag] | Rejected | Miniboss tag; an illager brute. |
| Beeper | `illageandspillage:beeper` | H | Full | Illage and Spillage: built by a Factory | none | 6 hp, BeeperSwell FactoryMinionFollowOwner | Selected: Copper Works (Normal) | The factory's bomb: beeps, swells, bursts (BeeperSwellGoal). |
| Boss Randomizer | `illageandspillage:boss_randomizer` | H | Full | - | - | 24 hp, 5 dmg, HoldGroundAttack | Rejected | Illager raid mob or a boss's summon. |
| Chagrin Sentry | `illageandspillage:chagrin_sentry` | H | Full | Illage and Spillage: placed by Engineers | none | 24 hp, ChagrinSentryLookAtEntity RapidFire Stun, shoots | Selected: Copper Works (Advanced) | A fixed gun: rapid fire, can be stunned (RapidFireGoal, StunGoal). |
| Crashager | `illageandspillage:crashager` | H | Full | - | - | 500 hp, 15 dmg, Attack | Rejected | The Magispeller's hologram summon (500 hp). |
| Crocofang | `illageandspillage:crocofang` | H | Code | - | - | 40 hp, 8 dmg, arm 3, Attack Charge Stun | Rejected | Illager raid mob or a boss's summon. |
| Devastator | `illageandspillage:devastator` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Dispenser | `illageandspillage:dispenser` | H | Full | - | - | 15 hp | Rejected | Illager raid mob or a boss's summon. |
| Engineer | `illageandspillage:engineer` | H | Full | Illage and Spillage: raids | none | 30 hp, 5 dmg, AvoidEntity EngineerAvoidEntity EngineerLookAtEntity EngineerRandomStroll Repair | Selected: Copper Works (Advanced) | Throws machines down, repairs them, keeps away (ThrowMachineGoal, RepairGoal): kill the engineer or fight the factory. |
| Eyesore | `illageandspillage:eyesore` | H | Full | - | - | 5 hp, 4 dmg, AvoidEntity AvoidRagno Slither StareAtDeadFreak | Rejected | Illager raid mob or a boss's summon. |
| Factory | `illageandspillage:factory` | H | Full | Illage and Spillage: thrown by an Engineer | none | 30 hp | Selected: Copper Works (Elite) | A stationary machine (30 hp) that keeps building Pokers, Snipers and Beepers until it is broken: an encounter objective. |
| Faker | `illageandspillage:faker` | H | Full | - | - | 250 hp, 5 dmg, HoldGroundAttack | Rejected | Illager raid mob or a boss's summon. |
| Freakager | `illageandspillage:freakager` | H | Code | - | - | 1 hp, 5 dmg, AlwaysWatchTarget AngryAxes Anticheese Axes Intro, shoots | Boss | Main boss (tier 3): out of scope. |
| Funnybone | `illageandspillage:funnybone` | H | Full | - | - | 8 hp, FunnyboneAttack FunnyboneLookAtEntity FunnyboneRandomStroll StareAtDeadFreak | Rejected | Illager raid mob or a boss's summon. |
| Hinder | `illageandspillage:hinder` | H | Full | - | - | 40 hp | Rejected | A stationary factory piece with no attack; the Factory is the better objective. |
| Igniter | `illageandspillage:igniter` | H | Full | - | - | 24 hp, 5 dmg, AvoidEntity ShootFireballs HoldGroundAttack | Rejected | An illager with fireballs: a person, not a machine. |
| Illager Soul | `illageandspillage:illager_soul` | H | Full | - | - | 20 hp, 5 dmg, LookAtTarget | Rejected | The Spiritcaller's summon. |
| Illashooter | `illageandspillage:illashooter` | H | Full | - | - | 2 hp, Attack, shoots | Rejected | Same role as the Sniper. |
| Imp | `illageandspillage:imp` | N | Full | - | - | 20 hp, 5 dmg | Passive | Passive, neutral or tameable; no combat case. |
| Kaboomer | `illageandspillage:kaboomer` | H | Full | - | - | 500 hp, 15 dmg, Attack | Rejected | The Magispeller's hologram summon. |
| Magispeller | `illageandspillage:magispeller` | H | Code | - | - | 1 hp, 5 dmg, Crashager CrossbowSpin Dispenser Fakers FangRun, shoots | Boss | Main boss (tier 3): out of scope. |
| Mob Spirit | `illageandspillage:mob_spirit` | H | Full | - | - | 10 hp, 5 dmg | Rejected | The Spiritcaller's summon. |
| You can't escape | `illageandspillage:no_escape` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Freakager | `illageandspillage:old_freakager` | H | Full | - | - | 160 hp, 5 dmg, AlwaysWatchTarget Axes FastAxes Intro Potions, shoots | Rejected | Illager raid mob or a boss's summon. |
| Magispeller | `illageandspillage:old_magispeller` | H | Full | - | - | 250 hp, 5 dmg, Clones CrossbowSpin Dispenser FangRun Heal, shoots | Rejected | Illager raid mob or a boss's summon. |
| Ragno | `illageandspillage:old_ragno` | H | Full | - | - | 160 hp, 5 dmg, AlwaysWatchTarget Burrow Charge Cough Leap | Rejected | Illager raid mob or a boss's summon. |
| Poker | `illageandspillage:poker` | H | Full | Illage and Spillage: built by a Factory | none | 6 hp, 1 dmg, FactoryMinionFollowOwner | Selected: Copper Works (Normal) | A small iron machine with cyan lights that stabs (6 hp): the factory's melee unit. |
| Preserver | `illageandspillage:preserver` | H | Full | - | - | 20 hp, TryToProtect HoldGroundAttack | Rejected | Illager raid mob or a boss's summon. |
| Ragno | `illageandspillage:ragno` | H | Code | - | - | 1 hp, 5 dmg, arm 10, Burrow Charge Cough Leap Stun | Boss | Main boss (tier 3): out of scope. |
| Sniper | `illageandspillage:sniper` | H | Full | Illage and Spillage: built by a Factory | none | 4 hp, shoots | Selected: Copper Works (Normal) | The factory's ranged unit (4 hp). |
| Spirit Hand | `illageandspillage:spirit_hand` | H | Full | - | - | 20 hp, 5 dmg, AlwaysWatchTarget | Rejected | Illager raid mob or a boss's summon. |
| Spiritcaller | `illageandspillage:spiritcaller` | H | Code | - | - | 1 hp, 5 dmg, HoldGroundAttack AlwaysWatchTarget AntiCheese ImpRise SoulLaser, shoots | Boss | Main boss (tier 3): out of scope. |
| Trick or Treat | `illageandspillage:trick_or_treat` | H | Full | - | - | 6 hp, 5 dmg | Rejected | Illager raid mob or a boss's summon. |
| Twittollager | `illageandspillage:twittollager` | H | Full | - | - | 24 hp, 5 dmg, HoldGroundAttack ChargeAtTarget StareAggressively | Rejected | Illager raid mob or a boss's summon. |

## IllagerInvasion

`IllagerInvasion-v8.0.4-1.20.1-Forge.jar`: 11 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Alchemist | `illagerinvasion:alchemist` | H | Code | - | illagerinvasion:mobs | PotionBowAttack, shoots | Rejected | Illagers: living raiders, no set is an illager fort. |
| Archivist | `illagerinvasion:archivist` | H | Code | - | illagerinvasion:mobs | EnchantAlly LevitateTargets AvoidEntity SpellcasterCastingSpell SpellcasterUseSpell | Rejected | Illagers: living raiders, no set is an illager fort. |
| Basher | `illagerinvasion:basher` | H | Code | - | illagerinvasion:illager_fort, illagerinvasion:mobs | RaiderOpenDoor Attack, shoots | Rejected | Illagers: living raiders, no set is an illager fort. |
| Firecaller | `illagerinvasion:firecaller` | H | Code | - | illagerinvasion:mobs | AvoidEntity AreaDamage ConjureSkull SpellcasterCastingSpell SpellcasterUseSpell | Rejected | Illagers: living raiders, no set is an illager fort. |
| Inquisitor | `illagerinvasion:inquisitor` | H | Code | - | illagerinvasion:mobs | Attack, shoots | Rejected | Illagers: living raiders, no set is an illager fort. |
| Invoker | `illagerinvasion:invoker` | H | Code | - | - | AvoidEntity AreaDamage CastTeleport ConjureAoeFangs ConjureFangs [miniboss tag] | Rejected | Groid miniboss; its theme matches no Delve set. |
| Marauder | `illagerinvasion:marauder` | H | Code | - | illagerinvasion:illager_fort, illagerinvasion:mobs | HatchetAttack | Rejected | Illagers: living raiders, no set is an illager fort. |
| Necromancer | `illagerinvasion:necromancer` | H | Code | - | illagerinvasion:mobs | AvoidEntity ConjureSkull SummonUndead SpellcasterCastingSpell SpellcasterUseSpell, shoots | Rejected | Illagers: living raiders, no set is an illager fort. |
| Provoker | `illagerinvasion:provoker` | H | Code | - | illagerinvasion:illager_fort, illagerinvasion:mobs | BuffAlly RangedBowAttack SpellcasterCastingSpell SpellcasterUseSpell, shoots | Rejected | Illagers: living raiders, no set is an illager fort. |
| Sorcerer | `illagerinvasion:sorcerer` | H | Code | - | illagerinvasion:mobs | AvoidEntity CastTeleport ConjureFlames SpellcasterCastingSpell SpellcasterUseSpell | Rejected | Illagers: living raiders, no set is an illager fort. |
| Surrendered | `illagerinvasion:surrendered` | H | Code | - | - | ChargeTarget LookAtTarget TrackOwnerTarget | Rejected | Illagers: living raiders, no set is an illager fort. |

## Jadens-Nether-Expansion

`Jadens-Nether-Expansion-2.3.5-groid7.jar`: 14 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Antidote | `netherexp:antidote` | N | Registry only | - | netherexp:sanctum | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Apparition | `netherexp:apparition` | H | Full | soul_sand_valley, black_ice_glaciers (w30) | netherexp:sanctum | 24 hp, 4 dmg, ApparitionWanderAround PossessGargoyleStatue MoveToBlock | Selected: Soul Sanctum (Advanced) | A ghost that enters the room's gargoyle statues and fights from them (PossessGargoyleStatueGoal). |
| Banshee | `netherexp:banshee` | H | Full | Nether Expansion | netherexp:sanctum (spawn override) | 20 hp, 6 dmg, BansheeAttack MoveTowardsRestriction | Selected: Soul Sanctum (Advanced) | Teleports and screams: Nausea, Slowness, Weakness. |
| Carcass | `netherexp:carcass` | H | Full | Nether Expansion | netherexp:sanctum | 30 hp, 5 dmg, CarcassLookAtPlayer CarcassMeleeAttack CarcassMoveTowardsTarget CarcassRandomLookAround CarcassR | Selected: Soul Sanctum (Normal) | A red, flayed skeleton that lies as a prop and reanimates after it is killed (IsReanimated, ReanimationCooldown). In the Sanctum's own files and never used by us. |
| Ecto Slab | `netherexp:ecto_slab` | H | Full | Nether Expansion | netherexp:sanctum | EctoSlabAttack EctoSlabFloat EctoSlabMove EctoSlabRandomDirection | Selected: Soul Sanctum (Normal) | A soul-fire slime whose touch levitates and confuses. |
| False Carcass | `netherexp:false_carcass` | H | Full | - | - | 20 hp, 5 dmg, CarcassLookAtPlayer CarcassMeleeAttack CarcassMoveTowardsTarget CarcassRandomLookAround CarcassR | Rejected | The Carcass's waxed decoy twin: same body, same role. |
| Grenade Effect Cloud | `netherexp:grenade_effect_cloud` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Phasmo Arrow | `netherexp:phasmo_arrow` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Shotgun Pellet | `netherexp:shotgun_pellet` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Stampede | `netherexp:stampede` | H | Full | Nether Expansion | none found | 80 hp, 8 dmg, MoveTowardsTarget ResetUniversalAngerTarget PickupItem | Selected: Soul Sanctum (Elite) | 80 hp: charges, picks things up, heals; anger spreads to its kind. |
| Vessel | `netherexp:vessel` | H | Full | soul_sand_valley, black_ice_glaciers (w30) | netherexp:sanctum, mega_fossil_campsite | 24 hp, VesselAttack | Selected: Soul Sanctum (Normal) | The Sanctum's soul-thrower (24 hp): source structure, source biome. |
| Warphopper | `netherexp:warphopper` | N | Registry only | - | - | - | Registry only | Warped Forest animal; no entity class found in the jar (registry name only). |
| Will O' Wisp | `netherexp:will_o_wisp` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Wisp | `netherexp:wisp` | N | Full | - | - | 2 hp, AvoidEntity MoveToBlock BurrowInSoulSand WispAvoidEntity WispWanderAround | Passive | Passive (2 hp), burrows in soul sand: ambience, not an enemy. |

## L_Enders_Cataclysm

`L_Enders_Cataclysm-3.31.jar`: 97 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Abyss Blast | `cataclysm:abyss_blast` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Abyss Blast Portal | `cataclysm:abyss_blast_portal` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Abyss Mine | `cataclysm:abyss_mine` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Abyss Orb | `cataclysm:abyss_orb` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Abyss Portal | `cataclysm:abyss_portal` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Amethyst Cluster | `cataclysm:amethyst_cluster_projectile` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Amethyst Crab | `cataclysm:amethyst_crab` | H | Full | underground | cataclysm:amethyst_nest | 200 hp, 13 dmg, arm 10, CrabMove CrabSmash SimpleAnimation [miniboss tag] | Selected: Magnetic Caves (Miniboss) | Groid miniboss tag. A crystal-backed cave crab (200 hp) with a burrow and a smash: the "crystalline and cave-dwelling" half of the brief. |
| Ancient Ancient Remnant | `cataclysm:ancient_ancient_remnant` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Ancient Desert Stele | `cataclysm:ancient_desert_stele` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Ancient Remnant | `cataclysm:ancient_remnant` | H | Code | - | - | 450 hp, 25 dmg, arm 12, RemnantAttack RemnantAttackMode RemnantAwaken RemnantCharge RemnantDoNothing, shoots | Boss | Main boss (tier 5): out of scope. |
| Aptrgangr | `cataclysm:aptrgangr` | H | Full | frozen biomes | cataclysm Frosted Prison (own room) | 160 hp, 18 dmg, arm 10, InternalAttack InternalMove InternalState [miniboss tag] | Selected: Frozen Prison (Miniboss) | Groid miniboss tag. The prison's giant (160 hp). |
| Ashen Breath | `cataclysm:ashen_breath` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Axe Blade | `cataclysm:axe_blade` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Bolt Strike | `cataclysm:bolt_strike` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Cindaria | `cataclysm:cindaria` | H | Code | - | cataclysm:cindaria | 60 hp, 7 dmg, CindariaMove MagicAttack InternalAttack | Rejected | Scylla's structure. |
| Clawdian | `cataclysm:clawdian` | H | Code | - | cataclysm:clawdian | 225 hp, 16 dmg, arm 12, HurtByNearestTarget InternalAttack InternalMove InternalState [miniboss tag] | Rejected | Scylla's structure (sea) miniboss. |
| Cataclysm Falling Block | `cataclysm:cm_falling_block` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Coral Bardiche | `cataclysm:coral_bardiche` | N | Registry only | - | cataclysm:deepling_brute | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Coral Golem | `cataclysm:coral_golem` | H | Code | - | - | 110 hp, 11 dmg, arm 5, CmAttack GolemGoToBeach GolemSwimUp MoveToBlock SimpleAnimation [miniboss tag] | Rejected | Sunken City miniboss. |
| Coral Spear | `cataclysm:coral_spear` | N | Registry only | - | cataclysm:deepling | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Coralssus | `cataclysm:coralssus` | H | Code | - | cataclysm:coralssus_blue, cataclysm:coralssus_red, cataclysm:coralssus_yellow | 160 hp, 10 dmg, arm 5, Coralssus_JumpPrepareAttack CoralssusswimUp InternalAttack InternalMove InternalState [miniboss tag] | Rejected | Sunken City miniboss. |
| Death Laser Beam | `cataclysm:death_laser_beam` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Deepling | `cataclysm:deepling` | H | Code | - | cataclysm:deepling | 26 hp, 4 dmg, AnimationMeleeAttack DeeplingGoToBeach DeeplingSwimUp MoveToBlock | Rejected | Sunken City, amphibious. |
| Deepling Angler | `cataclysm:deepling_angler` | H | Code | - | - | 30 hp, 4 dmg, AnimationMeleeAttack DeeplingGoToBeach DeeplingSwimUp MoveToBlock | Rejected | Sunken City. |
| Deepling Brute | `cataclysm:deepling_brute` | H | Code | - | cataclysm:deepling_brute | 60 hp, 5 dmg, arm 8, AnimationMeleeAttack DeeplingGoToBeach DeeplingSwimUp MoveToBlock | Rejected | Sunken City. |
| Deepling Priest | `cataclysm:deepling_priest` | H | Code | - | cataclysm:deepling_priest | 45 hp, 4 dmg, AnimationMeleeAttack DeeplingLight | Rejected | Sunken City. |
| Deepling Warlock | `cataclysm:deepling_warlock` | H | Code | - | - | 45 hp, 4 dmg, AnimationMeleeAttack DeeplingMagic MagicTracking SimpleAnimation | Rejected | Sunken City. |
| Dimensional Rift | `cataclysm:dimensional_rift` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Draugr | `cataclysm:draugr` | H | Full | frozen biomes | cataclysm Frosted Prison (draugr_axe, draugr_sword pieces) | 28 hp, 4 dmg, arm 3, DraugrMeleeAttack | Selected: Frozen Prison (Normal) | The Frosted Prison's inmate (28 hp): the source structure's base enemy. |
| Drowned Host | `cataclysm:drowned_host` | H | Code | - | cataclysm:octohost_sword, cataclysm:octohost_trident | 20 hp, 3 dmg, arm 2, DrownedGoToBeach DrownedGoToWater DrownedSwimUp DrownedTridentAttack MoveToBlock | Rejected | Scylla's structure. |
| Earthquake | `cataclysm:earthquake` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Elite Draugr | `cataclysm:elite_draugr` | H | Full | frozen biomes | cataclysm Frosted Prison (own piece) | 32 hp, 5 dmg, arm 3, Elite_DraugrAttack CrossBowReload CrossBowShoot Reloaded | Selected: Frozen Prison (Advanced) | Crossbow draugr with a reload you can punish (CrossBowReload/Shoot). |
| Ender Golem | `cataclysm:ender_golem` | H | Code | - | - | 150 hp, 10 dmg, arm 12, CmAttack Attack Awaken [miniboss tag] | Rejected | Ruined Citadel (End) miniboss. |
| Ender Guardian | `cataclysm:ender_guardian` | H | Code | - | - | 333 hp, 16 dmg, arm 20, Animation AttackMove Hugme PunchAttack RocketPunch, shoots | Boss | Main boss (tier 5): out of scope. |
| Ender Guardian Bullet | `cataclysm:ender_guardian_bullet` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Endermaptera | `cataclysm:endermaptera` | H | Code | - | cataclysm:ruined_citadel | 16 hp, 4 dmg, arm 6 | Rejected | Ruined Citadel (End). |
| Flame Jet | `cataclysm:flame_jet` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Flame Strike | `cataclysm:flame_strike` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Flare Bomb | `cataclysm:flare_bomb` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Hippocamtus | `cataclysm:hippocamtus` | H | Code | - | cataclysm:hippocamtus | 85 hp, 10 dmg, arm 15, ChargeAttack InternalAttack InternalMove InternalState | Rejected | Scylla's structure. |
| Ignis | `cataclysm:ignis` | H | Code | - | - | 450 hp, 14 dmg, arm 10, Animation AttackMove HurtByNearestTarget Hornzontal_Small_Swing Hornzontal_Swing | Boss | Main boss (tier 5): out of scope. |
| Ignis' Abyss Fireball | `cataclysm:ignis_abyss_fireball` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Ignis' Fireball | `cataclysm:ignis_fireball` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Ignited Berserker | `cataclysm:ignited_berserker` | H | Code | - | - | 65 hp, 7.5 dmg, arm 8, InternalAttack InternalMove InternalState | Rejected | Burning Arena (Nether, Ignis). It was an Asterion miniboss: wrong structure, wrong palette. |
| Ignited Revenant | `cataclysm:ignited_revenant` | H | Code | - | - | 80 hp, 6 dmg, arm 12, AttackMove BoneStorm Ignited_Revenant_ Shoot SimpleAnimation, shoots | Rejected | Burning Arena (Nether, Ignis). |
| Kobolediator | `cataclysm:kobolediator` | H | Full | desert | cataclysm Cursed Pyramid (own room) | 180 hp, 14 dmg, arm 10, HurtByNearestTarget InternalAttack InternalMove InternalState KobolediatorDoNothing, s [miniboss tag] | Selected: Cursed Tomb (Miniboss) | Groid miniboss tag. The pyramid's gladiator (180 hp, sleeps until woken). Belongs here and nowhere else. |
| Koboleton | `cataclysm:koboleton` | H | Full | desert | cataclysm:desert_site, desert_occupied_village, Cursed Pyramid | 25 hp, 3 dmg, AnimationMeleeAttack | Selected: Cursed Tomb (Normal) | The pyramid's own skeleton raider (fast, 25 hp; it knocks your weapon away). Named in the brief. |
| Laser Beam | `cataclysm:laser_beam` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Lava Bomb | `cataclysm:lava_bomb` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Lightning Area Effect | `cataclysm:lightning_area_effect` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Lightning Spear | `cataclysm:lightning_spear` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Lightning Storm | `cataclysm:lightning_storm` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Lionfish | `cataclysm:lionfish` | H | Code | - | - | 12 hp, 2 dmg, AnimationMeleeAttack TryFindWater | Rejected | Sunken City. |
| Lionfish's Spike | `cataclysm:lionfish_spike` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Maledictus | `cataclysm:maledictus` | H | Code | - | - | 420 hp, 13 dmg, arm 10, HurtByNearestTarget InternalAttack InternalMove InternalState MaledictusCharge | Boss | Main boss (tier 5): out of scope. |
| Mini Abyss Blast | `cataclysm:mini_abyss_blast` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Modern Remnant | `cataclysm:modern_remnant` | N | Code | - | - | 150 hp, 6 dmg, arm 5, NonTameRandomTarget OwnerHurtByTarget OwnerHurtTarget SitWhenOrderedTo | Passive | Passive, neutral or tameable; no combat case. |
| Nameless Sorcerer(W.I.P) | `cataclysm:nameless_sorcerer` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Netherite Ministrosity | `cataclysm:netherite_ministrosity` | N | Code | - | cataclysm:ministrosity | 120 hp, arm 5, InternalPetState MinistrosityDoNothing SitWhenOrderedTo | Passive | Passive, neutral or tameable; no combat case. |
| Netherite Monstrosity | `cataclysm:netherite_monstrosity` | H | Code | - | cataclysm:monstrosity | 600 hp, 25 dmg, arm 12, HurtByNearestTarget InternalAttack InternalMove InternalState MonstrosityPhaseChange | Boss | Main boss (tier 5): out of scope. |
| Octo Ink | `cataclysm:octo_ink` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Old Netherite Monstrosity | `cataclysm:old_netherite_monstrosity` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Onyx | `cataclysm:onyx` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Phantom Arrow | `cataclysm:phantom_arrow` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Phantom Halberd | `cataclysm:phantom_halberd` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Abyss Blast | `cataclysm:porta_abyss_blast` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Portal's Abyss Blast | `cataclysm:portal_abyss_blast` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
|  | `cataclysm:rage_meter` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Royal Draugr | `cataclysm:royal_draugr` | H | Full | frozen biomes | cataclysm Frosted Prison (own pieces) | 30 hp, 5 dmg, arm 5, Royal_DraugrAttack, shoots | Selected: Frozen Prison (Elite) | The prison's shielded captain (blocks, armour 5). Low health for an elite: an elite by its block. |
| Sandstorm | `cataclysm:sandstorm` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Sandstorm Projectile | `cataclysm:sandstorm_projectile` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Scylla | `cataclysm:scylla` | H | Code | - | cataclysm:scylla | 390 hp, 18 dmg, arm 12, HurtByNearestTarget InternalAttack InternalMove InternalState AnchorThrow | Boss | Main boss (tier 5): out of scope. |
| Ceraunus | `cataclysm:scylla_ceraunus` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Storm Serpent | `cataclysm:storm_serpent` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Symbiocto | `cataclysm:symbiocto` | H | Code | - | cataclysm:octohost_sword, cataclysm:octohost_trident | 16 hp, 3 dmg, CrossBowShoot | Rejected | Scylla's structure. |
| The Baby Leviathan | `cataclysm:the_baby_leviathan` | N | Code | - | - | 120 hp, 4 dmg, arm 5, OwnerHurtByTarget OwnerHurtTarget PetSimpleAnimation SitWhenOrderedTo BabyLeviathanAttac | Passive | Passive, neutral or tameable; no combat case. |
| The Harbinger | `cataclysm:the_harbinger` | H | Code | - | cataclysm:the_harbinger | 390 hp, 9 dmg, arm 12, HurtByNearestTarget RangedAttack SimpleAnimation Awaken Charge, shoots | Boss | Main boss (tier 5): out of scope. |
| The Leviathan | `cataclysm:the_leviathan` | H | Code | - | - | 400 hp, 15 dmg, arm 10, Animation HurtByNearestTarget SimpleAnimation LeviathanAbyssBlastPortalAttack Leviatha | Boss | Main boss (tier 5): out of scope. |
| The Leviathan is invincible outside of water! | `cataclysm:the_leviathan_immune` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| The Prowler | `cataclysm:the_prowler` | H | Full | overworld | the Harbinger's laboratory | 160 hp, 14 dmg, arm 10, InternalAttack InternalMove InternalState [miniboss tag] | Selected: Copper Works (Miniboss) | Groid miniboss tag. A sawblade war machine (160 hp). |
| The Watcher | `cataclysm:the_watcher` | H | Full | overworld | the Harbinger's laboratory | 25 hp, 5 dmg, arm 5, SimpleAnimation WatcherMove, shoots | Selected: Copper Works (Advanced) | A red-eyed machine drone that strafes and shoots. |
| Tidal Hook | `cataclysm:tidal_hook` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Tidal Tentacle | `cataclysm:tidal_tentacle` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Urchinkin | `cataclysm:urchinkin` | H | Code | - | cataclysm:urchinkin | 12 hp, 3 dmg | Rejected | Scylla's structure. |
| Void Howitzer | `cataclysm:void_howitzer` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Void Rune | `cataclysm:void_rune` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Void Scatter Arrow | `cataclysm:void_scatter_arrow` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Void Shard | `cataclysm:void_shard` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Void Vortex | `cataclysm:void_vortex` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Wadjet | `cataclysm:wadjet` | H | Full | desert | cataclysm Cursed Pyramid (own room) | 150 hp, 11 dmg, arm 5, InternalAttack InternalMove InternalState ChargeAttack MagicAttack, shoots [miniboss tag] | Selected: Cursed Tomb (Elite) | Groid miniboss tag, but 150 hp and a pyramid room guard in its own mod: used here as the Tomb's elite. Spear charge and sandstorm magic. |
| Water Spear | `cataclysm:water_spear` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Wave | `cataclysm:wave` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Wither Homing Missile | `cataclysm:wither_homing_missile` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Wither Howitzer | `cataclysm:wither_howitzer` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Wither Missile | `cataclysm:wither_missile` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Wither Smoke | `cataclysm:wither_smoke_effect` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| You can't escape | `cataclysm:you_cant_escape` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |

## legendarymonsters

`legendarymonsters-2.2.4 MC 1.20.1.jar`: 37 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Ambusher | `legendary_monsters:ambusher` | H | Full | Legendary Monsters | legendary_monsters:ancient_stronghold | 50 hp, 8 dmg, arm 6, EnumRingBehavior IAttack IMove, shoots | Selected: Stone Labyrinth (Advanced) | A spiked slab that lies in the floor of an ancient stronghold and bites (50 hp): a ruin's own trap creature. |
| Ancient Guardian | `legendary_monsters:ancient_guardian` | H | Code | - | legendary_monsters:ancient_stronghold, legendary_monsters:ancient_stronghold_old | 170 hp, 20 dmg, arm 13, EnumRingBehavior IAttack IMove IState, shoots | Boss | Main boss (tier 1): out of scope. |
| Annihilation Pursuer | `legendary_monsters:annihilation_pursuer` | H | Code | - | legendary_monsters:space_station, legendary_monsters:space_station_main, legendary_monster | 210 hp, 10 dmg, arm 13, Buckshot EnumRingBehavior IAttack IMove IState | Boss | Main boss (tier 3): out of scope. |
| Beheaded Knight | `legendary_monsters:beheaded_knight` | H | Full | Legendary Monsters | collapsed_kingdom dungeon | 195 hp, 10 dmg, arm 14, BHGrabAndThrow BHSynergyState EnumRingBehavior GhostUppercut IAttack [miniboss tag] | Selected: Draugr Barrow (Miniboss) | Groid miniboss tag. Grab-and-throw and a ghost uppercut (BHGrabAndThrow, GhostUppercut): a headless burial guardian. |
| Bomb | `legendary_monsters:bomb` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Bomber | `legendary_monsters:bomber` | H | Code | desert (w75) | legendary_monsters:ruined_pyramid | BomberSwell | Selected: Cursed Tomb (Advanced) | A sand-coloured bomber that swells and bursts (BomberSwellGoal), native to a ruined pyramid. |
| Chorusling | `legendary_monsters:chorusling` | H | Full | end_highlands,end_midlands,small_end_islands w3 | legendary_monsters:ancient_tower_remains, legendary_monsters:space_station, legendary_mons | 70 hp, 5 dmg, arm 6, ChoruslingAttack EnumRingBehavior, shoots | Rejected | End. |
| Cumulonimbus | `legendary_monsters:cloud_golem` | H | Code | - | legendary_monsters:cloudy_temple, legendary_monsters:cloudy_temple_arena | 350 hp, arm 10, EnumRingBehavior Laser MultipleHit IAttack IMove, shoots | Boss | Main boss (tier 3): out of scope. |
| Cloud Golem | `legendary_monsters:dark_cloud_golem` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Dune Sentinel | `legendary_monsters:dune_sentinel` | H | Code | - | legendary_monsters:ruined_pyramid | 170 hp, 16 dmg, arm 16, BigCannonAttack BigCannonShoot, shoots | Boss | Tier 3 boss. It was a Tomb family mob and elite. |
| Chorusent | `legendary_monsters:endersent` | H | Code | - | legendary_monsters:ancient_tower_remains | 200 hp, 16 dmg, arm 10, EnumRingBehavior IAttack IMove IState, shoots | Boss | Main boss (tier 3): out of scope. |
| Flame Drifter | `legendary_monsters:flame_drifter` | H | Code | - | legendary_monsters:space_station, legendary_monsters:space_station_part1, legendary_monste | 60 hp, 10 dmg, arm 8, EnumRingBehavior IAttack IMove | Rejected | Space station (End). |
| Flameborn Guard | `legendary_monsters:flameborn_guard` | H | Full | - | legendary_monsters:space_station, legendary_monsters:space_station_main, legendary_monster | 60 hp, 10 dmg, arm 8, EnumRingBehavior FlamebornGuardBlock IAttack IMove IState | Rejected | Space station (End). |
| Flameborn Warrior | `legendary_monsters:flameborn_warrior` | H | Full | - | legendary_monsters:space_station_main, legendary_monsters:space_station_part1, legendary_m | 50 hp, 10 dmg, arm 4, EnumRingBehavior IAttack IMove IState | Rejected | Space station (End). |
| Fractured | `legendary_monsters:fractured` | H | Full | - | legendary_monsters:collapsed_kingdom_arena, legendary_monsters:collapsed_kingdom_dungeon1, | 40 hp, 11 dmg, arm 10, EnumRingBehavior IAttack IMove | Rejected | Collapsed Kingdom; cyan crystal ghost. Good model; no set is crystal-haunted (nearest: Magnetic, but it is a ghost). |
| Fractured Apostle | `legendary_monsters:fractured_apostle` | H | Full | - | legendary_monsters:collapsed_kingdom_arena, legendary_monsters:collapsed_kingdom_dungeon17 | 50 hp, 11 dmg, arm 10, EnumRingBehavior IAttack IMove IState | Rejected | Collapsed Kingdom; red-and-gold crystal priest. No set fits. |
| Frostbitten Golem | `legendary_monsters:frostbitten_golem` | H | Code | - | legendary_monsters:frostbitten_temple, legendary_monsters:frostbitten_temple2 | 220 hp, 16 dmg, arm 10, EnumRingBehavior IAttack IMove IState, shoots | Boss | Tier 2 boss. It was Frozen's elite, miniboss and boss at once. |
| Guard | `legendary_monsters:guard` | H | Full | - | - | 140 hp, 18 dmg, arm 14, EnumRingBehavior FollowOwner ILookingTamableMobState ITamableMobAttack ITamableMobMove | Rejected | Tameable. |
| Haunted Guard | `legendary_monsters:haunted_guard` | H | Full | - | legendary_monsters:collapsed_kingdom_arena, legendary_monsters:collapsed_kingdom_dungeon1, | 50 hp, 11 dmg, arm 10, EnumRingBehavior IAttack IMove IState, shoots | Rejected | Collapsed Kingdom. Was the Keep's defender: white-and-purple ghost armour, not sculk. The Haunted Knight (its parrying sibling) is used in the Barrow; one of the pair is enough. |
| Haunted Knight | `legendary_monsters:haunted_knight` | H | Code | Legendary Monsters | legendary_monsters:collapsed_kingdom | 50 hp, 11 dmg, arm 5, EnumRingBehavior IAttack IMove IState KnightParryFrame | Selected: Draugr Barrow (Elite) | A ghost in plate that parries (KnightParryGoal, a parry frame): punishes button-mashing. |
| Hovering Hurricane | `legendary_monsters:hovering_hurricane` | H | Full | - | legendary_monsters:cloudy_temple_arena, legendary_monsters:cloudy_temple_part1, legendary_ | 30 hp, 6 dmg, arm 5, EnumRingBehavior StratlingAttack IAttack IMove | Rejected | Cloud temple (sky). |
| Ice Spike | `legendary_monsters:ice_spike` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Knight | `legendary_monsters:knights_armor` | H | Code | - | - | 120 hp, 18 dmg, arm 14, EnumRingBehavior FollowOwner ILookingTamableMobState ITamableMobAttack ITamableMobMove | Rejected | Tameable. |
| Lava Eater | `legendary_monsters:lava_eater` | H | Full | - | legendary_monsters:lava_eater_spawn, legendary_monsters:lava_eater_spawn2 | 170 hp, 11 dmg, arm 15, EnumRingBehavior IAttack IMove IState Flamethrower, shoots [miniboss tag] | Rejected | Lava-lake miniboss; no set has a lava lake. |
| Mossy Golem | `legendary_monsters:mossy_golem` | H | Full | - | - | 60 hp, 16 dmg, arm 6, EnumRingBehavior FollowOwner ILookingTamableMobState ITamableMobAttack ITamableMobMove,  | Rejected | Tameable golem you repair and keep. Would suit Stone Labyrinth by look, but it is an ally mob. |
| Overgrown Colossus | `legendary_monsters:overgrown_colossus` | H | Code | - | legendary_monsters:mossy_temple | 170 hp, 14 dmg, arm 10, EnumRingBehavior IAttack IMove IState, shoots | Boss | Main boss (tier 1): out of scope. |
| Possessed Paladin | `legendary_monsters:posessed_paladin` | H | Code | - | legendary_monsters:collapsed_kingdom_arena | 400 hp, 15 dmg, arm 12, Alerted EnumRingBehavior DoubleSlashSlamAttack FinisherAttack FlipSmash | Boss | Main boss (tier 4): out of scope. |
| Resurrected Knight | `legendary_monsters:resurrected_knight` | H | Code | - | legendary_monsters:collapsed_kingdom_dungeon11, legendary_monsters:collapsed_kingdom_part3 | 190 hp, 10 dmg, arm 12, EnumRingBehavior IAttack IMove IState RSAlertedState [miniboss tag] | Rejected | Miniboss tag; Collapsed Kingdom. Works only beside the Beheaded Knight (RSSynergy); one miniboss of that pair is enough. |
| Shulker Mimic | `legendary_monsters:shulker_mimic` | H | Code | - | legendary_monsters:shulker_tower, legendary_monsters:shulker_tower_new_old, legendary_mons | 200 hp, 12 dmg, arm 15, EnumRingBehavior FireworkGrab IAttack IMove IState | Boss | Main boss (tier 3): out of scope. |
| Skeletosaurus | `legendary_monsters:skeletosaurus` | H | Full | soul_sand_valley (w0.5) | skeletosaurus_nest | 150 hp, 13 dmg, arm 15, EnumRingBehavior IAttack IMove IState [miniboss tag] | Selected: Soul Sanctum (Miniboss) | Groid miniboss tag. A fossil that walks; its own mod puts it in the Soul Sand Valley, not the desert we had it in. |
| Skeloraptor | `legendary_monsters:skeloraptor` | N | Full | - | - | 60 hp, 2 dmg, arm 10, EnumRingBehavior FollowOwner ILookingTamableMobState ITamableMobAttack ITamableMobState | Passive | Tameable (revived from a fossil), not hostile by default. It was a Tomb skirmisher. |
| Spiky Worm | `legendary_monsters:spiky_bug` | H | Code | - | legendary_monsters:ancient_stronghold | 7 hp, 3 dmg, arm 6, SpikeBugAttack | Rejected | Ancient Stronghold vermin (7 hp); the Ambusher already covers that structure. |
| Stratling | `legendary_monsters:stratling` | H | Full | - | legendary_monsters:cloudy_temple_mini1, legendary_monsters:cloudy_temple_mini2, legendary_ | 30 hp, 6 dmg, arm 5, EnumRingBehavior IAttack IMove StratlingAttack | Rejected | Cloud temple (sky). |
| The Obliterator | `legendary_monsters:the_obliterator` | H | Code | - | - | 550 hp, 6 dmg, arm 14, Ambush AmbushLonger AmbushSwap ArmBlock BombShoot | Boss | Main boss (tier 5): out of scope. |
| Wandering Eye | `legendary_monsters:wandering_eye` | H | Full | - | legendary_monsters:space_station_main, legendary_monsters:space_station_part1, legendary_m | 30 hp, 10 dmg, arm 7, EnumRingBehavior IAttack IMove IState | Rejected | Space station (End). |
| Warped Fungussus | `legendary_monsters:warped_fungussus` | H | Full | - | legendary_monsters:warped_fungussus_nest | 100 hp, 7 dmg, arm 10, Warped_FungussusAttack | Rejected | Warped Forest. |
| Withered Abomination | `legendary_monsters:withered_abomination` | H | Full | Nether | legendary_monsters:soul_fortress_remains | 190 hp, 15 dmg, arm 12, EnumRingBehavior IAttack IMove IState [miniboss tag] | Selected: Soul Sanctum (Miniboss) | Groid miniboss tag. The soul fortress's guardian (190 hp). |

## legionary

`legionary-1.0.1-forge-1.20.1.jar`: 3 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Petrified Unbreakable | `legionary:petrified_unbreakable` | H | Code | - | legionary:arena, legionary:bastion_arena_1 | 400 hp, shoots | Rejected | No set fits its look or habitat. |
| The Unbreakable | `legionary:unbreakable` | H | Code | - | - | 400 hp, 14 dmg, arm 5 | Boss | Main boss (tier 3): out of scope. |
| Wheel of Death | `legionary:wheel_of_death` | H | Code | Legionary | the Unbreakable's arena | 64 hp | Selected: Copper Works (Advanced) | A spiked wheel that bounces round the room (64 hp, no attack of its own: contact): a moving gear. |

## lootr

`lootr-forge-1.20-0.7.35.94.jar`: 1 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Minecart with Chest | `lootr:lootr_minecart` | N | Code | - | - | - | Passive | Passive, neutral or tameable; no combat case. |

## lost_aether_content

`lost_aether_content-1.20.1-1.2.3.jar`: 4 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Aerwhale King | `lost_aether_content:aerwhale_king` | H | Code | - | - | 500 hp, 15 dmg, ChargeTarget DoNothing RunIdleCourse ShootTarget SpreadFog | Boss | Main boss (tier 3): out of scope. |
| Cloud Ball | `lost_aether_content:cloud_shot` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Falling Rock | `lost_aether_content:falling_rock` | H | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Zephyroo | `lost_aether_content:zephyroo` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |

## majruszs-difficulty

`majruszs-difficulty-forge-1.20.1-1.9.10.jar`: 6 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Cerberus | `majruszsdifficulty:cerberus` | H | Registry only | #is_nether w1 | - |  [miniboss tag] | Not a mob | Miniboss tag; Nether. |
| Creeperling | `majruszsdifficulty:creeperling` | H | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Cursed Armor | `majruszsdifficulty:cursed_armor` | H | Registry only | overworld (not deep dark) | - | - | Not a mob | Animated armour: right for a barrow or crypt, but its class did not resolve in the audit and its model was not seen. Candidate. |
| Giant | `majruszsdifficulty:giant` | H | Registry only | - | - |  [miniboss tag] | Not a mob | Miniboss tag. |
| Illusioner | `majruszsdifficulty:illusioner` | H | Registry only | overworld (not deep dark) | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Tank | `majruszsdifficulty:tank` | H | Registry only | overworld (not deep dark) | - |  [miniboss tag] | Not a mob | Miniboss tag; class not resolved. |

## MARRelics

`MARRelics-1.20.1-1.0.1.jar`: 2 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Blade of Seth | `marrelics:seth_blade_stuck` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Shadow | `marrelics:shadow` | H | Code | - | - | FollowOwner ProtectOwner ShadowQuarry | Rejected | No set fits its look or habitat. |

## metus_oblita

`metus_oblita-1.1.6(alpha)-forge-1.20.1.jar`: 35 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Alchemical Reactor Smoke Entity | `metus_oblita:alchemical_reactor_smoke_entity` | H | Registry only | - | - | 100 hp, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Arataurus | `metus_oblita:arataurus` | H | Code | - | - | 40 hp, 4 dmg, FollowOwner | Rejected | Blood-occult mod with its own story; no set. |
| Brutehound | `metus_oblita:brutehound` | H | Code | - | - | 100 hp, 12 dmg, arm 4, FollowOwner LeapAtTarget OwnerHurtByTarget OwnerHurtTarget | Rejected | Blood-occult mod with its own story; no set. |
| Cruor Laser Marker Entity | `metus_oblita:cruor_laser_marker_entity` | H | Registry only | - | - | 10 hp | Not a mob | Projectile, effect, part or vehicle. |
| Curatrix | `metus_oblita:curatrix` | H | Code | - | - | 100 hp, 4 dmg, arm 2, RangedAttack FollowOwner OwnerHurtByTarget OwnerHurtTarget | Rejected | Blood-occult mod with its own story; no set. |
| Devolved | `metus_oblita:devolved` | H | Code | - | - | 15 hp, 4 dmg, arm 2 | Rejected | Blood-occult mod with its own story; no set. |
| Dungeon Maker Small 1 | `metus_oblita:dungeon_maker_small_1` | N | Code | - | metus_oblita:smallruinsgenerator1 | 100 hp, 3 dmg, shoots | Passive | Passive, neutral or tameable; no combat case. |
| Dungeon Maker Tiny Randomized | `metus_oblita:dungeon_marker_tiny_randomized` | N | Registry only | - | metus_oblita:ruinstinyrandom | 100 hp, 3 dmg, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Flaw | `metus_oblita:failure_small` | H | Code | - | - | 40 hp, 6 dmg, arm 2, FollowOwner LeapAtTarget OwnerHurtByTarget OwnerHurtTarget | Rejected | Blood-occult mod with its own story; no set. |
| Flayer | `metus_oblita:flayer` | H | Code | - | - | 200 hp, 4 dmg, arm 32, FollowOwner OwnerHurtByTarget OwnerHurtTarget | Rejected | Blood-occult mod with its own story; no set. |
| Gatherer Servus | `metus_oblita:gatherer_servus` | H | Code | - | - | 30 hp, 5 dmg, arm 2 | Rejected | Blood-occult mod with its own story; no set. |
| Gorespawn Knight | `metus_oblita:gorespawn_knight` | H | Code | - | - | 40 hp, 5 dmg, arm 5 | Rejected | Blood-occult mod with its own story; no set. |
| Homunculus | `metus_oblita:homunculus` | H | Code | - | - | 10 hp, 2 dmg | Rejected | Blood-occult mod with its own story; no set. |
| Immolar | `metus_oblita:immolar` | H | Code | - | - | 100 hp, 8 dmg, arm 2, FollowOwner OwnerHurtByTarget OwnerHurtTarget | Rejected | Blood-occult mod with its own story; no set. |
| Incarnation | `metus_oblita:incarnation` | H | Code | any biome | - | 250 hp, 16 dmg, arm 10 [miniboss tag] | Rejected | Groid miniboss; its theme matches no Delve set. |
| Incarnation Daytime Spawner Entity | `metus_oblita:incarnation_daytime_spawner_entity` | N | Registry only | any biome | - | 10 hp, 3 dmg | Not a mob | Projectile, effect, part or vehicle. |
| Juggernaut | `metus_oblita:juggernaut` | H | Code | - | - | 500 hp, 20 dmg, arm 8 [miniboss tag] | Rejected | Groid miniboss; its theme matches no Delve set. |
| Predator Specter | `metus_oblita:predator_specter` | H | Code | - | - | 30 hp, 1 dmg, arm 2 | Rejected | A ghost that shoots; occult red-grey, not soul blue. |
| Empowered Predator Specter | `metus_oblita:predator_specter_empowered` | H | Code | - | - | 50 hp, 1 dmg, arm 6 | Rejected | Blood-occult mod with its own story; no set. |
| Rankle | `metus_oblita:rankle` | H | Code | - | - | 10 hp, 4 dmg, arm 4, FollowMob | Rejected | Blood-occult mod with its own story; no set. |
| Ritual Marker | `metus_oblita:ritual_marker` | H | Registry only | - | - | 10 hp, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Ritual Marker Target | `metus_oblita:ritual_marker_target` | H | Registry only | - | - | 10 hp, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Sacraphague | `metus_oblita:sacraphague` | H | Code | - | - | 60 hp, 7 dmg, arm 6 | Rejected | Blood-occult mod with its own story; no set. |
| Servus Carnis | `metus_oblita:servus_carnis` | H | Code | - | - | 30 hp, 5 dmg, arm 2, FollowOwner OwnerHurtByTarget OwnerHurtTarget | Rejected | Blood-occult mod with its own story; no set. |
| Servus Colossus | `metus_oblita:servus_colossus` | H | Code | - | - | 400 hp, 16 dmg, arm 6 [miniboss tag] | Rejected | Groid miniboss; its theme matches no Delve set. |
| Demontouched | `metus_oblita:servus_daemonium` | H | Code | - | - | 50 hp, 7 dmg, arm 4 | Rejected | Blood-occult mod with its own story; no set. |
| Demontouched | `metus_oblita:servus_daemonium_complete` | H | Code | - | - | 100 hp, 10 dmg, arm 8 | Rejected | Blood-occult mod with its own story; no set. |
| Shroud Of Intrusion Portal | `metus_oblita:shroud_of_intrusion_portal` | H | Registry only | - | - | 50 hp, 5 dmg, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Swarm | `metus_oblita:swarm_big` | H | Code | - | - | 30 hp, 3 dmg, FollowMob | Rejected | Blood-occult mod with its own story; no set. |
| Swarm | `metus_oblita:swarm_medium` | H | Code | - | - | 20 hp, 2 dmg, FollowMob | Rejected | Blood-occult mod with its own story; no set. |
| Swarm | `metus_oblita:swarm_small` | H | Code | - | - | 10 hp, 1 dmg, FollowMob | Rejected | Blood-occult mod with its own story; no set. |
| Vicious | `metus_oblita:vicious` | H | Code | any biome | - | 60 hp, 8 dmg, arm 4 | Rejected | Blood-occult demon: its own story, no set. |
| Vicious Daytime Spawner Entity | `metus_oblita:vicious_daytime_spawner_entity` | N | Registry only | any biome | - | 10 hp, 3 dmg | Not a mob | Projectile, effect, part or vehicle. |
| Vicious | `metus_oblita:vicious_minion` | H | Code | - | - | 40 hp, 8 dmg, arm 4 | Rejected | Blood-occult mod with its own story; no set. |
| Wild Spirit | `metus_oblita:wild_spirit` | H | Code | - | - | 10 hp, 1 dmg, shoots | Rejected | Blood-occult mod with its own story; no set. |

## minecraft

`minecraft`: 2 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Husk | `minecraft:husk` | H | Code | desert | desert pyramids, villages | - | Selected: Cursed Tomb (Normal) | The desert dead; Hunger on hit. |
| Stray | `minecraft:stray` | H | Code | frozen biomes | none | - | Selected: Frozen Prison (Normal) | Slowing arrows; the vanilla frozen dead. |

## mobcompack

`mobcompack-0.0.3.9-1.20.1.jar`: 3 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Arrow of Chomping | `mobcompack:arrow_of_chomping_entity` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Crystalline Slime | `mobcompack:crystallineslime` | H | Full | - | - | 4 hp, 3 dmg | Rejected | Magenta crystal slime; wrong colour for Magnetic. |
| Jawbreaker | `mobcompack:jawbreaker` | H | Full | - | - | 40 hp, 5 dmg, JawsRandomDirection JawsTargeting | Rejected | No set fits its look or habitat. |

## More Critters

`More Critters 1.4.3.jar`: 104 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Amalgam | `more_critters:amalgam` | H | Full | More Critters (no biome spawn found) | none | 30 hp, 6 dmg | Selected: Toxic Caves (Advanced) | A zombie, a skeleton and a creeper fused in one body: the "mutated anatomy" the brief asks for, already modelled. |
| Custodian | `more_critters:ancient_custodian` | H | Full | - | more_critters:custodian_base | 150 hp, 3 dmg, shoots | Rejected | The Custodian's dormant statue form. |
| Ancient Skeleton | `more_critters:ancient_skeleton` | H | Full | - | more_critters:mightshroom_burial3 | 50 hp, 3 dmg, shoots | Rejected | A museum exhibit prop (its sounds are "place" and "hurt"); not a fighter. |
| Ancient Skeleton Exhibit | `more_critters:ancient_skeleton_exhibit` | H | Code | - | - | 50 hp, 3 dmg, shoots | Rejected | Surface, ocean or novelty critter; no set. |
| Armossillo | `more_critters:armossillo` | N | Code | lush_caves w4 | - | 35 hp, 3 dmg | Passive | Passive, neutral or tameable; no combat case. |
| Avoider | `more_critters:avoider` | N | Code | deep_ocean,ocean w5 | - | 10 hp, 3 dmg, AvoidEntity | Passive | Passive, neutral or tameable; no combat case. |
| Avoider Fry | `more_critters:avoider_fry` | H | Code | - | - | 3 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Baby Armossillo | `more_critters:baby_armossillo` | H | Code | - | - | 6 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Bunbug | `more_critters:baby_bunbug` | H | Code | - | - | 3 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Balloon Rat | `more_critters:balloon_rat` | N | Code | badlands,eroded_badlands,wooded_badlands w10 | - | 25 hp, 3 dmg, FollowOwner OwnerHurtByTarget OwnerHurtTarget | Passive | Passive, neutral or tameable; no combat case. |
| Iropod | `more_critters:black_iropod` | H | Code | - | - | 35 hp, 3 dmg, arm 5 | Rejected | Surface, ocean or novelty critter; no set. |
| Blubberfish | `more_critters:blubberfish` | N | Code | deep_lukewarm_ocean w25 | - | 5 hp, 3 dmg | Passive | Passive, neutral or tameable; no combat case. |
| Blubberfish Fry | `more_critters:blubberfish_fry` | H | Code | - | - | 3 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Bomb Jelly | `more_critters:bomb_jelly` | H | Code | deep_lukewarm_ocean,deep_ocean w5 | - | 10 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Bomb Jelly | `more_critters:bomb_jelly_large` | H | Code | - | - | 10 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Bomb Jelly | `more_critters:bomb_jelly_medium` | H | Code | - | - | 7 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Bomb Jelly | `more_critters:bomb_jelly_small` | H | Code | - | - | 5 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Bouncelizard | `more_critters:bouncelizard` | N | Code | jungle,sparse_jungle w15 | more_critters:hanging_garden_of_bouncelizards | 10 hp | Passive | Passive, neutral or tameable; no combat case. |
| Blood Bubble | `more_critters:bubble_entity` | H | Registry only | - | - | 1 hp, 3 dmg, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Bunbug | `more_critters:bunbug` | N | Code | desert w1 | more_critters:bunbug_farm | 7 hp, 3 dmg | Passive | Passive, neutral or tameable; no combat case. |
| Carrybug | `more_critters:carrybug` | H | Full | - | more_critters:collector_wagon_badlands, more_critters:collector_wagon_cave, more_critters: | 35 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Carrybug | `more_critters:carrybug_no_saddle` | H | Code | - | - | 35 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Chattering Teeth | `more_critters:chattering_teeth` | H | Code | - | - | 10 hp, 3 dmg, shoots | Rejected | Surface, ocean or novelty critter; no set. |
| Corpse Captain | `more_critters:corpse_captain` | H | Full | - | more_critters:corpse_crew_ship, more_critters:ghost_ship_large, more_critters:ghost_ship_m | 65 hp, 3 dmg | Rejected | Ghost-ship pirate crew. |
| Corpse Crew | `more_critters:corpse_crew` | H | Code | - | - | 10 hp, 3 dmg | Rejected | Ghost-ship pirate crew. |
| Corpse Lookout | `more_critters:corpse_lookout` | H | Code | - | more_critters:ghost_ship_large, more_critters:ghost_ship_medium, more_critters:ghost_ship_ | 30 hp, 3 dmg | Rejected | Ghost-ship pirate crew. |
| Corpse Mate | `more_critters:corpse_mate` | H | Code | - | more_critters:corpse_crew_ship, more_critters:ghost_ship_large, more_critters:ghost_ship_m | 25 hp | Rejected | Ghost-ship pirate crew. |
| Corpse Parrot | `more_critters:corpse_parrot` | H | Code | - | more_critters:corpse_crew_ship, more_critters:ghost_ship_large, more_critters:ghost_ship_m | 10 hp, 3 dmg | Rejected | Ghost-ship pirate crew. |
| Corpse Quartermaster | `more_critters:corpse_quartermaster` | H | Full | - | more_critters:corpse_crew_ship, more_critters:ghost_ship_large, more_critters:ghost_ship_m | 20 hp, 3 dmg | Rejected | Ghost-ship pirate crew. |
| Corpse Tank | `more_critters:corpse_tank` | H | Code | - | more_critters:corpse_crew_ship, more_critters:ghost_ship_large, more_critters:ghost_ship_m | 50 hp, 5 dmg | Rejected | Ghost-ship pirate crew. |
| Creeblossom | `more_critters:creeblossom` | H | Code | - | - | 5 hp, 5 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Critter Atlas Model | `more_critters:critter_atlas_model` | H | Code | - | - | 10 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Critter Eater | `more_critters:critter_eater` | H | Code | - | - | 35 hp, 10 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Cubefrog | `more_critters:cubefrog` | H | Code | - | - | 3 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Custodian | `more_critters:custodian` | H | Full | More Critters: ancient cities | Ancient City (wakes from an Ancient Custodian statue) | 150 hp, 3 dmg, shoots | Selected: Ancient Keep (Elite) | A deepslate-and-sculk machine (150 hp) that opens, charges a laser and fires (custodian_lazer, laser_shoot_warden): an actual Ancient City guardian we had never used. |
| Dominic | `more_critters:dominic` | H | Code | - | - | 3 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Dripper | `more_critters:dripper` | H | Full | dripstone_caves w20 | - | 20 hp, 3 dmg | Rejected | Dripstone hopper: could suit Magnetic, weak (20 hp, jump only). |
| Dunger | `more_critters:dunger` | H | Code | - | - | 3 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Echo | `more_critters:echo` | H | Code | - | - | 10 hp, 3 dmg, shoots | Rejected | Surface, ocean or novelty critter; no set. |
| Evolite Maw | `more_critters:evolite_maw` | H | Code | - | - | 10 hp, 3 dmg, shoots | Rejected | Surface, ocean or novelty critter; no set. |
| Evolutioner | `more_critters:evolutioner` | H | Code | - | more_critters:evolutioner_tower | 50 hp, 3 dmg | Rejected | An illager that transforms critters. |
| Expy | `more_critters:expy` | H | Code | - | - | 3 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Flarg | `more_critters:flarg` | H | Code | - | - | 3 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Flying Ooze Rod | `more_critters:flying_ooze_rod` | H | Code | - | - | 10 hp, 3 dmg, shoots | Rejected | Surface, ocean or novelty critter; no set. |
| Fresnoid | `more_critters:fresnoid` | H | Code | - | - | 3 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Frightshroom | `more_critters:frightshroom` | H | Full | - | - | 150 hp, 8 dmg | Rejected | Mushroom giant (150 hp); no fungal set. |
| Fungal Zombie | `more_critters:fungal_zombie` | H | Full | - | - | 15 hp, 3 dmg | Rejected | 15 hp plain zombie with a cap. |
| Gillmunch | `more_critters:gillmunch` | H | Code | - | - | 3 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Gravedigger | `more_critters:gravedigger` | H | Full | any biome | more_critters:abandoned_mine | 10 hp, 3 dmg, AvoidEntity | Rejected | Surface, ocean or novelty critter; no set. |
| Heal Echo | `more_critters:heal_echo` | H | Registry only | - | - | 10 hp, 3 dmg, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Iropod | `more_critters:iropod` | N | Code | deep_frozen_ocean,deep_cold_ocean,frozen_ocean,cold_ocean w5 | - | 35 hp, 3 dmg, arm 5 | Passive | Passive, neutral or tameable; no combat case. |
| Jelly Torpedo | `more_critters:jelly_torpedo` | H | Code | - | - | 1 hp, 3 dmg, shoots | Rejected | Surface, ocean or novelty critter; no set. |
| Kelpire | `more_critters:kelpire` | H | Code | deep_lukewarm_ocean,lukewarm_ocean w10 | - | 50 hp, 7 dmg, OwnerHurtByTarget OwnerHurtTarget | Rejected | Surface, ocean or novelty critter; no set. |
| Echo | `more_critters:large_echo` | H | Registry only | - | - | 10 hp, 3 dmg, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Mangotrice | `more_critters:mangotrice` | H | Code | - | - | 3 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Mightshroom | `more_critters:mightshroom` | H | Full | - | - | 200 hp, 5 dmg | Rejected | Mushroom giant; no fungal set. |
| Mightshroom Echo | `more_critters:mightshroom_echo` | H | Registry only | - | - | 10 hp, 3 dmg, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Bouncelizard Atlas Model | `more_critters:model_1` | H | Registry only | - | - | 10 hp, 3 dmg | Not a mob | Projectile, effect, part or vehicle. |
| Mightshroom Atlas Model | `more_critters:model_10` | H | Registry only | - | - | 10 hp, 3 dmg | Not a mob | Projectile, effect, part or vehicle. |
| Iropod Atlas Model | `more_critters:model_13` | H | Registry only | - | - | 10 hp, 3 dmg | Not a mob | Projectile, effect, part or vehicle. |
| Kelpire Atlas Model | `more_critters:model_15` | H | Registry only | - | - | 10 hp, 3 dmg | Not a mob | Projectile, effect, part or vehicle. |
| Nauticrawl Atlas Model | `more_critters:model_16` | H | Registry only | - | - | 10 hp, 3 dmg | Not a mob | Projectile, effect, part or vehicle. |
| Shadelet Atlas Model | `more_critters:model_17` | H | Registry only | - | - | 10 hp, 3 dmg | Not a mob | Projectile, effect, part or vehicle. |
| Nervoid Atlas Model | `more_critters:model_19` | H | Registry only | - | - | 10 hp, 3 dmg | Not a mob | Projectile, effect, part or vehicle. |
| Balloon Rat Atlas Model | `more_critters:model_7` | H | Registry only | - | - | 10 hp, 3 dmg | Not a mob | Projectile, effect, part or vehicle. |
| Shimmerwing Atlas Model | `more_critters:model_9` | H | Registry only | - | - | 10 hp, 3 dmg | Not a mob | Projectile, effect, part or vehicle. |
| Mori Roots | `more_critters:mori_roots` | H | Code | - | - | 50 hp, 3 dmg, shoots | Rejected | Surface, ocean or novelty critter; no set. |
| Mothkid | `more_critters:mothkid` | H | Code | - | - | 3 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Nauticrawl | `more_critters:nauticrawl` | H | Code | warm_ocean w6 | more_critters:burried_nauticrawl, more_critters:nauticrawl_pillars | 50 hp, 5 dmg | Rejected | A diving-helmet crab in brass. Considered for Copper; it is a swimmer (its effect is "swimmer") and fights poorly on land. |
| Nervoid | `more_critters:nervoid` | H | Code | - | - | 30 hp, 3 dmg | Rejected | A purple brain-stem; no set. |
| Nightshroom | `more_critters:nightshroom` | H | Full | - | - | 150 hp, 8 dmg, FollowOwner OwnerHurtByTarget OwnerHurtTarget | Rejected | Surface, ocean or novelty critter; no set. |
| Olmer | `more_critters:olmer` | H | Code | - | - | 3 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Opalcrab | `more_critters:opalcrab` | H | Code | - | - | 3 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Pink Monster | `more_critters:pink_monster` | H | Code | - | - | 10 hp, 3 dmg, shoots | Rejected | Surface, ocean or novelty critter; no set. |
| Piranheed | `more_critters:piranheed` | H | Code | - | - | 3 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Plainswyrm | `more_critters:plainswyrm` | H | Code | - | - | 3 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Ramchu | `more_critters:ramchu` | H | Code | any biome | - | 20 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Ramchu Fry | `more_critters:ramchu_fry` | H | Code | - | - | 3 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Resin Puddle | `more_critters:resin_puddle` | H | Code | - | - | 10 hp, 3 dmg, shoots | Rejected | Surface, ocean or novelty critter; no set. |
| Rollball | `more_critters:rollball` | H | Code | - | - | 3 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Rot Zombie | `more_critters:rot_zombie` | H | Code | - | - | 10 hp, 3 dmg | Rejected | 10 hp; the Rotten Zombie is the better rot. |
| Scowl | `more_critters:scowl` | H | Code | - | - | 3 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Shadelet | `more_critters:shadelet` | H | Code | dark_forest w15 | - | 10 hp, AvoidEntity, shoots | Rejected | Surface, ocean or novelty critter; no set. |
| Shimmerwing | `more_critters:shimmerwing` | H | Code | end_barrens,end_highlands,end_midlands,small_end_islands w1 | - | 7 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Shimmerworm | `more_critters:shimmerworm` | H | Code | - | - | 3 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| ShockCube | `more_critters:shock_cube` | H | Full | More Critters (no biome spawn found) | none | 10 hp, 3 dmg, shoots | Selected: Magnetic Caves (Advanced) | A hollow cyan cube that throws you about with shocks. |
| ShockCube | `more_critters:shock_cube_small` | H | Code | - | - | 10 hp, 3 dmg, shoots | Rejected | Surface, ocean or novelty critter; no set. |
| Shriekbat | `more_critters:shriekbat` | H | Full | caves outside the Alex's Caves biomes | none | 6 hp, 3 dmg | Selected: Ancient Keep (Normal) | A bat whose shriek is its attack (shriekbat_shriek particle, teleport dodge): sound as a weapon belongs with sculk. |
| Slash Effect | `more_critters:slash_effect` | H | Registry only | - | - | 10 hp, 3 dmg, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Heal Echo | `more_critters:small_heal_echo` | H | Registry only | - | - | 10 hp, 3 dmg, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Snek | `more_critters:snek` | H | Code | - | - | 3 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Snowflake Spider | `more_critters:snowflake_spider` | H | Full | snowy_plains,snowy_taiga,ice_spikes,snowy_slopes w25 | more_critters:snowflake_nest1, more_critters:snowflake_nest2, more_critters:snowflake_nest | 15 hp, 3 dmg, ClimbOnTopOfPowderSnow LeapAtTarget | Rejected | Frozen has its skirmishers (Maw, Winter Wolf). |
| Stalk | `more_critters:stalk` | H | Code | - | - | 3 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Stincarp | `more_critters:stincarp` | N | Code | river,swamp w2 | - | 30 hp, 3 dmg | Passive | Passive, neutral or tameable; no combat case. |
| Corpse Parrot | `more_critters:tamed_corpse_parrot` | H | Code | - | - | 25 hp, 3 dmg, FollowOwner OwnerHurtByTarget OwnerHurtTarget | Rejected | Surface, ocean or novelty critter; no set. |
| Tester Shriek | `more_critters:tester_shriek` | H | Code | - | - | 10 hp, 3 dmg, shoots | Rejected | Surface, ocean or novelty critter; no set. |
| Treeplet | `more_critters:treeplet` | H | Full | birch_forest,old_growth_birch_forest w20 | - | 20 hp, AvoidEntity | Rejected | Surface, ocean or novelty critter; no set. |
| Treepling (Jeffrey) | `more_critters:treepling_bottom` | H | Code | - | - | 10 hp, 3 dmg, AvoidEntity | Rejected | Surface, ocean or novelty critter; no set. |
| Treepling (Bob) | `more_critters:treepling_middle` | H | Code | - | - | 10 hp, 3 dmg, AvoidEntity | Rejected | Surface, ocean or novelty critter; no set. |
| Treepling (Michael) | `more_critters:treepling_top` | H | Code | - | - | 10 hp, 3 dmg, AvoidEntity | Rejected | Surface, ocean or novelty critter; no set. |
| Wandering Collector | `more_critters:wandering_collector` | H | Code | - | more_critters:collector_wagon_badlands, more_critters:collector_wagon_cave, more_critters: | 20 hp, 3 dmg | Rejected | Surface, ocean or novelty critter; no set. |
| Warptrap | `more_critters:warptrap` | H | Code | warped_forest w10 | - | 30 hp, 3 dmg | Rejected | Warped Forest. |
| Web Entity | `more_critters:web_entity` | H | Registry only | - | - | 5 hp, 3 dmg, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Zombie Nauticrawl | `more_critters:zombie_nauticrawl` | H | Full | - | more_critters:burried_nauticrawl, more_critters:nauticrawl_pillars | 50 hp, 5 dmg | Rejected | Surface, ocean or novelty critter; no set. |

## MutantMonsters

`MutantMonsters-v8.0.4-1.20.1-Forge.jar`: 16 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Body Part | `mutantmonsters:body_part` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Chemical X | `mutantmonsters:chemical_x` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Creeper Minion | `mutantmonsters:creeper_minion` | N | Code | - | - | 4 hp, AvoidDamage AvoidEntity CreeperMinionFollowOwner CreeperMinionSwell FollowOwner | Passive | Passive, neutral or tameable; no combat case. |
| Creeper Minion Egg | `mutantmonsters:creeper_minion_egg` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Endersoul Clone | `mutantmonsters:endersoul_clone` | H | Code | - | - | 1 hp, 1 dmg, MutantMeleeAttack | Rejected | No set fits its look or habitat. |
| Endersoul Fragment | `mutantmonsters:endersoul_fragment` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Mutant Arrow | `mutantmonsters:mutant_arrow` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Mutant Creeper | `mutantmonsters:mutant_creeper` | H | Full | - | - | 120 hp, 5 dmg, AvoidDamage HurtByNearestTarget ChargeAttack JumpAttack SpawnMinions, shoots [miniboss tag] | Rejected | Miniboss tag; already the base of Toxic's boss variant (main bosses are out of scope). |
| Mutant Enderman | `mutantmonsters:mutant_enderman` | H | Full | - | - | 200 hp, 7 dmg, Animation AvoidDamage HurtByNearestTarget Clone FindTarget [miniboss tag] | Rejected | Miniboss tag; no set. |
| Mutant Skeleton | `mutantmonsters:mutant_skeleton` | H | Full | Mutant Monsters: replaces a skeleton rarely | none | 150 hp, 3 dmg, Animation AvoidDamage HurtByNearestTarget MutantMeleeAttack ConstrictRibs, shoots [miniboss tag] | Selected: Asterion (Miniboss) | Groid miniboss tag. Multishot, a rib-cage constrict and a leap (MultiShot, ConstrictRibs): a giant brown-grey skeleton for the ossuary arena. |
| Mutant Snow Golem | `mutantmonsters:mutant_snow_golem` | H | Full | - | - | 80 hp, AvoidDamage FleeRain HurtByNearestTarget MoveBackToVillage MoveTowardsRestriction [miniboss tag] | Rejected | Miniboss tag, but a golem that is on the player's side by design. |
| Mutant Zombie | `mutantmonsters:mutant_zombie` | H | Full | Mutant Monsters: replaces a zombie rarely | none | 150 hp, 12 dmg, Animation AvoidDamage HurtByNearestTarget MoveThroughVillage MutantMeleeAttack [miniboss tag] | Selected: Toxic Caves (Miniboss) | Groid miniboss tag. Roar, ground slam, throw, and it gets back up unless burned: a mutant in the literal sense. |
| Mutant Zombie Villager | `mutantmonsters:mutant_zombie_villager` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Skull Spirit | `mutantmonsters:skull_spirit` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Spider-Pig | `mutantmonsters:spider_pig` | H | Code | - | - | 40 hp, 3 dmg, AvoidDamage FollowOwner HurtByNearestTarget MutantMeleeAttack NonTameRandomTarget | Rejected | No set fits its look or habitat. |
| Throwable Block | `mutantmonsters:throwable_block` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |

## mutantmore

`mutantmore-1.20.1-early_access-2.0.0.jar`: 31 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Area Damage | `mutantmore:area_damage` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Concoction W | `mutantmore:concoction_w` | N | Code | - | - | 10 hp, AvoidEntity PatronPetFollowOwner | Passive | Passive, neutral or tameable; no combat case. |
| Shulker Bullet | `mutantmore:custom_shulker_bullet` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Giant Snowball | `mutantmore:giant_snowball` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Ice Cube | `mutantmore:ice_cube` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Icicle Spike | `mutantmore:icicle_spike` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Mutant Blaze | `mutantmore:mutant_blaze` | H | Full | - | - | AllDirectionsTarget ApproachTarget AvoidTarget GroundPullAntiCheese LookAtTarget, shoots [miniboss tag] | Rejected | Miniboss tag; fire, no set. |
| Mutant Blaze Fireball | `mutantmore:mutant_blaze_fireball` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Mutant Blaze Rod | `mutantmore:mutant_blaze_rod_projectile` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Mutant Blaze Shields | `mutantmore:mutant_blaze_shields` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Mutant Frozen Zombie | `mutantmore:mutant_frozen_zombie` | H | Full | Mutant More: frozen biomes | none | AllDirectionsTarget ApproachTarget GroundPullAntiCheese LookAtTarget RemainStationary [miniboss tag] | Selected: Frozen Prison (Miniboss) | Groid miniboss tag. Icicle attacks, its own boss bar. |
| Mutant Hoglin | `mutantmore:mutant_hoglin` | H | Full | - | - | AllDirectionsTarget ApproachTarget GroundPullAntiCheese LookAtTarget RemainStationary [miniboss tag] | Rejected | Miniboss tag; crimson. |
| Mutant Husk | `mutantmore:mutant_husk` | H | Full | Mutant More: deserts | none | AllDirectionsTarget ApproachTarget GroundPullAntiCheese LookAtTarget RemainStationary [miniboss tag] | Selected: Cursed Tomb (Miniboss) | Groid miniboss tag. Sand geysers and a boss bar of its own. |
| Mutant Jungle Zombie | `mutantmore:mutant_jungle_zombie` | H | Full | Mutant More: jungles | none | AllDirectionsTarget ApproachTarget GroundPullAntiCheese LookAtTarget RemainStationary [miniboss tag] | Selected: Stone Labyrinth (Miniboss) | Groid miniboss tag. A vine-grown giant with a choke grab. |
| Mutant Phantom | `mutantmore:mutant_phantom` | H | Full | - | - | AllDirectionsTarget ApproachTarget GroundPullAntiCheese LookAtTarget RemainStationary [miniboss tag] | Rejected | Miniboss tag; needs sky. |
| Mutant Shulker | `mutantmore:mutant_shulker` | H | Full | - | - | AllDirectionsTarget ApproachTarget GroundPullAntiCheese LookAtTarget EnterShell, shoots [miniboss tag] | Rejected | Miniboss tag; End. |
| Mutant Shulker Bullet | `mutantmore:mutant_shulker_bullet` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Mutant Shulker Trap | `mutantmore:mutant_shulker_trap` | N | Code | - | - | shoots | Passive | Passive, neutral or tameable; no combat case. |
| Mutant Shulker Turret | `mutantmore:mutant_shulker_turret` | H | Code | - | - | ShootAttack, shoots [miniboss tag] | Rejected | Groid miniboss; its theme matches no Delve set. |
| Mutant Wither Skeleton | `mutantmore:mutant_wither_skeleton` | H | Full | - | - | AllDirectionsTarget ApproachTarget GroundPullAntiCheese LookAtTarget RemainStationary [miniboss tag] | Rejected | Miniboss tag. Would suit the Sanctum; it already has two minibosses from its own biome. |
| Mutant Wither Skeleton Part | `mutantmore:mutant_wither_skeleton_body_part` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Mutation Cloud | `mutantmore:mutation_cloud` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Rodling | `mutantmore:rodling` | H | Code | - | - | ApproachTarget FollowOwner LookAtTarget OwnerHurtByTarget OwnerHurtTarget, shoots | Rejected | No set fits its look or habitat. |
| Rodling Fireball | `mutantmore:rodling_fireball` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Sand Boulder | `mutantmore:sand_boulder` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Sentry Vine | `mutantmore:sentry_vine` | H | Code | - | - | LookAtTarget SentryVineSlamAttack SentryVineVineAttack | Rejected | A golem-class vine (friendly by default). |
| Thrown Icicle | `mutantmore:thrown_icicle` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Mutation Potion | `mutantmore:thrown_mutation_potion` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Wither Bomb | `mutantmore:wither_bomb` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Wither Slash | `mutantmore:wither_slash` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Zombie Resurrection | `mutantmore:zombie_resurrection` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |

## notsoshrimple

`notsoshrimple-forge-1.20.1-2.3.3.jar`: 4 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Crab | `notsoshrimple:crab` | H | Code | #notsoshrimple:crab_spawn_biomes w2 | - | 300 hp, 10 dmg, arm 12, CrabBrain, shoots | Rejected | Giant shellfish (water). |
| Crayfish | `notsoshrimple:crayfish` | H | Code | crimson_forest,nether_wastes,soul_sand_valley,basalt_deltas w2; swamp,mangrove_swamp,river | - | 400 hp, 10 dmg, arm 1, CrayfishMeleeAttack CrayfishRandomStroll Flag;, shoots [miniboss tag] | Rejected | Groid miniboss; its theme matches no Delve set. |
| Maneater Shell | `notsoshrimple:maneater` | H | Code | #notsoshrimple:maneater_spawn_biomes w1 | - | 60 hp, 8 dmg, arm 2, BottomRoam ClamMeleeAttack ManeaterRetaliation ManeaterTarget FindWater, shoots [miniboss tag] | Rejected | Groid miniboss; its theme matches no Delve set. |
| Slam Block | `notsoshrimple:slam_block` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |

## oddaccessories

`oddaccessories-1.1.6.jar`: 1 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Player Mimic | `oddaccessories:player_mimic` | N | Code | - | - | 20 hp, 1 dmg, FollowOwner OwnerHurtByTarget OwnerHurtTarget SitWhenOrderedTo | Passive | Passive, neutral or tameable; no combat case. |

## Opposing-Force

`Opposing-Force-1.20.1-2.0.3.jar`: 30 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Dicer | `opposing_force:dicer` | H | Full | #opposing_force:has_monster/dicer w15 | - | 36 hp, 8 dmg, DicerAttack DicerLaser | Rejected | A laser-eyed cave lurker in purple. Considered for Magnetic; the Volt and the Relics cover it. |
| Dicer Laser | `opposing_force:dicer_laser` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Donut | `opposing_force:donut` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Electric Charge | `opposing_force:electric_charge` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Emeraldfish | `opposing_force:emeraldfish` | H | Code | - | - | 8 hp, 1 dmg, ClimbOnTopOfPowderSnow SilverfishMergeWithStone SilverfishWakeUpFriends | Rejected | No set fits. |
| Fire Bomb | `opposing_force:fire_bomb` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Fire Slime | `opposing_force:fire_slime` | H | Full | - | - | 8 hp, 3 dmg, FireSlimeAttack FireSlimeFloat FireSlimeKeepOnJumping FireSlimeRandomDirection MonsterFollowOwner | Rejected | The Guzzler's spawn. |
| Frowzy | `opposing_force:frowzy` | H | Code | - | - | 16 hp, 2 dmg, BreakDoor FrowzyAttack FrowzyAttackTurtleEgg FrowzyLeap MoveThroughVillage | Rejected | A plain grey zombie-like. |
| Guzzler | `opposing_force:guzzler` | H | Full | #opposing_force:has_monster/guzzler w30 | - | 100 hp, 5 dmg, GuzzlerAttack | Rejected | A 100 hp basalt blob that spits fire slimes: Nether-themed, no set. |
| Hanging Spider | `opposing_force:hanging_spider` | H | Full | opposing_force:has_monster/hanging_spider (w50) | none | 14 hp, 3 dmg, HangingSpiderAttack HangingSpiderCeilingTarget HangingSpiderLeapAtTarget HangingSpiderRandomStro | Selected: Stone Labyrinth (Normal) | Hangs on a thread from the ceiling and drops (HangingSpiderCeilingTarget): for the overgrown halls. |
| Kinetic Bomb | `opposing_force:kinetic_bomb` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Ladybug | `opposing_force:ladybug` | H | Full | - | - | 50 hp, 7 dmg, arm 10, LadybugAttack LadybugFlight | Rejected | No set fits. |
| Laser Blade | `opposing_force:laser_blade` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Laser Bolt | `opposing_force:laser_bolt` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Lightning Bomb | `opposing_force:lightning_bomb` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Rambler | `opposing_force:rambler` | H | Full | #opposing_force:has_monster/ramble w20 | - | 60 hp, 5 dmg, AvoidEntity FleeSun RamblerFlail RamblerJab | Rejected | A bone cage on legs that flails: good, but found nothing tying it to any set's habitat. |
| Skyvern | `opposing_force:skyvern` | H | Code | - | - | 20 hp, 9 dmg, SkyvernCharge SkyvernFlight | Rejected | No set fits. |
| Skyvern Segment | `opposing_force:skyvern_segment` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Slug | `opposing_force:slug` | H | Full | opposing_force:has_monster/slug (w100), damp caves | none | 8 hp, 2 dmg, MonsterFollowOwner MonsterOwnerHurtByTarget MonsterOwnerHurtTarget MonsterSitWhenOrderedTo SlugAt | Selected: Toxic Caves (Normal) | Its bite leaves Slug Infestation (more slugs burst from the victim) and poison: disease as a mechanic. |
| Strato Arrow | `opposing_force:strato_arrow` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Tart | `opposing_force:tart` | H | Full | - | - | 4 hp, 2 dmg, TartAttack | Rejected | No set fits. |
| Terror | `opposing_force:terror` | H | Full | #opposing_force:has_monster/terror w25 | - | 36 hp, 4 dmg, TerrorAttack TerrorRandomStroll TryFindWater | Rejected | Water monster. |
| Terror Saw | `opposing_force:terror_saw` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Tomahawk | `opposing_force:tomahawk` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Trembler | `opposing_force:trembler` | H | Full | #opposing_force:has_monster/trembler w30 | - | 16 hp, 5 dmg, arm 20, TremblerRoll | Rejected | Rolling armoured cave shell: same role as the Rocky Roller, which has the better-known habitat. |
| Umber Dagger | `opposing_force:umber_dagger` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Umber Spider | `opposing_force:umber_spider` | H | Full | deep caves (opposing_force:has_monster/umber_spider) | none | 20 hp, 5 dmg, UmberSpiderAttack UmberSpiderFearLight UmberSpiderLeapAtTarget UmberSpiderRandomLookAround Umber | Selected: Ancient Keep (Normal) | Light-fearing cave spider with its own Gloom Toxin (UmberSpiderFearLight, leap). Black and violet: reads as a Deep Dark animal, not a recoloured spider. |
| Volt | `opposing_force:volt` | H | Full | opposing_force:has_monster/volt (w60), caves | none | 16 hp, VoltRandomStroll VoltLeap VoltShoot VoltShootInWater | Selected: Magnetic Caves (Normal) | Leaps and fires electric charges (VoltShoot, VoltLeap); dark blue with cyan arcs, the caves' colours. |
| Whizz | `opposing_force:whizz` | H | Full | - | - | 10 hp, 4 dmg, MonsterFollowOwner MonsterOwnerHurtByTarget MonsterOwnerHurtTarget MonsterSitWhenOrderedTo WakeU | Rejected | End-like sprite. |
| Whizz Bomb | `opposing_force:whizz_bomb` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |

## realmrpg_creep_and_crop

`realmrpg_creep_and_crop_1.0.2_forge_1.20.1.jar`: 3 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Creepling | `realmrpg_creep:creepling` | H | Code | any biome | - | 15 hp, 5 dmg | Rejected | Surface or Nether-surface monster with idle and walk animations only. |
| Creepling | `realmrpg_creep:creepling_tamed` | H | Code | - | - | 15 hp, 5 dmg, FollowOwner OwnerHurtByTarget OwnerHurtTarget | Rejected | Surface or Nether-surface monster with idle and walk animations only. |
| Halloweed | `realmrpg_creep:halloweed` | H | Code | any biome | - | 30 hp, 7 dmg | Rejected | Surface or Nether-surface monster with idle and walk animations only. |

## realmrpg_dragon_wyrms

`realmrpg_dragon_wyrms_1.0.1_forge_1.20.1.jar`: 2 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Ender Wyrm | `realmrpg_wyrms:ender_wyrm` | H | Code | any biome | - | 50 hp, 10 dmg, RangedAttack | Rejected | Surface or Nether-surface monster with idle and walk animations only. |
| Red Wyrm | `realmrpg_wyrms:red_wyrm` | H | Code | any biome | - | 40 hp, 8 dmg, RangedAttack | Rejected | Surface or Nether-surface monster with idle and walk animations only. |

## realmrpg_imps_and_demons

`realmrpg_imps_and_demons_0.9.1_forge_1.20.1.jar`: 7 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Ancient Demon Lord | `realmrpg_demons:ancient_demon_lord` | H | Full | - | - | 200 hp, 14 dmg [miniboss tag] | Rejected | Groid miniboss; its theme matches no Delve set. |
| Chort | `realmrpg_demons:chort` | H | Full | any biome | - | 15 hp, 5 dmg | Rejected | Surface or Nether-surface monster with idle and walk animations only. |
| Demon | `realmrpg_demons:demon` | H | Full | any biome | - | 50 hp, 8 dmg | Rejected | Red winged demons: Nether surface. |
| Demon Lord | `realmrpg_demons:demon_lord` | H | Full | any biome | - | 100 hp, 9 dmg | Rejected | Surface or Nether-surface monster with idle and walk animations only. |
| Demon Minion | `realmrpg_demons:demon_minion` | H | Full | - | - | 50 hp, 8 dmg | Rejected | Surface or Nether-surface monster with idle and walk animations only. |
| Imp | `realmrpg_demons:imp` | H | Full | any biome | - | 30 hp, 5 dmg | Rejected | Surface or Nether-surface monster with idle and walk animations only. |
| Imp Guard | `realmrpg_demons:imp_guard` | H | Full | any biome | - | 45 hp, 5 dmg, arm 2 | Rejected | Surface or Nether-surface monster with idle and walk animations only. |

## roaring-beta

`roaring-beta-0.3.jar`: 32 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Beam | `roaring:beam` | H | Code | - | - | 10 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| North To South Slash | `roaring:between_quick_slash_north_to_north_west` | H | Code | - | - | 20 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| North To South Slash | `roaring:between_quick_slash_northwest_to_west` | H | Code | - | - | 20 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| North To South Slash | `roaring:between_quick_slash_southwest_to_south` | H | Code | - | - | 20 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| North To South Slash | `roaring:between_quick_slash_west_to_southwest` | H | Code | - | - | 20 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| Bullet | `roaring:bullet` | H | Code | any biome | - | 20 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| Dark Crystal | `roaring:dark_crystal` | H | Code | - | - | 10 hp, 3 dmg, shoots | Rejected | The Roaring Knight's attack entities. |
| Dark Fountain | `roaring:dark_fountain` | H | Code | - | - | 9999 hp | Rejected | The Roaring Knight's attack entities. |
| Dark Prism | `roaring:dark_prism` | H | Code | - | - | 20 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| Darkness Fountain | `roaring:darkness_fountain` | H | Code | - | - | 200 hp, 3 dmg, shoots | Rejected | The Roaring Knight's attack entities. |
| Fountain | `roaring:fountain` | H | Code | - | - | 10 hp, 3 dmg, shoots | Rejected | The Roaring Knight's attack entities. |
| North To South Slash | `roaring:north_to_south_quick_slash` | H | Code | - | - | 20 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| North To South Slash | `roaring:north_to_south_slash` | H | Code | - | - | 20 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| North To South Slash | `roaring:northeast_to_southwest_quickslash` | H | Code | - | - | 20 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| WestToEastSlash | `roaring:northeast_to_southwest_slash` | H | Code | - | - | 20 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| North To South Slash | `roaring:northwest_to_southeast_quick_slash` | H | Code | - | - | 20 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| WestToEastSlash | `roaring:northwest_to_southeast_slash` | H | Code | - | - | 20 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| Prism | `roaring:prism` | H | Code | - | - | 10 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| Roaring Blade | `roaring:roaring_blade` | H | Code | any biome | - | 20 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| Roaring Blade | `roaring:roaring_blade_east` | H | Code | any biome | - | 20 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| Roaring Blade | `roaring:roaring_blade_north` | H | Code | any biome | - | 20 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| Roaring Blade | `roaring:roaring_blade_northeast` | H | Code | any biome | - | 20 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| Roaring Blade | `roaring:roaring_blade_northwest` | H | Code | any biome | - | 20 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| Roaring Blade | `roaring:roaring_blade_southeast` | H | Code | any biome | - | 20 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| Roaring Blade | `roaring:roaring_blade_southwest` | H | Code | any biome | - | 20 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| Roaring Blade | `roaring:roaring_blade_west` | H | Code | any biome | - | 20 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| Roaring Knight | `roaring:roaring_knight` | H | Code | - | - | 700 hp, 20 dmg, arm 10 | Boss | Main boss (tier 5): out of scope. |
| Roaring Knight | `roaring:roaring_knight_intro` | H | Code | - | - | 800 hp | Rejected | The Roaring Knight's attack entities. |
| Shade | `roaring:shade` | H | Code | - | - | 20 hp, 8 dmg, ShadeAttackCommit ShadeHarass ShadeHurtByTarget ShadeIdleRoam | Rejected | The Roaring Knight's attack entities. |
| Dark Crystal | `roaring:star_crystal` | H | Code | - | - | 10 hp, 3 dmg, shoots | Rejected | The Roaring Knight's attack entities. |
| North To South Slash | `roaring:west_to_east_quick_slash` | H | Code | - | - | 20 hp, shoots | Rejected | The Roaring Knight's attack entities. |
| WestToEastSlash | `roaring:west_to_east_slash` | H | Code | - | - | 20 hp, shoots | Rejected | The Roaring Knight's attack entities. |

## simplyswords-forge

`simplyswords-forge-neoforge-1.70.2-1.20.1.jar`: 28 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Battle Standard | `simplyswords:battlestandard` | N | Code | - | - | 150 hp | Passive | Passive, neutral or tameable; no combat case. |
| Blood Plague Spread | `simplyswords:blood_plague_spread_visual` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Blood-Stained Ground | `simplyswords:blood_stain_visual` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Spectral Bloodwake | `simplyswords:bloodwake_blade_visual` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Astral Breach | `simplyswords:caelestis_breach_visual` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Dreadglare | `simplyswords:caelestis_dreadglare` | H | Code | - | - | 14 hp, 1 dmg | Rejected | A sword's summon. |
| Hollow | `simplyswords:caelestis_hollow` | H | Code | - | - | 28 hp, 1 dmg | Rejected | A sword's summon. |
| Riftling | `simplyswords:caelestis_riftling` | H | Code | - | - | 10 hp, 1 dmg, LeapAtTarget | Rejected | A sword's summon. |
| Breach Tentacle | `simplyswords:caelestis_tentacle` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Shaft of Light | `simplyswords:dawnquiver_arrow` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Bow of Dawn | `simplyswords:dawnquiver_bow_visual` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Dawnquiver Impact | `simplyswords:dawnquiver_impact_visual` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Devouring Mass | `simplyswords:devourer_mass_visual` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Ravenous Reprisal | `simplyswords:devourer_reprisal_visual` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Devourer Tendril | `simplyswords:devourer_tendril_visual` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Shadow Rend | `simplyswords:dreadwhisper_visual` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Phantom Phalanx | `simplyswords:gloampiercer_clone_visual` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Gloam Spear | `simplyswords:gloampiercer_spear` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Ion Containment Field | `simplyswords:ionbound_stormscale_visual` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Rift Charger | `simplyswords:riftmane_charger` | N | Code | - | - | - | Passive | Passive, neutral or tameable; no combat case. |
| Rift Tear | `simplyswords:riftmane_rift_visual` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Shadow Cleave | `simplyswords:soulstalker_cleave` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Stygian Strider | `simplyswords:soulstalker_stride` | N | Code | - | - | 1 hp | Passive | Passive, neutral or tameable; no combat case. |
| Stygian Tendril | `simplyswords:soulstalker_tentacle_visual` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Stormscale Lightning Rod | `simplyswords:stormscale_rod_visual` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Throwing Weapon | `simplyswords:thrown_sword` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Watcher Bat | `simplyswords:watcher_bat` | N | Code | - | - | - | Passive | Passive, neutral or tameable; no combat case. |
| Spectral Cutlass | `simplyswords:wraithmaw_cutlass` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |

## skarrier_mobs

`skarrier_mobs-1.1.3-forge-1.20.1.jar`: 65 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Blare | `skarrier_mobs:blare` | H | Full | dripstone_caves w120 | - | 20 hp, 3 dmg, arm 4 | Rejected | Dripstone caves; a horn-headed screamer. Considered for the Keep; the Shriekbat and Wretch cover sound. |
| Bowlder | `skarrier_mobs:bowlder` | H | Full | any biome | - | 60 hp, 5 dmg, shoots | Rejected | A tan boulder golem with spin attacks (60 hp). Considered for Magnetic and Stone Labyrinth; its sandstone colour fits neither. |
| Breacher | `skarrier_mobs:breacher` | H | Full | any biome | - | 40 hp, 5 dmg | Rejected | A mossy skull-golem that breaks blocks (BreacherBlockDestroyerProjectile): block breaking has no place in a built room. |
| Carnager | `skarrier_mobs:carnager` | H | Full | - | - | 300 hp, 15 dmg [miniboss tag] | Rejected | Miniboss tag; a raid beast. |
| Carniflore | `skarrier_mobs:carniflore` | H | Full | jungle, lush_caves (w60) | none | 60 hp, 8 dmg | Selected: Stone Labyrinth (Advanced) | A rooted carnivorous plant (60 hp, 8 dmg, resistance while closed). |
| Carniflore Daytime Spawning Dummy | `skarrier_mobs:carniflore_daytime_spawning_dummy` | N | Registry only | - | - | 10 hp, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Colossadon | `skarrier_mobs:colossadon` | H | Code | any biome | - | 800 hp, 50 dmg, arm 10 | Rejected | 800 hp roaming titan. |
| Crimlin | `skarrier_mobs:crimlin` | H | Full | crimson_forest w10 | - | 80 hp, 16 dmg, arm 4 | Rejected | Crimson Forest. |
| Dangle | `skarrier_mobs:dangle` | H | Code | bamboo_jungle w50 | - | 40 hp, 5 dmg | Rejected | Bamboo jungle; model did not render, so not chosen for Stone Labyrinth. |
| Devourer Tunnel Segment Ore Gen Dummy | `skarrier_mobs:devourer_tunnel_segment_ore_gen_dummy` | N | Registry only | - | - | 20 hp, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Dragger | `skarrier_mobs:dragger` | H | Code | any biome | - | 20 hp, 3 dmg | Rejected | Web-dragging cave thing (20 hp); model did not render. |
| Eater | `skarrier_mobs:eater` | H | Code | any biome | - | 20 hp, arm 2 | Rejected | Eats ore; drops ore. |
| Endorah | `skarrier_mobs:endorah_body` | H | Full | - | - | 1000 hp, 10 dmg, arm 16 | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Endorah Energy Jaws | `skarrier_mobs:endorah_energy_jaws` | H | Registry only | - | - | 10 hp, 16 dmg | Not a mob | Projectile, effect, part or vehicle. |
| Big Endorah Energy Jaws | `skarrier_mobs:endorah_energy_jaws_big` | H | Registry only | - | - | 20 hp, 16 dmg | Not a mob | Projectile, effect, part or vehicle. |
| Main Endorah Head | `skarrier_mobs:endorah_head_main` | H | Code | - | - | 500 hp, 3 dmg, arm 4 | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Main Endorah Head | `skarrier_mobs:endorah_head_main_flying` | H | Code | - | - | 400 hp, 3 dmg, arm 6, AvoidEntity | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Endorah Head | `skarrier_mobs:endorah_head_melee` | H | Code | - | - | 150 hp, arm 2 | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Endorah Head | `skarrier_mobs:endorah_head_melee_flying` | H | Code | - | - | 150 hp, arm 4 | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Endorah Head | `skarrier_mobs:endorah_head_ranged` | H | Code | - | - | 150 hp, arm 2 | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Endorah Head | `skarrier_mobs:endorah_head_ranged_flying` | H | Code | - | - | 150 hp, 3 dmg, arm 2, AvoidEntity | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Flore Head | `skarrier_mobs:flore_head` | H | Code | - | - | 10 hp, 4 dmg, AvoidEntity | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Freeze | `skarrier_mobs:freeze` | H | Full | any overworld (w10), cold | none | 40 hp, 4 dmg, arm 2 | Selected: Frozen Prison (Advanced) | A pillar of living ice (40 hp) that freezes you solid (setTicksFrozen, Frostbite). |
| Frost | `skarrier_mobs:frost` | H | Code | any biome | - | 10 hp, 3 dmg, FollowOwner OwnerHurtByTarget OwnerHurtTarget | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Gad Cloud | `skarrier_mobs:gad_cloud` | H | Registry only | - | - | 20 hp, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Gadlisk | `skarrier_mobs:gadlisk` | H | Full | any overworld (w12) | none | 30 hp, 6 dmg, arm 2 | Selected: Toxic Caves (Advanced) | A lime, frilled lizard whose attacks give Contagion and Poison and leave a gas cloud (gad_cloud). |
| Glowin | `skarrier_mobs:glowin` | H | Code | any biome | - | 10 hp, 1 dmg, FollowOwner | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Gorger | `skarrier_mobs:gorger` | H | Full | any biome | - | 100 hp, arm 6 | Rejected | The Eater's big form. |
| Grave Construct | `skarrier_mobs:grave_construct` | H | Full | - | - | 150 hp, 6 dmg, arm 2 | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Grave Construct (Phase 2) | `skarrier_mobs:grave_construct_phase_melee` | H | Code | - | - | 200 hp, 6 dmg, arm 8, shoots | Boss | Main boss (tier 3): out of scope. |
| Grave Construct (Phase 2) | `skarrier_mobs:grave_construct_phase_ranged` | H | Code | - | - | 100 hp, 6 dmg, arm 2 | Boss | Main boss (tier 3): out of scope. |
| Grave Skull | `skarrier_mobs:grave_skull` | H | Registry only | - | - | 20 hp, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Grave Skull | `skarrier_mobs:grave_skull_big` | H | Registry only | - | - | 20 hp, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Grave Spike | `skarrier_mobs:grave_spike` | H | Registry only | - | - | 20 hp, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Grave Totem | `skarrier_mobs:grave_totem` | H | Code | - | - | 30 hp, 4 dmg | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Grave Totem | `skarrier_mobs:grave_totem_melee` | H | Code | - | - | 100 hp, 4 dmg, arm 8, shoots | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Grave Totem | `skarrier_mobs:grave_totem_ranged` | H | Code | - | - | 30 hp, 4 dmg | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Healing Flesh | `skarrier_mobs:healing_flesh` | H | Registry only | - | - | 20 hp, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Hellamander | `skarrier_mobs:hellamander` | H | Code | nether_wastes w16 | - | 80 hp, 12 dmg, arm 2 | Rejected | Nether Wastes. |
| Istukan | `skarrier_mobs:istukan` | N | Full | - | - | 160 hp, 5 dmg | Passive | A neutral idol that hands out blessings and curses. |
| Krill | `skarrier_mobs:krill` | H | Code | ocean,cold_ocean,frozen_ocean,lukewarm_ocean w14 | - | 5 hp, 2 dmg, arm 2, AvoidEntity FollowBoat | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Lit Tremor Bomb | `skarrier_mobs:lit_tremor_bomb` | N | Registry only | - | - | 1 hp, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Quake | `skarrier_mobs:quake` | N | Full | desert w1 | - | 80 hp | Passive | Passive, neutral or tameable; no combat case. |
| Rager | `skarrier_mobs:rager` | H | Full | - | - | 15 hp, 2 dmg, AvoidEntity FollowMob | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Roe | `skarrier_mobs:roe` | H | Full | end_barrens,small_end_islands w20 | - | 10 hp, 5 dmg | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Roe | `skarrier_mobs:roe_summon` | H | Full | - | - | 10 hp, 5 dmg | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Semi Living Helmet Bite | `skarrier_mobs:semi_living_helmet_bite` | H | Registry only | - | - | 20 hp, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Serene | `skarrier_mobs:serene` | N | Full | birch_forest,old_growth_birch_forest w20 | - | 10 hp | Passive | Passive, neutral or tameable; no combat case. |
| Slither | `skarrier_mobs:slither` | H | Code | - | - | 5 hp, 2 dmg, FollowMob | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Slither Matriarch | `skarrier_mobs:slither_matriarch` | H | Full | any biome | - | 40 hp, 5 dmg | Rejected | Brood mother; no set. |
| Slither Spawner Dummy | `skarrier_mobs:slither_spawner_dummy` | H | Registry only | any biome | - | 10 hp, 3 dmg | Not a mob | Projectile, effect, part or vehicle. |
| Snap | `skarrier_mobs:snap` | H | Code | desert (w20) | none | 5 hp, 10 dmg | Selected: Cursed Tomb (Advanced) | Buried jaws: 5 hp, 10 damage, does not move. A living trap for corridors. |
| Snap | `skarrier_mobs:snap_trap` | H | Code | - | - | 10 hp, 10 dmg | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Sorcerer | `skarrier_mobs:sorcerer` | H | Full | - | - | 20 hp, 2 dmg, AvoidEntity | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Stone Golem | `skarrier_mobs:stone_golem` | N | Full | - | - | 40 hp, 3 dmg, arm 4, FollowOwner | Passive | Tameable, neutral. It was Stone Labyrinth's brute. |
| Trawler | `skarrier_mobs:trawler` | H | Full | badlands,eroded_badlands w10 | - | 160 hp, 8 dmg, arm 4 [miniboss tag] | Rejected | Miniboss tag; badlands sand-swimmer that grabs. Could be a Tomb miniboss; the Tomb already has three. |
| Tunnel Gore | `skarrier_mobs:tunnel_gore` | H | Code | - | skarrier_mobs:tg_lair_x | 1000 hp, shoots | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Vicemaw | `skarrier_mobs:vicemaw` | H | Code | any biome | - | 60 hp, 4 dmg | Rejected | Water. |
| Viruleon | `skarrier_mobs:viruleon` | H | Full | any overworld (w100) | none | 100 hp, 5 dmg, arm 8 | Selected: Toxic Caves (Elite) | 100 hp, a black scorpion-tailed beast with green claws, a wind-up strike and a cooldown (ViruleonAttackTimer/Cooldown). The elite Toxic never had. |
| Voidrake | `skarrier_mobs:voidrake` | H | Full | end_highlands,end_barrens w40; {'type': 'f:any'} w10 | - | 120 hp, 14 dmg, arm 6 | Rejected | End. |
| Wisper | `skarrier_mobs:wisper` | H | Code | soul_sand_valley w4 | - | 20 hp, 4 dmg | Rejected | Soul Sand Valley native that fires wither-skull barrages. A strong Sanctum candidate; left out only because its model was not seen (it did not render). |
| Wisper | `skarrier_mobs:wisper_minion` | H | Code | - | - | 20 hp, 4 dmg | Rejected | Roaming overworld monster; no set fits, or a boss part. |
| Wretch | `skarrier_mobs:wretch` | H | Full | skarrier_mobs:alcaves_forlornhollows | none | 300 hp, 5 dmg | Selected: Ancient Keep (Miniboss) | 300 hp, blind: hunts by smell (detected_by_smell), roars, crumbles armour and narrows your sight (wretch_sight_reduction). Written for the Forlorn Hollows; we overlooked it entirely. |
| Wrought | `skarrier_mobs:wrought` | H | Full | any overworld outside Alex's Caves (w34) | none | 120 hp, 3 dmg, arm 6 [miniboss tag] | Selected: Copper Works (Miniboss) | Groid miniboss tag. A hulk of dark wrought iron and stone (120 hp) with shockwaves and three attack patterns. |
| Zombiflore | `skarrier_mobs:zombiflore` | H | Code | jungle, sparse_jungle, lush_caves (w20) | none | 20 hp, 3 dmg | Selected: Stone Labyrinth (Normal) | A corpse run by a jungle flower: kill it and the flower head (flore_head) comes off and keeps coming. |

## spelunkers_charm

`spelunkers_charm-3.6.0-1.20.1.jar`: 2 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Tremor Handler | `spelunkers_charm:sound_entity` | H | Code | - | - | 10 hp, 3 dmg, shoots | Rejected | No set fits its look or habitat. |
| Tremor Handler | `spelunkers_charm:tremor_handler` | H | Code | - | - | 100 hp, 3 dmg, shoots | Rejected | No set fits its look or habitat. |

## stalwart-dungeons

`stalwart-dungeons-1.20.1-1.2.8.jar`: 11 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Awful Ghast | `stalwart_dungeons:awful_ghast` | H | Code | - | - | 200 hp, 25 dmg, RangedAttack | Boss | Main boss (tier 1): out of scope. |
| Giddy Blaze | `stalwart_dungeons:giddy_blaze` | H | Code | - | stalwart_dungeons:keeping_castle | 15 hp, 8 dmg, arm 2 | Rejected | Nether dungeon mob. |
| Incomplete Wither | `stalwart_dungeons:incomplete_wither` | H | Code | - | stalwart_dungeons:awful_dungeon | 30 hp, 10 dmg, arm 1.5 | Rejected | Awful Dungeon (Nether fortress): no model rendered. |
| Nether Keeper | `stalwart_dungeons:nether_keeper` | H | Code | - | - | 150 hp, 30 dmg, arm 15, FollowOwner OwnerHurtByTarget OwnerHurtTarget | Boss | Main boss (tier 1): out of scope. |
| Nether Wart Cocoon | `stalwart_dungeons:nether_wart_cocoon` | H | Code | - | - | 20 hp, 3 dmg | Rejected | Nether dungeon mob. |
| Propulk | `stalwart_dungeons:propulk` | H | Full | - | stalwart_dungeons:shell_globe, stalwart_dungeons:sheltrerer_dungeons | 8 hp, 3 dmg, arm 10, RangedAttack | Rejected | Nether dungeon mob. |
| Reinforced Blaze | `stalwart_dungeons:reinforced_blaze` | H | Code | - | stalwart_dungeons:awful_dungeon | 20 hp, 10 dmg, arm 15, shoots | Rejected | Awful Dungeon. |
| Shelterer | `stalwart_dungeons:shelterer` | H | Code | - | - | 500 hp, 3 dmg, shoots | Boss | Main boss (tier 2): out of scope. |
| Shelterer | `stalwart_dungeons:shelterer_without_armor` | H | Code | - | - | 80 hp, 40 dmg | Rejected | Nether dungeon mob. |
| Shulker Cannon | `stalwart_dungeons:shulker_cannon` | N | Full | - | stalwart_dungeons:shell_globe | 10 hp, 3 dmg, shoots | Passive | Passive, neutral or tameable; no combat case. |
| Spore Projectile | `stalwart_dungeons:spore_projectile` | H | Registry only | - | - | 1 hp, 3 dmg, shoots | Not a mob | Projectile, effect, part or vehicle. |

## starcatcher

`starcatcher-2.3.19-FORGE-1.20.1.jar`: 1 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Starcaught Fish | `starcatcher:fish` | N | Code | - | - | 8 hp | Passive | Passive, neutral or tameable; no combat case. |

## summonerscrolls

`summonerscrolls-1.0.6-groid152.jar`: 16 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Bee | `summonerscrolls:bee_summon` | N | Code | - | - | 2 dmg, arm 2 | Passive | Passive, neutral or tameable; no combat case. |
| Cave Spider | `summonerscrolls:cave_spider_summon` | N | Code | - | - | 12 hp, 6 dmg, LeapAtTarget | Passive | Passive, neutral or tameable; no combat case. |
| Charged Creeper | `summonerscrolls:charged_creeper_summon` | N | Code | - | - | SummonerSwell | Passive | Passive, neutral or tameable; no combat case. |
| Creeper | `summonerscrolls:creeper_summon` | N | Code | - | - | SummonerSwell | Passive | Passive, neutral or tameable; no combat case. |
| Enderman | `summonerscrolls:enderman_summon` | N | Code | - | - | 40 hp, 7 dmg, arm 2 | Passive | Passive, neutral or tameable; no combat case. |
| Fused Summon | `summonerscrolls:fusion_summon` | N | Code | - | - | 3 dmg, SummonerRangedBowAttack, shoots | Passive | Passive, neutral or tameable; no combat case. |
| Husk | `summonerscrolls:husk_summon` | N | Code | - | - | 6 dmg, arm 2 | Passive | Passive, neutral or tameable; no combat case. |
| Iron Golem | `summonerscrolls:iron_golem_summon` | N | Code | - | - | 100 hp, 22 dmg, arm 2 | Passive | Passive, neutral or tameable; no combat case. |
| Piglin Brute | `summonerscrolls:piglin_brute_summon` | N | Code | - | - | 50 hp, 13 dmg, arm 2 | Passive | Passive, neutral or tameable; no combat case. |
| Piglin | `summonerscrolls:piglin_summon` | N | Code | - | - | 16 hp, 8 dmg, arm 2 | Passive | Passive, neutral or tameable; no combat case. |
| Shulkerman | `summonerscrolls:shulkerman_summon` | N | Code | - | - | 40 hp, 10 dmg, arm 2, ShulkermanAttack, shoots | Passive | Passive, neutral or tameable; no combat case. |
| Skeleton | `summonerscrolls:skeleton_summon` | N | Code | - | - | SummonerRangedBowAttack, shoots | Passive | Passive, neutral or tameable; no combat case. |
| Spider Jockey | `summonerscrolls:spider_jockey_summon` | N | Code | - | - | 16 hp, 3 dmg, arm 2, LeapAtTarget | Passive | Passive, neutral or tameable; no combat case. |
| Spider | `summonerscrolls:spider_summon` | N | Code | - | - | 16 hp, 3 dmg, arm 2, LeapAtTarget | Passive | Passive, neutral or tameable; no combat case. |
| Stray | `summonerscrolls:stray_summon` | N | Code | - | - | SummonerRangedBowAttack, shoots | Passive | Passive, neutral or tameable; no combat case. |
| Zombie | `summonerscrolls:zombie_summon` | N | Code | - | - | 3 dmg, arm 2 | Passive | Passive, neutral or tameable; no combat case. |

## supplementaries

`supplementaries-1.20-3.1.43-forge.jar`: 12 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Brick Projectile | `supplementaries:brick_projectile` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Cannonball | `supplementaries:cannonball` | N | Registry only | - | groidcinematics:archaion | - | Not a mob | Projectile, effect, part or vehicle. |
| Minecart with Dispenser | `supplementaries:dispenser_minecart` | N | Registry only | - | - | AbstractProjectileBehaviorAccessor DispenseItemBehavior, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Falling Ash | `supplementaries:falling_ash` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Falling Lantern | `supplementaries:falling_lantern` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Falling Urn | `supplementaries:falling_urn` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Hat Stand | `supplementaries:hat_stand` | N | Code | - | - | shoots | Passive | Passive, neutral or tameable; no combat case. |
| Red Merchant | `supplementaries:red_merchant` | H | Code | - | - | AvoidEntity EquipAndRangeAttack LookAtTradingPlayer MoveTowardsRestriction MoveTo, shoots | Rejected | No set fits its look or habitat. |
| Rope Arrow | `supplementaries:rope_arrow` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Slimeball Projectile | `supplementaries:slimeball_projectile` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Slingshot Projectile | `supplementaries:slingshot_projectile` | N | Registry only | - | - | TntBehavior, shoots | Not a mob | Projectile, effect, part or vehicle. |
| Brick Projectile | `supplementaries:throwable_brick` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |

## The_Graveyard

`The_Graveyard_3.1_(FORGE)_for_1.20.1.jar`: 12 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Acolyte | `graveyard:acolyte` | H | Code | - | graveyard:crypt, graveyard:haunted_house, graveyard:large_graveyard | 24 hp, 5 dmg, arm 2, Attack PatrolApproach Patrol | Rejected | Crypt cultist (an illager). Asterion's dead need no living priest; cut to keep the set undead and beetles. |
| Corrupted Pillager | `graveyard:corrupted_pillager` | H | Full | - | graveyard:crypt | 24 hp, 3 dmg, Attack PatrolApproach Patrol | Rejected | Illager. |
| Corrupted Vindicator | `graveyard:corrupted_vindicator` | H | Full | - | graveyard:crypt | 24 hp, 5 dmg, arm 2, Attack PatrolApproach Patrol | Rejected | Illager. |
| Ghoul | `graveyard:ghoul` | H | Code | #graveyard:ghoul_spawns (w25) | graveyard small/medium/large, ruins | 4 dmg, arm 3, GhoulMeleeAttack PatrolApproach Patrol | Selected: Asterion (Normal) | Grey-brown rotting dead from graveyards and ruins: the crypt's common corpse. |
| Ghouling | `graveyard:ghouling` | N | Full | - | - | 50 hp, 6.5 dmg, arm 5, AttackWithOwner FollowOwner GhoulingEscapeDanger GhoulingMeleeAttack Sit | Passive | Passive, neutral or tameable; no combat case. |
| Corrupted Champion | `graveyard:lich` | H | Code | - | - | ConjureFangs Levitation ShootSkull SummonFallenCorpses TeleportAndHeal | Boss | Main boss (tier 2): out of scope. |
| Nameless Hanged | `graveyard:nameless_hanged` | H | Full | - | graveyard:dead_tree | 45 hp, Interact LookAtTradingPlayer, shoots | Rejected | No set fits its look or habitat. |
| Nightmare | `graveyard:nightmare` | H | Full | #graveyard:nightmare_spawns w7 | - | 45 hp, 10 dmg, arm 3, ChasePlayer TeleportTowardsPlayer NightmareMeleeAttack ResetUniversalAngerTarget | Rejected | A black teleporting stalker: horror, not burial. Fits no set cleanly. |
| Reaper | `graveyard:reaper` | H | Full | #graveyard:reaper_spawns w10 | - | 20 hp, 4 dmg, ChargeTarget LookAtTarget TrackOwnerTarget | Rejected | The Lich's summon (follows an owner). |
| Revenant | `graveyard:revenant` | H | Full | #graveyard:revenant_spawns (w25) | graveyards, ruins | 25 hp, 3.5 dmg, arm 2, PatrolApproach Patrol RevenantMeleeAttack | Selected: Asterion (Normal) | A grey skeleton with a split jaw (GeckoLib, own attack animation): the brown-and-grey skeleton the brief asks for. |
| Skeleton Creeper | `graveyard:skeleton_creeper` | H | Full | #graveyard:skeleton_creeper_spawns (w20) | graveyards, ruins | - | Selected: Asterion (Advanced) | A creeper of bones: the crypt's exploder without a green creeper in a brown dungeon. |
| Wraith | `graveyard:wraith` | H | Full | The Graveyard | crypts, graveyards | 27.5 hp, 6.5 dmg, WaterAvoidingRandomFlying Extinguish WraithMelee WraithWanderAround, shoots | Selected: Draugr Barrow (Normal) | A hooded ghost that passes through the fight: the barrow has no flyer of its own. |

## twilightforest

`twilightforest-1.20.1-4.3.2508-universal.jar`: 81 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Adherent | `twilightforest:adherent` | H | Code | - | - | 20 hp, FleeSun RangedAttack RestrictSun, shoots | Rejected | Belongs to another Twilight Forest structure. |
| Alpha Yeti | `twilightforest:alpha_yeti` | H | Code | - | - | 200 hp, 1 dmg, RangedAttack ThrowRider YetiRampage YetiTired, shoots | Boss | Main boss (tier 1): out of scope. |
| Armored Giant | `twilightforest:armored_giant` | H | Code | - | - | 80 hp, 2 dmg | Rejected | Belongs to another Twilight Forest structure. |
| Bighorn Sheep | `twilightforest:bighorn_sheep` | N | Registry only | twilightforest:clearing w12; twilightforest:dense_forest w12; twilightforest:dense_mushroo | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Block and Chain Goblin | `twilightforest:blockchain_goblin` | H | Code | - | - | 20 hp, 8 dmg, arm 11, AvoidAnyEntity ThrowSpikeBlock | Rejected | Goblin Knight Stronghold. Was in Asterion and Stone Labyrinth: armoured goblins are neither crypt dead nor jungle ruin. |
| Boar | `twilightforest:boar` | N | Code | twilightforest:clearing w10; twilightforest:dense_forest w10; twilightforest:dense_mushroo | - | 10 hp | Passive | Passive, neutral or tameable; no combat case. |
| Boat | `twilightforest:boat` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Carminite Broodling | `twilightforest:carminite_broodling` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Carminite Ghastguard | `twilightforest:carminite_ghastguard` | H | Code | - | - | 30 hp, GhastLook GhastguardAttack GhastguardHomedFlight GhastguardRandomFly, shoots | Rejected | Belongs to another Twilight Forest structure. |
| Carminite Ghastling | `twilightforest:carminite_ghastling` | H | Code | - | - | 10 hp, GhastLook GhastguardAttack GhastguardHomedFlight GhastguardRandomFly, shoots | Rejected | Dark Tower ghast; fireballs indoors with no room to fly. |
| Carminite Golem | `twilightforest:carminite_golem` | H | Code | Twilight Forest | Dark Tower | 40 hp, 9 dmg, arm 2 | Selected: Copper Works (Advanced) | The Dark Tower's iron golem (40 hp, 9 dmg): a machine built to guard machinery. |
| Block and Chain | `twilightforest:chain_block` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Charm Effect | `twilightforest:charm_effect` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Boat with Chest | `twilightforest:chest_boat` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Cube of Annihilation | `twilightforest:cube_of_annihilation` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Death Tome | `twilightforest:death_tome` | H | Code | - | - | 30 hp, 4 dmg, RangedAttack WaterAvoidingRandomFlying, shoots | Rejected | Lich Tower book; no library set. |
| Deer | `twilightforest:deer` | N | Code | twilightforest:clearing w15; twilightforest:dense_forest w15; twilightforest:dense_mushroo | - | 10 hp, AvoidEntity | Passive | Passive, neutral or tameable; no combat case. |
| Dwarf Rabbit | `twilightforest:dwarf_rabbit` | N | Code | twilightforest:clearing w10; twilightforest:dense_forest w10; twilightforest:dense_mushroo | - | 3 hp, AvoidEntity | Passive | Passive, neutral or tameable; no combat case. |
| Falling Ice | `twilightforest:falling_ice` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Fire Beetle | `twilightforest:fire_beetle` | H | Code | Twilight Forest | Labyrinth | 25 hp, 4 dmg, BreathAttack | Selected: Asterion (Advanced) | A cone of fire breath (BreathAttackGoal): Greek fire on legs, standing in for Asterion's Bombardier Beetle. |
| Giant Miner | `twilightforest:giant_miner` | H | Code | - | - | 80 hp, 2 dmg | Rejected | Belongs to another Twilight Forest structure. |
| Harbinger Cube | `twilightforest:harbinger_cube` | H | Code | - | - | 40 hp | Rejected | Belongs to another Twilight Forest structure. |
| Hedge Spider | `twilightforest:hedge_spider` | H | Code | - | - | - | Rejected | Hedge maze. |
| Helmet Crab | `twilightforest:helmet_crab` | H | Code | - | - | 13 hp, 3 dmg, arm 6, LeapAtTarget | Rejected | Stronghold crab; no set. |
| Hostile Wolf | `twilightforest:hostile_wolf` | H | Code | - | - | 20 hp, 2 dmg, Leap LeapAtTarget | Rejected | Belongs to another Twilight Forest structure. |
| Hydra | `twilightforest:hydra` | N | Code | - | - | 360 hp, shoots | Boss | Main boss (tier 2): out of scope. |
| Hydra Mortar | `twilightforest:hydra_mortar` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Ice Arrow | `twilightforest:ice_arrow` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Ice Crystal | `twilightforest:ice_crystal` | H | Code | - | - | 10 hp, 5 dmg | Rejected | The Snow Queen's summon. |
| Ice Snowball | `twilightforest:ice_snowball` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| King Spider | `twilightforest:king_spider` | H | Code | twilightforest:dark_forest w1 | - | 30 hp, 6 dmg | Rejected | Dark forest. |
| Knight Phantom | `twilightforest:knight_phantom` | H | Code | - | - | 35 hp, 1 dmg, PhantomAttackStart PhantomThrowWeapon PhantomUpdateFormationAndMove PhantomWatchAndAttack | Boss | Main boss (tier 1): out of scope. |
| Kobold | `twilightforest:kobold` | H | Code | twilightforest:dark_forest w10; twilightforest:underground w10 | - | 13 hp, 4 dmg, AvoidEntity FlockToSameKind RunAwayWhileHoldingBread SeekBread LeapAtTarget | Rejected | Hollow hills and dark forest. Was in Stone Labyrinth: blue-furred gnolls with no tie to a jungle ruin. |
| Lich | `twilightforest:lich` | H | Code | - | - | 100 hp, 3 dmg, AlwaysWatchTarget LichAbsorbMinions LichMinions LichPopMobs LichShadows, shoots | Boss | Main boss (tier 1): out of scope. |
| Lich Bolt | `twilightforest:lich_bolt` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Explosive Lich Bolt | `twilightforest:lich_bomb` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Lich Minion | `twilightforest:lich_minion` | H | Code | - | - | - | Rejected | Belongs to another Twilight Forest structure. |
| Lower Goblin Knight | `twilightforest:lower_goblin_knight` | H | Code | - | - | 20 hp, 4 dmg, RiderSpearAttack | Rejected | Goblin Knight Stronghold. |
| Loyal Zombie | `twilightforest:loyal_zombie` | H | Code | - | - | 40 hp, arm 3, FollowOwner OwnerHurtByTarget OwnerHurtTarget | Rejected | Belongs to another Twilight Forest structure. |
| Magic Painting | `twilightforest:magic_painting` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Maze Slime | `twilightforest:maze_slime` | H | Code | Twilight Forest | Labyrinth | - | Selected: Asterion (Normal) | A slime skinned in maze brick, native to a labyrinth: the cheap filler that already looks like the walls. |
| Minoshroom | `twilightforest:minoshroom` | H | Code | - | - | 120 hp, ChargeAttack GroundAttack | Boss | Main boss (tier 1): out of scope. |
| Minotaur | `twilightforest:minotaur` | H | Code | Twilight Forest | Labyrinth | 30 hp, ChargeAttack | Selected: Asterion (Advanced) | The labyrinth's herd under the Minotaur boss: a telegraphed charge (ChargeAttackGoal). |
| Mist Wolf | `twilightforest:mist_wolf` | H | Code | twilightforest:dark_forest w5 | - | 30 hp, 6 dmg, Leap LeapAtTarget | Rejected | Belongs to another Twilight Forest structure. |
| Moonworm | `twilightforest:moonworm_shot` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Mosquito Swarm | `twilightforest:mosquito_swarm` | H | Code | twilightforest:swamp w10 | - | 12 hp, 3 dmg | Rejected | Swamp. Could read as plague, but it is a surface swamp mob. |
| Naga | `twilightforest:naga` | H | Code | - | - | 120 hp, 5 dmg, AttemptToGoHome NagaSmash SimplifiedAttack | Boss | Main boss (tier 1): out of scope. |
| Nature Bolt | `twilightforest:nature_bolt` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Penguin | `twilightforest:penguin` | N | Code | twilightforest:glacier w10 | - | 10 hp | Passive | Passive, neutral or tameable; no combat case. |
| Pinch Beetle | `twilightforest:pinch_beetle` | H | Code | Twilight Forest | Labyrinth | 40 hp, 4 dmg, arm 2, ChargeAttack | Selected: Asterion (Advanced) | Charges, pinches and carries you off (40 hp): dangerous next to a spike pit or a spewer. |
| Progression Protection Box | `twilightforest:protection_box` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Quest Ram | `twilightforest:quest_ram` | N | Code | - | - | 70 hp, QuestRamEatWool | Passive | Passive, neutral or tameable; no combat case. |
| Raven | `twilightforest:raven` | N | Code | twilightforest:clearing w10; twilightforest:dense_forest w10; twilightforest:dense_mushroo | - | 10 hp | Passive | Passive, neutral or tameable; no combat case. |
| Redcap | `twilightforest:redcap` | H | Code | - | - | 20 hp, AvoidAnyEntity RedcapLightTNT RedcapShy | Rejected | Hollow hill goblin. |
| Redcap Sapper | `twilightforest:redcap_sapper` | H | Code | - | - | 30 hp, arm 2, AvoidAnyEntity RedcapLightTNT RedcapPlantTNT RedcapShy | Rejected | Hollow hill goblin with TNT. |
| Zombie | `twilightforest:rising_zombie` | H | Code | - | - | - | Rejected | Belongs to another Twilight Forest structure. |
| Roving Cube | `twilightforest:roving_cube` | H | Code | - | - | 10 hp, 5 dmg, CubeCenterOnSymbol CubeMoveToRedstoneSymbols | Rejected | Belongs to another Twilight Forest structure. |
| Seeker Arrow | `twilightforest:seeker_arrow` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Skeleton Druid | `twilightforest:skeleton_druid` | H | Code | twilightforest:dark_forest, spooky_forest (w5) | treehouses | RangedAttack, shoots | Selected: Stone Labyrinth (Advanced) | Nature bolts that poison: the priest of an overgrown ruin. |
| Moving Slide Trap | `twilightforest:slider` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Slime Beetle | `twilightforest:slime_beetle` | H | Code | Twilight Forest | Labyrinth | 25 hp, 4 dmg, AvoidEntity RangedAttack, shoots | Selected: Asterion (Normal) | Spits slowing slime from range and backs off (AvoidEntity + RangedAttack). Asterion's own roster is beetles; this is the nearest we have installed. |
| Slime Blob | `twilightforest:slime_blob` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Snow Guardian | `twilightforest:snow_guardian` | H | Code | - | - | 10 hp, 3 dmg | Rejected | Aurora Palace (10 hp). Was Frozen's defender; the Royal Draugr is the prison's own. |
| Snow Queen | `twilightforest:snow_queen` | H | Code | - | - | 200 hp, 7 dmg, HoverBeam HoverSummon HoverThenDrop | Boss | Main boss (tier 1): out of scope. |
| Squirrel | `twilightforest:squirrel` | N | Code | twilightforest:clearing w10; twilightforest:dense_forest w10; twilightforest:dense_mushroo | - | 1 hp, AvoidEntity | Passive | Passive, neutral or tameable; no combat case. |
| Stable Ice Core | `twilightforest:stable_ice_core` | H | Code | - | - | 3 dmg, RangedAttack | Rejected | Aurora Palace. Was in Frozen; the Stray and Elite Draugr already shoot. |
| Swarm Spider | `twilightforest:swarm_spider` | H | Code | - | - | 3 hp, 1 dmg | Rejected | Hollow hill. |
| Thrown Block | `twilightforest:thrown_block` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Ice Bomb | `twilightforest:thrown_ice` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Thrown Weapon | `twilightforest:thrown_wep` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Tiny Bird | `twilightforest:tiny_bird` | N | Code | twilightforest:clearing w15; twilightforest:dense_forest w15; twilightforest:dense_mushroo | - | 1 hp, AvoidEntity | Passive | Passive, neutral or tameable; no combat case. |
| Death Tome Bolt | `twilightforest:tome_bolt` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Towerwood Borer | `twilightforest:towerwood_borer` | H | Code | - | - | 15 hp, 5 dmg, ClimbOnTopOfPowderSnow HideInTowerwood SummonBorers | Rejected | Dark Tower silverfish. |
| Troll | `twilightforest:troll` | H | Code | - | - | 30 hp, 7 dmg, FleeSun RangedAttack RestrictSun | Rejected | Troll caves (highlands). |
| Unstable Ice Core | `twilightforest:unstable_ice_core` | H | Code | - | - | 3 dmg | Rejected | Aurora Palace exploder; the Snow Creeper does the same with a better aftermath. |
| Upper Goblin Knight | `twilightforest:upper_goblin_knight` | H | Code | - | - | 30 hp, 8 dmg, HeavySpearAttack | Rejected | Goblin Knight Stronghold; as above. |
| Ur-Ghast | `twilightforest:ur_ghast` | H | Code | - | - | 250 hp, GhastLook GhastguardAttack GhastguardHomedFlight GhastguardRandomFly UrGhastFlight, shoots | Boss | Main boss (tier 3): out of scope. |
| Twilight Scepter Bolt | `twilightforest:wand_bolt` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Winter Wolf | `twilightforest:winter_wolf` | H | Code | twilightforest:snowy_forest (w5) | none | 30 hp, 6 dmg, BreathAttack Leap LeapAtTarget | Selected: Frozen Prison (Advanced) | A cone of frost breath and a leap. |
| Wraith | `twilightforest:wraith` | H | Code | - | - | 20 hp, 5 dmg, SimplifiedAttack FlyTowardsTarget LookAround MoveTowardsHome RandomFloatAround | Rejected | Hollow hill ghost; the Graveyard's Wraith is the better model. |
| Yeti | `twilightforest:yeti` | H | Code | twilightforest:snowy_forest w5 | - | 20 hp, ThrowRider | Rejected | Snowy forest; throws its rider. Frozen has enough. |

## unusualfishmod

`unusualfishmod-1.1.10.jar`: 56 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Aero Mono | `unusualfishmod:aero_mono` | N | Code | ocean w30 | - | 2 hp, FollowSchoolLeader TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Amber Goby | `unusualfishmod:amber_goby` | N | Code | warm_ocean w30 | - | 2 hp, FollowSchoolLeader TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Bark Angelfish | `unusualfishmod:bark_angelfish` | N | Code | swamp w30 | - | 2 hp, FollowSchoolLeader TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Beaked Herring | `unusualfishmod:beaked_herring` | N | Code | ocean w15 | - | 2 hp, FollowSchoolLeader TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Blackcap Snail | `unusualfishmod:blackcap_snail` | N | Code | river w30 | - | 4 hp, arm 4, TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Blind Sailfin | `unusualfishmod:blindsailfin` | N | Code | #is_overworld w30 | - | 4 hp, BottomStroll TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Blizzardfin Tuna | `unusualfishmod:blizzardfin` | N | Code | frozen_ocean w30 | - | 20 hp, 3 dmg, FollowSchoolLeader TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Brick Snail | `unusualfishmod:brick_snail` | N | Code | ocean w30 | - | 4 hp, arm 4, TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Celestial Fish | `unusualfishmod:celestial` | H | Code | ocean w2 | - | 40 hp, 2 dmg, TryFindWater | Rejected | Fish. |
| Circus Fish | `unusualfishmod:circus` | N | Code | lukewarm_ocean w30 | - | 8 hp, TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Clownthorn Shark | `unusualfishmod:clownthorn_shark` | N | Code | warm_ocean w30 | - | 10 hp, BottomStroll TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Copperflame Anthias | `unusualfishmod:copperflame` | N | Code | lukewarm_ocean w30 | - | 2 hp, FollowSchoolLeader TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Skrimp | `unusualfishmod:coral_skrimp` | N | Code | warm_ocean w30 | - | 4 hp, TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Crimsonshell Squid | `unusualfishmod:crimsonshell` | H | Code | deep_ocean w30 | - | 10 hp, 3 dmg, arm 2, BottomStroll BreedableWaterAnimalBreed ResetUniversalAngerTarget SquidLayEggs TryFindWate | Rejected | Fish. |
| Deep Crawler | `unusualfishmod:deep_crawler` | N | Code | #is_overworld w30 | - | 8 hp, arm 10, AvoidEntity TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Demon Herring | `unusualfishmod:demon_herring` | N | Code | deep_ocean w20 | - | 1 hp, FollowSchoolLeader TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Drooping Gourami | `unusualfishmod:drooping_gourami` | N | Code | mangrove_swamp w30 | - | 5 hp, FollowSchoolLeader TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Duality Damselfish | `unusualfishmod:duality_damselfish` | N | Code | warm_ocean w10 | - | 2 hp, FollowSchoolLeader TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Eyelash Fish | `unusualfishmod:eyelash` | N | Code | #is_jungle w20 | - | 2 hp, FollowSchoolLeader | Passive | Passive, neutral or tameable; no combat case. |
| Forkfish | `unusualfishmod:forkfish` | N | Code | lukewarm_ocean w20 | - | 5 hp, TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Freshwater Mantis | `unusualfishmod:freshwater_mantis` | H | Code | #is_jungle w10 | - | 4 hp, 1 dmg, TryFindWater | Rejected | Fish. |
| Gnasher | `unusualfishmod:gnasher` | H | Code | deep_ocean w10 | - | 60 hp, 8 dmg, RangedAttack TryFindWater | Rejected | Fish. |
| Hatchet Fish | `unusualfishmod:hatchet_fish` | N | Code | #is_overworld w30 | - | 2 hp, FollowSchoolLeader TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Tiger Jungle Shark | `unusualfishmod:jungleshark` | H | Code | #is_jungle w20 | - | 20 hp, 3 dmg, TryFindWater | Rejected | Fish. |
| Kalappa | `unusualfishmod:kalappa` | H | Code | mushroom_fields w8 | - | 40 hp, 8 dmg, arm 15 | Rejected | Fish. |
| Mossthorn | `unusualfishmod:mossthorn` | N | Code | lush_caves w20 | - | 10 hp, FollowSchoolLeader TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Muddytop Snail | `unusualfishmod:muddytop` | N | Code | mangrove_swamp w20 | - | 4 hp, arm 8, TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Pickle Fish | `unusualfishmod:picklefish` | N | Code | lukewarm_ocean w10 | - | 2 hp, BottomStroll TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Pinkfin Idol | `unusualfishmod:pinkfin` | H | Code | frozen_river w20 | - | 10 hp, 2 dmg, TryFindWater | Rejected | Fish. |
| Porcupine Lobster | `unusualfishmod:porcupine_lobsta` | N | Code | deep_lukewarm_ocean w20 | - | 4 hp, 3 dmg, arm 7, TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Prawn | `unusualfishmod:prawn` | H | Code | dripstone_caves w20 | - | 16 hp, 5 dmg | Rejected | Fish. |
| Prismarine Spear | `unusualfishmod:prismarine_spear` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Rhino Tetra | `unusualfishmod:rhino_tetra` | H | Code | savanna w10 | - | 10 hp, 2 dmg, FollowSchoolLeader ResetUniversalAngerTarget TryFindWater | Rejected | Fish. |
| Ripper | `unusualfishmod:ripper` | H | Code | river w10 | - | 10 hp, 2 dmg, FollowSchoolLeader TryFindWater | Rejected | Fish. |
| Rootball | `unusualfishmod:rootball` | H | Code | - | - | 3 hp, 2 dmg, AvoidEntity CustomSwell | Rejected | Fish. |
| Roughback Guitarfish | `unusualfishmod:roughback_guitarfish` | N | Code | swamp w20 | - | 16 hp, 1 dmg, TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Sailor Barb | `unusualfishmod:sailor_barb` | N | Code | swamp,mangrove_swamp w30 | - | 2 hp, FollowSchoolLeader TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Sea Mosquito | `unusualfishmod:sea_mosquito` | N | Code | warm_ocean w10 | - | 6 hp, BottomStroll TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Sea Pancake | `unusualfishmod:sea_pancake` | H | Code | lukewarm_ocean w5 | - | 30 hp, 5 dmg, BottomStroll TryFindWater | Rejected | Fish. |
| Crowned Spider | `unusualfishmod:sea_spider` | N | Code | deep_ocean w15 | - | 4 hp, TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Sea Spike | `unusualfishmod:sea_spike` | N | Registry only | - | - | shoots | Not a mob | Projectile, effect, part or vehicle. |
| Shockcat | `unusualfishmod:shockcat` | H | Code | #is_overworld w20 | - | 10 hp, 4 dmg, TryFindWater | Rejected | Fish. |
| Lobed Skipper | `unusualfishmod:skipper` | N | Code | mangrove_swamp w8 | - | 5 hp | Passive | Passive, neutral or tameable; no combat case. |
| Sneep Snorp | `unusualfishmod:sneep_snorp` | N | Code | warm_ocean w30 | - | 2 hp, FollowSchoolLeader TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Frosty Fin | `unusualfishmod:snowflaketail` | N | Code | frozen_ocean w20 | - | 2 hp, FollowSchoolLeader TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Spindlefish | `unusualfishmod:spindlefish` | N | Code | warm_ocean w20 | - | 5 hp, TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Spoon Shark | `unusualfishmod:spoon_shark` | H | Code | lukewarm_ocean w20 | - | 10 hp, 1 dmg | Rejected | Fish. |
| Squoddle | `unusualfishmod:squoddle` | N | Code | deep_lukewarm_ocean w10 | - | 4 hp, 2 dmg, TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Stout Bichir | `unusualfishmod:stout_bichir` | H | Code | mangrove_swamp w10 | - | 30 hp, 4 dmg, TryFindWater | Rejected | Fish. |
| Tiger Pufferfish | `unusualfishmod:tiger_puffer` | H | Code | warm_ocean w20 | - | 20 hp, 4 dmg, TryFindWater | Rejected | Fish. |
| Tribble | `unusualfishmod:tribble` | N | Code | deep_ocean w30 | - | 5 hp, arm 10 | Passive | Passive, neutral or tameable; no combat case. |
| Triple Twirl Pleco | `unusualfishmod:triple_twirl_pleco` | N | Code | river w10 | - | 8 hp, arm 5, BottomStroll TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Trumpet Squid | `unusualfishmod:trumpet_squid` | H | Code | deep_lukewarm_ocean w30 | - | 15 hp, 4 dmg, arm 10, BreedableWaterAnimalBreed SquidLayEggs TryFindWater, shoots | Rejected | Fish. |
| Volt Anglerfish | `unusualfishmod:volt_angler` | H | Code | deep_cold_ocean w30 | - | 16 hp, 4 dmg, BottomStroll ResetUniversalAngerTarget TryFindWater | Rejected | Fish. |
| Mana Jellyfish | `unusualfishmod:wizard_jelly` | N | Code | ocean w20 | - | 4 hp, 2 dmg, FollowSchoolLeader TryFindWater | Passive | Passive, neutral or tameable; no combat case. |
| Zebra Cornetfish | `unusualfishmod:zebra_cornetfish` | H | Code | warm_ocean w20 | - | 20 hp, 2 dmg, TryFindWater | Rejected | Fish. |

## vzling

`vzling-0.98.8-1.20.1-forge.jar`: 3 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Example Mob | `vzling:example_mob` | H | Code | - | - | 100 hp, Freeze LookAtTarget MoveToTarget | Rejected | No set fits its look or habitat. |
| Falling Block | `vzling:falling_block` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |
| Tilting Block | `vzling:tilting_block` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |

## walking crops

`walking crops-1.0.7.jar`: 69 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Barney | `dtx:barney` | H | Code | - | - | 40 hp, 6 dmg, arm 0.8 | Rejected | Vegetable mobs (comedy); no set. |
| Barney Jr | `dtx:barney_jr` | H | Code | - | - | 16 hp, 8 dmg | Rejected | Vegetable mobs (comedy); no set. |
| Bebe | `dtx:bebe` | H | Code | - | - | 4 hp, 2 dmg | Rejected | Vegetable mobs (comedy); no set. |
| Mellow Raider | `dtx:mellow_raider` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| papal | `dtx:papal` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| papon | `dtx:papon` | H | Code | - | - | 30 hp, 6 dmg, arm 0.8 | Rejected | Vegetable mobs (comedy); no set. |
| remolachon | `dtx:remolachon` | H | Code | - | - | 24 hp, 8 dmg, arm 0.4 | Rejected | Vegetable mobs (comedy); no set. |
| zanahorial | `dtx:zanahorial` | H | Code | - | - | 18 hp, 4 dmg, arm 0.2 | Rejected | Vegetable mobs (comedy); no set. |
| Barney | `test:barney` | H | Code | - | - | 40 hp, 6 dmg, arm 0.8 | Rejected | Vegetable mobs (comedy); no set. |
| Barney Jr | `test:barney_jr` | H | Code | - | - | 16 hp, 8 dmg | Rejected | Vegetable mobs (comedy); no set. |
| Bebe | `test:bebe` | H | Code | - | - | 4 hp, 2 dmg | Rejected | Vegetable mobs (comedy); no set. |
| Beetroot | `test:beetroot` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Carrot | `test:carrot` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Champa | `test:champa` | H | Code | - | - | 40 hp, 8 dmg | Rejected | Vegetable mobs (comedy); no set. |
| King | `test:king` | H | Code | - | - | 50 hp, 10 dmg, arm 2 | Rejected | Vegetable mobs (comedy); no set. |
| Mellow | `test:mellow` | H | Code | - | - | 40 hp, 6 dmg, arm 2 | Rejected | Vegetable mobs (comedy); no set. |
| Mellow Raider | `test:mellow_raider` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| papal | `test:papal` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| papal pumpkin | `test:papal pumpkin` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| papon | `test:papon` | H | Code | - | - | 30 hp, 6 dmg, arm 0.8 | Rejected | Vegetable mobs (comedy); no set. |
| Potato | `test:potato` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| remolachon | `test:remolachon` | H | Code | - | - | 24 hp, 8 dmg, arm 0.4 | Rejected | Vegetable mobs (comedy); no set. |
| zanahorial | `test:zanahorial` | H | Code | - | - | 18 hp, 4 dmg, arm 0.2 | Rejected | Vegetable mobs (comedy); no set. |
| Barney | `wc:barney` | H | Code | - | - | 40 hp, 6 dmg, arm 0.8 | Rejected | Vegetable mobs (comedy); no set. |
| Barney Jr | `wc:barney_jr` | H | Code | - | - | 16 hp, 8 dmg | Rejected | Vegetable mobs (comedy); no set. |
| Bebe | `wc:bebe` | H | Code | - | - | 4 hp, 2 dmg | Rejected | Vegetable mobs (comedy); no set. |
| Mellow Raider | `wc:mellow_raider` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| papal | `wc:papal` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| papon | `wc:papon` | H | Code | - | - | 30 hp, 6 dmg, arm 0.8 | Rejected | Vegetable mobs (comedy); no set. |
| remolachon | `wc:remolachon` | H | Code | - | - | 24 hp, 8 dmg, arm 0.4 | Rejected | Vegetable mobs (comedy); no set. |
| zanahorial | `wc:zanahorial` | H | Code | - | - | 18 hp, 4 dmg, arm 0.2 | Rejected | Vegetable mobs (comedy); no set. |
| Barney | `wk:barney` | H | Code | - | - | 40 hp, 6 dmg, arm 0.8 | Rejected | Vegetable mobs (comedy); no set. |
| Barney Jr | `wk:barney_jr` | H | Code | - | - | 16 hp, 8 dmg | Rejected | Vegetable mobs (comedy); no set. |
| Bebe | `wk:bebe` | H | Code | - | - | 4 hp, 2 dmg | Rejected | Vegetable mobs (comedy); no set. |
| Mellow Raider | `wk:mellow_raider` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| papal | `wk:papal` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| papon | `wk:papon` | H | Code | - | - | 30 hp, 6 dmg, arm 0.8 | Rejected | Vegetable mobs (comedy); no set. |
| remolachon | `wk:remolachon` | H | Code | - | - | 24 hp, 8 dmg, arm 0.4 | Rejected | Vegetable mobs (comedy); no set. |
| zanahorial | `wk:zanahorial` | H | Code | - | - | 18 hp, 4 dmg, arm 0.2 | Rejected | Vegetable mobs (comedy); no set. |
| Barney | `wkcr:barney` | H | Code | taiga,old_growth_pine_taiga,old_growth_spruce_taiga,snowy_taiga,forest,birch_forest,old_gr | - | 40 hp, 6 dmg, arm 0.8 | Rejected | Vegetable mobs (comedy); no set. |
| Barney Jr | `wkcr:barney_jr` | H | Code | taiga,old_growth_pine_taiga,old_growth_spruce_taiga,snowy_taiga w80 | - | 16 hp, 8 dmg | Rejected | Vegetable mobs (comedy); no set. |
| Bebe | `wkcr:bebe` | H | Code | - | - | 4 hp, 2 dmg | Rejected | Vegetable mobs (comedy); no set. |
| Champa | `wkcr:champa` | H | Code | - | - | 40 hp, 8 dmg | Rejected | Vegetable mobs (comedy); no set. |
| Colmeno | `wkcr:colmeno` | H | Code | flower_forest,plains,sunflower_plains,meadow,cherry_grove,forest,birch_forest,old_growth_b | - | 60 hp, 8 dmg, arm 3, shoots | Rejected | Vegetable mobs (comedy); no set. |
| Droplet | `wkcr:droplet` | H | Code | - | - | 15 hp, 6 dmg, arm 0.5, shoots | Rejected | Vegetable mobs (comedy); no set. |
| King | `wkcr:king` | H | Code | plains,sunflower_plains,meadow,forest,flower_forest,birch_forest,old_growth_birch_forest,d | - | 50 hp, 10 dmg, arm 2 [miniboss tag] | Rejected | Groid miniboss; its theme matches no Delve set. |
| Mamut | `wkcr:mamut` | H | Code | - | - | 30 hp, 12 dmg, arm 1.5, shoots | Rejected | Vegetable mobs (comedy); no set. |
| Mellow | `wkcr:mellow` | H | Code | jungle,bamboo_jungle,sparse_jungle,beach,warm_ocean w60 | - | 40 hp, 6 dmg, arm 2 | Rejected | Vegetable mobs (comedy); no set. |
| Papon | `wkcr:papon` | H | Code | plains,sunflower_plains,meadow,forest,flower_forest,birch_forest,old_growth_birch_forest,d | - | 30 hp, 6 dmg, arm 0.8 | Rejected | Vegetable mobs (comedy); no set. |
| Papoteus | `wkcr:papoteus` | H | Code | plains,sunflower_plains,meadow,forest,flower_forest,birch_forest,old_growth_birch_forest,d | - | 48 hp, 8 dmg, arm 2.4 | Rejected | Vegetable mobs (comedy); no set. |
| Patatus | `wkcr:patatus` | H | Code | - | - | 10 hp, 3 dmg | Rejected | Vegetable mobs (comedy); no set. |
| Remolachon | `wkcr:remolachon` | H | Code | plains,sunflower_plains,meadow,forest,flower_forest,birch_forest,old_growth_birch_forest,d | - | 24 hp, 8 dmg, arm 0.4 | Rejected | Vegetable mobs (comedy); no set. |
| Remolachus | `wkcr:remolachus` | H | Code | plains,sunflower_plains,meadow,forest,flower_forest,birch_forest,old_growth_birch_forest,d | - | 42 hp, 10 dmg, arm 1.2 | Rejected | Vegetable mobs (comedy); no set. |
| Zanahorial | `wkcr:zanahorial` | H | Code | plains,sunflower_plains,meadow,forest,flower_forest,birch_forest,old_growth_birch_forest,d | - | 18 hp, 4 dmg, arm 0.2 | Rejected | Vegetable mobs (comedy); no set. |
| Zanahorius | `wkcr:zanahorius` | H | Code | plains,sunflower_plains,meadow,forest,flower_forest,birch_forest,old_growth_birch_forest,d | - | 36 hp, 6 dmg, arm 0.8 | Rejected | Vegetable mobs (comedy); no set. |
| Barney | `wkcrs:barney` | H | Code | - | - | 40 hp, 6 dmg, arm 0.8 | Rejected | Vegetable mobs (comedy); no set. |
| Barney Jr | `wkcrs:barney_jr` | H | Code | - | - | 16 hp, 8 dmg | Rejected | Vegetable mobs (comedy); no set. |
| Bebe | `wkcrs:bebe` | H | Code | - | - | 4 hp, 2 dmg | Rejected | Vegetable mobs (comedy); no set. |
| Beetroot | `wkcrs:beetroot` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Carrot | `wkcrs:carrot` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| Champa | `wkcrs:champa` | H | Code | - | - | 40 hp, 8 dmg | Rejected | Vegetable mobs (comedy); no set. |
| King | `wkcrs:king` | H | Code | - | - | 50 hp, 10 dmg, arm 2 | Rejected | Vegetable mobs (comedy); no set. |
| Mellow | `wkcrs:mellow` | H | Code | - | - | 40 hp, 6 dmg, arm 2 | Rejected | Vegetable mobs (comedy); no set. |
| Mellow Raider | `wkcrs:mellow_raider` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| papal | `wkcrs:papal` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| papon | `wkcrs:papon` | H | Code | - | - | 30 hp, 6 dmg, arm 0.8 | Rejected | Vegetable mobs (comedy); no set. |
| Potato | `wkcrs:potato` | N | Registry only | - | - | - | Registry only | Name in the language file; no entity class resolved, so not evaluated. |
| remolachon | `wkcrs:remolachon` | H | Code | - | - | 24 hp, 8 dmg, arm 0.4 | Rejected | Vegetable mobs (comedy); no set. |
| zanahorial | `wkcrs:zanahorial` | H | Code | - | - | 18 hp, 4 dmg, arm 0.2 | Rejected | Vegetable mobs (comedy); no set. |

## Yazz's Dungeons The Sequel

`Yazz's Dungeons The Sequel - 1.20.1 - 1.0.1.jar`: 4 entities

| Entity | Registry ID | H/N | Inspection | Biome spawning | Structures | Combat (from code) | Decision | Reason |
|---|---|---|---|---|---|---|---|---|
| Excavator | `ydtwo:excavator` | H | Full | - | - | 24 hp, 6.75 dmg, arm 5, ExcavatorAttack | Rejected | An illager miner that breaks blocks. |
| Flame Construct | `ydtwo:flame_construct` | H | Full | Yazz's Dungeons | Yazz dungeon rooms | 20 hp, 5 dmg, arm 5, FlameConstructCombat | Selected: Copper Works (Normal) | A furnace on legs with a brazier head (fire, knockback): machinery that walks. |
| Twisted Warden | `ydtwo:twisted_warden` | H | Code | - | - | 500 hp, 20 dmg, arm 10, TwistedWardenAttack, shoots | Boss | Main boss (tier 4): out of scope. |
| Soul | `ydtwo:wraithlight_soul` | N | Registry only | - | - | - | Not a mob | Projectile, effect, part or vehicle. |

## Special Mobs: species not ported

`specialmobs-1.20.1-4.1.25.jar` (the attached variant mod): 154 ids, 63 ported as `groidcinematics:sm_*` (above), 91 not. Each is its vanilla family's body with a skin and one mechanic; these were read from the class list and names only (`Registry only`) and are not selectable until ported.

| Entity | Registry ID | Note |
|---|---|---|
| Abyssal Drowned | `specialmobs:abyssaldrowned` | water or fishing variant: no water rooms |
| Albino Silverfish | `specialmobs:albinosilverfish` | not ported |
| Blackberry Slime | `specialmobs:blackberryslime` | not ported |
| Blaze | `specialmobs:blaze` | vanilla base species or projectile |
| Blueberry Slime | `specialmobs:blueberryslime` | not ported |
| Bone Shrapnel | `specialmobs:bone_shrapnel` | vanilla base species or projectile |
| Bouncing Magma Cube | `specialmobs:bouncingmagmacube` | not ported |
| Drowned Brute | `specialmobs:brutedrowned` | water or fishing variant: no water rooms |
| Skeleton Brute | `specialmobs:bruteskeleton` | giant / brute stat variant |
| Wither Skeleton Brute | `specialmobs:brutewitherskeleton` | giant / brute stat variant |
| Zombified Piglin Brute | `specialmobs:brutezombifiedpiglin` | giant / brute stat variant |
| Caramel Slime | `specialmobs:caramelslime` | not ported |
| Cave Spider | `specialmobs:cavespider` | vanilla base species or projectile |
| Corporeal Shift Ghast | `specialmobs:corporealshiftghast` | not ported |
| Creeper | `specialmobs:creeper` | vanilla base species or projectile |
| Death Creeper | `specialmobs:deathcreeper` | not ported |
| Dirt Creeper | `specialmobs:dirtcreeper` | not ported |
| Witch of Domination | `specialmobs:dominationwitch` | not ported |
| Doom Creeper | `specialmobs:doomcreeper` | not ported |
| Drowned | `specialmobs:drowned` | vanilla base species or projectile |
| Drowning Creeper | `specialmobs:drowningcreeper` | not ported |
| Ember | `specialmobs:emberblaze` | not ported |
| Endercreeper | `specialmobs:endercreeper` | not ported |
| Enderman | `specialmobs:enderman` | vanilla base species or projectile |
| Fighter Ghast | `specialmobs:fighterghast` | not ported |
| Cave Firefang | `specialmobs:firecavespider` | not ported |
| Fire Creeper | `specialmobs:firecreeper` | not ported |
| Firefang | `specialmobs:firespider` | not ported |
| Fishing Bobber | `specialmobs:fishing_bobber` | vanilla base species or projectile |
| Drowned Fisher | `specialmobs:fishingdrowned` | water or fishing variant: no water rooms |
| Fishing Silverfish | `specialmobs:fishingsilverfish` | water or fishing variant: no water rooms |
| Fishing Zombie | `specialmobs:fishingzombie` | water or fishing variant: no water rooms |
| Zombified Fishing Piglin | `specialmobs:fishingzombifiedpiglin` | water or fishing variant: no water rooms |
| Flame Enderman | `specialmobs:flameenderman` | not ported |
| Flying Cave Spider | `specialmobs:flyingcavespider` | not ported |
| Flying Silverfish | `specialmobs:flyingsilverfish` | not ported |
| Frozen Drowned | `specialmobs:frozendrowned` | water or fishing variant: no water rooms |
| Ghast | `specialmobs:ghast` | vanilla base species or projectile |
| Drowned Giant | `specialmobs:giantdrowned` | water or fishing variant: no water rooms |
| Giant Skeleton | `specialmobs:giantskeleton` | giant / brute stat variant |
| Giant Spider | `specialmobs:giantspider` | giant / brute stat variant |
| Giant Wither Skeleton | `specialmobs:giantwitherskeleton` | giant / brute stat variant |
| Giant Zombie | `specialmobs:giantzombie` | giant / brute stat variant |
| Giant Zombified Piglin | `specialmobs:giantzombifiedpiglin` | giant / brute stat variant |
| Grape Slime | `specialmobs:grapeslime` | not ported |
| Drowned Hunger | `specialmobs:hungrydrowned` | water or fishing variant: no water rooms |
| Hungry Spider | `specialmobs:hungryspider` | not ported |
| Hungry Zombified Piglin | `specialmobs:hungryzombifiedpiglin` | not ported |
| Husk | `specialmobs:huskzombie` | not ported |
| Incorporeal Fireball | `specialmobs:incorporeal_fireball` | vanilla base species or projectile |
| Jumping Creeper | `specialmobs:jumpingcreeper` | not ported |
| King Ghast | `specialmobs:kingghast` | not ported |
| Drowned Knight | `specialmobs:knightdrowned` | water or fishing variant: no water rooms |
| Zombified Piglin Knight | `specialmobs:knightzombifiedpiglin` | not ported |
| Lemon Slime | `specialmobs:lemonslime` | not ported |
| Magma Cube | `specialmobs:magmacube` | vanilla base species or projectile |
| Mini Enderman | `specialmobs:minienderman` | not ported |
| Boat | `specialmobs:mob_boat` | vanilla base species or projectile |
| Pale Cave Spider | `specialmobs:palecavespider` | not ported |
| Pirate Skeleton | `specialmobs:pirateskeleton` | not ported |
| Drowned Plague | `specialmobs:plaguedrowned` | water or fishing variant: no water rooms |
| Plagued Piglin | `specialmobs:plaguezombifiedpiglin` | not ported |
| Venomous Silverfish | `specialmobs:poisonsilverfish` | not ported |
| Poison Skeleton | `specialmobs:poisonskeleton` | not ported |
| "Pufferfish" | `specialmobs:puffersilverfish` | water or fishing variant: no water rooms |
| Queen Ghast | `specialmobs:queenghast` | not ported |
| Scope Creeper | `specialmobs:scopecreeper` | not ported |
| Silverfish | `specialmobs:silverfish` | vanilla base species or projectile |
| Skeleton | `specialmobs:skeleton` | vanilla base species or projectile |
| Skeleton Creeper | `specialmobs:skeletoncreeper` | not ported |
| Slab Fireball | `specialmobs:slab_fireball` | vanilla base species or projectile |
| Slab Ghast | `specialmobs:slabghast` | not ported |
| Slime | `specialmobs:slime` | vanilla base species or projectile |
| Sniper Wither Skeleton | `specialmobs:sniperwitherskeleton` | not ported |
| Spider | `specialmobs:spider` | vanilla base species or projectile |
| Strawberry Slime | `specialmobs:strawberryslime` | not ported |
| Thief Enderman | `specialmobs:thiefenderman` | not ported |
| Tropical Drowned | `specialmobs:tropicaldrowned` | water or fishing variant: no water rooms |
| Unholy Ghast | `specialmobs:unholyghast` | not ported |
| Vampire Piglin | `specialmobs:vampirezombifiedpiglin` | not ported |
| Water Cave Spider | `specialmobs:watercavespider` | water or fishing variant: no water rooms |
| Watermelon Slime | `specialmobs:watermelonslime` | water or fishing variant: no water rooms |
| Water Spider | `specialmobs:waterspider` | water or fishing variant: no water rooms |
| Witch of the Wilds | `specialmobs:wildswitch` | not ported |
| Wind Witch | `specialmobs:windwitch` | not ported |
| Witch | `specialmobs:witch` | vanilla base species or projectile |
| Witch Cave Spider | `specialmobs:witchcavespider` | not ported |
| Witch Spider | `specialmobs:witchspider` | not ported |
| Wither Skeleton | `specialmobs:witherskeleton` | vanilla base species or projectile |
| Zombie | `specialmobs:zombie` | vanilla base species or projectile |
| Zombified Piglin | `specialmobs:zombifiedpiglin` | vanilla base species or projectile |
