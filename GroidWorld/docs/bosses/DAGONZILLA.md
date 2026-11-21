# Dagonzilla (built 2026-10-18, version 0.86.0)

Status: lore drafted 2026-10-18 at the user's request (new lore, not canon until merged into `lore/GROID_LORE_BIBLE.md`).
Source mod: Ben's Titans (`benstitans`, GPLv3, MCreator, "a test mod to clone Tremorzilla"). Entities: Dagonzilla,
Evolved Dagonzilla, Titan-01 (test, skip), Titan Summoner, pulse/beam entities. Wrap them; never copy code or assets.

## Decision

Tremorzilla stays an Apex boss. Dagonzilla is a separate **Mythic (T5) Titan**, in `compat/benstitans` behind
`ModList.isLoaded("benstitans")`. Evolved Dagonzilla is its second phase.

## Lore

Titans are forces of nature, never speak, were here first (bible III.2.8). So Dagonzilla gets no dialogue, only reveals.

- **Name people give it:** the Drowned Father (Tremorzilla is the Burning Lizard).
- **What it is:** the elder of Tremorzilla's kind. Tremorzilla is a **fledgling**: the Burning Lizard is only what the
  Drowned Father's brood looks like when it first wakes. Tremorsaurus are the kin that never grew.
- **Why Tremorzilla rises from the deep ocean:** the brood sleeps under the ocean floor, and the father sleeps deepest,
  under the Abyss the Leviathan guards. Every Tremorzilla that wakes and is killed is one more of the brood gone.
- **Why Mythic:** the Builders did not build it and could not cage it. Scylla and the Leviathan keep the ocean; the
  Drowned Father sleeps beneath both and is the one Titan Helvar's craft never reached. It does not serve him, so its soul
  is nobody's.
- **The Lock:** it wakes when the ledger shows `ledger.apex_complete`, the same moment the Wards stir. The last Apex
  dying (Tremorzilla among them) is the signal: the brood is thinned, and the father rises to count what is left.
  Anyone's kills count, server-wide, as for the Wards.
- **Rise:** like Tremorzilla, from a deep ocean floor, but the sea itself goes first: the water draws back, the sky
  turns, the horizon boils. Evolved phase: the beam and pulse (Ben's Titans' own) as a mushroom cloud under water.
- **Drop idea:** a scale or tooth for a Deed-Mark; a gear slot is the user's call.

## To build (later)

1. Check how Mythic gating is enforced today (WorldLedger `ledger.apex_complete`) and reuse it.
2. `compat/benstitans/DagonBoss` driving the existing mob (health scaling, bossbar, two phases = Dagonzilla then Evolved).
3. Spawner (deep ocean, far from spawn, once apex_complete), `/groid boss` entry, scene `dagon_rise` in `CineScript`.
4. Blockbench check before any model or animation work (port 3000).
5. Lore bible: add to 8.1 Mythic, III.2.8 names, 3.6 gate wording; note Tremorzilla as fledgling in 8.2.
6. Tune damage against current gear; Ben's Titans' beam may bypass armor (compare `bypasses_armor.json`).

## Built

- Tremorzilla: `tremorzilla_scale` default 5.0 to 3.5 (an existing config file keeps its old value); names now "Fledgling" (lang `cine.groidcinematics.tremor.*`).
- Its death blast starts the scene `tremor_awaken` (black, two eyes open far off; `TremorBeats.Awaken`, `client/AwakenScript`), whose end sets `DagonAwake`.
- `compat/benstitans`: `DagonBoss` (size event, 6000 health, boss bar), `client/DagonRender` (draw scale), `DagonSpawner` (only once awake; deep ocean, 200 to 260 blocks off, 1 in 600 a minute), `/groid dagon spawn|awake|hp|kill`. Config `dagonzilla_scale` (6.0), `dagonzilla_spawn_distance`, `dagonzilla_spawn_chance`.
- Not done: the "every Apex dead" lock (no world ledger in code yet; the Fledgling's death is the key); Evolved Dagonzilla as a scripted phase two (Ben's Titans' own unlock decides it); Dagonzilla cutscenes and drops.
- Not tested in game. The tail parts (`DagonzillaPartEntity`) are placed by Ben's Titans at unscaled offsets, so at 6x their hitboxes may sit too close to the body.

## Phase two and the lock (0.91.2)

- The "every Apex dead" lock is built: `wisp/WorldApex` (saved data `groid_world_apex`) records every tier-4 roster boss anyone fells (Paimon excluded, as in `WispProgress.apexLeft`); online players' own records are folded in on read. `ApexGate.worldApexLeft(server)` is the count left.
- `DagonSpawner` now needs `DagonAwake` (a Tremorzilla has fallen) AND `worldApexLeft == 0`.
- Phase two: at 50% health `DagonBoss.evolve` swaps Dagonzilla for Evolved Dagonzilla in place (same target, Evolved at 50% of its own 6000), with a blast and roar. Spawn egg, `/summon`, Titan Summoner and its disc are left as Ben's Titans has them (testing sources, not gated).
- Not tested in game.

## Size, hitboxes, the titan fight (0.92.0)

- `dagonzilla_size` 3.5 (was `dagonzilla_scale` 6.0; renamed so old configs take the new size).
- Its tail parts (sized already by `DagonBoss.onSize`, they share its type) are placed at its size by `compat/titanmixin/Dagonzilla(Evolved)PartsMixin`.
- Its walk cycle is stretched by its size (`Dagonzilla(Evolved)ModelMixin`, through `client/DagonRender.stretch`), so its steps match the ground it covers.
- The titan rules (`core/titan/Titans`, see `docs/bosses/TREMORZILLA_FIGHT.md`): leg hitboxes and footfalls (55, 70 Evolved), the armored hide
  with the spines its soft place (more while it charges or fires), 24 strain to break a leg. Its own Ben's Titans attacks are unchanged.
- The eyes scene (`tremor_awaken`) has no title, and its sounds are Ben's Titans' own (Dagonzilla's footfalls, charge, idle, roar).

## The harder fight (0.92.4)

`compat/benstitans/DagonAttacks`, on top of Ben's Titans' own AI (its beam, pulse, trample and blows are left as they are, made quicker):

- **Armor**: while it fires, Ben's Titans' beam (a plain mob attack) is struck again as `groidcinematics:titan_beam`, in
  `minecraft:bypasses_armor`; every pillar uses it too. Protection enchantments still count. Death message: "unmade by the light of".
- **Its own breath**: the charge fills twice as fast (four times Evolved), Evolved's wind-up runs ~30% quicker, its pulse comes back
  in half the time, and the beam is held on its target more tightly (8% a tick more, 20% Evolved). It hunts players within 200.
- **Evolved's stats**: +25% speed, +50% attack damage.
- **Rake** (both forms): its real beam driven into the ground ahead of it and dragged out at the target and 20 past (44 ticks, 30
  Evolved); Evolved, three rows of pillars burst along the line behind it.
- **Eruption** (Evolved): its beam straight down into the ground before it, held 56 ticks; eleven rings of pillars race out from where
  it went in (a ring every 2 ticks, 5 to 37 blocks), then a pillar under everyone within 90 every 3 ticks, aimed where they are
  going, with clusters around them. Each pillar is its own beam, drawn by Ben's Titans' renderer (`renderBeam`, its textures
  and end model, the same five passes as from its jaw; `client/DagonBolts` through `core/titan/client/TitanBolts`), 30 high and
  1.8 wide, rising in 3 ticks; it is marked 6 to 10 ticks before by a stub of the same beam on the ground, its flare growing. Its
  base gets Ben's Titans' own impact. 22 damage, thrown up. No particles of ours.
- **Hunt** (Evolved): a roar, then a line of pillars runs out from its feet after each player within 100, ringing them when it arrives.
- **Phase two** (`DagonAttacks.awaken`): the sky goes dark for everyone within 160, the ground shakes, slowed and thrown back within
  60, its roar over the pulse's fire, and three rings of pillars burst outward from it.
- Our moves (one every 1.5 to 3 s Evolved, 4.5 to 7.5 s first form) come only when it is not already in one of its own.
  `/groid dagon move rake|erupt|hunt`. Autoshot `dagonhard`.
- **Its jaw** (`titanmixin/DagonzillaMouthMixin`, `DagonzillaModelMouthMixin`): Ben's Titans placed the beam's start at its own size
  (7.5 up, 2.5 ahead on the server; the model's mouth on the client, drawn after our scaling was undone), so the beam came out
  about its legs. Both are scaled by `dagonzilla_size`.
- **Its tail** (`titanmixin/DagonzillaTailMixin`): the drawn tail is bent from a joint 4 blocks under the body's middle, unscaled,
  so it plunged into the ground behind its legs while the hitboxes lay out behind it. The joint is scaled; the drawn tail lies along
  its hitboxes. Checked side on and from behind with F3+B in a superflat world (autoshot `dagonhard`, world `titan_flat`).
