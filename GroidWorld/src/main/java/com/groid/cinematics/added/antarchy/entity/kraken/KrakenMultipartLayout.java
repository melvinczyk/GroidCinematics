package com.groid.cinematics.added.antarchy.entity.kraken;

import com.groid.cinematics.added.antarchy.lib.multipart.MultipartLayout;
import com.groid.cinematics.added.antarchy.lib.multipart.MultipartPartDefinition;

public final class KrakenMultipartLayout implements MultipartLayout {
   public static final KrakenMultipartLayout INSTANCE = new KrakenMultipartLayout();
   public static final MultipartPartDefinition TENTACLE_MASS = new MultipartPartDefinition("tentacle_mass", 7.5F, 14.0F, 0.9F, -0.35D, 14.0D, 0.0D, true);
   public static final MultipartPartDefinition HEAD = new MultipartPartDefinition("head", 9.0F, 4.0F, 1.0F, 1.5D, 28.0D, 0.0D, true);
   public static final MultipartPartDefinition BACK_HEAD = new MultipartPartDefinition("back_head", 5.5F, 4.5F, 1.1F, 0.7D, 31.0D, 0.0D, true);
   public static final MultipartPartDefinition MANTLE = new MultipartPartDefinition("mantle", 8.0F, 7.0F, 1.0F, 0.6D, 34.5D, 0.0D, true);
   public static final MultipartPartDefinition CREST = new MultipartPartDefinition("crest", 4.5F, 4.0F, 1.1F, 0.55D, 41.5D, 0.0D, true);
   private static final MultipartPartDefinition[] PARTS = new MultipartPartDefinition[]{TENTACLE_MASS, HEAD, BACK_HEAD, MANTLE, CREST};

   private KrakenMultipartLayout() {
   }

   public MultipartPartDefinition[] parts() {
      return PARTS;
   }
}
