# The Hunt: one body system for every beast

Design, 2026-11-14 (owner's brief): every gem-fed beast (all 51 of the roster in `docs/proposals/BEAST_ECOLOGY.md`: KOTM, Antarchy, Unnamed Monster, M3H, MHEF/Dinosauria)
fights as a body, not a health bar: parts you aim at, a stance you break, wounds you can see, a limp, a flight, a last stand. **The same underlying system for all of them**,
whatever their tier; a calamity just has more parts, more stance and more acts. Damage numbers and scaling come later (`docs/proposals/FAR_PRESSURE.md`); this is the body.

**Decided (owner, 2026-11-14):** wounds are our own per-part renderer (no Visual Health code or art); **Zinogre** is the pilot; a losing beast **flees to its den, sleeps, and heals some
health (never its breaks)**; severed parts drop as **trophies only** (no stats, no crafting yet). Reaction clips extend `tools/gen_beast_anims.py` (its body-plan templates and `ROLES`
already cover most families with `g_flinch`, `g_alert`, hops, trot, strafe, turns, idles).

## 0. What exists today (read from the code)

| Family | Parts | Reactions |
|---|---|---|
| M3H (9), Unnamed (9), MHEF/Dinosauria (3) | `BeastParts` + `BeastRig`: zones on the model's own bones, posed every tick from the playing clip; weak x1.5, armored x0.45; breakable zones flinch the beast, strip armor, enrage it 30 s; struck from behind it wheels | one generated `g_flinch` (MHEF/Torvosaurus: their own `knockout`) |
| Antarchy Kraken, King, Queen | their own `lib/multipart` | the King: `flinch_front/left/right`, `stagger_heavy`, `knockdown`, `get_up`, `death_crown`; the Queen planned |
| Antarchy other nine (Basilisk, Nightmare, Stratoshark, Manticore, Mantis, Hercules Beetle, Emperor Scorpion, Spit Bug, Springbug) | none (one box) | none |
| KOTM (17) | none (one box); blows 75% through armor; one enrage at half health | none |

So a third of the roster has parts, a few have reactions, nobody limps, nobody shows a wound, and nothing is lost when a part breaks except armor.

## 1. The pieces (shared by every beast)

### 1.1 Parts
Every beast gets a part layout on its own model's bones (the `BeastParts` way, extended to KOTM and Antarchy; the Kraken, King and Queen keep their multipart boxes and
report into the same state). A part has:
- a **kind**: head, neck, body, back, belly, hips, foreleg, hindleg, arm, wing, fin, tail, tail tip, horn, shell, special (a lure, a crystal, a sac);
- a **zone**: weak, normal, armored (as today);
- **wound points**: its own share of the beast's health, separate from the beast's health. Damage to a part counts toward both;
- **break effects** (1.3), and whether it can be **severed** (tails, a horn, a lure).

Kinds matter because the rules below are written per kind, not per beast: "a broken hindleg makes it limp" is one rule for 51 beasts.

### 1.2 Wound states (per part)
Each part moves through **Fresh → Hurt → Wounded → Broken** as its wound points fall (thresholds about 70 / 40 / 0%).
- **Hurt**: wounds appear on that part's skin (1.5); the part's hits draw a flinch more easily.
- **Wounded**: heavier wounds; the part bleeds a trail (blood kind per beast: red, ichor, sap, lava, ice, void); moves that use it are slower to start.
- **Broken**: the break effect (1.3). Breaks are kept for the hunt (persistent, as `BeastBroken` today) and heal only when the beast rests in its den (2.3).

### 1.3 What a break does (by kind)
| Kind | Broken |
|---|---|
| head, horn | its head moves lose reach and power; a horn is snapped (the bone is hidden; the piece drops); breath and beam attacks are lost or weakened |
| foreleg, hindleg, arm | **limp**: slower, the limp gait clip, no leaps or charges on that side; both legs broken: knocked down (the long opening) |
| wing | **grounded**: a flier crashes and cannot take off again; a ground beast loses its wing buffets |
| tail, tail tip | the tail sweep loses reach; severable tails drop as a piece |
| back, shell, armored body | the armor is gone (as today), the part becomes weak |
| fin | slower in water, no water dashes |
| special | its own (Anglopine's lure goes dark, Jyuratodus's mud sheds, Zamtrios's ice cracks off) |

Every move a beast has is tagged with the parts it uses, so a break removes or weakens moves by data, not by hand per beast.

### 1.4 Stance (stagger)
One meter per beast. Hits fill it, weighted by part (head most, legs to trip, wings to ground a flier), by the weight of the blow (a charged or heavy hit more than a jab),
and by status (Shock fills, Chilled slows its recovery). It drains when the beast is not hit for a few seconds.
- Full: a **stagger** (about 2 s, the beast reels, all its parts weak).
- Full from legs: a **knockdown** (about 4 s, on its side, the biggest opening of the fight), then `get_up`.
- Full from a wing in the air: it **falls** out of the sky (a crash, then a knockdown).
- Each stagger raises the next one's threshold, so a fight has a few, not a chain.
This is the commit-and-punish rhythm made literal: you earn the opening by where you hit.

### 1.5 Seeing the damage
Wounds drawn on the beast itself, **per part**: the system reads which skin pixels belong to each part's cubes (from the geo's UVs) and stamps wounds only there, tinted to that
skin, heavier with each wound state; broken parts get a break mark (cracked armor plates, a torn membrane, a snapped horn's stump). A tail you hacked shows it; the head you never
touched stays clean. Visual Health does this for whole mobs by health (copy the skin, stamp small wound sprites on its opaque pixels, swap the texture at render); ours is
the same idea scoped to parts and tied to wound states. No health bar on the beast; the body is the readout. Small cues on top: a part's hit spark by zone (as today),
a crack sound and a burst on a break, a trail of blood drops while a part is wounded.

### 1.6 Behaviour states (the acts of a hunt)
1. **Unaware / hunting**: its Temper life (`ecology/Temper`).
2. **Engaged**: the fight.
3. **Enraged**: on a break, or under 40%: faster, angrier, tell sounds sharper (as today, kept).
4. **Limping**: a broken leg, or low health: the limp gait; it fights on but turns slowly.
5. **Fleeing**: at about 25% (once or twice per hunt) it breaks off and heads for its den (a roamer: a far spot), limping and bleeding a trail. A chase, not a wall.
6. **Resting**: at the den it lies down and sleeps. A sleeping beast takes a big first hit (the ambush). If left, it heals some health (not its breaks).
7. **Last stand**: under 10%, or cornered: no more fleeing; its strongest moves, faster.
8. **Death**: its own death clip; breaks and severs stay visible on the body.

### 1.7 Respawn and variants (decided 2026-11-14)
A den respawns its resident on a long timer, with signs first (remains stir, tracks return). Each respawn rolls a **random variant**: a move set added, an element changed,
an extra part (a crystal growth to break), never more health. The variant shows on the body (texture tint, extra cubes).

## 2. Animations

Every beast needs a **reaction set** before anything else; a beast with ten attacks and no flinch still feels like a sponge. Generated per **body plan** from templates in
`tools/beastanim.py`, tuned per beast, then reviewed as Blockbench GIFs (per beast, as with the King and Queen).

Body plans: **quadruped** (Arzuros, Barioth, Zinogre, Great Jagras, Popo...), **biped / wyvern** (Anjanath, Rathalos, Torvosaurus...), **winged** (Rathalos, Barioth, Basarios when flying,
King, Queen, Nightmare...), **serpent** (Titanoserpant, Plesioth on land...), **arthropod** (Emperor Scorpion, Mantis, Hercules Beetle, Spit Bug, Springbug...), **aquatic** (Kraken, Nectra fish,
Titano Salmon...), **colossus** (Grugantuar, Grumpzilla, Kinghog...).

The shared set (about 22 per beast; a beast's own clips replace a template one when it has them):
- **Hit (6)**: `flinch_front`, `flinch_left`, `flinch_right`, `flinch_rear` (a whip round), `part_hit_head` (head toss), `break_reel` (the big one on a break)
- **Stance (5)**: `stagger`, `knockdown`, `down_struggle` (loop), `get_up`, `fall_from_air` (fliers)
- **Wounded movement (5)**: `limp_walk`, `limp_run`, `limp_turn`, `drag_wing` (grounded flier), `bleed_idle` (heavy breathing, the hurt part held)
- **Acts (6)**: `enrage_roar`, `flee_start`, `rest_down`, `sleep` (loop), `wake_startled`, `last_stand_roar`
- plus `death` where the beast has none worth keeping

Each beast keeps and grows its own attacks (8 to 12, GEMFED.md). So a finished beast has about 30 to 40 clips, most of them generated, the signature ones authored.

## 3. Order

1. **The system** (parts for all families, wound states, stance, break effects by kind, behaviour states) and the **per-part wound renderer**: on one pilot beast.
2. **The pilot's reaction set**, rendered as GIFs, approved, then in game through the agent bridge.
3. Families: Unnamed + M3H + MHEF (parts exist) → Antarchy (King and Queen have reactions; the multipart three report in; the nine small ones get layouts) → KOTM (layouts from scratch).
4. Per beast: layout and move tags, clips (GIFs for approval), in-game check (parts hit where drawn, breaks remove the right moves, limp, stagger, flee, rest).
5. Respawn and variants.

## 4. Implementation notes

- One per-beast state (`Hunt`): part wound points, wound states, stance, act; synced to clients for the renderer. `BeastParts` becomes one *source* of hits; the Antarchy multipart
  and a new layout for KOTM report into the same state.
- Layouts and move tags as data (one JSON per beast), so tuning needs no Java.
- Per-part wounds: our own code. Visual Health is GPL-3.0 and Groid World carries ported code under other licences, so none of its code or textures are copied; the technique is ours to
  reimplement and the wound sprites are drawn fresh to `docs/MOB_ART.md`.

## 5. Parts, breaks and drops: the code as built (2026-11-23, 0.348.0)

**Calamities (0.353.0):** each has four named signature parts in `beast/CalamityParts` (zone name, item title, the moves it powers). Only they drop; a broken one switches its moves off. To change a calamity's set, edit that table (zone names must match its layout; `/groid beastpart selftest` flags a mismatch).

The economy that hangs on parts is `../ENDGAME.md`; this is how it works for a beast author.
- **A beast has parts if** its class has a layout in `BeastParts`' static block (`put(Class, geo, anim, scale, specs...)`, a `Spec` = name, zone weak/normal/armored, the share of its health that breaks it, the model's bones) **and** implements `BeastPartsHolder` (a `BeastParts.of(this)` field plus `isMultipartEntity`, `getParts`, `setId`, `isPickable` false). The M3H, Unnamed and Antarchy beasts do; `KotmBeast` does for all 16 KOTM calamities. Part names decide the kind (`Hunt.kind`: head/jaw, wing/fin/blade, tail, front/arm/claw, leg/hind, else body): use them.
- **Zones follow the clip it plays** (`BeastParts.place`): the M3H and Unnamed `animationprocedure` field at tempo 1.3; a `KotmBeast`'s synced one-shot (`groid$actionClip`) at tempo 1; else its gait.
- **A break** (`BeastParts.fillRupture`, the rupture meter) calls `BeastLoot.partBroken` (the part item to the breaker, tagged beast, part, class, bones) and, if the class has a Hunt profile, `Hunt.broke`.
- **Two Hunts.** The full one (`Hunt.enable`: reactions, stagger, knockdown, flee, sleep, themes; needs clips from `tools/hunt_anims.py`) is for the M3H, Unnamed and Antarchy small beasts. The **light** one (`Hunt.enableLight`) is for calamities: wounds, bleeding, slowing, wound skin (`HuntWounds` layer; `KotmRenderer` has it), and their blows cut by what is broken (`BeastBreaks.blended`); no acts, because a calamity's fight is its own. Register a calamity's class in `HuntBeasts.init`.
- **Beasts with boxes of their own** (the Kraken's Anthology boxes, King Gumborah's `GumZones`, King and Queen's `RoyalWounds`) pay parts through `MultipartWounds` (King and Queen: `RoyalWounds`). `MultipartWounds.tick` bleeds a hurt box and slows the beast per broken box; `blowCut` (applied in `BeastBreaks.hurt`) weakens its blows; the Royals do the same in their own class. The Kraken and Gumborah draw wound skin (`BoxWounds`, `GumWounds`); the Royals too (`BoxWounds` over `RoyalWounds`). None has stance or flee.
- **Checking one:** `/groid beastpart selftest` (all 51) and `/groid beastpart hit <part> <damage>` (`docs/ENDGAME.md` section 4). Pitfalls hit on the way: a zone layout's bone names must match the geo exactly (case and spaces); a first `selftest` on a client that has just loaded can report a layout missing (rerun); a calamity's renderer scale in `BeastParts` is its `KotmRenderer` scale argument.

