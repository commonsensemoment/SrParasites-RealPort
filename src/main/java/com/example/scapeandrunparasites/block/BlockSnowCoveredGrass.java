package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.init.SRPBlocks;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;

public class BlockSnowCoveredGrass extends GrassBlock {
   public BlockSnowCoveredGrass(String name) {
      this.setRegistryName("srparasites", name);
      this.canConnectTo("srparasites." + name);
      this.strength(0.6F);
      SRPBlocks.SRP_BLOCKS.get().add(this);
   }

   public BlockState func_176221_a(BlockState state, IBlockReader world, BlockPos pos) {
      return state.setValue(field_176498_a, true);
   }

   public ItemStack getPickBlock(BlockState state, RayTraceResult target, World world, BlockPos pos, PlayerEntity player) {
      return new ItemStack(Blocks.GRASS_BLOCK);
   }

   public boolean canSilkHarvest(World world, BlockPos pos, BlockState state, PlayerEntity player) {
      return true;
   }

   protected ItemStack func_180643_i(BlockState state) {
      return new ItemStack(Blocks.GRASS_BLOCK);
   }

   public void createBlockStateDefinition(BlockState state, World world, BlockPos pos, Block block, BlockPos fromPos) {
      if (!world.isClientSide && !this.hasSnowGrassAbove(world, pos)) {
         world.setBlock(pos, Blocks.GRASS_BLOCK.defaultBlockState(), 3);
      }

   }

   public void randomTick(World world, BlockPos pos, BlockState state, Random random) {
      if (!this.hasSnowGrassAbove(world, pos)) {
         world.setBlock(pos, Blocks.GRASS_BLOCK.defaultBlockState(), 3);
      } else {
         super.randomTick(world, pos, state, random);
      }
   }

   private boolean hasSnowGrassAbove(IBlockReader world, BlockPos pos) {
      Block above = world.getBlockState(pos.above()).getBlock();
      return above == SRPBlocks.SnowTallGrass.get() || above == SRPBlocks.SnowShortGrass.get();
   }

   public BlockFaceShape func_193383_a(IBlockReader world, BlockState state, BlockPos pos, Direction face) {
      return BlockFaceShape.SOLID;
   }
}
