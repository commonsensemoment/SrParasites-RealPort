package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.init.SRPBiomes;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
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
        if (worldIn.getBiome(pos) == SRPBiomes.BIOME_PARASITE.get()) {
            ParasiteEventWorld.spreadBiomeBlockStain(worldIn, pos, rand);
        } else {
            int heart = ParasiteEventWorld.canBiomeStillExist(worldIn, pos, true);
            if (heart > 0) {
                ParasiteEventWorld.SpreadBiome(worldIn, pos, heart);
            }
        }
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
