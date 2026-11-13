package com.groid.cinematics.added.legend.monument;

import com.groid.cinematics.added.legend.entity.MonumentStatueEntity;
import com.groid.cinematics.added.legend.LbEntities;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "groidcinematics"
)
public final class BlackBonePit {
   private static final int HALF_WIDTH = 2;
   private static final int DEPTH = 4;

   public static boolean dig(ServerLevel level, BlockPos center) {
      if (level.hasChunksAt(center.offset(-3, 0, -3), center.offset(3, 0, 3))) {
         boolean present = !level.getEntitiesOfClass(MonumentStatueEntity.class, (new AABB(center)).inflate(4.0D, 5.0D, 4.0D), (statuex) -> statuex.legend() == Legend.BLACKBONE).isEmpty();
         if (present) {
            return true;
         } else {
            BlockState bedrock = Blocks.BEDROCK.defaultBlockState();
            BlockState bars = (BlockState)((BlockState)((BlockState)((BlockState)Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.NORTH, true)).setValue(IronBarsBlock.SOUTH, true)).setValue(IronBarsBlock.EAST, true)).setValue(IronBarsBlock.WEST, true);

            for(int dx = -2; dx <= 2; ++dx) {
               for(int dz = -2; dz <= 2; ++dz) {
                  boolean rim = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                  boolean corner = Math.abs(dx) == 1 && Math.abs(dz) == 1;

                  for(int y = -4; y <= 0; ++y) {
                     BlockState state;
                     if (y == -4) {
                        state = corner ? Blocks.MAGMA_BLOCK.defaultBlockState() : bedrock;
                     } else if (rim) {
                        state = bedrock;
                     } else if (y == 0) {
                        state = bars;
                     } else if (y == -1 && corner && dx == dz) {
                        state = (BlockState)Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
                     } else {
                        state = Blocks.AIR.defaultBlockState();
                     }

                     level.setBlock(center.offset(dx, y, dz), state, 2);
                  }
               }
            }

            MonumentStatueEntity statue = (MonumentStatueEntity)((EntityType)LbEntities.MONUMENT_STATUE.get()).create(level);
            if (statue != null) {
               Vec3 at = MonumentLayout.statuePos(center, Legend.BLACKBONE);
               statue.setup(Legend.BLACKBONE, center);
               statue.moveTo(at.x, at.y, at.z, 180.0F, 0.0F);
               level.addFreshEntity(statue);
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private BlackBonePit() {
   }
}
