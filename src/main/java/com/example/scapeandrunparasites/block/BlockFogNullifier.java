package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;

public class BlockFogNullifier extends BlockBase implements ITileEntityProvider {
   private static final String TAG_USES = "UsesRemaining";

   public BlockFogNullifier(String name) {
      super(Material.STONE, name, 2.0F, true, false);
      this.friction(10.0F);
      this.setHarvestLevel("pickaxe", 0);
   }

   public boolean hasTileEntity(BlockState state) {
      return true;
   }

   @Nullable
   public TileEntity newBlockEntity(World w, int m) {
      return new TileEntityFogNullifier();
   }

   public void onRemove(World w, BlockPos p, BlockState s, LivingEntity placer, ItemStack stack) {
      if (!w.isClientSide) {
         TileEntity te = w.getBlockEntity(p);
         if (te instanceof TileEntityFogNullifier) {
            int from = getUsesFromStack(stack);
            int uses = from >= 0 ? from : Math.max(0, SRPConfigWorld.fogNullifierMaxUses);
            ((TileEntityFogNullifier)te).setUsesRemaining(uses);
            te.setChanged();
         }

         this.attemptConsumeUseAndClear(w, p);
      }

   }

   public void createBlockStateDefinition(BlockState s, World w, BlockPos p, Block b, BlockPos f) {
      if (!w.isClientSide) {
         this.attemptConsumeUseAndClear(w, p);
      }

   }

   public boolean use(World w, BlockPos p, BlockState s, PlayerEntity pl, Hand h, Direction f, float x, float y, float z) {
      return !w.isClientSide ? this.attemptConsumeUseAndClear(w, p) : true;
   }

   public boolean getShape(BlockState s) {
      return false;
   }

   private boolean attemptConsumeUseAndClear(World w, BlockPos p) {
      TileEntity te = w.getBlockEntity(p);
      if (!(te instanceof TileEntityFogNullifier)) {
         return false;
      } else {
         TileEntityFogNullifier data = (TileEntityFogNullifier)te;
         if (data.getUsesRemaining() <= 0) {
            return false;
         } else {
            int cleared = this.clearConnectedFog(w, p);
            if (cleared > 0) {
               w.playSound((PlayerEntity)null, p, SoundEvents.field_187715_dR, SoundCategory.BLOCKS, 0.9F, 1.0F);
               int left = data.getUsesRemaining() - 1;
               data.setUsesRemaining(left);
               data.setChanged();
               if (left <= 0) {
                  w.playSound((PlayerEntity)null, p, SoundEvents.field_187635_cQ, SoundCategory.BLOCKS, 0.8F, 0.9F);
                  w.destroyBlock(p, false);
               }

               return true;
            } else {
               return false;
            }
         }
      }
   }

   private int clearConnectedFog(World w, BlockPos origin) {
      ArrayDeque<BlockPos> q = new ArrayDeque();
      HashSet<BlockPos> seen = new HashSet();

      for(Direction f : Direction.field_82609_l) {
         BlockPos n = origin.getCollisionShape(f);
         if (this.isParasiteFog(w, n)) {
            q.add(n);
            seen.add(n);
         }
      }

      if (q.isEmpty()) {
         return 0;
      } else {
         int cleared = 0;
         int cap = 500000;
         Random r = w.random;

         while(!q.isEmpty() && cleared < cap) {
            BlockPos p = (BlockPos)q.pollFirst();
            if (this.isParasiteFog(w, p)) {
               this.spawnDispelParticles(w, p, r);
               w.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
               ++cleared;

               for(Direction f : Direction.field_82609_l) {
                  BlockPos n = p.getCollisionShape(f);
                  if (!seen.contains(n) && this.isParasiteFog(w, n)) {
                     seen.add(n);
                     q.addLast(n);
                  }
               }
            }
         }

         return cleared;
      }
   }

   private void spawnDispelParticles(World w, BlockPos p, Random r) {
      for(int i = 0; i < 4; ++i) {
         double x = (double)p.getX() + 0.2 + r.nextDouble() * 0.6;
         double y = (double)p.getY() + 0.2 + r.nextDouble() * 0.6;
         double z = (double)p.getZ() + 0.2 + r.nextDouble() * 0.6;
         w.addParticle(ParticleTypes.SMOKE_NORMAL, x, y, z, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
      }

      if (r.nextFloat() < 0.3F) {
         int extra = 3 + r.nextInt(3);

         for(int i = 0; i < extra; ++i) {
            double x = (double)p.getX() + r.nextDouble();
            double y = (double)p.getY() + r.nextDouble();
            double z = (double)p.getZ() + r.nextDouble();
            w.addParticle(ParticleTypes.SMOKE_NORMAL, x, y, z, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
         }
      }

   }

   private boolean isParasiteFog(World w, BlockPos p) {
      Block b = w.getBlockState(p).getBlock();

      try {
         if (SRPBlocks.ParasiteFog.get() != null && b == SRPBlocks.ParasiteFog.get()) {
            return true;
         }
      } catch (Throwable var5) {
      }

      String id = String.valueOf(b.getRegistryName());
      return "srparasites:parasitefog".equals(id) || "srparasites:parasitefog".equals(id);
   }

   public void getDrops(NonNullList<ItemStack> drops, IBlockReader acc, BlockPos pos, BlockState state, int fortune) {
      if (acc instanceof World) {
         World w = (World)acc;
         TileEntity te = w.getBlockEntity(pos);
         if (te instanceof TileEntityFogNullifier) {
            int uses = ((TileEntityFogNullifier)te).getUsesRemaining();
            if (uses > 0) {
               ItemStack stack = new ItemStack(this);
               setUsesOnStack(stack, uses);
               drops.add(stack);
            }
         }
      }

   }

   public ItemStack getPickBlock(BlockState s, RayTraceResult hit, World w, BlockPos pos, PlayerEntity player) {
      ItemStack out = new ItemStack(this);
      TileEntity te = w.getBlockEntity(pos);
      if (te instanceof TileEntityFogNullifier) {
         int uses = ((TileEntityFogNullifier)te).getUsesRemaining();
         if (uses >= 0) {
            setUsesOnStack(out, uses);
         }
      }

      return out;
   }

   private static int getUsesFromStack(ItemStack stack) {
      return stack.func_77942_o() && stack.getTag().contains("UsesRemaining") ? stack.getTag().getInt("UsesRemaining") : -1;
   }

   private static void setUsesOnStack(ItemStack stack, int uses) {
      CompoundNBT tag = stack.func_77942_o() ? stack.getTag() : new CompoundNBT();
      tag.putInt("UsesRemaining", Math.max(0, uses));
      stack.setTag(tag);
   }
}
