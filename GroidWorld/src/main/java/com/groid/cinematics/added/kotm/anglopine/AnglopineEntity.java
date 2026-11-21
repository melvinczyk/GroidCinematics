package com.groid.cinematics.added.kotm.anglopine;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.KotmSig;
import com.groid.cinematics.added.kotm.KotmStrike;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Anglopine (KOTM Earth and Water by Kody P). The attack clock and the 10 second roll at tick 300 are the original's. Its clock only counted within reach for the hits, so the roll
 * is what reaches a player at range. Not ported: taming, riding, the rider's own roll key (its momentum roll is the same roll), sand healing, the spike drops, rival targets.
 */
public class AnglopineEntity extends KotmBeast {
    // GROID: its own colours for its effects (vfx/kotm/anglopine/, tools/gen_kotm_vfx.py)
    @Override
    public int vfxTint() { return 0xE8C77A; }

    @Override
    public int vfxTint2() { return 0x9CFFC8; }

    private static final EntityDataAccessor<Boolean> ROLLING = SynchedEntityData.defineId(AnglopineEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int ROLL_TICKS = 120;
    private static final double ROLL_SPEED = 0.62D;

    private int rollTime;
    private int roarCooldown;
    private boolean busy;

    public AnglopineEntity(EntityType<? extends AnglopineEntity> type, Level level) {
        super(type, level);
        this.xpReward = 200;
        this.setMaxUpStep(3.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.MAX_HEALTH, 1000.0D).add(Attributes.ARMOR, 15.0D).add(Attributes.ATTACK_DAMAGE, 24.0D)
                .add(Attributes.FOLLOW_RANGE, 112.0D).add(Attributes.KNOCKBACK_RESISTANCE, 4.0D).add(Attributes.ATTACK_KNOCKBACK, 6.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ROLLING, false);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("quillstorm", () -> { LivingEntity t = getTarget(); if (t != null) quillstorm(t); });
        moves.put("spiral", () -> { LivingEntity t = getTarget(); if (t != null) spiral(t); });
        moves.put("antlion_pit", () -> { LivingEntity t = getTarget(); if (t != null) antlionPit(t); });
        moves.put("burst", this::burst);
        moves.put("flurry", this::flurry);
        moves.put("roll", this::startRoll);
        moves.put("roar", this::roar);
        moves.put("on_back", () -> { onBack = 80; play("k_onback", 80); root(80); });
    }

    /**
     * GROID: the lure in the dark (docs/beasts/KOTM.md): an ambush. Its roll sheds quills that stand in its track, and its roar fires every one
     * of them at the target; a roll that meets a wall throws it on its back (the opening). The lure: darkness, the beast unseen, two lights coming
     * on, one of them false (it beats quicker), and the pounce from the true one. It burrows and comes up under the target. Bristling, a blade
     * that strikes it is cut in half and costs the striker. Enraged, the bristle ends with its quills thrown all round.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(combo("quake", "g_quake", 0, 14, 7, 220, new double[] {0.5, 1.28, 2.06}, "quill_burst", true, 1.0F, KotmBeast.CROWD | KotmBeast.PUNISH));
        a.add(combo("bristle_rush", "g_bristle_rush", 0, 12, 6, 200, new double[] {0.5, 1.28, 2.36}, null, false, 1.0F, KotmBeast.PUNISH));
        a.add(breath("spine_ray", 14, 60, 7, 260, 34, 52, 1.5F, 2.0F, 2.2F));
        a.add(Attack.ranged("quillstorm", 5, 24, 3, 380, 76, this::quillstorm).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("spiral", 3, 14, 4, 280, 48, this::spiral).tag(KotmBeast.CROWD));
        a.add(blow("burst", 4, 40, burstStrike()));           // GROID 0.206: its quills thrown out all round it, a band of its own (it struck all within reach with no pose of its own)
        a.add(Attack.melee("flurry", 7, 3, 60, 71, this::stabs).when(t -> Math.abs(bearing(t)) < 50));
        a.add(Attack.melee("bristle", 9, 3, 200, 64, t -> bristle()).tag(KotmBeast.GUARD|KotmBeast.CROWD));
        a.add(Attack.ranged("roll", 8, 50, 6, 180, 30, t -> startRoll()).tag(KotmBeast.GAP));
        a.add(Attack.ranged("quill_call", 0, 60, 9, 80, 50, t -> quillCall()).when(t -> standing() >= 3).tag(KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("lure", 6, 40, 4, 320, 110, this::lure).tag(KotmBeast.GAP));
        a.add(Attack.ranged("burrow", 6, 44, 5, 200, 84, this::burrow).tag(KotmBeast.GAP));
        a.add(Attack.ranged("antlion_pit", 0, 30, 5, 360, 160, this::antlionPit).tag(KotmBeast.CROWD));
    }

    private final List<com.groid.cinematics.added.kotm.fx.KotmPropEntity> quills = new java.util.ArrayList<>();
    private int onBack, bristling, hidden;
    private boolean under;
    private Vec3 rollDir = Vec3.ZERO;

    @Override
    protected boolean brainFree() {
        return onBack <= 0 && !entityData.get(ROLLING) && hidden <= 0 && !under;
    }

    private int standing() {
        quills.removeIf(net.minecraft.world.entity.Entity::isRemoved);
        return quills.size();
    }

    /** A quill stood point up in the ground at {@code at}: it stays for 25 seconds, or until it is called. */
    private void shed(Vec3 at) {
        if (standing() >= 16) return;
        double gy = KotmFx.groundY(level(), at.x, at.y, at.z);
        quills.add((com.groid.cinematics.added.kotm.fx.KotmPropEntity) KotmFx.prop(this, "anglopine_quill", new Vec3(at.x, gy + 0.4, at.z), 1.6F, 500)
                .fixedFacing(random.nextFloat() * 360, 78 + random.nextFloat() * 20).anim("stand"));
        level().playSound(null, at.x, gy, at.z, SoundEvents.THORNS_HIT, net.minecraft.sounds.SoundSource.HOSTILE, 1.5F, 0.6F);
    }

    /** One quill sent point first at {@code to}: it strikes the first thing it meets and breaks on the ground. */
    private void loose(com.groid.cinematics.added.kotm.fx.KotmPropEntity q, Vec3 to, float damage) {
        Vec3 from = q.position().add(0, 0.8, 0);
        q.setPos(from);
        q.life(q.tickCount + 60);
        q.anim("fly").hit(1.0, (p, v) -> { if (KotmFx.hit(this, v, dmg(damage), true)) { KotmFx.fling(v, p.position(), 0.5, 0.2); p.discard(); } })
                .land(p -> {
                    server().sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, KotmFx.ground(level(), p.position())), p.getX(), p.getY() + 0.2, p.getZ(), 8, 0.3, 0.2, 0.3, 0.2);
                    p.discard();
                });
        Vec3 d = to.subtract(from);
        q.relaunch(d.normalize().scale(1.7));
    }

    /** The call (its roar: they go at 20): every quill standing in the field tears free and flies at the target, a tick apart. */
    private void quillCall() {
        fxOn("quills", 0, 0, 0).send();
        roar();
        root(40);
        after(20, () -> {
            int i = 0;
            for (var q : new java.util.ArrayList<>(quills)) {
                if (q.isRemoved()) continue;
                after(i++ * 2, () -> { LivingEntity t = getTarget(); if (t != null && !q.isRemoved()) loose(q, t.getBoundingBox().getCenter(), 14); });
            }
            quills.clear();
        });
    }

    /** Bristling (k_bristle, three seconds): half of every blow struck at it from close by is lost and the striker is pricked for 8. Enraged, it ends with twelve quills thrown all round. */
    private void bristle() {
        fxOn("bristle", 0, 0, 0).send();
        bristling = 60;
        play("k_bristle", 64);
        root(60);
        for (int i = 0; i < 5; i++) sound(SoundEvents.THORNS_HIT, 1.5F, 0.3F);
        if (enraged()) after(56, () -> {
            sound(SoundEvents.GENERIC_EXPLODE, 3F, 1.4F);
            for (int i = 0; i < 12; i++) {
                Vec3 d = Vec3.directionFromRotation(-6, i * 30F);
                var q = (com.groid.cinematics.added.kotm.fx.KotmPropEntity) KotmFx.prop(this, "anglopine_quill", position().add(0, 3, 0).add(d.scale(3)), 1.6F, 60);
                loose(q, q.position().add(d.scale(30)), 16);
            }
        });
    }

    /**
     * The lure (k_lure): the dark comes down on everyone near, and it is gone from sight. Two lights come on, one where it is, one across the
     * target from it, and both drift in. After four seconds it pounces from the true one. The false light beats quicker.
     */
    private void lure(LivingEntity t) {
        fx("lure", position().add(0, 5, 0)).send();
        hidden = 100;
        play("k_lure", 100);
        setInvisible(true);
        sound(SoundEvents.AMBIENT_CAVE.get(), 4F, 0.6F);
        for (LivingEntity v : KotmFx.around(level(), this, position(), 40)) v.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 130, 0, false, false));
        Vec3 off = position().subtract(t.position());
        for (int k = 0; k < 2; k++) {
            boolean real = k == 0;
            KotmFx.prop(this, "anglopine_lure", position().add(0, 5, 0), 2.0F, 100).anim(real ? "glow" : "false").tick(p -> {
                LivingEntity tt = getTarget();
                if (tt == null) return;
                Vec3 at = real ? ahead(2.5, 5.2, 0) : tt.position().subtract(position().subtract(tt.position())).add(0, 5.2, 0);     // the false one mirrors it through the target
                p.setPos(at);
                p.setYRot((float) (Mth.atan2(tt.getX() - at.x, tt.getZ() - at.z) * Mth.RAD_TO_DEG));
            });
        }
    }

    private void lureTick(LivingEntity t) {
        hidden--;
        if (t != null && hidden > 12 && distanceTo(t) > 7) {              // it creeps in, unseen
            faceNow(t);
            Vec3 d = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize().scale(0.16);
            setDeltaMovement(d.x, getDeltaMovement().y, d.z);
            hasImpulse = true;
        }
        if (hidden == 12 && t != null) {                                  // the pounce
            faceNow(t);
            Vec3 d = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ());
            double len = Math.min(18, Math.max(0, d.length() - 3));
            setDeltaMovement(d.normalize().scale(len / 6).add(0, 0.45, 0));
            hasImpulse = true;
            sound(AnglopineReg.ROAR.get(), 4F, 1.3F);
        }
        if (hidden == 6) setInvisible(false);
        if (hidden == 0) {
            setInvisible(false);
            play("attack2", 12);
            for (LivingEntity v : KotmFx.around(level(), this, position(), 6.5)) if (KotmFx.hit(this, v, dmg(36), true)) KotmFx.fling(v, position(), 1.4, 0.6);
            KotmFx.shake(server(), position(), 26, 1.0F, 10);
        }
    }

    /**
     * The burrow (k_burrow, then k_emerge): it digs itself under, the ground heaves along its way to the target for two seconds, and it comes up
     * beneath where the target stands by then, throwing it into the air.
     */
    private void burrow(LivingEntity t) {
        play("k_burrow", 26);
        root(80);
        sound(SoundEvents.GRAVEL_BREAK, 4F, 0.5F);
        Vec3[] mound = {position()};
        after(22, () -> { under = true; setInvisible(true); });
        for (int i = 0; i < 40; i++) after(22 + i, () -> {
            LivingEntity tt = getTarget();
            if (tt != null) {
                Vec3 d = new Vec3(tt.getX() - mound[0].x, 0, tt.getZ() - mound[0].z);
                mound[0] = mound[0].add(d.length() > 0.9 ? d.normalize().scale(0.9) : d);
            }
            double gy = KotmFx.groundY(level(), mound[0].x, getY(), mound[0].z);
            Vec3 m = new Vec3(mound[0].x, gy, mound[0].z);
            fx("burrow", position()).send();
            if (tickCount % 4 == 0) { level().playSound(null, m.x, m.y, m.z, SoundEvents.GRAVEL_STEP, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.5F); KotmFx.shake(server(), m, 12, 0.4F, 4); }
        });
        after(56, () -> KotmFx.ring(this, mound[0], 5, 8, palette()));
        after(64, () -> {
            double gy = KotmFx.groundY(level(), mound[0].x, getY() + 2, mound[0].z);
            teleportTo(mound[0].x, gy, mound[0].z);
            under = false;
            setInvisible(false);
            play("k_emerge", 28);
            Vec3 at = position();
            for (LivingEntity v : KotmFx.around(level(), this, at, 5.5)) if (KotmFx.hit(this, v, dmg(34), true)) fling(v, (v.getX() - at.x) * 0.2, 1.3, (v.getZ() - at.z) * 0.2);
            KotmFx.crater(server(), at, 3, 16);
            KotmFx.shake(server(), at, 30, 1.3F, 12);
            sound(SoundEvents.GENERIC_EXPLODE, 3F, 0.6F);
            for (int i = 0; i < 4; i++) shed(at.add(random.nextGaussian() * 4, 1, random.nextGaussian() * 4));
        });
    }

    /**
     * The antlion pit: it goes under where it stands and the ground round the target falls in: a funnel nine blocks across that drags everything
     * on it down toward the middle, where its mouth waits open with the lure hung over it (the `anglopine_maw`). The mouth snaps every second and
     * a half on whatever has slid into it. Six seconds, or the second bite, and the Anglopine comes up out of the mouth throwing everyone off.
     * Sprinting up the slope gets you out; standing still does not.
     */
    private void antlionPit(LivingEntity t) {
        play("k_burrow", 26);
        root(160);
        sound(SoundEvents.SAND_BREAK, 4F, 0.5F);
        Vec3 c = new Vec3(t.getX(), KotmFx.groundY(level(), t.getX(), t.getY() + 2, t.getZ()), t.getZ());
        KotmFx.ring(this, c, 9, 24, palette());
        after(22, () -> { under = true; setInvisible(true); });
        after(24, () -> {
            int[] bites = {0};
            KotmFx.shake(server(), c, 30, 1.0F, 12);
            level().playSound(null, c.x, c.y, c.z, SoundEvents.GRAVEL_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 5F, 0.4F);
            var sand = new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.SAND.defaultBlockState());
            KotmFx.prop(this, "anglopine_maw", c.add(0, 0.1, 0), 2.6F, 140).anim("lurk").fixedFacing(random.nextFloat() * 360, 0).tick(p -> {
                int i = p.tickCount;
                if (i % 2 == 0) for (int k = 0; k < 6; k++) {          // sand running in
                    double an = random.nextDouble() * Math.PI * 2, r = 3 + random.nextDouble() * 6;
                    server().sendParticles(sand, c.x + Math.cos(an) * r, c.y + 0.2, c.z + Math.sin(an) * r, 0, -Math.cos(an), 0, -Math.sin(an), 0.25);
                }
                for (LivingEntity v : KotmFx.around(level(), this, c, 9)) {
                    if (Math.abs(v.getY() - c.y) > 3 || !v.onGround()) continue;
                    Vec3 d = new Vec3(c.x - v.getX(), 0, c.z - v.getZ());
                    double dist = d.length();
                    if (dist < 0.6) continue;
                    v.setDeltaMovement(v.getDeltaMovement().add(d.scale(1 / dist).scale(0.05 + 0.05 * (1 - dist / 9))));
                    v.hurtMarked = true;
                }
                if (i % 30 == 20) p.anim("snap");
                if (i % 30 == 26) {
                    level().playSound(null, c.x, c.y, c.z, SoundEvents.EVOKER_FANGS_ATTACK, net.minecraft.sounds.SoundSource.HOSTILE, 4F, 0.5F);
                    boolean bit = false;
                    for (LivingEntity v : KotmFx.around(level(), this, c, 2.6)) {
                        if (!KotmFx.hit(this, v, dmg(18), true)) continue;
                        bit = true;
                        v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 30, 4));
                    }
                    if (bit && ++bites[0] >= 2) { p.discard(); pitEmerge(c); return; }
                }
                if (i % 30 == 29) p.anim("lurk");
            }).end(p -> { p.discard(); pitEmerge(c); });
        });
    }

    private void pitEmerge(Vec3 c) {
        if (!under) return;
        teleportTo(c.x, c.y, c.z);
        under = false;
        setInvisible(false);
        root(28);
        play("k_emerge", 28);
        for (LivingEntity v : KotmFx.around(level(), this, c, 6)) if (KotmFx.hit(this, v, dmg(26), true)) fling(v, (v.getX() - c.x) * 0.25, 1.2, (v.getZ() - c.z) * 0.25);
        KotmFx.crater(server(), c, 3, 16);
        KotmFx.shake(server(), c, 30, 1.3F, 12);
        sound(SoundEvents.GENERIC_EXPLODE, 3F, 0.6F);
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        if (!level().isClientSide) {
            if (under && !s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
            if (bristling > 0 && s.getEntity() instanceof LivingEntity l && s.getDirectEntity() == l && l != this) {
                amount *= 0.5F;
                l.hurt(damageSources().thorns(this), 8);
                sound(SoundEvents.THORNS_HIT, 2F, 1F);
            }
            if (onBack > 0) amount *= 1.5F;
        }
        return super.hurt(s, amount);
    }

    @Override
    public FxPalette palette() {
        return FxPalette.GOLD;
    }

    @Override
    protected String roarAnim() {
        return "roar";
    }

    @Override
    protected String defaultTexture() {
        return "the_anglopine";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (entityData.get(ROLLING)) return "roll";
        if (moving) return isAggressive() ? "run" : "walk";
        return "idle";
    }

    @Override
    protected String birthAnim() {
        return "transform_monster";
    }

    @Override
    protected int birthAnimTicks() {
        return 28;
    }

    @Override
    protected String stompAnim() {
        return "k_stomp";   // GROID 0.205: its body check for whoever is in under it
    }

    @Override
    protected String meleeAnim() {
        return "attack";
    }

    @Override
    protected double meleeReachSqr(LivingEntity target) {
        return getBbWidth() * 2.0F * getBbWidth() * 2.0F + target.getBbWidth();
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.IN_FIRE) || s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.DROWN) || s.is(DamageTypes.FALLING_ANVIL);
    }

    @Override
    protected void combatTick(LivingEntity target) {
        updateSkin();
        if (bristling > 0) bristling--;
        if (onBack > 0 && --onBack > 0) root(2);
        if (hidden > 0) lureTick(target != null && target.isAlive() ? target : null);
        if (tickCount % 10 == 0 && level().getFluidState(blockPosition().below()).isEmpty()) carve(3, entityData.get(ROLLING) ? 6 : 7, 3.0F);
        if (entityData.get(ROLLING)) {
            rollTick(target);
            return;
        }
        if (target == null || !target.isAlive()) idleRoar();
    }

    private void updateSkin() {
        float hp = getHealth();
        setTexture(hp >= 400.0F ? "the_anglopine" : hp >= 201.0F ? "the_anglopine_75" : hp >= 151.0F ? "the_anglopine_50" : "the_anglopine_25");
    }

    /** Out of a fight it roars now and then. */
    private void idleRoar() {
        if (roarCooldown <= 0) roarCooldown = 400 + random.nextInt(801);
        if (--roarCooldown <= 0) roar();
    }

    private void roar() {
        play("roar", 50);
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 57, 5, false, false, false));
        sound(AnglopineReg.ROAR.get(), 3.0F);
    }

    /** attack2: everything within 6 of it, 26 ticks in, an explosion of particles on each. */
    private void burst() {
        busy = true;
        play("attack2", 30);
        root(26);
        after(26, () -> {
            for (LivingEntity t : foes(6.0D + getBbWidth() / 2)) {
                t.hurt(hit(), 25.0F);
                fx("blast", t.position()).scale(0.8).send();
                level().playSound(null, t.blockPosition(), SoundEvents.GENERIC_EXPLODE, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 0.8F);
            }
            busy = false;
        });
    }

    /** attack3: from 26 ticks in, 15 stabs at the target two ticks apart; a shield stops each. */
    private void flurry() {
        busy = true;
        play("attack3", 39);
        root(71);
        after(26, () -> {
            for (int i = 0; i < 15; i++) after(i * 2, this::stab);
            after(45, () -> busy = false);
        });
    }

    private void stab() {
        LivingEntity t = getTarget();
        if (t == null || distanceTo(t) > 7.0F + getBbWidth() / 2 || t.isBlocking()) return;
        t.invulnerableTime = 0;   // the original's 5 a stab, which vanilla's hit timer would turn into two stabs out of 15
        t.hurt(hit(), 5.0F);
        level().playSound(null, t.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, net.minecraft.sounds.SoundSource.HOSTILE, 0.8F, 0.7F + random.nextFloat() * 0.3F);
    }

    private void startRoll() {

        fxOn("roll", 0, 0, 0).send();
        rollTime = 0;
        getNavigation().stop();
        play("transform_roll", 27);
        root(20);
        LivingEntity t = getTarget();
        if (t != null) { faceNow(t); rollDir = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize(); }
        else rollDir = Vec3.directionFromRotation(0, getYRot());
        KotmFx.lane(this, position(), getYRot(), 30, 6, 20, palette());
        after(20, () -> entityData.set(ROLLING, true));
    }

    /**
     * Six seconds rolling: fast, turning only a little toward the target, so it goes through and past and has to come round. It strikes and
     * throws what it touches, and sheds a quill into its track every half second. A wall it cannot break throws it onto its back for four seconds.
     */
    private void rollTick(LivingEntity target) {
        rollTime++;
        getNavigation().stop();
        if (target != null) {
            Vec3 want = new Vec3(target.getX() - getX(), 0.0D, target.getZ() - getZ()).normalize();
            rollDir = rollDir.add(want.subtract(rollDir).scale(0.05)).normalize();
        }
        setDeltaMovement(rollDir.x * ROLL_SPEED, getDeltaMovement().y, rollDir.z * ROLL_SPEED);
        hasImpulse = true;
        setYRot((float) (Math.atan2(rollDir.z, rollDir.x) * 180.0D / Math.PI) - 90.0F);
        yBodyRot = getYRot();
        carve(3, 6, 3.0F);
        for (LivingEntity v : KotmFx.around(level(), this, position().add(0, 2, 0), 4.2)) {
            if (!KotmFx.hit(this, v, dmg(18), false)) continue;
            KotmFx.fling(v, position(), 1.3, 0.7);
        }
        if (rollTime % 10 == 0) shed(position().subtract(rollDir.scale(2.5)));
        if (rollTime % 4 == 0) KotmFx.shake(server(), position(), 16, 0.4F, 4);
        boolean wall = horizontalCollision && rollTime > 6;
        if (rollTime >= ROLL_TICKS || wall) {
            entityData.set(ROLLING, false);
            setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
            if (wall) {
                onBack = 80;
                play("k_onback", 80);
                root(80);
                sound(AnglopineReg.HURT.get(), 3F, 0.7F);
                sound(SoundEvents.ANVIL_LAND, 3F, 0.5F);
                KotmFx.shake(server(), position(), 34, 1.4F, 14);
            } else play("transform_monster", 28);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return AnglopineReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return AnglopineReg.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return AnglopineReg.DEAD.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        playSound(AnglopineReg.WALK.get(), 10.0F, 1.0F);
    }

    // ---- GROID 0.206: its blows from the body (docs/beasts/KOTM.md "Round five") --------------------------------------------------------------

    /** attack2: its quills thrown out round it at 26, the original's tick. */
    private KotmStrike burstStrike() {
        return KotmStrike.of("attack2", 30, 26).band(-180, 180, 0, 7, -1, 6).live(2, false).damage(25).knock(1.4, 0.5, false).track(0, 0)
                .onContact(b -> level().playSound(null, getX(), getY(), getZ(), SoundEvents.THORNS_HIT, net.minecraft.sounds.SoundSource.HOSTILE, 3.0F, 0.6F));
    }

    /** attack3: fifteen stabs before it from 26, two ticks apart, each its own blow (a shield stops each). */
    private void stabs(LivingEntity t) {
        play("attack3", 39);
        root(60);
        busy = true;
        for (int i = 0; i < 15; i++)
            strike(t, KotmStrike.of(null, 1, 26 + i * 2).band(-35, 35, 0, 7.5, -1, 6).live(1, false).damage(5).pierce().knock(0.15, 0.05, false).track(4, 0)
                    .onContact(b -> level().playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, net.minecraft.sounds.SoundSource.HOSTILE, 0.8F, 0.7F + random.nextFloat() * 0.3F)));
        after(58, () -> busy = false);
    }

    /** In under it or at it: its quills thrown out all round at once (its burst, quick). */
    @Override
    protected void answerHug(LivingEntity t, boolean behind) {
        strike(t, KotmStrike.of("k_stomp", 26, 13).band(-180, 180, 0, 6.5, -1, 6).live(2, false).damage(24).knock(1.8, 0.6, false).track(0, 0)
                .onContact(b -> level().playSound(null, getX(), getY(), getZ(), SoundEvents.THORNS_HIT, net.minecraft.sounds.SoundSource.HOSTILE, 3.0F, 0.5F)));
    }

    /** Quillstorm: it bristles, throws its quills out in a ring, rains them on the quarry and throws a last, wider ring. (clip g_quillstorm, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void quillstorm(LivingEntity t) {
        faceNow(t);
        play("g_quillstorm", 76);
        root(74);
        after(46, () -> { KotmSig.ring(this, 12, 9, 0, 0, "quill_burst", 1.0F, 3, 22); });
        after(52, () -> { KotmSig.rain(this, t.position(), 10, 10, 0, 2, "quill_mark", "quill_burst", 1.0F, 2.6, 22); });
        after(68, () -> { KotmSig.ring(this, 16, 12, 0, 0, "quill_burst", 1.2F, 3.5, 26); });
    }

    /** Spiral: it spins and its quills go out in widening rings, then a cone. (clip g_spiral, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void spiral(LivingEntity t) {
        faceNow(t);
        play("g_spiral", 48);
        root(46);
        after(10, () -> { KotmSig.ring(this, 8, 5, 0, 1, "quill_burst", 0.9F, 3, 22); });
        after(26, () -> { KotmSig.ring(this, 12, 9, 0, 1, "quill_burst", 1.0F, 3, 24); });
        after(41, () -> { KotmSig.cone(this, 12, 80, 38, 1.8, 0.6, 0, "quill_burst", 4, 1); });
    }
}
