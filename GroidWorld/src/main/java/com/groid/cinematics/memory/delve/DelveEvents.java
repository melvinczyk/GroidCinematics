package com.groid.cinematics.memory.delve;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;

/**
 * The boons, relics and curses that act in a fight: bonus damage (some only on a condition), life steal, thorns, kill and crit bursts, kill rewards, no healing; and the proc engine,
 * statuses and reactions of docs/delve/OVERHAUL.md section 5. A burst's own damage never sets off bursts; procs nest at most one step deep; every share-of-health burst is capped so
 * it cuts through crowds, not bosses.
 */
public final class DelveEvents {
    private DelveEvents() {}

    private static boolean bursting;
    private static int depth;
    private static final String MARK = "groid_delve_mark";

    private static boolean elite(LivingEntity e) {
        return e.getTags().contains(Spawner.ELITE);
    }

    /** What a share-of-health burst counts of {@code v}: its max health, capped by how deep the run is. */
    static float shareBase(LivingEntity v, int depth) {
        return Math.min(v.getMaxHealth(), 60 + 10f * depth);
    }

    /** Pure: damage multipliers past x3 count for a quarter, so no stack of conditions runs away (was x4 and a third: 20 boons add damage on a condition, +596% at full stacks). */
    static double softCap(double m) {
        return m <= 3 ? m : 3 + (m - 3) / 4;
    }

    static Status status(Build b, LivingEntity e) {
        return b.statuses.computeIfAbsent(e, k -> new Status());
    }

    /** True when the condition holds. Empty: always. */
    static boolean holds(String when, Build b, ServerPlayer p, @Nullable LivingEntity v, boolean shot) {
        return switch (when) {
            case "" -> true;
            case "burning" -> v != null && v.isOnFire();
            case "slowed" -> v != null && v.hasEffect(MobEffects.MOVEMENT_SLOWDOWN);
            case "poisoned" -> v != null && v.hasEffect(MobEffects.POISON);
            case "shocked" -> v != null && status(b, v).shocked(b.clock);
            case "bleeding" -> v != null && status(b, v).bleeding(b.clock);
            case "marked" -> v != null && v.getPersistentData().getInt(MARK) > 0;
            case "elite" -> v != null && elite(v);
            case "wounded" -> v != null && v.getHealth() < v.getMaxHealth() * 0.35f;
            case "far" -> v != null && v.distanceToSqr(p) > 100;
            case "low" -> p.getHealth() < p.getMaxHealth() * 0.4f;
            case "full" -> p.getHealth() >= p.getMaxHealth() * 0.9f;
            case "shielded" -> p.getAbsorptionAmount() > 0;
            case "shot" -> shot;
            case "melee" -> !shot;
            default -> false;
        };
    }

    /** The bonus damage of every conditional effect that holds against {@code victim}. */
    private static double cond(Build b, ServerPlayer p, LivingEntity victim, boolean shot) {
        double m = 1 + b.cursePower * b.curses.size();
        for (Build.Dmg c : b.conds) {
            if (c.when().equals("surrounded"))
                m += c.v() * Math.min(5, p.level().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(6), x -> x.isAlive() && x.getTarget() == p).size());
            else if (holds(c.when(), b, p, victim, shot)) m += c.v();
        }
        return m;
    }

    /** {@code dmg} to the foes within {@code r} of {@code at} (not {@code skip}), as the player's magic. */
    static void burst(ServerPlayer p, LivingEntity at, @Nullable LivingEntity skip, float dmg, double r, boolean ignite) {
        boolean was = bursting;
        bursting = true;
        try {
            for (Mob m : p.level().getEntitiesOfClass(Mob.class, at.getBoundingBox().inflate(r), x -> x != skip && x.isAlive())) {
                m.hurt(p.level().damageSources().indirectMagic(p, p), dmg);
                if (ignite) m.setSecondsOnFire(3);
            }
        } finally {
            bursting = was;
        }
    }

    /** One foe struck by the run's own magic (it sets off nothing). */
    static void strike(ServerPlayer p, LivingEntity v, float dmg) {
        boolean was = bursting;
        bursting = true;
        try {
            v.hurt(p.level().damageSources().indirectMagic(p, p), dmg);
        } finally {
            bursting = was;
        }
    }

    // ---- procs ----

    /** Every proc of the build on {@code on}. {@code v}: the foe it concerns (a blow's victim, the attacker when struck, the slain), or null; {@code base}: what it scales from. */
    static void fire(Delve d, ServerPlayer p, String on, @Nullable LivingEntity v, float base, boolean shot) {
        Build b = d.build();
        if (depth >= 2) return;
        depth++;
        try {
            for (Build.Proc x : b.procs) {
                if (!x.on.equals(on) || b.clock < x.readyAt) continue;
                if (x.chance < 1 && p.getRandom().nextDouble() >= x.chance) continue;
                if (!holds(x.when, b, p, v, shot)) continue;
                x.readyAt = b.clock + x.cd;
                act(d, p, x, v, base);
            }
        } finally {
            depth--;
        }
    }

    private static void act(Delve d, ServerPlayer p, Build.Proc x, @Nullable LivingEntity v, float base) {
        Build b = d.build();
        LivingEntity centre = v != null ? v : p;
        switch (x.act) {
            case "burst" -> burst(p, centre, v, (float) (base * x.v), x.r > 0 ? x.r : 3, false);
            case "nova" -> {
                burst(p, p, null, (float) (base * x.v), x.r > 0 ? x.r : 3, false);
                p.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK, p.getX(), p.getY() + 0.8, p.getZ(), 6, x.r * 0.5, 0.2, x.r * 0.5, 0);
            }
            case "chain" -> {
                if (v == null) return;
                List<Mob> near = p.level().getEntitiesOfClass(Mob.class, v.getBoundingBox().inflate(x.r > 0 ? x.r : 4), m -> m != v && m.isAlive());
                near.sort(java.util.Comparator.comparingDouble(m -> m.distanceToSqr(v)));
                for (int i = 0; i < Math.min(3, near.size()); i++) {
                    Mob m = near.get(i);
                    strike(p, m, (float) (base * x.v));
                    d.spark(v.position().add(0, v.getBbHeight() * .6, 0), m.position().add(0, m.getBbHeight() * .6, 0));
                }
            }
            case "ignite", "chill", "shock", "bleed", "poison", "mark" -> {
                if (x.r > 0) {
                    for (Mob m : p.level().getEntitiesOfClass(Mob.class, centre.getBoundingBox().inflate(x.r), q -> q.isAlive())) inflict(d, p, x.act, m, x.v);
                } else if (v != null) inflict(d, p, x.act, v, x.v);
            }
            case "heal" -> heal(p, b, p.getMaxHealth() * (float) x.v);
            case "absorb" -> p.setAbsorptionAmount(Math.min(12f, p.getAbsorptionAmount() + (float) x.v));
            case "effect" -> {
                if (x.effect != null) p.addEffect(new MobEffectInstance(x.effect, x.dur, x.amp, false, false, true));
            }
            case "frag" -> d.pay((int) x.v);
            default -> { }
        }
    }

    /** A status on {@code m}: {@code n} is seconds for fire, ticks for chill and poison, stacks otherwise. Two that meet react. */
    static void inflict(Delve d, ServerPlayer p, String kind, LivingEntity m, double n) {
        Build b = d.build();
        switch (kind) {
            case "ignite" -> m.setSecondsOnFire(Math.max(1, (int) n));
            case "chill" -> m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.max(20, (int) n), 1));
            case "poison" -> m.addEffect(new MobEffectInstance(MobEffects.POISON, Math.max(20, (int) n), 0));
            case "shock" -> status(b, m).addShock((int) n, b.clock);
            case "bleed" -> status(b, m).addBleed((int) n, b.clock);
            case "mark" -> {
                if (b.markAt > 0) {
                    int marks = m.getPersistentData().getInt(MARK) + (int) n;
                    if (marks >= b.markAt) {
                        m.getPersistentData().remove(MARK);
                        strike(p, m, burstOfMark(d, p, b, m));
                    } else {
                        m.getPersistentData().putInt(MARK, marks);
                        m.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, false, false));
                    }
                }
            }
            default -> { }
        }
        react(d, p, m);
    }

    /** What a mark's burst is worth; on a bleeding foe the bleed is paid out at once (Rupture). */
    private static float burstOfMark(Delve d, ServerPlayer p, Build b, LivingEntity v) {
        float dmg = (float) (shareBase(v, d.depthNow()) * b.markShare);
        Status s = status(b, v);
        if (s.bleeding(b.clock)) {
            dmg += b.power * 0.6f * s.bleed * (float) (1 + b.reactionMult);
            s.bleed = 0;
            d.reacted(p, "Rupture");
        }
        p.serverLevel().sendParticles(ParticleTypes.ENCHANTED_HIT, v.getX(), v.getY() + 1, v.getZ(), 20, 0.4, 0.5, 0.4, 0.2);
        p.level().playSound(null, v.blockPosition(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 1f, 1.2f);
        return dmg;
    }

    /** Pure: which reaction two statuses make, or null. */
    @Nullable
    static String reaction(boolean burning, boolean chilled, boolean poisoned, boolean shocked, boolean bleeding) {
        if (burning && chilled) return "Shatter";
        if (burning && shocked) return "Overload";
        if (chilled && shocked) return "Stasis";
        if (poisoned && bleeding) return "Fester";
        return null;
    }

    /** Two statuses on one foe react, once per {@link Status#REACT_GAP} ticks a foe. They scale from your blows, never the foe's health. */
    static void react(Delve d, ServerPlayer p, LivingEntity e) {
        Build b = d.build();
        Status s = status(b, e);
        if (b.clock < s.reactAt || !e.isAlive()) return;
        String what = reaction(e.isOnFire(), e.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), e.hasEffect(MobEffects.POISON), s.shocked(b.clock), s.bleeding(b.clock));
        if (what == null) return;
        s.reactAt = b.clock + Status.REACT_GAP;
        float pow = b.power * (float) (1 + b.reactionMult);
        var lv = p.serverLevel();
        switch (what) {
            case "Shatter" -> {
                e.clearFire();
                e.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                burst(p, e, null, pow * 1.5f, 3, false);
                lv.sendParticles(ParticleTypes.SNOWFLAKE, e.getX(), e.getY() + 1, e.getZ(), 30, 0.6, 0.6, 0.6, 0.15);
                lv.playSound(null, e.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.2f, 0.8f);
            }
            case "Overload" -> {
                s.shock = 0;
                burst(p, e, null, pow * 2f, 4, false);
                for (Mob m : p.level().getEntitiesOfClass(Mob.class, e.getBoundingBox().inflate(4), q -> q != e && q.isAlive()))
                    m.knockback(0.8, e.getX() - m.getX(), e.getZ() - m.getZ());
                lv.sendParticles(ParticleTypes.EXPLOSION, e.getX(), e.getY() + 1, e.getZ(), 2, 0.4, 0.4, 0.4, 0);
                lv.playSound(null, e.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.8f, 1.4f);
            }
            case "Stasis" -> {
                s.shock = 0;
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 6));
                e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 1));
                lv.sendParticles(ParticleTypes.END_ROD, e.getX(), e.getY() + 1, e.getZ(), 16, 0.5, 0.7, 0.5, 0.01);
                lv.playSound(null, e.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.8f, 1.8f);
            }
            default -> {                                                                            // Fester
                for (Mob m : p.level().getEntitiesOfClass(Mob.class, e.getBoundingBox().inflate(4), q -> q != e && q.isAlive()))
                    m.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0));
                lv.sendParticles(ParticleTypes.SNEEZE, e.getX(), e.getY() + 1, e.getZ(), 24, 1.2, 0.6, 1.2, 0.03);
                lv.playSound(null, e.blockPosition(), SoundEvents.SLIME_SQUISH, SoundSource.PLAYERS, 1f, 0.6f);
            }
        }
        d.reacted(p, what);
    }

    /** Each second: Bleed hurts, statuses show. Called by {@link Delve}. */
    static void statusTick(Delve d, ServerPlayer p) {
        Build b = d.build();
        var lv = p.serverLevel();
        for (var it = b.statuses.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<LivingEntity, Status> e = it.next();
            LivingEntity m = e.getKey();
            Status s = e.getValue();
            if (m == null || !m.isAlive()) {
                it.remove();
                continue;
            }
            if (s.bleeding(b.clock)) {
                strike(p, m, b.power * 0.12f * s.bleed);
                lv.sendParticles(ParticleTypes.DAMAGE_INDICATOR, m.getX(), m.getY() + m.getBbHeight() * .7, m.getZ(), s.bleed, 0.2, 0.2, 0.2, 0.05);
            }
            if (s.shocked(b.clock)) lv.sendParticles(ParticleTypes.ELECTRIC_SPARK, m.getX(), m.getY() + m.getBbHeight() * .7, m.getZ(), 2 + s.shock, 0.3, 0.4, 0.3, 0.05);
        }
    }

    /** Heals {@code p} by {@code amount} after the build's healing change. Goes round "no natural healing": that is the point of those curses. */
    static void heal(ServerPlayer p, Build b, float amount) {
        p.setHealth(Math.min(p.getMaxHealth(), p.getHealth() + amount * Math.max(0f, 1 + (float) b.healMult)));
    }

    // ---- the events ----

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void hurt(LivingHurtEvent e) {
        LivingEntity victim = e.getEntity();
        if (victim.level().isClientSide) return;
        if (victim instanceof ServerPlayer p) {
            Delve d = Delve.of(p);
            if (d == null) return;
            Build b = d.build();
            d.struck(e.getSource());
            if (b.taken > 0) e.setAmount(e.getAmount() * (float) (1 + b.taken));
            for (Build.Hit h : b.onHurt) if (p.getRandom().nextDouble() < h.chance()) p.addEffect(new MobEffectInstance(h.effect(), h.dur(), h.amp()));
            LivingEntity by = e.getSource().getEntity() instanceof LivingEntity a && a != p ? a : null;
            if (b.thorns > 0 && by != null) strike(p, by, (float) (e.getAmount() * b.thorns));
            if (b.hurtNova > 0 && p.getAbsorptionAmount() > 0 && !bursting) {                     // the shield breaks outward
                float lost = p.getAbsorptionAmount();
                p.setAbsorptionAmount(0);
                burst(p, p, null, (float) (lost * b.hurtNova), 4, false);
                p.serverLevel().sendParticles(ParticleTypes.SONIC_BOOM, p.getX(), p.getY() + 1, p.getZ(), 1, 0, 0, 0, 0);
            }
            fire(d, p, "hurt", by, b.power, false);
        } else if (e.getSource().getEntity() instanceof ServerPlayer p) {
            Delve d = Delve.of(p);
            if (d == null || bursting) return;
            Build b = d.build();
            if (Tags.signature(p) != b.gearSig) d.gearChanged(p);                                 // a swap of gear changes what synergies count
            boolean shot = e.getSource().getDirectEntity() instanceof Projectile;
            double m = cond(b, p, victim, shot);
            boolean crit = b.critChance > 0 && p.getRandom().nextDouble() < b.critChance;
            if (crit) m *= b.critMult;
            if (b.firstStrike > 0 && victim.getHealth() >= victim.getMaxHealth() - 0.01f) m *= 1 + b.firstStrike;
            if (b.lowHealth > 0 && p.getHealth() < p.getMaxHealth() * 0.4f) m *= 1 + b.lowHealth;
            float dmg = (float) (e.getAmount() * softCap(m));
            if (victim.getTags().contains(Spawner.ANCHORED)) dmg *= 0.6f;
            if (victim.getTags().contains(BossKit.EXPOSED)) dmg *= 1.5f;                            // a staggered boss (docs/delve/ENCOUNTERS.md)
            if (victim.getTags().contains(Spawner.REFLECT)) {                                     // a shimmering foe: the blow comes back at half, and half gets through
                dmg *= 0.5f;
                p.hurt(p.level().damageSources().magic(), dmg);
                p.serverLevel().sendParticles(ParticleTypes.ENCHANT, victim.getX(), victim.getY() + 1, victim.getZ(), 14, 0.5, 0.6, 0.5, 0.4);
                p.level().playSound(null, victim.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1f, 1.5f);
            }
            e.setAmount(dmg);
            b.power = Math.max(4f, b.power + (Math.min(dmg, b.power * 3f) - b.power) * 0.25f);
            if (crit && b.critBurst > 0) burst(p, victim, victim, (float) (dmg * b.critBurst), 4, false);
            if (crit) for (Build.Hit h : b.onCrit) if (p.getRandom().nextDouble() < h.chance()) p.addEffect(new MobEffectInstance(h.effect(), h.dur(), h.amp()));
            if (b.nthHit > 0 && ++b.blows % b.nthHit == 0) {                                          // the rhythm blow: a shockwave
                burst(p, victim, victim, (float) (dmg * b.nthShare), 3, b.nthFire);
                p.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK, victim.getX(), victim.getY() + 0.5, victim.getZ(), 3, 1, 0.1, 1, 0);
            }
            if (b.markAt > 0) {                                                                       // marks stack; at the threshold they burst
                int marks = victim.getPersistentData().getInt(MARK) + 1;
                if (marks >= b.markAt) {
                    victim.getPersistentData().remove(MARK);
                    dmg += burstOfMark(d, p, b, victim);
                    e.setAmount(dmg);
                } else {
                    victim.getPersistentData().putInt(MARK, marks);
                    victim.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, false, false));
                }
            }
            if (b.lifesteal > 0) heal(p, b, (float) (dmg * b.lifesteal));
            if (b.fireSecs > 0) victim.setSecondsOnFire(b.fireSecs);
            for (Build.Hit h : b.hits) if (p.getRandom().nextDouble() < h.chance()) victim.addEffect(new MobEffectInstance(h.effect(), h.dur(), h.amp()));
            fire(d, p, "hit", victim, dmg, shot);
            if (crit) fire(d, p, "crit", victim, dmg, shot);
            react(d, p, victim);
        }
    }

    /** A blow on a fight's nest (a nest is struck apart, never mined). */
    @SubscribeEvent
    public static void strike(PlayerInteractEvent.LeftClickBlock e) {
        if (e.getLevel().isClientSide() || !(e.getEntity() instanceof ServerPlayer p) || e.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START) return;
        Delve d = Delve.of(p);
        if (d != null && d.strike(p, e.getPos())) e.setCanceled(true);
    }

    /** A right-click on one of the floor's blocks: a brazier lit, a lock opened, a bell rung (FloorLife). */
    @SubscribeEvent
    public static void use(PlayerInteractEvent.RightClickBlock e) {
        if (e.getLevel().isClientSide() || !(e.getEntity() instanceof ServerPlayer p) || e.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND) return;
        Delve d = Delve.of(p);
        if (d != null && d.use(p, e.getPos())) {
            e.setCanceled(true);
            e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        }
    }

    /** A right-click on a reward takes it (Reliquary): rewards are opened on purpose, never by walking over them. */
    @SubscribeEvent
    public static void open(net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteract e) {
        if (e.getLevel().isClientSide() || !(e.getEntity() instanceof ServerPlayer p) || e.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND) return;
        Delve d = Delve.of(p);
        if (d != null && d.interact(p, e.getTarget())) {
            e.setCanceled(true);
            e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        }
    }

    /** A punch on a reward takes it too (the interaction box answers both buttons). */
    @SubscribeEvent
    public static void openByHit(net.minecraftforge.event.entity.player.AttackEntityEvent e) {
        if (e.getEntity().level().isClientSide() || !(e.getEntity() instanceof ServerPlayer p)) return;
        Delve d = Delve.of(p);
        if (d != null && d.interact(p, e.getTarget())) e.setCanceled(true);
    }

    /** A shot that lands on a nest strikes it too. */
    @SubscribeEvent
    public static void shot(ProjectileImpactEvent e) {
        if (e.getProjectile().level().isClientSide() || !(e.getRayTraceResult() instanceof BlockHitResult hit) || !(e.getProjectile().getOwner() instanceof ServerPlayer p)) return;
        Delve d = Delve.of(p);
        if (d != null && d.strike(p, hit.getBlockPos())) e.getProjectile().discard();
    }

    /** A warded elite takes no harm while it is warded ({@link Trait#WARDING}): the blow rings off. */
    @SubscribeEvent
    public static void warded(LivingAttackEvent e) {
        LivingEntity v = e.getEntity();
        if (v.level().isClientSide) return;
        if (!v.getTags().contains(Spawner.WARDED) || !(e.getSource().getEntity() instanceof ServerPlayer)) return;
        e.setCanceled(true);
        v.level().playSound(null, v.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1f, 0.7f);
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        if (e.getEntity().level().isClientSide || e.getEntity() instanceof ServerPlayer) return;
        if (!(e.getSource().getEntity() instanceof ServerPlayer p)) return;
        Delve d = Delve.of(p);
        if (d == null) return;
        Build b = d.build();
        LivingEntity slain = e.getEntity();
        double heal = b.killHeal + (slain.isOnFire() ? b.killHealBurning : 0);
        if (heal > 0) heal(p, b, (float) heal);
        if (b.killBurst > 0 && !bursting) burst(p, slain, slain, (float) (shareBase(slain, d.depthNow()) * b.killBurst), 3.5, true);
        for (Build.Hit h : b.onKill) if (p.getRandom().nextDouble() < h.chance()) p.addEffect(new MobEffectInstance(h.effect(), h.dur(), h.amp()));
        if (b.eliteKillHeal > 0 && elite(slain)) heal(p, b, (float) (p.getMaxHealth() * b.eliteKillHeal));
        if (b.killAbsorb > 0) p.setAbsorptionAmount(Math.min(8f, p.getAbsorptionAmount() + (float) b.killAbsorb));
        fire(d, p, "kill", slain, b.power, false);
        if (elite(slain)) fire(d, p, "elite_kill", slain, b.power, false);
    }

    @SubscribeEvent
    public static void heal(LivingHealEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            Delve d = Delve.of(p);
            if (d == null) return;
            if (d.build().noHeal) e.setCanceled(true);
            else if (d.build().healMult != 0) e.setAmount(e.getAmount() * Math.max(0f, 1 + (float) d.build().healMult));
        }
    }
}
