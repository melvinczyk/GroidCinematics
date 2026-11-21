package com.groid.cinematics.added.legend.entity.fx;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Component.Serializer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class DisplayFx {
   private final ServerLevel level;
   private final List<DisplayFx.Handle> handles = new ArrayList();
   private int now;

   public DisplayFx(ServerLevel level) {
      this.level = level;
   }

   public ServerLevel level() {
      return this.level;
   }

   public boolean isEmpty() {
      return this.handles.isEmpty();
   }

   public void tick() {
      ++this.now;
      Iterator<DisplayFx.Handle> iterator = this.handles.iterator();

      while(iterator.hasNext()) {
         DisplayFx.Handle handle = (DisplayFx.Handle)iterator.next();
         if (handle.tick()) {
            handle.display.discard();
            iterator.remove();
         }
      }

   }

   public void clear() {
      for(DisplayFx.Handle handle : this.handles) {
         handle.display.discard();
      }

      this.handles.clear();
   }

   public DisplayFx.Handle block(BlockState state, Vec3 anchor, DisplayFx.Pose pose) {
      CompoundTag tag = baseTag(pose);
      tag.put("block_state", NbtUtils.writeBlockState(state));
      return this.spawn((Display)EntityType.BLOCK_DISPLAY.create(this.level), tag, anchor);
   }

   public DisplayFx.Handle item(ItemStack stack, Vec3 anchor, DisplayFx.Pose pose) {
      return this.item(stack, anchor, pose, "fixed");
   }

   public DisplayFx.Handle item(ItemStack stack, Vec3 anchor, DisplayFx.Pose pose, String context) {
      CompoundTag tag = baseTag(pose);
      tag.put("item", stack.save(new CompoundTag()));
      tag.putString("item_display", context);
      return this.spawn((Display)EntityType.ITEM_DISPLAY.create(this.level), tag, anchor);
   }

   public DisplayFx.Handle text(Component text, Vec3 anchor, DisplayFx.Pose pose, boolean billboard, int background) {
      CompoundTag tag = baseTag(pose);
      tag.putString("text", Serializer.toJson(text));
      tag.putInt("background", background);
      tag.putBoolean("shadow", false);
      tag.putInt("line_width", 400);
      if (billboard) {
         tag.putString("billboard", "center");
      }

      return this.spawn((Display)EntityType.TEXT_DISPLAY.create(this.level), tag, anchor);
   }

   private static CompoundTag baseTag(DisplayFx.Pose pose) {
      CompoundTag tag = new CompoundTag();
      tag.put("Tags", FxCleanup.tagList());
      tag.put("transformation", pose.toNbt());
      CompoundTag brightness = new CompoundTag();
      brightness.putInt("block", 15);
      brightness.putInt("sky", 15);
      tag.put("brightness", brightness);
      tag.putFloat("view_range", 2.0F);
      return tag;
   }

   private DisplayFx.Handle spawn(Display display, CompoundTag tag, Vec3 anchor) {
      if (display == null) {
         return DisplayFx.Handle.NONE;
      } else {
         display.load(tag);
         display.moveTo(anchor.x, anchor.y, anchor.z, 0.0F, 0.0F);
         this.level.addFreshEntity(display);
         DisplayFx.Handle handle = new DisplayFx.Handle(this, display);
         this.handles.add(handle);
         return handle;
      }
   }

   static void apply(Display display, DisplayFx.Pose pose, int duration, CompoundTag extra) {
      if (!display.isRemoved()) {
         CompoundTag tag = display.saveWithoutId(new CompoundTag());
         if (pose != null) {
            tag.put("transformation", pose.toNbt());
         }

         tag.putInt("interpolation_duration", duration);
         tag.putInt("start_interpolation", 0);
         if (extra != null) {
            tag.merge(extra);
         }

         display.load(tag);
      }
   }

   public static Quaternionf basis(Vector3f x, Vector3f y, Vector3f z) {
      return (new Quaternionf()).setFromNormalized(new Matrix3f(x, y, z));
   }

   public static Quaternionf lookAlong(Vector3f dir) {
      Vector3f z = (new Vector3f(dir)).normalize();
      Vector3f up = Math.abs(z.y) > 0.98F ? new Vector3f(1.0F, 0.0F, 0.0F) : new Vector3f(0.0F, 1.0F, 0.0F);
      Vector3f x = (new Vector3f(up)).cross(z).normalize();
      Vector3f y = (new Vector3f(z)).cross(x).normalize();
      return basis(x, y, z);
   }

   public static Quaternionf flatSpin(float spinDeg) {
      return (new Quaternionf()).rotateY((float)Math.toRadians((double)spinDeg)).rotateX((float)Math.toRadians(90.0D));
   }

   public static Quaternionf flat(float yawDeg) {
      return (new Quaternionf()).rotateY((float)Math.toRadians((double)yawDeg)).rotateX((float)Math.toRadians(-90.0D));
   }

   public static Vector3f vec(Vec3 v) {
      return new Vector3f((float)v.x, (float)v.y, (float)v.z);
   }

   public static final class Handle {
      static final DisplayFx.Handle NONE = new DisplayFx.Handle((DisplayFx)null, (Display)null);
      private final DisplayFx owner;
      private final Display display;
      private final int born;
      private final List<DisplayFx.Handle.Key> keys = new ArrayList();
      private int life = 20;

      private Handle(DisplayFx owner, Display display) {
         this.owner = owner;
         this.display = display;
         this.born = owner != null ? owner.now : 0;
      }

      public DisplayFx.Handle key(int at, DisplayFx.Pose pose, int duration) {
         if (this.display != null) {
            this.keys.add(new DisplayFx.Handle.Key(Math.max(1, at), pose, duration, (CompoundTag)null));
         }

         return this;
      }

      public DisplayFx.Handle block(int at, BlockState state) {
         if (this.display != null) {
            CompoundTag extra = new CompoundTag();
            extra.put("block_state", NbtUtils.writeBlockState(state));
            this.keys.add(new DisplayFx.Handle.Key(Math.max(1, at), (DisplayFx.Pose)null, 0, extra));
         }

         return this;
      }

      public DisplayFx.Handle text(int at, Component text) {
         if (this.display != null) {
            CompoundTag extra = new CompoundTag();
            extra.putString("text", Serializer.toJson(text));
            this.keys.add(new DisplayFx.Handle.Key(Math.max(1, at), (DisplayFx.Pose)null, 0, extra));
         }

         return this;
      }

      public void setText(Component text) {
         if (this.display != null) {
            CompoundTag extra = new CompoundTag();
            extra.putString("text", Serializer.toJson(text));
            DisplayFx.apply(this.display, (DisplayFx.Pose)null, 0, extra);
         }

      }

      public void moveNow(DisplayFx.Pose pose, int duration) {
         if (this.display != null) {
            DisplayFx.apply(this.display, pose, duration, (CompoundTag)null);
         }

      }

      public DisplayFx.Handle life(int ticks) {
         this.life = ticks;
         return this;
      }

      public DisplayFx.Handle forever() {
         this.life = Integer.MAX_VALUE;
         return this;
      }

      public void kill() {
         this.life = 0;
      }

      public DisplayFx.Handle ride(Entity vehicle) {
         if (this.display != null) {
            this.display.startRiding(vehicle, true);
         }

         return this;
      }

      public boolean alive() {
         return this.display != null && !this.display.isRemoved() && this.owner.now - this.born < this.life;
      }

      boolean tick() {
         if (this.display.isRemoved()) {
            return true;
         } else {
            int age = this.owner.now - this.born;
            Iterator<DisplayFx.Handle.Key> iterator = this.keys.iterator();

            while(iterator.hasNext()) {
               DisplayFx.Handle.Key key = (DisplayFx.Handle.Key)iterator.next();
               if (age >= key.at) {
                  DisplayFx.apply(this.display, key.pose, key.duration, key.extra);
                  iterator.remove();
               }
            }

            return age >= this.life;
         }
      }

      private static record Key(int at, DisplayFx.Pose pose, int duration, CompoundTag extra) {
      }
   }

   public static record Pose(Vector3f translation, Quaternionf left, Vector3f scale, Quaternionf right) {
      public static DisplayFx.Pose box(Vector3f center, Quaternionf rot, Vector3f size) {
         Vector3f corner = (new Vector3f(size)).mul(-0.5F).rotate(rot).add(center);
         return new DisplayFx.Pose(corner, new Quaternionf(rot), new Vector3f(size), new Quaternionf());
      }

      public static DisplayFx.Pose bar(Vector3f start, Quaternionf rot, float width, float height, float length) {
         Vector3f corner = (new Vector3f(-width * 0.5F, -height * 0.5F, 0.0F)).rotate(rot).add(start);
         return new DisplayFx.Pose(corner, new Quaternionf(rot), new Vector3f(width, height, Math.max(length, 0.0F)), new Quaternionf());
      }

      public static DisplayFx.Pose at(Vector3f center, Quaternionf rot, float scale) {
         return new DisplayFx.Pose(new Vector3f(center), new Quaternionf(rot), new Vector3f(scale, scale, scale), new Quaternionf());
      }

      CompoundTag toNbt() {
         CompoundTag tag = new CompoundTag();
         tag.put("translation", floats(this.translation.x, this.translation.y, this.translation.z));
         tag.put("left_rotation", floats(this.left.x, this.left.y, this.left.z, this.left.w));
         tag.put("scale", floats(this.scale.x, this.scale.y, this.scale.z));
         tag.put("right_rotation", floats(this.right.x, this.right.y, this.right.z, this.right.w));
         return tag;
      }

      private static ListTag floats(float... values) {
         ListTag list = new ListTag();

         for(float value : values) {
            list.add(FloatTag.valueOf(value));
         }

         return list;
      }
   }
}
