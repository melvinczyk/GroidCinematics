package com.groid.cinematics.added.legend.particle;

import com.groid.cinematics.added.legend.LbParticles;
import com.mojang.brigadier.StringReader;
import com.mojang.serialization.Codec;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;

public record NaeusFxOptions(NaeusFxOptions.Kind kind, int ramp, int owner, float a, float b, float c, float d, float e, float f, float g, float h) implements ParticleOptions {
   private static final NaeusFxOptions NONE = new NaeusFxOptions(NaeusFxOptions.Kind.SPARKS, 0, -1, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
   public static final Codec<NaeusFxOptions> CODEC = Codec.unit(NONE);
   public static final ParticleOptions.Deserializer<NaeusFxOptions> DESERIALIZER = new ParticleOptions.Deserializer<NaeusFxOptions>() {
      public NaeusFxOptions fromCommand(ParticleType<NaeusFxOptions> type, StringReader reader) {
         return NaeusFxOptions.NONE;
      }

      public NaeusFxOptions fromNetwork(ParticleType<NaeusFxOptions> type, FriendlyByteBuf buf) {
         return NaeusFxOptions.read(buf);
      }
   };

   private static NaeusFxOptions read(FriendlyByteBuf buf) {
      return new NaeusFxOptions((NaeusFxOptions.Kind)buf.readEnum(NaeusFxOptions.Kind.class), buf.readByte(), buf.readVarInt(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat());
   }

   public void writeToNetwork(FriendlyByteBuf buf) {
      buf.writeEnum(this.kind);
      buf.writeByte(this.ramp);
      buf.writeVarInt(this.owner);
      buf.writeFloat(this.a);
      buf.writeFloat(this.b);
      buf.writeFloat(this.c);
      buf.writeFloat(this.d);
      buf.writeFloat(this.e);
      buf.writeFloat(this.f);
      buf.writeFloat(this.g);
      buf.writeFloat(this.h);
   }

   public String writeToString() {
      return "groidcinematics:lb_naeus_fx";
   }

   public ParticleType<?> getType() {
      return (ParticleType)LbParticles.NAEUS_FX.get();
   }

   public static enum Kind {
      ARC,
      LANCE,
      CUT,
      RING,
      CRACKS,
      SPARKS,
      HAND,
      CANCEL,
      FISSURE,
      COLUMN;

      // $FF: synthetic method
      private static NaeusFxOptions.Kind[] $values() {
         return new NaeusFxOptions.Kind[]{ARC, LANCE, CUT, RING, CRACKS, SPARKS, HAND, CANCEL, FISSURE, COLUMN};
      }
   }
}
