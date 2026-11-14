package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Verdigris Mite (Copper Works swarm): copper-eating mites from the damp galleries, gone green with verdigris. They come in threes and scurry
 * fast; each bite eats at your armour (every piece you wear loses durability) as well as you. Two hits kill one. Answer: sweep them before they
 * reach you; fight them in your worst armour if you can.
 */
public class VerdigrisMite extends Kin {
    public VerdigrisMite(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("bite", "bite", 8, 12, 0, 1.8, 10, false, e -> true, (tg, t) -> {
            if (t < 2) track(tg);
            if (t == 4 && tg != null && distanceTo(tg) < 2.2 && strike(tg, dmg(), 0.1)) {
                for (EquipmentSlot s : EquipmentSlot.values()) {
                    if (s.getType() != EquipmentSlot.Type.ARMOR) continue;
                    ItemStack st = tg.getItemBySlot(s);
                    if (!st.isEmpty() && st.isDamageableItem()) st.hurtAndBreak(4, tg, x -> x.broadcastBreakEvent(s));
                }
                particles(ParticleTypes.WAX_OFF, tg.position().add(0, 0.8, 0), 6, 0.3, 0.05);
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 6).add(Attributes.ATTACK_DAMAGE, 2).add(Attributes.MOVEMENT_SPEED, 0.36)
                .add(Attributes.FOLLOW_RANGE, 20);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor lvl, DifficultyInstance diff, MobSpawnType type, SpawnGroupData data, net.minecraft.nbt.CompoundTag tag) {
        SpawnGroupData d = super.finalizeSpawn(lvl, diff, type, data, tag);
        if (type != MobSpawnType.MOB_SUMMONED && lvl instanceof ServerLevel s)                 // they come in threes
            for (int i = 0; i < 2; i++) {
                VerdigrisMite m = KinFoes.VERDIGRIS_MITE.get().create(s);
                if (m == null) continue;
                m.moveTo(getX() + random.nextGaussian() * 0.8, getY(), getZ() + random.nextGaussian() * 0.8, random.nextFloat() * 360, 0);
                m.finalizeSpawn(lvl, diff, MobSpawnType.MOB_SUMMONED, null, null);
                m.getTags().addAll(getTags());
                s.addFreshEntity(m);
            }
        return d;
    }

    @Override
    protected double preferredRange() {
        return 1.2;
    }

    @Override
    protected int tint() {
        return 0x4FA88A;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 20;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SILVERFISH_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.SILVERFISH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SILVERFISH_DEATH;
    }
}
