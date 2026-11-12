package com.groid.cinematics.added.kotm.vissiyah;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import net.minecraft.util.Mth;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: Vissiyah's three young forms (Kaiju Calamity by kodyd). Each hunts anything alive, not only players as the other KOTM mobs do, because it grows by killing: at 20 kills it turns into
 * the next, and the third into the boss. Not ported: FishToViss (a silverfish hit by a player's poison item was the original's way to start the chain).
 */
public abstract class VissiyahPhase extends KotmBeast {
    // GROID: its own colours for its effects (vfx/kotm/vissiyahphase/, tools/gen_kotm_vfx.py)
    @Override
    public int vfxTint() { return 0xFF7A3C; }

    @Override
    public int vfxTint2() { return 0xFFD08A; }

    private int kills;

    protected VissiyahPhase(EntityType<? extends VissiyahPhase> type, Level level) {
        super(type, level);
        this.xpReward = 199;
    }

    protected abstract EntityType<?> next();

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, false, e -> !(e instanceof KotmBeast)));
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity dead) {
        boolean r = super.killedEntity(level, dead);
        if (++kills >= 20) evolve();
        return r;
    }

    private void evolve() {
        BlockPos p = blockPosition();
        discard();
        next().spawn(server(), p, MobSpawnType.MOB_SUMMONED);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("evolve", this::evolve);
    }

    @Override
    protected void combatTick(LivingEntity target) {}

    @Override
    protected String deathAnim() {
        return "dead";
    }

    @Override
    protected String meleeAnim() {
        return "attack";
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.WITHER) || s.is(DamageTypes.WITHER_SKULL);
    }

    /** A small thing: spider steps and silverfish sounds. */
    /** GROID 0.206: three molten cores spat in a spread at where the quarry is going: modelled (her own pyre core, small), each a blow where it lands. */
    protected void spitCores(LivingEntity t) {
        Vec3 from = ahead(1, 4, 0);
        for (int i = 0; i < 3; i++) {
            Vec3 aim = lead(t, 20).add((random.nextDouble() - 0.5) * 6, 0, (random.nextDouble() - 0.5) * 6), d = aim.subtract(from);
            double flight = Mth.clamp(d.horizontalDistance() / 1.1, 12, 34), g = 0.06;
            KotmFx.ring(this, aim, 2.2, (int) flight, palette());
            KotmFx.prop(this, "vissiyah_pyre", from, 0.35F, (int) flight + 20).falling(g).fixedFacing(random.nextFloat() * 360, 0)
                    .motion(new Vec3(d.x / flight, (d.y + 0.5 * g * flight * flight) / flight, d.z / flight))
                    .hit(0.8, (p, v) -> { if (KotmFx.hit(this, v, dmg(12), false)) v.setSecondsOnFire(3); p.discard(); })
                    .land(p -> {
                        for (LivingEntity v : KotmFx.around(level(), this, p.position(), 2.2)) if (KotmFx.hit(this, v, dmg(10), false)) v.setSecondsOnFire(3);
                        fx("hit", p.position()).send();
                        p.discard();
                    });
        }
        sound(net.minecraft.sounds.SoundEvents.BLAZE_SHOOT, 3F, 0.8F);
    }

    public static class One extends VissiyahPhase {
        public One(EntityType<? extends One> type, Level level) {
            super(type, level);
            this.setMaxUpStep(1.5F);
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.MAX_HEALTH, 50.0D).add(Attributes.ARMOR, 1.0D).add(Attributes.ATTACK_DAMAGE, 5.0D)
                    .add(Attributes.FOLLOW_RANGE, 30.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.1D).add(Attributes.ATTACK_KNOCKBACK, 0.5D);
        }

        @Override
        protected EntityType<?> next() {
            return VissiyahReg.TWO.get();
        }

        /** GROID: a hatchling's lunge with a small blast where it lands (KotmBeast's brain). */
        @Override
        protected void registerAttacks(List<Attack> a) {
            a.add(Attack.ranged("pounce", 3, 14, 4, 60, 24, t -> { play("k_lunge", 24); lungeAt(t, 7, 1.4, 2, 9); }));
        }

        @Override
        public com.groid.cinematics.added.kotm.fx.FxPalette palette() {
            return com.groid.cinematics.added.kotm.fx.FxPalette.RED;
        }

        @Override
        protected boolean hasBossBar() {
            return false;
        }

        @Override
        protected String defaultTexture() {
            return "des_one";
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return SoundEvents.SILVERFISH_AMBIENT;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource s) {
            return SoundEvents.SILVERFISH_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.SILVERFISH_DEATH;
        }

        @Override
        protected void playStepSound(BlockPos pos, BlockState block) {
            playSound(SoundEvents.SPIDER_STEP, 0.15F, 1.0F);
        }
    }

    /** The walker. */
    public static class Two extends VissiyahPhase {
        public Two(EntityType<? extends Two> type, Level level) {
            super(type, level);
            this.setMaxUpStep(3.0F);
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.25D).add(Attributes.MAX_HEALTH, 200.0D).add(Attributes.ARMOR, 6.0D).add(Attributes.ATTACK_DAMAGE, 12.0D)
                    .add(Attributes.FOLLOW_RANGE, 64.0D).add(Attributes.KNOCKBACK_RESISTANCE, 2.5D).add(Attributes.ATTACK_KNOCKBACK, 4.0D);
        }

        @Override
        protected EntityType<?> next() {
            return VissiyahReg.THREE.get();
        }

        /** GROID: the stalker's lunge and lobbed fire (KotmBeast's brain). */
        @Override
        protected void registerAttacks(List<Attack> a) {
            a.add(Attack.ranged("pounce", 3, 18, 4, 70, 24, t -> { play("k_lunge", 24); lungeAt(t, 7, 1.7, 3, 16); }));
            a.add(Attack.ranged("spit_fire", 8, 40, 3, 120, 40, t -> { play("k_cast", 40); after(14, () -> spitCores(t)); }));     // GROID 0.206: molten cores (modelled), not balls of light
        }

        @Override
        public com.groid.cinematics.added.kotm.fx.FxPalette palette() {
            return com.groid.cinematics.added.kotm.fx.FxPalette.RED;
        }

        @Override
        protected String defaultTexture() {
            return "des_twotex";
        }

        @Override
        protected boolean immuneTo(DamageSource s) {
            return super.immuneTo(s) || s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS);
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return VissiyahReg.IDLE.get();
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource s) {
            return VissiyahReg.HURT.get();
        }

        @Override
        protected SoundEvent getDeathSound() {
            return VissiyahReg.ROAR.get();
        }

        @Override
        protected void playStepSound(BlockPos pos, BlockState block) {
            playSound(VissiyahReg.WALK.get(), 0.15F, 1.0F);
        }
    }

    /** The flier: goes straight for the target's eyes. */
    public static class Three extends VissiyahPhase {
        public Three(EntityType<? extends Three> type, Level level) {
            super(type, level);
            this.xpReward = 1995;
            this.setMaxUpStep(3.0F);
            this.moveControl = new FlyingMoveControl(this, 10, true);
            this.setNoGravity(true);
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.35D).add(Attributes.MAX_HEALTH, 400.0D).add(Attributes.ARMOR, 12.0D).add(Attributes.ATTACK_DAMAGE, 16.0D)
                    .add(Attributes.FOLLOW_RANGE, 98.0D).add(Attributes.KNOCKBACK_RESISTANCE, 2.5D).add(Attributes.ATTACK_KNOCKBACK, 4.0D).add(Attributes.FLYING_SPEED, 0.35D);
        }

        @Override
        protected PathNavigation createNavigation(Level world) {
            return new FlyingPathNavigation(this, world);
        }

        /** GROID: the flier's dive and a short breath (KotmBeast's brain). */
        @Override
        protected void registerAttacks(List<Attack> a) {
            a.add(Attack.ranged("dive", 6, 40, 4, 90, 32, t -> { play("k_dive", 32); diveAt(t, 8, 1.5, 4, 24); }));
            a.add(Attack.ranged("rake_dive", 4, 30, 4, 100, 32, t -> { play("k_dive", 32); diveAt(t, 6, 1.7, 2.5, 20); }));      // GROID 0.206: in place of its breath beam
        }

        @Override
        public com.groid.cinematics.added.kotm.fx.FxPalette palette() {
            return com.groid.cinematics.added.kotm.fx.FxPalette.RED;
        }

        @Override
        protected void registerGoals() {
            super.registerGoals();
            this.goalSelector.addGoal(1, new Goal() {
                {
                    setFlags(EnumSet.of(Flag.MOVE));
                }

                @Override
                public boolean canUse() {
                    return getTarget() != null && !getMoveControl().hasWanted();
                }

                @Override
                public boolean canContinueToUse() {
                    return getMoveControl().hasWanted() && getTarget() != null && getTarget().isAlive();
                }

                @Override
                public void start() {
                    Vec3 v = getTarget().getEyePosition(1.0F);
                    moveControl.setWantedPosition(v.x, v.y, v.z, 4.0D);
                }

                @Override
                public void tick() {
                    LivingEntity t = getTarget();
                    if (getBoundingBox().intersects(t.getBoundingBox())) {
                        doHurtTarget(t);
                    } else if (distanceToSqr(t) < 38.0D) {
                        Vec3 v = t.getEyePosition(1.0F);
                        moveControl.setWantedPosition(v.x, v.y, v.z, 4.0D);
                    }
                }
            });
        }

        @Override
        protected EntityType<?> next() {
            return VissiyahReg.VISSIYAH.get();
        }

        @Override
        protected String defaultTexture() {
            return "des_three";
        }

        @Override
        protected String loopAnim(boolean moving) {
            return "flying";
        }

        @Override
        protected boolean immuneTo(DamageSource s) {
            return super.immuneTo(s) || s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.DROWN) || s.is(DamageTypes.FALLING_ANVIL);
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return VissiyahReg.IDLE.get();
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource s) {
            return VissiyahReg.HURT.get();
        }

        @Override
        protected SoundEvent getDeathSound() {
            return VissiyahReg.ROAR.get();
        }
    }
}
