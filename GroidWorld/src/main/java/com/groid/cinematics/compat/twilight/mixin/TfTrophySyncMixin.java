package com.groid.cinematics.compat.twilight.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import twilightforest.block.entity.TrophyBlockEntity;

/** Twilight Forest's trophy sends clients nothing of its own; it now sends its saved data, so a solo trophy's mark reaches them. */
@Mixin(value = BlockEntity.class, remap = false)
public abstract class TfTrophySyncMixin {
    @Inject(method = {"getUpdatePacket", "m_58483_"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void groid$packet(CallbackInfoReturnable<Packet<ClientGamePacketListener>> cir) {
        if ((Object) this instanceof TrophyBlockEntity) cir.setReturnValue(ClientboundBlockEntityDataPacket.create((BlockEntity) (Object) this));
    }

    @Inject(method = {"getUpdateTag", "m_5995_"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void groid$tag(CallbackInfoReturnable<CompoundTag> cir) {
        if ((Object) this instanceof TrophyBlockEntity) cir.setReturnValue(((BlockEntity) (Object) this).saveWithoutMetadata());
    }
}
