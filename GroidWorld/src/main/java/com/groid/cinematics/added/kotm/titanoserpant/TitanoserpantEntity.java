package com.groid.cinematics.added.kotm.titanoserpant;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Titanoserpant (King Of The Mobsters, Caligan Beta Update, by kodyd): a clawed, tailed serpent. The wild one of the original answered the blows it took with a claw (15 at 34), the tail
 * whip (15 at 25), the spin (20 at 28) or the tail whip again; its sonar blast was the rider's key. The brain picks them now, each on its animation's own tick, and the sonar is its own. It
 * wakes the way the original's sleeping one did (awaken). The tamed forms' colours (blue, purple, green, orange, gray) are random skins here. Not ported: taming, riding, the armour set, the
 * absorb and defeated chain, the water forms, the sleeping and sitting.
 */
public class TitanoserpantEntity extends KotmBeast {
    // GROID: its own colours for its effects (vfx/kotm/titanoserpant/, tools/gen_kotm_vfx.py)
    @Override
    public int vfxTint() { return 0x3AF2B8; }

    @Override
    public int vfxTint2() { return 0x1A6BFF; }

    private static final String[] SKINS = {"titanoserpant", "titanoserpant", "titanoserpant_blue", "titanoserpant_purple", "titanoserpant_green", "titanoserpant_orange", "titanoserpant_gray"};
    /** awaken is 2.25 seconds. */
    private static final int RISE = 45;

    public TitanoserpantEntity(EntityType<? extends TitanoserpantEntity> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.setMaxUpStep(3.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.26D).add(Attributes.MAX_HEALTH, 1000.0D).add(Attributes.ARMOR, 8.0D).add(Attributes.ATTACK_DAMAGE, 22.0D)
                .add(Attributes.FOLLOW_RANGE, 96.0D).add(Attributes.KNOCKBACK_RESISTANCE, 3.0D).add(Attributes.ATTACK_KNOCKBACK, 4.0D);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("roar", this::roar);
    }

    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(Attack.melee("bite", 5, 6, 16, 18, t -> { faceNow(t); move("bite", 14, 7, () -> bite(2.6, 1.6, 0, 2.4, 14)); }).then("claw"));
        a.add(Attack.melee("claw", 6, 5, 30, 40, t -> { faceNow(t); move("claw", 38, 22, () -> bite(2.8, 1.8, 0, 3.0, 24)); }));
        a.add(Attack.melee("tail_whip", 8, 5, 40, 44, this::tailWhip));
        a.add(Attack.melee("spin", 8, 4, 100, 42, this::spin).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("sonar", 4, 44, 5, 220, 140, this::sonar).tag(KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("roar_shove", 0, 14, 2, 300, 66, t -> roar()).tag(KotmBeast.GUARD));
        a.add(Attack.ranged("quake_rush", 0, 40, 3, 300, 90, this::rush).rage().tag(KotmBeast.GAP));
    }

    /** Whoever is within {@code r} of the jaws or claws ({@code fwd} ahead, {@code up} high, {@code side} to its right) is struck. */
    private boolean bite(double fwd, double up, double side, double r, float damage) {
        Vec3 at = ahead(fwd, up, side);
        boolean any = false;
        for (LivingEntity v : KotmFx.around(level(), this, at, r)) {
            if (!KotmFx.hit(this, v, dmg(damage), true)) continue;
            KotmFx.fling(v, position(), 0.5, 0.2);
            any = true;
        }
        sound(SoundEvents.RAVAGER_ATTACK, 2F, 0.8F);
        return any;
    }

    /** The tail whip (tailwhip, 15 at 25): the tail comes round from behind, so it hits wide on both flanks and behind it. */
    private void tailWhip(LivingEntity t) {
        faceNow(t);
        play("tailwhip", 46);
        root(40);
        after(25, () -> {
            Vec3 tail = ahead(-4.5, 1.2, 0);
            for (LivingEntity v : KotmFx.around(level(), this, tail, 5.5)) {
                if (!KotmFx.hit(this, v, dmg(26), true)) continue;
                KotmFx.fling(v, position(), 1.5, 0.4);
            }
            fx("hit", tail.add(0, 1, 0)).send();
            sound(SoundEvents.RAVAGER_STEP, 3F, 0.6F);
        });
    }

    /** The spin (spin, 20 at 28): the whole body comes round and everything near it goes flying. */
    private void spin(LivingEntity t) {
        faceNow(t);
        KotmFx.ring(this, position(), 7, 28, FxPalette.BLUE);
        play("spin", 44);
        root(40);
        after(28, () -> {
            for (LivingEntity v : KotmFx.around(level(), this, position(), 7)) {
                if (!KotmFx.hit(this, v, dmg(34), true)) continue;
                KotmFx.fling(v, position(), 1.8, 0.5);
            }
            KotmFx.wave(this, position(), 10, 0.8, 1.4, dmg(8), FxPalette.BLUE);
            fx("blast", position()).send();
            sound(SoundEvents.GENERIC_EXPLODE, 2F, 0.8F);
        });
    }

    /** The sonar blast (range, 6.5 seconds): three pulses out of its jaws, each a ring that spreads over the ground and shoves, deafens and slows. */
    private void sonar(LivingEntity t) {
        faceNow(t);
        play("range", 130);
        root(130);
        sound(TitanoserpantReg.ROAR.get(), 4F, 0.8F);
        for (int k : new int[] {48, 78, 108}) after(k, () -> {
            faceNow(t);
            sound(TitanoserpantReg.SONAR.get(), 4F, 1F);
            KotmFx.wave(this, position(), 30, 1.1, 2.0, dmg(16), FxPalette.BLUE);
            fxOn("sonar", 0, 2, 0).send();
            KotmFx.shake(server(), position(), 30, 0.8F, 10);
            for (LivingEntity v : KotmFx.around(level(), this, position(), 24)) {
                KotmFx.fling(v, position(), 0.7, 0.15);
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, false, false));
            }
        });
    }

    private void roar() {
        play("roar", 66);
        root(60);
        sound(TitanoserpantReg.ROAR.get(), 5F);
        KotmFx.shake(server(), position(), 36, 1.0F, 30);
        after(14, () -> {
            for (LivingEntity v : KotmFx.around(level(), this, position(), 16)) {
                KotmFx.fling(v, position(), 0.9, 0.2);
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1, false, false));
            }
            KotmFx.wave(this, position(), 18, 0.8, 1.6, dmg(8), FxPalette.BLUE);
            fx("enrage", position()).send();
        });
    }

    /** Enraged: it roars, then comes at the target twice in a row, crawling. */
    private void rush(LivingEntity t) {
        fxOn("rush", 0, 0, 0).send();
        roar();
        for (int k : new int[] {64, 96}) after(k, () -> {
            LivingEntity v = getTarget() != null ? getTarget() : t;
            lungeAt(v, 10, 1.4, 4.5, 30);
        });
        root(60);
    }

    @Override
    protected void combatTick(LivingEntity target) {
        if (target != null && tickCount % 10 == 0 && !isActing()) carve(2, 5, 2.0F);
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return age() < RISE || s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.CRAMMING) || s.is(DamageTypes.IN_WALL) || s.is(DamageTypes.DROWN);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData data, net.minecraft.nbt.CompoundTag tag) {
        setTexture(SKINS[random.nextInt(SKINS.length)]);
        return super.finalizeSpawn(world, difficulty, reason, data, tag);
    }

    @Override
    protected String defaultTexture() {
        return "titanoserpant";
    }

    @Override
    protected String walkAnim() {
        return "walk";
    }

    @Override
    public String ownLoop() {
        return isInWaterOrBubble() ? "swiming" : null;
    }

    @Override
    protected String loopAnim(boolean moving) {
        return isInWaterOrBubble() ? "swiming" : moving ? "walk" : "idle";
    }

    @Override
    protected String birthAnim() {
        return "awaken";
    }

    @Override
    protected int birthAnimTicks() {
        return RISE;
    }

    @Override
    protected String deathAnim() {
        return "dead";
    }

    @Override
    protected int deathTicks() {
        return 40;
    }

    @Override
    protected String roarAnim() {
        return "roar";
    }

    @Override
    protected String meleeAnim() {
        return "bite";
    }

    @Override
    public FxPalette palette() {
        return FxPalette.BLUE;
    }

    @Override
    protected double meleeReachSqr(LivingEntity target) {
        return 20.0D + target.getBbWidth();
    }

    @Override
    public SoundEvent getAmbientSound() {
        return TitanoserpantReg.IDLE.get();
    }

    @Override
    public SoundEvent getHurtSound(DamageSource ds) {
        return TitanoserpantReg.HURT.get();
    }

    @Override
    public SoundEvent getDeathSound() {
        return TitanoserpantReg.DEAD.get();
    }

    @Override
    public void playStepSound(BlockPos pos, BlockState block) {
        playSound(SoundEvents.RAVAGER_STEP, 0.4F, 0.8F);
    }
}
