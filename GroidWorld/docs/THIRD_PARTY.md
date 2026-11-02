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
- **Stellaria** by Keko (MIT, Fabric 1.21.1, 2.0.2, backported): `added/stellaria`, Zregos and Einfarbig with their minions and projectiles only. One table
  (`client/StellariaRenderers`) draws every body instead of their 57 renderer and model classes; their Veil shaders, lights, skies (131 MB of sky images),
  screen effects and particles are not ported, and their lasers, which the client measured, are measured by the server. `/groid stellaria zregos|einfarbig|cleanup`.
- **Mech Monstrosity** by bbsdbz / Judica (MCreator, MechMonstrosity 1.19.2 Beta 0.2.1, All Rights Reserved, with permission): `added/mechmonstrosity`, ported from
  1.19.2 / GeckoLib 3 to 1.20.1 / GeckoLib 4 (decompiled, SRG names remapped to Mojang's, damage sources moved to the 1.20 data-driven ones: its "ignore armour" hits are
  plain mob attacks now). The boss, its second form (`mech_monstrosity_02`) and its missile, rocket and MBA-05/14 drones; its attacks run off the
  `mech_monstrosity_data` attribute (`procedures/`). Groid additions (docs/MECH_MONSTROSITY.md): a brain (`combat/`), a server-driven animation driver, smoothed and new
  animations, two gatling guns on the model, and five new attacks (laser, gatling, tesla, missile salvo, EMP) built from real entities (`fx/`, `client/fx/`). Not ported: creative tab, spawn eggs, the MBA-03 hand weapon. Sounds are `mech_*`, resources under `*/mechmonstrosity/`.
  `/groid mechmonstrosity summon|cleanup`; dev frames `-Pautoshot=portedmech`.
- **Anka Mobs** by Lenf, shuixingshow, maple_leaf (2.1, All Rights Reserved, with permission): the Ancient Wraith and his Soul Skeletons, in
  `compat/vzling/wraith` (built on vzling, loaded only with it). No altar, tokens, treasure chest, music, black hole shader or squash mixins. `/groid wraith summon|cleanup`.

## Ported mobs

- **Saint's Dragons** by Leon Saint (MIT, 0.9.88): the Draconian Swarm (Latcher, Winged, Whettled) only, in `added/saintsdragons`, as the post-Azazel null mobs.
  Their async dragon pathfinder is replaced by the vanilla flying path; no Nucleus, armour, config. **TODO (post-Azazel): no spawns yet** (docs/proposals/POST_AZAZEL.md).
  `/groid null summon latcher|winged|whettled [count]|cleanup`.
