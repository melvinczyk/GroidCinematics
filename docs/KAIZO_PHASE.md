# The Roaring Knight's second phase: the Kaizo Knight

The Kaizo Knight (bielgg_spells) is the Roaring Knight, buffed. Here it is not a second entity: it is what the one Roaring Knight becomes at
half health. Everything lives in `compat/roaring/kaizo` and works on the Roaring mod's own `RoaringKnightEntity` through its persistent data
(`GroidKaizo`), Forge events, and a few mixins into the Roaring mod's procedures. No dependency on bielgg_spells or Iron's Spellbooks: the
parts of the Kaizo fight that were mana, the Snowgrave counter and the Swoon ending were left out (below).

## The fight

| | |
|---|---|
| Phase one | The Roaring mod's Knight, untouched (its music, its star waves at 70/35/5%). |
| At 50% health | The change is queued; the attack in hand finishes (no new one begins); then 220 ticks of the Knight's spawn animation under a snowstorm. At tick 70 its skin becomes `kaizo_knight` and its name (so its boss bar) the Kaizo Knight's. It cannot be hurt during the change. |
| Phase two | The Knight and everything it throws run 1.7x (`KaizoPhase.PHASE_TWO_SPEED`; the Knight gets 0.7 of an extra tick per tick). Barrage: two extra volleys; Prism Rain: two prisms every 4 ticks; Slash: three extra knives; Rapid Cut: a second wave of slashes and knives (and the Knight is drawn as two doubles). Star waves of the Roaring mod are off. |
| Its hits | Ignore invulnerability frames, hurt three times as much, and prisms burst for 12 + Slowness III. |
| Parry | 13.65% of hits are turned aside (20 ticks of parrying: nothing hurts it, a red burst). |
| Damage cap | A blow of more than 30 lands as 15 to 30. |
| Ultra Penumbra | Once, at 35% health: 840 ticks of crystal rings, swirls, prisms and quick slashes, ending in the Nova (the screen is cut and falls apart). |
| Music | `kaizo.music.phase_two` (Nuzlocke) in place of the Roaring mod's. |
| Death | The Roaring mod's own (its 150-tick death). |

Health is the Roaring Knight's (700), not the Kaizo Knight's 3000.

## Left out

- Mana (the phase-two mana cap and "Let's Keep This Interesting"), the Snowgrave counter-spell, Shadow spell power: they were Iron's Spellbooks.
- The Swoon ending (the killer "dies", keeps the inventory, loot of bielgg items): the Roaring Knight's own death stands.
- The Infinity-gear protection stays (it only looks for an Avaritia `infinity` item by name).

## Code

- `KaizoController`: the tick (queue, change, Ultra, parry, damage rules); `KaizoCombat`: the attacks and projectile rules (ported from bielgg's `KaizoRoaringCombat`).
- `KaizoPhase`: state helpers read by the mixins; `KaizoSync`: the one channel that tells clients the phase, attack and change progress.
- `mixin/`: the Roaring mod's tick, attack manager, music, boss bar, and its projectile procedures (blade, crystal, prism, bullet, slashes, star crystal),
  each acting only on a second-phase Knight's own. Config: `groidcinematics.mixins.json` (skipped without the Roaring mod: `KaizoMixinPlugin`).
- `client/`: `KaizoClient` (state, music, Nova), `KaizoLayers` (blue glow, rainbow trail, Rapid Cut doubles; the renderer is `RoaringCineRenderer`), `KaizoBossBar`.
- Config `kaizo` (cinematics.toml) turns the phase off. Dev: `/groid roaring health <percent>`, `./gradlew runClient -Pautoshot=roaringkaizo`.
- The assets are bielgg_spells' (textures under `assets/roaring/textures/entities` so the Roaring mod's renderers find them by name).
