package com.groid.cinematics.added.kotm.m3h;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the shared body of the ported M3H monsters (Monster Hunter: Heaven and Hell, modid {@code mhheavenandhell}; docs/THIRD_PARTY.md). The originals are MCreator mobs: an attack timer
 * picks one of their {@code <name>attackN} animations and queues each blow some ticks in, as a box of a few blocks round where it stood. Here the KOTM combat brain picks them
 * ({@link KotmBeast.Attack}) with the same animations, timings, damage and reach (the box is put at the front of the body, where the animation strikes), and each blow gets the kit's
 * effects: a blast and crater for a smash, a crescent for a claw. Its roar, leap and wild assault (its ultimate, once enraged) are kept, and below half health it takes its rage texture as the
 * original did. Not ported: items, armour, weapons, quests, the guild, themes, the stun and bleeding effects (stun, bleeding, guard crush and terror are the mod's own effects: slowness,
 * wither, weakness stand in), the wild-assault hitbox entities (a big slam instead), natural spawns.
 */
public abstract class M3hBeast extends KotmBeast {
    protected M3hBeast(EntityType<? extends M3hBeast> type, Level level, int xp) {
        super(type, level);
        this.xpReward = xp;
        this.setMaxUpStep(1.5F);
        this.moveControl = new com.groid.cinematics.added.kotm.SlowRotMoveControl(this);
    }

    /** The name the original's animations use ({@code arzuros} for {@code arzurosroar}, {@code arzurosattack1}). */
    protected abstract String key();

    /** Its rage texture, or null. */
    protected String rageTexture() {
        return null;
    }

    /** Its roar's sound. */
    protected abstract SoundEvent roarSound();

    protected SoundEvent ambient() {
        return M3hReg.HEAVY_AMBIENT.get();
    }

    @Override
    protected String roarAnim() {
        return key() + "roar";
    }

    @Override
    protected String deathAnim() {
        return "death";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (!moving) return idleAnim();
        return isAggressive() ? "run" : walkAnim();
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {}

    @Override
    protected void combatTick(LivingEntity target) {}

    @Override
    protected void onEnrage() {
        super.onEnrage();
        if (rageTexture() != null) setTexture(rageTexture());
        sound(roarSound(), 5F);
    }

    /** The original's damage filter: no falls, drowning, suffocation, cactus, freezing or magic pools. */
    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.FALL) || s.is(DamageTypes.DROWN) || s.is(DamageTypes.IN_WALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.FREEZE)
                || s.is(DamageTypes.SWEET_BERRY_BUSH) || s.is(DamageTypes.HOT_FLOOR) || s.is(DamageTypes.FLY_INTO_WALL) || s.is(DamageTypes.CRAMMING);
    }

    @Override
    public SoundEvent getAmbientSound() {
        return ambient();
    }

    @Override
    public SoundEvent getHurtSound(DamageSource ds) {
        return ambient();
    }

    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.ENDER_DRAGON_DEATH;
    }

    @Override
    public void playStepSound(BlockPos pos, BlockState block) {
        playSound(SoundEvents.DRIPSTONE_BLOCK_STEP, 0.15F, 1.0F);
    }

    // ---- the originals' blows ----------------------------------------------------------------------------------------------------------

    /** Where its blows land: the front of the body. */
    protected Vec3 front() {
        return ahead(getBbWidth() * 0.45, 0, 0);
    }

    /**
     * One of the original's blows: everything within {@code r} (plus a block: the box was round the middle of the body) of its front takes {@code d}, thrown {@code knock} away and
     * {@code lift} up.
     */
    protected void strike(double r, float d, double knock, double lift) {
        Vec3 c = front();
        for (LivingEntity e : foes(c.x, c.y, c.z, r + 1.0)) {
            if (e.hurt(hit(), dmg(d))) {
                Vec3 away = new Vec3(e.getX() - getX(), 0, e.getZ() - getZ());
                away = away.lengthSqr() < 1.0E-4 ? Vec3.ZERO : away.normalize().scale(knock);
                fling(e, away.x, lift, away.z);
            }
        }
    }

    /** A claw or bite: the blow and a crescent. */
    protected void claw(double r, float d, double knock, double lift) {
        sound(M3hReg.SCRATCH.get(), 3F);
        LivingEntity t = getTarget();
        if (t != null) slashAt(t, getBbHeight() * 0.4, (float) r * 1.6F, random.nextFloat() * 60F - 30F, d * 0.5F);
        strike(r, d, knock, lift);
    }

    /** A slam: the blow, a blast and a crater. */
    protected void smash(double r, float d, double knock, double lift) {
        sound(M3hReg.SMASH.get(), 3F);
        Vec3 c = front();
        Vec3 g = new Vec3(c.x, KotmFx.groundY(level(), c.x, c.y, c.z), c.z);
        KotmFx.blast(this, g, r, 0F, false, palette());
        KotmFx.crater(server(), g, Math.min(3, r * 0.5), 6);
        KotmFx.shake(server(), g, (float) r * 4 + 8, 0.8F, 10);
        strike(r, d, knock, lift);
    }

    /** The original's terror and guard crush: slowness and weakness on whoever is near. */
    protected void cow(double r, int ticks) {
        for (LivingEntity e : foes(r)) {
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 2));
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, ticks, 0));
        }
    }

    /** The original's bleeding: a short wither. */
    protected void bleed(double r) {
        Vec3 c = front();
        for (LivingEntity e : foes(c.x, c.y, c.z, r + 1.0)) e.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0));
    }

    /** An attack of the original: its animation ({@code <key>attackN}), rooted while it plays. */
    protected void swing(String anim, int ticks) {
        play(anim, ticks);
        root(ticks);
    }

    // ---- shared moves ---------------------------------------------------------------------------------------------------------------------

    /** The roar: everything within 10 cowed (the original's terror). */
    protected void roar() {
        swing(roarAnim(), 80);
        after(40, () -> {
            sound(roarSound(), 5F);
            cow(10, 80);
            KotmFx.shake(server(), position(), 30, 1.0F, 30);
        });
    }

    /** The wild assault (its ultimate): a great slam {@code at} ticks into {@code anim}, a blast and a shockwave. */
    protected void wildAssault(LivingEntity t, String anim, int ticks, int at, double r, float d) {
        faceNow(t);
        swing(anim, ticks);
        sound(roarSound(), 5F);
        after(at, () -> {
            sound(SoundEvents.WARDEN_SONIC_BOOM, 4F);
            Vec3 c = front();
            Vec3 g = new Vec3(c.x, KotmFx.groundY(level(), c.x, c.y, c.z), c.z);
            KotmFx.blast(this, g, r, dmg(d), false, palette());
            KotmFx.wave(this, g, r * 3, 0.85, 2.2, dmg(d * 0.4F), palette());
            KotmFx.crater(server(), g, Math.min(4, r * 0.5), 12);
            KotmFx.shake(server(), g, (float) r * 6, 1.4F, 20);
            strike(r, d, 2.5, 1.2);
        });
    }
}
