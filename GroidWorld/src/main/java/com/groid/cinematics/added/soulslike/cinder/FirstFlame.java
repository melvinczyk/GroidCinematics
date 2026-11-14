package com.groid.cinematics.added.soulslike.cinder;

import com.groid.cinematics.added.soulslike.cinder.script.CinderScript;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

public final class FirstFlame {
   private static final String KEY = "slb_first_flame";
   private static final ResourceLocation FONT = new ResourceLocation("groidcinematics", "cinder/original_bosses");

   private FirstFlame() {
   }

   private static CompoundTag state(ServerPlayer p) {
      return p.getPersistentData().getCompound("slb_first_flame");
   }

   private static void save(ServerPlayer p, CompoundTag t) {
      p.getPersistentData().put("slb_first_flame", t);
   }

   static void offer(ServerPlayer p) {
      if (p.level().dimension() == com.groid.cinematics.memory.MemoryRealm.DIM) return;   // GROID: a memory has no First Flame to link (and no words on screen)
      CompoundTag t = state(p);
      if (t.getInt("number") < 1) {
         t.putInt("number", 999);
         t.putInt("timer", 20);
         save(p, t);
         p.connection.send(new ClientboundSetTitlesAnimationPacket(30, 999, 0));
         p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("The First Flame").withStyle(ChatFormatting.GOLD)));
         p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("Sneak to link the Fire or extinguish the flame").withStyle(ChatFormatting.GOLD)));
      }
   }

   static void tick(ServerPlayer p) {
      CompoundTag t = state(p);
      if (t.getInt("number") == 999) {
         main(p, t);
         if (t.getInt("number") != 999) {
            p.getPersistentData().remove("slb_first_flame");
         } else {
            if (t.getInt("timer") >= 1) {
               t.putInt("timer", t.getInt("timer") - 1);
            }

            save(p, t);
         }
      }
   }

   private static void main(ServerPlayer p, CompoundTag t) {
      int timer = t.getInt("timer");
      if (timer == 1) {
         detect(p, t);
      }

      timer = t.getInt("timer");
      if (t.getInt("number") == 999) {
         Marker kiln = CinderArenas.kilnNear(p, 50.0D);
         if (timer == 5999) {
            clearTitle(p);
            if (p.gameMode.getGameModeForPlayer() == GameType.SURVIVAL) {
               p.setGameMode(GameType.ADVENTURE);
            }

            if (kiln != null) {
               CinderArenas.markKiln(kiln, 3);
            }

            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 999999, 250, false, false));
            t.putInt("overlay", 40);
            sound(p, "slb.rekindle");
         }

         if (timer >= 5240 && timer <= 6000) {
            overlay(p, t, timer);
         }

         if (timer == 5239) {
            p.connection.send(new ClientboundSetTitlesAnimationPacket(0, 9999, 0));
         }

         if (timer == 5238) {
            glyph(p, 58899);
         }

         if (timer == 5099) {
            CinderArenas.grant(p, "link_the_flame");
            t.putInt("timer", 1600);
            timer = 1600;
         }

         if (timer == 2999) {
            clearTitle(p);
            if (kiln != null) {
               CinderArenas.markKiln(kiln, 3);
            }

            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 999999, 250, false, false));
            p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 999999, 250, false, false));
            sound(p, "slb.firekeeper");
         }

         if (timer == 2899) {
            glyph(p, 58899);
            p.connection.send(new ClientboundSetTitlesAnimationPacket(1000, 9999, 0));
         }

         if (timer == 1601) {
            CinderArenas.grant(p, "end_of_fire");
         }

         if (timer == 1600 || timer == 52) {
            t.putInt("detection", 1);
         }

         if (timer >= 51) {
            for(SoundSource s : new SoundSource[]{SoundSource.NEUTRAL, SoundSource.HOSTILE, SoundSource.BLOCKS, SoundSource.WEATHER, SoundSource.MUSIC}) {
               p.connection.send(new ClientboundStopSoundPacket((ResourceLocation)null, s));
            }
         }

         if (t.getInt("detection") == 1) {
            if (timer == 1600) {
               if (kiln != null) {
                  kiln.addTag("fire_linked");
               }

               if (p.gameMode.getGameModeForPlayer() == GameType.ADVENTURE) {
                  p.setGameMode(GameType.SURVIVAL);
               }
            }

            if (timer == 1599) {
               p.removeEffect(MobEffects.DARKNESS);
               p.removeEffect(MobEffects.BLINDNESS);
               p.removeEffect(MobEffects.DAMAGE_RESISTANCE);
               p.connection.send(new ClientboundSetTitlesAnimationPacket(0, 0, 20));
               p.connection.send(new ClientboundStopSoundPacket((ResourceLocation)null, SoundSource.MASTER));
            }

            if (timer == 1598) {
               t.putInt("number", 0);
               t.putInt("detection", 0);
            }
         }

      }
   }

   private static void detect(ServerPlayer p, CompoundTag t) {
      Marker close = CinderArenas.kilnNear(p, 5.0D);
      boolean burning = close != null && p.level().getBlockState(close.blockPosition().below()).is(Blocks.FIRE);
      if (p.isShiftKeyDown() && burning) {
         t.putInt("timer", 6000);
      }

      int timer = t.getInt("timer");
      if ((timer < 1500 || timer > 6000) && CinderArenas.kilnNear(p, 10.0D) == null) {
         p.connection.send(new ClientboundSetTitlesAnimationPacket(0, 10, 30));
         if (p.gameMode.getGameModeForPlayer() == GameType.ADVENTURE) {
            p.setGameMode(GameType.SURVIVAL);
         }

         t.putInt("number", 0);
      } else {
         if (close != null && !burning) {
            t.putInt("timer", 3000);
         }

         if (t.getInt("timer") == 1) {
            t.putInt("timer", 20);
         }

      }
   }

   private static void overlay(ServerPlayer p, CompoundTag t, int timer) {
      p.connection.send(new ClientboundSetTitlesAnimationPacket(0, 500, 0));
      int frame = t.getInt("overlay");
      int start = timer >= 5760 ? 452 : (timer >= 5260 ? 472 : 492);
      if (frame >= 21 && frame <= 40) {
         glyph(p, Integer.parseInt("E" + (start + 40 - frame), 16));
      }

      if (frame >= 22) {
         t.putInt("overlay", frame - 1);
      } else if (frame == 21) {
         t.putInt("overlay", 40);
      }

   }

   private static void glyph(ServerPlayer p, int codepoint) {
      p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(new String(Character.toChars(codepoint))).withStyle((s) -> s.withFont(FONT))));
   }

   private static void clearTitle(ServerPlayer p) {
      p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(" ")));
      p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(" ")));
   }

   private static void sound(ServerPlayer p, String id) {
      p.connection.send(new ClientboundSoundPacket(CinderScript.soundHolder(id), SoundSource.MASTER, p.getX(), p.getY(), p.getZ(), 10.0F, 1.0F, p.getRandom().nextLong()));
   }
}
