# Boss trophies

Every boss gives each player who fought it a trophy: a small statue of the boss (or its head), placeable, wearable (kubejs
`trophy_heads.js`), theirs (it names its owner). A trophy's look follows its owner's record, live: once they have soloed its boss (the
kill and >= 95% of the damage, as `solo/SoloBoard`), every trophy of theirs for that boss turns gold wherever it is (bag, chest, frame,
placed): the boss in its second or final phase, under a gold enchantment glint, glinting sparks on it (no dust), naming them and their
fastest solo. Nobody is handed a new one. Right-click a placed trophy: the boss's sound and particles, and every player's record against
it (kills, fastest fight, solo time), ranked: the first row gold and glinting, then silver, bronze, the rest plain. A player who holds the
fastest solo of any bosses shows "★ N Top Kills" over their name (bosses nobody soloed count for no one).

Since 0.107.0 all of it is Groid World's; the pack only logs fights (`boss_rewards.js` writes `kubejs/exported/boss_fights.json`).

## Where things are

| What | Where |
|---|---|
| The table: one row per trophy | `GroidWorld/src/main/resources/groid_trophies.json` |
| The tool that writes every file | `tools/gen_trophies.py` (its docstring lists the commands) |
| Solo looks, one line per boss | `tools/trophy_solos.txt` |
| Models and textures | `assets/groidcinematics/models/block/trophy/<id>.obj`, `textures/block/trophy/<id>.png`, `<id>_solo.png` |
| Registration, table loading | `trophy/Trophies` |
| Giving them (from the fight log) | `trophy/TrophyRewards` (called by `solo/SoloBoard` for each fight it has not seen) |
| The block (drawn by its renderer alone, never the chunk), gold sparks | `trophy/TrophyBlock`, `TrophyBlockEntity`, `trophy/client/TrophyRenderer`, `TrophyFx` |
| The owner and solo marks | `trophy/Owner`: `ForgeData{Owner, OwnerId}`; `trophy/Solo`: `ForgeData{Soloist, SoloMs}` (the fight it was given for); on the block entity, and under `BlockEntityTag.ForgeData` on the item |
| Gold or plain, live | `trophy/client/TrophyTier`: the owner's fastest solo of the boss from the projector's records (`board/client/BoardClient`, sent on every ledger change); no owner: the solo mark |
| Trophies from before owners (0.122.0) | `TrophyRewards.stamp`, once per player at login: unowned trophies in their inventory and ender chest become theirs if the ledger has them fighting the boss (a solo-marked one its soloist's); placed ones stay unowned |
| Keeping the marks on break | `trophy/TrophySoloLoot` (global loot modifier) |
| Gold rendering | `trophy/client/TrophyGold`, `TrophyRenderer` (placed), `TrophyItemRenderer` (item): drawn as Twilight Forest's are (the statue in a shared-buffer entity type, then the glint laid flat on each face); never the block sheets, which draw after the glint and leave it nothing to lie on |
| Stats panel (ranked: gold, silver, bronze rows as the boss fight's "Soloed by") | `trophy/TrophyStats`, `trophy/client/TrophyStatsHud` (draws with `solo/client/SoloHud.rankRow`) |
| Top kills over a player's name (bosses they hold the fastest timed solo of) | `solo/SoloBoard` (`TOP`), `solo/client/TopKillsTag` |
| Twilight Forest's own trophies | rows with `item`; `compat/twilight/mixin` (gold, stats, sync, particles) |

## A row

```json
{"id": "cataclysm_ignis_trophy", "boss": "cataclysm:ignis", "tier": 5, "name": "Ignis", "box": [0, 0, 1, 16, 23.4, 15],
 "sound": "cataclysm:ignis_ambient", "pitch": 1.0, "particles": ["minecraft:flame", "minecraft:soul_fire_flame"],
 "solo": ["cataclysm:entity/ignis/ignis_soul_idle_0"], "head": {...}}
```

- `id`: `<mod>_<entity>_trophy`, also the block and item id. `boss`: the entity id the fight log uses.
- `tier`: item rarity (1 common, 2 uncommon, 3 rare, 4-5 epic); the same tiers as kubejs `a_boss_roster.js`.
- `box`: collision box in pixels, facing north. `sound`, `pitch`, `particles` (two, in /particle syntax): the right-click.
- `solo`: written by `gen_trophies.py solo`. `head`: the worn display, if not the default. `built`: how `add` built it.
- `item` (instead of our own block): another mod's trophy item, given and gilded by us.
- `grow`: written by `gen_trophies.py grow <id> <k>`, both statues k times their fitted size (Ashlord's long skull, 1.6, overhangs its
  block). `add` and `body` rebuild at the fitted size: run `grow` again after them.

Edit a row by hand for sound, particles, tier, name or head, then `python3 tools/gen_trophies.py refresh`.

## Adding a trophy

1. Add the boss to kubejs `a_boss_roster.js` (so its fights are logged).
2. Build its statue from its own model and texture (Blockbench open, MCP plugin on :3000):
   - GeckoLib / Bedrock geo: `python3 tools/gen_trophies.py add <mod:entity> "<Name>" <tier> --geo <file.geo.json> --tex <png>`
   - a vanilla Java model (LayerDefinition): `... --java <jar> <path/to/ModelClass> --tex <assets/.../texture.png in the jar>`
   - a Citadel model (AdvancedModelBox): `... --citadel <jar> <path/to/ModelClass> --tex <...>`
   - add `--part head` for the head alone (most big bosses), `--sound <id> --particles "<a>|<b>"` for the right-click.
3. If it has a later phase, find what changes then. Look in this mod first (many phases are ours: Tremorzilla's ash, the Kaizo
   Knight, the Realmwarden's red), then the boss's renderer (a `getTextureLocation` that switches on
   phase/angry/enraged, or a layer drawn only then).
   - Its texture changes: add a line to `tools/trophy_solos.txt` (the phase texture, then any glow or eyes it wears then) and run
     `python3 tools/gen_trophies.py solos tools/trophy_solos.txt` (or `solo <id> ...` for one). `from=` names the texture the trophy
     was cut from when the guess is wrong; `pin=x,y:sx,sy` places a plain face the matcher cannot (the Hadean Enforcer's face).
   - Its body changes (other bones in the same rig: Ashlord's skull, Helvar's blue skull, the Paladin's Orion head, Dagonzilla's
     evolved head): `python3 tools/gen_trophies.py body <id> --geo|--java|--citadel ... --tex ... --part <bone>`, noted in
     `trophy_solos.txt`. `--hide <bone>` drops bones the phase does not show (Helvar's helmet), `--rot <bone>:<axis>:<deg>` sets a
     bone modelled open to its idle angle (Ashlord's jaw; in Blockbench's angles, which flip a geo rig's y and z), `--tex a+b` lays a glow or eyes texture over the body's.
   - Nothing changes (the Ender Dragon): no solo look; the solo trophy is the same statue, gilded.
4. `./gradlew runClient -Pautoshot=trophies` and look at `run/screenshots/trophies_solo_<id>.png` (every trophy, plain and solo).

Another mod that ships its own trophy: `python3 tools/gen_trophies.py external <item id> <boss id> <tier>`. It is given from the fight
log, its own boss drop is removed, and it is marked like ours; drawing it gilded needs a hook into that mod's renderer (as
`compat/twilight/mixin` does for Twilight Forest).

## Solo looks

`solo` finds the texture the trophy was cut from (the one in the phase texture's folder that matches every face of the trophy's
packed texture), puts the phase over it (a whole phase texture replaces it, so parts it leaves clear vanish, as the Obliterator's
shed armor; a glow or eyes is laid on top), and cuts each face out again at the same place: `<id>_solo.png`. `body` instead builds
`<id>_solo.obj` from other bones, with the rig's own texture. The `_solo` block model
uses it (`solo=true` block state); the item picks it from the mark.

## History

Until 0.105.0 the trophies were KubeJS blocks (`kubejs:<id>_trophy`, `startup_scripts/boss_trophies.js`, built by
trophy_tools/export_blocks.py from the website's model exports). 0.105.0 moved them into the mod; 0.107.0 made the mod give them and
removed the pack's copy (`gen_trophies.py pack`), so the old `kubejs:` trophies in worlds are gone.
