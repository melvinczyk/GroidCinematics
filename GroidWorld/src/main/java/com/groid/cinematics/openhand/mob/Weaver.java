package com.groid.cinematics.openhand.mob;

import com.groid.cinematics.openhand.HandFx;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * The Weaver: a many-armed cultist that weaves the dark into the ground. Two workings, one at a time: the <b>weave</b> (a ring of threads drawn under up to three
 * players; a second later it closes and holds whoever is still in it, rooted and withering) and the <b>mend</b> (it stitches the wounds of the cult's own about
 * it). And always, a gold <b>thread</b> runs from it to one of the cult's own nearby: while the thread holds (and the Weaver lives) the bound one takes half of every
 * blow. It wears the Gehinnom Guard's gilded disc on its crown. It is the one to kill first, and it knows.
 */
public final class Weaver extends OccultMob {
    private static final int WEAVE_EVERY = 150, WEAVE_WARN = 24, MEND_EVERY = 110;
    private static final double RING = 3.2, THREAD_R = 14;
    private static final int THREAD_TICKS = 200;
    private final List<Vec3> rings = new ArrayList<>();
    private int weaveLands, nextWeave = 60, nextMend = 90, nextThread = 40;
    private OccultMob threaded;

    public Weaver(EntityType<? extends Monster> type, Level level) {
        super(type, level, "weaver", null, 0, null, 30);
    }

    public static AttributeSupplier.Builder attributes() {
        return stats(210, 10, 20, 0.27);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new HoldRangeGoal(this, 8, 16, 0.95));
    }

    @Override
    protected String[] moves() {
        return new String[]{"attack"};
    }

    /** The thread (server, every tick, target or not): bound to one of the cult's own within reach, drawn while it holds, tied again when it lapses. */
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof ServerLevel level) || isRising()) return;
        if (threaded != null && (!threaded.isAlive() || threaded.distanceTo(this) > THREAD_R + 4 || !threaded.bound())) threaded = null;
        if (threaded == null && tickCount >= nextThread) {
            nextThread = tickCount + 40;
            OccultMob best = null;
            for (OccultMob m : level.getEntitiesOfClass(OccultMob.class, getBoundingBox().inflate(THREAD_R), e -> e != this && e.isAlive() && !(e instanceof Weaver) && !(e instanceof Believer) && !e.bound()))
                if (best == null || m.getMaxHealth() > best.getMaxHealth()) best = m;           // the strongest it can reach: the Gilded first, the Bell-Ringer next
            if (best != null) {
                best.bind(this, THREAD_TICKS);
                threaded = best;
                sound(SoundEvents.SPIDER_AMBIENT, 1.0F, 1.4F);
            }
        }
        if (threaded != null && tickCount % 4 == 0)
            HandFx.line(level, position().add(0, getBbHeight() * 0.7, 0), threaded.position().add(0, threaded.getBbHeight() * 0.6, 0), HandFx.GOLD);
        if (threaded != null && !threaded.bound()) {
            threaded = null;
            nextThread = tickCount + 20;
        }
    }

    @Override
    protected boolean winding() {
        return !rings.isEmpty();
    }

    @Override
    protected void work(ServerLevel level, LivingEntity t) {
        if (!rings.isEmpty()) {
            for (Vec3 c : rings) {
                HandFx.ring(level, c, RING, 28, HandFx.CRIMSON);
                HandFx.ring(level, c, RING * 0.55, 16, HandFx.DEEP);
            }
            if (tickCount >= weaveLands) {
                for (Vec3 c : rings) {
                    HandFx.column(level, c, RING * 0.7, 2.2);
                    HandFx.column(level, c, RING * 0.5, 2);
                    for (Player p : playersNear(c, RING)) {
                        p.hurt(working(), (float) (getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.7));
                        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 6));            // rooted for three seconds, near enough
                        p.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0));
                    }
                }
                sound(SoundEvents.SPIDER_AMBIENT, 1.4F, 0.4F);
                rings.clear();
                nextWeave = tickCount + WEAVE_EVERY;
                busyUntil = tickCount + 15;
            }
            return;
        }
        if (tickCount >= nextMend) {
            nextMend = tickCount + MEND_EVERY;
            boolean any = false;
            for (OccultMob m : level.getEntitiesOfClass(OccultMob.class, getBoundingBox().inflate(14), e -> e != this && e.isAlive() && !(e instanceof LadderBoss) && e.getHealth() < e.getMaxHealth() * 0.75F)) {   // never the ladder: its caps would be mended away
                m.heal(m.getMaxHealth() * 0.10F);
                HandFx.line(level, position().add(0, 2, 0), m.position().add(0, m.getBbHeight() * 0.6, 0), HandFx.GOLD);
                any = true;
            }
            if (any) {
                play("attack", 20);
                sound(SoundEvents.EVOKER_CAST_SPELL, 1.0F, 0.6F);
                return;
            }
        }
        if (tickCount >= nextWeave && distanceTo(t) < 24) {
            List<Player> victims = playersNear(position(), 24);
            victims.sort(java.util.Comparator.comparingDouble(p -> p.distanceToSqr(this)));
            for (int i = 0; i < Math.min(3, victims.size()); i++) {
                Player p = victims.get(i);
                Vec3 lead = p.position().add(p.getDeltaMovement().multiply(1, 0, 1).scale(8));
                rings.add(new Vec3(lead.x, p.getY(), lead.z));
            }
            if (!rings.isEmpty()) {
                weaveLands = tickCount + WEAVE_WARN;
                play("attack", WEAVE_WARN);
                sound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.2F, 0.5F);
            } else nextWeave = tickCount + 40;
        }
    }
}
