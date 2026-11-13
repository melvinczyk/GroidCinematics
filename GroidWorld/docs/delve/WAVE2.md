# Delve miniboss wave 2: twenty transformations on new hosts (in progress, 2026-11-13)

The owner asked for 20 more miniboss variants: full transformations (not recolours) on pack mobs no delve used before (the crab and the
lobster among them). Branch `claude/delve-miniboss-wave`.

## Done

- **Hosts** (`tools/jar_hosts.py`): GeckoLib models read straight from their mods' jars, with their own textures and animations.
- **Models** (`tools/wave2_models.py`): each host's own model and paint, re-shaded bone by bone onto its set's materials, with symmetric parts
  kit-bashed from the host's own faces. `at()`/`at2()` place parts by where they are drawn (Blockbench's convention for rotated bones: x mirrored,
  angles (-x, -y, z), ZYX; checked against Blockbench's own bounds), `top()` roots parts on a surface, `asymmetric_world()` checks symmetry.
- **Rendered** in Blockbench (`python3 tools/bb_variants.py sheets <dir> <id ...>`); sheets in `run/screenshots/wave2/`.
- **Exported** with the GeckoLib plugin: `assets/groidcinematics/{geo,animations,textures/entity}/delve/<id>`. Each keeps its host's
  animation file (bone names unchanged); every animated bone exists in the geo.

| id | host (mod) | set | render scale / hitbox (planned) | signature mechanic (planned) |
|---|---|---|---|---|
| sarcophagus_crab | Giant Crab (Not So Shrimple) | Tomb | 1.0 / 3.0x2.2 | its lid shell: hits from behind -40%, to the face +25%; a thrown sand ring roots and curses |
| mummy_revenant | Revenant (Graveyard) | Tomb | 1.4 / 0.9x3.0 | fake death at half health (fake_death), rises healed unless struck 3 times while down |
| sump_crayfish | Crayfish (Not So Shrimple) | Toxic | 0.8 / 3.0x2.4 | claws, slam leaving acid pools, acid spit (snipe) |
| fallout_incarnation | Incarnation (Metus Oblita) | Toxic | 0.9 / 1.6x4.0 | meltdown (explosion clip): break it with 8% of its health or it detonates |
| sludge_purgeraux | Purgeraux (Enemy Expansion) | Toxic | 1.0 / 1.3x3.4 | puke cone; a sludge trail below half health |
| lodestone_maneater | Maneater (Not So Shrimple) | Magnetic | 0.8 / 3.4x2.6 | magnetize: drags you in (harder in iron armour), then bites; ram |
| ferrous_queen | Silver Queen (Enemy Expansion) | Magnetic | 1.6 / 1.2x3.0 | iron guard (block clips) that reflects; shard volley |
| gaol_carnager | Carnager (Skarrier) | Frozen | 0.85 / 2.4x3.5 | shackle: tethered within 8 blocks until you hit it twice; destroyer strike |
| rime_brutehound | Brutehound (Metus Oblita) | Frozen | 1.5 / 1.6x2.4 | frost breath cone (sitting as wind-up); pounce |
| foundry_warden | Imp Guard (Realm RPG) | Copper | 1.5 / 1.3x3.0 | overheats after three landed blows: vents a fire ring and is exposed |
| rivet_huntsman | Huntsman (Enemy Expansion) | Copper | 1.3 / 0.8x3.0 | rivets pin you briefly and stay as caltrops; dodges back when you close |
| labyrinth_arataurus | Arataurus (Metus Oblita) | Stone | 1.3 / 1.6x3.0 | turns to stone (immune) until a heavy blow cracks it; fumes |
| wall_colossus | Servus Colossus (Metus Oblita) | Stone | 0.7 / 1.6x4.0 | tongue strike drags you in, then crush |
| hush_dragger | Dragger (Skarrier) | Keep | 1.5 / 1.1x3.0 | your noise fills its bell; at full it tolls (darkness, shockwave); drags |
| bronze_gorespawn | Gorespawn Knight (Metus Oblita) | Asterion | 1.5 / 1.0x3.1 | oracle: a ghost circle shows its next strike; a raised shield then staggers it |
| candle_curatrix | Curatrix (Metus Oblita) | Sanctum | 0.85 / 1.1x3.6 | candle ward (half damage) snuffed by projectiles; soul bolts |
| soul_lich | Lich (Graveyard) | Sanctum | 1.1 / 1.1x3.6 (0.6 was smaller than a player: MOB_ART rule 26) | second phase at half health (phase_two clips); summons; corpse spell |
| barrow_reaper | Reaper (Graveyard) | Draugr | 1.9 / 1.0x2.7 | blinks behind you (spawn clip); scythe sweep |
| cairn_troll | Troll (Enemy Expansion) | Draugr | 1.5 / 1.2x3.2 | stone skin (petrified) regenerating until cracked; roar |
| brass_bowlder | Bowlder (Skarrier) | Dwemer | 1.2 / 2.2x2.8 | spin, then vents steam and is exposed; rolling charge |

## Left

1. Java: a shared base (`memory/delve/wave2/Hosted extends Foe`: element status, hazard zones, tethers, telegraphed bolts, wards, stone skin), the
   20 classes on their hosts' clip names, a registry and renderer (like `draugr/DraugrFoes` and `BarrowRenderer`), registered in `GroidCinematics`.
2. Kits and rosters: a `v(...)` line each in `tools/make_encounters.py`, ids in the sets' `minibosses`; `EncountersTest` (`OURS`).
3. Credits for each host mod's art in `docs/THIRD_PARTY.md`.
4. In game: a lineup and a fight per mob (`-Pautoshot=delvefoes -Pfoesmatch=...`), screenshots, then build, version, merge, tag.

## Review (2026-11-13)

Judged against the miniboss bar in `docs/proposals/DELVE_MOB_ECOSYSTEM.md` (section 3): seven stay minibosses, one is on hold, twelve are
reclassified (elite, advanced or normal), and every kept one has art fixes listed there before it is wired.

### Repainted (2026-11-13, MOB_ART rules 19-27)

The seven kept minibosses, re-shaded onto the set palettes and checked with `python3 tools/palette_check.py <id>` (all pass), sheets in
`run/screenshots/wave2/`: Sarcophagus Crab (lapis faience for the purple), Fallout Incarnation (lead and radrock body, ochre hazmat hoods, waste
green only in its rods and core), Gaol Carnager (dark hide, iron, frost only on its blades and hoar on its arms, a soul-cold lantern), Labyrinth
Arataurus (granite with moss grown in its darkest seams, pale horn, an amber-lit slab), Hush Dragger (deepslate with a pale polished face; the bell
rebuilt as its focal part, flared crown to lip in verdigris bronze), Bronze Gorespawn (a full bronze ramp over mazesteel, brick-red crest and kilt),
Soul Lich (render scale only). New ramps in `variant_kit.RAMPS`: lapis, lead, radrock, ochre, brick, mazesteel, hide, granite, deepslate, amber.
`wave2_models.seams()` grows moss (or rust, soot) in a material's darkest painted step. **Skin rules match a bone or its ancestors, first rule
wins: list heads and limbs before `body`**, or the body's rule paints them (it did, on three of these).

Still to do for the twelve reclassified ones: their art fixes (DELVE_MOB_ECOSYSTEM.md, section 3) and their wiring as elites and families.
