package com.groid.cinematics.helvar.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.helvar.army.SoulFx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;

/**
 * What Helvar's fight throws into the air, beside what {@link HelvarFxDraw} draws: real particles, and every one of them out of the mods
 * whose art he is made of. Block Factory's Bosses' own (the Underworld Knight's souls, soul smoke and clouds, his impact smoke and the dust
 * of his landing), Jaden's Nether Expansion's soul embers and small soul flames, and crumbs of the very floor that splits (its own block). A
 * missing mod's particle falls back to the game's soul fire. Emitted once a client tick for each {@link SoulFx}, from its own clock.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class SoulFxParticles {
    private static final Map<String, ParticleOptions> TYPES = new HashMap<>();
    static final String SOUL = "block_factorys_bosses:soul", SOUL_FLIP = "block_factorys_bosses:soul_flip", SOUL_CLOUD = "block_factorys_bosses:soul_cloud",
            SOUL_SMOKE = "block_factorys_bosses:soul_smoke", SOUL_TRAIL = "block_factorys_bosses:soul_trail", DUST = "block_factorys_bosses:soul_smoke",
            IMPACT = "block_factorys_bosses:knight_smoke_impact_1", IMPACT2 = "block_factorys_bosses:knight_smoke_impact_2",
            EMBER = "netherexp:soul_ember", FLAME = "netherexp:small_soul_fire_flame";

    private SoulFxParticles() {}

    private static ParticleOptions type(String id) {
        return TYPES.computeIfAbsent(id, k -> ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation(k)) instanceof SimpleParticleType s ? s
                : k.contains("smoke") || k.contains("cloud") || k.contains("dust") || k.contains("impact") ? ParticleTypes.SOUL : ParticleTypes.SOUL_FIRE_FLAME);
    }

    static void put(ClientLevel level, String id, Vec3 p, Vec3 v) {
        level.addParticle(type(id), true, p.x, p.y, p.z, v.x, v.y, v.z);
    }

    /** Crumbs of the floor under {@code at} thrown up round it. */
    static void crumbs(ClientLevel level, Vec3 at, double r, int n, double up, RandomSource rnd) {
        BlockState floor = level.getBlockState(BlockPos.containing(at.x, at.y - 0.5, at.z));
        if (floor.isAir() || floor.getRenderShape() == RenderShape.INVISIBLE) return;
        BlockParticleOption crumb = new BlockParticleOption(ParticleTypes.BLOCK, floor);
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, d = r * Math.sqrt(rnd.nextDouble());
            Vec3 out = new Vec3(Math.cos(a), 0, Math.sin(a));
            Vec3 p = at.add(out.scale(d)).add(0, 0.1, 0);
            Vec3 v = out.scale(0.08 + rnd.nextDouble() * 0.18).add(0, up * (0.6 + rnd.nextDouble() * 0.8), 0);
            level.addParticle(crumb, true, p.x, p.y, p.z, v.x, v.y, v.z);
        }
    }

    /** Soul smoke rolled out along the floor (Block Factory's ground dust is the sandworm's sand: orange) from {@code at}, {@code r} out. */
    static void dustRing(ClientLevel level, Vec3 at, double r, int n, double speed, RandomSource rnd) {
        for (int i = 0; i < n; i++) {
            double a = i * Math.PI * 2 / n + rnd.nextDouble() * 0.2;
            Vec3 out = new Vec3(Math.cos(a), 0, Math.sin(a));
            put(level, DUST, at.add(out.scale(r)).add(0, 0.15, 0), out.scale(speed).add(0, 0.01, 0));
        }
    }

    /** Soul fire streaming up out of the floor at {@code at}, {@code r} wide. */
    static void jet(ClientLevel level, Vec3 at, double r, int n, double speed, RandomSource rnd) {
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, d = r * Math.sqrt(rnd.nextDouble());
            Vec3 p = at.add(Math.cos(a) * d, 0.1 + rnd.nextDouble() * 0.4, Math.sin(a) * d);
            Vec3 v = new Vec3((rnd.nextDouble() - 0.5) * 0.06, speed * (0.6 + rnd.nextDouble() * 0.7), (rnd.nextDouble() - 0.5) * 0.06);
            put(level, i % 4 == 0 ? EMBER : i % 4 == 1 ? "minecraft:soul_fire_flame" : FLAME, p, v);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent ev) {
        Minecraft mc = Minecraft.getInstance();
        if (ev.phase != TickEvent.Phase.END || mc.level == null || mc.isPaused()) return;
        for (Entity e : mc.level.entitiesForRendering()) if (e instanceof SoulFx fx) emit(mc.level, fx, mc.level.random);
    }

    private static void emit(ClientLevel level, SoulFx e, RandomSource rnd) {
        int t = e.tickCount, life = e.life();
        float r = e.radius(), param = e.param();
        Vec3 o = e.position();
        switch (e.kind()) {
            case SoulFx.SEAL -> {
                // embers lifting off its rim as it burns in; when it lands, the floor jumps
                if (t % 2 == 0) {
                    double a = rnd.nextDouble() * Math.PI * 2;
                    put(level, t % 4 == 0 ? EMBER : FLAME, o.add(Math.cos(a) * r, 0.1, Math.sin(a) * r), new Vec3(0, 0.03 + rnd.nextDouble() * 0.04, 0));
                }
                if (t == life - 1) crumbs(level, o, r, 6, 0.25, rnd);
            }
            case SoulFx.PILLAR -> {
                if (t == 0) {
                    crumbs(level, o, r, 18, 0.55, rnd);
                    dustRing(level, o, r * 0.6, 14, 0.22, rnd);
                    put(level, IMPACT, o.add(0, 0.2, 0), Vec3.ZERO);
                }
                if (t < 10) jet(level, o, r * 0.45, 7, 0.75 + param * 0.05, rnd);
                if (t < 14 && t % 2 == 0) put(level, SOUL, o.add(0, 0.5 + rnd.nextDouble() * param * 0.6, 0), new Vec3(0, 0.12, 0));
            }
            case SoulFx.WAVE -> {
                if (t > param + 1) return;
                double rr = 1.5 + 0.9 * t;
                int n = (int) Math.min(36, 6 + rr * 2.2);
                for (int i = 0; i < n; i++) {
                    double a = (i + rnd.nextDouble()) * Math.PI * 2 / n;
                    Vec3 out = new Vec3(Math.cos(a), 0, Math.sin(a));
                    Vec3 p = o.add(out.scale(rr)).add(0, 0.15, 0);
                    if (i % 2 == 0) put(level, DUST, p, out.scale(0.12));
                    else put(level, FLAME, p, out.scale(0.06).add(0, 0.12 + rnd.nextDouble() * 0.12, 0));
                }
                if (t % 2 == 0) for (int i = 0; i < n / 3; i++) {
                    double a = rnd.nextDouble() * Math.PI * 2;
                    crumbs(level, o.add(Math.cos(a) * rr, 0, Math.sin(a) * rr), 0.3, 1, 0.3, rnd);
                }
            }
            case SoulFx.FISSURE -> {
                Vec3 fwd = Vec3.directionFromRotation(0, e.aim());
                for (int k = 0; k < 9; k++) {
                    double d = 2.5 + 1.8 * k;
                    if (d > param + 0.1) break;
                    Vec3 p = o.add(fwd.scale(d));
                    if (t == 2 + 2 * k) {
                        crumbs(level, p, 0.8, 12, 0.5, rnd);
                        put(level, IMPACT2, p.add(0, 0.2, 0), Vec3.ZERO);
                    }
                    if (t >= 2 + 2 * k && t < 8 + 2 * k) jet(level, p, 0.35, 4, 0.55, rnd);
                }
            }
            case SoulFx.METEOR -> {
                int land = (int) param;
                if (t < land && land - t <= 12) {
                    double h = (land - t) / 12.0 * 20;
                    Vec3 head = o.add(0, h, 0);
                    for (int i = 0; i < 3; i++)
                        put(level, i == 0 ? EMBER : FLAME, head.add((rnd.nextDouble() - 0.5) * 0.4, rnd.nextDouble() * 0.6, (rnd.nextDouble() - 0.5) * 0.4), new Vec3(0, 0.05, 0));
                }
                if (t == land) {
                    crumbs(level, o, r, 16, 0.5, rnd);
                    dustRing(level, o, 0.4, 12, 0.25, rnd);
                    jet(level, o, r * 0.5, 14, 0.45, rnd);
                    put(level, IMPACT, o.add(0, 0.2, 0), Vec3.ZERO);
                }
            }
            case SoulFx.BLADE -> {
                Vec3 v = e.getDeltaMovement();
                if (t >= param && v.lengthSqr() > 1e-4) {
                    put(level, SOUL_TRAIL, o, Vec3.ZERO);
                    put(level, FLAME, o.add(v.scale(-0.5)), v.scale(-0.05));
                } else if (t % 3 == 0) put(level, EMBER, o.add((rnd.nextDouble() - 0.5) * 0.5, 0, (rnd.nextDouble() - 0.5) * 0.5), new Vec3(0, 0.02, 0));
            }
            case SoulFx.LANCE -> {
                Vec3 fwd = Vec3.directionFromRotation(0, e.aim());
                if (t == Math.max(1, Math.round(r))) {
                    for (double d = 0.5; d < param; d += 0.6)
                        put(level, d % 1.2 < 0.6 ? FLAME : EMBER, o.add(fwd.scale(d)).add((rnd.nextDouble() - 0.5) * 0.5, (rnd.nextDouble() - 0.5) * 0.5, (rnd.nextDouble() - 0.5) * 0.5),
                                fwd.scale(0.25 + rnd.nextDouble() * 0.2));
                    Vec3 end = o.add(fwd.scale(param));
                    put(level, IMPACT2, end, Vec3.ZERO);
                    crumbs(level, new Vec3(end.x, o.y - 1.6, end.z), 0.8, 8, 0.4, rnd);
                }
            }
            case SoulFx.NOVA -> {
                int wind = (int) param;
                if (t < wind) {
                    // the hall's souls drawn in to him
                    for (int i = 0; i < 3; i++) {
                        double a = rnd.nextDouble() * Math.PI * 2, d = r * (0.6 + rnd.nextDouble() * 0.5);
                        Vec3 p = o.add(Math.cos(a) * d, 0.3 + rnd.nextDouble() * 3, Math.sin(a) * d);
                        put(level, i == 0 ? SOUL : FLAME, p, o.add(0, 2.4, 0).subtract(p).scale(0.05));
                    }
                } else if (t == wind) {
                    crumbs(level, o, r * 0.8, 40, 0.6, rnd);
                    dustRing(level, o, 1.5, 48, 0.7, rnd);
                    for (int i = 0; i < 40; i++) {
                        double a = i * Math.PI * 2 / 40;
                        put(level, i % 2 == 0 ? FLAME : SOUL_FLIP, o.add(0, 1 + rnd.nextDouble() * 2, 0), new Vec3(Math.cos(a), 0.05, Math.sin(a)).scale(0.55 + rnd.nextDouble() * 0.3));
                    }
                    put(level, IMPACT, o.add(0, 0.3, 0), Vec3.ZERO);
                }
            }
            case SoulFx.RIFT -> {
                boolean up = param > 0.5F;
                if (t == 0) crumbs(level, o, r, 10, 0.35, rnd);
                if (t < life - 6) for (int i = 0; i < 2; i++) {
                    double a = rnd.nextDouble() * Math.PI * 2, d = r * 0.8 * Math.sqrt(rnd.nextDouble());
                    put(level, i == 0 ? SOUL_SMOKE : FLAME, o.add(Math.cos(a) * d, up ? 0.1 : 1.6, Math.sin(a) * d), new Vec3(0, up ? 0.12 : -0.08, 0));
                }
            }
            case SoulFx.BURST -> {
                if (t != 0) return;
                for (int i = 0; i < 10; i++) {
                    double a = i * Math.PI / 5;
                    put(level, i % 2 == 0 ? SOUL_FLIP : FLAME, o, new Vec3(Math.cos(a) * 0.25, 0.05 + rnd.nextDouble() * 0.15, Math.sin(a) * 0.25).scale(r));
                }
            }
            case SoulFx.RISE -> {
                // the floor bursting as one of his dead climbs out of it (param: how long the climb takes; 0 a moment)
                int climb = Math.max(4, (int) param);
                if (t == 0) {
                    put(level, IMPACT, o.add(0, 0.15, 0), Vec3.ZERO);
                    dustRing(level, o, r * 0.5, 12, 0.16, rnd);
                }
                if (t < climb) {
                    crumbs(level, o, r * 0.7, 3, 0.35, rnd);
                    jet(level, o, r * 0.45, 2, 0.3, rnd);
                    if (t % 3 == 0) put(level, DUST, o.add((rnd.nextDouble() - 0.5) * r, 0.1, (rnd.nextDouble() - 0.5) * r), new Vec3(0, 0.02, 0));
                }
                if (t == climb) put(level, SOUL_CLOUD, o.add(0, 0.4, 0), new Vec3(0, 0.05, 0));
            }
            default -> {}
        }
    }
}
