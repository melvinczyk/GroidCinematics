package com.groid.cinematics.memory.delve;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Vector3f;

import javax.annotation.Nullable;

/**
 * How a set's attacks look, sound and bite (data/groidcinematics/memory/delve/encounters.json, "elements"; docs/delve/ENCOUNTERS.md). Every telegraph,
 * impact and lingering patch a boss, miniboss or elite makes in that set is drawn with these: frost in the Frozen Prison, acid in the Toxic Caves, sparks in the
 * Magnetic Caves. A modded particle or sound that is not installed falls back to the vanilla one named beside it, so nothing is ever missing.
 * {@code telegraph}: where a blow will land (drawn while it winds up); {@code burst}: the blow itself; {@code linger}: ground that stays bad; {@code aura}: the
 * faint sign on a variant's body. {@code effect}: what a blow leaves on you; {@code freeze}: ticks of powder-snow chill (frost).
 */
public record Element(String id, ParticleOptions telegraph, ParticleOptions burst, ParticleOptions linger, ParticleOptions aura, SoundEvent charge, SoundEvent impact,
                      SoundEvent roar, SoundEvent summon, SoundEvent hazard, @Nullable MobEffect effect, int effectTicks, int effectAmp, int freeze, int color,
                      BossEvent.BossBarColor bar, BlockState ward) {

    /** The fallback: soul fire and flame, the delve's old look. */
    public static final Element PLAIN = new Element("plain", ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.FLAME, ParticleTypes.FLAME, ParticleTypes.SOUL,
            SoundEvents.WARDEN_SONIC_CHARGE, SoundEvents.GENERIC_EXPLODE, SoundEvents.RAVAGER_ROAR, SoundEvents.EVOKER_PREPARE_SUMMON, SoundEvents.FIRE_AMBIENT,
            null, 0, 0, 0, 0xFF8A3D, BossEvent.BossBarColor.RED, Blocks.CRYING_OBSIDIAN.defaultBlockState());

    /** A wardstone's block from its id, or crying obsidian. */
    static BlockState block(@Nullable String spec) {
        ResourceLocation id = spec == null ? null : ResourceLocation.tryParse(spec);
        Block b = id == null ? null : ForgeRegistries.BLOCKS.getValue(id);
        return b == null || b == Blocks.AIR ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : b.defaultBlockState();
    }

    /** What a blow of this element leaves on the player it hits. */
    void bite(ServerPlayer p, float share) {
        if (effect != null && effectTicks > 0) p.addEffect(new MobEffectInstance(effect, Math.max(20, (int) (effectTicks * share)), effectAmp));
        if (freeze > 0) p.setTicksFrozen(Math.min(p.getTicksRequiredToFreeze() + 40, p.getTicksFrozen() + (int) (freeze * share)));
    }

    /**
     * A particle from its spec: {@code dust:#rrggbb[:size]} (a coloured dust mote), or a registry id, else {@code fallback}. Only simple particles can be named by
     * id (a modded one that takes options is skipped).
     */
    static ParticleOptions particle(@Nullable String spec, ParticleOptions fallback) {
        if (spec == null || spec.isEmpty()) return fallback;
        if (spec.startsWith("dust:")) {
            String[] s = spec.substring(5).split(":");
            try {
                int rgb = Integer.parseInt(s[0].replace("#", ""), 16);
                float size = s.length > 1 ? Float.parseFloat(s[1]) : 1.4f;
                return new DustParticleOptions(new Vector3f((rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f), size);
            } catch (RuntimeException e) {
                return fallback;
            }
        }
        ResourceLocation id = ResourceLocation.tryParse(spec);
        return id != null && ForgeRegistries.PARTICLE_TYPES.getValue(id) instanceof SimpleParticleType t ? t : fallback;
    }

    static SoundEvent sound(@Nullable String spec, SoundEvent fallback) {
        ResourceLocation id = spec == null ? null : ResourceLocation.tryParse(spec);
        SoundEvent s = id == null ? null : ForgeRegistries.SOUND_EVENTS.getValue(id);
        return s != null ? s : fallback;
    }

    @Nullable
    static MobEffect effect(@Nullable String spec) {
        ResourceLocation id = spec == null ? null : ResourceLocation.tryParse(spec);
        if (id == null) return null;
        MobEffect e = ForgeRegistries.MOB_EFFECTS.getValue(id);
        return e != null ? e : spec.contains("irradiated") || spec.contains("poison") ? MobEffects.POISON : null;
    }
}
