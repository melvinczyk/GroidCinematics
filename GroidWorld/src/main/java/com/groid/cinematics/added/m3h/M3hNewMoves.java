package com.groid.cinematics.added.m3h;

import com.groid.cinematics.added.beast.BeastBody;
import com.groid.cinematics.added.beast.BeastDamage;
import com.groid.cinematics.added.beast.BeastKit;
import com.groid.cinematics.added.m3h.entity.BullfangoEntity;
import com.groid.cinematics.added.mhef.BlockProp;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import static com.groid.cinematics.added.m3h.M3hFx.at;
import static com.groid.cinematics.added.m3h.M3hFx.burst;
import static com.groid.cinematics.added.m3h.M3hFx.ground;
import static com.groid.cinematics.added.m3h.M3hFx.hurtNear;
import static com.groid.cinematics.added.m3h.M3hFx.thud;
import static com.groid.cinematics.added.m3h.M3hFx.toTarget;

/**
 * GROID 0.269: the signature moves of the M3H beasts finished in 0.269 (Zamtrios, Rhenokaika, Bulldrome, Bullfango, Plesioth, Somnacanth, Popo), beyond
 * their blows: real props from the game's own blocks (BlockProp: ice spikes, water geysers, hurled boulders, quills, bubbles), not drawn effects. Their
 * clips: tools/zamtriosremaster_anims.py, rhenokaikaremaster_anims.py, bulldrome_anims.py, bullfangoremaster_anims.py, m3h_extras_anims.py. The mod's own
 * attacks stay and keep running; docs/beasts/M3H_0269.md.
 */
public final class M3hNewMoves {
    private M3hNewMoves() {}

    private static final BlockState[] ICE = {Blocks.PACKED_ICE.defaultBlockState(), Blocks.BLUE_ICE.defaultBlockState(), Blocks.ICE.defaultBlockState()};
    private static final BlockState[] EARTH = {Blocks.COARSE_DIRT.defaultBlockState(), Blocks.ROOTED_DIRT.defaultBlockState(), Blocks.DIRT.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState()};

    // ------------------------------------------------------------------------------------------------------------ Zamtrios

    /** Ice Spike Line: where its fore paws come down, a line of ice spikes erupts toward its prey, one after another. */
    public static void iceSpikeLine(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 dir = toTarget(mob);
        Vec3 c = mob.position().add(BeastBody.forward(mob).scale(3.0));
        thud(level, c, 1.1F);
        for (int i = 0; i < 9; i++) {
            final int k = i;
            BeastKit.later(level, 1 + i * 2, () -> {
                if (!mob.isAlive()) return;
                Vec3 p = c.add(dir.scale(1.6 + k * 1.8)).add(new Vec3(-dir.z, 0, dir.x).scale((k % 2 == 0 ? 0.6 : -0.6)));
                BlockPos g = ground(level, p.x, c.y, p.z);
                if (g != null) BlockProp.icePillar(level, mob, new Vec3(p.x, g.getY() + 1, p.z), 0.8F + 0.04F * k, 18);
            });
        }
    }

    /** Puff-Up Shard Burst: swollen to twice its girth, it bursts: a ring of ice shards flung out all round it, freezing what it catches. */
    public static void shardBurst(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 c = mob.position().add(0, 1.6, 0);
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI * 2 / 16 + level.random.nextDouble() * 0.2;
            Vec3 v = new Vec3(Math.cos(a), 0, Math.sin(a)).scale(0.55 + level.random.nextDouble() * 0.25).add(0, 0.35 + level.random.nextDouble() * 0.2, 0);
            BlockProp.debris(level, mob, ICE[i % ICE.length], c.add(v.scale(2.0)), v, 0.7F + level.random.nextFloat() * 0.4F);
        }
        level.sendParticles(ParticleTypes.SNOWFLAKE, c.x, c.y, c.z, 80, 2.5, 1.0, 2.5, 0.3);
        level.playSound(null, mob.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 2.5F, 0.6F);
        thud(level, mob.position(), 1.2F);
        hurtNear(level, mob, mob.position(), 6.5, BeastDamage.Move.WAVE, 1.2, 0.5);
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(mob.blockPosition()).inflate(6.5, 3, 6.5), Player::isAlive))
            p.setTicksFrozen(Math.min(p.getTicksRequiredToFreeze() + 60, p.getTicksFrozen() + 120));
    }

    // ------------------------------------------------------------------------------------------------------------ Rhenokaika

    /** Quill Storm: the quills shaken off its back fly high and rain down on marked spots round its prey (pointed dripstone, falling point first). */
    public static void quillStorm(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        LivingEntity t = mob.getTarget();
        Vec3 aim = t != null ? t.position() : mob.position().add(BeastBody.forward(mob).scale(8));
        Vec3 back = mob.position().add(0, 3.0, 0);
        for (int i = 0; i < 10; i++)   // up, off its back
            BlockProp.debris(level, mob, Blocks.POINTED_DRIPSTONE.defaultBlockState(), back, new Vec3((level.random.nextDouble() - 0.5) * 0.3, 0.9, (level.random.nextDouble() - 0.5) * 0.3), 0.8F);
        level.playSound(null, mob.blockPosition(), SoundEvents.POINTED_DRIPSTONE_FALL, SoundSource.HOSTILE, 2.0F, 0.6F);
        for (int i = 0; i < 12; i++) {
            double a = level.random.nextDouble() * Math.PI * 2, r = i < 3 ? level.random.nextDouble() * 1.5 : 1.5 + level.random.nextDouble() * 5.0;
            Vec3 spot = aim.add(Math.cos(a) * r, 0, Math.sin(a) * r);
            BlockPos g = ground(level, spot.x, aim.y, spot.z);
            if (g == null) continue;
            Vec3 on = new Vec3(spot.x, g.getY() + 1.05, spot.z);
            level.sendParticles(ParticleTypes.CRIT, on.x, on.y + 0.1, on.z, 8, 0.4, 0, 0.4, 0);   // the mark
            BeastKit.later(level, 22 + i * 2, () -> {
                if (!mob.isAlive()) return;
                BlockProp.debris(level, mob, Blocks.POINTED_DRIPSTONE.defaultBlockState(), on.add(0, 10, 0), new Vec3(0, -1.2, 0), 0.9F);
                BeastKit.later(level, 8, () -> hurtNear(level, mob, on, 1.4, BeastDamage.Move.SPIKE, 0.3, 0.3));
            });
        }
    }

    /** Boulder Uproot: it tears a boulder out of the ground with its horn and hurls it at its prey. */
    public static void boulderUproot(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        LivingEntity t = mob.getTarget();
        Vec3 head = BeastKit.zone(mob, "head");
        if (head == null) head = mob.position().add(BeastBody.forward(mob).scale(3)).add(0, 2, 0);
        Vec3 aim = t != null ? t.position().add(t.getDeltaMovement().scale(14)).add(0, 0.6, 0) : head.add(BeastBody.forward(mob).scale(10));
        Vec3 to = aim.subtract(head);
        BlockProp.debris(level, mob, Blocks.COBBLESTONE.defaultBlockState(), head, new Vec3(to.x / 18.0, 0.36 + to.y / 18.0, to.z / 18.0), 2.6F);
        burst(level, mob, mob.position().add(BeastBody.forward(mob).scale(2.5)), 10, 0.5, 2.5, 0.5);
        level.playSound(null, mob.blockPosition(), SoundEvents.STONE_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
    }

    // ------------------------------------------------------------------------------------------------------------ Bulldrome and Bullfango

    /** Root and Fling: a clod of earth and stone torn up with the tusks and flung at its prey (Bulldrome's is a boulder). */
    public static void rootFling(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        LivingEntity t = mob.getTarget();
        boolean big = !(mob instanceof BullfangoEntity);
        Vec3 head = mob.position().add(BeastBody.forward(mob).scale(big ? 2.4 : 1.2)).add(0, big ? 1.2 : 0.6, 0);
        int n = big ? 3 : 1;
        for (int i = 0; i < n; i++) {
            Vec3 aim = t != null ? t.position().add(t.getDeltaMovement().scale(12)).add((i - 1) * 1.2, 0.5, 0) : head.add(BeastBody.forward(mob).scale(8));
            Vec3 to = aim.subtract(head);
            BlockProp.debris(level, mob, EARTH[(i + level.random.nextInt(4)) % EARTH.length], head, new Vec3(to.x / 15.0, 0.32 + to.y / 15.0, to.z / 15.0), big ? (i == 1 ? 2.0F : 1.3F) : 1.0F);
        }
        level.playSound(null, mob.blockPosition(), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 2.0F, 0.6F);
    }

    /** Stampede Call: Bulldrome bellows and its herd answers: two Bullfango burst in from behind it and charge its prey (at most four about). */
    public static void stampede(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        level.playSound(null, mob.blockPosition(), SoundEvents.HOGLIN_ANGRY, SoundSource.HOSTILE, 3.0F, 0.5F);
        LivingEntity t = mob.getTarget();
        if (t == null) return;
        int near = level.getEntitiesOfClass(BullfangoEntity.class, mob.getBoundingBox().inflate(24)).size();
        Vec3 back = BeastBody.forward(mob).scale(-6);
        for (int i = 0; i < Math.min(2, 4 - near); i++) {
            final int k = i;
            BeastKit.later(level, 10 + i * 12, () -> {
                if (!mob.isAlive()) return;
                Vec3 p = mob.position().add(back).add(new Vec3(-back.z, 0, back.x).normalize().scale(k == 0 ? 3 : -3));
                BlockPos g = ground(level, p.x, mob.getY() + 2, p.z);
                if (g == null) return;
                BullfangoEntity b = M3hEntities.BULLFANGO.get().create(level);
                if (b == null) return;
                b.moveTo(p.x, g.getY() + 1, p.z, mob.getYRot(), 0);
                b.finalizeSpawn(level, level.getCurrentDifficultyAt(g), MobSpawnType.MOB_SUMMONED, null, null);
                b.setTarget(t);
                level.addFreshEntity(b);
                level.sendParticles(ParticleTypes.POOF, p.x, g.getY() + 1.5, p.z, 20, 0.6, 0.4, 0.6, 0.02);
            });
        }
    }

    // ------------------------------------------------------------------------------------------------------------ Plesioth

    /** Geyser Burst: its belly hits the ground and water geysers erupt round its prey: one on it, a ring about it. */
    public static void geysers(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        LivingEntity t = mob.getTarget();
        Vec3 aim = t != null ? t.position() : mob.position().add(BeastBody.forward(mob).scale(10));
        thud(level, mob.position(), 1.4F);
        level.sendParticles(ParticleTypes.SPLASH, mob.getX(), mob.getY() + 0.5, mob.getZ(), 200, 4, 0.5, 4, 0.5);
        for (int i = 0; i < 7; i++) {
            final int k = i;
            BeastKit.later(level, 6 + i * 3, () -> {
                if (!mob.isAlive()) return;
                double a = k * Math.PI * 2 / 6, r = k == 0 ? 0 : 3.5;
                Vec3 p = aim.add(Math.cos(a) * r, 0, Math.sin(a) * r);
                BlockPos g = ground(level, p.x, aim.y, p.z);
                if (g != null) BlockProp.waterGeyser(level, mob, new Vec3(p.x, g.getY() + 1, p.z), k == 0 ? 1.2F : 0.9F, 24);
                level.playSound(null, BlockPos.containing(p), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 2.0F, 0.6F);
            });
        }
    }

    /** Hip Surge: the hip check throws a wall of water out of the ground on its far side, a line of geysers sweeping outward. */
    public static void surge(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 f = BeastBody.forward(mob), side = new Vec3(-f.z, 0, f.x);
        LivingEntity t = mob.getTarget();
        if (t != null && side.dot(t.position().subtract(mob.position())) < 0) side = side.scale(-1);
        for (int i = 0; i < 5; i++) {
            final Vec3 p = mob.position().add(side.scale(4 + i * 2.2));
            BeastKit.later(level, 1 + i * 2, () -> {
                BlockPos g = ground(level, p.x, mob.getY(), p.z);
                if (g != null && mob.isAlive()) BlockProp.waterGeyser(level, mob, new Vec3(p.x, g.getY() + 1, p.z), 0.8F, 14);
            });
        }
    }

    // ------------------------------------------------------------------------------------------------------------ Somnacanth

    /** Dream Bubbles: a stream of slow bubbles at its prey; where they burst a drowsy mist hangs: slowed, blinded, weak. */
    public static void bubbles(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        for (int i = 0; i < 8; i++) {
            final int k = i;
            BeastKit.later(level, 1 + i * 4, () -> {
                LivingEntity t = mob.getTarget();
                Vec3 mouth = BeastKit.zone(mob, "head");
                if (t == null || mouth == null || !mob.isAlive()) return;
                Vec3 aim = t.position().add((level.random.nextDouble() - 0.5) * 3, 1.0, (level.random.nextDouble() - 0.5) * 3);
                Vec3 to = aim.subtract(mouth);
                BlockProp.debris(level, mob, (k % 2 == 0 ? Blocks.LIGHT_BLUE_STAINED_GLASS : Blocks.WHITE_STAINED_GLASS).defaultBlockState(), mouth,
                        new Vec3(to.x / 28.0, 0.16 + to.y / 28.0, to.z / 28.0), 0.6F + level.random.nextFloat() * 0.3F);
                level.playSound(null, mob.blockPosition(), SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.HOSTILE, 2.0F, 0.6F);
                BeastKit.later(level, 26, () -> {   // the burst: a drowsy mist where it lands
                    level.sendParticles(ParticleTypes.BUBBLE_POP, aim.x, aim.y, aim.z, 30, 1.0, 0.5, 1.0, 0.05);
                    level.sendParticles(ParticleTypes.CLOUD, aim.x, aim.y, aim.z, 12, 1.0, 0.4, 1.0, 0.01);
                    for (Player p : level.getEntitiesOfClass(Player.class, new AABB(BlockPos.containing(aim)).inflate(1.8), Player::isAlive)) {
                        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
                        p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0));
                        p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
                    }
                });
            });
        }
    }

    /** Abyss Tail Slam: the tail comes down in a high arc: a ring of water geysers bursts up round it. */
    public static void tailRing(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 c = mob.position().add(BeastBody.forward(mob).scale(-4));
        thud(level, c, 1.2F);
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI * 2 / 8;
            Vec3 p = c.add(Math.cos(a) * 4.0, 0, Math.sin(a) * 4.0);
            BlockPos g = ground(level, p.x, c.y, p.z);
            if (g != null) BlockProp.waterGeyser(level, mob, new Vec3(p.x, g.getY() + 1, p.z), 0.8F, 16);
        }
        hurtNear(level, mob, c, 4.5, BeastDamage.Move.TAIL, 1.0, 0.6);
    }

    // ------------------------------------------------------------------------------------------------------------ Popo

    /** Snow Trample: it rears and stamps: snow and earth thrown up in a ring, what is under it knocked away. */
    public static void trample(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 c = mob.position().add(BeastBody.forward(mob).scale(1.5));
        thud(level, c, 0.8F);
        burst(level, mob, c, 12, 1.0, 4.0, 0.45);
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3;
            BlockProp.debris(level, mob, Blocks.SNOW_BLOCK.defaultBlockState(), c.add(0, 0.6, 0), new Vec3(Math.cos(a) * 0.3, 0.5, Math.sin(a) * 0.3), 0.7F);
        }
        hurtNear(level, mob, c, 4.0, BeastDamage.Move.WAVE, 1.0, 0.5);
    }
}
