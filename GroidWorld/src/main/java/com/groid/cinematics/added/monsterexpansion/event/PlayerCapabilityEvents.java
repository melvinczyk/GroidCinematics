package com.groid.cinematics.added.monsterexpansion.event;

import com.groid.cinematics.added.monsterexpansion.MonsterExpansion;
import com.groid.cinematics.added.monsterexpansion.capabilities.ActionAnimatorImpl;
import com.groid.cinematics.added.monsterexpansion.capabilities.IActionAnimator;
import com.groid.cinematics.added.monsterexpansion.capabilities.IPlayerStun;
import com.groid.cinematics.added.monsterexpansion.capabilities.ModCapabilities;
import com.groid.cinematics.added.monsterexpansion.capabilities.PlayerStunImpl;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** GROID: the player half of the original's CapabilityEvents, cut to the stun and the animation driver (registered by MonsterExpansionBoot). */
public class PlayerCapabilityEvents {
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(IPlayerStun.class);
        event.register(IActionAnimator.class);
    }

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (!(event.getObject() instanceof Player)) return;
        event.addCapability(MonsterExpansion.id("player_stun"), new Provider<>(ModCapabilities.PLAYER_STUN, new PlayerStunImpl()));
        event.addCapability(MonsterExpansion.id("action_animator"), new Provider<>(ModCapabilities.ACTION_ANIMATOR, new ActionAnimatorImpl()));
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        event.player.getCapability(ModCapabilities.ACTION_ANIMATOR).ifPresent(cap -> cap.decreaseTimer(event.player.tickCount));
        if (event.side == LogicalSide.SERVER) event.player.getCapability(ModCapabilities.PLAYER_STUN).ifPresent(IPlayerStun::tick);
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return;
        event.getOriginal().reviveCaps();
        event.getOriginal().getCapability(ModCapabilities.PLAYER_STUN).ifPresent(old ->
                event.getEntity().getCapability(ModCapabilities.PLAYER_STUN).ifPresent(now -> now.copyFrom(old)));
        event.getOriginal().invalidateCaps();
    }

    /** One capability instance on a player, saved as NBT. */
    private static final class Provider<T> implements ICapabilitySerializable<CompoundTag> {
        private final Capability<T> type;
        private final T backend;
        private final LazyOptional<T> optional;

        Provider(Capability<T> type, T backend) {
            this.type = type;
            this.backend = backend;
            this.optional = LazyOptional.of(() -> backend);
        }

        @Override
        public <C> @NotNull LazyOptional<C> getCapability(@NotNull Capability<C> cap, @Nullable Direction side) {
            return cap == type ? optional.cast() : LazyOptional.empty();
        }

        @Override
        public CompoundTag serializeNBT() {
            CompoundTag tag = new CompoundTag();
            if (backend instanceof ActionAnimatorImpl a) a.saveNBT(tag);
            else if (backend instanceof PlayerStunImpl s) return s.serializeNBT();
            return tag;
        }

        @Override
        public void deserializeNBT(CompoundTag nbt) {
            if (backend instanceof ActionAnimatorImpl a) a.loadNBT(nbt);
            else if (backend instanceof PlayerStunImpl s) s.deserializeNBT(nbt);
        }
    }
}
