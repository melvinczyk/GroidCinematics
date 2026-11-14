/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.state.BlockState
 *  org.jetbrains.annotations.Nullable
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.beasts.IceColossus;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class Hooks {
    @Nullable
    public static Voice VOICE;
    @Nullable
    public static ColossusTalk COLOSSUS;
    public static Predicate<BlockState> ICICLE;
    public static Predicate<BlockState> ICICLE_TIP;
    @Nullable
    public static Ward WARD;

    private Hooks() {
    }

    static {
        ICICLE = s -> s.is(Blocks.POINTED_DRIPSTONE);
        ICICLE_TIP = s -> s.is(Blocks.POINTED_DRIPSTONE);
    }

    public static interface Ward {
        public void at(ServerLevel var1, Entity var2, @Nullable Entity var3, int var4);
    }

    public static interface ColossusTalk {
        public void hello(ServerPlayer var1, IceColossus var2);

        public void answer(ServerPlayer var1, IceColossus var2, int var3);
    }

    public static interface Voice {
        public boolean meet(ServerPlayer var1, Mob var2, String var3);

        public void answer(ServerPlayer var1, Mob var2, String var3, int var4);
    }
}

