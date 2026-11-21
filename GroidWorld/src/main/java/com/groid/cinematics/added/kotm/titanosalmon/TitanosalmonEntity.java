package com.groid.cinematics.added.kotm.titanosalmon;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.KotmSig;
import com.groid.cinematics.added.kotm.KotmStrike;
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
    // GROID: its own colours for its effects (vfx/kotm/titanosalmon/, tools/gen_kotm_vfx.py)
    @Override
    public int vfxTint() { return 0x4FB8FF; }

    @Override
    public int vfxTint2() { return 0xE6F7FF; }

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
        // GROID 0.206: the original's second melee goal (vanilla's) is gone: it fought the chase for the legs and swung its own blow with no pose
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("tide", () -> { LivingEntity t = getTarget(); if (t != null) tide(t); });
        moves.put("maelstrom", () -> { LivingEntity t = getTarget(); if (t != null) maelstrom(t); });
        moves.put("bubble_net", () -> { LivingEntity t = getTarget(); if (t != null) bubbleNet(t); });
        moves.put("dance", this::dance);
        moves.put("strand", () -> { stranded = 80; play("k_strand", 80); root(80); });
    }

    /**
     * GROID 0.206 (docs/beasts/KOTM.md "Round five"): the tide, with its body. Its jaws snap at what is before it; it flops its whole weight down
     * on what is round it; its tail slaps whoever is beside it and sends a wall of water (a modelled wave that carries what it meets) down a lane;
     * from its tide it breaches under the quarry and comes down on it; its bubble net closes a ring of bubble columns and it rises through the
     * middle jaws first. The flood brings the tide (no harm in the water itself: the slam that brings it is the blow). The water jet and the gust
     * are gone, and so is the vanilla melee goal it kept.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(combo("quake", "g_quake", 0, 14, 7, 220, new double[] {0.5, 1.28, 2.06}, "tidal_burst", true, 1.0F, KotmBeast.CROWD | KotmBeast.PUNISH));
        a.add(combo("thrash", "g_thrash", 0, 12, 6, 200, new double[] {0.5, 1.28, 2.06, 3.14}, null, false, 0.9F, KotmBeast.CROWD));
        a.add(breath("tide_jet", 14, 70, 8, 260, 30, 64, 2.1F, 1.8F, 2.2F));
        a.add(Attack.ranged("tide", 3, 22, 4, 300, 56, this::tide).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("maelstrom", 4, 16, 3, 340, 40, this::maelstrom).tag(KotmBeast.CROWD));
        a.add(blow("snap", 6, 18, snapStrike()).when(t -> Math.abs(bearing(t)) < 50));
        a.add(blow("flop", 4, 70, flopStrike()).tag(KotmBeast.CROWD | KotmBeast.PUNISH));
        a.add(Attack.melee("tail_slap", 26, 5, 90, 28, this::tailSlap).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("flood", 0, 60, 7, 520, 57, t -> flood()).when(t -> tide == null));
        a.add(Attack.ranged("breach", 5, 50, 7, 120, 86, this::breach).when(t -> inTide()).tag(KotmBeast.GAP | KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("spawn", 0, 50, 3, 300, 40, t -> spawn()).when(t -> inTide()));
        a.add(Attack.ranged("bubble_net", 4, 36, 5, 300, 96, this::bubbleNet).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("geysers", 8, 44, 3, 160, 34, this::geysers).tag(KotmBeast.ANTI_AIR));
    }

    @Override
    protected double engageReach() {
        return 2.0;
    }

    /** k_snap: the head drawn back with the jaws wide, then the front thrown forward and the jaws slammed shut at tick 10. */
    private KotmStrike snapStrike() {
        return KotmStrike.of("k_snap", 22, 10).band(-30, 30, 0, 8.6, -1, 5).live(2, false).damage(26).knock(1.0, 0.3, false).track(14, 0).step(0.4, 6, 4)
                .onContact(b -> sound(SoundEvents.EVOKER_FANGS_ATTACK, 3F, 0.6F));
    }

    /** k_stomp (its flop): it heaves up and throws its whole weight down (tick 14): everything round it is crushed and thrown. */
    private KotmStrike flopStrike() {
        return KotmStrike.of("k_stomp", 30, 14).band(-180, 180, 0, 8.5, -1, 5).live(2, false).damage(34).knock(1.6, 0.7, false).track(0, 0).impact("blast", 1.2F)
                .onContact(b -> {
                    sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 5F, 0.5F);
                    KotmFx.crater(server(), position(), 2.5, 8);
                });
    }

    /** In under it or at its tail: the flop. */
    @Override
    protected void answerHug(LivingEntity t, boolean behind) {
        strike(t, flopStrike());
    }

    private com.groid.cinematics.added.kotm.fx.KotmZoneEntity tide;
    private Vec3 tideAt = Vec3.ZERO;
    private double tideR;
    private int stranded;
    private boolean under;

    @Override
    protected boolean brainFree() {
        return stranded <= 0 && !under;
    }

    /** In water or its tide it swims at the quarry itself (3D); on land the shared chase walks it. */
    @Override
    protected boolean ownMovement() {
        return isInWater() || inTide();
    }

    private boolean inTide() {
        return tide != null && !tide.isRemoved() && inTide(position());
    }

    private boolean inTide(Vec3 p) {
        return tide != null && p.subtract(tideAt).horizontalDistanceSqr() < tideR * tideR;
    }

    /** The flood (its slam's pose: the water comes at 25): a tide 15 across the radius (20 enraged) where it stands, for twenty seconds. */
    private void flood() {
        LivingEntity t = getTarget();
        strike(t, KotmStrike.of("k_stomp", 30, 14).band(-180, 180, 0, 9, -1, 5).live(2, false).damage(28).knock(1.8, 0.6, false).track(0, 0).impact("blast", 1.0F)
                .onContact(b -> {
                    tideAt = position();
                    tideR = enraged() ? 20 : 15;
                    tide = KotmFx.zone(this, tideAt, tideR, 400, 5, 0, palette());
                    sound(SoundEvents.GENERIC_SPLASH, 6F, 0.4F);
                    KotmFx.shake(server(), tideAt, 40, 1.0F, 14);
                }));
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
                fx("bubbles", col).send();
                level().playSound(null, col.x, col.y, col.z, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.7F);
                int[] hp = {2};
                var b = KotmFx.prop(this, "salmon_bubble", col, 2.4F, 90 - k * 3).anim("rise").fixedFacing(0, 0);
                b.tick(p -> {
                    if (p.tickCount % 3 == 0) server().sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, col.x, col.y + 1, col.z, 6, 0.5, 2, 0.5, 0.1);
                    for (LivingEntity v : KotmFx.around(level(), this, col.add(0, 1.5, 0), 1.9)) {
                        if (v.swinging && v.swingTime == 1 && --hp[0] <= 0) {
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
            fx("breach", c).send();
            strike(t, KotmStrike.of(null, 1, 0).band(-180, 180, 0, 4.5, -1, 8).live(2, false).damage(34).pierce().knock(0.3, 1.6, false).track(0, 0));
            strike(t, KotmStrike.of(null, 1, 0).band(-180, 180, 4.5, 6.8, -1, 8).live(2, false).damage(18).knock(0.4, 0.9, false).track(0, 0));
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
            fx("breach", position()).send();
            strike(t, KotmStrike.of(null, 1, 0).band(-180, 180, 0, 4.8, -1, 8).live(3, false).damage(18).knock(0.2, 1.2, false).track(0, 0));
        });
        after(66, () -> {                                                 // it comes down
            Vec3 at = position();
            strike(t, KotmStrike.of(null, 1, 0).band(-180, 180, 0, 7.5, -2, 6).live(2, false).damage(38).pierce().knock(1.5, 0.6, false).track(0, 0));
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
        strike(t, KotmStrike.of(null, 1, 13).band(-180, 180, 1.5, 12, -1, 5).live(3, false).damage(22).pierce().knock(1.2, 0.5, false).track(0, 0));
        after(14, () -> {
            sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 6F, 0.7F);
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
                            LivingEntity tt = getTarget();
                            if (tt != null) KotmFx.pillarOf(this, tt.position(), 7, 1.3F, 12, dmg(24), net.minecraft.world.level.block.Blocks.PRISMARINE.defaultBlockState());
                        });
            });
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
    protected String stompAnim() {
        return "k_stomp";   // GROID 0.205: its body check for whoever is in under it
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
        boolean swim = inTide() && !under;
        if (entityData.get(SWIMMING) != swim) entityData.set(SWIMMING, swim);
        entityData.set(CHASING, target != null);
        if (target == null || stranded > 0 || under || isRooted() || isActing()) return;
        if (ownMovement()) chase(target);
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
        if (dist <= getBbWidth() * 0.5 + 2.5) return;           // GROID 0.206: it stops with the quarry before its jaws, not inside it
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

    /** A record put in a jukebox close by sets it off ({@link TitanosalmonReg}). */
    private void dance() {
        play("dance", 81);
    }

    /** Tidal Surge: waves break out ahead and to both sides, then the great breach. (clip g_tide, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void tide(LivingEntity t) {
        faceNow(t);
        play("g_tide", 56);
        root(54);
        after(10, () -> { KotmSig.lane(this, 0, 22, 4, 2, 0, "tidal_burst", 1.0F, 3, 26); });
        after(26, () -> { KotmSig.lane(this, 0.5, 20, 4, 2, 0, "tidal_burst", 1.0F, 3, 26);KotmSig.lane(this, -0.5, 20, 4, 2, 0, "tidal_burst", 1.0F, 3, 26); });
        after(47, () -> { KotmSig.slam(this, ahead(5, 0, 0), 8, 46, "tidal_burst", 1.7F, 1.6, 1.0); });
    }

    /** Maelstrom: it drags everything toward it, whirlpools round it, and slams down. (clip g_maelstrom, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void maelstrom(LivingEntity t) {
        faceNow(t);
        play("g_maelstrom", 40);
        root(38);
        after(8, () -> { KotmSig.pull(this, 18, 0.4); });
        after(14, () -> { KotmSig.pull(this, 18, 0.4); });
        after(18, () -> { KotmSig.ring(this, 10, 5, 0, 1, "whirl_burst", 0.9F, 3, 22); });
        after(34, () -> { KotmSig.slam(this, position(), 9, 50, "whirl_burst", 1.8F, 1.6, 1.0); });
    }
}
