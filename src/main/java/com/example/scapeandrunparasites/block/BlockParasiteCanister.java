package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.init.SRPItems;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootContext;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.server.ServerWorld;

public class BlockParasiteCanister extends BlockBase {
    public static final EnumProperty<EnumType> VARIANT = EnumProperty.create("variant", EnumType.class);
    protected static final VoxelShape CYST_SHAPE = Block.box(1.6D, 0.0D, 1.6D, 14.4D, 8.8D, 14.4D);

    public BlockParasiteCanister(Material material, float hardness, boolean tickRandom) {
        super(createProps(material, hardness, hardness, tickRandom).noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(VARIANT, EnumType.SAC));
    }

   public AxisAlignedBB getShape(BlockState state, IBlockReader source, BlockPos pos) {
      return state.getValue(VARIANT) == BlockParasiteCanister.EnumType.CYST ? TALL_GRASS_AABB : super.getShape(state, source, pos);
   }

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (!worldIn.isAreaLoaded(pos, 3)) return;
         if (!worldIn.isClientSide && state.getValue(VARIANT) == BlockParasiteCanister.EnumType.CYST && worldIn.getBlockState(pos.below()).getBlock() == Blocks.AIR) {
            worldIn.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }
    }

   public int quantityDropped(BlockState state, int fortune, Random random) {
      if (state.getValue(VARIANT) == BlockParasiteCanister.EnumType.SAC) {
         return random.nextDouble() < 0.05 ? 1 : 0;
      } else {
         return super.quantityDropped(state, fortune, random);
      }
   }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
        if (state.getValue(VARIANT) == EnumType.SAC) {
            if (0.05D > builder.getLevel().random.nextDouble()) {
                return Collections.singletonList(new ItemStack(SRPItems.itemlurecomponent6.get()));
            }
            return Collections.emptyList();
        }
        return super.getDrops(state, builder);
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(VARIANT);
    }

    public enum EnumType implements IStringSerializable {
        SAC,
        CYST,
        LUMP,
        BAG;

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase();
        }

        @Override
        public String toString() {
            return this.getSerializedName();
        }
    }
}
