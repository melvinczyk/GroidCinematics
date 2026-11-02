package com.groid.cinematics.added.archaion.entities.ai.systems;

import com.groid.cinematics.added.archaion.entities.Archaic;
import com.groid.cinematics.added.archaion.entities.LastOfDeepslate;
import com.groid.cinematics.added.archaion.network.BossBarDataOutput;
import java.util.function.Predicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;

public class ArchaicRaid {
    private final LastOfDeepslate entity;
    private int phasesTriggered = 0;
    private int archaicsIntended = 0;
    private int lastRaidAlive = -1;
    private int lastRaidTotal = -1;
    private int lastPhase = -1;

    public ArchaicRaid(LastOfDeepslate entity) {
        this.entity = entity;
    }

    public int getPhasesTriggered() {
        return this.phasesTriggered;
    }

    public void updatePhase() {
        ++this.phasesTriggered;
        this.entity.setPhase(this.phasesTriggered);
    }

    public int getArchaicsIntended() {
        return this.archaicsIntended;
    }

    public void setArchaicsIntended(int archaicsIntended) {
        this.archaicsIntended = archaicsIntended;
    }

    public int countChargedArchaics() {
        return this.countNearby(Monster.class, 80.0, m -> {
            Archaic a;
            return m instanceof Archaic && (a = (Archaic)m).isCharged() && this.entity.getUUID().equals(a.getOwnerUUID());
        });
    }

    public int countNearbyPlayers() {
        return this.countNearby(Player.class, 80.0, EntitySelector.NO_CREATIVE_OR_SPECTATOR);
    }

    private <T extends Entity> int countNearby(Class<T> entityClass, double radius, Predicate<? super T> filter) {
        if (this.entity.level().isClientSide()) {
            return 0;
        }
        return this.entity.level().getEntitiesOfClass(entityClass, this.entity.getBoundingBox().inflate(radius), filter).size();
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public boolean isOwnedArchaic(LivingEntity target) {
        if (!(target instanceof Archaic)) return false;
        Archaic archaic = (Archaic)target;
        if (!this.entity.getUUID().equals(archaic.getOwnerUUID())) return false;
        return true;
    }

    public float getArchaicProtectionMultiplier(int aliveArchaics) {
        if (this.archaicsIntended <= 0 || aliveArchaics <= 0) {
            return 1.0f;
        }
        float ratio = Mth.clamp((float)((float)aliveArchaics / (float)this.archaicsIntended), (float)0.0f, (float)1.0f);
        float baseRed = 0.3f;
        float maxRed = 0.95f;
        float reduction = baseRed + (maxRed - baseRed) * ratio;
        return 1.0f - reduction;
    }

    public void tick() {
        int aliveArchaics = this.countChargedArchaics();
        int raidTotal = this.archaicsIntended;
        int phase = this.entity.getPhase();
        if (aliveArchaics != this.lastRaidAlive || raidTotal != this.lastRaidTotal || phase != this.lastPhase) {
            this.lastRaidAlive = aliveArchaics;
            this.lastRaidTotal = raidTotal;
            this.lastPhase = phase;
            this.entity.setHasChargedArchaics(aliveArchaics > 0);
            this.entity.syncBossBarData(this.entity.getBossEvent(), 0);
        }
    }

    public void writeBossBarData(BossBarDataOutput output) {
        output.add("hasChargedArchaics", this.entity.hasChargedArchaics() ? 1 : 0);
        output.add("archaicRaidAlive", this.countChargedArchaics());
        output.add("archaicRaidTotal", this.archaicsIntended);
        output.add("archaicPhase", this.entity.getPhase());
    }

    public void load(CompoundTag input) {
        this.phasesTriggered = input.getInt("hurlArchaicsCount");
        this.archaicsIntended = input.getInt("hurlArchaicsIntended");
    }

    public void save(CompoundTag output) {
        output.putInt("hurlArchaicsCount", this.phasesTriggered);
        output.putInt("hurlArchaicsIntended", this.archaicsIntended);
    }
}

