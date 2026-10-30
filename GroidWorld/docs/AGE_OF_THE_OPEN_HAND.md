# The Age of the Open Hand

Branch `claude/age-open-hand` (merged). Companion to `docs/post_enforcer.md` and `docs/HELVAR_ENDGAME.md`. Canon is `lore/GROID_LORE_BIBLE.md`;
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
the flag is set once). Dev: `/groid age status`, `/groid age on|reigns`.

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

The cult plants an altar in the wild at dawn and performs a rite that calls the **Hierophant**. Package `openhand/calling` (`Calling`, `Shrine`, `Palette`), saved as `groid_calling`.

**The shrine** (`Shrine`, 0.71). A built place, not a patch of colour, raised a piece a second during the Gathering and recorded block by block like everything else:
- the **court** (radius 12) levelled to the centre's height (natural ground cut away or a dip filled with blackstone; a hill, a hole or anything a player built is left alone)
  and paved in rings: polished blackstone under the dais, a gilded ring, red-brick spokes to the seals, gilded paths to the four gates, a field of polished and plain blackstone with
  honey set in it, a band of chiselled stone, a low wall with a gap at each gate and lantern posts either side, and a ragged fringe of crimson nylium, netherrack and blackstone;
- the **dais**: three round tiers with stairs on every edge (the top one gold-cornered with crying obsidian at its heart) under a **pillar** of gilded blackstone, gold and the eye;
  the Hierophant steps out of the pillar (it is opened when the rite completes), and its tether brings it back to the dais top;
- four **braziers** (campfires on walls) on the first tier's corners; the **bell plinth** at the north gate; the four **seals** on slab plinths at (±5, ±5), their gold
  threads meeting at the pillar's eye; eight **eye columns** outside the wall.

1. **Gathering** (35 s). The court is drawn outward (0.9 blocks a second) and the pieces rise on their seconds (tiers 6/8/10, pillar 12, braziers 14, plinth 16, seals 21-30,
   wall 25, columns 28). Six **Believers** climb out (15-20 s) and kneel in a ring between the dais and the seals, facing it; the **Bell-Ringer** climbs onto its plinth (18 s).
   Guards: four Occultores at once, two Seepings at 10 s, a Weaver at 20 s, and (with the Cult of Azazel installed) one of its own **Gehinnom Guards** at 30 s.
2. **The rite** (`riteSeconds`, 120). The crimson bar fills **only while the Bell-Ringer tolls** (every other second, deeper as it nears the end), and each praying Believer
   quickens it by a tenth (six: about 75 s); their prayer is drawn to the bell in gold. Breaking a seal (it takes the seal's eye block; the break is cancelled and handled) sets the
   rite back a fifth, costs the breaker 6 magic damage, and the cult answers with two Occultores at the seal. **Break all four, or fell the Bell-Ringer, before it completes and the
   Calling is broken** (the cult withdraws, the land is given back, 250 XP to those near). The Believers ward the Bell-Ringer (12% less of every blow each, never under 28%), so
   the quiet way in is to kill the congregation first. At 60% a **Gilded Occultore** climbs out.
3. **Called.** The pillar opens and the Hierophant steps out (column of flame, bells, wither-spawn sound). **While any seal stands it takes 12% of every blow** (`Calling.WARD`). Break all
   four and it is **open for 14 s** (x1.35); then the seals are raised again one by one (160 ticks apart) and the ward returns, and the fight repeats until it dies. It cannot leave
   the altar's ground (it is brought back in smoke past the edge). Guards climb out of the frontier every 20 s, up to `callingGuards` (14, the Believers and the Bell-Ringer not
   counted); every fourth batch brings a Gilded Occultore if none stands, every third a Gehinnom Guard (two at most). **Each living Believer mends the Hierophant 0.1% a second**
   (drawn in gold). The Bell-Ringer steps down and fights; fallen, it climbs back onto its plinth a minute later.
4. **The ground widens** from 12 blocks to `callingRadius` (52) over `callingGrowSeconds` (600), only while a player is within 96. About 110 natural-ground columns a second become
   gilded blackstone, blackstone, crimson nylium, netherrack, magma, red bricks, honey, with webs and columns standing up out of it. A peace of ash, spores and bells for anyone inside.
5. **Its fall** (`LivingDeathEvent`) ends it: the guards fall, 1500 XP to those near, and the land is restored (last block first, 500 a second, only where loaded; an altar with
   unloaded blocks waits for someone to come back). Every block ever changed is recorded in a palette in the saved data.

Rolls: each in-game dawn (first half minute of the day), once Helvar is gone, `callingChance` (0.35), at most `callingMax` (2) altars, 70-120 blocks from a random survival player on
open, flat, dry, natural ground that passes `RogueSummon.wild` (not within 48 of the player's bed, never in a base), 200 apart. Never on Peaceful. Not started without the Hierophant's
body (Illage and Spillage) installed.

Config (`openHand`): `handHardness` (x health and damage of the cult's bodies, 1.0), `calling`, `callingChance`, `callingMax`, `riteSeconds`, `callingRadius`, `callingGrowSeconds`,
`callingGuards`.

Dev: `/groid altar start | plant | status | rite | call | seal | grow <r> | end | mob occultore|seeping|weaver|gilded_occultore|believer|bell_ringer`, `/groid age ...`. Film: `./gradlew runClient
-Pautoshot=callingmobs` (the bodies) or `-Pautoshot=calling` (the whole sequence); frames in `run/screenshots/calling_*.png`.

## 6. The cult's bodies (Built)

All carry the persistent tag `GroidHand`, never hurt each other (`HandPeace` also holds the Cult's own Gehinnom Guards and the Hierophant to it: a target or a blow of
the cult's on the cult is refused), target only players (villagers last), are fire-immune and immune to wither/poison, **rise** out of the ground when
called, **die slowly**, and show every working on the ground first. Health and damage follow `handHardness`. Package `openhand/mob` (`OccultMob` base; registered by `HandMobs` into
`HostEntities.ENTITIES`, only with GeckoLib; renderer `openhand/client/HandRenderer`).

| Body | Role | Workings |
|---|---|---|
| **Occultore** (115 hp, 14 armour, 17 dmg, fast; drawn 1.15x, the Guard's gilded disc behind its head) | Gehinnom's soldier | every blow sets its mark alight (4 s); **blinks** behind its quarry every ~7.5 s (crimson smoke stands there half a second first); **lunge** at 4-11 blocks: a gold line through its quarry for 14 ticks, then it runs it (1.2x, alight) |
| **Seeping** (95 hp; 1.1x) | the cult's archer, ink-born | holds 9-18 blocks off; **ink spit** at where you are going (ring closes for 22 ticks, then 1.4x damage, blindness, slowness); every third spit a **volley** of three rings in a line that burst one after another, away from it; caught within 5 it **sinks** and rises 10-14 blocks off (the pool shows first; every 10 s) |
| **Weaver** (210 hp, 5 wide; 1.1x, the disc on its crown) | support | **weave**: rings under up to three players, a second later they root and wither; **mend**: heals the cult's own 10% every ~5 s; **thread**: a gold thread to the strongest of the cult within 14 (the Gilded first), which takes half of every blow while it holds and the Weaver lives; so it is the one to kill first |
| **Gilded Occultore** (360 hp, 20 armour, 24 dmg, no knockback; 1.4x, gold) | the rite's elite | everything an Occultore does, and the **Gilded Cleave**: a gold fan (6.5 blocks, 124°) is drawn before it for 18 ticks, then 1.8x and thrown up and back. One at 60% of the rite, one in every fourth frontier batch, never two |
| **Believer** (40 hp; the Cult's Believer, praying) | the congregation | does nothing but pray (never moves, never fights): quickens the rite, wards the Bell-Ringer, mends the Hierophant |
| **Bell-Ringer** (420 hp, 16 armour, 20 dmg, no knockback; the Cult's Bellemoth, 0.85x, over four blocks tall) | keeper of the rite | the rite goes on only while it tolls; its fall before the rite is done breaks the Calling; warded by the Believers. Called: fights, and every 8 s **tolls for the cult** (a gold ring of 12 drawn while its hammers rise; on the blow the cult within 16 gets Strength and Speed for 6 s, players inside are struck (0.4x), slowed and thrown out) |
| **The Hierophant** (2600 hp, 14 armour, no blow takes more than 5% of its health) | the high priest, `compat/illage` | the Spiritcaller's own AI and attacks (laser, imps, hands, stolen souls) plus: **the Open Hand** (arms rise, a ring closes, a gilded hand comes down: damage, thrown up, alight); **the Gate** (rifts open about the players, Occultores climb out); **Crimson Rain** (three waves of marked columns of red fire); **the Closing Hand** (everything within 18 is dragged in, then a blast) |

The Hierophant is **Illage and Spillage's Spiritcaller** (class `SpiritcallerEntity`, subclassed; `compat/illage`, optional at runtime, `ordering AFTER` in `mods.toml`). It needs no
illagers nearby, never leaves on its own, plays no boss music, and `/kill` and the void bypass its ward. Its own spirit wings and its body model are not drawn: **it wears the Cult of
Azazel's body**.

**Art, all from the Cult of Azazel mod (MIT) and the Occult mod (MIT), built by `tools/gen_hand_assets.py`, never hand-edited; credits in `NOTICE-occult.txt`:**
- Hierophant: the Cult's **Manipulator** (its priest: cape, scepter, magic rings) with **Azazel's own wings** (all three pairs, three segments each) set on its back, on one texture
  atlas with an emissive glow mask; the wings flap on their own clip taken from Azazel's idle; rendered by `HierophantRenderer` (the Spiritcaller's renderer keeps drawing its beams and
  effects, its body and layers are hidden) at 1.9x.
- Guards: Occult's models, textures **palette-mapped from Cult of Azazel textures** (Occultore from the Gehinnom Guard; Seeping from the Manipulator; Weaver from the Manipulator and
  the Guard) with Occult's red eyes kept and lit, and the lightest tenth softly **gilded** from the Gilded Golem's golds. The Occultore and the Weaver wear the Gehinnom Guard's
  **sun-disc** (its own cube at its own scale, gilded, on one atlas with the body's texture).
- Gilded Occultore: the Occultore's model and clips, coloured from the Guard's darks and the Gilded Golem's golds (Occult's reds deepened to crimson).
- Believer and Bell-Ringer: the Cult's Believer (its praying skin and glow) and Bellemoth, their own clips renamed, plus generated **rise** clips (climbing out of the ground) and
  the Bell-Ringer's **toll** (the yoke lifts both hammers and brings them down on the bell). `tools/bb_hand.py` renders any of these bodies in Blockbench for review.
- Illage and Spillage (All Rights Reserved) is never copied: only subclassed.

## 6b. Built in `claude/open-hand-2` and `-3` (2026-10-17); lost in merge `aa83649`, restored 0.92.5 (2026-10-21)

- **No particles.** Every telegraph of the cult (`HandFx.ring/fill/line/fan/column`) is geometry now: `HandCast` (packet 35), drawn by `client/HandVfx`
  (engraved sigils, warning lines, crimson beams, fans, columns of light; batched, culled, at most 96 live; a shape redrawn in place refreshes instead of
  stacking). The altar's own effects, the Occultore's blink and lunge, the Seeping's and Weaver's ink are geometry too. The cult's bodies have no ambient
  flames or death dust (their clips are their look). Kept: block debris when a body rises out of the ground, falling ash inside an altar's ground (weather).
- **The altar's statues.** The eye blocks are gone. Azazel's statue (the Cult of Azazel's own, `calling/AltarStatue`, scenery: no AI, cannot be hurt or
  pushed; `tools/gen_statue_assets.py`) stands over the dais, 1.7x, and goes when the pillar opens; small ones (0.55x) face out from the eight columns. They
  are recorded with the altar and removed with it (a statue in an unloaded chunk when the altar ends stays until someone removes it).
- **Caravans** (`caravan/Caravan`, saved `groid_caravans`, Cult of Azazel only): at dawn after Helvar is gone (`caravanChance` 0.3, one at a time) a portal
  (a sigil and a column of light) opens 60-80 blocks from a player; a Preacher, three Believers, three prisoners (two villagers, a piglin) and three escorts
  (a Gilded Golem, two Gehinnom Guards) step out and walk along a road past the player to a second portal, the bell tolling. **Kill
  the Preacher** and it is broken: escorts fight, prisoners become plain villagers and piglins, 400 XP. Left alone, it leaves through the far portal (or
  after 12 minutes). Dev: `/groid caravan start|status|end` (status gives how far the walkers are from their places).
  - **The march (0.92.5)** is one body: the cart (our own model; Trotting Wagons' Royal Wagon if that mod is installed) rolls at 2.2 blocks a second and
    never waits; everyone not fighting walks its place about it in step, on its own legs and clips (each tick its velocity is the cart's pace plus a tenth
    of the way to its place, at most a brisk walk, a jog when coming out of the portal or back from a fight; it faces where it walks and steps up what is in
    its way). No paths, no stopping and starting, no blinking back to the line (only one 32 blocks off is put back). Measured: within 0.03 blocks of their
    places on the march. The prisoners walk 4 to 6 blocks behind the cart's middle, inside the chain's slack (a leash pulls past 6 and snaps past 10). The
    wheels roll forward (`tools/gen_chariot_assets.py`: +360 on X). Film: `-Pautoshot=caravanwalk` (`age_walk_*`, a frame every 3 ticks).
- **Dawn bells** (`AgeSigns`): three slow tolls at each dawn for every Overworld player, loud within 160 blocks of an altar or a Preacher.
- **Lone Pilgrims** (`AgeSigns`, Cult of Azazel only): a Believer now and then (`pilgrimChance` 0.04 a minute, two at most) sets out 30-40 blocks from a
  player for the nearest altar within 400 blocks, and is gone into it on arrival. Dev: `/groid pilgrim`.
- **The wheel in the Nether sky** (`compat/azazel/SkyWheel`, packet 36, client `SkyWheelRenderer`): a red wheel with twelve spokes turns in the sky toward
  the nearest Mansion (searched within 800 blocks, at most once a minute a player), its gilded hub showing that player's Apex count; gone once the Chariot
  falls. Dev: `/groid azazel wheel <n>`.
- Config (`openHand`): `caravans`, `caravanChance`, `dawnBells`, `pilgrims`, `pilgrimChance`, `skyWheel`. Film: `./gradlew runClient -Pautoshot=ageopen` (altar and statues, a Pilgrim, a caravan marching and broken, the dawn bells logged, the sky wheel).

## 7. Not built

- The rest of the Helvar shutdowns: built and gated on `OpenHand.helvarGone` are the hosts (camps fall, land healed), the Fetching, the Eye, Heralds, rogue
  summons, Soul Riders, Claims, the clones' hunt and `SanctumWatcher`. **Not gated yet:** `Bearers` (still 0.04, wants about 0.025), `Brand` (brands are not
  lifted), `Dawn`, `Elite`, `Tithe`. The freed-ledger payoff (strike-outs, clones sinking) is not built: clones only stop hunting. See section 9.
- The Wisp's past tense, new age lines, and the thank-you scene.
- The server-wide Apex ledger, the Mansion changes and the telling (section 3).
- Recoloured candles, Underzealot unrest, the cult waking its existing places (Believer Houses, Head Altars, Pipes).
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

## 9. Next: the Age made a fight (Proposal, 2026-10-21; needs the owner's yes)

Chosen by the owner so far: the caravan as a real fight (hostages, a warded Preacher, an alarm), the altar's ladder of bosses, the Heir in the Sanctums, the
freed-ledger payoff, and more of the cult's pressure. Bodies may come from the Cult of Azazel and **Metus Oblita** (both in the pack); new mobs follow the
pack rule: an existing mob plus gear, soft textures sampled from its own, renders approved before anything is built.

### 9.0 The players this is for

Players deal about **100,000 damage a blow, wear about 2,000 armour and move very fast**. Health alone cannot make anything last, so every body in this
section is built the way the Apex bosses are:
- **Per-blow and per-second caps** (`core/caps/DamageCaps`, `CapBosses`): no blow takes more than a set share of its health (Preacher 2%, minibosses
  0.5-1%), and no second more than a set amount, so 100k and 1k feel the same and the fight is decided by what you do, not your gear.
- **Damage that ignores armour**: the cult's workings strike with a damage type in `minecraft:bypasses_armor` (as `groidcinematics:titan_beam` does), so
  2,000 armour does not make players untouchable. Protection enchantments still count.
- **Answers to speed**: roots and slows that hold (the Weaver's weave, the Bell-Ringer's toll), pulls, and telegraphed areas wide enough that outrunning
  them is a choice, not a given.
- Numbers below are starting points to tune in game, as everything here has been.

### 9.1 The caravan as a fight

Today a caravan dies in two seconds. It becomes a short puzzle under pressure:
- **Hostages.** While a prisoner is chained, every blow that lands on the Preacher has one executed in front of you (a column of gold, a scream, the chain
  dropping empty). Each prisoner's chain runs to a **chain post** on the wagon's tail; strike a post (it takes a few blows, capped like a body) to free that
  prisoner, who runs for the nearest village. Killing everything still ends it, but frees nobody.
- **The warded Preacher.** Each walking Believer takes 15% off every blow on the Preacher (never below 25% getting through), as at the altar. The quiet way in
  is the congregation first.
- **The alarm.** The first blow on any member rings the bell: the far portal opens wide and sends a wave (Occultores, a Seeping, then a Gilded Occultore)
  every 20 seconds until the Preacher falls. Long fights get worse.
- **The reward** scales with prisoners freed alive (none: 400 XP; all four: 1,500 XP and the wagon's offering, a cult relic or a gem).
- The portal itself could be **Metus Oblita's Shroud of Intrusion Portal** (its own model) instead of our sigil and column: to check how it behaves first.

### 9.2 The altar's ladder (built, 0.93.0)

The rite's strength when it completes (one point a standing seal, one a praying Believer; ten at most) chooses what comes (`Calling.Rung`, saved on the site).
Breaking seals and killing the congregation is how players choose the fight they want; the altar's experience climbs with it.

| Strength | Called | Body | Altar pays |
|---|---|---|---|
| 0-3 | **The Hierophant** | Illage and Spillage's Spiritcaller in the Manipulator's body with Azazel's wings (without Illage: the Called Thing) | 1,500 XP |
| 4-6 (`ladderCalledThing`) | **The Called Thing** | Metus Oblita's **Flayer** in dark crimson and gold, Azazel's armour wings, the Gehinnom Guard's ring as a halo | 2,200 XP |
| 7-9 (`ladderLord`) | **The Lord of Gehinnom** | RealmRPG's **Demon Lord** blackened, crimson and gold, its own wings stripped, the same wings and halo | 3,000 XP |
| 10 (`paimonStrength`) | **An Echo of Paimon** | the True Paimon's Echo, and it feeds his ash (without Paimon: the Lord) | 4,000 XP |

Bodies are built by `tools/gen_ladder_bodies.py` from the pack's jars (the owner has permission for the Metus Oblita and RealmRPG art; the mod is private);
the Flayer and Demon Lord were picked from about a dozen composites (Incarnation, Servus Colossus, Curatrix, Gorespawn Knight, warlock, demon variants).
Our clips on their rigs (Blockbench-checked): the Called Thing's rise, lunge, rake, leap, howl, burrow; the Lord's rise, death, cast, slam, sweep, charge,
roar, leap, grab, stomp.

Both are `openhand/mob/LadderBoss`: the altar's ward and ground as the Hierophant, capped in `CapBosses` (Called Thing 70 a blow / 140 a second on 3,200
health; the Lord 80 / 160 on 4,400; both x `handHardness`), their workings strike with `groidcinematics:cult_working` (in `minecraft:bypasses_armor`), their own
bar, no experience of their own (the altar pays). They fight Paimon's way at a miniboss's scale and faster: one working at a time, chosen among those ready
(each with its own cooldown), a breath of under a second and a half between; every working shown on the ground first (gold where it will land, crimson as
it lands). At half life each **awakens** (untouchable while it does): 30% quicker, wind-ups a quarter shorter, breaths halved, cooldowns 30% shorter, and
workings of its own only then. The owner asked (2026-10-21) for many moves, Paimon-like but not his, very fast and hard to beat.

- **The Called Thing** (quick, long-armed; Paimon's cleaves, rush, blinks and horizon at its size): bash; **the Flaying** (three re-aimed cuts, the third
  throws); **the Rake** (two crossed fans in under a second); **the Red Rush** (a gold line through you, it runs it, twice / three times awake);
  **Severing Steps** (gone and at your side with a fan, three / four times); **Dragged Through** (it sinks and comes up in the ring where you are going);
  **the Hook** (hauls in whoever keeps away); **the Spin** (two turns, drawn in between); **the Horizon Cut** (a half-circle at the ground: jump it);
  **the Snatch** (whoever hangs over it is struck back down). Awake (**the Unbinding**): **Phantom Rakes** (four lines of ash cross where you stand, its cuts
  run them one after another) and **the Pounce** (a ring follows you, stops, it comes up through it; twice).
- **The Lord of Gehinnom** (heavy and still quick; Paimon's halo barrage, comet, kneel, grasp and starfall at his size): a blow that throws; **the Brand**
  (rings open where you are going one after another, each a column that holds); **the Fall** (he leaps, a ring follows you and stops, he lands in it);
  **the Muster** (a Gehinnom Guard and soldiers); **the Backhand** (a wide fan, thrown far); **the Charge** (a line, he tramples it, twice / three times);
  **the Splitter** (three lines of fire walk out to you); **the Stomp**; **Crown Breaker** (anti-air). Awake (**Gehinnom Opens**): **Kneel** (a ring closes
  about him: crouch and you are only slowed, stand and you are struck down; no words, the ring and a bell), **the Grasp** (dragged in, then a ring bursts:
  run out), **Starfall** (three columns fall where you stand, he comes down with the third), **Chains of Gehinnom**.

Dev: `/groid altar rung hierophant|called_thing|lord|echo` (the next rite calls it whatever its strength), `/groid altar mob called_thing|lord_of_gehinnom`,
`/groid altar move <working>` (the nearest one uses it next; `unbinding` / `opens` awaken it), autoshot `ladder` (every working, three frames each).

### 9.3 The Heir in the Sanctums

Canon: the Corpse Warlock is Helvar's apprentice, blending his craft with Azazel's (bible 6.2, III.6.4); the Sanctums are Helvar's candle factories, still
running, and relighting a candle draws waves (6.4).
- After Helvar, the Heir claims his Sanctums one at a time: their candles turn **crimson with a gold core** (Azazel's fire, kept apart from Ignis's red;
  section 8 Q2).
- A claimed Sanctum's waves are **mixed**: Helvar's undead and the cult's bodies together, under the Heir's banner.
- At the third candle relit, **the Heir** himself comes (the Corpse Warlock's body, crowned in the cult's gold). Felled, that Sanctum's candles go **cold for
  good** (canon: candles go cold when Ignis dies; this is the same image, earned per Sanctum).
- Built on `SanctumWatcher` (gated off after Helvar today) and the candle waves already in the pack.

### 9.4 The freed ledger (decided in section 2, not built)

- At the first dawn after the Entered, every player sees their page of the ledger **struck through** (the dawn-ledger effect, `LedgerDawnFx`, played once
  as a strike-out).
- **Brands lift** (`Brand#died` for every holder), **walking clones sink** as souls and drop nothing, **bearers rarer** (`helvarBannerChance` 0.025), and
  `Dawn`, `Elite` and `Tithe` gated off.
- **The release**: at old camp sites, kneeling Kept rise and let their souls go at dawn (the Entered's dawn vision, bible II.5.1, played in the world),
  drawn as geometry, not particles.

### 9.5 More of the cult (new ideas to pick from)

- **Tithe Collectors.** *"Every gem you carry is a piece of me."* A Gilded procession seeks out a player carrying many gems and demands a tithe; pay and
  they leave (and the Wisp notices), refuse and they fight. Temptation, not pursuit.
- **The Gilding** (stage 2, after the Chariot). For one in-game day after the Chariot falls, and on some dawns after, the sun is gilded: the cult is
  strongest, Callings come more often, and gems drop more. The age's peak, made visible.
- **Relic hunts.** The cult's seekers dig at Builder ruins for the Harbinger's tablets (bible III.6.1, "We will come back for it"); reach the ruin first, or
  take the tablet from them.
- **Metus Oblita's rites.** Its ritual markers and pedestals as the cult's smaller shrines in the wild; a Demontouched as the cult's convert; the Curatrix
  tending them. Bodies and blocks are its own.

### 9.6 Order proposed

1. The players' scale (9.0) applied to what exists: caps and armour-ignoring damage on the cult's bodies, the Preacher and the Hierophant.
2. The caravan fight (9.1).
3. The altar ladder (9.2): built.
4. The freed ledger (9.4).
5. The Heir (9.3).
6. Whatever the owner picks from 9.5.

## 10. The cult's HolyHell bodies, the veil and the altar's land (built, 0.135.0)

Needs **HolyHell** (`compat/holyhell`, optional, `ordering AFTER`); config `openHand.holyCult` (on) and `cultRaidMinutes` (8). HolyHell is All Rights Reserved, so
nothing of its art is copied: the bodies are its own entity classes subclassed, drawn by its own renderers and models, on skins recoloured at run time from the
textures HolyHell itself loads (`client/CultSkins`: its gold kept and a touch richer, ivory warmed to gold, shadows and marks crimson; the Seraph's body crimson).
The owner picked the look (gold with a little red, not washed-out crimson) on 2026-10-29.

| Body | HolyHell's | Health / armour / damage | Role and workings |
|---|---|---|---|
| **Seraph** (2x, crimson body, gold wings) | Angel | 1400 / 20 / 34, capped 40 a blow, 80 a second | The cult's eye over a village near an altar (or the altar). **Gaze**: a gold thread finds you for 1.5 s, then a beam follows you (slower than you run, not by much) for 2.5 s and burns through armour; stone stops it. **Judgement**: sigils where you are going, then columns. **Feathers**: a ring of blades falls round you. **Its eye is shut** except while it gazes and 1.5 s after: shut, it takes a fifth (blows and caps). At half life it **tears open** (four Offerings, faster beam, five columns). |
| **Zealot** (1.3x) | Heretic | 260 / 14 / 18, capped 40 / 80 | Packs of three. Its bite stuns (HolyHell's). **Pounce** (gold line, leap). With no player to hunt it **takes a beast** (animal or villager, not tamed or named) on its back: near its altar it carries it to the dais, far off it runs from you and sinks with it after 11 s. Either way the altar has a **sacrifice**. Kill it first and the beast goes free. |
| **Offering** | Kamikaze | 60 / 4 / 22 | Swarm of six over the altar's land. Picks whoever is in the air first; a gold line to them, then a dive and a burst (3.5 blocks, through armour, no blocks broken). Killed, it bursts anyway. |
| **Veilkeeper** (1.5x) | Cherub | 600 / 20 / 22, capped 30 / 60 | One of four holding the veil, over a post 21 blocks out between the gates. **Kept**: untouchable while its Penitent lives (a thread between them). **Hymn**: rings under up to three players within 12, a burst that throws. Never calls HolyHell's waves. |
| **Penitent** (1.12x) | Revenant | 900 / 22 / 28, capped 45 / 90 | Kneels under a Veilkeeper (HolyHell's catatonic kneel: untouchable) until a player is within 14, then rises with its cross-blade; kneels again when no one is near. **Censure** (gold fan, cut, thrown back), **the Chain** (gold line, hauled in). Also leads raids. |

**The veil** (`Veil`, saved `groid_veil`). A dome of crimson light ribbed in gold (`HandCast.DOME`), radius 16 over the court, raised 25 s into the Gathering with four
Veilkeepers and their Penitents. A player who walks in is thrown out (set down outside if deep in) and burned through armour (12% of max health, twice a second); shots
into it fall apart; nothing inside can be struck from outside. It stands while one Veilkeeper lives. While it stands the rite runs at 30%. **Fed by the land**: every
body of the cult out on the altar's land mends the Veilkeepers 0.5% a second each (eight at most), and a fallen post is raised again 45 s later while any of them
lives. **Again at the end**: when what the altar called drops below half, the Veilkeepers return at every post and the veil shells it alone; it takes a tenth (blows and
caps) until they fall.

**The land** (`Region`), from the rite on, while a player is within 200 of the altar: Zealot packs 55-75 blocks out (two, three at night), six Offerings, a Seraph over the
village nearest the altar (within 160) or the altar. **Raids** every `cultRaidMinutes`: a Penitent, three Zealots and three Offerings set out from 40 blocks off the
player base nearest the altar (`WispBases`, within 400; else the nearest online player's bed), only while someone is within 96 of it; they take the base's animals.
The Penitent falls and the rest sink one a second; after six minutes they sink anyway.

**Sacrifices** (`Calling.sacrifice`, counted per altar, saved): during the rite each quickens it by a twentieth; what the altar calls gets +6% health and damage per
sacrifice (60% at most) when it steps out, and each sacrifice after that adds as much and mends it by as much.

Everything of an altar's goes when it ends (`Veil.ended`); a body left in an unloaded chunk sinks when it next ticks (`Cult.orphaned`).

Dev: `/groid altar cult seraph|zealot|offering|veilkeeper|penitent`, `/groid altar veil`, `/groid altar raid`, `/groid altar sacrifice`. Film: `./gradlew runClient
-Pautoshot=holycult` (frames `run/screenshots/holycult_*.png`).

### 10.1 Fixed with it (audit of 2026-10-29)

- An altar whose boss was merely **not loaded** ended as won (land restored, XP paid) and left the boss roaming with no ward. It now ends only when the boss's last chunk
  has its entities loaded and it is still missing (a real death ends it in `died()`), and that counts as broken.
- After the seals' open window **only one seal was raised again**; all four come back now, 8 s apart.
- **Wards cut the blow, not the caps**, so seals, the Believers and a Weaver's thread did nothing against 100,000 a blow. `DamageCaps.scale` now shrinks the caps by the
  altar's ward (seals, veil shell, 1.35x when open) and by the body's own (`DamageCaps.Scaled`: thread, Believers, the Seraph's shut eye), and follows `handHardness`.
- **Uncapped**: the Hierophant (only its own 5% a blow), an Echo of Paimon (700 health: one blow), the Bell-Ringer and the Gilded Occultore. All are in `CapBosses` now.
- **Telegraphs never drew** for the Occultore's lunge, the Gilded Cleave, the Seeping's spit and the Weaver's weave (held by `busyUntil` past their landing): `OccultMob.winding`.
- Those workings and the Hierophant's struck with **plain damage** (stopped by 2,000 armour): all use `cult_working` now.
- A Weaver's mend could out-heal the ladder's caps: it never mends a ladder boss now.
- A Bell-Ringer loaded after a new one was raised doubled up; bodies of an ended altar stayed in unloaded chunks: both are removed as they load (`Calling.joined`).
- A ladder boss saved mid-leap reloaded floating; a boss whose only fitting working was its last never used it again.
- **No words for mechanics** (owner, 2026-10-29: gameplay speaks for itself): "Kneel." (the Lord), the Mansion's "The way is sealed. N apex bosses…", "The walls hold…",
  "The veil turns you aside…", Paimon's door/ash/reborn messages, and the altar bar's "THE SEALS HOLD"/"THE ALTAR IS OPEN" are gone (sounds and the bar's colour remain).
  Helvar-era hints are kept.
- Not done: caravans still leak escorts left in unloaded chunks when they end.
