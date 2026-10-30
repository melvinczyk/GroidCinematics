package com.groid.cinematics.compat.alexscaves.tremorzilla;

import com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity;
import com.groid.cinematics.CineConfig;
import com.groid.cine.scene.ActiveScene;
import com.groid.cine.scene.SceneManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import org.jetbrains.annotations.Nullable;
import java.util.Iterator;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * The Tremorzilla as an apex boss. Every wild adult is made the boss (named {@value #NAME}), however it came into the world (an egg
 * grown up, a spawn egg, a command, our own rare natural spawn), and is drawn and collides
 * {@link CineConfig#TREMORZILLA_SCALE} times larger.
 * <p>
 * Three phases: green, ash at two thirds (played out in the fight, no cutscene), then <b>Ultra</b> at a third (faster, harder
 * hitting, its spines kept charged). Scenes ({@link TremorBeats}): it rises (from the sea for a natural spawn, else on land), Ultra,
 * and its death; then the Drowned Father's eyes, and 15 seconds later Alex's Caves' nuclear blast where it lay. A tamed Tremorzilla
 * (the player's mount) is left alone.
 */
public final class TremorBoss {
    public static final String NAME = "Tremorzilla";
    /** The marker name it once carried, which leaked into death messages: a boss still wearing it is renamed, not crowned again. */
    private static final String OLD_NAME = "X9v3mQzT";
    /** The Ultra look (black and violet) rides a scoreboard team: teams sync to every client. */
    public static final String ULTRA_TEAM = "groid_tz_ultra";
    /** The charred grey look (phase two), and the frozen one (staggered). */
    public static final String ASH_TEAM = "groid_tz_ash", STAGGER_TEAM = "groid_tz_stagger";
    private static final String PHASE = "GroidTzPhase";
    private static final String BOSS = "GroidTzBoss", ULTRA = "GroidTzUltra", HELD = "GroidCineHeld", PULSE_CD = "GroidTzPulseCd", PULSE = "GroidTzPulse", ASH_T = "GroidTzAshT";
    /** Its death scene is playing; it has died for real; when its core goes (game time). */
    private static final String DYING = "GroidTzDying", DIED = "GroidTzDied", NUKE_AT = "GroidTzNukeAt";
    /** Risen from the sea (the natural spawn): the sea scene instead of the land one. */
    public static final String SEA = "GroidTzSea";
    private static final UUID ULTRA_SPEED = UUID.fromString("6f1c2a52-7d0e-4c8e-9a2f-3d1b7e0c5a11");
    private static final UUID ASH_SPEED = UUID.fromString("a41f0c7e-3b9d-4e2a-8f61-5c7d2e9b0a33");
    private static final UUID ULTRA_DAMAGE = UUID.fromString("0b9d4e33-52aa-4f6e-8c07-91e2d4f6b822");
    private static final float ULTIMATE_HEALTH = 1425F;
    private static final UUID BASE_SPEED = UUID.fromString("3c5e8a10-9b47-4d21-a6f3-2e8d1c4b7f55");
    private static final UUID BASE_KB = UUID.fromString("d27a6b94-1e03-48c5-b9d8-6a4f0e3c1a77");

    private static final Set<TremorzillaEntity> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<TremorzillaEntity, ServerBossEvent> BARS = new WeakHashMap<>();
    /** A fallen boss, lying as it fell (its death animation never let finish) until the game time its core goes ({@code Long.MAX_VALUE}: not yet set). */
    private static final Map<TremorzillaEntity, Long> CORPSES = new WeakHashMap<>();

    private TremorBoss() {}

    /** Both sides: the name is synced, so the client knows a boss by it too. */
    public static boolean isBoss(Entity e) {
        return e instanceof TremorzillaEntity t && !t.isBaby() && !t.isTame() && t.hasCustomName()
            && (NAME.equals(t.getCustomName().getString()) || OLD_NAME.equals(t.getCustomName().getString()));
    }

    public static boolean isUltra(TremorzillaEntity m) {
        return m.getPersistentData().getBoolean(ULTRA);
    }

    /** Alex's Caves' own attack damage for Tremorzilla: the number our moves' damage was written against. */
    static final float REF_ATTACK = 30F;

    /**
     * How many times its written numbers a blow of ours lands for: its live attack damage (the pack's datapack, Auto Leveling, Ultra's +50%) over
     * Alex's Caves' 30. Never under 1, so a Tremorzilla the pack has no entry for hits as it did.
     */
    static float hit(TremorzillaEntity m) {
        return Math.max(1F, (float) m.getAttributeValue(Attributes.ATTACK_DAMAGE) / REF_ATTACK);
    }

    public static float scale() {
        try {
            return CineConfig.TREMORZILLA_SCALE.get().floatValue();
        } catch (IllegalStateException notLoaded) {
            return 2F;
        }
    }

    /** Its titan rules ({@link com.groid.cinematics.core.titan.Titans}): leg hitboxes, its hide (the spines its one soft place), toppling; its footfalls. */
    public static void registerTitan() {
        com.groid.cinematics.core.titan.Titans.register(new com.groid.cinematics.core.titan.Titans.Profile(TremorBoss::isBoss, TremorBoss::scale, 0.31F, 18,
                e -> 45, new ResourceLocation("alexscaves", "tremorzilla_stomp_attack"),       // Ultra's +50% attack damage is in its scaling (Titans)
                new ResourceLocation("alexscaves", "tremorzilla_hurt"), new ResourceLocation("alexscaves", "tremorzilla_roar"),
                e -> e instanceof TremorzillaEntity m && (m.isFiring() || m.getCharge() >= 500),
                e -> e instanceof TremorzillaEntity m && !m.getPersistentData().contains(HELD) && !m.getPersistentData().contains(ASH_T) && !m.getPersistentData().getBoolean(DYING) && !inScene(m),
                e -> {
                    if (!(e instanceof TremorzillaEntity m)) return;
                    TremorAttacks.interrupt(m);
                    m.getPersistentData().remove(PULSE);
                    TremorBeam.stop(m, false);
                }));
    }

    /** Both sides: 0 green, 1 charred grey (phase two), 2 red-veined (Ultra, or flickering into it), 3 frozen (staggered). */
    public static int look(Entity e) {
        if (e.getTeam() == null) return 0;
        String n = e.getTeam().getName();
        return STAGGER_TEAM.equals(n) ? 3 : ULTRA_TEAM.equals(n) ? 2 : ASH_TEAM.equals(n) ? 1 : 0;
    }

    public static boolean ultraLook(Entity e) {
        return look(e) == 2;
    }

    /** 1 to 3: green, ash (under two thirds health), Ultra (under a third). */
    public static int phase(TremorzillaEntity m) {
        return isUltra(m) ? 3 : Math.max(1, m.getPersistentData().getInt(PHASE));
    }

    private static void setTeam(TremorzillaEntity m, @Nullable String name) {
        Scoreboard board = m.level().getScoreboard();
        PlayerTeam now = board.getPlayersTeam(m.getStringUUID());
        if (now != null && now.getName().equals(name)) return;
        if (name == null) {
            board.removePlayerFromTeam(m.getStringUUID());
            return;
        }
        PlayerTeam team = board.getPlayerTeam(name);
        if (team == null) team = board.addPlayerTeam(name);
        board.addPlayerToTeam(m.getStringUUID(), team);
    }

    /** The look its state calls for: frozen while staggered, else by phase. */
    static void applyLook(TremorzillaEntity m) {
        setTeam(m, TremorAttacks.staggered(m) ? STAGGER_TEAM : isUltra(m) ? ULTRA_TEAM : phase(m) >= 2 ? ASH_TEAM : null);
    }

    /** The Ultra transformation scene flickers between the two looks. */
    static void setUltraLook(TremorzillaEntity m, boolean on) {
        setTeam(m, on ? ULTRA_TEAM : ASH_TEAM);
    }

    // ------------------------------------------------------------------ size (both sides)

    @SubscribeEvent
    public static void onSize(EntityEvent.Size event) {
        // its tail parts, sized as the boss is (Alex's Caves sizes them by its own scale; placed by {@code TremorzillaPartsMixin})
        if (event.getEntity() instanceof com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaPartEntity part && isBoss(part.getParent())) {
            event.setNewSize(event.getNewSize().scale(scale()), true);
            return;
        }
        if (!isBoss(event.getEntity())) return;
        // made by hand: Alex's Caves' swimming size is a fixed one, which scale() leaves as it is
        var d = event.getNewSize();
        float k = scale();
        event.setNewSize(d.fixed ? net.minecraft.world.entity.EntityDimensions.fixed(d.width * k, d.height * k) : net.minecraft.world.entity.EntityDimensions.scalable(d.width * k, d.height * k), true);
    }

    // ------------------------------------------------------------------ server

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof TremorzillaEntity m)) return;
        if (!(event.getLevel() instanceof ServerLevel)) {
            m.refreshDimensions();
            return;
        }
        TRACKED.add(m);
        // a scene that never ended (server stopped, chunk unloaded): let it go
        if (event.loadedFromDisk() && m.getPersistentData().contains(HELD)) release(m);
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof TremorzillaEntity m)) return;
        if (m.level().isClientSide) {
            // the name arrives after the entity: size it once it is known for a boss
            if (isBoss(m) && m.tickCount % 20 == 1) resize(m);
            // the death tilt and red are the client's own: it lies as it fell until the meltdown takes it
            if (isBoss(m) && m.isDeadOrDying()) {
                m.deathTime = 0;
                m.hurtTime = 0;
            }
            return;
        }
        // drawn and colliding at its boss size whatever Alex's Caves last sized it for (it shrinks it to swim)
        if (isBoss(m) && m.tickCount % 10 == 5 && m.getBbHeight() < m.getType().getHeight() * 0.8F) m.refreshDimensions();
        if (isBoss(m) && m.tickCount % 20 == 1) resize(m);
        Long at = CORPSES.get(m);
        if (at == null && m.isDeadOrDying() && m.getPersistentData().contains(NUKE_AT)) CORPSES.put(m, at = m.getPersistentData().getLong(NUKE_AT));
        if (at != null && m.level() instanceof ServerLevel level) {
            if (!m.isDeadOrDying()) {
                CORPSES.remove(m);
                return;
            }
            corpse(level, m, at);
        }
    }

    /** Its body and its tail parts sized to the boss. */
    private static void resize(TremorzillaEntity m) {
        m.refreshDimensions();
        for (var part : m.getParts()) part.refreshDimensions();
    }

    /**
     * The killing blow is held off until its death has been seen: it stays on its feet (1 health, nothing hurts it) through the death
     * scene, and dies for real when the scene ends (its loot and the kill as the blow left them).
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof TremorzillaEntity m) || !(m.level() instanceof ServerLevel level) || !isBoss(m)) return;
        dropBar(m);
        CompoundTag tag = m.getPersistentData();
        if (tag.getBoolean(DIED)) return;
        if (!CineConfig.on(CineConfig.TREMORZILLA)) {
            tag.putBoolean(DIED, true);
            meltdownAt(level, m, level.getGameTime() + TremorBeats.MELTDOWN);
            return;
        }
        if (tag.getBoolean(DYING)) {
            // already falling: nothing more to do but wait for the scene
            event.setCanceled(true);
            m.setHealth(1F);
            return;
        }
        event.setCanceled(true);
        m.setHealth(1F);
        startDeath(level, m, event.getSource());
    }

    /** The body until the meltdown: lying as it fell, then (once the Drowned Father has been seen) the core running away for 15 seconds. */
    private static void corpse(ServerLevel level, TremorzillaEntity m, long at) {
        m.deathTime = 0;
        m.hurtTime = 0;
        m.setDeltaMovement(Vec3.ZERO);
        if (at == Long.MAX_VALUE) return;
        int left = (int) (at - level.getGameTime());
        Vec3 c = m.position();
        float w = m.getBbWidth(), h = m.getBbHeight();
        float k = 1F - Mth.clamp(left / (float) TremorBeats.MELTDOWN, 0F, 1F);
        // the spines lighting again on their own, flickering faster as it goes
        int flick = Math.max(2, 14 - Math.round(12 * k));
        boolean on = (left / flick) % 2 == 0;
        m.setCharge(on ? 1000 : 0);
        m.setSpikesDownAmount(on ? 0.3F + 0.7F * k : 0.15F * k);
        if (left % 100 == 0 && left > 0) level.playSound(null, m.blockPosition(), sound("nuclear_siren"), SoundSource.HOSTILE, 24F, 0.8F);
        if (left % 20 == 0 && left > 0) {
            Component warn = Component.translatable("cine.groidcinematics.tremor.meltdown", left / 20).withStyle(ChatFormatting.GREEN);
            for (ServerPlayer p : level.players()) if (p.distanceToSqr(m) < 220 * 220) p.displayClientMessage(warn, true);
        }
        // steam and light out of the body, more and more
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, c.x, c.y + h * 0.15, c.z, 1 + Math.round(4 * k), w * 0.8, h * 0.08, w * 0.8, 0.03);
        level.sendParticles(ParticleTypes.GLOW, c.x, c.y + h * 0.15, c.z, 2 + Math.round(16 * k), w * 0.9, h * 0.1, w * 0.9, 0.05 + 0.3 * k);
        if (left < 100 && left % Math.max(3, left / 8) == 0) {
            level.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y + 1, c.z, 3, w * 0.8, 0.5, w * 0.8, 0);
            level.playSound(null, m.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 6F, 0.5F + k * 0.5F);
        }
        if (left > 0) return;
        CORPSES.remove(m);
        m.getPersistentData().remove(NUKE_AT);
        nuke(level, m, c);
        m.deathTime = 19;
        m.setInvisible(true);
    }

    private static void meltdownAt(ServerLevel level, TremorzillaEntity m, long at) {
        CORPSES.put(m, at);
        m.getPersistentData().putLong(NUKE_AT, at);
    }

    /** Its fall wakes the Drowned Father: the dark, and Dagonzilla's eyes opening in it. Then the meltdown's 15 seconds start. */
    private static void awaken(ServerLevel level, TremorzillaEntity m, Vec3 at, float yaw) {
        TremorBeats.Awaken a = new TremorBeats.Awaken();
        SceneManager.start(level, TremorBeats.AWAKEN, at, yaw, a.end, null, () -> {
            com.groid.cinematics.compat.benstitans.DagonAwake.set(level, true);
            if (!m.isRemoved()) meltdownAt(level, m, level.getGameTime() + TremorBeats.MELTDOWN);
        });
    }

    /** Alex's Caves' own nuclear explosion where it lay, the size of its own bomb (its crater obeys mob griefing). */
    private static void nuke(ServerLevel level, TremorzillaEntity m, Vec3 c) {
        meltFx(level, c, m.getBbWidth());
        var boom = com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry.NUCLEAR_EXPLOSION.get().create(level);
        if (boom == null) {
            level.explode(null, c.x, c.y + 2, c.z, 12F, true, Level.ExplosionInteraction.MOB);
            return;
        }
        boom.setPos(c.x, c.y + 1, c.z);
        boom.setSize(com.github.alexmodguy.alexscaves.AlexsCaves.COMMON_CONFIG.nukeExplosionSizeModifier.get().floatValue());
        boom.setNoGriefing(!level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING));
        level.addFreshEntity(boom);
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || TRACKED.isEmpty() || !CineConfig.on(CineConfig.TREMORZILLA)) return;
        for (TremorzillaEntity m : new ArrayList<>(TRACKED)) {
            if (m.level() != level) continue;
            if (m.isRemoved()) {
                TRACKED.remove(m);
                dropBar(m);
                continue;
            }
            if (!m.isAlive()) continue;
            if (m.isBaby() || m.isTame()) {
                dropBar(m);
                continue;
            }
            if (!m.getPersistentData().getBoolean(BOSS) || !isBoss(m)) {
                crown(level, m);
                continue;
            }
            if (OLD_NAME.equals(m.getCustomName().getString())) m.setCustomName(Component.literal(NAME));
            bar(level, m);
            if (m.tickCount % 100 == 1) m.goalSelector.removeAllGoals(g -> g instanceof com.github.alexmodguy.alexscaves.server.entity.ai.TremorzillaAttackGoal);
            if (m.getPersistentData().contains(ASH_T)) {
                ashing(level, m);
                continue;
            }
            if (m.getPersistentData().contains(HELD) || inScene(m)) continue;
            if (m.tickCount % 10 == 0) applyLook(m);
            ultimate(m);
            float hp = m.getHealth() / m.getMaxHealth();
            if (!isUltra(m) && hp <= 0.33F) {
                startUltra(level, m);
                continue;
            }
            if (phase(m) == 1 && hp <= 0.66F) startAsh(level, m);
            hunt(m);
        }
    }

    /** Made the Ultimate Tremorzilla, and the Kaiju Rises. */
    static void crown(ServerLevel level, TremorzillaEntity m) {
        m.setCustomName(Component.literal(NAME));
        m.setCustomNameVisible(false);
        m.setPersistenceRequired();
        m.getPersistentData().putBoolean(BOSS, true);
        AttributeInstance hp = m.getAttribute(Attributes.MAX_HEALTH);
        if (hp != null && hp.getBaseValue() < ULTIMATE_HEALTH) hp.setBaseValue(ULTIMATE_HEALTH);
        m.setHealth(m.getMaxHealth());
        ultimate(m);
        resize(m);
        if (!inScene(m)) startWake(level, m);
    }

    /** Its own boss stats (nothing from any addon): quicker on its feet, and nothing knocks it about. */
    private static void ultimate(TremorzillaEntity m) {
        if (m.tickCount % 100 != 0 && m.tickCount > 1) return;
        AttributeInstance speed = m.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getModifier(BASE_SPEED) == null)
            speed.addPermanentModifier(new AttributeModifier(BASE_SPEED, "Groid Tremorzilla Boss", 0.3, AttributeModifier.Operation.MULTIPLY_TOTAL));
        AttributeInstance kb = m.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (kb != null && kb.getModifier(BASE_KB) == null)
            kb.addPermanentModifier(new AttributeModifier(BASE_KB, "Groid Tremorzilla Boss", 1.0, AttributeModifier.Operation.ADDITION));
    }

    /** At its target, on its feet or swimming; tearing through what is in its way, more of it once it is Ultra. */
    private static void hunt(TremorzillaEntity m) {
        boolean ultra = isUltra(m);
        LivingEntity target = m.getTarget();
        // relentless: with no target it picks the nearest player in range
        // down on its knees (a leg broken): nothing but lying there until it rises (Titans)
        if (com.groid.cinematics.core.titan.Titans.downed(m)) return;
        if ((target == null || !target.isAlive()) && m.level() instanceof ServerLevel sl && m.tickCount % 20 == 0) {
            Player near = sl.getNearestPlayer(m, 220);
            if (near != null && !near.isCreative() && !near.isSpectator()) m.setTarget(near);
        }
        // dev: {@code /groid tremor walkto}, a straight walk to a point, ignoring everything else
        CompoundTag devTag = m.getPersistentData();
        if (devTag.contains("GroidTzWalkTo")) {
            double[] at = {devTag.getDouble("GroidTzWalkTo"), devTag.getDouble("GroidTzWalkToZ")};
            m.setTarget(null);
            m.getNavigation().moveTo(at[0], m.getY(), at[1], 1.4);
            if (m.distanceToSqr(at[0], m.getY(), at[1]) < 100) devTag.remove("GroidTzWalkTo");
            return;
        }
        boolean busy = m.level() instanceof ServerLevel sl2 && TremorAttacks.tick(sl2, m, target, phase(m));
        if (busy) {
            if (m.level() instanceof ServerLevel sl5) TremorSwim.holding(sl5, m);
            return;
        }
        // in deep water it swims, fast, under the surface (its own steering, not Alex's Caves' pathing)
        if (m.level() instanceof ServerLevel sl4 && TremorSwim.tick(sl4, m, target, phase(m))) {
            if (ultra && target != null && m.tickCount % 200 == 0 && !m.isFiring()) m.setCharge(1000);
            pulse(m, target, ultra);
            return;
        }
        // closing in (Alex's Caves' own attack goal is taken off it: it bit at random, the air over whoever was under it)
        if (target != null && target.isAlive() && !TremorAttacks.under(m, target)) {
            m.getLookControl().setLookAt(target, 10F, m.getMaxHeadXRot());
            double edge = m.distanceTo(target) - m.getBbWidth() * 0.5;
            // it runs them down: the path kept fresh, faster each phase
            if (edge > 4 && m.tickCount % 5 == 0) m.getNavigation().moveTo(target, ultra ? 1.6 : phase(m) >= 2 ? 1.45 : 1.25);
        }
        boolean moving = m.getDeltaMovement().horizontalDistanceSqr() > 4e-4;
        if ((moving || target != null) && m.tickCount % (ultra ? 3 : 5) == 0) m.breakBlocksInBoundingBox(ultra ? 2.5F : 1.25F);
        if (ultra && target != null && m.tickCount % 200 == 0 && !m.isFiring()) m.setCharge(1000);
        pulse(m, target, ultra);
    }

    // ------------------------------------------------------------------ the Atomic Pulse

    /**
     * Its own attack: it rears and roars as its spines charge (two seconds of warning: rising light, the charge sound), then
     * the core lets go in a ring. Everything near is thrown and burned, the ground around it blown out. Ultra: more often,
     * harder, and a barrage of its breath comes back down out of the sky on whoever it is fighting.
     */
    private static void pulse(TremorzillaEntity m, @Nullable LivingEntity target, boolean ultra) {
        if (!(m.level() instanceof ServerLevel level)) return;
        CompoundTag tag = m.getPersistentData();
        int wind = tag.getInt(PULSE);
        if (wind > 0) {
            tag.putInt(PULSE, --wind);
            float k = 1F - wind / 40F;
            m.setDeltaMovement(m.getDeltaMovement().multiply(0.2, 1, 0.2));
            m.setCharge(Math.max(m.getCharge(), Math.round(1000F * k)));
            double r = m.getBbWidth() * (1.4 - 0.8 * k);
            for (int i = 0; i < 6; i++) {
                double a = level.random.nextDouble() * Math.PI * 2;
                level.sendParticles(ultra ? ParticleTypes.DRAGON_BREATH : ParticleTypes.GLOW, m.getX() + Math.cos(a) * r, m.getY() + level.random.nextDouble() * m.getBbHeight() * 0.3,
                        m.getZ() + Math.sin(a) * r, 0, -Math.cos(a) * 0.4, 0.25, -Math.sin(a) * 0.4, 1);
            }
            if (wind == 0) release(level, m, ultra, target);
            return;
        }
        if (target == null || !target.isAlive() || m.distanceToSqr(target) > Mth.square(40 + m.getBbWidth() * 2)) return;
        int cd = tag.contains(PULSE_CD) ? tag.getInt(PULSE_CD) : 200;
        if (--cd > 0) {
            tag.putInt(PULSE_CD, cd);
            return;
        }
        tag.putInt(PULSE_CD, ultra ? 180 + level.random.nextInt(60) : phase(m) >= 2 ? 260 + level.random.nextInt(60) : 340 + level.random.nextInt(80));
        tag.putInt(PULSE, 40);
        m.setAnimation(TremorzillaEntity.ANIMATION_ROAR_1);
        m.setAnimationTick(0);
        level.playSound(null, m.blockPosition(), sound("tremorzilla_charge_normal"), SoundSource.HOSTILE, 8F, ultra ? 0.7F : 0.9F);
    }

    static void release(ServerLevel level, TremorzillaEntity m, boolean ultra, @Nullable LivingEntity target) {
        double reach = 10 + m.getBbWidth() * 1.2;
        float dmg = 20F * hit(m);                                       // Ultra's +50% attack damage is in hit()
        Vec3 c = m.position();
        level.playSound(null, m.blockPosition(), sound("tremorzilla_stomp_attack"), SoundSource.HOSTILE, 10F, 0.6F);
        level.playSound(null, m.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 10F, 0.5F);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y + 1, c.z, 3, m.getBbWidth() * 0.4, 0.5, m.getBbWidth() * 0.4, 0);
        for (int i = 0; i < 48; i++) {
            double a = Math.PI * 2 * i / 48;
            level.sendParticles(ultra ? ParticleTypes.DRAGON_BREATH : ParticleTypes.GLOW, c.x + Math.cos(a) * 2, c.y + 0.5, c.z + Math.sin(a) * 2, 0, Math.cos(a) * 2.2, 0.05, Math.sin(a) * 2.2, 1);
        }
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(reach), e -> !(e instanceof TremorzillaEntity) && e.isAlive())) {
            double d = Math.sqrt(e.distanceToSqr(m));
            if (d > reach + m.getBbWidth() * 0.5) continue;
            e.hurt(m.damageSources().mobAttack(m), dmg * (float) (1 - 0.5 * d / reach));
            Vec3 out = e.position().subtract(c).multiply(1, 0, 1).normalize();
            e.push(out.x * 2.4, 1.1, out.z * 2.4);
            e.hurtMarked = true;
            e.setSecondsOnFire(5);
        }
        // the ground around it blown out (mob griefing respected)
        for (int i = 0; i < 6; i++) {
            double a = Math.PI * 2 * i / 6 + level.random.nextDouble() * 0.5;
            level.explode(m, c.x + Math.cos(a) * reach * 0.55, c.y, c.z + Math.sin(a) * reach * 0.55, ultra ? 4.5F : 3.5F, Level.ExplosionInteraction.MOB);
        }
        if (ultra && target != null) barrage(level, m, target);
        else if (phase(m) >= 2 && target != null) barrage(level, m, target, 6, 16);
    }

    /** Ultra: its breath straight up, and eight bolts of it coming back down around the target, each marked a second before. */
    private static void barrage(ServerLevel level, TremorzillaEntity m, LivingEntity target) {
        barrage(level, m, target, 8, 18);
    }

    /** {@code bolts} of its breath coming down within {@code spread} blocks of the target, each marked a second before. */
    static void barrage(ServerLevel level, TremorzillaEntity m, LivingEntity target, int bolts, double spread) {
        // its breath straight up out of its back, drawn as its beam
        bolt(level, m, m.position().add(0, m.getBbHeight() * 0.9, 0), 0, false);
        level.playSound(null, m.blockPosition(), sound("tremorzilla_beam_start"), SoundSource.HOSTILE, 10F, 0.8F);
        for (int i = 0; i < bolts; i++) {
            Vec3 at = target.position().add((level.random.nextDouble() - 0.5) * spread, 0, (level.random.nextDouble() - 0.5) * spread);
            strike(level, at, level.getGameTime() + 20 + i * 5L, m);
        }
    }

    /** A bolt of its breath coming down at {@code at}, marked (a stub of its beam on the ground) until game time {@code when}. */
    static void strike(ServerLevel level, Vec3 at, long when, TremorzillaEntity by) {
        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, Mth.floor(at.x), Mth.floor(at.z));
        Vec3 ground = new Vec3(at.x, y, at.z);
        STRIKES.add(new Strike(level, ground, when, by));
        bolt(level, by, ground, (int) Math.max(0, when - level.getGameTime()), true);
    }

    /** Its beam as a bolt (Alex's Caves' own, drawn by {@code client.TremorBossRenderer.bolt}): down out of the sky onto {@code at}, or up from it. */
    private static void bolt(ServerLevel level, TremorzillaEntity by, Vec3 at, int delay, boolean down) {
        com.groid.cinematics.core.net.CineNetwork.TitanBolt.send(level, new com.groid.cinematics.core.net.CineNetwork.TitanBolt(
                com.groid.cinematics.core.titan.client.TitanBolts.TREMOR, by.getId(), at.x, at.y, at.z, delay, 1.5F, 60F, down));
    }

    private record Strike(ServerLevel level, Vec3 at, long when, TremorzillaEntity by) {}

    private static final List<Strike> STRIKES = new ArrayList<>();

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || STRIKES.isEmpty()) return;
        for (Iterator<Strike> it = STRIKES.iterator(); it.hasNext(); ) {
            Strike s = it.next();
            long now = s.level.getGameTime();
            // marked meanwhile by a stub of its beam on the ground (the client, from the bolt sent with it)
            if (now < s.when) continue;
            it.remove();
            // its breath, not a plain blast: the beam's own damage, which armor does not stop (bypasses_armor)
            Entity by = s.by.isRemoved() ? null : s.by;
            s.level.explode(by, by == null ? null : com.github.alexmodguy.alexscaves.server.misc.ACDamageTypes.causeTremorzillaBeamDamage(s.level.registryAccess(), s.by),
                    null, s.at.x, s.at.y, s.at.z, 3.5F, true, Level.ExplosionInteraction.MOB);
        }
    }

    private static void meltFx(ServerLevel level, Vec3 c, float width) {
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y + 2, c.z, 6, width * 0.4, 2, width * 0.4, 0);
        level.sendParticles(ParticleTypes.GLOW, c.x, c.y + 2, c.z, 200, width * 0.6, 4, width * 0.6, 0.6);
    }

    static SoundEvent sound(String id) {
        SoundEvent e = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("alexscaves", id));
        return e != null ? e : SoundEvents.GENERIC_EXPLODE;
    }

    // ------------------------------------------------------------------ the boss bar

    private static void bar(ServerLevel level, TremorzillaEntity m) {
        ServerBossEvent bar = BARS.computeIfAbsent(m, k -> {
            ServerBossEvent b = new ServerBossEvent(Component.translatable("cine.groidcinematics.tremor.bar").withStyle(ChatFormatting.GREEN), BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.NOTCHED_10);
            b.setDarkenScreen(true);
            return b;
        });
        if (isUltra(m)) {
            bar.setName(Component.translatable("cine.groidcinematics.tremor.bar.ultra").withStyle(ChatFormatting.GREEN));
            bar.setColor(BossEvent.BossBarColor.PURPLE);
        }
        bar.setProgress(Mth.clamp(m.getHealth() / m.getMaxHealth(), 0F, 1F));
        if (m.tickCount % 20 != 0) return;
        for (ServerPlayer p : new ArrayList<>(bar.getPlayers()))
            if (p.level() != level || p.distanceToSqr(m) > 160 * 160) bar.removePlayer(p);
        for (ServerPlayer p : level.players())
            if (p.distanceToSqr(m) <= 128 * 128) bar.addPlayer(p);
    }

    private static void dropBar(TremorzillaEntity m) {
        ServerBossEvent bar = BARS.remove(m);
        if (bar != null) bar.removeAllPlayers();
    }

    // ------------------------------------------------------------------ scenes

    static boolean inScene(TremorzillaEntity m) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == m.getId() && s.level == m.level()) return true;
        return false;
    }

    private static float faceYaw(ServerLevel level, TremorzillaEntity m) {
        Player near = level.getNearestPlayer(m, 160);
        float yaw = m.getYRot();
        if (near != null) {
            Vec3 d = near.position().subtract(m.position());
            if (d.horizontalDistanceSqr() > 1e-4) yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
        }
        return yaw;
    }

    /** It is made the boss: risen from the sea if it came up out of deep water, else on land. */
    static void startWake(ServerLevel level, TremorzillaEntity m) {
        if (!CineConfig.on(CineConfig.TREMORZILLA)) return;
        if (m.getPersistentData().getBoolean(SEA) || deepWater(level, m)) startSea(level, m);
        else startLand(level, m);
    }

    private static boolean deepWater(ServerLevel level, TremorzillaEntity m) {
        return level.getFluidState(m.blockPosition().above(6)).is(FluidTags.WATER);
    }

    /** The top of the water it is in (the sea's own level if it is not under water). */
    private static double surface(ServerLevel level, TremorzillaEntity m) {
        BlockPos.MutableBlockPos p = m.blockPosition().mutable();
        int top = Integer.MIN_VALUE;
        for (int i = 0; i < 128; i++, p.move(0, 1, 0)) {
            if (level.getFluidState(p).is(FluidTags.WATER)) top = p.getY();
            else if (top != Integer.MIN_VALUE) break;
        }
        return top != Integer.MIN_VALUE ? top + 0.9 : level.getSeaLevel();
    }

    private static Vec3 flat(float yaw) {
        return Vec3.directionFromRotation(0, yaw);
    }

    /** The ground under {@code x z} (trees left out: it walks through them). */
    private static double ground(ServerLevel level, double x, double z) {
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x), Mth.floor(z));
    }

    /** One tick of its walk in a scene: {@code speed} blocks along {@code dir}, kept on the ground, tearing through what is in its way. */
    private static void walk(ServerLevel level, TremorzillaEntity m, Vec3 dir, double speed) {
        double x = m.getX() + dir.x * speed, z = m.getZ() + dir.z * speed;
        double y = m.getY() + (ground(level, x, z) - m.getY()) * 0.25;
        m.setPos(x, y, z);
        if (m.tickCount % 4 == 0) m.breakBlocksInBoundingBox(0.05F);
    }

    /** Its breath sweeping {@code from} to {@code to} degrees off its facing, {@code dist} blocks out, at height {@code y}; u 0..1. */
    private static Vec3 sweep(Vec3 c, float yaw, float from, float to, double dist, double y, float u) {
        Vec3 d = flat(yaw + Mth.lerp(u, from, to));
        return new Vec3(c.x + d.x * dist, y, c.z + d.z * dist);
    }

    /**
     * On land: it walks in from 26 blocks back, its footfalls first; it stops, looks, roars (its own roar), its spines light tail to head,
     * and its real beam sweeps the land off to its left, well wide of whoever it faces.
     */
    private static void startLand(ServerLevel level, TremorzillaEntity m) {
        TremorBeats.Wake b = new TremorBeats.Wake();
        float yaw = faceYaw(level, m);
        Vec3 dir = flat(yaw);
        Vec3 home = m.position();
        double back = 0.14 * b.stop;
        Vec3 from = home.subtract(dir.scale(back));
        hold(m);
        m.setPos(from.x, ground(level, from.x, from.z), from.z);
        ActiveScene scene = SceneManager.start(level, TremorBeats.WAKE, home, yaw, b.end, (s, t) -> {
            if (!m.isAlive()) {
                s.stop();
                return;
            }
            freeze(m, yaw);
            if (t < b.stop) walk(level, m, dir, 0.14);
            if (t == b.look) anim(m, TremorzillaEntity.ANIMATION_SPEAK);
            if (t == b.roar) roar(level, m, TremorzillaEntity.ANIMATION_ROAR_1, 0.9F);
            charging(level, m, t, b.charge, b.prepare);
            if (t == b.prepare) TremorBeam.prepare(m);
            if (t >= b.beam && t < b.beamEnd) {
                float u = Mth.clamp((t - b.beam) / (float) (b.beamEnd - b.beam), 0F, 1F);
                Vec3 at = sweep(m.position(), yaw, -70F, -25F, 80, 0, u);
                TremorBeam.aim(m, new Vec3(at.x, ground(level, at.x, at.z), at.z));
            }
            if (t == b.beamEnd) TremorBeam.stop(m, true);
        }, () -> {
            TremorBeam.stop(m, true);
            release(m);
        });
        scene.setSubject(m);
    }

    /** How deep its back rides under the surface while it swims in (only the spines out), and how deep it stands, in heights. */
    private static final double SWIM_DEPTH = 0.36, STAND_DEPTH = 0.42;

    /**
     * From the deep ocean: still water; its lit spines break the surface 40 blocks out and cut in, spray off them; it stands up out of
     * the sea, the water pouring off it, roars, charges, and its real beam crosses the sea to the horizon.
     */
    private static void startSea(ServerLevel level, TremorzillaEntity m) {
        TremorBeats.Sea b = new TremorBeats.Sea();
        float yaw = faceYaw(level, m);
        Vec3 dir = flat(yaw);
        // its standing size: Alex's Caves makes it smaller while it swims
        double sea = surface(level, m), h = m.getType().getHeight() * scale(), w = m.getType().getWidth() * scale();
        double swimY = sea - SWIM_DEPTH * h, standY = sea - STAND_DEPTH * h;
        // until its spines break the surface it is not seen at all: down under its swimming height, on the bottom if it is shallower
        double hiddenY = Math.max(swimY - 6 - 5 * scale(), level.getHeight(Heightmap.Types.OCEAN_FLOOR, Mth.floor(m.getX()), Mth.floor(m.getZ())));
        Vec3 home = m.position();
        Vec3 from = home.subtract(dir.scale(0.3 * (b.rise - b.cut) + 0.1 * (b.risen - b.rise)));
        hold(m);
        m.setNoGravity(true);
        m.setTremorzillaSwimming(true);
        m.setPos(from.x, hiddenY, from.z);
        ActiveScene scene = SceneManager.start(level, TremorBeats.SEA, new Vec3(home.x, sea, home.z), yaw, b.end, (s, t) -> {
            if (!m.isAlive()) {
                s.stop();
                return;
            }
            freeze(m, yaw);
            // rising to the surface under where the spines break it
            if (t >= b.spines && t < b.cut) m.setPos(m.getX(), Mth.lerp((t - b.spines) / (float) (b.cut - b.spines), hiddenY, swimY), m.getZ());
            if (t >= b.cut && t < b.rise) m.setPos(m.getX() + dir.x * 0.3, swimY, m.getZ() + dir.z * 0.3);
            if (t >= b.rise && t < b.risen) {
                float u = (t - b.rise) / (float) (b.risen - b.rise);
                double y = Mth.lerp(u * u * (3 - 2 * u), swimY, standY);
                m.setPos(m.getX() + dir.x * 0.1, y, m.getZ() + dir.z * 0.1);
            }
            m.setTremorzillaSwimming(t < b.rise + 20);
            // the spines lit as they cut the water, dark under it until then
            if (t >= b.spines && t < b.rise) TremorBeam.charge(m, 0.55F + 0.1F * Mth.sin(t * 0.3F));
            if (t >= b.rise && t < b.charge) TremorBeam.charge(m, Math.max(0F, 0.55F - (t - b.rise) / 120F));
            Vec3 c = m.position();
            // spray off the spines, and a wake behind
            if (t >= b.spines && t < b.rise) {
                for (double f = -0.7; f <= 0.7; f += 0.35) {
                    Vec3 p = c.add(dir.scale(f * w * 1.3));
                    level.sendParticles(ParticleTypes.SPLASH, p.x, sea + 0.2, p.z, 14, 0.6, 0.2, 0.6, 0.3);
                    level.sendParticles(ParticleTypes.BUBBLE_POP, p.x, sea + 0.1, p.z, 6, 0.8, 0.05, 0.8, 0.05);
                }
                level.sendParticles(ParticleTypes.CLOUD, c.x, sea + 0.4, c.z, 4, w * 0.4, 0.2, w * 0.4, 0.02);
            }
            if (t == b.rise) level.playSound(null, m.blockPosition(), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 16F, 0.4F);
            // the sea pouring off it as it stands
            if (t >= b.rise && t < b.risen + 60) {
                float k = t < b.risen ? 1F : 1F - (t - b.risen) / 60F;
                int n = Math.round(30 * k);
                level.sendParticles(ParticleTypes.FALLING_WATER, c.x, c.y + h * 0.75, c.z, n, w * 0.5, h * 0.2, w * 0.5, 0);
                level.sendParticles(ParticleTypes.SPLASH, c.x, sea + 0.3, c.z, n, w * 0.7, 0.2, w * 0.7, 0.4);
                if (t % 4 == 0) level.sendParticles(ParticleTypes.CLOUD, c.x, sea + 0.5, c.z, Math.round(6 * k), w * 0.6, 0.3, w * 0.6, 0.04);
            }
            if (t == b.roar) roar(level, m, TremorzillaEntity.ANIMATION_ROAR_1, 0.85F);
            charging(level, m, t, b.charge, b.prepare);
            if (t == b.prepare) TremorBeam.prepare(m);
            if (t >= b.beam && t < b.beamEnd) {
                float u = Mth.clamp((t - b.beam) / (float) (b.beamEnd - b.beam), 0F, 1F);
                Vec3 at = sweep(c, yaw, -60F, -15F, 100, sea + 1.5, u);
                TremorBeam.aim(m, at);
                // where it crosses the far water: the sea boiling up
                Vec3 far = sweep(c, yaw, -60F, -15F, 70 + 25 * level.random.nextDouble(), sea, u);
                level.sendParticles(ParticleTypes.CLOUD, far.x, sea + 1, far.z, 10, 3, 1.5, 3, 0.15);
                level.sendParticles(ParticleTypes.SPLASH, far.x, sea + 0.5, far.z, 30, 3, 0.5, 3, 0.6);
            }
            if (t == b.beamEnd) TremorBeam.stop(m, true);
        }, () -> {
            TremorBeam.stop(m, true);
            m.setNoGravity(false);
            release(m);
        });
        scene.setSubject(m);
    }

    /** The spines lighting tail to head over {@code from..to} (Alex's Caves' charge sounds as they go). */
    private static void charging(ServerLevel level, TremorzillaEntity m, int t, int from, int to) {
        if (t < from || t >= to) return;
        float k = (t - from) / (float) (to - from);
        TremorBeam.charge(m, 0.94F * k);
        if ((t - from) % 12 == 0) level.playSound(null, m.blockPosition(), sound("tremorzilla_charge_normal"), SoundSource.HOSTILE, 12F, 0.7F + 0.7F * k);
        if (t == to - 8) level.playSound(null, m.blockPosition(), sound("tremorzilla_charge_complete"), SoundSource.HOSTILE, 14F, 1F);
    }

    private static void anim(TremorzillaEntity m, com.github.alexthe666.citadel.animation.Animation a) {
        m.setAnimation(a);
        m.setAnimationTick(0);
    }

    private static void roar(ServerLevel level, TremorzillaEntity m, com.github.alexthe666.citadel.animation.Animation a, float pitch) {
        anim(m, a);
        level.playSound(null, m.blockPosition(), sound("tremorzilla_roar"), SoundSource.HOSTILE, 20F, pitch);
    }

    /**
     * Ultra: it reels and smokes, the red comes through its hide in flickers as the spines charge, the core lets go (the atomic pulse,
     * and Alex's Caves' own mushroom cloud over it); red now, it roars, and its real beam, red, goes up into the sky.
     */
    static void startUltra(ServerLevel level, TremorzillaEntity m) {
        m.getPersistentData().putBoolean(ULTRA, true);
        m.getPersistentData().putInt(PHASE, 3);
        m.getPersistentData().remove(PULSE);
        m.getPersistentData().remove(ASH_T);
        if (!CineConfig.on(CineConfig.TREMORZILLA)) {
            empower(m);
            return;
        }
        TremorBeats.Ultra b = new TremorBeats.Ultra();
        float yaw = faceYaw(level, m);
        hold(m);
        TremorBeam.stop(m, false);
        Vec3 c = m.position();
        ActiveScene scene = SceneManager.start(level, TremorBeats.ULTRA, c, yaw, b.end, (s, t) -> {
            if (!m.isAlive()) {
                s.stop();
                return;
            }
            freeze(m, yaw);
            float w = m.getBbWidth(), h = m.getBbHeight();
            if (t == b.reel) {
                level.playSound(null, m.blockPosition(), sound("tremorzilla_hurt"), SoundSource.HOSTILE, 16F, 0.5F);
                level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y + h * 0.6, c.z, 2, w * 0.3, h * 0.2, w * 0.3, 0);
            }
            if (t < b.pulse && t % 2 == 0) {
                level.sendParticles(ParticleTypes.LARGE_SMOKE, c.x, c.y + h * 0.6, c.z, 4, w * 0.35, h * 0.3, w * 0.35, 0.04);
                level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, c.x, c.y + h * 0.8, c.z, 1, w * 0.25, h * 0.15, w * 0.25, 0.03);
            }
            // the red coming through in flickers, faster as the core takes hold
            if (t >= b.veins && t < b.pulse) {
                int step = t < b.veins + 30 ? 10 : t < b.charge + 40 ? 5 : 2;
                setUltraLook(m, ((t - b.veins) / step) % 2 == 1);
            }
            charging(level, m, t, b.charge, b.pulse);
            if (t == b.pulse) {
                setUltraLook(m, true);
                TremorBeam.charge(m, 1F);
                release(level, m, true, null);
                level.sendParticles(com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry.MUSHROOM_CLOUD.get(), c.x, c.y + h * 0.2, c.z, 0, 0.8, 0, 0, 1);
                meltFx(level, c, w);
            }
            if (t == b.roar) roar(level, m, TremorzillaEntity.ANIMATION_ROAR_2, 0.7F);
            if (t == b.prepare) TremorBeam.prepare(m);
            if (t >= b.beam && t < b.beamEnd) TremorBeam.aim(m, TremorBeam.mouth(m).add(flat(yaw).scale(14)).add(0, 100, 0));
            if (t == b.beamEnd) TremorBeam.stop(m, false);
        }, () -> {
            TremorBeam.stop(m, false);
            release(m);
            empower(m);
        });
        scene.setSubject(m);
    }

    /**
     * Its death, seen: the blow, the roar at the sky, the spines sputtering, a last breath that chokes in its jaw (the real beam, cut
     * short), the knees, the fall forwards flat on its belly (posed on its model: {@code client/TremorActing}), the light running out of it. At the end it dies for
     * real ({@code source} the blow that killed it), and the Drowned Father wakes.
     */
    static void startDeath(ServerLevel level, TremorzillaEntity m, DamageSource source) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == m.getId() && s.level == level) s.stop();
        m.getPersistentData().remove(ASH_T);
        m.getPersistentData().putBoolean(DYING, true);
        TremorBeats.Death b = new TremorBeats.Death();
        float yaw = m.getYRot();
        hold(m);
        TremorBeam.stop(m, false);
        Vec3 c = m.position();
        ActiveScene scene = SceneManager.start(level, TremorBeats.DEATH, c, yaw, b.end, (s, t) -> {
            if (m.isRemoved()) {
                s.stop();
                return;
            }
            hold(m);
            freeze(m, yaw);
            if (m.getHealth() < 1F) m.setHealth(1F);
            float w = m.getBbWidth(), h = m.getBbHeight();
            if (t == b.blow) {
                level.playSound(null, m.blockPosition(), sound("tremorzilla_hurt"), SoundSource.HOSTILE, 18F, 0.45F);
                level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y + h * 0.6, c.z, 3, w * 0.3, h * 0.2, w * 0.3, 0);
            }
            if (t == b.roar) roar(level, m, TremorzillaEntity.ANIMATION_ROAR_2, 0.55F);
            // the spines sputtering: lit, out, lit, the charge failing
            if (t >= b.sputter && t < b.prepare) {
                boolean on = level.random.nextFloat() < 0.55F;
                TremorBeam.charge(m, on ? 0.4F + 0.5F * level.random.nextFloat() : 0.05F);
                if (t % 7 == 0) level.playSound(null, m.blockPosition(), sound("tremorzilla_charge_normal"), SoundSource.HOSTILE, 10F, 0.5F + 0.3F * level.random.nextFloat());
            }
            if (t == b.prepare) TremorBeam.prepare(m);
            if (t >= b.beam && t < b.choke) TremorBeam.aim(m, TremorBeam.mouth(m).add(flat(yaw).scale(30)).add(0, 90, 0));
            if (t == b.choke) {
                TremorBeam.stop(m, false);
                level.playSound(null, m.blockPosition(), sound("tremorzilla_hurt"), SoundSource.HOSTILE, 16F, 0.4F);
            }
            if (t > b.choke && t < b.knees) {
                Vec3 mouth = TremorBeam.mouth(m);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, mouth.x, mouth.y, mouth.z, 4, 1.2, 0.8, 1.2, 0.05);
                TremorBeam.charge(m, Math.max(0F, 0.9F - (t - b.choke) / 30F));
            }
            if (t == b.knees) {
                level.playSound(null, m.blockPosition(), sound("tremorzilla_death"), SoundSource.HOSTILE, 20F, 0.6F);
                // Ben's Titans' own titan death under it, when it is there
                SoundEvent titan = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("benstitans", "titan_death"));
                if (titan != null) level.playSound(null, m.blockPosition(), titan, SoundSource.HOSTILE, 20F, 0.5F);
            }
            if (t == b.ground) {
                // flat on its belly: the ground going up the length of it, the chest and head out ahead of its feet, the tail behind
                Vec3 fwd = flat(yaw);
                for (double d = -0.9; d <= 0.85; d += 0.25) {
                    Vec3 p = c.add(fwd.scale(h * d));
                    double y = ground(level, p.x, p.z) + 0.5;
                    level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, p.x, y, p.z, 1, w * 0.2, 0.2, w * 0.2, 0);
                    level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, p.x, y, p.z, 10, w * 0.35, 0.4, w * 0.35, 0.06);
                    level.sendParticles(ParticleTypes.POOF, p.x, y, p.z, 20, w * 0.4, 0.3, w * 0.4, 0.25);
                }
                level.playSound(null, m.blockPosition(), sound("tremorzilla_stomp_attack"), SoundSource.HOSTILE, 24F, 0.4F);
                level.playSound(null, m.blockPosition(), sound("nuclear_explosion_rumble"), SoundSource.HOSTILE, 16F, 0.6F);
            }
            if (t >= b.ground && t < b.fade) TremorBeam.charge(m, 0.12F);
            // its last breaths, slower and fainter
            if (t > b.ground && (t - b.ground) % 34 == 20) level.playSound(null, m.blockPosition(), sound("tremorzilla_idle"), SoundSource.HOSTILE, Math.max(2F, 10F - (t - b.ground) / 10F), 0.4F);
            if (t >= b.fade) {
                float k = Mth.clamp((t - b.fade) / 50F, 0F, 1F);
                m.setSpikesDownAmount(0.12F * (1F - k));
                m.setCharge(k < 1F && (t / 3) % 2 == 0 ? 1000 : 0);
            }
        }, () -> finishDeath(level, m, source, yaw));
        scene.setSubject(m);
    }

    /** The death seen through: it dies for real (loot, the kill), lies where it fell, and the Drowned Father's scene plays. */
    private static void finishDeath(ServerLevel level, TremorzillaEntity m, DamageSource source, float yaw) {
        CompoundTag tag = m.getPersistentData();
        tag.remove(DYING);
        tag.putBoolean(DIED, true);
        TremorBeam.stop(m, true);
        if (m.isRemoved()) return;
        Vec3 c = m.position();
        release(m);
        m.setInvulnerable(false);
        com.groid.cinematics.core.caps.DamageCaps.uncapped(() -> m.setHealth(0F));                  // its own death: never held by the caps
        m.die(source);
        CORPSES.put(m, Long.MAX_VALUE);
        awaken(level, m, c, yaw);
    }

    /** Two thirds health: no cutscene, it happens in the fight (see {@link #ashing}). */
    private static void startAsh(ServerLevel level, TremorzillaEntity m) {
        m.getPersistentData().putInt(PHASE, 2);
        m.getPersistentData().putInt(ASH_T, 0);
        hold(m);
        m.setInvisible(false);
    }

    /**
     * The turn to ash, played out in the world with the fight's camera: it reels from the blow, smoke and ash pour off it,
     * its hide greys in flickers faster and faster, it roars, the spines charge, and the atomic pulse goes off with a chain
     * of blasts walking out behind it. Then it is grey and faster. Held (no moves, not hurt) while it lasts.
     */
    static void ashing(ServerLevel level, TremorzillaEntity m) {
        TremorBeats.Ash b = new TremorBeats.Ash();
        CompoundTag tag = m.getPersistentData();
        int t = tag.getInt(ASH_T);
        tag.putInt(ASH_T, t + 1);
        m.setDeltaMovement(m.getDeltaMovement().multiply(0, 1, 0));
        Vec3 c = m.position();
        float w = m.getBbWidth(), h = m.getBbHeight();
        if (t == 0) {
            level.playSound(null, m.blockPosition(), sound("tremorzilla_hurt"), SoundSource.HOSTILE, 14F, 0.45F);
            level.playSound(null, m.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 10F, 0.4F);
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y + h * 0.6, c.z, 3, w * 0.3, h * 0.2, w * 0.3, 0);
            m.setAnimation(TremorzillaEntity.ANIMATION_RIGHT_SCRATCH);
            m.setAnimationTick(0);
        }
        // a reel: it rocks back and forth on its feet, dying away
        if (t < b.turn) {
            float yaw = m.getYRot() + 3F * Mth.sin(t * 0.5F) * (1F - t / (float) b.turn);
            m.setYRot(yaw);
            m.setYBodyRot(yaw);
        }
        // smoke and ash pouring off it
        if (t < b.pulse) {
            level.sendParticles(ParticleTypes.LARGE_SMOKE, c.x, c.y + h * 0.6, c.z, 6, w * 0.35, h * 0.3, w * 0.35, 0.05);
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, c.x, c.y + h * 0.8, c.z, 2, w * 0.25, h * 0.15, w * 0.25, 0.03);
            level.sendParticles(ParticleTypes.WHITE_ASH, c.x, c.y + h * 0.5, c.z, 30, w * 0.6, h * 0.5, w * 0.6, 0.02);
        }
        if (t >= b.flicker && t < b.turn) {
            int step = t < b.flicker + 18 ? 8 : t < b.flicker + 34 ? 4 : 2;
            boolean ash = ((t - b.flicker) / step) % 2 == 0;
            setTeam(m, ash ? ASH_TEAM : null);
            if ((t - b.flicker) % step == 0) level.playSound(null, m.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 6F, 0.5F + t / 100F);
        }
        if (t == b.turn) applyLook(m);
        if (t == b.roar) {
            m.setAnimation(TremorzillaEntity.ANIMATION_ROAR_1);
            m.setAnimationTick(0);
            level.playSound(null, m.blockPosition(), sound("tremorzilla_roar"), SoundSource.HOSTILE, 16F, 0.7F);
        }
        if (t > b.roar && t < b.pulse) m.setCharge(Math.round(1000F * (t - b.roar) / (b.pulse - b.roar)));
        if (t == b.roar + 4) level.playSound(null, m.blockPosition(), sound("tremorzilla_charge_normal"), SoundSource.HOSTILE, 10F, 0.8F);
        if (t == b.pulse) {
            release(level, m, false, m.getTarget());
            TremorAttacks.chain(level, m, 8, 5);
            m.setCharge(0);
        }
        if (t < b.end) return;
        tag.remove(ASH_T);
        release(m);
        AttributeInstance speed = m.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getModifier(ASH_SPEED) == null)
            speed.addPermanentModifier(new AttributeModifier(ASH_SPEED, "Groid Tremorzilla Ash", 0.35, AttributeModifier.Operation.MULTIPLY_TOTAL));
        applyLook(m);
    }

    private static void empower(TremorzillaEntity m) {
        AttributeInstance speed = m.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getModifier(ULTRA_SPEED) == null)
            speed.addPermanentModifier(new AttributeModifier(ULTRA_SPEED, "Groid Tremorzilla Ultra", 0.35, AttributeModifier.Operation.MULTIPLY_TOTAL));
        AttributeInstance dmg = m.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dmg != null && dmg.getModifier(ULTRA_DAMAGE) == null)
            dmg.addPermanentModifier(new AttributeModifier(ULTRA_DAMAGE, "Groid Tremorzilla Ultra", 0.5, AttributeModifier.Operation.MULTIPLY_TOTAL));
        m.setCharge(1000);
        applyLook(m);
    }

    private static void freeze(TremorzillaEntity m, float yaw) {
        m.setDeltaMovement(Vec3.ZERO);
        m.setYRot(yaw);
        m.yRotO = yaw;
        m.setYBodyRot(yaw);
        m.yBodyRotO = yaw;
        m.setYHeadRot(yaw);
        m.yHeadRotO = yaw;
    }

    private static void hold(TremorzillaEntity m) {
        CompoundTag tag = m.getPersistentData();
        if (tag.contains(HELD)) return;
        // a scene takes it: up off its knees first, so its own mind is what is put back afterwards
        com.groid.cinematics.core.titan.Titans.standUp(m);
        CompoundTag was = new CompoundTag();
        was.putBoolean("NoAI", m.isNoAi());
        was.putBoolean("Invulnerable", m.isInvulnerable());
        tag.put(HELD, was);
        m.setNoAi(true);
        m.setInvulnerable(true);
        m.setTarget(null);
    }

    private static void release(TremorzillaEntity m) {
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(HELD)) return;
        CompoundTag was = tag.getCompound(HELD);
        m.setNoAi(was.getBoolean("NoAI"));
        m.setInvulnerable(was.getBoolean("Invulnerable"));
        tag.remove(HELD);
    }
}
