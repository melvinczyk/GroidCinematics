# Delve boss ladder and headliners (in discussion, 2026-11-18)

Branch `claude/delve-mechanics-bosses`. Not built yet: the owner is still choosing. Replaces the "Which bosses" table in
`docs/delve/ENCOUNTERS.md` once built.

## The ladder (decided)

- **Floor 1** ends on a miniboss from the set's pool, with a form (bulwark, frenzy, caller, storm).
- **Floor 2** ends on a lesser boss: tier 1-2, or a set variant of one.
- **Floor 3** ends on a final from a pool of 3-4: tier 2-3 bosses and our variants of them.
- **Headliner**: replaces the floor 3 final, gated by **orb and Pact** (the Esoteric orb, or Pact 5+ on any orb).
  Headliners are hard and of high quality; they need not be new. **No fdbosses boss anywhere** (Malkuth, Chesed, Geburah are out).
  Never tier 5.
- Pools are 3-4 per set, but with care: lesser fights and finals may be variants of bosses we have; headliners may not be filler.

## Headliners

| set | headliner | status |
|---|---|---|
| Toxic | Zaevorath (ours, in his lab) | agreed |
| Frozen | Leivekilth (ours) | agreed |
| Tomb | **Promised Consort** (Elder Bosses, Test modpack; to port, rename away from Elden Ring) | agreed, replaces Sirok |
| Copper | open: Thunder King (Thunder Relics) is not endgame, so it becomes a **floor 3 final**; Copper Monstrosity not enough | open |
| Stone Labyrinth | Fairkeeper Ouros | agreed ("okay") |
| Magnetic | Exo Stellar Mech (ours) | agreed |
| Ancient Keep | **Last of Deepslate** | agreed |
| Asterion | **the Minotaur** | agreed |
| Draugr | open | open |
| Dwemer | open: "some sort of huge Dwemer boss" | open |
| Sanctum | open: Helvar is too dense a fight to drop in. Idea: Zaevorath re-skinned as a **Dungeon Guardian** that can stand in any delve, its attacks changed per set | open |

## Sketch: the Dungeon Guardian (for Sanctum, Draugr, maybe Copper)

One entity of ours on Zaevorath's class, model and AI (`added/lab/.../zaevorath_boss`), registered under its own id the way
variant types are (`VariantTypes`), so Zaevorath himself stays the Toxic headliner and his lab, scenes and ledger entry are untouched.
What makes it work: Zaevorath's fight is already built from swappable parts. His shield cycles three elements by phase (Aqua,
Fire, Nature; plus a Lunar colour), each with its own colour (`getShieldColorHex`) and its own projectiles (catalytic beam, bolt,
field, rain and portal; aqua quake beam; eruption fireball, magma rocks and spikes; radioactive tree; luna bolt, waning moon).
The Guardian keeps that engine and takes a **set profile**: a skin, three phase elements, and which projectile stands in for which.

| set | the Guardian | phase 1 | phase 2 | phase 3 |
|---|---|---|---|---|
| Sanctum | soul-fire shell, cyan core | **Ash**: catalytic bolts as soul-fire skulls | **Soul**: the quake beam as a soul beam; magma spikes as soul pillars | **Ectoplasm**: the radioactive tree as a bone tree that drains; rain field as falling candle wax |
| Draugr | rime-crusted shell, pale blue core | **Frost**: magma spikes as ice spikes | **Wight**: summons barrow dead through the catalytic portal | **Storm**: rain field as hail; luna bolt kept (northern lights) |
| Copper (if no better headliner) | verdigris plating, orange core | **Steam**: eruption field as steam vents | **Arc**: catalytic beam chains between the room's copper rods | **Slag**: magma rocks as cooling slag that stays as cover |

- Skins follow `docs/MOB_ART.md`: painted from Zaevorath's own texture per set, never a hue shift. Projectile colours come from
  the profile (today their colours are fixed in their renderers: that is most of the code work).
- One fight to tune, three sets served; harder than any final because it keeps Zaevorath's full kit and phases.
- Open: its name (one name everywhere, or a name per set), and whether Copper uses it.

## Sketch: the Dwemer Colossus (Dwemer headliner)

Nothing in the pack or the jars is a big Dwemer machine, so it is built: kit-bashed from the Dwarven Centurion's language
(brass plate, rivet rows, a crest), about 9.7 blocks tall (the Centurion is 4.7). Blockout v3 (3dixel, 29 cubes):
a sunken head with one soul-light eye slit, a furnace core behind brass bars in the chest, a hammer fist and a steam-cannon arm,
two smokestacks. The fight it is built for:

- **The core**: shut behind its bars most of the fight; it opens after a cannon salvo or a hammer slam and only then takes full
  damage (the Centurion's armour plates take a tenth).
- **Hammer**: a slam that sends a shockwave line; a sweep that knocks players off ledges.
- **Steam cannon**: a lobbed shell that leaves scalding steam; at half health a beam that tracks the slowest player.
- **Deploys**: drops Dwemer spheres and spiders from a hatch in its back between phases (the set's own families).
- **Vent**: the stacks blow and the room fills with steam; it cools and stands still for a few seconds (the window to hit the core).

Next for the model, if approved: a bigger helm with the crest, heavier legs, piston rods between the forearms and shoulders,
gears at the waist, then textures at full detail and an idle in Blockbench.

## Candidates seen (Boss Port Picker artifact, Test modpack jars)

Boss Madness: Sand King, Greed, Imprisoned Knight Soul, Warrior of a Thousand Battles, The Thousand-Eyed, Grandmaster Morvein.
Elder Bosses: Blade of Miquella (Malenia), Promised Consort. Godforged: Maelthia, Raiko Shogun, General Rhaegon (with Ilvane).
Imger The God: Imger and his God Dragon (weak art). Thunder Relics: Thunder King. Iberia Monstrosity addon: no creatures.
All are All Rights Reserved and in the Test modpack, not the Groid Pack: confirm permission before porting.
