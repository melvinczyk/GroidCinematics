package com.groid.cinematics.added.kotm.lucimus;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;

/**
 * GROID: the Lucimus (Kaiju Calamity by kodyd): a flier whose 380 tick clock stops while a move holds it still, with a bite, a shove that heals it, a burst and falling stars. Standing strength
 * and resistance are the original's; the rider's roar is the same i_roar its stars open with. Not ported: taming, riding, the Holy Gate (only the Luna Shield item opened it), the theme.
 */
public class LucimusEntity extends KotmBeast {
    private int frozen;

    public LucimusEntity(EntityType<? extends LucimusEntity> type, Level level) {
        super(type, level);
        this.xpReward = 2023;
        this.moveControl = new FlyingMoveControl(this, 10, true);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.25D).add(Attributes.MAX_HEALTH, 1200.0D).add(Attributes.ARMOR, 15.0D).add(Attributes.ATTACK_DAMAGE, 30.0D)
                .add(Attributes.FOLLOW_RANGE, 112.0D).add(Attributes.KNOCKBACK_RESISTANCE, 5.0D).add(Attributes.ATTACK_KNOCKBACK, 6.0D).add(Attributes.FLYING_SPEED, 0.25D);
    }

    @Override
    protected PathNavigation createNavigation(Level world) {
        return new FlyingPathNavigation(this, world);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData data, CompoundTag tag) {
        SpawnGroupData d = super.finalizeSpawn(world, difficulty, reason, data, tag);
        LucimusPart part = LucimusReg.PART.get().create(level());
        if (part != null) {
            part.moveTo(getX(), getY(), getZ() - 1.0D, getYRot(), 0.0F);
            world.addFreshEntity(part);
        }
        return d;
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("orrery", () -> { LivingEntity t = getTarget(); if (t != null) orrery(t); });
        moves.put("bite", this::bite);
        moves.put("shove", this::shove);
        moves.put("burst", this::burst);
        moves.put("stars", this::stars);
    }

    /**
     * GROID: the constellation (docs/KOTM_OVERHAUL.md): high and far, and the stars fall for it. Five stars come down round the target and stay
     * as nodes; lines of light join them into a fence, then the figure closes on its middle. Break a node (three strokes beside it) and the figure
     * breaks and the Lucimus drops out of the sky: the opening. Its front tentacles seize, lift and feed. It fires into one gate and the beam
     * leaves another, beside the target. Enraged, the eclipse: the dark comes down, and only the ground a star lights does not burn.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(Attack.melee("bite", 9, 3, 60, 54, t -> { faceNow(t); bite(); }));
        a.add(Attack.melee("shove", 9, 2, 120, 96, t -> shove()));
        a.add(Attack.melee("burst", 9, 2, 80, 54, t -> burst()));
        a.add(Attack.melee("tentacles", 10, 6, 150, 68, this::tentacles));
        a.add(Attack.ranged("constellation", 6, 70, 7, 320, 60, this::constellation).when(t -> nodes.isEmpty()));
        a.add(Attack.ranged("gate", 10, 70, 6, 180, 64, this::gate));
        a.add(Attack.ranged("stars", 6, 60, 3, 240, 60, t -> stars()));
        a.add(Attack.ranged("orrery", 0, 60, 5, 420, 60, this::orrery));
        a.add(Attack.ranged("eclipse", 0, 70, 8, 500, 60, this::eclipse).when(t -> nodes.isEmpty()).rage());
    }

    private final List<com.groid.cinematics.added.kotm.fx.KotmPropEntity> nodes = new java.util.ArrayList<>();
    private final List<net.minecraft.world.entity.Entity> fence = new java.util.ArrayList<>();
    private int fallen, feeding;
    private float feedHarm;
    private double drift;

    @Override
    protected boolean brainFree() {
        return fallen <= 0 && feeding <= 0;
    }

    @Override
    protected boolean ownMovement() {
        return true;
    }

    /**
     * The orrery (k_orrery): three worlds set turning on the ground round where the target stood, at five, ten and fifteen blocks: the inner one
     * quick, the middle one the other way, the outer one slow. A world that rolls over you throws you out of its way, hard. For ten seconds; then
     * the three are drawn in to the middle and meet there in a burst of light. Read the spacing to cross the rings; be out before they meet.
     */
    private void orrery(LivingEntity t) {
        faceNow(t);
        play("k_orrery", 60);
        root(40);
        sound(SoundEvents.BEACON_POWER_SELECT, 5F, 0.5F);
        Vec3 c = new Vec3(t.getX(), KotmFx.groundY(level(), t.getX(), t.getY() + 2, t.getZ()), t.getZ());
        KotmFx.ring(this, c, 5, 40, palette());
        KotmFx.ring(this, c, 10, 40, palette());
        KotmFx.ring(this, c, 15, 40, palette());
        double[][] worlds = {{5, 0.075, 0}, {10, -0.045, 2.1}, {15, 0.028, 4.2}};      // radius, turn per tick, starting angle
        for (int w = 0; w < 3; w++) {
            double r0 = worlds[w][0], speed = worlds[w][1], a0 = worlds[w][2];
            int life = 240;
            java.util.Map<Integer, Integer> struck = new java.util.HashMap<>();
            after(20 + w * 6, () -> {
                level().playSound(null, c.x, c.y, c.z, SoundEvents.AMETHYST_CLUSTER_PLACE, net.minecraft.sounds.SoundSource.HOSTILE, 4F, 0.4F);
                KotmFx.prop(this, "lucimus_planet", c.add(Math.cos(a0) * r0, 2.2, Math.sin(a0) * r0), 3.4F, life).anim("orbit").fixedFacing(0, 0).tick(p -> {
                    int i = p.tickCount;
                    double pull = i < life - 40 ? 1 : Math.max(0, (life - i) / 40.0);       // drawn in over the last two seconds
                    double an = a0 + speed * i * (2 - pull), r = r0 * pull;
                    Vec3 at = c.add(Math.cos(an) * r, 2.2 + Math.sin(i * 0.1) * 0.3, Math.sin(an) * r);
                    p.setPos(at);
                    if (i % 4 == 0) server().sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 2, 0.8, 0.8, 0.8, 0.01);
                    for (LivingEntity v : KotmFx.around(level(), this, at, 2.6)) {
                        if (struck.getOrDefault(v.getId(), -99) > i - 20) continue;
                        struck.put(v.getId(), i);
                        if (!KotmFx.hit(this, v, dmg(20), false)) continue;
                        Vec3 out = new Vec3(v.getX() - c.x, 0, v.getZ() - c.z).normalize(), along = new Vec3(-Math.sin(an), 0, Math.cos(an)).scale(Math.signum(speed));
                        v.setDeltaMovement(out.add(along).normalize().scale(1.8).add(0, 0.7, 0));
                        v.hurtMarked = true;
                        level().playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_BLOCK_RESONATE, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.5F);
                    }
                }).end(p -> {
                    p.discard();
                    if (r0 != 5) return;                // one burst, from the inner world's end
                    KotmFx.blast(this, c.add(0, 1, 0), 7, dmg(40), false, palette());
                    KotmFx.shake(server(), c, 40, 1.4F, 14);
                    server().sendParticles(ParticleTypes.FLASH, c.x, c.y + 2, c.z, 2, 0, 0, 0, 0);
                    server().sendParticles(ParticleTypes.END_ROD, c.x, c.y + 2, c.z, 120, 1, 1, 1, 0.6);
                    level().playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE, net.minecraft.sounds.SoundSource.HOSTILE, 5F, 0.5F);
                });
            });
        }
    }

    /** A star brought down onto {@code at}: it falls for a second and a half and hangs there as a node. Three strokes beside a node break it, and with it whatever figure it is part of. */
    private com.groid.cinematics.added.kotm.fx.KotmPropEntity node(Vec3 at, int life) {
        double gy = KotmFx.groundY(level(), at.x, at.y + 1, at.z);
        int[] hp = {3};
        KotmFx.ring(this, new Vec3(at.x, gy, at.z), 2, 30, palette());
        var n = KotmFx.prop(this, "star_node", new Vec3(at.x, gy + 34, at.z), 2.6F, life).anim("fall").fixedFacing(0, 0);
        n.tick(p -> {
            if (p.tickCount <= 30) {
                p.setPos(at.x, gy + 1.8 + 32.2 * (1 - p.tickCount / 30.0) * (1 - p.tickCount / 30.0), at.z);
                if (p.tickCount == 30) {
                    p.anim("shine");
                    for (LivingEntity v : KotmFx.around(level(), this, p.position(), 3)) if (KotmFx.hit(this, v, dmg(18), false)) KotmFx.fling(v, p.position(), 0.8, 0.4);
                    level().playSound(null, at.x, gy, at.z, SoundEvents.AMETHYST_BLOCK_CHIME, net.minecraft.sounds.SoundSource.HOSTILE, 4F, 0.5F);
                    server().sendParticles(ParticleTypes.END_ROD, at.x, gy + 1.8, at.z, 30, 0.5, 0.5, 0.5, 0.2);
                }
                return;
            }
            for (LivingEntity v : KotmFx.around(level(), this, p.position(), 3)) {
                if (!(v.swinging && v.swingTime == 1)) continue;
                level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.AMETHYST_BLOCK_HIT, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 1.4F);
                if (--hp[0] <= 0) { shatter(p); return; }
            }
        });
        nodes.add(n);
        return n;
    }

    /** A node broken: the figure goes out, and the Lucimus falls to the ground and lies there four seconds, every blow counting half again. */
    private void shatter(com.groid.cinematics.added.kotm.fx.KotmPropEntity n) {
        server().sendParticles(ParticleTypes.END_ROD, n.getX(), n.getY(), n.getZ(), 60, 0.6, 0.6, 0.6, 0.4);
        level().playSound(null, n.getX(), n.getY(), n.getZ(), SoundEvents.GLASS_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 4F, 0.6F);
        clearFigure();
        if (!isAlive()) return;
        fallen = 80;
        play("sleep", 80);
        setNoGravity(false);
        sound(LucimusReg.ROAR.get(), 2F, 1.6F);
    }

    private void clearFigure() {
        for (var n : nodes) n.discard();
        nodes.clear();
        for (var f : fence) f.discard();
        fence.clear();
    }

    private void line(Vec3 a, Vec3 b, int ticks, float dps) {
        Vec3 d = b.subtract(a);
        float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F, pitch = (float) -(Mth.atan2(d.y, d.horizontalDistance()) * Mth.RAD_TO_DEG);
        fence.add(KotmFx.beam(this, 0, 0, 6, ticks, 0.5F, (float) d.length(), dmg(dps), 0, palette()).fixed(a, yaw, pitch));
    }

    /**
     * The constellation (its star roar): five stars fall in a ring nine blocks round the target. Two seconds on, light joins each to the next: a
     * fence that burns to cross. Five seconds after that the figure is drawn inside it, star to star, and its middle goes off.
     */
    private void constellation(LivingEntity t) {
        play("i_roar", 60);
        sound(LucimusReg.ROAR.get(), 1.0F, 0.5F);
        Vec3 c = t.position();
        double a0 = random.nextDouble() * Math.PI * 2;
        Vec3[] at = new Vec3[5];
        for (int i = 0; i < 5; i++) {
            double an = a0 + Math.PI * 2 * i / 5;
            at[i] = c.add(Math.cos(an) * 9, 0, Math.sin(an) * 9);
            int k = i;
            after(10 + i * 4, () -> node(at[k], 260));
        }
        after(66, () -> {
            if (nodes.size() < 5) return;
            for (int i = 0; i < 5; i++) line(nodes.get(i).position(), nodes.get((i + 1) % 5).position(), 190, 20);
            level().playSound(null, c.x, c.y, c.z, SoundEvents.BEACON_ACTIVATE, net.minecraft.sounds.SoundSource.HOSTILE, 5F, 1.4F);
        });
        after(170, () -> {
            if (nodes.size() < 5) return;
            for (int i = 0; i < 5; i++) line(nodes.get(i).position(), nodes.get((i + 2) % 5).position(), 60, 30);
            KotmFx.ring(this, c, 6, 40, palette());
        });
        after(210, () -> {
            if (nodes.size() < 5) return;
            KotmFx.blast(this, c, 6.5, dmg(44), false, palette());
            KotmFx.shake(server(), c, 40, 1.5F, 16);
        });
        after(256, this::clearFigure);
    }

    /**
     * The tentacles (k_seize: they close at 8): whoever is before it within nine blocks is seized, lifted before its jaws and fed on for two and a
     * half seconds: what it takes, it heals threefold. Thirty harm done to it while it feeds makes it let go.
     */
    private void tentacles(LivingEntity t) {
        faceNow(t);
        play("k_seize", 68);
        root(64);
        after(8, () -> {
            if (!t.isAlive() || distanceTo(t) - getBbWidth() * 0.5 > 9.5 || Math.abs(bearing(t)) > 70) return;
            feeding = 50;
            feedHarm = 0;
            sound(SoundEvents.SQUID_SQUIRT, 4F, 0.5F);
            for (int i = 0; i < 50; i++) {
                int k = i;
                after(i, () -> {
                    if (feeding <= 0 || !t.isAlive()) return;
                    Vec3 at = ahead(getBbWidth() * 0.5 + 3, 5 + Math.sin(k * 0.3) * 0.3, 0);
                    if (t instanceof net.minecraft.server.level.ServerPlayer sp) sp.connection.teleport(at.x, at.y, at.z, sp.getYRot(), sp.getXRot());
                    else t.setPos(at);
                    t.setDeltaMovement(Vec3.ZERO);
                    t.fallDistance = 0;
                    if (k % 10 == 5 && KotmFx.hit(this, t, dmg(5), true)) {
                        heal(dmg(5) * 3);
                        server().sendParticles(ParticleTypes.DAMAGE_INDICATOR, t.getX(), t.getY() + 1, t.getZ(), 6, 0.3, 0.3, 0.3, 0.1);
                        server().sendParticles(ParticleTypes.HEART, getX(), getY() + 8, getZ(), 2, 1, 1, 1, 0);
                    }
                    if (--feeding == 0) fling(t, 0, 0.3, 0);
                });
            }
        });
    }

    /**
     * The gate (k_gate): a gate opens before its jaws and another ten blocks from the target, to one side and above. It fires into the first;
     * the beam comes out of the second at the target, three times, each aimed afresh.
     */
    private void gate(LivingEntity t) {
        faceNow(t);
        play("k_gate", 64);
        root(60);
        Vec3 in = ahead(getBbWidth() * 0.5 + 5, 7, 0);
        double an = random.nextDouble() * Math.PI * 2;
        Vec3 out = t.position().add(Math.cos(an) * 10, 5, Math.sin(an) * 10);
        KotmFx.portal(this, in, 5, 62, false);
        KotmFx.portal(this, out, 5, 62, true);
        sound(SoundEvents.END_PORTAL_SPAWN, 2F, 1.4F);
        Vec3 mouth = ahead(getBbWidth() * 0.5 + 1, 7, 0);
        for (int i = 0; i < 3; i++) after(14 + i * 15, () -> {
            LivingEntity tt = getTarget();
            if (tt == null) return;
            Vec3 d = in.subtract(mouth);
            KotmFx.beam(this, 0, 0, 2, 12, 1.2F, (float) d.length(), 0, 0, palette()).fixed(mouth, (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F, 0);
            Vec3 aim = tt.getBoundingBox().getCenter().subtract(out);
            KotmFx.beam(this, 0, 0, 4, 12, 1.2F, (float) aim.length() + 6, dmg(60), 0, palette())
                    .fixed(out, (float) (Mth.atan2(aim.z, aim.x) * Mth.RAD_TO_DEG) - 90F, (float) -(Mth.atan2(aim.y, aim.horizontalDistance()) * Mth.RAD_TO_DEG));
            level().playSound(null, out.x, out.y, out.z, SoundEvents.ENDER_DRAGON_SHOOT, net.minecraft.sounds.SoundSource.HOSTILE, 4F, 0.6F);
        });
    }

    /**
     * The eclipse (its roar): the dark comes down for ten seconds and four stars fall round the target. From three seconds in, everyone not
     * standing within four and a half blocks of a star burns, once a second.
     */
    private void eclipse(LivingEntity t) {
        play("roar", 60);
        sound(LucimusReg.ROAR.get(), 2F, 0.4F);
        for (LivingEntity v : KotmFx.around(level(), this, t.position(), 60)) v.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 220, 0, false, false));
        double a0 = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < 4; i++) {
            double an = a0 + Math.PI / 2 * i, rr = 6 + random.nextDouble() * 6;
            Vec3 at = t.position().add(Math.cos(an) * rr, 0, Math.sin(an) * rr);
            after(6 + i * 5, () -> { var n = node(at, 210); KotmFx.ring(this, new Vec3(at.x, KotmFx.groundY(level(), at.x, at.y + 1, at.z), at.z), 4.5, 204, FxPalette.GOLD); });
        }
        for (int k = 60; k <= 200; k += 20) after(k, () -> {
            for (LivingEntity v : KotmFx.around(level(), this, t.position(), 60)) {
                boolean lit = nodes.stream().anyMatch(n -> n.position().subtract(v.position()).horizontalDistanceSqr() < 4.5 * 4.5);
                if (lit) continue;
                KotmFx.hit(this, v, dmg(8), true);
                v.setSecondsOnFire(2);
                server().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, v.getX(), v.getY() + 1, v.getZ(), 10, 0.3, 0.5, 0.3, 0.02);
            }
        });
        after(214, this::clearFigure);
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        boolean r = super.hurt(s, fallen > 0 ? amount * 1.5F : amount);
        if (r && feeding > 0 && !level().isClientSide && (feedHarm += amount) >= 30) {
            feeding = 0;
            play("no", 30);
            sound(SoundEvents.ENDER_DRAGON_HURT, 3F, 0.7F);
        }
        return r;
    }

    @Override
    public FxPalette palette() {
        return FxPalette.GOLD;
    }

    @Override
    protected String roarAnim() {
        return "i_roar";
    }

    @Override
    protected String defaultTexture() {
        return "lucitex_fixed";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (isInWaterOrBubble()) return "swim";
        if (onGround()) return moving ? "sneak" : "idle";
        return isAggressive() ? "fly" : "soaring";
    }

    @Override
    protected String deathAnim() {
        return "i_roar";
    }

    @Override
    protected String meleeAnim() {
        return "attack";
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.DROWN) || s.is(DamageTypes.EXPLOSION);
    }

    @Override
    protected void combatTick(LivingEntity target) {
        if (tickCount % 20 == 0) {
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 60, 2, false, false));
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 2, false, false));
        }
        if (tickCount % 10 == 0 && !isInWaterOrBubble()) carve(4, 7, 3.0F);
        nodes.removeIf(net.minecraft.world.entity.Entity::isRemoved);
        if (fallen > 0) {
            if (--fallen == 0) setNoGravity(true);
            root(1);
            return;
        }
        if (frozen > 0) {
            frozen--;
            root(1);
            return;
        }
        LivingEntity t = target != null && target.isAlive() ? target : null;
        if (t == null) {
            Vec3 v = getDeltaMovement();
            setDeltaMovement(v.x * 0.8, isAggressive() ? 0 : -0.3D, v.z * 0.8);
            return;
        }
        if (isRooted() || feeding > 0) return;
        // its stance: high and far, drifting slowly round the target; it comes down to nine blocks only for its jaws and tentacles
        boolean close = (tickCount / 200) % 3 == 2;
        double want = close ? 8 : 18, up = close ? 2 : 9;
        double d = Math.sqrt(distanceToSqr(t.getX(), getY(), t.getZ()));
        Vec3 away = new Vec3(getX() - t.getX(), 0, getZ() - t.getZ()).normalize(), side = new Vec3(-away.z, 0, away.x);
        Vec3 v = side.scale(0.08).add(away.scale(d < want - 2 ? 0.25 : d > want + 2 ? -0.35 : 0)).add(0, Mth.clamp((t.getY() + up - getY()) * 0.12, -0.3, 0.3), 0);
        getNavigation().stop();
        setDeltaMovement(v);
        faceSlow(t, 8);
    }

    private AABB around() {
        return new AABB(getX() - 10.0D, getY() - 5.0D, getZ() - 10.0D, getX() + 10.0D, getY() + 5.0D, getZ() + 10.0D);
    }

    private java.util.List<LivingEntity> inBox() {
        return level().getEntitiesOfClass(LivingEntity.class, around(), e -> e != this && !(e instanceof KotmBeast) && !(e instanceof LucimusPart) && !e.isSpectator() && e.isAlive());
    }

    /** attack2: 30 to the nearest within 12, 24 ticks in. */
    private void bite() {
        play("attack2", 45);
        frozen = 54;
        after(24, () -> {
            LivingEntity best = null;
            double bestD = Double.MAX_VALUE;
            for (LivingEntity l : foes(12.0D)) {
                if (l instanceof LucimusPart) continue;
                double d = l.distanceToSqr(this);
                if (d < bestD) {
                    bestD = d;
                    best = l;
                }
            }
            if (best == null) return;
            server().sendParticles(ParticleTypes.CRIT, best.getX(), best.getY() + 1.0D, best.getZ(), 20, 0.5D, 1.0D, 0.5D, 0.1D);
            best.hurt(hit(), 30.0F);
        });
    }

    /** attack3: throws all around it, 10 each, then springs back and heals 12. */
    private void shove() {
        play("attack3", 80);
        frozen = 96;
        for (LivingEntity t : inBox()) {
            double dx = t.getX() - getX(), dz = t.getZ() - getZ(), dist = Math.sqrt(dx * dx + dz * dz);
            if (dist == 0.0D) continue;
            t.hurt(hit(), 10.0F);
            fling(t, dx / dist * 2.5D, 0.6D, dz / dist * 2.5D);
        }
        setDeltaMovement(-getLookAngle().x * 1.2D, 0.4D, -getLookAngle().z * 1.2D);
        hurtMarked = true;
        setHealth(Math.min(getMaxHealth(), getHealth() + 12.0F));
    }

    /** attack2: 20 to all around it. */
    private void burst() {
        play("attack2", 45);
        frozen = 54;
        for (LivingEntity t : inBox()) {
            t.hurt(hit(), 20.0F);
            server().sendParticles(ParticleTypes.EXPLOSION, t.getX(), t.getY(), t.getZ(), 1, 0.3D, 0.3D, 0.3D, 0.01D);
        }
    }

    /** i_roar: three stars over each thing within 15, each falling from 36 to 40 up, within the next four seconds. */
    private void stars() {
        play("i_roar", 120);
        sound(LucimusReg.ROAR.get(), 1.0F, 0.5F);
        after(20, () -> server().sendParticles(ParticleTypes.CLOUD, getX(), getY(), getZ(), 20, 3.0D, 3.0D, 3.0D, 1.0D));
        for (LivingEntity t : foes(15.0D)) {
            if (t instanceof LucimusPart || t instanceof FallingStar) continue;
            for (int i = 0; i < 3; i++) {
                after(20 + random.nextInt(60), () -> LucimusReg.STAR.get().spawn(server(), BlockPos.containing(t.getX(), t.getY() + 36.0D + random.nextDouble() * 4.0D, t.getZ()), MobSpawnType.MOB_SUMMONED));
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return LucimusReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return SoundEvents.ENDER_DRAGON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return LucimusReg.ROAR.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        playSound(LucimusReg.WALK.get(), 0.15F, 1.0F);
    }
}
