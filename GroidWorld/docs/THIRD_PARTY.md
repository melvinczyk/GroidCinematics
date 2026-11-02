# Third-party material

- **Chalk** by mortuusars (MIT, https://github.com/mortuusars/Chalk, v1.6.7): the X and arrow mark textures and the chalk item texture/model in
  `assets/groidcinematics/textures/block/chalk_*.png`, `textures/item/chalk.png`, `models/item/chalk.json`. The code (`memory/Chalk.java`) is our own.
- **Cave Dweller** (MIT): not copied; its body and sounds are used by registry name when the mod is installed (`memory/Dread.java`).

## Ported bosses (memory trial bosses: none is world-generated or craftable to summon)

Each is ported whole into `com.groid.cinematics.added.<name>` (decompiled, remapped, changes marked `GROID`), registered from `HandMobs.init`
(GeckoLib only); its resources sit under `*/<name>/` in our namespace, copied by `tools/port_mod_assets.py`. The owner obtained each author's
permission (recorded 2026-11-01); the notices are `docs/NOTICE-<name>.txt`.

- **Infinity Golem** by gi050 (MCreator, InfinityGolem 1.0.0): `added/infinitygolem`. `/groid infinitygolem summon|cleanup`.
- **Souls Like Bosses** by Johann (1.0.4): the Nightlord, Melkor, Melkor's Keep, the Tree of Light (its crown only: the trunk lagged everything), the Dark Moon Greatsword, the Spear of Melkor:
  `added/soulslike`. `/groid soulslike nightlord|melkor spawn`, `/groid soulslike arena keep|tree`.
- **Slopstrocity** by Meme Man, LaDiamond, Boxknight (MIT, NeoForge 1.21.1, backported): `added/slopstrocity`, its Slopping Arena.
  `/groid slopstrocity summon|cleanup|arena`.
- **The Devourer of Gods** by Yuruni (DoG 1.2.0; models CC BY 4.0 by SCOURGE NERDS): `added/devourer`, its mixins in `groidcinematics.devourer.mixins.json`.
  Not ported: the soundtrack (DM DOKURO's), its disc, the config screens and sync, the Ender Dragon devour cameo (a world event), the Cosmic Worm recipe.
  `/groid devourer ...`.
- **The Abyssal Corrupter** by EdDYON (1.0.0; model by Black Star Glitters): `added/abyssal`, the summoning altar (no recipe) and its ritual site.
  `/groid abyssal test ...` (creative).
