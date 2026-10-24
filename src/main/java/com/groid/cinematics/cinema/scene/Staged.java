package com.groid.cinematics.cinema.scene;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

/**
 * Real mobs cast in a scene: spawned for it, fought for the camera, removed after. Each carries its role as its (hidden) name,
 * {@code op:<role>}, so the clients that film it can find it, and its part in the fight as a tag:
 * <ul>
 * <li>{@link #HERO}: takes no harm (the Paladin cutting through a host must not fall to it);</li>
 * <li>{@link #FOE}: falls to the first staged blow that lands, the way it falls (its own death, knocked back); nothing else harms it;</li>
 * <li>{@link #PROP}: takes no harm and does nothing (a guard standing still, a stand-in the foes swing at).</li>
 * </ul>
 * A staged mob only ever targets other staged mobs (never a player watching), drops nothing and gives no experience. The boss directors leave
 * a staged boss alone ({@link #is}).
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID)
public final class Staged {
    public static final String TAG = "GroidStaged", ROLE = "GroidStagedRole";
    public static final String HERO = "hero", FOE = "foe", PROP = "prop";
    public static final String NAME = "op:";

    private Staged() {}

    public static boolean is(Entity e) {
        return e.getPersistentData().getBoolean(TAG);
    }

    public static String role(Entity e) {
        return e.getPersistentData().getString(ROLE);
    }

    /**
     * A mob of {@code type} at {@code at} facing {@code yaw}, cast as {@code name} ({@code op:<name>}) in the part {@code role}; equipped as a
     * natural spawn would be; never despawning. Null if the type does not exist (its mod is missing).
     */
    @Nullable
    public static Mob spawn(ServerLevel level, String type, String name, String role, Vec3 at, float yaw) {
        EntityType<?> t = ForgeRegistries.ENTITY_TYPES.getValue(new net.minecraft.resources.ResourceLocation(type));
        if (t == null || !ForgeRegistries.ENTITY_TYPES.containsKey(new net.minecraft.resources.ResourceLocation(type))) return null;
        Entity e = t.create(level);
        if (!(e instanceof Mob m)) {
            if (e != null) e.discard();
            return null;
        }
        m.getPersistentData().putBoolean(TAG, true);
        m.getPersistentData().putString(ROLE, role);
        m.moveTo(at.x, at.y, at.z, yaw, 0);
        m.yBodyRot = yaw;
        m.yHeadRot = yaw;
        try {
            m.finalizeSpawn(level, new DifficultyInstance(level.getDifficulty(), level.getDayTime(), 0, 0), MobSpawnType.COMMAND, null, null);
        } catch (Throwable ignored) {
            // a mob whose own spawn setup fails outside its structure: it stands as made
        }
        m.moveTo(at.x, at.y, at.z, yaw, 0);
        m.setCustomName(Component.literal(NAME + name));
        m.setCustomNameVisible(false);
        m.setPersistenceRequired();
        if (PROP.equals(role)) {
            m.setNoAi(true);
            m.setInvulnerable(true);
            m.setSilent(true);
        }
        level.addFreshEntity(m);
        return m;
    }

    /** Harm by the rules of the part: heroes and props take none, a foe falls to the first blow from anyone staged. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onHurt(LivingHurtEvent event) {
        LivingEntity v = event.getEntity();
        if (!is(v)) return;
        String role = role(v);
        if (HERO.equals(role) || PROP.equals(role)) {
            event.setCanceled(true);
            return;
        }
        // only a staged blow fells a foe: a fall, fire, lava or the sun never ends it before its part
        var by = event.getSource().getEntity();
        if (FOE.equals(role) && (by == null || !is(by))) event.setCanceled(true);
    }

    /** A staged blow on a foe is its death, after every cap the mods put on a blow (Helvar's host takes only a share of its life per hit). */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onFell(LivingHurtEvent event) {
        LivingEntity v = event.getEntity();
        if (!is(v) || !FOE.equals(role(v)) || event.isCanceled()) return;
        event.setAmount(Math.max(event.getAmount(), v.getHealth() + v.getAbsorptionAmount() + 1));
    }

    /** A staged mob turns only on the staged: the players watching are never its target. */
    @SubscribeEvent
    public static void onTarget(LivingChangeTargetEvent event) {
        if (!is(event.getEntity())) return;
        LivingEntity t = event.getNewTarget();
        if (t != null && !is(t)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        if (is(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onXp(LivingExperienceDropEvent event) {
        if (is(event.getEntity())) event.setCanceled(true);
    }
}
