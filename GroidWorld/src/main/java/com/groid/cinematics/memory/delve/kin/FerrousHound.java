package com.groid.cinematics.memory.delve.kin;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Ferrous Hound (Magnetic Caves skirmisher): a cave wolf whose fur has taken up the galena dust, a horseshoe magnet for a collar. It circles
 * and pounces; iron draws it: against a target in iron or chain armour it runs faster and bites harder. Answer: meet the pounce with a
 * blow; fight these in other armour if you can.
 */
public class FerrousHound extends Kin {
    public FerrousHound(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("pounce", "pounce", 14, 60, 3, 7, 6, false, e -> onGround(), (tg, t) -> {
            if (t < 4) track(tg);
            if (t == 5 && tg != null) {
                dashTowards(tg.position().subtract(position()), 0.85 * (drawn(tg) ? 1.25 : 1));
                setDeltaMovement(getDeltaMovement().add(0, 0.4, 0));
                sound(SoundEvents.WOLF_GROWL, 1.0f, 1.0f);
            }
            if (t > 5 && t < 12 && tg != null && distanceTo(tg) < 1.6 && strike(tg, dmg() * (drawn(tg) ? 1.4f : 1f), 0.4)) stopMove();
        });
        move("bite", "bite", 9, 12, 0, 2.0, 8, true, e -> true, (tg, t) -> {
            if (t < 3) track(tg);
            if (t == 5 && tg != null) hitArc(2.0, 50, dmg() * (drawn(tg) ? 1.4f : 1f), 0.3);
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 16).add(Attributes.ATTACK_DAMAGE, 4).add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    /** Whether the target wears iron or chain (the magnet's draw). */
    private static boolean drawn(LivingEntity e) {
        for (EquipmentSlot s : EquipmentSlot.values())
            if (s.getType() == EquipmentSlot.Type.ARMOR && e.getItemBySlot(s).getItem() instanceof ArmorItem a
                    && (a.getMaterial() == ArmorMaterials.IRON || a.getMaterial() == ArmorMaterials.CHAIN)) return true;
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && getTarget() != null && drawn(getTarget()) && tickCount % 20 == 0)
            particles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, position().add(0, 0.8, 0), 2, 0.2, 0.02);
    }

    @Override
    protected void approach(LivingEntity target, double dist) {
        if (dist > preferredRange()) getNavigation().moveTo(target, drawn(target) ? 1.3 : 1.0);
        else getNavigation().stop();
    }

    @Override
    protected double preferredRange() {
        return 1.6;
    }

    @Override
    protected int tint() {
        return 0x8A80A0;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 22;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WOLF_GROWL;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.WOLF_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WOLF_DEATH;
    }
}
