package com.groid.cinematics.added.kotm.caligan;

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
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Caligan (King Of The Mobsters, Caligan Beta Update, by kodyd): a twelve block saw-armed kaiju. In the original it answered every blow it took by counting down to one of
 * its moves (two claws, a double claw, the saw, the flying saw, the twister, the lazer, the shotgun); here the brain picks them, each on its animation's own tick and with the original's
 * damage. It wakes from the mummy (the original's rise) and plates itself twice (the original's green and dark blue Caligans) as its health goes. Not ported: taming, sitting, the
 * saw drop, the item menus, the Caligan Green and Dark Blue as separate entities.
 */
public class CaliganEntity extends KotmBeast {
    // GROID: its own colours for its effects (vfx/kotm/caligan/, tools/gen_kotm_vfx.py)
    @Override
    public int vfxTint() { return 0xFF7A2A; }

    @Override
    public int vfxTint2() { return 0xF2E6C8; }

    /** The original's mummy rise takes 72 ticks. */
    private static final int RISE = 72;

    private int plates;
    private int sawing;

    public CaliganEntity(EntityType<? extends CaliganEntity> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.setMaxUpStep(7.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.25D).add(Attributes.MAX_HEALTH, 1050.0D).add(Attributes.ARMOR, 10.0D).add(Attributes.ATTACK_DAMAGE, 26.0D)
                .add(Attributes.FOLLOW_RANGE, 112.0D).add(Attributes.KNOCKBACK_RESISTANCE, 5.0D).add(Attributes.ATTACK_KNOCKBACK, 6.0D);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("roar", this::roar);
        moves.put("plate", this::plate);
    }

    /**
     * Every move is the original's animation and number: claw (attack), claw (attack2, 15 at 22), double claw (attack3, 15 at 22 and 60), saw (buzz-saw), flying saw (flying-buzz-saw,
     * 20 at 65), twister (40 at 35), lazer (three bolts at 22, 38 and 54) and shotgun (30). The damage is the brain's usual scale.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(Attack.melee("claw", 8, 6, 20, 24, t -> { faceNow(t); move("attack", 30, 12, () -> arm(5.5, 5, 0, 5, 22, 0.9, 0.3)); }).then("slash"));
        a.add(Attack.melee("slash", 9, 5, 30, 34, t -> { faceNow(t); move("attack2", 30, 14, () -> arm(6, 6, 1.5, 5.5, 30, 1.2, 0.4)); }));
        a.add(Attack.melee("double_slash", 9, 4, 80, 64, this::doubleSlash));
        a.add(Attack.melee("buzz_saw", 8, 4, 160, 88, this::buzzSaw).tag(KotmBeast.PUNISH));
        a.add(Attack.melee("twister", 9, 3, 200, 90, this::twister).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("flying_saw", 6, 40, 4, 220, 110, this::flyingSaw).tag(KotmBeast.GAP));
        a.add(Attack.ranged("lazer", 8, 70, 6, 120, 76, this::lazer).tag(KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("shotgun", 5, 36, 6, 90, 58, this::shotgun).tag(KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("roar_wave", 0, 22, 2, 400, 70, t -> roar()).rage());
    }

    @Override
    protected boolean brainFree() {
        return sawing <= 0;
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return age() < RISE || s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.CRAMMING) || s.is(DamageTypes.IN_WALL) || s.is(DamageTypes.DROWN);
    }

    /** Whoever is within {@code r} of an arm's tip ({@code fwd} ahead, {@code up} high, {@code side} to its right) is cut and thrown. */
    private boolean arm(double fwd, double up, double side, double r, float damage, double out, double lift) {
        Vec3 at = ahead(fwd, up, side);
        boolean any = false;
        for (LivingEntity v : KotmFx.around(level(), this, at, r)) {
            if (!KotmFx.hit(this, v, dmg(damage), true)) continue;
            KotmFx.fling(v, position(), out, lift);
            any = true;
        }
        sound(SoundEvents.PLAYER_ATTACK_STRONG, 2F, 0.5F);
        return any;
    }

    private void doubleSlash(LivingEntity t) {
        faceNow(t);
        play("attack3", 66);
        root(50);
        after(22, () -> { faceNow(t); arm(6, 6, 1.5, 5.5, 26, 0.9, 0.35); });
        after(60, () -> { faceNow(t); arm(6, 6, -1.5, 5.5, 30, 1.3, 0.4); });
    }

    /** The saw out in front (buzz-saw, the original's one damage point a tick for a second): it grinds whoever stands in the arc and chews the ground. */
    private void buzzSaw(LivingEntity t) {
        fxOn("saw", 2, 5, 0).send();
        faceNow(t);
        play("buzz-saw", 84);
        root(84);
        sawing = 84;
        sound(CaliganReg.SAW.get(), 3F, 1F);
        for (int k = 20; k <= 70; k += 5) after(k, () -> sawBite(5.5F));
        after(84, () -> sawing = 0);
    }

    private void sawBite(float damage) {
        Vec3 at = ahead(5.5, 3, 0);
        for (LivingEntity v : KotmFx.around(level(), this, at, 4.5)) {
            if (KotmFx.hit(this, v, dmg(damage), true)) KotmFx.fling(v, position(), 0.35, 0.1);
        }
        fx("hit", at).send();
        sound(SoundEvents.GRINDSTONE_USE, 3F, 0.7F);
    }

    /** The whole body spins with the saw out (twister, 40 at tick 35): a ring that flings everything near it away. */
    private void twister(LivingEntity t) {
        faceNow(t);
        play("twister", 82);
        root(82);
        KotmFx.ring(this, position(), 8.5, 36, FxPalette.ORANGE);
        after(35, () -> {
            for (LivingEntity v : KotmFx.around(level(), this, position(), 8.5)) {
                if (!KotmFx.hit(this, v, dmg(44), true)) continue;
                KotmFx.fling(v, position(), 2.0, 0.55);
            }
            KotmFx.wave(this, position(), 14, 0.8, 1.8, dmg(14), FxPalette.ORANGE);
            fx("twister", position()).send();
            KotmFx.shake(server(), position(), 30, 1.0F, 14);
            sound(SoundEvents.GENERIC_EXPLODE, 3F, 0.6F);
        });
        for (int k = 45; k <= 65; k += 10) after(k, () -> {
            for (LivingEntity v : KotmFx.around(level(), this, position(), 7)) if (KotmFx.hit(this, v, dmg(8), true)) KotmFx.fling(v, position(), 0.9, 0.2);
        });
        sound(CaliganReg.SAW.get(), 3F, 0.8F);
    }

    /** The flying saw (flying-buzz-saw, 20 at tick 65): rises, comes down on the spot the target was marked on, and saws it through. */
    private void flyingSaw(LivingEntity t) {
        faceNow(t);
        Vec3 mark = t.position();
        play("flying-buzz-saw", 100);
        root(40);
        KotmFx.ring(this, mark, 6.5, 48, FxPalette.ORANGE);
        sound(CaliganReg.SAW.get(), 3F, 1.2F);
        after(36, () -> {
            Vec3 d = mark.subtract(position());
            double power = Math.min(2.4, d.horizontalDistance() / 14.0 + 0.4);
            Vec3 h = new Vec3(d.x, 0, d.z).normalize().scale(power);
            setDeltaMovement(h.x, 1.1, h.z);
            hasImpulse = true;
        });
        after(65, () -> {
            for (LivingEntity v : KotmFx.around(level(), this, position().add(0, 1, 0), 6.5)) {
                if (!KotmFx.hit(this, v, dmg(34), true)) continue;
                KotmFx.fling(v, position(), 1.2, 0.5);
            }
            KotmFx.crater(server(), position(), 4, 14);
            KotmFx.shake(server(), position(), 36, 1.3F, 16);
            sound(SoundEvents.GENERIC_EXPLODE, 3F, 0.5F);
        });
        for (int k = 70; k <= 90; k += 10) after(k, () -> sawBite(6F));
    }

    /** The head cannon (lazer, three bolts at 22, 38 and 54): each flies where the target stood as it fired, so it is walked out of. */
    private void lazer(LivingEntity t) {
        faceNow(t);
        play("lazer", 70);
        root(70);
        for (int at : new int[] {22, 38, 54}) after(at, () -> {
            LivingEntity v = getTarget() != null ? getTarget() : t;
            if (!v.isAlive()) return;
            faceNow(v);
            Vec3 from = ahead(3.5, 9.5, 0), to = v.position().add(0, v.getBbHeight() * 0.5, 0);
            Vec3 dir = to.subtract(from).normalize().scale(2.2);
            KotmFx.orb(this, from, dir, 1.3F, dmg(24), 2.6F, FxPalette.RED);
            fx("hit", from).dir(dir).send();
            sound(CaliganReg.BEAM.get(), 4F, 1F);
        });
    }

    /** The arm gun (shotgun, one blast at 30): eight pellets in a fan. */
    private void shotgun(LivingEntity t) {
        faceNow(t);
        play("shotgun", 56);
        root(56);
        after(30, () -> {
            LivingEntity v = getTarget() != null ? getTarget() : t;
            faceNow(v);
            Vec3 from = ahead(4, 7, 1.5), to = v.position().add(0, v.getBbHeight() * 0.5, 0);
            Vec3 aim = to.subtract(from).normalize();
            for (int i = 0; i < 8; i++) {
                Vec3 d = aim.add((random.nextDouble() - 0.5) * 0.22, (random.nextDouble() - 0.5) * 0.14, (random.nextDouble() - 0.5) * 0.22).normalize().scale(2.4);
                KotmFx.orb(this, from, d, 0.55F, dmg(9), 1.0F, FxPalette.GOLD);
            }
            sound(CaliganReg.GUN.get(), 4F, 0.9F);
            fx("hit", from).send();
            fling(this, -aim.x * 0.3, 0.1, -aim.z * 0.3);
        });
    }

    private void roar() {
        play("roar", 60);
        root(50);
        sound(CaliganReg.ROAR.get(), 5F, 0.8F);
        KotmFx.shake(server(), position(), 40, 1.1F, 30);
        after(20, () -> {
            KotmFx.wave(this, position(), 20, 0.8, 2.2, dmg(10), FxPalette.ORANGE);
            fx("enrage", position()).send();
            for (LivingEntity v : KotmFx.around(level(), this, position(), 18)) {
                KotmFx.fling(v, position(), 0.9, 0.2);
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1, false, false));
            }
        });
    }

    /** The original's plating (the green, then the dark blue Caligan): a new skin and four more armour, with a roar and a dome while it settles. */
    private void plate() {
        plates++;
        setTexture(plates == 1 ? "fw_caligan" : "showa_caligan");
        var armor = getAttribute(Attributes.ARMOR);
        if (armor != null) armor.addPermanentModifier(new AttributeModifier(java.util.UUID.nameUUIDFromBytes(("kotm_caligan_plate" + plates).getBytes()), "kotm plating", 4.0, AttributeModifier.Operation.ADDITION));
        play("roar", 60);
        root(60);
        shield(50, 0F);
        sound(CaliganReg.ROAR.get(), 5F, 0.6F);
        sound(SoundEvents.ANVIL_PLACE, 4F, 0.5F);
        fx("enrage", position().add(0, 6, 0)).send();
    }

    @Override
    protected void combatTick(LivingEntity target) {
        if (sawing > 0) sawing--;
        if (age() == RISE) setTexture("caligan");
        if (age() > RISE) {
            if (plates == 0 && getHealth() < getMaxHealth() * 0.66F) plate();
            else if (plates == 1 && getHealth() < getMaxHealth() * 0.33F) plate();
        }
        if (target != null && tickCount % 8 == 0 && !isActing()) carve(3, 11, 2.5F);
    }

    @Override
    protected String defaultTexture() {
        return "mummified_caligan";
    }

    @Override
    protected String walkAnim() {
        return "walking";
    }

    @Override
    protected String birthAnim() {
        return "mummy-awake";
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
        return 50;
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
        return 49.0D + target.getBbWidth();
    }

    @Override
    public SoundEvent getAmbientSound() {
        return CaliganReg.IDLE.get();
    }

    @Override
    public SoundEvent getHurtSound(DamageSource ds) {
        return SoundEvents.BLAZE_HURT;
    }

    @Override
    public SoundEvent getDeathSound() {
        return CaliganReg.DEAD.get();
    }

    @Override
    public void playStepSound(BlockPos pos, BlockState block) {
        playSound(CaliganReg.STEP.get(), 0.4F, 0.7F);
    }
}
