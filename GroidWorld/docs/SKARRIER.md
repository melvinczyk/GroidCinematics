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

- **Head cap (0.148.1)**: the Endorah's body re-spawns a head it cannot find (one class, a few blocks), so heads that are faster, further off or flying piled up. A third head of a
  kind (main, melee, ranged; flying forms count with their ground kind) within 48 blocks of two is refused at join (`SkarrierCompat#join`, logged once as `[skarrier]`).
- **One natural Endorah at a time (0.148.1)**: its body never despawns, so natural spawns stacked up (dozens of heads in the End Barrens). A natural body is refused while another
  stands within 400 blocks (`SkarrierCompat#natural`). Heads already in the world stay until killed: `/kill @e[type=skarrier_mobs:endorah_head_main]` (and `_melee`, `_ranged`,
  `_main_flying`, `_melee_flying`, `_ranged_flying`, `endorah_body`).
