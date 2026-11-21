package com.groid.cinematics.memory.delve;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Bonds (docs/delve/BONDS.md): two foes of a set spawned together that fight as one machine. A bond is a {@link Def} (data) plus a {@link Verb}; nothing is
 * coded per bond. The mobs are never edited: a guard is steered by a goal added at spawn, a coat or a charge works through effects and the hurt event, a
 * carrier through riding. {@link #pairs} adds a bond's two foes to a squad; {@link Run} links them once they stand in the room and runs their verbs.
 */
public final class Bonds {
    private Bonds() {}

    public enum Verb { SCREEN, COAT, CHARGE, CARRY, TETHER, SPOT, RAISE, PACK, SHELTER, BATTERY, ANVIL, FUSE }

    /**
     * {@code guards}: the foe that does the verb (the screen, the coater, the charge source, the carrier); {@code wards}: the foe it acts on (the shot-behind,
     * the coated, the charged, the carried). {@code shell}: the block a coat or charge wears (a display entity riding the ward). {@code thorn}: what a coated
     * ward gives back to whoever strikes it (effect id and seconds). {@code rgb}: the tell's colour.
     */
    public record Def(String id, String theme, Verb verb, List<String> guards, List<String> wards, String shell, String thorn, int rgb) {}

    static final List<Def> DEFS = List.of(
            // Screen: the guard keeps itself on the line from you to its ward
            new Def("bulwark_line", "archaion", Verb.SCREEN, List.of("groidcinematics:deepslate_sentinel"), List.of("groidcinematics:wight"), "", "", 0x4aa8a0),
            new Def("shield_wall", "asterion", Verb.SCREEN, List.of("groidcinematics:aspis_twin_shield"), List.of("eeeabsmobs:immortal_archer"), "", "", 0xc8943a),
            new Def("sphere_wall", "dwemer", Verb.SCREEN, List.of("groidcinematics:mb_dwarven_sphere"), List.of("groidcinematics:bolt_thrower", "groidcinematics:pressure_junction", "groidcinematics:magma_watcher"), "", "", 0xd4a43c),
            new Def("barrow_line", "draugr", Verb.SCREEN, List.of("majruszsdifficulty:cursed_armor"), List.of("groidcinematics:mb_draugr_archer"), "", "", 0x7a8a9a),
            new Def("wither_wall", "sanctum", Verb.SCREEN, List.of("bygonenether:wither_skeleton_knight"), List.of("netherexp:vessel"), "", "", 0x59c9d8),
            new Def("sand_wall", "tomb", Verb.SCREEN, List.of("groidcinematics:sarcophagus_bearer"), List.of("crypticfoes:petrified"), "", "", 0xe0b84a),
            new Def("ferrous_wall", "magnetic", Verb.SCREEN, List.of("alexscaves:ferrouslime"), List.of("alexscaves:teletor", "opposing_force:volt"), "", "", 0xb06a8a),
            new Def("ice_wall", "frozen", Verb.SCREEN, List.of("cataclysm:aptrgangr"), List.of("groidcinematics:frost_seer"), "", "", 0x9ad8f0),
            new Def("ballista_nest", "stone_labyrinth", Verb.SCREEN, List.of("dungeonnowloading:hollow"), List.of("dungeonnowloading:ballista_golem"), "", "", 0x8a9a7a),
            // Coat: the coater wraps its ward in a layer for twelve seconds
            new Def("slime_coat", "toxic", Verb.COAT, List.of("groidcinematics:sm_potionslime"), List.of("alexscaves:gammaroach", "opposing_force:slug", "more_critters:amalgam"), "minecraft:slime_block", "minecraft:poison:4", 0x6ad23c),
            new Def("rime_cloak", "frozen", Verb.COAT, List.of("groidcinematics:sm_icewitch"), List.of("cataclysm:royal_draugr"), "minecraft:blue_ice", "minecraft:slowness:3", 0x9ad8f0),
            new Def("wrapped", "tomb", Verb.COAT, List.of("arkane_domains:mummy_cat_entity"), List.of("arkane_domains:reanimated"), "minecraft:white_wool", "minecraft:hunger:4", 0xe8e0c0),
            new Def("tuning", "archaion", Verb.COAT, List.of("groidcinematics:haunter"), List.of("groidcinematics:slated"), "minecraft:sculk", "minecraft:darkness:3", 0x4aa8a0),
            new Def("soul_shroud", "sanctum", Verb.COAT, List.of("netherexp:apparition"), List.of("bygonenether:corpor"), "minecraft:soul_sand", "minecraft:wither:3", 0x59c9d8),
            new Def("weld", "copper", Verb.COAT, List.of("groidcinematics:coppersmith"), List.of("groidcinematics:copper_reanimate"), "minecraft:waxed_copper_block", "minecraft:weakness:4", 0xd08a4a),
            // Charge: the source wraps its ward in a cage of current; the ward's next three hits arc
            new Def("shock_wrap", "magnetic", Verb.CHARGE, List.of("groidcinematics:shock_cube"), List.of("alexsmobs:rocky_roller", "groidcinematics:ferrous_hound", "alexscaves:boundroid"), "minecraft:iron_bars", "", 0x6ad8ff),
            new Def("coil_charge", "copper", Verb.CHARGE, List.of("groidcinematics:coil_wisp"), List.of("ydtwo:flame_construct"), "minecraft:iron_bars", "", 0xff9a4a),
            new Def("flame_rite", "draugr", Verb.CHARGE, List.of("groidcinematics:mb_flame_atronach"), List.of("groidcinematics:mb_infernal_draugr"), "minecraft:iron_bars", "", 0xff6a2a),
            // Carry: the carrier holds its ward and, near you, throws it
            new Def("wick", "toxic", Verb.CARRY, List.of("groidcinematics:blistered_brute"), List.of("alexscaves:nucleeper"), "", "", 0x6ad23c),
            new Def("diver", "archaion", Verb.CARRY, List.of("groidcinematics:brave"), List.of("groidcinematics:sm_darkcreeper"), "", "", 0x4aa8a0),
            new Def("snow_carry", "frozen", Verb.CARRY, List.of("cataclysm:aptrgangr"), List.of("groidcinematics:sm_snowcreeper"), "", "", 0x9ad8f0),
            new Def("barrel_roll", "toxic", Verb.CARRY, List.of("more_critters:amalgam"), List.of("dungeonsdelight:rotten_zombie"), "", "", 0x6ad23c),
            // the rest of docs/delve/BONDS.md (0.248.0)
            new Def("shriek_spotters", "archaion", Verb.SPOT, List.of("groidcinematics:shriekwing"), List.of("groidcinematics:wight"), "", "", 0x4aa8a0),
            new Def("watchers_lamp", "archaion", Verb.SPOT, List.of("alexscaves:watcher"), List.of("alexscaves:underzealot"), "", "", 0xe8e0a0),
            new Def("the_rite", "archaion", Verb.TETHER, List.of("groidcinematics:resonant_custodian"), List.of("alexscaves:corrodent"), "", "", 0x4aa8a0),
            new Def("the_song", "asterion", Verb.COAT, List.of("groidcinematics:bronze_cicada"), List.of("eeeabsmobs:immortal_knight"), "minecraft:gold_block", "minecraft:weakness:3", 0xc8943a),
            new Def("herd", "asterion", Verb.PACK, List.of("twilightforest:minotaur"), List.of("twilightforest:maze_slime"), "", "", 0xc8943a),
            new Def("sting_line", "asterion", Verb.FUSE, List.of("twilightforest:fire_beetle"), List.of("groidcinematics:maze_scorpion"), "", "", 0xff7a2a),
            new Def("harpy_battery", "asterion", Verb.BATTERY, List.of("groidcinematics:stymphalian_harpy"), List.of("eeeabsmobs:immortal_shaman"), "", "", 0xc8943a),
            new Def("executioners_table", "asterion", Verb.ANVIL, List.of("groidcinematics:antarchy_spit_bug"), List.of("eeeabsmobs:immortal_executioner"), "", "", 0x6ad23c),
            new Def("fume_gunners", "toxic", Verb.SHELTER, List.of("groidcinematics:sulfur_shellback"), List.of("groidcinematics:hazmat_trooper"), "", "", 0xc8d23c),
            new Def("contagion", "toxic", Verb.RAISE, List.of("skarrier_mobs:viruleon"), List.of("groidcinematics:nuclear_slime"), "", "", 0x6ad23c),
            new Def("fallout_swarm", "toxic", Verb.SPOT, List.of("groidcinematics:fallout_fly"), List.of("skarrier_mobs:gadlisk"), "", "", 0x6ad23c),
            new Def("sun_spotters", "tomb", Verb.SPOT, List.of("groidcinematics:antarchy_manticore"), List.of("cataclysm:koboleton"), "", "", 0xe0b84a),
            new Def("kobolediators_court", "tomb", Verb.PACK, List.of("cataclysm:kobolediator"), List.of("enemyexpansion:scorpion"), "", "", 0xe0b84a),
            new Def("gust_and_dust", "tomb", Verb.ANVIL, List.of("alexsmobs:guster"), List.of("groidcinematics:sm_desertspider"), "", "", 0xe0b84a),
            new Def("bombers_bearer", "tomb", Verb.FUSE, List.of("legendary_monsters:bomber"), List.of("groidcinematics:sarcophagus_bearer"), "", "", 0xe0b84a),
            new Def("battery_line", "copper", Verb.BATTERY, List.of("illageandspillage:chagrin_sentry"), List.of("groidcinematics:rod_sentry"), "", "", 0xd08a4a),
            new Def("fuse_train", "copper", Verb.FUSE, List.of("illageandspillage:beeper"), List.of("illageandspillage:poker"), "", "", 0xff9a4a),
            new Def("factory_line", "copper", Verb.RAISE, List.of("illageandspillage:factory"), List.of("groidcinematics:verdigris_mite"), "", "", 0x4ad0a0),
            new Def("oil_fire", "copper", Verb.FUSE, List.of("groidcinematics:mb_oil_engineer"), List.of("ydtwo:flame_construct"), "", "", 0xff6a2a),
            new Def("wolf_pack", "frozen", Verb.PACK, List.of("groidcinematics:sm_icyenderman"), List.of("twilightforest:winter_wolf"), "", "", 0x9ad8f0),
            new Def("frozen_chains", "frozen", Verb.TETHER, List.of("groidcinematics:shackled"), List.of("aquamirae:tortured_soul"), "", "", 0x9ad8f0),
            new Def("snow_spotters", "frozen", Verb.SPOT, List.of("groidcinematics:snowflake_spider"), List.of("cataclysm:elite_draugr"), "", "", 0x9ad8f0),
            new Def("moss_coat", "stone_labyrinth", Verb.COAT, List.of("skarrier_mobs:carniflore"), List.of("dungeonnowloading:garhold"), "minecraft:moss_block", "minecraft:poison:3", 0x8a9a7a),
            new Def("spawner_raise", "stone_labyrinth", Verb.RAISE, List.of("dungeonnowloading:spawner_carrier"), List.of("dungeonnowloading:scuttle"), "", "", 0x8a9a7a),
            new Def("gravel_anvil", "stone_labyrinth", Verb.ANVIL, List.of("groidcinematics:sm_gravelcreeper"), List.of("dungeonnowloading:garhold"), "", "", 0x8a9a7a),
            new Def("druids_roots", "stone_labyrinth", Verb.TETHER, List.of("twilightforest:skeleton_druid"), List.of("skarrier_mobs:zombiflore"), "", "", 0x4a9a3a),
            new Def("chaos_seal", "stone_labyrinth", Verb.BATTERY, List.of("dungeonnowloading:sealed_chaos"), List.of("dungeonnowloading:whimper"), "", "", 0x8a6ad8),
            new Def("polarity", "magnetic", Verb.ANVIL, List.of("groidcinematics:repulsor"), List.of("alexscaves:magnetron"), "", "", 0xb06a8a),
            new Def("lodestone_battery", "magnetic", Verb.BATTERY, List.of("groidcinematics:lodestone_shulker"), List.of("opposing_force:volt"), "", "", 0x6ad8ff),
            new Def("observer_spot", "magnetic", Verb.SPOT, List.of("eeeabsmobs:relic_observer"), List.of("opposing_force:dicer"), "", "", 0xff4a4a),
            new Def("imploder", "magnetic", Verb.FUSE, List.of("groidcinematics:sm_implodingcreeper"), List.of("alexscaves:magnetron"), "", "", 0xb06a8a),
            new Def("stampede_pack", "sanctum", Verb.PACK, List.of("netherexp:stampede"), List.of("netherexp:carcass"), "", "", 0x59c9d8),
            new Def("wex_chorus", "sanctum", Verb.BATTERY, List.of("bygonenether:wex"), List.of("netherexp:banshee"), "", "", 0x59c9d8),
            new Def("wraither_raise", "sanctum", Verb.RAISE, List.of("bygonenether:wraither"), List.of("netherexp:ecto_slab"), "", "", 0x59c9d8),
            new Def("wisper_spot", "sanctum", Verb.SPOT, List.of("skarrier_mobs:wisper"), List.of("netherexp:vessel"), "", "", 0x59c9d8),
            new Def("bellows_forge", "dwemer", Verb.COAT, List.of("groidcinematics:dwarven_bellows"), List.of("groidcinematics:crucible_guardian"), "minecraft:magma_block", "minecraft:mining_fatigue:3", 0xd4a43c),
            new Def("arc_line", "dwemer", Verb.TETHER, List.of("groidcinematics:arc_spider"), List.of("groidcinematics:arc_spider"), "", "", 0x6ad8ff),
            new Def("mimic_spring", "dwemer", Verb.CARRY, List.of("groidcinematics:brass_roller"), List.of("groidcinematics:coffer_mimic"), "", "", 0xd4a43c),
            new Def("steam_anvil", "dwemer", Verb.FUSE, List.of("groidcinematics:magma_watcher"), List.of("groidcinematics:pressure_junction"), "", "", 0xe8e8e8),
            new Def("spider_pack", "dwemer", Verb.PACK, List.of("groidcinematics:mb_dwarven_spider_guardian"), List.of("groidcinematics:mb_dwarven_spider"), "", "", 0xd4a43c),
            new Def("cairn_rite", "draugr", Verb.RAISE, List.of("groidcinematics:cairnbearer"), List.of("groidcinematics:mb_draugr"), "", "", 0x7a8a9a),
            new Def("scourge_pack", "draugr", Verb.PACK, List.of("groidcinematics:mb_draugr_scourge"), List.of("groidcinematics:mb_draugr"), "", "", 0x7a8a9a),
            new Def("wraith_spot", "draugr", Verb.SPOT, List.of("graveyard:wraith"), List.of("groidcinematics:mb_skeleton_warrior"), "", "", 0x7a8a9a),
            new Def("carried_dead", "draugr", Verb.CARRY, List.of("groidcinematics:mb_draugr_wight"), List.of("groidcinematics:mb_draugr"), "", "", 0x7a8a9a));

    static List<Def> of(String theme) {
        List<Def> out = new ArrayList<>();
        for (Def d : DEFS) if (d.theme().equals(theme)) out.add(d);
        return out;
    }

    private static void log(String f, Object... a) {
        if (System.getenv("GROID_BOND") != null) com.groid.cinematics.GroidCinematics.LOG.info("[bond] " + f, a);
    }

    // ---- spawning: a bond's two foes join a squad ----

    /**
     * The foes of {@code units} bonds of {@code theme}, each a guard and a ward (two foes), drawn from the bonds whose entities the set's table holds. How many fights
     * carry one: a third at depth 0, every fight by depth 6 (docs/delve/BONDS.md section 1); how many: one per 150 open cells, five at most.
     */
    static List<Director.Spawn> pairs(Theme theme, int depth, int cells, RandomSource r) {
        List<Director.Spawn> out = new ArrayList<>();
        String force = System.getenv("GROID_BOND");                                                // dev: this bond in every fight of its set
        if (force == null && r.nextDouble() >= Math.min(1.0, 0.33 + depth * 0.11)) return out;
        List<Def> pool = new ArrayList<>();
        for (Def d : of(theme.id())) if (has(theme, d.guards()) && has(theme, d.wards())) pool.add(d);
        if (force != null) pool.removeIf(d -> !d.id().equals(force));
        if (pool.isEmpty()) return out;
        int units = Math.max(1, Math.min(5, cells / 150));
        log("{} units of {} in {} cells", units, pool.stream().map(Def::id).toList(), cells);
        for (int i = 0; i < units; i++) {
            Def d = pool.get(r.nextInt(pool.size()));
            out.add(spawn(theme, pick(d.guards(), theme, r)));
            out.add(spawn(theme, pick(d.wards(), theme, r)));
        }
        return out;
    }

    private static boolean has(Theme t, List<String> ids) {
        for (Theme.Family f : t.families()) if (ids.contains(f.entity().toString())) return true;
        return false;
    }

    private static String pick(List<String> ids, Theme t, RandomSource r) {
        List<String> ok = new ArrayList<>();
        for (Theme.Family f : t.families()) if (ids.contains(f.entity().toString())) ok.add(f.entity().toString());
        return ok.get(r.nextInt(ok.size()));
    }

    private static Director.Spawn spawn(Theme t, String id) {
        Theme.Family fam = null;
        for (Theme.Family f : t.families()) if (f.entity().toString().equals(id)) fam = f;
        return new Director.Spawn(fam.entity(), fam.role(), Director.Variant.NONE, List.of(), false, false, false);
    }

    // ---- running: the links in one fight ----

    private static final String LEAN = "bond_lean", MARK = "bond_mark", COAT = "bond_coat", CHARGE = "bond_charge", EXPOSED = "bond_exposed";
    private static final Map<UUID, Link> LINKS = new ConcurrentHashMap<>();

    /** One live pair. */
    private static final class Link {
        final Def def;
        final Mob guard;
        Mob ward;
        int cool = 60, phase, until;
        boolean done, raised;
        @Nullable ServerPlayer p;
        @Nullable Vec3 corpse;
        @Nullable Display.BlockDisplay shell;
        final List<Goal> goals = new ArrayList<>();

        Link(Def def, Mob guard, Mob ward) {
            this.def = def;
            this.guard = guard;
            this.ward = ward;
        }
    }

    /** The links of one fight: made when a guard and a ward of a bond stand in the room, run every four ticks, broken when one of them falls. */
    static final class Run {
        private final ServerLevel level;
        private final Theme theme;
        private final java.util.function.Consumer<Mob> adopt;
        private final List<Link> links = new ArrayList<>();

        /** {@code adopt}: what the fight does with a mob a bond made (a raised foe joins the fight's count). */
        Run(ServerLevel level, Theme theme, java.util.function.Consumer<Mob> adopt) {
            this.level = level;
            this.theme = theme;
            this.adopt = adopt;
        }

        /** Each four ticks: link what is unlinked (every second), then run the verbs. {@code foes}: the mobs standing in the fight. */
        void tick(List<Mob> foes, ServerPlayer p, int t) {
            if (t % 20 == 0) link(foes);
            for (var it = links.iterator(); it.hasNext(); ) {
                Link l = it.next();
                l.p = p;
                boolean wardLost = !l.ward.isAlive() && !(l.def.verb() == Verb.RAISE && !l.raised && l.guard.isAlive());
                if (!l.guard.isAlive() || wardLost || l.done) {
                    breakUp(l);
                    it.remove();
                    continue;
                }
                switch (l.def.verb()) {
                    case SCREEN -> screen(l, p, t);
                    case COAT -> coat(l, p, t);
                    case CHARGE -> charge(l, p, t);
                    case CARRY -> carry(l, p, t);
                    case TETHER -> tether(l, p, t);
                    case SPOT -> spot(l, p, t);
                    case RAISE -> raise(l, p, t);
                    case PACK -> pack(l, p, t);
                    case SHELTER -> shelter(l, p, t);
                    case BATTERY -> battery(l, p, t);
                    case ANVIL -> anvil(l, p, t);
                    case FUSE -> fuse(l, p, t);
                }
            }
        }

        /** The fight is over or the floor is going: every shell gone, every steer off. */
        void end() {
            for (Link l : links) breakUp(l);
            links.clear();
        }

        /** Links one named pair now (dev: {@link #devSpawn}). */
        void pair(Def d, Mob g, Mob w) {
            add(d, g, w);
            links.get(links.size() - 1).cool = 0;
        }

        boolean live() {
            return !links.isEmpty();
        }

        private void add(Def d, Mob g, Mob w) {
            Link l = new Link(d, g, w);
            links.add(l);
            LINKS.put(g.getUUID(), l);
            LINKS.put(w.getUUID(), l);
            switch (d.verb()) {
                case SCREEN -> steer(l, g, x -> hold(x, 2.5, 3));
                case SHELTER -> {
                    steer(l, g, x -> hold(x, 2.5, 3));
                    steer(l, w, x -> x.phase == 0 ? behind(x) : null);
                }
                case TETHER -> steer(l, g, x -> beyond(x));
                case SPOT, ANVIL -> steer(l, g, x -> kite(x, x.guard, d.verb() == Verb.SPOT ? 15 : 12));
                case CARRY -> w.startRiding(g, true);
                default -> { }
            }
            log("linked {} : {} + {}", d.id(), g.getType().toShortString(), w.getType().toShortString());
            level.playSound(null, g.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.HOSTILE, 0.5f, 1.6f);
        }

        private void steer(Link l, Mob self, java.util.function.Function<Link, Vec3> where) {
            Steer s = new Steer(l, self, where);
            l.goals.add(s);
            self.goalSelector.addGoal(0, s);
        }

        // where a steered foe goes
        private static Vec3 flatDir(Vec3 from, Vec3 to) {
            Vec3 d = new Vec3(to.x - from.x, 0, to.z - from.z);
            return d.lengthSqr() < 1e-4 ? null : d.normalize();
        }

        /** Ahead of the ward on the line to you; null when you are within {@code engage} of the guard (it fights then). */
        private static Vec3 hold(Link l, double ahead, double engage) {
            if (l.p == null || l.guard.distanceToSqr(l.p) < engage * engage) return null;
            Vec3 d = flatDir(l.ward.position(), l.p.position());
            return d == null ? null : l.ward.position().add(d.scale(ahead));
        }

        /** Behind its guard, away from you: where a sheltered ward hides. */
        private static Vec3 behind(Link l) {
            if (l.p == null) return null;
            Vec3 d = flatDir(l.p.position(), l.guard.position());
            return d == null ? null : l.guard.position().add(d.scale(1.8));
        }

        /** Beyond you from the ward, so the line between them crosses you. */
        private static Vec3 beyond(Link l) {
            if (l.p == null) return null;
            Vec3 d = flatDir(l.ward.position(), l.p.position());
            if (d == null) return null;
            double len = Math.min(11, l.ward.position().distanceTo(l.p.position()) + 4);
            return l.ward.position().add(d.scale(len));
        }

        /** {@code r} blocks from you on the far side of {@code self}: a spotter or a puller keeps its distance. */
        private static Vec3 kite(Link l, Mob self, double r) {
            if (l.p == null) return null;
            Vec3 d = flatDir(l.p.position(), self.position());
            if (d == null || self.distanceToSqr(l.p) >= (r - 2) * (r - 2)) return null;
            return l.p.position().add(d.scale(r));
        }

        private void link(List<Mob> foes) {
            for (Def d : of(theme.id())) {
                for (Mob g : foes) {
                    if (!isOf(g, d.guards()) || bonded(g)) continue;
                    Mob best = null;
                    for (Mob w : foes) {
                        if (w == g || !isOf(w, d.wards()) || bonded(w)) continue;
                        if (best == null || w.distanceToSqr(g) < best.distanceToSqr(g)) best = w;
                    }
                    if (best != null) add(d, g, best);
                }
            }
        }

        private static boolean bonded(Mob m) {
            return LINKS.containsKey(m.getUUID());
        }

        private static boolean isOf(Mob m, List<String> ids) {
            ResourceLocation k = BuiltInRegistries.ENTITY_TYPE.getKey(m.getType());
            return ids.contains(k.toString());
        }

        /** A bond ends with a tell: the shell bursts, the steer is off, the survivor staggers. */
        private void breakUp(Link l) {
            LINKS.remove(l.guard.getUUID());
            LINKS.remove(l.ward.getUUID());
            for (Goal g : l.goals) {
                l.guard.goalSelector.removeGoal(g);
                l.ward.goalSelector.removeGoal(g);
            }
            l.goals.clear();
            l.ward.getPersistentData().remove(LEAN);
            unshell(l);
            l.ward.getPersistentData().remove(COAT);
            l.ward.getPersistentData().remove(CHARGE);
            l.guard.getPersistentData().remove(EXPOSED);
            if (l.ward.isPassenger() && l.ward.getVehicle() == l.guard) l.ward.stopRiding();
            if (l.guard.isAlive() != l.ward.isAlive()) {                                              // one fell: the other loses its footing
                Mob left = l.guard.isAlive() ? l.guard : l.ward;
                left.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2, false, false));
                level.sendParticles(ParticleTypes.CRIT, left.getX(), left.getY() + left.getBbHeight() * 0.6, left.getZ(), 10, 0.3, 0.3, 0.3, 0.2);
            }
        }

        // ---- screen ----

        /** The guard holds the line from you to its ward, two and a half blocks ahead of the ward, and fights only what comes within three of it. */
        private void screen(Link l, ServerPlayer p, int t) {
            Vec3 w = l.ward.position();
            if (t % 20 == 0) line(l, l.guard.position().add(0, 1, 0), w.add(0, 1, 0));
        }

        // ---- coat ----

        private void coat(Link l, ServerPlayer p, int t) {
            if (l.shell != null && (l.ward.getAbsorptionAmount() <= 0.01f || t > l.until)) {         // popped, or run out
                level.playSound(null, l.ward.blockPosition(), SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 1f, 0.6f);
                level.sendParticles(ParticleTypes.ITEM_SLIME, l.ward.getX(), l.ward.getY() + l.ward.getBbHeight() * 0.5, l.ward.getZ(), 16, 0.4, 0.4, 0.4, 0.1);
                unshell(l);
                l.ward.getPersistentData().remove(COAT);
                l.ward.setAbsorptionAmount(0);
                l.cool = t + 360;                                                                    // it recasts after eighteen seconds
                return;
            }
            if (l.shell == null && l.guard.distanceToSqr(l.ward) > 8 * 8 && l.guard.distanceToSqr(p) > 5 * 5) l.guard.getNavigation().moveTo(l.ward, 1.1);   // the coater keeps near the one it will coat
            if (l.shell == null && t >= l.cool && l.guard.distanceToSqr(l.ward) < 14 * 14 && l.ward.distanceToSqr(p) < 40 * 40) {
                float amount = 6 + l.ward.getMaxHealth() * 0.25f;
                l.ward.setAbsorptionAmount(amount);
                l.ward.getPersistentData().putString(COAT, l.def.thorn());
                l.until = t + 240;
                shell(l, 1.15f);
                level.playSound(null, l.ward.blockPosition(), SoundEvents.SLIME_BLOCK_PLACE, SoundSource.HOSTILE, 1f, 0.8f);
                line(l, l.guard.position().add(0, 1, 0), l.ward.position().add(0, 1, 0));
            }
            if (l.shell != null && t % 20 == 0) line(l, l.guard.position().add(0, 1, 0), l.ward.position().add(0, 1, 0));
        }

        // ---- charge ----

        /**
         * The source walks to its ward and wraps it for 1.2 s (it is exposed: a blow on it counts double) then lets go; the ward's next three blows arc. A new wrap
         * after twenty seconds.
         */
        private void charge(Link l, ServerPlayer p, int t) {
            int cd = l.ward.getPersistentData().getInt(CHARGE);
            if (l.phase == 0 && cd <= 0 && t >= l.cool && l.guard.distanceToSqr(p) < 40 * 40) {
                l.phase = 1;
                l.until = t + 24;
                l.guard.getNavigation().moveTo(l.ward, 1.4);
                l.guard.getPersistentData().putBoolean(EXPOSED, true);
                level.playSound(null, l.ward.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 0.8f, 1.8f);
            } else if (l.phase == 1) {
                l.guard.getNavigation().moveTo(l.ward, 1.4);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, l.ward.getX(), l.ward.getY() + l.ward.getBbHeight() * 0.5, l.ward.getZ(), 8, l.ward.getBbWidth() * 0.5, 0.4, l.ward.getBbWidth() * 0.5, 0.3);
                if (t >= l.until) {                                                                  // wrapped: the ward carries three charges
                    l.phase = 0;
                    l.guard.getPersistentData().remove(EXPOSED);
                    l.ward.getPersistentData().putInt(CHARGE, 3);
                    l.cool = t + 400;
                    shell(l, 1.2f);
                    level.playSound(null, l.ward.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 0.6f, 1.8f);
                }
            }
            if (l.shell != null && cd <= 0) unshell(l);                                              // the last charge spent: the cage is gone
            if (l.shell != null && t % 10 == 0)
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, l.ward.getX(), l.ward.getY() + l.ward.getBbHeight() * 0.5, l.ward.getZ(), 3, l.ward.getBbWidth() * 0.5, 0.5, l.ward.getBbWidth() * 0.5, 0.1);
        }

        // ---- carry ----

        /** Near you, the carrier winds up (a second: it stops, the dust rises) and throws what it holds; the bond then ends. A carrier that falls drops its ward stunned. */
        private void carry(Link l, ServerPlayer p, int t) {
            if (!l.ward.isPassenger()) {
                l.done = true;
                return;
            }
            double d2 = l.guard.distanceToSqr(p);
            if (l.phase == 0 && d2 < 11 * 11 && d2 > 4 * 4 && l.guard.hasLineOfSight(p) && t >= l.cool) {
                l.phase = 1;
                l.until = t + 20;
                l.guard.getNavigation().stop();
                level.playSound(null, l.guard.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1f, 1.4f);
            } else if (l.phase == 1) {
                l.guard.getNavigation().stop();
                l.guard.getLookControl().setLookAt(p, 60, 60);
                level.sendParticles(new DustParticleOptions(new Vector3f(((l.def.rgb() >> 16) & 255) / 255f, ((l.def.rgb() >> 8) & 255) / 255f, (l.def.rgb() & 255) / 255f), 1.2f),
                        l.guard.getX(), l.guard.getY() + l.guard.getBbHeight(), l.guard.getZ(), 4, 0.3, 0.3, 0.3, 0);
                if (t >= l.until) {
                    Mob thrown = l.ward;
                    thrown.stopRiding();
                    Vec3 v = p.position().subtract(thrown.position());
                    Vec3 flat = new Vec3(v.x, 0, v.z).normalize().scale(Math.min(1.5, 0.35 + Math.sqrt(v.x * v.x + v.z * v.z) * 0.11));
                    thrown.setDeltaMovement(flat.x, 0.55, flat.z);
                    thrown.hurtMarked = true;
                    thrown.setTarget(p);
                    level.playSound(null, thrown.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1f, 0.6f);
                    l.done = true;
                }
            }
        }

        // ---- tether ----

        /** A beam of current between the pair: it crosses you (the guard stands beyond you), hurts and slows when you stand in it, and snaps past fifteen blocks. */
        private void tether(Link l, ServerPlayer p, int t) {
            Vec3 a = l.guard.position().add(0, l.guard.getBbHeight() * 0.6, 0), b = l.ward.position().add(0, l.ward.getBbHeight() * 0.6, 0);
            if (a.distanceTo(b) > 15) {
                level.playSound(null, l.ward.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 1f, 0.7f);
                l.done = true;
                return;
            }
            line(l, a, b);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, a.x, a.y, a.z, 2, 0.2, 0.2, 0.2, 0.1);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, b.x, b.y, b.z, 2, 0.2, 0.2, 0.2, 0.1);
            if (t < l.cool) return;
            Vec3 c = p.position().add(0, 1, 0), ab = b.subtract(a);
            double k = Math.max(0, Math.min(1, c.subtract(a).dot(ab) / Math.max(1e-6, ab.lengthSqr())));
            if (a.add(ab.scale(k)).distanceTo(c) < 0.9) {
                p.hurt(level.damageSources().magic(), 3);
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1));
                level.playSound(null, p.blockPosition(), SoundEvents.CHAIN_HIT, SoundSource.HOSTILE, 1f, 1.4f);
                l.cool = t + 12;
            }
        }

        // ---- spot ----

        /** The spotter marks you while it can see you (a glow, a beam); marked, the ward's blows land a quarter harder. The mark outlasts the sight by four seconds. */
        private void spot(Link l, ServerPlayer p, int t) {
            if (l.guard.distanceToSqr(p) < 28 * 28 && l.guard.hasLineOfSight(p)) {
                p.getPersistentData().putLong(MARK, level.getGameTime() + 80);
                p.addEffect(new MobEffectInstance(MobEffects.GLOWING, 90, 0, false, false));
                line(l, l.guard.position().add(0, l.guard.getBbHeight() * 0.8, 0), p.position().add(0, 1, 0));
                l.guard.getLookControl().setLookAt(p, 60, 60);
                if (!l.ward.isPassenger() && l.ward.getTarget() == null) l.ward.setTarget(p);
            }
        }

        // ---- raise ----

        /** When the ward falls its raiser stoops over it for three seconds (soul fire on the body) and raises it again at half health, once. */
        private void raise(Link l, ServerPlayer p, int t) {
            if (l.ward.isAlive()) {
                l.corpse = l.ward.position();
                return;
            }
            if (l.raised || l.corpse == null) return;
            if (l.until == 0) {
                l.until = t + 60;
                l.guard.getNavigation().moveTo(l.corpse.x, l.corpse.y, l.corpse.z, 1.3);
            }
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, l.corpse.x, l.corpse.y + 0.3, l.corpse.z, 4, 0.3, 0.2, 0.3, 0.02);
            line(l, l.guard.position().add(0, 1, 0), l.corpse.add(0, 0.5, 0));
            if (t < l.until) return;
            l.raised = true;
            Mob m = (Mob) l.ward.getType().create(level);
            if (m == null) {
                l.done = true;
                return;
            }
            net.minecraft.nbt.CompoundTag tag = l.ward.saveWithoutId(new net.minecraft.nbt.CompoundTag());
            tag.remove("UUID");
            tag.putShort("DeathTime", (short) 0);
            tag.putShort("HurtTime", (short) 0);
            m.load(tag);
            m.setUUID(UUID.randomUUID());
            m.setHealth(Math.max(1f, m.getMaxHealth() * 0.5f));
            m.moveTo(l.corpse.x, l.corpse.y, l.corpse.z, l.ward.getYRot(), 0);
            level.addFreshEntity(m);
            m.setTarget(p);
            level.sendParticles(ParticleTypes.SOUL, l.corpse.x, l.corpse.y + 1, l.corpse.z, 24, 0.4, 0.8, 0.4, 0.05);
            level.playSound(null, m.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1f, 0.6f);
            l.ward = m;
            LINKS.put(m.getUUID(), l);
            adopt.accept(m);
        }

        // ---- pack ----

        /** The follower runs with its alpha (fast and hard while it lives and is near) and takes its alpha's target; the alpha's fall scatters it (breakUp). */
        private void pack(Link l, ServerPlayer p, int t) {
            if (l.guard.distanceToSqr(l.ward) < 26 * 26) {
                l.ward.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 30, 0, false, false));
                l.ward.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 30, 0, false, false));
                if (l.guard.getTarget() != null && t % 20 == 0) l.ward.setTarget(l.guard.getTarget());
            }
            if (t % 20 == 0) line(l, l.guard.position().add(0, 1, 0), l.ward.position().add(0, 1, 0));
        }

        // ---- shelter ----

        /** The ward hides behind its guard, unable to fire (its target cleared), for three seconds; then leans out for a second (glowing, a blow on it counts half again) and fires. */
        private void shelter(Link l, ServerPlayer p, int t) {
            if (l.until == 0) l.until = t + 60;
            if (l.phase == 0) {
                l.ward.setTarget(null);
                if (t >= l.until) {
                    l.phase = 1;
                    l.until = t + 24;
                    l.ward.getPersistentData().putBoolean(LEAN, true);
                    l.ward.addEffect(new MobEffectInstance(MobEffects.GLOWING, 26, 0, false, false));
                    l.ward.setTarget(p);
                    level.playSound(null, l.ward.blockPosition(), SoundEvents.CROSSBOW_LOADING_END, SoundSource.HOSTILE, 1f, 1f);
                }
            } else if (t >= l.until) {
                l.phase = 0;
                l.until = t + 60;
                l.ward.getPersistentData().remove(LEAN);
            }
        }

        // ---- battery ----

        /** Two shooters in rhythm: each is live for a second and a half while the other holds its fire; a note and a halo of its colour say whose turn it is. */
        private void battery(Link l, ServerPlayer p, int t) {
            boolean guardLive = (t / 30) % 2 == 0;
            Mob live = guardLive ? l.guard : l.ward, held = guardLive ? l.ward : l.guard;
            held.setTarget(null);
            if (live.getTarget() == null) live.setTarget(p);
            if (t % 30 < 4) level.playSound(null, live.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.HOSTILE, 1f, guardLive ? 0.8f : 1.2f);
            DustParticleOptions dust = new DustParticleOptions(new Vector3f(((l.def.rgb() >> 16) & 255) / 255f, ((l.def.rgb() >> 8) & 255) / 255f, (l.def.rgb() & 255) / 255f), 1.2f);
            level.sendParticles(dust, live.getX(), live.getY() + live.getBbHeight() + 0.4, live.getZ(), 5, 0.3, 0.1, 0.3, 0);
        }

        // ---- anvil ----

        /** The puller winds up for 1.2 s (a beam on you) and drags you to its brute (who is hastened); break its line of sight and the pull fails, brace behind a shield and it halves. */
        private void anvil(Link l, ServerPlayer p, int t) {
            double d2 = l.guard.distanceToSqr(p);
            if (l.phase == 0) {
                if (t >= l.cool && d2 > 6 * 6 && d2 < 26 * 26 && l.guard.hasLineOfSight(p) && l.ward.isAlive()) {
                    l.phase = 1;
                    l.until = t + 24;
                    level.playSound(null, l.guard.blockPosition(), SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.HOSTILE, 1f, 1.2f);
                }
                return;
            }
            line(l, l.guard.position().add(0, l.guard.getBbHeight() * 0.7, 0), p.position().add(0, 1, 0));
            if (t < l.until) return;
            l.phase = 0;
            if (!l.guard.hasLineOfSight(p)) {
                l.cool = t + 60;
                return;
            }
            Vec3 dir = l.ward.position().subtract(p.position()).multiply(1, 0, 1).normalize();
            double force = p.isBlocking() ? 0.55 : 1.25;
            p.setDeltaMovement(dir.x * force, 0.3, dir.z * force);
            p.hurtMarked = true;
            l.ward.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 1, false, false));
            l.ward.setTarget(p);
            level.playSound(null, p.blockPosition(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.HOSTILE, 1.2f, 0.7f);
            l.cool = t + 160;
        }

        // ---- fuse ----

        /** The guard runs to its ward and clamps on (both glow, a ring shrinks on the floor); a second and a half later they burst: the ring is a blast, the ward is fed (absorption, strength), the guard is spent. */
        private void fuse(Link l, ServerPlayer p, int t) {
            if (l.phase == 0) {
                if (l.ward.distanceToSqr(p) > 22 * 22) return;
                l.guard.getNavigation().moveTo(l.ward, 1.4);
                if (l.guard.distanceToSqr(l.ward) < 2.5 * 2.5) {
                    l.phase = 1;
                    l.until = t + 30;
                    l.guard.startRiding(l.ward, true);
                    l.guard.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, false, false));
                    l.ward.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, false, false));
                    level.playSound(null, l.ward.blockPosition(), SoundEvents.TNT_PRIMED, SoundSource.HOSTILE, 1f, 1.2f);
                }
                return;
            }
            l.ward.getNavigation().stop();
            double frac = Math.max(0.15, (l.until - t) / 30.0), r = 4.5;
            DustParticleOptions dust = new DustParticleOptions(new Vector3f(((l.def.rgb() >> 16) & 255) / 255f, ((l.def.rgb() >> 8) & 255) / 255f, (l.def.rgb() & 255) / 255f), 1.2f);
            for (int i = 0; i < 24; i++) {
                double a = i * Math.PI / 12;
                level.sendParticles(dust, l.ward.getX() + Math.cos(a) * r, l.ward.getY() + 0.15, l.ward.getZ() + Math.sin(a) * r, 1, 0, 0, 0, 0);
                level.sendParticles(dust, l.ward.getX() + Math.cos(a) * r * frac, l.ward.getY() + 0.15, l.ward.getZ() + Math.sin(a) * r * frac, 1, 0, 0, 0, 0);
            }
            if (t < l.until) return;
            l.guard.stopRiding();
            Vec3 c = l.ward.position();
            level.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y + 1, c.z, 3, 1, 0.5, 1, 0);
            level.playSound(null, l.ward.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.2f, 1.1f);
            if (p.position().distanceToSqr(c) < r * r) {
                p.hurt(level.damageSources().magic(), 7);
                Vec3 away = p.position().subtract(c).multiply(1, 0, 1).normalize();
                p.setDeltaMovement(away.x * 0.9, 0.45, away.z * 0.9);
                p.hurtMarked = true;
            }
            l.ward.setAbsorptionAmount(l.ward.getAbsorptionAmount() + 12);
            l.ward.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 160, 0, false, false));
            l.guard.kill();
            l.done = true;
        }

        // ---- shared ----

        private void shell(Link l, float grow) {
            unshell(l);
            Block b = BuiltInRegistries.BLOCK.get(new ResourceLocation(l.def.shell()));
            if (b == Blocks.AIR) return;
            Display.BlockDisplay d = EntityType.BLOCK_DISPLAY.create(level);
            if (d == null) return;
            float w = l.ward.getBbWidth() * grow, h = l.ward.getBbHeight() * grow;
            net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
            d.save(tag);
            net.minecraft.nbt.CompoundTag st = new net.minecraft.nbt.CompoundTag();
            st.putString("Name", l.def.shell());
            tag.put("block_state", st);
            net.minecraft.nbt.CompoundTag tr = new net.minecraft.nbt.CompoundTag();
            tr.put("scale", floats(w, h, w));
            tr.put("translation", floats(-w / 2, -(h - l.ward.getBbHeight()) / 2, -w / 2));
            tr.put("left_rotation", floats4());
            tr.put("right_rotation", floats4());
            tag.put("transformation", tr);
            tag.putFloat("view_range", 2f);
            d.load(tag);
            d.moveTo(l.ward.getX(), l.ward.getY(), l.ward.getZ());
            level.addFreshEntity(d);
            d.startRiding(l.ward, true);
            l.shell = d;
        }

        private static net.minecraft.nbt.ListTag floats(float a, float b, float c) {
            net.minecraft.nbt.ListTag t = new net.minecraft.nbt.ListTag();
            t.add(net.minecraft.nbt.FloatTag.valueOf(a));
            t.add(net.minecraft.nbt.FloatTag.valueOf(b));
            t.add(net.minecraft.nbt.FloatTag.valueOf(c));
            return t;
        }

        private static net.minecraft.nbt.ListTag floats4() {
            net.minecraft.nbt.ListTag t = new net.minecraft.nbt.ListTag();
            for (int i = 0; i < 3; i++) t.add(net.minecraft.nbt.FloatTag.valueOf(0));
            t.add(net.minecraft.nbt.FloatTag.valueOf(1));
            return t;
        }

        private void unshell(Link l) {
            if (l.shell != null) l.shell.discard();
            l.shell = null;
        }

        /** The bond's tell: a line of dust in its colour between the two. */
        private void line(Link l, Vec3 a, Vec3 b) {
            DustParticleOptions dust = new DustParticleOptions(new Vector3f(((l.def.rgb() >> 16) & 255) / 255f, ((l.def.rgb() >> 8) & 255) / 255f, (l.def.rgb() & 255) / 255f), 1f);
            double len = a.distanceTo(b);
            for (double s = 0; s < len; s += 0.6) {
                Vec3 q = a.lerp(b, s / len);
                level.sendParticles(dust, q.x, q.y, q.z, 1, 0, 0, 0, 0);
            }
        }
    }

    // ---- the steer ----

    /** A foe walks to a point its bond names (re-asked every five ticks); when the bond names none, its own goals act. */
    private static final class Steer extends Goal {
        private final Link l;
        private final Mob self;
        private final java.util.function.Function<Link, Vec3> where;
        private int repath;
        @Nullable private Vec3 at;

        Steer(Link l, Mob self, java.util.function.Function<Link, Vec3> where) {
            this.l = l;
            this.self = self;
            this.where = where;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (l.done || !l.ward.isAlive() || !self.isAlive()) return false;
            at = where.apply(l);
            return at != null;
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void tick() {
            if (--repath > 0 || at == null) return;
            repath = 5;
            if (self.position().distanceToSqr(at) > 1.5) self.getNavigation().moveTo(at.x, at.y, at.z, 1.15);
            else self.getNavigation().stop();
            if (l.p != null) self.getLookControl().setLookAt(l.p, 40, 40);
        }
    }

    // ---- dev: spawn a bond and force it (no delve, no theme, no fight) ----

    private static final class Dev {
        final Run run;
        final ServerPlayer p;
        final List<Mob> mobs;
        int t;

        Dev(Run run, ServerPlayer p, List<Mob> mobs) {
            this.run = run;
            this.p = p;
            this.mobs = mobs;
        }
    }

    private static final List<Dev> DEV = new ArrayList<>();

    /**
     * {@code /groid memory delve bond <id>}: the bond's guard and ward spawned {@code ahead} blocks in front of the player, linked at once, run against the player
     * until both are gone or two minutes pass. {@code id} "list" answers every bond id. Answers a line to show.
     */
    public static String devSpawn(ServerPlayer p, String id) {
        if (id.equals("list")) {
            StringBuilder b = new StringBuilder();
            for (Def d : DEFS) b.append(d.id()).append(' ').append(d.verb()).append(", ");
            return b.toString();
        }
        Def d = null;
        for (Def x : DEFS) if (x.id().equals(id)) d = x;
        if (d == null) return "no such bond";
        ServerLevel lv = p.serverLevel();
        Vec3 ahead = p.position().add(p.getLookAngle().multiply(1, 0, 1).normalize().scale(10));
        net.minecraft.core.BlockPos at = net.minecraft.core.BlockPos.containing(ahead);
        List<Mob> made = new ArrayList<>();
        Mob g = null, w = null;
        for (int i = 0; i < 2; i++) {
            String e = (i == 0 ? d.guards() : d.wards()).get(0);
            for (String c : i == 0 ? d.guards() : d.wards()) if (BuiltInRegistries.ENTITY_TYPE.containsKey(new ResourceLocation(c))) { e = c; break; }
            Director.Spawn sp = new Director.Spawn(new ResourceLocation(e), Theme.Role.MELEE, Director.Variant.NONE, List.of(), false, false, false);
            Mob m = Spawner.spawn(lv, at.offset(i * 3, 0, 0), sp, 0, null, false, p, Rating.Boost.NONE);
            if (m == null) return "could not spawn " + e + " (its mod is not loaded)";
            made.add(m);
            if (i == 0) g = m; else w = m;
        }
        Run run = new Run(lv, new Theme(d.theme(), d.theme(), List.of(), "", "", 0, List.of(), List.of(), null, new ResourceLocation("minecraft:stone"), null, null, null, null), m -> made.add(m));
        run.pair(d, g, w);
        DEV.add(new Dev(run, p, made));
        return "spawned " + d.id() + " (" + d.verb() + "): " + g.getType().toShortString() + " + " + w.getType().toShortString();
    }

    @SubscribeEvent
    public static void devTick(net.minecraftforge.event.TickEvent.ServerTickEvent e) {
        if (e.phase != net.minecraftforge.event.TickEvent.Phase.END || DEV.isEmpty()) return;
        for (var it = DEV.iterator(); it.hasNext(); ) {
            Dev d = it.next();
            d.t++;
            if (d.t % 4 == 0) {
                for (Mob m : d.mobs) if (m.isAlive() && m.getTarget() == null) m.setTarget(d.p);
                d.run.tick(d.mobs.stream().filter(Mob::isAlive).toList(), d.p, d.t);
            }
            if (d.t > 2400 || !d.run.live() && d.t > 40) {
                d.run.end();
                for (Mob m : d.mobs) if (m.isAlive()) m.discard();
                it.remove();
            }
        }
    }

    // ---- the hurt hooks ----

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void hurt(LivingHurtEvent e) {
        LivingEntity v = e.getEntity();
        if (v.level().isClientSide) return;
        Link l = LINKS.get(v.getUUID());
        if (l != null && v == l.guard && l.def.verb() == Verb.SCREEN && e.getSource().getEntity() instanceof LivingEntity by) {    // a blow from the front on a screen: a third gets through less
            Vec3 face = v.getLookAngle().multiply(1, 0, 1);
            Vec3 to = by.position().subtract(v.position()).multiply(1, 0, 1);
            if (face.lengthSqr() > 0.01 && to.lengthSqr() > 0.01 && face.normalize().dot(to.normalize()) > 0.4) e.setAmount(e.getAmount() * 0.67f);
        }
        if (v.getPersistentData().getBoolean(EXPOSED)) e.setAmount(e.getAmount() * 2f);
        if (v.getPersistentData().getBoolean(LEAN)) e.setAmount(e.getAmount() * 1.5f);                  // a sheltered ward leaning out
        if (v instanceof ServerPlayer sp && sp.getPersistentData().getLong(MARK) > sp.level().getGameTime() && e.getSource().getEntity() instanceof Mob am) {   // marked: the spotter's shooters hit a quarter harder
            Link la = LINKS.get(am.getUUID());
            if (la != null && la.def.verb() == Verb.SPOT && am == la.ward) e.setAmount(e.getAmount() * 1.25f);
        }                // a charge source mid-wrap: exposed
        String coat = v.getPersistentData().getString(COAT);
        if (!coat.isEmpty() && e.getSource().getEntity() instanceof LivingEntity by && by != v && e.getSource().getDirectEntity() == by) {   // a coat gives back to melee
            String[] f = coat.split(":");
            if (f.length == 3) {
                var fx = BuiltInRegistries.MOB_EFFECT.get(new ResourceLocation(f[0], f[1]));
                if (fx != null) by.addEffect(new MobEffectInstance(fx, Integer.parseInt(f[2]) * 20, 0));
            }
        }
        if (e.getSource().getEntity() instanceof Mob m && m.getPersistentData().getInt(CHARGE) > 0 && v != m) {   // a charged ward's blow arcs
            int left = m.getPersistentData().getInt(CHARGE) - 1;
            m.getPersistentData().putInt(CHARGE, left);
            e.setAmount(e.getAmount() + 3);
            ServerLevel lv = (ServerLevel) v.level();
            lv.sendParticles(ParticleTypes.ELECTRIC_SPARK, v.getX(), v.getY() + 1, v.getZ(), 30, 0.8, 0.8, 0.8, 0.5);
            lv.playSound(null, v.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 0.7f, 1.6f);
            for (LivingEntity n : lv.getEntitiesOfClass(LivingEntity.class, v.getBoundingBox().inflate(3.5), x -> x != v && x != m && x instanceof ServerPlayer)) n.hurt(lv.damageSources().magic(), 3);
        }
    }
}
