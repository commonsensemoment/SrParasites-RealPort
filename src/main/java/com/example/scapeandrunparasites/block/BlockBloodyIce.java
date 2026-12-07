package com.example.scapeandrunparasites.block;

import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.PushReaction;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockBloodyIce extends BlockBase {
    public BlockBloodyIce(Material material, float hardness, boolean tickRandom) {
        super(createProps(material, hardness, hardness, tickRandom)
                .friction(0.98F)
                .sound(SoundType.GLASS)
                .noOcclusion());
    }

    public BlockBloodyIce(Material material, float hardness, boolean tickRandom, float resistance) {
        super(createProps(material, hardness, resistance, tickRandom)
                .friction(0.98F)
                .sound(SoundType.GLASS)
                .noOcclusion());
    }

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (!worldIn.isAreaLoaded(pos, 3)) return;
        // TODO: Hook up BiomeParasite check & ParasiteEventWorld.spreadBiomeBlockStain / SpreadBiome once worldgen is ported
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.NORMAL;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean skipRendering(BlockState state, BlockState adjacentBlockState, Direction side) {
        return adjacentBlockState.is(this) || super.skipRendering(state, adjacentBlockState, side);
    }
}
