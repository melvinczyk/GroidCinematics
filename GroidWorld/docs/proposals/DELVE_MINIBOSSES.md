# Delve: ten minibosses a set, and more enemies (proposal, 2026-11-12)

Goal: about 10 minibosses per set (33 today), more enemies, cool mechanics first. Not built.

## Three kinds of work

| Kind | What it is | Cost |
|---|---|---|
| **Promote** | A pack mob we already have (an elite, a Conditional, a tagged miniboss) made a named miniboss: health/damage scaled, our move kit and phases (`make_encounters.py`) | JSON only; dozens in a day |
| **Host variant** | The Mutant Soul Skeleton pattern: subclass the mob, add model parts, a new texture, 1-3 new attacks of its own | ~300-700 lines + model/texture work each |
| **Enemy variant** | Same pattern, lighter: a retexture and one mechanic, for the Normal/Advanced tables | ~150 lines + texture |

## Proposed minibosses per set (✓ = live today)

**Ancient Keep** ✓Deepslate Sentinel ✓Forsaken ✓Wretch · *Promote*: Custodian (statue wakes, laser), Brave Duelist (splits into two
and back), Watcher Prime (possesses your view in bursts) · *Variant*: **Mutant Sculk Zombie** (Mutant Zombie with sculk growths and a
shrieker on its back: each shriek darkens the room; break the shrieker to stop it), **Underzealot Hierophant** (digs a ritual pit
mid-room, drags players to it, raises Forsaken pups from it), **Grimoray Matriarch** (great ray trailing harming/healing/poison clouds,
births grimorays), **Vesper Broodmother** (hangs from the ceiling, drops the whole roost on you).

**Asterion** ✓Beheaded Knight ✓Mutant Skeleton ✓Hercules Beetle · *Promote*: Immortal Executioner, Immortal Shaman, Cave Centipede
· *Variant*: **Bronze Minotaur** (TF Minotaur in mazesteel, horns lit with Greek fire, its charge leaves a burning trail),
**Fire Beetle Matriarch** (breath sweeps a whole corridor; lays fire eggs), **Pinch Beetle Gaoler** (carries you and pins you in a wall
niche), **Springbug Queen** (ceiling nest, recalls and relaunches her brood).

**Toxic Caves** ✓Containment Prowler ✓Brainiac ✓Hazmat Brute ✓Mutant Zombie · *Promote*: Viruleon Alpha · *Variant*:
**Nucleeper Core** (half-buried reactor: the siren loops, a meltdown counter you stop by breaking its rods), **Amalgam Heap** (sheds
zombie, skeleton and creeper parts as adds as it is hurt), **Slug Mother** (splits into slugs on every big hit), **Gadlisk Matriarch**
(frill flares a gas ring, hatchlings in the gas), **Gammaroach Queen** (brood swarm that follows her pheromone trail).

**Magnetic Caves** ✓Tesla Executioner ✓Magnetron ✓Amethyst Crab · *Promote*: Boundroid Overseer · *Variant*: **Relic Observer
Array** (three eyes, crossing lightning lines), **Dicer Prism** (laser swaps red/blue polarity: stand on the matching floor),
**Teletor Warlord** (three weapons orbiting it, flung one by one), **Ferrouslime Colossus** (fully merged; pulls armoured players in),
**Jolt Conductor** (teleport-dodges, chains lightning between pylons), **Rocky Roller Juggernaut** (magnetised: drags iron to it).

**Cursed Tomb** ✓Mummified Aptrgangr ✓Kobolediator ✓Wadjet ✓Trawler ✓Emperor Scorpion · *Promote*: Guster Vortex, Manticore ·
*Variant*: **Mummy Lord** (Arkane Reanimated host: bandage-lash pull, curse on hit, raises mummy cats), **Petrified Colossus** (great
clay skeleton hurling boulders from its stone), **Desert Spider Matriarch** (blinds the room, webs the doors).

**Copper Works** ✓The Prowler ✓Wrought · *Promote*: Relic Ripper, Armored Blaze "Boiler" (plates off by melee), Factory Overseer
(the Factory as an objective with a guard) · *Variant*: **Foundry Construct** (big Flame Construct, pours lava channels), **Chagrin
Battery** (twin-barrel turret, overheats: the stun window), **Copper Conduit** (Copper Creep pair linked by a lightning chain you must
not cross), **Watcher Carrier** (a drone that launches Watchers), **Copper Monstrosity** if the Lu's More Bosses port has it below boss tier.

**Frozen Prison** ✓Aptrgangr ✓Mutant Frozen Zombie · *Promote*: Royal Draugr Captain, Icy Enderman Stalker, Winter Wolf Alpha ·
*Variant*: **Freeze Monolith** (three ice pillars linked; kill them in order or they refreeze), **Ice Witch Matron** (walls the room
into cells), **Elite Draugr Warden** (wall-mounted ballista crossbow, long reload), **Avalanche Creeper** (brings the ceiling down in
ice), **Tortured Soul Captain** (chains to frozen prisoners that rise when it calls).

**Stone Labyrinth** ✓Petrified Gladiator ✓Garhold ✓Stone Giant ✓Mutant Jungle Zombie · *Promote*: Ballista Golem, Spawner
Carrier, Carniflore Bloom · *Variant*: **Scuttle Matriarch** (two flamethrowers, sleeps among statues), **Mantis Empress** (only moves
unwatched; its catch hauls across the room), **Sealed Chaos Unbound** (breaks its cage at half health and hunts).

**Soul Sanctum** ✓Soul Executioner ✓Withered Abomination ✓Skeletosaurus · *Promote*: Mutant Wither Skeleton, Wither Skeleton Knight
Captain, Corpor Hulk, and our own **Mutant Soul Skeleton / Mutant Soul Knight** (already soul, already built) · *Variant*:
**Apparition Possessor** (jumps between every gargoyle in the room), **Banshee Choir** (three banshees, one scream).

**Draugr Barrow** ✓Draugr Overlord · *Promote*: Infernal Draugr, Draugr Scourge Lord, Cursed Armor (if its class resolves) ·
*Variant*: **Draugr Jarl** (Wight with a frost axe and shieldwall adds), **Frost Atronach** and **Storm Atronach** (the Flame
Atronach's kin), **Wraith Lord** (phases through walls of the barrow), **Skeleton Warrior Champion** (loses its head, its head keeps
casting).

**Dwemer Ruin** ✓Automaton · *Promote*: Dwarven Spider Guardian · *Variant* (the set has nothing else, so most of its work is here):
**Dwarven Sphere Prime** (both modes at once, a shield to break), **Brass Spider Queen** (builds spider workers), **Steam Ballista**
(Sphere frame on a tripod), **Dwarven Arbiter** (a smaller Centurion: steam breath only), **Animunculi Forge** (a stationary forge that
repairs every construct in the room until broken).

## More enemies

- **Wire the Conditionals now** as families where they fill a gap: Vesper (Keep), Pinch Beetle, Maze Slime (Asterion), Rotten Zombie
  (Toxic), Dicer, Jolt (Magnetic), Manticore, Arkane mummies, Desiccated Silverfish (Tomb), Poker, Sniper, Oil Engineer (Copper), Winter
  Wolf (Frozen), Carniflore, Skeleton Druid (Stone), Wisper, Stampede (Sanctum), Cursed Armor (Draugr).
- **Enemy variants** for the role gaps: a ranged and a defender for Toxic, a defender and support for Tomb and Copper, a support for
  Stone and Magnetic, and two or three plain enemies for Dwemer.

## Order

1. Promotions and Conditionals (JSON only): every set reaches 5-7 minibosses and fuller tables in one pass.
2. Host variants, by need: Dwemer, Draugr, Copper, Frozen first (fewest pack candidates), then the rest.
3. Enemy variants for the role gaps.

Each host variant: design shown first (model additions, texture, attacks), then built, then looked at in game.
