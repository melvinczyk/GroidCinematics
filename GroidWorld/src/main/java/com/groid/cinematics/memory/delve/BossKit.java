package com.groid.cinematics.memory.delve;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * A boss or miniboss variant's own fight, on top of its mob's (docs/delve/ENCOUNTERS.md): its {@link Encounters.Move}s, drawn on the floor in its set's
 * {@link Element} before they land; its phases (new moves, aid, a ward, the room's hazard); its stagger windows; its bar. Server only: what the player sees is
 * particles, sounds, the bar and the title, all sent by the server, so every viewer sees the same fight. One move at a time; never the same twice running.
 *
 * <p>The language is the same for every boss: the element's telegraph particle marks where a blow will land and for how long (rings tighten, lines brighten),
 * the element's charge sound starts it, its burst and impact sound are the blow. A staggered boss glows, slows and takes half again as much.
 */
final class BossKit {
    interface Host {
        /** {@code n} of the set's foes called to the boss's side. */
        void adds(int n, BlockPos near);

        void say(ServerPlayer p, String s);
    }

    /** Tags: a staggered boss takes 1.5x ({@link DelveEvents}); a variant's id, for its skin ({@link DelveSkins}). */
    static final String EXPOSED = "delve_exposed";
    private static final UUID SPEED = UUID.nameUUIDFromBytes("delve:kit:speed".getBytes()), HP = UUID.nameUUIDFromBytes("delve:kit:hp".getBytes()),
            DMG = UUID.nameUUIDFromBytes("delve:kit:dmg".getBytes()), ARMOR = UUID.nameUUIDFromBytes("delve:kit:armor".getBytes()),
            ASPECT = UUID.nameUUIDFromBytes("delve:kit:aspect".getBytes());
    private static final int INTRO = 50, WARD_TIME = 600, STAGGER = 90;

    private enum Shape { CIRCLE, RING, LINE, FIELD, SAFE }

    /** A blow on its way: drawn from {@code from} until {@code arm}, then it lands (a field stays until {@code until}). */
    private record Strike(Shape shape, Vec3 at, @Nullable Vec3 to, double r, int from, int arm, int until, float dmg, double knock) {}

    private static final class Stone {
        final BlockPos pos;
        final BlockState was;
        final int max;
        int hp, hitAt = -99;
        @Nullable Entity label;

        Stone(BlockPos pos, BlockState was, int hp) {
            this.pos = pos;
            this.was = was;
            this.max = this.hp = hp;
        }
    }

    final Encounters.Variant v;
    final Element fx;
    final Mob mob;
    private final ServerLevel level;
    private final Floor.Chamber c;
    private final int depth;
    private final RandomSource r;
    private final Host host;
    @Nullable private final ServerBossEvent bar;
    private final List<Strike> strikes = new ArrayList<>();
    private final Set<Strike> hit = new HashSet<>();
    private final EnumSet<Encounters.Move> known = EnumSet.noneOf(Encounters.Move.class);
    private final List<Stone> stones = new ArrayList<>();
    private final List<Vec3> safe = new ArrayList<>();
    private int t, phase, every, nextMove = INTRO + 40, busyUntil, exposedUntil = -1, riteUntil = -1, wardUntil = -1, nextHazard = -1;
    private float riteFrom;
    /** An Aspect's pressure (Fight.BossRule): its moves hit {@code rage}x as hard and come {@code haste}x as often. */
    private float rage = 1f, haste = 1f;
    @Nullable private Encounters.Move last;
    private boolean hazard;

    BossKit(ServerLevel level, Floor.Chamber c, Mob mob, Encounters.Variant v, int depth, RandomSource r, Host host, ServerPlayer p, double strength, Rating.Boost boost) {
        this.level = level;
        this.c = c;
        this.mob = mob;
        this.v = v;
        this.fx = Encounters.element(v.element());
        this.depth = depth;
        this.r = r;
        this.host = host;
        this.every = Math.max(30, v.every());
        known.addAll(v.moves());
        mod(Attributes.MAX_HEALTH, HP, v.health() * strength * (1 + depth * 0.03) * boost.hp() - 1, AttributeModifier.Operation.MULTIPLY_TOTAL);
        mod(Attributes.ATTACK_DAMAGE, DMG, v.damage() * boost.dmg() - 1, AttributeModifier.Operation.MULTIPLY_TOTAL);
        mod(Attributes.MOVEMENT_SPEED, SPEED, v.speed() - 1, AttributeModifier.Operation.MULTIPLY_BASE);
        mod(Attributes.ARMOR, ARMOR, v.armor(), AttributeModifier.Operation.ADDITION);
        mob.setHealth(mob.getMaxHealth());
        mob.setCustomName(Component.literal(v.name()));
        mob.setCustomNameVisible(false);
        if (v.bar()) {
            bar = new ServerBossEvent(Component.literal(v.name()), fx.bar(), BossEvent.BossBarOverlay.NOTCHED_10);
            bar.addPlayer(p);
        } else bar = null;
        intro(p);
    }

    /** The boss's name across the screen, its roar and its element bursting round it; it holds still a moment before it fights. */
    private void intro(ServerPlayer p) {
        p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 50, 20));
        p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(v.title().isEmpty() ? (v.tier() == Encounters.Tier.BOSS ? "Boss" : "Miniboss") : v.title())
                .withStyle(ChatFormatting.GRAY)));
        p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(v.name()).withStyle(v.tier() == Encounters.Tier.BOSS ? ChatFormatting.GOLD : ChatFormatting.YELLOW)));
        mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, INTRO, 9, false, false));
        level.playSound(null, mob.blockPosition(), fx.roar(), SoundSource.HOSTILE, 2f, 0.8f);
        burst(mob.position().add(0, 0.2, 0), 3, 60);
    }

    // ---- the tick ----

    void tick(ServerPlayer p) {
        t++;
        if (!mob.isAlive()) return;
        if (bar != null) bar.setProgress(Mth.clamp(mob.getHealth() / mob.getMaxHealth(), 0, 1));
        if (t % 8 == 0) level.sendParticles(fx.aura(), mob.getX(), mob.getY() + mob.getBbHeight() * 0.5, mob.getZ(), 2, mob.getBbWidth() * 0.4, mob.getBbHeight() * 0.3, mob.getBbWidth() * 0.4, 0.01);
        if (t == INTRO) mob.setTarget(p);
        phases(p);
        ward(p);
        rite(p);
        stagger();
        if (hazard && t >= nextHazard) {
            nextHazard = t + 150 + r.nextInt(60);
            BlockPos b = near(p.blockPosition(), 3, 9);
            if (b != null) field(Vec3.atBottomCenterOf(b), 2.4, 30, 200, dmg() * 0.25f);
            level.playSound(null, p.blockPosition(), fx.hazard(), SoundSource.HOSTILE, 0.8f, 0.9f);
        }
        if (t >= nextMove && t >= busyUntil && wardUntil < 0 && riteUntil < 0 && exposedUntil < t && t > INTRO) move(p);
        strikes(p);
    }

    /** Health thresholds: each says itself, then changes the fight. */
    private void phases(ServerPlayer p) {
        if (phase >= v.phases().size()) return;
        Encounters.Phase ph = v.phases().get(phase);
        if (mob.getHealth() / mob.getMaxHealth() > ph.at()) return;
        phase++;
        strikes.clear();
        busyUntil = t + 30;
        nextMove = t + 50;
        level.playSound(null, mob.blockPosition(), fx.roar(), SoundSource.HOSTILE, 2f, 0.7f);
        burst(mob.position().add(0, 0.3, 0), 4, 80);
        if (!ph.say().isEmpty()) {
            p.connection.send(new ClientboundSetTitlesAnimationPacket(5, 40, 15));
            p.connection.send(new ClientboundSetTitleTextPacket(Component.empty()));
            p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(ph.say()).withStyle(ChatFormatting.RED)));
        }
        if (bar != null) bar.setName(Component.literal(v.name() + "  " + roman(phase + 1)));
        known.addAll(ph.moves());
        if (ph.every() > 0) every = ph.every();
        if (ph.speed() != 0) mod(Attributes.MOVEMENT_SPEED, SPEED, v.speed() - 1 + ph.speed(), AttributeModifier.Operation.MULTIPLY_BASE);
        if (ph.hazard()) {
            hazard = true;
            nextHazard = t + 60;
        }
        if (ph.adds() > 0) {
            level.playSound(null, mob.blockPosition(), fx.summon(), SoundSource.HOSTILE, 1.6f, 0.9f);
            host.adds(ph.adds(), mob.blockPosition());
        }
        if (ph.ward()) raiseWard(p);
    }

    private static String roman(int n) {
        return switch (n) {
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            default -> "I";
        };
    }

    // ---- moves ----

    private void move(ServerPlayer p) {
        List<Encounters.Move> can = new ArrayList<>(known);
        if (can.size() > 1 && last != null) can.remove(last);
        double d = mob.distanceTo(p);
        can.removeIf(m -> switch (m) {
            case SLAM -> d > 9;                                                                      // only when you are close: it punishes hugging
            case PULL, CHARGE, LANCE -> d > 22 || !mob.hasLineOfSight(p);
            case STORM -> c.low.size() < Plan.ROOMY;
            default -> false;
        });
        if (can.isEmpty()) {
            nextMove = t + 20;
            return;
        }
        Encounters.Move m = can.get(r.nextInt(can.size()));
        last = m;
        float dmg = dmg();
        level.playSound(null, mob.blockPosition(), fx.charge(), SoundSource.HOSTILE, 1.5f, 0.8f + r.nextFloat() * 0.3f);
        int end = t + 20;
        switch (m) {
            case NOVA -> {
                strikes.add(new Strike(Shape.RING, mob.position(), null, 11, t, t + 40, t + 40, dmg, 0.5));
                end = t + 40;
            }
            case LANCE -> {
                int n = phase == 0 ? 1 : 3;
                Vec3 at = mob.position(), aim = p.position().subtract(at).multiply(1, 0, 1).normalize();
                for (int i = 0; i < n; i++) {
                    double a = n == 1 ? 0 : (i - 1) * 0.35;
                    Vec3 dir = new Vec3(aim.x * Math.cos(a) - aim.z * Math.sin(a), 0, aim.x * Math.sin(a) + aim.z * Math.cos(a));
                    strikes.add(new Strike(Shape.LINE, at, at.add(dir.scale(16)), 1.3, t, t + 26 + i * 8, t + 26 + i * 8, dmg, 0.6));
                }
                end = t + 26 + n * 8;
            }
            case BARRAGE -> {
                int n = 3 + Math.min(3, phase + depth / 8);
                for (int i = 0; i < n; i++) {
                    Vec3 at = i == 0 ? p.position() : p.position().add(r.nextGaussian() * 3.5, 0, r.nextGaussian() * 3.5);
                    BlockPos b = BlockPos.containing(at);
                    if (i > 0 && !floor(b)) continue;
                    strikes.add(new Strike(Shape.CIRCLE, at, null, 2.3, t + i * 7, t + 30 + i * 7, t + 30 + i * 7, dmg * 0.8f, 0.5));
                }
                end = t + 30 + n * 7;
            }
            case SLAM -> {
                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 6, false, false));
                strikes.add(new Strike(Shape.CIRCLE, mob.position(), null, 5.5, t, t + 30, t + 30, dmg * 1.2f, 1.2));
                end = t + 34;
            }
            case FIELD -> {
                for (int i = 0; i < 3; i++) {
                    BlockPos b = near(p.blockPosition(), i == 0 ? 0 : 3, 8);
                    if (b != null) field(Vec3.atBottomCenterOf(b), 2.6, 24, 200, dmg * 0.25f);
                }
                end = t + 30;
            }
            case PULL -> {
                strikes.add(new Strike(Shape.CIRCLE, mob.position(), null, 5.5, t + 25, t + 48, t + 48, dmg * 1.1f, 1.2));
                pullAt = t + 25;
                end = t + 50;
            }
            case RITE -> {
                riteUntil = t + 90;
                riteFrom = mob.getHealth();
                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 90, 9, false, false));
                mob.setTarget(null);
                host.say(p, "Break the chant");
                end = t + 90;
            }
            case STORM -> {
                safe.clear();
                for (BlockPos b : spread(3, 8)) safe.add(Vec3.atBottomCenterOf(b));
                for (Vec3 s : safe) strikes.add(new Strike(Shape.SAFE, s, null, 3, t, t + 60, t + 60, 0, 0));
                strikes.add(new Strike(Shape.SAFE, Vec3.atBottomCenterOf(c.center), null, -1, t, t + 60, t + 60, dmg * 1.4f, 0.8));
                host.say(p, "Find a safe circle");
                end = t + 64;
            }
            case CHARGE -> {
                Vec3 at = mob.position(), to = p.position().add(p.position().subtract(at).multiply(1, 0, 1).normalize().scale(3));
                strikes.add(new Strike(Shape.LINE, at, to, 1.6, t, t + 28, t + 28, dmg * 1.1f, 1.0));
                chargeAt = t + 26;
                chargeTo = to;
                end = t + 34;
            }
        }
        busyUntil = end;
        nextMove = end + Math.round((every - Math.min(every / 2, depth * 2)) * haste);
    }

    private int pullAt = -1, chargeAt = -1;
    @Nullable private Vec3 chargeTo;

    /** An Aspect leans on the fight: moves hit {@code rage}x as hard, come {@code haste}x as far apart (below 1 is sooner); its own blows too. */
    public void pressure(float rage, float haste) {
        this.rage = rage;
        this.haste = haste;
        mod(Attributes.ATTACK_DAMAGE, ASPECT, rage - 1, AttributeModifier.Operation.MULTIPLY_TOTAL);
        mod(Attributes.MOVEMENT_SPEED, ASPECT, Math.min(0.3, 1 / haste - 1), AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    private float dmg() {
        return (float) ((4 + depth * 0.45) * v.damage() * (v.tier() == Encounters.Tier.BOSS ? 1.25 : 1) * rage);
    }

    private void field(Vec3 at, double rad, int warn, int life, float dmg) {
        strikes.add(new Strike(Shape.FIELD, at, null, rad, t, t + warn, t + warn + life, dmg, 0));
    }

    // ---- blows landing ----

    private void strikes(ServerPlayer p) {
        if (pullAt >= 0 && t >= pullAt) {
            pullAt = -1;
            if (mob.distanceToSqr(p) < 324 && mob.hasLineOfSight(p)) {
                Vec3 pull = mob.position().subtract(p.position()).normalize().scale(1.25).add(0, 0.3, 0);
                p.setDeltaMovement(pull);
                p.hurtMarked = true;
                fx.bite(p, 0.5f);
            }
            line(mob.position().add(0, 1, 0), p.position().add(0, 1, 0), fx.burst());
        } else if (pullAt >= 0 && t % 2 == 0) line(p.position().add(0, 1, 0), mob.position().add(0, 1, 0), fx.telegraph());
        if (chargeAt >= 0 && t >= chargeAt) {
            chargeAt = -1;
            if (chargeTo != null) {
                Vec3 d = chargeTo.subtract(mob.position());
                mob.setDeltaMovement(d.normalize().scale(Math.min(2.4, d.length() * 0.35)).add(0, 0.1, 0));
                mob.hurtMarked = true;
            }
        }
        for (Iterator<Strike> it = strikes.iterator(); it.hasNext(); ) {
            Strike s = it.next();
            if (t > s.until()) {
                it.remove();
                hit.remove(s);
                continue;
            }
            if (t < s.from()) continue;
            switch (s.shape()) {
                case CIRCLE -> circle(s, p);
                case RING -> ring(s, p);
                case LINE -> lane(s, p);
                case FIELD -> patch(s, p);
                case SAFE -> safe(s, p);
            }
        }
    }

    /** Where a ring will fall: its edge, closing in as the blow nears; then the burst. */
    private void circle(Strike s, ServerPlayer p) {
        if (t < s.arm()) {
            if (t % 2 == 0) {
                double left = (s.arm() - t) / (double) Math.max(1, s.arm() - s.from());
                outline(s.at(), s.r(), fx.telegraph(), 18);
                if (left < 0.5) outline(s.at(), s.r() * (1 - left), fx.telegraph(), 10);
            }
            return;
        }
        burst(s.at(), s.r(), (int) (12 * s.r()));
        level.playSound(null, BlockPos.containing(s.at()), fx.impact(), SoundSource.HOSTILE, 1.1f, 1f);
        if (inside(p, s.at(), s.r(), 2)) land(p, s, s.at());
    }

    private void ring(Strike s, ServerPlayer p) {
        double grown = s.r() * Mth.clamp((t - s.from()) / (double) (s.arm() - s.from()), 0, 1);
        if (t % 2 == 0)
            for (int k = 0; k < 28; k++) {
                double a = k * Math.PI * 2 / 28;
                level.sendParticles(fx.telegraph(), s.at().x + Math.cos(a) * grown, s.at().y + 0.2, s.at().z + Math.sin(a) * grown, 1, 0, 0.05, 0, 0);
            }
        double dx = p.getX() - s.at().x, dz = p.getZ() - s.at().z, dist = Math.sqrt(dx * dx + dz * dz), dy = p.getY() - s.at().y;
        if (Math.abs(dist - grown) < 0.9 && dy < 0.8 && dy > -1.6 && hit.add(s)) land(p, s, s.at());
        if (t == s.arm()) level.playSound(null, BlockPos.containing(s.at()), fx.impact(), SoundSource.HOSTILE, 0.8f, 1.3f);
    }

    private void lane(Strike s, ServerPlayer p) {
        Vec3 d = s.to().subtract(s.at());
        int n = Math.max(2, (int) (d.length() * 1.5));
        if (t < s.arm()) {
            if (t % 3 == 0) for (int k = 0; k <= n; k++) {
                Vec3 q = s.at().add(d.scale(k / (double) n));
                level.sendParticles(fx.telegraph(), q.x, q.y + 0.1, q.z, 1, 0.05, 0, 0.05, 0);
            }
            return;
        }
        for (int k = 0; k <= n; k += 2) {
            Vec3 q = s.at().add(d.scale(k / (double) n));
            level.sendParticles(fx.burst(), q.x, q.y + 0.4, q.z, 3, 0.2, 0.4, 0.2, 0.02);
        }
        level.playSound(null, BlockPos.containing(s.at().add(d.scale(0.5))), fx.impact(), SoundSource.HOSTILE, 1f, 1.1f);
        Vec3 me = p.position().subtract(s.at());
        double along = Mth.clamp(me.dot(d) / Math.max(0.01, d.lengthSqr()), 0, 1);
        if (me.subtract(d.scale(along)).lengthSqr() <= s.r() * s.r() && Math.abs(me.y - d.y * along) < 2.5) land(p, s, s.at().add(d.scale(along)).subtract(d.normalize()));
    }

    private void patch(Strike s, ServerPlayer p) {
        if (t < s.arm()) {
            if (t % 3 == 0) outline(s.at(), s.r(), fx.telegraph(), 14);
            return;
        }
        if (t % 4 == 0) level.sendParticles(fx.linger(), s.at().x, s.at().y + 0.15, s.at().z, 3, s.r() * 0.45, 0.05, s.r() * 0.45, 0.005);
        if (t % 10 == 0 && inside(p, s.at(), s.r(), 1.6)) {
            p.hurt(source(), s.dmg());
            fx.bite(p, 0.4f);
        }
    }

    /** The storm: safe circles shine; the rest of the room is drawn to strike, then struck. */
    private void safe(Strike s, ServerPlayer p) {
        if (s.r() > 0) {
            if (t < s.arm() && t % 2 == 0) {
                outline(s.at(), s.r(), ParticleTypes.END_ROD, 20);
                level.sendParticles(ParticleTypes.END_ROD, s.at().x, s.at().y + 0.5, s.at().z, 1, 0.1, 1.2, 0.1, 0.01);
            }
            return;
        }
        if (t < s.arm()) {
            if (t % 4 == 0 && !c.low.isEmpty()) for (int i = 0; i < 24; i++) {
                BlockPos b = c.low.get(r.nextInt(c.low.size()));
                if (!isSafe(Vec3.atBottomCenterOf(b))) level.sendParticles(fx.telegraph(), b.getX() + 0.5, b.getY() + 0.1, b.getZ() + 0.5, 1, 0.3, 0, 0.3, 0);
            }
            return;
        }
        if (!c.low.isEmpty()) for (int i = 0; i < 60; i++) {
            BlockPos b = c.low.get(r.nextInt(c.low.size()));
            if (!isSafe(Vec3.atBottomCenterOf(b))) level.sendParticles(fx.burst(), b.getX() + 0.5, b.getY() + 0.5, b.getZ() + 0.5, 2, 0.3, 0.4, 0.3, 0.02);
        }
        level.playSound(null, p.blockPosition(), fx.impact(), SoundSource.HOSTILE, 1.6f, 0.7f);
        if (!isSafe(p.position()) && c.holds(p.blockPosition())) land(p, s, mob.position());
        safe.clear();
    }

    private boolean isSafe(Vec3 at) {
        for (Vec3 s : safe) if (at.distanceToSqr(s.x, at.y, s.z) <= 9 && Math.abs(at.y - s.y) < 3) return true;
        return false;
    }

    private void land(ServerPlayer p, Strike s, Vec3 from) {
        if (p.isCreative() || p.isSpectator()) return;
        p.hurt(source(), s.dmg());
        fx.bite(p, 1f);
        if (s.knock() > 0) {
            Vec3 away = p.position().subtract(from).multiply(1, 0, 1);
            if (away.lengthSqr() < 1e-3) away = new Vec3(r.nextGaussian(), 0, r.nextGaussian());
            p.setDeltaMovement(p.getDeltaMovement().add(away.normalize().scale(0.6 * s.knock())).add(0, 0.35 * s.knock(), 0));
            p.hurtMarked = true;
        }
    }

    private DamageSource source() {
        return mob.isAlive() ? level.damageSources().mobAttack(mob) : level.damageSources().magic();
    }

    // ---- the chant: hurt it or it calls aid ----

    private void rite(ServerPlayer p) {
        if (riteUntil < 0) return;
        if (t % 3 == 0) {
            outline(mob.position(), 2.2, fx.telegraph(), 16);
            level.sendParticles(ParticleTypes.ENCHANT, mob.getX(), mob.getY() + mob.getBbHeight(), mob.getZ(), 8, 0.6, 0.4, 0.6, 0.6);
        }
        if (riteFrom - mob.getHealth() >= mob.getMaxHealth() * 0.06f) {
            riteUntil = -1;
            mob.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            expose(STAGGER);
            busyUntil = t + 10;
            return;
        }
        if (t >= riteUntil) {
            riteUntil = -1;
            level.playSound(null, mob.blockPosition(), fx.summon(), SoundSource.HOSTILE, 1.6f, 0.9f);
            host.adds(2 + depth / 6, mob.blockPosition());
            mob.setTarget(p);
        }
    }

    /** Staggered: it glows, it can barely move, and every blow lands half again as hard. */
    private void expose(int ticks) {
        exposedUntil = t + ticks;
        mob.addTag(EXPOSED);
        mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, ticks, 0, false, false));
        mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 4, false, false));
        mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, ticks, 2, false, false));
        level.playSound(null, mob.blockPosition(), SoundEvents.SHIELD_BREAK, SoundSource.HOSTILE, 1.6f, 0.6f);
        level.sendParticles(ParticleTypes.CRIT, mob.getX(), mob.getY() + mob.getBbHeight() * 0.7, mob.getZ(), 30, 0.6, 0.6, 0.6, 0.4);
        strikes.clear();
        if (bar != null) bar.setColor(BossEvent.BossBarColor.WHITE);
    }

    private void stagger() {
        if (exposedUntil >= 0 && t >= exposedUntil) {
            exposedUntil = -1;
            mob.removeTag(EXPOSED);
            if (bar != null) bar.setColor(fx.bar());
            nextMove = Math.max(nextMove, t + 20);
        } else if (exposedUntil > t && t % 6 == 0)
            level.sendParticles(ParticleTypes.CRIT, mob.getX(), mob.getY() + mob.getBbHeight() + 0.3, mob.getZ(), 4, 0.4, 0.1, 0.4, 0.1);
    }

    boolean exposed() {
        return exposedUntil > t;
    }

    // ---- the ward: wardstones round the room ----

    private void raiseWard(ServerPlayer p) {
        List<BlockPos> at = spread(3, 7);
        if (at.isEmpty()) return;
        int hp = 3 + depth / 6;
        for (BlockPos b : at) {
            Stone s = new Stone(b, level.getBlockState(b), hp);
            level.setBlock(b, fx.ward(), 3);
            CompoundTag lt = new CompoundTag();
            lt.putString("id", "minecraft:text_display");
            lt.putString("billboard", "center");
            lt.putInt("background", 0x55000000);
            s.label = EntityType.create(lt, level).orElse(null);
            if (s.label != null) {
                s.label.setPos(b.getX() + 0.5, b.getY() + 1.5, b.getZ() + 0.5);
                s.label.addTag(com.groid.cinematics.memory.MemoryRealm.TAG);
                level.addFreshEntity(s.label);
            }
            relabel(s);
            stones.add(s);
        }
        wardUntil = t + WARD_TIME;
        mob.addTag(Spawner.WARDED);
        strikes.clear();
        host.say(p, "Break the wardstones");
        level.playSound(null, mob.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 1.6f, 0.6f);
    }

    private void ward(ServerPlayer p) {
        if (wardUntil < 0) return;
        if (t % 6 == 0) for (Stone s : stones) if (s.hp > 0) line(Vec3.atCenterOf(s.pos).add(0, 0.6, 0), mob.position().add(0, mob.getBbHeight() * 0.6, 0), fx.telegraph());
        if (stones.stream().allMatch(s -> s.hp <= 0)) {
            dropWard();
            mob.hurt(level.damageSources().playerAttack(p), mob.getMaxHealth() * 0.04f);
            expose(STAGGER + 30);
        } else if (t >= wardUntil) {                                                               // too slow: the ward drinks back what it can, then lets go
            dropWard();
            mob.heal(mob.getMaxHealth() * 0.08f);
            level.sendParticles(ParticleTypes.HEART, mob.getX(), mob.getY() + mob.getBbHeight(), mob.getZ(), 8, 0.6, 0.4, 0.6, 0.1);
        }
    }

    private void dropWard() {
        wardUntil = -1;
        mob.removeTag(Spawner.WARDED);
        for (Stone s : stones) {
            if (s.hp > 0 && level.getBlockState(s.pos).is(fx.ward().getBlock())) level.setBlock(s.pos, s.was, 3);
            if (s.label != null) s.label.discard();
        }
        stones.clear();
    }

    private void relabel(Stone s) {
        if (s.label == null) return;
        CompoundTag tag = new CompoundTag();
        s.label.saveWithoutId(tag);
        tag.putString("text", Component.Serializer.toJson(Component.literal("Wardstone " + s.hp + "/" + s.max).withStyle(ChatFormatting.LIGHT_PURPLE)));
        s.label.load(tag);
    }

    /** A blow on a block: true when it was a wardstone (the blow is spent on it). */
    boolean strike(ServerPlayer p, BlockPos pos) {
        for (Stone s : stones) {
            if (!s.pos.equals(pos) || s.hp <= 0) continue;
            if (t - s.hitAt < 6) return true;
            s.hitAt = t;
            s.hp--;
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, fx.ward()), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 16, 0.3, 0.3, 0.3, 0.1);
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.BLOCKS, 1.2f, 0.7f);
            if (s.hp <= 0) {
                level.setBlock(pos, s.was, 3);
                if (s.label != null) s.label.discard();
                s.label = null;
                burst(Vec3.atCenterOf(pos), 1.2, 20);
            } else relabel(s);
            return true;
        }
        return false;
    }

    /** The fight is over or the floor goes: the bar, the stones, the tags. */
    void end() {
        dropWard();
        strikes.clear();
        if (bar != null) bar.removeAllPlayers();
        mob.removeTag(EXPOSED);
        mob.removeTag(Spawner.WARDED);
    }

    String label() {
        if (wardUntil >= 0) return "Break the wardstones " + stones.stream().filter(s -> s.hp > 0).count();
        if (exposed()) return "Staggered!";
        if (riteUntil >= 0) return "Break the chant";
        return v.name();
    }

    // ---- where things go ----

    /** Open floor {@code min}-{@code max} blocks from {@code from}, or null. */
    @Nullable
    private BlockPos near(BlockPos from, int min, int max) {
        for (int i = 0; i < 24 && !c.low.isEmpty(); i++) {
            BlockPos b = c.low.get(r.nextInt(c.low.size()));
            double d = b.distSqr(from);
            if (d >= min * min && d <= max * max && Math.abs(b.getY() - from.getY()) <= 3) return b;
        }
        return null;
    }

    /** {@code n} open spots well apart, on floor with room round them. */
    private List<BlockPos> spread(int n, int apart) {
        Set<BlockPos> floor = new HashSet<>(c.low);
        List<BlockPos> cells = new ArrayList<>(c.low);
        Collections.shuffle(cells, new java.util.Random(r.nextLong()));
        List<BlockPos> out = new ArrayList<>();
        for (BlockPos b : cells) {
            if (out.size() >= n) break;
            int open = 0;
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) if (floor.contains(b.offset(dx, 0, dz))) open++;
            if (open < 9 || b.distSqr(mob.blockPosition()) < 16) continue;
            boolean ok = true;
            for (BlockPos q : out) if (q.distSqr(b) < apart * apart) ok = false;
            if (ok) out.add(b);
        }
        return out;
    }

    private boolean floor(BlockPos b) {
        for (int dy = -2; dy <= 2; dy++) if (c.low.contains(b.offset(0, dy, 0))) return true;
        return false;
    }

    private static boolean inside(ServerPlayer p, Vec3 at, double r, double h) {
        double dx = p.getX() - at.x, dz = p.getZ() - at.z;
        return dx * dx + dz * dz <= r * r && Math.abs(p.getY() - at.y) < h;
    }

    // ---- drawing ----

    private void outline(Vec3 at, double rad, ParticleOptions kind, int points) {
        for (int k = 0; k < points; k++) {
            double a = k * Math.PI * 2 / points + t * 0.04;
            level.sendParticles(kind, at.x + Math.cos(a) * rad, at.y + 0.12, at.z + Math.sin(a) * rad, 1, 0, 0, 0, 0);
        }
    }

    private void burst(Vec3 at, double rad, int n) {
        level.sendParticles(fx.burst(), at.x, at.y + 0.4, at.z, n, rad * 0.4, 0.4, rad * 0.4, 0.04);
    }

    private void line(Vec3 a, Vec3 b, ParticleOptions kind) {
        Vec3 d = b.subtract(a);
        int n = Math.max(2, (int) (d.length() * 2));
        for (int k = 0; k <= n; k++) {
            Vec3 q = a.add(d.scale(k / (double) n));
            level.sendParticles(kind, q.x, q.y, q.z, 1, 0, 0, 0, 0);
        }
    }

    private void mod(net.minecraft.world.entity.ai.attributes.Attribute a, UUID id, double val, AttributeModifier.Operation op) {
        AttributeInstance in = mob.getAttribute(a);
        if (in == null) return;
        in.removeModifier(id);
        if (val != 0) in.addPermanentModifier(new AttributeModifier(id, "delve variant", val, op));
    }

    /** Unused-block guard for {@link Blocks}: keeps the import honest when a set names no wardstone. */
    static BlockState defaultWard() {
        return Blocks.CRYING_OBSIDIAN.defaultBlockState();
    }
}
