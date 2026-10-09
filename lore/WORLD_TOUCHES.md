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

| **Helvar's host** (an army that marches on villages and players, plants camps) | `lore/helvar/army/HostDirector`, `Camps`, `Units`, `Abilities` | |
| Its bodies: existing mobs reused and made his (BFB soul knights and skeletons with his gear, soul reskins of zombies, mutants and the Collapsed Kingdom's knights), War Banners | `geckolib/host`, `mutantmonsters/host`, `legendary/host`, `client/ClerkFx` | `tools/host_mobs/` (see docs/world_mechanics.md 7a) |
| His ledger takes every one of his that falls (one ledger per battlefield) | `army/Abilities#died`, `client/KeptFx` | |

**The host.** Eligible: a player on the Overworld surface who has summoned the Wither (advancement `nether/summon_wither`), at most one an hour
(`helvarHostChance` per second; 0 turns it off). It musters ~220 blocks off and marches as a column on the map (saved; you hear its drums) on the
village nearest you, or on you; near a player it rises out of the ground in formation. Stronger hosts (tier 1-4) come as it draws his attention.
Its Standard-Bearer decides it: kill him and the host breaks and pays out. If he lives four minutes, you run, or the village falls, he **plants the
Standard**: a camp of entities only (no block is changed). War Banners ward the Standard; tear them down, then kill him. A camp left alone grows
(more banners, garrison, patrols, prize) and at strength 3 sends hosts at villages. Max 3 camps, never near a bed or spawn. Villagers his host kills
rise as Soul Zombies.

Config (`groidcinematics-common.toml`): `helvarWatches`, `helvarFace`, `helvarBannerChance`, `helvarRogueChance`, `helvarHostChance`.
Test: `/groidlore face|ledger|banner|rogue|candle <place|lit|done|lost>|host <spawn [tier]|warn|camp|unit <kind>>|say <start|mid|win|fail|rise>`; `./gradlew runClient -Pautoshot=lore` / `-Pautoshot=host` film them.

Canon decided 2026-10-09: the Deep is the Leviathan's reach; Maledictus traded his prison to Helvar (to store the undead) for
immortality, was betrayed and sealed in it (see bible §6.2).

New Helvar `c_*` voice lines are **subtitle-only until recorded** (`gen_voice.py helvar` on the GPU box).
