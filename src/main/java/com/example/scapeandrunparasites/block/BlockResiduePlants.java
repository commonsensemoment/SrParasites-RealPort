package com.example.scapeandrunparasites.block;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.state.StateContainer;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPSoundTypes;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockResiduePlants extends BlockBase {
   public static final PropertyDirection FACING = PropertyDirection.func_177714_a("facing");
   private static final AxisAlignedBB AABB_CENTER = new AxisAlignedBB((double)0.125F, (double)0.0F, (double)0.125F, (double)0.875F, (double)0.875F, (double)0.875F);

   private static boolean isResidueSupport(Block b) {
      return b == SRPBlocks.ResidueBlock.get() || b == SRPBlocks.ResidueBricks.get();
   }

   public BlockResiduePlants(String name) {
      super(Material.PLANT, name, 0.0F, true, true, 0.0F);
      this.sound(SRPSoundTypes.VOMIT);
      this.noCollission(true);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP));
   }

   public void getDrops(NonNullList<ItemStack> drops, IBlockReader world, BlockPos pos, BlockState state, int fortune) {
      Random rand = world instanceof World ? ((World)world).random : new Random();
      int count = 1 + rand.nextInt(2);
      if (fortune > 0) {
         count += rand.nextInt(fortune + 1);
      }

      Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("srparasites:infestedremain"));
      if (item == null) {
         item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("srparasites:infestremain"));
      }

      if (item != null) {
         drops.add(new ItemStack(item, count));
      }

   }

   protected boolean func_149700_E() {
      return true;
   }

   public boolean getShape(BlockState s) {
      return false;
   }

   public AxisAlignedBB getShape(BlockState state, IBlockReader world, BlockPos pos) {
      return AABB_CENTER;
   }

   @Nullable
   public AxisAlignedBB func_180646_a(BlockState state, IBlockReader world, BlockPos pos) {
      return field_185506_k;
   }

   private boolean canAttach(World world, BlockPos pos, Direction facing) {
      BlockPos supportPos = pos.getCollisionShape(facing.getOpposite());
      return isResidueSupport(world.getBlockState(supportPos).getBlock());
   }

   public boolean checkBush(World world, BlockPos pos) {
      for(Direction f : Direction.values()) {
         if (this.canAttach(world, pos, f)) {
            return true;
         }
      }

      return false;
   }

   public boolean func_176198_a(World world, BlockPos pos, Direction side) {
      return this.canAttach(world, pos, side);
   }

   public BlockState func_180642_a(World world, BlockPos pos, Direction side, float hitX, float hitY, float hitZ, int meta, LivingEntity placer) {
      return this.defaultBlockState().setValue(FACING, side);
   }

   public void createBlockStateDefinition(BlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
      if (!this.canAttach(world, pos, (Direction)state.getValue(FACING))) {
         world.destroyBlock(pos, false);
      }

   }

   public BlockFaceShape func_193383_a(IBlockReader world, BlockState state, BlockPos pos, Direction face) {
      return BlockFaceShape.UNDEFINED;
   }

   public void randomTick(World world, BlockPos pos, BlockState state, Random rand) {
      if (!world.isClientSide) {
         if (!this.canAttach(world, pos, (Direction)state.getValue(FACING))) {
            world.destroyBlock(pos, false);
         } else if (rand.nextInt(8) == 0) {
            for(int tries = 0; tries < 3; ++tries) {
               Direction f = Direction.values()[rand.nextInt(6)];
               BlockPos newPos = pos.getCollisionShape(f);
               if (world.isEmptyBlock(newPos) && this.canAttach(world, newPos, f)) {
                  world.setBlock(newPos, this.defaultBlockState().setValue(FACING, f), 2);
                  break;
               }
            }

         }
      }
   }

   public BlockState func_176203_a(int meta) {
      Direction f = Direction.func_82600_a(MathHelper.clamp(meta, 0, 5));
      return this.defaultBlockState().setValue(FACING, f);
   }

   public int getValue(BlockState state) {
      return ((Direction)state.getValue(FACING)).func_176745_a();
   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(FACING);
   }
}
