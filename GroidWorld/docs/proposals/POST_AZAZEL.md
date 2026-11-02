# After Azazel: getting Artifact, Heirloom, Esoteric and Fabled

Proposal, not built. Branch `claude/post-azazel-ideas`. Canon is `lore/GROID_LORE_BIBLE.md`; anything marked **(lore?)** is invented here and needs the
owner's yes before it is written down as canon. Companion to `docs/AGE_OF_THE_OPEN_HAND.md`.

## 1. What the research found

**The new tiers (Apotheotic Additions 2.2.2, Fallen Gems & Affixes 2.1.5):**

- Three rarities above Mythic: **Artifact** (ordinal 6, 4 sockets), **Heirloom** (7), **Esoteric** (8, **spawn weight 0**: it never drops by chance, only by a source we define).
  Each has a material item (`artifact_material`, `heirloom_material`, `esoteric_material`). Fallen adds **Fabled** (`fabled_material`).
- Today the materials come from: salvaging Artifact gear (1-2 each), a Wanderer Trader trade (5 Ascended Coins for 1 Artifact material, max 5 trades), Create crushing
  (**Create is not installed**, so dead), and reforging costs (`Artifact`: 2 material + 5 sigils + 150 levels; `Fabled`: 5 material + 10 sigils + 50 levels).
- Their bosses (`bosses/*`, 136 files) drop gear at `min_rarity`/`max_rarity` per dimension, and the 20 "eye" gems (`recipes/crafted_gems/eye_*`: Ignis, Maledictus, Harbinger,
  Leviathan, Remnant, Wither, Dragon...) each need Artifact material + a boss drop + a **Gembound Sigil**.
- Fallen's `universal_boss` table hands Fabled out at **0.5% from End mobs only**. Its 17 `entity_affixes` (phase, undying, shadow_step, fear_aura, colossus, overload,
  soul_drain, apex, executioner...) are ready-made mob modifiers.
- **Gateways is not installed**, so the 5 Apothic gateway arenas are inert. Our own scene engine can do what they would.

**Pack and server facts that shape the design:**

- Auto Leveling adds **0.02375 level per block from spawn** (+0.05 per block below sea level, +0-4 random): 30,000 blocks is about level 712. Level 600 is about 25,300 blocks.
- `boss_damage_caps.js` already clamps a single hit on a boss. That is the key tool: a **cap per hit plus huge HP** means DPS buys nothing, only hit count and mechanics do.
- `player_snapshot.js` stores gear and stats. The Entered system (`helvar/clone/SoulClone`) already turns a snapshot into a hostile clone.
- The Obliterator Hunt (`docs/OBLITERATOR_HUNT.md`), the Wisp, the scene engine, boss fight logs (`boss_fights`, per-player damage, durations) and the PST skill tree (`pst.zip`) all exist.
- Players do 100k+ per hit, move at extreme speed and kill 10k HP mobs in one hit. **Distance and stats are not a cost for them. Only mechanics, constraints, information, risk and other players are.**

## 2. Design rules

1. **Never gate on HP or level.** Gate on something the player has to do, solve, survive or coordinate.
2. **Take their numbers away, don't nerf them.** Inside a trial, damage, speed and health come from the trial, not the gear. A debuff feels like punishment; a different body feels like a different game.
3. **One tier, one skill.** Artifact tests exploring and fighting, Heirloom tests mechanics, Esoteric tests mastery or cooperation, Fabled tests all of it at once.
4. **Always a shortcut-proof sink.** Close the cheap faucets (Wanderer trade, End universal boss Fabled) so the new content is the route.
5. **First clear is guaranteed, repeats are rolled.** Nobody is stuck, and the ladder (Heat) still has a reason to be climbed.
6. **No clock a player cannot beat by skill, and none that waits on other players.**

## 3. The shape: three sources, one ladder

| Source | Teaches | Feeds |
|---|---|---|
| **The Frontier** (beyond 25k blocks) | find, endure, fight smart | Artifact material, Remembrance Stones |
| **Memories** (the mind trials) | mechanics, kit play, co-op | Heirloom material, Gembound Sigils, Insights |
| **The Convergence** (the capstone) | mastery | Esoteric and Fabled material |

The Frontier gives the *doors* to Memories. Memories give the *materials and sigils*. The Convergence needs a finished set of Insights.

## 4. The Frontier

Travel is a few minutes for these players, so the cost has to be what is *out there*.

1. **Rings, not one number.** 10k / 20k / 30k rings are three different landscapes (ash, drowned Builder ruin, the unmade edge) and each ring gives different reagents.
2. **The Ashlands (lore?).** Paimon is "the ash of gem dust"; past 25k the world is where Azazel's pressed power was burned. Gray, silent, ash storms. Mobs there are ash-formed
   kin of Paimon. Gem dust and ash are the local currency.
3. **Sockets go quiet.** In the Ashlands, socketed gem powers and affixes flicker and lose half effect unless you stand in a **Cairn's** radius. Players have to build and tend
   a chain of Cairns (a placeable block). A soft effect, never a kill. The expedition becomes logistics.
4. **Hollow mobs.** Level 600 means nothing to a one-shot. So frontier mobs have a rule: a **Hollow** takes damage only from a *Rite* (hit its glowing weak point, break its shield
   with a specific damage type, or kill its Anchor first). 200k damage on the wrong spot does 0. Reuse Fallen entity affixes (`phase`, `undying`, `arcane_shield`) as the dressing.
5. **Chained packs.** A pack is linked: kill order matters, wrong order revives the rest at full. Fast players fail this by being fast.
6. **The Wandering Colossus.** A roaming Apex-scale hunter (built on the Obliterator Hunt) that tracks anyone staying in the zone and grows per hour of presence. It is killable
   only in its short "Vigil" windows, so the answer is positioning and nerve, not damage. Drops Artifact material.
7. **Rifts.** Once an hour a Rift opens somewhere in the Frontier, server-announced with fuzzy coordinates. Multi-wave, wave rules (no healing, no sprint, kill-only-with-bows).
   First clear of the hour pays double. Races make the world feel inhabited.
8. **Dig sites.** Buried Builder vaults: plate puzzles needing 2-4 bodies, sniffer-dug Remnant Artifacts as keys. Pure co-op, zero combat.
9. **The Pilgrim's Road (server project).** Server-wide progress bar: every Cairn lit adds to a road toward the edge. At milestones everyone gets a reward and the Wisp
   comments. A shared goal for a 100k-DPS community that has nothing left to race.
10. **Remembrance Stones.** The way into Memories. Found only out here, one per site, so exploring has a point beyond loot.

## 5. Memories (the mind)

**Fiction:** Azazel's mind broke and his knowledge scattered across every player's mind. The body stays kneeling at a Remembrance Stone in stasis while the mind runs a trial.
Any hit on the body wakes you (safe, partial rewards). Death in a memory never costs gear.

**Why it solves the power problem:** inside a memory, the *memory* decides your body: a fixed kit, a capped hit, a normalized speed. A mix of both modes: some memories give a loadout,
some use your gear with caps. Speed is normalized too, because a player who moves this fast cannot be asked to dodge anything.

**Tech sketch:** a datapack dimension per memory (or a scene region), the engine in `engine:scene`, inventory swapped to a kit and restored from persistent data.
Hard rules: restore on login, on death and on a server crash; never trust a swap to complete once. This is the highest-risk piece, so build it first.

### 5.1 Memory ideas (all reuse existing bosses and systems)

1. **The First Night.** You at level 1, wooden tools, a scaled early boss with new rules. Nostalgic, skill-only, gives Artifact.
2. **Reliving an Apex.** Each Apex returns as "as Azazel taught it": the same fight with a twist, such as it absorbs gems from your kit. Heat modifiers can stack on top.
3. **The Self.** A boss built from your own `player_snapshot`: your gear, your skill tree, with a dodge, a parry and consumables. The Entered clone code already hunts; here it fights fair. The best Esoteric test.
4. **A Builder's Memory.** You are a Builder defending against a Titan with Wards and Golems you place. Tower defense. Skill is placement, not DPS.
5. **Azazel's Lesson.** A room-by-room puzzle dungeon that teaches *condensing*: socket, combine and transmute inside the room to open the next. Doubles as the tutorial for the endgame system.
6. **The Spiral (the gauntlet).** Endless descent. Each floor a seeded modifier from Fallen entity affixes (phase, undying, shadow_step, fear_aura, colossus, soul_drain, overload, apex).
   Heat ladder, weekly seed, depth leaderboard. The repeatable, never-the-same one.
7. **Another's Memory (ghost).** Fight a boss next to the recorded ghost of the best clear from `boss_fights`. A race against a person, and nothing to farm.
8. **The Worst Death.** A horror memory: stalked, dark, and the Wisp is your only light, which can be lost. Pure nerve.
9. **Two Bodies, One Mind.** Two players enter the same memory with *different halves* of the information (one sees the map, one holds the weapon). Cannot be solved alone.
10. **Hunt the Wisp (lore?).** You play the Wisp, small and fragile, guiding a past hero. Support play, and a gift to the Wisp's story.

### 5.2 Modifiers that beat "kill it in one hit"

Fixed speed. No jumping. No healing. One life. Linked enemies. Kill-order. Reflected damage. A kill *costs* time. Enemies that heal when you are fast. Silence (no abilities).
Mixed together by seed, so the same room is never the same.

### 5.3 Rewards

- **Fragments** drop in every memory and are turned into material at the Altar. First clear guarantees one of each; repeats roll.
- **Heat** raises the chance of the next rarity up. Only the top Heat of a boss memory can roll Esoteric.
- **Sigils** (the Gembound Sigil, normally crafted from slate and dust) are *also* memory-gated: the bottleneck for reforging and for the eye gems.
- **Insights:** each memory unlocks a permanent node in a **Mind Tree**, built as a second PST tree in `pst.zip`: extra socket power, Fallen augment strength, a Cairn radius.
  This could be the new endgame system, since it is literally "his knowledge spread across our minds".

## 6. The Convergence (capstone, Esoteric and Fabled)

1. **Gate:** all Insights from three memories plus a Frontier milestone.
2. **Fight:** the whole mind at once. Phases drawn from the memories already cleared (the Self, the Apex, the Builder's tower). Cap per hit, enormous HP, a mechanic per phase.
3. **Outcome:** an Esoteric roll, a Fabled material, and a reforging path open to one item. Only one Convergence per player per week, so it stays an event.
4. **Co-op branch:** 3-4 players, each with a role-locked kit (tank, burst, support, scout). A different reward table so soloing is not strictly better.

## 7. What changes in the mods' own data (all datapack/KubeJS, no jar changes)

- Remove or neuter the Wanderer `artifact_shards` trade and the `artifact_to_mythic` salvage if it undercuts Frontier rewards.
- Replace Fallen's End-only 0.5% Fabled roll with the Convergence reward.
- Give the 20 `eye_*` gem recipes a **Remembered** reagent from the matching boss memory.
- Add AA boss entries (custom Apotheosis bosses) for the Frontier, with `min_rarity: artifact`, a `dimensions` list and the Hollow rule.
- Set Esoteric weight 0 stays: it can only be handed out by our code or loot tables.
- Install Gateways only if we want its wave arenas for Rifts; otherwise our scene engine does it.

## 8. Risks

- **Inventory swap bugs** cost player gear. Needs a server-side journal, not client trust. Production server: never push unattended.
- **Tuning**: caps and HP are numbers, so every Hollow rule needs a playtest with a fast, strong build.
- **Repetition**: seeded modifiers and the weekly rotation are what keep it fresh; budget for new rooms, not new bosses.
- **Griefing / AFK**: body in stasis is safe by rule; Rifts and Colossus must not be AFK-farmable.
- **Lore**: every (lore?) line above waits for the owner.

## 9. Suggested order

1. Memory tech (stasis, kit swap with a journal, exit) with **one** simple memory, `The First Night`.
2. Fragments, the Altar, and the closing of the cheap faucets (Wanderer, End Fabled).
3. The Spiral, so there is a repeatable mode.
4. Frontier: Cairns, Hollow mobs, Remembrance Stones.
5. The Self, the Mind Tree (the Insights), then the Convergence.

## TODO: the null mobs (ported, not yet built into the world)

The Latcher, the Winged and the Whettled (Saint's Dragons' Draconian Swarm, `added/saintsdragons`) fit the Roaring Knight's style and are meant to be the
**null mobs**: after Azazel is killed, random cracks open in the world and they come through. **None of this is implemented yet.** Today they are only
registered, rendered and able to fight; they appear only by `/groid null summon`.

Still to design and build:
- the cracks (where, how often, what they look like, whether they close), gated on `OpenHand.azazelDead`;
- spawning: which mob, how many per crack, waves, caps per player and per chunk, despawn rules;
- what killing them gives (loot, a material, progress towards a tier), and whether they scale with Heat or distance;
- any lore for them (none written: read lore/GROID_LORE_BIBLE.md first and ask the owner).
