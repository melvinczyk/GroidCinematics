package com.groid.cinematics.compat.benstitans;

import com.github.alexthe666.citadel.animation.Animation;
import com.github.alexthe666.citadel.animation.IAnimatedEntity;
import net.mcreator.benstitans.DagonzillaEntity;
import net.mcreator.benstitans.DagonzillaEvolvedEntity;
import net.mcreator.benstitans.DagonzillaManualRegistry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Dagonzilla's fight, on top of Ben's Titans' own (its beam, pulse, trample and blows stay as it has them): its breath holds on its
 * target more tightly and goes through armor ({@link #BEAM}, in {@code minecraft:bypasses_armor}), at Ben's Titans' own pace. Every
 * move of ours is its beam too, so none comes while it breathes or for a long rest after any breath ({@link #REST}): the beam is its
 * big move, not every move.
 * Three moves of ours, each built on its real beam:
 * <ul>
 * <li><b>Rake</b> (both forms): the beam driven into the ground ahead of it and dragged out at the target and past them; Evolved,
 * the ground behind the line bursts in pillars of its light.</li>
 * <li><b>Eruption</b> (Evolved): it drives its beam straight down into the ground before it and holds it there; the light runs under
 * the ground and comes up everywhere: rings of pillars racing out from where the beam went in, and pillars under everyone it
 * hunts, again and again, each one marked only a moment before.</li>
 * </ul>
 * Every pillar is its own beam, drawn by Ben's Titans' renderer ({@code client.DagonBolts}); the mark before it is a stub of the
 * same beam on the ground.
 * <ul>
 * <li><b>Hunt</b> (Evolved): a roar, and lines of pillars run out from its feet after each player in reach and close round them.</li>
 * </ul>
 * Evolved is quicker and hits harder than the first form (its own stats raised here), rests less between breaths, and its pulse
 * comes back in half the time. Ben's Titans is not loaded without its classes being present: this is only registered by
 * {@link BenstitansCompat}.
 */
public final class DagonAttacks {
    /** Its breath, and the pillars: damage armor does not stop. */
    public static final ResourceKey<DamageType> BEAM = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics", "titan_beam"));
    private static final UUID EVO_SPEED = UUID.fromString("5b0e8d21-6c4f-4a39-9e17-2d8c3f6a1b40");
    private static final UUID EVO_DAMAGE = UUID.fromString("e83c1f50-2a9d-4b76-8d04-71f6c5b2a9e3");

    private enum Move {RAKE, ERUPT, HUNT}

    /** Ticks after any breath (its own or one of ours) before one of ours may start: first form, Evolved. */
    private static final int[] REST = {360, 220};

    private static final class State {
        @Nullable Move move;
        int t;
        int gcd = 100;
        /** When it last breathed (its own beam or ours): the game time. */
        long breathed = -1000;
        final int[] cd = new int[Move.values().length];
        Vec3 dir = Vec3.ZERO;
        @Nullable Vec3 at;
        double far;
        final Map<UUID, Vec3> seen = new java.util.HashMap<>();
    }

    private static final Map<LivingEntity, State> STATES = new WeakHashMap<>();

    private record Pillar(ServerLevel level, Vec3 at, long when, LivingEntity by, float dmg) {}

    private static final List<Pillar> PILLARS = new ArrayList<>();

    private DagonAttacks() {}

    // ------------------------------------------------------------------ the two bodies, one face

    /** Ben's Titans' two Dagonzillas share their whole beam and animation API but not a type: this is the part we drive. */
    private interface Body {
        boolean firing();

        void firing(boolean on);

        int charge();

        void charge(int c);

        Animation anim();

        int animTick();

        void anim(Animation a, int tick);

        Animation prepare();

        Animation roar();

        /** Its beam held on a point (Ben's Titans' beam struggle: it aims there and does not run out); null lets it go. */
        void hold(@Nullable Vec3 at);

        @Nullable Vec3 aim();

        void aim(Vec3 at);

        boolean wantsBreath();

        int pulseCooldown();

        void pulseCooldown(int t);
    }

    @Nullable
    private static Body body(LivingEntity e) {
        if (e instanceof DagonzillaEvolvedEntity d) return new Body() {
            public boolean firing() {return d.isFiring();}

            public void firing(boolean on) {
                d.setFiring(on);
                if (on) d.beamTime = 0;
            }

            public int charge() {return d.getCharge();}

            public void charge(int c) {d.setCharge(c);}

            public Animation anim() {return d.getAnimation();}

            public int animTick() {return d.getAnimationTick();}

            public void anim(Animation a, int tick) {
                d.setAnimation(a);
                d.setAnimationTick(tick);
            }

            public Animation prepare() {return DagonzillaEvolvedEntity.ANIMATION_PREPARE_BREATH;}

            public Animation roar() {return DagonzillaEvolvedEntity.ANIMATION_ROAR_2;}

            public void hold(@Nullable Vec3 at) {d.struggleTarget = at;}

            public Vec3 aim() {return d.beamServerTarget;}

            public void aim(Vec3 at) {d.beamServerTarget = at;}

            public boolean wantsBreath() {return d.wantsToUseBeam || d.wantsToUsePulse;}

            public int pulseCooldown() {return d.pulseCooldown;}

            public void pulseCooldown(int t) {d.pulseCooldown = t;}
        };
        if (e instanceof DagonzillaEntity d) return new Body() {
            public boolean firing() {return d.isFiring();}

            public void firing(boolean on) {
                d.setFiring(on);
                if (on) d.beamTime = 0;
            }

            public int charge() {return d.getCharge();}

            public void charge(int c) {d.setCharge(c);}

            public Animation anim() {return d.getAnimation();}

            public int animTick() {return d.getAnimationTick();}

            public void anim(Animation a, int tick) {
                d.setAnimation(a);
                d.setAnimationTick(tick);
            }

            public Animation prepare() {return DagonzillaEntity.ANIMATION_PREPARE_BREATH;}

            public Animation roar() {return DagonzillaEntity.ANIMATION_ROAR_2;}

            public void hold(@Nullable Vec3 at) {d.struggleTarget = at;}

            public Vec3 aim() {return d.beamServerTarget;}

            public void aim(Vec3 at) {d.beamServerTarget = at;}

            public boolean wantsBreath() {return d.wantsToUseBeam || d.wantsToUsePulse;}

            public int pulseCooldown() {return d.pulseCooldown;}

            public void pulseCooldown(int t) {d.pulseCooldown = t;}
        };
        return null;
    }

    static DamageSource beam(ServerLevel level, @Nullable LivingEntity by) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(BEAM), by);
    }

    private static SoundEvent sound(String id) {
        SoundEvent e = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("benstitans", id));
        return e != null ? e : SoundEvents.GENERIC_EXPLODE;
    }

    // ------------------------------------------------------------------ armor

    /** Its breath goes through armor: Ben's Titans hurts with a plain mob attack, so while it fires that blow is struck again as ours. */
    @SubscribeEvent
    public static void onAttack(LivingAttackEvent event) {
        if (!(event.getSource().getEntity() instanceof LivingEntity by) || !DagonBoss.isDagon(by) || !event.getSource().is(DamageTypes.MOB_ATTACK)) return;
        if (!(by.level() instanceof ServerLevel level) || DagonBoss.isDagon(event.getEntity())) return;
        Body b = body(by);
        if (b == null || !b.firing()) return;
        event.setCanceled(true);
        LivingEntity v = event.getEntity();
        if (v.hurt(beam(level, by), event.getAmount())) {
            Vec3 out = v.position().subtract(by.position()).multiply(1, 0, 1).normalize();
            v.push(out.x * 0.6, 0.3, out.z * 0.6);
            v.hurtMarked = true;
        }
    }

    // ------------------------------------------------------------------ every tick

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        for (LivingEntity m : new ArrayList<>(DagonBoss.TRACKED)) {
            if (m.level() != level || !m.isAlive() || m.isRemoved()) continue;
            Body b = body(m);
            if (b != null) tick(level, m, b);
        }
        pillars(level);
    }

    private static void tick(ServerLevel level, LivingEntity m, Body b) {
        boolean evo = DagonBoss.isEvolved(m);
        State s = STATES.computeIfAbsent(m, k -> new State());
        if (m.tickCount % 100 == 0 && evo) stats(m);
        // its own breath at Ben's Titans' own pace (its charge is not hurried); Evolved's wind-up runs quicker, its pulse comes back sooner
        if (evo && s.move == null && b.anim() == b.prepare() && b.animTick() > 46 && b.animTick() < 110) b.anim(b.prepare(), b.animTick() + 1);
        if (evo && b.pulseCooldown() > 0) b.pulseCooldown(b.pulseCooldown() - 1);
        if (b.firing()) {
            if (!net.minecraftforge.fml.loading.FMLEnvironment.production && level.getGameTime() - s.breathed > 1)   // dev: how often it breathes
                com.groid.cinematics.GroidCinematics.LOG.info("[dagon] its own beam");
            s.breathed = level.getGameTime();
        }
        LivingEntity target = m instanceof net.minecraft.world.entity.Mob mob ? mob.getTarget() : null;
        if ((target == null || !target.isAlive()) && m.tickCount % 20 == 0 && m instanceof net.minecraft.world.entity.Mob mob) {
            Player near = level.getNearestPlayer(m, 200);
            if (near != null && !near.isCreative() && !near.isSpectator()) mob.setTarget(near);
        }
        // its own beam (not ours) held on its target more tightly than Ben's Titans holds it
        if (s.move == null && b.firing() && b.aim() != null && target != null && target.isAlive())
            b.aim(b.aim().lerp(target.position().add(0, target.getBbHeight() * 0.5, 0), evo ? 0.2 : 0.08));
        for (int i = 0; i < s.cd.length; i++) if (s.cd[i] > 0) s.cd[i]--;
        if (com.groid.cinematics.core.titan.Titans.downed(m)) {
            if (s.move != null) stop(level, s, b, evo);
            return;
        }
        if (s.move != null) {
            run(level, m, b, s, target, evo);
            return;
        }
        if (s.gcd > 0) s.gcd--;
        if (s.gcd > 0 || target == null || !target.isAlive() || m.distanceTo(target) > 140) return;
        if (b.firing() || b.wantsBreath() || b.anim() != IAnimatedEntity.NO_ANIMATION) return;
        if (level.getGameTime() - s.breathed < REST[evo ? 1 : 0]) return;                              // its breath rests between breaths
        Move pick = pick(level, s, evo);
        if (pick == null) return;
        if (!net.minecraftforge.fml.loading.FMLEnvironment.production) com.groid.cinematics.GroidCinematics.LOG.info("[dagon] move {}", pick);
        s.move = pick;
        s.t = 0;
        run(level, m, b, s, target, evo);
    }

    @Nullable
    private static Move pick(ServerLevel level, State s, boolean evo) {
        List<Move> pool = new ArrayList<>();
        java.util.function.BiConsumer<Move, Integer> add = (mv, w) -> {
            if (s.cd[mv.ordinal()] <= 0) for (int i = 0; i < w; i++) pool.add(mv);
        };
        add.accept(Move.RAKE, 3);
        if (evo) {
            add.accept(Move.ERUPT, 3);
            add.accept(Move.HUNT, 3);
        }
        return pool.isEmpty() ? null : pool.get(level.random.nextInt(pool.size()));
    }

    /** Evolved's own stats raised: quicker on its feet, heavier blows. */
    private static void stats(LivingEntity m) {
        AttributeInstance speed = m.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getModifier(EVO_SPEED) == null)
            speed.addPermanentModifier(new AttributeModifier(EVO_SPEED, "Groid Dagonzilla Evolved", 0.25, AttributeModifier.Operation.MULTIPLY_TOTAL));
        AttributeInstance dmg = m.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dmg != null && dmg.getModifier(EVO_DAMAGE) == null)
            dmg.addPermanentModifier(new AttributeModifier(EVO_DAMAGE, "Groid Dagonzilla Evolved", 0.5, AttributeModifier.Operation.MULTIPLY_TOTAL));
    }

    /** Ends the move: the beam let go, the rest before the next. */
    private static void stop(ServerLevel level, State s, Body b, boolean evo) {
        b.hold(null);
        if (b.firing()) b.firing(false);
        if (s.move != null) s.cd[s.move.ordinal()] = switch (s.move) {
            case RAKE -> evo ? 160 : 260;
            case ERUPT -> 300;
            case HUNT -> 220;
        };
        s.move = null;
        s.at = null;
        s.breathed = level.getGameTime();
        s.gcd = evo ? 30 + level.random.nextInt(30) : 90 + level.random.nextInt(60);
    }

    /** Dev: start the named move now ({@code /groid dagon move}). False if the name is unknown or it is not a Dagonzilla. */
    static boolean force(LivingEntity m, String name) {
        Body b = body(m);
        if (b == null) return false;
        try {
            State s = STATES.computeIfAbsent(m, k -> new State());
            s.move = Move.valueOf(name.toUpperCase(java.util.Locale.ROOT));
            s.t = 0;
            if (m instanceof net.minecraft.world.entity.Mob mob && (mob.getTarget() == null || !mob.getTarget().isAlive()))
                m.level().getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(120), e -> !DagonBoss.isDagon(e) && e.isAlive() && !e.isSpectator()
                                && !(e instanceof Player p && p.isCreative()))
                        .stream().min(java.util.Comparator.comparingDouble(m::distanceToSqr)).ifPresent(mob::setTarget);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static void run(ServerLevel level, LivingEntity m, Body b, State s, @Nullable LivingEntity target, boolean evo) {
        int t = s.t++;
        boolean gone = target == null || !target.isAlive();
        switch (s.move) {
            case RAKE -> rake(level, m, b, s, target, gone, evo, t);
            case ERUPT -> erupt(level, m, b, s, target, gone, t);
            case HUNT -> hunt(level, m, b, s, t);
        }
    }

    /** Ahead of it on the ground, {@code d} blocks out along {@code dir}. */
    private static Vec3 ground(ServerLevel level, Vec3 from, Vec3 dir, double d) {
        Vec3 p = from.add(dir.scale(d));
        return new Vec3(p.x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(p.x), Mth.floor(p.z)), p.z);
    }

    private static Vec3 ground(ServerLevel level, Vec3 p) {
        return ground(level, p, Vec3.ZERO, 0);
    }

    private static Vec3 facing(LivingEntity m) {
        return Vec3.directionFromRotation(0, m.yBodyRot);
    }

    /** Its breath made ready, the real wind-up joined late so it fires {@code ticks} later. */
    private static void windUp(Body b, int ticks) {
        b.anim(b.prepare(), Math.max(0, 116 - ticks));
    }

    /** It fires (its wind-up should have; if it has not, it does now) and is held on {@code at}. */
    private static void burn(Body b, Vec3 at) {
        b.hold(at);
        if (!b.firing()) b.firing(true);
    }

    /**
     * The rake: its beam driven into the ground ahead of it and dragged out at the target and 20 blocks past them. Evolved drags
     * it faster, and the ground along the line bursts in pillars a moment after the beam has passed.
     */
    private static void rake(ServerLevel level, LivingEntity m, Body b, State s, @Nullable LivingEntity target, boolean gone, boolean evo, int t) {
        int charge = evo ? 22 : 34, drag = evo ? 30 : 44;
        if (t == 0) {
            windUp(b, charge);
            level.playSound(null, m.blockPosition(), sound(evo ? "evolved_charge_complete" : "dagonzilla_charge_complete"), SoundSource.HOSTILE, 8F, 1F);
        }
        if (t == charge - 1) {
            Vec3 to = gone ? m.position().add(facing(m).scale(40)) : target.position();
            s.dir = to.subtract(m.position()).multiply(1, 0, 1).normalize();
            s.far = Math.sqrt(to.subtract(m.position()).horizontalDistanceSqr()) + 20;
        }
        if (t < charge) return;
        int u = t - charge;
        if (u < drag) {
            double near = m.getBbWidth() * 0.6 + 4;
            Vec3 p = ground(level, m.position(), s.dir, Mth.lerp(u / (float) drag, near, Math.max(near + 12, s.far)));
            burn(b, p);
            if (evo && u % 2 == 0) {
                Vec3 side = new Vec3(-s.dir.z, 0, s.dir.x);
                pillar(level, p, 8, m, 20F);
                pillar(level, ground(level, p, side, 5), 11, m, 20F);
                pillar(level, ground(level, p, side, -5), 11, m, 20F);
            }
        }
        if (u >= drag + 4) stop(level, s, b, evo);
    }

    /**
     * The eruption (Evolved): it rears, and drives its beam straight down into the ground in front of it and holds it there; the
     * light runs under the ground and comes up: rings of pillars racing out from where it went in, then pillars under everyone it is
     * hunting, again and again, each marked only a moment before. It lets go after two and a half seconds of it.
     */
    private static void erupt(ServerLevel level, LivingEntity m, Body b, State s, @Nullable LivingEntity target, boolean gone, int t) {
        int charge = 30, hold = 56;
        if (t == 0) {
            windUp(b, charge);
            level.playSound(null, m.blockPosition(), sound("evolved_charge_complete"), SoundSource.HOSTILE, 8F, 0.8F);
        }
        if (t == charge - 1) s.at = ground(level, m.position(), facing(m), m.getBbWidth() * 0.6 + 6);
        if (t < charge || s.at == null) return;
        int u = t - charge;
        Vec3 c = s.at;
        if (u < hold) burn(b, c);
        if (u == 4) {
            level.playSound(null, c.x, c.y, c.z, sound("clash_detonation"), SoundSource.HOSTILE, 10F, 0.6F);
            com.groid.cinematics.gear.armor.power.Powers.shake(level, c, 90, 1.2F, 30);
        }
        // the rings: out from where it went in, one every two ticks
        if (u >= 8 && u < 30 && u % 2 == 0) {
            int k = (u - 8) / 2;
            double r = 5 + k * 3.2;
            int n = 6 + k * 2;
            double off = level.random.nextDouble() * Math.PI;
            for (int i = 0; i < n; i++) {
                double a = off + Math.PI * 2 * i / n;
                pillar(level, ground(level, c.add(Math.cos(a) * r, 0, Math.sin(a) * r)), 6, m, 22F);
            }
        }
        // then under everyone in reach, where they are going, every three ticks
        if (u >= 20 && u < hold && u % 3 == 0) {
            for (LivingEntity v : prey(level, m, 90)) {
                Vec3 at = ahead(s, v, 8);
                pillar(level, ground(level, at), 8, m, 22F);
                if (u % 9 == 0) for (int i = 0; i < 3; i++) {
                    double a = level.random.nextDouble() * Math.PI * 2, r = 3 + level.random.nextDouble() * 4;
                    pillar(level, ground(level, at.add(Math.cos(a) * r, 0, Math.sin(a) * r)), 10, m, 22F);
                }
            }
        }
        if (u >= hold) stop(level, s, b, true);
    }

    /** The hunt (Evolved): a roar, then lines of pillars run out from its feet after each player in reach, closing round them. */
    private static void hunt(ServerLevel level, LivingEntity m, Body b, State s, int t) {
        if (t == 0) {
            b.anim(b.roar(), 0);
            level.playSound(null, m.blockPosition(), sound("evolved_roar"), SoundSource.HOSTILE, 12F, 0.8F);
        }
        if (t >= 14 && t < 74 && t % 3 == 0) {
            int step = (t - 14) / 3;
            for (LivingEntity v : prey(level, m, 100)) {
                Vec3 to = ahead(s, v, 6).subtract(m.position()).multiply(1, 0, 1);
                double d = to.length();
                if (d < 1) continue;
                // the line runs out at three blocks a step and stays on them, then rings them
                double along = Math.min(d, m.getBbWidth() * 0.5 + 3 + step * 4.0);
                Vec3 p = ground(level, m.position(), to.scale(1 / d), along);
                pillar(level, p, 7, m, 20F);
                if (along >= d && step % 4 == 0) for (int i = 0; i < 6; i++) {
                    double a = Math.PI * 2 * i / 6 + step;
                    pillar(level, ground(level, v.position().add(Math.cos(a) * 4, 0, Math.sin(a) * 4)), 9, m, 20F);
                }
            }
        }
        if (t >= 84) stop(level, s, b, true);
    }

    /** Those it is fighting: players in reach (not creative or spectating), and its target. */
    private static List<LivingEntity> prey(ServerLevel level, LivingEntity m, double reach) {
        List<LivingEntity> out = new ArrayList<>();
        for (ServerPlayer p : level.players())
            if (!p.isCreative() && !p.isSpectator() && p.isAlive() && p.distanceToSqr(m) < reach * reach) out.add(p);
        if (m instanceof net.minecraft.world.entity.Mob mob && mob.getTarget() != null && mob.getTarget().isAlive() && !out.contains(mob.getTarget())
                && mob.getTarget().distanceToSqr(m) < reach * reach) out.add(mob.getTarget());
        return out;
    }

    /** Where {@code v} will be {@code ticks} from now at the pace it has kept (measured, since a player's motion is not on the server). */
    private static Vec3 ahead(State s, LivingEntity v, double ticks) {
        Vec3 was = s.seen.put(v.getUUID(), v.position());
        Vec3 pace = was == null ? Vec3.ZERO : v.position().subtract(was).multiply(1, 0, 1).scale(1 / 3.0);
        return v.position().add(pace.scale(ticks));
    }

    // ------------------------------------------------------------------ the pillars

    /** How tall and wide a pillar stands (its own beam, drawn by Ben's Titans' renderer: {@code client.DagonBolts}). */
    private static final float PILLAR_HEIGHT = 30F, PILLAR_WIDTH = 1.8F;

    /** A pillar of its beam up out of the ground at {@code at}, marked (a stub of the same beam) until {@code delay} ticks from now. */
    /** Ben's Titans' own attack damage for Dagonzilla Evolved: the number the pillars' damage was written against. */
    static final float REF_ATTACK = 45F;

    /** A pillar's written number times its live attack damage (the pack's datapack, Auto Leveling, Evolved's +50%) over {@link #REF_ATTACK}, never under once. */
    static float hit(LivingEntity by) {
        return Math.max(1F, (float) by.getAttributeValue(Attributes.ATTACK_DAMAGE) / REF_ATTACK);
    }

    static void pillar(ServerLevel level, Vec3 at, int delay, LivingEntity by, float dmg) {
        if (PILLARS.size() > 600) return;
        PILLARS.add(new Pillar(level, at, level.getGameTime() + delay, by, dmg));
        com.groid.cinematics.core.net.CineNetwork.TitanBolt.send(level, new com.groid.cinematics.core.net.CineNetwork.TitanBolt(
                com.groid.cinematics.core.titan.client.TitanBolts.DAGON, by.getId(), at.x, at.y, at.z, delay, PILLAR_WIDTH, PILLAR_HEIGHT, false));
    }

    private static void pillars(ServerLevel level) {
        if (PILLARS.isEmpty()) return;
        long now = level.getGameTime();
        int sounds = 0;
        for (Iterator<Pillar> it = PILLARS.iterator(); it.hasNext(); ) {
            Pillar p = it.next();
            if (p.level != level) continue;
            Vec3 c = p.at;
            if (now < p.when) continue;
            it.remove();
            // where it bursts out of the ground: Ben's Titans' own impact, as at the end of its beam
            send(level, DagonzillaManualRegistry.DAGONZILLA_EVOLVED_EXPLOSION, c.x, c.y + 0.5, c.z, 1, 0, 0, 0, 0);
            if (sounds++ < 3) level.playSound(null, c.x, c.y, c.z, sound("clash_detonation"), SoundSource.HOSTILE, 4F, 1.3F + level.random.nextFloat() * 0.4F);
            LivingEntity by = p.by.isRemoved() ? null : p.by;
            AABB box = new AABB(c.x - 2.2, c.y - 1, c.z - 2.2, c.x + 2.2, c.y + PILLAR_HEIGHT, c.z + 2.2);
            for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, box, v -> v.isAlive() && !DagonBoss.isDagon(v) && !(v instanceof Player pl && (pl.isCreative() || pl.isSpectator())))) {
                if (com.groid.cinematics.boss.BossScale.own(() -> v.hurt(beam(level, by), by == null ? p.dmg : p.dmg * hit(by)))) {
                    v.push(0, 1.1, 0);
                    v.hurtMarked = true;
                }
            }
        }
    }

    /** Particles seen from far off (a titan's fight is watched from a distance): forced to every player within 200 blocks. */
    private static void send(ServerLevel level, ParticleOptions type, double x, double y, double z, int n, double dx, double dy, double dz, double speed) {
        for (ServerPlayer p : level.players())
            if (p.distanceToSqr(x, y, z) < 200 * 200) level.sendParticles(p, type, true, x, y, z, n, dx, dy, dz, speed);
    }

    // ------------------------------------------------------------------ phase two

    /**
     * Evolved Dagonzilla stands where Dagonzilla fell: the sky goes dark for everyone near, the ground shakes, its roar, and three
     * rings of pillars burst out from it.
     */
    static void awaken(ServerLevel level, LivingEntity m) {
        Body b = body(m);
        if (b != null) b.anim(b.roar(), 0);
        stats(m);
        Vec3 c = m.position();
        level.playSound(null, m.blockPosition(), sound("thermonuclear_pulse_fire"), SoundSource.HOSTILE, 16F, 0.7F);
        level.playSound(null, m.blockPosition(), sound("evolved_roar"), SoundSource.HOSTILE, 16F, 0.6F);
        com.groid.cinematics.gear.armor.power.Powers.shake(level, c, 160, 2F, 60);
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || p.distanceToSqr(m) > 160 * 160) continue;
            p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 0));
            if (p.distanceToSqr(m) < 60 * 60) {
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                Vec3 out = p.position().subtract(c).multiply(1, 0, 1).normalize();
                p.push(out.x * 2.5, 0.8, out.z * 2.5);
                p.hurtMarked = true;
            }
        }
        double base = m.getBbWidth() * 0.6;
        for (int ring = 0; ring < 3; ring++) {
            double r = base + 8 + ring * 9;
            int n = 10 + ring * 6;
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2 * (i + ring * 0.5) / n;
                pillar(level, ground(level, c.add(Math.cos(a) * r, 0, Math.sin(a) * r)), 20 + ring * 8, m, 24F);
            }
        }
        State s = STATES.computeIfAbsent(m, k -> new State());
        s.gcd = 120;
    }
}
