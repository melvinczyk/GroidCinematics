package com.groid.cinematics.alexscaves.tremorzilla;

import com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity;
import com.groid.cinematics.CineConfig;
import com.groid.cinematics.scene.ActiveScene;
import com.groid.cinematics.scene.SceneManager;
import net.minecraft.nbt.CompoundTag;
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
 * Two phases: normal, then <b>Ultra</b> at half health (faster, harder hitting, its spines kept charged, tearing up more of
 * the world). Scenes: <b>the Kaiju Rises</b> (made a boss), <b>Ultra</b>, <b>the Kaiju Falls</b> (its corpse held down
 * until the meltdown in the scene takes it). A tamed Tremorzilla (the player's mount) is left alone.
 */
public final class TremorBoss {
    public static final String NAME = "X9v3mQzT";
    private static final String BOSS = "GroidTzBoss", ULTRA = "GroidTzUltra", HELD = "GroidCineHeld";
    private static final UUID ULTRA_SPEED = UUID.fromString("6f1c2a52-7d0e-4c8e-9a2f-3d1b7e0c5a11");
    private static final UUID ULTRA_DAMAGE = UUID.fromString("0b9d4e33-52aa-4f6e-8c07-91e2d4f6b822");
    private static final float ULTIMATE_HEALTH = 1425F;
    private static final ResourceLocation IMMORTALITY = new ResourceLocation("angrytremorzilla", "immortality");
    private static final ResourceLocation[] ULTIMATE_EFFECTS = {
            new ResourceLocation("angrytremorzilla", "ultimate_tremorzilla"), new ResourceLocation("angrytremorzilla", "super_new")};

    private static final Set<TremorzillaEntity> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<TremorzillaEntity, ServerBossEvent> BARS = new WeakHashMap<>();
    /** A fallen boss, held as a corpse (death animation not let finish) until this game time. */
    private static final Map<TremorzillaEntity, Long> CORPSES = new WeakHashMap<>();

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
            return 1.8F;
        }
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
            return;
        }
        Long until = CORPSES.get(m);
        if (until != null) {
            if (m.isDeadOrDying() && m.level().getGameTime() < until) m.deathTime = Math.min(m.deathTime, 17);
            else CORPSES.remove(m);
        }
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof TremorzillaEntity m) || !(m.level() instanceof ServerLevel level) || !isBoss(m)) return;
        dropBar(m);
        if (!CineConfig.on(CineConfig.TREMORZILLA) || inScene(m)) return;
        TremorBeats.Death b = new TremorBeats.Death();
        CORPSES.put(m, level.getGameTime() + b.melt);
        ActiveScene scene = SceneManager.start(level, TremorBeats.DEATH, m.position(), faceYaw(level, m), b.end, null, null);
        scene.setSubject(m);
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
            if (m.getPersistentData().contains(HELD) || inScene(m)) continue;
            ultimate(m);
            if (!isUltra(m) && m.getHealth() <= m.getMaxHealth() * 0.5F) {
                startUltra(level, m);
                continue;
            }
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
        if (ultra && target != null && m.tickCount % 200 == 0 && !m.isFiring()) m.setCharge(1000);
    }

    // ------------------------------------------------------------------ the boss bar

    private static void bar(ServerLevel level, TremorzillaEntity m) {
        ServerBossEvent bar = BARS.computeIfAbsent(m, k -> {
            ServerBossEvent b = new ServerBossEvent(Component.translatable("cine.groidcinematics.tremor.bar"), BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.NOTCHED_10);
            b.setDarkenScreen(true);
            return b;
        });
        if (isUltra(m)) {
            bar.setName(Component.translatable("cine.groidcinematics.tremor.bar.ultra"));
            bar.setColor(BossEvent.BossBarColor.YELLOW);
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
        m.setInvisible(true);
        ActiveScene scene = SceneManager.start(level, TremorBeats.WAKE, m.position(), yaw, b.end, (s, t) -> {
            if (!m.isAlive()) {
                s.stop();
                return;
            }
            if (t < b.roar) freeze(m, yaw);
            if (t == b.reveal) m.setInvisible(false);
            if (t == b.roar) {
                m.setAnimation(TremorzillaEntity.ANIMATION_ROAR_1);
                m.setAnimationTick(0);
            }
        }, () -> {
            m.setInvisible(false);
            release(m);
        });
        scene.setSubject(m);
    }

    static void startUltra(ServerLevel level, TremorzillaEntity m) {
        m.getPersistentData().putBoolean(ULTRA, true);
        if (!CineConfig.on(CineConfig.TREMORZILLA)) {
            empower(m);
            return;
        }
        TremorBeats.Ultra b = new TremorBeats.Ultra();
        float yaw = faceYaw(level, m);
        hold(m);
        ActiveScene scene = SceneManager.start(level, TremorBeats.ULTRA, m.position(), yaw, b.end, (s, t) -> {
            if (!m.isAlive()) {
                s.stop();
                return;
            }
            if (t < b.roar) freeze(m, yaw);
            // the spines charge to full (the mod's own glow, powered past 1000)
            if (t >= b.charge && t <= b.full) m.setCharge(Math.round(1000F * (t - b.charge) / (b.full - b.charge)));
            if (t == b.roar) {
                m.setAnimation(TremorzillaEntity.ANIMATION_ROAR_2);
                m.setAnimationTick(0);
            }
        }, () -> {
            release(m);
            empower(m);
        });
        scene.setSubject(m);
    }

    private static void empower(TremorzillaEntity m) {
        AttributeInstance speed = m.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getModifier(ULTRA_SPEED) == null)
            speed.addPermanentModifier(new AttributeModifier(ULTRA_SPEED, "Groid Tremorzilla Ultra", 0.35, AttributeModifier.Operation.MULTIPLY_TOTAL));
        AttributeInstance dmg = m.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dmg != null && dmg.getModifier(ULTRA_DAMAGE) == null)
            dmg.addPermanentModifier(new AttributeModifier(ULTRA_DAMAGE, "Groid Tremorzilla Ultra", 0.5, AttributeModifier.Operation.MULTIPLY_TOTAL));
        m.setCharge(1000);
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
