/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.Level$ExplosionInteraction
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.beasts.BeastFx;
import com.groid.cinematics.added.bestiary.beasts.Beasts;
import com.groid.cinematics.added.bestiary.beasts.EmberHeart;
import com.groid.cinematics.added.bestiary.beasts.Shots;
import com.groid.cinematics.added.bestiary.v21.Blasts;
import com.groid.cinematics.added.bestiary.v21.SyncBuilder;
import java.util.HashSet;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class Meteor
extends Entity {
    @Nullable
    private EmberHeart owner;
    private Vec3 from = Vec3.ZERO;
    private Vec3 to = Vec3.ZERO;
    private int ticks = 30;
    private int t;
    private double arc = 12.0;

    public Meteor(EntityType<? extends Meteor> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    static Meteor launch(ServerLevel level, EmberHeart owner, Vec3 from, Vec3 to, int ticks, double arc) {
        Meteor m = new Meteor(Beasts.METEOR.get(), (Level)level);
        m.owner = owner;
        m.from = from;
        m.to = to;
        m.ticks = Math.max(6, ticks);
        m.arc = arc;
        m.moveTo(from.x, from.y, from.z, 0.0f, 0.0f);
        level.addFreshEntity((Entity)m);
        return m;
    }

    public Vec3 at(double k) {
        return this.from.lerp(this.to, k).add(0.0, this.arc * 4.0 * k * (1.0 - k), 0.0);
    }

    protected void defineSynchedData() {
        SyncBuilder b = new SyncBuilder(this.entityData);
    }

    public void tick() {
        int i;
        super.tick();
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel l = (ServerLevel)level;
        if (this.owner == null) {
            this.discard();
            return;
        }
        ++this.t;
        double k = Math.min(1.0, (double)this.t / (double)this.ticks);
        Vec3 p = this.at(k);
        Vec3 prev = this.position();
        this.setDeltaMovement(p.subtract(prev));
        this.setPos(p.x, p.y, p.z);
        Vec3 back = prev.subtract(p);
        for (i = 0; i < 2; ++i) {
            Vec3 q = p.add(back.scale(0.9 + (double)i * 0.5)).add(this.random.nextGaussian() * 0.18, this.random.nextGaussian() * 0.18, this.random.nextGaussian() * 0.18);
            BeastFx.one(l, BeastFx.FIRE, 0xFFFFFF, 0.9f + this.random.nextFloat() * 0.5f, q, back.scale(0.05));
        }
        BeastFx.one(l, BeastFx.FIERY, 0xFFFFFF, 1.6f, p.add(back.scale(2.2)), new Vec3(0.0, 0.03, 0.0));
        for (i = 0; i < 2; ++i) {
            BeastFx.one(l, BeastFx.EMBER, 0xFFFFFF, 1.0f, p.add(back.scale(0.6)), new Vec3(this.random.nextGaussian() * 0.08, 0.05, this.random.nextGaussian() * 0.08));
        }
        if (this.t % 5 == 0) {
            l.playSound(null, this.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 0.6f, 0.5f + this.random.nextFloat() * 0.2f);
        }
        if (this.t >= this.ticks) {
            this.land(l);
        } else if (Shots.shotDown(l, p, 1.3)) {
            BeastFx.burst(l, BeastFx.EMBER, 0xFFFFFF, 1.2f, p, 24, 0.6, 0.3, 0.2);
            BeastFx.burst(l, BeastFx.SMOKE, 3025452, 2.0f, p, 8, 0.5, 0.05, 0.05);
            l.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.2f, 1.4f);
            this.discard();
        }
    }

    private void land(ServerLevel l) {
        Vec3 at = this.position();
        EmberHeart who = this.owner;
        HashSet<Player> shielded = new HashSet<Player>();
        for (Player p : l.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(3.5))) {
            if (!Shots.shielded((LivingEntity)p, at)) continue;
            shielded.add(p);
        }
        l.explode((Entity)this, l.damageSources().explosion((Entity)this, (Entity)who), Blasts.sparing(x -> x != who && !shielded.contains(x)), at.x, at.y + 0.3, at.z, 1.8f, true, Level.ExplosionInteraction.MOB);
        if (who != null && who.isAlive()) {
            who.meteorLanded(l, at);
        }
        this.discard();
    }

    public boolean shouldBeSaved() {
        return false;
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    public boolean isOnFire() {
        return false;
    }
}

