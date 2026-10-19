package com.groid.cinematics.helvar.army;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.helvar.Bearers;
import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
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
 * What Helvar's own do beyond what their bodies do (the bodies of helvar.host carry their own moves):
 * <ul>
 * <li><b>The Withered Beast</b> raises both arms and slams them down: a ring marks how far, then everything in it is thrown back and withered.</li>
 * <li><b>Every one of his that falls</b> is written back into his ledger (KeptFx): the host, its camps, its banners, the echoes it raises.</li>
 * <li><b>The Standard</b> falling breaks a host on the march, or releases a camp (and pays its prize).</li>
 * <li><b>Villagers his host cuts down</b> stand up again as Soul Zombies and march with it.</li>
 * </ul>
 */
public final class Abilities {
    private static final Set<Mob> BEASTS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final int ROAR_WIND = 24;

    private Abilities() {}

    @SubscribeEvent
    public static void joined(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide() || !(e.getEntity() instanceof Mob m)) return;
        CompoundTag d = m.getPersistentData();
        if (d.contains("GroidCaptive")) {                  // 0.21.0 kept villagers in its camps: they are let go
            m.setNoAi(false);
            m.setInvulnerable(false);
            m.setGlowingTag(false);
            m.setCustomName(null);
            d.remove("GroidCaptive");
            d.remove("GroidTitheAt");
        }
        // a host that is no more (the server restarted, its player left) leaves nothing behind: units are only kept by a live host or a camp
        if (!d.getString(Units.HOST).isEmpty() && d.getString("GroidCamp").isEmpty() && !d.getBoolean("GroidStandard") && !HostDirector.isHost(m.getServer(), d.getString(Units.HOST))) {
            e.setCanceled(true);
            return;
        }
        if ("beast".equals(d.getString(Units.KIND))) BEASTS.add(m);
        Drums.join(m);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        for (Mob m : new ArrayList<>(BEASTS)) {
            if (m.isRemoved() || !m.isAlive()) { BEASTS.remove(m); continue; }
            if (m.level() instanceof ServerLevel l) beast(l, m);
        }
    }

    /** Its windup, played on the body that has one (the Beast raises its arms). */
    private static void act(Mob m, String move) {
        if (m instanceof HostEntities.Acts a) a.act(move);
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
            SoulFx.decal(level, b.position(), 9F, ROAR_WIND);
            level.playSound(null, b.blockPosition(), SoundEvents.WITHER_AMBIENT, SoundSource.HOSTILE, 3F, 0.45F);
            return;
        }
        if (at == 0) return;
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

    // ------------------------------------------------------------------ their deaths

    /** Not his host, but the Nether's undead are his all the same: what killing one warms a player toward a Soul Rider (config {@code heatKindred}). */
    private static int kindred(String id) {
        for (String s : CineConfig.HEAT_KINDRED.get()) {
            int i = s.lastIndexOf('=');
            if (i > 0 && s.substring(0, i).trim().equals(id)) {
                try { return Integer.parseInt(s.substring(i + 1).trim()); } catch (NumberFormatException ignored) { return 0; }
            }
        }
        return 0;
    }

    /** Is this one of Helvar's: his host, his camps, a body of his own, an echo raised from a scroll? */
    public static boolean helvars(LivingEntity e) {
        CompoundTag t = e.getPersistentData();
        if (e instanceof com.groid.cinematics.wisp.Wisp) return false;            // ours, but on the player's side
        if (com.groid.cinematics.openhand.mob.OccultMob.isHand(e)) return false;        // the Open Hand's (Azazel's cult): not his kept, never entered in his ledger
        if (t.hasUUID(com.groid.cinematics.gear.armor.power.Powers.OWN)) return false;            // raised from a player's own ledger (Helvar's armor)
        return e instanceof HostEntities.Acts || e instanceof SoulZombie || !t.getString(Units.HOST).isEmpty() || !t.getString("GroidCamp").isEmpty()
                || t.getBoolean(Bearers.KEPT) || e.getType().getDescriptionId().startsWith("entity.groidcinematics.");
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        LivingEntity dead = e.getEntity();
        if (!(dead.level() instanceof ServerLevel level)) return;
        // a villager cut down by his host does not stay dead: it stands up a Soul Zombie, and marches with them
        if (dead instanceof AbstractVillager v && e.getSource().getEntity() instanceof Mob killer && helvars(killer)) raiseVictim(level, v, killer);
        if (dead instanceof Mob k && e.getSource().getEntity() instanceof ServerPlayer hunter && !helvars(k)) {
            int warm = kindred(String.valueOf(net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(k.getType())));          // the Nether's own dead are his too
            if (warm > 0) SoulRiders.heat(hunter, warm);
        }
        if (!(dead instanceof Mob m) || !helvars(m) || m instanceof HostEntities.Ephemeral) return;
        CompoundTag t = m.getPersistentData();
        // his ledger takes the soul back, and only of the undead (Paimon, the Hand and anything living is never entered) (bearers and rogues write their own: Bearers, RogueSummon)
        if (m.getMobType() == net.minecraft.world.entity.MobType.UNDEAD && !t.getBoolean(Bearers.TAG) && !t.getBoolean(com.groid.cinematics.helvar.RogueSummon.TAG)) Bearers.ledger(level, m, CineNetwork.LedgerWrite.KEPT);
        if (e.getSource().getEntity() instanceof ServerPlayer hunter && !(m instanceof HostEntities.Ephemeral)) SoulRiders.heat(hunter, "standard".equals(t.getString(Units.KIND)) ? CineConfig.HEAT_STANDARD.get() : CineConfig.HEAT_KILL.get());
        if ("standard".equals(t.getString(Units.KIND))) {
            ServerPlayer by = e.getSource().getEntity() instanceof ServerPlayer sp ? sp : null;
            if (t.getBoolean("GroidStandard")) t.putInt("GroidStrength", Math.max(1, Camps.standardDied(level, m, by)));
            else if (!t.getString(Units.HOST).isEmpty()) HostDirector.broke(level, java.util.UUID.fromString(t.getString(Units.HOST)));
        }
    }

    private static void raiseVictim(ServerLevel level, AbstractVillager v, Mob killer) {
        String host = killer.getPersistentData().getString(Units.HOST);
        java.util.UUID id = host.isEmpty() ? killer.getUUID() : java.util.UUID.fromString(host);
        Mob z = Units.unit(level, "zombie", v.blockPosition(), id);
        if (z == null) return;
        String camp = killer.getPersistentData().getString("GroidCamp");
        if (!camp.isEmpty()) z.getPersistentData().putString("GroidCamp", camp);
        z.moveTo(v.getX(), v.getY(), v.getZ(), v.getYRot(), 0);
        level.addFreshEntity(z);
        if (!host.isEmpty()) HostDirector.enlist(level.getServer(), host, z);
        level.sendParticles(ParticleTypes.SOUL, v.getX(), v.getY() + 1, v.getZ(), 20, 0.3, 0.6, 0.3, 0.06);
        level.playSound(null, v.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CONVERTED, SoundSource.HOSTILE, 1.2F, 0.6F);
    }

    /** The Standard's death pays: scrolls, focuses and experience, to whoever struck him; a camp that grew pays more. */
    @SubscribeEvent
    public static void standardDrops(LivingDropsEvent e) {
        var m = e.getEntity();
        if (!"standard".equals(m.getPersistentData().getString(Units.KIND)) || !(m.level() instanceof ServerLevel level) || !(e.getSource().getEntity() instanceof ServerPlayer)) return;
        int s = Math.max(1, m.getPersistentData().getInt("GroidStrength"));
        for (var it : com.groid.cinematics.helvar.RogueSummon.bounty(level.random, 1 + s, 2 + s, Math.min(1F, 0.5F + 0.15F * s)))
            e.getDrops().add(new ItemEntity(level, m.getX(), m.getY() + 0.5, m.getZ(), it));
        net.minecraft.world.entity.ExperienceOrb.award(level, m.position(), 500 + 250 * s);
    }
}
