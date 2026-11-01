# Skarrier Mobs: the Voidrake and the Endorah (0.148.0)

- **Spawns** (`data/groidcinematics/forge/biome_modifier/`): the Voidrake, weight 40 (1-2) in End highlands and barrens, on top of the mod's own spawn (which still needs the
  world's Wither defeated: its own gate); the Endorah (`skarrier_mobs:endorah_body`, which spawns its heads on its own), weight 1 (1) on the outer islands. Super low rolls.
- **Voidrake attacks** (`compat/skarrier/VoidrakeMoves`, goal added at join; the mod's own breath, lunge and shot stay): void exhale cone (Wither), dive-bomb, rift shards,
  gravity well. One at a time, 100-180 ticks apart, damage a share of its attack damage.
- **Armor** (`ArmorIgnore`): every blow of the Voidrake's or an Endorah part's that is not a plain bite or swing (beams, lasers, breath, magic, projectiles) ignores 60% of armor
  and toughness: split 60% magic (skips both), 40% as it came.
- **Stats** (datapacks, `Auto Leveling.zip`, `Boss Base Armor.zip`): all nine Endorah entities and the Voidrake at starting level 600 with the End pattern (0.057 levels per
  distance, as the Ender Golem); the Voidrake moved from `minibosses2` to `bosses_tier3` with the Grave Construct's tier 3 list, as the Endorah body; the Endorah's heads and
  jaws get only the tier 3 damage entries (attack damage, armor pierce, protection pierce).

- **Endorah placement and despawn (0.148.2)**: the body never despawns and brings its heads (and re-grows any that die), so natural spawns accumulated, dozens of heads in the
  End Barrens. A natural body now needs solid ground and no other body within 160 blocks (`SkarrierCompat#place`), and it and the heads bound to it leave once no player has been
  within 128 blocks (`SkarrierCompat#tick`, only for bodies marked natural at spawn). Heads already in the world stay until killed: `/kill @e[type=skarrier_mobs:endorah_body]` and
  `endorah_head_main`, `_melee`, `_ranged` (and their `_flying` forms).
