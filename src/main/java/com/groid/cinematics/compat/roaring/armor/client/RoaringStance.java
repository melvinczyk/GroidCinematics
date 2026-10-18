package com.groid.cinematics.compat.roaring.armor.client;
import com.groid.cinematics.compat.roaring.armor.RoaringArmor;

import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractFadeModifier;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractModifier;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.Ease;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationFactory;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import dev.kosmx.playerAnim.minecraftApi.layers.LeftHandedHelperModifier;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class RoaringStance {
   /** Registers the layer (Player Animator only). */
   private static final ResourceLocation LAYER_ID = new ResourceLocation("groidcinematics", "roaring_knight_stance");
   private static final ResourceLocation IDLE_ANIMATION = new ResourceLocation("groidcinematics", "roaring_knight_idle");
   private static final ResourceLocation MAIN_HAND_ACTION_ANIMATION = new ResourceLocation("groidcinematics", "roaring_knight_main_hand_action");
   private static final ResourceLocation OFF_HAND_ACTION_ANIMATION = new ResourceLocation("groidcinematics", "roaring_knight_off_hand_action");
   private static final ResourceLocation BOTH_HANDS_ACTION_ANIMATION = new ResourceLocation("groidcinematics", "roaring_knight_both_hands_action");
   private static final ResourceLocation PARRY_ANIMATION = new ResourceLocation("groidcinematics", "roaring_knight_parry");
   private static final ResourceLocation CROUCH_ANIMATION = new ResourceLocation("groidcinematics", "roaring_knight_crouch");
   private static final int LAYER_PRIORITY = 200;
   private static final int TRANSITION_TICKS = 5;
   private static final Map<AbstractClientPlayer, RoaringStance.Stance> ACTIVE_STANCES = new WeakHashMap();

   private RoaringStance() {
   }

   public static void registerAnimationLayer() {
      PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(LAYER_ID, 200, (player) -> new ModifierLayer((IAnimation)null, new AbstractModifier[]{new LeftHandedHelperModifier(player)}));
   }

   @SubscribeEvent
   public static void onClientTick(TickEvent.ClientTickEvent event) {
      if (event.phase == Phase.END) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.level == null) {
            ACTIVE_STANCES.clear();
         } else {
            for(AbstractClientPlayer player : minecraft.level.players()) {
               updatePlayerAnimation(player);
            }

            ACTIVE_STANCES.keySet().removeIf((playerx) -> playerx.isRemoved() || playerx.level() != minecraft.level);
         }
      }
   }

   private static void updatePlayerAnimation(AbstractClientPlayer player) {
      IAnimation registeredLayer = PlayerAnimationAccess.getPlayerAssociatedData(player).get(LAYER_ID);
      if (registeredLayer instanceof ModifierLayer<?> rawLayer) {
         RoaringStance.Stance desired = getVisualStance(player);
         RoaringStance.Stance current = (RoaringStance.Stance)ACTIVE_STANCES.getOrDefault(player, RoaringStance.Stance.NONE);
         if (desired != current) {
            IAnimation nextAnimation = createAnimation(desired);
            if (desired == RoaringStance.Stance.NONE || nextAnimation != null) {
               int transitionTicks = !desired.isArmAction() && !current.isArmAction() && desired != RoaringStance.Stance.PARRY && current != RoaringStance.Stance.PARRY ? 5 : 1;
               AbstractFadeModifier transition = AbstractFadeModifier.standardFadeIn(transitionTicks, Ease.INOUTSINE);
               ((ModifierLayer<IAnimation>) rawLayer).replaceAnimationWithFade(transition, nextAnimation, true);
               if (desired == RoaringStance.Stance.NONE) {
                  ACTIVE_STANCES.remove(player);
               } else {
                  ACTIVE_STANCES.put(player, desired);
               }

            }
         }
      }
   }

   public static RoaringStance.Stance getVisualStance(AbstractClientPlayer player) {
      if (RoaringArmor.hasFullSet(player) && !player.isSwimming() && !player.isPassenger() && !player.isSleeping()) {
         if (RoaringArmor.isParryActiveClient(player)) {
            return RoaringStance.Stance.PARRY;
         } else if (player.isCrouching()) {
            return RoaringStance.Stance.CROUCH;
         } else {
            boolean mainHandAction = player.swinging && player.swingingArm == InteractionHand.MAIN_HAND;
            boolean offHandAction = player.swinging && player.swingingArm == InteractionHand.OFF_HAND;
            if (player.isUsingItem()) {
               mainHandAction |= player.getUsedItemHand() == InteractionHand.MAIN_HAND;
               offHandAction |= player.getUsedItemHand() == InteractionHand.OFF_HAND;
            }

            if (mainHandAction && offHandAction) {
               return RoaringStance.Stance.BOTH_HANDS_ACTION;
            } else if (mainHandAction) {
               return RoaringStance.Stance.MAIN_HAND_ACTION;
            } else {
               return offHandAction ? RoaringStance.Stance.OFF_HAND_ACTION : RoaringStance.Stance.IDLE;
            }
         }
      } else {
         return RoaringStance.Stance.NONE;
      }
   }

   public static RoaringStance.Stance getTrackedStance(AbstractClientPlayer player) {
      RoaringStance.Stance tracked = (RoaringStance.Stance)ACTIVE_STANCES.get(player);
      return tracked != null ? tracked : getVisualStance(player);
   }

   private static IAnimation createAnimation(RoaringStance.Stance stance) {
      ResourceLocation var10000;
      switch (stance) {
         case IDLE:
            var10000 = IDLE_ANIMATION;
            break;
         case MAIN_HAND_ACTION:
            var10000 = MAIN_HAND_ACTION_ANIMATION;
            break;
         case OFF_HAND_ACTION:
            var10000 = OFF_HAND_ACTION_ANIMATION;
            break;
         case BOTH_HANDS_ACTION:
            var10000 = BOTH_HANDS_ACTION_ANIMATION;
            break;
         case PARRY:
            var10000 = PARRY_ANIMATION;
            break;
         case CROUCH:
            var10000 = CROUCH_ANIMATION;
            break;
         case NONE:
            var10000 = null;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      ResourceLocation animationId = var10000;
      if (animationId == null) {
         return null;
      } else {
         KeyframeAnimation animation = PlayerAnimationRegistry.getAnimation(animationId);
         return animation == null ? null : (new KeyframeAnimationPlayer(withArticulatedLimbs(animation, stance))).setFirstPersonMode(FirstPersonMode.NONE);
      }
   }

   private static KeyframeAnimation withArticulatedLimbs(KeyframeAnimation animation, RoaringStance.Stance stance) {
      KeyframeAnimation.AnimationBuilder builder = animation.mutableCopy();
      if (stance == RoaringStance.Stance.CROUCH) {
         addStaticBend(builder.rightLeg, 28, 100.0F);
         addStaticBend(builder.leftLeg, 28, 100.0F);
         addStaticBend(builder.leftArm, 28, -92.5F);
      } else {
         addLoopingBend(builder.rightLeg, 122.5F, 115.0F);
         addLoopingBend(builder.leftLeg, 0.0F, 22.5F);
      }

      return builder.build();
   }

   private static void addLoopingBend(KeyframeAnimation.StateCollection limb, float startDegrees, float middleDegrees) {
      addBendKeyframe(limb, 0, startDegrees);
      addBendKeyframe(limb, 30, middleDegrees);
      addBendKeyframe(limb, 60, startDegrees);
   }

   private static void addStaticBend(KeyframeAnimation.StateCollection limb, int endTick, float degrees) {
      addBendKeyframe(limb, 0, degrees);
      addBendKeyframe(limb, endTick, degrees);
   }

   private static void addBendKeyframe(KeyframeAnimation.StateCollection limb, int tick, float degrees) {
      if (limb != null && limb.isBendable()) {
         limb.bendDirection.addKeyFrame(tick, 0.0F, Ease.INOUTSINE, 0, true);
         limb.bend.addKeyFrame(tick, degrees, Ease.INOUTSINE, 0, true);
      }
   }

   public static enum Stance {
      NONE,
      IDLE,
      MAIN_HAND_ACTION,
      OFF_HAND_ACTION,
      BOTH_HANDS_ACTION,
      PARRY,
      CROUCH;

      private boolean isArmAction() {
         return this == MAIN_HAND_ACTION || this == OFF_HAND_ACTION || this == BOTH_HANDS_ACTION || this == PARRY;
      }

      // $FF: synthetic method
      private static RoaringStance.Stance[] $values() {
         return new RoaringStance.Stance[]{NONE, IDLE, MAIN_HAND_ACTION, OFF_HAND_ACTION, BOTH_HANDS_ACTION, PARRY, CROUCH};
      }
   }
}
