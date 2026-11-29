# Third-party material

- **Chalk** by mortuusars (MIT, https://github.com/mortuusars/Chalk, v1.6.7): the X and arrow mark textures and the chalk item texture/model in
  `assets/groidcinematics/textures/block/chalk_*.png`, `textures/item/chalk.png`, `models/item/chalk.json`. The code (`memory/Chalk.java`) is our own.
- **The Memory Hall's building** (`structures/memory/hall.nbt`): the owner's schematic of the Dark Souls III shrine, a bloxelizer.com voxel build of FromSoftware's level, edited (docs/delve/MEMORY_HALL.md). Not ours to publish on its own.
- **The blacksmith** (`entity/memory/smith`: geo, idle animation, Andre texture): Dark Souls Expansion 5.2.1 (MCreator, All Rights Reserved; pack-mod art, permitted for this private pack), its `blacksmithgeo` model and `andre_texture`, unchanged. Used by `SmithNpc` in the Memory Hall and the Delve.
- **Cave Dweller** (MIT): not copied; its body and sounds are used by registry name when the mod is installed (`memory/Dread.java`).
- **Icons recoloured from pack-mod art** (codixel, 2026-11-29; pack-mod art, permitted for this private pack): the Ashes (`textures/gui/smith/ashes.png`, `textures/item/ashes.png`) from Apotheosis' `gem_dust.png` (MIT); the smith's anvil (`textures/gui/smith/anvil.png`) drawn by us with grain sampled from L2 Complements' `eternal_anvil.png`; Beast Essence (`textures/item/beast_essence.png`): Block Factory's Bosses' `skull.png` sunk into Apotheosis' `gem_dust.png` (its 12-frame animation), recoloured to beast blood.

## Ported bosses (memory trial bosses: none is world-generated or craftable to summon; the Mech Monstrosity, the Wraith, Archaion's Last of Deepslate and Asterion's Minotaur are the newest)

Each is ported whole into `com.groid.cinematics.added.<name>` (decompiled, remapped, changes marked `GROID`), registered from `HandMobs.init`
(GeckoLib only); its resources sit under `*/<name>/` in our namespace, copied by `tools/port_mod_assets.py`. The owner obtained each author's
permission (recorded 2026-11-01); the notices are `docs/notices/NOTICE-<name>.txt`.

- **Infinity Golem** by gi050 (MCreator, InfinityGolem 1.0.0): `added/infinitygolem`. `/groid infinitygolem summon|cleanup`.
- **Souls Like Bosses** by Johann (1.0.4): the Nightlord, Melkor, Melkor's Keep, the Tree of Light (its crown only: the trunk lagged everything), the Dark Moon Greatsword, the Spear of Melkor:
  `added/soulslike`. `/groid soulslike nightlord|melkor spawn`, `/groid soulslike arena keep|tree`.
  Souls Like Bosses 1.1.2 adds the Cinder bosses (Abyss Watchers, Soul of Cinder, Lothric, Time Eraser) and their arenas: `added/soulslike/cinder`, `docs/bosses/CINDER_BOSSES.md`.
- **Slopstrocity** by Meme Man, LaDiamond, Boxknight (MIT, NeoForge 1.21.1, backported): `added/slopstrocity`, its Slopping Arena.
  `/groid slopstrocity summon|cleanup|arena`.
- **The Devourer of Gods** by Yuruni (DoG 1.2.0; models CC BY 4.0 by SCOURGE NERDS): `added/devourer`, its mixins in `groidcinematics.devourer.mixins.json`.
  Not ported: the soundtrack (DM DOKURO's), its disc, the config screens and sync, the Ender Dragon devour cameo (a world event), the Cosmic Worm recipe.
  `/groid devourer ...`.
- **The Abyssal Corrupter** by EdDYON (1.0.0; model by Black Star Glitters): `added/abyssal`, the summoning altar (no recipe) and its ritual site.
  `/groid abyssal test ...` (creative).
- **Mech Monstrosity** (a memory boss) by bbsdbz / Judica (MCreator, MechMonstrosity 1.19.2 Beta 0.2.1, All Rights Reserved, with permission): `added/mechmonstrosity`, ported from
  1.19.2 / GeckoLib 3 to 1.20.1 / GeckoLib 4 (decompiled, SRG names remapped to Mojang's, damage sources moved to the 1.20 data-driven ones: its "ignore armour" hits are
  plain mob attacks now). The boss, its second form (`mech_monstrosity_02`) and its missile, rocket and MBA-05/14 drones; its attacks run off the
  `mech_monstrosity_data` attribute (`procedures/`). Groid additions (docs/bosses/MECH_MONSTROSITY.md): a brain (`combat/`), a server-driven animation driver, smoothed and new
  animations, two gatling guns on the model, and five new attacks (laser, gatling, tesla, missile salvo, EMP) built from real entities (`fx/`, `client/fx/`). Not ported: creative tab, spawn eggs, the MBA-03 hand weapon. Sounds are `mech_*`, resources under `*/mechmonstrosity/`.
  `/groid mechmonstrosity summon|cleanup`; dev frames `-Pautoshot=portedmech`.
- **Archaion** by Ratrod (1.21.1-1.4.4, NeoForge, All Rights Reserved, with permission recorded 2026-11-02): `added/archaion`, backported to Forge 1.20.1. The Last of Deepslate (the
  boss: asleep until woken, `wake` or an Echo Shard), his Archaics (Slated, Wight, Brave, Deepslate Sentinel, Haunter, Grimoray), and the **Ancient Keep** dungeon (a jigsaw: 22 rooms in
  `data/groidcinematics/structures/archaion/ancient_keep`, pools under `worldgen/template_pool/archaion`) with its reinforced-deepslate blocks, hologram and teleporter blocks. Its
  aaa_particles (Effekseer) effects are vanilla particle bursts instead (`fx/`); its mixins are gone (a transient attack-damage modifier and a tick event do the same); its trial spawner markers
  become vanilla spawners (`worldgen/DeepslateVaultProcessor`); its vaults, items, boss music, structure fog and world generation are not ported; `misc_room` is empty in the original jar so the
  Keep leaves it out. `/groid archaion summon lod|brave|slated|wight|sentinel|grimoray|haunter`, `wake`, `cleanup`, `keep` (lays the Keep out at your feet); dev frames `-Pautoshot=portedarch`.
- **Asterion** by DarkFox and Kronoz (1.6.9, Forge 1.20.1, AMALGAM Proprietary License, with permission recorded 2026-11-02): `added/asterion`, the **Minotaur** (a 7,100-line boss with ten
  attacks, weapons it throws, rages and a pillar stage) and its **arena**: nine 41x48x41 catacomb parts around the level's origin (x and z within 61, floor y 54, `ArenaBuilder`) with its
  pillars, braziers, gates and runes, three labyrinth ruins (`ruins/courtyard|gatehouse|collapsed_dwelling`) and the blocks they use (43 plus the shale family; all registered with an `asterion_`
  prefix). Decompiled and renamed to Mojang's names like the Mech Monstrosity. The arena half of its 3,800-line `WorldGenerator` (roof, boss pillars, rubble, finale) is kept; the maze
  hunter's queries (routes, corridors, safe runes), the Dead Sun eclipse, the saved world state, the sealed-encounter doors, the ragdolls, the cinematics, the heavy water (plain water here),
  the pedestal and Afterblow, the keys' use (a door opens for anyone) and the loot are not. Its client is cut from 150 classes to one file (`client/AsterionClient`): the Minotaur, its swords
  and axe, the arena's block entities and vanilla-sprite particles; no weapon chains, trails, body poses, boss bar or telegraph rings yet. Sound: only its 948 KB of sound effects (the 90 MB of
  ambience and music is left out). Not ported at all: the infinite labyrinth dimension, catacombs, forge, beetles, centipede, construct, items. Commands:
  `/groid asterion arena|fight|ruins <piece>|cleanup`; dev frames `-Pautoshot=portedast`.
- **Lu's More Bosses and Mobs** by That LucaTube and JorginhoAMM (1.3.0, MCreator, All Rights Reserved; **permission not recorded yet**, docs/notices/NOTICE-morebosses.txt; 2026-11-11):
  the **Copper Monstrosity** (a memory boss) with its Wind Burst and the Oil Engineer and Oil Drop it calls, `added/morebosses`, ids `groidcinematics:mb_*`, by
  `tools/port_memory_mobs.py morebosses` (ForgeFlower, remapped, with its own AI). Hand-rewritten because the decompile did not compile: `WaveEffect`, the two Wind
  Burst procedures, the Oil Drop's hit (its Engine Boost and Sticky effects are Speed and Mining Fatigue). Not ported: items (its shockwave spared players with the
  Monstrous Footwear, Copper Glove or Wave Generator; nobody is spared now but entities tagged `lmb:immunetoshockwave`), the rest of the mod, its boss bars.
  `/groid mb summon copper_monstrosity|oil_engineer`, `/groid mb cleanup`; dev frames `-Pautoshot=portedmem`.
- **Call From The Depth** by RN6 (1.22.1, MCreator, Academic Free License 3.0, docs/notices/NOTICE-callfromthedepth.txt; 2026-11-11): three memory bosses with their own AI procedures,
  `added/cftd`, ids `groidcinematics:cf_*`, by `tools/port_memory_mobs.py cftd`: the **Agony Soul**, the **Marble Guardian** (the original's Injured Ancient Guard, on the marble
  guard model, with its Marble Guard Shield and shield repair; the Citadel Guardian is a different mob and is not ported) and the **Deep Darkest Spawn** (both phases, its Jaws,
  the venom and despair shelters), plus the four fire blocks they set, four effects and eight particles. Seven procedures FernFlower could not decompile (`new Vec3; .<init>`:
  the jump and dash moves) were decompiled with CFR instead. Not ported: items (so no drops: loot is Groid's), the Citadel Guardian, the Marble Extruder, the rest of the mod.
  `/groid cf summon agony_soul|marble_guardian|deep_darkest_spawn|deep_darkest_spawn_two`, `/groid cf cleanup`; dev frames `-Pautoshot=portedmem`.
- **Delve wave 3c ports** (2026-11-14, on the owner's instruction for the private pack; models, paintings and animations copied whole by
  `tools/port_kin.py` into `assets/groidcinematics/*/delve/`, our own code in `memory/delve/kin`, a few clips of ours added): **Fights & Frights with HIVE**
  (2.3.0, test instance): Reanimated (as the Copper Reanimate), Banshaa, Shackled, Seer (its snow coat, as the Frost Seer), Ghastly General;
  **Ember and Icicle** (0.2.4): the Magma Watcher, and the Ice Sentinel's model already ported (as the Prison Sentinel); **More Critters** (1.4.3):
  the Snowflake Spider, the Shock Cube (its four frames).
- **Warden Reborn** by jastkub (2.0.1, GeckoLib, MIT, docs/notices/NOTICE-wardenreborn.txt; 2026-11-14): the **Abyssal Warden** as a memory boss with his own AI,
  `added/warden`, ids `groidcinematics:wr_*`, by `tools/port_warden.py`: the slam, sonic boom, spikes, burrow, soul beam, echo, seize, leap, grasp, soul
  harvest, shrieker totems and Sculk Spawn, the Sculk Daze, screen shake and his boss bar. His Forge config is fixed values (`WRConfig`). Cut: the
  replacement of every vanilla Warden and its Ancient City cooldowns, the Abyssal Talon (his loot is echo shards), Yazz's Dungeons compat, his music, and the
  three action-bar lines ("stand still", "it heard you", "strike to break free": no text tells the player what to do). `/groid wr summon|cleanup`.
- **The Creaking Forest** by Citron (1.1.0, MCreator, GPLv3, docs/notices/NOTICE-creakingforest.txt; 2026-11-14): **the Cruncher** (its fight,
  `creaking_bossfight`) as a memory boss with its own AI procedures, `added/creaking`, ids `groidcinematics:ck_*`, by `tools/port_memory_mobs.py creaking`:
  its near and far blows, shockwave, the nerves in the floor, the falling ceiling, the Creakings it calls (plain, tall, crawling), the weak point it bares,
  Hallucination; the amber flies; its boss room (`tools/port_creaking_arena.py`) and the 18 blocks it is built of. Hand-written in place of the original:
  its MCreator variables (per level, in memory; the player capability is never attached), the wandering Cruncher's tick and Contamination (empty: no pale
  dimension). Cut: the pale dimension and its portal block, the creaking heart's and amber log's block entities and GUI (plain blocks here), items, world
  gen. **GPLv3**: before Groid World is published anywhere, take this out or publish under the GPLv3. `/groid ck summon cruncher`, `/groid ck cleanup`.
- **Vaskar's Bestiary** by Jonas Hoelscher (0.3.1, All Rights Reserved; used on the owner's instruction for the private pack, 2026-11-14): its six lair
  bosses as memory bosses, `added/bestiary`, ids `groidcinematics:bs_*`, by `tools/port_bestiary.py` (CFR; the Sand Maw from FernFlower, which read its
  tick where CFR could not; every fix kept in the script): **Skarrn** (its own rig and animation sets, read from `assets/bestiary/rigs|anims`), the **Sand Maw**,
  the **Deep Mother**, the **Ember Heart**, the **Ice Colossus** and the **Trap Crown**, with their AI, moves, wounds and weak spots, telegraphs, particles,
  sounds and blocks, and the NeoForge shim the mod runs on (`neo/`, its own event bus fed from Forge's, `BsBoot`). By hand: the Beasts hub (the six, their
  projectiles and two effects only), Skarrn's types, boot and client set-up. Cut: items (loot, trophies, discs, spawn eggs; a memory pays the Hall's table),
  every other creature, world generation and lairs, the one-per-world Ledger of dens (a stand-in lets each memory have its own), the bestiary book, boss
  talk (no boss speaks), boss music, the intro, Discord and community screens, the "<boss> defeated" title, and its **telemetry** (opt-in anonymous HTTP
  statistics: none of it is ported). Assets keep the `bestiary` namespace (12 MB); blockstates and particle definitions go under `groidcinematics/bs_*`.
- **Exo Mech** (1.6.0, plain Java, All Rights Reserved; used on the owner's instruction for the private pack, 2026-11-14): **the Exo Mechs** (XF-09 Ares,
  XS-01 Artemis and XS-03 Apollo, XM-05 Thanatos) as one world memory, `added/exomech`, ids `groidcinematics:exo_*`, by `tools/port_exo.py` (CFR, then
  generic fixes for its slips and a few checked by hand against FernFlower). Their own rigs (`.bbmodel`, read at run time from `assets/exo_mech/`, which
  keeps its namespace), AI, Wrath choreography, beams, projectiles, far-view sync, storm sky and their own boss HUD. `GeneratedMod` is ours: the registries,
  its three configs (`starmech-server.toml`, `exo_mech-client.toml`, `exo_mech-health.toml`), no items, no creative tab. Cut: Draedon's dialogue and his
  hologram and relay (the Hall assembles the four itself, `ExoBoot.begin`), the arrival words, hit numbers, the HUD's names and figures, every chat and
  action-bar line, the login credits, the battle music (12.6 MB). A mech's defeat is its STATE 5, not its death: the encounter reports its own end
  (`MechEntity.abort` -> `ExoBoot.ended`), and the Hall waits for it. `/groid exo summon|cleanup`.
- **Ember and Icicle** (0.2.4, MCreator, All Rights Reserved; used on the owner's instruction for the private pack, 2026-11-13): two memory bosses ported 1:1
  with their own AI, `added/ember`, ids `groidcinematics:ei_*`, by `tools/port_memory_mobs.py ember`: the **Ice Sentinel** (its shield, missiles, spike bombs,
  ice beam, high spikes, blizzard; Cryo) and the **Fire Gargoyle** (magma balls and beam, fire tornado, meteors, the ancient flame circle; Eternal Flame), their
  particles, sounds, the Cryo screen frost, the Absolute and CC Resistance attributes on the two bosses. Their arenas (`tools/port_ember_arenas.py`): the vault's
  room C8 (the round chamber the Sentinel guards) and the cathedral's great hall, cut out of the mod's dungeons block for block with the twenty blocks they
  are built of (`ei_*`, no items). Cut (HAND stubs): the vault's encounter scope (rooms, scanners, spawners, rewards, resets: `CryosCombatScope`), the boss
  music, the Gargoyle's item rewards, the statues that wake them (a memory starts mid-fight), the elemental reactions (only the mod's weapons set them off),
  the rest of the mod. `/groid ei summon ice_sentinel|fire_gargoyle`, `/groid ei cleanup`.
- **Legendary Bosses** by doorlegends (0.12.0-beta, All Rights Reserved; on the owner's instruction for the private pack, 2026-11-13): the six legends as memory
  bosses, `added/legend`, ids `groidcinematics:lb_*`, by `tools/port_legendary.py`: **Herobrine, Notch, Null, Entity 303, Naeus, BlackBone**, every move,
  phase and death scene of theirs, what they summon (Entity 303's clones and minis, Naeus's Dread Skeletons and Grasp, Herobrine's bedrock skulls), their
  effects (Bound, Grounded, Erased, Deep Wound, Scorch, Soul Burn), particles and FX, the weapons in their hands (display items only), the flight lock, the
  heavy-hit cap, Null's stash. **Their framework is not ported** (the owner's call, 2026-11-13): AbstractLegendBoss is our `LegendBoss`, ActionController
  ours on GeckoLib's controller, the config fixed in `LegendRules` (numbers: the Memory Duel's), the Monument's trial our `arena/LegendArena` (the
  Monument built for one fight; awakening, leash, seal and each legend's Domain kept). Cut: summoning rituals and offerings, monument progress, the
  showcase/director tools, the defeat and victory scenes, BlackBone's surfacing cutscene, the custom boss bars, the items, the structure's worldgen.
  `/groid lb summon <legend>`, `/groid lb arena <legend>`, `/groid lb cleanup`.
- **Anka Mobs** by Lenf, shuixingshow, maple_leaf (2.1, All Rights Reserved, with permission): the Ancient Wraith and his Soul Skeletons, in
  `compat/vzling/wraith` (built on vzling, loaded only with it). No altar, tokens, treasure chest, music, black hole shader or squash mixins. `/groid wraith summon|cleanup`.

## Ported mobs

- **Monster Expansion** by Saksolm (1.20.1-v0.7.6, All Rights Reserved, with permission recorded 2026-11-05): four mobs, **Skrythe, Rhyza, Rakoth and Leivekilth** (their tails, break-away parts and
  attack projectiles), in `added/monsterexpansion`, registered from `HandMobs.init`. Decompiled with ForgeFlower and remapped to Mojang's names (`tools/srg_to_moj.py`, `tools/port_monsterexpansion.py`;
  resources `tools/port_monsterexpansion_assets.py`). Each is a hostile boss: weak-point part damage, staggers, topples, tail cuts, enrage, a threat table, its own pathfinder and animation system are kept.
  **Not ported:** items (so no drops: loot is Groid's), armour, weapons (a hit counts as slashing, not elemental), quests, screens, the guidebook, config (every stat multiplier is 1),
  riding, taming, owners, sitting and following, the fight themes, the original's mixins (damage data now lives in `util/CombatData`), epic fight compat; **Arborix** (a rideable pet with no attacks),
  **Ignathos** and **Kobeko** (the owner's Not picks). Added: the `AbstractLargeMonster` base is a plain `PathfinderMob` and always aggressive; `LargeMonsterPartEntity` finds its parent among nearby monsters (the
  original searched players). `/groid monsterexpansion summon skrythe|rhyza|rakoth|leivekilth`, `/groid monsterexpansion cleanup`; dev frames `-Pautoshot=portedme`.

- **KOTM mobs** (2026-11-06): the owner's Beast picks from five KOTM-family jars, in `added/kotm` (one package per mob, a shared `KotmBeast` chassis, `KotmRegistry`; registered from
  `HandMobs.init`; resources under `*/kotm/<mod>/`, copied by `tools/port_kotm_assets.py`). **Licences: not specified** (Grugantuar, Sharp Sweet, Earth and Water, Kaiju Calamity) and
  **"Personal use"** (King Gumborah by Slavien); no author permission is recorded yet (docs/notices/NOTICE-kotm.txt).
  **Grugantuar** (Grugantuar); **Dragan**, **Nectra** (Sharp Sweet); **Anglopine**, **Titanosalmon** (Earth and Water; its Dragan is the same model as Sharp Sweet's, ported once);
  **Anguirus** (Snifferous' boss form), **Nectra (fish)** (`fish_nectra`), **Kinghog** (Hog Kong), **Nostarion**, **Grumpzilla** (from BossGrumpzilla), **Lucimus** (with its hitbox
  parts and falling stars), **Jet Oxuwar**, **Vissiyah** and her three young forms (Kaiju Calamity); **King Gumborah** (ported nearly whole: its own AI, baked model and particles; updated to 1.5.48 on 2026-11-09 with `tools/port_gumborah.py`:
  its new combat came in, eagle drop, toss, crush, kick laugh, tumbling knockback, curved beams, the new beam sound, model and textures; its new taming, riding,
  Totem of Control, altar, chat commands, its own commands and its rules against other mods' kaiju stay out, the owner's call: it stays a hostile Beast).
  The MCreator originals are tameable pets run by global tick events; here each is a `Monster` hostile to players, on the original's attack clock and numbers, and every move only a rider
  or owner could start (roars, sprints, punches, flights, sweeps) is given to the AI, so no attack animation is lost. **Not ported:** items of any kind (so no drops), taming, owners,
  riding, sitting and following, spawn eggs, altars and blocks, themes, rival-kaiju targeting, natural spawns. Not picked: Baby G (Grumpy), Dragan Arms, Earth and Water's Nectra.
  `/groid kotm summon <mob>|move <move>|cleanup`; dev frames `-Pautoshot=portedkotm` (every mob, every move forced in turn).
  **Added 2026-11-11 (0.200.0):** Caligan, Skewdan and Titanoserpant from *King Of The Mobsters, Caligan Beta Update* (`kom`, kodyd, AFL-3.0; modkey `kom`, jar in the Test modpack's `mods/`; `tools/port_kotm_assets.py`). Mobs only: the original's tamed, sitting, flying, chef, water and armour forms, items and menus are not ported (docs/beasts/KOTM.md).
  **Tuned 2026-11-07 (docs/beasts/KOTM.md):** a combat brain and an attack kit of model-drawn effects (`added/kotm/fx`): beams, shockwaves, blasts with a
  mushroom cloud, orbs, ground spikes, crescents, telegraphs. Its art: **Alex's Caves** by AlexModGuy (LGPL-3.0): the Tremorzilla beam textures and the
  mushroom cloud model and textures; **Ben's Titans** (GPL-3.0): the Dagonzilla beam and pulse textures and the titan portals (`textures/kotm/fx/`,
  `tools/port_kotm_fx.py`; docs/notices/NOTICE-kotm.txt). Dev frames `-Pautoshot=kotmfx`.

- **M3H (Monster Hunter: Heaven and Hell)** (`M3H-1.5.3-1.20.1.jar`, modid `mhheavenandhell`, MCreator; 2026-11-08): the owner's eleven Beast picks, ported **1:1** in `added/m3h`
  by `tools/port_m3h.py` (decompiled with ForgeFlower, package renamed, SRG remapped, ids moved to `groidcinematics:m3h_*`; `--assets` copies the resources). **Licence: not
  checked yet; no author permission recorded.** **Arzuros, Barioth, Basarios, Bulldrome, Nargacuga, Plesioth** (M3H's, not Unnamed Monster's), **Popo, Rhenokaika, Tetsucabra,
  Uragaan, Zamtrios**, with their own AI unchanged: each `<Mob>TimerProcedure` (attack, wild-assault and leap clocks, rage), `AttacksProcedure` (on a landed hit),
  `ROARProcedure` (on taking a target), `WildAssaultProcedure` and its hitbox entity, `FireballProcedure`; the projectiles (wind ball, strong fireball, Nargacuga's spike),
  Barioth's tornado, Bulldrome's Bullfangos, the six effects (stun with its particle, bleeding, guard crush, terrified, infuriated, themeless), sounds, damage types and
  the `wildmhmonsters` tags. **Not ported:** items (Nargacuga's spike draws as flint, the mod's ammo item), armour, weapons, quests, the guild, the guidebook, achievements,
  the boss themes (owner's call: their plays and stops are cut), the world and player variables (only the terrified screen-shake counter is kept, `M3hVars`), the
  natural-spawn placeholder entities and their spawn procedures. `/groid m3h summon <mob>|cleanup`; dev frames `-Pautoshot=m3hall [-Pm3honly=arzuros,...] [-Pm3htimeout=<ticks>]` (third person, every attack each monster starts on its own, four frames each, `m3hall_<mob>_<anim>_<n>.png`; the log names attacks not seen and dumps each monster's AI state every 100 ticks, `[m3hall]`; the Plesioth is filmed in a pool). Replaces the 0.184.0 port on the KOTM chassis (`kotm_<mob>`, removed).
  **0.256.0, the second batch: Blangonga, Khezu and the Deep Sea Somnacanth** (Hermitaur has no AI in the mod: left out), ported the same way (`port_m3h.py --new` adds only files not ported yet; `--assets` no longer overwrites
  files that exist), with Khezu's Shock Shield, thunderbolt and the paralyzed effect. Wired like the first nine: zones, gait, kits, Hunt, habitats (Blangonga on snowy slopes, Khezu in snowy caves, the Somnacanth in deep oceans).
  The Somnacanth's fourth attack is the original's: a five-second wind-up, then 999 damage within 3.5 blocks. Pack stats: Blangonga 900/22, Khezu 650/18, Somnacanth 950/22 (health/attack).
  **Fixed in 0.186.0** (the edits to copied files are made by `port_m3h.py`, our own files are kept by `--clean`, so a re-port keeps them all): the original's `EntityAnimationFactory` was missing (`M3hAnimationSync`): without it the
  procedures' `setAnimation` never reached the GeckoLib "procedure" controller, so no attack, roar, leap or wild-assault animation ever played: the monsters glided
  through leaps and stood idle on their targets while the hits landed. The melee goal (`M3hMeleeGoal`) stops at body contact, faces the target, and steps back off it
  after a leap or wild assault lands on it (vanilla's walks to the target's centre, and these monsters neither push nor are pushed). Bulldrome, Bullfango and Popo
  strolled at priority 1, above their melee, breaking off every fight (now last). Popo's swing named a missing animation (`attack`, the file's is `popoattack`). The
  Zamtrios never re-armed its leap flag while calm, and any monster spawned beside a player had unset leap timers: the first leap overwrote the opening roar (leap
  timers now start set on joining, `M3hAnimationSync.join`). `/groid m3h summon` makes Bulldrome and Popo persistent.
  **Tuned in 0.186.0** (no longer 1:1: the originals were slow and loose; `M3hCombat`, `M3hMeleeGoal`, `port_m3h.py` `tune()`, which `--tune` re-applies alone):
  moves play at `M3hCombat.TEMPO` (1.3x; the hit delays and the slowness-10 freezes scale with them); the clocks between moves are shortened (`PACE`: attacks
  x0.45, leaps x0.45; the wild assault's and the projectiles' keep their length, and no leap or attack puts them back any more); nothing new starts while a move plays
  (`M3hCombat.busy`: the originals cut their own animations off, their hits still landing); the wild assault (and Barioth's and Basarios' projectiles) get a fair
  turn when their clocks come round; within 24 blocks in sight a monster steers straight at its target (vanilla's re-pathing left the big ones idling 5-6 blocks
  out with an attack armed), 1.3x faster, turning up to 24 degrees a tick (5-10: they circled); leaps land beside the target (they flew 10 blocks along the view
  and overshot by a dozen); the wild assault's pounce lands against the target, not on it; knockback throws away from the monster (it went along world X, by the
  sign of the victim's X). The Plesioth is amphibious (it could only swim along a water path and crawled at 5% on land) and its wild assault no longer waits for
  the target to be under water (armed, it blocked every other attack). Measured with `-Pautoshot=m3hall`: 15-19 moves a minute each (the Plesioth, ten blocks long, ~10) (Bulldrome and Popo swing
  32-36), longest wait 4-9 s, where the port as it was gave a move every 10-75 s.

- **Unnamed Monster** by BitZero (`unnamed_monster-1.1.3-forge-1.20.1.jar`, modid `unnamed_monster`, MCreator, **Creative Commons Attribution-NonCommercial 3.0**; 2026-11-11):
  the owner's seven Beast picks and the two variants on their models, ported **1:1** in `added/unnamed` by `tools/port_unnamed.py` (ForgeFlower, package renamed, SRG
  remapped, ids moved to `groidcinematics:um_*`; `--assets` copies models, animations, every skin the AI gives them, particles, sounds, names). **Anjanath, Barroth, Jade
  Barroth, Great Girros** (and the Girros it calls), **Great Jagras, Jyuratodus, Rathalos, Zinogre, Stygian Zinogre**, with their skill procedures, the spit and the snowball,
  nine effects (paralysis, muddy, the five blights, snowman, temper state) and six particles. Plesioth stays M3H's. Not ported: natural spawning, items (the bugs the two
  Zinogres' roars dropped are cut), the paralysis-protection enchantment (nobody has it: paralysis always lands), villagers, structures. Decompiler fixes in the script: JVM
  slots used as both int and boolean (`int_bools`), reassigned hit boxes in a lambda (each its own `_center`). Credit BitZero in the pack's credits (the licence's attribution);
  the pack is non-commercial. `/groid um summon <mob>|cleanup`; dev frames `-Pautoshot=umall [-Pm3honly=...] [-Pm3htimeout=<ticks>]` (M3hShots, `umall_<mob>_<anim>_<n>.png`, `[umall]`).
  **Tuned in 0.194.0** (no longer 1:1; `UmCombat`, `port_unnamed.py` `tune()`): the originals threw one skill per 5-7 s cycle, only if the target was in reach on
  the one tick it came up (missed, it waited a whole cycle), and between skills stood beside their target biting with the vanilla melee goal, which plays nothing.
  Now the skill clock waits at its fire tick until the target is in reach and no move is playing (a slowness-10+ freeze, or the `midSkill` flag of Anjanath's jaw grab
  and the Zinogres' moves), is pinned while a move plays (a long one used to run into the original's reset and start the cycle from 0), and comes back
  `UmCombat.GAP` (15) ticks after the move ends. Skills play at `UmCombat.TEMPO` (1.3x; delayed hits and freezes scale with them); everything they deal is
  `UmCombat.DAMAGE` (1.6x).

- **Antarchy** by CraisinLord (`antarchy-forge-1.20.1-2.4.0.jar` with its library **Anthology** 1.0.5, both All Rights Reserved, **with permission recorded 2026-11-10**): the owner's
  eleven Beast picks and the Emperor Scorpion (a Maybe), ported with their own AI in `added/antarchy` by `tools/port_antarchy.py` (ForgeFlower, package renamed, SRG remapped, ids
  moved to `groidcinematics:antarchy_*`, `--assets` copies models, animations, textures, sounds, tags, damage types; `--renames <javac errors>` fixes the decompiler's clashing
  locals): **Basilisk, Hercules Beetle, King, Queen, Kraken, Manticore, Mantis, Nightmare, Spit Bug, Springbug, Stratoshark, Emperor Scorpion**, and what they spawn (Kraken's
  tentacles, missile squids and octopus bombs, the Emperor's scorpions, the Queen's dimensional tears and black hole, the Nightmare's portals and bites, the royal bolts, fire
  and ice balls and ice spikes). From Anthology: the multipart hitboxes (on Forge's own part entities, no mixins), the beams and the camera shake. The King's **decrees**
  (KNEEL, DO NOT RUN, NO RESPITE ...) and his judgment barrage are kept (owner's call, 2026-11-10: "combat + decrees").
  **Not ported:** items (so no drops), taming and riding (the Hercules Beetle can not be tamed), the Prince, Princess and royal mounts, the Alpha Mantis, the glimmer variants
  (`GlimmerEchoes`: nothing is one), Antarchy's dimensions and worldgen, natural spawns, the boss music, the custom boss bars, the King's **Royal Judgment menu** (its
  punishments run without it; the Seal, which locked the hotbar through it, is Mining Fatigue III and Weakness II for its five seconds) and **Royal Muster** (needs the
  commanded-mob mixins), Anthology's **gravity** system (gravity is always down: `lib/gravity/GravityApi`; the tear's inversion is Slow Falling) and **time dilation**
  (`lib/time/TimeDilationFieldEntity` instead: a dome that slows the living and projectiles inside it, for the Queen's black hole and chronosphere).
  Vanilla particles stand in for its nightmare flame and lucid bolt impacts. `/groid antarchy summon <mob>|cleanup`; dev frames `-Pautoshot=portedant`.

- **Saint's Dragons** by Leon Saint (MIT, 0.9.88): the Draconian Swarm (Latcher, Winged, Whettled) only, in `added/saintsdragons`, as the post-Azazel null mobs.
  Their async dragon pathfinder is replaced by the vanilla flying path; no Nucleus, armour, config. **TODO (post-Azazel): no spawns yet** (docs/proposals/POST_AZAZEL.md).
  `/groid null summon latcher|winged|whettled [count]|cleanup`.
- **MHEF (Monster Hunter Endless Frontier)** (`mhef-forge-1.20.1-0.0.4-SNAPSHOT.jar`, by Nyfaria; **CC0 1.0**, its `LICENSE` file; 2026-11-11): the
  Anjanath and Rathalos models, animations and textures (`geo|animations|textures/mhef/`), driven by our beast engine (`added/mhef`,
  `docs/beasts/MHEF.md`). No code copied.
- **Dinosauria** (`dinosauria-forge-1.20.1-0.0.2-indev-all.jar`, by Nyfaria; All Rights Reserved, used with the owner's permission in this private mod as the
  pack's other mods' art; 2026-11-11): the Torvosaurus model, animations, 17 hides and seven sounds (re-encoded to mono Vorbis: six were WAV files
  named .ogg). No code copied.

## Delve expansion: Mebahel's Creatures, the Automaton, the Dead Horn (2026-11-11)

- **Mebahel's Creatures: Dwarven Automatons** 1.4.0 and **Draugr Invasion** 2.2.1 by Mebahel (Fabric, **CC0-1.0**), with the parts of **Mebahel's API** 1.1.5
  and **Elder Scrolls Core** 1.4.0 (CC0) they use (and, for the Draugr Barrow's variants, three of Draugr Invasion's item sprites in
  `tools/refs/mebahel_items/`: the ebony axe, Ancient Nord sword and Dragon Priest frost staff, built into the models): ported from Fabric to Forge into `added/mebahel` by `tools/port_mebahel.py` (decompiled, Fabric intermediary
  names mapped to Mojang's by `tools/intermediary_to_moj.py`; Fabric registries, events and networking rewritten for Forge, marked `GROID`; bug fixes
  marked `GROID FIX`). Every mob, its projectiles, particles and sounds; the building blocks of their dungeons. Their dungeon pieces are the Dwemer Ruin and
  Draugr Barrow delve sets (`docs/delve/SETS.md`, `tools/make_mebahel_rooms.py`). Groid World needs none of the four mods.
- **Mobs of Mythology** 3.1.0 by Pixel Dream Studios et al. (**MIT**): the **Automaton** (`added/mythology`), moved from AzureLib to GeckoLib.
- **Dodo's Mobs** 1.0.1 beta by dodo3737 (no licence stated: All Rights Reserved by default; ported on the owner's instruction for the private pack, like the
  other ARR ports): the **Dead Horn** and the machinery it fights with (`added/dodo`, `tools/port_dodo.py`). Its other bosses, items and structures are not ported.
- **Cave rooms** (2026-11-11, `tools/make_cave_ports.py`, `tools/cave_wrap.py`): whole structures of mods in the Test modpack, kept block for block inside a
  delve cave, their own blocks replaced by vanilla ones (the mods are not in the pack and are not needed): **Call From The Depth** (ancient prison, catacombs,
  ancient library, ancient tower ruins, marble forge, sacrificial bastion, deep darkest altar), **More Bosses** (workshop), **Ember and Icicle** (ice sentinel
  dungeon), **Travel Optics** (ancient laboratory, lava pit, radiation room, void cathedral), **Antarchy** (fallen kingdom castle, toreterror arena, basilisk
  lair, ruined prison; permission as above), **Lost Architects** (artificer's workshop), **Thunder Relics** (thunder court). Structures only, used on the
  owner's instruction for the private pack, like the other reference ports (`tools/port_reference.py`). Elder Scrolls Core's six **standing stones** are
  ported as blocks (`mb_<stone>_standing_stone`, CC0) without their blessing.
- **Cursed Fate** (`cursedfate-1.0.39.jar`, All Rights Reserved) and **Kashimo Cursed Fate Addon** (`cursedfate_kashimo-2.5.4-forge-1.20.1.jar`, licence
  not specified), used with the owner's permission in this private mod as the pack's other mods' art (2026-11-11): eight particle sprite strips
  (punchimpact, sliceanim, huring, whitespark, clash, whitesmoke; Kashimo's lightning2 and slash2), cut and whitened by `tools/port_cursedfate_fx.py`
  into `textures/particle/cfx/`. No code, no Photon effects, no models. The effect library (docs/VFX.md) adds fourteen more of their sprites
  (whitesmoke, whitespark, sliceanim, slide1, brush, windtexture1, hufspot, hucross, huspark, fire2; Kashimo's kashimo_fx1, lightning1,
  groundspark, kashimocloud) as `textures/vfx/cf_*.png`, cut and whitened by `tools/gen_vfx_textures.py`. Photon itself is not used or copied. The King's attack props
  (`tools/fx_kit.py`, `tools/king_props.py`, 2026-11-12) cut painted faces and sprites from five more of their textures (maximummeteor,
  lavahand, disasterflamespillars, whitesmoke, fire2) into `textures/antarchy/prop/king_*.png`; their models are read only to find those faces.

- **The element gems' effect sprites (2026-11-18, `tools/port_gem_fx.py`, `textures/vfx/gem_*.png`).** Only PNGs, used on the owner's instruction for the private pack,
  like the ports above, never code or models: **Saint's Dragons** (`saintsdragons-0.9.88`, the lightning aura, zap and burst, the fire and ember frames, ice burst,
  stars, bubbles, splash, dust, smoke, rings, the poison flame and cloud, wind arcs), **Cursed Fate** (the cursed-energy aura silhouette, `cursedenergyaura`, and its wisps),
  **Devourer of Gods** (the cosmic flame aura), **MARRelics** (blood mist and drops), **Living Wind** (leaves and petals). Not yet licence-checked for a public release.

**The lab port's particles (2026-11-16).** Travel Optics' Zaevorath borrowed three particle sets from Iron's Spells 'n Spellbooks (ARR), which the
pack does not have: `acid_bubble_1..5`, `blastwave_1..8`, `effect_0..7` copied from `irons_spellbooks-1.20.1-3.16.3.jar` into
`assets/groidcinematics/textures/particle/lab/` (private pack, the owner's standing permission to copy from pack mods). The lab's lang lines are
Travel Optics' own (its `en_us.json`), appended to ours.

## Delve enemies: Special Mobs (2026-11-12)

- **Special Mobs** 4.1.25 by FatherToast (`specialmobs-1.20.1-4.1.25.jar`, **GPLv3**; porting it into this private mod approved by the owner, 2026-11-12):
  a curated set of its species, ported with their own AI, projectiles and renderers into `added/specialmobs` by `tools/port_specialmobs.py` (ForgeFlower,
  package renamed, SRG remapped; `--assets` copies the textures and the implode sound under `assets/specialmobs/`, names into our `en_us`). Entities are
  `groidcinematics:sm_<species>` (list and fight notes: `docs/delve/SPECIAL_MOBS.md`). Its library **Crust** (same author) is not a dependency: the config is
  hard-coded defaults (`added/specialmobs/config`, `lib/Cfg`), the few helpers it used are rewritten in `lib/`, and Crust's **Vulnerability** effect is
  ours (`groidcinematics:sm_vulnerability`, its icon from the Special Mobs jar). The access transformer is replaced by reflection (`lib/Access`); none of its
  mixins are ported. **Not ported:** natural spawning and the vanilla-mob replacer (nothing spawns these in the world: the Delve spawns them by id), the
  drowned and zombified piglin families and every unpicked species, spawn eggs, loot tables, the bestiary's advancements, datagen, Jade/Tinkers/Ryoamic compat,
  the infested blocks, fishing rods and mob boats. The ported code stays under the GPLv3; its licence text ships in the jar (`assets/specialmobs/LICENSE.txt`).
- **Beast blood** (2026-11-19): `textures/vfx/beast_blood_splat.png` from Majrusz's Difficulty (`particle/blood_0..6`), `beast_blood_drop.png` from Jaden's Nether Expansion (`particle/blood`). Not yet licence-checked for a public release.

- **Tempad 2.3.4** (CodexAdrian, ARR, in the pack; permission as for the other pack mods): the Memory Hall portal ports its Timedoor shaders, blur pass, renderer and open sound (`memory/MemoryPortal`, `memory/client/PortalFx`, `assets/groidcinematics/shaders/*memory_portal*`, `sounds/memory_portal.ogg`).
- **Keeper props** (2026-11-20, `GroidWorld/tools/keepers/src_port.py`, docs/delve/KEEPERS.md): models and textures borrowed from Block Factory's Bosses (ice spikes), Alex's Caves (magnets), Yazz's Dungeons The Sequel (deepslate brazier),
  Dungeon Now Loading (coiling stone pillar), Spelunker's Charm (rock piles), Jaden's Nether Expansion (bone rods, soul candle, wisp), plus this repo's own ports (Rod Sentry, Pressure Junction). Not licence-checked for a public release.
