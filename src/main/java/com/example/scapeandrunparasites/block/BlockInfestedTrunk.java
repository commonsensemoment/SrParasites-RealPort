package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.init.SRPBiomes;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.Random;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.ToolType;

public class BlockInfestedTrunk extends RotatedPillarBlock {
    public BlockInfestedTrunk(Material material, float hardness, boolean tickRandom) {
        super(createTrunkProps(material, hardness, tickRandom));
        this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.Y));
    }

    private static AbstractBlock.Properties createTrunkProps(Material material, float hardness, boolean tickRandom) {
        AbstractBlock.Properties props = AbstractBlock.Properties.of(material)
                .strength(hardness)
                .harvestTool(ToolType.AXE)
                .harvestLevel(0)
                .sound(SoundType.WOOD);
        if (tickRandom) {
            props.randomTicks();
        }
        return props;
    }

    @Override
    public boolean removedByPlayer(BlockState state, World world, BlockPos pos, PlayerEntity player, boolean willHarvest, FluidState fluid) {
        boolean flag = super.removedByPlayer(state, world, pos, player, willHarvest, fluid);
        if (!world.isClientSide && SRPConfigSystems.useEvolution) {
            SRPSaveData.get(world).setTotalKills(SRPSaveData.getDimId(world), -SRPConfigSystems.valueLossBlockTrunk, true, world, false);
        }
        return flag;
    }

    @Override
    public void tick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (!worldIn.isAreaLoaded(pos, 3)) return;
        if (0.5D > rand.nextDouble()) {
            if (worldIn.getBiome(pos) == SRPBiomes.BIOME_PARASITE.get()) {
                worldIn.setBlock(pos, SRPBlocks.ParasiteStain.get().defaultBlockState(), 3);
            } else {
                int heart = ParasiteEventWorld.canBiomeStillExist(worldIn, pos, true);
                if (heart > 0) {
                    ParasiteEventWorld.SpreadBiome(worldIn, pos, heart);
                }
            }
        } else if (0.05D >= rand.nextDouble()) {
            if (!worldIn.getBlockTicks().hasScheduledTick(pos, state.getBlock())) {
                this.randomTick(state, worldIn, pos, rand);
            }
        } else if (!worldIn.getBlockTicks().hasScheduledTick(pos, state.getBlock())) {
            worldIn.getBlockTicks().scheduleTick(pos, state.getBlock(), ParasiteEventWorld.getTimer(2));
        }
    }

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (!worldIn.isAreaLoaded(pos, 3)) return;
        ParasiteEventWorld.canInfestBlock(worldIn, pos, rand, 2, true);
    }
}
