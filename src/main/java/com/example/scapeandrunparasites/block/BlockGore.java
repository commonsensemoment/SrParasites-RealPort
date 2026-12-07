package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.Random;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BushBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class BlockGore extends BushBlock {
    protected static final VoxelShape GORE_SHAPE = Block.box(1.6D, 0.0D, 1.6D, 14.4D, 12.8D, 14.4D);
    public static final EnumProperty<EnumType> VARIANT = EnumProperty.create("variant", EnumType.class);

    public BlockGore() {
        super(AbstractBlock.Properties.of(Material.PLANT)
                .sound(SoundType.GRASS)
                .noCollission()
                .noOcclusion()
                .randomTicks());
        this.registerDefaultState(this.stateDefinition.any().setValue(VARIANT, EnumType.SIM_SMALL));
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader worldIn, BlockPos pos, ISelectionContext context) {
        return GORE_SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, IBlockReader worldIn, BlockPos pos) {
        return state.getMaterial().isSolid();
    }

    @Override
    public boolean canSurvive(BlockState state, IWorldReader worldIn, BlockPos pos) {
        BlockPos below = pos.below();
        return this.mayPlaceOn(worldIn.getBlockState(below), worldIn, below);
    }

    @Override
    public void entityInside(BlockState state, World worldIn, BlockPos pos, Entity entityIn) {
        if (!worldIn.isClientSide) {
            if (0.5D > worldIn.random.nextDouble() && entityIn.tickCount % 20 != 0) {
                return;
            }
            boolean isParasite = entityIn.getType().getRegistryName() != null
                    && SRPMain.MOD_ID.equals(entityIn.getType().getRegistryName().getNamespace());
            if (!isParasite && entityIn instanceof LivingEntity) {
                LivingEntity target = (LivingEntity) entityIn;
                if (!target.hasEffect(SRPPotions.COTH_E.get())) {
                    if (target.hasEffect(SRPPotions.EPEL_E.get())) {
                        if (worldIn.random.nextDouble() >= SRPConfigSystems.epelChanceCOTH) {
                            target.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
                        }
                    } else {
                        target.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
                    }
                }
            }
        }
        super.entityInside(state, worldIn, pos, entityIn);
    }

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        int chance = 10;
        EnumType variant = state.getValue(VARIANT);
        if (variant == EnumType.ADA_BIG || variant == EnumType.PRI_BIG || variant == EnumType.PURE_BIG || variant == EnumType.SIM_BIG) {
            chance = 45;
        }
        if (worldIn.random.nextInt(chance) == 0) {
            worldIn.removeBlock(pos, false);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(VARIANT);
    }

    public enum EnumType implements IStringSerializable {
        SIM_SMALL,
        SIM_BIG,
        PRI_SMALL,
        PRI_BIG,
        ADA_SMALL,
        ADA_BIG,
        PURE_SMALL,
        PURE_BIG,
        SIM_FLAT,
        PRI_FLAT,
        ADA_FLAT,
        PURE_FLAT;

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
