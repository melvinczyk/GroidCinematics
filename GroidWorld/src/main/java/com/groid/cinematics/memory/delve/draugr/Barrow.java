package com.groid.cinematics.memory.delve.draugr;

import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import com.groid.cinematics.memory.delve.foe.Foe;
import com.groid.cinematics.vfx.Vfx;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A Draugr Barrow mob of ours (docs/proposals/DUNGEON_ROSTER_EXPANSION.md): a {@link Foe} on a Mebahel Draugr model. Shared here: the undead
 * are its friends (its blows spare Mebahel's Draugr too), frost on a blow, the wave's effects (vfx/delve/draugr, tools/gen_draugr_vfx.py), the
 * Draugr's own voice, a flinch when hit hard between moves, and the stagger every one of them can be put into (blows land x1.4).
 */
public abstract class Barrow extends Foe {
    static final int FROST = 0x9FDCEB, DEEP = 0x2E6E8E, SOUL = 0x5FF0E0;
    private boolean introduced;

    protected Barrow(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        xpReward = 30;
        move("hurt", "hurt", 10, 30, 0, 64, 0, false, e -> true, (tg, t) -> {});
        move("stagger", "stagger", 50, 0, 0, 64, 0, true, e -> true, (tg, t) -> {
            if (t % 10 == 0) fx("wraith_smoke", position(), null, 0.5);
        });
    }

    @Override
    protected Class<? extends Foe> kin() {
        return Barrow.class;
    }

    @Override
    protected boolean friend(Entity e) {
        return super.friend(e) || e instanceof LivingEntity l && l.getMobType() == MobType.UNDEAD && e instanceof Monster;
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    protected float dmg() {
        return (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    /** One of the wave's effects at a point, facing dir (null: its facing), tinted frost. */
    protected int fx(String id, Vec3 at, Vec3 dir, double scale) {
        if (!(level() instanceof ServerLevel s)) return 0;
        return Vfx.at(s, "delve/draugr/" + id, at).dir(dir == null ? facing() : dir).scale(scale).tint(FROST, DEEP).send();
    }

    /** Frost on a blow: slowed and creeping toward frozen (the vanilla powder-snow freeze, so it shows on the screen). */
    protected static void chill(LivingEntity e, int ticks, int slow) {
        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, slow));
        e.setTicksFrozen(Math.min(e.getTicksRequiredToFreeze() + 40, e.getTicksFrozen() + ticks));
    }

    /** Who is in reach in front of it, inside a cone of the given half-angle. */
    protected java.util.List<LivingEntity> arc(double range, double half) {
        java.util.List<LivingEntity> out = new java.util.ArrayList<>();
        Vec3 f = facing();
        for (LivingEntity e : foes(position(), range + 1)) {
            Vec3 to = e.position().subtract(position()).multiply(1, 0, 1);
            if (to.length() > range + e.getBbWidth() / 2) continue;
            if (to.lengthSqr() > 0.01 && Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, to.normalize().dot(f))))) > half) continue;
            out.add(e);
        }
        return out;
    }

    public boolean staggered() {
        return "stagger".equals(doing());
    }

    protected void stagger(LivingEntity tg) {
        stopMove();
        sound(ModSounds.DRAUGR_HURT_4, 1.4f, 0.7f);
        start("stagger", tg);
    }

    /** The miniboss's threat, played once when it first has someone to fight (minibosses override {@link #hasIntro}). */
    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && !introduced && hasIntro() && getTarget() != null && !busy()) {
            introduced = true;
            sound(ModSounds.DRAUGR_TAUNT_1, 2, 0.8f);
            start("intro", getTarget());
        }
    }

    protected boolean hasIntro() {
        return true;
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (staggered()) amount *= 1.4f;
        boolean hit = super.hurt(src, amount);
        if (hit && !level().isClientSide && !busy() && amount >= 6 && getHealth() > 0 && random.nextFloat() < 0.5f)
            start("hurt", getTarget());
        return hit;
    }

    @Override
    protected void vanish() {
        fx("death", position(), null, Math.max(1, getBbHeight() / 2));
    }

    @Override
    protected int deathTicks() {
        return 46;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return random.nextBoolean() ? ModSounds.DRAUGR_AMBIENT_2 : ModSounds.DRAUGR_AMBIENT_4;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return random.nextBoolean() ? ModSounds.DRAUGR_HURT_1 : ModSounds.DRAUGR_HURT_3;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.DRAUGR_DEATH_1;
    }

    /** Idle, walk or run by how fast it is going, with its second idle now and then. */
    protected software.bernie.geckolib.core.animation.RawAnimation gait(boolean moving, String idle2) {
        if (!moving) return raw(idle2 != null && (tickCount / 160) % 3 == 2 ? idle2 : "idle");
        return raw(walkAnimation.speed() > 0.7f ? "run" : "walk");                   // the client's own stride speed
    }
}
