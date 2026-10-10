package com.groid.cinematics.lore.helvar;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.geckolib.host.Grasp;
import com.groid.cinematics.geckolib.host.Telegraphs;
import com.groid.cinematics.lore.helvar.army.Aggro;
import com.groid.cinematics.lore.helvar.army.SoulBlows;
import com.groid.cinematics.lore.helvar.army.SoulFx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * What makes his banner-bearers and his envoys (rogue souls) elites, not tougher zombies. Every one of them
 * <ul>
 * <li>cannot be cut down by a few big blows: no single blow takes more than {@link #cap} of it;</li>
 * <li>fights with <b>workings</b> drawn on the ground before they land (the same marks as the host's): the <b>grasp</b> (a danger zone under
 * each player, then a soul tentacle grips and drinks), the <b>nova</b> (a ring round itself that throws you back);</li>
 * </ul>
 * and an envoy besides has a boss bar, three <b>reckonings</b> (at 75/50/25% of its life it roars, raises echoes and puts a <b>ward</b> on
 * itself: blows barely scratch it until the echoes are cut down, and when the ward breaks it is <b>open</b> for a few seconds), the
 * <b>volley</b>, and the <b>blink</b> (nothing out-runs it: it comes out of the ground behind you), faster each reckoning.
 */
public final class Elite {
    private static final UUID RAGE = UUID.fromString("5b2c9a64-6a0e-4a3b-9d6e-1c1e7f0a1109");
    private static final double[] RECKONING = {0.75, 0.50, 0.25};
    /** The player an envoy was raised for (set when it is summoned). */
    public static final String QUARRY = "GroidQuarry";
    private static final int WIND_GRASP = 32, WIND_NOVA = 28, WIND_BLINK = 26, OPEN = 20 * 7;

    private static final class State {
        final int amp;
        ServerBossEvent bar;
        int phase;
        long nextAct, actAt, openUntil, wardAt;
        String act = "";
        final List<Vec3> spots = new ArrayList<>();
        boolean ward;

        State(int amp) { this.amp = amp; }
    }

    private static final Map<Mob, State> ELITES = Collections.synchronizedMap(new WeakHashMap<>());

    private Elite() {}

    /** Makes {@code m} an elite ({@code amp} 0: a banner-bearer, 1: an envoy). Safe to call again when it is reloaded. */
    public static void track(Mob m, int amp) {
        if (ELITES.containsKey(m)) return;
        State s = new State(amp);
        s.phase = m.getPersistentData().getInt("GroidPhase");
        ELITES.put(m, s);
    }

    public static boolean is(LivingEntity e) {
        return e instanceof Mob m && ELITES.containsKey(m);
    }

    /** Most of its life that one blow can take. */
    private static float cap(Mob m, State s) {
        return Math.max(s.amp > 0 ? 12F : 10F, m.getMaxHealth() * (s.amp > 0 ? 0.07F : 0.1F));
    }

    // ------------------------------------------------------------------ blows

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void hurt(LivingHurtEvent e) {
        if (!(e.getEntity() instanceof Mob m)) return;
        State s = ELITES.get(m);
        if (s == null || !(e.getSource().getEntity() instanceof LivingEntity by) || Aggro.hosts(by)) return;
        float amt = Math.min(e.getAmount(), cap(m, s));
        if (s.ward) {
            amt *= 0.15F;
            if (m.level() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, m.getX(), m.getY() + m.getBbHeight() * 0.5, m.getZ(), 6, 0.4, 0.5, 0.4, 0.02);
                level.playSound(null, m.blockPosition(), SoundEvents.CHAIN_HIT, SoundSource.HOSTILE, 1F, 0.6F);
            }
        } else if (m.level().getGameTime() < s.openUntil) amt *= 1.5F;
        e.setAmount(amt);
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        if (e.getEntity() instanceof Mob m) {
            State s = ELITES.remove(m);
            if (s != null && s.bar != null) s.bar.removeAllPlayers();
        }
    }

    // ------------------------------------------------------------------ the fight

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.getServer().getTickCount() % 4 != 0) return;
        List<Map.Entry<Mob, State>> all;
        synchronized (ELITES) { all = new ArrayList<>(ELITES.entrySet()); }
        for (var en : all) {
            Mob m = en.getKey();
            State s = en.getValue();
            if (m == null) continue;
            if (m.isRemoved() || !m.isAlive() || !(m.level() instanceof ServerLevel level)) {
                if (s.bar != null) s.bar.removeAllPlayers();
                if (m.isRemoved()) ELITES.remove(m);
                continue;
            }
            if (m.isNoAi() || m.isInvulnerable()) continue;                       // still rising
            fight(level, m, s);
        }
    }

    private static void fight(ServerLevel level, Mob m, State s) {
        long now = level.getGameTime();
        if (s.amp > 0) bar(level, m, s);
        Player target = quarry(level, m);
        if (target == null && s.amp == 0) target = m.getTarget() instanceof Player t && t.isAlive() && !t.isCreative() && !t.isSpectator() ? t : nearest(level, m, 48);
        if (target == null) return;
        // an envoy is sent for one player and never turns from them: it does not lose sight, it does not take another
        if (s.amp > 0 && m.getTarget() != target) Bearers.hunt(m, target);
        else if (m.getTarget() == null) Bearers.hunt(m, target);

        if (s.amp > 0) {
            reckoning(level, m, s, target, now);
            if (s.ward && Bearers.echoes(m) == 0 && now - s.wardAt > 20) breakWard(level, m, s, now);
        }
        if (!s.act.isEmpty()) {
            if (now >= s.actAt) resolve(level, m, s, target, now);
            else {
                m.getNavigation().stop();
                if (s.act.equals("grasp") || s.act.equals("nova")) m.getLookControl().setLookAt(target);
            }
            return;
        }
        if (now < s.nextAct || s.ward) return;
        double d = m.distanceTo(target);
        if (d > 48 || !m.hasLineOfSight(target) && d > 20) return;
        begin(level, m, s, target, d, now);
    }

    /** The player an envoy was raised for (alive, in survival, in its dimension), or null. */
    private static Player quarry(ServerLevel level, Mob m) {
        String id = m.getPersistentData().getString(QUARRY);
        if (id.isEmpty()) return null;
        try {
            Player p = level.getPlayerByUUID(UUID.fromString(id));
            return p != null && p.isAlive() && !p.isCreative() && !p.isSpectator() ? p : null;
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private static Player nearest(ServerLevel level, Mob m, double r) {
        Player best = null;
        for (Player p : level.players())
            if (p.isAlive() && !p.isCreative() && !p.isSpectator() && m.distanceTo(p) < r && (best == null || m.distanceTo(p) < m.distanceTo(best))) best = p;
        return best;
    }

    private static void begin(ServerLevel level, Mob m, State s, Player target, double d, long now) {
        List<String> pool = new ArrayList<>();
        pool.add("grasp");
        if (d < 11) { pool.add("nova"); pool.add("nova"); }
        if (s.amp > 0) {
            pool.add("volley");
            if (d > 20) { pool.add("blink"); pool.add("blink"); pool.add("blink"); }
        }
        if (d > 24 && s.amp == 0) return;
        String pick = pool.get(level.random.nextInt(pool.size()));
        if (pick.equals("grasp") && !(net.minecraftforge.fml.ModList.get().isLoaded("geckolib") && Grasp.available())) pick = d < 11 ? "nova" : "volley";
        s.spots.clear();
        s.act = pick;
        switch (pick) {
            case "grasp" -> {
                int n = 1 + (s.amp > 0 ? s.phase : 0), i = 0;
                for (Player p : level.getEntitiesOfClass(Player.class, m.getBoundingBox().inflate(36), p -> p.isAlive() && !p.isCreative() && !p.isSpectator())) {
                    if (i++ >= n) break;
                    Vec3 at = p.position();
                    s.spots.add(at);
                    SoulFx.decal(level, at, 2.4F, WIND_GRASP);
                }
                s.actAt = now + WIND_GRASP;
                level.playSound(null, m.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.6F, 0.5F);
            }
            case "nova" -> {
                SoulFx.decal(level, m.position(), 8F, WIND_NOVA);
                s.actAt = now + WIND_NOVA;
                level.playSound(null, m.blockPosition(), SoundEvents.WITHER_AMBIENT, SoundSource.HOSTILE, 2F, 0.45F);
            }
            case "volley" -> {
                Telegraphs.volley(level, m, target, 4 + s.phase * 2, 6F);
                s.actAt = now + Telegraphs.VOLLEY_WARN + 8;
            }
            case "blink" -> {
                Vec3 dir = m.position().subtract(target.position()).multiply(1, 0, 1);
                dir = dir.lengthSqr() < 1e-3 ? new Vec3(1, 0, 0) : dir.normalize();
                // it comes out of the ground behind you, never in front
                Vec3 look = target.getLookAngle().multiply(1, 0, 1);
                Vec3 behind = look.lengthSqr() < 1e-3 ? dir.scale(3) : look.normalize().scale(-3.5);
                BlockPos land = com.groid.cinematics.lore.helvar.army.Land.find(level, target.getX() + behind.x, target.getZ() + behind.z, 6);
                if (land == null) { s.act = ""; s.nextAct = now + 40; return; }
                s.spots.add(Vec3.atBottomCenterOf(land));
                SoulFx.decal(level, s.spots.get(0), 2.6F, WIND_BLINK);
                s.actAt = now + WIND_BLINK;
                level.playSound(null, m.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.5F, 0.4F);
            }
            default -> s.act = "";
        }
    }

    private static void resolve(ServerLevel level, Mob m, State s, Player target, long now) {
        String act = s.act;
        s.act = "";
        int base = s.amp > 0 ? 100 : 170;
        s.nextAct = now + Math.max(50, base - s.phase * 22 + level.random.nextInt(40));
        switch (act) {
            case "grasp" -> {
                for (Vec3 at : s.spots)
                    for (Player p : level.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(at, at).inflate(2.4, 2.5, 2.4), p -> p.isAlive() && !p.isCreative() && !p.isSpectator()))
                        Grasp.grab(level, m, p, at, 80, CineConfig.ENVOY_DRAIN.get().floatValue());
            }
            case "nova" -> {
                level.playSound(null, m.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3F, 0.5F);
                level.sendParticles(ParticleTypes.SONIC_BOOM, m.getX(), m.getY() + 1.2, m.getZ(), 1, 0, 0, 0, 0);
                level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + 1, m.getZ(), 70, 4, 0.6, 4, 0.2);
                for (Player v : level.getEntitiesOfClass(Player.class, m.getBoundingBox().inflate(8.5, 3, 8.5))) {
                    if (v.distanceTo(m) > 8.5F || v.isCreative() || v.isSpectator()) continue;
                    Vec3 away = v.position().subtract(m.position()).multiply(1, 0, 1).normalize();
                    v.hurt(level.damageSources().mobAttack(m), s.amp > 0 ? 14F : 9F);
                    SoulBlows.drink(m, v, CineConfig.ENVOY_DRAIN.get().floatValue(), true);
                    v.addEffect(new MobEffectInstance(MobEffects.WITHER, 120, 1));
                    v.push(away.x * 1.5, 0.5, away.z * 1.5);
                    v.hurtMarked = true;
                }
                if (s.amp > 0 && s.phase >= 2) Telegraphs.fire(level, m, m.position(), 5, 100);
            }
            case "blink" -> {
                Vec3 to = s.spots.get(0);
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, m.getX(), m.getY() + 1, m.getZ(), 40, 0.4, 0.8, 0.4, 0.08);
                m.teleportTo(to.x, to.y, to.z);
                m.getNavigation().stop();
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, to.x, to.y + 0.2, to.z, 60, 0.9, 0.2, 0.9, 0.2);
                level.playSound(null, m.blockPosition(), SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 2F, 0.7F);
                s.nextAct = now + 14;                                              // and straight into a working
            }
            default -> {}
        }
    }

    // ------------------------------------------------------------------ the envoy

    private static void bar(ServerLevel level, Mob m, State s) {
        if (s.bar == null) {
            s.bar = new ServerBossEvent(Component.literal("Envoy of Helvar").withStyle(net.minecraft.ChatFormatting.AQUA), BossEvent.BossBarColor.BLUE,
                    BossEvent.BossBarOverlay.NOTCHED_12);
            s.bar.setDarkenScreen(false);
        }
        s.bar.setProgress(Math.max(0F, m.getHealth() / m.getMaxHealth()));
        s.bar.setName(Component.literal(s.ward ? "Envoy of Helvar - warded: cut down its echoes" : "Envoy of Helvar").withStyle(s.ward ? net.minecraft.ChatFormatting.GOLD : net.minecraft.ChatFormatting.AQUA));
        for (ServerPlayer p : level.players()) {
            boolean near = p.distanceToSqr(m) < 72 * 72 && !p.isSpectator();
            if (near) s.bar.addPlayer(p);
            else s.bar.removePlayer(p);
        }
    }

    /** At 75, 50 and 25% of its life: it roars, the earth throws you off, echoes are raised, and a ward goes up until they are cut down. */
    private static void reckoning(ServerLevel level, Mob m, State s, Player target, long now) {
        if (s.phase >= RECKONING.length || m.getHealth() / m.getMaxHealth() > RECKONING[s.phase] || s.ward) return;
        s.phase++;
        m.getPersistentData().putInt("GroidPhase", s.phase);
        s.act = "";
        s.ward = true;
        s.wardAt = now;
        m.getNavigation().stop();
        level.playSound(null, m.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 3F, 0.45F);
        level.playSound(null, m.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.6F, 1.3F);
        level.sendParticles(ParticleTypes.SONIC_BOOM, m.getX(), m.getY() + 1.2, m.getZ(), 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, m.getX(), m.getY() + 0.2, m.getZ(), 80, 2.5, 0.2, 2.5, 0.3);
        for (Player v : level.getEntitiesOfClass(Player.class, m.getBoundingBox().inflate(7, 3, 7))) {
            Vec3 away = v.position().subtract(m.position()).multiply(1, 0, 1).normalize();
            v.push(away.x * 1.4, 0.45, away.z * 1.4);
            v.hurtMarked = true;
        }
        int n = 2 + s.phase;
        for (int i = 0; i < n; i++) {
            double a = i * Math.PI * 2 / n + level.random.nextDouble() * 0.5;
            BlockPos at = com.groid.cinematics.lore.helvar.army.Land.find(level, m.getX() + Math.cos(a) * 5, m.getZ() + Math.sin(a) * 5, 6);
            if (at != null) Bearers.raiseEcho(level, m, target, i + s.phase, at, 20 * 60);
        }
        if (Bearers.echoes(m) == 0) s.ward = false;                                // nothing could be raised: no ward
        if (s.phase == 3) {                                                        // the last reckoning: it will not be out-walked
            var sp = m.getAttribute(Attributes.MOVEMENT_SPEED);
            if (sp != null && sp.getModifier(RAGE) == null) sp.addPermanentModifier(new AttributeModifier(RAGE, "helvar_rage", 0.25, AttributeModifier.Operation.MULTIPLY_BASE));
        }
    }

    private static void breakWard(ServerLevel level, Mob m, State s, long now) {
        s.ward = false;
        s.openUntil = now + OPEN;
        s.nextAct = now + OPEN + 30;
        level.playSound(null, m.blockPosition(), SoundEvents.WITHER_BREAK_BLOCK, SoundSource.HOSTILE, 2.5F, 0.7F);
        level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + 1, m.getZ(), 50, 0.5, 0.9, 0.5, 0.12);
        m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, OPEN, 2, true, false));         // staggered: this is the time to strike
    }
}
