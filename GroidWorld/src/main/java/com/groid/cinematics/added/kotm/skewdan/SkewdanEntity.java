package com.groid.cinematics.added.kotm.skewdan;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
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
 * GROID: the Skewdan (King Of The Mobsters, Caligan Beta Update, by kodyd), the hostile "Skewdan Enemy" of the original: a winged, fire-breathing beast. In the original it answered the blows it took with
 * one of its claws (attack3, 15 at 25), the rend (attack4, 15 at 47 and 53), the area swipe (attack2, 10 at 30) or its roar; the mounted form fired fireballs two by two (the original's player
 * key, here its own fire breath). The brain picks them now, each on its animation's own tick. Not ported: taming, sitting and sleeping, the chef, the flying form, the staff, the saddle.
 */
public class SkewdanEntity extends KotmBeast {
    public SkewdanEntity(EntityType<? extends SkewdanEntity> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.setMaxUpStep(7.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.MAX_HEALTH, 900.0D).add(Attributes.ARMOR, 10.0D).add(Attributes.ATTACK_DAMAGE, 24.0D)
                .add(Attributes.FOLLOW_RANGE, 112.0D).add(Attributes.KNOCKBACK_RESISTANCE, 4.0D).add(Attributes.ATTACK_KNOCKBACK, 5.0D);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("roar", this::roar);
    }

    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(Attack.melee("claw", 6, 6, 20, 24, t -> { faceNow(t); move("attack", 30, 12, () -> claw(3.5, 2.2, 0, 3.2, 18, 0.7)); }).then("swipe"));
        a.add(Attack.melee("swipe", 7, 5, 30, 34, t -> { faceNow(t); move("attack3", 30, 14, () -> claw(3.8, 2.4, 0, 3.6, 26, 1.0)); }));
        a.add(Attack.melee("rend", 7, 4, 80, 62, this::rend));
        a.add(Attack.melee("wing_sweep", 8, 4, 100, 40, this::wingSweep));
        a.add(Attack.ranged("fire_breath", 5, 46, 6, 130, 88, this::fireBreath));
        a.add(Attack.ranged("roar_slam", 0, 16, 2, 300, 90, t -> roar()));
        a.add(Attack.ranged("fire_nova", 0, 24, 3, 320, 96, this::fireNova).rage());
    }

    /** Whoever is within {@code r} of a claw ({@code fwd} ahead, {@code up} high, {@code side} to its right) is struck and thrown. */
    private boolean claw(double fwd, double up, double side, double r, float damage, double out) {
        Vec3 at = ahead(fwd, up, side);
        boolean any = false;
        for (LivingEntity v : KotmFx.around(level(), this, at, r)) {
            if (!KotmFx.hit(this, v, dmg(damage), true)) continue;
            KotmFx.fling(v, position(), out, 0.3);
            server().sendParticles(ParticleTypes.CRIT, v.getX(), v.getY() + 1, v.getZ(), 10, 0.4, 0.5, 0.4, 0.3);
            any = true;
        }
        sound(SkewdanReg.ATTACK.get(), 1.5F);
        return any;
    }

    /** attack4: two blows at 47 and 53, the second heavier, the target caught between them. */
    private void rend(LivingEntity t) {
        faceNow(t);
        play("attack4", 62);
        root(56);
        after(47, () -> { faceNow(t); claw(3.8, 2.4, -1.2, 3.6, 20, 0.3); });
        after(53, () -> { faceNow(t); claw(3.8, 2.4, 1.2, 3.8, 30, 1.6); });
    }

    /** attack2, the area swipe (10 at 30): both wings out, everything round it is thrown off. */
    private void wingSweep(LivingEntity t) {
        faceNow(t);
        KotmFx.ring(this, position(), 7.5, 30, FxPalette.ORANGE);
        play("attack2", 40);
        root(36);
        after(30, () -> {
            for (LivingEntity v : KotmFx.around(level(), this, position(), 7.5)) {
                if (!KotmFx.hit(this, v, dmg(24), true)) continue;
                KotmFx.fling(v, position(), 1.6, 0.45);
            }
            KotmFx.wave(this, position(), 11, 0.8, 1.6, dmg(8), FxPalette.ORANGE);
            sound(SoundEvents.PHANTOM_FLAP, 4F, 0.5F);
        });
    }

    /** The mounted form's two by two fireballs, here its own: the roar pose with the mouth open, four fire balls straight at the target in two salvos. */
    private void fireBreath(LivingEntity t) {
        faceNow(t);
        play("roar", 90);
        root(90);
        sound(SkewdanReg.ROAR.get(), 4F);
        for (int salvo = 0; salvo < 2; salvo++) {
            after(34 + salvo * 18, () -> {
                LivingEntity v = getTarget() != null ? getTarget() : t;
                faceNow(v);
                Vec3 from = ahead(3.2, 4.6, 0), to = v.position().add(0, v.getBbHeight() * 0.5, 0);
                Vec3 aim = to.subtract(from).normalize();
                for (int i = 0; i < 2; i++) {
                    Vec3 d = aim.add((random.nextDouble() - 0.5) * 0.12, (random.nextDouble() - 0.5) * 0.08, (random.nextDouble() - 0.5) * 0.12).normalize().scale(1.8);
                    KotmFx.orb(this, from, d, 1.1F, dmg(18), 3.0F, FxPalette.ORANGE);
                }
                sound(SoundEvents.BLAZE_SHOOT, 4F, 0.7F);
                server().sendParticles(ParticleTypes.FLAME, from.x, from.y, from.z, 24, 0.4, 0.3, 0.4, 0.15);
            });
        }
    }

    /** The roar (4 seconds): the ground shakes and everything near it is slowed and shoved. */
    private void roar() {
        play("roar", 80);
        root(70);
        sound(SkewdanReg.ROAR.get(), 5F);
        KotmFx.shake(server(), position(), 36, 1.0F, 40);
        after(24, () -> {
            KotmFx.wave(this, position(), 16, 0.8, 1.8, dmg(10), FxPalette.ORANGE);
            for (LivingEntity v : KotmFx.around(level(), this, position(), 14)) {
                KotmFx.fling(v, position(), 0.8, 0.15);
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1, false, false));
            }
        });
    }

    /** Enraged: it roars and ringed fire breaks out round it, all the way out. */
    private void fireNova(LivingEntity t) {
        play("roar", 90);
        root(90);
        sound(SkewdanReg.ROAR.get(), 5F, 0.7F);
        KotmFx.ring(this, position(), 14, 50, FxPalette.RED);
        after(50, () -> {
            KotmFx.blast(this, position(), 13, dmg(30), false, FxPalette.RED);
            KotmFx.wave(this, position(), 22, 0.9, 2.2, dmg(14), FxPalette.RED);
            KotmFx.shake(server(), position(), 40, 1.3F, 20);
        });
    }

    @Override
    protected void combatTick(LivingEntity target) {
        if (target != null && tickCount % 8 == 0 && !isActing()) carve(3, 7, 2.5F);
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.CRAMMING) || s.is(DamageTypes.IN_WALL) || s.is(DamageTypes.DROWN);
    }

    @Override
    protected String defaultTexture() {
        return "skew";
    }

    @Override
    protected String walkAnim() {
        return "walking";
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
    protected String roarAnim() {
        return "roar";
    }

    @Override
    protected String meleeAnim() {
        return "attack";
    }

    @Override
    public FxPalette palette() {
        return FxPalette.ORANGE;
    }

    @Override
    protected double meleeReachSqr(LivingEntity target) {
        return 30.0D + target.getBbWidth();
    }

    @Override
    public SoundEvent getAmbientSound() {
        return SkewdanReg.IDLE.get();
    }

    @Override
    public SoundEvent getHurtSound(DamageSource ds) {
        return SkewdanReg.HURT.get();
    }

    @Override
    public SoundEvent getDeathSound() {
        return SkewdanReg.DEAD.get();
    }

    @Override
    public void playStepSound(BlockPos pos, BlockState block) {
        playSound(SoundEvents.HOGLIN_STEP, 0.5F, 0.6F);
    }
}
