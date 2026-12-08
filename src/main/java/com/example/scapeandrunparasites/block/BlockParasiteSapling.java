package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTallFlower;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTree;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTreeThin;
import net.minecraft.block.Blocks;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import java.util.Random;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BushBlock;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.ForgeEventFactory;

public class BlockParasiteSapling extends BushBlock implements IGrowable {
    public static final EnumProperty<EnumType> VARIANT = EnumProperty.create("variant", EnumType.class);
    public static final IntegerProperty STAGE = BlockStateProperties.STAGE;
    protected static final VoxelShape SAPLING_SHAPE = Block.box(1.6D, 0.0D, 1.6D, 14.4D, 12.8D, 14.4D);

    public BlockParasiteSapling() {
        super(AbstractBlock.Properties.of(Material.PLANT)
                .noCollission()
                .randomTicks()
                .instabreak()
                .sound(SoundType.GRASS));
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(VARIANT, EnumType.TREE)
                .setValue(STAGE, 0));
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader worldIn, BlockPos pos, ISelectionContext context) {
        return SAPLING_SHAPE;
    }

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (!worldIn.isAreaLoaded(pos, 1)) return;
        if (worldIn.getMaxLocalRawBrightness(pos.above()) >= 9 && rand.nextInt(7) == 0) {
            this.advanceTree(worldIn, pos, state, rand);
        }
    }

    public void advanceTree(ServerWorld worldIn, BlockPos pos, BlockState state, Random rand) {
        if (state.getValue(STAGE) == 0) {
            worldIn.setBlock(pos, state.cycle(STAGE), 4);
        } else {
            if (!ForgeEventFactory.saplingGrowTree(worldIn, rand, pos)) return;
            worldIn.setBlock(pos, Blocks.AIR.defaultBlockState(), 4);
            boolean generated = false;
            switch (state.getValue(VARIANT)) {
                case TREE:
                    generated = new WorldGenParasiteTree(true).generate(worldIn, rand, pos);
                    break;
                case TREETHIN:
                    generated = new WorldGenParasiteTreeThin(true).generate(worldIn, rand, pos);
                    break;
                case FLOWERTALL:
                    generated = new WorldGenParasiteTallFlower(true).generate(worldIn, rand, pos);
                    break;
            }
            if (!generated) {
                worldIn.setBlock(pos, state, 4);
            }
        }
    }

    @Override
    public boolean canSurvive(BlockState state, IWorldReader worldIn, BlockPos pos) {
        return worldIn.getBlockState(pos.below()).getMaterial().isSolid();
    }

    @Override
    public boolean isValidBonemealTarget(IBlockReader worldIn, BlockPos pos, BlockState state, boolean isClient) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(World worldIn, Random rand, BlockPos pos, BlockState state) {
        return 0.45D > (double) worldIn.random.nextFloat();
    }

    @Override
    public void performBonemeal(ServerWorld worldIn, Random rand, BlockPos pos, BlockState state) {
        this.advanceTree(worldIn, pos, state, rand);
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(VARIANT, STAGE);
    }

    public enum EnumType implements IStringSerializable {
        TREE,
        TREETHIN,
        FLOWERTALL;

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

