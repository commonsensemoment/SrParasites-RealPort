package com.example.scapeandrunparasites.block;

import net.minecraft.block.Block;
import net.minecraft.state.StateContainer;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.tile.TileEntityInfuserFurnace;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import java.util.Objects;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ContainerBlock;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.Mirror;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockInfuserFurnace extends ContainerBlock {
   public static final PropertyDirection FACING;

   public BlockInfuserFurnace(String name) {
      super(Material.STONE);
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.strength(3.5F);
      this.friction(17.5F);
      this.sound(SoundType.STONE);
      this.getValue(SRPMain.SRP_CREATIVETAB);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
      SRPBlocks.SRP_BLOCKS.get().add(this);
      Item itemBlock = new BlockItem(this);
      SRPItems.SRP_ITEMS.get().add(itemBlock.setRegistryName((ResourceLocation)Objects.requireNonNull(this.getRegistryName())));
   }

   public TileEntity newBlockEntity(World worldIn, int meta) {
      return new TileEntityInfuserFurnace();
   }

   public boolean use(World worldIn, BlockPos pos, BlockState state, PlayerEntity playerIn, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      if (worldIn.isClientSide) {
         return true;
      } else {
         playerIn.openGui(SRPMain.instance, 7, worldIn, pos.getX(), pos.getY(), pos.getZ());
         return true;
      }
   }

   public BlockState getStateForPlacement(World worldIn, BlockPos pos, Direction clickedSide, float hitX, float hitY, float hitZ, int meta, LivingEntity placer, Hand hand) {
      return this.defaultBlockState().setValue(FACING, placer.getDirection().getOpposite());
   }

   public BlockState func_176203_a(int meta) {
      Direction f = Direction.func_82600_a(meta);
      if (f.func_176740_k() == Axis.Y) {
         f = Direction.NORTH;
      }

      return this.defaultBlockState().setValue(FACING, f);
   }

   public int getValue(BlockState state) {
      return ((Direction)state.getValue(FACING)).func_176745_a();
   }

   public BlockState func_176221_a(BlockState state, IBlockReader worldIn, BlockPos pos) {
      return state;
   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(FACING);
   }

   public BlockState func_185499_a(BlockState state, Rotation rot) {
      return state.setValue(FACING, rot.func_185831_a((Direction)state.getValue(FACING)));
   }

   public BlockState func_185471_a(BlockState state, Mirror mirrorIn) {
      return state.func_185907_a(mirrorIn.func_185800_a((Direction)state.getValue(FACING)));
   }

   public BlockRenderType getRenderShape(BlockState state) {
      return BlockRenderType.MODEL;
   }

   public boolean getShape(BlockState state) {
      return true;
   }

   public void onRemove(World worldIn, BlockPos pos, BlockState state) {
      TileEntity te = worldIn.getBlockEntity(pos);
      if (te instanceof TileEntityInfuserFurnace) {
         InventoryHelper.dropContents(worldIn, pos, (TileEntityInfuserFurnace)te);
         worldIn.updateNeighbourForOutputSignal(pos, this);
      }

      super.onRemove(worldIn, pos, state);
   }

   static {
      FACING = HorizontalBlock.FACING;
   }
}
