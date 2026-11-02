package com.groid.cinematics.memory.delve;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** The boons and curses that act in a fight: bonus damage, life steal, thorns, kill rewards, no healing. */
public final class DelveEvents {
    private DelveEvents() {}

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void hurt(LivingHurtEvent e) {
        LivingEntity victim = e.getEntity();
        if (victim.level().isClientSide) return;
        if (victim instanceof ServerPlayer p) {
            Delve d = Delve.of(p);
            if (d == null) return;
            Build b = d.build();
            if (b.taken > 0) e.setAmount(e.getAmount() * (float) (1 + b.taken));
            if (b.thorns > 0 && e.getSource().getEntity() instanceof LivingEntity a && a != p) a.hurt(p.level().damageSources().thorns(p), (float) (e.getAmount() * b.thorns));
        } else if (e.getSource().getEntity() instanceof ServerPlayer p) {
            Delve d = Delve.of(p);
            if (d == null) return;
            Build b = d.build();
            double m = 1;
            if (b.critChance > 0 && p.getRandom().nextDouble() < b.critChance) m *= b.critMult;
            if (b.firstStrike > 0 && victim.getHealth() >= victim.getMaxHealth() - 0.01f) m *= 1 + b.firstStrike;
            if (b.lowHealth > 0 && p.getHealth() < p.getMaxHealth() * 0.4f) m *= 1 + b.lowHealth;
            float dmg = (float) (e.getAmount() * m);
            e.setAmount(dmg);
            if (b.lifesteal > 0) p.setHealth(Math.min(p.getMaxHealth(), p.getHealth() + (float) (dmg * b.lifesteal)));
            if (b.fireSecs > 0) victim.setSecondsOnFire(b.fireSecs);
            for (Build.Hit h : b.hits) if (p.getRandom().nextDouble() < h.chance()) victim.addEffect(new MobEffectInstance(h.effect(), h.dur(), h.amp()));
        }
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        if (e.getEntity().level().isClientSide || e.getEntity() instanceof ServerPlayer) return;
        if (!(e.getSource().getEntity() instanceof ServerPlayer p)) return;
        Delve d = Delve.of(p);
        if (d == null) return;
        Build b = d.build();
        if (b.killHeal > 0) p.setHealth(Math.min(p.getMaxHealth(), p.getHealth() + (float) b.killHeal));
        if (b.killAbsorb > 0) p.setAbsorptionAmount(Math.min(8f, p.getAbsorptionAmount() + (float) b.killAbsorb));
    }

    @SubscribeEvent
    public static void heal(LivingHealEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            Delve d = Delve.of(p);
            if (d != null && d.build().noHeal) e.setCanceled(true);
        }
    }
}
