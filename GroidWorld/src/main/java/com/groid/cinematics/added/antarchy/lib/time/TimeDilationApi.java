package com.groid.cinematics.added.antarchy.lib.time;

import com.groid.cinematics.added.antarchy.AntarchyObjects;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: Anthology's time dilation slowed time itself inside a field (movement, projectiles, cooldowns, sounds, animations: ~37 mixins). Not ported: a field
 * here is {@link TimeDilationFieldEntity}, a dome that slows the living and the projectiles inside it (the owner's call, 2026-11-10).
 */
public final class TimeDilationApi {
   private TimeDilationApi() {
   }

   public static TimeDilationFieldEntity createField(ServerLevel level, Vec3 center, double radius, double rate, int durationTicks) {
      return createField(level, center, radius, rate, durationTicks, null);
   }

   public static TimeDilationFieldEntity createField(ServerLevel level, Vec3 center, double radius, double rate, int durationTicks, @Nullable UUID ownerId) {
      return createField(level, center, radius, rate, durationTicks, ownerId, true);
   }

   public static TimeDilationFieldEntity createField(ServerLevel level, Vec3 center, double radius, double rate, int durationTicks, @Nullable UUID ownerId, boolean visual) {
      TimeDilationFieldEntity field = new TimeDilationFieldEntity(AntarchyObjects.TIME_FIELD.get(), level);
      field.setPos(center.x, center.y, center.z);
      field.configure(radius, rate, durationTicks, ownerId, visual);
      level.addFreshEntity(field);
      return field;
   }
}
