/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.particles.BlockParticleOption
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.entity.ai.combat;

import com.groid.cinematics.added.bestiary.SkarrnSounds;
import com.groid.cinematics.added.bestiary.entity.SkarrnAction;
import com.groid.cinematics.added.bestiary.entity.SkarrnEntity;
import com.groid.cinematics.added.bestiary.entity.ai.combat.Hits;
import com.groid.cinematics.added.bestiary.entity.ai.combat.SkarrnAttack;
import com.groid.cinematics.added.bestiary.fx.SkarrnFx;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class PhaseBreakAttack
extends SkarrnAttack {
    private int age;
    private int side;

    public PhaseBreakAttack(SkarrnEntity mob) {
        super(mob);
    }

    @Override
    public String name() {
        return "break";
    }

    @Override
    public boolean canStart(LivingEntity target, double dist) {
        return false;
    }

    @Override
    public void start(LivingEntity target) {
        this.age = 0;
        int b = this.mob.broken();
        this.side = b == 0 ? (this.mob.getRandom().nextBoolean() ? 1 : 2) : ((b & 1) == 0 ? 1 : 2);
        this.mob.startAction(SkarrnAction.ANTLER_BREAK, 0, this.side);
        this.mob.playSound(SkarrnSounds.GROAN.get(), 3.0f, 0.7f);
        this.mob.playSound(SkarrnSounds.CHARGE_UP.get(), 2.0f, 0.8f);
    }

    @Override
    public boolean tick(LivingEntity target) {
        ++this.age;
        Level level = this.mob.level();
        if (!(level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel sl = (ServerLevel)level;
        Vec3 stump = this.mob.mouth(1.2, 4.3).add(this.left().scale(this.side == 1 ? 0.8 : -0.8));
        if (this.age == 26) {
            this.mob.breakAntler(this.side);
            this.mob.setPhase(Math.min(3, this.mob.phase() + 1));
            this.mob.pressure = 0.0f;
            SkarrnFx.send(sl, (ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState()), stump.x, stump.y + 1.2, stump.z, 140, 0.9, 1.4, 0.9, 0.4);
            SkarrnFx.send(sl, (ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GLASS.defaultBlockState()), stump.x, stump.y + 1.0, stump.z, 60, 0.7, 1.0, 0.7, 0.3);
            SkarrnFx.bolt(sl, stump, stump.add(0.0, 14.0, 0.0), sl.random, (Entity)this.mob, 1.3f, true);
            for (int i = 0; i < 6; ++i) {
                double a = ((double)i + sl.random.nextDouble()) / 6.0 * Math.PI * 2.0;
                double r = 4.0 + sl.random.nextDouble() * 4.0;
                Vec3 g = SkarrnFx.surfaceBelow(sl, this.mob.position().add(Math.cos(a) * r, 2.0, Math.sin(a) * r));
                SkarrnFx.bolt(sl, stump, g, sl.random, (Entity)this.mob, 0.8f, true);
                SkarrnFx.impact(sl, g, 1.2f, sl.random);
            }
            SkarrnFx.flash(sl, stump, 3.5f, sl.random);
            SkarrnFx.wave(sl, this.mob.position(), 8.0f, 0.8f, sl.random);
            sl.playSound(null, stump.x, stump.y, stump.z, SkarrnSounds.ANTLER_BREAK.get(), SoundSource.HOSTILE, 4.0f, 1.0f);
            sl.playSound(null, stump.x, stump.y, stump.z, SkarrnSounds.THUNDER.get(), SoundSource.HOSTILE, 5.0f, 0.8f);
            Vec3 c = this.mob.position();
            for (LivingEntity e2 : sl.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(7.0, 3.0, 7.0), e -> e != this.mob && e.isAlive())) {
                Vec3 d = e2.position().subtract(c).multiply(1.0, 0.0, 1.0);
                if (d.length() > 7.0) continue;
                Vec3 out = d.lengthSqr() < 1.0E-4 ? this.forward() : d.normalize();
                Hits.apply(e2, Hits.lightning((Entity)this.mob, stump), 5.0f, out.scale(1.6), 0.7, false);
            }
        }
        if (this.age > 30 && this.age < 70 && this.age % 7 == 0) {
            double a = sl.random.nextDouble() * Math.PI * 2.0;
            double r = 3.0 + sl.random.nextDouble() * 6.0;
            Vec3 g = SkarrnFx.surfaceBelow(sl, this.mob.position().add(Math.cos(a) * r, 2.0, Math.sin(a) * r));
            SkarrnFx.bolt(sl, stump, g, sl.random, (Entity)this.mob, 0.7f, true);
            sl.playSound(null, g.x, g.y, g.z, SkarrnSounds.CRACKLE.get(), SoundSource.HOSTILE, 1.5f, 1.0f);
        }
        return this.mob.action() == SkarrnAction.ANTLER_BREAK || this.age <= 26;
    }
}

