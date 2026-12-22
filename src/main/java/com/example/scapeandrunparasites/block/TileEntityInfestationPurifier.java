package com.example.scapeandrunparasites.block;

import net.minecraftforge.registries.ForgeRegistries;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.network.MsgSpawnPureParticles;
import com.example.scapeandrunparasites.network.SRPNetwork;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.tile.ITickableTileEntity;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.network.NetworkRegistry;

public class TileEntityInfestationPurifier extends TileEntity implements ITickableTileEntity {
   public TileEntityInfestationPurifier() {
      super(SRPBlocks.INFESTATION_PURIFIER_TILE.get());
   }

   private static final int MAX_TOTAL = 131072;
   private static final int NODES_PER_TICK = 32;
   private static final int TICK_INTERVAL = 1;
   private static final int SPREAD_RADIUS = 6;
   private static final ResourceLocation INFEST_REMAIN_RL = new ResourceLocation("srparasites", "infestremain");
   private static Block CACHED_INFEST_REMAIN = null;
   private final ArrayDeque<BlockPos> queue = new ArrayDeque();
   private final HashSet<Long> visited = new HashSet();
   private final HashSet<Long> inQueue = new HashSet();
   private boolean running = false;
   private int total = 0;
   private int tickGate = 0;
   private UUID starter;

   public void startAt(BlockPos start, UUID starterUuid) {
      this.queue.clear();
      this.visited.clear();
      this.inQueue.clear();
      this.running = true;
      this.total = 0;
      this.tickGate = 0;
      this.starter = starterUuid;
      this.offer(start);
      this.setChanged();
   }

   private void offer(BlockPos p) {
      long k = p.asLong();
      if (!this.visited.contains(k) && !this.inQueue.contains(k)) {
         this.queue.add(p);
         this.inQueue.add(k);
      }
   }

   public void tick() {
      if (this.level != null && !this.level.isClientSide && this.running) {
         if (this.tickGate++ % 1 == 0) {
            if (CACHED_INFEST_REMAIN == null) {
               CACHED_INFEST_REMAIN = (Block)ForgeRegistries.BLOCKS.getValue(INFEST_REMAIN_RL);
            }

            int processed = 0;

            while(processed < 32 && !this.queue.isEmpty() && this.total < 131072) {
               BlockPos cur = (BlockPos)this.queue.poll();
               if (cur == null) {
                  break;
               }

               long curKey = cur.asLong();
               this.inQueue.remove(curKey);
               if (this.visited.add(curKey)) {
                  BlockState st = this.level.getBlockState(cur);
                  if (PurifyMappings.isSrp(st)) {
                     BlockState vanilla = PurifyMappings.mapToVanillaState(st);
                     if (vanilla != null) {
                        BlockState finalState = BlockInfestationPurifier.tryCopyCommonProps(st, vanilla);
                        if (this.level.setBlock(cur, finalState, 3)) {
                           ++this.total;
                           BlockPos up = cur.above();
                           if (this.level.isEmptyBlock(up) && CACHED_INFEST_REMAIN != null) {
                              this.level.setBlock(up, CACHED_INFEST_REMAIN.defaultBlockState(), 3);
                           }

                           if (this.level instanceof ServerWorld && this.level.func_72935_r() && this.level.canSeeSky(cur.above())) {
                              double x = (double)cur.getX() + (double)0.5F;
                              double y = (double)cur.getY() + (double)1.0F;
                              double z = (double)cur.getZ() + (double)0.5F;
                              SRPNetwork.CHANNEL.sendToAllAround(new MsgSpawnPureParticles(x, y, z, 8 + this.level.random.nextInt(4), 0), new NetworkRegistry.TargetPoint(SRPSaveData.getDimId(this.level), x, y, z, (double)64.0F));
                           }
                        }
                     }

                     BlockPos minN = cur.offset(-1, -1, -1);
                     BlockPos maxN = cur.offset(1, 1, 1);

                     for(BlockPos p : BlockPos.func_177980_a(minN, maxN)) {
                        if (!p.equals(cur) && PurifyMappings.isSrp(this.level.getBlockState(p))) {
                           this.offer(p);
                        }
                     }

                     BlockPos min = cur.offset(-6, -6, -6);
                     BlockPos max = cur.offset(6, 6, 6);

                     for(BlockPos p : BlockPos.func_177980_a(min, max)) {
                        if (!p.equals(cur) && PurifyMappings.isSrp(this.level.getBlockState(p))) {
                           this.offer(p);
                        }
                     }

                     ++processed;
                  }
               }
            }

            if (this.queue.isEmpty() || this.total >= 131072) {
               this.running = false;
               this.notifyFinished();
            }

         }
      }
   }

   private void notifyFinished() {
      if (this.level instanceof ServerWorld) {
         if (this.starter != null) {
            PlayerEntity p = this.level.func_152378_a(this.starter);
            if (p != null) {
               p.displayClientMessage(new TranslationTextComponent("message.srparasites.purifier_purified", new Object[]{this.total}), true);
            }
         }

      }
   }

   public CompoundNBT save(CompoundNBT nbt) {
      super.save(nbt);
      nbt.putBoolean("running", this.running);
      nbt.putInt("total", this.total);
      if (this.starter != null) {
         nbt.putUUID("starter", this.starter);
      }

      return nbt;
   }

   public void load(CompoundNBT nbt) {
      super.load(nbt);
      this.running = nbt.getBoolean("running");
      this.total = nbt.getInt("total");
      this.starter = nbt.hasUUID("starter") ? nbt.getUUID("starter") : null;
   }
}
