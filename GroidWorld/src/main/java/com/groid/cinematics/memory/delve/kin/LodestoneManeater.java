package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.HashSet;
import java.util.Set;

/**
 * Lodestone Maneater (Magnetic Caves brute, own model): a squat lodestone trap-crab with an open, fanged jaw and a glowing lure. It rears and
 * opens wide, and its horns drag you toward the jaw for a second and a half (harder the more iron or chain you wear; azure lines show the
 * pull); if that brings you within reach it bites. From range it lowers its head and rams in a straight line. Answer: walk away from the
 * pull (or take the iron off), sidestep the ram, hit it while it recovers from either.
 */
public class LodestoneManeater extends Kin {
    private static final DustParticleOptions PULL = new DustParticleOptions(new Vector3f(0.3f, 0.55f, 1f), 1.0f);
    private Vec3 ramDir = Vec3.ZERO;
    private final Set<LivingEntity> rammed = new HashSet<>();

    public LodestoneManeater(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("magnetize", "magnetize", 30, 140, 3.5, 13, 8, true, e -> true, (tg, t) -> {
            if (t == 0) sound(SoundEvents.BEACON_ACTIVATE, 1.2f, 0.6f);
            if (tg == null || !tg.isAlive() || t < 6) return;
            Vec3 mouth = position().add(facing().scale(1.6)).add(0, 0.8, 0);
            if (t % 3 == 0) line(PULL, mouth, tg.position().add(0, 1, 0), 0.6);
            Vec3 d = mouth.subtract(tg.position()).multiply(1, 0, 1);
            if (d.length() > 1.4) {
                double k = 0.07 + 0.035 * ironPieces(tg);                    // iron and chain armour pull harder
                tg.push(d.normalize().x * k, 0, d.normalize().z * k);
                tg.hurtMarked = true;
            }
            if (t == 29 && distanceTo(tg) < 3.6) start("bite", tg);
        });
        move("bite", "bite", 14, 45, 0, 3.4, 10, true, e -> true, (tg, t) -> {
            if (tg != null && t < 6) getLookControl().setLookAt(tg);
            if (t == 7) {
                sound(SoundEvents.EVOKER_FANGS_ATTACK, 1.2f, 0.6f);
                hitArc(3.6, 55, dmg() * 1.2f, 0.6);
            }
        });
        move("ram", "ram", 32, 120, 6, 16, 6, true, e -> true, (tg, t) -> {
            if (t < 10) {
                if (tg != null) getLookControl().setLookAt(tg);
                if (t == 0) { sound(SoundEvents.RAVAGER_ROAR, 0.9f, 1.3f); rammed.clear(); }
                if (t == 9) ramDir = (tg != null ? tg.position().subtract(position()) : facing()).multiply(1, 0, 1).normalize();
                return;
            }
            if (t < 28) {
                setDeltaMovement(ramDir.x * 0.62, getDeltaMovement().y, ramDir.z * 0.62);
                setYRot((float) Math.toDegrees(Math.atan2(-ramDir.x, ramDir.z))); yBodyRot = getYRot();
                for (LivingEntity e : foes(position().add(ramDir.scale(1.2)), 1.8))
                    if (rammed.add(e) && e.hurt(damageSources().mobAttack(this), dmg())) {
                        e.push(ramDir.x * 1.4, 0.45, ramDir.z * 1.4);
                        e.hurtMarked = true;
                        sound(SoundEvents.ANVIL_LAND, 0.7f, 0.7f);
                    }
                if (horizontalCollision) { sound(SoundEvents.ANVIL_LAND, 1.0f, 0.5f); stagger(30); }
            }
        });
    }

    private static int ironPieces(LivingEntity e) {
        int n = 0;
        for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET})
            if (e.getItemBySlot(s).getItem() instanceof ArmorItem a && (a.getMaterial() == ArmorMaterials.IRON || a.getMaterial() == ArmorMaterials.CHAIN)) n++;
        return n;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 70).add(Attributes.ARMOR, 8).add(Attributes.ATTACK_DAMAGE, 8)
                .add(Attributes.MOVEMENT_SPEED, 0.24).add(Attributes.KNOCKBACK_RESISTANCE, 0.9).add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected double preferredRange() {
        return 2.8;
    }

    @Override
    protected int tint() {
        return 0x4F8CF0;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 28;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.RAVAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }
}
