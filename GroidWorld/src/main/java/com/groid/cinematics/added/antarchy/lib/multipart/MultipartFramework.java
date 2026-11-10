package com.groid.cinematics.added.antarchy.lib.multipart;

import com.groid.cinematics.added.antarchy.network.AntarchyNetwork;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

public final class MultipartFramework {
   private static final double MAX_ATTACK_DISTANCE_SQR = 10000.0D;
   private static final AtomicInteger NEXT_CLIENT_PART_ID = new AtomicInteger();
   private static boolean warnedMissingFactory;
   @Nullable
   private static MultipartFramework.@Nullable PartFactory partFactory = (owner, partIndex, spec) -> new MultipartPartEntity((Entity)owner, owner, partIndex, spec);   // GROID: the Forge side's factory, set here

   private MultipartFramework() {
   }

   public static void setPartFactory(MultipartFramework.PartFactory factory) {
      partFactory = (MultipartFramework.PartFactory)Objects.requireNonNull(factory, "factory");
   }

   public static Entity[] createMultipartParts(MultipartEntityOwner owner) {
      if (partFactory == null) {
         if (!warnedMissingFactory) {
            warnedMissingFactory = true;
            com.groid.cinematics.added.antarchy.AntarchyPort.LOGGER.warn("Multipart part factory has not been set on this platform; multipart entities will fall back to their base hitbox only");
         }

         return new Entity[0];
      } else {
         MultipartPartDefinition[] parts = owner.anthology$getMultipartLayout().parts();
         Entity[] created = new Entity[parts.length];

         for(int i = 0; i < parts.length; ++i) {
            created[i] = createMultipartPart(owner, i, parts[i]);
         }

         return created;
      }
   }

   public static Entity createMultipartPart(MultipartEntityOwner owner, int index, MultipartPartDefinition spec) {
      MultipartFramework.PartFactory factory = partFactory;
      if (factory == null) {
         throw new IllegalStateException("Multipart part factory has not been set");
      } else {
         Entity part = factory.create(owner, index, spec);
         if (part.level().isClientSide()) {
            part.setId(NEXT_CLIENT_PART_ID.decrementAndGet());
         }

         return part;
      }
   }

   public static Entity[] ensureParts(MultipartEntityOwner owner) {
      Entity[] parts = owner.anthology$getMultipartParts();
      if (parts == null) {
         parts = owner.anthology$createMultipartParts();
         owner.anthology$setMultipartParts(parts);
         owner.anthology$syncMultipartParts();
      }

      return parts;
   }

   public static void spawnMultipartParts(MultipartEntityOwner owner) {
      if (owner.anthology$getMultipartParts() == null) {
         owner.anthology$setMultipartParts(owner.anthology$createMultipartParts());
      }

      syncMultipartParts(owner);
   }

   public static void discardMultipartParts(MultipartEntityOwner owner) {
      Entity[] parts = owner.anthology$getMultipartParts();
      if (parts != null) {
         for(Entity part : parts) {
            if (part != null) {
               part.discard();
            }
         }

         owner.anthology$setMultipartParts((Entity[])null);
      }
   }

   public static void syncMultipartParts(MultipartEntityOwner owner) {
      Entity[] parts = owner.anthology$getMultipartParts();
      if (parts != null) {
         for(Entity part : parts) {
            if (part instanceof MultipartPartAccess) {
               MultipartPartAccess access = (MultipartPartAccess)part;
               access.anthology$syncFromParent();
            }
         }

      }
   }

   public static void sendMultipartAttack(UUID parentId, int partIndex, float damage) {
      AntarchyNetwork.sendToServer(new AntarchyNetwork.MultipartAttack(parentId, partIndex, damage));
   }

   public static void sendMultipartInteract(UUID parentId, int partIndex, int handId) {
      AntarchyNetwork.sendToServer(new AntarchyNetwork.MultipartInteract(parentId, partIndex, handId));
   }

   private static @Nullable Entity findPart(ServerPlayer player, UUID parentId, int partIndex) {
      Entity parent = player.serverLevel().getEntity(parentId);
      if (!(parent instanceof MultipartEntityOwner owner)) {
         return null;
      } else {
         Entity[] parts = ensureParts(owner);
         if (partIndex >= 0 && partIndex < parts.length) {
            Entity part = parts[partIndex];
            return part != null && !part.isRemoved() ? part : null;
         } else {
            return null;
         }
      }
   }

   public static void handleAttack(UUID parentId, int partIndex, float damage, ServerPlayer player) {
      Entity part = findPart(player, parentId, partIndex);
      if (part != null && player.distanceToSqr(part) <= 10000.0D) {
         player.attack(part);
      }

   }

   public static void handleInteract(UUID parentId, int partIndex, int handId, ServerPlayer player) {
      Entity part = findPart(player, parentId, partIndex);
      if (part != null) {
         Entity parent = player.serverLevel().getEntity(parentId);
         if (parent instanceof MultipartEntityOwner) {
            MultipartEntityOwner owner = (MultipartEntityOwner)parent;
            InteractionHand hand = handId == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            owner.anthology$interactMultipartPart(part, player, part.position(), hand);
         }
      }

   }

   public interface PartFactory {
      Entity create(MultipartEntityOwner var1, int var2, MultipartPartDefinition var3);
   }
}
