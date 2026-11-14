# Cinder bosses (Souls Like Bosses 1.1.2)

Ported from Johann's Souls Like Bosses 1.1.2 (docs/notices/NOTICE-soulslike.txt). Code: `added/soulslike/cinder` (the original's `com.slb.cinder`, decompiled and remapped
with `tools/srg_to_moj.py --apply`, then adapted). Bosses: **Abyss Watchers** (`aw/`), **Soul of Cinder** (`soc/`), **Lothric** (`lo/`), **Time Eraser** (`te/`, Melkor's rewrite).
Not ported: the Nightlord of 1.1.2 (the 1.0.4 one stays), the Bonfire, boss souls and their loot tables, music (as in the 1.0.4 port).

## How it works
- A fight is a `CinderScript` (his datapack functions run by a small VM) driven by `*Clips` (animation frames and events) and `*Functions` (the mcfunctions).
- **Arenas start by markers inside the structure NBT** (`minecraft:marker` entities with tags: `aw_arena_center`, `aw_boss_spawn`, `soc_arena_center`, `soc_fog_wall`,
  `lothric_castle`, `lothran_spawn`, `lothran_fog_wall`, `te_fog_wall` ...). `CinderArenas` ticks them: a player near the Kiln or the Catacombs starts the fight,
  Lothric starts at his gate, the Time Eraser by a Magma-block rite in Melkor's Keep. `ArenaProtection` stops block breaking/placing inside an arena.
- Rendering: the Abyss Watchers, Soul of Cinder and Time Eraser are GeckoLib (`geo/cinder`, `animations/cinder`, an atlas per boss that remaps UVs per frame);
  Lothric and the effect entities (`CinderRigEntity`) are Animated Java rigs: `aj_rigs/cinder/*.json` + pre-baked block models `models/cinder/aj_rig` (17 MB + 12 MB
  of JSON, minified) drawn by `AjRigRenderer`. There is no geo for Lothric, so this cannot be GeckoLib.

## Arenas (cut to the boss room, never world-generated)
`/groid soulslike arena catacombs|kiln|lothric|keep` (structures `groidcinematics:cinder/...`, `worldgen/template_pool/cinder`). The pieces left out keep their pool as one
empty element, so their jigsaw blocks place nothing.
- Catacombs of Carthus: pieces 1-4 of 8 (the arena marker is in the fourth).
- Kiln of the First Flame: all ten pieces (arena marker and fog wall in the second; two pieces cut its ring in half, 2026-11-14).
- Lothric Castle: tiles t_1_1_0..2 and the foundations t_1_0_0..2 of 40 (the gate, cutscene, boss spawn and fog wall markers).
- Time Eraser uses the Melkor's Keep already ported (`soulslike/melkors_keep`).

## Commands
`/groid soulslike soul_of_cinder|abyss_watcher|lothric|time_eraser spawn`. Spawn eggs and the weapons (Firelink/Farron Greatswords, the four miracles) are in the "Cinder Bosses" tab.

## Re-porting
`tools/port_cinder_assets.py <extracted jar>` and `tools/port_cinder_structures.py <extracted jar>`; the code is decompiled with ForgeFlower and run through `tools/srg_to_moj.py --apply`.

## Groid tuning (0.191.0): faster, more aggressive
On top of the config, so existing config files get it too.
- Cinder bosses (`CinderConfig.EXTRA_COMBO`, `CHASE_SPEED`, `COMBO_CUT`, `RECOVERY_SKIP`): one more attack per combo, combos cut short at 45 % of
  the original chance, chase steps x1.25 (Lothric's spin too), recovery walk-back one cycle (two in the Watchers' first phase) instead of up to three.
- Melkor and the Nightlord (1.0.4): move speed x1.3, attack cooldowns x0.7, combo cut 33 % -> 15 %, one more attack per combo (the Nightlord
  chains two in phase 1), shorter recovery (Melkor one cycle; Nightlord 0.6 s, breather 1.5 s and at most every 25 s).
