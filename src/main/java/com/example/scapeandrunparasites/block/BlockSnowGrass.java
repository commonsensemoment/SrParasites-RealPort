package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import javax.annotation.Nonnull;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;

public class BlockSnowGrass extends Block implements IShearable {
   private static final AxisAlignedBB SHORT_GRASS_AABB = new AxisAlignedBB(0.1, (double)0.0F, 0.1, 0.9, (double)1.0F, 0.9);
   private static final AxisAlignedBB TALL_GRASS_AABB = new AxisAlignedBB(0.1, (double)0.0F, 0.1, 0.9, (double)2.0F, 0.9);
   private final boolean tallGrass;

   public BlockSnowGrass(String name, boolean tallGrass) {
      super(Material.TOP_SNOW);
      this.tallGrass = tallGrass;
      this.setRegistryName("srparasites", name);
      this.canConnectTo("srparasites." + name);
      this.getValue(SRPMain.SRP_CREATIVETAB);
      this.strength(0.1F);
      this.sound(SoundType.GRASS);
      SRPBlocks.SRP_BLOCKS.get().add(this);
      SRPItems.SRP_ITEMS.get().add((new ItemBlockSnowGrass(this)).setRegistryName(this.getRegistryName()));
   }

   public void onPlace(BlockState state, World world, BlockPos pos, BlockState oldState, boolean isMoving) {
      super.onPlace(state, world, pos, oldState, isMoving);
      if (!world.isClientSide) {
         BlockPos below = pos.below();
         BlockState belowState = world.getBlockState(below);
         if (belowState.getBlock() == Blocks.GRASS_BLOCK) {
            world.setBlock(below, SRPBlocks.SnowCoveredGrass.get().defaultBlockState(), 3);
         }

      }
   }

   public void onRemove(World world, BlockPos pos, BlockState state) {
      if (!world.isClientSide) {
         world.playSound((PlayerEntity)null, pos, SoundEvents.field_187807_fF, SoundCategory.BLOCKS, 0.65F, 1.0F);
         BlockPos below = pos.below();
         if (world.getBlockState(below).getBlock() == SRPBlocks.SnowCoveredGrass.get()) {
            world.setBlock(below, Blocks.GRASS_BLOCK.defaultBlockState(), 3);
         }
      }

      super.onRemove(world, pos, state);
   }

   public AxisAlignedBB getShape(BlockState state, IBlockReader world, BlockPos pos) {
      return this.tallGrass ? TALL_GRASS_AABB : SHORT_GRASS_AABB;
   }

   public AxisAlignedBB func_180646_a(BlockState state, IBlockReader world, BlockPos pos) {
      return field_185506_k;
   }

   public boolean func_176205_b(IBlockReader world, BlockPos pos) {
      return true;
   }

   public boolean getShape(BlockState state) {
      return false;
   }

   public boolean checkBush(World world, BlockPos pos) {
      BlockPos below = pos.below();
      BlockState belowState = world.getBlockState(below);
      return belowState.isSideSolid(world, below, Direction.UP);
   }

   public void createBlockStateDefinition(BlockState state, World world, BlockPos pos, Block block, BlockPos fromPos) {
      if (!this.checkBush(world, pos)) {
         this.func_176226_b(world, pos, state, 0);
         world.removeBlock(pos);
      }

   }

   public BlockFaceShape func_193383_a(IBlockReader world, BlockState state, BlockPos pos, Direction face) {
      return BlockFaceShape.UNDEFINED;
   }

   public void getDrops(NonNullList<ItemStack> drops, IBlockReader world, BlockPos pos, BlockState state, int fortune) {
      if (RANDOM.nextInt(8) == 0) {
         ItemStack seed = ForgeHooks.getGrassSeed(RANDOM, fortune);
         if (!seed.isEmpty()) {
            drops.add(seed);
         }

      }
   }

   public boolean isShearable(@Nonnull ItemStack item, IBlockReader world, BlockPos pos) {
      return true;
   }

   @Nonnull
   public NonNullList<ItemStack> onSheared(@Nonnull ItemStack item, IBlockReader world, BlockPos pos, int fortune) {
      return NonNullList.withSize(1, new ItemStack(Item.byBlock(this)));
   }

   public boolean canSilkHarvest(World world, BlockPos pos, BlockState state, PlayerEntity player) {
      return true;
   }

   protected ItemStack func_180643_i(BlockState state) {
      return new ItemStack(Item.byBlock(this));
   }

   private static class ItemBlockSnowGrass extends BlockItem {
      public ItemBlockSnowGrass(Block block) {
         super(block);
      }

      public boolean placeBlockAt(ItemStack stack, PlayerEntity player, World world, BlockPos pos, Direction side, float hitX, float hitY, float hitZ, BlockState newState) {
         boolean placed = super.placeBlockAt(stack, player, world, pos, side, hitX, hitY, hitZ, newState);
         if (placed && !world.isClientSide) {
            world.playSound((PlayerEntity)null, pos, SoundEvents.field_187813_fI, SoundCategory.BLOCKS, 0.65F, 1.0F);
         }

         return placed;
      }
   }
}
