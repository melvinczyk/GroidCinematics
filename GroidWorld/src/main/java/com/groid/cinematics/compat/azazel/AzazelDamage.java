package com.groid.cinematics.compat.azazel;

import com.benji.netherman.NetherExp;
import com.benji.netherman.config.AzazelConfig;
import com.benji.netherman.entity.AzazelEntity;
import com.benji.netherman.entity.AzazelSpikeEntity;
import com.benji.netherman.entity.AzazelSpikesProjectileEntity;
import com.benji.netherman.entity.AzazelSplashEntity;
import com.benji.netherman.entity.CrimsonArrowEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * What the Divine Chariot's blows take, all on one scale: a share of his live attack damage ({@link AzazelFight#damage}: the datapack's and
 * Auto Leveling's), so nothing of his hits like nothing against a levelled player (docs/BOSS_DAMAGE_AUDIT.md).
 * <ul>
 * <li>Our blows ({@link #strike}) are already on it.</li>
 * <li>The mod's own, written as fixed config numbers, are put on it as they land: his launch, pull, wind and wheel (their config over the launch's
 *     8, so their ratios stay), his Splash, his flying spikes, his fangs and arrows, his lasers and his Midas ring.</li>
 * <li>The mod's ground spike ({@code AzazelSpikeEntity}) strikes everything but its owner, five times, from a tick it is not yet seen and only
 *     where its chain stands: the ones he raises are tagged and their own strikes cancelled; ours land when the chain is up, on the whole
 *     ring drawn for them ({@link #spikeStrike}), never on his statues or his congregation.</li>
 * </ul>
 */
public final class AzazelDamage {
    /** On the spikes he raises: their own strikes are cancelled, ours land. */
    static final String SPIKE = "GroidChariotSpike";
    /** On the arrows of his volley: their damage is already ours. */
    static final String ARROW = "GroidChariotArrow";
    /** The mod's launch damage (its config default): his own moves are put on our scale as their config over this. */
    private static final float OWN_REF = 8F;

    /** Set while one of our blows is dealt, so it is not scaled again. */
    private static boolean ours;

    private AzazelDamage() {}

    /** One of our blows: {@code dmg} as his attack, never scaled again. */
    static boolean strike(AzazelEntity a, LivingEntity v, float dmg) {
        return strike(v, a.damageSources().mobAttack(a), dmg);
    }

    static boolean strike(LivingEntity v, DamageSource src, float dmg) {
        ours = true;
        try {
            v.invulnerableTime = 0;
            return com.groid.cinematics.boss.BossScale.own(() -> v.hurt(src, dmg));    // already its attack's
        } finally {
            ours = false;
        }
    }

    /** The phase his blows are scaled at. */
    static int phase(AzazelEntity a) {
        return Math.min(2, a.getEntityData().get(AzazelEntity.PHASE_STATE));
    }

    /**
     * A spike's strike, when its chain stands: everyone in the ring of {@code r} drawn for it (their body, not their feet), a share of his
     * blow, the mod's Wither, held in the dust a moment. Drawn as the impact of one of Paimon's blades.
     */
    static void spikeStrike(ServerLevel level, AzazelEntity a, Vec3 at, double r, float share) {
        float dmg = AzazelFight.damage(a, phase(a)) * share;
        int wither = AzazelConfig.HUMAN_SPIKE_WITHER_DURATION.get();
        AzazelPaimonFx.cast(a, AzazelPaimonFx.HALO, AzazelPaimonFx.IMPACT, at.add(0, 0.1, 0), at.add(0, 3, 0), (float) r, 14, 980);
        for (LivingEntity v : AzazelFight.near(level, a, at, r, 3.2)) {
            if (!AzazelFight.hit(a, v, dmg, at, 0.2, 0.35)) continue;
            if (wither > 0) v.addEffect(new MobEffectInstance(MobEffects.WITHER, wither, 1));
            v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
        }
    }

    /** The mod's spikes he raised strike nothing themselves (ours do, {@link #spikeStrike}). */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onAttack(LivingAttackEvent event) {
        DamageSource src = event.getSource();
        if (ours || src.getEntity() != null || !src.is(DamageTypes.MAGIC) || !(event.getEntity().level() instanceof ServerLevel level)) return;
        LivingEntity v = event.getEntity();
        if (!level.getEntitiesOfClass(AzazelSpikeEntity.class, v.getBoundingBox().inflate(0.5), sp -> sp.getTags().contains(SPIKE)).isEmpty())
            event.setCanceled(true);
    }

    /** The mod's own blows of his, put on our scale (see the class). Before armour, so armour, shred and pierce still apply. */
    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (ours || !(event.getEntity() instanceof Player) || !(event.getEntity().level() instanceof ServerLevel level) || !AzazelFight.on()) return;
        DamageSource src = event.getSource();
        Entity by = src.getEntity(), direct = src.getDirectEntity();
        float amount = event.getAmount();
        AzazelEntity a = by instanceof MirrorChariot m ? m.of : by instanceof AzazelEntity c ? c : null;
        if (a != null) {
            float dmg = AzazelFight.damage(a, phase(a));
            // launch, pull, wind, wheel; BossScale (HIGH, before us) already multiplied the mod's number: undo it, or it counts twice
            if (direct == by) amount = dmg * amount / OWN_REF / (by == a ? com.groid.cinematics.boss.BossScale.of(a, 8F) : 1F);
            else if (direct instanceof AzazelSplashEntity) amount = dmg * 0.8F;
            else if (direct instanceof AzazelSpikesProjectileEntity) amount = dmg * 0.45F;
            else if (direct instanceof EvokerFangs) amount = dmg * 0.5F;
            else if (direct instanceof CrimsonArrowEntity arrow && !arrow.getTags().contains(ARROW)) amount = dmg * 0.2F;
            else return;
            com.groid.cinematics.GroidCinematics.LOG.info("[azazel] his own {} on {}: {} -> {}", direct == null ? "?" : direct.getType().toShortString(), event.getEntity().getName().getString(), event.getAmount(), amount);
            event.setAmount(amount);
            return;
        }
        if (by != null) return;
        // what the mod deals with no source: his lasers (magic), his Midas ring (fire), the arrows he rains (no owner)
        AzazelEntity near = AzazelFight.fightingNear(level, event.getEntity().position());
        if (near == null) return;
        int state = near.getEntityData().get(AzazelEntity.ATTACK_STATE);
        float dmg = AzazelFight.damage(near, phase(near));
        if (src.is(DamageTypes.MAGIC) && NetherExp.LASER.isPresent()
                && !level.getEntities(NetherExp.LASER.get(), event.getEntity().getBoundingBox().inflate(2.5), e -> true).isEmpty()) amount = dmg * 0.35F;
        else if (src.is(DamageTypeTags.IS_FIRE) && state == MIDAS && Math.abs(amount - AzazelConfig.MIDAS_FIRE_DAMAGE.get().floatValue()) < 0.01F) amount = dmg * 0.6F;
        else if (direct instanceof AbstractArrow arrow && arrow.getOwner() == null && state == ARROWS) amount = dmg * 0.25F;
        else return;
        com.groid.cinematics.GroidCinematics.LOG.info("[azazel] his own {} (no source) on {}: {} -> {}", src.getMsgId(), event.getEntity().getName().getString(), event.getAmount(), amount);
        event.setAmount(amount);
    }

    /** The mod's attack states: his arrows (rain, fangs, lasers), his Midas ring. */
    private static final int ARROWS = 4, MIDAS = 13;
}
