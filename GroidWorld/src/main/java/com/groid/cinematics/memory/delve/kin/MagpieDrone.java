package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.UUID;

/**
 * Magpie Drone (Magnetic Caves skirmisher, new): a little galena thief with a horseshoe magnet for a claw. It dives at you and its magnet
 * pulls the weapon out of your hand, then it flies off with it, high and away. Hit it hard enough (6 damage) or kill it and it lets go;
 * after six seconds it loses its grip anyway. The item always goes back into your inventory (never onto the floor), so nothing is lost.
 * Answer: keep it off you with a bow or a swing as it dives, or chase it down.
 */
public class MagpieDrone extends Flier {
    private static final EntityDataAccessor<Boolean> CARRYING = SynchedEntityData.defineId(MagpieDrone.class, EntityDataSerializers.BOOLEAN);
    private ItemStack loot = ItemStack.EMPTY;
    private UUID owner;
    private int tookAt;
    private float taken;

    public MagpieDrone(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("snatch", "snatch", 12, 140, 0, 3.0, 10, false, e -> e instanceof Player p && !p.getMainHandItem().isEmpty() && !carrying(), (tg, t) -> {
            if (tg != null && t < 6) getMoveControl().setWantedPosition(tg.getX(), tg.getY() + 1.2, tg.getZ(), 1.6);
            if (t == 5 && tg instanceof Player p && p.isAlive() && distanceTo(p) < 2.6 && !p.getMainHandItem().isEmpty() && !p.isCreative()) {
                loot = p.getMainHandItem().copy();
                p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                owner = p.getUUID();
                tookAt = tickCount;
                taken = 0;
                entityData.set(CARRYING, true);
                sound(SoundEvents.ITEM_PICKUP, 1.0f, 0.6f);
                sound(SoundEvents.CHAIN_PLACE, 1.0f, 1.6f);
                p.displayClientMessage(Component.literal("The Magpie Drone snatched your " + loot.getHoverName().getString() + "!"), true);
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 14).add(Attributes.ATTACK_DAMAGE, 2).add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.FLYING_SPEED, 0.6).add(Attributes.FOLLOW_RANGE, 24);
    }

    public boolean carrying() {
        return entityData.get(CARRYING);
    }

    /** Gives the stolen item back to whoever it was taken from: into the inventory, or at their feet if it is full. */
    private void giveBack() {
        if (loot.isEmpty()) return;
        Player p = owner == null ? null : level().getPlayerByUUID(owner);
        if (p != null) {
            if (p.getMainHandItem().isEmpty()) p.setItemInHand(InteractionHand.MAIN_HAND, loot);
            else if (!p.getInventory().add(loot)) p.drop(loot, false);
            if (p instanceof ServerPlayer) p.displayClientMessage(Component.literal("Your weapon snaps back to you."), true);
        } else spawnAtLocation(loot);
        loot = ItemStack.EMPTY;
        owner = null;
        entityData.set(CARRYING, false);
        sound(SoundEvents.ITEM_PICKUP, 1.0f, 1.4f);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (carrying()) {
            if (tickCount % 3 == 0 && !loot.isEmpty())
                particles(new ItemParticleOption(ParticleTypes.ITEM, loot), position().add(0, 0.1, 0), 2, 0.15, 0.02);
            if (tickCount - tookAt > 120) giveBack();
        }
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hit = super.hurt(src, amount);
        if (hit && !level().isClientSide && carrying() && (taken += amount) >= 6) giveBack();
        return hit;
    }

    @Override
    public void die(DamageSource src) {
        if (!level().isClientSide) giveBack();
        super.die(src);
    }

    @Override
    public void remove(RemovalReason r) {
        if (!level().isClientSide) giveBack();
        super.remove(r);
    }

    @Override
    protected double hover() {
        return carrying() ? 5.0 : 1.6;
    }

    @Override
    protected double preferredRange() {
        return carrying() ? 16 : 2.0;
    }

    @Override
    protected int tint() {
        return 0x4F8CF0;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(carrying() ? "carry" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 24;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BEE_LOOP;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CARRYING, false);
    }
}
