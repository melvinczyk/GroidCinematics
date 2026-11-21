# Skarrier Mobs: the Voidrake and the Endorah (0.148.0)

- **Spawns** (`data/groidcinematics/forge/biome_modifier/`): the Voidrake, weight 40 (1-2) in End highlands and barrens, on top of the mod's own spawn (which still needs the
  world's Wither defeated: its own gate); the Endorah has no biome spawn (see below): its own spawner, super rare.
- **Voidrake attacks** (`compat/skarrier/VoidrakeMoves`, goal added at join; the mod's own breath, lunge and shot stay): void exhale cone (Wither), dive-bomb, rift shards,
  gravity well. One at a time, 100-180 ticks apart, damage a share of its attack damage.
- **Armor** (`ArmorIgnore`): every blow of the Voidrake's or an Endorah part's that is not a plain bite or swing (beams, lasers, breath, magic, projectiles) ignores 60% of armor
  and toughness: split 60% magic (skips both), 40% as it came.
- **Stats** (datapacks, `Auto Leveling.zip`, `Boss Base Armor.zip`): all nine Endorah entities and the Voidrake at starting level 600 with the End pattern (0.057 levels per
  distance, as the Ender Golem); the Voidrake moved from `minibosses2` to `bosses_tier3` with the Grave Construct's tier 3 list, as the Endorah body; the Endorah's heads and
  jaws get only the tier 3 damage entries (attack damage, armor pierce, protection pierce).

- **Endorah spawner (0.148.3)**: the body never despawns, brings its heads and re-grows any that die, so a biome spawn filled the End Barrens with them. It now has no biome
  modifier: `SkarrierCompat#spawner` gives a player on the outer islands (highlands, midlands, barrens, small islands) a 1 in 40 chance every 30 s (about one per 20 minutes there) of
  one rising 60-100 blocks off on solid ground, if none stands within 400 blocks, then not again for that player for an hour (`GroidEndorahNext`). It is spawned whole through
  `EntityType.spawn` (so the body brings its heads once) and marked natural; a natural body and its heads leave once no player has been within 128 blocks (`#tick`).
  Heads already in the world stay until killed: `/kill @e[type=skarrier_mobs:endorah_body]` and `endorah_head_main`, `_melee`, `_ranged` (and their `_flying` forms).
