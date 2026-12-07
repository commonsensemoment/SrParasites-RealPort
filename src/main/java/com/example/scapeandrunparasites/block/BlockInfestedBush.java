package com.example.scapeandrunparasites.block;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BushBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorldReader;

public class BlockInfestedBush extends BushBlock {
    protected static final VoxelShape BUSH_SHAPE = Block.box(1.6D, 0.0D, 1.6D, 14.4D, 12.8D, 14.4D);
    protected static final VoxelShape REED_SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);
    public static final EnumProperty<EnumType> VARIANT = EnumProperty.create("variant", EnumType.class);

    public BlockInfestedBush(float hardness) {
        super(AbstractBlock.Properties.of(Material.PLANT)
                .strength(hardness)
                .sound(SoundType.GRASS)
                .noCollission()
                .noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(VARIANT, EnumType.INFECTED));
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader worldIn, BlockPos pos, ISelectionContext context) {
        EnumType variant = state.getValue(VARIANT);
        return (variant == EnumType.SPINE || variant == EnumType.VINE) ? REED_SHAPE : BUSH_SHAPE;
    }

    @Override
    public boolean canSurvive(BlockState state, IWorldReader worldIn, BlockPos pos) {
        EnumType variant = state.getValue(VARIANT);
        if (variant == EnumType.SPINE) {
            return this.checkBushVertical(worldIn.getBlockState(pos.below()));
        } else if (variant == EnumType.VINE) {
            return this.checkBushVertical(worldIn.getBlockState(pos.above()));
        }
        return this.checkBush(worldIn.getBlockState(pos.below()));
    }

    protected boolean checkBush(BlockState state) {
        return state.getBlock() instanceof BlockBase && state.getMaterial().isSolid();
    }

    protected boolean checkBushVertical(BlockState state) {
        if (state.getMaterial().isSolid() && state.getBlock() instanceof BlockBase) {
            return true;
        }
        if (state.getBlock() == this) {
            EnumType v = state.getValue(VARIANT);
            return v == EnumType.SPINE || v == EnumType.VINE;
        }
        return false;
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(VARIANT);
    }

    public enum EnumType implements IStringSerializable {
        INFECTED,
        GRASS1,
        FLOWER1,
        SPINE,
        VINE,
        ARC;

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
