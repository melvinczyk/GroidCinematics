# After Azazel: the Memory Realm and the new tiers

Proposal, partly built. The whole post-Azazel design in one place: what the pack already has, the new tiers and how they fit, how players earn them (the Memory Realm and its main events),
and what is still open. Rewritten 2026-11-01 from the owner's corrections. Canon is `lore/GROID_LORE_BIBLE.md`; anything marked **(lore?)** is invented here and needs the owner's yes.
Companions: `docs/AGE_OF_THE_OPEN_HAND.md` (built before and at Azazel's fall), `docs/proposals/OPEN_HAND_ARC.md` (the world event; its Underroot is cut), `docs/APOTHEOSIS_UPDATE.md` (what the new jars contain).

**How we work (owner).** Theory and mechanics first; the owner controls the whole pack and its datapacks, so technical limits are settled later and live only in section 12.
**Names:** Artifact, Heirloom, Esoteric, Fabled, never the mods' item names.

## 0. Current focus (owner, 2026-11-01)

**One thing first: the single boss fight.** No gimmicks, no per-boss "rules", no Time Loop: just a boss fight, made to work perfectly, then we talk more about boss fights and build on it.
The Spire, Gauntlet, Crossing and the other events below are **on hold** (their answers are kept so nothing is lost). The first boss added to the mod is the **Devourer of Gods** (the `dog` mod by Yuruni,
a Terraria Calamity recreation: a space worm with a two-phase fight). Its licence reserves porting and reuse of its code and assets to the author, so the port waits on his written permission (section 13).

## 1. The goal

After the True Azazel falls, players who do 100k+ a hit, wear 2,000 armour and move at extreme speed need something that is not about numbers: **mechanics, constraints, information and risk**.
The Memory Realm gives that, and it is where the three new rungs of the gear ladder are earned. Fabled, a beyond-the-ladder material, comes from the hardest bosses.

Rules: never gate on HP or level; take their numbers away rather than nerf them (a run decides your body); one tier teaches one skill; the new content is the only route to the new tiers; no clock a player
cannot beat by skill.

## 2. What the pack already has

**The Common to Ancient pipeline is complete.** It lives in the pack's own datapacks (`global_packs/required_data`: `Apotheosis.zip`, `Ancient Reforging.zip`, `Ancient Forgemastery.zip`, `Groid Loot Tweaks.zip`,
`Boss Base Armor.zip`, `Brutal Bosses.zip`, `Auto Leveling.zip`, `Groid Tags.zip`), the `ancientreforging` mod, `config/apotheosis`, and Groid World.

| Rung | Weight | Rules (stats / abilities / sockets) | Reforge: material / dust / levels |
|---|---|---|---|
| Common | 400 | 1 / 0 / 0 | 2 / 2 / 2 |
| Uncommon | 320 | 2 / 0 / 0 (+durability) | 4 / 4 / 5 |
| Rare | 150 | 3 / 1 / 1 | 5 / 8 / 20 |
| Epic | 90 | 4 / 2 / 2 | 8 / 12 / 75 |
| Mythic | 20 | 5 / 3 / 3 | 10 / 16 / 125 |
| **Ancient** | 1 | 6 / 4 / 5 (sockets 100, 85, 65, 45, 25%) | **3 / 10 / 125** |

- **Materials:** every rarity has a material. Salvaging gear returns its own material (Epic 2-5, Mythic 2-5, Ancient 1-3); salvaging gems returns gem dust.
  **Mythic material (the Godforged Pearl)** is abundant: 5 from 8 Epic material round a netherite block, and a haderite ingot with one pearl makes 64.
  **Ancient material is gated by Enderite:** 3 from 8 Mythic material round an Enderite block. Three End bosses are pinned to Ancient (enderman, evoker, shulker), with End loot entries.
- **Tables:** a Reforging Table (Mythic ceiling) and the Ancient Reforging Table (Ancient ceiling; built from an Ancient material, 2 Mythic material, a Reforging Table and end stone bricks).
- **Where gear and gems come from, by dimension:** gear rarity by dimension is Overworld Common to Rare, Nether Epic to Mythic, End Mythic to Ancient, Twilight Uncommon to Rare, Aether Rare to Epic. Gems: Overworld
  Common to Rare, Nether Rare to Epic, End Mythic. A mob drops a gem 5% of the time (bosses +33%). Chests carry affixed items and gems by table (Nether structures 65-100%, vanilla chests 15-25%).
- **Boss gear:** every boss armour set is smithed from a netherite piece, the boss's upgrade template (always dropped) and a **Godforged Pearl** (Mythic material).
- **Bosses:** `a_boss_roster.js` tiers 79 bosses (tier 1: 13, 2: 11, 3: 20, 4: 21, **5 Mythic: 13**) and 69 minibosses; Brutal Bosses (60 boss files), Boss Base Armor, Auto Leveling (level by distance:
  about level 712 at 30,000 blocks), `boss_damage_caps.js` (a hit on a boss is capped, so only mechanics matter), Infernal Mobs, Majrusz's Difficulty.
- **Mods the design can use** (210 jars): Cataclysm, Alex's Caves and Mobs, Twilight Forest, the Aether family, Aquamirae, Legendary Monsters, EEEAB's Mobs, Mutant Monsters and Mutant More, Illager Invasion,
  Illage & Spillage, Arkane Domains, FD Bosses, Block Factory's Bosses, Realm RPG (dragons, imps, demons, creep and crop), Skarrier Mobs, The Graveyard, Metus Oblita, Hadean Breathe, Roaring, Cult of Azazel;
  Better Combat, Passive Skill Tree, Summoner Scrolls, Legionary, Torch Bow, Simply Bows and Swords, Relics, MAR Relics, More Relics, Artifacts, Supplementaries, Carry On, Bountiful, Starcatcher, Aquaculture.

## 3. The new tiers

**Artifact, Heirloom, Esoteric are three more rungs, each an upgrade over the last**, exactly the shape of the ladder below them: a material, a reforging step, gear that drops.
They are reforged at the **Esoteric Reforging Table** (`esotericreforging` mod, which we will have in the pack and may modify freely): "Uses Gem Dust and Rarity Materials to reroll affixes".
Its recipes: Artifact 3 material / 12 sigils / 150 levels; Heirloom 3 / 15 / 175; Esoteric 3 / 18 / 200. With Ancient's 125 the level cost steps 125, 150, 175, 200.

**Fabled is not a rung.** It is a "beyond tiers" material: overpowered and ascended, whose point is a **new mechanic on the weapon** (Fallen's set mechanics: Trickster's shadow clones, Colossus' bastion orbs,
Deadeye's focus). Its affixes are somewhat better than Esoteric's, not hugely. It comes **only from Mythic bosses, nowhere else in the world**.
**Decided (2026-11-01):** Fabled can be carried by **weapons, shields and armour**; the mechanics are **Fallen's three sets** (Trickster, Colossus, Deadeye); it is applied **at the Fabled Reforging Table**, which already has its
own affix and socket logic and applies the new mechanics; Fabled affixes sit slightly above Esoteric; **it drops in full on every Mythic kill** (memory versions pay none); the owner wants the **hardest bosses' counts raised**
above the first pass in section 7.

**Decided (2026-11-01):** each rung adds **more of everything** (stats, abilities, sockets): **sockets grow by one per rung** (Ancient 5, Artifact 6, Heirloom 7, Esoteric 8). We write our own rarity rules so each rung builds on the
last. **Climbing a rung rerolls the item's affixes fully**, like a normal reforge. The reforge currency is the **Sigil of Rebirth**. **Reforge costs come from our own custom curves**, not the mod's numbers above (those are placeholders).
**Salvaging new-tier gear returns the same rung's material.** Artifact, Heirloom and Esoteric gear come **only from memories**. **Boss armour sets climb the new rungs through the same reforging**; new armours may have their own recipes.

What the shipped Apotheotic Additions data says about the rungs (we may rewrite it): Artifact has 4 guaranteed sockets but few rolls, Heirloom is "one very strong affix", Esoteric has 5 stats, 5 abilities and 5
full sockets. As shipped Artifact and Heirloom are *narrower* than Ancient, so **to make each rung a true upgrade we write the rarity rules ourselves** (open question).

## 4. How players get there

| Source | Teaches | Feeds |
|---|---|---|
| **The outer lands** (far from spawn) | find, endure | the **orbs** that open Memories |
| **The Memory Realm** (runs) | mechanics, kit play, hazards | Artifact, Heirloom and Esoteric material (by orb tier) |
| **Mythic bosses** (tier 5) | mastery | **Fabled** material |

**Orbs** (built; changes decided 2026-11-01 marked new): found only far out. **Distances (new): Overworld 25,000 blocks, Nether 15,000, End 10,000** (built today: 25,000 / 4,000 / 8,000). They are **injected into loot tables**
(there are no "sites"). **A veil on the border (new)** marks the far-out region before you enter it, and **waystones are blocked** in the far-out zone and within **1,000 blocks inside it** (new). Apotheosis bosses drop orbs
**only when killed in the far-out region** (new), at **lower rates** than today's Mythic 3%, Ancient 10%, Artifact and above 25% (new numbers open). Overworld orbs are Artifact orbs, Nether Heirloom, End Esoteric; **Unquiet
orbs are 5%** (was 10%). Orbs **stack to 16**. An orb is a mystery: nothing tells the player what it will do, and nothing hints where more are. Far out in the Nether and End is deadly to an under-geared player, so
players grow in order. An orb is spent on use; a crash or disconnect refunds it.

## 5. The Memory Realm

**Fiction:** Azazel's mind broke and his knowledge scattered across every player's mind (bible §6.3). The body waits in stasis while the mind runs a memory.

### 5.1 Decisions

- Solo only, one run per player. Failure pays nothing and loses nothing (gear, curios, backpacks stay). The journaled inventory swap exists.
- **The Realm opens when Azazel's Chariot (the Divine Chariot) falls** (ledger flag `chariot_dead`, stage 2, the Gilding; the code's lock currently reads the True Azazel's flag and must change to the Chariot's). Nothing else in the world changes: no new terrain, no Underroot, no surface event.
- No tutorial memory (the first orb is the tutorial). No spectating system (`/view` already lets anyone look).
- Each run tier drops **its own material directly** (Overworld runs Artifact, Nether runs Heirloom, End runs Esoteric).
- Sockets start Common; only a Sigil of Elevation raises them. Sigils of Enhancement stay craftable (expensive) and some challenges drop them.
- Memory kills are non-canon: no ledger, trophy, record or first blood (`groid.memory`). **About 100 memory bosses**: reuse many existing bosses and give them more mechanics, plus new mobs and bosses the owner will add soon (the Devourer of Gods is the first).
- **Classes:** all seven (Warrior, Ranger, Summoner, Duelist, Berserker, Engineer, Pyromancer) are wanted, and an **Arsenal** idea: a room where the player takes any gear to build their own kit, with the arsenal switched each run.
- **The Passive Skill Tree applies inside memories.** **Per-event time limits:** a boss fight 10-15 minutes, a Labyrinth about 10 (not one 20-minute limit). **Meta progression:** class unlocks and a boon pool, and the owner wants other
  ideas (open). **Boons:** 3 per draft. **Curses:** as bargains. **Run currency:** Fragments. **Heat:** tiered and free-form. **Capped body:** the boss damage caps.
- Four main events (5.4), **now on hold** (section 0). The 36-idea catalogue (5.5) is rooms, legs, mutators and variants inside them. Picked: Merchant's Road, Ascent Tower, Mutation Run, Time Loop, Magnet Run, Sandstorm Crossing,
  Floor Is Lava, Warden's Vault.

### 5.2 Built so far (0.142.0 and 0.143.0)

Code in `com.groid.cinematics.memory`. Orbs (art from Gateways to Eternity's pearls, MIT notice in `docs/ORB_ART_NOTICE.txt`), the dimension `groidcinematics:memory` (void, fixed night, no spawns, one plot per run),
the **Journal** (inventory, curios, attribute modifiers, effects, health, food, XP, position; restored on clear, loss, disconnect and crash; tested with `-Pautoshot=memory`), one boss-room trial from `trials.json`
(stand-ins, Warrior kit) and the **Labyrinth** (a 17x17 maze in darkness, bare, a burning torch, Shy Guy hunters, shifting walls, 26 traps, a goal that opens the exit). A 20-minute limit; `/groid memory leave`.
Gaps: one class, two layouts, stand-in bosses not empowered, rewards are dummy values (the planned table is under `_planned` in `rewards.json`), the Passive Skill Tree and worn backpacks are not in the journal.

### 5.3 The shared frame

- **Body** (the run decides, never the player's stats): **kit** (weak, fixed health, a class kit, no flight or teleport), **bare** (nearly defenceless) or **capped** (own gear, hits capped, speed normalised).
- **Class** on kit runs: one of 4-5 kits, each a different verb; boons build on it; unlocks widen options, not raw power. **Boons and curses:** temporary, drafted from three. **Run currency:** spent in the run only.
- **Mutators:** a seeded modifier per floor, fight or leg. Mob side: Fallen's entity affixes (phase, undying, shadow_step, fear_aura, colossus, overload, soul_drain, apex, executioner...).
- **Damage rule:** enemy blows ignore armour; player hits on bosses are capped (`DamageCaps`), so only mechanics matter. **Seed:** weekly seed for the endless and boss events. **Heat:** optional stackable modifiers.

### 5.4 The four main events (on hold: see section 0)

Answers already given and kept: Spire strata of 10 floors with themes plus more mobs from the owner, mutation every 3 floors, kit only, an exit after each boss; Gauntlet rolled by orb tier with about 30% healing; Crossing one life, 4-6 legs;
the orb hides the event type; no other event wanted. Per-boss "rules" and Time Loop are dropped for now.

**The Spire (endless dungeon)** (Ascent Tower + Merchant's Road + Mutation Run). Strata of 10 floors; each stratum a mob family (Twilight, Aether, Cataclysm, Mutants, Illagers, Graveyard, Alex's Caves) ending in a boss;
strata repeat harder. Between floors choose a door: Fight, Elite, Hazard (Magnet, Crossing, Lava or Vault room), Shop, Rest, Event, Mystery. Every third floor choose one of three **mutations** from the mutant mobs
(creeper blast, enderman blink, snow-golem trail, husk thirst, blaze aura, hoglin charge, wither touch, phantom glide). Mobs gain an affix per stratum. One plot rebuilt per floor; weekly seed and leaderboard.

**The Trial (single boss).** One empowered boss with one **rule**: absorbs your kit's gems; resists your most-used damage type (Grave Construct); weak points only (Luxtructosaurus, Tremorzilla, Cumulonimbus);
Bullet Hell (you cannot attack: Chesed, Geburah, Malkuth); Parry (the knights); Reflection (a boss built from your own snapshot). **Time Loop:** the same 90-second arena repeats with a seeded script; each loop reveals
one more puzzle step; finishing step k in loop k is required; the last loop is the kill.

**The Gauntlet (boss chain).** 3-6 fights on one theme (Twilight Climb: Naga, Lich, Hydra, Ur-Ghast, Snow Queen; Aether; Cataclysm; Mutants; Illagers; Nether; Frost; the Sea; Graveyard), a boon draft and about 30%
healing between, a bigger finale. Variants: Boss Rush (3 bosses, no healing), a Mutation gauntlet, Elemental.

**The Crossing (journey).** One large plot crossed in legs, bare plus a small kit (rope, torches, a grapple, flasks), no map. Legs: **Magnet Run** (polarity-flipping platforms), **Sandstorm Crossing** (sprinting sends
tremors, the worm follows; sneak), **Floor Is Lava**, **Warden's Vault** (sound sensors), plus Frozen Heart, Drowned Depths, Aether Skyfall. Torches, oxygen and warmth are the attrition. A guardian or boss at the end.

### 5.5 Idea catalogue (picked ones bold; the rest are rooms, legs, mutators or variants)

Roguelike: **Merchant's Road**, Relic Draft, Tree of Boons, **Ascent Tower**, **Mutation Run**, Infernal Gauntlet, Seasons of Ruin, **Time Loop**. Skill: Bullet Hell, Parry Ladder, Rhythm Trial, Adaptive, Weak Point,
**Magnet Run**, Gum Rush, Drowned Depths, Worm Chase, **Sandstorm Crossing**, Frozen Heart, **Floor Is Lava**. Stealth and puzzle: Heist, **Warden's Vault**, Echo Trial, Mimic Rooms, Builder Logic, Lesson.
Defence: Wardline, Summoner's Command, Cult Siege, Hive Defence, Haunted Dawn, Farm Night. Chains: Twilight Climb, Aether Skyfall, Dragon's Hoard, Imp Bounty. Also kept: Hunt, Escort, Reflection, Dodge Trial,
Bargain, Blackout, Ghost Race, Last Night. Earlier run types: Trial, Gauntlet, Descent, Labyrinth (built), Pursuit, Bulwark, Duel, Boss Rush.

## 6. The Frontier (the trip out)

The only decided part is the trip itself: orbs far out. Older ideas for making the trip a challenge are not decided: rings of landscape, an Ashlands (lore?), sockets going quiet, Hollow mobs with weak points,
chained packs, a Wandering Colossus, hourly Rifts, Dig sites, a server Pilgrim's Road.

## 7. Materials and rewards

**Decided**
- Fabled: Mythic bosses only, farmable, amount per boss set by the owner. The End's 0.5% Fabled roll is removed. First pass, 13 Mythic bosses: True Azazel 5; The Obliterator 4; Roaring Knight, The Immortal, Evolved Dagonzilla 3 each;
  Netherite Monstrosity, Ancient Remnant, Ender Guardian, Ignis, Maledictus, Scylla, The Harbinger, The Leviathan 2 each (34 for one kill of each; a full set is about 31).
- The Wanderer trade for Artifact material is removed. Ancient already has its pipeline and needs nothing new.
- Heirloom and Esoteric materials are materials for reforging like the rungs below; Artifact and Heirloom gear are reforgeable the same way. Gear climbs a rung by reforging at the Esoteric table.
- Everything is a plain, untied item. No time targets are discussed.
- Earlier run-level drops: tier material from every run (by orb tier); the Trial adds the boss's reagent; Gauntlet bulk material, dust and Rebirth sigils; Spire Enhancement sigils at milestones; Labyrinth Gembound and
  Socketing sigils; Duel the Cascade and Duality augments; Boss Rush augments and Enhancement sigils; Fallen's seven augments are memory-only. Solo rewards stay cosmetic only.
- Eye gems (19, Artifact-tier): the matching memory boss drops the reagent; 16 match bosses we have.

**Open (theory):** how rare each new material is and how many a run pays (the ladder's style: Mythic abundant, Ancient gated); the rarity rules that make each rung a true upgrade; which sigil each event pays;
the reward table for each event; Fabled's repeat rule; which of the shipped sigils and augments we keep.

## 8. What changes in the mods' own data (high level)

Add the Esoteric Reforging mod; remove the Artifact Wanderer trade; remove the End Fabled roll and add the Mythic-boss Fabled drop; write our own Artifact, Heirloom and Esoteric rarity files; add orb and material drops;
give the eye-gem recipes the memory-boss reagent.

## 9. Risks

Inventory swap bugs cost player gear (the journal is built and tested; never push to the production server unattended); tuning needs a playtest with a fast, strong build; repetition (seeded modifiers and a weekly rotation
keep it fresh, budget for rooms not bosses); AFK farming; every (lore?) line waits for the owner.

## 10. Suggested order

Done: journal, orbs, boss room, Labyrinth. Next: classes, boons, run currency; the Trial with rules and Heat; the Gauntlet; the Spire; the Crossing; the real reward table and the rarity files; Fabled drops; outer-land content.

## 11. Open questions

Mechanics: the Spire's body, the Crossing's lives, Time Loop length, more main events. Materials: rarity and amounts, the rarity rules for the rungs, sigils per event, Fabled's repeat rule. The audit page
(`docs/POST_AZAZEL_AUDIT.html`, local only) carries the full question list.

## 12. Implementation notes (later)

Fabled's ordinal clashes with Ancient's in the data; whether reforging keeps sockets and gems into the new rungs; the Esoteric Reforging recipes use a `sigil_cost` field where the pack's Apotheosis (7.3.5) says `dust_cost`;
the Augmenting Table and sigil costs live in Java; Create, Gateways and Iron's Spellbooks are not installed; Auto Leveling at far plots; hazard mods in a void plot (Alex's Caves magnets, Aquamirae water, Ecliptic
weather) are untested; old worlds lose 7.3.5-only items when the jars change.

## 13. The first added boss: the Devourer of Gods (port)

**What it is.** The `dog` mod 1.2.0 by Yuruni (modid `dog`, package `it.yuruni.dog`, Forge 1.20.1, needs GeckoLib 4.8, which Groid World already uses): a recreation of the Devourer of Gods from Terraria's Calamity mod. A god-slaying
space worm with a two-phase fight (a head, body segments and a tail; segment breaking; a laser pattern set; fireballs; rifts and teleports; a devour attack), a cinematic summon ritual (a Cosmic Worm item and a ritual entity),
a bruising sky and a cosmic boss bar, taunts by phase, a death animation and loot (a Draconic Soul Fragment), a music disc and a soundtrack. The soundtrack is by DM DOKURO for the Calamity Mod.

**Licence (read 2026-11-01).** All rights reserved. Use, modding for private use and unmodified modpack redistribution are allowed; **publishing a modified, derivative, ported or translated version, and incorporating its source or
assets into another project, need the author's prior written permission** (section 3). The head, segment, tail and Cosmic Worm models are CC BY 4.0 by SCOURGE NERDS (usable with credit). The music is not covered by any grant
and may not be extracted or used separately. So the port is **blocked on Yuruni's written permission**, and the music on DM DOKURO's. Until permission is on file we do not copy code or assets.

**What "works perfectly" means here (to settle once permission exists).** Spawns and fights as one boss in Groid World's boss systems (tier, roster, ledger, health bar, trophy, loot, the soloed and first-blood rules, damage caps,
Auto Leveling); both phases and every attack work with players in 100k+ hit, 2,000-armour builds; the summon, the death and the loot work; it loads without the standalone `dog` mod; nothing crashes on a server or a dedicated client.

## TODO: the null mobs (ported, not yet built into the world)

The Latcher, the Winged and the Whettled (Saint's Dragons' Draconian Swarm, `added/saintsdragons`) fit the Roaring Knight's style and are meant to be the
**null mobs**: after Azazel is killed, random cracks open in the world and they come through. **None of this is implemented yet.** Today they are only
registered, rendered and able to fight; they appear only by `/groid null summon`.

Still to design and build:
- the cracks (where, how often, what they look like, whether they close), gated on `OpenHand.azazelDead`;
- spawning: which mob, how many per crack, waves, caps per player and per chunk, despawn rules;
- what killing them gives (loot, a material, progress towards a tier), and whether they scale with Heat or distance;
- any lore for them (none written: read lore/GROID_LORE_BIBLE.md first and ask the owner).
