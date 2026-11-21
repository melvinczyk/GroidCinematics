package com.groid.cinematics.added.legend.particle;

import com.groid.cinematics.added.legend.LbParticles;
import com.mojang.brigadier.StringReader;
import com.mojang.serialization.Codec;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;

public record HerobrineFxOptions(HerobrineFxOptions.Kind kind, int phase, int entity, float a, float b, float c, float d, float e, float f, float g) implements ParticleOptions {
   private static final HerobrineFxOptions NONE = new HerobrineFxOptions(HerobrineFxOptions.Kind.SPARKS, 0, -1, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
   public static final Codec<HerobrineFxOptions> CODEC = Codec.unit(NONE);
   public static final ParticleOptions.Deserializer<HerobrineFxOptions> DESERIALIZER = new ParticleOptions.Deserializer<HerobrineFxOptions>() {
      public HerobrineFxOptions fromCommand(ParticleType<HerobrineFxOptions> type, StringReader reader) {
         return HerobrineFxOptions.NONE;
      }

      public HerobrineFxOptions fromNetwork(ParticleType<HerobrineFxOptions> type, FriendlyByteBuf buf) {
         return HerobrineFxOptions.read(buf);
      }
   };

   private static HerobrineFxOptions read(FriendlyByteBuf buf) {
      return new HerobrineFxOptions((HerobrineFxOptions.Kind)buf.readEnum(HerobrineFxOptions.Kind.class), buf.readByte(), buf.readVarInt(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat());
   }

   public void writeToNetwork(FriendlyByteBuf buf) {
      buf.writeEnum(this.kind);
      buf.writeByte(this.phase);
      buf.writeVarInt(this.entity);
      buf.writeFloat(this.a);
      buf.writeFloat(this.b);
      buf.writeFloat(this.c);
      buf.writeFloat(this.d);
      buf.writeFloat(this.e);
      buf.writeFloat(this.f);
      buf.writeFloat(this.g);
   }

   public String writeToString() {
      return "groidcinematics:lb_herobrine_fx";
   }

   public ParticleType<?> getType() {
      return (ParticleType)LbParticles.HEROBRINE_FX.get();
   }

   public static enum Kind {
      SLASH,
      SHOCK,
      CRESCENT,
      BLINK,
      BURST,
      FLARE,
      SPARKS,
      DUST,
      ZONE,
      RECT,
      VORTEX,
      PILLAR,
      STREAK,
      CRACK,
      COMET,
      RAYS,
      EMBERS,
      CANCEL;

      // $FF: synthetic method
      private static HerobrineFxOptions.Kind[] $values() {
         return new HerobrineFxOptions.Kind[]{SLASH, SHOCK, CRESCENT, BLINK, BURST, FLARE, SPARKS, DUST, ZONE, RECT, VORTEX, PILLAR, STREAK, CRACK, COMET, RAYS, EMBERS, CANCEL};
      }
   }
}
