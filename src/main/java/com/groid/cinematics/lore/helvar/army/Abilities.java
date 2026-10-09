package com.groid.cinematics.lore.helvar.army;

import com.groid.cinematics.lore.helvar.Bearers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * What Helvar's own do, beyond what their bodies do:
 * <ul>
 * <li><b>The Cavalier</b> rides at you faster than you run; when it is close it raises its sword (a cold arc of fire shows where) and, a breath later,
 * cuts that arc: deadly if you are in it, nothing if you are not.</li>
 * <li><b>The Withered Beast</b> raises both arms and slams them down: a ring marks how far, then everything in it is thrown back and withered.</li>
 * <li><b>The Soul Clerk</b> draws a thread out of you (you can see it coming), enters it in his ledger, and what it took feeds the host.</li>
 * </ul>
 */
public final class Abilities {
    private static final Set<Mob> CAVS = Collections.newSetFromMap(new WeakHashMap<>()), BEASTS = Collections.newSetFromMap(new WeakHashMap<>()),
            CLERKS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final int SLASH_WIND = 16, ROAR_WIND = 24, STEAL_WIND = 30;

    private Abilities() {}

    @SubscribeEvent
    public static void joined(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide() || !(e.getEntity() instanceof Mob m)) return;
        CompoundTag d = m.getPersistentData();
        // a host that is no more (the server restarted, its player left) leaves nothing behind: units are only kept by a live host or a camp
        if (!d.getString(Units.HOST).isEmpty() && d.getString("GroidCamp").isEmpty() && !d.getBoolean("GroidStandard") && !HostDirector.isHost(d.getString(Units.HOST))) {
            e.setCanceled(true);
            return;
        }
        switch (m.getPersistentData().getString(Units.KIND)) {
            case "cav" -> CAVS.add(m);
            case "beast" -> BEASTS.add(m);
            case "clerk" -> CLERKS.add(m);
            default -> {}
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        for (Mob m : new ArrayList<>(CAVS)) {
            if (m.isRemoved() || !m.isAlive()) { CAVS.remove(m); continue; }
            if (m.level() instanceof ServerLevel l) cavalry(l, m);
        }
        for (Mob m : new ArrayList<>(BEASTS)) {
            if (m.isRemoved() || !m.isAlive()) { BEASTS.remove(m); continue; }
            if (m.level() instanceof ServerLevel l) beast(l, m);
        }
        for (Mob m : new ArrayList<>(CLERKS)) {
            if (m.isRemoved() || !m.isAlive()) { CLERKS.remove(m); continue; }
            if (m.level() instanceof ServerLevel l) clerk(l, m);
        }
    }

    // ------------------------------------------------------------------ the Cavalier

    private static float yawTo(Vec3 from, Vec3 to) {
        return (float) Math.toDegrees(Math.atan2(-(to.x - from.x), to.z - from.z));
    }

    private static Vec3 forward(float yawDeg) {
        return new Vec3(-Math.sin(Math.toRadians(yawDeg)), 0, Math.cos(Math.toRadians(yawDeg)));
    }

    /** The arc's edge, {@code progress} of the way from one side to the other: cold fire. */
    private static void arc(ServerLevel level, Vec3 o, float yaw, double r, double spreadDeg, float progress, boolean full) {
        int n = (int) (22 * progress);
        for (int i = 0; i <= n; i++) {
            double a = Math.toRadians(yaw + (-spreadDeg + 2 * spreadDeg * (i / 22.0)));
            Vec3 p = o.add(-Math.sin(a) * r, 0.35, Math.cos(a) * r);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 1, 0, 0.02, 0, 0);
            if (full) level.sendParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y + 0.4, p.z, 1, 0, 0, 0, 0);
        }
    }

    /** Its windup, played on the body that has one (the Steed rears, the Beast raises its arms, the Clerk reaches). */
    private static void act(Mob m, String move) {
        if (m instanceof HostEntities.Acts a) a.act(move);
    }

    private static void cavalry(ServerLevel level, Mob horse) {
        Player p = level.getNearestPlayer(horse, 80);
        if (p == null) return;
        long now = level.getGameTime();
        CompoundTag t = horse.getPersistentData();
        Mob rider = horse.getFirstPassenger() instanceof Mob m ? m : null;
        double d = horse.distanceTo(p);
        long slashAt = t.getLong("SlashAt");
        if (slashAt == 0 && now % 8 == horse.getId() % 8) horse.getNavigation().moveTo(p, d > 14 ? 1.6 : 1.3);   // faster than you run
        if (slashAt == 0) horse.getLookControl().setLookAt(p);
        // the horse's own kick
        if (d < 2.6 && now >= t.getLong("NextKick")) {
            p.hurt(level.damageSources().mobAttack(horse), 9);
            t.putLong("NextKick", now + 30);
        }
        if (slashAt == 0 && d < 7.5 && now >= t.getLong("NextSlash") && horse.hasLineOfSight(p)) {
            t.putLong("SlashAt", now + SLASH_WIND);
            t.putFloat("SlashYaw", yawTo(horse.position(), p.position()));
            if (rider != null) rider.swing(InteractionHand.MAIN_HAND);
            act(horse, "rear");
            level.playSound(null, horse.blockPosition(), SoundEvents.SKELETON_HORSE_AMBIENT, SoundSource.HOSTILE, 2.5F, 0.5F);
            level.playSound(null, horse.blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.HOSTILE, 1.2F, 0.6F);
            horse.getNavigation().stop();
            return;
        }
        if (slashAt == 0) return;
        float yaw = t.getFloat("SlashYaw"), prog = 1F - (slashAt - now) / (float) SLASH_WIND;
        horse.setYRot(yaw);
        horse.yBodyRot = yaw;
        Vec3 o = horse.position();
        arc(level, o, yaw, 4.6, 80, Math.min(1F, prog * 1.4F), false);
        if (now < slashAt) return;
        // the cut: everything in the arc takes it
        arc(level, o, yaw, 3.2, 80, 1F, true);
        arc(level, o, yaw, 5.0, 80, 1F, true);
        level.playSound(null, horse.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 3F, 0.45F);
        level.playSound(null, horse.blockPosition(), SoundEvents.WITHER_BREAK_BLOCK, SoundSource.HOSTILE, 1.5F, 1.4F);
        Vec3 f = forward(yaw);
        for (Player v : level.getEntitiesOfClass(Player.class, new AABB(o, o).inflate(5.6, 2.5, 5.6))) {
            Vec3 to = v.position().subtract(o).multiply(1, 0, 1);
            if (to.length() > 5.6 || (to.length() > 0.5 && Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, to.normalize().dot(f))))) > 80)) continue;
            v.hurt(level.damageSources().mobAttack(rider != null ? rider : horse), 26);
            v.addEffect(new MobEffectInstance(MobEffects.WITHER, 120, 1));
            v.push(f.x * 1.1, 0.3, f.z * 1.1);
            v.hurtMarked = true;
        }
        t.remove("SlashAt");
        t.putLong("NextSlash", now + 20 * 6 + level.random.nextInt(40));
    }

    // ------------------------------------------------------------------ the Withered Beast

    private static void beast(ServerLevel level, Mob b) {
        Player p = level.getNearestPlayer(b, 40);
        if (p == null) return;
        long now = level.getGameTime();
        CompoundTag t = b.getPersistentData();
        long at = t.getLong("RoarAt");
        double d = b.distanceTo(p);
        if (at == 0 && d < 13 && now >= t.getLong("NextRoar") && b.hasLineOfSight(p)) {
            t.putLong("RoarAt", now + ROAR_WIND);
            act(b, "slam");
            level.playSound(null, b.blockPosition(), SoundEvents.WITHER_AMBIENT, SoundSource.HOSTILE, 3F, 0.45F);
            return;
        }
        if (at == 0) return;
        float prog = 1F - (at - now) / (float) ROAR_WIND;
        double r = 9 * prog;
        for (int i = 0; i < 32; i++) {            // the ring marks how far it will reach
            double a = i * Math.PI * 2 / 32;
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, b.getX() + Math.cos(a) * r, b.getY() + 0.2, b.getZ() + Math.sin(a) * r, 1, 0, 0.02, 0, 0);
        }
        if (now < at) return;
        level.playSound(null, b.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 3F, 0.5F);
        level.playSound(null, b.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3F, 0.5F);
        level.sendParticles(ParticleTypes.SONIC_BOOM, b.getX(), b.getY() + 1.2, b.getZ(), 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.SOUL, b.getX(), b.getY() + 1, b.getZ(), 80, 4.5, 0.6, 4.5, 0.2);
        for (Player v : level.getEntitiesOfClass(Player.class, b.getBoundingBox().inflate(9, 3, 9))) {
            if (v.distanceTo(b) > 9.5) continue;
            Vec3 away = v.position().subtract(b.position()).multiply(1, 0, 1).normalize();
            v.hurt(level.damageSources().mobAttack(b), 15);
            v.addEffect(new MobEffectInstance(MobEffects.WITHER, 140, 1));
            v.push(away.x * 1.6, 0.5, away.z * 1.6);
            v.hurtMarked = true;
        }
        t.remove("RoarAt");
        t.putLong("NextRoar", now + 20 * 11 + level.random.nextInt(60));
    }

    // ------------------------------------------------------------------ the Soul Clerk

    private static void clerk(ServerLevel level, Mob c) {
        long now = level.getGameTime();
        CompoundTag t = c.getPersistentData();
        long at = t.getLong("StealAt");
        Player locked = at == 0 ? null : level.getPlayerByUUID(t.getUUID("StealWho"));
        if (at == 0) {
            Player p = level.getNearestPlayer(c, 26);
            if (p != null && now >= t.getLong("NextSteal") && c.hasLineOfSight(p)) {
                t.putLong("StealAt", now + STEAL_WIND);
                t.putUUID("StealWho", p.getUUID());
                act(c, "steal");
                level.playSound(null, c.blockPosition(), SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.HOSTILE, 1.4F, 0.6F);
            }
            return;
        }
        if (locked == null || !locked.isAlive() || locked.distanceTo(c) > 34) {
            t.remove("StealAt");
            t.putLong("NextSteal", now + 60);
            return;
        }
        // the thread: from them to the clerk, a little more of it each tick
        float prog = 1F - (at - now) / (float) STEAL_WIND;
        Vec3 a = locked.position().add(0, locked.getBbHeight() * 0.6, 0), b = c.position().add(0, c.getBbHeight() * 0.7, 0);
        for (int i = 0; i < 14; i++) {
            double k = (i / 14.0) * prog;
            Vec3 pt = a.lerp(b, k).add(0, Math.sin(k * Math.PI) * 0.8, 0);
            level.sendParticles(ParticleTypes.SCULK_SOUL, pt.x, pt.y, pt.z, 1, 0.05, 0.05, 0.05, 0);
        }
        if (now < at) return;
        float take = Math.max(7F, locked.getMaxHealth() * 0.18F);
        locked.hurt(level.damageSources().magic(), take);
        level.playSound(null, c.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2F, 0.5F);
        level.sendParticles(ParticleTypes.SOUL, locked.getX(), locked.getY() + 1, locked.getZ(), 20, 0.3, 0.6, 0.3, 0.1);
        // entered: the clerk and its host take the soul in
        int stacks = t.getInt("Souls") + 1;
        t.putInt("Souls", stacks);
        c.heal(c.getMaxHealth() * 0.06F);
        String host = t.getString(Units.HOST);
        for (Mob m : level.getEntitiesOfClass(Mob.class, c.getBoundingBox().inflate(18), m -> host.equals(m.getPersistentData().getString(Units.HOST)) && m.isAlive())) {
            m.heal(m.getMaxHealth() * 0.08F);
            m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, Math.min(2, stacks / 2), true, false));
        }
        t.remove("StealAt");
        t.putLong("NextSteal", now + 20 * 11);
    }

    // ------------------------------------------------------------------ their deaths

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof Mob m) || !(m.level() instanceof ServerLevel level)) return;
        CompoundTag t = m.getPersistentData();
        String kind = t.getString(Units.KIND), host = t.getString(Units.HOST);
        if (kind.isEmpty()) return;
        switch (kind) {
            case "beast", "clerk", "cav" -> Bearers.ledger(level, m, true);
            case "standard" -> {
                ServerPlayer by = e.getSource().getEntity() instanceof ServerPlayer sp ? sp : null;
                if (t.getBoolean("GroidStandard")) Camps.standardDied(level, m, by);
                else if (!host.isEmpty()) HostDirector.broke(level, java.util.UUID.fromString(host));
            }
            default -> {}
        }
        // the clerks near it enter another soul
        for (Mob c : CLERKS) {
            if (c != m && c.isAlive() && c.level() == level && c.distanceToSqr(m) < 32 * 32) {
                c.getPersistentData().putInt("Souls", c.getPersistentData().getInt("Souls") + 1);
                level.sendParticles(ParticleTypes.SCULK_SOUL, m.getX(), m.getY() + 1, m.getZ(), 8, 0.3, 0.5, 0.3, 0.05);
            }
        }
    }

    /** The Standard-Bearer's death pays: scrolls, focuses and experience, to whoever struck him. */
    @SubscribeEvent
    public static void standardDrops(LivingDropsEvent e) {
        var m = e.getEntity();
        if (!"standard".equals(m.getPersistentData().getString(Units.KIND)) || !(m.level() instanceof ServerLevel level) || !(e.getSource().getEntity() instanceof ServerPlayer)) return;
        for (var s : com.groid.cinematics.lore.helvar.RogueSummon.bounty(level.random, 2, 3, 0.7F)) e.getDrops().add(new ItemEntity(level, m.getX(), m.getY() + 0.5, m.getZ(), s));
        net.minecraft.world.entity.ExperienceOrb.award(level, m.position(), 700);
    }
}
