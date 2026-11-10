package com.groid.cinematics.added.soulslike.cinder;

import com.groid.cinematics.added.soulslike.cinder.effect.CinderRigEntity;
import com.groid.cinematics.added.soulslike.cinder.script.CinderScript;
import com.groid.cinematics.added.soulslike.cinder.script.FightScores;
import com.groid.cinematics.added.soulslike.cinder.CinderModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

public final class CinderItemAbilities {
   private static final int STAFF_MODEL = 1;
   private static final String SPEAR_THROWS = "slb_lightning_spear_meter";
   private static final String SPEAR_TAG_UNTIL = "slb_lightning_spear_until";
   private static final ThreadLocal<Boolean> BONUS = ThreadLocal.withInitial(() -> false);

   private static int seconds(ForgeConfigSpec.IntValue v) {
      return v.get() * 20;
   }

   private CinderItemAbilities() {
   }

   private static int model(ItemStack stack) {
      return stack.hasTag() ? stack.getTag().getInt("CustomModelData") : 0;
   }

   public static boolean isFirelinkSword(ItemStack s) {
      return s.is((Item)CinderModItems.FIRELINK_GREATSWORD.get());
   }

   public static boolean isFirelinkStaff(ItemStack s) {
      return isFirelinkSword(s) && model(s) == 1;
   }

   public static boolean isFarronSword(ItemStack s) {
      return s.is((Item)CinderModItems.FARRON_GREATSWORD.get());
   }

   public static boolean isSunlightSpear(ItemStack s) {
      return s.is((Item)CinderModItems.SUNLIGHT_SPEAR_MIRACLE.get());
   }

   public static boolean isSpinningStrike(ItemStack s) {
      return s.is((Item)CinderModItems.SPINNING_STRIKE_MIRACLE.get());
   }

   public static boolean isLightWaveMiracle(ItemStack s) {
      return s.is((Item)CinderModItems.LIGHT_WAVE_MIRACLE.get());
   }

   @SubscribeEvent
   public static void playerTick(TickEvent.PlayerTickEvent event) {
      if (event.phase == Phase.END) {
         Player data = event.player;
         if (data instanceof ServerPlayer) {
            ServerPlayer p = (ServerPlayer)data;
            CompoundTag data2 = p.getPersistentData();
            if (data2.contains("slb_lightning_spear_until") && p.tickCount >= data2.getInt("slb_lightning_spear_until")) {
               p.removeTag("lightning_spear");
               data2.remove("slb_lightning_spear_until");
            }

            updateFirelinkModel(p, p.getOffhandItem(), true);
            updateFirelinkModel(p, p.getMainHandItem(), false);
         }
      }
   }

   private static void updateFirelinkModel(ServerPlayer p, ItemStack stack, boolean offhand) {
      if (isFirelinkSword(stack)) {
         boolean staff = model(stack) == 1;
         if (staff != offhand) {
            if (offhand) {
               stack.getOrCreateTag().putInt("CustomModelData", 1);
            } else {
               stack.getOrCreateTag().remove("CustomModelData");
            }

            switchEffects(p, offhand ? 0.5D : -0.5D);
         }
      }
   }

   private static void switchEffects(ServerPlayer p, double side) {
      sound(p, "slb.soc.switch_mode", 25.0D, 0.5F, 1.0F);
      Vec3 at = CinderScript.local(p.position(), p.getYRot(), p.getXRot(), side, 1.0D, 0.0D);
      p.serverLevel().sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 50, 0.0D, 0.0D, 0.0D, 0.5D);
   }

   @SubscribeEvent
   public static void rightClick(PlayerInteractEvent.RightClickItem event) {
      Player stack = event.getEntity();
      if (stack instanceof ServerPlayer p) {
         ItemStack stack2 = event.getItemStack();
         if (isSunlightSpear(stack2)) {
            if (!p.getCooldowns().isOnCooldown(stack2.getItem())) {
               sunlightSpear(p, stack2);
            }

            event.setCanceled(true);
         } else if (!isSpinningStrike(stack2) && !isLightWaveMiracle(stack2)) {
            if (stack2.is((Item)CinderModItems.TELEPORT_MIRACLE.get())) {
               if (!p.getCooldowns().isOnCooldown(stack2.getItem()) && p.level().dimension() != Level.NETHER && FightScores.get(p, "in_boss_fight") < 1) {
                  teleportMiracle(p);
                  p.getCooldowns().addCooldown(stack2.getItem(), seconds(CinderConfig.TELEPORT_MIRACLE_COOLDOWN));
               }

               event.setCanceled(true);
            } else if (event.getHand() == InteractionHand.OFF_HAND && isFirelinkSword(stack2)) {
               if (!p.getCooldowns().isOnCooldown(stack2.getItem())) {
                  if (p.isShiftKeyDown()) {
                     kamehameha(p);
                  } else {
                     orbs(p, stack2);
                  }
               }

               event.setCanceled(true);
            }
         } else {
            if (!p.getCooldowns().isOnCooldown(stack2.getItem())) {
               if (isSpinningStrike(stack2)) {
                  spinningStrike(p);
               } else {
                  lightWaveMiracle(p);
               }

               p.getCooldowns().addCooldown(stack2.getItem(), seconds(isSpinningStrike(stack2) ? CinderConfig.SPINNING_STRIKE_COOLDOWN : CinderConfig.LIGHT_WAVE_MIRACLE_COOLDOWN));
            }

            event.setCanceled(true);
         }

      }
   }

   private static void spinningStrike(ServerPlayer p) {
      CinderRigEntity.spawnIncantation(p.serverLevel(), p, "incantation_heavy_swing");
   }

   private static void lightWaveMiracle(ServerPlayer p) {
      CinderRigEntity.spawnIncantation(p.serverLevel(), p, "incantation_light_wave");
   }

   private static void teleportMiracle(ServerPlayer p) {
      CinderRigEntity.spawnTeleport(p.serverLevel(), p);
   }

   private static void sunlightSpear(ServerPlayer p, ItemStack stack) {
      ServerLevel level = p.serverLevel();
      p.addTag("lightning_spear");
      p.getPersistentData().putInt("slb_lightning_spear_until", p.tickCount + 40);
      Vec3 at = CinderScript.local(p.position(), p.getYRot(), p.getXRot(), 0.0D, 1.0D, 3.0D);
      CinderRigEntity.spawnForPlayer(level, CinderRigEntity.Rig.SPEAR, p, at, p.getYRot(), p.getXRot());
      int thrown = p.getPersistentData().getInt("slb_lightning_spear_meter") + 1;
      int cooldown = 40;
      if (thrown >= CinderConfig.SUNLIGHT_SPEAR_CHARGES.get()) {
         cooldown = seconds(CinderConfig.SUNLIGHT_SPEAR_COOLDOWN);
         thrown = 0;
      }

      p.getPersistentData().putInt("slb_lightning_spear_meter", thrown);
      p.getCooldowns().addCooldown(stack.getItem(), cooldown);
      sound(p, "slb.soc.lightning_throw.2", 50.0D, 0.5F, 0.75F);
   }

   private static void orbs(ServerPlayer p, ItemStack stack) {
      ServerLevel level = p.serverLevel();

      for(CinderRigEntity old : level.getEntitiesOfClass(CinderRigEntity.class, p.getBoundingBox().inflate(10.0D), (r) -> r.rig() == CinderRigEntity.Rig.ORB)) {
         old.discard();
      }

      for(int n = 8; n <= 12; ++n) {
         CinderRigEntity.spawnForPlayer(level, CinderRigEntity.Rig.ORB, p, p.position(), p.getYRot(), 0.0F).setOrbNumber(n);
      }

      sound(p, "slb.soc.orb.1", 25.0D, 0.5F, 1.0F);
      p.getCooldowns().addCooldown(stack.getItem(), seconds(CinderConfig.FIRELINK_ORB_COOLDOWN));
   }

   private static void kamehameha(ServerPlayer p) {
      CinderRigEntity.spawnForPlayer(p.serverLevel(), CinderRigEntity.Rig.BEAM, p, p.position(), p.getYRot(), p.getXRot());
      p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 250, false, false));
      p.addEffect(new MobEffectInstance(MobEffects.JUMP, 100, 250, false, false));
      p.getCooldowns().addCooldown((Item)CinderModItems.FIRELINK_GREATSWORD.get(), seconds(CinderConfig.FIRELINK_COOLDOWN));
   }

   @SubscribeEvent
   public static void farron(LivingDamageEvent event) {
      LivingEntity p = event.getEntity();
      if (p instanceof Warden warden) {
         Entity var3 = event.getSource().getDirectEntity();
         if (var3 instanceof ServerPlayer p2) {
            if (isFarronSword(p2.getMainHandItem())) {
               if (!BONUS.get() && event.getSource().is(DamageTypes.PLAYER_ATTACK) && warden.isAlive()) {
                  BONUS.set(true);

                  try {
                     warden.invulnerableTime = 0;
                     warden.hurt(p2.damageSources().playerAttack(p2), ((Double)CinderConfig.FARRON_WARDEN_DAMAGE.get()).floatValue());
                  } finally {
                     BONUS.set(false);
                  }

                  CinderArenas.grant(p2, "farron_sword_hit_warden");
                  return;
               }

               return;
            }
         }

      }
   }

   private static void sound(ServerPlayer p, String id, double radius, float volume, float pitch) {
      Holder<SoundEvent> holder = CinderScript.soundHolder(id);

      for(ServerPlayer o : p.serverLevel().players()) {
         if ((double)o.distanceTo(p) <= radius) {
            o.connection.send(new ClientboundSoundPacket(holder, SoundSource.VOICE, p.getX(), p.getY(), p.getZ(), volume, pitch, p.getRandom().nextLong()));
         }
      }

   }
}
