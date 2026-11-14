/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.LivingEntity
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.event.entity.living;

import com.groid.cinematics.added.bestiary.neo.neoforge.event.entity.living.LivingEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public abstract class LivingDamageEvent
extends LivingEvent {
    protected LivingDamageEvent(LivingEntity entity) {
        super(entity);
    }

    public static class Pre
    extends LivingDamageEvent {
        private final DamageSource source;
        private final float original;
        private float damage;

        public Pre(LivingEntity entity, DamageSource source, float damage) {
            super(entity);
            this.source = source;
            this.original = damage;
            this.damage = damage;
        }

        public DamageSource getSource() {
            return this.source;
        }

        public float getOriginalDamage() {
            return this.original;
        }

        public float getNewDamage() {
            return this.damage;
        }

        public void setNewDamage(float damage) {
            this.damage = damage;
        }
    }

    public static class Post
    extends LivingDamageEvent {
        private final DamageSource source;
        private final float original;
        private final float taken;

        public Post(LivingEntity entity, DamageSource source, float original, float taken) {
            super(entity);
            this.source = source;
            this.original = original;
            this.taken = taken;
        }

        public DamageSource getSource() {
            return this.source;
        }

        public float getOriginalDamage() {
            return this.original;
        }

        public float getNewDamage() {
            return this.taken;
        }
    }
}

