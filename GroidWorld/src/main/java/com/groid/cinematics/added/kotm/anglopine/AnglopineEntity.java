package com.groid.cinematics.added.kotm.anglopine;

import com.groid.cinematics.added.kotm.KotmBeast;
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
    private static final EntityDataAccessor<Boolean> ROLLING = SynchedEntityData.defineId(AnglopineEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int ROLL_TICKS = 200;
    private static final double ROLL_SPEED = 0.35D;

    private int clock;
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
        moves.put("burst", this::burst);
        moves.put("flurry", this::flurry);
        moves.put("roll", this::startRoll);
        moves.put("roar", this::roar);
    }

    /**
     * GROID: the combat brain's moves (KotmBeast.Attack): its own burst, flurry and boulder roll; a quill slam, a quill spin of crescents and a claw up close; a spike field round the target, a leap and a quill volley at range; below half health, the earth shattered in spike lines all round and a mushroom cloud. Animations: tools/gen_kotm_anims.py (k_*); effects: added/kotm/fx.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        // its own kit (2026-11-08): its own art (KotmPropEntity, tools/port_kotm_props.py); the shared moves below are rare fillers
        a.add(Attack.ranged("abyss_maw", 0, 26, 7, 140, 50, t -> abyssMaw(t)));
        a.add(Attack.ranged("quill_line", 6, 40, 7, 110, 34, t -> quillLine(t)));
        a.add(Attack.ranged("sand_ambush", 8, 48, 6, 200, 56, t -> sandAmbush(t)));
        a.add(Attack.ranged("anglers_abyss", 0, 60, 7, 420, 90, t -> anglersAbyss(t)).rage());
        // third wave: a quill tornado, rows of spikes marching out, a grab and a slam, a sand fissure.
        a.add(Attack.ranged("quill_tornado", 6, 50, 1, 220, 40, t -> { play("k_cast", 44); after(14, () -> tornadoes(1, 2.5F, 14, 160, 26)); }));
        a.add(Attack.ranged("spike_rows", 6, 40, 1, 150, 30, t -> move("k_stomp", 30, 10, () -> { for (int i = -1; i <= 1; i++) { setYRot(getYRot() + i * 22); spikeLine(t, 8, 2.6, 2, 5, 22); } })));
        a.add(Attack.melee("grab_slam", 6, 1, 140, 46, t -> { play("k_grab", 44); if (grab(t, 5, 5, 30, 28)) after(31, () -> KotmFx.wave(this, position(), 12, 1.0, 2.2, dmg(16), palette())); }));
        a.add(Attack.ranged("sand_fissure", 6, 40, 1, 140, 34, t -> move("k_stomp", 30, 6, () -> fissure(t, 30, 12, 26, net.minecraft.world.level.block.Blocks.SANDSTONE.defaultBlockState()))));
        // signature: the anglerfish lure. A blinding flash from its lure and a lunge on the dazzled; quills rained from the sky; spikes burrowing after the target.
        a.add(Attack.ranged("lure_flash", 4, 30, 1, 180, 40, t -> {
            play("k_beat", 40);
            after(14, () -> { KotmFx.blast(this, ahead(1, 5, 0), 3, 0, false, palette()); for (LivingEntity v : KotmFx.around(level(), this, position(), 26)) v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.BLINDNESS, 60, 0)); KotmFx.screen.flashNear(position(), 30, palette().rgb, 0.6F, 0.05F); });
            after(20, () -> { LivingEntity tt = getTarget(); if (tt != null) lungeAt(tt, 4, 2.4, 4, 32); });
        }));
        a.add(Attack.ranged("quill_rain", 6, 50, 1, 160, 40, t -> { play("k_cast", 44); skyRain(t, 14, 8, 30, 0.5F, 12, 2.5F, null, -1); }));
        a.add(Attack.ranged("burrowing_spikes", 4, 40, 1, 150, 40, t -> { play("k_stomp", 30); for (int i = 0; i < 4; i++) after(6 + i * 9, () -> { LivingEntity tt = getTarget(); if (tt != null) KotmFx.pillar(this, tt.position(), 6, 1.6F, 12, dmg(26)); }); }));
        a.add(Attack.melee("burst", 7, 1, 40, 30, t -> { faceNow(t); burst(); }));
        a.add(Attack.melee("flurry", 7, 1, 60, 39, t -> { faceNow(t); flurry(); }));
        a.add(Attack.melee("quill_slam", 11, 1, 70, 36, t -> { faceNow(t); play("k_slam", 36); slamAt(ahead(4.5, 0, 0), 15, 5, 32, 15); }));
        a.add(Attack.melee("quill_spin", 9, 1, 90, 26, t -> { play("k_spin", 26); after(6, () -> spinFor(14)); after(9, () -> { slashRing(8, 2, 7, 22); KotmFx.wave(this, position(), 11, 1.0, 2.0, dmg(18), palette()); }); }));
        a.add(Attack.melee("claw", 8, 1, 40, 24, t -> move("k_swipe", 24, 9, () -> slashAt(t, 3, 8, 20, 22))));
        a.add(Attack.ranged("spike_field", 6, 44, 1, 130, 30, t -> move("k_stomp", 30, 12, () -> spikeCage(t, 7, 3.5, 6, 26))));
        a.add(Attack.ranged("roll", 10, 50, 1, 200, 40, t -> startRoll()));
        a.add(Attack.ranged("leap", 14, 44, 1, 180, 34, t -> move("k_leap", 32, 9, () -> leapAt(t, 10, 6, 40))));
        a.add(Attack.ranged("quill_volley", 8, 50, 1, 150, 44, t -> { play("k_cast", 44); for (int i = 0; i < 3; i++) after(8 + i * 9, () -> lob(t, ahead(0, 6, 0), 5, 12, 0.6F, 12, 2.5F)); }));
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
        if (tickCount % 10 == 0 && level().getFluidState(blockPosition().below()).isEmpty()) carve(3, entityData.get(ROLLING) ? 6 : 7, 3.0F);
        if (entityData.get(ROLLING)) {
            rollTick(target);
            return;
        }
        if (target == null || !target.isAlive()) {
            clock = 0;
            busy = false;
            idleRoar();
            return;
        }
        if (busy) return;
        clock++;
        if (clock == 90 || clock == 130 || clock == 190) sound(SoundEvents.GENERIC_EXPLODE, 2.0F, 0.2F);
        if (clock == 150 || clock == 230) for (int i = 0; i < 5; i++) sound(SoundEvents.THORNS_HIT, 1.0F, 0.2F);
        if (distanceTo(target) <= 5.0D + getBbWidth() / 2) {
            // the original's 5, from the centre, could not be met by anything but a body inside this one
            if (legacyClock()) switch (clock) {
                case 80, 120, 180 -> burst();
                case 140, 220 -> flurry();
                default -> {}
            }
        }
        if (legacyClock() && clock == 300) startRoll();
        if (clock >= 600) clock = 0;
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
                server().sendParticles(ParticleTypes.EXPLOSION, t.getX(), t.getY(), t.getZ(), 20, 1.0D, 1.0D, 1.0D, 0.3D);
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
        server().sendParticles(ParticleTypes.ENCHANTED_HIT, t.getX(), t.getY() + 1.0D, t.getZ(), 5, 0.3D, 0.3D, 0.3D, 0.1D);
        level().playSound(null, t.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, net.minecraft.sounds.SoundSource.HOSTILE, 0.8F, 0.7F + random.nextFloat() * 0.3F);
    }

    private void startRoll() {
        busy = true;
        rollTime = 0;
        getNavigation().stop();
        play("transform_roll", 27);
        after(20, () -> entityData.set(ROLLING, true));
    }

    /** Ten seconds rolling at the target, 2 damage a tick to all it touches. */
    private void rollTick(LivingEntity target) {
        rollTime++;
        getNavigation().stop();
        if (target != null) {
            Vec3 d = new Vec3(target.getX() - getX(), 0.0D, target.getZ() - getZ()).normalize();
            setDeltaMovement(d.x * ROLL_SPEED, getDeltaMovement().y, d.z * ROLL_SPEED);
            setYRot((float) (Math.atan2(d.z, d.x) * 180.0D / Math.PI) - 90.0F);
            yBodyRot = getYRot();
        }
        for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(2.2D), e -> e != this && !(e instanceof KotmBeast) && !e.isSpectator())) {
            v.hurt(hit(), 2.0F);
            v.push((v.getX() - getX()) * 0.5D, 0.4D, (v.getZ() - getZ()) * 0.5D);
            v.hurtMarked = true;
        }
        if (rollTime >= ROLL_TICKS) {
            entityData.set(ROLLING, false);
            busy = false;
            setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
            play("transform_monster", 28);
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

    // ---- its own kit --------------------------------------------------------------------------------------------------------------------

    /** A sandstorm whirls up round it, pulling everyone toward its jaws, then it lunges. */
    private void abyssMaw(LivingEntity t) {
        play("k_cast", 24);
        var s = prop("angl/sandstorm", position(), 4F, 0, 40, false);
        if (s != null) s.ride(Vec3.ZERO);
        pullIn(22, 30, 0);
        after(28, () -> { play("k_lunge", 20); lungeAt(t, 2, 1.6, 4, 34); });
    }

    /** Quills burst up out of the sand in a line racing at the target. */
    private void quillLine(LivingEntity t) {
        faceNow(t);
        play("k_stomp", 30);
        Vec3 d = t.position().subtract(position()).multiply(1, 0, 1).normalize();
        for (int i = 0; i < 10; i++) { int n = i; after(8 + n * 2, () -> { Vec3 at = onGround(position().add(d.scale(getBbWidth() * 0.5 + 2 + n * 2.6))); prop("angl/quills", at, 1.8F, random.nextFloat() * 360, 30, false); hitAt(at, 2, dmg(18), 0.2, 1.4); }); }
    }

    /** Sinks into the sand; sand columns erupt round the target and it bursts up through the middle in a crown of quills. */
    private void sandAmbush(LivingEntity t) {
        play("k_stomp", 20); root(52);
        after(8, () -> addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.INVISIBILITY, 36, 0, false, false)));
        after(16, () -> { LivingEntity tt = getTarget(); if (tt == null) return; Vec3 at = onGround(tt.position());
            for (int i = 0; i < 6; i++) { double a2 = Math.PI / 3 * i; Vec3 p = onGround(at.add(Math.cos(a2) * 4, 0, Math.sin(a2) * 4)); after(i * 2, () -> { prop("angl/sand_column", p, 2.2F, 0, 40, false); hitAt(p, 2, dmg(12), 0.4, 1.0); }); }
            after(22, () -> { teleportTo(at.x, at.y, at.z); prop("angl/quills", at, 3F, 0, 40, false); hitAt(at, 5, dmg(38), 1.2, 1.4); KotmFx.crater(server(), at, 3, 20); }); });
    }

    /** Everything dark but its lure; a great sandstorm drags all toward it, then quills burst up in rings all round. */
    private void anglersAbyss(LivingEntity t) {
        play("k_cast", 90); root(90);
        for (LivingEntity v : KotmFx.around(level(), this, position(), 48)) v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DARKNESS, 120, 0));
        addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.GLOWING, 100, 0, false, false));
        var s = prop("angl/sandstorm", position(), 9F, 0, 70, false);
        if (s != null) s.ride(Vec3.ZERO);
        pullIn(28, 60, 0);
        for (int r = 0; r < 3; r++) { int rr = r; after(62 + rr * 6, () -> { int n = 10 + rr * 6; for (int i = 0; i < n; i++) { double a2 = 2 * Math.PI * i / n; Vec3 at = onGround(position().add(Math.cos(a2) * (5 + rr * 6), 0, Math.sin(a2) * (5 + rr * 6))); prop("angl/quills", at, 2F, random.nextFloat() * 360, 30, false); } hitAt(position(), 6 + rr * 6, dmg(24), 1.0, 1.2); }); }
    }

    @Override
    protected String[][] bodyBlows() {
        return new String[][] {
                {"maw_snap", "attack", "0.8", "0.5", "bite"},
                {"quill_swat", "attack2", "1.5", "0.5", "swipe"},
                {"body_crush", "attack3", "1.9", "0.55", "slam"}
        };
    }
}
