package com.groid.cinematics.added.beast.fx;

import com.mojang.serialization.Codec;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * GROID: the beasts' hit effects, sprite strips from Cursed Fate and its Kashimo addon (their own effects are Photon files the pack cannot run): cut
 * into frames and made white by {@code tools/port_cursedfate_fx.py}, tinted here to each beast's colour. Few and short on purpose: one effect for one
 * event, never a shower (the owner: busy effects read as noise).
 * <ul>
 * <li>{@link Kind#IMPACT} a disc breaking into rings (a blow lands), {@link Kind#SLASH} a crescent cut (claws, tails), {@link Kind#CROSS} an X cut (a
 * heavy rend), {@link Kind#CLASH} the flash of a heavy blow (a charge, a slam), {@link Kind#SPARK} a spark burst (a weak point struck, armour
 * ringing), {@link Kind#BOLT} a crackle of lightning (the thunder beasts), {@link Kind#PUFF} dust, {@link Kind#RING} a ring laid flat on the ground,
 * growing (a slam, a shockwave, a landing).</li>
 * <li>Server: {@link #spawn}; colours: {@link #tint} reads the move's own particle (fire orange, frost blue, thunder yellow...).</li>
 * </ul>
 * docs/beasts/MHEF.md "Effects", credits docs/THIRD_PARTY.md.
 */
public final class Cfx {
    private Cfx() {}

    public enum Kind {
        IMPACT(10, false), SLASH(9, false), RING(16, true), SPARK(8, false), CLASH(9, false), PUFF(14, false), BOLT(8, false), CROSS(10, false);

        public final int life;
        public final boolean flat;

        Kind(int life, boolean flat) {
            this.life = life;
            this.flat = flat;
        }
    }

    static final DeferredRegister<ParticleType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, "groidcinematics");
    private static final Map<Kind, RegistryObject<ParticleType<CfxOptions>>> TYPES = new EnumMap<>(Kind.class);

    static {
        for (Kind k : Kind.values()) {
            TYPES.put(k, REGISTRY.register("cfx_" + k.name().toLowerCase(java.util.Locale.ROOT), () -> new ParticleType<CfxOptions>(true, CfxOptions.DESERIALIZER) {
                private Codec<CfxOptions> codec;

                @Override
                public Codec<CfxOptions> codec() {
                    if (this.codec == null) this.codec = CfxOptions.codec(this);
                    return this.codec;
                }
            }));
        }
    }

    public static void init(IEventBus modBus) {
        REGISTRY.register(modBus);
    }

    /** Client, mod bus. */
    public static void providers(RegisterParticleProvidersEvent e) {
        for (Kind k : Kind.values()) e.registerSpriteSet(TYPES.get(k).get(), sprites -> new CfxParticle.Provider(sprites, k));
    }

    /** One effect at {@code at}: {@code rgb} its colour, {@code size} in blocks across, {@code roll} the cut's angle in degrees. */
    public static void spawn(ServerLevel level, Kind k, Vec3 at, int rgb, float size, float roll) {
        level.sendParticles(new CfxOptions(TYPES.get(k).get(), rgb, size, roll), at.x, at.y, at.z, 1, 0, 0, 0, 0);
    }

    /** The colour of a move from its own particle: fire, frost, thunder, soul fire, water, venom and mud (dust), rock (its block's map colour). */
    public static int tint(ServerLevel level, ParticleOptions fx) {
        if (fx == null) return 0xFFFFFF;
        var t = fx.getType();
        if (t == ParticleTypes.FLAME || t == ParticleTypes.LAVA || t == ParticleTypes.SMALL_FLAME) return 0xFF8A2E;
        if (t == ParticleTypes.SOUL_FIRE_FLAME || t == ParticleTypes.SOUL) return 0x52E0FF;
        if (t == ParticleTypes.SNOWFLAKE || t == ParticleTypes.ITEM_SNOWBALL) return 0xA8E4FF;
        if (t == ParticleTypes.ELECTRIC_SPARK) return 0xFFE45A;
        if (t == ParticleTypes.SPLASH || t == ParticleTypes.BUBBLE) return 0x5AB8FF;
        if (t == ParticleTypes.LARGE_SMOKE || t == ParticleTypes.SMOKE) return 0xB0B0B0;
        if (fx instanceof DustParticleOptions d) {
            var c = d.getColor();
            return ((int) (c.x() * 255) << 16) | ((int) (c.y() * 255) << 8) | (int) (c.z() * 255);
        }
        if (fx instanceof BlockParticleOption b) {
            int c = b.getState().getMapColor(level, BlockPos.ZERO).col;
            return c == 0 ? 0xC8C0B0 : lighter(c);
        }
        return 0xFFFFFF;
    }

    /** Halfway to white: a sprite in a stone's own grey would vanish against stone. */
    private static int lighter(int c) {
        int r = (c >> 16) & 255, g = (c >> 8) & 255, b = c & 255;
        return ((r + 255) / 2 << 16) | ((g + 255) / 2 << 8) | (b + 255) / 2;
    }

    /** Whether a move's particle is thunder (its hits crackle instead of ringing). */
    public static boolean thunder(ParticleOptions fx) {
        return fx != null && fx.getType() == ParticleTypes.ELECTRIC_SPARK;
    }
}
