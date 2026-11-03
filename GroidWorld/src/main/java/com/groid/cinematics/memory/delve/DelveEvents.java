package com.groid.cinematics.memory.delve;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** The boons, relics and curses that act in a fight: bonus damage (some only on a condition), life steal, thorns, kill and crit bursts, kill rewards, no healing. */
public final class DelveEvents {
    private DelveEvents() {}

    private static boolean bursting;                                  // a burst's own damage does not set off bursts

    private static boolean elite(LivingEntity e) {
        return e.getCustomName() != null && (e.getCustomName().getString().startsWith("Elite") || e.getCustomName().getString().startsWith("Guardian"));
    }

    /** The bonus damage of every conditional effect that holds against {@code victim}. */
    private static double cond(Build b, ServerPlayer p, LivingEntity victim) {
        double m = 1;
        for (Build.Dmg c : b.conds) {
            switch (c.when()) {
                case "burning" -> { if (victim.isOnFire()) m += c.v(); }
                case "slowed" -> { if (victim.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) m += c.v(); }
                case "elite" -> { if (elite(victim)) m += c.v(); }
                case "wounded" -> { if (victim.getHealth() < victim.getMaxHealth() * 0.35f) m += c.v(); }
                case "surrounded" -> m += c.v() * Math.min(5, p.level().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(6), x -> x.isAlive() && x.getTarget() == p).size());
                default -> m += c.v();
            }
        }
        return m;
    }

    /** {@code dmg} to the foes within {@code r} of {@code at} (not {@code skip}), as the player's magic. */
    private static void burst(ServerPlayer p, LivingEntity at, LivingEntity skip, float dmg, double r, boolean ignite) {
        bursting = true;
        try {
            for (Mob m : p.level().getEntitiesOfClass(Mob.class, at.getBoundingBox().inflate(r), x -> x != skip && x.isAlive())) {
                m.hurt(p.level().damageSources().indirectMagic(p, p), dmg);
                if (ignite) m.setSecondsOnFire(3);
            }
        } finally {
            bursting = false;
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void hurt(LivingHurtEvent e) {
        LivingEntity victim = e.getEntity();
        if (victim.level().isClientSide) return;
        if (victim instanceof ServerPlayer p) {
            Delve d = Delve.of(p);
            if (d == null) return;
            Build b = d.build();
            if (b.taken > 0) e.setAmount(e.getAmount() * (float) (1 + b.taken));
            for (Build.Hit h : b.onHurt) if (p.getRandom().nextDouble() < h.chance()) p.addEffect(new MobEffectInstance(h.effect(), h.dur(), h.amp()));
            if (b.thorns > 0 && e.getSource().getEntity() instanceof LivingEntity a && a != p) a.hurt(p.level().damageSources().thorns(p), (float) (e.getAmount() * b.thorns));
        } else if (e.getSource().getEntity() instanceof ServerPlayer p) {
            Delve d = Delve.of(p);
            if (d == null) return;
            if (bursting) return;
            Build b = d.build();
            if (Tags.signature(p) != b.gearSig) b.apply(p);                                                // a swap of gear changes what synergies count
            double m = cond(b, p, victim);
            boolean crit = b.critChance > 0 && p.getRandom().nextDouble() < b.critChance;
            if (crit) m *= b.critMult;
            if (b.firstStrike > 0 && victim.getHealth() >= victim.getMaxHealth() - 0.01f) m *= 1 + b.firstStrike;
            if (b.lowHealth > 0 && p.getHealth() < p.getMaxHealth() * 0.4f) m *= 1 + b.lowHealth;
            float dmg = (float) (e.getAmount() * m);
            e.setAmount(dmg);
            if (crit && b.critBurst > 0) burst(p, victim, victim, (float) (dmg * b.critBurst), 4, false);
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
        double heal = b.killHeal + (e.getEntity().isOnFire() ? b.killHealBurning : 0);
        if (heal > 0) p.setHealth(Math.min(p.getMaxHealth(), p.getHealth() + (float) heal));
        if (b.killBurst > 0 && !bursting) burst(p, e.getEntity(), e.getEntity(), (float) (e.getEntity().getMaxHealth() * b.killBurst), 3.5, true);
        for (Build.Hit h : b.onKill) if (p.getRandom().nextDouble() < h.chance()) p.addEffect(new MobEffectInstance(h.effect(), h.dur(), h.amp()));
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
