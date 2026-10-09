# World touches (lore outside cutscenes)

Where each in-world lore system lives. Text is data; canon is `GROID_LORE_BIBLE.md`.

| What | Code | Data |
|---|---|---|
| Item tooltips (trophies, scrolls, relics, vanilla...) | `client/LoreTooltips` | `assets/groidcinematics/lore/tooltips.json` |
| Apotheosis gem lore (shown on ~45% of gems, per stack) | `client/LoreTooltips#gem` | `lore/gems.json` |
| Apotheosis affix names | lang override (`mods.toml`: loads AFTER apotheosis) | `assets/apotheosis/lang/en_us.json` |
| Death / loading quotes | `client/LoreQuotes` | `lore/quotes.json` |
| Majrusz stage omens | lang override | `assets/majruszsdifficulty/lang/en_us.json` |
| Eye of Ender whispers, trophy right-click inscription | `lore/LoreEvents` | tooltips.json (Deed-Mark lines) |
| Helvar at the Sanctum candles (start, wave, held, lost) | `lore/helvar/SanctumWatcher`, `HelvarVoice` | `c_*` lines in `tools/gen_voice.py` BARKS |
| Helvar's face / laugh | `client/HelvarClient` | face drawn in code (no texture) |
| Banner-bearers (Helvar's banner, empowers, raises kept, soul puff) | `lore/helvar/Bearers`, `client/HelvarBannerRender` | `textures/entity/helvar_banner.png` |
| Ledger animation when a bearer / rogue falls | `client/LedgerClient` | formats in the class |
| Rogue summon (spectral kept rises; pays scrolls + focuses) | `lore/helvar/RogueSummon` | |

Config (`groidcinematics-common.toml`): `helvarWatches`, `helvarFace`, `helvarBannerChance`, `helvarRogueChance`.
Test: `/groidlore face|ledger|banner|rogue|say <start|mid|win|fail|rise>`; `./gradlew runClient -Pautoshot=lore` films them.

Canon decided 2026-10-09: the Deep is the Leviathan's reach; Maledictus traded his prison to Helvar (to store the undead) for
immortality, was betrayed and sealed in it (see bible §6.2).

New Helvar `c_*` voice lines are **subtitle-only until recorded** (`gen_voice.py helvar` on the GPU box).
