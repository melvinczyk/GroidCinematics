package com.groid.cinematics.compat.bfb.helvar;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Where each Helvar was first found waiting (his dais in an Underworld Arena, and which way it faces), per dimension
 * ({@code data/groidcine_helvar_thrones.dat}): a Helvar re-formed after his death is put back there.
 */
public final class HelvarThrones extends SavedData {
    public record Throne(BlockPos pos, Direction facing) {}

    private static final String NAME = "groidcine_helvar_thrones";
    private final List<Throne> thrones = new ArrayList<>();

    public static HelvarThrones get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(HelvarThrones::load, HelvarThrones::new, NAME);
    }

    private static HelvarThrones load(CompoundTag tag) {
        HelvarThrones t = new HelvarThrones();
        for (Tag e : tag.getList("thrones", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) e;
            Direction d = Direction.byName(c.getString("facing"));
            t.thrones.add(new Throne(NbtUtils.readBlockPos(c.getCompound("pos")), d == null ? Direction.SOUTH : d));
        }
        return t;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Throne t : thrones) {
            CompoundTag c = new CompoundTag();
            c.put("pos", NbtUtils.writeBlockPos(t.pos));
            c.putString("facing", t.facing.getSerializedName());
            list.add(c);
        }
        tag.put("thrones", list);
        return tag;
    }

    /** A waiting Helvar's home, remembered (once per dais). */
    void note(UnderworldKnightEntity h) {
        var home = h.getEntityData().get(UnderworldKnightEntity.DATA_HOME);
        var facing = h.getEntityData().get(UnderworldKnightEntity.DATA_HOME_FACING);
        if (home.isEmpty() || facing.isEmpty()) return;
        for (Throne t : thrones) if (t.pos.distSqr(home.get()) < 16 * 16) return;
        thrones.add(new Throne(home.get(), facing.get()));
        setDirty();
    }

    @Nullable
    Throne nearest(Vec3 at, double within) {
        Throne best = null;
        double bd = within * within;
        for (Throne t : thrones) {
            double d = Vec3.atBottomCenterOf(t.pos).distanceToSqr(at);
            if (d < bd) {
                bd = d;
                best = t;
            }
        }
        return best;
    }
}
