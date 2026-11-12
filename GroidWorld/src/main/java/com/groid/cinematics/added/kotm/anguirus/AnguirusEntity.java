package com.groid.cinematics.added.kotm.anguirus;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * GROID: the Anguirus, Kaiju Calamity's Snifferous by kodyd, from its boss form: it sleeps in its cave pose until hit, wakes, and answers hits with thorns half the time. The 500 tick clock is
 * the original's, with the pit it opens under the target. The tameable form's ability (pits under all around it) and the rider's ball roll go to the AI. Not ported: taming, riding, the saddle, the scale drops.
 */
public class AnguirusEntity extends KotmBeast {
    private static final EntityDataAccessor<Boolean> ASLEEP = SynchedEntityData.defineId(AnguirusEntity.class, EntityDataSerializers.BOOLEAN);

    private int clock;
    private boolean hasRoared;
    private int waking;

    public AnguirusEntity(EntityType<? extends AnguirusEntity> type, Level level) {
        super(type, level);
        this.xpReward = 1955;
        this.setMaxUpStep(1.5F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.35D).add(Attributes.MAX_HEALTH, 850.0D).add(Attributes.ARMOR, 25.0D).add(Attributes.ATTACK_DAMAGE, 28.0D)
                .add(Attributes.FOLLOW_RANGE, 128.0D).add(Attributes.KNOCKBACK_RESISTANCE, 20.0D).add(Attributes.ATTACK_KNOCKBACK, 4.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ASLEEP, true);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Asleep", entityData.get(ASLEEP));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(ASLEEP, tag.getBoolean("Asleep"));
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("wake", this::wake);
        moves.put("stomp", this::stomp);
        moves.put("roar", this::roar);
        moves.put("bash", this::bash);
        moves.put("pit", this::pit);
        moves.put("pits", this::pits);
    }

    /**
     * GROID: the digger (docs/KOTM_OVERHAUL.md). It does not come to you; the ground does: its own stomp and bash, the pit under the target and the pits
     * all round it; its back spines for whoever is behind it; the tunnel (it sniffs, goes under, a mound runs to behind the target and it comes up
     * bashing, open for a moment after); and the spoil it digs out, a geode thrown that splits into shards.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(Attack.melee("stomp", 8, 5, 50, 24, t -> { faceNow(t); stomp(); }).when(this::before).then("bash"));
        a.add(Attack.melee("bash", 8, 4, 50, 24, t -> { faceNow(t); bash(); }).when(this::before));
        a.add(Attack.melee("back_spines", 9, 12, 60, 22, t -> { play("attack2", 16); after(7, () -> { strike(ahead(-3.5, 1.5, 0), 5.5, 28, 2.0, 0.7); sound(net.minecraft.sounds.SoundEvents.THORNS_HIT, 4F, 0.5F); }); }).when(t -> !before(t)));
        a.add(Attack.melee("pits", 14, 3, 200, 30, t -> pits()));
        a.add(Attack.ranged("pit", 4, 30, 6, 110, 24, t -> pit()));
        a.add(Attack.ranged("tunnel", 8, 44, 7, 170, 64, this::tunnel));
        a.add(Attack.ranged("spoil", 8, 48, 6, 100, 30, this::spoil));
    }

    private boolean before(LivingEntity t) {
        return Math.abs(bearing(t)) < 90;
    }

    private void tunnel(LivingEntity t) {
        play("no", 64);
        root(64);
        sound(net.minecraft.sounds.SoundEvents.SNIFFER_SNIFFING, 5F, 0.6F);
        after(20, () -> {
            Vec3 from = position();
            setInvisible(true);
            KotmFx.crater(server(), from, 2.5, 10);
            sound(net.minecraft.sounds.SoundEvents.SNIFFER_DIGGING, 5F, 0.5F);
            for (int i = 1; i <= 30; i++) {
                int k = i;
                after(i, () -> {
                    Vec3 dest = t.position().subtract(t.getLookAngle().multiply(1, 0, 1).normalize().scale(5));
                    Vec3 at = from.add(dest.subtract(from).scale(k / 30.0));
                    double gy = KotmFx.groundY(level(), at.x, at.y + 2, at.z);
                    var ground = KotmFx.ground(level(), new Vec3(at.x, gy, at.z));
                    server().sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, ground), at.x, gy + 0.3, at.z, 30, 1.2, 0.3, 1.2, 0.2);
                    if (k % 3 == 0) KotmFx.debris(server(), new Vec3(at.x, gy + 0.5, at.z), ground, new Vec3(random.nextGaussian() * 0.15, 0.4, random.nextGaussian() * 0.15));
                    if (k % 5 == 0) level().playSound(null, at.x, gy, at.z, net.minecraft.sounds.SoundEvents.SNIFFER_DIGGING, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.7F);
                    if (k == 30) {
                        teleportTo(dest.x, KotmFx.groundY(level(), dest.x, dest.y + 2, dest.z), dest.z);
                        setInvisible(false);
                        if (t.isAlive()) faceNow(t);
                        bash();
                        strike(position(), 5.5, 30, 1.5, 0.9);
                        KotmFx.crater(server(), position(), 3, 14);
                        KotmFx.shake(server(), position(), 30, 1.2F, 12);
                        expose(50);
                    }
                });
            }
        });
        after(56, () -> setInvisible(false));
    }

    /** A geode torn out of the ground and thrown (attack3): it breaks where it lands and its shards fly out low, all round. */
    private void spoil(LivingEntity t) {
        faceNow(t);
        play("attack3", 30);
        after(4, () -> KotmFx.crater(server(), ahead(3, 0, 0), 1.6, 8));
        after(12, () -> {
            if (!t.isAlive()) return;
            KotmFx.ring(this, t.position(), 3.5, 20, palette());
            toss("geode", ahead(2.5, 3, 0), t.position(), 1.2, 0.06, 2.2F, 5).anim("spin").hit(1.5, (p, e) -> shatter(p)).land(this::shatter);
            sound(net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_BREAK, 5F, 0.5F);
        });
    }

    private void shatter(com.groid.cinematics.added.kotm.fx.KotmPropEntity g) {
        if (g.isRemoved()) return;
        Vec3 c = g.position().add(0, 0.6, 0);
        g.discard();
        for (LivingEntity e : KotmFx.around(level(), this, c, 3.2)) if (KotmFx.hit(this, e, dmg(22), false)) KotmFx.fling(e, c, 0.9, 0.5);
        level().playSound(null, c.x, c.y, c.z, net.minecraft.sounds.SoundEvents.AMETHYST_CLUSTER_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 5F, 0.6F);
        for (int i = 0; i < 8; i++) {
            double an = Math.PI * 2 * i / 8 + random.nextDouble() * 0.3;
            KotmFx.prop(this, "geode", c, 0.8F, 40).anim("spin").falling(0.04).motion(new Vec3(Math.cos(an) * 0.75, 0.3, Math.sin(an) * 0.75))
                    .hit(0.8, (p, e) -> { KotmFx.hit(this, e, dmg(12), true); p.discard(); }).land(net.minecraft.world.entity.Entity::discard);
        }
    }

    private void overhaulTick(LivingEntity t) {}

    @Override
    public FxPalette palette() {
        return FxPalette.VIOLET;
    }

    @Override
    protected String roarAnim() {
        return "roar";
    }

    @Override
    protected String defaultTexture() {
        return "snifferous";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (entityData.get(ASLEEP)) return "cave";
        if (isSprinting()) return "ball";
        return moving ? (isAggressive() ? "run" : "walk") : "idle";
    }

    @Override
    protected String deathAnim() {
        return "roar";
    }

    @Override
    protected String meleeAnim() {
        return "attack";
    }

    @Override
    protected double meleeSpeed() {
        return 0.8D;
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.FALLING_ANVIL);
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        boolean r = super.hurt(s, amount);
        if (r && !level().isClientSide && s.getEntity() != null) {
            if (entityData.get(ASLEEP)) wake();
            else if (waking <= 0 && random.nextFloat() < 0.5F) s.getEntity().hurt(damageSources().thorns(this), 1.0F + random.nextFloat() * 4.0F);
        }
        return r;
    }

    @Override
    protected void combatTick(LivingEntity target) {
        overhaulTick(target);
        if (entityData.get(ASLEEP)) {
            root(5);
            return;
        }
        if (waking > 0) {
            if (--waking == 0) sound(SoundEvents.GENERIC_EXPLODE, 1.5F);
            root(1);
            return;
        }
        if (tickCount % 10 == 0 && level().getFluidState(blockPosition()).isEmpty()) carve(3, 5, 3.0F);
        boolean far = target != null && distanceTo(target) > 16.0D && !isActing();
        setSprinting(far);
        if (far) addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20, 3, false, false));
        if (target != null && !hasRoared) {
            // the first time it sets on a target it stops to roar at it
            hasRoared = true;
            play("roar", 134);
            root(160);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 75, 3));
        }
        if (!isAggressive()) return;
        clock++;
        if (legacyClock()) switch (clock) {
            case 180 -> stomp();
            case 250 -> roar();
            case 340 -> pits();
            case 425 -> bash();
            case 500 -> {
                pit();
                clock = 0;
            }
            default -> {}
        }
    }

    private void wake() {
        entityData.set(ASLEEP, false);
        waking = 50;
        play("awaken", 40);
    }

    private LivingEntity near(double radius) {
        LivingEntity t = getTarget();
        return t != null && t.isAlive() && distanceTo(t) <= radius + getBbWidth() / 2 && !t.isBlocking() ? t : null;
    }

    /** attack2: 12 to the target within reach, 15 ticks in. */
    private void stomp() {
        play("attack2", 16);
        root(20);
        after(12, () -> sound(AnguirusReg.WALK.get(), 1.0F, 1.2F));
        after(15, () -> {
            LivingEntity t = near(4.0D);
            if (t != null) t.hurt(hit(), 12.0F);
            server().sendParticles(ParticleTypes.ASH, getX(), getY(), getZ(), 20, 1.0D, 1.0D, 1.0D, 1.0D);
        });
    }

    /** Roars: weakness and slowness on the target. */
    private void roar() {
        play("roar", 134);
        root(160);
        after(15, () -> {
            LivingEntity t = getTarget();
            if (t == null) return;
            t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1));
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
        });
        after(28, () -> sound(AnguirusReg.ROAR.get(), 1.0F, 1.2F));
    }

    /** attack3: 15 to the target within reach, 22 ticks in. */
    private void bash() {
        play("attack3", 30);
        after(18, () -> sound(SoundEvents.GENERIC_EXPLODE, 1.0F, 1.2F));
        after(22, () -> {
            LivingEntity t = near(4.0D);
            if (t != null) t.hurt(hit(), 15.0F);
            server().sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, getX(), getY(), getZ(), 20, 0.5D, 0.5D, 0.5D, 1.0D);
        });
    }

    /** attack2 again: the ground opens under the target. */
    private void pit() {
        play("attack2", 31);
        root(20);
        after(12, () -> sound(AnguirusReg.WALK.get(), 1.0F, 1.2F));
        after(22, () -> {
            LivingEntity t = getTarget();
            if (t == null) return;
            level().playSound(null, t.blockPosition(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 1.0F, 1.0F);
            server().sendParticles(ParticleTypes.EXPLOSION, t.getX(), t.getY(), t.getZ(), 20, 0.5D, 0.5D, 0.5D, 1.0D);
            hole(t);
        });
    }

    /** The tamed form's ability: everything within 20 falls into its own pit. */
    private void pits() {
        play("attack3", 30);
        root(30);
        after(10, () -> {
            sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.0F);
            for (LivingEntity t : foes(20.0D)) {
                after(5, () -> {
                    server().sendParticles(ParticleTypes.EXPLOSION, t.getX(), t.getY() + 2.0D, t.getZ(), 20, 0.5D, 0.5D, 0.5D, 0.2D);
                    hole(t);
                });
            }
        });
    }

    /** The kaiju_hole template: 8 by 8, from 20 below the feet to 3 above. Answers to mobGriefing. */
    private void hole(LivingEntity t) {
        if (!level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        BlockPos o = BlockPos.containing(t.getX() - 4.0D, t.getY() - 20.0D, t.getZ() - 4.0D);
        for (BlockPos p : BlockPos.betweenClosed(o, o.offset(7, 23, 7))) {
            BlockState s = level().getBlockState(p);
            if (!s.isAir() && !s.is(BlockTags.WITHER_IMMUNE) && s.getBlock().getExplosionResistance() < 1200.0F) level().setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return entityData.get(ASLEEP) ? null : AnguirusReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return AnguirusReg.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return AnguirusReg.ROAR.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        playSound(AnguirusReg.WALK.get(), 0.15F, 1.0F);
    }
}
