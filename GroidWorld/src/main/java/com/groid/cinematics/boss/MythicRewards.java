package com.groid.cinematics.boss;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * A Mythic boss (tier 5) killed pays Fabled material (docs/ENDGAME.md section 2: Mythic bosses pay Fabled only), one to every player credited with the
 * kill, every kill. Count unbalanced (open decision 7: Fabled supply on repeat kills). Nothing without the Fallen fork, which owns the item.
 */
public final class MythicRewards {
    public static final ResourceLocation FABLED = new ResourceLocation("fallen_gems_affixes", "fabled_material");
    public static int COUNT = 1;

    private MythicRewards() {}

    static void award(MinecraftServer server, Fight f) {
        if (BossRoster.tier(f.boss) != 5 || !ForgeRegistries.ITEMS.containsKey(FABLED)) return;
        for (Fight.Hit h : BossRules.credited(f)) {
            ServerPlayer p = server.getPlayerList().getPlayer(h.id);
            if (p == null) continue;
            ItemStack s = new ItemStack(ForgeRegistries.ITEMS.getValue(FABLED), COUNT);
            if (!p.getInventory().add(s)) p.drop(s, false);
            GroidCinematics.LOG.info("[bosses] {} paid {} Fabled material for {}", h.name, COUNT, f.boss);
        }
    }
}
