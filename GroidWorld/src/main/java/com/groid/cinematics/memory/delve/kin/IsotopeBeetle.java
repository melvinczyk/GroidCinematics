package com.groid.cinematics.memory.delve.kin;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Isotope Beetle (Toxic Caves, new): a heavy beetle with uranium crystals glowing between its parted wing cases. Anyone within five blocks
 * soaks up its glow: a radiation meter (shown over the hotbar) fills, faster within two and a half blocks and twice as fast while it flares
 * (wing cases thrown open, crystals blazing, for a second and a half). At full the meter bursts (heavy magic damage, wither) and empties;
 * out of its light the meter drains. Up close it bites. Answer: fight it in short trips in and out, step away when it flares.
 */
public class IsotopeBeetle extends Kin {
    private static final int FULL = 100;
    private final Map<UUID, Integer> rads = new HashMap<>();
    private int flareUntil;

    public IsotopeBeetle(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("flare", "flare", 32, 200, 0, 8, 6, true, e -> true, (tg, t) -> {
            if (t == 6) { flareUntil = tickCount + 30; sound(SoundEvents.BEACON_POWER_SELECT, 1.2f, 0.6f); }
            if (t > 6 && t < 26 && t % 3 == 0) particles(dust(1.6f), position().add(0, 1.0, 0), 10, 1.5, 0.05);
        });
        move("bite", "bite", 12, 25, 0, 2.6, 10, true, e -> true, (tg, t) -> {
            if (t == 6) { sound(SoundEvents.EVOKER_FANGS_ATTACK, 0.8f, 1.4f); hitArc(2.8, 55, dmg(), 0.5); }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.ARMOR, 8).add(Attributes.ATTACK_DAMAGE, 5)
                .add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.KNOCKBACK_RESISTANCE, 0.7).add(Attributes.FOLLOW_RANGE, 20);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || isDeadOrDying()) return;
        boolean flaring = tickCount < flareUntil;
        if (tickCount % 4 == 0) particles(dust(0.9f), position().add(0, 0.9, 0), 1, 0.3, 0.01);
        for (Player p : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(8))) {
            if (p.isCreative() || p.isSpectator()) continue;
            double d = distanceTo(p);
            int r = rads.getOrDefault(p.getUUID(), 0);
            if (d < 5) r += (d < 2.5 ? 2 : 1) * (flaring ? 2 : 1);
            else r -= 2;
            r = Math.max(0, r);
            if (r >= FULL) {
                p.hurt(damageSources().indirectMagic(this, this), 8);
                p.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
                particles(ParticleTypes.GLOW, p.position().add(0, 1, 0), 20, 0.5, 0.1);
                sound(SoundEvents.GENERIC_EXPLODE, 0.6f, 1.8f);
                r = 0;
            }
            if (r == 0) rads.remove(p.getUUID()); else rads.put(p.getUUID(), r);
            if (r > 0 && tickCount % 5 == 0) {
                int bars = r * 20 / FULL;
                p.displayClientMessage(Component.literal("Radiation ").withStyle(ChatFormatting.GREEN)
                        .append(Component.literal("|".repeat(bars)).withStyle(r > 70 ? ChatFormatting.RED : ChatFormatting.GREEN))
                        .append(Component.literal("|".repeat(20 - bars)).withStyle(ChatFormatting.DARK_GRAY)), true);
            }
        }
    }

    @Override
    protected double preferredRange() {
        return 2.2;
    }

    @Override
    protected int tint() {
        return 0x72DE28;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 24;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BEACON_AMBIENT;
    }

    @Override
    protected float getSoundVolume() {
        return 0.4f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.SHULKER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SHULKER_DEATH;
    }
}
