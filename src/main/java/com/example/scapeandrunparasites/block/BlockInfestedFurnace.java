package com.example.scapeandrunparasites.block;

import net.minecraft.block.Block;
import net.minecraft.state.StateContainer;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.tile.TileEntityInfestedFurnace;
import java.util.Random;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ContainerBlock;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;

public class BlockInfestedFurnace extends ContainerBlock {
   public static final BooleanProperty LIT = BooleanProperty.create("lit");
   public static boolean DEBUG = true;
   public static boolean keepInventory = false;

   public BlockInfestedFurnace() {
      super(Material.STONE);
      this.setRegistryName(new ResourceLocation("srparasites", "infested_furnace"));
      this.canConnectTo("srparasites.infested_furnace");
      this.strength(3.5F);
      this.sound(SoundType.STONE);
      this.getValue(SRPMain.SRP_CREATIVETAB);
      this.registerDefaultState(this.stateDefinition.any().setValue(HorizontalBlock.FACING, Direction.NORTH).setValue(LIT, Boolean.FALSE));
   }

   public static void setLitState(boolean active, World world, BlockPos pos) {
      BlockState state = world.getBlockState(pos);
      if (state.getBlock() instanceof BlockInfestedFurnace) {
         boolean currentlyLit = (Boolean)state.getValue(LIT);
         if (currentlyLit != active) {
            TileEntity te = world.getBlockEntity(pos);
            keepInventory = true;
            if (DEBUG) {
               System.out.println("[InfestedFurnace] setLitState pos=" + pos + " " + currentlyLit + " -> " + active + " te=" + (te == null ? "null" : te.getClass().getName()));
            }

            world.setBlock(pos, state.setValue(LIT, active), 3);
            if (te != null) {
               te.func_145829_t();
               world.func_175690_a(pos, te);
            }

            keepInventory = false;
         }
      }
   }

   public TileEntity newBlockEntity(World worldIn, int meta) {
      return new TileEntityInfestedFurnace();
   }

   public int getLightValue(BlockState state, IBlockReader world, BlockPos pos) {
      return (Boolean)state.getValue(LIT) ? 14 : 0;
   }

   public BlockRenderType getRenderShape(BlockState state) {
      return BlockRenderType.MODEL;
   }

   public boolean use(World worldIn, BlockPos pos, BlockState state, PlayerEntity playerIn, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      if (DEBUG) {
         System.out.println("[InfestedFurnace] onBlockActivated side=" + (worldIn.isClientSide ? "CLIENT" : "SERVER") + " pos=" + pos + " hand=" + hand + " sneaking=" + playerIn.isShiftKeyDown() + " held=" + playerIn.getItemInHand(hand));
      }

      if (worldIn.isClientSide) {
         return true;
      } else {
         TileEntity te = worldIn.getBlockEntity(pos);
         if (DEBUG) {
            System.out.println("[InfestedFurnace] TE=" + (te == null ? "null" : te.getClass().getName()));
         }

         if (!(te instanceof TileEntityInfestedFurnace)) {
            if (DEBUG) {
               System.out.println("[InfestedFurnace] Not our TE, aborting open.");
            }

            return true;
         } else {
            if (DEBUG) {
               System.out.println("[InfestedFurnace] Opening GUI via displayGUIChest");
            }

            playerIn.func_71007_a((IInventory)te);
            return true;
         }
      }
   }

   public void onRemove(World worldIn, BlockPos pos, BlockState state) {
      if (!keepInventory) {
         TileEntity te = worldIn.getBlockEntity(pos);
         if (te instanceof IInventory) {
            InventoryHelper.dropContents(worldIn, pos, (IInventory)te);
            worldIn.updateNeighbourForOutputSignal(pos, this);
         }
      }

      worldIn.func_175713_t(pos);
   }

   public ItemStack getCloneItemStack(World worldIn, BlockPos pos, BlockState state) {
      return new ItemStack(this);
   }

   public ItemStack getPickBlock(BlockState state, RayTraceResult target, World world, BlockPos pos, PlayerEntity player) {
      return new ItemStack(this);
   }

   public BlockState getStateForPlacement(World worldIn, BlockPos pos, Direction facing, float hitX, float hitY, float hitZ, int meta, LivingEntity placer, Hand hand) {
      return this.defaultBlockState().setValue(HorizontalBlock.FACING, placer.getDirection().getOpposite()).setValue(LIT, Boolean.FALSE);
   }

   public void onRemove(World worldIn, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      worldIn.setBlock(pos, state.setValue(HorizontalBlock.FACING, placer.getDirection().getOpposite()), 2);
      if (stack.is()) {
         TileEntity te = worldIn.getBlockEntity(pos);
         if (te instanceof TileEntityInfestedFurnace) {
            ((TileEntityInfestedFurnace)te).setCustomInventoryName(stack.func_82833_r());
         }
      }

   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(HorizontalBlock.FACING, LIT);
   }

   public BlockState func_176203_a(int meta) {
      Direction enumfacing = Direction.func_82600_a(meta & 7);
      if (enumfacing.func_176740_k() == Axis.Y) {
         enumfacing = Direction.NORTH;
      }

      boolean lit = (meta & 8) != 0;
      return this.defaultBlockState().setValue(HorizontalBlock.FACING, enumfacing).setValue(LIT, lit);
   }

   public int getValue(BlockState state) {
      int meta = ((Direction)state.getValue(HorizontalBlock.FACING)).func_176745_a();
      if ((Boolean)state.getValue(LIT)) {
         meta |= 8;
      }

      return meta;
   }
}
