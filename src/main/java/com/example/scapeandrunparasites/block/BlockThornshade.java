package com.example.scapeandrunparasites.block;

import net.minecraft.state.StateContainer;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.state.EnumProperty;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;

public class BlockThornshade extends BushBlock implements IGrowable {
   public static final EnumProperty<EnumThornshadeStage> STAGE = EnumProperty.create("stage", EnumThornshadeStage.class);
   private static final AxisAlignedBB AABB_SMALL = new AxisAlignedBB(0.2, (double)0.0F, 0.2, 0.8, (double)0.5F, 0.8);
   private static final AxisAlignedBB AABB_MEDIUM = new AxisAlignedBB(0.1, (double)0.0F, 0.1, 0.9, 0.8, 0.9);
   private static final AxisAlignedBB AABB_FULL = new AxisAlignedBB((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, 0.9, (double)1.0F);

   public BlockThornshade() {
      super(Material.PLANT);
      this.setRegistryName("thornshade");
      this.canConnectTo("srparasites.thornshade");
      this.getValue(SRPMain.SRP_CREATIVETAB);
      this.sound(SoundType.GRASS);
      this.strength(0.2F);
      this.noCollission(true);
      this.registerDefaultState(this.stateDefinition.any().setValue(STAGE, BlockThornshade.EnumThornshadeStage.STAGE0_TS));
      SRPBlocks.SRP_BLOCKS.get().add(this);
   }

   public BlockState getStateForPlacement(World worldIn, BlockPos pos, Direction facing, float hitX, float hitY, float hitZ, int meta, LivingEntity placer, Hand hand) {
      BlockState base = super.getStateForPlacement(worldIn, pos, facing, hitX, hitY, hitZ, meta, placer, hand);
      BlockState soil = worldIn.getBlockState(pos.below());
      boolean onSrpSoil = this.isSrpSoil(soil);
      boolean snowy = this.isSnowy(worldIn, pos);
      EnumThornshadeStage stage;
      if (onSrpSoil) {
         stage = snowy ? BlockThornshade.EnumThornshadeStage.STAGE0_TS_SNOW : BlockThornshade.EnumThornshadeStage.STAGE0_TS;
      } else {
         stage = this.getDeadStateStage(snowy);
      }

      return base.setValue(STAGE, stage);
   }

   public AxisAlignedBB getShape(BlockState state, IBlockReader source, BlockPos pos) {
      EnumThornshadeStage stage = (EnumThornshadeStage)state.getValue(STAGE);
      switch (stage) {
         case STAGE0_TS:
         case STAGE0_TS_SNOW:
            return AABB_SMALL;
         case STAGE1_TS:
         case STAGE1_TS_SNOW:
         case STAGE2_TS_NOBERRY:
         case STAGE2_TS_NOBERRY_SNOW:
         case DEAD_TS:
         case DEAD_TS_SNOW:
            return AABB_MEDIUM;
         case STAGE2_TS:
         case STAGE2_TS_SNOW:
         default:
            return AABB_FULL;
      }
   }

   public boolean getShape(BlockState state) {
      return false;
   }

   protected boolean mayPlaceOn(BlockState state, net.minecraft.world.IBlockReader worldIn, BlockPos pos) {
      Block block = state.getBlock();
      if (block != null && state.getMaterial() != Material.AIR) {
         if (block == this) {
            return false;
         } else {
            return !(block instanceof SlabBlock) && !(block instanceof StairsBlock) && !(block instanceof FenceBlock) && !(block instanceof BlockFenceGate) && !(block instanceof BlockWall);
         }
      } else {
         return false;
      }
   }

   public boolean checkBush(World worldIn, BlockPos pos) {
      BlockState soil = worldIn.getBlockState(pos.below());
      if (soil.getBlock() == this) {
         return false;
      } else {
         return this.mayPlaceOn(soil) && super.checkBush(worldIn, pos);
      }
   }

   public void onPlace(BlockState state, World worldIn, BlockPos pos, BlockState oldState, boolean isMoving) {
      super.onPlace(state, worldIn, pos, oldState, isMoving);
      BlockState soil = worldIn.getBlockState(pos.below());
      if (!this.mayPlaceOn(soil)) {
         if (!worldIn.isClientSide) {
            Block.func_180635_a(worldIn, pos, new ItemStack(SRPItems.itemThornshadeBerry.get()));
         }

         worldIn.removeBlock(pos);
      }

   }

   public void createBlockStateDefinition(BlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos) {
      if (!this.canRemainOnCurrentSoil(worldIn, pos, state)) {
         BlockState deadState = this.getDeadState(worldIn, pos);
         worldIn.setBlock(pos, deadState, 2);
      }

      super.createBlockStateDefinition(state, worldIn, pos, blockIn, fromPos);
   }

   public boolean canSurvive(World worldIn, BlockPos pos, BlockState state) {
      BlockState soil = worldIn.getBlockState(pos.below());
      return soil.getBlock() == this ? false : this.mayPlaceOn(soil);
   }

   private boolean isSrpSoil(BlockState state) {
      Block block = state.getBlock();
      return block != null && block.getRegistryName() != null ? "srparasites".equals(block.getRegistryName().getNamespace()) : false;
   }

   private boolean canRemainOnCurrentSoil(World world, BlockPos pos, BlockState state) {
      BlockState soil = world.getBlockState(pos.below());
      return this.mayPlaceOn(soil);
   }

   private boolean isSnowy(World world, BlockPos pos) {
      boolean snowfall = world.canSeeSky(pos.above()) && world.func_175727_C(pos.above()) && world.getBiome(pos).getTemperature(pos) < 0.15F;
      if (snowfall) {
         return true;
      } else {
         for(Direction face : Direction.values()) {
            BlockPos checkPos = pos.getCollisionShape(face);
            BlockState state = world.getBlockState(checkPos);
            if (state.getBlock() == Blocks.SNOW || state.getBlock() == Blocks.SNOW_BLOCK) {
               return true;
            }
         }

         return false;
      }
   }

   private EnumThornshadeStage applySnow(EnumThornshadeStage stage, boolean snowy) {
      switch (stage) {
         case STAGE0_TS:
         case STAGE0_TS_SNOW:
            return snowy ? BlockThornshade.EnumThornshadeStage.STAGE0_TS_SNOW : BlockThornshade.EnumThornshadeStage.STAGE0_TS;
         case STAGE1_TS:
         case STAGE1_TS_SNOW:
            return snowy ? BlockThornshade.EnumThornshadeStage.STAGE1_TS_SNOW : BlockThornshade.EnumThornshadeStage.STAGE1_TS;
         case STAGE2_TS_NOBERRY:
         case STAGE2_TS_NOBERRY_SNOW:
            return snowy ? BlockThornshade.EnumThornshadeStage.STAGE2_TS_NOBERRY_SNOW : BlockThornshade.EnumThornshadeStage.STAGE2_TS_NOBERRY;
         case DEAD_TS:
         case DEAD_TS_SNOW:
            return snowy ? BlockThornshade.EnumThornshadeStage.DEAD_TS_SNOW : BlockThornshade.EnumThornshadeStage.DEAD_TS;
         case STAGE2_TS:
         case STAGE2_TS_SNOW:
            return snowy ? BlockThornshade.EnumThornshadeStage.STAGE2_TS_SNOW : BlockThornshade.EnumThornshadeStage.STAGE2_TS;
         default:
            return stage;
      }
   }

   private EnumThornshadeStage getDeadStateStage(boolean snowy) {
      return snowy ? BlockThornshade.EnumThornshadeStage.DEAD_TS_SNOW : BlockThornshade.EnumThornshadeStage.DEAD_TS;
   }

   private BlockState getDeadState(World world, BlockPos pos) {
      boolean snowy = this.isSnowy(world, pos);
      return this.defaultBlockState().setValue(STAGE, this.getDeadStateStage(snowy));
   }

   private boolean isDeadStage(EnumThornshadeStage stage) {
      return stage == BlockThornshade.EnumThornshadeStage.DEAD_TS || stage == BlockThornshade.EnumThornshadeStage.DEAD_TS_SNOW;
   }

   private boolean isBerryStage(EnumThornshadeStage stage) {
      return stage == BlockThornshade.EnumThornshadeStage.STAGE2_TS || stage == BlockThornshade.EnumThornshadeStage.STAGE2_TS_SNOW;
   }

   private boolean isNoBerryStage(EnumThornshadeStage stage) {
      return stage == BlockThornshade.EnumThornshadeStage.STAGE2_TS_NOBERRY || stage == BlockThornshade.EnumThornshadeStage.STAGE2_TS_NOBERRY_SNOW;
   }

   public void randomTick(World worldIn, BlockPos pos, BlockState state, Random rand) {
      if (!worldIn.isClientSide) {
         EnumThornshadeStage stage = (EnumThornshadeStage)state.getValue(STAGE);
         if (!this.canRemainOnCurrentSoil(worldIn, pos, state)) {
            BlockState deadState = this.getDeadState(worldIn, pos);
            worldIn.setBlock(pos, deadState, 2);
         } else {
            BlockState soil = worldIn.getBlockState(pos.below());
            if (!this.isSrpSoil(soil) && !this.isDeadStage(stage)) {
               BlockState deadState = this.getDeadState(worldIn, pos);
               worldIn.setBlock(pos, deadState, 2);
            } else {
               boolean snowy = this.isSnowy(worldIn, pos);
               EnumThornshadeStage adjusted = this.applySnow(stage, snowy);
               if (adjusted != stage) {
                  worldIn.setBlock(pos, state.setValue(STAGE, adjusted), 2);
                  stage = adjusted;
               }

               if (!this.isDeadStage(stage)) {
                  if (rand.nextInt(5) == 0) {
                     switch (stage) {
                        case STAGE0_TS:
                        case STAGE0_TS_SNOW:
                           worldIn.setBlock(pos, state.setValue(STAGE, snowy ? BlockThornshade.EnumThornshadeStage.STAGE1_TS_SNOW : BlockThornshade.EnumThornshadeStage.STAGE1_TS), 2);
                           break;
                        case STAGE1_TS:
                        case STAGE1_TS_SNOW:
                           worldIn.setBlock(pos, state.setValue(STAGE, snowy ? BlockThornshade.EnumThornshadeStage.STAGE2_TS_SNOW : BlockThornshade.EnumThornshadeStage.STAGE2_TS), 2);
                           break;
                        case STAGE2_TS_NOBERRY:
                        case STAGE2_TS_NOBERRY_SNOW:
                           worldIn.setBlock(pos, state.setValue(STAGE, snowy ? BlockThornshade.EnumThornshadeStage.STAGE2_TS_SNOW : BlockThornshade.EnumThornshadeStage.STAGE2_TS), 2);
                     }

                  }
               }
            }
         }
      }
   }

   public boolean use(World worldIn, BlockPos pos, BlockState state, PlayerEntity playerIn, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      EnumThornshadeStage stage = (EnumThornshadeStage)state.getValue(STAGE);
      if (!this.isBerryStage(stage)) {
         return false;
      } else if (worldIn.isClientSide) {
         return true;
      } else {
         int count = 1 + worldIn.random.nextInt(2);
         func_180635_a(worldIn, pos, new ItemStack(SRPItems.itemThornshadeBerry.get(), count));
         boolean snowy = this.isSnowy(worldIn, pos);
         EnumThornshadeStage next = snowy ? BlockThornshade.EnumThornshadeStage.STAGE2_TS_NOBERRY_SNOW : BlockThornshade.EnumThornshadeStage.STAGE2_TS_NOBERRY;
         worldIn.setBlock(pos, state.setValue(STAGE, next), 2);
         return true;
      }
   }

   public void randomTick(ItemGroup itemIn, NonNullList<ItemStack> items) {
      items.add(new ItemStack(this, 1, BlockThornshade.EnumThornshadeStage.STAGE0_TS.ordinal()));
      items.add(new ItemStack(this, 1, BlockThornshade.EnumThornshadeStage.STAGE1_TS.ordinal()));
      items.add(new ItemStack(this, 1, BlockThornshade.EnumThornshadeStage.STAGE2_TS.ordinal()));
      items.add(new ItemStack(this, 1, BlockThornshade.EnumThornshadeStage.STAGE2_TS_NOBERRY.ordinal()));
      items.add(new ItemStack(this, 1, BlockThornshade.EnumThornshadeStage.DEAD_TS.ordinal()));
   }

   public void getDrops(NonNullList<ItemStack> drops, IBlockReader world, BlockPos pos, BlockState state, int fortune) {
      drops.add(new ItemStack(this));
   }

   public ItemStack getCloneItemStack(World worldIn, BlockPos pos, BlockState state) {
      return new ItemStack(this);
   }

   public boolean func_176473_a(World worldIn, BlockPos pos, BlockState state, boolean isClient) {
      EnumThornshadeStage stage = (EnumThornshadeStage)state.getValue(STAGE);
      return !this.isDeadStage(stage) && !this.isBerryStage(stage);
   }

   public boolean isBonemealSuccess(World worldIn, Random rand, BlockPos pos, BlockState state) {
      return false;
   }

   public void performBonemeal(World worldIn, Random rand, BlockPos pos, BlockState state) {
      EnumThornshadeStage stage = (EnumThornshadeStage)state.getValue(STAGE);
      boolean snowy = this.isSnowy(worldIn, pos);
      switch (stage) {
         case STAGE0_TS:
         case STAGE0_TS_SNOW:
            worldIn.setBlock(pos, state.setValue(STAGE, snowy ? BlockThornshade.EnumThornshadeStage.STAGE1_TS_SNOW : BlockThornshade.EnumThornshadeStage.STAGE1_TS), 2);
            break;
         case STAGE1_TS:
         case STAGE1_TS_SNOW:
            worldIn.setBlock(pos, state.setValue(STAGE, snowy ? BlockThornshade.EnumThornshadeStage.STAGE2_TS_SNOW : BlockThornshade.EnumThornshadeStage.STAGE2_TS), 2);
            break;
         case STAGE2_TS_NOBERRY:
         case STAGE2_TS_NOBERRY_SNOW:
            worldIn.setBlock(pos, state.setValue(STAGE, snowy ? BlockThornshade.EnumThornshadeStage.STAGE2_TS_SNOW : BlockThornshade.EnumThornshadeStage.STAGE2_TS), 2);
      }

   }

   public int getValue(BlockState state) {
      return ((EnumThornshadeStage)state.getValue(STAGE)).ordinal();
   }

   public BlockState func_176203_a(int meta) {
      EnumThornshadeStage[] values = BlockThornshade.EnumThornshadeStage.values();
      if (meta < 0 || meta >= values.length) {
         meta = 0;
      }

      return this.defaultBlockState().setValue(STAGE, values[meta]);
   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(STAGE);
   }

   public static enum EnumThornshadeStage implements IStringSerializable {
      STAGE0_TS("stage0_ts"),
      STAGE0_TS_SNOW("stage0_ts_snow"),
      STAGE1_TS("stage1_ts"),
      STAGE1_TS_SNOW("stage1_ts_snow"),
      STAGE2_TS("stage2_ts"),
      STAGE2_TS_SNOW("stage2_ts_snow"),
      STAGE2_TS_NOBERRY("stage2_ts_noberry"),
      STAGE2_TS_NOBERRY_SNOW("stage2_ts_noberry_snow"),
      DEAD_TS("dead_ts"),
      DEAD_TS_SNOW("dead_ts_snow");

      private final String name;

      private EnumThornshadeStage(String name) {
         this.name = name;
      }

      public String getSerializedName() {
         return this.name;
      }

      public String toString() {
         return this.name;
      }
   }
}
