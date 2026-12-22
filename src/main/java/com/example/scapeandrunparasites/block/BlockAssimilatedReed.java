package com.example.scapeandrunparasites.block;

import net.minecraft.state.StateContainer;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.Item;
import net.minecraft.state.IntegerProperty;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockAssimilatedReed extends BlockBushBase {
   private static final String MODID = "srparasites";
   private static final String DEADBLOOD_NAME = "deadblood";
   private static final Fluid DEADBLOOD = FluidRegistry.getFluid("deadblood");
   public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 15);
   private static final AxisAlignedBB AABB = new AxisAlignedBB((double)0.125F, (double)0.0F, (double)0.125F, (double)0.875F, (double)1.0F, (double)0.875F);

   public BlockAssimilatedReed() {
      this("assimilated_reed", 0.0F, true, true);
   }

   public BlockAssimilatedReed(String name, float hardness, boolean creative, boolean tickRandom) {
      super(name, hardness, creative, tickRandom);
      this.sound(SoundType.GRASS);
      this.noCollission(true);
      this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
   }

   public boolean getShape(BlockState state) {
      return false;
   }

   public AxisAlignedBB getShape(BlockState state, IBlockReader worldIn, BlockPos pos) {
      return AABB;
   }

   public boolean checkBush(World world, BlockPos pos) {
      BlockState below = world.getBlockState(pos.below());
      if (below.getBlock() == this) {
         return true;
      } else {
         return isValidBaseBlock(below) && hasAdjacentGrowthFluid(world, pos.below());
      }
   }

   public void onPlace(BlockState state, World world, BlockPos pos, BlockState oldState, boolean isMoving) {
      super.onPlace(state, world, pos, oldState, isMoving);
      this.checkAndDrop(world, pos, state);
   }

   public void createBlockStateDefinition(BlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
      this.checkAndDrop(world, pos, state);
   }

   public boolean canSurvive(World world, BlockPos pos, BlockState state) {
      BlockState below = world.getBlockState(pos.below());
      if (below.getBlock() == this) {
         return true;
      } else {
         return isValidBaseBlock(below) && hasAdjacentGrowthFluid(world, pos.below());
      }
   }

   private void checkAndDrop(World world, BlockPos pos, BlockState state) {
      if (!this.canSurvive(world, pos, state)) {
         world.destroyBlock(pos, true);
      }

   }

   private static boolean isValidBaseBlock(BlockState state) {
      Block block = state.getBlock();
      if (block != Blocks.GRASS_BLOCK && block != Blocks.DIRT && block != Blocks.SAND) {
         ResourceLocation id = block.getRegistryName();
         return id != null && "srparasites".equals(id.getNamespace());
      } else {
         return true;
      }
   }

   private static boolean hasAdjacentGrowthFluid(World world, BlockPos base) {
      for(Direction f : Direction.field_176754_o) {
         BlockState st = world.getBlockState(base.getCollisionShape(f));
         if (st.getMaterial() == Material.WATER) {
            return true;
         }

         Fluid neighbor = FluidRegistry.lookupFluidForBlock(st.getBlock());
         if (neighbor != null && (DEADBLOOD != null && neighbor == DEADBLOOD || "deadblood".equals(neighbor.getName()) || "srparasites:deadblood".equals(neighbor.getName()))) {
            return true;
         }
      }

      return false;
   }

   public void randomTick(World world, BlockPos pos, BlockState state, Random rand) {
      if (world.isAreaLoaded(pos, 1)) {
         if (!this.canSurvive(world, pos, state)) {
            this.checkAndDrop(world, pos, state);
         } else {
            if (world.isEmptyBlock(pos.above())) {
               int height;
               for(height = 1; world.getBlockState(pos.below(height)).getBlock() == this; ++height) {
               }

               if (height < 7) {
                  int age = (Integer)state.getValue(AGE);
                  if (age >= 15) {
                     world.setBlock(pos.above(), this.defaultBlockState());
                     world.setBlock(pos, state.setValue(AGE, 0), 4);
                  } else {
                     world.setBlock(pos, state.setValue(AGE, age + 1), 4);
                  }
               }
            }

         }
      }
   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(AGE);
   }

   public int getValue(BlockState state) {
      return (Integer)state.getValue(AGE);
   }

   public BlockState func_176203_a(int meta) {
      if (meta < 0) {
         meta = 0;
      }

      if (meta > 15) {
         meta = 15;
      }

      return this.defaultBlockState().setValue(AGE, meta);
   }
}
