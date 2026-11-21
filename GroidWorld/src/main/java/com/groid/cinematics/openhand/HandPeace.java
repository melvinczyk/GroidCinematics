package com.groid.cinematics.openhand;

import com.groid.cinematics.openhand.mob.OccultMob;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * The Open Hand never fights itself. Our own bodies already hold to that ({@link OccultMob#isAlliedTo}); this holds the rest of the cult to it too: the Cult of
 * Azazel's Gehinnom Guards called as escorts and the Hierophant (the Spiritcaller underneath) run their own AI, so a target of the cult's is refused and a blow
 * from one of the cult on another is cancelled.
 */
public final class HandPeace {
    private HandPeace() {}

    @SubscribeEvent
    public static void target(LivingChangeTargetEvent e) {
        if (e.getNewTarget() != null && OccultMob.isHand(e.getEntity()) && OccultMob.isHand(e.getNewTarget())) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void attack(LivingAttackEvent e) {
        Entity by = e.getSource().getEntity();
        if (by != null && by != e.getEntity() && OccultMob.isHand(by) && OccultMob.isHand(e.getEntity())) e.setCanceled(true);
    }
}
