package com.groid.cinematics.board.client;

import com.groid.cinematics.board.BoardGear;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.solo.client.SoloHud;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * A player drawn as a statue: a client-only player that never joins the level, with their skin (from the tab list or fetched by uuid) and the
 * gear they last wore ({@link BoardGear}). Drawn with the game's own player renderer, so armor, held items and other mods' layers show as on
 * the real player. Its name tag is hidden ({@code BoardClient}).
 */
public final class Statue extends RemotePlayer {
    private List<ItemStack> worn = List.of();

    Statue(ClientLevel level, CineNetwork.Standing s) {
        super(level, new GameProfile(s.id(), s.name()));
        setSilent(true);
        dress(s.gear());
    }

    /** Puts on {@code gear} ({@link BoardGear#SLOTS} order) when it differs from what is on. */
    void dress(List<ItemStack> gear) {
        if (gear == worn) return;
        worn = gear;
        for (int i = 0; i < BoardGear.SLOTS.length; i++) setItemSlot(BoardGear.SLOTS[i], i < gear.size() ? gear.get(i).copy() : ItemStack.EMPTY);
    }

    @Override
    public ResourceLocation getSkinTextureLocation() {
        return SoloHud.skin(getUUID(), getGameProfile().getName());
    }

    @Override
    public String getModelName() {
        return SoloHud.model(getUUID());
    }

    @Override
    public boolean isModelPartShown(PlayerModelPart part) {
        return part != PlayerModelPart.CAPE;
    }

    @Override
    public boolean isSpectator() {
        return false;
    }

    @Override
    public boolean isCreative() {
        return false;
    }
}
