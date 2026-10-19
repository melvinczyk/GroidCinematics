package com.groid.cinematics.core.titan;

import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import java.util.function.DoubleSupplier;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

/**
 * The titan fight shared by the giant bosses (Tremorzilla, Dagonzilla). Vanilla only: each mod's side registers a {@link Profile}.
 * <ul>
 * <li><b>Legs</b>: two hitboxes of their own ({@link #legs}), placed where the model's feet are (its walk cycle, stretched by its
 * size like the model's), lifting as each foot swings. A foot coming down crushes what is under it ({@link Profile#stompDamage}).</li>
 * <li><b>Hide</b>: standing, a blow to the legs or body does 5% (at most a quarter of a percent of its health a hit); the spines
 * on its back are the one place it is really hurt (half again while it charges its breath).</li>
 * <li><b>Toppling</b>: leg blows strain that leg (explosions and heavy blows more); break one and it falls to its knees for
 * {@link #DOWN_TICKS}, head low: blows land in full, twice on the head, until it has lost {@link #DOWN_BUDGET} of its health
 * or the time runs out; it rises with a roar that throws everything off it, legs hardened again a while.</li>
 * </ul>
 */
public final class Titans {
    /**
     * Its legs as the model has them (Alex's Caves' Tremorzilla; Ben's Titans' Dagonzilla is built on it), in the model's pixels: the
     * hip 53 above the ground and 31 off its middle, the leg 28 wide, 34 deep, 64 tall. The walk swings each leg about the hip by
     * {@code cos(swing * 0.25 + 1.5) * 0.4} (the right the other way), lifts it up to 20 while {@code cos(swing * 0.25 - 0.5)} is past
     * zero (the right while it is short of it) and pulls it 5 forward with {@code cos(swing * 0.25 - 1)}; {@code swing} is the walk
     * distance over its size (the renderers stretch the cycle so).
     */
    static final float PX = 1F / 16F, HIP = 53, SIDE = 31, HALF_X = 14, HALF_Z = 17, TALL = 64, SWING = 0.4F, LIFT = 20, PULL = 5, GAIT = 0.25F;
    /** A leg's height, of the body's, for a blow counted as on the legs. */
    static final float LEG_HEIGHT = 0.36F;
    public static final int DOWN_TICKS = 160;
    private static final float DOWN_BUDGET = 0.15F, HIDE = 0.05F, HIDE_CAP = 0.0025F, SPINE_CAP = 0.03F, HEAD = 2F;
    private static final String HELD = "GroidTitanNoAi";

    /**
     * One kind of titan. {@code is} says whether an entity is one (both sides); {@code scale} how much larger than its own mod
     * makes it; {@code legForward} its legs' middle ahead of its own (model blocks); {@code strain} the leg strain that breaks a leg; {@code charging} whether its spines are lit for the breath (they
     * take more); {@code canTopple} false while it must not fall (a scene); {@code onTopple} stops whatever it was doing.
     */
    public record Profile(Predicate<Entity> is, DoubleSupplier scale, float legForward, int strain, ToDoubleFunction<LivingEntity> stompDamage,
                          ResourceLocation stompSound, ResourceLocation hurtSound, ResourceLocation roarSound,
                          Predicate<LivingEntity> charging, Predicate<LivingEntity> canTopple, Consumer<LivingEntity> onTopple) {}

    public enum Region {LEG_LEFT, LEG_RIGHT, BODY, SPINE, HEAD}

    private static final class State {
        final float[] strain = new float[2];
        long lastLegHit, downUntil, downAt, immuneUntil, impactAt = -1;
        int step = Integer.MIN_VALUE;
        float budget;
        int broken;
    }

    private static final List<Profile> PROFILES = new ArrayList<>();
    private static final Map<LivingEntity, State> STATES = new WeakHashMap<>();
    /** Players told how its hide works (game time, so it is said again now and then). */
    private static final Map<UUID, Long> TOLD = new java.util.HashMap<>();
    private static boolean registered;

    private Titans() {}

    public static void register(Profile p) {
        PROFILES.add(p);
        if (registered) return;
        registered = true;
        MinecraftForge.EVENT_BUS.register(Titans.class);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> MinecraftForge.EVENT_BUS.register(com.groid.cinematics.core.titan.client.TitanClient.class));
    }

    @Nullable
    public static Profile profile(@Nullable Entity e) {
        if (e == null) return null;
        for (Profile p : PROFILES) if (p.is.test(e)) return p;
        return null;
    }

    public static float scale(Profile p) {
        try {
            return (float) p.scale.getAsDouble();
        } catch (IllegalStateException e) {
            return 1F;
        }
    }

    // ------------------------------------------------------------------ the legs (both sides)

    /** The walk cycle, radians (the model's {@code swing * 0.25}). */
    static float phase(LivingEntity e, float k, float partial) {
        return e.walkAnimation.position(partial) / k * GAIT;
    }

    /** Footfalls so far: the left foot comes down as the count turns even, the right as it turns odd. */
    public static int step(LivingEntity e, float k, float partial) {
        return Mth.floor((phase(e, k, partial) - 0.5F - Mth.HALF_PI) / Mth.PI);
    }

    /** Its two leg hitboxes, left then right, where the model draws the legs at {@code partial}. */
    public static AABB[] legs(LivingEntity e, float k, float partial) {
        Profile p = profile(e);
        float phase = phase(e, k, partial);
        float amount = e.isVisuallySwimming() ? 0F : Math.min(1F, e.walkAnimation.speed(partial));
        float yaw = Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot) * Mth.DEG_TO_RAD;
        Vec3 at = e.getPosition(partial);
        double u = PX * k;
        float swing = Mth.cos(phase + 1.5F) * SWING * amount, lift = Mth.cos(phase - 0.5F), pull = Mth.cos(phase - 1F);
        AABB[] out = new AABB[2];
        for (int i = 0; i < 2; i++) {
            float sign = i == 0 ? 1F : -1F;
            // the foot swung about the hip (the middle of the leg half as far), lifted and pulled forward as it swings through
            double up = Math.max(0F, sign * lift) * LIFT * amount;
            double fwd = (p == null ? 0 : p.legForward / PX) - 0.5 * HIP * Mth.sin(sign * swing) + Math.max(0F, sign * pull) * PULL * amount;
            double f = fwd * u, side = sign * SIDE * u;
            double x = at.x - Mth.sin(yaw) * f + Mth.cos(yaw) * side, z = at.z + Mth.cos(yaw) * f + Mth.sin(yaw) * side;
            // turned with it: the box's reach on x and z, for its yaw
            double hx = (Math.abs(Mth.cos(yaw)) * HALF_X + Math.abs(Mth.sin(yaw)) * HALF_Z) * u, hz = (Math.abs(Mth.sin(yaw)) * HALF_X + Math.abs(Mth.cos(yaw)) * HALF_Z) * u;
            out[i] = new AABB(x - hx, at.y + up * u, z - hz, x + hx, at.y + (TALL - 6) * u, z + hz);
        }
        return out;
    }

    /** In its own frame: x to its left, y up from its feet, z ahead. */
    private static Vec3 local(LivingEntity e, Vec3 p) {
        Vec3 d = p.subtract(e.position());
        float yaw = e.yBodyRot * Mth.DEG_TO_RAD;
        double fwd = -d.x * Mth.sin(yaw) + d.z * Mth.cos(yaw), side = d.x * Mth.cos(yaw) + d.z * Mth.sin(yaw);
        return new Vec3(side, d.y, fwd);
    }

    /** Where a blow landed on it: the struck leg, its spines, its head (only counted low, when it is down), or the rest of it. */
    static Region region(LivingEntity e, Profile p, DamageSource source, boolean down) {
        float k = scale(p);
        AABB[] legs = legs(e, k, 1F);
        Entity direct = source.getDirectEntity();
        Vec3 at = null;
        if (direct instanceof LivingEntity by && !(direct instanceof Projectile)) {
            Vec3 eye = by.getEyePosition(), end = eye.add(by.getViewVector(1F).scale(8 + e.getBbWidth()));
            double best = Double.MAX_VALUE;
            Region leg = null;
            for (int i = 0; i < 2; i++) {
                Optional<Vec3> hit = legs[i].inflate(0.4).clip(eye, end);
                if (legs[i].inflate(0.4).contains(eye)) hit = Optional.of(eye);
                if (hit.isPresent() && hit.get().distanceToSqr(eye) < best) {
                    best = hit.get().distanceToSqr(eye);
                    leg = i == 0 ? Region.LEG_LEFT : Region.LEG_RIGHT;
                }
            }
            if (leg != null && !down) return leg;
            AABB box = e.getBoundingBox();
            at = box.contains(eye) ? eye.add(by.getViewVector(1F).scale(2)) : box.clip(eye, end).orElse(new Vec3(
                    Mth.clamp(eye.x, box.minX, box.maxX), Mth.clamp(eye.y, box.minY, box.maxY), Mth.clamp(eye.z, box.minZ, box.maxZ)));
        } else if (direct != null) {
            at = direct.position();
        } else if (source.getSourcePosition() != null) {
            at = source.getSourcePosition();
        }
        if (at == null) return Region.BODY;
        Vec3 l = local(e, at);
        float w = e.getBbWidth(), h = e.getBbHeight();
        if (down) return l.z >= 0.2 * w ? Region.HEAD : Region.BODY;
        // anything low enough to reach from the ground is a leg: the nearer one
        if (l.y < h * LEG_HEIGHT) return l.x >= 0 ? Region.LEG_LEFT : Region.LEG_RIGHT;
        if (l.y >= h * 0.5 && l.z <= 0.15 * w) return Region.SPINE;
        return Region.BODY;
    }

    public static boolean downed(LivingEntity e) {
        State s = STATES.get(e);
        return s != null && s.downUntil > 0;
    }

    // ------------------------------------------------------------------ server

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        // fell while down and was saved so (the server stopped, the chunk went): its own mind back
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Mob m)) return;
        CompoundTag tag = m.getPersistentData();
        if (event.loadedFromDisk() && tag.contains(HELD)) {
            m.setNoAi(tag.getBoolean(HELD));
            tag.remove(HELD);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onDamage(LivingDamageEvent event) {
        LivingEntity e = event.getEntity();
        if (e.level().isClientSide) return;
        Profile p = profile(e);
        if (p == null) return;
        DamageSource source = event.getSource();
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.getEntity() == e) return;
        State s = STATES.computeIfAbsent(e, k -> new State());
        long now = e.level().getGameTime();
        float max = e.getMaxHealth(), amt = event.getAmount();
        boolean down = s.downUntil > 0;
        Region r = region(e, p, source, down);
        if (down) {
            if (r == Region.HEAD) amt *= HEAD;
            amt = Math.min(amt, Math.max(0F, DOWN_BUDGET * max - s.budget));
            s.budget += amt;
            event.setAmount(amt);
            return;
        }
        if (source.is(DamageTypeTags.IS_EXPLOSION) && source.getSourcePosition() != null) {
            // a blast near its feet strains the nearer leg hard
            Vec3 l = local(e, source.getSourcePosition());
            if (l.y < e.getBbHeight() * LEG_HEIGHT * 1.5) strain(e, p, s, l.x >= 0 ? 0 : 1, 3F, now);
        }
        switch (r) {
            case SPINE -> {
                boolean lit = p.charging.test(e);
                amt = Math.min(amt * (lit ? 1.5F : 1F), (lit ? 1.5F : 1F) * SPINE_CAP * max);
                if (e.level() instanceof ServerLevel level) {
                    Vec3 c = e.position().add(0, e.getBbHeight() * 0.7, 0);
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, 12, e.getBbWidth() * 0.2, e.getBbHeight() * 0.15, e.getBbWidth() * 0.2, 0.3);
                }
            }
            case LEG_LEFT, LEG_RIGHT -> {
                int leg = r == Region.LEG_LEFT ? 0 : 1;
                float raw = amt;
                strain(e, p, s, leg, 1F + (raw >= 30 ? 1 : 0) + (raw >= 200 ? 1 : 0), now);
                amt = Math.min(amt * HIDE, HIDE_CAP * max);
                tell(e, source);
            }
            default -> {
                amt = Math.min(amt * HIDE, HIDE_CAP * max);
                tell(e, source);
            }
        }
        event.setAmount(amt);
    }

    /** The first blows it shrugs off: whoever struck is told how it is hurt. */
    private static void tell(LivingEntity e, DamageSource source) {
        if (!(source.getEntity() instanceof ServerPlayer p)) return;
        long now = e.level().getGameTime();
        Long at = TOLD.get(p.getUUID());
        if (at != null && now - at < 2400) return;
        TOLD.put(p.getUUID(), now);
        p.displayClientMessage(Component.translatable("cine.groidcinematics.titan.armored").withStyle(ChatFormatting.GRAY), true);
    }

    private static void strain(LivingEntity e, Profile p, State s, int leg, float points, long now) {
        if (now < s.immuneUntil || !(e.level() instanceof ServerLevel level)) return;
        s.strain[leg] += points;
        s.lastLegHit = now;
        AABB box = legs(e, scale(p), 1F)[leg];
        Vec3 c = box.getCenter();
        float k = Math.min(1F, s.strain[leg] / p.strain);
        level.sendParticles(ParticleTypes.CRIT, c.x, c.y, c.z, 8, box.getXsize() * 0.3, box.getYsize() * 0.3, box.getZsize() * 0.3, 0.3);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.6F, 0.5F + 0.6F * k);
        if (k > 0.6F) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.DEEPSLATE.defaultBlockState()), c.x, c.y, c.z, 6, 0.4, 0.4, 0.4, 0.1);
        if (s.strain[leg] >= p.strain && s.downUntil == 0 && p.canTopple.test(e)) topple(level, e, p, s, leg, now);
    }

    @SubscribeEvent
    public static void onTick(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (!(e.level() instanceof ServerLevel level)) return;
        Profile p = profile(e);
        if (p == null || !e.isAlive()) return;
        State s = STATES.computeIfAbsent(e, k -> new State());
        long now = level.getGameTime();
        if (s.downUntil > 0) {
            down(level, e, p, s, now);
            return;
        }
        // strain heals off slowly while the legs are left alone
        if (now - s.lastLegHit > 60 && now % 40 == 0)
            for (int i = 0; i < 2; i++) s.strain[i] = Math.max(0F, s.strain[i] - 1F);
        footfall(level, e, p, s);
    }

    /** A foot coming down (the walk cycle, as the model draws it): the ground jumps, rubble flies, what is under it is crushed and what is near thrown. */
    private static void footfall(ServerLevel level, LivingEntity e, Profile p, State s) {
        float k = scale(p);
        int step = step(e, k, 1F);
        int last = s.step;
        s.step = step;
        if (last == Integer.MIN_VALUE || last == step || e.walkAnimation.speed() < 0.3F || e.isVisuallySwimming()
                || (e instanceof Mob m && m.isNoAi()) || !e.onGround() && !e.isInWaterOrBubble()) return;
        AABB foot = legs(e, k, 1F)[(step & 1) == 0 ? 0 : 1];
        impact(level, e, new Vec3(foot.getCenter().x, e.getY(), foot.getCenter().z), foot.getXsize() * 0.6, (float) p.stompDamage.applyAsDouble(e), 0.7F, sound(p.stompSound));
    }

    /**
     * Something of a titan's comes down at {@code c} (a foot, a stomp): the ground shakes for everyone near ({@code shake} at the
     * spot), rubble thrown up, a crack of dust; under it ({@code radius}) {@code dmg} and pressed down, out to three times that a
     * third of it and thrown up, if they are on the ground.
     */
    public static void impact(ServerLevel level, LivingEntity e, Vec3 c, double radius, float dmg, float shake, SoundEvent sound) {
        level.playSound(null, c.x, c.y, c.z, sound, SoundSource.HOSTILE, 4F + shake * 4F, 0.75F + level.random.nextFloat() * 0.2F);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.5F + shake * 2F, 0.4F);
        BlockState ground = level.getBlockState(BlockPos.containing(c.x, c.y - 0.5, c.z));
        if (ground.isAir()) ground = level.getBlockState(BlockPos.containing(c.x, c.y - 1.5, c.z));
        if (!ground.isAir()) {
            BlockParticleOption rubble = new BlockParticleOption(ParticleTypes.BLOCK, ground);
            level.sendParticles(rubble, c.x, c.y + 0.2, c.z, 40, radius * 0.7, 0.1, radius * 0.7, 0.25);
            // chunks thrown up and out
            for (int i = 0; i < 24; i++) {
                double a = level.random.nextDouble() * Math.PI * 2, r = radius * (0.6 + level.random.nextDouble() * 0.8);
                level.sendParticles(rubble, c.x + Math.cos(a) * r, c.y + 0.3, c.z + Math.sin(a) * r, 0, Math.cos(a) * 0.3, 0.6 + level.random.nextDouble() * 0.6, Math.sin(a) * 0.3, 1);
            }
            level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.FALLING_DUST, ground), c.x, c.y + 1.5, c.z, 16, radius, 1.2, radius, 0);
        }
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, c.x, c.y + 0.3, c.z, 6, radius * 0.5, 0.1, radius * 0.5, 0.02);
        level.sendParticles(ParticleTypes.POOF, c.x, c.y + 0.3, c.z, 14, radius * 0.6, 0.1, radius * 0.6, 0.08);
        for (ServerPlayer pl : level.players())
            if (pl.distanceToSqr(c) < 80 * 80) CineNetwork.send(pl, new CineNetwork.TitanStomp(c.x, c.y, c.z, shake));
        double ring = radius * 3;
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(ring, 4, ring), v -> v != e && v.isAlive() && profile(v) == null)) {
            double d = Math.sqrt(v.distanceToSqr(c.x, v.getY(), c.z));
            if (v.getY() > c.y + 3.5 || v.getY() < c.y - 2) continue;
            if (d <= radius + v.getBbWidth() * 0.5) {
                v.hurt(e.damageSources().mobAttack(e), dmg);
                v.setDeltaMovement(v.getDeltaMovement().multiply(1, 0, 1).add(0, -0.4, 0));
                v.hurtMarked = true;
            } else if (d <= ring && v.onGround()) {
                v.hurt(e.damageSources().mobAttack(e), dmg / 3F);
                Vec3 out = v.position().subtract(c).multiply(1, 0, 1).normalize();
                v.push(out.x * 0.6, 0.45, out.z * 0.6);
                v.hurtMarked = true;
            }
        }
    }

    /** A leg gives: it crashes to its knees, head low, chest slamming down in front of it. */
    private static void topple(ServerLevel level, LivingEntity e, Profile p, State s, int leg, long now) {
        s.downAt = now;
        s.downUntil = now + DOWN_TICKS;
        s.budget = 0;
        s.broken = leg;
        s.impactAt = now + 12;
        p.onTopple.accept(e);
        if (e instanceof Mob m) {
            CompoundTag tag = m.getPersistentData();
            if (!tag.contains(HELD)) tag.putBoolean(HELD, m.isNoAi());
            m.setNoAi(true);
            m.setTarget(null);
            m.getNavigation().stop();
        }
        AABB foot = legs(e, scale(p), 1F)[leg];
        Vec3 c = foot.getCenter();
        level.playSound(null, e.blockPosition(), sound(p.hurtSound), SoundSource.HOSTILE, 16F, 0.5F);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 6F, 0.4F);
        level.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y, c.z, 4, 1, 1, 1, 0);
        Component msg = Component.translatable("cine.groidcinematics.titan.down").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
        for (ServerPlayer pl : level.players()) if (pl.distanceToSqr(e) < 96 * 96) pl.displayClientMessage(msg, true);
        CineNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> e), new CineNetwork.TitanDown(e.getId(), DOWN_TICKS));
    }

    private static void down(ServerLevel level, LivingEntity e, Profile p, State s, long now) {
        e.setDeltaMovement(e.getDeltaMovement().multiply(0, 1, 0));
        float w = e.getBbWidth(), h = e.getBbHeight();
        Vec3 fwd = Vec3.directionFromRotation(0, e.yBodyRot);
        if (now == s.impactAt) {
            // the chest comes down ahead of it: what is there is crushed, the rest thrown off
            Vec3 c = e.position().add(fwd.scale(w * 0.7));
            level.playSound(null, c.x, c.y, c.z, sound(p.stompSound), SoundSource.HOSTILE, 12F, 0.5F);
            level.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 8F, 0.5F);
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y + 1, c.z, 2, w * 0.2, 0.3, w * 0.2, 0);
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, c.x, c.y + 1, c.z, 20, w * 0.4, 0.5, w * 0.4, 0.05);
            for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(w * 0.5, 4, w * 0.5), v -> v != e && v.isAlive() && profile(v) == null)) {
                v.hurt(e.damageSources().mobAttack(e), 30F);
                Vec3 out = v.position().subtract(c).multiply(1, 0, 1).normalize();
                v.push(out.x * 1.5, 0.6, out.z * 1.5);
                v.hurtMarked = true;
            }
        }
        if (now % 3 == 0) {
            Vec3 c = legs(e, scale(p), 1F)[s.broken].getCenter();
            level.sendParticles(ParticleTypes.LARGE_SMOKE, c.x, c.y, c.z, 2, 0.6, h * 0.1, 0.6, 0.02);
        }
        if (now >= s.downUntil || s.budget >= DOWN_BUDGET * e.getMaxHealth() - 0.01F) rise(level, e, p, s, now, true);
    }

    /** Up again: a roar that throws everything off it; the legs hard again for ten seconds. */
    private static void rise(ServerLevel level, LivingEntity e, Profile p, State s, long now, boolean loud) {
        s.downUntil = 0;
        s.strain[0] = s.strain[1] = 0;
        s.immuneUntil = now + 200;
        s.impactAt = -1;
        if (e instanceof Mob m) {
            CompoundTag tag = m.getPersistentData();
            m.setNoAi(tag.getBoolean(HELD));
            tag.remove(HELD);
            Player near = level.getNearestPlayer(m, 120);
            if (near != null && !near.isCreative() && !near.isSpectator()) m.setTarget(near);
        }
        CineNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> e), new CineNetwork.TitanDown(e.getId(), 0));
        if (!loud) return;
        level.playSound(null, e.blockPosition(), sound(p.roarSound), SoundSource.HOSTILE, 20F, 0.7F);
        double reach = e.getBbWidth() * 0.8 + 6;
        Vec3 c = e.position();
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, e.getBoundingBox().inflate(reach), v -> v != e && v.isAlive() && profile(v) == null)) {
            double d = Math.sqrt(v.distanceToSqr(e));
            if (d > reach + e.getBbWidth() * 0.5) continue;
            v.hurt(e.damageSources().mobAttack(e), 12F);
            Vec3 out = v.position().subtract(c).multiply(1, 0, 1).normalize();
            v.push(out.x * 2.2, 0.9, out.z * 2.2);
            v.hurtMarked = true;
        }
        for (int i = 0; i < 40; i++) {
            double a = Math.PI * 2 * i / 40;
            level.sendParticles(ParticleTypes.POOF, c.x + Math.cos(a) * 2, c.y + 0.4, c.z + Math.sin(a) * 2, 0, Math.cos(a) * 1.8, 0.05, Math.sin(a) * 1.8, 1);
        }
    }

    /** Back on its feet at once, quietly (a scene is about to take it). */
    public static void standUp(LivingEntity e) {
        State s = STATES.get(e);
        if (s == null || s.downUntil == 0 || !(e.level() instanceof ServerLevel level)) return;
        Profile p = profile(e);
        if (p != null) rise(level, e, p, s, level.getGameTime(), false);
    }

    /** Dev: break a leg now ({@code /groid tremor topple}). */
    public static boolean forceTopple(LivingEntity e) {
        Profile p = profile(e);
        if (p == null || !(e.level() instanceof ServerLevel level)) return false;
        State s = STATES.computeIfAbsent(e, k -> new State());
        if (s.downUntil > 0) return false;
        topple(level, e, p, s, 0, level.getGameTime());
        return true;
    }

    static SoundEvent sound(ResourceLocation id) {
        SoundEvent e = ForgeRegistries.SOUND_EVENTS.getValue(id);
        return e != null ? e : SoundEvents.GENERIC_EXPLODE;
    }
}
