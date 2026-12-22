package com.example.scapeandrunparasites.block;

import net.minecraft.block.Block;
import net.minecraft.state.StateContainer;
import com.example.scapeandrunparasites.init.SRPSoundTypes;
import com.example.scapeandrunparasites.init.SRPSounds;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.container.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockDermoidCyst extends BlockBase {
   public static final PropertyDirection FACING;

   public BlockDermoidCyst() {
      super(Material.WOOD, "dermoid_cyst", 2.5F, true, true);
      this.sound(SRPSoundTypes.FLESH);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
   }

   public boolean hasTileEntity(BlockState state) {
      return true;
   }

   public TileEntity createTileEntity(World world, BlockState state) {
      return new TileEntityDermoidCyst();
   }

   public BlockState func_180642_a(World world, BlockPos pos, Direction facing, float hitX, float hitY, float hitZ, int meta, LivingEntity placer) {
      return this.defaultBlockState().setValue(FACING, placer.getDirection());
   }

   public void onRemove(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      TileEntity te = world.getBlockEntity(pos);
      if (te instanceof TileEntityDermoidCyst && stack.is()) {
         ((TileEntityDermoidCyst)te).func_190575_a(stack.func_82833_r());
      }

   }

   public boolean use(World world, BlockPos pos, BlockState state, PlayerEntity player, Hand hand, Direction side, float hitX, float hitY, float hitZ) {
      if (world.isClientSide) {
         return true;
      } else {
         TileEntity te = world.getBlockEntity(pos);
         if (te instanceof TileEntityDermoidCyst) {
            player.func_71007_a((TileEntityDermoidCyst)te);
         }

         return true;
      }
   }

   public void onRemove(World world, BlockPos pos, BlockState state) {
      if (!world.isClientSide) {
         world.playSound((PlayerEntity)null, pos, SRPSounds.FLESH_GROWL.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
      }

      TileEntity te = world.getBlockEntity(pos);
      if (te instanceof TileEntityDermoidCyst) {
         InventoryHelper.dropContents(world, pos, (TileEntityDermoidCyst)te);
         world.updateNeighbourForOutputSignal(pos, this);
      }

      super.onRemove(world, pos, state);
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState state, World world, BlockPos pos) {
      TileEntity te = world.getBlockEntity(pos);
      return te instanceof TileEntityDermoidCyst ? Container.func_94526_b((TileEntityDermoidCyst)te) : 0;
   }

   public BlockState func_185499_a(BlockState state, Rotation rot) {
      return state.setValue(FACING, rot.func_185831_a((Direction)state.getValue(FACING)));
   }

   public BlockState func_185471_a(BlockState state, Mirror mirror) {
      return state.func_185907_a(mirror.func_185800_a((Direction)state.getValue(FACING)));
   }

   public int getValue(BlockState state) {
      return ((Direction)state.getValue(FACING)).get2DDataValue();
   }

   public BlockState func_176203_a(int meta) {
      return this.defaultBlockState().setValue(FACING, Direction.func_176731_b(meta & 3));
   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(FACING);
   }

   public boolean func_189539_a(BlockState state, World world, BlockPos pos, int id, int param) {
      super.func_189539_a(state, world, pos, id, param);
      TileEntity te = world.getBlockEntity(pos);
      return te != null && te.triggerEvent(id, param);
   }

   static {
      FACING = PropertyDirection.func_177712_a("facing", Plane.HORIZONTAL);
   }
}
