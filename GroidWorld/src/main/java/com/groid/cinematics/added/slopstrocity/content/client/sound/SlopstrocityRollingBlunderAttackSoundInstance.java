package com.groid.cinematics.added.slopstrocity.content.client.sound;

import com.groid.cinematics.added.slopstrocity.content.entity.boss.Slopstrocity;
import com.groid.cinematics.added.slopstrocity.content.registry.SlopstrocitySoundEvents;
import java.util.Objects;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;

public class SlopstrocityRollingBlunderAttackSoundInstance
extends EntityBoundSoundInstance {
    protected final Slopstrocity owner;

    public SlopstrocityRollingBlunderAttackSoundInstance(Slopstrocity owner, SoundEvent curSoundEvent, float volume, float pitch) {
        super(curSoundEvent, SoundSource.HOSTILE, volume, pitch, (Entity)owner, owner.getRandom().nextLong());
        this.owner = owner;
        this.looping = true;
    }

    public boolean canPlaySound() {
        return super.canPlaySound() && this.owner.isAlive();
    }

    public void tick() {
        int curTick;
        if (this.owner.isDeadOrDying()) {
            this.stop();
        }
        if (Objects.equals(this.location, SlopstrocitySoundEvents.SLOPSTROCITY_ROLLING_BLUNDER_ATTACK_LOOP.getId())) {
            curTick = this.owner.getRollingBlunderTicks();
            float f = this.volume = (double)curTick < 56.0 ? 1.0f : (float)(112.0 / ((double)curTick * 1.5));
            if ((double)curTick >= 110.0) {
                this.stop();
            }
        }
        if (Objects.equals(this.location, SlopstrocitySoundEvents.SLOPSTROCITY_TOPSY_TURVY.getId())) {
            curTick = this.owner.getTopsyTurvyTicks();
            if (curTick > this.owner.getTopsyTurvyDuration() - 3) {
                this.volume -= 0.1f;
            }
            if (curTick >= this.owner.getTopsyTurvyDuration()) {
                this.stop();
            }
        }
        if (Objects.equals(this.location, SlopstrocitySoundEvents.SLOPSTROCITY_ROLLING_BLUNDER_ATTACK_OUTRO.getId())) {
            curTick = this.owner.getRollingBlunderTicks();
            this.volume = (float)((double)curTick / 2.0 - 0.017857142857142856);
            if ((double)curTick >= 111.0) {
                this.stop();
            }
        }
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public boolean equals(Object obj) {
        if (!(obj instanceof SlopstrocityRollingBlunderAttackSoundInstance)) return false;
        SlopstrocityRollingBlunderAttackSoundInstance other = (SlopstrocityRollingBlunderAttackSoundInstance)(obj);
        if (!Objects.equals(this.location, other.location)) return false;
        return true;
    }
}

