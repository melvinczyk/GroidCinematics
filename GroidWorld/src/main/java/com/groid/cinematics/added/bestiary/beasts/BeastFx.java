/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.ChatFormatting
 *  net.minecraft.core.particles.ParticleType
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket
 *  net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket
 *  net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.beasts.Area;
import com.groid.cinematics.added.bestiary.beasts.BeastSounds;
import com.groid.cinematics.added.bestiary.beasts.Beasts;
import com.groid.cinematics.added.bestiary.beasts.Glow;
import com.groid.cinematics.added.bestiary.beasts.SlowMo;
import com.groid.cinematics.added.bestiary.neo.bus.api.IEventBus;
import com.groid.cinematics.added.bestiary.neo.neoforge.common.NeoForge;
import com.groid.cinematics.added.bestiary.neo.neoforge.network.PacketDistributor;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredHolder;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredRegister;
import com.groid.cinematics.added.bestiary.v21.V;
import com.groid.cinematics.added.bestiary.v21.codec.ByteBufCodecs;
import com.groid.cinematics.added.bestiary.v21.codec.StreamCodec;
import com.groid.cinematics.added.bestiary.v21.custom.CustomPacketPayload;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class BeastFx {
    public static final DeferredRegister<ParticleType<?>> TYPES = DeferredRegister.create(Registries.PARTICLE_TYPE, "bestiary");
    public static final DeferredHolder<ParticleType<?>, Glow.Type> SMOKE = BeastFx.type("beast_smoke");
    public static final DeferredHolder<ParticleType<?>, Glow.Type> FLAME = BeastFx.type("beast_flame");
    public static final DeferredHolder<ParticleType<?>, Glow.Type> SPARK = BeastFx.type("beast_spark");
    public static final DeferredHolder<ParticleType<?>, Glow.Type> FROST = BeastFx.type("beast_frost");
    public static final DeferredHolder<ParticleType<?>, Glow.Type> SHARD = BeastFx.type("beast_shard");
    public static final DeferredHolder<ParticleType<?>, Glow.Type> SAND = BeastFx.type("beast_sand");
    public static final DeferredHolder<ParticleType<?>, Glow.Type> SPRAY = BeastFx.type("beast_spray");
    public static final DeferredHolder<ParticleType<?>, Glow.Type> INK = BeastFx.type("beast_ink");
    public static final DeferredHolder<ParticleType<?>, Glow.Type> MAGMA = BeastFx.type("beast_magma");
    public static final DeferredHolder<ParticleType<?>, Glow.Type> DUST = BeastFx.type("beast_dust");
    public static final DeferredHolder<ParticleType<?>, Glow.Type> THICK = BeastFx.type("beast_thick_smoke");
    public static final DeferredHolder<ParticleType<?>, Glow.Type> FIRE = BeastFx.type("beast_fire");
    public static final DeferredHolder<ParticleType<?>, Glow.Type> EMBER = BeastFx.type("beast_ember");
    public static final DeferredHolder<ParticleType<?>, Glow.Type> FIERY = BeastFx.type("beast_fiery_smoke");
    public static final DeferredHolder<ParticleType<?>, Glow.Type> CHUNK = BeastFx.type("beast_chunk");
    public static final DeferredHolder<ParticleType<?>, Glow.Type> BOLT = BeastFx.type("beast_bolt");
    public static final DeferredHolder<ParticleType<?>, Glow.Type> RIFT = BeastFx.type("beast_rift");
    public static final DeferredHolder<ParticleType<?>, Glow.Type> WARD = BeastFx.type("beast_ward");
    public static final DeferredHolder<ParticleType<?>, Glow.Type> SPELL = BeastFx.type("beast_spell");
    public static final DeferredHolder<ParticleType<?>, Glow.Type> SKYFIRE = BeastFx.type("beast_skyfire");
    private static final List<Pending> PENDING = new ArrayList<Pending>();
    public static int peak;
    public static Consumer<Batch> CLIENT;

    private BeastFx() {
    }

    private static DeferredHolder<ParticleType<?>, Glow.Type> type(String name) {
        return TYPES.register(name, Glow.Type::new);
    }

    static void register(IEventBus bus) {
        TYPES.register(bus);
        NeoForge.EVENT_BUS.addListener((com.groid.cinematics.added.bestiary.neo.neoforge.event.tick.ServerTickEvent.Post e) -> {
            BeastFx.flush();
            SlowMo.tick(e.getServer());
        });
    }

    public static void one(ServerLevel l, DeferredHolder<ParticleType<?>, Glow.Type> t, int colour, float size, Vec3 at, Vec3 v) {
        if (PENDING.size() > 8000) {
            return;
        }
        PENDING.add(new Pending(l, BuiltInRegistries.PARTICLE_TYPE.getId(t.get()), colour, size, at.x, at.y, at.z, (float)v.x, (float)v.y, (float)v.z));
    }

    private static void flush() {
        if (PENDING.isEmpty()) {
            return;
        }
        peak = Math.max(peak, PENDING.size());
        HashMap<ServerLevel, List> by = new HashMap<ServerLevel, List>();
        for (Pending p : PENDING) {
            by.computeIfAbsent(p.level, k -> new ArrayList()).add(p);
        }
        PENDING.clear();
        by.forEach((level, list) -> {
            for (ServerPlayer pl : level.players()) {
                ArrayList<Batch.One> mine = new ArrayList<Batch.One>();
                for (Pending p : (List<Pending>) (List) list) {
                    if (!(pl.distanceToSqr(p.x, p.y, p.z) < 9216.0)) continue;
                    mine.add(new Batch.One(p.type, p.colour, p.size, p.x, p.y, p.z, p.vx, p.vy, p.vz));
                }
                for (int i = 0; i < mine.size(); i += 512) {
                    PacketDistributor.sendToPlayer(pl, new Batch(mine.subList(i, Math.min(mine.size(), i + 512))), new CustomPacketPayload[0]);
                }
            }
        });
    }

    public static void burst(ServerLevel l, DeferredHolder<ParticleType<?>, Glow.Type> t, int colour, float size, Vec3 at, int n, double spread, double speed, double lift) {
        RandomSource r = l.random;
        for (int i = 0; i < n; ++i) {
            Vec3 p = at.add((r.nextDouble() - 0.5) * 2.0 * spread, (r.nextDouble() - 0.5) * spread, (r.nextDouble() - 0.5) * 2.0 * spread);
            Vec3 v = new Vec3(r.nextGaussian() * speed, r.nextDouble() * lift, r.nextGaussian() * speed);
            BeastFx.one(l, t, colour, size * (0.7f + r.nextFloat() * 0.6f), p, v);
        }
    }

    public static void death(LivingEntity e, int t, int total, int colour) {
        Level level = e.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel l = (ServerLevel)level;
        Vec3 mid = e.position().add(0.0, (double)e.getBbHeight() * 0.5, 0.0);
        if (t == 1) {
            Area.shake(l, e.position(), 0.9f, 32.0f, 30);
            SlowMo.died(e);
            for (ServerPlayer p : l.players()) {
                if (!(p.distanceToSqr((Entity)e) < 6400.0)) continue;
                p.addEffect(new MobEffectInstance(V.effect(Beasts.FALL), 36, 0, true, false, false));
            }
        }
        if (t % 3 == 0) {
            for (int k = 0; k < 6; ++k) {
                Vec3 p = mid.add(l.random.nextGaussian() * (double)e.getBbWidth() * 0.4, l.random.nextGaussian() * (double)e.getBbHeight() * 0.3, l.random.nextGaussian() * (double)e.getBbWidth() * 0.4);
                BeastFx.one(l, SPARK, colour, 1.2f, (Vec3)p, new Vec3(0.0, 0.08 + l.random.nextDouble() * 0.12, 0.0));
            }
        }
        if (t == total - 1) {
            BeastFx.burst(l, SPARK, colour, 1.6f, mid, 80, (double)e.getBbWidth() * 0.6, 0.35, 0.4);
            BeastFx.burst(l, SMOKE, 5920336, 3.0f, mid, 30, (double)e.getBbWidth() * 0.5, 0.06, 0.08);
            l.playSound(null, e.blockPosition(), BeastSounds.BEAST_FALL.get(), SoundSource.HOSTILE, 6.0f, 1.0f);
            // GROID: no "<boss> defeated" title
        }
    }

    public static void ring(ServerLevel l, int colour, Vec3 at, double radius, int n) {
        for (int i = 0; i < n; ++i) {
            double a = (double)i * Math.PI * 2.0 / (double)n;
            Vec3 d = new Vec3(Math.cos(a), 0.0, Math.sin(a));
            BeastFx.one(l, DUST, colour, 1.6f, at.add(d.scale(radius * 0.3)).add(0.0, 0.2, 0.0), d.scale(0.18 + l.random.nextDouble() * 0.08).add(0.0, 0.02, 0.0));
        }
    }

    public static void jet(ServerLevel l, DeferredHolder<ParticleType<?>, Glow.Type> t, int colour, float size, Vec3 from, Vec3 dir, int n, double speed, double spread) {
        RandomSource r = l.random;
        for (int i = 0; i < n; ++i) {
            Vec3 v = dir.normalize().add(r.nextGaussian() * spread, r.nextGaussian() * spread * 0.6, r.nextGaussian() * spread).scale(speed * (0.7 + r.nextDouble() * 0.5));
            BeastFx.one(l, t, colour, size * (0.8f + r.nextFloat() * 0.5f), from, v);
        }
    }

    static {
        CLIENT = b -> {};
    }

    private record Pending(ServerLevel level, int type, int colour, float size, double x, double y, double z, float vx, float vy, float vz) {
    }

    public record Batch(List<One> all) implements CustomPacketPayload
    {
        public static final CustomPacketPayload.Type<Batch> TYPE = new CustomPacketPayload.Type(new ResourceLocation("bestiary", "beast_fx"));
        public static final StreamCodec<ByteBuf, Batch> STREAM_CODEC = StreamCodec.of((buf, b) -> {
            ByteBufCodecs.VAR_INT.encode(buf, b.all.size());
            for (One o : b.all) {
                ByteBufCodecs.VAR_INT.encode(buf, o.type);
                buf.writeInt(o.colour);
                buf.writeFloat(o.size);
                buf.writeDouble(o.x);
                buf.writeDouble(o.y);
                buf.writeDouble(o.z);
                buf.writeFloat(o.vx);
                buf.writeFloat(o.vy);
                buf.writeFloat(o.vz);
            }
        }, buf -> {
            int n = (Integer)ByteBufCodecs.VAR_INT.decode(buf);
            ArrayList<One> all = new ArrayList<One>(n);
            for (int i = 0; i < n; ++i) {
                all.add(new One((Integer)ByteBufCodecs.VAR_INT.decode(buf), buf.readInt(), buf.readFloat(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat(), buf.readFloat(), buf.readFloat()));
            }
            return new Batch(all);
        });

        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public record One(int type, int colour, float size, double x, double y, double z, float vx, float vy, float vz) {
        }
    }
}

