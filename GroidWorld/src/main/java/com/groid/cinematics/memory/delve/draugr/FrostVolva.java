package com.groid.cinematics.memory.delve.draugr;

import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import com.groid.cinematics.added.mebahel.draugr.util.ProjectileUtil;
import com.groid.cinematics.vfx.Vfx;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.ArrayList;
import java.util.List;

/**
 * Frost Völva (Draugr Barrow miniboss, on the Draugr): the barrow's seeress, fighting from a distance with Mebahel's Dragon Priest frost staves.
 * Frostbite bolts; rune circles carved one by one where you stand and where you are going, then woken in the same order (read the sequence);
 * the seiðr bond, which ties one of the dead to her so it takes half of every blow she is dealt (kill it and she reels); a stave sweep and a hop
 * back when you close in.
 */
public class FrostVolva extends Barrow {
    private final ProjectileUtil shots = new ProjectileUtil();
    private final List<Vec3> runes = new ArrayList<>();
    private int boundId = -1, bondUntil;

    public FrostVolva(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("frost_bolt", "frost_bolt", 20, 30, 4, 22, 6, true, e -> hasLineOfSight(e), (tg, t) -> {
            if (t < 9) track(tg);
            if (t == 10 && tg != null) {
                sound(ModSounds.DRAUGR_FROST_SPELL, 1.2f, 1.1f);
                shots.shootFrostBiteProjectile(tg, this, dmg(), new Vec3(0.3, 0.3, -0.6));
            }
        });
        move("rune_carve", "rune_carve", 32, 160, 0, 18, 5, true, e -> true, (tg, t) -> {
            if (t == 0) runes.clear();
            if (tg != null && (t == 8 || t == 16 || t == 24)) {
                Vec3 at = t == 8 ? tg.position() : lead(tg, 14 * (t / 8)).subtract(0, tg.getBbHeight() * 0.5, 0);
                at = new Vec3(at.x, tg.getY(), at.z);
                runes.add(at);
                fx("rune", at, null, 1.0);
                sound(ModSounds.FROST_CHARGE, 1.2f, 0.8f + runes.size() * 0.15f);
            }
        }, "rune_wake");
        move("rune_wake", "rune_wake", 36, 0, 0, 64, 0, true, e -> true, (tg, t) -> {
            int i = (t - 16) / 5;                                              // woken in the order carved, a quarter-second apart
            if (t >= 16 && (t - 16) % 5 == 0 && i < runes.size()) {
                Vec3 at = runes.get(i);
                fx("rune_burst", at, null, 1.0);
                fx("slam", at, null, 0.5);
                sound(ModSounds.FROST_SPIKE_BREAK, 1.5f, 0.8f);
                for (LivingEntity e : foes(at, 1.9))
                    if (e.hurt(damageSources().indirectMagic(this, this), dmg() * 1.3f)) chill(e, 80, 3);
            }
        });
        move("seidr_bind", "seidr_bind", 40, 400, 0, 30, 4, true, e -> bondable() != null, (tg, t) -> {
            if (t == 8) sound(ModSounds.FROST_SPELL_3, 1.5f, 0.7f);
            if (t == 20) {
                Mob m = bondable();
                if (m != null) {
                    boundId = m.getId();
                    bondUntil = tickCount + 300;
                    m.addEffect(new MobEffectInstance(MobEffects.GLOWING, 300, 0, false, false));
                }
            }
        });
        move("stave_sweep", "stave_sweep", 20, 40, 0, 3.4, 4, false, e -> true, (tg, t) -> {
            if (t < 6) track(tg);
            if (t == 9) {
                fx("cleave", position(), facing(), 0.8);
                sound(ModSounds.SWING, 1, 1.1f);
                for (LivingEntity e : arc(3.4, 80)) if (strike(e, dmg() * 0.8f, 1.5)) chill(e, 30, 1);
            }
        });
        move("hop_back", "hop_back", 18, 70, 0, 4, 0, false, e -> true, (tg, t) -> {
            if (t == 3 && tg != null) {
                Vec3 away = position().subtract(tg.position()).multiply(1, 0, 1).normalize();
                setDeltaMovement(away.x * 0.9, 0.42, away.z * 0.9);
                hasImpulse = true;
            }
        });
        move("intro", "intro", 52, 0, 0, 64, 0, true, e -> true, (tg, t) -> {
            if (t == 12) fx("rune", position(), null, 1.4);
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 170).add(Attributes.ARMOR, 4).add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.MOVEMENT_SPEED, 0.26).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.KNOCKBACK_RESISTANCE, 0.3);
    }

    private Mob bondable() {
        if (bound() != null) return null;
        return level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(12), m -> m != this && m.isAlive() && friend(m) && !(m instanceof FrostVolva))
                .stream().findFirst().orElse(null);
    }

    private Mob bound() {
        return boundId >= 0 && tickCount < bondUntil && level().getEntity(boundId) instanceof Mob m && m.isAlive() ? m : null;
    }

    /** Keeps her distance: backs off when you are close, steps in when you are far, and hops away when you reach her. */
    @Override
    protected void approach(LivingEntity target, double dist) {
        if (dist < 6) {
            Vec3 away = position().add(position().subtract(target.position()).multiply(1, 0, 1).normalize().scale(5));
            getNavigation().moveTo(away.x, away.y, away.z, 1.1);
        } else if (dist > 13) getNavigation().moveTo(target, 1.0);
        else getNavigation().stop();
    }

    @Override
    protected boolean react(LivingEntity target, double dist) {
        if (dist < 3 && ready("hop_back") && random.nextFloat() < 0.3f) {
            start("hop_back", target);
            return true;
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || boundId < 0) return;
        Mob m = boundId >= 0 && level().getEntity(boundId) instanceof Mob x ? x : null;
        if (m == null || !m.isAlive()) {                                       // the bond is cut: she reels
            boundId = -1;
            if (tickCount < bondUntil) stagger(getTarget());
            return;
        }
        if (tickCount >= bondUntil) {
            boundId = -1;
            return;
        }
        if (tickCount % 20 == 0 && level() instanceof ServerLevel s)
            Vfx.at(s, "delve/draugr/bind", position().add(0, 1.4, 0)).to(m).tint(FROST, DEEP).send();
    }

    /** Half of every blow she takes goes to the dead she is bound to. */
    @Override
    public boolean hurt(DamageSource src, float amount) {
        Mob m = level().isClientSide ? null : bound();
        if (m != null && amount > 1) {
            m.hurt(damageSources().magic(), amount * 0.5f);
            amount *= 0.5f;
        }
        return super.hurt(src, amount);
    }

    @Override
    protected double preferredRange() {
        return 9;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return gait(moving, "idle_gaze");
    }
}
