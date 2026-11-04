# The Magnetic Caves (delve room set, theme id `magnetic`)

Hand-off doc: kept up to date while the set is built, so anyone can pick it up.

## Idea and palette

Galena caverns warped by magnetism (Alex's Caves' Magnetic Caves), shaped like caves (a drawn map of floor heights, as
`tools/make_toxic_rooms.py` draws the Toxic Caves), with the ruins of a pre-war magnet works built into them in the manner of Alex's Caves'
own magnetic ruins. Unlike the Toxic Caves: brighter and metallic, every room colour-coded scarlet on one side and azure on the other (veins
of energized galena, concrete bands, pylons, door lintels), vertical caverns, rock the field holds off the floor (islands), levitation-rail
bridges.

- Rock: `alexscaves:galena` (shell mix galena 60 / packed_galena 3 / galena_iron_ore 1), galena slab/stairs at the foot of walls,
  galena spires hanging and standing (spire shape 0 = thick foot ... 3 = tip; `down=true` hangs).
- Works: galena_bricks (+slab/stairs/wall), galena_pillar posts (shape 1 foot, 3 middle, 2 head, 0 single), scrap_metal(_plate) and rusty
  variants, metal_scaffolding (legs and ladders: it is climbable), metal_rebar, iron bars, red/blue concrete bands (never white, grey,
  black, yellow or cyan concrete: those are spawn markers to `Floor`), neodymium pillars/nodes/blocks, scarlet/azure magnets,
  magnetic_activator, tesla_bulb, magnetic_light, magnetic_levitation_rail, metal_swarf drifts, metal/rusty barrels.
- Every id was checked against `alexscaves-2.0.2.jar` (blockstates). Traps: `legendary_monsters:small_spike_trap_block` / `big_spike_trap_block`
  (powered), `dungeonnowloading:spikes`, `eeeabsmobs:stepping_shock_trap`, dispensers, tesla bulbs on pulses.

## References studied (renders in the scratch kit; `$SP/refs/alexscaves/data/alexscaves/structures/`)

- `magnetic_ruins_0..2` (8x7x8; there is no `_4` in the jar): a gantry of metal scaffolding round a galena/scrap plinth, an ore or scarlet/azure
  neodymium-node cluster inside, caged in iron bars.
- `magnetic_ruins_3` (8x8x8): a magnet on an activator inside a bar cage over a sunken slab of blue concrete.
- `magnetic_ruins_5` (11x17x11): a tower of scrap plate raised on metal-scaffolding legs, 2-4 high galena-pillar posts at the corners standing
  off it, a red concrete band, iron-bar balconies, smooth basalt and packed galena, a cap overhanging.
- `magnetic_ruins_6` (11x15x11): a galena workshop, blue concrete band, scrap-plate floor, bar railings round a roof terrace, barrels, anvil.
- `magnetic_ruins_7` (15x9x15): the horseshoe-magnet house: one arm red concrete, one blue, neodymium pillars laid sideways in the walls,
  white/pink/light-blue stripes at the seam, a glass skylight, potted flowers.
- `magnetic_ruins_8` (16x11x11): a long blue-banded shed on scaffold legs, glass-pane windows, two magnets wired with levers and repeaters.
- `magnetic_ruins_9` (19x16x19): a foundry: a lava crucible inside four 2x2 galena-pillar columns 14 high, an X of scaffolding over it with a
  scarlet magnet hanging over the lava, a red-concrete-and-galena ring beam on top.
- `toxic_ruins_10`, `underground_cabin_0`: how AC builds ruins small: 2x2 corner piers taller than the walls, patchy roofs, small plank
  cabins dense with shelves.
- Our own `structures/toxic/delve/seep.nbt` (+ `make_toxic_rooms.py`): the cave method (drawn height map, head room from the rock round a
  cell, slabs where floors rise, outcrops and ledges on the walls, everything else at chosen coordinates).

## Roster

Every room below is built, passes the walk check and was looked at in sectioned renders (2026-11-02).

| id | size (x*y*z) | role | kinds | variants |
|---|---|---|---|---|
| works_gate | 23x12x21 | entrance | - | - |
| field_ring | 25x15x25 | guardian | - | field_ring_b |
| magnet_foundry | 31x18x31 | boss | - | magnet_foundry_b |
| polarity_span | 21x14x19 | miniboss | elite, combat | - |
| lodestone_pit | 19x16x19 | miniboss | elite, combat | - |
| coil_dais | 17x13x17 | miniboss | elite, combat | - |
| tesla_gallery | 13x9x23 | trap | combat, ambush | tesla_gallery_b |
| sorting_floor | 19x12x17 | trap | combat | sorting_floor_b |
| shock_terraces | 19x14x21 | trap | combat, ambush | shock_terraces_b |
| spire_shaft | 15x24x15 | vertical | combat | spire_shaft_b |
| lift_works | 17x20x17 | vertical | combat, ambush | lift_works_b |
| drift_isles | 21x16x19 | vertical | combat | - |
| swarf_drifts | 23x11x19 | combat | combat, ambush | swarf_drifts_b |
| magnet_house | 23x13x21 | combat | combat, elite | magnet_house_b |
| iron_seam | 19x11x15 | combat | combat, treasure | iron_seam_b |
| pylon_yard | 25x12x21 | combat | combat, elite | pylon_yard_b |
| keepers_hut | 13x9x13 | treasure/rest | treasure, rest, boon, curse | - |
| gallery_drift | 7x8x11 | passage | passage | - |
| rail_stair | 7x11x13 | passage | passage | - |
| tunnel_junction | 11x8x11 | passage | passage | - |

## Rebuild and view

```
cd GroidWorld
python3 tools/make_magnetic_rooms.py [room ...] [--draft DIR]     # writes structures/magnetic/delve/<room>.nbt (+ _b), checks each
SP=<scratchpad>; source $SP/kit/env.sh
$PY -I $SP/kit/look.py out.png FILE.nbt --views se,nw --doll 1 --cut <floor+4>   # caves are solid blocks: cut low to see the floor
$PY -I $SP/kit/metrics.py tools FILE.nbt
python3 tools/room_check.py FILE.nbt --plan
```

Kit notes: `delve_kit.check()` counts every `_concrete` as a spawn marker and `auto_markers` skips a room that has 4; this set's red/blue
concrete would fool both, so markers are placed by hand and `make()` counts only Floor's six marker colours. `build()` is not used (its
`vault_lights` would stud the galena ceilings); `make()` does the same variant check.

## themes.json fragment

Wired into `themes.json` as theme `magnetic` (20 rooms): start `works_gate`, guardian `field_ring`, boss room `magnet_foundry` (no fixed boss: the orb tier's memory boss). Mobs: `alexscaves:teletor` (ranged), `alexscaves:ferrouslime` (melee), `alexscaves:notor` (flyer), `alexscaves:boundroid` (skirmisher), `alexscaves:magnetron` (brute).

## Open items

- Build the planned rooms, render each, fix.
- Ports: none so far.

## Expansion (0.168.0), `tools/make_magnetic_expanse.py`

Large rooms, landmarks, ports from the reference mods and a second boss arena (`boss_arena_b`, a variant of the boss room): the audit, the roster and the
ports are in [EXPANSION.md](EXPANSION.md).
