package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import java.util.Random;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.WebBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class BlockWebBase extends WebBlock {
    public static final EnumProperty<EnumType> VARIANT = EnumProperty.create("variant", EnumType.class);

    public BlockWebBase() {
        super(AbstractBlock.Properties.of(Material.WEB)
                .noCollission()
                .requiresCorrectToolForDrops()
                .strength(4.0F)
                .randomTicks()
                .noDrops());
        this.registerDefaultState(this.stateDefinition.any().setValue(VARIANT, EnumType.ONE));
    }

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        worldIn.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
    }

    @Override
    public void entityInside(BlockState state, World worldIn, BlockPos pos, Entity entityIn) {
        if (!worldIn.isClientSide && entityIn.tickCount % 20 == 0) {
            boolean isParasite = entityIn.getType().getRegistryName() != null
                    && SRPMain.MOD_ID.equals(entityIn.getType().getRegistryName().getNamespace());
            if (!isParasite && entityIn instanceof LivingEntity) {
                LivingEntity target = (LivingEntity) entityIn;
                switch (state.getValue(VARIANT)) {
                    case THREE:
                        target.hurt(DamageSource.CRAMMING, 8.0F);
                        break;
                    case TWO:
                        target.hurt(DamageSource.CRAMMING, 4.0F);
                        break;
                    case ONE:
                    default:
                        break;
                }
            }
        }
        super.entityInside(state, worldIn, pos, entityIn);
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(VARIANT);
    }

    public enum EnumType implements IStringSerializable {
        ONE,
        TWO,
        THREE;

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
