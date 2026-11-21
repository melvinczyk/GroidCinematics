# Armor powers

A full boss armor set (or a Fairkeeper's head, or Hadean Breathe's own Enforcer set) gives its wearer that boss's own moves.
Four keys, all rebindable under *Groid Cinematics* in Controls: **X** (first move), **Y** (second move) and **mouse side
button 4** (third move, on the sets that have one) and **mouse side button 5** (fourth move). Every letter is bound in the pack; X and Y only collide with other armors'
ability keys (Cataclysm, Arkane), which cannot be worn at the same time.

## Layout

| Where | What |
|---|---|
| `armor/power/Powers` | Registry, per-player state (cooldowns, scheduled beats), key handling, friendly-fire guard, shared helpers (`foes`, `hit`, `aimed`, `anim`, `shake`, `own`) |
| `armor/power/ArmorPower` | One set's moves: `use(slot)`, `cooldown`, `tick`, `nearbyDeath`, `hurt`, `jetpack` |
| `armor/power/SoulLedger`, `KeptGuard` | Helvar's ledger item and the AI of the kept it raises |
| `armor/power/Moving` | Client: which move each player is in (drives the armor's own GeckoLib clips and the Fairkeepers' jaws) |
| `armor/power/PowerTips` | Tooltip lines (set bonus + the player's own key bindings), also for foreign sets via `ItemTooltipEvent` |
| `armor/power/client/PowerActors` | Client-only actors of a boss mod's own entity (the Knight's blades and slashes) sent by `Powers.actor` |
| `armor/power/client/*` | Keys + Harbinger thrusters (`PowerKeys`), HUD (`PowerHud`), Player Animator layer (`PowerAnims`), ledger pages (`LedgerScreen`) |
| `<mod>/...Power` | Each boss's moves, registered from its mod's compat `init` (so only class-loaded with that mod) |
| `tools/gen_power_anims.py` | Writes `player_animation/powers.json` (all the wearer animations) |
| `tools/gen_power_icons.py` | Writes the HUD marks `textures/gui/power/<set>_<n>.png` from each boss mod's own art (Paimon's drawn); `PowerHud.MARKS` names them `gui:<set>_<n>` |

Network: `PowerKey`/`PowerJet` (client to server), `PowerCd`, `PowerAnim`, `PowerShake`, `PowerHarvest`, `PowerActor` (server to
client).

Foreign sets (another mod's own armor) register with `Powers.register(set, power, head, chest, legs, feet)` item ids.

Player Animator is optional (`mods.toml`); without it the moves work unanimated. It is compiled against (`compileOnly`) and
only touched from `PowerAnims` when `playeranimator` is loaded.

## Keys and failures (2026-10-29)

The client sends every press; the **server** owns the cooldown (a stale client clock, kept across worlds, used to swallow presses). A move that cannot begin
(no foe in reach, not on the ground) shows "Nothing to use it on" and spends no cooldown. Soul Impale now reaches 16 blocks and the dash carries the
wearer to the foe's side (it fell short of anything past five blocks, so the blow never landed). Every move has its own mark, none vanilla.

## Rules every move follows

* **What a move hits** is `Powers.isFoe`: hostile mobs (`Enemy`) and whatever is fighting the wearer. Never the wearer, their
  pets, the kept they raised, or other players unless the server allows PvP.
* **Boss mods' own projectiles** are used where they accept a player as owner (Cataclysm's missiles and death laser, the
  Paladin's soul blades, EEEAB's guardian blades and laser, DNL's vertex orbs and arrows). Each is tagged with `Powers.own`
  so `Powers.attacked` turns it aside from the wearer and their allies.
* **Never anything that breaks blocks.** DNL's vertex pillars, vertex domain, Borus arrows and flame projectiles all grief
  terrain or place fire, so the Fairkeepers use orbs/vertex arrows and a drawn flamethrower instead. The Roaring Knight's
  blade and slash entities only reposition/strike for a `Mob` owner, so they are shown as client actors (`Powers.actor`) and the
  power does the damage (so kills count as the player's).
* Moves wait on `Powers.at(p, ticks, ...)` beats so the damage lands on the animation's hit frame (the generator's comments
  give each beat's tick).

## The sets

Every full set has three or four moves, each one of its boss's own attacks (mapped 2026-10-28: the boss mods' attack animations and goals, and
our fights' added moves, e.g. the Twisted Warden's Soul Pull). The head-only sets (Ouros, Boros, Sandworm) were left as they were.

| Set | First move (X) | Second move (Y) | Third move (mouse 4) | Fourth move (mouse 5) | Always |
|---|---|---|---|---|---|
| Harbinger | Wither Missiles: 6 Cataclysm homing missiles (needs a target) | Death Laser: Cataclysm's beam from the chest, 5 s, steerable, hovers in air | Overdrive Charge: hunched on the jets, hurled 16 blocks along the look, everything in the way struck once and flung aside | | Thrusters: hold jump in the air (fuel bar) |
| Roaring Knight | Dark Step: blink 10 blocks, his slash falls on the line | Roaring: draw, roar, three of his slashes on every foe, final throw | Knives of the Dark World: 8 of his blades hang then strike, star-shard volley | Final Cut: his ultra slash, the dark drawn into the raised blade, two great cuts 20 blocks down the look (the Roaring Blade's clip) | Shade: a heavy hit is dodged by blinking behind the attacker (15 s) |
| Possessed Paladin | Soul Rend: a line of erupting soul blades + blades falling on the target | Fractured Omen: backflip, rings of blades on landing, rain on foes | Soul Bulwark: two rings of soul shields sweep outward; Resistance III | Soul Impale: a dash and a thrust at the aimed foe, hoisted on the blade and slammed down, soul pillars round it (a boss of 100 hearts or more is only struck) | Rally below 30% HP (60 s) |
| Helvar | Grasp of the Kept: his soul tentacle grips and drains the target | Soul Nova: spends up to 20 ledger souls for a heavier blast | Soul Pillars: his seal under up to six foes, three times, a pillar of soul fire from each | Sink: down into the floor, up behind the aimed foe, a soul shockwave | Harvest: nearby deaths are written into the Ledger of the Kept |
| Ouros (head) | Vertex Orbs (drawn; DNL's own orbs crater the ground) | Vertex Storm: orbs at every foe near | | | |
| Boros (head) | Serpent's Breath: 2 s flame cone | Arrow Hail: marked vertex arrows rain on every foe near |  | | |
| Nameless Guardian | Guardian Blades: two waves of EEEAB ground blades | Guardian Laser: EEEAB's beam from the eyes, 5 s | Guardian Pounce: launched at the aimed foe, both fists down where it lands, its blades all round | Earthshaker: three stamps, rings of quaking ground to 5, 7, 9 blocks | |
| Realm Warden | Booster Charge: 12-block ram | Realm Breaker: boosted leap, slam, rings of rupturing ground | EMP Overload: electromagnetic shockwaves, rings of surges, electrified | Gauntlet Sweep: its heavy swing, half a circle ahead, everything within 7 hurled away | |
| Bone King (Luxtructosaurus) | Primordial Breath: its flame spew, 2.5 s cone, burns | Titan Stomp: leap, slam, rings of erupting magma | Wrath of the Mountain: roar, tephra rains on every foe near (drawn: AC's own tephra breaks blocks) | Primordial Meteor: one great stone on the aimed point | Fire and lava do not hurt |
| Tremorzilla (green, or charred) | Tail Swipe: a turn on the heel, the tail whipped round, everything within 5 blocks struck and thrown | Atomic Beam: the spines charge (1 s), the jaw drops open and its beam pours from the mouth for 4 s where the wearer looks; burns and irradiates; slowed while it fires | Quake Stomp: a foot raised and brought down, rings of quaking ground out to 9 blocks throw up what stands on it | Atomic Bite: a lunge, the jaws snapped shut on what is ahead and chewing: heavy, irradiates, the chew mends a fifth of what it took | Radiation (Irradiated, its damage) cannot harm them |
| Twisted Warden | Sonic Boom: drawn back, then loosed down the line of sight (24 blocks, stops at a wall); the mod's own sonic charge drawn on the client; everything along it struck and thrown back | Roar: reared up, three waves roll out to 12 blocks, each striking what it reaches and leaving it in Darkness, slowed and weakened | Soul Vomit: the maw on the chest pours souls and soul fire for 3 s in a cone where the wearer looks (9 blocks); burns; places no soul vomit | Soul Pull: arms flung out, every foe within 14 dragged in to the maw for a second, then the crush: struck, thrown, left in the dark (its fight's move, drawn with TwistedFx) | Darkness cannot blind them |
| Sandworm (head) | Poison Spit: three globs of its poison arc where the wearer looks, each leaving a pool that poisons (its spit and pool drawn as client actors: the pool poisons anything) | Burrow Charge: dives, runs under the ground to the aimed foe (out of reach while under), bursts up in its sand column, throwing everything near | Devour: a lunge, the mouth snapped shut on what is ahead; the bite heals |  | Poison cannot harm them |
| Infernal Dragon (red, or burnt to the bone) | Fire Breath: the jaw drops, 3 s cone of fire where the wearer looks; places no fire | Fireball Volley: wings flared, three of its fireballs at the aimed foe (drawn: its own explodes and lights the ground) | Tail Swipe: the Tremorzilla's turn, the tail brought round, everything within 5 blocks thrown | Inferno Dive: the wings beat it up, then it dives on the aimed foe, a burst of fire and three rings of flame where it lands | Wings: hold jump in the air to fly (the Harbinger's thruster fuel); fire cannot burn them |
| Enforcer (Hadean Breathe's set) | Flamesoul Skulls: 3 volleys of his skulls | Flame Tornado: his spin with his tornado model, 4 s | Hellfire Uppercut: launch, slam, rings of his flame bursts | Fist Barrage: a step in, ten blows of his burning fists into what is ahead, the last thrown upward with his flame burst | |

| Paimon (his shape) | Royal Cleave: a blink to the aimed foe's side, his great cleave round everything ahead | Crimson Cross: his crimson beam from the hand, 3 s, steerable; its foot scores a trail that erupts when it ends | Black Star Cascade: black stars on each foe near, one every quarter second, bursting | Storm of the Throne: his halo and five spears behind the wearer, loosed one by one, each hunting a foe | |
| Paimon (gem dust) | Thousand-Facet Cut: three steps, three cleaves, each throwing a crimson line that erupts | Shardfall: his halo raised, shards of gem dust on every foe near where each is going, eight times | Starfall Chain: seven stars falling down the line of sight in turn | Apotheosis Nova: a sun of gem dust grows over the wearer (2 s, braced), rings rolling out, then bursts on all within 12 | |

**Ledger of the Kept** (`groidcinematics:helvar_ledger`): appears the first time the Helvar set harvests a soul. Use: raise
up to three Soul Zombies (3 souls each) that fight for a minute. Sneak-use: read the pages. Holds 99 souls, oldest struck
out first.

### Moves are a share of the wearer's real hit

Every move's number is a share of how hard the wearer really hits, not a flat amount. The numbers written into the moves are the damage of a
hit of `powerReference` (8): 8 is 100% of a real hit, 18 is 225%, 4 is 50%. `Powers.scale(wearer)` is the real hit over 8 (never under 0.1 or over
`powerMax`, 10 000), applied to direct hits (`Powers.hit`) and to the moves that are entities (anything tagged `Powers.own`, or damage naming the
wearer as its source: the Paladin's blades, the Harbinger's beams, the Nameless Guardian's blades).

The **real hit** (`Powers.realHit`) is the final damage of the wearer's own blows: each swing, arrow or trident of theirs is recorded at the last
point of the hurt event, so every buff, enchantment, affix and critical is in it. It is the middle of their last 8 blows in the past five minutes (one
critical or one weak tap does not move it). A wearer who has struck nothing lately is taken at their attack damage plus the enchantments on what they hold.
A move never counts as one of the wearer's blows, so it cannot feed itself. A wearer with a real hit of 26 does 26 with a move written 8 and 58 with
one written 18 (checked in game: `ARMOR_SETS=paladin ./gradlew runClient -Pautoshot=harbingerarmor` logs it). Config: `armor_powers.powerScaling`
(off: the written numbers flat), `powerReference`, `powerMax`. The Enforcer's percent-of-max-HP drain tick scales with the rest.

As shares of a real hit today (written number / 8): Roaring 50-175%; Helvar 125-225% and a blast of 10 + 1.2 per soul; Enforcer 125-150%
(ember moves 100-160%); Ouros about 90%; Boros about 45%; Lux 40-325%; Realm 100-225%; Paladin's blades 150%. The Harbinger's and Nameless
Guardian's are their mods' own projectile damage, scaled the same way.

### Per-move damage (`config/groidcinematics-moves.json`)

Each move of the armors and the boss weapons has a line in `config/groidcinematics-moves.json` (written the first time, new moves added on later
runs; `/groid moves reload` reads it again, `/groid moves list` shows what is set). `-1` leaves the move's written numbers (which already scale with the
wearer's real hit); a number makes **every blow of that move** deal that percent of the wearer's real hit (80 is four fifths of one, 250 two and a half).
Keys: `armor.<set>.<primary|ultimate|third|fourth>` (the sets are `harbinger roaring paladin orion holy helvar ouros boros nameless realm lux tremor tremor_ash twisted sandworm dragon dragon_bone enforcer paimon paimon_gem`) and
`weapon.<item>.<form>.<move>`. Set by default: the three Paladin looks' shield move (`third`) at 80. A move is known to its blows by `Powers.activeMove`
(set when it begins, carried through `Powers.at` and stamped on what it spawns with `Powers.own`).

**Boss weapons** (`gear/weapon/`) use the same system: a weapon move's percent is of **that weapon's real hit** (`Powers.weaponHit`: the middle of the
holder's last few swings with it, every buff in them; none lately, its attack damage and enchantments in hand). A Soul Great Sword (19) under a +50% buff
swings for about 28.5, so its Soul Spin at 125% strikes for about 35.6 a blow. Defaults (written once into a file, `_defaulted` lists them; a value set by
hand is never replaced): single great blows 125-175%, many-blow moves less each (Soul Great Sword 125/100, Omen 125/40 the daggers; Knight's Sword
125/150; Helvar's sword steel 150/125, souls 75/175; Ember 100/150; Roaring Blade 75/150). The weapons' swings deal what the weapon does (the Soul Great
Sword's and Knight's Sword's old x1.25/x1.5 edge is gone), the Soul Great Sword never parries (`WeaponArt#itemUse`) and its Omen no longer heals.
The weapon HUD (left of the hotbar) draws the armor's own slots (`PowerHud#slot`), marked with the boss mods' own items.

Legendary Monsters' blades, shields, pillars and daggers add 3% of the target's maximum health to every touch and leave Soul Fracture (-20% maximum
health a stack) on it. That is a share of a boss's health, not damage, so for the wearer it is cancelled at the attack event and the move's own written
damage is struck in its place (`Powers.attacked`).

### The Possessed Paladin's moves by look

- **Possessed Paladin** (blue): Soul Rend (a line of blades and blades falling on the aimed foe), Fractured Omen (a backflip, rings of blades where it lands,
  Resistance and Strength), Soul Bulwark (two rings of shields sweep out: every foe in reach is struck once, at 80% of a real hit, and thrown clear; Resistance III).
- **Orion's** (black and red): the primary is the red Phantom Daggers volley (three, four and three daggers, thrown at the aimed foe, coming back to the hand)
  instead of Rend; Omen's blades and Bulwark's shields are the mod's red ones.
- **Paladin of Justice's** (white and gold): the Possessed Paladin's moves with gold light (end-rod and glow particles) and a bell where Rend lands, where
  Omen lands and where Bulwark opens. The mod's blades stay blue; the gold is ours.

### Making a set

Every boss set (Harbinger, Roaring, Possessed Paladin, Helvar, Ouros, Boros, Nameless, Realm, Lux, Tremorzilla, Twisted Warden, Sandworm, Infernal Dragon) is made at a smithing table from
three things: a **piece of netherite armor** of the slot wanted, the boss's **upgrade smithing template** (it always drops when the
boss falls), and an Apotheosis **Godforged Pearl** (`apotheosis:mythic_material`, already in the game; not dropped by our bosses).
The Fairkeepers' Ouros and Boros and the Sandworm are a helmet only. A template is copied at a crafting table: the template and a **nether star**
in the middle column with seven **netherite ingots** round them (top row middle the template, centre the star), giving two.
Recipes are `data/groidcinematics/recipes/<set>_<piece>_smithing.json` and `<set>_upgrade_smithing_template_duplicate.json`, each
gated on its boss mod, GeckoLib and Apotheosis being loaded. Not exercised in the dev client (Apotheosis is not in it).

### The Tremorzilla's radiation (2026-10-28)

The beam's Irradiated was given at amplifier 0, and Alex's Caves' Irradiated does nothing at 0 (it only ticks from amplifier 1, about one point
every ten seconds), so the beam's radiation hurt nothing, and it lasted 6 s. Now what the beam or the bite touches **burns for 20 s**: once a
second it is struck for a quarter of the wearer's real hit (`Powers.linger`: the wearer's, never taken for one of their swings, no knockback),
about five real hits over the 20 s; another touch starts it over. Irradiated (amplifier 1) is shown on it for as long. The beam itself strikes
for 40% a blow (was 22%; `MoveDamage` version 3 moves a file still at the old 22 to 40, a hand-set value stays), 20 blows over its 4 s.

### The Tremorzilla's armor

Built by `python tools/gen_armor.py tremor tremor_ash` from Alex's Caves' own Tremorzilla (its Citadel model rebuilt by `bb_tremor.parse`), every
part at one even scale and every face its own skin and glow; faces the mob never shows (where its neck joins the head, the soles of its claws)
are closed with its own skin, tiled (`seal`). The helm is its head with the jaw hung open on its own hinge (bone `armorJaw`; it drops wide while
the beam charges and fires), the face right behind the teeth; the chest its chest plate with the reactor and its dorsal spines seated into the
back (`seated`); the sleeves its scaled neck skin with tail-root pauldrons, its clawed hand turned down over the fist; the boots its feet and
toe claws. Its whole tail (bone `armorTail`, under the body) belongs to the leggings: `GroidArmorRenderer` draws it with them, not the
chestplate, and sways it (harder at a run, lashing in the Tail Swipe). The beam is drawn by `compat/alexscaves/tremorzilla/client/TremorArmorBeam`
with Alex's Caves' own beam render type, textures and end model. The **charred** look (`tremor_*_ash`) is our phase-2 skin of it
(`textures/entity/tremorzilla/tremorzilla_ash`), the same stats and power, reached by the colour-change recipe (one piece alone in the grid), never
dropped. Item icons are renders of each piece (`tools/bb_icons.py`). Drafts are checked with `ARMOR_STEVE=loud`: the preview player's second
skin layer in magenta, so any gap shows.

### The Twisted Warden's armor

Built by `python tools/gen_twisted_armor.py` from Yazz's Dungeons: The Sequel's own Twisted Warden (`ydtwo`; its Java `TwistedWardenModel`
converted by `java_model_geo.py` into `tools/.cache/ydtwo`), every part at one even scale (`gen_armor.even`), every face its own texture and glow.
The helm is its hide over the head with its jaws closed over the face: upper fangs over the brow, lower fangs over the chin, its soul vortex (the swirl
it holds in its maw) glowing in the slit between them; a crown of its bone fingers leaning back, and its curled tendrils (the last frame of its attack
tendril, flat planes) swept back from either side. The chest is its maw held open: the upper jaw with the ribcage and spine on the back, the lower jaw
and fangs at the waist, the soul vortex all the way round between them. The arms are its arms sawn to the forearm and fist, its bone fingers splayed
from each shoulder; the legs and boots its legs with the bone toes. Checked with `ARMOR_STEVE=loud` from every side, above and below. The moves use no
class of the mod (its visuals all hang on its own entity): the sonic charge is its projectile drawn as a client actor, the rest vanilla warden
sounds and particles and the mod's own soul sounds. The template drops from every Twisted Warden; `ydtwo` is in the dev client (`runtimeOnly`).

### Paimon's armor (2026-10-28)

Built by `python tools/gen_paimon_armor.py` from Paimon's own model and textures (`geo/paimon.geo.json`, `textures/entity/paimon[_gem].png`,
viewed in Blockbench). His rig is already a player's size, so nothing is reshaped: the helm is **his hood alone** (the owner: the wearer's own
face shows in its opening) with his halo hung behind the head; the chest his robe over the jacket layer, his cape and his two wings (bones
`armorWingL/R`, beaten by the renderer as the dragon's are) at 0.8; the arms his sleeves over his arms fitted to the sleeve layer; the legs his
legs and the robe's hem, the boots the lower legs. The undersides of his hands and soles, which he never shows, are sealed with his own pixels
(`seal`). Checked with `ARMOR_STEVE=loud` from the front, both quarters, the back and from below: no magenta anywhere but the hood's opening.

**Two shapes**: `paimon` (his own texture, no glow) and `paimon_gem` (the gem dust incarnate's texture, its cracks, runes and halo lit by
`paimon_gem_glowmask`). Same stats, one power (`PaimonPower`), but **each shape has its own four moves** (`Powers.look`), all his own workings
drawn with his own effect casts (`PaimonFxS2C` sent under the wearer's id: the client draws them without a Paimon) and his own sounds. The colour-change
recipe turns one into the other (one piece alone in the grid). The template drops from the True Paimon (`groidcinematics:paimon`, on his
final death); the smithing is the other sets', gated only on GeckoLib and Apotheosis. In the apex swap list.

### The Sandworm's head and the Infernal Dragon's armor

Built by `python tools/gen_bfb_armor.py sandworm dragon dragon_bone` from Block Factory's Bosses' own Sirok and Ashlord. Both rigs pose their parts
through turned ancestors, so each cube's rest transform is read from Blockbench itself (MCP on :3000, cached in `tools/.cache/bfb`) and the cube
set down as one cube with its own turn (`Baked.put`), or, square at rest, handed to `gen_armor.even` (`Flat`) for its saw cuts. Faces the boss
leaves see-through over the skin (scale gaps, the burnt body's holes) are closed from the nearest solid pixel of the same face (`fill`), only on the
parts worn right over the skin; the crest's cut-out spikes and the wing membranes are left as they are. Checked with `ARMOR_STEVE=loud` from eight
sides, top and bottom.

**Sandworm** (a helm only, like the Fairkeepers'): its first segment round the head, its head plate before the face, its four toothed mouth petals
closed in a cross over it, each on its own hinge (`armorPetalNE/NW/SE/SW`): the renderer parts them as it spits, flings them wide and snaps them shut in
the bite, and gapes them as it bursts out of the ground. **Infernal Dragon**: its skull over the head, the jaw on its own hinge (`armorJaw`, dropping open
for the breath and volley); its chest sawn to the front, its wings from the shoulder blades (`armorWingL/R`: folded back as modelled on the ground,
spread in the air, beating while it flies, flared for the volley); its forelegs whole on the arms, the claws over the fist; its hind thighs and feet;
its tail in segments (`armorTail1..`) swaying with the leggings as the Tremorzilla's does. The **burnt** look (`dragon_bone_*`) is the same rig's
second body (its bones ending in 2, the right half of the same texture): same stats and power, reached by the colour-change recipe, never dropped.
The helm is the skull at 0.52 (just covers the skin's hat layer, checked with `ARMOR_STEVE=loud`), without the lower jaw's chin tusk, which poked out ahead of the snout. Flat cubes (the wing membranes) draw their up/down faces half a turn from `Boss.faces`, as the boss does (`Baked.put`).

### The Possessed Paladin's three looks

The set also exists as **Orion's** (`orion_*`, black and red, red wings) and the **Paladin of Justice's** (`holy_*`, white and gold,
white wings): the same model, stats and power (`ArmorSet.power()` maps both to `paladin`), each wearing one of his own textures
from Legendary Monsters (`new_posessed_paladin_p2.png`, `paladin_of_justice.png` and the matching wing layers and emissive
mask). Nothing is painted: `python3 tools/gen_armor.py orion holy` cuts them with the same code as `paladin`.
They are never dropped. One piece alone in the crafting grid turns into the same piece of the next look (Possessed Paladin,
Orion's, Paladin of Justice's, round again), keeping enchantments and damage (`gear/armor/ArmorVariantRecipe`,
`data/groidcinematics/recipes/paladin_variant.json`). A different power per look is left for later.

## Testing

```bash
./gradlew runClient -Pautoshot=armorpowers
```

Films every set's moves from the side against still zombies (`run/screenshots/power_*.png`), plus the thrusters, the
harvest and a raise. The log gives what each move took off the row (`[autoshot] <set> move <n> took:`, each husk has 200; `d`: left in Darkness).
`ARMOR_SETS=harbinger,helvar` limits the sets, `POWER_SLOTS=3` the moves, and `POWER_CAM=close` films
from beside the wearer to judge the animations.

`ARMOR_SETS=paladin,orion,holy ./gradlew runClient -Pautoshot=harbingerarmor` wears each set and logs every set's smithing recipes,
the colour-change recipe on an enchanted piece, and what the Possessed Paladin drops.
