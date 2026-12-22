package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.init.SRPSoundTypes;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockAlveoliGrowth extends BlockBase {
   private static final AxisAlignedBB SHAPE = new AxisAlignedBB(0.2, 0.8, 0.2, 0.8, (double)1.0F, 0.8);

   public BlockAlveoliGrowth() {
      super(Material.PLANT, "alveoli_growth", 0.0F, true, true);
      this.sound(SRPSoundTypes.FLESH);
   }

   private boolean isSRPBlock(World w, BlockPos p) {
      Block b = w.getBlockState(p).getBlock();
      ResourceLocation rl = b.getRegistryName();
      return rl != null && "srparasites".equals(rl.getNamespace());
   }

   public boolean checkBush(World w, BlockPos pos) {
      return this.isSRPBlock(w, pos.above());
   }

   public boolean func_176198_a(World w, BlockPos pos, Direction side) {
      return side == Direction.DOWN && this.isSRPBlock(w, pos.above());
   }

   public void createBlockStateDefinition(BlockState state, World w, BlockPos pos, Block blockIn, BlockPos fromPos) {
      if (!this.isSRPBlock(w, pos.above())) {
         w.destroyBlock(pos, true);
      }

   }

   public boolean getShape(BlockState s) {
      return false;
   }

   public boolean func_149730_j(BlockState s) {
      return false;
   }

   public boolean isNormalCube(BlockState s, IBlockReader w, BlockPos p) {
      return false;
   }

   public boolean func_185481_k(BlockState s) {
      return false;
   }

   public boolean func_176205_b(IBlockReader world, BlockPos pos) {
      return true;
   }

   public AxisAlignedBB getShape(BlockState state, IBlockReader world, BlockPos pos) {
      return SHAPE;
   }

   public AxisAlignedBB func_180646_a(BlockState state, IBlockReader world, BlockPos pos) {
      return field_185506_k;
   }

   public BlockFaceShape func_193383_a(IBlockReader world, BlockState state, BlockPos pos, Direction face) {
      return BlockFaceShape.UNDEFINED;
   }

   @OnlyIn(Dist.CLIENT)
   public AxisAlignedBB func_180640_a(BlockState state, World world, BlockPos pos) {
      return SHAPE.func_186670_a(pos);
   }

   public boolean canSurvive(IBlockReader world, BlockPos pos) {
      return true;
   }
}
