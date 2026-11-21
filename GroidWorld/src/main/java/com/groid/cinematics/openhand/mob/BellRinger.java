package com.groid.cinematics.openhand.mob;

import com.groid.cinematics.openhand.HandFx;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Bell-Ringer: the Cult of Azazel's Bellemoth (a walking bell under a yoke of hammers; MIT, see NOTICE-occult.txt), the one who keeps the rite. While the rite is
 * performed it stands on its plinth at the altar's north gate and <b>tolls</b> (the Calling asks it to, every other second): the rite goes on only while it rings, and if
 * it falls before the rite is complete the Calling is broken. The Believers' prayer wards it: it takes {@link #PER_BELIEVER} less of every blow for each Believer
 * praying within {@link #WARD_R} (never less than {@link #MIN_WARD}).
 * <p>Once the Hierophant stands it steps down and fights, and every {@link #PULSE_EVERY} ticks it tolls for the cult: a gold ring is drawn about it while the hammers
 * rise, and when they fall the cult within reach is strengthened and quickened, and every player inside the ring is struck, slowed and thrown out.
 */
public final class BellRinger extends OccultMob {
    public static final float PER_BELIEVER = 0.12F, MIN_WARD = 0.28F;
    public static final double WARD_R = 24;
    private static final int PULSE_EVERY = 160, STRIKE = 12;
    private static final double PULSE_R = 12;
    private BlockPos plinth;
    private int strikeAt = -1, nextPulse = 80;
    private boolean pulse;
    private float tollVol = 3F, tollPitch = 0.5F;

    public BellRinger(EntityType<? extends Monster> type, Level level) {
        super(type, level, "bell_ringer", "rise", 35, null, 40);
        xpReward = 80;
    }

    public static AttributeSupplier.Builder attributes() {
        return stats(420, 16, 20, 0.22).add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
    }

    @Override
    protected String[] moves() {
        return new String[]{"toll"};
    }

    /** Held on its plinth (the rite): it does not leave it. Null lets it go. */
    public void anchor(BlockPos at) {
        plinth = at == null ? null : at.immutable();
    }

    public boolean anchored() {
        return plinth != null;
    }

    /** One toll of the rite (server): the hammers rise and fall on the bell; the sound comes with the blow. */
    public void ring(float vol, float pitch) {
        if (isRising() || strikeAt >= 0) return;
        tollVol = vol;
        tollPitch = pitch;
        pulse = false;
        act("toll");
        strikeAt = tickCount + STRIKE;
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || plinth != null;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        if (plinth != null && position().distanceToSqr(Vec3.atBottomCenterOf(plinth)) > 2.5) teleportTo(plinth.getX() + 0.5, plinth.getY(), plinth.getZ() + 0.5);
        if (strikeAt >= 0 && level() instanceof ServerLevel sl) {
            if (pulse) HandFx.ring(sl, position().add(0, 0.15, 0), PULSE_R, 48, HandFx.GOLD);
            if (tickCount >= strikeAt) {
                strikeAt = -1;
                HandFx.bell(sl, blockPosition(), tollVol, tollPitch);
                if (pulse) strike(sl);
            }
        }
    }

    @Override
    protected void work(ServerLevel level, LivingEntity t) {
        if (plinth != null || strikeAt >= 0 || tickCount < nextPulse || distanceTo(t) > PULSE_R + 6) return;
        nextPulse = tickCount + PULSE_EVERY;
        ring(4F, 0.6F);
        pulse = true;
        busyUntil = tickCount + STRIKE + 6;
        getNavigation().stop();
    }

    /** The toll lands for the cult: its own are strengthened, players inside the ring are struck and thrown out. */
    private void strike(ServerLevel level) {
        HandFx.ring(level, position().add(0, 0.4, 0), PULSE_R, 64, HandFx.CRIMSON);
        for (OccultMob m : level.getEntitiesOfClass(OccultMob.class, getBoundingBox().inflate(PULSE_R + 4), e -> e != this && e.isAlive() && !(e instanceof Believer))) {
            m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120, 0));
            m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 0));
            HandFx.line(level, position().add(0, 3, 0), m.position().add(0, m.getBbHeight() * 0.6, 0), HandFx.GOLD);
        }
        for (Player p : playersNear(position(), PULSE_R)) {
            p.hurt(damageSources().indirectMagic(this, this), (float) (getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.4));
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
            Vec3 out = p.position().subtract(position()).multiply(1, 0, 1);
            out = out.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : out.normalize();
            p.push(out.x * 0.9, 0.35, out.z * 0.9);
            p.hurtMarked = true;
        }
    }

    /** How many Believers pray within reach of it. */
    public int believersNear() {
        return level().getEntitiesOfClass(Believer.class, getBoundingBox().inflate(WARD_R, 8, WARD_R), Believer::isAlive).size();
    }

    @Override
    public float capScale() {
        return super.capScale() * Math.max(MIN_WARD, 1F - PER_BELIEVER * believersNear());
    }

    @Override
    protected float wardFactor(DamageSource source) {
        return super.wardFactor(source) * Math.max(MIN_WARD, 1F - PER_BELIEVER * believersNear());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        if (plinth != null) t.putLong("GroidPlinth", plinth.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        plinth = t.contains("GroidPlinth") ? BlockPos.of(t.getLong("GroidPlinth")) : null;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BELL_RESONATE;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 300;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ANVIL_PLACE;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BELL_BLOCK;
    }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        playSound(SoundEvents.IRON_GOLEM_STEP, 0.9F, 0.5F);
    }
}
