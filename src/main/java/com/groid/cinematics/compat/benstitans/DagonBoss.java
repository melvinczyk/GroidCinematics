package com.groid.cinematics.compat.benstitans;

import com.groid.cinematics.CineConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Dagonzilla (Ben's Titans) as the Mythic Titan, the Drowned Father: Evolved Dagonzilla is its second form. Ben's Titans is not a
 * compile dependency; the entities are found by registry name and driven through the plain {@link LivingEntity} API. Here it is
 * made huge ({@link CineConfig#DAGONZILLA_SCALE}, collision on the server, drawing in {@code client.DagonRender}), given a mythic
 * health pool and a boss bar. See docs/proposals/DAGONZILLA.md.
 */
public final class DagonBoss {
    public static final ResourceLocation DAGON = new ResourceLocation("benstitans", "dagonzilla");
    public static final ResourceLocation EVOLVED = new ResourceLocation("benstitans", "dagonzillaevolved");
    private static final float HEALTH = 6000F, PHASE_TWO = 0.5F;
    private static final String BOSS = "GroidDagonBoss";
    static final Set<LivingEntity> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<LivingEntity, ServerBossEvent> BARS = new WeakHashMap<>();

    private DagonBoss() {}

    /** Both sides. */
    public static boolean isDagon(Entity e) {
        // asked of every living thing every tick (the titan rules): the types looked up once
        if (dagonType == null) {
            // (an unknown name would come back as the registry's default, a pig)
            dagonType = ForgeRegistries.ENTITY_TYPES.containsKey(DAGON) ? ForgeRegistries.ENTITY_TYPES.getValue(DAGON) : net.minecraft.world.entity.EntityType.MARKER;
            evolvedType = ForgeRegistries.ENTITY_TYPES.containsKey(EVOLVED) ? ForgeRegistries.ENTITY_TYPES.getValue(EVOLVED) : net.minecraft.world.entity.EntityType.MARKER;
        }
        return e.getType() == dagonType || e.getType() == evolvedType;
    }

    private static net.minecraft.world.entity.EntityType<?> dagonType, evolvedType;

    public static boolean isEvolved(Entity e) {
        return EVOLVED.equals(ForgeRegistries.ENTITY_TYPES.getKey(e.getType()));
    }

    public static float scale() {
        try {
            return CineConfig.DAGONZILLA_SCALE.get().floatValue();
        } catch (IllegalStateException e) {
            return 3.5F;
        }
    }

    /** Its titan rules ({@link com.groid.cinematics.core.titan.Titans}): leg hitboxes, its hide, toppling; its footfalls. */
    static void registerTitan() {
        com.groid.cinematics.core.titan.Titans.register(new com.groid.cinematics.core.titan.Titans.Profile(DagonBoss::isDagonBody, () -> scale(), -0.37F, 24,
                e -> isEvolved(e) ? 70 : 55, new ResourceLocation("benstitans", "dagonzilla_stomp"), new ResourceLocation("benstitans", "titan_hurt"),
                new ResourceLocation("benstitans", "dagonzilla_roar"), DagonBoss::charging, e -> true, DagonBoss::cutBreath));
    }

    /** Dagonzilla itself, not one of its tail parts (they share its type). */
    private static boolean isDagonBody(Entity e) {
        return e instanceof LivingEntity && isDagon(e);
    }

    private static boolean charging(LivingEntity e) {
        if (e instanceof net.mcreator.benstitans.DagonzillaEntity d) return d.isFiring() || d.getAnimation() == net.mcreator.benstitans.DagonzillaEntity.ANIMATION_PREPARE_BREATH;
        if (e instanceof net.mcreator.benstitans.DagonzillaEvolvedEntity d) return d.isFiring() || d.getAnimation() == net.mcreator.benstitans.DagonzillaEvolvedEntity.ANIMATION_PREPARE_BREATH;
        return false;
    }

    /** Its breath cut off as it falls. */
    private static void cutBreath(LivingEntity e) {
        if (e instanceof net.mcreator.benstitans.DagonzillaEntity d) d.setFiring(false);
        if (e instanceof net.mcreator.benstitans.DagonzillaEvolvedEntity d) d.setFiring(false);
    }

    @SubscribeEvent
    public static void onSize(EntityEvent.Size event) {
        if (isDagon(event.getEntity())) event.setNewSize(event.getNewSize().scale(scale()), true);
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!isDagon(event.getEntity()) || !(event.getEntity() instanceof LivingEntity m)) return;
        m.refreshDimensions();
        if (!(event.getLevel() instanceof ServerLevel)) return;
        TRACKED.add(m);
        if (m.getPersistentData().getBoolean(BOSS)) return;
        m.getPersistentData().putBoolean(BOSS, true);
        AttributeInstance hp = m.getAttribute(Attributes.MAX_HEALTH);
        if (hp != null && hp.getBaseValue() < HEALTH) hp.setBaseValue(HEALTH);
        m.setHealth(m.getMaxHealth());
        if (m instanceof net.minecraft.world.entity.Mob mob) mob.setPersistenceRequired();
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        dropBar(event.getEntity());
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || TRACKED.isEmpty() || level.getGameTime() % 10 != 0) return;
        for (LivingEntity m : new ArrayList<>(TRACKED)) {
            if (m.level() != level) continue;
            if (m.isRemoved() || !m.isAlive()) {
                TRACKED.remove(m);
                dropBar(m);
                continue;
            }
            bar(level, m);
            if (!isEvolved(m) && m instanceof net.minecraft.world.entity.Mob mob && m.getHealth() <= m.getMaxHealth() * PHASE_TWO) evolve(level, mob);
        }
    }

    /** Phase two: at half health Dagonzilla gives way to Evolved Dagonzilla where it stands, at the same fraction of the new body's health. */
    private static void evolve(ServerLevel level, net.minecraft.world.entity.Mob old) {
        net.minecraft.world.entity.EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(EVOLVED);
        if (type == null || !(type.create(level) instanceof net.minecraft.world.entity.Mob next)) return;
        TRACKED.remove(old);
        next.getPersistentData().putBoolean(BOSS, true);                    // so onJoin leaves its health alone
        next.moveTo(old.getX(), old.getY(), old.getZ(), old.getYRot(), old.getXRot());
        AttributeInstance hp = next.getAttribute(Attributes.MAX_HEALTH);
        if (hp != null && hp.getBaseValue() < HEALTH) hp.setBaseValue(HEALTH);
        next.setHealth(next.getMaxHealth() * PHASE_TWO);
        next.setPersistenceRequired();
        next.setTarget(old.getTarget());
        level.addFreshEntity(next);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION_EMITTER, old.getX(), old.getY() + old.getBbHeight() * 0.5, old.getZ(), 3, old.getBbWidth() * 0.3, old.getBbHeight() * 0.2, old.getBbWidth() * 0.3, 0);
        level.playSound(null, old.blockPosition(), net.minecraft.sounds.SoundEvents.ENDER_DRAGON_GROWL, net.minecraft.sounds.SoundSource.HOSTILE, 12F, 0.5F);
        dropBar(old);
        old.discard();
        DagonAttacks.awaken(level, next);
    }

    private static void bar(ServerLevel level, LivingEntity m) {
        ServerBossEvent bar = BARS.computeIfAbsent(m, k -> {
            ServerBossEvent b = new ServerBossEvent(Component.literal(""), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_20);
            b.setDarkenScreen(true);
            return b;
        });
        bar.setName(Component.translatable(isEvolved(m) ? "cine.groidcinematics.dagon.bar.evolved" : "cine.groidcinematics.dagon.bar").withStyle(ChatFormatting.AQUA));
        bar.setColor(isEvolved(m) ? BossEvent.BossBarColor.PURPLE : BossEvent.BossBarColor.BLUE);
        bar.setProgress(Mth.clamp(m.getHealth() / m.getMaxHealth(), 0F, 1F));
        for (ServerPlayer p : new ArrayList<>(bar.getPlayers()))
            if (p.level() != level || p.distanceToSqr(m) > 400 * 400) bar.removePlayer(p);
        for (ServerPlayer p : level.players())
            if (p.distanceToSqr(m) <= 300 * 300) bar.addPlayer(p);
    }

    private static void dropBar(LivingEntity m) {
        ServerBossEvent bar = BARS.remove(m);
        if (bar != null) bar.removeAllPlayers();
    }
}
