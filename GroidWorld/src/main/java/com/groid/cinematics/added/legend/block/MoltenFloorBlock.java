package com.groid.cinematics.added.legend.block;

import com.groid.cinematics.added.legend.entity.boss.BlackBoneEntity;
import com.groid.cinematics.added.legend.event.CreationBlocks;
import com.groid.cinematics.added.legend.event.Scorch;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MoltenFloorBlock extends Block {
   private static final VoxelShape OUTLINE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 14.0D, 16.0D);
   private static final VoxelShape FOOTING = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 10.0D, 16.0D);
   private static final float BURN = 3.0F;
   private static final double WADE = 0.72D;
   private static final int WADE_SCORCH_TICKS = 40;
   public static final BooleanProperty COOLED = BooleanProperty.create("cooled");

   public MoltenFloorBlock(BlockBehaviour.Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(COOLED, false));
   }

   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(new Property[]{COOLED});
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return OUTLINE;
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return FOOTING;
   }

   public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
      if (entity instanceof LivingEntity living) {
         if (!(entity instanceof BlackBoneEntity) && !state.getValue(COOLED)) {
            boolean var10000;
            label31: {
               if (level instanceof ServerLevel) {
                  ServerLevel server = (ServerLevel)level;
                  if (isPlayers(server, pos)) {
                     var10000 = true;
                     break label31;
                  }
               }

               var10000 = false;
            }

            boolean players = var10000;
            if (players && entity.fireImmune()) {
               return;
            }

            Vec3 motion = entity.getDeltaMovement();
            entity.setDeltaMovement(motion.x * 0.72D, motion.y, motion.z * 0.72D);
            if (level.isClientSide) {
               return;
            }

            if (players) {
               entity.setSecondsOnFire(2);
               entity.hurt(level.damageSources().hotFloor(), 3.0F);
            } else {
               Scorch.keep(living, 40);
               entity.hurt(Scorch.source(level), 3.0F);
            }

            return;
         }
      }

   }

   private static boolean isPlayers(ServerLevel level, BlockPos pos) {
      UUID owner = CreationBlocks.owner(level, pos);
      return owner != null && level.getPlayerByUUID(owner) != null;
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      if (random.nextInt(24) == 0) {
         level.addParticle(ParticleTypes.LAVA, (double)pos.getX() + random.nextDouble(), (double)pos.getY() + 0.9D, (double)pos.getZ() + random.nextDouble(), 0.0D, 0.0D, 0.0D);
      }

      if (random.nextInt(60) == 0) {
         level.playLocalSound((double)pos.getX() + 0.5D, (double)pos.getY() + 0.9D, (double)pos.getZ() + 0.5D, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.2F + random.nextFloat() * 0.2F, 0.9F + random.nextFloat() * 0.15F, false);
      }

   }
}
