package com.groid.cinematics.compat.alexscaves.tremorzilla;

import com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity;
import com.groid.cinematics.CineConfig;
import com.groid.cinematics.cinema.scene.ActiveScene;
import com.groid.cinematics.cinema.scene.SceneManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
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
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * The Tremorzilla as an apex boss. Every wild adult is made the angrytremorzilla addon's <b>Ultimate</b> Tremorzilla (the
 * addon keys that form off the name {@value #NAME}: its effects, its stats), however it came into the world (an egg grown up,
 * a spawn egg, the addon's Ultimate summon, a command, our own rare natural spawn), and is drawn and collides
 * {@link CineConfig#TREMORZILLA_SCALE} times larger. The addon's Immortality (which pins it at 1000 health) is refused, or
 * it could never die.
 * <p>
 * Three phases: green, ash at two thirds (played out in the fight, no cutscene), then <b>Ultra</b> at a third (faster, harder
 * hitting, its spines kept charged). Scenes: <b>It Rises</b> (made a boss: it climbs out of the ground) and <b>Ultra</b>.
 * Death is in the world: held standing, the core runs away, and it goes up in Alex's Caves' nuclear blast. A tamed Tremorzilla (the player's mount) is left alone.
 */
public final class TremorBoss {
    public static final String NAME = "X9v3mQzT";
    /** The Ultra look (black and violet) rides a scoreboard team: teams sync to every client. */
    public static final String ULTRA_TEAM = "groid_tz_ultra";
    /** The charred grey look (phase two), and the frozen one (staggered). */
    public static final String ASH_TEAM = "groid_tz_ash", STAGGER_TEAM = "groid_tz_stagger";
    private static final String PHASE = "GroidTzPhase";
    private static final String BOSS = "GroidTzBoss", ULTRA = "GroidTzUltra", HELD = "GroidCineHeld", PULSE_CD = "GroidTzPulseCd", PULSE = "GroidTzPulse", ASH_T = "GroidTzAshT";
    private static final UUID ULTRA_SPEED = UUID.fromString("6f1c2a52-7d0e-4c8e-9a2f-3d1b7e0c5a11");
    private static final UUID ASH_SPEED = UUID.fromString("a41f0c7e-3b9d-4e2a-8f61-5c7d2e9b0a33");
    private static final UUID ULTRA_DAMAGE = UUID.fromString("0b9d4e33-52aa-4f6e-8c07-91e2d4f6b822");
    private static final float ULTIMATE_HEALTH = 1425F;
    private static final ResourceLocation IMMORTALITY = new ResourceLocation("angrytremorzilla", "immortality");
    private static final ResourceLocation[] ULTIMATE_EFFECTS = {
            new ResourceLocation("angrytremorzilla", "ultimate_tremorzilla"), new ResourceLocation("angrytremorzilla", "super_new")};

    private static final Set<TremorzillaEntity> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<TremorzillaEntity, ServerBossEvent> BARS = new WeakHashMap<>();
    /** A fallen boss, held standing (death animation not let finish) from this game time until it goes up. */
    private static final Map<TremorzillaEntity, Long> CORPSES = new WeakHashMap<>();
    private static final float NUKE_SIZE = 1.0F;

    private TremorBoss() {}

    /** Both sides: the name is synced, so the client knows a boss by it too. */
    public static boolean isBoss(Entity e) {
        return e instanceof TremorzillaEntity t && !t.isBaby() && !t.isTame() && t.hasCustomName() && NAME.equals(t.getCustomName().getString());
    }

    public static boolean isUltra(TremorzillaEntity m) {
        return m.getPersistentData().getBoolean(ULTRA);
    }

    public static float scale() {
        try {
            return CineConfig.TREMORZILLA_SCALE.get().floatValue();
        } catch (IllegalStateException notLoaded) {
            return 2.5F;
        }
    }

    /** Both sides: 0 green, 1 dark violet (phase two), 2 ash-white (phase three), 3 frozen (only the old death drain). */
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

    /** The look its form calls for: green, dark violet (phase 2), ash-white (phase 3). A stagger does not change the skin. */
    static void applyLook(TremorzillaEntity m) {
        setTeam(m, isUltra(m) ? ULTRA_TEAM : phase(m) >= 2 ? ASH_TEAM : null);
    }

    /** The Ultra transformation scene flickers between the two looks. */
    static void setUltraLook(TremorzillaEntity m, boolean on) {
        setTeam(m, on ? ULTRA_TEAM : ASH_TEAM);
    }

    // ------------------------------------------------------------------ size (both sides)

    @SubscribeEvent
    public static void onSize(EntityEvent.Size event) {
        if (!isBoss(event.getEntity())) return;
        event.setNewSize(event.getNewSize().scale(scale()), true);
    }

    // ------------------------------------------------------------------ the addon's effects

    @SubscribeEvent
    public static void onEffect(MobEffectEvent.Applicable event) {
        if (isBoss(event.getEntity()) && IMMORTALITY.equals(ForgeRegistries.MOB_EFFECTS.getKey(event.getEffectInstance().getEffect())))
            event.setResult(Event.Result.DENY);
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
            if (isBoss(m) && m.tickCount % 20 == 1) m.refreshDimensions();
            // the death tilt and red are the client's own: it stands until the server's meltdown removes it
            if (isBoss(m) && m.isDeadOrDying()) {
                m.deathTime = 0;
                m.hurtTime = 0;
            }
            return;
        }
        Long since = CORPSES.get(m);
        if (since != null && m.level() instanceof ServerLevel level) {
            if (!m.isDeadOrDying()) {
                CORPSES.remove(m);
                return;
            }
            dying(level, m, (int) (level.getGameTime() - since));
        }
    }

    /** Ticks from its death to the blast: fifteen seconds to run. */
    static final int MELTDOWN = 300;

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof TremorzillaEntity m) || !(m.level() instanceof ServerLevel level) || !isBoss(m)) return;
        dropBar(m);
        if (!CineConfig.on(CineConfig.TREMORZILLA) || inScene(m)) return;
        if (inScene(m)) return;
        // it does not fall: held standing until the core goes (see dying)
        CORPSES.put(m, level.getGameTime());
        m.getPersistentData().remove(ASH_T);
    }

    /**
     * Its death, in the world: it does not go over. Held standing, it roars at the sky one last time, the core runs away
     * (charged past full, light pouring out of it, Alex's Caves' siren), then it goes up in a nuclear blast of its own.
     */
    private static void dying(ServerLevel level, TremorzillaEntity m, int t) {
        TremorBeats.Death b = new TremorBeats.Death();
        m.deathTime = 0;
        m.hurtTime = 0;
        m.setDeltaMovement(Vec3.ZERO);
        Vec3 c = m.position();
        float w = m.getBbWidth(), h = m.getBbHeight();
        if (t == 0) {
            level.playSound(null, m.blockPosition(), sound("tremorzilla_hurt"), SoundSource.HOSTILE, 12F, 0.5F);
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y + h * 0.5, c.z, 2, w * 0.3, h * 0.2, w * 0.3, 0);
        }
        if (t == b.roar) {
            m.setAnimation(TremorzillaEntity.ANIMATION_ROAR_2);
            m.setAnimationTick(0);
            level.playSound(null, m.blockPosition(), sound("tremorzilla_roar"), SoundSource.HOSTILE, 16F, 0.5F);
        }
        if (t >= b.roar) m.setCharge(1000);
        if (t == b.siren) level.playSound(null, m.blockPosition(), sound("nuclear_siren"), SoundSource.HOSTILE, 16F, 0.8F);
        float k = Mth.clamp(t / (float) b.blast, 0F, 1F);
        // the core running away: light and steam out of it, more and more
        int n = 2 + Math.round(18 * k);
        level.sendParticles(ParticleTypes.GLOW, c.x, c.y + h * 0.5, c.z, n, w * 0.35, h * 0.35, w * 0.35, 0.05 + 0.3 * k);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, c.x, c.y + h * 0.6, c.z, 1 + n / 4, w * 0.3, h * 0.3, w * 0.3, 0.02);
        if (t > b.siren && t % Math.max(3, 16 - t / 10) == 0) {
            level.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y + h * level.random.nextDouble(), c.z, 3, w * 0.35, 0.5, w * 0.35, 0);
            level.playSound(null, m.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 4F, 0.5F + k * 0.5F);
        }
        if (t < b.blast) return;
        CORPSES.remove(m);
        nuke(level, m, c);
        TremorAttacks.chain(level, m, 14, 3);
        m.deathTime = 19;
        m.setInvisible(true);
    }

    /** Alex's Caves' own nuclear explosion where it stood (its crater obeys mob griefing). */
    private static void nuke(ServerLevel level, TremorzillaEntity m, Vec3 c) {
        meltFx(level, c, m.getBbWidth());
        var boom = com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry.NUCLEAR_EXPLOSION.get().create(level);
        if (boom == null) {
            level.explode(null, c.x, c.y + 2, c.z, 12F, true, Level.ExplosionInteraction.MOB);
            return;
        }
        boom.setPos(c.x, c.y + 1, c.z);
        boom.setSize(NUKE_SIZE);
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
            bar(level, m);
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
        m.refreshDimensions();
        if (!inScene(m)) startWake(level, m);
    }

    /** The addon's Ultimate effects kept on it (its Immortality is refused in {@link #onEffect}). */
    private static void ultimate(TremorzillaEntity m) {
        if (m.tickCount % 100 != 0 && m.tickCount > 1) return;
        for (ResourceLocation id : ULTIMATE_EFFECTS) {
            MobEffect e = ForgeRegistries.MOB_EFFECTS.getValue(id);
            if (e != null && !m.hasEffect(e)) m.addEffect(new MobEffectInstance(e, -1, 1, false, false));
        }
        MobEffect imm = ForgeRegistries.MOB_EFFECTS.getValue(IMMORTALITY);
        if (imm != null) m.removeEffect(imm);
    }

    /** Fast in water, at its target; tearing through what is in its way, more of it once it is Ultra. */
    private static void hunt(TremorzillaEntity m) {
        boolean ultra = isUltra(m);
        LivingEntity target = m.getTarget();
        // relentless: with no target it picks the nearest player in range
        if ((target == null || !target.isAlive()) && m.level() instanceof ServerLevel sl && m.tickCount % 20 == 0) {
            Player near = sl.getNearestPlayer(m, 120);
            if (near != null && !near.isCreative() && !near.isSpectator()) m.setTarget(near);
        }
        if (m.level() instanceof ServerLevel sl3) TremorStep.tick(sl3, m, ultra);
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
        if (busy) return;
        if (target != null && target.isAlive() && m.isInWaterOrBubble() && !m.isVehicle()) {
            Vec3 to = target.getEyePosition().subtract(m.position().add(0, m.getBbHeight() * 0.3, 0));
            if (to.lengthSqr() > 16) {
                Vec3 dir = to.normalize();
                double push = ultra ? 0.11 : 0.075, cap = ultra ? 1.6 : 1.2;
                Vec3 v = m.getDeltaMovement().add(dir.x * push, dir.y * push * 0.5, dir.z * push);
                double h = v.horizontalDistance();
                if (h > cap) v = new Vec3(v.x * cap / h, v.y, v.z * cap / h);
                m.setDeltaMovement(v);
                float yaw = (float) (Mth.atan2(dir.z, dir.x) * Mth.RAD_TO_DEG) - 90F;
                m.setYRot(Mth.approachDegrees(m.getYRot(), yaw, 8F));
                m.setYBodyRot(m.getYRot());
                m.hasImpulse = true;
            }
        }
        boolean moving = m.getDeltaMovement().horizontalDistanceSqr() > 4e-4;
        if ((moving || target != null) && m.tickCount % (ultra ? 3 : 5) == 0) m.breakBlocksInBoundingBox(ultra ? 2.5F : 1.25F);
    }

    // ------------------------------------------------------------------ the release

    static void release(ServerLevel level, TremorzillaEntity m, boolean ultra, @Nullable LivingEntity target) {
        double reach = 10 + m.getBbWidth() * 1.2;
        float dmg = ultra ? 30F : 20F;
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
    }

    /** Ultra: its breath straight up, and eight bolts of it coming back down around the target, each marked a second before. */
    private static void barrage(ServerLevel level, TremorzillaEntity m, LivingEntity target) {
        Vec3 top = m.position().add(0, m.getBbHeight() * 0.9, 0);
        for (int y = 0; y < 60; y += 2)
            level.sendParticles(ParticleTypes.DRAGON_BREATH, top.x, top.y + y, top.z, 2, 0.3, 0.6, 0.3, 0.01);
        level.playSound(null, m.blockPosition(), sound("tremorzilla_beam_start"), SoundSource.HOSTILE, 10F, 0.8F);
        for (int i = 0; i < 8; i++) {
            Vec3 at = target.position().add((level.random.nextDouble() - 0.5) * 18, 0, (level.random.nextDouble() - 0.5) * 18);
            int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, Mth.floor(at.x), Mth.floor(at.z));
            STRIKES.add(new Strike(level, new Vec3(at.x, y, at.z), level.getGameTime() + 20 + i * 5L, m));
        }
    }

    /** A blast at {@code at}, marked until game time {@code when}. */
    static void strike(ServerLevel level, Vec3 at, long when, TremorzillaEntity by) {
        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, Mth.floor(at.x), Mth.floor(at.z));
        STRIKES.add(new Strike(level, new Vec3(at.x, y, at.z), when, by));
    }

    private record Strike(ServerLevel level, Vec3 at, long when, TremorzillaEntity by) {}

    private static final List<Strike> STRIKES = new ArrayList<>();

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || STRIKES.isEmpty()) return;
        for (Iterator<Strike> it = STRIKES.iterator(); it.hasNext(); ) {
            Strike s = it.next();
            long now = s.level.getGameTime();
            if (now < s.when) {
                // the mark: a violet column where it will land
                if (now % 2 == 0) s.level.sendParticles(ParticleTypes.DRAGON_BREATH, s.at.x, s.at.y + 0.5, s.at.z, 6, 0.6, 3, 0.6, 0.01);
                continue;
            }
            it.remove();
            for (int y = 0; y < 40; y += 2) s.level.sendParticles(ParticleTypes.END_ROD, s.at.x, s.at.y + y, s.at.z, 2, 0.2, 0.5, 0.2, 0.02);
            s.level.explode(s.by.isRemoved() ? null : s.by, s.at.x, s.at.y, s.at.z, 3.5F, true, Level.ExplosionInteraction.MOB);
        }
    }

    private static void meltFx(ServerLevel level, Vec3 c, float width) {
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y + 2, c.z, 6, width * 0.4, 2, width * 0.4, 0);
        level.sendParticles(ParticleTypes.GLOW, c.x, c.y + 2, c.z, 200, width * 0.6, 4, width * 0.6, 0.6);
    }

    // ------------------------------------------------------------------ the breath in the scenes

    /** The mob-griefing rule as it was before a scene's breath turned it off (null: not overridden). */
    private static Boolean griefWas;

    /**
     * The real thing, aimed at the sky: Alex's Caves' own roar-and-beam sequence, its end pulled straight up. It harms nothing
     * (no block breaking, no hurt; see {@link #onAttack}). Call every scene tick; {@code from}: ask for the beam, {@code to}: end it.
     */
    static void sky(ServerLevel level, TremorzillaEntity m, int t, int from, int to) {
        if (t == from) {
            if (griefWas == null) {
                var rule = level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING);
                griefWas = rule.get();
                rule.set(false, level.getServer());
            }
            m.setCharge(1000);
            m.wantsToUseBeamFromServer = true;
        }
        // Alex's Caves only starts the beam once its spines are down (0.95), a crawl on its own: bring them down fast
        if (t >= from && t < to && !m.isFiring() && m.getSpikesDownAmount() < 0.96F)
            m.setSpikesDownAmount(Math.min(0.96F, m.getSpikesDownAmount() + 0.12F));
        if (t > from && t < to && !m.isFiring()) {
            // it has no target, and Alex's Caves drops the request after 100 such ticks: keep asking
            m.wantsToUseBeamFromServer = true;
            setInt(m, "timeWithoutTarget", 0);
        }
        if (t > from && t < to && m.isFiring()) {
            m.beamServerTarget = m.getBeamShootFrom(1F).add(0, 400, 0);
            m.setMaxBeamBreakLength(0F);
            m.setCharge(1000);
            // it ends when the scene says, not when Alex's Caves' timer runs out
            setInt(m, "beamTime", 1);
        }
        if (t == to) {
            m.wantsToUseBeamFromServer = false;
            if (m.isFiring()) {
                m.setFiring(false);
                m.beamServerTarget = null;
                m.setBeamEndPosition(null);
            }
            m.setCharge(0);
            skyDone(level);
        }
    }

    private static final Map<String, java.lang.reflect.Field> FIELDS = new java.util.HashMap<>();

    private static void setInt(TremorzillaEntity m, String name, int v) {
        try {
            java.lang.reflect.Field f = FIELDS.get(name);
            if (f == null) {
                f = TremorzillaEntity.class.getDeclaredField(name);
                f.setAccessible(true);
                FIELDS.put(name, f);
            }
            f.setInt(m, v);
        } catch (ReflectiveOperationException e) {
            com.groid.cinematics.GroidCinematics.LOG.warn("Tremorzilla field {} not found", name);
        }
    }

    /** Puts the mob-griefing rule back (the breath is over, or its scene was cut short). */
    static void skyDone(ServerLevel level) {
        if (griefWas == null) return;
        level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING).set(griefWas, level.getServer());
        griefWas = null;
    }

    /** A breath in a scene hurts no one. */
    @SubscribeEvent
    public static void onAttack(net.minecraftforge.event.entity.living.LivingAttackEvent event) {
        if (event.getSource().getEntity() instanceof TremorzillaEntity m && isBoss(m) && m.isFiring() && (m.getPersistentData().contains(HELD) || inScene(m))
                && !event.getSource().is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION))
            event.setCanceled(true);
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
            bar.setName(Component.translatable("cine.groidcinematics.tremor.bar.ultra").withStyle(ChatFormatting.WHITE));
            bar.setColor(BossEvent.BossBarColor.WHITE);
        } else if (phase(m) == 2) {
            bar.setName(Component.translatable("cine.groidcinematics.tremor.bar").withStyle(ChatFormatting.LIGHT_PURPLE));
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

    static void startWake(ServerLevel level, TremorzillaEntity m) {
        if (!CineConfig.on(CineConfig.TREMORZILLA)) return;
        TremorBeats.Wake b = new TremorBeats.Wake();
        float yaw = faceYaw(level, m);
        hold(m);
        // under the ground until its spines break the surface (the client draws it climbing out: TremorBossRenderer)
        m.setInvisible(true);
        Vec3 c = m.position();
        ActiveScene scene = SceneManager.start(level, TremorBeats.WAKE, c, yaw, b.end, (s, t) -> {
            if (!m.isAlive()) {
                s.stop();
                return;
            }
            freeze(m, yaw);
            if (t == b.breach) m.setInvisible(false);
            float w = m.getBbWidth();
            // the earth giving way: dust and broken ground thrown up as it climbs
            if (t >= b.fissure && t < b.risen && t % 2 == 0) {
                int n = t < b.breach ? 4 : 14;
                level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, c.x, c.y + 0.5, c.z, n / 2, w * 0.6, 0.3, w * 0.6, 0.03);
                level.sendParticles(ParticleTypes.POOF, c.x, c.y + 0.5, c.z, n, w * 0.7, 0.2, w * 0.7, 0.15);
            }
            if (t == b.breach) level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y + 1, c.z, 4, w * 0.4, 0.5, w * 0.4, 0);
            if (t == b.roar) {
                m.setAnimation(TremorzillaEntity.ANIMATION_ROAR_1);
                m.setAnimationTick(0);
            }
            // the spines light tail to head (Alex's Caves draws the charge along its back)
            if (t >= b.charge && t <= b.beam) m.setCharge(Math.round(1000F * (t - b.charge) / (b.beam - b.charge)));
            if (t == b.beam) {
                m.setAnimation(TremorzillaEntity.ANIMATION_PREPARE_BREATH);
                m.setAnimationTick(0);
            }
            if (t == b.beamEnd) m.setCharge(0);
        }, () -> {
            skyDone(level);
            m.setInvisible(false);
            release(m);
        });
        scene.setSubject(m);
    }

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
        Vec3 c = m.position();
        ActiveScene scene = SceneManager.start(level, TremorBeats.ULTRA, c, yaw, b.end, (s, t) -> {
            if (!m.isAlive()) {
                s.stop();
                return;
            }
            freeze(m, yaw);
            float w = m.getBbWidth(), h = m.getBbHeight();
            // hurt and bowed: steam pouring off it
            if (t < b.pulse && t % 2 == 0)
                level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, c.x, c.y + h * 0.7, c.z, 3, w * 0.3, h * 0.2, w * 0.3, 0.04);
            // the core taking hold: the spines charge, red cracking through the grey faster and faster, red for good at the pulse
            if (t >= b.veins && t < b.pulse) {
                m.setCharge(Math.round(1000F * (t - b.veins) / (b.pulse - b.veins)));
                int step = t < b.veins + 30 ? 10 : t < b.core ? 6 : t < b.core + 30 ? 3 : 2;
                setUltraLook(m, ((t - b.veins) / step) % 2 == 1);
            }
            if (t == b.core) {
                m.setAnimation(TremorzillaEntity.ANIMATION_PREPARE_BREATH);
                m.setAnimationTick(0);
            }
            if (t == b.pulse) {
                setUltraLook(m, true);
                m.setCharge(1000);
                meltFx(level, c, w);
            }
            if (t == b.roar) {
                m.setAnimation(TremorzillaEntity.ANIMATION_ROAR_1);
                m.setAnimationTick(0);
            }
            sky(level, m, t, b.beam - 24, b.beamEnd);
        }, () -> {
            skyDone(level);
            release(m);
            empower(m);
        });
        scene.setSubject(m);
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
            speed.addPermanentModifier(new AttributeModifier(ASH_SPEED, "Groid Tremorzilla Ash", 0.2, AttributeModifier.Operation.MULTIPLY_TOTAL));
        applyLook(m);
    }

    private static void empower(TremorzillaEntity m) {
        AttributeInstance speed = m.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getModifier(ULTRA_SPEED) == null)
            speed.addPermanentModifier(new AttributeModifier(ULTRA_SPEED, "Groid Tremorzilla Ultra", 0.35, AttributeModifier.Operation.MULTIPLY_TOTAL));
        AttributeInstance dmg = m.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dmg != null && dmg.getModifier(ULTRA_DAMAGE) == null)
            dmg.addPermanentModifier(new AttributeModifier(ULTRA_DAMAGE, "Groid Tremorzilla Ultra", 0.5, AttributeModifier.Operation.MULTIPLY_TOTAL));
        m.setCharge(0);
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
