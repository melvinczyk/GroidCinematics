package com.groid.cinematics.added.mebahel.core.block;

import com.groid.cinematics.added.mebahel.MebahelBoot;
import com.groid.cinematics.added.mebahel.core.block.block.GlowingWallMushroomBlock;
import com.groid.cinematics.added.mebahel.core.block.block.HangingMossBlock;
import com.groid.cinematics.added.mebahel.core.block.block.HangingMossPlantBlock;
import com.groid.cinematics.added.mebahel.core.block.block.NirnrootBlock;
import com.groid.cinematics.added.mebahel.core.block.block.StandingStoneBlock;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

/**
 * GROID: the plants of Elder Scrolls Core the Mebahel dungeons are dressed with (nirnroot, crimson nirnroot, deathbell, hanging moss, glowing wall
 * mushrooms), as groidcinematics:mb_&lt;original id&gt;. Its standing stones are ported as stones (StandingStoneBlock); its alchemy, lockpicking and soul gems are not.
 */
public final class ModBlocks {
   public static Block GLOWING_WALL_MUSHROOM;
   public static Block CRIMSON_NIRNROOT;
   public static Block NIRNROOT;
   public static Block DEATHBELL;
   public static Block HANGING_MOSS_PLANT;
   public static Block HANGING_MOSS;

   private ModBlocks() {
   }

   public static void register(MebahelBoot.Reg<Block> r) {
      GLOWING_WALL_MUSHROOM = r.add("glowing_wall_mushroom", new GlowingWallMushroomBlock(Properties.copy(Blocks.GLOW_LICHEN).noCollission().instabreak().sound(SoundType.GRASS).randomTicks().lightLevel((state) -> 7)));
      CRIMSON_NIRNROOT = r.add("crimson_nirnroot", new NirnrootBlock(Properties.copy(Blocks.GRASS).noCollission().instabreak().sound(SoundType.GRASS).randomTicks().lightLevel((state) -> 7)));
      NIRNROOT = r.add("nirnroot", new NirnrootBlock(Properties.copy(Blocks.GRASS).noCollission().instabreak().sound(SoundType.GRASS).lightLevel((state) -> 7)));
      DEATHBELL = r.add("deathbell", new FlowerBlock(MobEffects.POISON, 8, Properties.copy(Blocks.POPPY).noCollission().instabreak().sound(SoundType.GRASS)));
      HANGING_MOSS_PLANT = r.add("hanging_moss_plant", new HangingMossPlantBlock(Properties.copy(Blocks.CAVE_VINES_PLANT).noCollission().instabreak().sound(SoundType.CAVE_VINES).lightLevel((state) -> 0)));
      HANGING_MOSS = r.add("hanging_moss", new HangingMossBlock(Properties.copy(Blocks.CAVE_VINES).noCollission().instabreak().sound(SoundType.CAVE_VINES).lightLevel((state) -> 0)));
      for (String s : STONES) r.add(s + "_standing_stone", new StandingStoneBlock(Properties.copy(Blocks.STONE).strength(-1.0F, 3600000.0F).noOcclusion()));
   }

   /** The standing stones (docs/delve/MEBAHEL.md): the stone only, unbreakable as in the original, without its blessing. */
   public static final String[] STONES = {"lover", "ranger", "strider", "thief", "traveler", "warrior"};
}
