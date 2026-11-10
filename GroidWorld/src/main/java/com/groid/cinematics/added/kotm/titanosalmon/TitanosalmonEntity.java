package com.groid.cinematics.added.kotm.titanosalmon;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Titanosalmon (KOTM Earth and Water by Kody P). It keeps the original's 600 tick attack cycle, its numbers, its chase on land and in water and its digging. Not ported:
 * taming and riding with their effects and swim control, the kelp healing, the Titanoscale drops, the Tidal Armor set bonus (a player's armour, nothing to do with this body).
 */
public class TitanosalmonEntity extends KotmBeast {
    /** The original never sets sprinting, so its sprint loop never played: this gives it to the chase, without the speed bonus real sprinting would add. */
    private static final EntityDataAccessor<Boolean> CHASING = SynchedEntityData.defineId(TitanosalmonEntity.class, EntityDataSerializers.BOOLEAN);
    /** In its own tide: the swim loop. */
    private static final EntityDataAccessor<Boolean> SWIMMING = SynchedEntityData.defineId(TitanosalmonEntity.class, EntityDataSerializers.BOOLEAN);


    public TitanosalmonEntity(EntityType<? extends TitanosalmonEntity> type, Level level) {
        super(type, level);
        this.xpReward = 250;
        this.setMaxUpStep(4.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.MAX_HEALTH, 1100.0D).add(Attributes.ARMOR, 10.0D).add(Attributes.ATTACK_DAMAGE, 30.0D)
                .add(Attributes.FOLLOW_RANGE, 112.0D).add(Attributes.KNOCKBACK_RESISTANCE, 2.8D).add(Attributes.ATTACK_KNOCKBACK, 5.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CHASING, false);
        entityData.define(SWIMMING, false);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // the chassis' stroll walks a swimmer out of the water; the original's does not
        goalSelector.removeAllGoals(g -> g instanceof WaterAvoidingRandomStrollGoal);
        goalSelector.addGoal(6, new RandomStrollGoal(this, 0.8D));
        // the original's second melee goal: takes over at 6 blocks when no path can be found
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2D, false) {
            @Override
            protected double getAttackReachSqr(LivingEntity target) {
                return 36.0D;
            }
        });
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("bubble_net", () -> { LivingEntity t = getTarget(); if (t != null) bubbleNet(t); });
        moves.put("lash", this::lash);
        moves.put("gust", this::gust);
        moves.put("slam", this::slam);
        moves.put("dance", this::dance);
        moves.put("strand", () -> { stranded = 80; play("k_strand", 80); root(80); });
    }

    /**
     * GROID: the tide (docs/KOTM_OVERHAUL.md): it brings the water with it, and the water is its ground. The flood spreads a tide round it for
     * twenty seconds: in it the beast is fast and everyone else wades. From the tide it breaches: under, gone, and up beneath the target to fall on
     * it. Its tail slap sends one wall of water down a lane that carries off whoever it meets. It lays roe in the tide, which ripen in eight seconds
     * unless trodden on: each that ripens mends it and sets off a geyser. Its jet does no harm: it pushes. When the tide drains with it standing on
     * dry ground it is stranded: the opening. Enraged, the flood is wider and it breaches twice.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(Attack.melee("lash", 8, 4, 40, 22, t -> { faceNow(t); lash(); }));
        a.add(Attack.melee("gust", 10, 2, 60, 30, t -> { faceNow(t); gust(); }));
        a.add(Attack.melee("slam", 10, 2, 120, 57, t -> { faceNow(t); slam(); }));
        a.add(Attack.melee("tail_slap", 26, 6, 90, 28, this::tailSlap));
        a.add(Attack.ranged("flood", 0, 60, 9, 520, 40, t -> flood()).when(t -> tide == null));
        a.add(Attack.ranged("breach", 5, 50, 7, 140, 86, this::breach).when(t -> inTide()));
        a.add(Attack.ranged("spawn", 0, 50, 4, 300, 40, t -> spawn()).when(t -> inTide()));
        a.add(Attack.ranged("bubble_net", 4, 36, 6, 300, 96, this::bubbleNet));
        a.add(Attack.ranged("jet", 6, 34, 4, 160, 60, this::jet));
        a.add(Attack.ranged("geysers", 6, 44, 4, 140, 34, this::geysers));
    }

    private com.groid.cinematics.added.kotm.fx.KotmZoneEntity tide;
    private Vec3 tideAt = Vec3.ZERO;
    private double tideR;
    private int stranded, jetting;
    private boolean under;

    @Override
    protected boolean brainFree() {
        return stranded <= 0 && !under;
    }

    private boolean inTide() {
        return tide != null && !tide.isRemoved() && inTide(position());
    }

    private boolean inTide(Vec3 p) {
        return tide != null && p.subtract(tideAt).horizontalDistanceSqr() < tideR * tideR;
    }

    /** The flood (its slam's pose: the water comes at 25): a tide 15 across the radius (20 enraged) where it stands, for twenty seconds. */
    private void flood() {
        slow(40);
        play("attack4", 57);
        after(25, () -> {
            tideAt = position();
            tideR = enraged() ? 20 : 15;
            tide = KotmFx.zone(this, tideAt, tideR, 400, 5, 0, palette());
            sound(SoundEvents.GENERIC_SPLASH, 6F, 0.4F);
            KotmFx.wave(this, tideAt, tideR, 1.1, 1.6, dmg(10), palette());
            KotmFx.shake(server(), tideAt, 40, 1.0F, 14);
        });
    }

    private void tideTick() {
        if (tide == null) return;
        if (tide.isRemoved() || tide.tickCount >= 395) {                 // it drains
            boolean dry = inTide(position()) && !isInWaterOrBubble() && !under;
            tide = null;
            sound(SoundEvents.BUCKET_EMPTY, 5F, 0.4F);
            if (dry) {
                stranded = 80;
                play("k_strand", 80);
                root(80);
                sound(TitanosalmonReg.HURT.get(), 3F, 0.7F);
            }
            return;
        }
        if (tickCount % 3 == 0) {
            double an = random.nextDouble() * Math.PI * 2, rr = Math.sqrt(random.nextDouble()) * tideR;
            server().sendParticles(ParticleTypes.SPLASH, tideAt.x + Math.cos(an) * rr, tide.getY() + 0.4, tideAt.z + Math.sin(an) * rr, 4, 0.5, 0.1, 0.5, 0.1);
        }
        if (tickCount % 6 == 0 && inTide(position()) && !under) server().sendParticles(ParticleTypes.SPLASH, getX(), getY() + 0.5, getZ(), 30, 2, 0.2, 2, 0.2);
    }

    /**
     * The breach (k_dive, then k_breach): it goes under its tide, a wake runs to the target for a second and a half, and it comes up beneath them,
     * eight blocks into the air, and falls on where they stood. Enraged, it goes straight under again for a second.
     */
    private void breach(LivingEntity t) {
        breachOnce(t, enraged());
    }

    /**
     * The bubble net: it dives and swims a closing ring round the target, and where it has passed a column of bubbles stands, twelve of them, one
     * every three ticks, ending where it began. A column is a wall: walking into it throws you back inside and slows you; two blows break one.
     * When the ring is shut it rises through the middle with its jaws open, swallowing and throwing up whoever is still inside. Get out through
     * the gap before it closes, or break a way through.
     */
    private void bubbleNet(LivingEntity t) {
        play("k_dive", 24);
        root(96);
        sound(SoundEvents.GENERIC_SPLASH, 5F, 0.6F);
        Vec3 c = new Vec3(t.getX(), KotmFx.groundY(level(), t.getX(), t.getY() + 2, t.getZ()), t.getZ());
        double a0 = Math.atan2(getZ() - c.z, getX() - c.x);
        after(18, () -> { under = true; setInvisible(true); });
        List<com.groid.cinematics.added.kotm.fx.KotmPropEntity> columns = new java.util.ArrayList<>();
        for (int i = 0; i < 12; i++) {
            int k = i;
            after(22 + i * 3, () -> {
                double an = a0 + Math.PI * 2 * k / 12, r = 7;
                Vec3 at = new Vec3(c.x + Math.cos(an) * r, 0, c.z + Math.sin(an) * r);
                at = new Vec3(at.x, KotmFx.groundY(level(), at.x, c.y + 3, at.z), at.z);
                Vec3 col = at;
                server().sendParticles(ParticleTypes.SPLASH, col.x, col.y + 0.5, col.z, 30, 0.6, 0.2, 0.6, 0.2);
                level().playSound(null, col.x, col.y, col.z, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.7F);
                int[] hp = {2};
                var b = KotmFx.prop(this, "salmon_bubble", col, 2.4F, 90 - k * 3).anim("rise").fixedFacing(0, 0);
                b.tick(p -> {
                    if (p.tickCount % 3 == 0) server().sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, col.x, col.y + 1, col.z, 6, 0.5, 2, 0.5, 0.1);
                    for (LivingEntity v : KotmFx.around(level(), this, col.add(0, 1.5, 0), 1.9)) {
                        if (v.swinging && v.swingTime == 1 && --hp[0] <= 0) {
                            server().sendParticles(ParticleTypes.BUBBLE_POP, col.x, col.y + 2, col.z, 40, 0.6, 1.5, 0.6, 0.1);
                            level().playSound(null, col.x, col.y, col.z, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.6F);
                            p.discard();
                            return;
                        }
                        Vec3 in = new Vec3(c.x - v.getX(), 0, c.z - v.getZ()).normalize();
                        v.setDeltaMovement(in.x * 0.6, 0.2, in.z * 0.6);
                        v.hurtMarked = true;
                        v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 20, 2));
                    }
                });
                columns.add(b);
            });
        }
        after(60, () -> KotmFx.ring(this, c, 4, 18, palette()));
        after(76, () -> {                                                 // up through the middle, jaws first
            teleportTo(c.x, c.y, c.z);
            under = false;
            setInvisible(false);
            play("k_breach", 36);
            setDeltaMovement(0, 1.4, 0);
            hasImpulse = true;
            sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 6F, 0.5F);
            sound(SoundEvents.EVOKER_FANGS_ATTACK, 5F, 0.4F);
            server().sendParticles(ParticleTypes.SPLASH, c.x, c.y + 1, c.z, 300, 3, 2, 3, 0.6);
            for (LivingEntity v : KotmFx.around(level(), this, c, 6.6)) {
                boolean mid = v.position().distanceToSqr(c) < 4.5 * 4.5;
                if (KotmFx.hit(this, v, dmg(mid ? 34 : 18), mid)) shove(v, 0, mid ? 1.6 : 0.9, 0);
            }
            for (var b : columns) if (!b.isRemoved()) { server().sendParticles(ParticleTypes.BUBBLE_POP, b.getX(), b.getY() + 2, b.getZ(), 30, 0.5, 1.5, 0.5, 0.1); b.discard(); }
        });
    }

    private void breachOnce(LivingEntity t, boolean again) {
        play("k_dive", 24);
        root(84);
        sound(SoundEvents.GENERIC_SPLASH, 5F, 0.6F);
        Vec3[] wake = {position()};
        after(18, () -> { under = true; setInvisible(true); });
        for (int i = 0; i < 30; i++) after(18 + i, () -> {
            LivingEntity tt = getTarget();
            if (tt != null) {
                Vec3 d = new Vec3(tt.getX() - wake[0].x, 0, tt.getZ() - wake[0].z);
                wake[0] = wake[0].add(d.length() > 1.1 ? d.normalize().scale(1.1) : d);
            }
            double gy = KotmFx.groundY(level(), wake[0].x, getY(), wake[0].z);
            server().sendParticles(ParticleTypes.SPLASH, wake[0].x, gy + 0.5, wake[0].z, 20, 0.8, 0.1, 0.8, 0.2);
            server().sendParticles(ParticleTypes.BUBBLE_POP, wake[0].x, gy + 0.5, wake[0].z, 6, 0.8, 0.1, 0.8, 0.02);
        });
        after(42, () -> KotmFx.ring(this, wake[0], 6, 22, palette()));
        after(50, () -> {
            double gy = KotmFx.groundY(level(), wake[0].x, getY() + 2, wake[0].z);
            teleportTo(wake[0].x, gy, wake[0].z);
            under = false;
            setInvisible(false);
            play("k_breach", 36);
            setDeltaMovement(0, 1.25, 0);
            hasImpulse = true;
            sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 6F, 0.5F);
            server().sendParticles(ParticleTypes.SPLASH, getX(), getY() + 1, getZ(), 200, 3, 2, 3, 0.5);
            for (LivingEntity v : hits(4.5)) { v.hurt(hit(), dmg(16)); shove(v, 0, 1.0, 0); }
        });
        after(66, () -> {                                                 // it comes down
            Vec3 at = position();
            for (LivingEntity v : KotmFx.around(level(), this, at, 7)) if (KotmFx.hit(this, v, dmg(38), true)) KotmFx.fling(v, at, 1.5, 0.6);
            KotmFx.wave(this, at, 16, 1.0, 2.2, dmg(12), palette());
            KotmFx.crater(server(), at, 3, 10);
            KotmFx.shake(server(), at, 40, 1.5F, 16);
            sound(SoundEvents.GENERIC_EXPLODE, 3F, 0.5F);
            sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 6F, 0.4F);
            if (again && t.isAlive() && inTide()) after(14, () -> breachOnce(t, false));
        });
    }

    /**
     * The tail slap (k_tailslap: the tail lands at 12): whoever is beside it is struck by the tail itself, and a wall of water goes down the lane
     * before it, seven wide, carrying whoever it meets along with it for a second and a half.
     */
    private void tailSlap(LivingEntity t) {
        faceNow(t);
        play("k_tailslap", 28);
        root(24);
        KotmFx.lane(this, position(), getYRot(), 30, 7, 12, palette());
        after(12, () -> {
            sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 6F, 0.7F);
            for (LivingEntity v : KotmFx.around(level(), this, ahead(4, 1, 0), 6)) if (KotmFx.hit(this, v, dmg(22), true)) KotmFx.fling(v, position(), 1.2, 0.5);
            Vec3 dir = Vec3.directionFromRotation(0, getYRot()), from = ahead(5, 0, 0);
            java.util.Set<Integer> struck = new java.util.HashSet<>();
            KotmFx.prop(this, "salmon_wave", new Vec3(from.x, KotmFx.groundY(level(), from.x, getY(), from.z), from.z), 3.8F, 34).anim("roll").fixedFacing((float) (Mth.atan2(dir.x, dir.z) * Mth.RAD_TO_DEG), 0).tick(p -> {
                Vec3 next = p.position().add(dir.scale(0.9));
                p.setPos(next.x, KotmFx.groundY(level(), next.x, p.getY() + 1, next.z), next.z);
                Vec3 side = new Vec3(-dir.z, 0, dir.x);
                for (LivingEntity v : KotmFx.around(level(), this, p.position().add(0, 1.5, 0), 4.2)) {
                    if (Math.abs(v.position().subtract(p.position()).dot(dir)) > 2.2 || Math.abs(v.position().subtract(p.position()).dot(side)) > 3.8) continue;
                    if (struck.add(v.getId())) KotmFx.hit(this, v, dmg(16), true);
                    fling(v, dir.x * 0.95, 0.12, dir.z * 0.95);
                }
                server().sendParticles(ParticleTypes.SPLASH, p.getX(), p.getY() + 2.5, p.getZ(), 30, 2.4, 1.2, 2.4, 0.3);
                if (p.tickCount % 5 == 0) level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.GENERIC_SPLASH, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.6F);
            });
        });
    }

    /**
     * The spawn (k_spawn): four clutches of roe laid round it in the tide. Each ripens in eight seconds: then it mends the beast by a thirtieth of
     * its health and a geyser goes up under the target. A clutch someone treads on is crushed and does neither.
     */
    private void spawn() {
        play("k_spawn", 40);
        root(36);
        for (int i = 0; i < 4; i++) {
            int k = i;
            after(10 + i * 6, () -> {
                double an = Math.PI / 2 * k + random.nextDouble(), rr = 5 + random.nextDouble() * 4;
                Vec3 at = position().add(Math.cos(an) * rr, 0, Math.sin(an) * rr);
                Vec3 on = new Vec3(at.x, KotmFx.groundY(level(), at.x, getY() + 1, at.z) + 0.1, at.z);
                level().playSound(null, on.x, on.y, on.z, SoundEvents.SLIME_BLOCK_PLACE, net.minecraft.sounds.SoundSource.HOSTILE, 2F, 0.6F);
                KotmFx.prop(this, "salmon_roe", on, 2.4F, 160).anim("ripen").fixedFacing(random.nextFloat() * 360, 0)
                        .tick(p -> {
                            if (p.tickCount < 10) return;
                            for (LivingEntity v : KotmFx.around(level(), this, p.position(), 1.3)) {
                                if (Math.abs(v.getY() - p.getY()) > 1.5) continue;
                                level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.SLIME_BLOCK_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 2F, 1.2F);
                                server().sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.ORANGE_CONCRETE_POWDER.defaultBlockState()), p.getX(), p.getY() + 0.3, p.getZ(), 30, 0.5, 0.3, 0.5, 0.1);
                                p.discard();
                                return;
                            }
                        })
                        .end(p -> {
                            if (!isAlive()) return;
                            heal(getMaxHealth() / 30F);
                            server().sendParticles(ParticleTypes.HEART, getX(), getY() + 4, getZ(), 4, 2, 1, 2, 0);
                            LivingEntity tt = getTarget();
                            if (tt != null) KotmFx.pillarOf(this, tt.position(), 7, 1.3F, 12, dmg(24), net.minecraft.world.level.block.Blocks.PRISMARINE.defaultBlockState());
                        });
            });
        }
    }

    /** The jet (k_jet): two and a half seconds of water from its mouth down the way it faces, turning slowly after the target. It does no harm; it drives whoever is in it back hard. */
    private void jet(LivingEntity t) {
        faceNow(t);
        play("k_jet", 60);
        root(56);
        after(8, () -> jetting = 46);
    }

    private void jetTick(LivingEntity t) {
        jetting--;
        if (t != null) faceSlow(t, 2.2F);
        Vec3 dir = Vec3.directionFromRotation(0, getYRot()), from = ahead(5, 3.4, 0);
        for (int i = 0; i < 26; i += 2) {
            Vec3 p = from.add(dir.scale(i));
            server().sendParticles(ParticleTypes.SPLASH, p.x, p.y - i * 0.08, p.z, 6, 0.5, 0.5, 0.5, 0.2);
            server().sendParticles(ParticleTypes.CLOUD, p.x, p.y - i * 0.08, p.z, 0, dir.x, 0, dir.z, 1.2);
        }
        if (jetting % 5 == 0) sound(SoundEvents.GENERIC_SPLASH, 4F, 1.4F);
        for (LivingEntity v : KotmFx.around(level(), this, from.add(dir.scale(13)), 14)) {
            Vec3 rel = v.position().subtract(from);
            double along = rel.dot(dir);
            if (along < 0 || along > 26 || rel.subtract(dir.scale(along)).multiply(1, 0, 1).length() > 2.4) continue;
            v.setDeltaMovement(dir.x * 0.85, 0.12, dir.z * 0.85);
            v.hurtMarked = true;
            v.clearFire();
        }
    }

    /** Its geysers (k_stomp: they start at 12): six columns of the deep bursting up round the target, one after another. */
    private void geysers(LivingEntity t) {
        play("k_stomp", 30);
        after(12, () -> {
            for (int i = 0; i < 6; i++) {
                double an = random.nextDouble() * Math.PI * 2, rr = 2 + random.nextDouble() * 5;
                KotmFx.pillarOf(this, t.position().add(Math.cos(an) * rr, 0, Math.sin(an) * rr), 7, 1.3F, 8 + i * 4, dmg(24), net.minecraft.world.level.block.Blocks.PRISMARINE.defaultBlockState());
            }
        });
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        if (!level().isClientSide && under && !s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        return super.hurt(s, stranded > 0 ? amount * 1.5F : amount);
    }

    @Override
    public FxPalette palette() {
        return FxPalette.BLUE;
    }

    @Override
    protected String defaultTexture() {
        return "titansalmon";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (isInWaterOrBubble() || entityData.get(SWIMMING)) return "swim";   // the original played walk here while moving, so swim only showed when still
        if (moving && (entityData.get(CHASING) || isAggressive())) return "run";
        return super.loopAnim(moving);
    }

    @Override
    protected String deathAnim() {
        return "dead";
    }

    @Override
    protected int deathTicks() {
        return 20;
    }

    @Override
    protected String meleeAnim() {
        return "attack";
    }

    @Override
    protected double meleeReachSqr(LivingEntity target) {
        return getBbWidth() * getBbWidth() + target.getBbWidth();
    }

    @Override
    public MobType getMobType() {
        return MobType.WATER;
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.DROWN) || s.is(DamageTypes.LIGHTNING_BOLT);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return TitanosalmonReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return TitanosalmonReg.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return TitanosalmonReg.DEAD.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(TitanosalmonReg.WALK.get(), 10.0F, 1.0F);
    }

    @Override
    protected void combatTick(LivingEntity target) {
        updateSkin();
        if (isInWaterOrBubble()) addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 60, 8, false, false));
        dig();
        tideTick();
        if (stranded > 0) stranded--;
        if (jetting > 0) jetTick(target);
        boolean swim = inTide() && !under;
        if (entityData.get(SWIMMING) != swim) entityData.set(SWIMMING, swim);
        entityData.set(CHASING, target != null);
        if (target == null || stranded > 0 || under || isRooted()) return;
        chase(target);
    }

    /** The damage states, on the original's health lines. */
    private void updateSkin() {
        float hp = getHealth();
        setTexture(hp >= 400.0F ? "titansalmon" : hp >= 201.0F ? "titansalmon_75" : hp >= 151.0F ? "titansalmon_50" : "titansalmon_25");
    }

    /** The original stamped a 7 cube of air over itself every tick when out of water; here every half second, soft blocks only. */
    private void dig() {
        if (tickCount % 10 != 0 || isInWaterOrBubble()) return;
        if (level().getFluidState(BlockPos.containing(getX(), getY() - 1.0D, getZ())).is(Fluids.WATER)) return;
        carve(3, 7, 3.0F);
    }

    /** It always faces the target and drives straight at it, swimming in 3D in water. As in the original this runs on through the slowness of its own attacks. */
    private void chase(LivingEntity target) {
        lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(target.getX(), target.getEyeY(), target.getZ()));
        boolean water = isInWater();
        double speed = water ? 0.35D : inTide() ? 0.42D : 0.18D;
        double dx = target.getX() - getX(), dy = target.getEyeY() - getEyeY(), dz = target.getZ() - getZ();
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dist <= 1.5D) return;
        dx /= dist; dy /= dist; dz /= dist;
        setDeltaMovement(dx * speed, water ? dy * speed * 0.5D : getDeltaMovement().y, dz * speed);
        hurtMarked = true;
    }

    private void slow(int ticks) {
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 255, false, false));
    }

    /** What its moves hit: as the chassis' foes, sparing water life and anyone holding up a shield. */
    private List<LivingEntity> hits(double radius) {
        return foes(radius).stream().filter(t -> !(t instanceof Drowned || t instanceof Guardian || t instanceof AbstractFish || t instanceof Squid || t instanceof Dolphin) && !t.isBlocking()).toList();
    }

    /** Pushes as the original did; hurtMarked so a player feels it even when no damage lands with it. */
    private void shove(LivingEntity t, double x, double y, double z) {
        t.push(x, y, z);
        t.hurtMarked = true;
    }

    private void lash() {
        slow(20);
        play("attack2", 22);
        after(18, () -> {
            for (LivingEntity t : hits(14.0D)) {
                Vec3 d = t.position().subtract(position()).normalize();
                // damage first: a hit from a named attacker halves the speed the target already has
                t.hurt(hit(), 20.0F);
                shove(t, d.x * 2.8D, 0.35D, d.z * 2.8D);
                server().sendParticles(ParticleTypes.EXPLOSION, t.getX(), t.getY(), t.getZ(), 8, 1.0D, 1.0D, 1.0D, 0.1D);
            }
        });
    }

    private void gust() {
        slow(30);
        play("attack3", 20);
        for (int i = 0; i < 30; i++) {
            after(i, () -> {
                for (LivingEntity t : hits(16.0D)) {
                    Vec3 d = t.position().subtract(position()).normalize();
                    shove(t, d.x * 0.15D, 0.03D, d.z * 0.15D);
                }
                server().sendParticles(ParticleTypes.CLOUD, getX(), getY() + 1.0D, getZ(), 10, 1.0D, 0.3D, 1.0D, 0.05D);
            });
        }
    }

    private void slam() {
        slow(80);
        play("attack4", 57);
        after(25, () -> {
            for (LivingEntity t : hits(16.0D)) {
                t.hurt(hit(), 40.0F);
                Vec3 d = t.position().subtract(position()).normalize();
                shove(t, d.x * 1.8D, 0.8D, d.z * 1.8D);
            }
            server().sendParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 35, 3.0D, 1.0D, 3.0D, 0.2D);
        });
    }

    /** A record put in a jukebox close by sets it off ({@link TitanosalmonReg}). */
    private void dance() {
        play("dance", 81);
    }
}
