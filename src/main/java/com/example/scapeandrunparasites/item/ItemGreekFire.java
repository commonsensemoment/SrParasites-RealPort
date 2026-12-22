package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.block.BlockGore;
import com.example.scapeandrunparasites.block.BlockInfestedBush;
import com.example.scapeandrunparasites.block.BlockInfestedRemain;
import com.example.scapeandrunparasites.block.BlockParasiteBush;
import java.util.ArrayDeque;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class ItemGreekFire extends ItemBase {
   private static final int MAX_SPREAD = 12000;
   private static final int LINK_RADIUS = 8;
   private static final int PARTICLE_EVERY = 8;
   private static final int MAX_PARTICLE_SPAWNS = 24;

   public ItemGreekFire(String name, int maxStack, byte id) {
      super(name, maxStack, id);
      this.field_77777_bU = 1;
      this.func_77656_e(4);
   }

   public boolean func_77645_m() {
      return true;
   }

   public ActionResultType useOn(PlayerEntity player, World world, BlockPos pos, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      if (world.isClientSide) {
         return ActionResultType.SUCCESS;
      } else {
         BlockState state = world.getBlockState(pos);
         Block block = state.getBlock();
         if (!this.isTargetBush(block)) {
            return ActionResultType.FAIL;
         } else {
            this.burnBushCluster(world, pos);
            world.playSound((PlayerEntity)null, pos, SoundEvents.field_187616_bj, SoundCategory.BLOCKS, 1.0F, 0.9F + world.random.nextFloat() * 0.2F);
            if (!player.isCreative()) {
               player.getItemInHand(hand).hurtAndBreak(1, player);
            }

            return ActionResultType.SUCCESS;
         }
      }
   }

   private void burnBushCluster(World world, BlockPos origin) {
      ArrayDeque<BlockPos> queue = new ArrayDeque();
      LongOpenHashSet visited = new LongOpenHashSet();
      queue.add(origin);
      visited.add(packPos(origin.getX(), origin.getY(), origin.getZ()));
      int burned = 0;
      int particleBursts = 0;
      BlockPos.MutableBlockPos scanPos = new BlockPos.MutableBlockPos();

      while(!queue.isEmpty() && burned < 12000) {
         BlockPos current = (BlockPos)queue.poll();
         BlockState state = world.getBlockState(current);
         Block block = state.getBlock();
         if (this.isTargetBush(block)) {
            world.removeBlock(current);
            ++burned;
            if (burned % 8 == 0 && particleBursts < 24) {
               this.spawnSmoke(world, current);
               ++particleBursts;
            }

            int cx = current.getX();
            int cy = current.getY();
            int cz = current.getZ();

            for(int dx = -8; dx <= 8; ++dx) {
               for(int dy = -8; dy <= 8; ++dy) {
                  for(int dz = -8; dz <= 8; ++dz) {
                     if (dx != 0 || dy != 0 || dz != 0) {
                        int nx = cx + dx;
                        int ny = cy + dy;
                        int nz = cz + dz;
                        if (ny >= 0 && ny <= 255) {
                           long key = packPos(nx, ny, nz);
                           if (!visited.contains(key)) {
                              visited.add(key);
                              scanPos.set(nx, ny, nz);
                              if (this.isTargetBush(world.getBlockState(scanPos).getBlock())) {
                                 queue.add(new BlockPos(nx, ny, nz));
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      if (burned > 0 && particleBursts == 0) {
         this.spawnSmoke(world, origin);
      }

   }

   private void spawnSmoke(World world, BlockPos pos) {
      if (world instanceof ServerWorld) {
         ServerWorld ws = (ServerWorld)world;
         double x = (double)pos.getX() + (double)0.5F;
         double y = (double)pos.getY() + (double)0.5F;
         double z = (double)pos.getZ() + (double)0.5F;
         ws.sendParticles(ParticleTypes.CLOUD, x, y, z, 4, (double)0.25F, (double)0.25F, (double)0.25F, 0.01, new int[0]);
         ws.sendParticles(ParticleTypes.SMOKE_LARGE, x, y, z, 2, 0.2, 0.2, 0.2, 0.01, new int[0]);
      }
   }

   private boolean isTargetBush(Block block) {
      return block instanceof BlockParasiteBush || block instanceof BlockInfestedBush || block instanceof BlockInfestedRemain || block instanceof BlockGore;
   }

   private static long packPos(int x, int y, int z) {
      return (long)(x & 67108863) << 38 | (long)(y & 4095) << 26 | (long)(z & 67108863);
   }
}
