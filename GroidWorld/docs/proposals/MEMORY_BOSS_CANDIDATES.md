# Memory boss candidates, second batch (owner's picks, 2026-11-11)

The owner went through 72 mobs from seven pack mods in the picker (`tools/memboss_picker/`: `build.py` extracts, `pack.py` builds the page; Three.js turntable, rest pose) and marked each Boss, Enemy or No.
Ported 2026-11-13 (docs/THIRD_PARTY.md, docs/delve/MEMORY_HALL.md): the Legendary Bosses six (with Naeus and Black Bone, the owner's call), the Ice Sentinel and the Fire Gargoyle. Still not ported: Thunder King (its jar is not on the Mac), Bosses Unleashed (owner: no). Every jar is third-party: check each licence before porting a model or code (`docs/THIRD_PARTY.md`).

Source jars (in the `Test modpack` instance): Thunder Relics 1.3, Call From The Depth 1.22.1, Bosses Unleashed 1.0.4, Corundum Guardian 2.2.0, More Bosses 1.3.0, Legendary Bosses 0.12.0-beta, Ember and Icicle 0.2.3.

## Boss (13)

- **Thunder Relics:** Thunder King, armed and unarmed models (`thunder_king_armed`, `thunder_king`)
- **Call From The Depth:** Marble Guardian (`marble_guardian`), Deepest Spawn and its second phase (`spawn`), Agony Soul (`se1`), BS (`bs1`; no registered entity in the jar)
- **More Bosses:** Copper Monstrosity
- **Legendary Bosses:** Herobrine, Notch, Null, Entity 303
- **Ember and Icicle:** Ice Sentinel

## Enemy (5)

Citadel Guardian (`gg`), Screamer, Seeker (all Call From The Depth); Soulsper (More Bosses); Black Bone (Legendary Bosses).

## Undecided (1)

Naeus (Legendary Bosses).

## No (53)

Everything else in the picker: the rest of Call From The Depth (Marble Extruder, Shelter, Jaws, Mushroom, Riper, Rot Eater, Rot Walker, Tentacles, Knight, Grib), the rest of More Bosses, both Corundum Guardian models,
the rest of Ember and Icicle (Fire Gargoyle, Ember Effigy, Ember Statue, Cryo Aerial Watcher, Cryo Automaton, Cryo Executioner, Flame Imp, Iron Roller, Magma Watcher) and all three Bosses Unleashed mobs.

## Notes for porting

- The texture is a guess for models with several candidates; the picks above name the one the owner saw. Emissive glow layers (`*_glowmask`, `*emissive`) were not drawn in the picker.
- Thunder King's animation file crashed Blockbench's MCP plugin when loaded; check it before opening it there.
- Legendary Bosses ships its own cinematic/boss framework (`AbstractLegendBoss`, `CinematicBoss`): port the models and moves into Groid World's scene engine, not that framework.
