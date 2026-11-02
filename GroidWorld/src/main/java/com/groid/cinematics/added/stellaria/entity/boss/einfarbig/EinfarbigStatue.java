package com.groid.cinematics.added.stellaria.entity.boss.einfarbig;

import com.groid.cinematics.added.stellaria.StellariaEntities;
import com.groid.cinematics.added.stellaria.entity.boss.minions.einfarbig.VoidDealer;
import com.groid.cinematics.added.stellaria.sounds.ModSounds;
import com.mojang.math.Axis;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.core.animation.*;
import software.bernie.geckolib.core.object.PlayState;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class EinfarbigStatue extends Entity implements GeoEntity {
    private AnimatableInstanceCache cache = new SingletonAnimatableInstanceCache(this);

    private static final Set<EinfarbigStatue> ACTIVE_AREA = new HashSet<>();

    public EinfarbigStatue(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }



    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        AnimationController<EinfarbigStatue> controller = new AnimationController<>(this, "controller", 0, this::predicate);

        controller.triggerableAnim("einfarbig_statue.idle", RawAnimation.begin().thenLoop("einfarbig_statue.idle"));

        controllers.add(controller);
    }
    private <T extends GeoAnimatable> PlayState predicate(AnimationState<T> tAnimationState) {
        return tAnimationState.setAndContinue(RawAnimation.begin().thenLoop("einfarbig_statue.idle"));
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide){
            for (Player player : level().players())
                if (player.distanceTo(this) < 40 && !player.isSpectator()){
                    for (ServerPlayer splayer : level().getServer().getPlayerList().getPlayers())
                        splayer.playNotifySound(ModSounds.STATUE_SUMMON, SoundSource.MASTER, 1.0f, 1.0f);

                    VoidDealer dealer = new VoidDealer(StellariaEntities.VOID_DEALER.get(), level());
                    dealer.setPos(position());


                    level().addFreshEntity(dealer);
                    ((ServerLevel) level()).sendParticles(
                            (ServerPlayer) player,
                            net.minecraft.core.particles.ParticleTypes.END_ROD,
                            true,
                            getPosition(1.0f).x, getPosition(1.0f).y, getPosition(1.0f).z,
                            300,
                            0,0,0,
                            6
                    );
                    discard();
                    return;
                }
        }
    }

    @Override
    public void onClientRemoval() {
        removeLight();
        super.onClientRemoval();
    }

    public void removeLight(){
        // GROID: no Veil lights here
    }

    public void addLight(){
        // GROID: no Veil lights here
    }

    public static void clearAllLights() {
        for (EinfarbigStatue statue : new ArrayList<>(ACTIVE_AREA)) {
            statue.removeLight();
        }
        ACTIVE_AREA.clear();
    }



    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    protected void defineSynchedData() {

    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compoundTag) {

    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {

    }
}
