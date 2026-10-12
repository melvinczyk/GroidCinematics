package com.groid.cinematics.lore.helvar.army;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * <b>Soul-sucking blows.</b> A mob of his marked {@link #TAG} (the Charred knights, the Mutant Soul Skeleton's bolts, the Mutant Soul
 * Knight's blades) does not wound: whatever it strikes is hurt by the same damage as magic that bypasses armour, a stream of souls runs
 * from the victim into it, and it heals on part of what it takes. Applies to what it fires as well as what it swings.
 */
public final class SoulBlows {
    public static final String TAG = "GroidSoulSucker";
    /** After a blow that drinks, this long (2.5 s) before its next one does: in between its blows land as ordinary blows and heal it nothing. Otherwise it would out-heal anyone. */
    public static final int COOLDOWN = 50;
    private static final String NEXT = "GroidDrinkNext";

    private SoulBlows() {}

    public static <T extends Mob> T mark(T m) {
        m.getPersistentData().putBoolean(TAG, true);
        return m;
    }

    /** Fraction of the victim's maximum health one of this mob's blows takes (default: the {@code hostDrain} config, 2%). */
    public static final String DRINK = "GroidDrink";
    private static final String LAST = "GroidDrunkAt";

    private static final String WIN = "GroidDrainWin", SUM = "GroidDrainSum";

    /** Is there room in this second's drink cap ({@code soulDrainCapPerSecond}) for one more drink of {@code fraction} on {@code v}? The first of a second always is. */
    static boolean room(LivingEntity v, float fraction) {
        double cap = com.groid.cinematics.CineConfig.DRAIN_CAP.get();
        if (cap <= 0 || !(v.level() instanceof ServerLevel level)) return true;
        long now = level.getGameTime();
        var d = v.getPersistentData();
        if (now - d.getLong(WIN) >= 20) return true;
        return d.getFloat(SUM) + fraction <= cap + 1e-6;
    }

    private static void spend(LivingEntity v, float fraction, long now) {
        var d = v.getPersistentData();
        if (now - d.getLong(WIN) >= 20) { d.putLong(WIN, now); d.putFloat(SUM, 0F); }
        d.putFloat(SUM, d.getFloat(SUM) + fraction);
    }

    /**
     * Takes {@code fraction} of {@code v}'s <b>maximum</b> health as true damage: armour, absorption, Resistance and protection enchantments
     * do not turn it (only a totem, or a creative/spectator player, does). A stream of souls runs into {@code caster}. Returns what was taken
     * (0 if nothing: too soon after the last, or the victim is not a thing it may drink). {@code force} ignores the half-second between drinks.
     */
    public static float drink(LivingEntity caster, LivingEntity v, float fraction, boolean force) {
        if (!v.isAlive() || Aggro.hosts(v) || !(v.level() instanceof ServerLevel level)) return 0F;
        if (v instanceof Player p && (p.isCreative() || p.isSpectator() || p.getAbilities().invulnerable)) return 0F;
        long now = level.getGameTime();
        if (!force && now - v.getPersistentData().getLong(LAST) < 8) return 0F;
        if (!force && !room(v, fraction)) return 0F;                                   // a crowd of drinkers: past the cap, a blow is an ordinary one
        v.getPersistentData().putLong(LAST, now);
        spend(v, fraction, now);
        float take = Math.max(0.1F, v.getMaxHealth() * fraction);
        take(caster, v, take);
        if (v instanceof Player) {
            SoulFx.stream(level, v, caster, 14);
            level.playSound(null, v.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.4F, 0.5F);
        }
        return take;
    }

    /** Takes exactly {@code take} health off {@code v} (a lethal one through hurt(), so a totem still answers it). */
    private static void take(LivingEntity caster, LivingEntity v, float take) {
        var src = caster.damageSources().indirectMagic(caster, caster);
        if (v.getHealth() - take <= 0.5F) {                          // lethal: through hurt() so a totem still answers it, then by force
            v.invulnerableTime = 0;
            v.hurt(src, 100000F);
            if (v.isAlive() && !v.isDeadOrDying() && v.getHealth() <= 0.5F + take) {
                v.setHealth(0.0F);
                v.die(src);
            }
        } else {
            v.setHealth(v.getHealth() - take);
            v.hurtTime = v.hurtDuration = 10;
            v.animateHurt(0F);
            v.setLastHurtByMob(caster);
        }
    }

    /**
     * The Soul Riders' blow: {@code amount} of true damage that first <b>destroys all the victim's absorption</b> (hearts and the effect), then
     * takes the health the same way {@link #drink} does. No cooldown between blows. A stream of souls runs from a player into {@code caster}.
     * Returns what was taken (0 for a creative player, one of Helvar's own, or a dead thing).
     */
    public static float tear(LivingEntity caster, LivingEntity v, float amount) {
        if (!v.isAlive() || Aggro.hosts(v) || !(v.level() instanceof ServerLevel level)) return 0F;
        if (v instanceof Player p && (p.isCreative() || p.isSpectator() || p.getAbilities().invulnerable)) return 0F;
        strip(v);
        float take = Math.max(0.1F, amount);
        take(caster, v, take);
        if (v instanceof Player) {
            SoulFx.stream(level, v, caster, 10);
            level.playSound(null, v.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.4F, 0.5F);
        }
        return take;
    }

    /** Burns away every absorption heart {@code v} has (and the effect that gave them). True if there was anything to burn. */
    public static boolean strip(LivingEntity v) {
        boolean had = v.getAbsorptionAmount() > 0 || v.hasEffect(net.minecraft.world.effect.MobEffects.ABSORPTION);
        if (!had) return false;
        v.removeEffect(net.minecraft.world.effect.MobEffects.ABSORPTION);
        v.setAbsorptionAmount(0F);
        if (v.level() instanceof ServerLevel l) l.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME, v.getX(), v.getY() + v.getBbHeight() * 0.6, v.getZ(), 14, 0.4, 0.6, 0.4, 0.06);
        return true;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void blow(LivingAttackEvent e) {
        if (!(e.getSource().getEntity() instanceof Mob knight) || !knight.getPersistentData().getBoolean(TAG) || e.getSource().is(DamageTypes.INDIRECT_MAGIC)
                || e.getSource().is(DamageTypes.MAGIC) || Aggro.hosts(e.getEntity())) return;
        if (!(knight.level() instanceof ServerLevel level) || e.getAmount() <= 0 || e.getEntity() == knight) return;
        if (level.getGameTime() < knight.getPersistentData().getLong(NEXT)) return;          // cooling down: an ordinary blow
        LivingEntity v = e.getEntity();
        float f = knight.getPersistentData().contains(DRINK) ? knight.getPersistentData().getFloat(DRINK) : com.groid.cinematics.CineConfig.HOST_DRAIN.get().floatValue();
        if (!room(v, f)) return;                                                         // over the cap this second: the blow lands as an ordinary, armoured one
        e.setCanceled(true);
        float took = drink(knight, v, f, false);
        if (took > 0) {
            knight.getPersistentData().putLong(NEXT, level.getGameTime() + COOLDOWN);
            knight.heal(took * 0.5F);
            if (v instanceof net.minecraft.server.level.ServerPlayer sp) com.groid.cinematics.lore.helvar.Brand.strike(sp, knight);
        }
    }
}
