package com.groid.cinematics.added.beast;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.entity.PartEntity;

/**
 * GROID: one hit zone of a ported beast (head, a leg, the tail...): a Forge part, like the Ender Dragon's, so the crosshair, arrows and sweeps find it and
 * the server takes an attack on it by its id. It holds no health: a hit goes to {@link BeastParts#hit}, which scales it by the zone and passes it on to the
 * beast. Not saved, never spawned on its own: it lives in its beast's {@code getParts()}.
 */
public class BeastPart extends PartEntity<Mob> {
    final BeastParts.Spec spec;
    final BeastParts owner;
    private EntityDimensions size;

    BeastPart(Mob parent, BeastParts owner, BeastParts.Spec spec, float w, float h) {
        super(parent);
        this.owner = owner;
        this.spec = spec;
        this.size = EntityDimensions.scalable(w, h);
        this.refreshDimensions();
    }

    public String partName() {
        return this.spec.name();
    }

    public BeastParts.Zone zone() {
        return this.owner.zone(this.spec);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return !this.isInvulnerableTo(source) && this.owner.hit(this, source, amount);
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean is(Entity e) {
        return this == e || this.getParent() == e;
    }

    @Override
    public net.minecraft.world.InteractionResult interact(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        return this.getParent().interact(player, hand);   // a ridden or tamed beast: the click on a zone is a click on it
    }

    @Override
    public ItemStack getPickResult() {
        return this.getParent().getPickResult();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return this.size;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void defineSynchedData() {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}
}
