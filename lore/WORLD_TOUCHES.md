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

| **Helvar's host** (the army: marches on one player, plants a camp) | `lore/helvar/army/HostDirector`, `Camps`, `Units`, `Abilities` | |
| Cavalier (Wither Knight on a Wither Steed that rears for the telegraphed slash), Withered Beast (the Withered Abomination in soul colours, arm slam + wither ring), Soul Clerk (hooded wraith scribe, soul-drain, floating ledger) | `army/Abilities`, `bfb/host`, `legendary/host`, `client/ClerkFx` | own models: `tools/host_mobs/`; marks are scoreboard teams `groid_*` |

**The host.** Eligible: a player on the Overworld surface who has summoned the Wither (advancement `nether/summon_wither`), at most one an hour
(`helvarHostChance` per second; 0 turns it off). A war-horn and 40 s later the column is on the horizon, 108 blocks off; it knows where that player is and
marches on them in waypoints. Its Standard-Bearer decides it: kill him and the host breaks (the rest puff away, and he pays 2 scrolls, 3 focuses, XP). If he is
alive four minutes into the fight, or the player runs 150 s, he **plants the Standard**: the ground becomes blackstone, a garrison holds it, and every 3 min
(only with someone near, never more than 9) a patrol goes out. The land is released only when the Standard (the same Wither Knight, now immobile) dies. A host
whose player leaves, or that outlives a restart, vanishes; camps persist (SavedData `groid_helvar_camps`, which also remembers the ground to give back).

Config (`groidcinematics-common.toml`): `helvarWatches`, `helvarFace`, `helvarBannerChance`, `helvarRogueChance`, `helvarHostChance`.
Test: `/groidlore face|ledger|banner|rogue|candle <place|lit|done|lost>|host <spawn|warn|camp|unit <knight|archer|cav|beast|clerk|standard|bearer>>|say <start|mid|win|fail|rise>`; `./gradlew runClient -Pautoshot=lore` / `-Pautoshot=host` film them.

Canon decided 2026-10-09: the Deep is the Leviathan's reach; Maledictus traded his prison to Helvar (to store the undead) for
immortality, was betrayed and sealed in it (see bible §6.2).

New Helvar `c_*` voice lines are **subtitle-only until recorded** (`gen_voice.py helvar` on the GPU box).
