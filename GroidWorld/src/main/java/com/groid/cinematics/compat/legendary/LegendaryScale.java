package com.groid.cinematics.compat.legendary;

import com.groid.cinematics.boss.BossScale;
import net.miauczel.legendary_monsters.config.ModConfig;
import net.minecraft.world.entity.LivingEntity;

/**
 * Legendary Monsters' Obliterator and Possessed Paladin never read their attack damage: every blow is a written number times their config
 * damage multiplier, plus (most of them) a share of the victim's health. The written part follows their attack ({@link BossScale}).
 * The Obliterator's share comes from {@code IAnimatedBoss.entityBasedHpDamage}, noted here as it is worked out ({@code mixin/HpShareMixin});
 * the Paladin's blows are its 14, 16 and 18, some plus 3% of the victim's health.
 */
public final class LegendaryScale {
    private static LivingEntity victim;
    private static float share;
    private static long at;

    private LegendaryScale() {}

    /** The health share a blow about to land on {@code v} carries, before the damage multiplier. */
    public static void note(LivingEntity v, float s) {
        victim = v;
        share = s;
        at = v.level().getGameTime();
    }

    static void register() {
        // read against a plain slash (18 times its multiplier, the pack's 1.5), as its Pursuers are (Pursuers.slash); its attack attribute (6) is unused
        BossScale.register("legendary_monsters:the_obliterator", 27F, (s, b, v, r) -> {
            float sh = 0F;
            if (v == victim && at == v.level().getGameTime()) sh = share * (float) (double) ModConfig.MOB_CONFIG.TheObliteratorDamageMutliplier.get();
            victim = null;
            return sh;
        });
        BossScale.register("legendary_monsters:posessed_paladin", 0F, (s, b, v, r) -> {
            float mult = (float) (double) ModConfig.MOB_CONFIG.PosessedPaladinDamageMutliplier.get(), hp = 0.03F * v.getMaxHealth();
            for (float d : new float[] {14F, 16F, 18F}) {
                float w = (float) (d * (double) mult);
                if (Math.abs(r - w) <= 1e-3F * r) return 0F;
                if (Math.abs(r - (w + hp)) <= 1e-3F * r) return hp;
            }
            return Float.NaN;
        });
    }
}
