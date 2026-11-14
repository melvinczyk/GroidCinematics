package com.groid.cinematics.added.monsterexpansion.client;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import com.groid.cinematics.added.monsterexpansion.capabilities.IActionAnimator;
import com.groid.cinematics.added.monsterexpansion.capabilities.ModCapabilities;
import org.joml.Vector3f;

@EventBusSubscriber(
   modid = "monsterexpansion",
   value = {Dist.CLIENT}
)
public class AnimationEvents {
   public static final Map<Integer, Map<String, TransformData>> clientVisualCache = new ConcurrentHashMap();
   private static PlayerBoneAnimator<AbstractClientPlayer> pendingAnimator = null;

   public AnimationEvents() {
   }

   @SubscribeEvent
   public static void onRenderPlayerPre(RenderLivingEvent.Pre<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> event) {
      if (event.getRenderer() instanceof PlayerRenderer) {
         AbstractClientPlayer player = (AbstractClientPlayer)event.getEntity();
         player.getCapability(ModCapabilities.ACTION_ANIMATOR).ifPresent((cap) -> {
            if (cap.isPlaying()) {
               if (cap.shouldLockHead()) {
                  float headYaw = player.getYHeadRot();
                  float headYawO = player.yHeadRotO;
                  player.setYBodyRot(headYaw);
                  player.yBodyRotO = headYawO;
               } else {
                  float forcedYaw = cap.getForcedYaw();
                  if (forcedYaw != -1.0F) {
                     player.setYBodyRot(forcedYaw);
                     player.yBodyRotO = forcedYaw;
                  }
               }

            }
         });
      }
   }

   @SubscribeEvent
   public static void onRenderPlayerPost(RenderLivingEvent.Post<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> event) {
      if (event.getEntity() instanceof AbstractClientPlayer) {
         AbstractClientPlayer player = (AbstractClientPlayer)event.getEntity();
         PlayerModel<AbstractClientPlayer> model = (PlayerModel)event.getRenderer().getModel();
         if (pendingAnimator != null) {
            Map<String, TransformData> computed = pendingAnimator.getLastComputedData();
            if (computed != null && !computed.isEmpty()) {
               clientVisualCache.put(player.getId(), new HashMap(computed));
            }

            pendingAnimator.restore();
            pendingAnimator = null;
         } else {
            player.getCapability(ModCapabilities.ACTION_ANIMATOR).ifPresent((cap) -> {
               if (!cap.isPlaying()) {
                  clientVisualCache.remove(player.getId());
               }

            });
            Map<String, TransformData> snapshot = new HashMap();
            scrapeVanillaPart(snapshot, "head", model.head);
            scrapeVanillaPart(snapshot, "body", model.body);
            scrapeVanillaPart(snapshot, "right_arm", model.rightArm);
            scrapeVanillaPart(snapshot, "left_arm", model.leftArm);
            scrapeVanillaPart(snapshot, "right_leg", model.rightLeg);
            scrapeVanillaPart(snapshot, "left_leg", model.leftLeg);
            clientVisualCache.putIfAbsent(player.getId(), snapshot);
         }

      }
   }

   public static void scrapeVanillaPart(Map<String, TransformData> map, String name, ModelPart part) {
      float deg = 57.295776F;
      Vector3f rot = new Vector3f(part.xRot * deg, part.yRot * deg, part.zRot * deg);
      Vector3f pos = new Vector3f(0.0F, 0.0F, 0.0F);
      map.put(name, new TransformData(rot, pos));
   }

   @SubscribeEvent
   public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
      if (event.phase == Phase.END && event.player.level().isClientSide) {
         event.player.getCapability(ModCapabilities.ACTION_ANIMATOR).ifPresent((cap) -> {
            cap.decreaseTimer(event.player.tickCount);
            if (cap.isPlaying()) {
               if (cap.shouldLockHead()) {
                  event.player.setYBodyRot(event.player.getYHeadRot());
               } else {
                  float forcedYaw = cap.getForcedYaw();
                  if (forcedYaw != -1.0F) {
                     event.player.setYBodyRot(forcedYaw);
                  }
               }
            }

         });
      }

   }
}
