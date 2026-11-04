package com.groid.cinematics.memory;

import com.groid.cinematics.CineConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * An Apotheosis boss killed by a player can drop its dimension's orb: the renewable source (the far-out chests are finite). Chance by the boss's rarity:
 * Mythic, Ancient, then Artifact and above. Bosses of lower rarity never drop one.
 */
public final class OrbBossDrops {
    private OrbBossDrops() {}

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        LivingEntity boss = e.getEntity();
        if (!(boss.level() instanceof ServerLevel level) || !(e.getSource().getEntity() instanceof ServerPlayer)) return;
        if (!boss.getPersistentData().getBoolean("apoth.boss")) return;                 // the cheap checks first: this runs for every kill a player makes
        double chance = chance(boss.getPersistentData().getString("apoth.rarity"));
        OrbTier tier = OrbTier.of(level.dimension());
        if (chance <= 0 || tier == null || level.random.nextDouble() >= chance || !Unlock.open(level.getServer())) return;
        ItemEntity orb = new ItemEntity(level, boss.getX(), boss.getY() + 0.5, boss.getZ(), Orbs.roll(tier, level.random, Math.sqrt(boss.getX() * boss.getX() + boss.getZ() * boss.getZ())));
        orb.setDefaultPickUpDelay();
        level.addFreshEntity(orb);
    }

    /** The chance for a boss of rarity id {@code rarity} (a namespaced id; only its path matters). */
    static double chance(String rarity) {
        String path = rarity.substring(rarity.indexOf(':') + 1);
        return switch (path) {
            case "mythic" -> CineConfig.ORB_BOSS_CHANCE_MYTHIC.get();
            case "ancient" -> CineConfig.ORB_BOSS_CHANCE_ANCIENT.get();
            case "artifact", "heirloom", "esoteric" -> CineConfig.ORB_BOSS_CHANCE_ARTIFACT.get();
            default -> 0.0;
        };
    }
}
