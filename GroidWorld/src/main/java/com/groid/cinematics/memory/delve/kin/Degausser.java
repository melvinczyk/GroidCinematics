package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import org.joml.Vector3f;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Degausser (Magnetic Caves support): a magnet-works drone that throws a field round one ally. A line of azure light runs from its lens to the
 * ally while the field holds: arrows and bolts glance off that ally and nothing knocks it back. Any blow on the drone breaks the field.
 * Answer: shoot or swat the drone, then the ally.
 */
public class Degausser extends Flier {
    private static final DustParticleOptions LINK = new DustParticleOptions(new Vector3f(0.3f, 0.55f, 1f), 0.8f);
    private static final Map<Mob, Degausser> SHIELDED = new WeakHashMap<>();

    static {
        MinecraftForge.EVENT_BUS.addListener((LivingAttackEvent e) -> {
            if (e.getEntity() instanceof Mob m && e.getSource().getDirectEntity() instanceof Projectile && shieldOf(m) != null) e.setCanceled(true);
        });
        MinecraftForge.EVENT_BUS.addListener((LivingKnockBackEvent e) -> {
            if (e.getEntity() instanceof Mob m && shieldOf(m) != null) e.setCanceled(true);
        });
    }

    private Mob ward;

    public Degausser(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("field", "field", 160, 60, 0, 24, 10, true, e -> pick() != null, (tg, t) -> {
            if (t == 0) {
                ward = pick();
                if (ward == null) {
                    stopMove();
                    return;
                }
                SHIELDED.put(ward, this);
                sound(SoundEvents.BEACON_ACTIVATE, 0.7f, 1.8f);
            }
            if (ward == null || !ward.isAlive() || ward.distanceTo(this) > 14) {
                drop();
                return;
            }
            if (t % 4 == 0) line(LINK, position().add(0, 0.3, 0), ward.position().add(0, ward.getBbHeight() * 0.6, 0), 0.5);
            if (t == 159) drop();
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 10).add(Attributes.ATTACK_DAMAGE, 1).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FLYING_SPEED, 0.55).add(Attributes.FOLLOW_RANGE, 24);
    }

    private static Degausser shieldOf(Mob m) {
        Degausser d = SHIELDED.get(m);
        return d != null && d.isAlive() && d.ward == m ? d : null;
    }

    private Mob pick() {
        return level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(10), m -> m != this && m.isAlive() && friend(m) && m.getTarget() != null
                && !(m instanceof Degausser) && shieldOf(m) == null).stream().max((a, b) -> Float.compare(a.getMaxHealth(), b.getMaxHealth())).orElse(null);
    }

    private void drop() {
        if (ward != null) SHIELDED.remove(ward);
        ward = null;
        if ("field".equals(doing())) stopMove();
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hit = super.hurt(src, amount);
        if (hit && !level().isClientSide && ward != null) {
            sound(SoundEvents.BEACON_DEACTIVATE, 0.8f, 1.8f);
            drop();
        }
        return hit;
    }

    @Override
    public void remove(RemovalReason r) {
        drop();
        super.remove(r);
    }

    @Override
    protected double hover() {
        return 3.0;
    }

    @Override
    protected double preferredRange() {
        return 8;
    }

    @Override
    protected int tint() {
        return 0x4F8CF0;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw("idle");
    }

    @Override
    protected int deathTicks() {
        return 24;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BEE_LOOP;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }
}
