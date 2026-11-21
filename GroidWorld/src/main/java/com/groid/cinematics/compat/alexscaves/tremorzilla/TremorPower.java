package com.groid.cinematics.compat.alexscaves.tremorzilla;

import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import com.github.alexmodguy.alexscaves.server.misc.ACDamageTypes;
import com.github.alexmodguy.alexscaves.server.potion.ACEffectRegistry;
import com.groid.cinematics.gear.armor.power.ArmorPower;
import com.groid.cinematics.gear.armor.power.Powers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * <b>The Tremorzilla's armor</b> (green, or charred as it is in its second phase). Its wearer fights as it does:
 * <ul>
 * <li><b>Tail Swipe</b>: a turn on the heel, the tail whipped round: everything within its sweep struck and thrown aside.</li>
 * <li><b>Atomic Beam</b>: the spines charge, the jaw drops open, and its own beam pours out of the mouth for four seconds, where the
 * wearer looks; what it touches is burned and irradiated. Drawn by {@code client/TremorArmorBeam} with Alex's Caves' beam art; it
 * breaks nothing (the mob's own does).</li>
 * <li><b>Radiation</b>: what the beam or the bite touches burns with it for {@value #RAD_TICKS} ticks (a touch again starts it over), a quarter of
 * a real hit every second, shown by Alex's Caves' own Irradiated (whose own damage is nothing at the level it is given at; the burn is ours).</li>
 * <li><b>Quake Stomp</b> (third key): one foot raised high and brought down: the ground quakes out in rings, everything standing on
 * it struck and thrown up. Breaks nothing.</li>
 * <li><b>Atomic Bite</b> (fourth key): a lunge, the jaws flung wide and snapped shut on what is ahead, chewing: a heavy blow that irradiates, and
 * the bite mends the wearer.</li>
 * <li>Always: radiation cannot harm them (Alex's Caves' Irradiated is shed, its damage ignored).</li>
 * </ul>
 */
public final class TremorPower extends ArmorPower {
    /** The beam's charge (the spines lighting, the jaw opening) and how long it pours. */
    private static final int CHARGE = 20, BEAM_TICKS = 80;
    /** How far the beam reaches, and how near it a foe has to be to burn. */
    private static final double REACH = 40, WIDTH = 1.1;
    /** How long radiation burns (20 s) and what each second of it strikes for (written: a quarter of a real hit). */
    private static final int RAD_TICKS = 400;
    private static final float RAD_TICK = 2F;

    @Override
    public boolean has(int slot) {
        return slot >= Powers.PRIMARY && slot <= Powers.FOURTH;
    }

    @Override
    public int cooldown(int slot) {
        return switch (slot) {
            case Powers.PRIMARY -> 140;
            case Powers.ULTIMATE -> 500;
            case Powers.THIRD -> 420;
            default -> 260;
        };
    }

    @Override
    public boolean use(ServerPlayer p, int slot, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        if (slot == Powers.PRIMARY) return swipe(level, p);
        if (slot == Powers.THIRD) return stomp(level, p);
        if (slot == Powers.FOURTH) return bite(level, p, u);
        if (u.get("beamEnd") != null) return false;
        long now = level.getGameTime();
        Powers.anim(p, "tremor_charge");
        Powers.sound(level, p.position(), "alexscaves:tremorzilla_charge_normal", 1.2F, 1.2F);
        Powers.at(p, CHARGE - 4, () -> Powers.sound(level, p.position(), "alexscaves:tremorzilla_beam_start", 1.4F, 1.15F));
        Powers.at(p, CHARGE, () -> Powers.loop(p, "tremor_beam"));
        u.data.put("beamStart", now + CHARGE);
        u.data.put("beamEnd", now + CHARGE + BEAM_TICKS);
        return true;
    }

    @Override
    public void tick(ServerPlayer p, Powers.Use u) {
        if (p.hasEffect(ACEffectRegistry.IRRADIATED.get())) p.removeEffect(ACEffectRegistry.IRRADIATED.get());
        burn(p, u);
        Long end = u.get("beamEnd");
        if (end == null) return;
        ServerLevel level = p.serverLevel();
        long now = level.getGameTime();
        if (now >= end || !p.isAlive()) {
            u.data.remove("beamEnd");
            u.data.remove("beamStart");
            Powers.stopLoop(p);
            Powers.sound(level, p.position(), "alexscaves:tremorzilla_beam_end", 1.2F, 1.2F);
            return;
        }
        long start = u.get("beamStart");
        // charging: the spines light from the tail up; they stand braced
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, now < start ? 3 : 2, false, false, false));
        if (now < start) {
            Vec3 back = p.position().add(p.getLookAngle().multiply(-1, 0, -1).normalize().scale(0.4)).add(0, 1.2, 0);
            level.sendParticles(ACParticleRegistry.TREMORZILLA_PROTON.get(), back.x, back.y, back.z, 2, 0.25, 0.5, 0.25, 0.02);
            return;
        }
        beam(level, p, u, now - start);
    }

    /** What burns with the wearer's radiation, and until when (game time). */
    private static Map<LivingEntity, Long> burning(Powers.Use u) {
        Map<LivingEntity, Long> m = u.get("irradiated");
        if (m == null) u.data.put("irradiated", m = new HashMap<>());
        return m;
    }

    /** {@code v} burns with radiation for {@link #RAD_TICKS} from now (a fresh touch starts it over), Alex's Caves' Irradiated shown on it. */
    private static void irradiate(ServerPlayer p, Powers.Use u, LivingEntity v) {
        burning(u).put(v, p.level().getGameTime() + RAD_TICKS);
        v.addEffect(new MobEffectInstance(ACEffectRegistry.IRRADIATED.get(), RAD_TICKS, 1));
    }

    /** Once a second, everything still burning is struck for a share of a real hit, and gives off the reactor's sparks. */
    private static void burn(ServerPlayer p, Powers.Use u) {
        Map<LivingEntity, Long> m = u.get("irradiated");
        if (m == null || m.isEmpty()) return;
        long now = p.level().getGameTime();
        m.entrySet().removeIf(e -> !e.getKey().isAlive() || now >= e.getValue() || e.getKey().level() != p.level());
        if (now % 20 != 0) return;
        ServerLevel level = p.serverLevel();
        for (LivingEntity v : List.copyOf(m.keySet())) {
            Powers.linger(p, v, RAD_TICK);
            Vec3 c = v.getBoundingBox().getCenter();
            level.sendParticles(ACParticleRegistry.TREMORZILLA_PROTON.get(), c.x, c.y, c.z, 3, v.getBbWidth() * 0.4, v.getBbHeight() * 0.3, v.getBbWidth() * 0.4, 0.02);
        }
    }

    @Override
    public float hurt(ServerPlayer p, DamageSource source, float amount, Powers.Use u) {
        return source.is(ACDamageTypes.RADIATION) ? 0 : amount;
    }

    /** Where the beam leaves the jaw: just ahead of and under the eyes, where the wearer's face looks out of the mouth. */
    public static Vec3 mouth(LivingEntity p, float partial) {
        return p.getEyePosition(partial).add(p.getViewVector(partial).scale(0.55)).add(0, -0.22, 0);
    }

    /** One tick of the beam: along the look to the first block, burning and irradiating what stands in it. */
    private static void beam(ServerLevel level, ServerPlayer p, Powers.Use u, long t) {
        Vec3 from = mouth(p, 1);
        Vec3 dir = p.getLookAngle();
        HitResult hit = level.clip(new ClipContext(from, from.add(dir.scale(REACH)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        Vec3 to = hit.getType() == HitResult.Type.MISS ? from.add(dir.scale(REACH)) : hit.getLocation();
        if (t % 20 == 0) Powers.sound(level, from, "alexscaves:tremorzilla_beam_loop", 1.0F, 1.2F);
        if (t % 3 == 0) {
            level.sendParticles(ACParticleRegistry.TREMORZILLA_EXPLOSION.get(), to.x, to.y + 0.2, to.z, 1, 0.2, 0.2, 0.2, 0);
            level.sendParticles(ACParticleRegistry.TREMORZILLA_STEAM.get(), to.x, to.y + 0.5, to.z, 2, 0.4, 0.3, 0.4, 0.02);
        }
        if (t % 4 != 0) return;
        double len = to.distanceTo(from);
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(WIDTH), v -> Powers.isFoe(p, v))) {
            Vec3 c = v.getBoundingBox().getCenter();
            double along = Mth.clamp(c.subtract(from).dot(dir), 0, len);
            if (c.distanceTo(from.add(dir.scale(along))) > WIDTH + v.getBbWidth() / 2) continue;
            if (Powers.hit(p, v, 9F, from, 0.15, 0.05)) {
                v.setSecondsOnFire(4);
                irradiate(p, u, v);
            }
        }
    }

    /** The turn and the whip of the tail: the hit lands as the tail comes round (tick 8 of tremor_swipe). */
    private static boolean swipe(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "tremor_swipe");
        Powers.at(p, 4, () -> Powers.sound(level, p.position(), "alexscaves:tremorzilla_tail_attack", 1.3F, 1.25F));
        Powers.at(p, 8, () -> {
            Vec3 c = p.position();
            Powers.shake(level, c, 8, 0.4F, 8);
            for (int i = 0; i < 16; i++) {
                double a = i * Math.PI / 8, r = 3.2;
                Vec3 at = Powers.floor(level, c.add(Math.cos(a) * r, 0, Math.sin(a) * r));
                BlockState ground = level.getBlockState(BlockPos.containing(at.x, at.y - 0.1, at.z));
                if (!ground.isAir())
                    level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), at.x, at.y + 0.1, at.z, 4, 0.2, 0.1, 0.2, 0.15);
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, at.x, at.y + 0.6, at.z, 1, 0, 0, 0, 0);
            }
            for (LivingEntity v : Powers.foes(p, c, 5, 2.5)) Powers.hit(p, v, 14F, c, 1.5, 0.45);
        });
        return true;
    }

    /** The lunge and the bite: the jaws fly open (tremor_bite), it lunges at what is ahead, and they snap shut on it at tick 9, then chew. */
    private static boolean bite(ServerLevel level, ServerPlayer p, Powers.Use u) {
        LivingEntity aim = Powers.aimed(p, 7);
        Powers.anim(p, "tremor_bite");
        Powers.sound(level, p.position(), "alexscaves:tremorzilla_roar", 0.6F, 1.8F);
        Powers.at(p, 4, () -> {
            Vec3 to = (aim != null && aim.isAlive() ? aim.position().subtract(p.position()) : p.getLookAngle()).multiply(1, 0, 1);
            Vec3 lunge = to.lengthSqr() < 1e-4 ? Vec3.ZERO : to.normalize().scale(Math.min(1.3, 0.35 + to.length() * 0.18));
            p.setDeltaMovement(lunge.x, 0.25, lunge.z);
            p.hurtMarked = true;
        });
        Powers.at(p, 9, () -> {
            Vec3 jaw = p.position().add(p.getLookAngle().multiply(1, 0, 1).normalize().scale(1.6)).add(0, 1, 0);
            Powers.sound(level, jaw, "alexscaves:tremorzilla_bite", 1.6F, 1.15F);
            Powers.shake(level, jaw, 6, 0.35F, 6);
            float dealt = 0;
            for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(jaw, jaw).inflate(2.0, 1.6, 2.0), v -> Powers.isFoe(p, v))) {
                float before = v.getHealth();
                if (!Powers.hit(p, v, 24F, p.position(), 0.2, 0.3)) continue;
                dealt += Math.max(0, before - v.getHealth());
                irradiate(p, u, v);
                level.sendParticles(ACParticleRegistry.TREMORZILLA_EXPLOSION.get(), v.getX(), v.getY() + v.getBbHeight() * 0.5, v.getZ(), 1, 0, 0, 0, 0);
            }
            // the chew mends the wearer: a fifth of what the bite took, at least a heart and a half
            if (dealt > 0) {
                p.heal(Math.max(3F, dealt * 0.2F));
                Powers.at(p, 6, () -> Powers.sound(level, p.position(), "alexscaves:tremorzilla_eat", 1.0F, 1.2F));
            }
        });
        return true;
    }

    /** The foot raised, then brought down at tick 10 of tremor_stomp: rings of quaking ground run out from it. */
    private static boolean stomp(ServerLevel level, ServerPlayer p) {
        if (!p.onGround()) return false;
        Powers.anim(p, "tremor_stomp");
        Powers.sound(level, p.position(), "alexscaves:tremorzilla_roar", 0.8F, 1.6F);
        Powers.at(p, 10, () -> {
            Vec3 c = p.position();
            Powers.sound(level, c, "alexscaves:tremorzilla_stomp_attack", 1.8F, 1.1F);
            Powers.sound(level, c, "alexscaves:tremorzilla_stomp", 1.6F, 0.9F);
            Powers.shake(level, c, 20, 1.1F, 26);
            level.sendParticles(ACParticleRegistry.TREMORZILLA_EXPLOSION.get(), c.x, c.y + 0.3, c.z, 1, 0, 0, 0, 0);
            Set<UUID> hit = new HashSet<>();
            for (int k = 1; k <= 8; k++) {
                int ring = k;
                Powers.at(p, k * 2, () -> {
                    int n = Math.max(8, Math.round(5F * ring));
                    for (int i = 0; i < n; i++) {
                        float a = (float) (i * Math.PI * 2 / n + ring * 0.4);
                        Vec3 at = Powers.floor(level, c.add(Mth.cos(a) * ring * 1.1, 0, Mth.sin(a) * ring * 1.1));
                        BlockState ground = level.getBlockState(BlockPos.containing(at.x, at.y - 0.1, at.z));
                        if (!ground.isAir())
                            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), at.x, at.y + 0.1, at.z, 6, 0.25, 0.1, 0.25, 0.25);
                        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y + 0.2, at.z, 1, 0.2, 0.1, 0.2, 0.01);
                    }
                    for (LivingEntity v : Powers.foes(p, c, ring * 1.1 + 0.8, 2.0)) {
                        if (!v.onGround() || v.position().subtract(c).horizontalDistance() < ring * 1.1 - 1.3 || !hit.add(v.getUUID())) continue;
                        Powers.hit(p, v, 18F - ring, c, 0.5, 0.9);
                    }
                });
            }
        });
        return true;
    }
}
