/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.network.PacketDistributor
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.FarViewNetwork;
import com.groid.cinematics.added.exomech.SelectionNetwork;
import com.groid.cinematics.added.exomech.StormCombatRules;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;

public final class StormNetwork {
    public static void attack(Entity source, int attack) {
        ServerLevel level;
        block4: {
            block3: {
                Level level2 = source.level();
                if (!(level2 instanceof ServerLevel)) break block3;
                level = (ServerLevel)level2;
                if (StormCombatRules.validAttack(attack)) break block4;
            }
            return;
        }
        long seed = level.getGameTime() * 7717L + (long)source.getId() * 131L + (long)attack * 7919L;
        Burst burst = new Burst(level.dimension().location(), source.position(), attack, seed);
        AABB bounds = FarViewNetwork.bounds(source);
        for (ServerPlayer player : level.players()) {
            if (!(bounds.distanceToSqr(player.position()) < 589824.0)) continue;
            SelectionNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), burst);
        }
    }

    private StormNetwork() {
    }

    public record Burst(ResourceLocation dimension, Vec3 origin, int attack, long seed) {
        public static void encode(Burst m, FriendlyByteBuf b) {
            b.writeResourceLocation(m.dimension);
            b.writeDouble(m.origin.x);
            b.writeDouble(m.origin.y);
            b.writeDouble(m.origin.z);
            b.writeVarInt(m.attack);
            b.writeLong(m.seed);
        }

        public static Burst decode(FriendlyByteBuf b) {
            return new Burst(b.readResourceLocation(), new Vec3(b.readDouble(), b.readDouble(), b.readDouble()), b.readVarInt(), b.readLong());
        }
    }
}

