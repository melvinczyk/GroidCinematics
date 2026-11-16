package com.groid.cinematics.added.unnamed;

import com.groid.cinematics.added.beast.BeastBody;
import com.groid.cinematics.added.beast.BeastDamage;
import com.groid.cinematics.added.beast.BeastKit;
import com.groid.cinematics.added.mhef.BlockProp;
import com.groid.cinematics.added.unnamed.entity.JadeBarrothEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import static com.groid.cinematics.added.m3h.M3hFx.burst;
import static com.groid.cinematics.added.m3h.M3hFx.ground;
import static com.groid.cinematics.added.m3h.M3hFx.hurtNear;
import static com.groid.cinematics.added.m3h.M3hFx.thud;
import static com.groid.cinematics.added.m3h.M3hFx.toTarget;

/**
 * GROID 0.270: the signature moves of the Unnamed Monster beasts overhauled after Zinogre (Great Jagras, Great Girros, Barroth and Jade Barroth,
 * Jyuratodus): real props from the game's own blocks ({@link BlockProp}: stone pillars, hurled boulders, slime globs, mud geysers), not drawn effects.
 * Their clips: tools/um_base.py and tools/&lt;beast&gt;_anims.py; their kits: BeastKits (the mod's own moves stay and keep running).
 * docs/beasts/UM_0270.md.
 */
public final class UmNewMoves {
    private UmNewMoves() {}

    private static final BlockState[] MUD = {Blocks.MUD.defaultBlockState(), Blocks.PACKED_MUD.defaultBlockState(), Blocks.COARSE_DIRT.defaultBlockState()};
    private static final BlockState[] FROST = {Blocks.SNOW_BLOCK.defaultBlockState(), Blocks.PACKED_ICE.defaultBlockState(), Blocks.ICE.defaultBlockState()};

    /** A delay in ticks for {@code secs} of a clip (the UM skills play at {@link UmCombat#TEMPO}). */
    static int at(double secs) {
        return Math.max(1, (int) Math.round(secs * 20 / UmCombat.TEMPO));
    }

    private static Vec3 aim(Mob mob, double ahead) {
        LivingEntity t = mob.getTarget();
        return t != null ? t.position() : mob.position().add(BeastBody.forward(mob).scale(ahead));
    }

    private static void effect(ServerLevel level, Vec3 c, double r, MobEffectInstance e) {
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(c, c).inflate(r, 2.0, r), q -> q.isAlive() && !q.isSpectator()))
            p.addEffect(new MobEffectInstance(e));
    }

    // ------------------------------------------------------------------------------------------------------------ Great Jagras

    /** Belly Quake: its gorged belly thrown down: stone pillars burst up in a ring round it, the ground flung outward. */
    public static void jagrasQuake(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 c = mob.position().add(BeastBody.forward(mob).scale(1.5));
        thud(level, c, 1.3F);
        burst(level, mob, c, 18, 1.5, 5.0, 0.5);
        hurtNear(level, mob, c, 5.5, BeastDamage.Move.WAVE, 1.3, 0.6);
        for (int i = 0; i < 10; i++) {
            final double a = i * Math.PI * 2 / 10;
            BeastKit.later(level, 2 + i, () -> {
                if (!mob.isAlive()) return;
                double r = 4.5 + level.random.nextDouble();
                Vec3 p = c.add(Math.cos(a) * r, 0, Math.sin(a) * r);
                BlockPos g = ground(level, p.x, c.y, p.z);
                if (g != null) BlockProp.stonePillar(level, mob, new Vec3(p.x, g.getY() + 1, p.z), 0.9F + level.random.nextFloat() * 0.3F, 22);
            });
        }
        BeastKit.later(level, 6, () -> hurtNear(level, mob, c, 6.5, BeastDamage.Move.SPIKE, 0.6, 0.9));
    }

    /** Gorge Spit: it retches a swallowed boulder up out of its gullet and throws it at its prey. */
    public static void jagrasSpit(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 head = BeastKit.zone(mob, "head");
        if (head == null) head = mob.position().add(BeastBody.forward(mob).scale(3)).add(0, 2, 0);
        LivingEntity t = mob.getTarget();
        Vec3 to = (t != null ? t.position().add(t.getDeltaMovement().scale(14)).add(0, 0.6, 0) : head.add(BeastBody.forward(mob).scale(10))).subtract(head);
        BlockProp.debris(level, mob, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), head, new Vec3(to.x / 17.0, 0.34 + to.y / 17.0, to.z / 17.0), 2.4F);
        level.sendParticles(ParticleTypes.ITEM_SLIME, head.x, head.y, head.z, 30, 0.6, 0.4, 0.6, 0.15);
        level.playSound(null, mob.blockPosition(), SoundEvents.PLAYER_BURP, SoundSource.HOSTILE, 2.5F, 0.4F);
    }

    // ------------------------------------------------------------------------------------------------------------ Great Girros

    /** Venom Volley: three globs of paralytic slime lobbed one after another at marked spots on and round its prey; each bursts where it lands. */
    public static void girrosVolley(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        for (int i = 0; i < 3; i++) {
            final int k = i;
            BeastKit.later(level, 1 + at(0.55 * i), () -> {
                if (!mob.isAlive()) return;
                Vec3 head = BeastKit.zone(mob, "head");
                if (head == null) head = mob.position().add(BeastBody.forward(mob).scale(2)).add(0, 1.6, 0);
                double a = level.random.nextDouble() * Math.PI * 2, r = k == 0 ? 0 : 1.5 + level.random.nextDouble() * 2.5;
                Vec3 spot = aim(mob, 8).add(Math.cos(a) * r, 0, Math.sin(a) * r);
                BlockPos g = ground(level, spot.x, spot.y, spot.z);
                Vec3 on = g == null ? spot : new Vec3(spot.x, g.getY() + 1.05, spot.z);
                level.sendParticles(ParticleTypes.ITEM_SLIME, on.x, on.y + 0.1, on.z, 10, 0.5, 0, 0.5, 0);   // the mark
                Vec3 to = on.subtract(head);
                int travel = 16;
                BlockProp.debris(level, mob, Blocks.SLIME_BLOCK.defaultBlockState(), head, new Vec3(to.x / travel, 0.04 * travel / 2 + to.y / travel, to.z / travel), 1.0F);
                level.playSound(null, mob.blockPosition(), SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 2.0F, 0.6F);
                BeastKit.later(level, travel, () -> {
                    level.sendParticles(ParticleTypes.ITEM_SLIME, on.x, on.y + 0.3, on.z, 40, 1.2, 0.4, 1.2, 0.2);
                    level.playSound(null, BlockPos.containing(on), SoundEvents.SLIME_BLOCK_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
                    hurtNear(level, mob, on, 2.2, BeastDamage.Move.SHOT, 0.3, 0.3);
                    effect(level, on, 2.2, new MobEffectInstance(UmMobEffects.PARALYSIS.get(), 50, 0));
                });
            });
        }
    }

    /** Ambush Leap's landing (scheduled at its launch): earth thrown out where it comes down, everything close paralysed. */
    public static void girrosLand(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        BeastKit.later(level, at(0.45), () -> {
            if (!mob.isAlive()) return;
            Vec3 c = mob.position().add(BeastBody.forward(mob).scale(1.2));
            burst(level, mob, c, 12, 0.8, 3.5, 0.45);
            thud(level, c, 0.7F);
            hurtNear(level, mob, c, 3.2, BeastDamage.Move.POUNCE, 0.8, 0.4);
            effect(level, c, 3.2, new MobEffectInstance(UmMobEffects.PARALYSIS.get(), 40, 0));
        });
    }

    // ------------------------------------------------------------------------------------------------------------ Barroth and Jade Barroth

    /** Mud Shake: it shakes like a wet dog: clods of its mud coat (the Jade's snow and ice) flung all round it, slowing what they hit. */
    public static void mudShake(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        BlockState[] coat = mob instanceof JadeBarrothEntity ? FROST : MUD;
        Vec3 c = mob.position().add(0, 2.4, 0);
        for (int w = 0; w < 3; w++) {
            final int k = w;
            BeastKit.later(level, 1 + at(0.3 * w), () -> {
                if (!mob.isAlive()) return;
                for (int i = 0; i < 8; i++) {
                    double a = (i + k * 0.33) * Math.PI * 2 / 8 + level.random.nextDouble() * 0.3;
                    Vec3 v = new Vec3(Math.cos(a), 0, Math.sin(a)).scale(0.45 + level.random.nextDouble() * 0.3).add(0, 0.3 + level.random.nextDouble() * 0.25, 0);
                    BlockProp.debris(level, mob, coat[(i + k) % coat.length], c.add(v.scale(1.5)), v, 0.6F + level.random.nextFloat() * 0.4F);
                }
                level.playSound(null, mob.blockPosition(), mob instanceof JadeBarrothEntity ? SoundEvents.POWDER_SNOW_BREAK : SoundEvents.MUD_BREAK, SoundSource.HOSTILE, 2.0F, 0.6F);
            });
        }
        BeastKit.later(level, at(0.4), () -> {
            hurtNear(level, mob, mob.position(), 6.0, BeastDamage.Move.SHOT, 0.8, 0.3);
            effect(level, mob.position(), 6.0, new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
            if (!(mob instanceof JadeBarrothEntity)) effect(level, mob.position(), 6.0, new MobEffectInstance(UmMobEffects.MUDDY.get(), 160, 0));
        });
    }

    /** Crown Plow (its dash): the crown down in the dirt as it charges, geysers of mud (the Jade's ice) bursting up in the furrow behind it. */
    public static void crownPlow(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        boolean jade = mob instanceof JadeBarrothEntity;
        for (int i = 0; i < 9; i++) {
            BeastKit.later(level, 2 + i * 3, () -> {
                if (!mob.isAlive()) return;
                Vec3 p = mob.position().add(BeastBody.forward(mob).scale(-1.0));
                BlockPos g = ground(level, p.x, p.y, p.z);
                if (g == null) return;
                Vec3 on = new Vec3(p.x, g.getY() + 1, p.z);
                if (jade) BlockProp.icePillar(level, mob, on, 0.7F, 16);
                else BlockProp.mudGeyser(level, mob, on, 0.8F, 16);
            });
        }
    }

    // ------------------------------------------------------------------------------------------------------------ Jyuratodus

    /** Geyser Field: with each beat of its tail, mud geysers burst up on and round its prey (three waves, each wider). */
    public static void geyserField(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        for (int w = 0; w < 3; w++) {
            final int k = w;
            BeastKit.later(level, 1 + at(0.6 * w), () -> {
                if (!mob.isAlive()) return;
                Vec3 c = aim(mob, 8);
                int n = 1 + 3 * k;
                for (int i = 0; i < n; i++) {
                    double a = i * Math.PI * 2 / n + level.random.nextDouble() * 0.4, r = k == 0 ? 0 : 1.6 * k + level.random.nextDouble();
                    Vec3 p = c.add(Math.cos(a) * r, 0, Math.sin(a) * r);
                    BlockPos g = ground(level, p.x, c.y, p.z);
                    if (g == null) continue;
                    Vec3 on = new Vec3(p.x, g.getY() + 1, p.z);
                    level.sendParticles(ParticleTypes.FALLING_DRIPSTONE_WATER, on.x, on.y + 0.1, on.z, 6, 0.4, 0, 0.4, 0);   // the bubbling mark
                    BeastKit.later(level, 8, () -> {
                        BlockProp.mudGeyser(level, mob, on, 0.9F, 20);
                        hurtNear(level, mob, on, 1.5, BeastDamage.Move.SPIKE, 0.2, 0.9);
                        effect(level, on, 1.5, new MobEffectInstance(UmMobEffects.MUDDY.get(), 160, 0));
                    });
                }
            });
        }
    }

    /** Mud Burrow: it dives into the ground in a burst of mud and is gone; it erupts under its prey out of a mud geyser and crashes down. */
    public static void mudDive(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 in = mob.position().add(BeastBody.forward(mob).scale(2.0));
        burst(level, mob, in, 14, 0.5, 3.0, 0.55);
        BlockProp.mudGeyser(level, mob, in, 1.1F, 14);
        level.playSound(null, mob.blockPosition(), SoundEvents.MUD_BREAK, SoundSource.HOSTILE, 2.5F, 0.5F);
        LivingEntity t = mob.getTarget();
        final Vec3 spot = t != null ? t.position() : mob.position().add(BeastBody.forward(mob).scale(10));
        level.sendParticles(ParticleTypes.FALLING_DRIPSTONE_WATER, spot.x, spot.y + 0.1, spot.z, 20, 1.0, 0, 1.0, 0);   // the ground bubbles where it will come up
        BeastKit.later(level, at(1.25), () -> {
            if (!mob.isAlive()) return;
            BlockPos g = ground(level, spot.x, spot.y, spot.z);
            Vec3 up = g == null ? spot : new Vec3(spot.x, g.getY() + 1, spot.z);
            Vec3 d = toTarget(mob);
            mob.teleportTo(up.x - d.x * 1.5, up.y, up.z - d.z * 1.5);
            BlockProp.mudGeyser(level, mob, up, 1.4F, 24);
            burst(level, mob, up, 20, 0.5, 4.5, 0.6);
            thud(level, up, 1.1F);
            hurtNear(level, mob, up, 3.5, BeastDamage.Move.POUNCE, 0.6, 1.0);
            effect(level, up, 3.5, new MobEffectInstance(UmMobEffects.MUDDY.get(), 160, 0));
        });
    }
}
