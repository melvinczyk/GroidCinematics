# The Age of the Open Hand (design proposal, nothing built)

Branch `claude/age-open-hand`. Companion to `docs/post_enforcer.md` (the same kind of document for Helvar's reign). Canon is `lore/GROID_LORE_BIBLE.md`;
how Helvar's systems work is `docs/world_mechanics.md`. Everything marked *proposal* needs the pack owner's yes before it is built.

## Where the server is

Helvar is in full reign and the Hadean Enforcer is dead (Regard on). The player's road: the Paladin, then Helvar, then the rest of the Apex bosses
(including the Dragon), then the Divine Chariot. The Chariot's death releases three new rarity tiers and 30+ gems, and every Mythic boss opens.

## What the scenes already promise

The mythic scenes are written as if Helvar is dead (Ignis: *"The traitor's candles are cold. Helvar is dead… and it was you who killed him"*; Maledictus; Scylla:
*"The clerk is dead. And still, I am not free"*; the Leviathan). Helvar's own *Entered* ends on Azazel's face: *"You opened my door. Come down to me. Kneel… or
give it back."* The Chariot's death ends: *"Keep it, then. My body will come for it."* The True Azazel's: *"Hold it well, little thief. It will not let go of you
either."* The Age is those promises kept.

**Theme.** Helvar's reign was false life, and it hunted you. Azazel's age is false power, and it *offers*. The player has been getting stronger on his work
(gems, rarities) all along. The age asks whether they are holding the power or it is holding them. Where Helvar is a clerk with an army (pursuit, fear,
records), Azazel is a priest with a hand held out (temptation, bargains, gold). **Gold against Helvar's blue; day and bells against his night and drums.**

## The three stages (the world changes at each, as it did with Regard)

A world flag, like `Regard`, with a level. Proposal: `OpenHand.level` 0..3, saved as `groid_open_hand`, told to clients, `/groid world hand 0-3|status`, a
`handRequired` config like `regardRequired`. Flags already in `AzazelLedger` (`chariot_dead`, `azazel_dead`) drive levels 2 and 3; level 1 needs one new flag,
`helvar_entered`, written when Helvar's **first** Entered scene ends (the Echo's death is the one that counts; a re-formed Helvar does not unset it).

| Level | Trigger | Name | What changes |
|---|---|---|---|
| 1 | Helvar's first Entered | **The Door** | Helvar's world loosens, Azazel's begins. Quiet. |
| 2 | `chariot_dead` | **The Gilding** | The big marker: new tiers, new gems, every Mythic open, the cult becomes visible. |
| 3 | `azazel_dead` | **The Hand Opens** | The age resolves; the cult falls; the road to the Writ opens. |

If the Chariot dies before Helvar (the Chariot only needs the Apex), level 2 simply implies level 1.

### Level 1, The Door (Helvar falls)

- **Helvar's world after his fall** *(open decision, recommendation first)*: the host and camps keep going **leaderless**: no Standard-Bearer discipline,
  fewer reinforcements, no muster drums; the Eye **closes for good** (its sigil dies); the Fetching stops; the Entered clones stop being raised but those
  already entered stay. His Echo re-forms and waits in the hall, as canon. So the player feels Helvar's *pressure* end while his *dead* remain a mess to clean up.
  Alternatives: pause everything until the Echo re-forms; or leave it all unchanged.
- **The one scripted moment** (no title, no text, no voice): at the next dawn, every online player sees the first sunrise that is *wrong*: honey-gold, warm, too
  bright, a single bell tolled once from a direction (toward the nearest Maze). Silence after. Candles in Helvar's places that burned blue now burn gold for the
  rest of that night. Then nothing more is said.
- **Quotes and tooltips switch pool** (the `Regard` pattern, `LoreQuotes`): death and loading screens now speak in the Cult's voice and Azazel's lines (e.g.
  *"Hold out your hands."*, *"Wider."*, and the sermon lines from bible III.6.5), not Helvar's.
- **Wisp**: new kind `DOOR`: one line, once ("Something else is awake.").

### Level 2, The Gilding (the Chariot falls)

**This is the visible change.** Everything below is gated on level >= 2.

1. **The Gilded Hour (the sky sign; the Eye's counterpart).** Once each in-game day (a chance, raised by how many gems the player carries), at **dawn**, the
   sky turns honey-gold and a vast **open hand of light** forms in the clouds, palm down, fingers wide, bells faint. It does not look at anyone. It
   *offers*: a shaft of light falls on the nearest player under open sky (the Eye's `cover` rule, reversed: you must be out in the open to be offered).
   *Proposal.* Client: `RenderLevelStageEvent` sky pass like `EyeFx`; the geometry is a hand drawn in code like the Eye (no textures needed).
2. **Offers (the heart of the age; Helvar's Heralds, turned around).** The player under the shaft is offered a **Bargain**: an item or boon, plainly
   better than anything else they could get right now, with a **cost that shows**. Examples (*all proposal; numbers are guesses*): a free gem of a tier above
   what they carry, at the price of one of their other gems turning to gold dust; +hearts at the price of a slot of armour durability; a refilled ability
   cooldown at the price of a Mark. They accept or refuse on a small screen (reuse the True Azazel's `AzazelTrueChoice` screen: **Take** / **Refuse**).
   Accepting writes a hidden tally; refusing writes another. **Neither is shown as a meter.** Both feed Papon's final fight (bible II.8, mechanic 16) and
   the True Azazel's Bow scene.
3. **The Pilgrim's Road (the host's counterpart).** Processions of the cult (Believers and a Preacher, ringing a bell, carrying a litter) walk the roads at
   dawn toward the nearest village. A village they reach and ring in **converts** its villagers (the Cult mod's own villager conversion) and it flies Azazel's
   banner (a gold open hand on white, drawn like `HelvarBannerRender`), and its trades change (every villager offers gems and nothing else). Stop the Preacher
   before the third bell and the procession breaks and drops a **Pilgrim Note** (a document, bible II.7.2) pointing down the road to the Mansion and the Maze.
   Where Helvar's hosts break by killing the Standard-Bearer, these break by killing the one ringing the bell.
4. **Underzealot unrest.** More Underzealots spawn at depth, and visible tunnels (never block changes: ore-free cave-style carved by existing worldgen, or just a
   darker particle trail) lead toward the nearest Maze (bible mechanic 9). Following them is how a player finds the True Azazel.
5. **The Gilded Hands (the Envoy's counterpart).** A player carrying a high count of Azazel's gems is sought out at dawn by a **Hand**: a gilded
   believer (Cult mod mob, reskinned like the host's bodies) who stands off and *asks*. Refuse and it fights (reuse `AzazelFight` moves: Judgment, Wing Wake,
   Kneel); accept and you are handed a Bargain as above. A Hand never ambushes: it is only ever seen first. It is the age's first "mob that talks you into
   it".
6. **The Grown pull back.** Crops within sight of an Underzealot tunnel mouth stop growing (growth event cancelled, gold dust drifting): the Hand closing
   round the root. Counter: Release (bible mechanic 1, not built yet), or sealing the tunnel. Ordinary Papons stay silent and wander away from a player who has
   *taken* Bargains (bible mechanic 7). They never speak.
7. **Gems speak.** `gems.json` lore chance rises (45% to ~70%) and its voice shifts to Azazel's: *"Every gem you carry is a piece of me."*
8. **The new content gating.** The 3 rarities and the 30+ gems are Fallen Gems / Apotheotic Additions pack data gated on `chariot_dead`
   (`AzazelConditions`). The Gilding is the moment that data turns on; the in-world signs above should arrive with it, not before.
9. **The Mythics open.** Each Mythic arena gets a small sign of whose chain it was (see below), not a new scene.
10. **The Obliterator, in parallel.** The Dragon dies first, so the End's own sign (the Wandering Eye, hounds) is already running. Keep it visibly different
    (green and flame, purple-black, an eye) from the Gilded Hour (gold, a hand, bells). The Wisp teaches the difference ("That's not his. That's from the End.").

### Level 3, The Hand Opens (the True Azazel falls)

- The cult collapses: processions stop, converted villages return over a few days (bible mechanic 2), Underzealots stop spawning, the tunnels fall silent.
- Gilded crops and tunnel blight clear. The Gilded Hour is the last sky sign of the age: the hand **opens**, empty, and the gold drains from the dawn.
- Flag `azazel_dead` already exists. The next phase (the Wards wake at `apex_complete`, then the Writ) takes over.

## The Mythics are Azazel's chains (world-building to add at the arenas)

A line or an object at each, never a lecture; the same rule as every Edict.

| Mythic | Whose chain | World sign |
|---|---|---|
| Ignis | Helvar's candles, with Azazel's craft behind them | Cold Sanctum candles stay cold; on the Throne Room wall, scorched gold handprints |
| Leviathan / Scylla | Scylla's soul-debt to Helvar | Her Pearl hums quieter once the clerk is dead |
| Maledictus | Helvar's bargain | Tablets with the name scratched out; one now has a gold handprint over the scratches |
| Remnant | The Pharaoh | The offering bowls: sand turned to gold dust |
| Harbinger / Monstrosity | The Builders (*HOLD*) | The tablets reading *HOLD THE GATE* are not Azazel's; a second line under them is, in gold: *The Teacher approves.* |
| Roaring Knight | The Builders' blade | The Dark Fountain's rim shows a hand mark |
| Obliterator | The Builders, behind the End's gate | **No** Azazel sign. His influence never reached it. Deliberate. |
| True Azazel | himself | everything above converges here |

## Voices

- **Azazel speaks outside his scenes about as often as Helvar does.** Proposal: five lines in the age, each once per player, subtitle plus the Chariot's cloned
  voice: *"Wider."* (the first Offer), *"There. You see?"* (the first accepted Bargain), *"Still not enough?"* (the first refused), *"My body stirs."* (the
  True Azazel can be reached, level 2 plus 7 days), and *"The hand is empty."* (level 3).
- Helvar speaks once more: *"…Master."* (bible II.6.3, heard far off) when the Chariot dies. Not before.
- The Grown never speak. Their proverbs appear only in writing (Recipe Cards, carvings).

## Continuity to settle first

1. **The Descent's *"He still thinks it is his."*** (about Helvar) after Helvar is dead. Keep (the Echo waits) or add a variant.
2. **Ignis's last line** is *"Visit the potato… and show him a good time."* in the game; the bible has *"tell him the sky is still broken."* Pick one.
3. **Maledictus calls the player "god-killer".** Helvar, or the Chariot? Make it one.
4. **Which Serpent is which** (bible §15.1). The Writ needs it; the Open Hand does not.
5. The Cult mod's entity ids and its villager-conversion hook need to be read from `libs/cultofazazelforge-1.1.4.12.jar` before items 3 and 5 are scoped.
   Nothing here assumes a mob that has not been seen.

## Build order (proposal)

1. `OpenHand` flag + `/groid world hand`, `helvar_entered` written, Helvar's world loosens (level 1), the one dawn moment, quote/gem pool swap.
2. The Gilded Hour sky sign (client only), then Offers on a new screen (Take/Refuse, hidden tallies).
3. Pilgrim processions and villager conversion, Pilgrim Notes, Underzealot tunnels.
4. The Gilded Hand envoy, the Grown's pullback, the arena signs.
5. Voices (cost first: one Modal container, L4), then level 3.

Not building here: the Wards, the Writ, Release, Documents/Chronicle. The Chronicle and Documents system in particular would carry this age's notes and
should come first or alongside.
