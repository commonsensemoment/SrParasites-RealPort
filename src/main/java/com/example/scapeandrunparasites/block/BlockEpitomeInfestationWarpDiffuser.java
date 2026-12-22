package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.init.SRPSoundTypes;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockEpitomeInfestationWarpDiffuser extends BlockBase {
   private static final int RADIUS = 256;
   private static final int MAX_BLOCKS_PER_TICK = 8192;
   private static final int MAX_BLOCKS_TOTAL = 2000000;
   private static final Map<String, DiffusionJob> JOBS = new HashMap();

   public BlockEpitomeInfestationWarpDiffuser() {
      super(Material.STONE, "epitome_infestation_warp_diffuser", 15.0F, true, false, 120.0F);
      this.sound(SRPSoundTypes.FLESH);
      this.func_149715_a(0.4F);
   }

   public boolean use(World worldIn, BlockPos pos, BlockState state, PlayerEntity playerIn, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      if (worldIn.isClientSide) {
         return true;
      } else {
         String key = getJobKey(worldIn, pos);
         if (JOBS.containsKey(key)) {
            playerIn.displayClientMessage(new TranslationTextComponent("message.srparasites.diffuser.already_running", new Object[0]), true);
            return true;
         } else {
            DiffusionJob job = new DiffusionJob(pos);
            JOBS.put(key, job);
            worldIn.getBlockTicks().scheduleTick(pos, this, 1);
            playerIn.displayClientMessage(new TranslationTextComponent("message.srparasites.diffuser.started", new Object[0]), true);
            return true;
         }
      }
   }

   public void randomTick(World worldIn, BlockPos pos, BlockState state, Random rand) {
      if (!worldIn.isClientSide) {
         String key = getJobKey(worldIn, pos);
         DiffusionJob job = (DiffusionJob)JOBS.get(key);
         if (job != null) {
            this.processJob(worldIn, job);
            if (!job.finished && !job.queue.isEmpty() && job.removed < 2000000) {
               worldIn.getBlockTicks().scheduleTick(pos, this, 1);
            } else {
               JOBS.remove(key);
               ParasiteEventWorld.checkNodeStatus(worldIn);
               ParasiteEventWorld.checkColonyStatus(worldIn);
               if (job.removed > 0) {
                  worldIn.levelEvent((PlayerEntity)null, 2001, pos, getId(state));
               }

            }
         }
      }
   }

   private int processJob(World world, DiffusionJob job) {
      int removedThisTick = 0;

      label68:
      while(true) {
         if (!job.queue.isEmpty() && removedThisTick < 8192 && job.removed < 2000000) {
            BlockPos current = BlockPos.func_177969_a((Long)job.queue.poll());
            int x = -1;

            while(true) {
               if (x > 1) {
                  continue label68;
               }

               for(int y = -1; y <= 1; ++y) {
                  for(int z = -1; z <= 1; ++z) {
                     if (x != 0 || y != 0 || z != 0) {
                        BlockPos next = current.offset(x, y, z);
                        long nextLong = next.asLong();
                        if (!job.visited.contains(nextLong)) {
                           job.visited.add(nextLong);
                           if (this.isWithinRadius(job.origin, next) && world.hasChunkAt(next)) {
                              BlockState nextState = world.getBlockState(next);
                              if (this.isRemovableSRPBlock(nextState)) {
                                 world.setBlock(next, Blocks.AIR.defaultBlockState(), 3);
                                 job.queue.add(nextLong);
                                 job.removed++;
                                 ++removedThisTick;
                                 if (removedThisTick >= 8192 || job.removed >= 2000000) {
                                    return removedThisTick;
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               ++x;
            }
         }

         job.finished = job.queue.isEmpty();
         return removedThisTick;
      }
   }

   private boolean isWithinRadius(BlockPos origin, BlockPos pos) {
      return Math.abs(pos.getX() - origin.getX()) <= 256 && Math.abs(pos.getY() - origin.getY()) <= 256 && Math.abs(pos.getZ() - origin.getZ()) <= 256;
   }

   private boolean isRemovableSRPBlock(BlockState state) {
      if (state.getBlock() == this) {
         return false;
      } else {
         ResourceLocation id = state.getBlock().getRegistryName();
         return id != null && "srparasites".equals(id.getNamespace());
      }
   }

   private static String getJobKey(World world, BlockPos pos) {
      return SRPSaveData.getDimId(world) + ":" + pos.asLong();
   }

   @OnlyIn(Dist.CLIENT)
   public void func_190948_a(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
      tooltip.add(I18n.get("tooltip.srparasites.epitome_infestation_warp_diffuser.desc", new Object[0]));
      tooltip.add(I18n.get("tooltip.srparasites.epitome_infestation_warp_diffuser.desc2", new Object[0]));
   }

   private static class DiffusionJob {
      private final BlockPos origin;
      private final Queue<Long> queue;
      private final Set<Long> visited;
      private int removed;
      private boolean finished;

      private DiffusionJob(BlockPos origin) {
         this.queue = new ArrayDeque();
         this.visited = new HashSet();
         this.origin = origin;
         this.queue.add(origin.asLong());
         this.visited.add(origin.asLong());
         this.removed = 0;
         this.finished = false;
      }
   }
}
