# Beast ecology: dens, roaming beasts, calamities, null cracks and the far lands' structures

Owner's brief, 2026-11-14. The gem-fed beasts should live in the world, not be scattered in it. This doc is the plan; the "Built" section at the end says
what exists. Roster (owner's picks, kept as the baseline): 19 den beasts (all also roam), 12 more roamers, 20 calamities. Categories overlap.

Where: the **far-out lands** only (past the orb distances: Overworld 25,000, Nether 4,000, End 8,000 today; `CineConfig` `orbFar*`). Inside them the
world stays as the pack has it. Every beast is a 800-1,500 health boss with a real moveset, so they belong where players go when they are ready.

## 0. Principles

- A beast is **found before it is fought**: tracks, kills, scorch, a sound, a den. Evidence first, the beast second.
- A beast lives **where its body makes sense**: fliers have height and perches, swimmers water, burrowers tunnels, giants room.
- **Few and memorable** over many and samey. A far-out trip should meet a beast now and then, not every minute.
- A den's reward is its beast (owner, 2026-11-14): finding it and killing it. Dens hold remains, not loot.
- Beasts are **hostile to everything** and hard for anything but a player to hurt: they hunt the land round their dens empty (Temper, below).
- No text, no quest log. The place says how it works.

## 1. Null cracks (built, small on purpose)

After the True Azazel has fallen, now and then (a 2% check a minute per player outdoors, 20 minutes' cooldown per player) a crack opens in the sky
20-36 blocks away, 12-16 above the ground, facing the player. Over about five seconds **3-6 null mobs** (Winged, Latcher, Whettled; the walkers drift
down on slow fall) come through one by one; it hangs open a moment and closes at ten seconds. That is the whole event: no waves, no boss, no progress,
no loot of its own, no text. Overworld and End (the Nether has no sky). The crack is Antarchy's dimensional tear as a visual only.
Not decided and not needed now: whether the null mobs drop anything special.

## 2. What each category means

| | What it is in the world | What the player does with it |
|---|---|---|
| **Den** | A place the beast lives: a home with evidence of it (kills, marks, remains), a nest or lair. One den, one resident, always home. **Not a treasure room** (owner, 2026-11-14): no chests, no ore or metal to take. | Find it (often from the signs around it) and kill the beast. The fight is the reward. |
| **Roams** | The beast moves through its habitat: by its hours, alone or with its kind, among its prey. | Meet it on the road; avoid it, follow it, or fight it. |
| **Calamity** | One of a kind in the world's eyes: signs long before the sight, a sight long before the fight, a place or a condition of its own. Each is handled its own way (section 4). Calamities never roam at random. | Notice the signs, decide to go after it. |

How they combine:
- **Den + roams** (19): the den is where the beast is when it is home; roaming copies of it are the same species out on their own. A den's resident is
  placed with the den and is not removed by the roaming sweep.
- **Den + calamity** (Kinghog, Nostarion): the den *is* the calamity's place; the calamity is always home and the den is its arena.
- **Roams only** (12): no home to find; the world's wanderers, often in groups or with prey.
- **Calamity only**: section 4 decides each.

## 3. The ecology table

Habitat, hours, company and rarity for every roamer (in code: `ecology/Habitats.java`). Rarity: frequent / middling / rare, against the other beasts that
fit the same spot. **Den** column: the den concept for the 19 (section 5 for the three studies).

| Beast | Dim | Habitat | Hours | Company | Rarity | Den concept |
|---|---|---|---|---|---|---|
| Arzuros | OW | forests, flower and birch forests, meadow | day | alone | frequent | **Honey Hollow**: a great hollow oak, hives in the crown, comb dripping down claw-scored bark, a bed of leaves inside. Small and gentle-looking; honey and comb, the odd lost tool of a beekeeper. |
| Great Jagras | OW | jungles, forests, dark forest | any | alone | frequent | **Swallow Grove**: a flattened thicket with what it brought back up: bone piles, a half-digested carcass, scattered gear of things it ate. A scavenger's feeding ground, little treasure. |
| Anjanath | OW | jungles, old-growth taiga | day | alone | middling | **Trample Clearing**: snapped jungle trunks the height of a house, scorch rings from its breath, a bone pit where it caches kills, a nest under a rock overhang. |
| Nargacuga | OW | jungles, dark forest | night | alone | middling | **Shadow Hollow**: under a giant fallen dark-oak trunk, no light at all; claw slashes down every trunk around it (stripped logs), tail spikes in the bark. A cache in the canopy reached by climbing the scored trunk. Nearly invisible. |
| Hercules Beetle | OW | jungles, dark forest | any | alone | frequent | (roams) |
| Mantis | OW | flower forest, meadow, cherry grove, jungle | day | 1-2 | frequent | (roams) |
| Zinogre | OW | grove, windswept forest, taiga, cherry grove | night | alone | middling | **Storm Crag**: a high crag in a mountain forest, a lightning-split tree, scorched rock with copper weathered green; thunderbugs (glowing motes) gather there at night, so the crag shows from afar. Reached by a ledge path. |
| Bulldrome | OW | taiga, snowy taiga, old-growth taiga | any | with 2-4 Bullfango | frequent | (roams) |
| Popo | OW | snowy plains and taiga, grove, ice spikes | day | herd of 3-5 | frequent | (roams: the prey the cold predators follow) |
| Barioth | OW | frozen and jagged peaks, snowy slopes, ice spikes | any | alone | middling | **Fang Ice Cave**: a cave in a frozen peak with a floor of packed ice (slick: its own way of moving), ice teeth from the roof, a Popo frozen into the wall behind clear ice. |
| Leivekilth | OW | frozen and jagged peaks, ice spikes | any | alone | rare | **Glacier Slide**: a long belly-slide trench down a glacier into an ice-ribbed cavern; things its breath caught stand frozen in ice blocks along the way. |
| Zamtrios | OW | frozen oceans and rivers, snowy beach | any | alone | middling | **Floe Hole**: a breathing hole in the sea ice; under it a drowned ice cave with its nest on a dry shelf. |
| Plesioth | OW | rivers, warm oceans, beaches | any | in water | middling | **Tide Grotto**: a sea cave in a coastal cliff, half flooded; a kelp-and-driftwood nest on a raised shelf, shed scales, and through a short underwater passage an air pocket with what it dragged in from wrecks. |
| Jyuratodus | OW | swamps, mangrove swamps | any | shore | middling | **Mud Mire**: a mud lake with mud mounds and a half-sunk boat; under the mud, a sealed hollow you dig into. |
| Basilisk | OW | swamps, mangrove swamps | any | alone | middling | (roams) |
| Spit Bug | OW | swamps, river shores | any | 2-4 | frequent | (roams) |
| Stratoshark | OW | over oceans, beaches, stony shores (high air) | day | 2-3 | middling | (roams: a pack in the sky) |
| Barroth | OW | badlands | any | alone | middling | **Mud Wallow**: cracked mud terraces, a wallow pool, a terracotta wall split by its headbutts; things buried in the mud (suspicious gravel and sand: brushing is the treasure hunt). |
| Emperor Scorpion | OW | desert, badlands | night | with 2-3 scorpions | middling | (roams) |
| Rakoth | OW | desert, badlands | any | alone | rare | (roams) |
| Rhenokaika | OW | savanna, savanna plateau, windswept savanna | day | alone | middling | **Rubbing Rock**: a lone outcrop on the savanna worn smooth and gouged by its horn, the grass trampled flat in a ring. Subtle: the den is the mark. |
| Basarios | OW | stony peaks, stony shore, gravelly hills | any | alone | middling | **Boulder Field**: a slope of boulders, one of them the sleeping beast; gnawed stone, ore bitten out of the rock; under the biggest boulder a hollow of the ore it keeps. |
| Rathalos | OW | windswept hills, meadow, savanna plateau, stony peaks | day | alone | middling | **Eyrie** (study done: section 5). |
| Skrythe | OW | jagged and stony peaks, windswept hills | any | alone | rare | **Thunderhead Spire**: a lone needle of rock; seismic fissures round its foot, a spiral ledge to the wind-scoured nest at the top. |
| Great Girros | OW | caves (dripstone, lush, any deep cave) | any | with 3-5 Girros | middling | **Girros Warren**: a cave chamber full of small burrows, prey left paralysed and half eaten, shiny things the pack brings in. |
| Springbug | OW | lush and dripstone caves (on the roof) | any | 2-4 | frequent | (roams) |
| Rhyza | OW | dripstone caves, deep dark, deep caves | any | alone | rare | (roams: an ambusher in the dark) |
| Uragaan | Nether | basalt deltas, nether wastes | any | alone | middling | **Ore Gnawings**: a basalt cliff riddled with round tunnels its own width (it rolls); ore veins chewed out of the walls, the rest still there to mine. A tunnel maze. |
| Tetsucabra | Nether | crimson forest, nether wastes | any | alone | middling | **Boulder Pond**: a soul-soil pond ringed with fungus, trenches its tusks dragged, the boulders it dug up stacked to throw. |
| Manticore | Nether | soul sand valley, crimson forest | any | alone | middling | (roams; also comes through the Queen's tears) |
| Nightmare | End | end highlands, midlands, barrens | any | alone | middling | **Under-Roost**: a nest hung under an outer island, upside down; you climb down and under the island to reach it. |

Behaviour that makes them feel alive (not built: needs each beast's brain): grazers flee and regroup, predators shadow herds (Barioth near Popo, Zinogre
at night in the forest), scavengers come to kills (Great Jagras to a fresh carcass), a den's resident returns home and rests, and beasts of one
habitat do not fight beasts of another unless one is prey.

## 4. Calamities, one by one

None roams at random. Each has a sign seen first, a sight, and a place or a condition where it is met.

| Calamity | Sign first | Where and when it is met |
|---|---|---|
| **Lucimus** | On clear nights far out, a white star crosses the sky and does not fall. | **Starfall Crater**, a glassy crater landmark; at night with a player near, it lands there. |
| **Titanoserpant** | A wake line on deep ocean, too long for any ship. | **The Coil**, a ring of sea stacks in deep ocean it winds through; met in thunderstorms. |
| **Vissiyah** | A road of burnt ground and charred bones across the Nether. | The end of the road: a basalt ruin it has taken; its four forms fought in turn there. |
| **Caligan** | Plates of black-red armour sticking out of badlands cliffs. | **Fossil Ridge**: a giant skeleton in a badlands cliff (archaeology); brushing its heart wakes it. |
| **Nostarion** | Cherry petals drifting over the void far out in the End. | **The Great Cherry** (den study: section 5). |
| **Dragan** | A shadow passing over the void under the outer islands. | It hunts bridge-builders: met over the void, when a player bridges between outer islands. |
| **Nectra** | Fields go quiet; bees fly one way. | **The Colossal Hive**, a hive landmark in a flower forest; it defends it. |
| **Nectra (fish)** | At night the sea glows (bioluminescent water). | Surfaces in the glowing water, rare nights only. |
| **Titano Salmon** | A salmon run goes up a great river. | **Leaping Falls**, a waterfall landmark; it leaps the falls during the run. |
| **Skewdan** | Lava geysers in a Nether lava sea. | Erupts from the lava sea near the geysers. |
| **Grumpzilla** | Huge footprints (craters) on a beach, going inland. | Comes ashore in storms; the footprints lead to it. |
| **Anguirus** | Amethyst shards and cracked geodes in caves. | **The Mega Geode**, a cavern-sized geode; it rolls through it. |
| **Jet Oxuwar** | Copper-scorched streaks on mountain tops. | A crash site of copper wreckage on a peak; it returns to it. |
| **Anglopine** | A lone light on the dunes at night. | The light is its lure: walk to it and the sand opens. |
| **Grugantuar** | A colossal mossy statue in a jungle. | **The Overgrown Colossus**, a jungle shrine; it is the statue, and wakes when the shrine is robbed. |
| **Kinghog** | Thrown boulders and craters across the Nether far out. | **The Caldera** (den study: section 5); always home. |
| **King Gumborah** | Drumming carries across the jungle. | **The Throne**, a giant tree-top platform; follow the drumming. |
| **Kraken** | Storm clouds over deep ocean, tentacles in the lightning. | Over deep ocean in thunderstorms, in the air. |
| **King** and **Queen** | Dimensional tears hanging still in the air (not null cracks: these do not close). | **The Royal Court**: the pair met together; the Queen's tears bring Manticores. |

Structures for the calamities are the "landmark" class of section 6.

## 5. The three den studies (massing, not finished)

Generator: `tools/dens/dens.py` (renders three corners and a cutaway; `--nbt` writes the dens with real lava). Renders: `run/review/dens/*3_*.png`.
A red two-block pillar in every render is a player, for scale. References: `run/review/dens/refs/` (Cataclysm amethyst nest, Legendary Monsters
skeletosaurus and warped fungussus nests, Skarrier's lair).

- **Rathalos Eyrie** (49 x 32 x 49): rock strata in coherent bands (deepslate to tuff to andesite to stone, swapping only in clumps), no speckle; a crisp
  calcite lip only where the crest breaks over the bowl; the prey carcass is now a 2-thick spine with five 2-thick rib blades up to 15 high, curling
  over it, and a 7-block skull at the gate (rathalos is 27 long; this was something bigger); vine curtains down every face; azalea draped on the rim.
- **Kinghog Caldera** (51 x 34 x 51): tusks round in section, 5 blocks thick at the root, 21 tall, curving out then in, calcite tips; the hoard dais is a
  four-step gilded ziggurat with a gold heap, chests, debris and netherite between two 14-block lit spires; a lava ribbon runs from a spring on the east
  crest down the inner slope into the pool (in the nbt it is real lava and will cascade; check it in game); wart only as rare caps on the columns.
- **Nostarion's Great Cherry** (51 x 62 x 51): a taller, cleaner trunk (5 short roots instead of 9), branches start high so the trunk reads; the canopy is a
  dome of lumpy lobes broken by 3D noise with long drooping strands, never a slab; the hollow has a 5-high arched door on the path, lit, with the hoard
  (chest, shulker box, amethyst, a dragon head) against the back wall; the gate is a round obsidian arch with a crying-obsidian keystone ring and a
  purple-glass "portal".

Still to judge: lava in game; whether the eyrie's lip should be a continuous band; the cherry's petal carpet density.

## 6. New structures for the far lands

The pack already has ruined architecture in quantity (Cataclysm's spire, prisons and occupied villages; Philips' temples, pyramids and bone dungeons;
Dungeon Now Loading, Stalwart, Yazz's: renders in `run/review/dens/refs/pack_structures.png`). So ours should not be more ruins. Ours are **made by
creatures or by nature, or are hunters' leftovers**, and each gives a reason to go further.

1. **Hunters' Outposts** (the hub of the idea). An abandoned watch camp on a ridge overlooking a beast's habitat: a lookout, a broken ballista, trophies
   of the beast it watched, a camp. **Its reward is direction**: a map on the wall to the nearest den (an explorer map), so finding one outpost leads to
   a den. Small, frequent (for the far lands), quick to explore. Traversal: the lookout's ladder and a rope down the cliff to a cache.
2. **Fossil Ridge**. A giant skeleton half out of a badlands or desert cliff. Climb the ribs (traversal), brush suspicious gravel for fossils and rare
   bone materials; the biggest is Caligan's (section 4).
3. **Beast Graveyard**. A valley of enormous bones where old beasts went: scavengers (Great Jagras) feeding, rare bone and scale materials, one fresh
   carcass. Evidence of beasts the player has not met yet.
4. **The Sinkhole**. A giant round sinkhole with ledges, vines and waterfalls spiralling down to a lush cave ecosystem at the bottom (Springbugs on the
   roof, Great Girros in the side burrows). The descent is the exploration; the bottom has the rare plants and a way back up that is not obvious.
5. **Calving Grounds**. A sheltered snowy valley where a Popo herd gathers, with tracks of the predators that follow (Barioth, Zamtrios on the shore).
   Watch from the ridge; a frozen hunter's camp holds cold-weather gear.
6. **Calamity landmarks** (section 4): Starfall Crater, the Coil, Fossil Ridge, the Colossal Hive, Leaping Falls, the Mega Geode, the Overgrown Colossus,
   the Throne, the Royal Court. Each is visible from far off: the thing you see on the horizon and have to walk to.

On the server today (the main pack instance): Cataclysm, Philips' Ruins, Dungeon Now Loading, Stalwart Dungeons, Yazz's Dungeons. **Only in the test
instance, to be added to the server later** (owner, 2026-11-14): When Dungeons Arise, Lost Architects, Trials, Wesley's Roguelike Dungeons, dungeons2,
Golem Dungeons, Legend of the Dwerden, Legendary Bosses, LR Dynamic Dungeon. When they land, the far lands get more ruins from them, which is one more
reason ours stay creature-made and natural.

Rewards across them: beast materials (scales, horns, fossils), maps to dens, cosmetic trophies, rare blocks (glowing amethyst, fossil bone), the
calamity's own encounter. No generic loot chest in a structure that has no reason for one.

Before building any: render the references for the kind (natural features: Alex's Caves biomes, Cataclysm's nests; hunters' camps: pillager
outposts and Philips' ruins for scale), then a massing study like the dens, owner's yes, then the build.

## 7. Order

1. Owner judges the three den studies (section 5) and the plan (sections 2-6).
2. Dens into worldgen: the three studies as structures in the far lands with their residents; then the den concepts of section 3 in groups by dimension.
3. Hunters' Outposts with den maps.
4. Calamity landmarks one at a time, each with its encounter.
5. Beast behaviour (section 3, last paragraph) with the gem-fed overhaul.

## Built (0.232.0)

- **Null cracks**: `added/saintsdragons/NullCracks.java`; config `wilds.nullCracks`, `nullCrackChance` (0.02), `nullCrackCooldownMinutes` (20);
  `/groid null crack` opens one near you.
- **Roaming**: `ecology/Roaming.java` (spawner, sweep), `ecology/Habitats.java` (the table above); config `wilds.beastRoaming`, `beastRoamChance` (0.2 every
  45 s per player far out), `beastRoamNearby` (2). Arrivals 48-96 blocks away in a fitting biome, at the right hour, on ground, in water, in the air or in
  a cave; a group or escort with its lead; roamers with no player within 160 blocks (and no target) are removed every 30 s. `/groid roam check` (every
  roamer's entity resolves; are you far out), `/groid roam summon <beast>`.
- **Den studies**: `tools/dens/dens.py`.

## Temper (built 0.235.0): how a wild beast behaves

Owner, 2026-11-14: beasts are super hostile, other mobs can hardly hurt them, they wander their dens hunting and terrorise the land.
`ecology/Temper.java`, for every den resident and roamer:
- **Hunts everything.** A player within 40 blocks is its target first; with none, the nearest other living thing within 24 (cattle, villagers,
  monsters; not other beasts, except the Popo herds, which are prey). Popo do not hunt.
- **Only a player hurts it properly.** Damage from mobs, other beasts and the world is cut to a tenth (players, their pets and projectiles deal full);
  it never chokes in a wall or a crowd. In game a zombie's 50 took 0.04 health off Arzuros where a player's 50 took 0.9 (its armour does the rest).
- **Never stuck in rock (0.236.0).** A den is written chunk by chunk, so the rock of the resident's neighbouring chunks used to land round it after
  it was placed, and big bodies were shoved into den walls; the wall damage was cancelled, which hid it. Now a beast whose body is inside blocks for
  two checks running (2 s) is moved to the nearest spot it fits standing on something (`Temper.unstick`, `freeSpot`), and patrols aim only at spots
  its body fits. The dens test logs `clear` or `IN BLOCKS` for every resident.
- **Never stuck at all, and griefs (owner, 0.236.0).** Every 3 s a beast that wants to move (a target out of reach, a path, strayed from home)
  and has not moved a block is blocked: it digs the slab of its own body two blocks toward its goal (up through a roof or down when the goal is
  above or below). Every beast breaks soil, sand, wood, leaves, plants, glass, ice; a big one (4 blocks wide or 300 health) stone and deepslate
  too; never unbreakable blocks, block entities or obsidian. 12 s blocked and it is moved: by its target, else home, else the surface above it
  (fallen into a cave). Wild beasts always pass the mobGriefing check (game rule and `modMobGriefing` ignored; `NoGrief` leaves them out).
- **A resident keeps to its den.** It patrols within 24 blocks of home, hunts up to 56 from it, drops a chase that drags past 72 and walks home.
  Roamers wander free.
- In game: Arzuros killed 7 of the 8 animals set round it (5 cows, 3 zombies) in 30 s, Barroth all 8.

## Built (0.233.0): the three dens in the world

- `ecology/den/Dens.java`: structure type `groidcinematics:den` (one template placed whole; only past the orb distance of its dimension; `ground`:
  on the median of five surface samples, never over water, at most 22 blocks of slope across it; `nether_floor`: the lowest open floor above the
  lava sea with 22 blocks of air; `floating`: 14 above whatever End land is below, or at 46 over the void) and its piece, which places the
  **resident** in the chunk that holds it (persistent, tag `groid_den_resident`, untouched by the roaming sweep).
- Data: `structures/den/*.nbt` (from `dens.py --nbt`, with real lava and loot tables in every chest), `worldgen/structure/den/*.json` (biomes,
  resident and its spot), `worldgen/structure_set/den_*.json` (random spread: eyrie every 40 chunks, caldera 56, cherry 48),
  (0.235.0: the chests, gold, netherite and egg are gone; the hoards are remains: bones and skulls. No den loot tables.)
- | Den | Biomes | Resident |
  |---|---|---|
  | Rathalos Eyrie | windswept hills, gravelly hills, windswept forest, meadow, savanna plateau, stony peaks | Rathalos (MHEF) |
  | Kinghog Caldera | nether wastes, crimson forest, basalt deltas | Kinghog |
  | Nostarion's Great Cherry | end highlands, midlands, barrens, small islands | Nostarion |
## Built (0.235.0): five more dens

| Den | Beast | Dim, biomes | What it is |
|---|---|---|---|
| Honey Hollow | Arzuros | forests, flower and birch forests | a great hollow oak over a trampled clearing: hives in the crown, honey down claw-scored bark, a bed of moss inside, a pushed-over trunk, berry bushes |
| Mud Wallow | Barroth | badlands | a terraced bowl of banded terracotta round a mud wallow with puddles; a terracotta wall with a V knocked through it, rubble below; a carcass sunk to its ribs |
| Fang Ice Cave | Barioth | snowy plains, ice spikes, slopes, grove, frozen peaks | a snowbound knoll with bare rock on its steep faces; ice fangs hang over the mouth like jaws; inside a dome floored with slick packed and blue ice, ice teeth from the roof, blue-ice skylights, a Popo frozen behind clear ice |
| Ore Gnawings | Uragaan | basalt deltas, nether wastes (Nether floor) | a basalt massif bored with round tunnels its own width (south mouth, a west loop, an east climb to a high exit) round a polished chamber; ore veins and bites only inside |
| Under-Roost | Nightmare | outer End | an outer island with a black nest cup of obsidian hung beneath it on four stalks, chorus hanging into it; a shaft through the island drops into the cup |

All five placed in game with their residents home.

## Built (0.236.0): the last thirteen dens

Every den beast now has a den (`dens.py` wave 3; renders `run/review/dens/w3/`). Massing quality like the others: no loot, remains only.

| Den | Beast | Dim, biomes | What it is |
|---|---|---|---|
| Tide Grotto | Plesioth | beach, stony shore | a sea cliff with a calcite crown; a domed hall half flooded behind a rock sill, kelp, glow lichen the only light; a kelp-and-driftwood nest on a dry shelf; a drowned passage west to an air pocket with a wreck's ribs |
| Shadow Hollow | Nargacuga | jungles, dark forest | a giant dark-oak trunk fallen over a dip, its lair the dark under it; triple claw scores and tail spikes in the trunks round it; a closed canopy; a kill cache up the tallest trunk, climbed by its vines |
| Floe Hole | Zamtrios | snowy beach, snowy plains | a sheet of sea ice with pressure ridges, a breathing hole ringed in blue ice; under it its own water, and a dry haul-out shelf under the ice reached by swimming |
| Rubbing Rock | Rhenokaika | savannas | subtle: a lone granite outcrop worn polished on its south face, horn gouges cut through it, a trampled ring, an acacia snapped by a charge |
| Boulder Field | Basarios | stony peaks and shore, gravelly hills | a grassy slope of mossy boulders with ore veins bitten out, round bites in them; the biggest has a gnawing hollow under it |
| Boulder Pond | Tetsucabra | crimson forest, nether wastes (Nether floor) | a lava pond in a hollow ringed by huge crimson fungi; five tusk trenches from it; a stack of dug-up boulders to throw |
| Trample Clearing | Anjanath | jungles, old-growth taiga | trunks snapped at house height, their tops thrown down; three scorch rings; a bone pit; its nest under a mossy rock overhang |
| Mud Mire | Jyuratodus | swamps | a mud lake with puddles, lily pads and mounds; mangrove-root shore; a half-sunk boat; a sealed hollow under the mud (dig down) |
| Swallow Grove | Great Jagras | jungles, forest, dark forest | a thicket pressed into a ring, two paths pushed through; a carcass half gone; piles of brought-up bones |
| Storm Crag | Zinogre | grove, windswept forest, taigas | a crag with a ledge path round it to a scorched summit: a lightning-split spruce, weathered copper seams, a lightning rod; froglight "thunderbugs" in its faces |
| Girros Warren | Great Girros | plains, forests, meadow, taiga (buried, sink 27) | a sinkhole with a stair of shelves into a dripstone chamber bored with burrows; amethyst it hoards, glow berries, its prey's bones |
| Glacier Slide | Leivekilth | frozen and jagged peaks, ice spikes, snowy slopes | a belly-slide trench of blue ice down a glacier; skulls and bones frozen in clear ice along it; an ice-ribbed cavern at its foot |
| Thunderhead Spire | Skrythe | jagged and stony peaks, windswept hills | a banded needle of rock with a spiral ledge to a calcite-rimmed nest; seismic fissures round its foot |

**The beast's way (0.236.0, owner: residents were trapped).** The beasts are far bigger than the first dens allowed for (Plesioth's body is 13.3
wide, Uragaan 10.5 by 10.5, Nargacuga 8 by 8.8), and ten dens trapped their beast or had no room for it at its spot. Rule now: every den's
beast must walk (swim, fly) its own hitbox from its home spot out to open land and back. `tools/dens/reach.py` checks it for all dens from
the entity registrations (run it after any den change: every line must say OUT). Where a design leaves no such room, `dens.py` sweeps the
beast's way along a path in `WAYS` (its trail: a block or two wider than its body, two over its head, roof rounded, floor laid where the
ground falls away, water left alone); Storm Crag's way is its spiral ledge widened, cut before the summit is dressed. The generator writes each
den's resident spot into its worldgen file, so the two never drift.

## Built (wave 4): the M3H and Unnamed Monster beasts without a den

`dens.py` WAVE4; every resident walks (swims) out (`reach.py`: OUT). Same rules: remains, not loot.

| Den | Beast | Dim, biomes | What it is |
|---|---|---|---|
| Troop Hollow | Blangonga | snowy slopes, grove, snowy taiga | a wide overhang in a snowbound hill, mouth south, icicles off its lip; the troop's nests of spruce boughs along the walls, the big one at the back; a torn Popo; packed-ice boulders it throws heaped by the mouth |
| Blind Drip | Khezu | snowy slopes and plains, ice spikes | a big snowy knoll over a lightless cavern at ground level: pale dripstone and calcite, stalactites (none low over its lane), mud and puddles, clutches of pale eggs on the back wall, scorch where its charge struck; light only at the mouth |
| Abyss Trench | Deep Sea Somnacanth | beach, stony and snowy shore | a rock shelf split by a deep flooded trench (its own water) running out to the sea; the head of it a sea cave under the cliff; kelp forest, magma vents, its dream bubbles held in glass; fish bones on a dry ledge at the back |
| Rooting Grounds | Bulldrome | taigas | a spruce clearing rooted into furrows; spruce torn out by the roots, root plates on edge; the herd's bough beds (its own in the middle, three for its Bullfango); trunks tusk-stripped to the shoulder; a rubbing boulder |
| Calving Ground | Popo | snowy plains, snowy taiga, ice spikes | a bowl ringed by drifts: patches grazed to the moss, tusk scrapes, a frozen pond, shed fur where the herd beds, the skeleton of one the hunters took |
| Frost Wallow | Jade Barroth | snowy slopes, frozen peaks, ice spikes, snowy plains | Barroth's cold twin: terraces of snow and ice round a slush wallow skinned with ice; an ice wall with a V knocked through; heaps of packed snow; a carcass frozen into the slush |
| Soul Crag | Stygian Zinogre | soul sand valley (Nether floor) | Zinogre's crag gone to the Nether: blackstone and basalt with a ledge path to a summit of soul fire and crying obsidian; pearlescent "dragonbugs" in its faces; basalt columns and a great ribcage at its foot |

`beast_way` takes any crag in `SPIRALS` (its ledge is its way). A ramp is no way for a big body (a 9-long beast cannot climb 1:1), so cave dens
keep the cavern floor level with the land outside (Blind Drip).

## Built (wave 5): every roaming beast has a den; Trample Clearing and the Eyrie reworked

| Den | Beast | Dim, biomes | What it is |
|---|---|---|---|
| Sap Tree | Hercules Beetle | dark forest, jungles | a colossal dark oak with buttress roots, its south face horn-gouged and bleeding sap (honey) into a pool; rotting logs with shelf fungus; rivals' cracked black shells; torn wrestling ground |
| Bloom Ambush | Mantis | flower forest, meadow, cherry grove | a ring of tall bloom it hides in round a trodden killing floor; a bleached dead tree its perch, husks hung in webs, its egg case on a bough |
| Stone Garden | Basilisk | swamps | a mire of things its gaze turned to stone (a man mid-step, a deer, a wolf, herons); grey dead mangroves; its burrow in a mud bank, shed skin at the mouth |
| Froth Bank | Spit Bug | swamps | a reedy pool with froth hung in the reeds; boulders pitted by acid, bones dissolving in slime; willows |
| Sky Stack | Stratoshark | stony shore, beach | a sea stack the pack lands on: guano-white top and streaks, a whale's ribs picked clean, shed teeth |
| Sand Burrow | Emperor Scorpion | desert, badlands | a dune over a burrow with its floor level with the sand; moulted shells inside; brood holes round the dune; drag furrow |
| Bone Gully | Rakoth | desert, badlands | a winding dry wash between banded cliffs, a huge skeleton half buried in its bed, claw rakes in the walls, a shade overhang at the head where it lies up |
| Hanging Grotto | Springbug | forests, jungle | a mossy knoll with a tall ground-level cave; its nest of roots and silk hung from the roof, cave vines and glow berries, husks below |
| Dark Fissure | Rhyza | stony peaks, windswept hills | a deepslate outcrop split by a fissure into a black cave; sculk grown in, an ambush ledge over the way in, glass fused by its flash |
| Thorn Ledge | Manticore | soul sand valley, crimson forest (Nether floor) | a netherrack crag with a cleft it sleeps in, tail spines (bone) driven into every face, piglin remains, crimson fungus on its roof |

Reworked (owner, 2026-11-18): **Trample Clearing** (Anjanath) is rolling jungle floor in broad patches, real 2x2 jungle trees with wide crowns round it,
a bigger nest outcrop, its breath now long burnt swathes, three-toed tracks out south. **Rathalos Eyrie**: no planks, bricks, candle or lantern
(a beast made it): the bowl scorched in broad patches, the perch bare rock worn pale with talon scrapes, fireball scars down the inner walls.
`dens.py eyrie` now writes `rathalos_eyrie` itself (the resident spot follows it).

Cave beasts (Khezu, Springbug, Rhyza) get `knoll_cave`: a cave whose floor is level with the land, never a ramp.

Known limits: water dens (Tide Grotto, Floe Hole, Mud Mire) carry their own water; the ground rule (no site with more than a block of water)
keeps them off open water, so they sit at the shore. Girros Warren is the first buried den: its surface is only a sinkhole.

- Test: `./gradlew runClient -Pautoshot=dens` places each den far out with `/place structure` and shoots it (`grep denstest`). All three placed,
  each with its resident home. `/place` skips terrain adaptation (`beard_box` for the eyrie and caldera), so a naturally generated one sits a little
  better on the ground than the test frames show. How often they turn up naturally is set by the spacing above and not yet walked in game.
- Test: `./gradlew runClient -Pautoshot=wilds` (`grep wildstest GroidWorld/run/logs/latest.log`, frames `wilds_*`).
