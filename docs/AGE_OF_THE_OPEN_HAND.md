# The Age of the Open Hand

Branch `claude/age-open-hand` (worktree `../GroidCinematics-open-hand`). Companion to `docs/post_enforcer.md` and `docs/HELVAR_ENDGAME.md`. Canon is `lore/GROID_LORE_BIBLE.md`;
how Helvar's systems work is `docs/world_mechanics.md`. **Built** below means built and filmed in the dev client; **Decided** means the pack owner said so but it is not built;
**Proposal** needs a yes.

## 1. Where it sits in the story

Server order: the Paladin, Helvar, every other Apex (the Titans and the rest; the players already hold Ancient gear and have killed the Dragon, so the Obliterator's watch is
already running), then the Divine Chariot (summonable only once every Apex has fallen; the Mansion is sealed until then). The Chariot's death releases three new rarity tiers and
30+ gems and opens every Mythic boss.

The age is Helvar's opposite. **Helvar's reign was false life**: pursuit, fear, an army that hunts you. **Azazel's age is false power**: temptation, gold, bells, bargains, a cult that
waits for you to reach. Gold and crimson against Helvar's blue; dawn and bells against his night and drums. Azazel's own lines (`cine.groidcinematics.azazel.*`) are the source:
*"Every gem you carry is a piece of me"*, *"Kneel… or give it back"*, *"It will not let go of you either"*. Helvar's own *Entered* ends on Azazel's face: *"You opened my door."*

### Stages (`openhand/OpenHand`, read from the ledger; nothing extra is saved)

| Stage | Name | Trigger | Flag |
|---|---|---|---|
| 0 | Helvar reigns | | |
| 1 | **The Closed Door** | Helvar's first Entered scene ends | `helvar_entered` (new, `AzazelLedger`) |
| 2 | The Gilding | the Chariot dies | `chariot_dead` |
| 3 | The Hand Opens | the True Azazel dies | `azazel_dead` |

Later stages imply earlier ones. **Built:** the flag, `OpenHand.stage/on/helvarGone`, the write in `HelvarDirector` (at the Entered's release; a re-formed arena Helvar writes nothing:
the flag is set once). Dev: `/groid world hand status`, `/groid world hand helvar gone|reigns`.

## 2. What Helvar's death changes (Decided; only the flag and the ledger rule are built)

- Helvar is **canonically dead** from his first Entered. The arena boss still re-forms and may be fought again for his drops; a re-kill sets nothing and changes nothing in the world.
- **The pressure lifts.** Ending, all gated on `OpenHand.helvarGone`: the Eye, Heralds and Edicts, the dawn ledger script, the Fetching and every hound, Soul Riders and the Pale Rider,
  host musters and marches, camps and `Claims` (existing camps release their land: `Warp#heal`, lazily where chunks are unloaded; claims must stop replanting), the Entered clones,
  rogue summons and envoys (including the Sanctum-entry envoy), his Sanctum lines (`SanctumWatcher`, `HelvarVoice`).
- **Stays:** undead everywhere, scrolls (they predate his mechanics), tooltips and death/loading quotes **as they are** (no pool switch), the Nether *King stirs* sign, the Sanctum
  candles' own waves, and banner-bearers, **rarer** (`helvarBannerChance` about 0.025; the owner will tune).
- **The ledger is freed.** Every player is struck out; clones still walking sink as souls and drop nothing; Soul-Drawn brands lift (`Brand#died` for every holder); marching hosts dissolve
  soul by soul; camps give their land back.
- **The Wisp** speaks of Helvar in the past tense, learns the age's signs (the gold dawn, bells, the cult), remembers killing him and what the player did, and knows the state of the
  world. Per player, a short cutscene with the player's own model and own Wisp: the Wisp, moved, thanks them for staying with it. It plays after Azazel's end beat of the Entered
  (placement to confirm: end of the Entered, or after the True Azazel's death). Open: a physical change or new abilities for the Wisp.

**Built already:** `Abilities#helvars` now returns false for the Open Hand's bodies (`OccultMob.isHand`: our `OccultMob`s, anything tagged `GroidHand`, the Hierophant's type), so his ledger
(`Bearers.ledger`), heat, Tithe and damage caps never touch the cult's mobs. Previously any entity of this mod counted as his, and the cult's guards were entered in his ledger.

## 3. The Mansion gate (Decided, not built)

`compat/azazel/MansionSeal` seals the Nether Mansion until `WispProgress.apexLeft(player) == 0`: **per player**, the tier-4 entries of `kubejs/server_scripts/boss_rewards.js` this
player has personally felled (`kubejs/exported/boss_kills.json`, read once and never refreshed). To change:

- Make it **server-wide**: a saved Apex ledger seeded from the union of every player in `boss_kills.json`, added to on every Apex death by anyone; the seal and the Wisp read it.
- **Check the live roster:** in the instance copy of `boss_rewards.js` the Chariot (`netherman:azazel`) is tier **4** (an Apex). If the live file is the same, the seal can never open
  (the Chariot is fought inside the Mansion). The Chariot must be excluded from the count either way. Helvar (`underworld_knight`) is tier 4 and counts.
- `kubejs/server_scripts/boss_gating.js` already enforces Helvar → Chariot → True Azazel world-wide.
- **Telling the player** (no sleeping in this pack, so no dreams): (1) one line from Azazel at the end of the Entered, in his command voice, wording the owner approves; (2) the Wisp
  answers "what's left?" / "why can't I enter?" and remarks as each Apex falls; (3) Pilgrim Notes at Cult places (needs the Documents system); (4) the remaining count shown on the
  Mansion's doors and in the sky as a gilded numeral that bleeds as it falls (the owner mentioned the Cult's `traphive` block as the style: confirm which block).

The era between Helvar and the Chariot is **the Closed Door**. It must never make a player wait: no mechanic depends on where an Apex died or on a clock.

## 4. Influence in the world (Decided direction; only the Calling is built)

The cult grows as the Apex count falls: a few lone Pilgrims and the first bells (many Apex left), caravans that arrive by their own portals (about half), altars and rites calling
monstrosities (a few left). All of it ambient, location-free, tied to the server-wide count. Chosen: the **wheel in the Nether sky** (the Chariot's red wheel over the Mansion, its hub
the numeral), **bells** at dawn, **caravans** (Believers and a Preacher, Gilded Golems and Gehinnom Guards as escorts, chained Prisoner Villagers and Piglins to rescue; kill the one
ringing the bell to break it; it opens its own portal; Metus Oblita's *Shroud of Intrusion Portal* is the candidate, behaviour unread), and **Jaden's Nether Expansion candles recoloured
red** (open: permanent for everyone or only after Helvar; a runtime swap is harder than a texture override; and red may read as Ignis's, so Azazel's fire should be a darker crimson with
a gold core, with ambiguity left on purpose whether it means "the Teacher holds the lock" or "Ignis is breaking free").

After the Chariot (the Age proper): the Wards awaken (the three-cut scene), every Mythic opens, the new tiers and gems unlock, the Mark / Recall / giving-gems-back ideas (Provenance,
the Unbinding, roots under the world), Ignis stays sealed until the Netherite Monstrosity dies, then his release escalates. None built.

## 5. The Calling (Built)

The cult plants an altar in the wild at dawn and performs a rite that calls the **Hierophant**. Package `openhand/calling` (`Calling`, `Palette`), saved as `groid_calling`.

1. **Gathering** (35 s). The circle is drawn outward from the centre block by block (half a block a second), in Azazel's materials (`Palette`: `netherman:` crimson honey, mosaic,
   blackstone columns, eye block, crimson web when the Cult mod is installed; gilded blackstone, crimson nylium, polished blackstone bricks otherwise); a gold-and-crying-obsidian
   altar rises in the middle; four **seals** (crying obsidian, three gilded blackstone, an eye on top) rise at the diagonals; a ring of columns at the edge; the guards climb out
   (four Occultores, two Seepings, a Weaver).
2. **The rite** (`riteSeconds`, 120). A crimson bar fills and a bell tolls each second, deeper as it nears the end. Breaking a seal (it takes the seal's eye block; the break is
   cancelled and handled) sets the rite back a fifth, costs the breaker 6 magic damage, and the cult answers with two Occultores at the seal. Break all four before it completes and
   the Calling is broken (the cult withdraws, the land is given back, 250 XP to those near).
3. **Called.** The Hierophant steps out of the altar (column of flame, bells, wither-spawn sound). **While any seal stands it takes 12% of every blow** (`Calling.WARD`). Break all
   four and it is **open for 14 s** (x1.35); then the seals are raised again one by one (160 ticks apart) and the ward returns, and the fight repeats until it dies. It cannot leave
   the altar's ground (it is brought back in smoke past the edge). Guards climb out of the frontier every 20 s, up to `callingGuards` (14).
4. **The ground widens** from 12 blocks to `callingRadius` (52) over `callingGrowSeconds` (600), only while a player is within 96. About 110 natural-ground columns a second become
   gilded blackstone, blackstone, crimson nylium, netherrack, magma, red bricks, honey, with webs and columns standing up out of it. A peace of ash, spores and bells for anyone inside.
5. **Its fall** (`LivingDeathEvent`) ends it: the guards fall, 1500 XP to those near, and the land is restored (last block first, 500 a second, only where loaded; an altar with
   unloaded blocks waits for someone to come back). Every block ever changed is recorded in a palette in the saved data.

Rolls: each in-game dawn (first half minute of the day), once Helvar is gone, `callingChance` (0.35), at most `callingMax` (2) altars, 70-120 blocks from a random survival player on
open, flat, dry, natural ground that passes `RogueSummon.wild` (not within 48 of the player's bed, never in a base), 200 apart. Never on Peaceful. Not started without the Hierophant's
body (Illage and Spillage) installed.

Config (`openHand`): `handHardness` (x health and damage of the cult's bodies, 1.0), `calling`, `callingChance`, `callingMax`, `riteSeconds`, `callingRadius`, `callingGrowSeconds`,
`callingGuards`.

Dev: `/groid world calling start | plant | status | rite | call | seal | grow <r> | end | mob occultore|seeping|weaver`, `/groid world hand ...`. Film: `./gradlew runClient
-Pautoshot=callingmobs` (the bodies) or `-Pautoshot=calling` (the whole sequence); frames in `run/screenshots/calling_*.png`.

## 6. The cult's bodies (Built)

All carry the persistent tag `GroidHand`, never hurt each other, target only players (villagers last), are fire-immune and immune to wither/poison, **rise** out of the ground when
called, **die slowly**, and show every working on the ground first. Health and damage follow `handHardness`. Package `openhand/mob` (`OccultMob` base; registered by `HandMobs` into
`HostEntities.ENTITIES`, only with GeckoLib; renderer `openhand/client/HandRenderer`).

| Body | Role | Workings |
|---|---|---|
| **Occultore** (115 hp, 14 armour, 17 dmg, fast) | Gehinnom's soldier | every blow sets its mark alight (4 s); **blinks** behind its quarry every ~7.5 s (crimson smoke stands there half a second first) |
| **Seeping** (95 hp) | the cult's archer, ink-born | holds 9-18 blocks off; **ink spit** at where you are going (ring closes for 22 ticks, then 1.4x damage, blindness, slowness) |
| **Weaver** (210 hp, 5 wide) | support | **weave**: rings under up to three players, a second later they root and wither; **mend**: heals the cult's own 10% every ~5 s, so it is the one to kill first |
| **The Hierophant** (2600 hp, 14 armour, no blow takes more than 5% of its health) | the high priest, `compat/illage` | the Spiritcaller's own AI and attacks (laser, imps, hands, stolen souls) plus: **the Open Hand** (arms rise, a ring closes, a gilded hand comes down: damage, thrown up, alight); **the Gate** (rifts open about the players, Occultores climb out); **Crimson Rain** (three waves of marked columns of red fire); **the Closing Hand** (everything within 18 is dragged in, then a blast) |

The Hierophant is **Illage and Spillage's Spiritcaller** (class `SpiritcallerEntity`, subclassed; `compat/illage`, optional at runtime, `ordering AFTER` in `mods.toml`). It needs no
illagers nearby, never leaves on its own, plays no boss music, and `/kill` and the void bypass its ward. Its own spirit wings and its body model are not drawn: **it wears the Cult of
Azazel's body**.

**Art, all from the Cult of Azazel mod (MIT) and the Occult mod (MIT), built by `tools/gen_hand_assets.py`, never hand-edited; credits in `NOTICE-occult.txt`:**
- Hierophant: the Cult's **Manipulator** (its priest: cape, scepter, magic rings) with **Azazel's own wings** (all three pairs, three segments each) set on its back, on one texture
  atlas with an emissive glow mask; the wings flap on their own clip taken from Azazel's idle; rendered by `HierophantRenderer` (the Spiritcaller's renderer keeps drawing its beams and
  effects, its body and layers are hidden) at 1.9x.
- Guards: Occult's models, textures **palette-mapped from Cult of Azazel textures** (Occultore from the Gehinnom Guard; Seeping from the Manipulator; Weaver from the Manipulator and
  the Guard) with Occult's red eyes kept and lit. Illage and Spillage (All Rights Reserved) is never copied: only subclassed.

## 7. Not built

- Every Helvar shutdown in section 2 beyond the ledger rule, and the freed ledger payoff.
- The Wisp's past tense, new age lines, and the thank-you scene.
- The server-wide Apex ledger, the Mansion changes and the telling (section 3).
- The Nether wheel and numeral, bells, caravans and portals, recoloured candles, lone Pilgrims, Underzealot unrest, the cult waking its existing places (Believer Houses, Head Altars, Pipes).
- The Hierophant's tier in the pack data: add it to `boss_rewards.js` as **tier 3, never 4** (a tier-4 entry joins the Mansion gate). Drops for it. The two other new bosses
  (the Called Thing, the Lord of Gehinnom) and Gilded elites.
- A client sky/fog dome over an altar (the Camps' `CampSky` is the model); a proper hand for the Open Hand strike (a drawn gilded hand, not a flame column).
- Documents and the Chronicle (Pilgrim Notes, Edicts found in Helvar's old places), dreams (useless here: players never sleep), Release / giving gems back.
- Unverified: restoring the altar when its chunks were unloaded; balance of every number above (guesses for players in Ancient gear); the Spiritcaller's laser still draws under our renderer.

## 8. Open questions for the owner

1. Do the Wisp's thank-you scene end the Entered or follow the True Azazel's death?
2. Candles: red from the start, or only after Helvar? (and Azazel's fire colour vs Ignis's red)
3. The Chariot's tier on the live server (tier 4 breaks the seal).
4. Which block was meant by "the traphive" for the numeral.
5. Scroll supply once the host, envoys and camps end (decided: fine, scrolls predate them).
6. Continuity: the Descent says *"He still thinks it is his"* of a dead Helvar; Ignis's last line in game (*"Visit the potato…"*) differs from the bible; Maledictus calls the player
   "god-killer"; which Serpent is which; the Wither's origin; the Realm Warden, Nameless Guardian and Twisted Warden have no story.
