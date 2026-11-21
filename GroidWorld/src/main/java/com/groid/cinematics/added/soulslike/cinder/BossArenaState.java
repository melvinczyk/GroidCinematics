package com.groid.cinematics.added.soulslike.cinder;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;

public final class BossArenaState extends SavedData {
   private static final String NAME = "groidcinematics_cinder_arenas";
   private final List<BossArenaState.Spot> spots = new ArrayList();

   public static BossArenaState get(ServerLevel level) {
      return (BossArenaState)level.getDataStorage().computeIfAbsent(BossArenaState::load, BossArenaState::new, "groidcinematics_cinder_arenas");
   }

   private static BossArenaState load(CompoundTag tag) {
      BossArenaState s = new BossArenaState();

      for(Tag t : tag.getList("Spots", 10)) {
         CompoundTag c = (CompoundTag)t;
         s.spots.add(new BossArenaState.Spot(c.getString("Kind"), new Vec3(c.getDouble("X"), c.getDouble("Y"), c.getDouble("Z")), c.getFloat("Yaw")));
      }

      return s;
   }

   public CompoundTag save(CompoundTag tag) {
      ListTag list = new ListTag();

      for(BossArenaState.Spot s : this.spots) {
         CompoundTag c = new CompoundTag();
         c.putString("Kind", s.kind());
         c.putDouble("X", s.pos().x);
         c.putDouble("Y", s.pos().y);
         c.putDouble("Z", s.pos().z);
         c.putFloat("Yaw", s.yaw());
         list.add(c);
      }

      tag.put("Spots", list);
      return tag;
   }

   public void add(String kind, Vec3 pos, float yaw) {
      if (this.find(kind, pos, 2.0D) == null) {
         this.spots.add(new BossArenaState.Spot(kind, pos, yaw));
         this.setDirty();
      }
   }

   public BossArenaState.Spot find(String kind, Vec3 pos, double radius) {
      for(BossArenaState.Spot s : this.spots) {
         if (s.kind().equals(kind) && s.pos().distanceTo(pos) <= radius) {
            return s;
         }
      }

      return null;
   }

   public void remove(BossArenaState.Spot s) {
      if (this.spots.remove(s)) {
         this.setDirty();
      }

   }

   public List<BossArenaState.Spot> all(String kind) {
      List<BossArenaState.Spot> out = new ArrayList();

      for(BossArenaState.Spot s : this.spots) {
         if (s.kind().equals(kind)) {
            out.add(s);
         }
      }

      return out;
   }

   public static record Spot(String kind, Vec3 pos, float yaw) {
   }
}
