# Delve miniboss variants: handoff (2026-11-12)

The owner asked for every miniboss variant below to be **modelled in Blockbench first, strictly by `docs/MOB_ART.md`**, creatively, then built
in game. Nothing here is in game yet. Read `docs/MOB_ART.md` before touching any of it.

## Why

The nine Groid variants we had (`tools/make_delve_skins.py`: Tesla/Soul Executioner, Containment/Polarized Prowler, Mummified Aptrgangr,
Petrified/Soul Gladiator, Frost Sentinel, Irradiated Creeper) are **hue shifts of the host's texture only**: no added parts, no painting of
their own. That breaks MOB_ART. The Dwemer constructs (0.210.0) are the only variants that follow it. Miniboss counts per set, too: Draugr 3,
Magnetic 4, Toxic 5, Copper 5, the rest 6 to 8 (goal: about 10, `docs/proposals/DELVE_MINIBOSSES.md`).

## The list (owner approved "all of them", plus two more each for Copper, Magnetic, Toxic, Asterion: my picks)

| # | Variant | Set | Host (model source) | Status |
|---|---|---|---|---|
| 1 | Tesla Executioner | Magnetic | Immortal Executioner (eeeab, Java) | **Modelled**, symmetric, looked at; small polish left |
| 2 | Soul Executioner | Soul Sanctum | Immortal Executioner | **Modelled**; crown just reworked, not re-rendered |
| 3 | Containment Prowler | Toxic | The Prowler (Cataclysm, Java) | Host studied (cube list read), not built |
| 4 | Mummified Aptrgangr | Tomb | Aptrgangr (Cataclysm, Java) | Host rendered, not built |
| 5 | Petrified Gladiator | Stone | Kobolediator (Cataclysm, Java) | Host rendered, not built |
| 6 | Draugr Jarl | Draugr | Mebahel Draugr Wight (repo GeckoLib) | Not started |
| 7 | Wraith Lord | Draugr | Mebahel Skeleton Warrior / Scourge (repo) | Not started |
| 8 | Frost Völva | Draugr | Mebahel Draugr (repo) | Not started |
| 9 | Riveter | Copper | Relic Ripper (eeeab, Java) | Host rendered, not built |
| 10 | Prowler Smelter | Copper | The Prowler | Not started |
| 11 | Observer Array | Magnetic | Relic Observer (eeeab, Java, 9 cubes) | Host converted, not built |
| 12 | Lodestone Gladiator | Magnetic | Kobolediator | Not started |
| 13 | Hazmat Mutant | Toxic | Mutant Zombie (MutantMonsters, Java) | Host rendered, not built |
| 14 | Plague Censer Warlock | Toxic | Corpse Warlock (eeeab, Java) | Host rendered, not built |
| 15 | Bronze Hoplite Oracle | Asterion | Immortal Shaman (eeeab, Java) | Host rendered (outer/decoration layers are separate textures) |
| 16 | Gaoler Beetle | Asterion | Antarchy Hercules Beetle (repo GeckoLib) | Not started |

Hosts not usable: Cataclysm Amethyst Crab and Ignited Revenant (old AdvancedModelBox models: `java_model_geo.py` can't read them), Alex's
Caves mobs (Citadel models), Skarrier Wrought/Viruleon (no geo of those names in the jar).

## Designs (parts, paint, signature move)

1. **Tesla Executioner** (built): copper coil spire on the back (three crossing stacks, ceramic insulator rings, top-load ring, a caged
   orb: the one lit point), a capacitor coil on each pauldron, conductor gauntlets, cables spire to shoulders, copper spine bands,
   grounding rod tail. Skin: armour copper (soft), body slate. *Move:* charges the claws, the slam chains lightning between iron blocks
   and armoured players; a grounding window after each discharge.
2. **Soul Executioner** (built): horned iron crown on the skull, a soul lantern on a chain at each wrist (two lit points), tattered soul
   shroud on an iron yoke, bone spines on the tail. Skin: armour magnetite, bones bleached. *Move:* each hit tears out a soul wisp; pick it
   up or it flies back and heals it.
3. **Containment Prowler**: cracked glass tanks (two, mirrored) on the back where the rocket launcher was, hoses to the forearms, a
   respirator grille over the eye. Skin toxic-green glow strips instead of red. *Move:* tanks are weak points; a broken one leaks a pool
   and speeds it up. (Prowler is asymmetric by design, launcher left and saw right: hide the launcher, mirror the new parts.)
4. **Mummified Aptrgangr**: bandage streamers, canopic jars on the belt, a pharaoh headdress over the helmet, sandstone/linen skin.
   *Move:* bandage lash pulls you in; breaking a jar frees a curse or scarabs.
5. **Petrified Gladiator**: stone skin with moss in the seams, cracked stone shield pair. *Move:* turns to a statue (immune) until a heavy
   hit cracks it, then shards and bonus damage.
6. **Draugr Jarl**: shieldwall pair, a war horn, a fur mantle. *Move:* horn calls warriors; shieldwall blocks the front.
7. **Wraith Lord**: spectral tatters, a soul crown. *Move:* phases through the barrow's walls.
8. **Frost Völva**: rune staff, frost-rimed cloak. *Move:* rune circles freeze the floor in sections.
9. **Riveter**: Ripper re-skinned copper/brass, boiler drum with twin stacks on the back, rivet-gun barrels on the forearms, chest gauge.
10. **Prowler Smelter**: a crucible arm pouring molten copper in place of the launcher, tracks kept.
11. **Observer Array**: three Relic Observers on a magnetite ring frame; crossing lightning lines.
12. **Lodestone Gladiator**: magnetite armour, iron shards orbiting, greatsword as a magnet bar; pulls iron-armoured players.
13. **Hazmat Mutant**: torn hazmat patches, gas tanks, respirator. 14. **Plague Censer Warlock**: censer of toxic gas, pustules.
15. **Bronze Hoplite Oracle**: crested bronze helm, aegis, spear. 16. **Gaoler Beetle**: bronze harness, chained cage on its back.

## Tools (all in `GroidWorld/tools/`, from `GroidWorld/`)

- `variant_kit.py`: the kit. `HOSTS` registry (Java hosts converted once by `java_model_geo.py` and cached in `tools/.cache/hosts/`;
  pack jars read from `GROID_MODS`, default the CurseForge instance's `mods/`). `Variant`: `skin()` re-shades host paint bone by bone
  (rule `(bone text, material[, (lo, hi) steps])`), `cube()/pair()` add parts painted from the host's own faces
  (`"<material>[/soft|/lens]@<bone text>"`), `dup()/dup_pair()` reuse host cubes, `asymmetric()`. `RAMPS` holds the eight-step material
  and glow ramps.
- `variant_models.py`: one function per variant, `MODELS` dict.
- `bb_variants.py`: `host <geo> <png> <out>` (study a host), `sheets <out_dir> [id ...]` (build, symmetry check, four views, Blockbench
  closed after each). Env: `ZOOM` (camera distance factor, 0.8-1.05 works), `COLS`.
- `java_model_geo.py`: now also reads plain `addBox(x,y,z,w,h,d)` (needed by the Mutant Zombie).

## Learned this round (add to MOB_ART "Known pitfalls" when confirmed in game)

- **Java hosts turn cubes at rest.** Converted models put rotated cubes in `cube_rN` bones (the Executioner's ribcage, skull and spine
  are turned about 45°). Parts that belong to such a cube must be parented to that `cube_rN` bone, with coordinates in the cube's unturned
  frame, or they float off it.
- **Ribbed or high-contrast host faces re-shade into harsh stripes.** Use `/soft` (middle four steps) and sample smoother faces
  (`@head`) for round stock; give skin rules a `(2, 5)` step range.
- **Saturated ramps on big areas look like flat colour** (teal ribcage, purple pauldrons): keep big areas dark and desaturated, colour
  only in lit points and trims.
- Blockbench's offscreen render comes back at about 260 px a tile whatever size is asked; zoom the camera (`ZOOM`) to see detail and
  read the texture png at 4x.

## In game (not done)

Hosts render with their own mods' renderers. Plan: register each variant as now (`VariantTypes`), and in its renderer extend the host
renderer, swap the texture, and draw the added bones as a layer: load our geo, take only the added cubes, bake them into `ModelPart`s
parented to the host's parts by name (the same names `java_model_geo.py` keeps). Animations: the host's own drive everything; our parts
follow their parent bones. GeckoLib hosts (Mebahel, Antarchy) can use the geo directly like `ConstructRenderer`.

## Next steps

1. Re-render Soul Executioner (crown), then build 3-16 in order, one Blockbench project at a time, sheet each, fix once against MOB_ART.
2. Show the owner the sheets before any Java.
3. Then the renderer layer above, moves, Delve wiring (`tools/make_encounters.py`, `themes.json`), build, in-game check.
