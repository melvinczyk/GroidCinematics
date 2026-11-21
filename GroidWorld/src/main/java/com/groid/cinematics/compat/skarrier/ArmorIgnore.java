package com.groid.cinematics.compat.skarrier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The Voidrake's and the Endorah's beams, lasers, breath and magic (every blow of theirs that is not a plain bite or swing) ignore 60% of the target's armor and
 * toughness: the blow is split, 60% as magic damage (which skips both) and 40% as it came. Their melee is left to the Boss Base Armor numbers.
 */
final class ArmorIgnore {
    static final double SHARE = .6;
    private static boolean splitting;

    private ArmorIgnore() {}

    private static boolean ours(Entity e) {
        if (e == null) return false;
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(e.getType());
        return id != null && id.getNamespace().equals("skarrier_mobs") && (id.getPath().equals("voidrake") || id.getPath().startsWith("endorah"));
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void attack(LivingAttackEvent e) {
        DamageSource src = e.getSource();
        LivingEntity victim = e.getEntity();
        if (splitting || victim.level().isClientSide || e.getAmount() <= 0) return;
        if (src.is(DamageTypes.MOB_ATTACK) || src.is(DamageTypeTags.BYPASSES_ARMOR) || !(ours(src.getEntity()) || ours(src.getDirectEntity()))) return;
        e.setCanceled(true);
        splitting = true;
        try {
            float all = e.getAmount();
            Entity by = src.getEntity() != null ? src.getEntity() : src.getDirectEntity();
            victim.hurt(victim.damageSources().indirectMagic(by, src.getDirectEntity() != null ? src.getDirectEntity() : by), (float) (all * SHARE));
            victim.invulnerableTime = 0;
            victim.hurt(src, (float) (all * (1 - SHARE)));
        } finally {
            splitting = false;
        }
    }
}
