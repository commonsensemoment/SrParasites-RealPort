package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.entity.tile.TileEntityNodeRelay;
import com.example.scapeandrunparasites.entity.tile.TileEntityRelayController;
import com.example.scapeandrunparasites.init.SRPBlocks;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockNodeRelay extends Block {
   private static final AxisAlignedBB NODE_AABB;

   public BlockNodeRelay(String name) {
      super(Material.METAL);
      this.strength(3.0F);
      this.friction(10.0F);
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.getValue((ItemGroup)null);
      SRPBlocks.SRP_BLOCKS.get().add(this);
   }

   public boolean hasTileEntity(BlockState state) {
      return true;
   }

   public TileEntity createTileEntity(World world, BlockState state) {
      return new TileEntityNodeRelay();
   }

   public BlockRenderType getRenderShape(BlockState state) {
      return BlockRenderType.INVISIBLE;
   }

   public boolean getShape(BlockState state) {
      return false;
   }

   public AxisAlignedBB getShape(BlockState state, IBlockReader source, BlockPos pos) {
      return NODE_AABB;
   }

   @Nullable
   public AxisAlignedBB func_180646_a(BlockState state, IBlockReader worldIn, BlockPos pos) {
      return NODE_AABB;
   }

   public boolean func_176205_b(IBlockReader worldIn, BlockPos pos) {
      return false;
   }

   public boolean func_176209_a(BlockState state, boolean hitIfLiquid) {
      return true;
   }

   public float func_176195_g(BlockState state, World worldIn, BlockPos pos) {
      return 3.0F;
   }

   public float func_149638_a(Entity exploder) {
      return 10.0F;
   }

   @OnlyIn(Dist.CLIENT)
   public boolean addDestroyEffects(World world, BlockPos pos, ParticleManager manager) {
      return true;
   }

   @OnlyIn(Dist.CLIENT)
   public boolean addHitEffects(BlockState state, World world, RayTraceResult target, ParticleManager manager) {
      return true;
   }

   public boolean use(World world, BlockPos pos, BlockState state, PlayerEntity player, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      if (world.isClientSide) {
         return true;
      } else {
         TileEntity te = world.getBlockEntity(pos);
         if (te instanceof TileEntityNodeRelay) {
            BlockPos controllerPos = ((TileEntityNodeRelay)te).getControllerPos();
            if (controllerPos != null) {
               player.openGui("srparasites", 0, world, controllerPos.getX(), controllerPos.getY(), controllerPos.getZ());
               return true;
            }
         }

         return false;
      }
   }

   private void tryDismantle(World world, BlockPos nodePos, @Nullable PlayerEntity player) {
      if (!world.isClientSide) {
         TileEntity te = world.getBlockEntity(nodePos);
         if (te instanceof TileEntityNodeRelay) {
            BlockPos ctrlPos = ((TileEntityNodeRelay)te).getControllerPos();
            TileEntityRelayController controller = null;
            if (ctrlPos != null && world.hasChunkAt(ctrlPos)) {
               TileEntity cte = world.getBlockEntity(ctrlPos);
               if (cte instanceof TileEntityRelayController) {
                  controller = (TileEntityRelayController)cte;
               }
            }

            if (controller == null) {
               controller = this.findNearbyController(world, nodePos, 8);
            }

            if (controller != null) {
               controller.dismantle();
            } else if (player != null) {
               player.displayClientMessage(new StringTextComponent("Relay controller missing or unloaded."), true);
            }

         }
      }
   }

   @Nullable
   private TileEntityRelayController findNearbyController(World world, BlockPos origin, int radius) {
      for(int dx = -radius; dx <= radius; ++dx) {
         for(int dy = -radius; dy <= radius; ++dy) {
            for(int dz = -radius; dz <= radius; ++dz) {
               BlockPos p = origin.offset(dx, dy, dz);
               if (world.hasChunkAt(p)) {
                  TileEntity te = world.getBlockEntity(p);
                  if (te instanceof TileEntityRelayController) {
                     return (TileEntityRelayController)te;
                  }
               }
            }
         }
      }

      return null;
   }

   public void playerWillDestroy(World world, BlockPos pos, BlockState state, PlayerEntity player) {
      this.tryDismantle(world, pos, player);
      super.playerWillDestroy(world, pos, state, player);
   }

   public void onRemove(World worldIn, BlockPos pos, BlockState state) {
      this.tryDismantle(worldIn, pos, (PlayerEntity)null);
      super.onRemove(worldIn, pos, state);
   }

   public ItemStack getCloneItemStack(World worldIn, BlockPos pos, BlockState state) {
      return ItemStack.EMPTY;
   }

   static {
      NODE_AABB = field_185505_j;
   }
}
