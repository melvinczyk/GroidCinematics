package com.groid.cinematics.added.beast;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.level.ExplosionEvent;

/**
 * GROID 0.255: a beast reacts to the world, not only to its prey (docs/beasts/BEAST_PLAYBOOK.md, Phase 4). Each reaction is a one-shot of its own,
 * played only where the beast has that clip, through the Hunt's REACT act (it holds the beast for the clip):
 * <ul>
 * <li>{@code g_shake_water}: out of deep water, it shakes itself off.</li>
 * <li>{@code g_sonic_reel}: a blast within 24 blocks (an explosion) makes it cringe and shake its head (Nargacuga's hearing).</li>
 * <li>{@code g_startle}: hurt while it had no prey, it jumps aside, hissing.</li>
 * <li>{@code g_hot_hop}: lava, fire or magma under its feet: it springs up shaking a paw.</li>
 * <li>{@code g_turf_threat}: calm, another kind of beast within 20 blocks: a threat display at it.</li>
 * <li>{@code g_drink}: calm, at the water's edge, now and then: it drinks.</li>
 * <li>{@code g_victory} / {@code g_eat}: it killed a player (it sits back over it) or an animal (it tears at the kill).</li>
 * </ul>
 */
public final class BeastReact {
    private BeastReact() {}

    private static final String WET = "BeastReactWet", AT = "BeastReactAt", TURF = "BeastReactTurf", DRINK = "BeastReactDrink";

    /** Plays the reaction if it has the clip, is not in a move or another act, and has not reacted for {@code gap} ticks. */
    static boolean react(Mob mob, String clip, int gap) {
        if (!(mob.level() instanceof ServerLevel level) || !Hunt.has(mob, clip) || BeastKit.active(mob)) return false;
        Hunt.State s = Hunt.state(mob);
        if (s.act != Hunt.Act.FIGHT) return false;
        var data = mob.getPersistentData();
        if (mob.tickCount - data.getInt(AT) < gap && data.getInt(AT) <= mob.tickCount) return false;
        data.putInt(AT, mob.tickCount);
        Hunt.act(level, mob, s, Hunt.Act.REACT, clip);
        return true;
    }

    private static void face(Mob mob, Vec3 at) {
        float yaw = (float) (Math.atan2(at.z - mob.getZ(), at.x - mob.getX()) * 180 / Math.PI) - 90F;
        mob.setYRot(yaw);
        mob.yBodyRot = yaw;
        mob.yHeadRot = yaw;
    }

    private static boolean hot(BlockState b) {
        return b.is(Blocks.MAGMA_BLOCK) || b.is(Blocks.FIRE) || b.is(Blocks.SOUL_FIRE) || b.is(Blocks.CAMPFIRE) || b.is(Blocks.LAVA);
    }

    public static void tick(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (e.level().isClientSide() || !(e instanceof Mob mob) || !mob.isAlive() || !Hunt.enabled(mob)) return;
        if (mob.tickCount % 5 != 0) return;
        var data = mob.getPersistentData();
        boolean deep = mob.isInWater() && mob.getFluidHeight(FluidTags.WATER) > 0.8;
        if (deep) data.putBoolean(WET, true);
        else if (data.getBoolean(WET) && mob.onGround()) {
            data.putBoolean(WET, false);
            react(mob, "g_shake_water", 40);
            return;
        }
        BlockPos under = mob.blockPosition();
        if (mob.isInLava() || hot(mob.level().getBlockState(under)) || hot(mob.level().getBlockState(under.below()))) {
            if (react(mob, "g_hot_hop", 30)) BeastKit.push(mob, BeastBody.forward(mob).scale(0.5).add(0, 0.5, 0), 4);
            return;
        }
        if (mob.getTarget() != null || mob.isAggressive()) return;
        if (mob.tickCount - data.getInt(TURF) > 600 || data.getInt(TURF) > mob.tickCount) {
            for (Mob o : mob.level().getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(20), o -> o != mob && o.isAlive() && Hunt.enabled(o) && o.getClass() != mob.getClass())) {
                data.putInt(TURF, mob.tickCount);
                face(mob, o.position());
                react(mob, "g_turf_threat", 100);
                return;
            }
        }
        if ((mob.tickCount - data.getInt(DRINK) > 1200 || data.getInt(DRINK) > mob.tickCount) && mob.getRandom().nextInt(30) == 0 && Hunt.has(mob, "g_drink")) {
            Vec3 f = BeastBody.forward(mob);
            BeastBody.Profile p = BeastBody.of(mob);
            double reach = p == null ? 3 : p.front() + 1;
            BlockPos w = BlockPos.containing(mob.getX() + f.x * reach, mob.getY() - 0.5, mob.getZ() + f.z * reach);
            if (mob.level().getFluidState(w).is(FluidTags.WATER) || mob.level().getFluidState(w.below()).is(FluidTags.WATER)) {
                data.putInt(DRINK, mob.tickCount);
                react(mob, "g_drink", 100);
            }
        }
    }

    public static void explosion(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Vec3 at = event.getExplosion().getPosition();
        for (Mob mob : level.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(at, at).inflate(24), m -> m.isAlive() && Hunt.enabled(m))) {
            if (react(mob, "g_sonic_reel", 200)) level.playSound(null, mob.blockPosition(), SoundEvents.PHANTOM_HURT, SoundSource.HOSTILE, 2.0F, 0.5F);
        }
    }

    public static void damaged(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide() || !Hunt.enabled(mob)) return;
        if (mob.getTarget() == null && !mob.isAggressive() && Hunt.state(mob).act == Hunt.Act.FIGHT) react(mob, "g_startle", 200);
    }

    public static void death(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof Mob mob) || mob.level().isClientSide() || !Hunt.enabled(mob)) return;
        LivingEntity dead = event.getEntity();
        Player next = mob.level().getNearestPlayer(mob, 24);
        if (next != null && next != dead && !next.isCreative() && !next.isSpectator()) return;   // still a fight
        String clip = dead instanceof Player ? "g_victory" : "g_eat";
        Mob m = mob;
        BeastKit.later((ServerLevel) mob.level(), 10, () -> {
            if (!m.isAlive()) return;
            face(m, dead.position());
            react(m, clip, 0);
        });
    }
}
