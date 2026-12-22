package com.example.scapeandrunparasites.block;

import net.minecraft.block.Block;
import net.minecraft.state.StateContainer;
import com.example.scapeandrunparasites.SRPMain;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;

public class BlockLocs extends BlockBase {
   public static final BooleanProperty SNOWY = BooleanProperty.create("snowy");

   public BlockLocs(Material material, String name, float hardness, boolean creative, boolean fullCube) {
      super(material, name, hardness, creative, fullCube);
      this.registerDefaultState(this.stateDefinition.any().setValue(SNOWY, Boolean.FALSE));
      this.getValue(SRPMain.SRP_CREATIVETAB);
   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(SNOWY);
   }

   public BlockState func_176203_a(int meta) {
      return this.defaultBlockState();
   }

   public int getValue(BlockState state) {
      return 0;
   }

   public BlockState func_176221_a(BlockState state, IBlockReader worldIn, BlockPos pos) {
      BlockState above = worldIn.getBlockState(pos.above());
      boolean snowy = above.getBlock() == Blocks.SNOW || above.getBlock() == Blocks.SNOW_BLOCK;
      return state.setValue(SNOWY, snowy);
   }
}
